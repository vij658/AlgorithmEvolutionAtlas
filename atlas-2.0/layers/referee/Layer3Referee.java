// V1 · 2026-12-21 20:59 CST
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 3 (job 10, lane r2): every coded problem of Layer3Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer3Referee.java && java -cp OUT Layer3Referee
public class Layer3Referee {

    // ---- the harness
    static Random rnd = new Random(20261221L);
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
        Thread t = new Thread(null, Layer3Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer3Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 3: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS

    // ---- chunk 1: 25 problems, Layer3Problems.java from line 10 (problem 2) to problem 102
    // 2 Add Two Numbers: the two numbers as BigInteger, added, written back lowest digit first
    static Layer1.ListNode digits2(java.math.BigInteger v) { String s = new StringBuilder(v.toString()).reverse().toString(); int[] d = new int[s.length()]; for (int i = 0; i < d.length; i++) d[i] = s.charAt(i) - '0'; return node(d); }
    static java.math.BigInteger num2(int[] lowFirst) { StringBuilder sb = new StringBuilder(); for (int i = lowFirst.length - 1; i >= 0; i--) sb.append(lowFirst[i]); return new java.math.BigInteger(sb.toString()); }
    static void p2() {
        for (int t = 0; t < 400; t++) {
            java.math.BigInteger a = t < 20 ? java.math.BigInteger.valueOf(ri(0, 9)) : new java.math.BigInteger(ri(1, 60), rnd), b = t % 5 == 0 ? java.math.BigInteger.ZERO : new java.math.BigInteger(ri(1, 60), rnd);
            if (t % 7 == 0) { a = java.math.BigInteger.TEN.pow(ri(1, 30)).subtract(java.math.BigInteger.ONE); b = java.math.BigInteger.ONE; }
            int[] da = vals(digits2(a)), db = vals(digits2(b));
            same(vals(digits2(a.add(b))), vals(Layer3Problems.lc2AddTwoNumbers(node(da), node(db))), da, db);
        }
    }

    // 4 Median of Two Sorted Arrays: join the two rows, sort, take the middle
    static void p4() {
        for (int t = 0; t < 500; t++) {
            int n = ri(0, 12), m = ri(n == 0 ? 1 : 0, 12);
            int[] a = sortedArr(n, -20, 20), b = sortedArr(m, -20, 20);
            if (t % 9 == 0) { a = sortedArr(n, -1000000, 1000000); b = sortedArr(m, -1000000, 1000000); }
            int[] c = new int[n + m]; System.arraycopy(a, 0, c, 0, n); System.arraycopy(b, 0, c, n, m); Arrays.sort(c);
            double e = c.length % 2 == 1 ? c[c.length / 2] : (c[c.length / 2 - 1] + (double) c[c.length / 2]) / 2.0;
            same(e, Layer3Problems.lc4MedianOfTwoSortedArrays(copy(a), copy(b)), a, b);
        }
    }

    // 11 Container With Most Water: every pair of walls
    static void p11() {
        for (int t = 0; t < 500; t++) {
            int[] h = ia(ri(2, 40), 0, t % 3 == 0 ? 5 : 10000);
            long best = 0;
            for (int i = 0; i < h.length; i++) for (int j = i + 1; j < h.length; j++) best = Math.max(best, (long) Math.min(h[i], h[j]) * (j - i));
            same(best, Layer3Problems.lc11ContainerWithMostWater(copy(h)), h);
        }
    }

    // 13 Roman to Integer: every value 1 to 3999 written in Roman numerals by the greedy table, read back
    static String roman13(int v) {
        int[] val = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] sym = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < val.length; i++) while (v >= val[i]) { sb.append(sym[i]); v -= val[i]; }
        return sb.toString();
    }
    static void p13() { for (int v = 1; v <= 3999; v++) { String s = roman13(v); same(v, Layer3Problems.lc13RomanToInteger(s), s); } }

    // 17 Letter Combinations of a Phone Number: the product of the key letters built one digit at a time
    static void p17() {
        String[] keys = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};
        for (int t = 0; t < 300; t++) {
            String d = t == 0 ? "" : rs(ri(1, 4), "23456789");
            List<String> cur = new ArrayList<>(); if (!d.isEmpty()) cur.add("");
            for (char c : d.toCharArray()) { List<String> nx = new ArrayList<>(); for (String p : cur) for (char x : keys[c - '0'].toCharArray()) nx.add(p + x); cur = nx; }
            same(sorted(cur), sorted(Layer3Problems.lc17LetterCombinationsOfAPhoneNumber(d)), d);
        }
    }

    // 20 Valid Parentheses: repeatedly delete an adjacent matched pair until nothing changes
    static void p20() {
        for (int t = 0; t < 600; t++) {
            String s = rs(ri(1, 14), t % 3 == 0 ? "()" : "()[]{}");
            String r = s, prev;
            do { prev = r; r = r.replace("()", "").replace("[]", "").replace("{}", ""); } while (!r.equals(prev));
            same(r.isEmpty(), Layer3Problems.lc20ValidParentheses(s), s);
        }
    }

    // 21 Merge Two Sorted Lists: all values together, sorted
    static void p21() {
        for (int t = 0; t < 400; t++) {
            int[] a = sortedArr(ri(0, 12), -10, 10), b = sortedArr(ri(0, 12), -10, 10);
            int[] c = new int[a.length + b.length]; System.arraycopy(a, 0, c, 0, a.length); System.arraycopy(b, 0, c, a.length, b.length); Arrays.sort(c);
            same(c, vals(Layer3Problems.lc21MergeTwoSortedLists(node(a), node(b))), a, b);
        }
    }

    // 22 Generate Parentheses: every string of 2n round brackets, kept when balanced
    static void p22() {
        for (int n = 1; n <= 8; n++) {
            List<String> e = new ArrayList<>();
            for (int mask = 0; mask < (1 << (2 * n)); mask++) {
                int d = 0; boolean ok = true; StringBuilder sb = new StringBuilder();
                for (int i = 2 * n - 1; i >= 0; i--) { boolean open = ((mask >> i) & 1) == 1; sb.append(open ? '(' : ')'); d += open ? 1 : -1; if (d < 0) { ok = false; break; } }
                if (ok && d == 0) e.add(sb.toString());
            }
            same(sorted(e), sorted(Layer3Problems.lc22GenerateParentheses(n)), n);
        }
    }

    // 26 Remove Duplicates from Sorted Array: the distinct values in order, and the row's front must hold them
    static void p26() {
        for (int t = 0; t < 500; t++) {
            int[] a = sortedArr(ri(1, 30), -5, 5), in = copy(a);
            int[] d = Arrays.stream(a).distinct().toArray();
            int k = Layer3Problems.lc26RemoveDuplicatesFromSortedArray(in);
            same(d.length, k, a);
            if (k == d.length) same(d, Arrays.copyOf(in, k), a);
        }
    }

    // 37 Sudoku Solver: a full grid made by shuffling a known pattern, cells blanked; the answer must be a full valid grid that keeps the givens
    static boolean validFull37(char[][] g) {
        for (int i = 0; i < 9; i++) {
            boolean[] r = new boolean[10], c = new boolean[10], b = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int x = g[i][j] - '0', y = g[j][i] - '0', z = g[3 * (i / 3) + j / 3][3 * (i % 3) + j % 3] - '0';
                if (x < 1 || x > 9 || y < 1 || y > 9 || z < 1 || z > 9 || r[x] || c[y] || b[z]) return false;
                r[x] = c[y] = b[z] = true;
            }
        }
        return true;
    }
    static void p37() {
        for (int t = 0; t < 60; t++) {
            int[] digit = perm(9), rowOrder = new int[9], colOrder = new int[9];
            int[] bands = perm(3), stacks = perm(3);
            for (int b = 0; b < 3; b++) { int[] in = perm(3); for (int k = 0; k < 3; k++) rowOrder[3 * b + k] = 3 * bands[b] + in[k]; }
            for (int b = 0; b < 3; b++) { int[] in = perm(3); for (int k = 0; k < 3; k++) colOrder[3 * b + k] = 3 * stacks[b] + in[k]; }
            char[][] full = new char[9][9];
            for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) { int R = rowOrder[r], C = colOrder[c]; full[r][c] = (char) ('1' + digit[(3 * (R % 3) + R / 3 + C) % 9]); }
            char[][] puzzle = copy(full);
            int blanks = ri(10, t % 3 == 0 ? 60 : 45);
            for (int k = 0; k < blanks; k++) puzzle[ri(0, 8)][ri(0, 8)] = '.';
            char[][] g = copy(puzzle);
            Layer3Problems.lc37SudokuSolver(g);
            boolean keeps = true;
            for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) if (puzzle[r][c] != '.' && g[r][c] != puzzle[r][c]) keeps = false;
            check(validFull37(full) && validFull37(g) && keeps, "puzzle", puzzle, "got", g);
        }
    }

    // 39 Combination Sum: try every count of each candidate
    static void all39(int[] c, int i, int left, List<Integer> cur, List<List<Integer>> out) {
        if (left == 0) { out.add(new ArrayList<>(cur)); return; }
        if (i == c.length) return;
        int k = 0;
        for (; k * c[i] <= left; k++) { all39(c, i + 1, left - k * c[i], cur, out); cur.add(c[i]); }
        for (int j = 0; j < k; j++) cur.remove(cur.size() - 1);
    }
    static void p39() {
        for (int t = 0; t < 300; t++) {
            int[] c = distinct(ri(1, 6), 2, 20); int target = ri(1, 30);
            List<List<Integer>> e = new ArrayList<>(); all39(c, 0, target, new ArrayList<>(), e);
            same(sortedLists(e, true), sortedLists(Layer3Problems.lc39CombinationSum(copy(c), target), true), c, target);
        }
    }

    // 43 Multiply Strings: BigInteger product
    static void p43() {
        for (int t = 0; t < 500; t++) {
            String a = t % 10 == 0 ? "0" : new java.math.BigInteger(ri(1, 200), rnd).toString(), b = t % 13 == 0 ? "0" : new java.math.BigInteger(ri(1, 200), rnd).toString();
            same(new java.math.BigInteger(a).multiply(new java.math.BigInteger(b)).toString(), Layer3Problems.lc43MultiplyStrings(a, b), a, b);
        }
    }

    // 46 Permutations: n! distinct orderings, each a rearrangement of the input
    static void p46() {
        for (int t = 0; t < 120; t++) {
            int[] a = distinct(ri(1, 6), -10, 10);
            List<List<Integer>> got = Layer3Problems.lc46Permutations(copy(a));
            int f = 1; for (int i = 2; i <= a.length; i++) f *= i;
            Set<List<Integer>> s = new HashSet<>(got); boolean ok = got.size() == f && s.size() == f;
            for (List<Integer> p : got) if (!sorted(p).equals(list(sorted(a)))) ok = false;
            check(ok, "input", a, "got", got);
        }
    }

    // 51 N-Queens: every permutation of columns, kept when no two queens share a diagonal
    static void perms51(int[] p, int k, List<int[]> out) {
        if (k == p.length) { out.add(p.clone()); return; }
        for (int i = k; i < p.length; i++) { int x = p[k]; p[k] = p[i]; p[i] = x; perms51(p, k + 1, out); x = p[k]; p[k] = p[i]; p[i] = x; }
    }
    static void p51() {
        for (int n = 1; n <= 8; n++) {
            List<int[]> ps = new ArrayList<>(); int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i; perms51(p, 0, ps);
            List<List<String>> e = new ArrayList<>();
            for (int[] q : ps) {
                boolean ok = true;
                for (int i = 0; i < n && ok; i++) for (int j = i + 1; j < n; j++) if (Math.abs(q[i] - q[j]) == j - i) { ok = false; break; }
                if (!ok) continue;
                List<String> b = new ArrayList<>(); for (int c : q) { char[] r = new char[n]; Arrays.fill(r, '.'); r[c] = 'Q'; b.add(new String(r)); }
                e.add(b);
            }
            same(sortedStringLists(e, false), sortedStringLists(Layer3Problems.lc51NQueens(n), false), n);
        }
    }

    // 53 Maximum Subarray: every stretch
    static void p53() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 40), t % 4 == 0 ? -10 : -10000, t % 4 == 0 ? -1 : 10000);
            long best = Long.MIN_VALUE;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; best = Math.max(best, s); } }
            same(best, Layer3Problems.lc53MaximumSubarray(copy(a)), a);
        }
    }

    // 54 Spiral Matrix: walk right, down, left, up, turning at the edge or a visited cell
    static void p54() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 10), c = ri(1, 10); int[][] g = grid(r, c, -100, 100);
            boolean[][] seen = new boolean[r][c]; int[] dr = {0, 1, 0, -1}, dc = {1, 0, -1, 0};
            List<Integer> e = new ArrayList<>(); int y = 0, x = 0, d = 0;
            for (int k = 0; k < r * c; k++) {
                e.add(g[y][x]); seen[y][x] = true;
                int ny = y + dr[d], nx = x + dc[d];
                if (ny < 0 || ny >= r || nx < 0 || nx >= c || seen[ny][nx]) { d = (d + 1) % 4; ny = y + dr[d]; nx = x + dc[d]; }
                y = ny; x = nx;
            }
            same(e, Layer3Problems.lc54SpiralMatrix(copy(g)), g);
        }
    }

    // 55 Jump Game: mark every place reachable from the start
    static void p55() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 25), 0, t % 3 == 0 ? 2 : 4);
            boolean[] can = new boolean[a.length]; can[0] = true;
            for (int i = 0; i < a.length; i++) if (can[i]) for (int j = i + 1; j <= Math.min(a.length - 1, i + a[i]); j++) can[j] = true;
            same(can[a.length - 1], Layer3Problems.lc55JumpGame(copy(a)), a);
        }
    }

    // 56 Merge Intervals: join overlapping pairs (touching counts) until stable, then sort by start
    static void p56() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 12); int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int a = ri(0, 30), b = ri(0, 30); iv[i] = new int[]{Math.min(a, b), Math.max(a, b)}; }
            List<int[]> cur = new ArrayList<>(); for (int[] x : iv) cur.add(x.clone());
            boolean changed = true;
            while (changed) {
                changed = false;
                outer:
                for (int i = 0; i < cur.size(); i++) for (int j = i + 1; j < cur.size(); j++) {
                    int[] a = cur.get(i), b = cur.get(j);
                    if (a[0] <= b[1] && b[0] <= a[1]) { a[0] = Math.min(a[0], b[0]); a[1] = Math.max(a[1], b[1]); cur.remove(j); changed = true; break outer; }
                }
            }
            cur.sort((x, y) -> x[0] - y[0]);
            int[][] got = Layer3Problems.lc56MergeIntervals(copy(iv));
            int[][] gs = copy(got); Arrays.sort(gs, (x, y) -> x[0] != y[0] ? x[0] - y[0] : x[1] - y[1]);
            same(cur.toArray(new int[0][]), gs, iv);
        }
    }

    // 67 Add Binary: BigInteger in base 2
    static void p67() {
        for (int t = 0; t < 500; t++) {
            String a = t % 11 == 0 ? "0" : new java.math.BigInteger(ri(1, 80), rnd).add(java.math.BigInteger.ONE).toString(2), b = t % 7 == 0 ? "0" : new java.math.BigInteger(ri(1, 80), rnd).add(java.math.BigInteger.ONE).toString(2);
            same(new java.math.BigInteger(a, 2).add(new java.math.BigInteger(b, 2)).toString(2), Layer3Problems.lc67AddBinary(a, b), a, b);
        }
    }

    // 77 Combinations: every bit mask of n bits with k ones
    static void p77() {
        for (int n = 1; n <= 10; n++) for (int k = 1; k <= n; k++) {
            List<List<Integer>> e = new ArrayList<>();
            for (int m = 0; m < (1 << n); m++) if (Integer.bitCount(m) == k) { List<Integer> l = new ArrayList<>(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) l.add(i + 1); e.add(l); }
            same(sortedLists(e, true), sortedLists(Layer3Problems.lc77Combinations(n, k), true), n, k);
        }
    }

    // 86 Partition List: the values below x in order, then the rest in order
    static void p86() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(0, 20), -10, 10); int x = ri(-12, 12);
            List<Integer> e = new ArrayList<>(); for (int v : a) if (v < x) e.add(v); for (int v : a) if (v >= x) e.add(v);
            same(e, vals(Layer3Problems.lc86PartitionList(node(a), x)), a, x);
        }
    }

    // 90 Subsets II: every bit mask, each subset sorted, repeats removed
    static void p90() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), -3, 3);
            Set<List<Integer>> s = new HashSet<>();
            for (int m = 0; m < (1 << a.length); m++) { List<Integer> l = new ArrayList<>(); for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) l.add(a[i]); Collections.sort(l); s.add(l); }
            List<List<Integer>> got = Layer3Problems.lc90SubsetsII(copy(a));
            same(sortedLists(s, true), sortedLists(got, true), a);
        }
    }

    // 94 Binary Tree Inorder Traversal: plain recursion
    static void in94(Layer2.TreeNode t, List<Integer> out) { if (t == null) return; in94(t.left, out); out.add(t.val); in94(t.right, out); }
    static void p94() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 30), -50, 50); List<Integer> e = new ArrayList<>(); in94(r, e);
            same(e, Layer3Problems.lc94BinaryTreeInorderTraversal(copyTree(r)), levels(r));
        }
    }

    // 100 Same Tree: compare the level-order forms with nulls
    static void p100() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode a = rtree(ri(0, 8), 0, 2), b = t % 3 == 0 ? copyTree(a) : rtree(ri(0, 8), 0, 2);
            if (t % 5 == 0 && b != null) b.val += t % 2;
            same(levels(a).equals(levels(b)), Layer3Problems.lc100SameTree(copyTree(a), copyTree(b)), levels(a), levels(b));
        }
    }

    // 102 Binary Tree Level Order Traversal: record each node's depth by recursion
    static void lv102(Layer2.TreeNode t, int d, List<List<Integer>> out) { if (t == null) return; if (out.size() == d) out.add(new ArrayList<>()); out.get(d).add(t.val); lv102(t.left, d + 1, out); lv102(t.right, d + 1, out); }
    static void p102() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 30), -50, 50); List<List<Integer>> e = new ArrayList<>(); lv102(r, 0, e);
            same(e, Layer3Problems.lc102BinaryTreeLevelOrderTraversal(copyTree(r)), levels(r));
        }
    }

    // ---- chunk 2: 25 problems, Layer3Problems.java from line 121 (problem 125) to problem 404
    // 125 Valid Palindrome: keep letters and digits in lower case, compare with the reverse
    static void p125() {
        for (int t = 0; t < 500; t++) {
            String s;
            if (t % 3 == 0) { String h = rs(ri(0, 8), "abAB0 1,.:"); s = h + rs(0, 1, "xX ") + new StringBuilder(h).reverse(); }
            else s = rs(ri(1, 20), t % 2 == 0 ? "aA b,0" : " ,.:;!?");
            StringBuilder c = new StringBuilder(); for (char ch : s.toCharArray()) if (Character.isLetterOrDigit(ch)) c.append(Character.toLowerCase(ch));
            same(c.toString().equals(c.reverse().toString()), Layer3Problems.lc125ValidPalindrome(s), s);
        }
    }

    // 135 Candy: start everyone at one and raise any child who outranks a neighbour without more sweets, until nothing changes
    static void p135() {
        for (int t = 0; t < 500; t++) {
            int[] r = ia(ri(1, 25), 0, t % 3 == 0 ? 2 : 20);
            int[] c = new int[r.length]; Arrays.fill(c, 1);
            boolean changed = true;
            while (changed) { changed = false; for (int i = 0; i < r.length; i++) { if (i > 0 && r[i] > r[i - 1] && c[i] <= c[i - 1]) { c[i] = c[i - 1] + 1; changed = true; } if (i + 1 < r.length && r[i] > r[i + 1] && c[i] <= c[i + 1]) { c[i] = c[i + 1] + 1; changed = true; } } }
            long e = 0; for (int v : c) e += v;
            same(e, Layer3Problems.lc135Candy(copy(r)), r);
        }
    }

    // 136 Single Number: count each value
    static void p136() {
        for (int t = 0; t < 500; t++) {
            int[] d = distinct(ri(1, 15), -1000, 1000); int[] a = new int[2 * d.length - 1];
            for (int i = 0; i < d.length; i++) { a[2 * i] = d[i]; if (i > 0) a[2 * i - 1] = d[i]; }
            shuffle(a);
            Map<Integer, Integer> cnt = new HashMap<>(); for (int v : a) cnt.merge(v, 1, Integer::sum);
            int e = 0; for (Map.Entry<Integer, Integer> x : cnt.entrySet()) if (x.getValue() == 1) e = x.getKey();
            same(e, Layer3Problems.lc136SingleNumber(copy(a)), a);
        }
    }

    // 141 Linked List Cycle: a list built with or without a back link; the answer is known from how it was built
    static void p141() {
        for (int t = 0; t < 500; t++) {
            int n = ri(0, 20); int pos = n == 0 || rb() ? -1 : ri(0, n - 1);
            Layer1.ListNode[] ns = new Layer1.ListNode[n];
            for (int i = 0; i < n; i++) ns[i] = new Layer1.ListNode(ri(-5, 5));
            for (int i = 0; i + 1 < n; i++) ns[i].next = ns[i + 1];
            if (pos >= 0) ns[n - 1].next = ns[pos];
            same(pos >= 0, Layer3Problems.lc141LinkedListCycle(n == 0 ? null : ns[0]), n, pos);
        }
    }

    // 150 Evaluate Reverse Polish Notation: a random expression tree written in postfix, evaluated by recursion on the tree
    static long tree150(List<String> out, int depth) {
        if (depth == 0 || rnd.nextInt(3) == 0) { int v = ri(-20, 20); out.add(String.valueOf(v)); return v; }
        List<String> l = new ArrayList<>(), r = new ArrayList<>();
        long a = tree150(l, depth - 1), b = tree150(r, depth - 1);
        String op = "+-*/".charAt(ri(0, 3)) + "";
        if (op.equals("/") && b == 0) op = "+";
        if (op.equals("*") && Math.abs(a * b) > 100000) op = "-";
        out.addAll(l); out.addAll(r); out.add(op);
        switch (op) { case "+": return a + b; case "-": return a - b; case "*": return a * b; default: return a / b; }
    }
    static void p150() {
        for (int t = 0; t < 500; t++) {
            List<String> tok = new ArrayList<>(); long e = tree150(tok, ri(0, 5));
            String[] a = tok.toArray(new String[0]);
            same(e, Layer3Problems.lc150EvaluateReversePolishNotation(a.clone()), (Object) a);
        }
    }

    // 155 Min Stack: random pushes and pops against a plain list and a scan for the smallest
    static void p155() {
        for (int t = 0; t < 200; t++) {
            Layer3.MinStack s = Layer3Problems.lc155MinStack(); List<Integer> ref = new ArrayList<>(); List<String> log = new ArrayList<>();
            for (int k = 0; k < 60; k++) {
                int op = ref.isEmpty() ? 0 : ri(0, 3);
                if (op == 0) { int x = t % 4 == 0 ? rnd.nextInt() : ri(-10, 10); s.push(x); ref.add(x); log.add("push " + x); }
                else if (op == 1) { int e = ref.remove(ref.size() - 1); log.add("pop"); same(e, s.pop(), log); }
                else if (op == 2) { log.add("top"); same(ref.get(ref.size() - 1), s.top(), log); }
                else { log.add("min"); same(Collections.min(ref), s.min(), log); }
            }
        }
    }

    // 162 Find Peak Element: the place returned must beat both neighbours (outside the row counts as minus infinity)
    static void p162() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 30); int[] a = new int[n]; a[0] = ri(-20, 20);
            for (int i = 1; i < n; i++) { int v; do v = ri(-20, 20); while (v == a[i - 1]); a[i] = v; }
            int p = Layer3Problems.lc162FindPeakElement(copy(a));
            check(p >= 0 && p < n && (p == 0 || a[p] > a[p - 1]) && (p == n - 1 || a[p] > a[p + 1]), "input", a, "got", p);
        }
    }

    // 169 Majority Element: count each value
    static void p169() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 30), m = ri(-50, 50), k = ri(n / 2 + 1, n);
            int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = i < k ? m : ri(-50, 50); shuffle(a);
            Map<Integer, Integer> cnt = new HashMap<>(); for (int v : a) cnt.merge(v, 1, Integer::sum);
            int e = 0; for (Map.Entry<Integer, Integer> x : cnt.entrySet()) if (x.getValue() * 2 > n) e = x.getKey();
            same(e, Layer3Problems.lc169MajorityElement(copy(a)), a);
        }
    }

    // 179 Largest Number: every ordering, joined; the largest string wins; a string of zeros is "0"
    static String best179;
    static void perm179(String[] s, int k) {
        if (k == s.length) { String j = String.join("", s); if (best179 == null || j.compareTo(best179) > 0) best179 = j; return; }
        for (int i = k; i < s.length; i++) { String x = s[k]; s[k] = s[i]; s[i] = x; perm179(s, k + 1); x = s[k]; s[k] = s[i]; s[i] = x; }
    }
    static void p179() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 6 == 0 ? ia(ri(1, 5), 0, 0) : ia(ri(1, 6), 0, t % 2 == 0 ? 1000 : 99);
            if (t % 5 == 1) a[0] = 1000000000;
            String[] s = new String[a.length]; for (int i = 0; i < a.length; i++) s[i] = String.valueOf(a[i]);
            best179 = null; perm179(s, 0);
            String e = best179.charAt(0) == '0' ? "0" : best179;
            same(e, Layer3Problems.lc179LargestNumber(copy(a)), a);
        }
    }

    // 204 Count Primes: trial division for every number below n
    static void p204() {
        int count = 0;
        for (int n = 0; n <= 4000; n++) {
            same(count, Layer3Problems.lc204CountPrimes(n), n);
            boolean pr = n >= 2; for (int d = 2; d * d <= n && pr; d++) if (n % d == 0) pr = false;
            if (pr) count++;
        }
        same(348513, Layer3Problems.lc204CountPrimes(5000000), 5000000);   // the known count of primes below five million
        same(78498, Layer3Problems.lc204CountPrimes(1000000), 1000000);
    }

    // 206 Reverse Linked List: the values read backwards
    static void p206() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(0, 25), -100, 100); int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) e[i] = a[a.length - 1 - i];
            same(e, vals(Layer3Problems.lc206ReverseLinkedList(node(a))), a);
        }
    }

    // 211 Design Add and Search Words Data Structure: compare the pattern with every stored word, letter by letter
    static void p211() {
        for (int t = 0; t < 300; t++) {
            String[] ws = rsa(ri(0, 10), 1, 5, "abc"); Layer2.Trie tr = new Layer2.Trie(); for (String w : ws) tr.insert(w);
            for (int q = 0; q < 10; q++) {
                String p = rs(ri(1, 5), q % 2 == 0 ? "ab." : "abc..");
                boolean e = false;
                for (String w : ws) { if (w.length() != p.length()) continue; boolean ok = true; for (int i = 0; i < w.length(); i++) if (p.charAt(i) != '.' && p.charAt(i) != w.charAt(i)) ok = false; if (ok) e = true; }
                same(e, Layer3Problems.lc211DesignAddAndSearchWordsDataStructure(tr, p), ws, p);
            }
        }
    }

    // 217 Contains Duplicate: compare every pair
    static void p217() {
        for (int t = 0; t < 500; t++) {
            int[] a = t % 2 == 0 ? distinct(ri(1, 20), -1000000000, 1000000000) : ia(ri(1, 20), -30, 30);
            boolean e = false; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] == a[j]) e = true;
            same(e, Layer3Problems.lc217ContainsDuplicate(copy(a)), a);
        }
    }

    // 225 Implement Stack using Queues: random operations against a plain list
    static void p225() {
        for (int t = 0; t < 200; t++) {
            Layer3.QueueStack s = Layer3Problems.lc225ImplementStackUsingQueues(); List<Integer> ref = new ArrayList<>(); List<String> log = new ArrayList<>();
            for (int k = 0; k < 60; k++) {
                int op = ref.isEmpty() ? ri(0, 1) * 3 : ri(0, 3);
                if (op == 0) { int x = ri(-9, 9); s.push(x); ref.add(x); log.add("push " + x); }
                else if (op == 1) { log.add("pop"); same(ref.remove(ref.size() - 1), s.pop(), log); }
                else if (op == 2) { log.add("top"); same(ref.get(ref.size() - 1), s.top(), log); }
                else { log.add("empty"); same(ref.isEmpty(), s.isEmpty(), log); }
            }
        }
    }

    // 232 Implement Queue using Stacks: random operations against a plain list
    static void p232() {
        for (int t = 0; t < 200; t++) {
            Layer3.TwoStackQueue q = Layer3Problems.lc232ImplementQueueUsingStacks(); List<Integer> ref = new ArrayList<>(); List<String> log = new ArrayList<>();
            for (int k = 0; k < 60; k++) {
                int op = ref.isEmpty() ? ri(0, 1) * 3 : ri(0, 3);
                if (op == 0) { int x = ri(-9, 9); q.offer(x); ref.add(x); log.add("push " + x); }
                else if (op == 1) { log.add("pop"); same(ref.remove(0), q.poll(), log); }
                else if (op == 2) { log.add("peek"); same(ref.get(0), q.peek(), log); }
                else { log.add("empty"); same(ref.isEmpty(), q.isEmpty(), log); }
            }
        }
    }

    // 237 Delete Node in a Linked List: the list read again must be the old values without the chosen one
    static void p237() {
        for (int t = 0; t < 500; t++) {
            int[] a = distinct(ri(2, 15), -100, 100); int k = ri(0, a.length - 2);
            Layer1.ListNode h = node(a), p = h; for (int i = 0; i < k; i++) p = p.next;
            Layer3Problems.lc237DeleteNodeInALinkedList(p);
            List<Integer> e = list(a); e.remove(k);
            same(e, vals(h), a, k);
        }
    }

    // 268 Missing Number: the first of 0..n not present
    static void p268() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 40), miss = ri(0, n); int[] a = new int[n]; int j = 0; for (int v = 0; v <= n; v++) if (v != miss) a[j++] = v; shuffle(a);
            Set<Integer> s = new HashSet<>(list(a)); int e = 0; while (s.contains(e)) e++;
            same(e, Layer3Problems.lc268MissingNumber(copy(a)), a);
        }
    }

    // 278 First Bad Version: the bad version is chosen, so the answer is known; large n checked too
    static void p278() {
        for (int t = 0; t < 600; t++) {
            int n = t < 300 ? ri(1, 100) : t < 500 ? ri(1, Integer.MAX_VALUE) : Integer.MAX_VALUE; int bad = t % 7 == 0 ? n : t % 11 == 0 ? 1 : (int) rl(1, n);
            final int b = bad;
            same(bad, Layer3Problems.lc278FirstBadVersion(n, v -> v >= b), n, bad);
        }
    }

    // 283 Move Zeroes: the non-zero values in order, then the zeros
    static void p283() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 25), -3, 3), in = copy(a);
            List<Integer> e = new ArrayList<>(); for (int v : a) if (v != 0) e.add(v); while (e.size() < a.length) e.add(0);
            Layer3Problems.lc283MoveZeroes(in);
            same(e, in, a);
        }
    }

    // 289 Game of Life: a second grid filled from the old one by counting the eight neighbours
    static void p289() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 12), c = ri(1, 12); int[][] g = grid(r, c, 0, 1), e = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                int live = 0; for (int di = -1; di <= 1; di++) for (int dj = -1; dj <= 1; dj++) { if (di == 0 && dj == 0) continue; int y = i + di, x = j + dj; if (y >= 0 && y < r && x >= 0 && x < c) live += g[y][x]; }
                e[i][j] = live == 3 || (g[i][j] == 1 && live == 2) ? 1 : 0;
            }
            int[][] in = copy(g); Layer3Problems.lc289GameOfLife(in);
            same(e, in, g);
        }
    }

    // 290 Word Pattern: two maps checked both ways
    static void p290() {
        for (int t = 0; t < 600; t++) {
            String p = rs(ri(1, 8), "abc"); int nw = t % 5 == 0 ? ri(1, 9) : p.length();
            String[] w = new String[nw]; Map<Character, String> pick = new HashMap<>();
            for (int i = 0; i < nw; i++) { if (t % 2 == 0 && i < p.length()) w[i] = pick.computeIfAbsent(p.charAt(i), k -> rs(ri(1, 2), "xy")); else w[i] = rs(ri(1, 2), "xy"); }
            String s = String.join(" ", w);
            boolean e = w.length == p.length();
            if (e) { Map<Character, String> f = new HashMap<>(); Map<String, Character> g = new HashMap<>();
                for (int i = 0; i < w.length; i++) { char ch = p.charAt(i); if (f.containsKey(ch) && !f.get(ch).equals(w[i])) e = false; if (g.containsKey(w[i]) && g.get(w[i]) != ch) e = false; f.put(ch, w[i]); g.put(w[i], ch); } }
            same(e, Layer3Problems.lc290WordPattern(p, s), p, s);
        }
    }

    // 303 Range Sum Query - Immutable: the book's prefix row, then each query summed directly
    static void p303() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(1, 30), -100000, 100000); long[] pre = Layer3.prefix(a);
            for (int q = 0; q < 10; q++) { int l = ri(0, a.length - 1), r = ri(l, a.length - 1); long e = 0; for (int i = l; i <= r; i++) e += a[i]; same(e, Layer3Problems.lc303RangeSumQueryImmutable(pre, l, r), a, l, r); }
        }
    }

    // 306 Additive Number: try every first two numbers with BigInteger, no leading zeros, and follow the sums
    static boolean ref306(String s) {
        int n = s.length();
        for (int i = 1; i < n; i++) for (int j = i + 1; j < n; j++) {
            String a = s.substring(0, i), b = s.substring(i, j);
            if ((a.length() > 1 && a.charAt(0) == '0') || (b.length() > 1 && b.charAt(0) == '0')) continue;
            java.math.BigInteger x = new java.math.BigInteger(a), y = new java.math.BigInteger(b); int k = j; boolean ok = true, any = false;
            while (k < n) { java.math.BigInteger z = x.add(y); String zs = z.toString(); if (!s.startsWith(zs, k)) { ok = false; break; } k += zs.length(); x = y; y = z; any = true; }
            if (ok && any) return true;
        }
        return false;
    }
    static void p306() {
        String[] fixed = {"112358", "199100199", "1023", "101", "000", "0235813", "123", "1", "12", "11235813213455890144", "121474836472147483648", "19910011992"};
        for (String s : fixed) same(ref306(s), Layer3Problems.lc306AdditiveNumber(s), s);
        for (int t = 0; t < 500; t++) {
            String s;
            if (t % 2 == 0) { long a = rl(0, t % 4 == 0 ? 9 : 100000), b = rl(0, t % 4 == 0 ? 9 : 100000); StringBuilder sb = new StringBuilder().append(a).append(b); for (int k = ri(1, 4); k > 0; k--) { long c = a + b; sb.append(c); a = b; b = c; } s = sb.toString(); if (t % 6 == 0) { char[] ch = s.toCharArray(); ch[ri(0, ch.length - 1)] = (char) ('0' + ri(0, 9)); s = new String(ch); } }
            else s = rs(ri(1, 12), "0112");
            if (s.length() > 35) s = s.substring(0, 35);
            same(ref306(s), Layer3Problems.lc306AdditiveNumber(s), s);
        }
    }

    // 344 Reverse String: a new row filled from the back
    static void p344() {
        for (int t = 0; t < 400; t++) {
            char[] s = rs(ri(1, 25), "abcXYZ!").toCharArray(), e = new char[s.length]; for (int i = 0; i < s.length; i++) e[i] = s[s.length - 1 - i];
            char[] in = copy(s); Layer3Problems.lc344ReverseString(in); same(e, in, new String(s));
        }
    }

    // 404 Sum of Left Leaves: recursion that knows whether each node is a left child
    static long ref404(Layer2.TreeNode t, boolean left) { if (t == null) return 0; if (t.left == null && t.right == null) return left ? t.val : 0; return ref404(t.left, true) + ref404(t.right, false); }
    static void p404() {
        for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 25), -1000, 1000); same(ref404(r, false), Layer3Problems.lc404SumOfLeftLeaves(copyTree(r)), levels(r)); }
    }

    // ---- chunk 3: 25 problems, Layer3Problems.java from line 266 (problem 421) to problem 876
    // 421 Maximum XOR of Two Numbers in an Array: every pair
    static void p421() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 40), 0, 15); if (t % 3 != 0) for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt() & Integer.MAX_VALUE;
            long e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) e = Math.max(e, a[i] ^ a[j]);
            same(e, Layer3Problems.lc421MaximumXorOfTwoNumbersInAnArray(copy(a)), a);
        }
    }

    // 427 Construct Quad Tree: build the tree again by checking each square, then compare both trees written as text
    static String quad427(int[][] g, int r, int c, int s) {
        boolean one = true; for (int i = r; i < r + s; i++) for (int j = c; j < c + s; j++) if (g[i][j] != g[r][c]) one = false;
        if (one) return "L" + g[r][c];
        int h = s / 2; return "(" + quad427(g, r, c, h) + quad427(g, r, c + h, h) + quad427(g, r + h, c, h) + quad427(g, r + h, c + h, h) + ")";
    }
    static String show427(Layer3.QuadNode q) { if (q.leaf) return "L" + q.value; StringBuilder sb = new StringBuilder("("); for (Layer3.QuadNode k : q.kids) sb.append(show427(k)); return sb.append(")").toString(); }
    static void p427() {
        for (int t = 0; t < 300; t++) {
            int n = 1 << ri(0, 5); int[][] g = grid(n, n, 0, 1);
            if (t % 3 == 0) { int b = Math.max(1, n / 4); for (int r = 0; r < n; r += b) for (int c = 0; c < n; c += b) { int v = ri(0, 1); for (int i = r; i < r + b; i++) for (int j = c; j < c + b; j++) g[i][j] = v; } }
            same(quad427(g, 0, 0, n), show427(Layer3Problems.lc427ConstructQuadTree(copy(g))), g);
        }
    }

    // 448 Find All Numbers Disappeared in an Array: every value 1..n checked against the row
    static void p448() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30); int[] a = ia(n, 1, n);
            Set<Integer> s = new HashSet<>(list(a)); List<Integer> e = new ArrayList<>(); for (int v = 1; v <= n; v++) if (!s.contains(v)) e.add(v);
            same(e, sorted(Layer3Problems.lc448FindAllNumbersDisappearedInAnArray(copy(a))), a);
        }
    }

    // 496 Next Greater Element I: find each value in the long row and scan to its right
    static void p496() {
        for (int t = 0; t < 400; t++) {
            int[] b = distinct(ri(1, 20), 0, 40), a = Arrays.copyOf(perm(b.length), ri(1, b.length));
            for (int i = 0; i < a.length; i++) a[i] = b[a[i]];
            int[] e = new int[a.length];
            for (int i = 0; i < a.length; i++) { int j = 0; while (b[j] != a[i]) j++; e[i] = -1; for (int k = j + 1; k < b.length; k++) if (b[k] > a[i]) { e[i] = b[k]; break; } }
            same(e, Layer3Problems.lc496NextGreaterElementI(copy(a), copy(b)), a, b);
        }
    }

    // 535 Encode and Decode TinyURL: every address must come back from its code, and different addresses get different codes
    static void p535() {
        for (int t = 0; t < 100; t++) {
            Layer3Problems.lc535TinyUrl u = new Layer3Problems.lc535TinyUrl(); Map<String, String> codes = new HashMap<>();
            for (int k = 0; k < 50; k++) {
                String url = "https://x.example/" + rs(ri(1, 6), "ab/?=");
                String c = u.encode(url);
                check(!codes.containsKey(c) || codes.get(c).equals(url), "two addresses share a code", c);
                codes.put(c, url);
            }
            for (Map.Entry<String, String> e : codes.entrySet()) same(e.getValue(), u.decode(e.getKey()), e.getKey());
        }
    }

    // 576 Out of Boundary Paths: walk every sequence of moves and count those that leave
    static long walk576(int m, int n, int left, int r, int c) {
        if (r < 0 || r >= m || c < 0 || c >= n) return 1;
        if (left == 0) return 0;
        return walk576(m, n, left - 1, r + 1, c) + walk576(m, n, left - 1, r - 1, c) + walk576(m, n, left - 1, r, c + 1) + walk576(m, n, left - 1, r, c - 1);
    }
    static void p576() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 5), n = ri(1, 5), mv = ri(0, 8), r = ri(0, m - 1), c = ri(0, n - 1);
            same(walk576(m, n, mv, r, c), Layer3Problems.lc576OutOfBoundaryPaths(m, n, mv, r, c), m, n, mv, r, c);
        }
        same(914783380L, Layer3Problems.lc576OutOfBoundaryPaths(8, 50, 23, 5, 26), 8, 50, 23, 5, 26);   // a known answer past the modulus
    }

    // 581 Shortest Unsorted Continuous Subarray: compare with a sorted copy
    static void p581() {
        for (int t = 0; t < 500; t++) {
            int[] a = t % 3 == 0 ? sortedArr(ri(1, 20), -5, 5) : ia(ri(1, 20), -5, 5);
            if (t % 3 == 0 && a.length > 1) { int i = ri(0, a.length - 1), j = ri(0, a.length - 1); int x = a[i]; a[i] = a[j]; a[j] = x; }
            int[] s = sorted(a); int l = 0, r = a.length - 1;
            while (l < a.length && a[l] == s[l]) l++; while (r > l && a[r] == s[r]) r--;
            same(l == a.length ? 0 : r - l + 1, Layer3Problems.lc581ShortestUnsortedContinuousSubarray(copy(a)), a);
        }
    }

    // 587 Erect the Fence: a pair of trees with every tree on one side is a fence edge; every tree on that edge is on the fence
    static long cr587(int[] o, int[] a, int[] b) { return (long) (a[0] - o[0]) * (b[1] - o[1]) - (long) (a[1] - o[1]) * (b[0] - o[0]); }
    static void p587() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 14), sz = t % 4 == 0 ? 3 : 7; Set<String> used = new HashSet<>(); List<int[]> pts = new ArrayList<>();
            for (int tries = 0; pts.size() < n && tries < 500; tries++) { int[] p = t % 5 == 0 ? new int[]{ri(0, sz), 2} : new int[]{ri(0, sz), ri(0, sz)}; if (used.add(p[0] + "," + p[1])) pts.add(p); }
            int[][] tr = pts.toArray(new int[0][]);
            Set<String> e = new TreeSet<>();
            if (tr.length <= 2) for (int[] p : tr) e.add(p[0] + "," + p[1]);
            for (int i = 0; i < tr.length; i++) for (int j = 0; j < tr.length; j++) {
                if (i == j) continue; boolean pos = true, neg = true;
                for (int[] p : tr) { long c = cr587(tr[i], tr[j], p); if (c > 0) neg = false; if (c < 0) pos = false; }
                if (!pos && !neg) continue;
                for (int[] p : tr) if (cr587(tr[i], tr[j], p) == 0 && Math.min(tr[i][0], tr[j][0]) <= p[0] && p[0] <= Math.max(tr[i][0], tr[j][0]) && Math.min(tr[i][1], tr[j][1]) <= p[1] && p[1] <= Math.max(tr[i][1], tr[j][1])) e.add(p[0] + "," + p[1]);
            }
            List<String> got = new ArrayList<>(); for (int[] p : Layer3Problems.lc587ErectTheFence(copy(tr))) got.add(p[0] + "," + p[1]);
            same(new ArrayList<>(e), sorted(got), tr);
        }
    }

    // 609 Find Duplicate File in System: group by content with a map, keep groups of two or more
    static void p609() {
        for (int t = 0; t < 300; t++) {
            int nd = ri(1, 5); String[] paths = new String[nd]; Map<String, List<String>> by = new TreeMap<>();
            for (int d = 0; d < nd; d++) {
                String dir = "root/d" + d; StringBuilder sb = new StringBuilder(dir);
                for (int f = 0; f < ri(1, 4); f++) { String c = rs(ri(1, 2), "xy"); sb.append(' ').append("f").append(f).append(".txt(").append(c).append(')'); by.computeIfAbsent(c, k -> new ArrayList<>()).add(dir + "/f" + f + ".txt"); }
                paths[d] = sb.toString();
            }
            List<List<String>> e = new ArrayList<>(); for (List<String> g : by.values()) if (g.size() > 1) e.add(g);
            same(sortedStringLists(e, true), sortedStringLists(Layer3Problems.lc609FindDuplicateFileInSystem(copy(paths)), true), (Object) paths);
        }
    }

    // 622 Design Circular Queue: random operations against a list with a size limit
    static void p622() {
        for (int t = 0; t < 200; t++) {
            int k = ri(1, 6); Layer3Problems.lc622MyCircularQueue q = new Layer3Problems.lc622MyCircularQueue(k); List<Integer> ref = new ArrayList<>(); List<String> log = new ArrayList<>(); log.add("k " + k);
            for (int s = 0; s < 60; s++) {
                int op = ri(0, 5);
                if (op <= 1) { int x = ri(0, 99); log.add("en " + x); boolean e = ref.size() < k; if (e) ref.add(x); same(e, q.enQueue(x), log); }
                else if (op == 2) { log.add("de"); boolean e = !ref.isEmpty(); if (e) ref.remove(0); same(e, q.deQueue(), log); }
                else if (op == 3) { log.add("front"); same(ref.isEmpty() ? -1 : ref.get(0), q.front(), log); same(ref.isEmpty() ? -1 : ref.get(ref.size() - 1), q.rear(), log, "rear"); }
                else if (op == 4) { log.add("empty"); same(ref.isEmpty(), q.isEmpty(), log); }
                else { log.add("full"); same(ref.size() == k, q.isFull(), log); }
            }
        }
    }

    // 632 Smallest Range Covering Elements from K Lists: try every value as the low end; the high end is the furthest nearest value at or above it
    static void p632() {
        for (int t = 0; t < 400; t++) {
            int k = ri(1, 5); List<List<Integer>> ls = new ArrayList<>(); List<Integer> all = new ArrayList<>();
            for (int i = 0; i < k; i++) { List<Integer> l = list(sortedArr(ri(1, 6), -20, 20)); ls.add(l); all.addAll(l); }
            int[] best = null;
            for (int a : all) {
                long hi = Long.MIN_VALUE; boolean ok = true;
                for (List<Integer> l : ls) { Integer m = null; for (int v : l) if (v >= a) { m = v; break; } if (m == null) { ok = false; break; } hi = Math.max(hi, m); }
                if (!ok) continue;
                if (best == null || hi - a < best[1] - best[0] || (hi - a == best[1] - best[0] && a < best[0])) best = new int[]{a, (int) hi};
            }
            same(best, Layer3Problems.lc632SmallestRangeCoveringElementsFromKLists(ls), ls);
        }
    }

    // 643 Maximum Average Subarray I: sum every window of k directly
    static void p643() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 30), -10000, 10000); int k = ri(1, a.length);
            double best = -1e18; for (int i = 0; i + k <= a.length; i++) { long s = 0; for (int j = i; j < i + k; j++) s += a[j]; best = Math.max(best, (double) s / k); }
            same(best, Layer3Problems.lc643MaximumAverageSubarrayI(copy(a), k), a, k);
        }
    }

    // 646 Maximum Length of Pair Chain: longest chain by a quadratic table over pairs sorted by start
    static void p646() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[][] p = new int[n][]; for (int i = 0; i < n; i++) { int a = ri(-20, 20); p[i] = new int[]{a, a + ri(1, 10)}; }
            int[][] s = copy(p); Arrays.sort(s, (x, y) -> x[0] - y[0]); int[] best = new int[n]; int e = 0;
            for (int i = 0; i < n; i++) { best[i] = 1; for (int j = 0; j < i; j++) if (s[j][1] < s[i][0]) best[i] = Math.max(best[i], best[j] + 1); e = Math.max(e, best[i]); }
            same(e, Layer3Problems.lc646MaximumLengthOfPairChain(copy(p)), p);
        }
    }

    // 700 Search in a Binary Search Tree: look at every node for the value; the same node must come back
    static Layer2.TreeNode find700(Layer2.TreeNode t, int v) { if (t == null) return null; if (t.val == v) return t; Layer2.TreeNode l = find700(t.left, v); return l != null ? l : find700(t.right, v); }
    static void p700() {
        for (int t = 0; t < 400; t++) {
            int[] v = sorted(distinct(ri(1, 20), 1, 50)); Layer2.TreeNode r = rbst(v, 0, v.length - 1); int q = t % 2 == 0 ? v[ri(0, v.length - 1)] : ri(0, 51);
            Layer2.TreeNode got = Layer3Problems.lc700SearchInABinarySearchTree(r, q);
            check(got == find700(r, q), "tree", levels(r), "value", q, "got", got == null ? null : levels(got));
        }
    }

    // 701 Insert into a Binary Search Tree: the answer must be a search tree whose in-order values are the old ones plus the new one
    static void in701(Layer2.TreeNode t, List<Integer> out) { if (t == null) return; in701(t.left, out); out.add(t.val); in701(t.right, out); }
    static void p701() {
        for (int t = 0; t < 400; t++) {
            int[] v = sorted(distinct(ri(0, 20), 1, 50)); Layer2.TreeNode r = rbst(v, 0, v.length - 1); int x; do x = ri(0, 60); while (Arrays.binarySearch(v, x) >= 0);
            List<Integer> e = list(v); e.add(x); Collections.sort(e);
            List<Integer> got = new ArrayList<>(); Layer2.TreeNode before = copyTree(r); in701(Layer3Problems.lc701InsertIntoABinarySearchTree(r, x), got);
            same(e, got, levels(before), x);
        }
    }

    // 706 Design HashMap: random operations against java.util.HashMap
    static void p706() {
        for (int t = 0; t < 100; t++) {
            Layer3Problems.lc706MyHashMap m = new Layer3Problems.lc706MyHashMap(); Map<Integer, Integer> ref = new HashMap<>(); int range = t % 2 == 0 ? 20 : 1000000;
            for (int k = 0; k < 200; k++) {
                int key = ri(0, range), op = ri(0, 2);
                if (op == 0) { int v = ri(0, 1000000); m.put(key, v); ref.put(key, v); }
                else if (op == 1) same(ref.getOrDefault(key, -1), m.get(key), "get", key);
                else { m.remove(key); ref.remove(key); }
            }
            for (int key : ref.keySet()) same(ref.get(key), m.get(key), "final get", key);
        }
    }

    // 756 Pyramid Transition Matrix: try every row that could sit on the current one, down to one letter
    static boolean build756(String row, Set<String> ok) {
        if (row.length() == 1) return true;
        List<String> rows = new ArrayList<>(); rows.add("");
        for (int i = 0; i + 1 < row.length(); i++) { List<String> nx = new ArrayList<>(); for (String p : rows) for (char c = 'A'; c <= 'F'; c++) if (ok.contains("" + row.charAt(i) + row.charAt(i + 1) + c)) nx.add(p + c); rows = nx; }
        for (String r : rows) if (build756(r, ok)) return true;
        return false;
    }
    static void p756() {
        for (int t = 0; t < 300; t++) {
            String L = t % 2 == 0 ? "ABC" : "ABCDEF"; String b = rs(ri(2, 6), L); Set<String> ok = new TreeSet<>();
            for (int k = ri(0, t % 2 == 0 ? 14 : 40); k > 0; k--) ok.add(rs(3, L));
            same(build756(b, ok), Layer3Problems.lc756PyramidTransitionMatrix(b, new ArrayList<>(ok)), b, ok);
        }
    }

    // 794 Valid Tic-Tac-Toe State: every board reachable by playing from the empty board (play stops at a win), then all boards tested
    static boolean win794(char[] b, char p) { int[][] L = {{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}}; for (int[] l : L) if (b[l[0]] == p && b[l[1]] == p && b[l[2]] == p) return true; return false; }
    static void reach794(char[] b, char turn, Set<String> seen) {
        if (!seen.add(new String(b))) return;
        if (win794(b, 'X') || win794(b, 'O')) return;
        for (int i = 0; i < 9; i++) if (b[i] == ' ') { b[i] = turn; reach794(b, turn == 'X' ? 'O' : 'X', seen); b[i] = ' '; }
    }
    static void p794() {
        Set<String> reach = new HashSet<>(); reach794("         ".toCharArray(), 'X', reach);
        char[] cs = {' ', 'X', 'O'}; char[] b = new char[9];
        for (int code = 0; code < 19683; code++) {
            int c = code; for (int i = 0; i < 9; i++) { b[i] = cs[c % 3]; c /= 3; }
            String s = new String(b); String[] board = {s.substring(0, 3), s.substring(3, 6), s.substring(6, 9)};
            same(reach.contains(s), Layer3Problems.lc794ValidTicTacToeState(board), (Object) board);
        }
    }

    // 796 Rotate String: try every shift
    static void p796() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 10), "ab"), g = t % 2 == 0 ? (s.substring(ri(0, s.length() - 1)) + "") : rs(ri(1, 10), "ab");
            if (t % 2 == 0) { int k = ri(0, s.length() - 1); g = s.substring(k) + s.substring(0, k); if (t % 4 == 0) g = g + rs(0, 1, "a"); }
            boolean e = false; if (s.length() == g.length()) for (int k = 0; k < s.length(); k++) if ((s.substring(k) + s.substring(0, k)).equals(g)) e = true;
            same(e, Layer3Problems.lc796RotateString(s, g), s, g);
        }
    }

    // 801 Minimum Swaps To Make Sequences Increasing: every set of places to swap
    static void p801() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] a = new int[n], b = new int[n]; int x = ri(0, 5), y = ri(0, 5);
            for (int i = 0; i < n; i++) { x += ri(1, 3); y += ri(1, 3); a[i] = x; b[i] = y; }
            for (int i = 0; i < n; i++) if (rb()) { int z = a[i]; a[i] = b[i]; b[i] = z; }
            int e = Integer.MAX_VALUE;
            for (int m = 0; m < (1 << n); m++) {
                boolean ok = true; for (int i = 1; i < n && ok; i++) { int pa = (m >> (i - 1) & 1) == 1 ? b[i - 1] : a[i - 1], pb = (m >> (i - 1) & 1) == 1 ? a[i - 1] : b[i - 1], ca = (m >> i & 1) == 1 ? b[i] : a[i], cb = (m >> i & 1) == 1 ? a[i] : b[i]; if (pa >= ca || pb >= cb) ok = false; }
                if (ok) e = Math.min(e, Integer.bitCount(m));
            }
            same(e, Layer3Problems.lc801MinimumSwapsToMakeSequencesIncreasing(copy(a), copy(b)), a, b);
        }
    }

    // 804 Unique Morse Code Words: a set of the spellings
    static void p804() {
        String[] code = {".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..", ".---", "-.-", ".-..", "--", "-.", "---", ".--.", "--.-", ".-.", "...", "-", "..-", "...-", ".--", "-..-", "-.--", "--.."};
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 12), 1, 4, t % 2 == 0 ? "gzqmen" : "abcdefghijklmnopqrstuvwxyz"); Set<String> s = new HashSet<>();
            for (String x : w) { StringBuilder sb = new StringBuilder(); for (char c : x.toCharArray()) sb.append(code[c - 'a']); s.add(sb.toString()); }
            same(s.size(), Layer3Problems.lc804UniqueMorseCodeWords(copy(w)), (Object) w);
        }
    }

    // 814 Binary Tree Pruning: copy only the subtrees that hold a 1
    static boolean has814(Layer2.TreeNode t) { return t != null && (t.val == 1 || has814(t.left) || has814(t.right)); }
    static Layer2.TreeNode prune814(Layer2.TreeNode t) { if (!has814(t)) return null; return new Layer2.TreeNode(t.val, prune814(t.left), prune814(t.right)); }
    static void p814() {
        for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 25), 0, 1); same(levels(prune814(r)), levels(Layer3Problems.lc814BinaryTreePruning(copyTree(r))), levels(r)); }
    }

    // 871 Minimum Number of Refueling Stops: every set of stations, driven in order
    static void p871() {
        for (int t = 0; t < 400; t++) {
            int target = ri(1, 100), fuel = ri(1, 60), n = ri(0, 10); int[] pos = sorted(distinct(n, 1, Math.max(n, target - 1 > 0 ? target - 1 : 1)));
            int[][] st = new int[pos.length][]; for (int i = 0; i < pos.length; i++) st[i] = new int[]{pos[i], ri(1, 40)};
            int e = -1;
            for (int m = 0; m < (1 << st.length); m++) {
                long f = fuel, at = 0; boolean ok = true;
                for (int i = 0; i < st.length && ok; i++) if ((m >> i & 1) == 1) { f -= st[i][0] - at; at = st[i][0]; if (f < 0) ok = false; f += st[i][1]; }
                if (ok && f - (target - at) >= 0 && (e < 0 || Integer.bitCount(m) < e)) e = Integer.bitCount(m);
            }
            same(e, Layer3Problems.lc871MinimumNumberOfRefuelingStops(target, fuel, copy(st)), target, fuel, st);
        }
    }

    // 874 Walking Robot Simulation: step by step with a set of blocked cells
    static void p874() {
        for (int t = 0; t < 400; t++) {
            int[] cmd = new int[ri(1, 20)]; for (int i = 0; i < cmd.length; i++) cmd[i] = rb() ? ri(1, 9) : -ri(1, 2);
            int no = ri(0, 15); int[][] ob = new int[no][]; Set<Long> bl = new HashSet<>();
            for (int i = 0; i < no; i++) { ob[i] = new int[]{ri(-6, 6), ri(-6, 6)}; bl.add(ob[i][0] * 100000L + ob[i][1]); }
            int[] dx = {0, 1, 0, -1}, dy = {1, 0, -1, 0}; int x = 0, y = 0, d = 0; long best = 0;
            for (int c : cmd) {
                if (c == -1) d = (d + 1) % 4; else if (c == -2) d = (d + 3) % 4;
                else for (int s = 0; s < c; s++) { int nx = x + dx[d], ny = y + dy[d]; if (bl.contains(nx * 100000L + ny)) break; x = nx; y = ny; best = Math.max(best, (long) x * x + (long) y * y); }
            }
            same(best, Layer3Problems.lc874WalkingRobotSimulation(copy(cmd), copy(ob)), cmd, ob);
        }
    }

    // 876 Middle of the Linked List: the node at place n/2 counted from zero
    static void p876() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 30), -50, 50); Layer1.ListNode h = node(a), m = h; for (int i = 0; i < a.length / 2; i++) m = m.next;
            check(Layer3Problems.lc876MiddleOfTheLinkedList(h) == m, "input", a);
        }
    }

    // ---- chunk 4: 25 problems, Layer3Problems.java from line 550 (problem 890) to problem 1436
    // 890 Find and Replace Pattern: both letter maps built and checked for each word
    static boolean iso890(String a, String b) {
        if (a.length() != b.length()) return false; Map<Character, Character> f = new HashMap<>(), g = new HashMap<>();
        for (int i = 0; i < a.length(); i++) { char x = a.charAt(i), y = b.charAt(i); if (f.getOrDefault(x, y) != y || g.getOrDefault(y, x) != x) return false; f.put(x, y); g.put(y, x); }
        return true;
    }
    static void p890() {
        for (int t = 0; t < 400; t++) {
            String p = rs(ri(1, 5), "abc"); int len = p.length(); String[] w = rsa(ri(1, 10), len, len, t % 2 == 0 ? "xyz" : "xy");
            List<String> e = new ArrayList<>(); for (String x : w) if (iso890(x, p)) e.add(x);
            same(e, Layer3Problems.lc890FindAndReplacePattern(copy(w), p), w, p);
        }
    }

    // 912 Sort an Array: the library sort
    static void p912() {
        for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 60), t % 2 == 0 ? -5 : -50000, t % 2 == 0 ? 5 : 50000); same(sorted(a), Layer3Problems.lc912SortAnArray(copy(a)), a); }
    }

    // 915 Partition Array into Disjoint Intervals: try each cut from the left, comparing the two parts in full
    static void p915() {
        for (int t = 0; t < 500; t++) {
            int[] a; int e;
            do {
                a = ia(ri(2, 20), 0, 10); e = -1;
                for (int i = 1; i < a.length && e < 0; i++) { int mx = Integer.MIN_VALUE, mn = Integer.MAX_VALUE; for (int j = 0; j < i; j++) mx = Math.max(mx, a[j]); for (int j = i; j < a.length; j++) mn = Math.min(mn, a[j]); if (mx <= mn) e = i; }
            } while (e < 0);
            same(e, Layer3Problems.lc915PartitionArrayIntoDisjointIntervals(copy(a)), a);
        }
    }

    // 929 Unique Email Addresses: clean each local name by hand and count distinct results
    static void p929() {
        for (int t = 0; t < 400; t++) {
            String[] em = new String[ri(1, 10)];
            for (int i = 0; i < em.length; i++) em[i] = rs(1, "ab") + rs(ri(0, 5), "ab.+") + "@" + rs(ri(1, 2), "xy") + ".com";
            Set<String> s = new HashSet<>();
            for (String x : em) { int at = x.indexOf('@'); StringBuilder l = new StringBuilder(); for (char c : x.substring(0, at).toCharArray()) { if (c == '+') break; if (c != '.') l.append(c); } s.add(l + x.substring(at)); }
            same(s.size(), Layer3Problems.lc929UniqueEmailAddresses(copy(em)), (Object) em);
        }
    }

    // 949 Largest Time for Given Digits: every order of the four digits
    static void p949() {
        for (int t = 0; t < 600; t++) {
            int[] a = ia(4, 0, t % 3 == 0 ? 9 : 5); int best = -1;
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) for (int k = 0; k < 4; k++) for (int l = 0; l < 4; l++) {
                if (i == j || i == k || i == l || j == k || j == l || k == l) continue;
                int h = a[i] * 10 + a[j], m = a[k] * 10 + a[l]; if (h < 24 && m < 60) best = Math.max(best, h * 60 + m);
            }
            same(best < 0 ? "" : String.format("%02d:%02d", best / 60, best % 60), Layer3Problems.lc949LargestTimeForGivenDigits(copy(a)), a);
        }
    }

    // 966 Vowel Spellchecker: three linear scans of the word list in order of the rules
    static void p966() {
        for (int t = 0; t < 300; t++) {
            String[] wl = rsa(ri(1, 8), 1, 3, "aAeKkY"), q = rsa(ri(1, 8), 1, 3, "aAeEiKky");
            String[] e = new String[q.length];
            for (int k = 0; k < q.length; k++) {
                String r = null;
                for (String w : wl) if (w.equals(q[k])) { r = w; break; }
                if (r == null) for (String w : wl) if (w.equalsIgnoreCase(q[k])) { r = w; break; }
                if (r == null) for (String w : wl) { String a = w.toLowerCase().replaceAll("[aeiou]", "*"), b = q[k].toLowerCase().replaceAll("[aeiou]", "*"); if (a.equals(b)) { r = w; break; } }
                e[k] = r == null ? "" : r;
            }
            same(e, Layer3Problems.lc966VowelSpellchecker(copy(wl), copy(q)), wl, q);
        }
    }

    // 970 Powerful Integers: every power pair in long arithmetic, collected in a sorted set
    static void p970() {
        for (int t = 0; t < 400; t++) {
            int x = ri(1, t % 2 == 0 ? 3 : 100), y = ri(1, t % 2 == 0 ? 3 : 100), b = t % 5 == 0 ? ri(0, 1000000) : ri(0, 100);
            TreeSet<Integer> s = new TreeSet<>();
            for (long a = 1; a <= b; a *= x) { for (long c = 1; a + c <= b; c *= y) { s.add((int) (a + c)); if (y == 1) break; } if (x == 1) break; }
            same(new ArrayList<>(s), Layer3Problems.lc970PowerfulIntegers(x, y, b), x, y, b);
        }
    }

    // 980 Unique Paths III: count paths over (set of visited squares, square) with a table
    static void p980() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 4), c = ri(1, 4); if (r * c < 2) c = 2;
            int[][] g = grid(r, c, 0, 0); for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (ri(0, 4) == 0) g[i][j] = -1;
            int s = ri(0, r * c - 1), e; do e = ri(0, r * c - 1); while (e == s);
            g[s / c][s % c] = 1; g[e / c][e % c] = 2;
            int full = 0; for (int i = 0; i < r * c; i++) if (g[i / c][i % c] != -1) full |= 1 << i;
            long[][] ways = new long[1 << (r * c)][r * c]; ways[1 << s][s] = 1;
            for (int m = 0; m < (1 << (r * c)); m++) for (int v = 0; v < r * c; v++) {
                if (ways[m][v] == 0 || v == e) continue;
                int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] dd : d) { int y = v / c + dd[0], x = v % c + dd[1]; if (y < 0 || y >= r || x < 0 || x >= c) continue; int u = y * c + x; if (g[y][x] == -1 || (m >> u & 1) == 1) continue; ways[m | 1 << u][u] += ways[m][v]; }
            }
            same(ways[full][e], Layer3Problems.lc980UniquePathsIII(copy(g)), g);
        }
    }

    // 983 Minimum Cost For Tickets: at each uncovered travel day try each pass, recursively
    static long cost983(int[] d, int i, int[] c) {
        if (i == d.length) return 0;
        long best = Long.MAX_VALUE; int[] len = {1, 7, 30};
        for (int k = 0; k < 3; k++) { int j = i; while (j < d.length && d[j] < d[i] + len[k]) j++; best = Math.min(best, c[k] + cost983(d, j, c)); }
        return best;
    }
    static void p983() {
        for (int t = 0; t < 300; t++) {
            int[] d = sorted(distinct(ri(1, 10), 1, t % 2 == 0 ? 40 : 365)); int[] c = {ri(1, 20), ri(1, 60), ri(1, 150)};
            same(cost983(d, 0, c), Layer3Problems.lc983MinimumCostForTickets(copy(d), copy(c)), d, c);
        }
    }

    // 986 Interval List Intersections: intersect every pair, sort by start
    static int[][] disjoint986(int n) {
        List<int[]> l = new ArrayList<>(); int x = ri(0, 3);
        for (int i = 0; i < n; i++) { int a = x, b = a + ri(0, 4); l.add(new int[]{a, b}); x = b + ri(1, 4); }
        return l.toArray(new int[0][]);
    }
    static void p986() {
        for (int t = 0; t < 400; t++) {
            int[][] a = disjoint986(ri(0, 6)), b = disjoint986(ri(0, 6)); List<int[]> e = new ArrayList<>();
            for (int[] x : a) for (int[] y : b) { int lo = Math.max(x[0], y[0]), hi = Math.min(x[1], y[1]); if (lo <= hi) e.add(new int[]{lo, hi}); }
            e.sort((p, q) -> p[0] - q[0]);
            same(e.toArray(new int[0][]), Layer3Problems.lc986IntervalListIntersections(copy(a), copy(b)), a, b);
        }
    }

    // 1014 Best Sightseeing Pair: every pair i < j
    static void p1014() {
        for (int t = 0; t < 400; t++) {
            int[] v = ia(ri(2, 30), 1, t % 2 == 0 ? 10 : 1000); long e = Long.MIN_VALUE;
            for (int i = 0; i < v.length; i++) for (int j = i + 1; j < v.length; j++) e = Math.max(e, (long) v[i] + v[j] + i - j);
            same(e, Layer3Problems.lc1014BestSightseeingPair(copy(v)), v);
        }
    }

    // 1042 Flower Planting With No Adjacent: the answer must use flowers 1 to 4 with joined gardens different
    static void p1042() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[] deg = new int[n + 1]; Set<String> used = new HashSet<>(); List<int[]> ps = new ArrayList<>();
            for (int k = 0; k < 3 * n; k++) { int a = ri(1, n), b = ri(1, n); if (a == b || deg[a] >= 3 || deg[b] >= 3 || !used.add(Math.min(a, b) + "," + Math.max(a, b))) continue; deg[a]++; deg[b]++; ps.add(new int[]{a, b}); }
            int[][] p = ps.toArray(new int[0][]); int[] c = Layer3Problems.lc1042FlowerPlantingWithNoAdjacent(n, copy(p));
            boolean ok = c != null && c.length == n; if (ok) { for (int v : c) if (v < 1 || v > 4) ok = false; for (int[] e : p) if (c[e[0] - 1] == c[e[1] - 1]) ok = false; }
            check(ok, "n", n, "paths", p, "got", c);
        }
    }

    // 1043 Partition Array for Maximum Sum: every way of cutting the row
    static void p1043() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 0, 50); int k = ri(1, a.length); long e = 0;
            for (int m = 0; m < (1 << (a.length - 1)); m++) {
                long tot = 0; int st = 0; boolean ok = true;
                for (int i = 0; i < a.length; i++) if (i == a.length - 1 || (m >> i & 1) == 1) { if (i - st + 1 > k) { ok = false; break; } int mx = 0; for (int j = st; j <= i; j++) mx = Math.max(mx, a[j]); tot += (long) mx * (i - st + 1); st = i + 1; }
                if (ok) e = Math.max(e, tot);
            }
            same(e, Layer3Problems.lc1043PartitionArrayForMaximumSum(copy(a), k), a, k);
        }
    }

    // 1047 Remove All Adjacent Duplicates In String: delete the first equal pair until none is left
    static void p1047() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 25), t % 2 == 0 ? "ab" : "abc"), r = s;
            while (true) { int i = 0; while (i + 1 < r.length() && r.charAt(i) != r.charAt(i + 1)) i++; if (i + 1 >= r.length()) break; r = r.substring(0, i) + r.substring(i + 2); }
            same(r, Layer3Problems.lc1047RemoveAllAdjacentDuplicatesInString(s), s);
        }
    }

    // 1105 Filling Bookcase Shelves: every way of cutting the books into shelves
    static void p1105() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12), w = ri(1, 10); int[][] b = new int[n][]; for (int i = 0; i < n; i++) b[i] = new int[]{ri(1, w), ri(1, 10)};
            long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << (n - 1)); m++) {
                long h = 0; int st = 0; boolean ok = true;
                for (int i = 0; i < n; i++) if (i == n - 1 || (m >> i & 1) == 1) { int wid = 0, top = 0; for (int j = st; j <= i; j++) { wid += b[j][0]; top = Math.max(top, b[j][1]); } if (wid > w) { ok = false; break; } h += top; st = i + 1; }
                if (ok) e = Math.min(e, h);
            }
            same(e, Layer3Problems.lc1105FillingBookcaseShelves(copy(b), w), b, w);
        }
    }

    // 1206 Design Skiplist: random operations against a counted TreeMap (repeats allowed)
    static void p1206() {
        for (int t = 0; t < 100; t++) {
            Layer3Problems.lc1206Skiplist s = new Layer3Problems.lc1206Skiplist(); TreeMap<Integer, Integer> ref = new TreeMap<>(); List<String> log = new ArrayList<>();
            for (int k = 0; k < 150; k++) {
                int x = ri(0, t % 2 == 0 ? 10 : 200), op = ri(0, 2);
                if (op == 0) { s.add(x); ref.merge(x, 1, Integer::sum); log.add("add " + x); }
                else if (op == 1) { log.add("search " + x); same(ref.containsKey(x), s.search(x), log.size() > 20 ? log.subList(log.size() - 20, log.size()) : log); }
                else { log.add("erase " + x); boolean e = ref.containsKey(x); if (e) { if (ref.get(x) == 1) ref.remove(x); else ref.merge(x, -1, Integer::sum); } same(e, s.erase(x), log.size() > 20 ? log.subList(log.size() - 20, log.size()) : log); }
            }
        }
    }

    // 1226 The Dining Philosophers: five threads eat many meals; no two neighbours may eat at once and every meal must happen
    static void p1226() {
        for (int t = 0; t < 12; t++) {
            Layer3Problems.lc1226DiningPhilosophers table = new Layer3Problems.lc1226DiningPhilosophers();
            boolean[] eating = new boolean[5]; int[] meals = {0}; boolean[] clash = {false};
            Thread[] th = new Thread[5];
            for (int p = 0; p < 5; p++) {
                final int who = p;
                th[p] = new Thread(() -> {
                    try {
                        for (int m = 0; m < 200; m++) table.wantsToEat(who, () -> { }, () -> { }, () -> {
                            synchronized (eating) { if (eating[(who + 1) % 5] || eating[(who + 4) % 5]) clash[0] = true; eating[who] = true; meals[0]++; }
                            Thread.yield();
                            synchronized (eating) { eating[who] = false; }
                        }, () -> { }, () -> { });
                    } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                });
                th[p].setDaemon(true); th[p].start();
            }
            boolean done = true;
            for (Thread x : th) { try { x.join(10000); } catch (InterruptedException e) { } if (x.isAlive()) done = false; }
            check(done, "a philosopher waited forever (deadlock or starvation)");
            check(!clash[0], "two neighbours ate at once");
            synchronized (eating) { same(1000, meals[0], "meals"); }
        }
        try { same(250, Layer3Problems.lc1226Feast(50), "feast of 50"); } catch (InterruptedException e) { check(false, "interrupted"); }
    }

    // 1250 Check If It Is a Good Array: the gcd of all values by BigInteger
    static void p1250() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 10), 1, t % 2 == 0 ? 30 : 1000000000); if (t % 3 == 0) { int g = ri(2, 6); for (int i = 0; i < a.length; i++) a[i] = g * ri(1, 50); }
            java.math.BigInteger g = java.math.BigInteger.ZERO; for (int v : a) g = g.gcd(java.math.BigInteger.valueOf(v));
            same(g.equals(java.math.BigInteger.ONE), Layer3Problems.lc1250CheckIfItIsAGoodArray(copy(a)), a);
        }
    }

    // 1268 Search Suggestions System (the products are distinct): sort the products, filter by each prefix, keep the first three
    static void p1268() {
        for (int t = 0; t < 300; t++) {
            String[] p = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 12), 1, 5, "abc"))).toArray(new String[0]); String w = rs(ri(1, 5), "abcd"); String[] s = sorted(Arrays.asList(p)).toArray(new String[0]);
            List<List<String>> e = new ArrayList<>();
            for (int i = 1; i <= w.length(); i++) { List<String> l = new ArrayList<>(); for (String x : s) if (x.startsWith(w.substring(0, i)) && l.size() < 3) l.add(x); e.add(l); }
            same(e, Layer3Problems.lc1268SearchSuggestionsSystem(copy(p), w), p, w);
        }
    }

    // 1291 Sequential Digits: check the digits of every number in small ranges; the whole range has the 36 known ones
    static boolean seq1291(int v) { String s = String.valueOf(v); if (s.length() < 2) return false; for (int i = 1; i < s.length(); i++) if (s.charAt(i) != s.charAt(i - 1) + 1) return false; return true; }
    static void p1291() {
        for (int t = 0; t < 300; t++) {
            int lo = t % 3 == 0 ? ri(10, 2000) : ri(10, 999000000), hi = lo + ri(0, t % 3 == 0 ? 3000 : 200000);
            if (hi > 1000000000) hi = 1000000000;
            List<Integer> e = new ArrayList<>(); for (int v = lo; v <= hi; v++) if (seq1291(v)) e.add(v);
            same(e, Layer3Problems.lc1291SequentialDigits(lo, hi), lo, hi);
        }
        same(36, Layer3Problems.lc1291SequentialDigits(10, 1000000000).size(), "all");
    }

    // 1325 Delete Leaves With a Given Value: remove matching leaves pass after pass until nothing changes
    static Layer2.TreeNode once1325(Layer2.TreeNode t, int x, boolean[] ch) {
        if (t == null) return null;
        if (t.left == null && t.right == null && t.val == x) { ch[0] = true; return null; }
        t.left = once1325(t.left, x, ch); t.right = once1325(t.right, x, ch); return t;
    }
    static void p1325() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = rtree(ri(1, 20), 1, 3); int x = ri(1, 3); Layer2.TreeNode e = copyTree(r); boolean[] ch = {true};
            while (ch[0]) { ch[0] = false; e = once1325(e, x, ch); }
            same(levels(e), levels(Layer3Problems.lc1325DeleteLeavesWithAGivenValue(copyTree(r), x)), levels(r), x);
        }
    }

    // 1331 Rank Transform of an Array: one plus the number of distinct smaller values
    static void p1331() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(0, 25), t % 2 == 0 ? -5 : -1000000000, t % 2 == 0 ? 5 : 1000000000); Set<Integer> d = new HashSet<>(list(a));
            int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) { int r = 1; for (int v : d) if (v < a[i]) r++; e[i] = r; }
            same(e, Layer3Problems.lc1331RankTransformOfAnArray(copy(a)), a);
        }
    }

    // 1396 Design Underground System: keep every finished trip in a list and average them on demand
    static void p1396() {
        for (int t = 0; t < 100; t++) {
            Layer3Problems.lc1396UndergroundSystem u = new Layer3Problems.lc1396UndergroundSystem(); Map<Integer, Object[]> in = new HashMap<>(); List<Object[]> trips = new ArrayList<>(); int time = 0;
            String[] st = {"A", "B", "C", "Leyton"};
            for (int k = 0; k < 80; k++) {
                time += ri(1, 20); int id = ri(1, 6);
                if (!in.containsKey(id)) { String s = st[ri(0, 3)]; u.checkIn(id, s, time); in.put(id, new Object[]{s, time}); }
                else { String s = st[ri(0, 3)]; Object[] c = in.remove(id); u.checkOut(id, s, time); trips.add(new Object[]{c[0], s, time - (int) c[1]}); }
                if (!trips.isEmpty() && rb()) { Object[] any = trips.get(ri(0, trips.size() - 1)); double sum = 0; int n = 0; for (Object[] x : trips) if (x[0].equals(any[0]) && x[1].equals(any[1])) { sum += (int) x[2]; n++; } same(sum / n, u.getAverageTime((String) any[0], (String) any[1]), any[0], any[1]); }
            }
        }
    }

    // 1414 Find the Minimum Number of Fibonacci Numbers Whose Sum Is K: fewest coins by a table over all sums up to k
    static void p1414() {
        int top = 20000; int[] best = new int[top + 1]; List<Integer> fib = new ArrayList<>(Arrays.asList(1, 2)); while (fib.get(fib.size() - 1) + fib.get(fib.size() - 2) <= top) fib.add(fib.get(fib.size() - 1) + fib.get(fib.size() - 2));
        for (int v = 1; v <= top; v++) { best[v] = Integer.MAX_VALUE; for (int f : fib) if (f <= v) best[v] = Math.min(best[v], best[v - f] + 1); }
        for (int k = 1; k <= top; k++) same(best[k], Layer3Problems.lc1414FindTheMinimumNumberOfFibonacciNumbersWhoseSumIsK(k), k);
        same(1, Layer3Problems.lc1414FindTheMinimumNumberOfFibonacciNumbersWhoseSumIsK(701408733), 701408733);   // a Fibonacci number itself
        same(2, Layer3Problems.lc1414FindTheMinimumNumberOfFibonacciNumbersWhoseSumIsK(701408733 + 1), 701408734);
    }

    // 1436 Destination City: the end city that never appears as a start
    static void p1436() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 10); List<String> cities = new ArrayList<>(); for (int i = 0; i < n; i++) cities.add("c" + i); Collections.shuffle(cities, rnd);
            List<List<String>> paths = new ArrayList<>(); for (int i = 0; i + 1 < n; i++) paths.add(Arrays.asList(cities.get(i), cities.get(i + 1))); Collections.shuffle(paths, rnd);
            String e = null; for (List<String> p : paths) { boolean starts = false; for (List<String> q : paths) if (q.get(0).equals(p.get(1))) starts = true; if (!starts) e = p.get(1); }
            same(e, Layer3Problems.lc1436DestinationCity(paths), paths);
        }
    }

    // ---- chunk 5: 25 problems, Layer3Problems.java from line 861 (problem 1480) to problem 2965
    // 1480 Running Sum of 1d Array: add as you go
    static void p1480() {
        for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 30), -1000000, 1000000); long[] e = new long[a.length]; long s = 0; for (int i = 0; i < a.length; i++) { s += a[i]; e[i] = s; } same(e, Layer3Problems.lc1480RunningSumOf1dArray(copy(a)), a); }
    }

    // 1487 Making File Names Unique: a set of every name used; for a taken name count k up from 1
    static void p1487() {
        for (int t = 0; t < 400; t++) {
            String[] n = new String[ri(1, 15)]; for (int i = 0; i < n.length; i++) n[i] = rs(1, "ab") + (ri(0, 3) == 0 ? "(" + ri(1, 3) + ")" : "") + (ri(0, 5) == 0 ? "(1)" : "");
            Set<String> used = new HashSet<>(); String[] e = new String[n.length];
            for (int i = 0; i < n.length; i++) { String x = n[i]; if (used.contains(x)) { int k = 1; while (used.contains(x + "(" + k + ")")) k++; x = x + "(" + k + ")"; } used.add(x); e[i] = x; }
            same(e, Layer3Problems.lc1487MakingFileNamesUnique(copy(n)), (Object) n);
        }
    }

    // 1496 Path Crossing: a set of every point on the walk
    static void p1496() {
        for (int t = 0; t < 500; t++) {
            String p = rs(ri(1, 20), t % 2 == 0 ? "NESW" : "NNEE"); Set<String> s = new HashSet<>(); s.add("0,0"); int x = 0, y = 0; boolean e = false;
            for (char c : p.toCharArray()) { if (c == 'N') y++; else if (c == 'S') y--; else if (c == 'E') x++; else x--; if (!s.add(x + "," + y)) e = true; }
            same(e, Layer3Problems.lc1496PathCrossing(p), p);
        }
    }

    // 1640 Check Array Formation Through Concatenation: try every unused piece that fits at the current place
    static boolean form1640(int[] a, int at, int[][] ps, boolean[] used) {
        if (at == a.length) return true;
        for (int i = 0; i < ps.length; i++) {
            if (used[i] || at + ps[i].length > a.length) continue; boolean fit = true; for (int k = 0; k < ps[i].length; k++) if (a[at + k] != ps[i][k]) fit = false;
            if (fit) { used[i] = true; if (form1640(a, at + ps[i].length, ps, used)) return true; used[i] = false; }
        }
        return false;
    }
    static void p1640() {
        for (int t = 0; t < 500; t++) {
            int[] a = distinct(ri(1, 12), 1, 30); List<int[]> ps = new ArrayList<>(); int[] src = t % 2 == 0 ? a : distinct(a.length, 1, 30); src = copy(src); shuffle(src);
            for (int i = 0; i < src.length; ) { int l = ri(1, 3); ps.add(Arrays.copyOfRange(src, i, Math.min(src.length, i + l))); i += l; }
            if (t % 2 == 0) { ps.clear(); for (int i = 0; i < a.length; ) { int l = ri(1, 3); ps.add(Arrays.copyOfRange(a, i, Math.min(a.length, i + l))); i += l; } Collections.shuffle(ps, rnd); if (t % 4 == 0 && ps.get(0).length > 1) { int[] q = ps.get(0); int x = q[0]; q[0] = q[q.length - 1]; q[q.length - 1] = x; } }
            int[][] p = ps.toArray(new int[0][]);
            same(form1640(a, 0, p, new boolean[p.length]), Layer3Problems.lc1640CheckArrayFormationThroughConcatenation(copy(a), copy(p)), a, p);
        }
    }

    // 1642 Furthest Building You Can Reach: for each building, every choice of climbs to cover with ladders
    static void p1642() {
        for (int t = 0; t < 300; t++) {
            int[] h = ia(ri(1, 12), 1, 20); int br = ri(0, 20), ld = ri(0, 3); int e = 0;
            for (int i = 1; i < h.length; i++) {
                List<Integer> cl = new ArrayList<>(); for (int j = 1; j <= i; j++) if (h[j] > h[j - 1]) cl.add(h[j] - h[j - 1]);
                boolean ok = false;
                for (int m = 0; m < (1 << cl.size()) && !ok; m++) { if (Integer.bitCount(m) > ld) continue; long need = 0; for (int k = 0; k < cl.size(); k++) if ((m >> k & 1) == 0) need += cl.get(k); if (need <= br) ok = true; }
                if (ok) e = i; else break;
            }
            same(e, Layer3Problems.lc1642FurthestBuildingYouCanReach(copy(h), br, ld), h, br, ld);
        }
    }

    // 1646 Get Maximum in Generated Array: build the row by its rules
    static void p1646() {
        for (int n = 0; n <= 100; n++) { long[] a = new long[n + 2]; a[1] = 1; for (int i = 2; i <= n; i++) a[i] = i % 2 == 0 ? a[i / 2] : a[i / 2] + a[i / 2 + 1]; long e = 0; for (int i = 0; i <= n; i++) e = Math.max(e, a[i]); same(e, Layer3Problems.lc1646GetMaximumInGeneratedArray(n), n); }
    }

    // 1700 Number of Students Unable to Eat Lunch: run the queue until a whole round passes with nobody eating
    static void p1700() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 15); int[] s = ia(n, 0, 1), w = ia(n, 0, 1);
            ArrayDeque<Integer> q = new ArrayDeque<>(list(s)); int top = 0, since = 0;
            while (!q.isEmpty() && since < q.size()) { int x = q.poll(); if (x == w[top]) { top++; since = 0; } else { q.add(x); since++; } }
            same(q.size(), Layer3Problems.lc1700NumberOfStudentsUnableToEatLunch(copy(s), copy(w)), s, w);
        }
    }

    // 1798 Maximum Number of Consecutive Values You Can Make: every subset sum, then count up from 0
    static void p1798() {
        for (int t = 0; t < 400; t++) {
            int[] c = ia(ri(1, 12), 1, t % 2 == 0 ? 4 : 20); boolean[] can = new boolean[12 * 20 + 2]; can[0] = true;
            for (int v : c) for (int s = can.length - 1; s >= v; s--) if (can[s - v]) can[s] = true;
            int e = 0; while (can[e]) e++;
            same(e, Layer3Problems.lc1798MaximumNumberOfConsecutiveValuesYouCanMake(copy(c)), c);
        }
        int[] big = new int[40000]; Arrays.fill(big, 40000); big[0] = 1;   // 1 then many large coins: only 0 and 1 can be made
        same(2, Layer3Problems.lc1798MaximumNumberOfConsecutiveValuesYouCanMake(big), "1 and 39999 coins of 40000");
        Arrays.fill(big, 1); same(40001, Layer3Problems.lc1798MaximumNumberOfConsecutiveValuesYouCanMake(big), "40000 coins of 1");
    }

    // 1805 Number of Different Integers in a String: each digit run read as a BigInteger, put in a set
    static void p1805() {
        for (int t = 0; t < 500; t++) {
            String w = rs(ri(1, 30), t % 2 == 0 ? "a0b1" : "x00120"); if (t % 7 == 0) w = w + "0000000000000000000000000001" + rs(ri(0, 3), "a") + "1";
            Set<java.math.BigInteger> s = new HashSet<>(); java.util.regex.Matcher m = java.util.regex.Pattern.compile("[0-9]+").matcher(w); while (m.find()) s.add(new java.math.BigInteger(m.group()));
            same(s.size(), Layer3Problems.lc1805NumberOfDifferentIntegersInAString(w), w);
        }
    }

    // 1807 Evaluate the Bracket Pairs of a String: a regular expression replace using a map
    static void p1807() {
        for (int t = 0; t < 400; t++) {
            List<List<String>> kn = new ArrayList<>(); Map<String, String> m = new HashMap<>();
            for (String k : new LinkedHashSet<>(Arrays.asList(rsa(ri(0, 4), 1, 2, "ab")))) { String v = rs(ri(1, 3), "xyz"); kn.add(Arrays.asList(k, v)); m.put(k, v); }
            StringBuilder sb = new StringBuilder(); for (int i = ri(0, 5); i > 0; i--) sb.append(rs(ri(0, 2), "hi")).append('(').append(rs(ri(1, 2), "abc")).append(')');
            String s = sb.toString(); StringBuffer e = new StringBuffer(); java.util.regex.Matcher mm = java.util.regex.Pattern.compile("\\(([a-z]+)\\)").matcher(s);
            while (mm.find()) mm.appendReplacement(e, m.getOrDefault(mm.group(1), "?")); mm.appendTail(e);
            same(e.toString(), Layer3Problems.lc1807EvaluateTheBracketPairsOfAString(s, kn), s, kn);
        }
    }

    // 1849 Splitting a String Into Descending Consecutive Values: every way to cut, read as BigInteger
    static void p1849() {
        String[] known = {"1234", "050043", "9080701", "10009998", "200100", "0090089", "001"};
        boolean[] ans = {false, true, false, true, true, true, false};
        for (int i = 0; i < known.length; i++) same(ans[i], Layer3Problems.lc1849SplittingAStringIntoDescendingConsecutiveValues(known[i]), known[i]);
        for (int t = 0; t < 300; t++) {
            String s;
            if (t % 2 == 0) { long v = rl(1, t % 4 == 0 ? 20 : 100000000000L); StringBuilder sb = new StringBuilder(rs(ri(0, 2), "0")); for (int k = ri(2, 4); k > 0 && v >= 0; k--, v--) sb.append(rs(ri(0, 1), "0")).append(v); s = sb.toString(); if (s.length() > 14) s = s.substring(0, 14); }
            else s = rs(ri(1, 12), "0129");
            int n = s.length(); boolean e = false;
            if (n <= 20) for (int m = 1; m < (1 << (n - 1)) && !e; m++) {
                List<java.math.BigInteger> parts = new ArrayList<>(); int st = 0;
                for (int i = 0; i < n; i++) if (i == n - 1 || (m >> i & 1) == 1) { parts.add(new java.math.BigInteger(s.substring(st, i + 1))); st = i + 1; }
                boolean ok = true; for (int i = 1; i < parts.size(); i++) if (!parts.get(i - 1).subtract(parts.get(i)).equals(java.math.BigInteger.ONE)) ok = false;
                if (ok) e = true;
            }
            same(e, Layer3Problems.lc1849SplittingAStringIntoDescendingConsecutiveValues(s), s);
        }
    }

    // 1944 Number of Visible People in a Queue: for each pair, check everyone in between
    static void p1944() {
        for (int t = 0; t < 400; t++) {
            int[] h = distinct(ri(1, 25), 1, 100); int[] e = new int[h.length];
            for (int i = 0; i < h.length; i++) for (int j = i + 1; j < h.length; j++) { boolean ok = true; for (int k = i + 1; k < j; k++) if (h[k] >= Math.min(h[i], h[j])) ok = false; if (ok) e[i]++; }
            same(e, Layer3Problems.lc1944NumberOfVisiblePeopleInAQueue(copy(h)), h);
        }
    }

    // 2068 Check Whether Two Strings are Almost Equivalent: count each letter in both words
    static void p2068() {
        for (int t = 0; t < 500; t++) {
            String a = rs(ri(1, 15), "abc"), b = rs(a.length(), t % 2 == 0 ? "abc" : "abcd"); boolean e = true;
            for (char c = 'a'; c <= 'z'; c++) { int x = 0, y = 0; for (char d : a.toCharArray()) if (d == c) x++; for (char d : b.toCharArray()) if (d == c) y++; if (Math.abs(x - y) > 3) e = false; }
            same(e, Layer3Problems.lc2068CheckWhetherTwoStringsAreAlmostEquivalent(a, b), a, b);
        }
    }

    // 2108 Find First Palindromic String in the Array: compare each word with its reverse
    static void p2108() {
        for (int t = 0; t < 500; t++) {
            String[] w = rsa(ri(1, 8), 1, 4, "ab"); String e = ""; for (String x : w) if (new StringBuilder(x).reverse().toString().equals(x)) { e = x; break; }
            same(e, Layer3Problems.lc2108FindFirstPalindromicStringInTheArray(copy(w)), (Object) w);
        }
    }

    // 2149 Rearrange Array Elements by Sign: positives and negatives in two lists, then woven
    static void p2149() {
        for (int t = 0; t < 400; t++) {
            int h = ri(1, 12); int[] a = new int[2 * h]; for (int i = 0; i < h; i++) { a[i] = ri(1, 100); a[h + i] = -ri(1, 100); } shuffle(a);
            List<Integer> pos = new ArrayList<>(), neg = new ArrayList<>(); for (int v : a) (v > 0 ? pos : neg).add(v);
            int[] e = new int[2 * h]; for (int i = 0; i < h; i++) { e[2 * i] = pos.get(i); e[2 * i + 1] = neg.get(i); }
            same(e, Layer3Problems.lc2149RearrangeArrayElementsBySign(copy(a)), a);
        }
    }

    // 2154 Keep Multiplying Found Values by Two: a linear search each time
    static void p2154() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 16 : 1000); int o = ri(1, t % 2 == 0 ? 4 : 1000); if (t % 3 == 0) a[0] = o;
            long x = o; while (true) { boolean f = false; for (int v : a) if (v == x) f = true; if (!f) break; x *= 2; }
            same(x, Layer3Problems.lc2154KeepMultiplyingFoundValuesByTwo(copy(a), o), a, o);
        }
    }

    // 2265 Count Nodes Equal to Average of Subtree: sum and count each subtree by a separate walk
    static long sum2265(Layer2.TreeNode t) { return t == null ? 0 : t.val + sum2265(t.left) + sum2265(t.right); }
    static long cnt2265(Layer2.TreeNode t) { return t == null ? 0 : 1 + cnt2265(t.left) + cnt2265(t.right); }
    static int all2265(Layer2.TreeNode t) { return t == null ? 0 : (sum2265(t) / cnt2265(t) == t.val ? 1 : 0) + all2265(t.left) + all2265(t.right); }
    static void p2265() {
        for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 20), 0, t % 2 == 0 ? 3 : 1000); same(all2265(r), Layer3Problems.lc2265CountNodesEqualToAverageOfSubtree(copyTree(r)), levels(r)); }
    }

    // 2295 Replace Elements in an Array: find each old value by a scan and replace it
    static void p2295() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(1, 12), 1, 40); int[] cur = copy(a); Set<Integer> in = new HashSet<>(list(a)); int[][] ops = new int[ri(0, 10)][];
            for (int k = 0; k < ops.length; k++) { int from = cur[ri(0, cur.length - 1)], to; do to = ri(1, 40); while (in.contains(to)); ops[k] = new int[]{from, to}; in.remove(from); in.add(to); for (int i = 0; i < cur.length; i++) if (cur[i] == from) cur[i] = to; }
            same(cur, Layer3Problems.lc2295ReplaceElementsInAnArray(copy(a), copy(ops)), a, ops);
        }
    }

    // 2296 Design a Text Editor: a StringBuilder and a cursor place
    static void p2296() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc2296TextEditor ed = new Layer3Problems.lc2296TextEditor(); StringBuilder sb = new StringBuilder(); int cur = 0; List<String> log = new ArrayList<>();
            for (int k = 0; k < 60; k++) {
                int op = ri(0, 3), x = ri(1, 15);
                if (op == 0) { String s = rs(ri(1, 5), "abc"); sb.insert(cur, s); cur += s.length(); ed.addText(s); log.add("add " + s); }
                else if (op == 1) { int d = Math.min(x, cur); sb.delete(cur - d, cur); cur -= d; log.add("del " + x); same(d, ed.deleteText(x), log); }
                else if (op == 2) { cur = Math.max(0, cur - x); log.add("left " + x); same(sb.substring(Math.max(0, cur - 10), cur), ed.cursorLeft(x), log); }
                else { cur = Math.min(sb.length(), cur + x); log.add("right " + x); same(sb.substring(Math.max(0, cur - 10), cur), ed.cursorRight(x), log); }
                if (log.size() > 12) log.remove(0);
            }
        }
    }

    // 2331 Evaluate Boolean Binary Tree: a random full tree, evaluated by recursion
    static Layer2.TreeNode bool2331(int depth) { if (depth == 0 || rnd.nextInt(3) == 0) return new Layer2.TreeNode(ri(0, 1)); return new Layer2.TreeNode(ri(2, 3), bool2331(depth - 1), bool2331(depth - 1)); }
    static boolean ev2331(Layer2.TreeNode t) { if (t.left == null) return t.val == 1; return t.val == 2 ? ev2331(t.left) | ev2331(t.right) : ev2331(t.left) & ev2331(t.right); }
    static void p2331() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = bool2331(ri(0, 5)); same(ev2331(r), Layer3Problems.lc2331EvaluateBooleanBinaryTree(copyTree(r)), levels(r)); } }

    // 2363 Merge Similar Items: a sorted map of value to total weight
    static void p2363() {
        for (int t = 0; t < 400; t++) {
            int[][][] its = new int[2][][]; TreeMap<Integer, Integer> m = new TreeMap<>();
            for (int s = 0; s < 2; s++) { int[] v = distinct(ri(1, 8), 1, 12); its[s] = new int[v.length][]; for (int i = 0; i < v.length; i++) { its[s][i] = new int[]{v[i], ri(1, 1000)}; m.merge(v[i], its[s][i][1], Integer::sum); } }
            List<List<Integer>> e = new ArrayList<>(); for (Map.Entry<Integer, Integer> x : m.entrySet()) e.add(Arrays.asList(x.getKey(), x.getValue()));
            same(e, Layer3Problems.lc2363MergeSimilarItems(copy(its[0]), copy(its[1])), its[0], its[1]);
        }
    }

    // 2882 Drop Duplicate Rows: keep a row when no earlier row has its email
    static void p2882() {
        for (int t = 0; t < 400; t++) {
            String[][] c = new String[ri(0, 10)][]; for (int i = 0; i < c.length; i++) c[i] = new String[]{String.valueOf(i + 1), rs(3, "nm"), rs(1, "abc") + "@x.com"};
            List<String[]> e = new ArrayList<>(); for (int i = 0; i < c.length; i++) { boolean dup = false; for (int j = 0; j < i; j++) if (c[j][2].equals(c[i][2])) dup = true; if (!dup) e.add(c[i]); }
            same(e, Layer3Problems.lc2882DropDuplicateRows(c), (Object) c);
        }
    }

    // 2909 Minimum Sum of Mountain Triplets II: every triple
    static void p2909() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(3, 25), 1, t % 2 == 0 ? 5 : 100000000); long e = -1;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] < a[j] && a[k] < a[j]) { long s = (long) a[i] + a[j] + a[k]; if (e < 0 || s < e) e = s; }
            same(e, Layer3Problems.lc2909MinimumSumOfMountainTripletsII(copy(a)), a);
        }
    }

    // 2952 Minimum Number of Coins to be Added: for k = 0, 1, 2 ... try every multiset of k added coins and check every amount by subset sums
    static boolean covers2952(List<Integer> coins, int target) {
        boolean[] can = new boolean[target + 1]; can[0] = true;
        for (int c : coins) for (int s = target; s >= c; s--) if (can[s - c]) can[s] = true;
        for (int v = 1; v <= target; v++) if (!can[v]) return false; return true;
    }
    static boolean tryAdd2952(List<Integer> coins, int k, int from, int target) {
        if (k == 0) return covers2952(coins, target);
        for (int v = from; v <= target; v++) { coins.add(v); boolean ok = tryAdd2952(coins, k - 1, v, target); coins.remove(coins.size() - 1); if (ok) return true; }
        return false;
    }
    static void p2952() {
        for (int t = 0; t < 300; t++) {
            int target = ri(1, 14); int[] c = ia(ri(1, 6), 1, 14); int e = 0;
            while (!tryAdd2952(new ArrayList<>(list(c)), e, 1, target)) e++;
            same(e, Layer3Problems.lc2952MinimumNumberOfCoinsToBeAdded(copy(c), target), c, target);
        }
    }

    // 2965 Find Missing and Repeated Values: count every value of 1..n*n
    static void p2965() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 7); int[] v = new int[n * n]; for (int i = 0; i < v.length; i++) v[i] = i + 1; int miss = ri(1, n * n), twice; do twice = ri(1, n * n); while (twice == miss);
            v[miss - 1] = twice; shuffle(v); int[][] g = new int[n][n]; for (int i = 0; i < v.length; i++) g[i / n][i % n] = v[i];
            int[] cnt = new int[n * n + 1]; for (int x : v) cnt[x]++; int a = 0, b = 0; for (int x = 1; x <= n * n; x++) { if (cnt[x] == 2) a = x; if (cnt[x] == 0) b = x; }
            same(new int[]{a, b}, Layer3Problems.lc2965FindMissingAndRepeatedValues(copy(g)), g);
        }
    }

    // ---- chunk 6: 25 problems, Layer3Problems.java from line 1124 (problem 3289) to problem 541
    // 3289 The Two Sneaky Numbers of Digitville: count each value
    static void p3289() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 30); int a = ri(0, n - 1), b; do b = ri(0, n - 1); while (b == a);
            int[] v = new int[n + 2]; for (int i = 0; i < n; i++) v[i] = i; v[n] = a; v[n + 1] = b; shuffle(v);
            int[] c = new int[n]; for (int x : v) c[x]++; List<Integer> e = new ArrayList<>(); for (int x = 0; x < n; x++) if (c[x] == 2) e.add(x);
            same(e, Layer3Problems.lc3289TheTwoSneakyNumbersOfDigitville(copy(v)), v);
        }
    }

    // 19 Remove Nth Node From End of List: drop place size-n from the values
    static void p19() {
        for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 30), 0, 100); int n = ri(1, a.length); List<Integer> e = list(a); e.remove(a.length - n); same(e, vals(Layer3Problems.lc19RemoveNthNodeFromEndOfList(node(a), n)), a, n); }
    }

    // 27 Remove Element: the count of other values, and the front must hold exactly those values
    static void p27() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(0, 25), 0, 4), in = copy(a); int v = ri(0, 5);
            List<Integer> e = new ArrayList<>(); for (int x : a) if (x != v) e.add(x);
            int k = Layer3Problems.lc27RemoveElement(in, v); same(e.size(), k, a, v);
            if (k == e.size()) same(sorted(e), sorted(list(Arrays.copyOf(in, k))), a, v);
        }
    }

    // 57 Insert Interval: add it, then join overlapping or touching pairs until stable, sorted by start
    static void p57() {
        for (int t = 0; t < 500; t++) {
            List<int[]> l = new ArrayList<>(); int x = ri(0, 3); for (int i = ri(0, 6); i > 0; i--) { int a = x, b = a + ri(0, 4); l.add(new int[]{a, b}); x = b + ri(1, 4); }
            int p = ri(0, x + 2), q = p + ri(0, 10); int[][] iv = l.toArray(new int[0][]);
            List<int[]> cur = new ArrayList<>(); for (int[] y : iv) cur.add(y.clone()); cur.add(new int[]{p, q});
            boolean ch = true; while (ch) { ch = false; outer: for (int i = 0; i < cur.size(); i++) for (int j = i + 1; j < cur.size(); j++) { int[] a = cur.get(i), b = cur.get(j); if (a[0] <= b[1] && b[0] <= a[1]) { a[0] = Math.min(a[0], b[0]); a[1] = Math.max(a[1], b[1]); cur.remove(j); ch = true; break outer; } } }
            cur.sort((u, w) -> u[0] - w[0]);
            same(cur.toArray(new int[0][]), Layer3Problems.lc57InsertInterval(copy(iv), new int[]{p, q}), iv, new int[]{p, q});
        }
    }

    // 59 Spiral Matrix II: walk the spiral, turning at the edge or a filled cell
    static void p59() {
        for (int n = 1; n <= 20; n++) {
            int[][] g = new int[n][n]; int y = 0, x = 0, d = 0; int[] dr = {0, 1, 0, -1}, dc = {1, 0, -1, 0};
            for (int k = 1; k <= n * n; k++) { g[y][x] = k; int ny = y + dr[d], nx = x + dc[d]; if (ny < 0 || ny >= n || nx < 0 || nx >= n || g[ny][nx] != 0) { d = (d + 1) % 4; ny = y + dr[d]; nx = x + dc[d]; } y = ny; x = nx; }
            same(g, Layer3Problems.lc59SpiralMatrixII(n), n);
        }
    }

    // 80 Remove Duplicates from Sorted Array II: each value kept at most twice, in order
    static void p80() {
        for (int t = 0; t < 500; t++) {
            int[] a = sortedArr(ri(1, 30), -4, 4), in = copy(a); List<Integer> e = new ArrayList<>(); Map<Integer, Integer> c = new HashMap<>();
            for (int x : a) if (c.merge(x, 1, Integer::sum) <= 2) e.add(x);
            int k = Layer3Problems.lc80RemoveDuplicatesFromSortedArrayII(in); same(e.size(), k, a); if (k == e.size()) same(e, list(Arrays.copyOf(in, k)), a);
        }
    }

    // 82 Remove Duplicates from Sorted List II: keep only values seen exactly once
    static void p82() {
        for (int t = 0; t < 500; t++) {
            int[] a = sortedArr(ri(0, 25), -5, 5); Map<Integer, Integer> c = new HashMap<>(); for (int x : a) c.merge(x, 1, Integer::sum);
            List<Integer> e = new ArrayList<>(); for (int x : a) if (c.get(x) == 1) e.add(x);
            same(e, vals(Layer3Problems.lc82RemoveDuplicatesFromSortedListII(node(a))), a);
        }
    }

    // 107 Binary Tree Level Order Traversal II: levels by depth recursion, then reversed
    static void p107() {
        for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtree(ri(0, 30), -50, 50); List<List<Integer>> e = new ArrayList<>(); lv102(r, 0, e); Collections.reverse(e); same(e, Layer3Problems.lc107BinaryTreeLevelOrderTraversalII(copyTree(r)), levels(r)); }
    }

    // 110 Balanced Binary Tree: check every node with a separately computed height
    static int h110(Layer2.TreeNode t) { return t == null ? 0 : 1 + Math.max(h110(t.left), h110(t.right)); }
    static boolean bal110(Layer2.TreeNode t) { return t == null || (Math.abs(h110(t.left) - h110(t.right)) <= 1 && bal110(t.left) && bal110(t.right)); }
    static void p110() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(0, 20), 0, 9); same(bal110(r), Layer3Problems.lc110BalancedBinaryTree(copyTree(r)), levels(r)); } }

    // 216 Combination Sum III: every subset of 1..9 with k members and sum n
    static void p216() {
        for (int k = 1; k <= 9; k++) for (int n = 1; n <= 60; n++) {
            List<List<Integer>> e = new ArrayList<>(); for (int m = 0; m < 512; m++) { if (Integer.bitCount(m) != k) continue; int s = 0; List<Integer> l = new ArrayList<>(); for (int i = 0; i < 9; i++) if ((m >> i & 1) == 1) { s += i + 1; l.add(i + 1); } if (s == n) e.add(l); }
            same(sortedLists(e, true), sortedLists(Layer3Problems.lc216CombinationSumIII(k, n), true), k, n);
        }
    }

    // 219 Contains Duplicate II: every pair within k places
    static void p219() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 25), 0, t % 2 == 0 ? 5 : 30); int k = ri(0, 8); boolean e = false;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j <= Math.min(a.length - 1, i + k); j++) if (a[i] == a[j]) e = true;
            same(e, Layer3Problems.lc219ContainsDuplicateII(copy(a), k), a, k);
        }
    }

    // 260 Single Number III: count each value, the two lone ones sorted
    static void p260() {
        for (int t = 0; t < 500; t++) {
            int[] d = t % 4 == 0 ? new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE, ri(-5, 5)} : distinct(ri(2, 12), -1000, 1000); List<Integer> v = new ArrayList<>();
            for (int i = 0; i < d.length; i++) { v.add(d[i]); if (i >= 2) v.add(d[i]); }
            int[] a = arr(v); shuffle(a); int[] e = sorted(new int[]{d[0], d[1]});
            same(e, Layer3Problems.lc260SingleNumberIII(copy(a)), a);
        }
    }

    // 345 Reverse Vowels of a String: two fingers from the ends, swapping vowels
    static void p345() {
        for (int t = 0; t < 500; t++) {
            char[] s = rs(ri(1, 20), "aEbcIoU.x ").toCharArray(); String in = new String(s); String V = "aeiouAEIOU";
            for (int i = 0, j = s.length - 1; i < j; ) { if (V.indexOf(s[i]) < 0) i++; else if (V.indexOf(s[j]) < 0) j--; else { char c = s[i]; s[i] = s[j]; s[j] = c; i++; j--; } }
            same(new String(s), Layer3Problems.lc345ReverseVowelsOfAString(in), in);
        }
    }

    // 350 Intersection of Two Arrays II: each value as many times as the smaller count (order free)
    static void p350() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 15), 0, 6), b = ia(ri(1, 15), 0, 6); List<Integer> e = new ArrayList<>();
            for (int v = 0; v <= 6; v++) { int x = 0, y = 0; for (int q : a) if (q == v) x++; for (int q : b) if (q == v) y++; for (int i = 0; i < Math.min(x, y); i++) e.add(v); }
            same(e, sorted(Layer3Problems.lc350IntersectionOfTwoArraysII(copy(a), copy(b))), a, b);
        }
    }

    // 372 Super Pow: BigInteger power with the exponent read from the digits
    static void p372() {
        for (int t = 0; t < 500; t++) {
            long a = t % 3 == 0 ? rl(1, 5000) : rl(1, Integer.MAX_VALUE); int[] d = ia(ri(1, 30), 0, 9); if (d.length > 1 && d[0] == 0) d[0] = ri(1, 9);
            StringBuilder sb = new StringBuilder(); for (int x : d) sb.append(x);
            same(java.math.BigInteger.valueOf(a).modPow(new java.math.BigInteger(sb.toString()), java.math.BigInteger.valueOf(1337)).longValue(), Layer3Problems.lc372SuperPow(a, copy(d)), a, d);
        }
    }

    // 383 Ransom Note: take each note letter out of a list of the magazine letters
    static void p383() {
        for (int t = 0; t < 500; t++) {
            String n = rs(ri(1, 10), "abc"), m = rs(ri(1, 15), "abcd"); List<Character> l = new ArrayList<>(); for (char c : m.toCharArray()) l.add(c);
            boolean e = true; for (char c : n.toCharArray()) if (!l.remove((Character) c)) e = false;
            same(e, Layer3Problems.lc383RansomNote(n, m), n, m);
        }
    }

    // 423 Reconstruct Original Digits from English: random digits written as words, letters shuffled; the sorted digits must come back
    static void p423() {
        String[] w = {"zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine"};
        for (int t = 0; t < 500; t++) {
            int[] d = sorted(ia(ri(1, 15), 0, 9)); StringBuilder sb = new StringBuilder(), e = new StringBuilder(); for (int x : d) { sb.append(w[x]); e.append(x); }
            List<Character> cs = new ArrayList<>(); for (char c : sb.toString().toCharArray()) cs.add(c); Collections.shuffle(cs, rnd); StringBuilder s = new StringBuilder(); for (char c : cs) s.append(c);
            same(e.toString(), Layer3Problems.lc423ReconstructOriginalDigitsFromEnglish(s.toString()), s.toString());
        }
    }

    // 442 Find All Duplicates in an Array: count each value
    static void p442() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 30); List<Integer> v = new ArrayList<>(); for (int x = 1; x <= n && v.size() < n; x++) { int c = ri(0, 2); for (int i = 0; i < c && v.size() < n; i++) v.add(x); }
            while (v.size() < n) { int x = ri(1, n); if (Collections.frequency(v, x) == 0) v.add(x); else if (Collections.frequency(v, x) == 1) v.add(x); }
            int[] a = arr(v); shuffle(a); List<Integer> e = new ArrayList<>(); for (int x = 1; x <= n; x++) if (Collections.frequency(v, x) == 2) e.add(x);
            same(e, Layer3Problems.lc442FindAllDuplicatesInAnArray(copy(a)), a);
        }
    }

    // 445 Add Two Numbers II: BigInteger sum, digits highest first
    static void p445() {
        for (int t = 0; t < 400; t++) {
            java.math.BigInteger a = t < 10 ? java.math.BigInteger.valueOf(ri(0, 9)) : new java.math.BigInteger(ri(1, 60), rnd), b = t % 5 == 0 ? java.math.BigInteger.ZERO : new java.math.BigInteger(ri(1, 60), rnd);
            int[] da = a.toString().chars().map(c -> c - '0').toArray(), db = b.toString().chars().map(c -> c - '0').toArray(), de = a.add(b).toString().chars().map(c -> c - '0').toArray();
            same(de, vals(Layer3Problems.lc445AddTwoNumbersII(node(da), node(db))), da, db);
        }
    }

    // 459 Repeated Substring Pattern: try every proper divisor length
    static void p459() {
        for (int t = 0; t < 500; t++) {
            String s = t % 2 == 0 ? String.join("", Collections.nCopies(ri(1, 5), rs(ri(1, 4), "ab"))) : rs(ri(1, 12), "ab"); if (t % 6 == 0) s = s + rs(1, "ab");
            boolean e = false; for (int L = 1; L < s.length(); L++) if (s.length() % L == 0 && String.join("", Collections.nCopies(s.length() / L, s.substring(0, L))).equals(s)) e = true;
            same(e, Layer3Problems.lc459RepeatedSubstringPattern(s), s);
        }
    }

    // 503 Next Greater Element II: scan round from each place
    static void p503() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 25), -5, 5); int n = a.length; int[] e = new int[n];
            for (int i = 0; i < n; i++) { e[i] = -1; for (int k = 1; k < n; k++) if (a[(i + k) % n] > a[i]) { e[i] = a[(i + k) % n]; break; } }
            same(e, Layer3Problems.lc503NextGreaterElementII(copy(a)), a);
        }
    }

    // 513 Find Bottom Left Tree Value: the first value met at the greatest depth, left side first
    static int[] deep513;
    static void walk513(Layer2.TreeNode t, int d) { if (t == null) return; if (d > deep513[0]) { deep513[0] = d; deep513[1] = t.val; } walk513(t.left, d + 1); walk513(t.right, d + 1); }
    static void p513() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 30), -100, 100); deep513 = new int[]{-1, 0}; walk513(r, 0); same(deep513[1], Layer3Problems.lc513FindBottomLeftTreeValue(copyTree(r)), levels(r)); } }

    // 515 Find Largest Value in Each Tree Row: the depth recursion, keeping the largest
    static void p515() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = rtree(ri(0, 30), -100, 100);
            if (t % 3 == 0) { List<Layer2.TreeNode> all = new ArrayList<>(); ArrayDeque<Layer2.TreeNode> q = new ArrayDeque<>(); if (r != null) q.add(r); while (!q.isEmpty()) { Layer2.TreeNode x = q.poll(); x.val = rnd.nextInt(); if (x.left != null) q.add(x.left); if (x.right != null) q.add(x.right); } }
            List<List<Integer>> lv = new ArrayList<>(); lv102(r, 0, lv); List<Long> e = new ArrayList<>(); for (List<Integer> l : lv) e.add((long) Collections.max(l));
            same(e, Layer3Problems.lc515FindLargestValueInEachTreeRow(copyTree(r)), levels(r));
        }
    }

    // 538 Convert BST to Greater Tree: each node gets the sum of all values not smaller than its own
    static void all538(Layer2.TreeNode t, List<Integer> out) { if (t == null) return; out.add(t.val); all538(t.left, out); all538(t.right, out); }
    static void set538(Layer2.TreeNode t, List<Integer> all) { if (t == null) return; int s = 0; for (int v : all) if (v >= t.val) s += v; set538(t.left, all); set538(t.right, all); t.val = s; }
    static void p538() {
        for (int t = 0; t < 400; t++) {
            int[] v = sorted(distinct(ri(0, 25), -100, 100)); Layer2.TreeNode r = rbst(v, 0, v.length - 1), e = copyTree(r); List<Integer> all = new ArrayList<>(); all538(e, all); set538(e, all);
            same(levels(e), levels(Layer3Problems.lc538ConvertBstToGreaterTree(copyTree(r))), levels(r));
        }
    }

    // 541 Reverse String II: swap inside each first-k part by hand
    static void p541() {
        for (int t = 0; t < 500; t++) {
            char[] s = rs(ri(1, 30), "abcdef").toCharArray(); String in = new String(s); int k = ri(1, 10);
            for (int st = 0; st < s.length; st += 2 * k) for (int i = st, j = Math.min(st + k, s.length) - 1; i < j; i++, j--) { char c = s[i]; s[i] = s[j]; s[j] = c; }
            same(new String(s), Layer3Problems.lc541ReverseStringII(in, k), in, k);
        }
    }

    // ---- chunk 7: 25 problems, Layer3Problems.java from line 1376 (problem 563) to problem 993
    // 563 Binary Tree Tilt: each node's subtree sums by separate walks
    static void p563() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = rtree(ri(0, 25), -1000, 1000); long[] e = {0};
            preorder(r, n -> e[0] += Math.abs(sum2265(n.left) - sum2265(n.right)));
            same(e[0], Layer3Problems.lc563BinaryTreeTilt(copyTree(r)), levels(r));
        }
    }
    static void preorder(Layer2.TreeNode t, Consumer<Layer2.TreeNode> f) { if (t == null) return; f.accept(t); preorder(t.left, f); preorder(t.right, f); }

    // 575 Distribute Candies: the smaller of the kinds and half the count
    static void p575() { for (int t = 0; t < 500; t++) { int[] a = ia(2 * ri(1, 15), -5, t % 2 == 0 ? 5 : 100); same(Math.min(new HashSet<>(list(a)).size(), a.length / 2), Layer3Problems.lc575DistributeCandies(copy(a)), a); } }

    // 623 Add One Row to Tree: rebuild the tree by recursion with the depth counted down
    static Layer2.TreeNode add623(Layer2.TreeNode t, int v, int d, boolean left) {
        if (d == 1) return left ? new Layer2.TreeNode(v, t, null) : new Layer2.TreeNode(v, null, t);
        if (t == null) return null;
        return new Layer2.TreeNode(t.val, add623(t.left, v, d - 1, true), add623(t.right, v, d - 1, false));
    }
    static void p623() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = rtree(ri(1, 20), -50, 50); int v = ri(-100, 100), d = ri(1, h110(r) + 1);
            same(levels(add623(r, v, d, true)), levels(Layer3Problems.lc623AddOneRowToTree(copyTree(r), v, d)), levels(r), v, d);
        }
    }

    // 637 Average of Levels in Binary Tree: levels by depth recursion, averaged in double
    static void p637() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 30), -1000, 1000); List<List<Integer>> lv = new ArrayList<>(); lv102(r, 0, lv);
            List<Double> e = new ArrayList<>(); for (List<Integer> l : lv) { double s = 0; for (int x : l) s += x; e.add(s / l.size()); }
            same(e, Layer3Problems.lc637AverageOfLevelsInBinaryTree(copyTree(r)), levels(r));
        }
    }

    // 645 Set Mismatch: count each value of 1..n
    static void p645() {
        for (int t = 0; t < 500; t++) {
            int n = ri(2, 30); int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = i + 1; int m = ri(1, n), d; do d = ri(1, n); while (d == m); a[m - 1] = d; shuffle(a);
            int[] c = new int[n + 1]; for (int x : a) c[x]++; int tw = 0, mi = 0; for (int x = 1; x <= n; x++) { if (c[x] == 2) tw = x; if (c[x] == 0) mi = x; }
            same(new int[]{tw, mi}, Layer3Problems.lc645SetMismatch(copy(a)), a);
        }
    }

    // 655 Print Binary Tree: place each node by recursion on its column range
    static void put655(Layer2.TreeNode t, int r, int lo, int hi, String[][] g) { if (t == null) return; int m = (lo + hi) / 2; g[r][m] = String.valueOf(t.val); put655(t.left, r + 1, lo, m - 1, g); put655(t.right, r + 1, m + 1, hi, g); }
    static void p655() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 15), -9, 99); int h = h110(r), w = (1 << h) - 1; String[][] g = new String[h][w]; for (String[] row : g) Arrays.fill(row, "");
            put655(r, 0, 0, w - 1, g); List<List<String>> e = new ArrayList<>(); for (String[] row : g) e.add(Arrays.asList(row));
            same(e, Layer3Problems.lc655PrintBinaryTree(copyTree(r)), levels(r));
        }
    }

    // 671 Second Minimum Node In a Binary Tree: every value collected, the second smallest distinct one
    static Layer2.TreeNode tree671(int depth) { if (depth == 0 || rnd.nextInt(3) == 0) return new Layer2.TreeNode(ri(1, 6)); Layer2.TreeNode l = tree671(depth - 1), r = tree671(depth - 1); return new Layer2.TreeNode(Math.min(l.val, r.val), l, r); }
    static void p671() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = tree671(ri(0, 4)); if (t % 9 == 0) { r = new Layer2.TreeNode(Integer.MAX_VALUE - 1, new Layer2.TreeNode(Integer.MAX_VALUE), new Layer2.TreeNode(Integer.MAX_VALUE - 1)); }
            TreeSet<Integer> s = new TreeSet<>(); preorder(r, n -> s.add(n.val));
            same(s.size() < 2 ? -1L : (long) s.higher(s.first()), Layer3Problems.lc671SecondMinimumNodeInABinaryTree(copyTree(r)), levels(r));
        }
    }

    // 680 Valid Palindrome II: try deleting each letter (and none)
    static boolean pal680(String s) { return new StringBuilder(s).reverse().toString().equals(s); }
    static void p680() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 14), t % 2 == 0 ? "ab" : "abc"); if (t % 3 == 0) { String h = rs(ri(1, 6), "abc"); s = h + rs(ri(0, 1), "abc") + new StringBuilder(h).reverse(); int k = ri(0, s.length()); s = s.substring(0, k) + rs(1, "abc") + s.substring(k); }
            boolean e = pal680(s); for (int i = 0; i < s.length() && !e; i++) if (pal680(s.substring(0, i) + s.substring(i + 1))) e = true;
            same(e, Layer3Problems.lc680ValidPalindromeII(s), s);
        }
    }

    // 748 Shortest Completing Word: check each word by removing plate letters one by one; first shortest wins
    static void p748() {
        for (int t = 0; t < 400; t++) {
            String plate = rs(ri(1, 7), "aB1 2sS"); String[] w = rsa(ri(1, 8), 1, 8, "absxy");
            List<Character> need = new ArrayList<>(); for (char c : plate.toCharArray()) if (Character.isLetter(c)) need.add(Character.toLowerCase(c));
            String e = null;
            for (String x : w) { List<Character> have = new ArrayList<>(); for (char c : x.toCharArray()) have.add(c); boolean ok = true; for (char c : need) if (!have.remove((Character) c)) ok = false; if (ok && (e == null || x.length() < e.length())) e = x; }
            if (e == null) { StringBuilder sb = new StringBuilder(); for (char c : need) sb.append(c); w[ri(0, w.length - 1)] = sb + "x"; t--; continue; }
            same(e, Layer3Problems.lc748ShortestCompletingWord(plate, copy(w)), plate, w);
        }
    }

    // 757 Set Intersection Size At Least Two: every set of points 0..11, the smallest that hits each interval twice
    static void p757() {
        for (int t = 0; t < 300; t++) {
            int[][] iv = new int[ri(1, 6)][]; for (int i = 0; i < iv.length; i++) { int a = ri(0, 10); iv[i] = new int[]{a, ri(a + 1, 11)}; }
            int e = Integer.MAX_VALUE;
            for (int m = 0; m < (1 << 12); m++) { if (Integer.bitCount(m) >= e) continue; boolean ok = true; for (int[] x : iv) { int c = 0; for (int p = x[0]; p <= x[1]; p++) if ((m >> p & 1) == 1) c++; if (c < 2) { ok = false; break; } } if (ok) e = Integer.bitCount(m); }
            same(e, Layer3Problems.lc757SetIntersectionSizeAtLeastTwo(copy(iv)), iv);
        }
    }

    // 783 Minimum Distance Between BST Nodes: every pair of values
    static void p783() {
        for (int t = 0; t < 500; t++) {
            int[] v = sorted(distinct(ri(2, 25), 0, t % 2 == 0 ? 60 : 100000)); Layer2.TreeNode r = rbst(v, 0, v.length - 1); long e = Long.MAX_VALUE;
            for (int i = 0; i < v.length; i++) for (int j = i + 1; j < v.length; j++) e = Math.min(e, Math.abs(v[i] - v[j]));
            same(e, Layer3Problems.lc783MinimumDistanceBetweenBstNodes(r), levels(r));
        }
    }

    // 821 Shortest Distance to a Character: for each place, look at every copy
    static void p821() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 25), "abe"); char c = 'e'; if (s.indexOf('e') < 0) s = s + "e";
            int[] e = new int[s.length()]; for (int i = 0; i < s.length(); i++) { e[i] = Integer.MAX_VALUE; for (int j = 0; j < s.length(); j++) if (s.charAt(j) == c) e[i] = Math.min(e[i], Math.abs(i - j)); }
            same(e, Layer3Problems.lc821ShortestDistanceToACharacter(s, c), s);
        }
    }

    // 852 Peak Index in a Mountain Array: the place of the largest value
    static void p852() {
        for (int t = 0; t < 500; t++) {
            int n = ri(3, 30), p = ri(1, n - 2); int[] a = new int[n]; a[p] = 1000000; for (int i = p - 1; i >= 0; i--) a[i] = a[i + 1] - ri(1, 50); for (int i = p + 1; i < n; i++) a[i] = a[i - 1] - ri(1, 50);
            same(p, Layer3Problems.lc852PeakIndexInAMountainArray(copy(a)), a);
        }
    }

    // 869 Reordered Power of 2: every reordering of the digits without a leading zero, tested for one set bit
    static boolean any869(char[] d, int k, boolean[] used, long cur) {
        if (k == d.length) return cur > 0 && (cur & (cur - 1)) == 0;
        for (int i = 0; i < d.length; i++) if (!used[i] && !(k == 0 && d[i] == '0')) { used[i] = true; boolean ok = any869(d, k + 1, used, cur * 10 + (d[i] - '0')); used[i] = false; if (ok) return true; }
        return false;
    }
    static void p869() {
        for (int n = 1; n <= 3000; n++) same(any869(String.valueOf(n).toCharArray(), 0, new boolean[String.valueOf(n).length()], 0), Layer3Problems.lc869ReorderedPowerOf2(n), n);
        for (int t = 0; t < 300; t++) {
            int n = t % 2 == 0 ? ri(1, 9999999) : (int) Math.min(1000000000, 1L << ri(10, 29)); if (t % 2 == 1) { char[] c = String.valueOf(n).toCharArray(); for (int i = c.length - 1; i > 0; i--) { int j = rnd.nextInt(i + 1); char x = c[i]; c[i] = c[j]; c[j] = x; } if (c[0] != '0') n = Integer.parseInt(new String(c)); }
            if (String.valueOf(n).length() > 8) continue;
            same(any869(String.valueOf(n).toCharArray(), 0, new boolean[String.valueOf(n).length()], 0), Layer3Problems.lc869ReorderedPowerOf2(n), n);
        }
        same(true, Layer3Problems.lc869ReorderedPowerOf2(285163970), "a reordering of 536870912");
    }

    // 884 Uncommon Words from Two Sentences: count each word across both
    static void p884() {
        for (int t = 0; t < 400; t++) {
            String a = String.join(" ", rsa(ri(1, 6), 1, 2, "ab")), b = String.join(" ", rsa(ri(1, 6), 1, 2, "abc"));
            Map<String, Integer> c = new HashMap<>(); for (String w : (a + " " + b).split(" ")) c.merge(w, 1, Integer::sum);
            List<String> e = new ArrayList<>(); for (Map.Entry<String, Integer> x : c.entrySet()) if (x.getValue() == 1) e.add(x.getKey());
            same(sorted(e), sorted(Layer3Problems.lc884UncommonWordsFromTwoSentences(a, b)), a, b);
        }
    }

    // 885 Spiral Matrix III: walk legs of 1, 1, 2, 2, ... turning right, keeping cells inside the grid
    static void p885() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 8), C = ri(1, 8), r = ri(0, R - 1), c = ri(0, C - 1); List<int[]> e = new ArrayList<>(); e.add(new int[]{r, c});
            int[] dr = {0, 1, 0, -1}, dc = {1, 0, -1, 0}; int d = 0, len = 1, y = r, x = c;
            while (e.size() < R * C) { for (int k = 0; k < 2; k++) { for (int s = 0; s < len; s++) { y += dr[d]; x += dc[d]; if (y >= 0 && y < R && x >= 0 && x < C) e.add(new int[]{y, x}); } d = (d + 1) % 4; } len++; }
            List<int[]> got = Layer3Problems.lc885SpiralMatrixIII(R, C, r, c);
            same(e.subList(0, R * C), got, R, C, r, c);
        }
    }

    // 916 Word Subsets: check each word against each word of the second list by counting letters
    static void p916() {
        for (int t = 0; t < 400; t++) {
            String[] A = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 8), 1, 6, "abc"))).toArray(new String[0]), B = rsa(ri(1, 4), 1, 3, "abc"); List<String> e = new ArrayList<>();
            for (String a : A) { boolean ok = true; for (String b : B) for (char ch = 'a'; ch <= 'c'; ch++) { final char cc = ch; if (b.chars().filter(x -> x == cc).count() > a.chars().filter(x -> x == cc).count()) ok = false; } if (ok) e.add(a); }
            same(e, Layer3Problems.lc916WordSubsets(copy(A), copy(B)), A, B);
        }
    }

    // 917 Reverse Only Letters: two fingers from the ends, swapping letters
    static void p917() {
        for (int t = 0; t < 500; t++) {
            char[] s = rs(ri(1, 20), "aB-=c7Z!").toCharArray(); String in = new String(s);
            for (int i = 0, j = s.length - 1; i < j; ) { if (!Character.isLetter(s[i])) i++; else if (!Character.isLetter(s[j])) j--; else { char c = s[i]; s[i] = s[j]; s[j] = c; i++; j--; } }
            same(new String(s), Layer3Problems.lc917ReverseOnlyLetters(in), in);
        }
    }

    // 918 Maximum Sum Circular Subarray: every start and every length up to n
    static void p918() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 25), t % 4 == 0 ? -30 : -30, t % 4 == 0 ? -1 : 30); long e = Long.MIN_VALUE; int n = a.length;
            for (int i = 0; i < n; i++) { long s = 0; for (int L = 1; L <= n; L++) { s += a[(i + L - 1) % n]; e = Math.max(e, s); } }
            same(e, Layer3Problems.lc918MaximumSumCircularSubarray(copy(a)), a);
        }
    }

    // 948 Bag of Tokens: search every order of plays (face up or face down) over the unused tokens
    static int best948(int[] tk, int mask, long power, int score, Map<String, Integer> memo) {
        String key = mask + "," + power + "," + score; Integer m = memo.get(key); if (m != null) return m;
        int best = score;
        for (int i = 0; i < tk.length; i++) if ((mask >> i & 1) == 0) {
            if (power >= tk[i]) best = Math.max(best, best948(tk, mask | 1 << i, power - tk[i], score + 1, memo));
            if (score >= 1) best = Math.max(best, best948(tk, mask | 1 << i, power + tk[i], score - 1, memo));
        }
        memo.put(key, best); return best;
    }
    static void p948() {
        for (int t = 0; t < 300; t++) { int[] tk = ia(ri(0, 7), 1, 20); int p = ri(0, 30); same(best948(tk, 0, p, 0, new HashMap<>()), Layer3Problems.lc948BagOfTokens(copy(tk), p), tk, p); }
    }

    // 951 Flip Equivalent Binary Trees: each tree written with its children's texts in sorted order
    static String canon951(Layer2.TreeNode t) { if (t == null) return "#"; String a = canon951(t.left), b = canon951(t.right); return "(" + t.val + " " + (a.compareTo(b) < 0 ? a + b : b + a) + ")"; }
    static Layer2.TreeNode flip951(Layer2.TreeNode t) { if (t == null) return null; Layer2.TreeNode l = flip951(t.left), r = flip951(t.right); return rb() ? new Layer2.TreeNode(t.val, r, l) : new Layer2.TreeNode(t.val, l, r); }
    static void p951() {
        for (int t = 0; t < 500; t++) {
            int[] vals = distinct(20, 0, 99); Layer2.TreeNode a = rtree(ri(0, 12), 0, 0); int[] k = {0}; preorder(a, n -> n.val = vals[k[0]++]);
            Layer2.TreeNode b = t % 2 == 0 ? flip951(a) : rtree(ri(0, 4), 0, 3); if (t % 6 == 0 && b != null) b.val = (b.val + 1) % 100;
            same(canon951(a).equals(canon951(b)), Layer3Problems.lc951FlipEquivalentBinaryTrees(copyTree(a), copyTree(b)), levels(a), levels(b));
        }
    }

    // 958 Check Completeness of a Binary Tree: number the nodes as in a heap; complete when the largest number equals the count
    static long maxIdx958(Layer2.TreeNode t, long i) { return t == null ? 0 : Math.max(i, Math.max(maxIdx958(t.left, 2 * i), maxIdx958(t.right, 2 * i + 1))); }
    static void p958() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r;
            if (t % 2 == 0) { int n = ri(1, 20); Integer[] lv = new Integer[n]; for (int i = 0; i < n; i++) lv[i] = i; if (t % 4 == 0 && n > 2) lv[ri(1, n - 1)] = null; r = Layer2.tree(lv); }
            else r = rtree(ri(1, 12), 0, 9);
            same(maxIdx958(r, 1) == cnt2265(r), Layer3Problems.lc958CheckCompletenessOfABinaryTree(copyTree(r)), levels(r));
        }
    }

    // 961 N-Repeated Element in Size 2N Array: count each value
    static void p961() {
        for (int t = 0; t < 500; t++) {
            int n = ri(2, 15); int[] d = distinct(n + 1, 0, 10000); int[] a = new int[2 * n]; for (int i = 0; i < n; i++) { a[i] = d[0]; a[n + i] = d[i + 1]; } shuffle(a);
            same(d[0], Layer3Problems.lc961NRepeatedElementInSize2NArray(copy(a)), a);
        }
    }

    // 971 Flip Binary Tree To Match Preorder Traversal: try every set of nodes to flip; the answer must be a smallest set that works, or [-1]
    static void pre971(Layer2.TreeNode t, Set<Integer> flip, List<Integer> out) { if (t == null) return; out.add(t.val); if (flip.contains(t.val)) { pre971(t.right, flip, out); pre971(t.left, flip, out); } else { pre971(t.left, flip, out); pre971(t.right, flip, out); } }
    static void p971() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); Layer2.TreeNode r = rtree(n, 0, 0); int[] k = {0}; preorder(r, x -> x.val = ++k[0]);
            List<Integer> nodes = new ArrayList<>(); preorder(r, x -> nodes.add(x.val));
            Set<Integer> fl = new HashSet<>(); for (int x : nodes) if (rb()) fl.add(x); List<Integer> vl = new ArrayList<>(); pre971(r, fl, vl);
            int[] voyage = arr(vl); if (t % 4 == 0) shuffle(voyage);
            int best = -1;
            for (int m = 0; m < (1 << n); m++) { Set<Integer> f = new HashSet<>(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) f.add(nodes.get(i)); List<Integer> o = new ArrayList<>(); pre971(r, f, o); if (o.equals(list(voyage)) && (best < 0 || f.size() < best)) best = f.size(); }
            List<Integer> got = Layer3Problems.lc971FlipBinaryTreeToMatchPreorderTraversal(copyTree(r), copy(voyage));
            if (best < 0) same(Collections.singletonList(-1), got, levels(r), voyage);
            else { List<Integer> o = new ArrayList<>(); pre971(r, new HashSet<>(got), o); check(got.size() == best && o.equals(list(voyage)), "tree", levels(r), "voyage", voyage, "fewest", best, "got", got); }
        }
    }

    // 993 Cousins in Binary Tree: depth and parent of each value by recursion
    static void dp993(Layer2.TreeNode t, int d, int parent, Map<Integer, int[]> m) { if (t == null) return; m.put(t.val, new int[]{d, parent}); dp993(t.left, d + 1, t.val, m); dp993(t.right, d + 1, t.val, m); }
    static void p993() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = rtree(ri(2, 20), 0, 0); int[] k = {0}; preorder(r, x -> x.val = ++k[0]); int x = ri(1, k[0]), y; do y = ri(1, k[0]); while (y == x);
            Map<Integer, int[]> m = new HashMap<>(); dp993(r, 0, -1, m);
            same(m.get(x)[0] == m.get(y)[0] && m.get(x)[1] != m.get(y)[1], Layer3Problems.lc993CousinsInBinaryTree(copyTree(r), x, y), levels(r), x, y);
        }
    }

    // ---- chunk 8: 25 problems, Layer3Problems.java from line 1666 (problem 1005) to problem 1424
    // 1005 Maximize Sum Of Array After K Negations: every sequence of k flips
    static long best1005(int[] a, int k) { if (k == 0) { long s = 0; for (int v : a) s += v; return s; } long b = Long.MIN_VALUE; for (int i = 0; i < a.length; i++) { a[i] = -a[i]; b = Math.max(b, best1005(a, k - 1)); a[i] = -a[i]; } return b; }
    static void p1005() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 6), -10, 10); int k = ri(1, 6); same(best1005(copy(a), k), Layer3Problems.lc1005MaximizeSumOfArrayAfterKNegations(copy(a), k), a, k); } }

    // 1013 Partition Array Into Three Parts With Equal Sum: every pair of cuts
    static void p1013() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(3, 15), -3, 3); boolean e = false;
            for (int i = 1; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { long x = 0, y = 0, z = 0; for (int q = 0; q < a.length; q++) if (q < i) x += a[q]; else if (q < j) y += a[q]; else z += a[q]; if (x == y && y == z) e = true; }
            same(e, Layer3Problems.lc1013PartitionArrayIntoThreePartsWithEqualSum(copy(a)), a);
        }
    }

    // 1023 Camelcase Matching: recursion that may skip a lowercase query letter or match the next pattern letter
    static boolean cm1023(String q, int i, String p, int j) { if (i == q.length()) return j == p.length(); boolean ok = false; if (j < p.length() && q.charAt(i) == p.charAt(j)) ok = cm1023(q, i + 1, p, j + 1); if (!ok && Character.isLowerCase(q.charAt(i))) ok = cm1023(q, i + 1, p, j); return ok; }
    static void p1023() {
        for (int t = 0; t < 300; t++) {
            String p = rs(ri(1, 4), "FBab"); String[] q = rsa(ri(1, 6), 1, 8, "FBabc");
            List<Boolean> e = new ArrayList<>(); for (String x : q) e.add(cm1023(x, 0, p, 0));
            same(e, Layer3Problems.lc1023CamelcaseMatching(copy(q), p), q, p);
        }
    }

    // 1028 Recover a Tree From Preorder Traversal: a random tree (a lone child on the left) written with dashes; the same tree must come back
    static Layer2.TreeNode leftTree1028(int n) { if (n == 0) return null; int l = ri(0, n - 1); Layer2.TreeNode a = leftTree1028(l), b = leftTree1028(n - 1 - l); if (a == null) { a = b; b = null; } return new Layer2.TreeNode(ri(1, 1000000000), a, b); }
    static void dash1028(Layer2.TreeNode t, int d, StringBuilder sb) { if (t == null) return; for (int i = 0; i < d; i++) sb.append('-'); sb.append(t.val); dash1028(t.left, d + 1, sb); dash1028(t.right, d + 1, sb); }
    static void p1028() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = leftTree1028(ri(1, 25)); StringBuilder sb = new StringBuilder(); dash1028(r, 0, sb); same(levels(r), levels(Layer3Problems.lc1028RecoverATreeFromPreorderTraversal(sb.toString())), sb.toString()); } }

    // 1052 Grumpy Bookstore Owner: every calm stretch, totals counted directly
    static void p1052() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 20); int[] c = ia(n, 0, 1000), g = ia(n, 0, 1); int m = ri(1, n); long e = 0;
            for (int s = 0; s + m <= n; s++) { long tot = 0; for (int i = 0; i < n; i++) if (g[i] == 0 || (i >= s && i < s + m)) tot += c[i]; e = Math.max(e, tot); }
            same(e, Layer3Problems.lc1052GrumpyBookstoreOwner(copy(c), copy(g), m), c, g, m);
        }
    }

    // 1072 Flip Columns For Maximum Number of Equal Rows: every set of columns to flip
    static void p1072() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 8), c = ri(1, 8); int[][] g = grid(r, c, 0, 1); if (t % 2 == 0) for (int i = 1; i < r; i++) if (rb()) { g[i] = g[0].clone(); if (rb()) for (int j = 0; j < c; j++) g[i][j] ^= 1; }
            int e = 0; for (int m = 0; m < (1 << c); m++) { int cnt = 0; for (int[] row : g) { boolean allSame = true; for (int j = 1; j < c; j++) if ((row[j] ^ (m >> j & 1)) != (row[0] ^ (m & 1))) allSame = false; if (allSame) cnt++; } e = Math.max(e, cnt); }
            same(e, Layer3Problems.lc1072FlipColumnsForMaximumNumberOfEqualRows(copy(g)), g);
        }
    }

    // 1073 Adding Two Negabinary Numbers: read both as ordinary numbers, add, write back in base minus two
    static long from1073(int[] d) { long v = 0; for (int x : d) v = v * -2 + x; return v; }
    static int[] to1073(long v) { if (v == 0) return new int[]{0}; List<Integer> l = new ArrayList<>(); while (v != 0) { long r = Math.floorMod(v, 2); l.add((int) r); v = (v - r) / -2; } Collections.reverse(l); return arr(l); }
    static void p1073() {
        for (int t = 0; t < 500; t++) {
            long x = rl(t % 3 == 0 ? 0 : -100000, t % 3 == 0 ? 20 : 100000), y = rl(t % 3 == 0 ? 0 : -100000, t % 3 == 0 ? 20 : 100000); int[] a = to1073(x), b = to1073(y);
            same(to1073(from1073(a) + from1073(b)), Layer3Problems.lc1073AddingTwoNegabinaryNumbers(copy(a), copy(b)), a, b);
        }
    }

    // 1130 Minimum Cost Tree From Leaf Values: the cubic table over every range and every split
    static void p1130() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 12), 1, 15); int n = a.length; long[][] c = new long[n][n]; int[][] mx = new int[n][n];
            for (int i = 0; i < n; i++) { mx[i][i] = a[i]; for (int j = i + 1; j < n; j++) mx[i][j] = Math.max(mx[i][j - 1], a[j]); }
            for (int len = 2; len <= n; len++) for (int i = 0; i + len - 1 < n; i++) { int j = i + len - 1; c[i][j] = Long.MAX_VALUE; for (int k = i; k < j; k++) c[i][j] = Math.min(c[i][j], c[i][k] + c[k + 1][j] + (long) mx[i][k] * mx[k + 1][j]); }
            same(c[0][n - 1], Layer3Problems.lc1130MinimumCostTreeFromLeafValues(copy(a)), a);
        }
    }

    // 1160 Find Words That Can Be Formed by Characters: take letters out of a list for each word
    static void p1160() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 8), 1, 5, "abc"); String ch = rs(ri(1, 10), "abcd"); long e = 0;
            for (String x : w) { List<Character> l = new ArrayList<>(); for (char c : ch.toCharArray()) l.add(c); boolean ok = true; for (char c : x.toCharArray()) if (!l.remove((Character) c)) ok = false; if (ok) e += x.length(); }
            same(e, Layer3Problems.lc1160FindWordsThatCanBeFormedByCharacters(copy(w), ch), w, ch);
        }
    }

    // 1161 Maximum Level Sum of a Binary Tree: level sums by depth recursion, the first largest
    static void p1161() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = rtree(ri(1, 25), -5, 5); List<List<Integer>> lv = new ArrayList<>(); lv102(r, 0, lv); int e = 0; long bs = Long.MIN_VALUE;
            for (int d = 0; d < lv.size(); d++) { long s = 0; for (int x : lv.get(d)) s += x; if (s > bs) { bs = s; e = d + 1; } }
            same(e, Layer3Problems.lc1161MaximumLevelSumOfABinaryTree(copyTree(r)), levels(r));
        }
    }

    // 1186 Maximum Subarray Sum with One Deletion: every stretch, with no deletion or with each value deleted (never leaving it empty)
    static void p1186() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), -10, t % 3 == 0 ? -1 : 10); long e = Long.MIN_VALUE;
            for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { long s = 0; for (int q = i; q <= j; q++) s += a[q]; e = Math.max(e, s); if (j > i) for (int q = i; q <= j; q++) e = Math.max(e, s - a[q]); }
            same(e, Layer3Problems.lc1186MaximumSubarraySumWithOneDeletion(copy(a)), a);
        }
    }

    // 1189 Maximum Number of Balloons: spell the word again and again from a list of the letters
    static void p1189() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 40), "balonx"); List<Character> l = new ArrayList<>(); for (char c : s.toCharArray()) l.add(c); long e = 0;
            outer: while (true) { for (char c : "balloon".toCharArray()) if (!l.remove((Character) c)) break outer; e++; }
            same(e, Layer3Problems.lc1189MaximumNumberOfBalloons(s), s);
        }
    }

    // 1191 K-Concatenation Maximum Sum: write the row out k times and try every stretch (empty allowed)
    static void p1191() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), -10, 10); int k = t % 3 == 0 ? ri(1, 30) : ri(1, 4); int n = a.length; long e = 0;
            for (int i = 0; i < n * k; i++) { long s = 0; for (int j = i; j < n * k; j++) { s += a[j % n]; e = Math.max(e, s); } }
            same(e % 1000000007L, Layer3Problems.lc1191KConcatenationMaximumSum(copy(a), k), a, k);
        }
        same(1000000000L, Layer3Problems.lc1191KConcatenationMaximumSum(new int[]{10000}, 100000), "[10000] x 100000");
        same(999999993L, Layer3Problems.lc1191KConcatenationMaximumSum(new int[]{10000, 10000}, 100000), "[10000,10000] x 100000");
    }

    // 1224 Maximum Equal Frequency: for each prefix try removing each value and check the counts
    static void p1224() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(2, 18), 1, t % 2 == 0 ? 3 : 6); int e = 0;
            for (int len = 2; len <= a.length; len++) for (int rm = 0; rm < len; rm++) {
                Map<Integer, Integer> c = new HashMap<>(); for (int i = 0; i < len; i++) if (i != rm) c.merge(a[i], 1, Integer::sum);
                if (new HashSet<>(c.values()).size() <= 1) { e = len; break; }
            }
            same(e, Layer3Problems.lc1224MaximumEqualFrequency(copy(a)), a);
        }
    }

    // 1249 Minimum Remove to Make Valid Parentheses: every set of brackets to keep; the answer must be balanced, a subsequence, and as long as the best
    static boolean bal1249(String s) { int d = 0; for (char c : s.toCharArray()) { if (c == '(') d++; else if (c == ')') { d--; if (d < 0) return false; } } return d == 0; }
    static void p1249() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 13), "(()a)"); List<Integer> br = new ArrayList<>(); for (int i = 0; i < s.length(); i++) if (s.charAt(i) != 'a') br.add(i);
            int best = -1;
            for (int m = 0; m < (1 << br.size()); m++) { StringBuilder sb = new StringBuilder(); int k = 0; for (int i = 0; i < s.length(); i++) { if (s.charAt(i) == 'a') sb.append('a'); else { if ((m >> k & 1) == 1) sb.append(s.charAt(i)); k++; } } if (bal1249(sb.toString())) best = Math.max(best, sb.length()); }
            String got = Layer3Problems.lc1249MinimumRemoveToMakeValidParentheses(s);
            int j = 0; for (int i = 0; i < s.length() && j < got.length(); i++) if (s.charAt(i) == got.charAt(j)) j++;
            check(bal1249(got) && j == got.length() && got.length() == best, "input", s, "best length", best, "got", got);
        }
    }

    // 1255 Maximum Score Words Formed by Letters: every subset of words, letters counted by hand
    static void p1255() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(1, 8), 1, 4, "abcd"); char[] L = rs(ri(1, 12), "abcd").toCharArray(); int[] sc = ia(26, 0, 10); long e = 0;
            for (int m = 0; m < (1 << w.length); m++) {
                int[] cnt = new int[26]; for (char c : L) cnt[c - 'a']++; long s = 0; boolean ok = true;
                for (int i = 0; i < w.length; i++) if ((m >> i & 1) == 1) for (char c : w[i].toCharArray()) { if (--cnt[c - 'a'] < 0) ok = false; s += sc[c - 'a']; }
                if (ok) e = Math.max(e, s);
            }
            same(e, Layer3Problems.lc1255MaximumScoreWordsFormedByLetters(copy(w), copy(L), copy(sc)), w, new String(L), sc);
        }
    }

    // 1282 Group the People Given the Group Size They Belong To: the groups must cover each person once, with sizes as stated
    static void p1282() {
        for (int t = 0; t < 400; t++) {
            List<Integer> v = new ArrayList<>(); while (v.size() < 20) { int s = ri(1, 5); for (int i = 0; i < s; i++) v.add(s); } int[] g = arr(v); shuffle(g);
            List<List<Integer>> got = Layer3Problems.lc1282GroupThePeopleGivenTheGroupSizeTheyBelongTo(copy(g)); boolean ok = true; boolean[] seen = new boolean[g.length]; int tot = 0;
            for (List<Integer> grp : got) for (int p : grp) { if (p < 0 || p >= g.length || seen[p] || g[p] != grp.size()) ok = false; else seen[p] = true; tot++; }
            check(ok && tot == g.length, "input", g, "got", got);
        }
    }

    // 1286 Iterator for Combination: the combinations listed by bit masks, sorted as text
    static void p1286() {
        for (int t = 0; t < 200; t++) {
            String ch; int[] cs = sorted(distinct(ri(1, 8), 'a', 'o')); StringBuilder sb = new StringBuilder(); for (int c : cs) sb.append((char) c); ch = sb.toString();
            int len = ri(1, ch.length()); List<String> e = new ArrayList<>();
            for (int m = 0; m < (1 << ch.length()); m++) if (Integer.bitCount(m) == len) { StringBuilder x = new StringBuilder(); for (int i = 0; i < ch.length(); i++) if ((m >> i & 1) == 1) x.append(ch.charAt(i)); e.add(x.toString()); }
            Collections.sort(e); Layer3Problems.lc1286CombinationIterator it = new Layer3Problems.lc1286CombinationIterator(ch, len); List<String> got = new ArrayList<>();
            while (it.hasNext() && got.size() <= e.size()) got.add(it.next());
            same(e, got, ch, len);
        }
    }

    // 1299 Replace Elements with Greatest Element on Right Side: scan to the right of each place
    static void p1299() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 25), 1, 100); int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) { e[i] = -1; for (int j = i + 1; j < a.length; j++) e[i] = Math.max(e[i], a[j]); } same(e, Layer3Problems.lc1299ReplaceElementsWithGreatestElementOnRightSide(copy(a)), a); } }

    // 1302 Deepest Leaves Sum: the depth recursion, summing the deepest level
    static void p1302() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 30), 1, 100); List<List<Integer>> lv = new ArrayList<>(); lv102(r, 0, lv); long e = 0; for (int x : lv.get(lv.size() - 1)) e += x; same(e, Layer3Problems.lc1302DeepestLeavesSum(copyTree(r)), levels(r)); } }

    // 1343 Number of Sub-arrays of Size K and Average Greater than or Equal to Threshold: every window, average in double
    static void p1343() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 25), 1, 10000); int k = ri(1, a.length), th = ri(0, 10000); int e = 0;
            for (int i = 0; i + k <= a.length; i++) { long s = 0; for (int j = i; j < i + k; j++) s += a[j]; if (s >= (long) k * th) e++; }
            same(e, Layer3Problems.lc1343NumberOfSubArraysOfSizeKAndAverageGreaterThanOrEqualToThreshold(copy(a), k, th), a, k, th);
        }
    }

    // 1366 Rank Teams by Votes: count each team's places, then sort with the rule written out
    static void p1366() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6); List<Character> teams = new ArrayList<>(); for (int i = 0; i < m; i++) teams.add((char) ('A' + i)); Collections.shuffle(teams, rnd);
            String[] votes = new String[ri(1, 8)]; for (int v = 0; v < votes.length; v++) { List<Character> c = new ArrayList<>(teams); Collections.shuffle(c, rnd); StringBuilder sb = new StringBuilder(); for (char x : c) sb.append(x); votes[v] = sb.toString(); }
            int[][] cnt = new int[26][m]; for (String v : votes) for (int p = 0; p < m; p++) cnt[v.charAt(p) - 'A'][p]++;
            List<Character> e = new ArrayList<>(teams); e.sort((x, y) -> { for (int p = 0; p < m; p++) if (cnt[x - 'A'][p] != cnt[y - 'A'][p]) return cnt[y - 'A'][p] - cnt[x - 'A'][p]; return x - y; });
            StringBuilder sb = new StringBuilder(); for (char x : e) sb.append(x);
            same(sb.toString(), Layer3Problems.lc1366RankTeamsByVotes(copy(votes)), (Object) votes);
        }
    }

    // 1372 Longest ZigZag Path in a Binary Tree: from every node walk both ways, alternating, and count steps
    static long zig1372(Layer2.TreeNode t, boolean left) { long n = 0; while (true) { Layer2.TreeNode nx = left ? t.left : t.right; if (nx == null) return n; n++; t = nx; left = !left; } }
    static void p1372() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 30), 0, 0); long[] e = {0}; preorder(r, n -> e[0] = Math.max(e[0], Math.max(zig1372(n, true), zig1372(n, false)))); same(e[0], Layer3Problems.lc1372LongestZigzagPathInABinaryTree(copyTree(r)), levels(r)); } }

    // 1385 Find the Distance Value Between Two Arrays: every pair
    static void p1385() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 15), -30, 30), b = ia(ri(1, 15), -30, 30); int d = ri(0, 10), e = 0;
            for (int x : a) { boolean ok = true; for (int y : b) if (Math.abs(x - y) <= d) ok = false; if (ok) e++; }
            same(e, Layer3Problems.lc1385FindTheDistanceValueBetweenTwoArrays(copy(a), copy(b), d), a, b, d);
        }
    }

    // 1424 Diagonal Traverse II: every cell with its key (row + column, then larger row first), sorted
    static void p1424() {
        for (int t = 0; t < 400; t++) {
            List<List<Integer>> g = new ArrayList<>(); List<int[]> cells = new ArrayList<>();
            for (int r = ri(1, 8), i = 0; i < r; i++) { List<Integer> row = new ArrayList<>(); for (int c = ri(1, 8), j = 0; j < c; j++) { int v = ri(1, 100); row.add(v); cells.add(new int[]{i + j, -i, v}); } g.add(row); }
            cells.sort((x, y) -> x[0] != y[0] ? x[0] - y[0] : x[1] - y[1]); int[] e = new int[cells.size()]; for (int i = 0; i < e.length; i++) e[i] = cells.get(i)[2];
            same(e, Layer3Problems.lc1424DiagonalTraverseII(g), g);
        }
    }

    // ---- chunk 9: 25 problems, Layer3Problems.java from line 2014 (problem 1456) to problem 1984
    // 1456 Maximum Number of Vowels in a Substring of Given Length: count vowels in every window
    static void p1456() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 30), "aebxyz"); int k = ri(1, s.length()); long e = 0;
            for (int i = 0; i + k <= s.length(); i++) { long c = 0; for (int j = i; j < i + k; j++) if ("aeiou".indexOf(s.charAt(j)) >= 0) c++; e = Math.max(e, c); }
            same(e, Layer3Problems.lc1456MaximumNumberOfVowelsInASubstringOfGivenLength(s, k), s, k);
        }
    }

    // 1471 The k Strongest Values in an Array: sort by strength (then value) and take k; any order is accepted
    static void p1471() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 20), -10, 10); int k = ri(1, a.length); int[] s = sorted(a); int m = s[(s.length - 1) / 2];
            List<Integer> l = list(a); l.sort((x, y) -> Math.abs(x - m) != Math.abs(y - m) ? Math.abs(y - m) - Math.abs(x - m) : y - x);
            same(sorted(l.subList(0, k)), sorted(list(Layer3Problems.lc1471TheKStrongestValuesInAnArray(copy(a), k))), a, k);
        }
    }

    // 1509 Minimum Difference Between Largest and Smallest Value in Three Moves: drop every choice of three places (a changed value can copy any kept one)
    static void p1509() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 10), -100, 100); int n = a.length; long e = Long.MAX_VALUE;
            if (n <= 4) e = 0;
            else for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) { int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; for (int q = 0; q < n; q++) if (q != i && q != j && q != k) { lo = Math.min(lo, a[q]); hi = Math.max(hi, a[q]); } e = Math.min(e, (long) hi - lo); }
            same(e, Layer3Problems.lc1509MinimumDifferenceBetweenLargestAndSmallestValueInThreeMoves(copy(a)), a);
        }
    }

    // 1525 Number of Good Ways to Split a String: every cut, distinct letters counted with sets
    static void p1525() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 25), "abc"); long e = 0;
            for (int c = 1; c < s.length(); c++) { Set<Character> l = new HashSet<>(), r = new HashSet<>(); for (int i = 0; i < s.length(); i++) (i < c ? l : r).add(s.charAt(i)); if (l.size() == r.size()) e++; }
            same(e, Layer3Problems.lc1525NumberOfGoodWaysToSplitAString(s), s);
        }
    }

    // 1539 Kth Missing Positive Number: count up from 1, skipping the row's values
    static void p1539() {
        for (int t = 0; t < 500; t++) {
            int[] a = sorted(distinct(ri(1, 20), 1, 40)); int k = ri(1, 30); Set<Integer> s = new HashSet<>(list(a)); long v = 0; int miss = 0;
            while (miss < k) { v++; if (!s.contains((int) v)) miss++; }
            same(v, Layer3Problems.lc1539KthMissingPositiveNumber(copy(a), k), a, k);
        }
    }

    // 1540 Can Convert String in K Moves: hand out the moves 1..k one by one to the places that need that shift
    static void p1540() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 10); String s = rs(n, "abz"), u = t % 5 == 0 ? rs(n + ri(0, 1), "abz") : rs(n, "abz"); int k = ri(0, 60);
            boolean e = s.length() == u.length();
            if (e) { int[] need = new int[26]; for (int i = 0; i < n; i++) need[((u.charAt(i) - s.charAt(i)) % 26 + 26) % 26]++; for (int mv = 1; mv <= k; mv++) if (need[mv % 26] > 0) need[mv % 26]--; for (int d = 1; d < 26; d++) if (need[d] > 0) e = false; }
            same(e, Layer3Problems.lc1540CanConvertStringInKMoves(s, u, k), s, u, k);
        }
    }

    // 1544 Make The String Great: delete the first bad pair until none is left
    static void p1544() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 20), "aAbB"), r = s;
            while (true) { int i = 0; while (i + 1 < r.length() && !(r.charAt(i) != r.charAt(i + 1) && Character.toLowerCase(r.charAt(i)) == Character.toLowerCase(r.charAt(i + 1)))) i++; if (i + 1 >= r.length()) break; r = r.substring(0, i) + r.substring(i + 2); }
            same(r, Layer3Problems.lc1544MakeTheStringGreat(s), s);
        }
    }

    // 1557 Minimum Number of Vertices to Reach All Nodes: the smallest set of starts from which a search reaches everything
    static void p1557() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 9); int[] ord = perm(n); List<List<Integer>> E = new ArrayList<>(); Set<String> seen = new HashSet<>();
            for (int k = ri(1, 2 * n); k > 0; k--) { int i = ri(0, n - 1), j = ri(0, n - 1); if (i < j && seen.add(i + "," + j)) E.add(Arrays.asList(ord[i], ord[j])); }
            List<Integer> e = null;
            for (int m = 1; m < (1 << n); m++) {
                if (e != null && Integer.bitCount(m) >= e.size()) continue; boolean[] r = new boolean[n]; ArrayDeque<Integer> q = new ArrayDeque<>(); for (int v = 0; v < n; v++) if ((m >> v & 1) == 1) { r[v] = true; q.add(v); }
                while (!q.isEmpty()) { int v = q.poll(); for (List<Integer> ed : E) if (ed.get(0) == v && !r[ed.get(1)]) { r[ed.get(1)] = true; q.add(ed.get(1)); } }
                boolean all = true; for (boolean b : r) all &= b; if (all) { e = new ArrayList<>(); for (int v = 0; v < n; v++) if ((m >> v & 1) == 1) e.add(v); }
            }
            same(e, sorted(Layer3Problems.lc1557MinimumNumberOfVerticesToReachAllNodes(n, E)), n, E);
        }
    }

    // 1609 Even Odd Tree: the depth recursion, then the rules checked level by level
    static void p1609() {
        for (int t = 0; t < 500; t++) {
            Layer2.TreeNode r = rtree(ri(1, 12), 1, 12); if (t % 2 == 0) { List<List<Layer2.TreeNode>> L = new ArrayList<>(); lvN1609(r, 0, L); for (int d = 0; d < L.size(); d++) { int v = d % 2 == 0 ? 1 : 1000; for (Layer2.TreeNode x : L.get(d)) { v = d % 2 == 0 ? v + 2 * ri(1, 2) - (t % 8 == 0 ? 1 : 0) : v - 2 * ri(1, 2); x.val = v; } } }
            List<List<Integer>> lv = new ArrayList<>(); lv102(r, 0, lv); boolean e = true;
            for (int d = 0; d < lv.size(); d++) for (int i = 0; i < lv.get(d).size(); i++) { int x = lv.get(d).get(i); if (d % 2 == 0 ? x % 2 == 0 : x % 2 != 0) e = false; if (i > 0 && (d % 2 == 0 ? x <= lv.get(d).get(i - 1) : x >= lv.get(d).get(i - 1))) e = false; }
            same(e, Layer3Problems.lc1609EvenOddTree(copyTree(r)), levels(r));
        }
    }
    static void lvN1609(Layer2.TreeNode t, int d, List<List<Layer2.TreeNode>> out) { if (t == null) return; if (out.size() == d) out.add(new ArrayList<>()); out.get(d).add(t); lvN1609(t.left, d + 1, out); lvN1609(t.right, d + 1, out); }

    // 1619 Mean of Array After Removing Some Elements: sort, drop 5% at each end, average (the answer is judged to 1e-5)
    static void p1619() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(20 * ri(1, 10), 0, t % 2 == 0 ? 7 : 100000); int[] s = sorted(a); int c = a.length / 20; double sum = 0; for (int i = c; i < a.length - c; i++) sum += s[i];
            double e = sum / (a.length - 2 * c), got = Layer3Problems.lc1619MeanOfArrayAfterRemovingSomeElements(copy(a));
            check(Math.abs(e - got) <= 1e-5, "input", a, "expected", e, "got", got);
        }
    }

    // 1657 Determine if Two Strings Are Close: a search over everything the two operations can reach from the first word
    static void p1657() {
        for (int t = 0; t < 300; t++) {
            String a = rs(ri(1, 5), "abc"), b = rs(t % 4 == 0 ? ri(1, 5) : a.length(), "abc"); Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); seen.add(a); q.add(a);
            while (!q.isEmpty()) {
                String s = q.poll(); List<String> nx = new ArrayList<>();
                for (int i = 0; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) { char[] c = s.toCharArray(); char x = c[i]; c[i] = c[j]; c[j] = x; nx.add(new String(c)); }
                for (char x = 'a'; x <= 'c'; x++) for (char y = 'a'; y <= 'c'; y++) if (x < y && s.indexOf(x) >= 0 && s.indexOf(y) >= 0) { StringBuilder sb = new StringBuilder(); for (char c : s.toCharArray()) sb.append(c == x ? y : c == y ? x : c); nx.add(sb.toString()); }
                for (String z : nx) if (seen.add(z)) q.add(z);
            }
            same(seen.contains(b), Layer3Problems.lc1657DetermineIfTwoStringsAreClose(a, b), a, b);
        }
    }

    // 1664 Ways to Make a Fair Array: remove each place in turn and add up the two parities
    static void p1664() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 20), 1, t % 2 == 0 ? 3 : 10000); int e = 0;
            for (int r = 0; r < a.length; r++) { long ev = 0, od = 0; int k = 0; for (int i = 0; i < a.length; i++) { if (i == r) continue; if (k % 2 == 0) ev += a[i]; else od += a[i]; k++; } if (ev == od) e++; }
            same(e, Layer3Problems.lc1664WaysToMakeAFairArray(copy(a)), a);
        }
    }

    // 1685 Sum of Absolute Differences in a Sorted Array: every pair
    static void p1685() {
        for (int t = 0; t < 400; t++) { int[] a = sortedArr(ri(2, 25), 1, 10000); long[] e = new long[a.length]; for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) e[i] += Math.abs(a[i] - a[j]); same(e, Layer3Problems.lc1685SumOfAbsoluteDifferencesInASortedArray(copy(a)), a); }
    }

    // 1707 Maximum XOR With an Element From Array: every value for every query
    static void p1707() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 15), 0, t % 2 == 0 ? 31 : 1000000000); int[][] q = new int[ri(1, 10)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, t % 2 == 0 ? 31 : 1000000000), ri(0, t % 2 == 0 ? 31 : 1000000000)};
            int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { e[i] = -1; for (int v : a) if (v <= q[i][1]) e[i] = Math.max(e[i], v ^ q[i][0]); }
            same(e, Layer3Problems.lc1707MaximumXorWithAnElementFromArray(copy(a), copy(q)), a, q);
        }
    }

    // 1717 Maximum Score From Removing Substrings: try every removal at every place, remembering finished texts
    static long best1717(String s, int x, int y, Map<String, Long> memo) {
        Long m = memo.get(s); if (m != null) return m; long b = 0;
        for (int i = 0; i + 1 < s.length(); i++) { String p = s.substring(i, i + 2); if (p.equals("ab")) b = Math.max(b, x + best1717(s.substring(0, i) + s.substring(i + 2), x, y, memo)); else if (p.equals("ba")) b = Math.max(b, y + best1717(s.substring(0, i) + s.substring(i + 2), x, y, memo)); }
        memo.put(s, b); return b;
    }
    static void p1717() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 12), t % 2 == 0 ? "ab" : "abc"); int x = ri(1, 10), y = ri(1, 10); same(best1717(s, x, y, new HashMap<>()), Layer3Problems.lc1717MaximumScoreFromRemovingSubstrings(s, x, y), s, x, y); } }

    // 1744 Can You Eat Your Favorite Candy on Your Favorite Day?: follow every possible day of eating (1..cap candies a day, in order) and see whether that type is eaten on that day
    static void p1744() {
        for (int t = 0; t < 300; t++) {
            int[] c = ia(ri(1, 5), 1, 6); int total = 0; for (int v : c) total += v; int[] typeOf = new int[total]; for (int i = 0, k = 0; i < c.length; i++) for (int j = 0; j < c[i]; j++) typeOf[k++] = i;
            int[][] q = new int[ri(1, 6)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, c.length - 1), ri(0, 8), ri(1, 5)};
            boolean[] e = new boolean[q.length];
            for (int qi = 0; qi < q.length; qi++) {
                int type = q[qi][0], day = q[qi][1], cap = q[qi][2]; boolean[] can = new boolean[total + 1]; can[0] = true;
                for (int d = 0; d <= day; d++) { boolean[] nx = new boolean[total + 1]; for (int s = 0; s < total; s++) if (can[s]) for (int x = 1; x <= cap && s + x <= total; x++) { nx[s + x] = true; if (d == day) for (int k = s; k < s + x; k++) if (typeOf[k] == type) e[qi] = true; } can = nx; }
            }
            same(e, Layer3Problems.lc1744CanYouEatYourFavoriteCandyOnYourFavoriteDay(copy(c), copy(q)), c, q);
        }
    }

    // 1748 Sum of Unique Elements: count each value by scanning
    static void p1748() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 25), 1, 15); long e = 0; for (int x : a) { int c = 0; for (int y : a) if (y == x) c++; if (c == 1) e += x; } same(e, Layer3Problems.lc1748SumOfUniqueElements(copy(a)), a); } }

    // 1761 Minimum Degree of a Connected Trio in a Graph: every triple of nodes, every edge counted
    static void p1761() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 9); List<int[]> E = new ArrayList<>(); Set<String> s = new HashSet<>(); for (int k = ri(0, 3 * n); k > 0; k--) { int a = ri(1, n), b = ri(1, n); if (a != b && s.add(Math.min(a, b) + "," + Math.max(a, b))) E.add(new int[]{a, b}); }
            long e = -1;
            for (int a = 1; a <= n; a++) for (int b = a + 1; b <= n; b++) for (int c = b + 1; c <= n; c++) {
                int in = 0, out = 0; for (int[] x : E) { boolean u = x[0] == a || x[0] == b || x[0] == c, v = x[1] == a || x[1] == b || x[1] == c; if (u && v) in++; else if (u || v) out++; }
                if (in == 3 && (e < 0 || out < e)) e = out;
            }
            same(e, Layer3Problems.lc1761MinimumDegreeOfAConnectedTrioInAGraph(n, E.toArray(new int[0][])), n, E);
        }
    }

    // 1770 Maximum Score from Performing Multiplication Operations: try both ends at every step
    static long best1770(int[] a, int[] m, int i, int l, int r) { if (i == m.length) return 0; return Math.max((long) m[i] * a[l] + best1770(a, m, i + 1, l + 1, r), (long) m[i] * a[r] + best1770(a, m, i + 1, l, r - 1)); }
    static void p1770() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), -1000, 1000); int[] m = ia(ri(1, Math.min(a.length, 10)), -1000, 1000); same(best1770(a, m, 0, 0, a.length - 1), Layer3Problems.lc1770MaximumScoreFromPerformingMultiplicationOperations(copy(a), copy(m)), a, m); } }

    // 1781 Sum of Beauty of All Substrings: every substring counted with a map
    static void p1781() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 20), "abc"); long e = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) { Map<Character, Integer> c = new HashMap<>(); for (char x : s.substring(i, j).toCharArray()) c.merge(x, 1, Integer::sum); e += Collections.max(c.values()) - Collections.min(c.values()); }
            same(e, Layer3Problems.lc1781SumOfBeautyOfAllSubstrings(s), s);
        }
    }

    // 1840 Maximum Building Height: every height sequence that starts at 0 and steps by at most one, kept within the caps
    static long best1840;
    static void walk1840(int i, int n, int h, int[] cap, long top) { if (h < 0 || h > cap[i]) return; top = Math.max(top, h); if (i == n) { best1840 = Math.max(best1840, top); return; } for (int d = -1; d <= 1; d++) walk1840(i + 1, n, h + d, cap, top); }
    static void p1840() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 9); int[] ids = distinct(ri(0, n - 1), 2, n); int[][] r = new int[ids.length][]; int[] cap = new int[n + 1]; Arrays.fill(cap, Integer.MAX_VALUE); cap[1] = 0;
            for (int i = 0; i < ids.length; i++) { r[i] = new int[]{ids[i], ri(0, 6)}; cap[ids[i]] = r[i][1]; }
            best1840 = 0; walk1840(1, n, 0, cap, 0);
            same(best1840, Layer3Problems.lc1840MaximumBuildingHeight(n, copy(r)), n, r);
        }
        same(999999999L, Layer3Problems.lc1840MaximumBuildingHeight(1000000000, new int[0][]), "1e9 buildings, no caps");
    }

    // 1876 Substrings of Size Three with Distinct Characters: every window as a set
    static void p1876() { for (int t = 0; t < 500; t++) { String s = rs(ri(1, 20), "abc"); int e = 0; for (int i = 0; i + 3 <= s.length(); i++) if (new HashSet<>(Arrays.asList(s.charAt(i), s.charAt(i + 1), s.charAt(i + 2))).size() == 3) e++; same(e, Layer3Problems.lc1876SubstringsOfSizeThreeWithDistinctCharacters(s), s); } }

    // 1877 Minimize Maximum Pair Sum in Array: every way to pair the values
    static long best1877(List<Integer> l) { if (l.isEmpty()) return 0; long b = Long.MAX_VALUE; int x = l.get(0); for (int i = 1; i < l.size(); i++) { List<Integer> r = new ArrayList<>(l); r.remove(i); r.remove(0); b = Math.min(b, Math.max(x + l.get(i), best1877(r))); } return b; }
    static void p1877() { for (int t = 0; t < 300; t++) { int[] a = ia(2 * ri(1, 5), 1, 100); same(best1877(list(a)), Layer3Problems.lc1877MinimizeMaximumPairSumInArray(copy(a)), a); } }

    // 1941 Check if All Characters Have Equal Number of Occurrences: a set of the counts
    static void p1941() { for (int t = 0; t < 500; t++) { String s = rs(ri(1, 15), "abc"); Map<Character, Integer> c = new HashMap<>(); for (char x : s.toCharArray()) c.merge(x, 1, Integer::sum); same(new HashSet<>(c.values()).size() == 1, Layer3Problems.lc1941CheckIfAllCharactersHaveEqualNumberOfOccurrences(s), s); } }

    // 1984 Minimum Difference Between Highest and Lowest of K Scores: every choice of k scores
    static void p1984() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 0, 100); int k = ri(1, a.length); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << a.length); m++) if (Integer.bitCount(m) == k) { int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { lo = Math.min(lo, a[i]); hi = Math.max(hi, a[i]); } e = Math.min(e, (long) hi - lo); }
            same(e, Layer3Problems.lc1984MinimumDifferenceBetweenHighestAndLowestOfKScores(copy(a), k), a, k);
        }
    }

    // ---- chunk 10: 25 problems, Layer3Problems.java from line 2326 (problem 1987) to problem 2347
    // 1987 Number of Unique Good Subsequences: every subsequence collected in a set
    static void p1987() {
        for (int t = 0; t < 300; t++) {
            String b = rs(ri(1, 14), "01"); Set<String> s = new HashSet<>();
            for (int m = 1; m < (1 << b.length()); m++) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < b.length(); i++) if ((m >> i & 1) == 1) sb.append(b.charAt(i)); String x = sb.toString(); if (x.equals("0") || x.charAt(0) == '1') s.add(x); }
            same((long) s.size(), Layer3Problems.lc1987NumberOfUniqueGoodSubsequences(b), b);
        }
    }

    // 1997 First Day Where You Have Been in All the Rooms: walk the days one by one
    static void p1997() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[] nv = new int[n]; for (int i = 0; i < n; i++) nv[i] = ri(0, i);
            int[] cnt = new int[n]; boolean[] seen = new boolean[n]; int left = n, room = 0; long day = 0;
            while (true) { cnt[room]++; if (!seen[room]) { seen[room] = true; left--; } if (left == 0) break; room = cnt[room] % 2 == 1 ? nv[room] : (room + 1) % n; day++; }
            same(day % 1000000007L, Layer3Problems.lc1997FirstDayWhereYouHaveBeenInAllTheRooms(copy(nv)), nv);
        }
    }

    // 2000 Reverse Prefix of Word: find the letter by a loop and reverse by hand
    static void p2000() {
        for (int t = 0; t < 400; t++) {
            String w = rs(ri(1, 15), "abcd"); char c = "abcdz".charAt(ri(0, 4)); int i = w.indexOf(c); String e = w;
            if (i >= 0) { StringBuilder sb = new StringBuilder(); for (int k = i; k >= 0; k--) sb.append(w.charAt(k)); e = sb + w.substring(i + 1); }
            same(e, Layer3Problems.lc2000ReversePrefixOfWord(w, c), w, c);
        }
    }

    // 2012 Sum of Beauty in the Array: compare each inner value with every value on each side
    static void p2012() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(3, 20), 1, t % 2 == 0 ? 5 : 100); int e = 0;
            for (int i = 1; i + 1 < a.length; i++) { boolean two = true; for (int j = 0; j < i; j++) if (a[j] >= a[i]) two = false; for (int k = i + 1; k < a.length; k++) if (a[k] <= a[i]) two = false; if (two) e += 2; else if (a[i - 1] < a[i] && a[i] < a[i + 1]) e++; }
            same(e, Layer3Problems.lc2012SumOfBeautyInTheArray(copy(a)), a);
        }
    }

    // 2085 Count Common Words With One Occurrence: count in both lists by scanning
    static void p2085() {
        for (int t = 0; t < 400; t++) {
            String[] a = rsa(ri(1, 10), 1, 2, "ab"), b = rsa(ri(1, 10), 1, 2, "ab"); int e = 0;
            for (String w : new HashSet<>(Arrays.asList(a))) if (Collections.frequency(Arrays.asList(a), w) == 1 && Collections.frequency(Arrays.asList(b), w) == 1) e++;
            same(e, Layer3Problems.lc2085CountCommonWordsWithOneOccurrence(copy(a), copy(b)), a, b);
        }
    }

    // 2090 K Radius Subarray Averages: add the window directly for each place
    static void p2090() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 25), 0, 100000); int k = ri(0, 8); int[] e = new int[a.length];
            for (int i = 0; i < a.length; i++) { if (i - k < 0 || i + k >= a.length) { e[i] = -1; continue; } long s = 0; for (int j = i - k; j <= i + k; j++) s += a[j]; e[i] = (int) (s / (2 * k + 1)); }
            same(e, Layer3Problems.lc2090KRadiusSubarrayAverages(copy(a), k), a, k);
        }
    }

    // 2095 Delete the Middle Node of a Linked List: drop place n/2
    static void p2095() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 25), 1, 100); List<Integer> e = list(a); e.remove(a.length / 2); same(e, vals(Layer3Problems.lc2095DeleteTheMiddleNodeOfALinkedList(node(a))), a); } }

    // 2121 Intervals Between Identical Elements: every pair of places
    static void p2121() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 25), 1, t % 2 == 0 ? 3 : 10); long[] e = new long[a.length]; for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) if (a[i] == a[j]) e[i] += Math.abs(i - j); same(e, Layer3Problems.lc2121IntervalsBetweenIdenticalElements(copy(a)), a); } }

    // 2150 Find All Lonely Numbers in the Array: check each value against the whole row
    static void p2150() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 20), 0, 30); TreeSet<Integer> e = new TreeSet<>();
            for (int x : a) { int c = 0; boolean nb = false; for (int y : a) { if (y == x) c++; if (y == x - 1 || y == x + 1) nb = true; } if (c == 1 && !nb) e.add(x); }
            same(new ArrayList<>(e), Layer3Problems.lc2150FindAllLonelyNumbersInTheArray(copy(a)), a);
        }
    }

    // 2167 Minimum Time to Remove All Cars Containing Illegal Goods: every split into left part, right part and middle (two per bad car)
    static void p2167() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), t % 2 == 0 ? "01" : "0001"); int n = s.length(); long e = Long.MAX_VALUE;
            for (int l = 0; l <= n; l++) for (int r = 0; l + r <= n; r++) { long c = l + r; for (int i = l; i < n - r; i++) if (s.charAt(i) == '1') c += 2; e = Math.min(e, c); }
            same(e, Layer3Problems.lc2167MinimumTimeToRemoveAllCarsContainingIllegalGoods(s), s);
        }
    }

    // 2170 Minimum Operations to Make the Array Alternating: every pair of different target values for even and odd places
    static void p2170() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 2 : 5); int e = Integer.MAX_VALUE;
            for (int x = 1; x <= 6; x++) for (int y = 1; y <= 6; y++) { if (x == y) continue; int c = 0; for (int i = 0; i < a.length; i++) if (a[i] != (i % 2 == 0 ? x : y)) c++; e = Math.min(e, c); }
            same(e, Layer3Problems.lc2170MinimumOperationsToMakeTheArrayAlternating(copy(a)), a);
        }
    }

    // 2190 Most Frequent Number Following Key In an Array: count what follows each key (inputs with one clear winner)
    static void p2190() {
        int done = 0;
        while (done < 400) {
            int[] a = ia(ri(2, 20), 1, 4); int key = a[ri(0, a.length - 2)]; Map<Integer, Integer> c = new HashMap<>();
            for (int i = 0; i + 1 < a.length; i++) if (a[i] == key) c.merge(a[i + 1], 1, Integer::sum);
            int top = Collections.max(c.values()); List<Integer> w = new ArrayList<>(); for (Map.Entry<Integer, Integer> x : c.entrySet()) if (x.getValue() == top) w.add(x.getKey());
            if (w.size() != 1) continue;
            done++; same(w.get(0), Layer3Problems.lc2190MostFrequentNumberFollowingKeyInAnArray(copy(a), key), a, key);
        }
    }

    // 2200 Find All K-Distant Indices in an Array: every pair of places
    static void p2200() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 20), 1, 4); int key = a[ri(0, a.length - 1)], k = ri(1, 5); List<Integer> e = new ArrayList<>();
            for (int i = 0; i < a.length; i++) { boolean ok = false; for (int j = 0; j < a.length; j++) if (a[j] == key && Math.abs(i - j) <= k) ok = true; if (ok) e.add(i); }
            same(e, Layer3Problems.lc2200FindAllKDistantIndicesInAnArray(copy(a), key, k), a, key, k);
        }
    }

    // 2206 Divide Array Into Equal Pairs: sort and compare neighbours two at a time
    static void p2206() { for (int t = 0; t < 500; t++) { int[] a = sorted(ia(2 * ri(1, 10), 1, t % 2 == 0 ? 3 : 8)); boolean e = true; for (int i = 0; i < a.length; i += 2) if (a[i] != a[i + 1]) e = false; shuffle(a); same(e, Layer3Problems.lc2206DivideArrayIntoEqualPairs(copy(a)), a); } }

    // 2215 Find the Difference of Two Arrays: sorted sets and removeAll (compared as sorted lists)
    static void p2215() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), -5, 5), b = ia(ri(1, 15), -5, 5); TreeSet<Integer> x = new TreeSet<>(list(a)), y = new TreeSet<>(list(b)); TreeSet<Integer> xo = new TreeSet<>(x), yo = new TreeSet<>(y); xo.removeAll(y); yo.removeAll(x);
            List<List<Integer>> got = Layer3Problems.lc2215FindTheDifferenceOfTwoArrays(copy(a), copy(b));
            same(Arrays.asList(new ArrayList<>(xo), new ArrayList<>(yo)), Arrays.asList(sorted(got.get(0)), sorted(got.get(1))), a, b);
        }
    }

    // 2248 Intersection of Multiple Arrays: each value 1..1000 checked in every row
    static void p2248() {
        for (int t = 0; t < 300; t++) {
            int[][] g = new int[ri(1, 5)][]; for (int i = 0; i < g.length; i++) g[i] = distinct(ri(1, 10), 1, t % 2 == 0 ? 12 : 1000); List<Integer> e = new ArrayList<>();
            for (int v = 1; v <= 1000; v++) { boolean all = true; for (int[] r : g) { boolean f = false; for (int x : r) if (x == v) f = true; if (!f) all = false; } if (all) e.add(v); }
            same(e, Layer3Problems.lc2248IntersectionOfMultipleArrays(copy(g)), g);
        }
    }

    // 2256 Minimum Average Difference: sum both sides directly for each place, the first smallest
    static void p2256() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 20), 0, 100000); int e = -1; long best = Long.MAX_VALUE;
            for (int i = 0; i < a.length; i++) { long l = 0, r = 0; for (int j = 0; j <= i; j++) l += a[j]; for (int j = i + 1; j < a.length; j++) r += a[j]; long d = Math.abs(l / (i + 1) - (i == a.length - 1 ? 0 : r / (a.length - 1 - i))); if (d < best) { best = d; e = i; } }
            same(e, Layer3Problems.lc2256MinimumAverageDifference(copy(a)), a);
        }
    }

    // 2269 Find the K-Beauty of a Number: every substring of the decimal text
    static void p2269() {
        for (int t = 0; t < 500; t++) {
            int num = t % 2 == 0 ? ri(1, 10000) : ri(1, 1000000000); String s = String.valueOf(num); int k = ri(1, s.length()), e = 0;
            for (int i = 0; i + k <= s.length(); i++) { long p = Long.parseLong(s.substring(i, i + k)); if (p != 0 && num % p == 0) e++; }
            same(e, Layer3Problems.lc2269FindTheKBeautyOfANumber(num, k), num, k);
        }
    }

    // 2272 Substring With Largest Variance: every substring, every pair of letters it holds
    static void p2272() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 16), t % 2 == 0 ? "ab" : "abc"); long e = 0;
            for (int i = 0; i < s.length(); i++) { int[] c = new int[26]; for (int j = i; j < s.length(); j++) { c[s.charAt(j) - 'a']++; for (int x = 0; x < 26; x++) for (int y = 0; y < 26; y++) if (c[x] > 0 && c[y] > 0) e = Math.max(e, c[x] - c[y]); } }
            same(e, Layer3Problems.lc2272SubstringWithLargestVariance(s), s);
        }
    }

    // 2283 Check if Number Has Equal Digit Count and Digit Value: count each digit by scanning
    static void p2283() {
        String[] known = {"1210", "030", "2020", "21200", "3211000", "0", "1"};
        for (String s : known) { boolean e = true; for (int i = 0; i < s.length(); i++) { int c = 0; for (char ch : s.toCharArray()) if (ch - '0' == i) c++; if (c != s.charAt(i) - '0') e = false; } same(e, Layer3Problems.lc2283CheckIfNumberHasEqualDigitCountAndDigitValue(s), s); }
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 6), "01234"); boolean e = true; for (int i = 0; i < s.length(); i++) { int c = 0; for (char ch : s.toCharArray()) if (ch - '0' == i) c++; if (c != s.charAt(i) - '0') e = false; }
            same(e, Layer3Problems.lc2283CheckIfNumberHasEqualDigitCountAndDigitValue(s), s);
        }
    }

    // 2284 Sender With Largest Word Count: totals in a map, then the best by count then name
    static void p2284() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10); String[] m = new String[n], s = new String[n]; Map<String, Integer> c = new HashMap<>();
            for (int i = 0; i < n; i++) { m[i] = String.join(" ", rsa(ri(1, 4), 1, 3, "xy")); s[i] = rs(1, "A") + rs(ri(0, 2), "ab"); c.merge(s[i], m[i].split(" ").length, Integer::sum); }
            String e = null; for (Map.Entry<String, Integer> x : c.entrySet()) if (e == null || x.getValue() > c.get(e) || (x.getValue().equals(c.get(e)) && x.getKey().compareTo(e) > 0)) e = x.getKey();
            same(e, Layer3Problems.lc2284SenderWithLargestWordCount(copy(m), copy(s)), m, s);
        }
    }

    // 2318 Number of Distinct Roll Sequences: every sequence of rolls checked against both rules
    static long count2318(int n, int a, int b, int left) { if (left == 0) return 1; long c = 0; for (int x = 1; x <= 6; x++) { if (b != 0 && (x == b || x == a)) continue; if (b != 0) { int p = x, q = b; while (q != 0) { int r = p % q; p = q; q = r; } if (p != 1) continue; } c += count2318(n, b, x, left - 1); } return c; }
    static void p2318() { for (int n = 1; n <= 7; n++) same(count2318(n, 0, 0, n), Layer3Problems.lc2318NumberOfDistinctRollSequences(n), n); same(184L, Layer3Problems.lc2318NumberOfDistinctRollSequences(4), 4); }

    // 2321 Maximum Score Of Spliced Array: every stretch swapped, either row taken
    static void p2321() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[] a = ia(n, 1, 10000), b = ia(n, 1, 10000); long e = 0;
            for (int l = 0; l < n; l++) for (int r = l; r < n; r++) { long x = 0, y = 0; for (int i = 0; i < n; i++) { boolean in = i >= l && i <= r; x += in ? b[i] : a[i]; y += in ? a[i] : b[i]; } e = Math.max(e, Math.max(x, y)); }
            long sa = 0, sb = 0; for (int i = 0; i < n; i++) { sa += a[i]; sb += b[i]; } e = Math.max(e, Math.max(sa, sb));
            same(e, Layer3Problems.lc2321MaximumScoreOfSplicedArray(copy(a), copy(b)), a, b);
        }
    }

    // 2326 Spiral Matrix IV: walk the spiral with turns at the edge or a filled cell, writing list values
    static void p2326() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 8), n = ri(1, 8); int[] v = ia(ri(1, m * n), 0, 1000); int[][] g = new int[m][n]; for (int[] r : g) Arrays.fill(r, -1); boolean[][] seen = new boolean[m][n];
            int y = 0, x = 0, d = 0; int[] dr = {0, 1, 0, -1}, dc = {1, 0, -1, 0};
            for (int k = 0; k < m * n; k++) { if (k < v.length) g[y][x] = v[k]; seen[y][x] = true; int ny = y + dr[d], nx = x + dc[d]; if (ny < 0 || ny >= m || nx < 0 || nx >= n || seen[ny][nx]) { d = (d + 1) % 4; ny = y + dr[d]; nx = x + dc[d]; } y = ny; x = nx; }
            same(g, Layer3Problems.lc2326SpiralMatrixIV(m, n, node(v)), m, n, v);
        }
    }

    // 2347 Best Poker Hand: count ranks and suits directly
    static void p2347() {
        for (int t = 0; t < 600; t++) {
            int[] r = ia(5, 1, t % 2 == 0 ? 4 : 13); char[] s = rs(5, t % 3 == 0 ? "a" : "abcd").toCharArray(); String e;
            boolean fl = s[0] == s[1] && s[1] == s[2] && s[2] == s[3] && s[3] == s[4]; int most = 0; for (int x : r) { int c = 0; for (int y : r) if (y == x) c++; most = Math.max(most, c); }
            e = fl ? "Flush" : most >= 3 ? "Three of a Kind" : most == 2 ? "Pair" : "High Card";
            same(e, Layer3Problems.lc2347BestPokerHand(copy(r), copy(s)), r, new String(s));
        }
    }

    // ---- chunk 11: 25 problems, Layer3Problems.java from line 2663 (problem 2379) to problem 2671
    // 2379 Minimum Recolors to Get K Consecutive Black Blocks: count whites in every window
    static void p2379() { for (int t = 0; t < 500; t++) { String b = rs(ri(1, 25), "WB"); int k = ri(1, b.length()); long e = Long.MAX_VALUE; for (int i = 0; i + k <= b.length(); i++) { long c = 0; for (int j = i; j < i + k; j++) if (b.charAt(j) == 'W') c++; e = Math.min(e, c); } same(e, Layer3Problems.lc2379MinimumRecolorsToGetKConsecutiveBlackBlocks(b, k), b, k); } }

    // 2390 Removing Stars From a String: each star deletes the last kept letter
    static void p2390() {
        for (int t = 0; t < 500; t++) {
            StringBuilder in = new StringBuilder(); int letters = 0; for (int i = ri(1, 25); i > 0; i--) { if (letters > 0 && rb()) { in.append('*'); letters--; } else { in.append((char) ('a' + ri(0, 2))); letters++; } }
            StringBuilder e = new StringBuilder(); for (char c : in.toString().toCharArray()) { if (c == '*') e.deleteCharAt(e.length() - 1); else e.append(c); }
            same(e.toString(), Layer3Problems.lc2390RemovingStarsFromAString(in.toString()), in.toString());
        }
    }

    // 2391 Minimum Amount of Time to Collect Garbage: drive each truck house by house until it has picked up all of its kind
    static void p2391() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 10); String[] g = new String[n]; for (int i = 0; i < n; i++) g[i] = rs(ri(1, 4), "MPG"); int[] tr = ia(n - 1, 1, 100); long e = 0;
            for (char k : "MPG".toCharArray()) { int left = 0; for (String x : g) for (char c : x.toCharArray()) if (c == k) left++; for (int i = 0; i < n && left > 0; i++) { if (i > 0) e += tr[i - 1]; for (char c : g[i].toCharArray()) if (c == k) { e++; left--; } } }
            same(e, Layer3Problems.lc2391MinimumAmountOfTimeToCollectGarbage(copy(g), copy(tr)), g, tr);
        }
    }

    // 2395 Find Subarrays With Equal Sum: every two pairs of neighbours
    static void p2395() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(2, 12), -5, 5); boolean e = false; for (int i = 0; i + 1 < a.length; i++) for (int j = i + 1; j + 1 < a.length; j++) if (a[i] + a[i + 1] == a[j] + a[j + 1]) e = true; same(e, Layer3Problems.lc2395FindSubarraysWithEqualSum(copy(a)), a); } }

    // 2404 Most Frequent Even Element: count every even value by scanning, smallest on ties
    static void p2404() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 20), 0, 9); int e = -1, bc = 0; for (int v = 0; v <= 9; v += 2) { int c = 0; for (int x : a) if (x == v) c++; if (c > bc) { bc = c; e = v; } } same(e, Layer3Problems.lc2404MostFrequentEvenElement(copy(a)), a); } }

    // 2416 Sum of Prefix Scores of Strings: for each prefix count the words that start with it
    static void p2416() { for (int t = 0; t < 400; t++) { String[] w = rsa(ri(1, 10), 1, 5, "ab"); int[] e = new int[w.length]; for (int i = 0; i < w.length; i++) for (int l = 1; l <= w[i].length(); l++) for (String x : w) if (x.startsWith(w[i].substring(0, l))) e[i]++; same(e, Layer3Problems.lc2416SumOfPrefixScoresOfStrings(copy(w)), (Object) w); } }

    // 2425 Bitwise XOR of All Pairings: every pair
    static void p2425() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 12), 0, 1000000000), b = ia(ri(1, 12), 0, 1000000000); int e = 0; for (int x : a) for (int y : b) e ^= x ^ y; same(e, Layer3Problems.lc2425BitwiseXorOfAllPairings(copy(a), copy(b)), a, b); } }

    // 2453 Destroy Sequential Targets: for each target as a seed, count the targets it hits
    static void p2453() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 15), 1, 40); int sp = ri(1, 10), e = 0, bc = -1;
            for (int s : a) { int c = 0; for (int x : a) if (x >= s && (x - s) % sp == 0) c++; if (c > bc || (c == bc && s < e)) { bc = c; e = s; } }
            same(e, Layer3Problems.lc2453DestroySequentialTargets(copy(a), sp), a, sp);
        }
    }

    // 2465 Number of Distinct Averages: take out the smallest and largest over and over, keep the averages in a set
    static void p2465() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(2 * ri(1, 8), 0, t % 2 == 0 ? 5 : 100); List<Integer> l = list(a); Set<Double> s = new HashSet<>();
            while (!l.isEmpty()) { int lo = Collections.min(l), hi = Collections.max(l); l.remove((Integer) lo); l.remove((Integer) hi); s.add((lo + hi) / 2.0); }
            same(s.size(), Layer3Problems.lc2465NumberOfDistinctAverages(copy(a)), a);
        }
    }

    // 2478 Number of Beautiful Partitions: every way to cut into k pieces, each checked
    static void p2478() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), t % 2 == 0 ? "2149" : "1234567890"); int k = ri(1, 4), mL = ri(1, 4), n = s.length(); long e = 0;
            for (int m = 0; m < (1 << (n - 1)); m++) {
                if (Integer.bitCount(m) != k - 1) continue; boolean ok = true; int st = 0;
                for (int i = 0; i < n && ok; i++) if (i == n - 1 || (m >> i & 1) == 1) { if (i - st + 1 < mL || "2357".indexOf(s.charAt(st)) < 0 || "2357".indexOf(s.charAt(i)) >= 0) ok = false; st = i + 1; }
                if (ok) e++;
            }
            same(e, Layer3Problems.lc2478NumberOfBeautifulPartitions(s, k, mL), s, k, mL);
        }
    }

    // 2491 Divide Players Into Teams of Equal Skill: every pairing; any pairing with equal team sums gives the answer
    static long pair2491(List<Integer> l, long target) { if (l.isEmpty()) return 0; int x = l.get(0); for (int i = 1; i < l.size(); i++) if (x + l.get(i) == target) { List<Integer> r = new ArrayList<>(l); int y = r.remove(i); r.remove(0); long rest = pair2491(r, target); if (rest >= 0) return rest + (long) x * y; } return -1; }
    static void p2491() {
        for (int t = 0; t < 400; t++) {
            int h = ri(1, 5); int[] a = new int[2 * h]; int T = ri(2, 20);
            for (int i = 0; i < h; i++) { a[2 * i] = ri(1, T - 1); a[2 * i + 1] = T - a[2 * i]; } if (t % 3 == 0) a[0] = ri(1, 20); shuffle(a);
            long tot = 0; for (int x : a) tot += x; long e = tot % h != 0 ? -1 : pair2491(list(a), tot / h);
            same(e, Layer3Problems.lc2491DividePlayersIntoTeamsOfEqualSkill(copy(a)), a);
        }
    }

    // 2512 Reward Top K Students: score each report word by word with linear lookups, then sort
    static void p2512() {
        for (int t = 0; t < 300; t++) {
            String[] pos = {"good", "fine"}, neg = {"bad"}; int n = ri(1, 8); String[] rep = new String[n]; int[] id = distinct(n, 1, 100);
            String[] vocab = {"good", "fine", "bad", "ok", "meh"}; for (int i = 0; i < n; i++) { List<String> w = new ArrayList<>(); for (int j = ri(1, 5); j > 0; j--) w.add(vocab[ri(0, 4)]); rep[i] = String.join(" ", w); }
            int k = ri(1, n); int[] sc = new int[n]; for (int i = 0; i < n; i++) for (String w : rep[i].split(" ")) { if (Arrays.asList(pos).contains(w)) sc[i] += 3; if (Arrays.asList(neg).contains(w)) sc[i] -= 1; }
            Integer[] o = new Integer[n]; for (int i = 0; i < n; i++) o[i] = i; Arrays.sort(o, (x, y) -> sc[x] != sc[y] ? sc[y] - sc[x] : id[x] - id[y]);
            List<Integer> e = new ArrayList<>(); for (int i = 0; i < k; i++) e.add(id[o[i]]);
            same(e, Layer3Problems.lc2512RewardTopKStudents(pos, neg, copy(rep), copy(id), k), rep, id, k);
        }
    }

    // 2527 Find Xor-Beauty of Array: every triple of places
    static void p2527() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 1000000000); int e = 0; for (int x : a) for (int y : a) for (int z : a) e ^= (x | y) & z; same(e, Layer3Problems.lc2527FindXorBeautyOfArray(copy(a)), a); } }

    // 2529 Maximum Count of Positive Integer and Negative Integer: count both kinds
    static void p2529() { for (int t = 0; t < 500; t++) { int[] a = sortedArr(ri(1, 25), -3, 3); long p = 0, q = 0; for (int x : a) { if (x > 0) p++; if (x < 0) q++; } same(Math.max(p, q), Layer3Problems.lc2529MaximumCountOfPositiveIntegerAndNegativeInteger(copy(a)), a); } }

    // 2531 Make Number of Distinct Characters Equal: every swap of one place in each word
    static void p2531() {
        for (int t = 0; t < 400; t++) {
            String a = rs(ri(1, 8), "abcd"), b = rs(ri(1, 8), "abce"); boolean e = false;
            for (int i = 0; i < a.length() && !e; i++) for (int j = 0; j < b.length() && !e; j++) { char[] x = a.toCharArray(), y = b.toCharArray(); char c = x[i]; x[i] = y[j]; y[j] = c; Set<Character> sx = new HashSet<>(), sy = new HashSet<>(); for (char q : x) sx.add(q); for (char q : y) sy.add(q); if (sx.size() == sy.size()) e = true; }
            same(e, Layer3Problems.lc2531MakeNumberOfDistinctCharactersEqual(a, b), a, b);
        }
    }

    // 2547 Minimum Cost to Split an Array: every way to cut; each piece costs k plus the count of its values that repeat (all copies)
    static void p2547() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] a = ia(n, 0, Math.min(n - 1, t % 2 == 0 ? 2 : 5)); int k = ri(1, 5); long e = Long.MAX_VALUE;   // values below n, as the problem says
            for (int m = 0; m < (1 << (n - 1)); m++) { long c = 0; int st = 0; for (int i = 0; i < n; i++) if (i == n - 1 || (m >> i & 1) == 1) { c += k; for (int x = st; x <= i; x++) { int cnt = 0; for (int y = st; y <= i; y++) if (a[y] == a[x]) cnt++; if (cnt > 1) c++; } st = i + 1; } e = Math.min(e, c); }
            same(e, Layer3Problems.lc2547MinimumCostToSplitAnArray(copy(a), k), a, k);
        }
    }

    // 2559 Count Vowel Strings in Ranges: check each word of each range
    static void p2559() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(1, 12), 1, 4, "aebx"); int[][] q = new int[ri(1, 8)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, w.length - 1); q[i] = new int[]{l, ri(l, w.length - 1)}; }
            int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) for (int j = q[i][0]; j <= q[i][1]; j++) if ("aeiou".indexOf(w[j].charAt(0)) >= 0 && "aeiou".indexOf(w[j].charAt(w[j].length() - 1)) >= 0) e[i]++;
            same(e, Layer3Problems.lc2559CountVowelStringsInRanges(copy(w), copy(q)), w, q);
        }
    }

    // 2580 Count Ways to Group Overlapping Ranges: join overlapping ranges with a union-find, then two to the number of groups by BigInteger
    static int find2580(int[] p, int x) { while (p[x] != x) x = p[x] = p[p[x]]; return x; }
    static void p2580() {
        for (int t = 0; t < 300; t++) {
            int n = t % 10 == 0 ? ri(50, 200) : ri(1, 10); int[][] r = new int[n][]; int span = t % 10 == 0 ? 100000 : 30;
            for (int i = 0; i < n; i++) { int a = ri(0, span); r[i] = new int[]{a, a + ri(0, t % 10 == 0 ? 3 : 6)}; }
            int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (r[i][0] <= r[j][1] && r[j][0] <= r[i][1]) p[find2580(p, i)] = find2580(p, j);
            int c = 0; for (int i = 0; i < n; i++) if (find2580(p, i) == i) c++;
            same(java.math.BigInteger.TWO.modPow(java.math.BigInteger.valueOf(c), java.math.BigInteger.valueOf(1000000007L)).longValue(), Layer3Problems.lc2580CountWaysToGroupOverlappingRanges(copy(r)), r);
        }
    }

    // 2597 The Number of Beautiful Subsets: every non-empty subset
    static void p2597() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, 10); int k = ri(1, 5); long e = 0;
            for (int m = 1; m < (1 << a.length); m++) { boolean ok = true; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((m >> i & 1) == 1 && (m >> j & 1) == 1 && Math.abs(a[i] - a[j]) == k) ok = false; if (ok) e++; }
            same(e, Layer3Problems.lc2597TheNumberOfBeautifulSubsets(copy(a), k), a, k);
        }
    }

    // 2598 Smallest Missing Non-negative Integer After Operations: build 0, 1, 2, ... from the entries whose remainder fits, until one is missing
    static void p2598() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 20), -20, 20); int v = ri(1, 6); int[] cnt = new int[v]; for (int x : a) cnt[Math.floorMod(x, v)]++;
            long m = 0; while (cnt[(int) (m % v)] > 0) { cnt[(int) (m % v)]--; m++; }
            same(m, Layer3Problems.lc2598SmallestMissingNonNegativeIntegerAfterOperations(copy(a), v), a, v);
        }
    }

    // 2606 Find the Substring With Maximum Cost: every stretch, the empty one worth zero
    static void p2606() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), "abcz"); String ch = new String(new char[]{'a', 'z'}).substring(0, ri(0, 2)); int[] v = ia(ch.length(), -1000, 1000);
            Map<Character, Integer> val = new HashMap<>(); for (int i = 0; i < ch.length(); i++) val.put(ch.charAt(i), v[i]); long e = 0;
            for (int i = 0; i < s.length(); i++) { long c = 0; for (int j = i; j < s.length(); j++) { c += val.getOrDefault(s.charAt(j), s.charAt(j) - 'a' + 1); e = Math.max(e, c); } }
            same(e, Layer3Problems.lc2606FindTheSubstringWithMaximumCost(s, ch, copy(v)), s, ch, v);
        }
    }

    // 2614 Prime In Diagonal: trial division on every diagonal value
    static boolean prime2614(int x) { if (x < 2) return false; for (int d = 2; (long) d * d <= x; d++) if (x % d == 0) return false; return true; }
    static void p2614() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 6); int[][] g = grid(n, n, 1, t % 2 == 0 ? 30 : 4000000); int e = 0;
            for (int i = 0; i < n; i++) { if (prime2614(g[i][i])) e = Math.max(e, g[i][i]); if (prime2614(g[i][n - 1 - i])) e = Math.max(e, g[i][n - 1 - i]); }
            same(e, Layer3Problems.lc2614PrimeInDiagonal(copy(g)), g);
        }
    }

    // 2615 Sum of Distances: every pair of places
    static void p2615() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 25), 0, t % 2 == 0 ? 2 : 9); long[] e = new long[a.length]; for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) if (a[i] == a[j]) e[i] += Math.abs(i - j); same(e, Layer3Problems.lc2615SumOfDistances(copy(a)), a); } }

    // 2657 Find the Prefix Common Array of Two Arrays: for each prefix, intersect two sets
    static void p2657() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[] a = perm(n), b = perm(n); for (int i = 0; i < n; i++) { a[i]++; b[i]++; } int[] e = new int[n];
            for (int i = 0; i < n; i++) { Set<Integer> x = new HashSet<>(), y = new HashSet<>(); for (int j = 0; j <= i; j++) { x.add(a[j]); y.add(b[j]); } x.retainAll(y); e[i] = x.size(); }
            same(e, Layer3Problems.lc2657FindThePrefixCommonArrayOfTwoArrays(copy(a), copy(b)), a, b);
        }
    }

    // 2671 Frequency Tracker: random operations against a map of counts scanned in full
    static void p2671() {
        for (int t = 0; t < 100; t++) {
            Layer3Problems.lc2671FrequencyTracker f = new Layer3Problems.lc2671FrequencyTracker(); Map<Integer, Integer> c = new HashMap<>(); List<String> log = new ArrayList<>();
            for (int k = 0; k < 150; k++) {
                int x = ri(1, 6), op = ri(0, 2);
                if (op == 0) { f.add(x); c.merge(x, 1, Integer::sum); log.add("add " + x); }
                else if (op == 1) { f.deleteOne(x); if (c.getOrDefault(x, 0) > 0) c.merge(x, -1, Integer::sum); log.add("del " + x); }
                else { int q = ri(1, 6); log.add("has " + q); same(c.containsValue(q), f.hasFrequency(q), log.subList(Math.max(0, log.size() - 15), log.size())); }
            }
        }
    }

    // ---- chunk 12: 25 problems, Layer3Problems.java from line 2973 (problem 2696) to problem 3238
    // 2696 Minimum String Length After Removing Substrings: delete any AB or CD until none is left
    static void p2696() { for (int t = 0; t < 500; t++) { String s = rs(ri(1, 25), "ABCD"), r = s, prev; do { prev = r; r = r.replace("AB", "").replace("CD", ""); } while (!r.equals(prev)); same(r.length(), Layer3Problems.lc2696MinimumStringLengthAfterRemovingSubstrings(s), s); } }

    // 2780 Minimum Index of a Valid Split: test every cut, counting both sides in full
    static int dom2780(List<Integer> l) { for (int x : l) if (Collections.frequency(l, x) * 2 > l.size()) return x; return Integer.MIN_VALUE; }
    static void p2780() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15), d = ri(1, 3); List<Integer> v = new ArrayList<>(); for (int i = 0; i < n / 2 + 1; i++) v.add(d); while (v.size() < n) v.add(ri(1, 4)); Collections.shuffle(v, rnd);
            int e = -1; for (int i = 0; i + 1 < n; i++) { if (dom2780(v.subList(0, i + 1)) == d && dom2780(v.subList(i + 1, n)) == d) { e = i; break; } }
            same(e, Layer3Problems.lc2780MinimumIndexOfAValidSplit(new ArrayList<>(v)), v);
        }
    }

    // 2784 Check if Array is Good: compare with the sorted row 1, 2, ..., n, n
    static void p2784() {
        for (int t = 0; t < 500; t++) {
            int[] a; if (t % 2 == 0) { int n = ri(1, 10); a = new int[n + 1]; for (int i = 0; i < n; i++) a[i] = i + 1; a[n] = n; if (t % 4 == 0) a[ri(0, n)] = ri(1, n + 1); shuffle(a); } else a = ia(ri(1, 8), 1, 6);
            int[] s = sorted(a); int n = s.length - 1; boolean e = n >= 1; if (e) { for (int i = 0; i < n; i++) if (s[i] != i + 1) e = false; if (s[n] != n) e = false; }
            same(e, Layer3Problems.lc2784CheckIfArrayIsGood(copy(a)), a);
        }
    }

    // 2810 Faulty Keyboard: type into a builder, reversing it at each i
    static void p2810() { for (int t = 0; t < 500; t++) { String s = rs(1, "ab") + rs(ri(0, 20), "abi"); StringBuilder sb = new StringBuilder(); for (char c : s.toCharArray()) { if (c == 'i') sb.reverse(); else sb.append(c); } same(sb.toString(), Layer3Problems.lc2810FaultyKeyboard(s), s); } }

    // 2816 Double a Number Represented as a Linked List: BigInteger times two
    static void p2816() {
        for (int t = 0; t < 400; t++) {
            java.math.BigInteger a = t < 10 ? java.math.BigInteger.valueOf(t) : new java.math.BigInteger(ri(1, 80), rnd); int[] d = a.toString().chars().map(c -> c - '0').toArray();
            same(a.shiftLeft(1).toString().chars().map(c -> c - '0').toArray(), vals(Layer3Problems.lc2816DoubleANumberRepresentedAsALinkedList(node(d))), d);
        }
    }

    // 2905 Find Indices With Index and Value Difference II: every pair; any valid pair is accepted, else [-1, -1]
    static void p2905() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 15), 0, 20); int id = ri(0, 6), vd = ri(0, 15); boolean any = false;
            for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) if (Math.abs(i - j) >= id && Math.abs(a[i] - a[j]) >= vd) any = true;
            int[] g = Layer3Problems.lc2905FindIndicesWithIndexAndValueDifferenceII(copy(a), id, vd);
            boolean ok = any ? g[0] >= 0 && g[0] < a.length && g[1] >= 0 && g[1] < a.length && Math.abs(g[0] - g[1]) >= id && Math.abs(a[g[0]] - a[g[1]]) >= vd : g[0] == -1 && g[1] == -1;
            check(ok, "input", a, id, vd, "a valid pair exists", any, "got", g);
        }
    }

    // 2908 Minimum Sum of Mountain Triplets I: every triple
    static void p2908() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(3, 20), 1, t % 2 == 0 ? 5 : 50); long e = -1;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] < a[j] && a[k] < a[j]) { long s = a[i] + a[j] + a[k]; if (e < 0 || s < e) e = s; }
            same(e, Layer3Problems.lc2908MinimumSumOfMountainTripletsI(copy(a)), a);
        }
    }

    // 2920 Maximum Points After Collecting Coins From All Nodes: every choice of paying or halving at each node
    static void p2920() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11); int[][] ed = treeEdges(n); int[] c = ia(n, 0, t % 2 == 0 ? 10000 : 20); int k = ri(0, t % 2 == 0 ? 3000 : 10);
            int[] par = new int[n]; Arrays.fill(par, -1); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] e : ed) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
            int[] order = new int[n]; boolean[] vis = new boolean[n]; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); vis[0] = true; int oi = 0; while (!q.isEmpty()) { int u = q.poll(); order[oi++] = u; for (int v : adj.get(u)) if (!vis[v]) { vis[v] = true; par[v] = u; q.add(v); } }
            long e = Long.MIN_VALUE;
            for (int m = 0; m < (1 << n); m++) {
                int[] halv = new int[n]; long s = 0;
                for (int u : order) { int above = u == 0 ? 0 : halv[par[u]]; boolean half = (m >> u & 1) == 1; long val = above >= 31 ? 0 : (long) c[u] >> above; s += half ? val / 2 : val - k; halv[u] = above + (half ? 1 : 0); }
                e = Math.max(e, s);
            }
            same(e, Layer3Problems.lc2920MaximumPointsAfterCollectingCoinsFromAllNodes(copy(ed), copy(c), k), ed, c, k);
        }
    }

    // 2924 Find Champion II: a team nobody reaches through any chain of wins; it must be the only one
    static void p2924() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8); int[] ord = perm(n); List<int[]> E = new ArrayList<>(); Set<String> s = new HashSet<>();
            for (int k = ri(0, 2 * n); k > 0; k--) { int i = ri(0, n - 1), j = ri(0, n - 1); if (i < j && s.add(i + "," + j)) E.add(new int[]{ord[i], ord[j]}); }
            boolean[][] reach = new boolean[n][n]; for (int[] x : E) reach[x[0]][x[1]] = true;
            for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (reach[i][k] && reach[k][j]) reach[i][j] = true;
            List<Integer> top = new ArrayList<>(); for (int v = 0; v < n; v++) { boolean beaten = false; for (int u = 0; u < n; u++) if (reach[u][v]) beaten = true; if (!beaten) top.add(v); }
            same(top.size() == 1 ? top.get(0) : -1, Layer3Problems.lc2924FindChampionII(n, E.toArray(new int[0][])), n, E);
        }
    }

    // 2925 Maximum Score After Applying Operations on a Tree: every set of nodes to empty, kept only when each root-to-leaf path keeps a value
    static void p2925() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[][] ed = treeEdges(n); int[] v = ia(n, 1, 50);
            int[] par = new int[n]; for (int[] e : ed) par[e[1]] = e[0]; boolean[] leaf = new boolean[n]; Arrays.fill(leaf, true); for (int i = 1; i < n; i++) leaf[par[i]] = false;
            long e = 0;
            for (int m = 0; m < (1 << n); m++) {
                boolean ok = true; for (int u = 0; u < n && ok; u++) if (leaf[u]) { boolean kept = false; for (int x = u; ; x = par[x]) { if ((m >> x & 1) == 0) kept = true; if (x == 0) break; } if (!kept) ok = false; }
                if (ok) { long s = 0; for (int u = 0; u < n; u++) if ((m >> u & 1) == 1) s += v[u]; e = Math.max(e, s); }
            }
            int[][] shuffled = copy(ed); for (int[] x : shuffled) if (rb()) { int z = x[0]; x[0] = x[1]; x[1] = z; }
            same(e, Layer3Problems.lc2925MaximumScoreAfterApplyingOperationsOnATree(shuffled, copy(v)), ed, v);
        }
    }

    // 3005 Count Elements With Maximum Frequency: count each value by scanning
    static void p3005() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 25), 1, 6); int top = 0; for (int x : a) { int c = 0; for (int y : a) if (y == x) c++; top = Math.max(top, c); } int e = 0; for (int x : a) { int c = 0; for (int y : a) if (y == x) c++; if (c == top) e++; } same(e, Layer3Problems.lc3005CountElementsWithMaximumFrequency(copy(a)), a); } }

    // 3039 Apply Operations to Make String Empty: run the rounds, remembering the text before each
    static void p3039() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), "abc"), cur = s, before = s;
            while (!cur.isEmpty()) { before = cur; boolean[] gone = new boolean[26]; StringBuilder nx = new StringBuilder(); for (char c : cur.toCharArray()) { if (!gone[c - 'a']) gone[c - 'a'] = true; else nx.append(c); } cur = nx.toString(); }
            same(before, Layer3Problems.lc3039ApplyOperationsToMakeStringEmpty(s), s);
        }
    }

    // 3046 Split the Array: try every way to choose half the places
    static void p3046() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(2 * ri(1, 6), 1, 5); int n = a.length; boolean e = false;
            for (int m = 0; m < (1 << n) && !e; m++) { if (Integer.bitCount(m) != n / 2) continue; Set<Integer> x = new HashSet<>(), y = new HashSet<>(); for (int i = 0; i < n; i++) ((m >> i & 1) == 1 ? x : y).add(a[i]); if (x.size() == n / 2 && y.size() == n / 2) e = true; }
            same(e, Layer3Problems.lc3046SplitTheArray(copy(a)), a);
        }
    }

    // 3117 Minimum Sum of Values by Dividing Array: every way to cut into the right number of pieces
    static void p3117() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] a = ia(n, 1, 15); int m = ri(1, Math.min(n, 4)); int[] want = new int[m];
            if (t % 2 == 0) { int[] cuts = sorted(distinct(m - 1, 1, n - 1)); int st = 0; for (int j = 0; j < m; j++) { int en = j < m - 1 ? cuts[j] : n; int and = -1; for (int i = st; i < en; i++) and &= a[i]; want[j] = and; st = en; } } else want = ia(m, 0, 15);
            long e = -1;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                if (Integer.bitCount(mask) != m - 1) continue; long s = 0; int st = 0, j = 0; boolean ok = true;
                for (int i = 0; i < n && ok; i++) if (i == n - 1 || (mask >> i & 1) == 1) { int and = -1; for (int q = st; q <= i; q++) and &= a[q]; if (and != want[j]) ok = false; s += a[i]; j++; st = i + 1; }
                if (ok && (e < 0 || s < e)) e = s;
            }
            same(e, Layer3Problems.lc3117MinimumSumOfValuesByDividingArray(copy(a), copy(want)), a, want);
        }
    }

    // 3130 Find All Possible Stable Binary Arrays II: every arrangement of the zeros and ones, kept when no run is longer than the limit
    static long count3130(int z, int o, int limit, int last, int run) {
        if (z == 0 && o == 0) return 1; long c = 0;
        if (z > 0 && !(last == 0 && run == limit)) c += count3130(z - 1, o, limit, 0, last == 0 ? run + 1 : 1);
        if (o > 0 && !(last == 1 && run == limit)) c += count3130(z, o - 1, limit, 1, last == 1 ? run + 1 : 1);
        return c;
    }
    static void p3130() {
        for (int t = 0; t < 300; t++) { int z = ri(1, 8), o = ri(1, 8), l = ri(1, 9); same(count3130(z, o, l, -1, 0) % 1000000007L, Layer3Problems.lc3130FindAllPossibleStableBinaryArraysII(z, o, l), z, o, l); }
        same(2L, Layer3Problems.lc3130FindAllPossibleStableBinaryArraysII(1, 1, 2), 1, 1, 2); same(1L, Layer3Problems.lc3130FindAllPossibleStableBinaryArraysII(1, 2, 1), 1, 2, 1); same(14L, Layer3Problems.lc3130FindAllPossibleStableBinaryArraysII(3, 3, 2), 3, 3, 2);
    }

    // 3147 Taking Maximum Energy From the Mystic Dungeon: walk from every start
    static void p3147() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 25), -1000, 1000); int k = ri(1, a.length); long e = Long.MIN_VALUE; for (int s = 0; s < a.length; s++) { long g = 0; for (int i = s; i < a.length; i += k) g += a[i]; e = Math.max(e, g); } same(e, Layer3Problems.lc3147TakingMaximumEnergyFromTheMysticDungeon(copy(a), k), a, k); } }

    // 3152 Special Array II: check every neighbour pair inside each range
    static void p3152() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 15), 1, 10); int[][] q = new int[ri(1, 8)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, a.length - 1); q[i] = new int[]{l, ri(l, a.length - 1)}; }
            boolean[] e = new boolean[q.length]; for (int i = 0; i < q.length; i++) { e[i] = true; for (int j = q[i][0]; j < q[i][1]; j++) if (a[j] % 2 == a[j + 1] % 2) e[i] = false; }
            same(e, Layer3Problems.lc3152SpecialArrayII(copy(a), copy(q)), a, q);
        }
    }

    // 3160 Find the Number of Distinct Colors Among the Balls: a map of ball to colour, distinct colours counted after each step
    static void p3160() {
        for (int t = 0; t < 300; t++) {
            int lim = ri(1, 10); int[][] q = new int[ri(1, 12)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, lim), ri(1, 5)};
            Map<Integer, Integer> col = new HashMap<>(); int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { col.put(q[i][0], q[i][1]); e[i] = new HashSet<>(col.values()).size(); }
            same(e, Layer3Problems.lc3160FindTheNumberOfDistinctColorsAmongTheBalls(lim, copy(q)), lim, q);
        }
    }

    // 3163 String Compression III: take up to nine of the same letter at a time
    static void p3163() { for (int t = 0; t < 400; t++) { String w = rs(ri(1, 40), t % 2 == 0 ? "a" : "ab"); StringBuilder e = new StringBuilder(); int i = 0; while (i < w.length()) { int j = i; while (j < w.length() && j - i < 9 && w.charAt(j) == w.charAt(i)) j++; e.append(j - i).append(w.charAt(i)); i = j; } same(e.toString(), Layer3Problems.lc3163StringCompressionIII(w), w); } }

    // 3169 Count Days Without Meetings: mark every busy day
    static void p3169() {
        for (int t = 0; t < 400; t++) {
            int days = ri(1, 60); int[][] m = new int[ri(1, 8)][]; for (int i = 0; i < m.length; i++) { int a = ri(1, days); m[i] = new int[]{a, ri(a, days)}; }
            boolean[] busy = new boolean[days + 1]; for (int[] x : m) for (int d = x[0]; d <= x[1]; d++) busy[d] = true; long e = 0; for (int d = 1; d <= days; d++) if (!busy[d]) e++;
            same(e, Layer3Problems.lc3169CountDaysWithoutMeetings(days, copy(m)), days, m);
        }
        same(999999998L, Layer3Problems.lc3169CountDaysWithoutMeetings(1000000000, new int[][]{{5, 5}, {1000000000, 1000000000}}), "two lone days in 1e9");
    }

    // 3174 Clear Digits: each digit removes the last kept letter (every digit has one, as the problem promises)
    static void p3174() {
        for (int t = 0; t < 500; t++) {
            StringBuilder in = new StringBuilder(); int letters = 0; for (int i = ri(1, 20); i > 0; i--) { if (letters > 0 && rb()) { in.append((char) ('0' + ri(0, 9))); letters--; } else { in.append((char) ('a' + ri(0, 2))); letters++; } }
            StringBuilder e = new StringBuilder(); for (char c : in.toString().toCharArray()) { if (Character.isDigit(c)) e.deleteCharAt(e.length() - 1); else e.append(c); }
            same(e.toString(), Layer3Problems.lc3174ClearDigits(in.toString()), in.toString());
        }
    }

    // 3177 Find the Maximum Length of a Good Subsequence II: every subsequence, changes counted
    static void p3177() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, 4); int k = ri(0, 4); long e = 0;
            for (int m = 1; m < (1 << a.length); m++) { int ch = 0, prev = -1; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { if (prev >= 0 && a[i] != prev) ch++; prev = a[i]; } if (ch <= k) e = Math.max(e, Integer.bitCount(m)); }
            same(e, Layer3Problems.lc3177FindTheMaximumLengthOfAGoodSubsequenceII(copy(a), k), a, k);
        }
    }

    // 3223 Minimum Length of String After Operations: a search over every operation on short texts
    static void p3223() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 9), "ab"); Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(s); seen.add(s); int e = s.length();
            while (!q.isEmpty()) {
                String x = q.poll(); e = Math.min(e, x.length());
                for (int i = 0; i < x.length(); i++) { int l = x.lastIndexOf(x.charAt(i), i - 1), r = x.indexOf(x.charAt(i), i + 1); if (i == 0 || l < 0 || r < 0) continue; String y = x.substring(0, l) + x.substring(l + 1, r) + x.substring(r + 1); if (seen.add(y)) q.add(y); }
            }
            same(e, Layer3Problems.lc3223MinimumLengthOfStringAfterOperations(s), s);
        }
    }

    // 3233 Find the Count of Numbers Which Are Not Special: count the proper divisors of every number in the range
    static boolean special3233(int x) { int c = 0; for (int d = 1; (long) d * d <= x; d++) if (x % d == 0) { if (d != x) c++; int o = x / d; if (o != d && o != x) c++; } return c == 2; }
    static void p3233() {
        for (int t = 0; t < 300; t++) {
            int l = t % 3 == 0 ? ri(1, 1000000000 - 300) : ri(1, 3000), r = l + ri(0, t % 3 == 0 ? 300 : 2000); long e = 0; for (int x = l; x <= r; x++) if (!special3233(x)) e++;
            same(e, Layer3Problems.lc3233FindTheCountOfNumbersWhichAreNotSpecial(l, r), l, r);
        }
        same(1000000000L - 3401, Layer3Problems.lc3233FindTheCountOfNumbersWhichAreNotSpecial(1, 1000000000), "1 to 1e9 (3401 primes below 31623)");
    }

    // 3238 Find the Number of Winning Players: count each player's picks of each colour in a map
    static void p3238() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 8); int[][] p = new int[ri(1, 25)][]; for (int i = 0; i < p.length; i++) p[i] = new int[]{ri(0, n - 1), ri(0, 3)};
            Map<String, Integer> c = new HashMap<>(); for (int[] x : p) c.merge(x[0] + "," + x[1], 1, Integer::sum); Set<Integer> win = new HashSet<>(); for (Map.Entry<String, Integer> x : c.entrySet()) { int pl = Integer.parseInt(x.getKey().split(",")[0]); if (x.getValue() > pl) win.add(pl); }
            same(win.size(), Layer3Problems.lc3238FindTheNumberOfWinningPlayers(n, copy(p)), n, p);
        }
    }

    // ---- chunk 13: 25 problems, Layer3Problems.java from line 3303 (problem 3249) to problem 3676
    // 3249 Count the Number of Good Nodes: subtree sizes by recursion from the root, each node's child sizes compared
    static int size3249(List<List<Integer>> adj, int u, int p, int[] good) { Set<Integer> sizes = new HashSet<>(); int s = 1; for (int v : adj.get(u)) if (v != p) { int c = size3249(adj, v, u, good); sizes.add(c); s += c; } if (sizes.size() <= 1) good[0]++; return s; }
    static void p3249() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20); int[][] ed = treeEdges(n); int[] perm = perm(n); for (int i = 0; i < n; i++) if (perm[i] == 0) { int z = perm[0]; perm[0] = 0; perm[i] = z; }
            for (int[] e : ed) { e[0] = perm[e[0]]; e[1] = perm[e[1]]; if (rb()) { int z = e[0]; e[0] = e[1]; e[1] = z; } }
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] e : ed) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
            int[] g = {0}; size3249(adj, 0, -1, g);
            same(g[0], Layer3Problems.lc3249CountTheNumberOfGoodNodes(copy(ed)), (Object) ed);
        }
    }

    // 3309 Maximum Possible Number by Binary Concatenation: all six orders
    static void p3309() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(3, 1, t % 2 == 0 ? 8 : 127); long e = 0; int[][] ps = {{0,1,2},{0,2,1},{1,0,2},{1,2,0},{2,0,1},{2,1,0}};
            for (int[] p : ps) e = Math.max(e, Long.parseLong(Integer.toBinaryString(a[p[0]]) + Integer.toBinaryString(a[p[1]]) + Integer.toBinaryString(a[p[2]]), 2));
            same(e, Layer3Problems.lc3309MaximumPossibleNumberByBinaryConcatenation(copy(a)), a);
        }
    }

    // 3320 Count The Number of Winning Sequences: every move list for Bob without a repeat in a row, points counted (F beats E, W beats F, E beats W)
    static long count3320(String s, int i, char last, int lead) {
        if (i == s.length()) return lead > 0 ? 1 : 0; long c = 0;
        for (char b : "FWE".toCharArray()) { if (b == last) continue; char a = s.charAt(i); int g = 0; if ((b == 'F' && a == 'E') || (b == 'W' && a == 'F') || (b == 'E' && a == 'W')) g = 1; else if ((a == 'F' && b == 'E') || (a == 'W' && b == 'F') || (a == 'E' && b == 'W')) g = -1; c += count3320(s, i + 1, b, lead + g); }
        return c;
    }
    static void p3320() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 8), "FWE"); same(count3320(s, 0, ' ', 0), Layer3Problems.lc3320CountTheNumberOfWinningSequences(s), s); } same(18L, Layer3Problems.lc3320CountTheNumberOfWinningSequences("FWEFW"), "FWEFW"); }

    // 3351 Sum of Good Subsequences: every subsequence whose neighbours differ by one, values added
    static void p3351() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 13), 0, t % 2 == 0 ? 3 : 6); long e = 0;
            for (int m = 1; m < (1 << a.length); m++) { boolean ok = true; int prev = -1; long s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { if (prev >= 0 && Math.abs(a[i] - a[prev]) != 1) ok = false; prev = i; s += a[i]; } if (ok) e += s; }
            same(e % 1000000007L, Layer3Problems.lc3351SumOfGoodSubsequences(copy(a)), a);
        }
    }

    // 3371 Identify the Largest Outlier in an Array: every choice of outlier place and sum place
    static void p3371() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 12); int[] a = new int[n]; long s = 0; for (int i = 0; i < n - 2; i++) { a[i] = ri(-20, 20); s += a[i]; } a[n - 2] = (int) s; a[n - 1] = ri(-60, 60); shuffle(a);
            long e = Long.MIN_VALUE;
            for (int o = 0; o < n; o++) for (int q = 0; q < n; q++) { if (o == q) continue; long r = 0; for (int i = 0; i < n; i++) if (i != o && i != q) r += a[i]; if (r == a[q]) e = Math.max(e, a[o]); }
            same((int) e, Layer3Problems.lc3371IdentifyTheLargestOutlierInAnArray(copy(a)), a);
        }
    }

    // 3394 Check if Grid can be Cut into Sections: every pair of cut lines on both axes
    static void p3394() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 7); boolean[][] used = new boolean[n][n]; List<int[]> rs = new ArrayList<>();
            for (int k = 0; k < 30 && rs.size() < 8; k++) { int x0 = ri(0, n - 1), y0 = ri(0, n - 1), x1 = ri(x0 + 1, Math.min(n, x0 + 3)), y1 = ri(y0 + 1, Math.min(n, y0 + 3)); boolean free = true; for (int x = x0; x < x1; x++) for (int y = y0; y < y1; y++) if (used[x][y]) free = false; if (!free) continue; for (int x = x0; x < x1; x++) for (int y = y0; y < y1; y++) used[x][y] = true; rs.add(new int[]{x0, y0, x1, y1}); }
            if (rs.size() < 3) { t--; continue; }
            int[][] r = rs.toArray(new int[0][]); boolean e = false;
            for (int ax = 0; ax < 2; ax++) for (int c1 = 1; c1 < n; c1++) for (int c2 = c1 + 1; c2 < n; c2++) { boolean ok = true; int[] cnt = new int[3]; for (int[] x : r) { int lo = x[ax], hi = x[ax + 2]; if ((lo < c1 && c1 < hi) || (lo < c2 && c2 < hi)) ok = false; else cnt[hi <= c1 ? 0 : hi <= c2 ? 1 : 2]++; } if (ok && cnt[0] > 0 && cnt[1] > 0 && cnt[2] > 0) e = true; }
            same(e, Layer3Problems.lc3394CheckIfGridCanBeCutIntoSections(n, copy(r)), n, r);
        }
    }

    // 3427 Sum of Variable Length Subarrays: add each stretch directly
    static void p3427() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 25), 1, 1000); long e = 0; for (int i = 0; i < a.length; i++) for (int j = Math.max(0, i - a[i]); j <= i; j++) e += a[j]; same(e, Layer3Problems.lc3427SumOfVariableLengthSubarrays(copy(a)), a); } }

    // 3438 Find Valid Pair of Adjacent Digits in String: count each digit by scanning, then check each neighbour pair
    static void p3438() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(2, 15), t % 2 == 0 ? "123" : "1223334"); String e = "";
            for (int i = 0; i + 1 < s.length(); i++) { char a = s.charAt(i), b = s.charAt(i + 1); if (a == b) continue; long ca = s.chars().filter(c -> c == a).count(), cb = s.chars().filter(c -> c == b).count(); if (ca == a - '0' && cb == b - '0') { e = s.substring(i, i + 2); break; } }
            same(e, Layer3Problems.lc3438FindValidPairOfAdjacentDigitsInString(s), s);
        }
    }

    // 3441 Minimum Cost Good Caption: every way to cut into runs of three or more and every letter for each run; least cost, then the smallest text
    static String best3441; static long cost3441;
    static void runs3441(String c, int at, StringBuilder cur, long cost) {
        if (cost > cost3441) return;
        if (at == c.length()) { String s = cur.toString(); if (cost < cost3441 || (cost == cost3441 && s.compareTo(best3441) < 0)) { cost3441 = cost; best3441 = s; } return; }
        for (int len = 3; at + len <= c.length(); len++) for (char d = 'a'; d <= 'z'; d++) { long k = 0; for (int i = at; i < at + len; i++) k += Math.abs(c.charAt(i) - d); int keep = cur.length(); for (int i = 0; i < len; i++) cur.append(d); runs3441(c, at + len, cur, cost + k); cur.setLength(keep); }
    }
    static void p3441() {
        for (int t = 0; t < 150; t++) {
            String c = rs(ri(1, 8), t % 2 == 0 ? "abz" : "cdfh"); best3441 = ""; cost3441 = Long.MAX_VALUE;
            if (c.length() >= 3) runs3441(c, 0, new StringBuilder(), 0);
            same(best3441, Layer3Problems.lc3441MinimumCostGoodCaption(c), c);
        }
    }

    // 3442 Maximum Difference Between Even and Odd Frequency I: count with a map, then every odd count against every even count
    static void p3442() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(3, 20), "abcd"); Map<Character, Integer> c = new HashMap<>(); for (char x : s.toCharArray()) c.merge(x, 1, Integer::sum);
            boolean hasO = false, hasE = false; for (int v : c.values()) { if (v % 2 == 1) hasO = true; else hasE = true; } if (!hasO || !hasE) { t--; continue; }
            long e = Long.MIN_VALUE; for (int x : c.values()) for (int y : c.values()) if (x % 2 == 1 && y % 2 == 0) e = Math.max(e, x - y);
            same(e, Layer3Problems.lc3442MaximumDifferenceBetweenEvenAndOddFrequencyI(s), s);
        }
    }

    // 3483 Unique 3-Digit Even Numbers: every ordered choice of three different cards
    static void p3483() {
        for (int t = 0; t < 400; t++) {
            int[] d = ia(ri(3, 8), 0, 9); Set<Integer> s = new HashSet<>();
            for (int i = 0; i < d.length; i++) for (int j = 0; j < d.length; j++) for (int k = 0; k < d.length; k++) if (i != j && j != k && i != k && d[i] != 0 && d[k] % 2 == 0) s.add(d[i] * 100 + d[j] * 10 + d[k]);
            same(s.size(), Layer3Problems.lc3483Unique3DigitEvenNumbers(copy(d)), d);
        }
    }

    // 3500 Minimum Cost to Divide Array Into Subarrays: every way to cut; piece i (from 1) l..r costs (sum of nums up to r + k*i) * (sum of cost l..r)
    static void p3500() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[] a = ia(n, 1, 20), c = ia(n, 1, 20); int k = ri(1, 20); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << (n - 1)); m++) { long tot = 0; int st = 0, piece = 0; for (int r = 0; r < n; r++) if (r == n - 1 || (m >> r & 1) == 1) { piece++; long sn = 0, sc = 0; for (int i = 0; i <= r; i++) sn += a[i]; for (int i = st; i <= r; i++) sc += c[i]; tot += (sn + (long) k * piece) * sc; st = r + 1; } e = Math.min(e, tot); }
            same(e, Layer3Problems.lc3500MinimumCostToDivideArrayIntoSubarrays(copy(a), copy(c), k), a, c, k);
        }
    }

    // 3509 Maximum Product of Subsequences With an Alternating Sum Equal to K: every non-empty subsequence
    static void p3509() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 0, 6); int k = ri(-8, 8), lim = ri(1, 200); long e = -1;
            for (int m = 1; m < (1 << a.length); m++) { long sum = 0, prod = 1; int idx = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { sum += idx % 2 == 0 ? a[i] : -a[i]; prod *= a[i]; idx++; } if (sum == k && prod <= lim) e = Math.max(e, prod); }
            same(e, Layer3Problems.lc3509MaximumProductOfSubsequencesWithAnAlternatingSumEqualToK(copy(a), k, lim), a, k, lim);
        }
    }

    // 3538 Merge Operations for Minimum Travel Time: every set of k inner signs to merge; a kept sign's pace adds the merged signs just before it
    static void p3538() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10); int[] pos = sorted(distinct(n, 1, 40)); pos[0] = 0; int l = pos[n - 1] = Math.max(pos[n - 1], pos[n - 2] + 1); pos = sorted(pos);
            int[] tm = ia(n, 1, 10); int k = ri(0, n - 2); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << n); m++) {
                if ((m & 1) != 0 || (m >> (n - 1) & 1) != 0 || Integer.bitCount(m) != k) continue;
                List<Integer> kept = new ArrayList<>(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 0) kept.add(i);
                long tot = 0; for (int q = 0; q + 1 < kept.size(); q++) { int i = kept.get(q); long pace = 0; for (int j = (q == 0 ? 0 : kept.get(q - 1) + 1); j <= i; j++) pace += tm[j]; tot += (long) (pos[kept.get(q + 1)] - pos[i]) * pace; }
                e = Math.min(e, tot);
            }
            same(e, Layer3Problems.lc3538MergeOperationsForMinimumTravelTime(pos[n - 1], n, k, copy(pos), copy(tm)), pos, tm, k);
        }
    }

    // 3541 Find Most Frequent Vowel and Consonant: count each letter by scanning
    static void p3541() { for (int t = 0; t < 500; t++) { String s = rs(ri(1, 25), "aebxyu"); long v = 0, c = 0; for (char x = 'a'; x <= 'z'; x++) { final char xx = x; long n = s.chars().filter(q -> q == xx).count(); if ("aeiou".indexOf(x) >= 0) v = Math.max(v, n); else c = Math.max(c, n); } same(v + c, Layer3Problems.lc3541FindMostFrequentVowelAndConsonant(s), s); } }

    // 3544 Subtree Inversion Sum: every set of nodes to invert whose chosen nodes on any root path are at least k apart in depth
    static void p3544() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 11); int[][] ed = treeEdges(n); int[] v = ia(n, -20, 20); int k = ri(1, 3);
            int[] par = new int[n], dep = new int[n]; par[0] = -1; for (int[] e : ed) par[e[1]] = e[0]; for (int i = 1; i < n; i++) dep[i] = dep[par[i]] + 1;
            long best = Long.MIN_VALUE;
            for (int m = 0; m < (1 << n); m++) {
                boolean ok = true; long s = 0;
                for (int u = 0; u < n && ok; u++) { int flips = 0; for (int x = u; x >= 0; x = par[x]) if ((m >> x & 1) == 1) { flips++; if (x != u && (m >> u & 1) == 1 && dep[u] - dep[x] < k) ok = false; } s += flips % 2 == 0 ? v[u] : -v[u]; }
                if (ok) best = Math.max(best, s);
            }
            int[][] sh = copy(ed); for (int[] x : sh) if (rb()) { int z = x[0]; x[0] = x[1]; x[1] = z; }
            same(best, Layer3Problems.lc3544SubtreeInversionSum(sh, copy(v), k), ed, v, k);
        }
    }

    // 3551 Minimum Swaps to Sort by Digit Sum: a breadth-first search over swaps until the row is in the wanted order
    static int ds3551(int x) { int s = 0; while (x > 0) { s += x % 10; x /= 10; } return s; }
    static void p3551() {
        for (int t = 0; t < 200; t++) {
            int[] a = distinct(ri(1, 6), 1, 200); Integer[] w = new Integer[a.length]; for (int i = 0; i < a.length; i++) w[i] = a[i];
            Arrays.sort(w, (x, y) -> ds3551(x) != ds3551(y) ? ds3551(x) - ds3551(y) : x - y); String goal = Arrays.toString(w);
            Map<String, Integer> dist = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(a.clone()); dist.put(Arrays.toString(a), 0); int e = -1;
            while (!q.isEmpty()) { int[] x = q.poll(); int d = dist.get(Arrays.toString(x)); if (Arrays.toString(x).equals(goal)) { e = d; break; } for (int i = 0; i < x.length; i++) for (int j = i + 1; j < x.length; j++) { int[] y = x.clone(); int z = y[i]; y[i] = y[j]; y[j] = z; if (dist.putIfAbsent(Arrays.toString(y), d + 1) == null) q.add(y); } }
            same(e, Layer3Problems.lc3551MinimumSwapsToSortByDigitSum(copy(a)), a);
        }
    }

    // 3561 Resulting String After Adjacent Removals: remove the leftmost pair of alphabet neighbours (z next to a) until none is left
    static void p3561() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 20), t % 2 == 0 ? "abc" : "azyb"), r = s;
            while (true) { int i = 0; for (; i + 1 < r.length(); i++) { int d = Math.abs(r.charAt(i) - r.charAt(i + 1)); if (d == 1 || d == 25) break; } if (i + 1 >= r.length()) break; r = r.substring(0, i) + r.substring(i + 2); }
            same(r, Layer3Problems.lc3561ResultingStringAfterAdjacentRemovals(s), s);
        }
    }

    // 3579 Minimum Steps to Convert String with Operations: every way to cut; per piece, with or without a reversal, mismatches less the largest set of crossed pairs found by trying every pairing
    static int match3579(List<int[]> w, boolean[] used, int i) {
        while (i < w.size() && used[i]) i++; if (i >= w.size()) return 0; used[i] = true; int best = match3579(w, used, i + 1);
        for (int j = i + 1; j < w.size(); j++) if (!used[j] && w.get(i)[0] == w.get(j)[1] && w.get(i)[1] == w.get(j)[0]) { used[j] = true; best = Math.max(best, 1 + match3579(w, used, i + 1)); used[j] = false; }
        used[i] = false; return best;
    }
    static int piece3579(String a, String b) { List<int[]> w = new ArrayList<>(); for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i)) w.add(new int[]{a.charAt(i), b.charAt(i)}); return w.size() - match3579(w, new boolean[w.size()], 0); }
    static void p3579() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 8); String a = rs(n, "abc"), b = rs(n, "abc"); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << (n - 1)); m++) { long tot = 0; int st = 0; for (int i = 0; i < n; i++) if (i == n - 1 || (m >> i & 1) == 1) { String x = a.substring(st, i + 1), y = b.substring(st, i + 1); tot += Math.min(piece3579(x, y), 1 + piece3579(new StringBuilder(x).reverse().toString(), y)); st = i + 1; } e = Math.min(e, tot); }
            same(e, Layer3Problems.lc3579MinimumStepsToConvertStringWithOperations(a, b), a, b);
        }
    }

    // 3584 Maximum Product of First and Last Elements of a Subsequence: every first and last place far enough apart
    static void p3584() {
        for (int t = 0; t < 500; t++) {
            int[] a = ia(ri(1, 20), -100000, 100000); int m = ri(1, a.length); long e = Long.MIN_VALUE;
            for (int i = 0; i < a.length; i++) for (int j = i + m - 1; j < a.length; j++) e = Math.max(e, (long) a[i] * a[j]);
            same(e, Layer3Problems.lc3584MaximumProductOfFirstAndLastElementsOfASubsequence(copy(a), m), a, m);
        }
    }

    // 3612 Process String with Special Operations I: follow the rules with a plain string
    static void p3612() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 14), t % 2 == 0 ? "ab*#%" : "abc*%"); String r = "";
            for (char c : s.toCharArray()) { if (c == '*') { if (!r.isEmpty()) r = r.substring(0, r.length() - 1); } else if (c == '#') r = r + r; else if (c == '%') r = new StringBuilder(r).reverse().toString(); else r = r + c; }
            same(r, Layer3Problems.lc3612ProcessStringWithSpecialOperationsI(s), s);
        }
    }

    // 3613 Minimize Maximum Component Cost: try each weight as the cap, keep the edges not above it, count pieces with a search
    static void p3613() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10); List<int[]> E = new ArrayList<>(); for (int c = ri(0, 2 * n); c > 0; c--) { int a = ri(0, n - 1), b = ri(0, n - 1); if (a != b) E.add(new int[]{a, b, ri(1, 20)}); } int k = ri(1, n);
            List<Integer> caps = new ArrayList<>(); caps.add(0); for (int[] x : E) caps.add(x[2]); Collections.sort(caps); int e = -1;
            for (int cap : caps) { boolean[] seen = new boolean[n]; int pieces = 0; for (int s = 0; s < n; s++) { if (seen[s]) continue; pieces++; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); seen[s] = true; while (!q.isEmpty()) { int u = q.poll(); for (int[] x : E) if (x[2] <= cap) { int v = x[0] == u ? x[1] : x[1] == u ? x[0] : -1; if (v >= 0 && !seen[v]) { seen[v] = true; q.add(v); } } } } if (pieces <= k) { e = cap; break; } }
            if (e < 0) { t--; continue; }
            same(e, Layer3Problems.lc3613MinimizeMaximumComponentCost(n, E.toArray(new int[0][]), k), n, E, k);
        }
    }

    // 3659 Partition Array Into K-Distinct Groups: place the values one by one into groups, trying every group with room and no copy
    static boolean place3659(int[] a, int i, List<Set<Integer>> g, int k) { if (i == a.length) return true; for (Set<Integer> s : g) if (s.size() < k && !s.contains(a[i])) { s.add(a[i]); if (place3659(a, i + 1, g, k)) return true; s.remove(a[i]); if (s.isEmpty()) break; } return false; }
    static void p3659() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 10), 1, t % 2 == 0 ? 3 : 5); int k = ri(1, a.length); boolean e = false;
            if (a.length % k == 0) { List<Set<Integer>> g = new ArrayList<>(); for (int i = 0; i < a.length / k; i++) g.add(new HashSet<>()); e = place3659(a, 0, g, k); }
            same(e, Layer3Problems.lc3659PartitionArrayIntoKDistinctGroups(copy(a), k), a, k);
        }
    }

    // 3660 Jump Game IX: a search from every start over the allowed jumps
    static void p3660() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 1, 20); int n = a.length; int[] e = new int[n];
            for (int s = 0; s < n; s++) { boolean[] v = new boolean[n]; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); v[s] = true; int best = a[s]; while (!q.isEmpty()) { int i = q.poll(); best = Math.max(best, a[i]); for (int j = 0; j < n; j++) if (!v[j] && ((j > i && a[j] < a[i]) || (j < i && a[j] > a[i]))) { v[j] = true; q.add(j); } } e[s] = best; }
            same(e, Layer3Problems.lc3660JumpGameIX(copy(a)), a);
        }
    }

    // 3676 Count Bowl Subarrays: every stretch of three or more, ends compared with the inside (distinct values)
    static void p3676() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(1, 20), 1, 100); long e = 0;
            for (int l = 0; l < a.length; l++) for (int r = l + 2; r < a.length; r++) { int mx = 0; for (int i = l + 1; i < r; i++) mx = Math.max(mx, a[i]); if (Math.min(a[l], a[r]) > mx) e++; }
            same(e, Layer3Problems.lc3676CountBowlSubarrays(copy(a)), a);
        }
    }

    // ---- chunk 14: 25 problems, Layer3Problems.java from line 3735 (problem 3686) to problem 617
    // 3686 Number of Stable Subsequences: every non-empty subsequence, checked for three same-parity neighbours
    static void p3686() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 13), 1, 9); long e = 0;
            for (int m = 1; m < (1 << a.length); m++) { int r = 0, lastP = -1; boolean ok = true; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { int p = a[i] % 2; r = p == lastP ? r + 1 : 1; lastP = p; if (r >= 3) ok = false; } if (ok) e++; }
            same(e % 1000000007L, Layer3Problems.lc3686NumberOfStableSubsequences(copy(a)), a);
        }
    }

    // 3692 Majority Frequency Characters: group the letters by count with a map; the biggest group, the higher count on a tie (letters in any order)
    static void p3692() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), "abcde"); Map<Character, Integer> c = new HashMap<>(); for (char x : s.toCharArray()) c.merge(x, 1, Integer::sum);
            Map<Integer, List<Character>> g = new HashMap<>(); for (Map.Entry<Character, Integer> x : c.entrySet()) g.computeIfAbsent(x.getValue(), k -> new ArrayList<>()).add(x.getKey());
            int best = -1; for (int k : g.keySet()) if (best < 0 || g.get(k).size() > g.get(best).size() || (g.get(k).size() == g.get(best).size() && k > best)) best = k;
            List<Character> e = new ArrayList<>(g.get(best)); Collections.sort(e); StringBuilder sb = new StringBuilder(); for (char x : e) sb.append(x);
            char[] got = Layer3Problems.lc3692MajorityFrequencyCharacters(s).toCharArray(); Arrays.sort(got);
            same(sb.toString(), new String(got), s);
        }
    }

    // 3699 Number of ZigZag Arrays I: every array of values from l to r, kept when the steps go strictly up and down in turn
    static long zig3699(int n, int l, int r, int prev, int dir, int len) { if (len == n) return 1; long c = 0; for (int v = l; v <= r; v++) { if (len == 0) c += zig3699(n, l, r, v, 0, 1); else if (v != prev) { int d = v > prev ? 1 : -1; if (dir == 0 || d == -dir) c += zig3699(n, l, r, v, d, len + 1); } } return c; }
    static void p3699() { for (int t = 0; t < 200; t++) { int n = ri(1, 7), l = ri(1, 10), r = l + ri(0, 4); same(zig3699(n, l, r, 0, 0, 0) % 1000000007L, Layer3Problems.lc3699NumberOfZigzagArraysI(n, l, r), n, l, r); } }

    // 3702 Longest Subsequence With Non-Zero Bitwise XOR: every subsequence
    static void p3702() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 0, t % 2 == 0 ? 3 : 1); int e = 0; for (int m = 1; m < (1 << a.length); m++) { int x = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) x ^= a[i]; if (x != 0) e = Math.max(e, Integer.bitCount(m)); } same(e, Layer3Problems.lc3702LongestSubsequenceWithNonZeroBitwiseXor(copy(a)), a); } }

    // 3703 Remove K-Balanced Substrings: take out the leftmost k opens then k closes until none is left
    static void p3703() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(1, 20), "()"); int k = ri(1, 3); String pat = "(".repeat(k) + ")".repeat(k), r = s;
            while (r.contains(pat)) { int i = r.indexOf(pat); r = r.substring(0, i) + r.substring(i + 2 * k); }
            same(r, Layer3Problems.lc3703RemoveKBalancedSubstrings(s, k), s, k);
        }
    }

    // 3712 Sum of Elements With Frequency Divisible by K: count each value by scanning
    static void p3712() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 20), 1, 6); int k = ri(1, 4); long e = 0; for (int x : a) { int c = 0; for (int y : a) if (y == x) c++; if (c % k == 0) e += x; } same(e, Layer3Problems.lc3712SumOfElementsWithFrequencyDivisibleByK(copy(a), k), a, k); } }

    // 3713 Longest Balanced Substring I: every stretch counted with a map
    static void p3713() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 20), t % 2 == 0 ? "ab" : "abc"); long e = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) { Map<Character, Integer> c = new HashMap<>(); for (char x : s.substring(i, j).toCharArray()) c.merge(x, 1, Integer::sum); if (new HashSet<>(c.values()).size() == 1) e = Math.max(e, j - i); }
            same(e, Layer3Problems.lc3713LongestBalancedSubstringI(s), s);
        }
    }

    // 3746 Minimum String Length After Balanced Removals: a search over every removal of a stretch with as many a's as b's
    static void p3746() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 10), "ab"); Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(s); seen.add(s); int e = s.length();
            while (!q.isEmpty()) { String x = q.poll(); e = Math.min(e, x.length()); for (int i = 0; i < x.length(); i++) { int d = 0; for (int j = i; j < x.length(); j++) { d += x.charAt(j) == 'a' ? 1 : -1; if (d == 0) { String y = x.substring(0, i) + x.substring(j + 1); if (seen.add(y)) q.add(y); } } } }
            same(e, Layer3Problems.lc3746MinimumStringLengthAfterBalancedRemovals(s), s);
        }
    }

    // 116 Populating Next Right Pointers in Each Node: the levels of a perfect tree, each read left to right as a chain
    static void p116() {
        for (int t = 0; t < 200; t++) {
            int h = ri(0, 6); int n = (1 << h) - 1; Integer[] lv = new Integer[n]; for (int i = 0; i < n; i++) lv[i] = ri(-1000, 1000); Layer2.TreeNode r = n == 0 ? null : Layer2.tree(lv);
            List<List<Integer>> e = new ArrayList<>(); lv102(r, 0, e); List<List<Integer>> got = new ArrayList<>(); for (Layer1.ListNode c : Layer3Problems.lc116PopulatingNextRightPointersInEachNode(copyTree(r))) got.add(list(vals(c)));
            same(e, got, levels(r));
        }
    }

    // 117 Populating Next Right Pointers in Each Node II: the levels of any tree, each read as a chain
    static void p117() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 25), -100, 100); List<List<Integer>> e = new ArrayList<>(); lv102(r, 0, e); List<List<Integer>> got = new ArrayList<>(); for (Layer1.ListNode c : Layer3Problems.lc117PopulatingNextRightPointersInEachNodeII(copyTree(r))) got.add(list(vals(c)));
            same(e, got, levels(r));
        }
    }

    // 223 Rectangle Area: count every unit cell covered by either rectangle
    static void p223() {
        for (int t = 0; t < 500; t++) {
            int ax1 = ri(-10, 10), ay1 = ri(-10, 10), ax2 = ri(ax1, 10), ay2 = ri(ay1, 10), bx1 = ri(-10, 10), by1 = ri(-10, 10), bx2 = ri(bx1, 10), by2 = ri(by1, 10); long e = 0;
            for (int x = -10; x < 10; x++) for (int y = -10; y < 10; y++) if ((x >= ax1 && x < ax2 && y >= ay1 && y < ay2) || (x >= bx1 && x < bx2 && y >= by1 && y < by2)) e++;
            same(e, Layer3Problems.lc223RectangleArea(ax1, ay1, ax2, ay2, bx1, by1, bx2, by2), ax1, ay1, ax2, ay2, bx1, by1, bx2, by2);
        }
        same(4000000000000000000L, Layer3Problems.lc223RectangleArea(-1000000000, -1000000000, 1000000000, 1000000000, -1000000000, -1000000000, 1000000000, 1000000000), "two equal squares of side 2e9");
    }

    // 328 Odd Even Linked List: values at places 1, 3, 5, ... then 2, 4, 6, ...
    static void p328() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(0, 25), -100, 100); List<Integer> e = new ArrayList<>(); for (int i = 0; i < a.length; i += 2) e.add(a[i]); for (int i = 1; i < a.length; i += 2) e.add(a[i]); same(e, vals(Layer3Problems.lc328OddEvenLinkedList(node(a))), a); } }

    // 349 Intersection of Two Arrays: sets, retainAll (order free)
    static void p349() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 15), 0, 10), b = ia(ri(1, 15), 0, 10); TreeSet<Integer> s = new TreeSet<>(list(a)); s.retainAll(list(b)); same(new ArrayList<>(s), sorted(Layer3Problems.lc349IntersectionOfTwoArrays(copy(a), copy(b))), a, b); } }

    // 389 Find the Difference: take each letter of s out of a list made from t
    static void p389() {
        for (int t = 0; t < 500; t++) {
            String s = rs(ri(0, 15), "abcz"); char add = (char) ('a' + ri(0, 25)); List<Character> l = new ArrayList<>(); for (char c : s.toCharArray()) l.add(c); l.add(add); Collections.shuffle(l, rnd); StringBuilder sb = new StringBuilder(); for (char c : l) sb.append(c);
            List<Character> rest = new ArrayList<>(l); for (char c : s.toCharArray()) rest.remove((Character) c);
            same(rest.get(0), Layer3Problems.lc389FindTheDifference(s, sb.toString()), s, sb.toString());
        }
    }

    // a random tree with any number of children per node: node 0 is the root, kids in order
    static List<List<Integer>> nary(int n) { List<List<Integer>> k = new ArrayList<>(); for (int i = 0; i < n; i++) k.add(new ArrayList<>()); for (int i = 1; i < n; i++) k.get(ri(0, i - 1)).add(i); return k; }

    // 429 N-ary Tree Level Order Traversal: depth recursion over the child lists
    static void lv429(int[] val, List<List<Integer>> k, int u, int d, List<List<Integer>> out) { if (out.size() == d) out.add(new ArrayList<>()); out.get(d).add(val[u]); for (int v : k.get(u)) lv429(val, k, v, d + 1, out); }
    static void p429() { for (int t = 0; t < 400; t++) { int n = ri(1, 25); List<List<Integer>> k = nary(n); int[] v = ia(n, -100, 100); List<List<Integer>> e = new ArrayList<>(); lv429(v, k, 0, 0, e); same(e, Layer3Problems.lc429NAryTreeLevelOrderTraversal(copy(v), k, 0), v, k); } }

    // 436 Find Right Interval: for each interval look at every start
    static void p436() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[] st = distinct(n, -30, 30); int[][] iv = new int[n][]; for (int i = 0; i < n; i++) iv[i] = new int[]{st[i], st[i] + ri(0, 15)};
            int[] e = new int[n]; for (int i = 0; i < n; i++) { e[i] = -1; for (int j = 0; j < n; j++) if (iv[j][0] >= iv[i][1] && (e[i] < 0 || iv[j][0] < iv[e[i]][0])) e[i] = j; }
            same(e, Layer3Problems.lc436FindRightInterval(copy(iv)), iv);
        }
    }

    // 457 Circular Array Loop: from each start follow the jumps while they keep one direction; a revisit closes a loop, which must be longer than one
    static void p457() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 10); int[] a = new int[n]; for (int i = 0; i < n; i++) { a[i] = ri(1, 12) * (rb() ? 1 : -1); if (t % 3 == 0) a[i] = ri(1, 3) * (i % 2 == 0 || rb() ? 1 : -1); }
            boolean e = false;
            for (int s = 0; s < n && !e; s++) {
                List<Integer> path = new ArrayList<>(); int i = s;
                while (true) { if (Integer.signum(a[i]) != Integer.signum(a[s])) break; int at = path.indexOf(i); if (at >= 0) { if (path.size() - at > 1) e = true; break; } path.add(i); i = Math.floorMod(i + a[i], n); }
            }
            same(e, Layer3Problems.lc457CircularArrayLoop(copy(a)), a);
        }
    }

    // 488 Zuma Game: try every ball from the hand at every place, clearing runs of three or more after each, remembering seen states
    static String shrink488(String s) { for (int i = 0; i < s.length(); ) { int j = i; while (j < s.length() && s.charAt(j) == s.charAt(i)) j++; if (j - i >= 3) return shrink488(s.substring(0, i) + s.substring(j)); i = j; } return s; }
    static int zuma488(String b, String h, Map<String, Integer> memo) {
        if (b.isEmpty()) return 0; if (h.isEmpty()) return 99; String key = b + "|" + h; Integer m = memo.get(key); if (m != null) return m; int best = 99;
        for (int j = 0; j < h.length(); j++) for (int i = 0; i <= b.length(); i++) best = Math.min(best, 1 + zuma488(shrink488(b.substring(0, i) + h.charAt(j) + b.substring(i)), h.substring(0, j) + h.substring(j + 1), memo));
        memo.put(key, best); return best;
    }
    static void p488() {
        for (int t = 0; t < 120; t++) {
            String b; do b = rs(ri(1, 7), "RYB"); while (!shrink488(b).equals(b)); String h = rs(ri(1, 4), "RYB");
            int e = zuma488(b, h, new HashMap<>()); same(e > 5 ? -1 : e, Layer3Problems.lc488ZumaGame(b, h), b, h);
        }
        same(2, Layer3Problems.lc488ZumaGame("RRWWRRBBRR", "WB"), "RRWWRRBBRR", "WB");   // needs a ball placed between two alike
    }

    // 519 Random Flip Matrix: flip every cell of small grids; each cell must come exactly once and inside the grid
    static void p519() {
        for (int t = 0; t < 200; t++) {
            int r = ri(1, 8), c = ri(1, 8); Layer3Problems.lc519RandomFlip f = new Layer3Problems.lc519RandomFlip(r, c, new Random(t)); Set<Integer> seen = new HashSet<>(); boolean ok = true;
            for (int k = 0; k < r * c; k++) { int[] x = f.flip(); if (x[0] < 0 || x[0] >= r || x[1] < 0 || x[1] >= c || !seen.add(x[0] * c + x[1])) ok = false; }
            check(ok && seen.size() == r * c, "grid", r, c);
        }
        Layer3Problems.lc519RandomFlip big = new Layer3Problems.lc519RandomFlip(10000, 10000, new Random(7)); Set<Long> s = new HashSet<>(); boolean ok = true;
        for (int k = 0; k < 1000; k++) { int[] x = big.flip(); if (x[0] < 0 || x[0] >= 10000 || x[1] < 0 || x[1] >= 10000 || !s.add(x[0] * 10000L + x[1])) ok = false; }
        check(ok, "1000 flips of a 10000 by 10000 grid");
    }

    // 559 Maximum Depth of N-ary Tree: depth by a breadth-first walk
    static void p559() { for (int t = 0; t < 400; t++) { int n = ri(1, 25); List<List<Integer>> k = nary(n); int[] v = new int[n]; List<List<Integer>> lv = new ArrayList<>(); lv429(v, k, 0, 0, lv); same(lv.size(), Layer3Problems.lc559MaximumDepthOfNAryTree(k, 0), k); } }

    // 589 N-ary Tree Preorder Traversal: node, then each child in order
    static void pre589(int[] v, List<List<Integer>> k, int u, List<Integer> out) { out.add(v[u]); for (int c : k.get(u)) pre589(v, k, c, out); }
    static void p589() { for (int t = 0; t < 400; t++) { int n = ri(1, 25); List<List<Integer>> k = nary(n); int[] v = ia(n, -100, 100); List<Integer> e = new ArrayList<>(); pre589(v, k, 0, e); same(e, Layer3Problems.lc589NAryTreePreorderTraversal(copy(v), k, 0), v, k); } }

    // 590 N-ary Tree Postorder Traversal: each child in order, then the node
    static void post590(int[] v, List<List<Integer>> k, int u, List<Integer> out) { for (int c : k.get(u)) post590(v, k, c, out); out.add(v[u]); }
    static void p590() { for (int t = 0; t < 400; t++) { int n = ri(1, 25); List<List<Integer>> k = nary(n); int[] v = ia(n, -100, 100); List<Integer> e = new ArrayList<>(); post590(v, k, 0, e); same(e, Layer3Problems.lc590NAryTreePostorderTraversal(copy(v), k, 0), v, k); } }

    // 599 Minimum Index Sum of Two Lists: every pair of equal names, the least sum, all ties (order free)
    static void p599() {
        for (int t = 0; t < 400; t++) {
            String[] a = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 8), 1, 2, "abc"))).toArray(new String[0]), b = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 8), 1, 2, "abc"))).toArray(new String[0]);
            int best = Integer.MAX_VALUE; for (int i = 0; i < a.length; i++) for (int j = 0; j < b.length; j++) if (a[i].equals(b[j])) best = Math.min(best, i + j);
            if (best == Integer.MAX_VALUE) { t--; continue; }
            List<String> e = new ArrayList<>(); for (int i = 0; i < a.length; i++) for (int j = 0; j < b.length; j++) if (a[i].equals(b[j]) && i + j == best) e.add(a[i]);
            same(sorted(e), sorted(Layer3Problems.lc599MinimumIndexSumOfTwoLists(copy(a), copy(b))), a, b);
        }
    }

    // 606 Construct String from Binary Tree: write value(left)(right), then drop "()" where nothing follows it
    static String full606(Layer2.TreeNode t) { if (t == null) return ""; String l = full606(t.left), r = full606(t.right); if (t.left == null && t.right == null) return "" + t.val; if (t.right == null) return t.val + "(" + l + ")"; return t.val + "(" + l + ")(" + r + ")"; }
    static void p606() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 20), -50, 50); same(full606(r), Layer3Problems.lc606ConstructStringFromBinaryTree(copyTree(r)), levels(r)); } }

    // 617 Merge Two Binary Trees: build a new tree node by node from both
    static Layer2.TreeNode merge617(Layer2.TreeNode a, Layer2.TreeNode b) { if (a == null && b == null) return null; Layer2.TreeNode n = new Layer2.TreeNode((a == null ? 0 : a.val) + (b == null ? 0 : b.val)); n.left = merge617(a == null ? null : a.left, b == null ? null : b.left); n.right = merge617(a == null ? null : a.right, b == null ? null : b.right); return n; }
    static void p617() { for (int t = 0; t < 500; t++) { Layer2.TreeNode a = rtree(ri(0, 15), -50, 50), b = rtree(ri(0, 15), -50, 50); same(levels(merge617(a, b)), levels(Layer3Problems.lc617MergeTwoBinaryTrees(copyTree(a), copyTree(b))), levels(a), levels(b)); } }

    // ---- chunk 15: 25 problems, Layer3Problems.java from line 4173 (problem 641) to problem 1410
    // 641 Design Circular Deque: random operations against a list with a size limit
    static void p641() {
        for (int t = 0; t < 200; t++) {
            int k = ri(1, 6); Layer3Problems.lc641MyCircularDeque d = new Layer3Problems.lc641MyCircularDeque(k); List<Integer> ref = new ArrayList<>(); List<String> log = new ArrayList<>(); log.add("k " + k);
            for (int s = 0; s < 80; s++) {
                int op = ri(0, 6), x = ri(0, 99); boolean e;
                switch (op) {
                    case 0: e = ref.size() < k; if (e) ref.add(0, x); log.add("front+" + x); same(e, d.insertFront(x), log); break;
                    case 1: e = ref.size() < k; if (e) ref.add(x); log.add("last+" + x); same(e, d.insertLast(x), log); break;
                    case 2: e = !ref.isEmpty(); if (e) ref.remove(0); log.add("front-"); same(e, d.deleteFront(), log); break;
                    case 3: e = !ref.isEmpty(); if (e) ref.remove(ref.size() - 1); log.add("last-"); same(e, d.deleteLast(), log); break;
                    case 4: log.add("getFront"); same(ref.isEmpty() ? -1 : ref.get(0), d.getFront(), log); break;
                    case 5: log.add("getRear"); same(ref.isEmpty() ? -1 : ref.get(ref.size() - 1), d.getRear(), log); break;
                    default: log.add("full"); same(ref.size() == k, d.isFull(), log);
                }
                if (log.size() > 15) log.remove(1);
            }
        }
    }

    // 650 2 Keys Keyboard: a breadth-first search over (letters on screen, letters copied)
    static void p650() {
        for (int n = 1; n <= 120; n++) {
            Map<Long, Integer> dist = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{1, 0}); dist.put(1L << 20, 0); int e = -1;
            while (!q.isEmpty()) { int[] s = q.poll(); int d = dist.get(((long) s[0] << 20) | s[1]); if (s[0] == n) { e = d; break; } int[][] nx = {{s[0], s[0]}, {s[0] + s[1], s[1]}}; for (int[] x : nx) if (x[0] <= n && (x[1] > 0 || x == nx[0]) && dist.putIfAbsent(((long) x[0] << 20) | x[1], d + 1) == null) q.add(x); }
            same((long) e, Layer3Problems.lc650TwoKeysKeyboard(n), n);
        }
    }

    // 662 Maximum Width of Binary Tree: number every node as in a heap with BigInteger, widest level from its end numbers
    static void num662(Layer2.TreeNode t, int d, java.math.BigInteger i, List<java.math.BigInteger[]> lv) { if (t == null) return; if (lv.size() == d) lv.add(new java.math.BigInteger[]{i, i}); else { if (i.compareTo(lv.get(d)[0]) < 0) lv.get(d)[0] = i; if (i.compareTo(lv.get(d)[1]) > 0) lv.get(d)[1] = i; } num662(t.left, d + 1, i.shiftLeft(1), lv); num662(t.right, d + 1, i.shiftLeft(1).add(java.math.BigInteger.ONE), lv); }
    static void p662() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 25), 0, 9); if (t % 10 == 0) { r = new Layer2.TreeNode(1); Layer2.TreeNode a = r, b = r; for (int i = 0; i < 40; i++) { a.left = new Layer2.TreeNode(1); a = a.left; b.right = new Layer2.TreeNode(1); b = b.right; } }
            List<java.math.BigInteger[]> lv = new ArrayList<>(); num662(r, 0, java.math.BigInteger.ONE, lv); java.math.BigInteger e = java.math.BigInteger.ZERO; for (java.math.BigInteger[] x : lv) e = e.max(x[1].subtract(x[0]).add(java.math.BigInteger.ONE));
            check(e.bitLength() < 63, "reference width too wide"); same(e.longValue(), Layer3Problems.lc662MaximumWidthOfBinaryTree(copyTree(r)), levels(r));
        }
    }

    // 677 Map Sum Pairs: a plain map, summed over every key with the prefix
    static void p677() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc677MapSum m = new Layer3Problems.lc677MapSum(); Map<String, Integer> ref = new HashMap<>();
            for (int k = 0; k < 40; k++) { if (rb()) { String key = rs(ri(1, 4), "ab"); int v = ri(1, 1000); m.insert(key, v); ref.put(key, v); } else { String p = rs(ri(1, 3), "ab"); int e = 0; for (Map.Entry<String, Integer> x : ref.entrySet()) if (x.getKey().startsWith(p)) e += x.getValue(); same(e, m.sum(p), ref, p); } }
        }
    }

    // 768 Max Chunks To Make Sorted II: every way to cut; sorting each piece must sort the whole
    static void p768() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 11), 0, t % 2 == 0 ? 3 : 20); int[] s = sorted(a); int e = 0;
            for (int m = 0; m < (1 << (a.length - 1)); m++) { int[] b = a.clone(); int st = 0; for (int i = 0; i < a.length; i++) if (i == a.length - 1 || (m >> i & 1) == 1) { Arrays.sort(b, st, i + 1); st = i + 1; } if (Arrays.equals(b, s)) e = Math.max(e, Integer.bitCount(m) + 1); }
            same(e, Layer3Problems.lc768MaxChunksToMakeSortedII(copy(a)), a);
        }
    }

    // 791 Custom Sort String: the answer must be a rearrangement of s that keeps every pair of ordered letters in the given order
    static void p791() {
        for (int t = 0; t < 400; t++) {
            String order; List<Character> l = new ArrayList<>(Arrays.asList('a', 'b', 'c', 'd', 'e')); Collections.shuffle(l, rnd); StringBuilder ob = new StringBuilder(); for (int i = 0; i < ri(1, 4); i++) ob.append(l.get(i)); order = ob.toString();
            String s = rs(ri(1, 15), "abcdef"); String got = Layer3Problems.lc791CustomSortString(order, s);
            char[] x = got.toCharArray(), y = s.toCharArray(); Arrays.sort(x); Arrays.sort(y); boolean ok = Arrays.equals(x, y);
            for (int i = 0; i < got.length() && ok; i++) for (int j = i + 1; j < got.length(); j++) { int a = order.indexOf(got.charAt(i)), b = order.indexOf(got.charAt(j)); if (a >= 0 && b >= 0 && a > b) ok = false; }
            check(ok, "order", order, "s", s, "got", got);
        }
    }

    // 842 Split Array into Fibonacci Sequence: search every split for whether one exists; an answer must be a valid split, else empty
    static boolean any842(String s, int at, List<Long> seq) {
        if (at == s.length()) return seq.size() >= 3;
        for (int end = at + 1; end <= s.length(); end++) { if (end - at > 1 && s.charAt(at) == '0') break; long v = Long.parseLong(s.substring(at, Math.min(end, at + 11))); if (end - at > 10 || v > Integer.MAX_VALUE) break; int k = seq.size(); if (k < 2 || v == seq.get(k - 1) + seq.get(k - 2)) { seq.add(v); if (any842(s, end, seq)) return true; seq.remove(k); } }
        return false;
    }
    static void p842() {
        String[] fixed = {"1101111", "112358130", "0123", "11235813", "000", "539834657215398346785398346991079669377161950407626991734534318677529701785098211336528511", "214748364721474836422147483641"};
        for (int t = 0; t < 300 + fixed.length; t++) {
            String s; if (t < fixed.length) s = fixed[t]; else if (t % 2 == 0) { long a = rl(0, t % 4 == 0 ? 9 : 2000000000), b = rl(0, 9); StringBuilder sb = new StringBuilder().append(a).append(b); for (int k = ri(1, 4); k > 0; k--) { long c = a + b; sb.append(c); a = b; b = c; } s = sb.toString(); if (t % 6 == 0) s = s.substring(0, s.length() - 1); } else s = rs(ri(1, 10), "0112");
            if (s.length() > 40 && t >= fixed.length) continue;
            boolean exists = any842(s, 0, new ArrayList<>()); List<Integer> g = Layer3Problems.lc842SplitArrayIntoFibonacciSequence(s);
            boolean ok;
            if (!exists) ok = g.isEmpty();
            else { StringBuilder sb = new StringBuilder(); for (int x : g) sb.append(x); ok = g.size() >= 3 && sb.toString().equals(s); for (int i = 2; i < g.size() && ok; i++) if ((long) g.get(i) != (long) g.get(i - 1) + g.get(i - 2)) ok = false; for (int x : g) if (x < 0) ok = false; }
            check(ok, "input", s, "a split exists", exists, "got", g);
        }
    }

    // 872 Leaf-Similar Trees: leaves by recursion, left to right
    static void leaves872(Layer2.TreeNode t, List<Integer> out) { if (t == null) return; if (t.left == null && t.right == null) out.add(t.val); leaves872(t.left, out); leaves872(t.right, out); }
    static void p872() { for (int t = 0; t < 500; t++) { Layer2.TreeNode a = rtree(ri(1, 12), 0, 3), b = t % 3 == 0 ? copyTree(a) : rtree(ri(1, 12), 0, 3); List<Integer> x = new ArrayList<>(), y = new ArrayList<>(); leaves872(a, x); leaves872(b, y); same(x.equals(y), Layer3Problems.lc872LeafSimilarTrees(copyTree(a), copyTree(b)), levels(a), levels(b)); } }

    // 919 Complete Binary Tree Inserter: the tree as a row in level order; a new node's parent is at place k/2
    static void p919() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 15); List<Integer> row = new ArrayList<>(); for (int i = 0; i < n; i++) row.add(ri(0, 100)); Layer2.TreeNode r = Layer2.tree(row.toArray(new Integer[0]));
            Layer3Problems.lc919CbtInserter ins = new Layer3Problems.lc919CbtInserter(r);
            for (int k = 0; k < 10; k++) { int v = ri(0, 100); row.add(v); same(row.get(row.size() / 2 - 1), ins.insert(v), row); }
            same(row, levels(ins.root()), row);
        }
    }

    // 935 Knight Dialer: walk every knight path of the given length (small n), plus known answers
    static long walk935(int d, int left) { int[][] mv = {{4, 6}, {6, 8}, {7, 9}, {4, 8}, {0, 3, 9}, {}, {0, 1, 7}, {2, 6}, {1, 3}, {2, 4}}; if (left == 0) return 1; long c = 0; for (int x : mv[d]) c += walk935(x, left - 1); return c; }
    static void p935() { for (int n = 1; n <= 10; n++) { long e = 0; for (int d = 0; d < 10; d++) e += walk935(d, n - 1); same(e, Layer3Problems.lc935KnightDialer(n), n); } same(136006598L, Layer3Problems.lc935KnightDialer(3131), 3131); }

    // 939 Minimum Area Rectangle: every pair of x values and pair of y values, all four corners looked up
    static void p939() {
        for (int t = 0; t < 400; t++) {
            Set<String> s = new LinkedHashSet<>(); int n = ri(1, 25); for (int i = 0; i < n; i++) s.add(ri(0, 6) + "," + ri(0, 6)); int[][] p = new int[s.size()][]; int k = 0; for (String x : s) { String[] q = x.split(","); p[k++] = new int[]{Integer.parseInt(q[0]), Integer.parseInt(q[1])}; }
            long e = Long.MAX_VALUE; for (int x1 = 0; x1 <= 6; x1++) for (int x2 = x1 + 1; x2 <= 6; x2++) for (int y1 = 0; y1 <= 6; y1++) for (int y2 = y1 + 1; y2 <= 6; y2++) if (s.contains(x1 + "," + y1) && s.contains(x1 + "," + y2) && s.contains(x2 + "," + y1) && s.contains(x2 + "," + y2)) e = Math.min(e, (long) (x2 - x1) * (y2 - y1));
            same(e == Long.MAX_VALUE ? 0 : e, Layer3Problems.lc939MinimumAreaRectangle(copy(p)), p);
        }
    }

    // 988 Smallest String Starting From Leaf: every leaf-to-root text, the smallest
    static void all988(Layer2.TreeNode t, String up, List<String> out) { if (t == null) return; String s = (char) ('a' + t.val) + up; if (t.left == null && t.right == null) out.add(s); all988(t.left, s, out); all988(t.right, s, out); }
    static void p988() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 20), 0, t % 2 == 0 ? 2 : 25); List<String> all = new ArrayList<>(); all988(r, "", all); same(Collections.min(all), Layer3Problems.lc988SmallestStringStartingFromLeaf(copyTree(r)), levels(r)); } }

    // 1001 Grid Illumination: for each query check every lamp, then switch off the lamps around it
    static void p1001() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int[][] lamps = new int[ri(0, 10)][]; for (int i = 0; i < lamps.length; i++) lamps[i] = new int[]{ri(0, n - 1), ri(0, n - 1)}; int[][] q = new int[ri(1, 10)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, n - 1), ri(0, n - 1)};
            Set<String> on = new HashSet<>(); for (int[] l : lamps) on.add(l[0] + "," + l[1]); int[] e = new int[q.length];
            for (int i = 0; i < q.length; i++) { int r = q[i][0], c = q[i][1]; for (String x : on) { String[] p = x.split(","); int a = Integer.parseInt(p[0]), b = Integer.parseInt(p[1]); if (a == r || b == c || a - b == r - c || a + b == r + c) e[i] = 1; } for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) on.remove((r + dr) + "," + (c + dc)); }
            same(e, Layer3Problems.lc1001GridIllumination(n, copy(lamps), copy(q)), n, lamps, q);
        }
    }

    // 1003 Check If Word Is Valid After Substitutions: delete "abc" anywhere until nothing changes
    static void p1003() {
        for (int t = 0; t < 500; t++) {
            String s; if (t % 2 == 0) { StringBuilder sb = new StringBuilder(); for (int k = ri(1, 5); k > 0; k--) sb.insert(ri(0, sb.length()), "abc"); s = sb.toString(); if (t % 4 == 0) { char[] c = s.toCharArray(); int i = ri(0, c.length - 1); c[i] = "abc".charAt(ri(0, 2)); s = new String(c); } } else s = rs(ri(1, 12), "abc");
            String r = s, prev; do { prev = r; r = r.replace("abc", ""); } while (!r.equals(prev));
            same(r.isEmpty(), Layer3Problems.lc1003CheckIfWordIsValidAfterSubstitutions(s), s);
        }
    }

    // 1019 Next Greater Node In Linked List: scan right from each node
    static void p1019() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 25), 1, 10); int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[j] > a[i]) { e[i] = a[j]; break; } same(e, Layer3Problems.lc1019NextGreaterNodeInLinkedList(node(a)), a); } }

    // 1026 Maximum Difference Between Node and Ancestor: every node against every ancestor on its path
    static void anc1026(Layer2.TreeNode t, List<Integer> path, long[] best) { if (t == null) return; for (int a : path) best[0] = Math.max(best[0], Math.abs(a - t.val)); path.add(t.val); anc1026(t.left, path, best); anc1026(t.right, path, best); path.remove(path.size() - 1); }
    static void p1026() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(2, 25), 0, 100000); long[] b = {0}; anc1026(r, new ArrayList<>(), b); same(b[0], Layer3Problems.lc1026MaximumDifferenceBetweenNodeAndAncestor(copyTree(r)), levels(r)); } }

    // 1032 Stream of Characters: after each letter, check every word as an ending of the stream
    static void p1032() {
        for (int t = 0; t < 200; t++) {
            String[] w = rsa(ri(1, 6), 1, 4, "ab"); Layer3Problems.lc1032StreamChecker sc = new Layer3Problems.lc1032StreamChecker(copy(w)); StringBuilder seen = new StringBuilder();
            for (int k = 0; k < 30; k++) { char c = "abc".charAt(ri(0, 2)); seen.append(c); boolean e = false; for (String x : w) if (seen.toString().endsWith(x)) e = true; same(e, sc.query(c), w, seen.toString()); }
        }
    }

    // 1079 Letter Tile Possibilities: every ordering of every subset of tiles, collected in a set
    static void perm1079(String rest, String cur, Set<String> out) { if (!cur.isEmpty()) out.add(cur); for (int i = 0; i < rest.length(); i++) perm1079(rest.substring(0, i) + rest.substring(i + 1), cur + rest.charAt(i), out); }
    static void p1079() { for (int t = 0; t < 150; t++) { String s = rs(ri(1, 7), "AAB" + (t % 2 == 0 ? "C" : "")); Set<String> all = new HashSet<>(); perm1079(s, "", all); same((long) all.size(), Layer3Problems.lc1079LetterTilePossibilities(s.toLowerCase()), s); } }

    // 1145 Binary Tree Coloring Game: the pieces left after removing x, found by a search; the second player wins when one piece is more than half
    static void p1145() {
        for (int t = 0; t < 400; t++) {
            int n = 2 * ri(0, 10) + 1; Layer2.TreeNode r = rtree(n, 0, 0); int[] k = {0}; List<Layer2.TreeNode> all = new ArrayList<>(); preorder(r, q -> { q.val = ++k[0]; all.add(q); }); int x = ri(1, n);
            Map<Integer, List<Integer>> adj = new HashMap<>(); for (Layer2.TreeNode q : all) { adj.computeIfAbsent(q.val, z -> new ArrayList<>()); for (Layer2.TreeNode c : new Layer2.TreeNode[]{q.left, q.right}) if (c != null) { adj.get(q.val).add(c.val); adj.computeIfAbsent(c.val, z -> new ArrayList<>()).add(q.val); } }
            int best = 0; Set<Integer> seen = new HashSet<>(); seen.add(x);
            for (int s : adj.get(x)) { if (seen.contains(s)) continue; int size = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); seen.add(s); while (!q.isEmpty()) { int u = q.poll(); size++; for (int v : adj.get(u)) if (seen.add(v)) q.add(v); } best = Math.max(best, size); }
            same(best * 2 > n, Layer3Problems.lc1145BinaryTreeColoringGame(copyTree(r), n, x), levels(r), n, x);
        }
    }

    // 1267 Count Servers that Communicate: for each server, look along its row and column
    static void p1267() { for (int t = 0; t < 400; t++) { int R = ri(1, 8), C = ri(1, 8); int[][] g = grid(R, C, 0, ri(0, 3) == 0 ? 1 : 0); for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (ri(0, 3) == 0) g[i][j] = 1; int e = 0; for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (g[i][j] == 1) { boolean ok = false; for (int q = 0; q < R; q++) if (q != i && g[q][j] == 1) ok = true; for (int q = 0; q < C; q++) if (q != j && g[i][q] == 1) ok = true; if (ok) e++; } same(e, Layer3Problems.lc1267CountServersThatCommunicate(copy(g)), g); } }

    // 1315 Sum of Nodes with Even-Valued Grandparent: carry the parent and grandparent values down
    static long gp1315(Layer2.TreeNode t, int p, int g) { if (t == null) return 0; return (g % 2 == 0 && g >= 0 ? t.val : 0) + gp1315(t.left, t.val, p) + gp1315(t.right, t.val, p); }
    static void p1315() { for (int t = 0; t < 500; t++) { Layer2.TreeNode r = rtree(ri(1, 30), 1, 100); same(gp1315(r, -1, -1), Layer3Problems.lc1315SumOfNodesWithEvenValuedGrandparent(copyTree(r)), levels(r)); } }

    // 1352 Product of the Last K Numbers: keep every number, multiply the last k directly
    static void p1352() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc1352ProductOfNumbers p = new Layer3Problems.lc1352ProductOfNumbers(); List<Integer> all = new ArrayList<>();
            for (int s = 0; s < 40; s++) { if (all.isEmpty() || rb()) { int x = ri(0, 4) == 0 ? 0 : ri(1, 3); p.add(x); all.add(x); } else { int k = ri(1, Math.min(all.size(), 12)); long e = 1; for (int i = all.size() - k; i < all.size(); i++) e *= all.get(i); same(e, p.getProduct(k), all, k); } }
        }
    }

    // 1370 Increasing Decreasing String: follow the steps literally with a list of the letters left
    static void p1370() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), "abcz"); List<Character> left = new ArrayList<>(); for (char c : s.toCharArray()) left.add(c); StringBuilder e = new StringBuilder();
            while (!left.isEmpty()) {
                char last = 0; while (true) { Character pick = null; for (char c : left) if (c > last && (pick == null || c < pick)) pick = c; if (pick == null) break; e.append(pick); left.remove(pick); last = pick; }
                last = Character.MAX_VALUE; while (true) { Character pick = null; for (char c : left) if (c < last && (pick == null || c > pick)) pick = c; if (pick == null) break; e.append(pick); left.remove(pick); last = pick; }
            }
            same(e.toString(), Layer3Problems.lc1370IncreasingDecreasingString(s), s);
        }
    }

    // 1379 Find a Corresponding Node of a Binary Tree in a Clone of That Tree: record the left/right path to the target and follow it in the clone
    static boolean path1379(Layer2.TreeNode t, Layer2.TreeNode target, StringBuilder p) { if (t == null) return false; if (t == target) return true; p.append('L'); if (path1379(t.left, target, p)) return true; p.setLength(p.length() - 1); p.append('R'); if (path1379(t.right, target, p)) return true; p.setLength(p.length() - 1); return false; }
    static void p1379() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 25), 0, 2); List<Layer2.TreeNode> all = new ArrayList<>(); preorder(r, all::add); Layer2.TreeNode target = all.get(ri(0, all.size() - 1)), c = copyTree(r);
            StringBuilder p = new StringBuilder(); path1379(r, target, p); Layer2.TreeNode e = c; for (char ch : p.toString().toCharArray()) e = ch == 'L' ? e.left : e.right;
            check(Layer3Problems.lc1379FindACorrespondingNodeOfABinaryTreeInACloneOfThatTree(r, c, target) == e, "tree", levels(r), "path", p.toString());
        }
    }

    // 1410 HTML Entity Parser: one left-to-right pass with a regular expression
    static void p1410() {
        String[] parts = {"&quot;", "&apos;", "&amp;", "&gt;", "&lt;", "&frasl;", "&", ";", "x", " ", "&amp", "gt;", "&ampgt;"};
        for (int t = 0; t < 500; t++) {
            StringBuilder sb = new StringBuilder(); for (int k = ri(1, 8); k > 0; k--) sb.append(parts[ri(0, parts.length - 1)]); String s = sb.toString();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("&(quot|apos|amp|gt|lt|frasl);").matcher(s); StringBuffer e = new StringBuffer();
            while (m.find()) { String g = m.group(1); String rep = g.equals("quot") ? "\"" : g.equals("apos") ? "'" : g.equals("amp") ? "&" : g.equals("gt") ? ">" : g.equals("lt") ? "<" : "/"; m.appendReplacement(e, java.util.regex.Matcher.quoteReplacement(rep)); }
            m.appendTail(e);
            same(e.toString(), Layer3Problems.lc1410HtmlEntityParser(s), s);
        }
    }

    // ---- chunk 16: 25 problems, Layer3Problems.java from line 4552 (problem 1423) to problem 2100
    // 1423 Maximum Points You Can Obtain from Cards: take i cards from the left and k - i from the right, every i
    static void p1423() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 25), 1, 10000); int k = ri(1, a.length); long e = 0; for (int i = 0; i <= k; i++) { long s = 0; for (int j = 0; j < i; j++) s += a[j]; for (int j = 0; j < k - i; j++) s += a[a.length - 1 - j]; e = Math.max(e, s); } same(e, Layer3Problems.lc1423MaximumPointsYouCanObtainFromCards(copy(a), k), a, k); } }

    // 1433 Check If a String Can Break Another String: every ordering of the first text against the second, both ways round
    static boolean breaks1433(String x, String y) { List<String> ps = new ArrayList<>(); perm1433("", x, ps); for (String p : ps) { boolean ok = true; for (int i = 0; i < p.length(); i++) if (p.charAt(i) < y.charAt(i)) ok = false; if (ok) return true; } return false; }
    static void perm1433(String cur, String rest, List<String> out) { if (rest.isEmpty()) { out.add(cur); return; } for (int i = 0; i < rest.length(); i++) perm1433(cur + rest.charAt(i), rest.substring(0, i) + rest.substring(i + 1), out); }
    static void p1433() { for (int t = 0; t < 200; t++) { int n = ri(1, 6); String a = rs(n, "abcd"), b = rs(n, "abcd"); same(breaks1433(a, b) || breaks1433(b, a), Layer3Problems.lc1433CheckIfAStringCanBreakAnotherString(a, b), a, b); } }

    // 1443 Minimum Time to Collect All Apples in a Tree: mark every edge on a path from an apple up to the root; each is walked twice
    static void p1443() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20); int[][] ed = treeEdges(n); List<Boolean> ap = new ArrayList<>(); for (int i = 0; i < n; i++) ap.add(ri(0, 3) == 0);
            int[] par = new int[n]; par[0] = -1; for (int[] e : ed) par[e[1]] = e[0]; Set<Integer> used = new HashSet<>();
            for (int v = 0; v < n; v++) if (ap.get(v)) for (int x = v; x != 0; x = par[x]) used.add(x);
            int[][] sh = copy(ed); for (int[] x : sh) if (rb()) { int z = x[0]; x[0] = x[1]; x[1] = z; }
            same(2L * used.size(), Layer3Problems.lc1443MinimumTimeToCollectAllApplesInATree(n, sh, ap), ed, ap);
        }
    }

    // 1461 Check If a String Contains All Binary Codes of Size K: a set of every window
    static void p1461() { for (int t = 0; t < 500; t++) { String s = rs(ri(1, 40), "01"); int k = ri(1, 4); Set<String> w = new HashSet<>(); for (int i = 0; i + k <= s.length(); i++) w.add(s.substring(i, i + k)); same(w.size() == (1 << k), Layer3Problems.lc1461CheckIfAStringContainsAllBinaryCodesOfSizeK(s, k), s, k); } }

    // 1521 Find a Value of a Mysterious Function Closest to Target: the AND of every stretch
    static void p1521() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, t % 2 == 0 ? 15 : 1000000); int tg = ri(0, t % 2 == 0 ? 20 : 1000000); long e = Long.MAX_VALUE; for (int i = 0; i < a.length; i++) { int x = -1; for (int j = i; j < a.length; j++) { x &= a[j]; e = Math.min(e, Math.abs((long) x - tg)); } } same(e, Layer3Problems.lc1521FindAValueOfAMysteriousFunctionClosestToTarget(copy(a), tg), a, tg); } }

    // 1562 Find Latest Group of Size M: after each step, measure every run of ones
    static void p1562() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[] a = perm(n); for (int i = 0; i < n; i++) a[i]++; int m = ri(1, n); boolean[] on = new boolean[n + 2]; int e = -1;
            for (int s = 0; s < n; s++) { on[a[s]] = true; int run = 0; boolean hit = false; for (int i = 1; i <= n + 1; i++) { if (on[i]) run++; else { if (run == m) hit = true; run = 0; } } if (hit) e = s + 1; }
            same(e, Layer3Problems.lc1562FindLatestGroupOfSizeM(copy(a), m), a, m);
        }
    }

    // 1600 Throne Inheritance: a map of children; the order by recursion, skipping the dead
    static void order1600(String p, Map<String, List<String>> kids, Set<String> dead, List<String> out) { if (!dead.contains(p)) out.add(p); for (String c : kids.getOrDefault(p, Collections.emptyList())) order1600(c, kids, dead, out); }
    static void p1600() {
        for (int t = 0; t < 150; t++) {
            Layer3Problems.lc1600ThroneInheritance th = new Layer3Problems.lc1600ThroneInheritance("king"); Map<String, List<String>> kids = new HashMap<>(); Set<String> dead = new HashSet<>(); List<String> people = new ArrayList<>(); people.add("king"); int born = 0;
            for (int s = 0; s < 40; s++) {
                int op = ri(0, 3);
                if (op <= 1) { String p = people.get(ri(0, people.size() - 1)), c = "p" + (born++); th.birth(p, c); kids.computeIfAbsent(p, z -> new ArrayList<>()).add(c); people.add(c); }
                else if (op == 2) { String d = people.get(ri(0, people.size() - 1)); th.death(d); dead.add(d); }
                else { List<String> e = new ArrayList<>(); order1600("king", kids, dead, e); same(e, th.getInheritanceOrder(), kids, dead); }
            }
        }
    }

    // 1604 Alert Using Same Key-Card Three or More Times in a One Hour Period: every triple of one person's uses
    static void p1604() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); String[] nm = new String[n], tm = new String[n]; Set<String> seenKey = new HashSet<>();
            for (int i = 0; i < n; i++) { String a, b; do { a = rs(1, "abc"); int m = ri(0, t % 2 == 0 ? 180 : 1439); b = String.format("%02d:%02d", m / 60, m % 60); } while (!seenKey.add(a + b)); nm[i] = a; tm[i] = b; }
            TreeSet<String> e = new TreeSet<>();
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) for (int k = 0; k < n; k++) { if (i == j || j == k || i == k || !nm[i].equals(nm[j]) || !nm[j].equals(nm[k])) continue; int[] m = {Integer.parseInt(tm[i].substring(0, 2)) * 60 + Integer.parseInt(tm[i].substring(3)), Integer.parseInt(tm[j].substring(0, 2)) * 60 + Integer.parseInt(tm[j].substring(3)), Integer.parseInt(tm[k].substring(0, 2)) * 60 + Integer.parseInt(tm[k].substring(3))}; Arrays.sort(m); if (m[2] - m[0] <= 60) e.add(nm[i]); }
            same(new ArrayList<>(e), Layer3Problems.lc1604AlertUsingSameKeyCardThreeOrMoreTimesInAOneHourPeriod(copy(nm), copy(tm)), nm, tm);
        }
    }

    // 1652 Defuse the Bomb: add the next or previous values going round
    static void p1652() { for (int t = 0; t < 500; t++) { int[] c = ia(ri(1, 20), 1, 100); int n = c.length, k = ri(-(n - 1), n - 1); long[] e = new long[n]; for (int i = 0; i < n; i++) { if (k > 0) for (int j = 1; j <= k; j++) e[i] += c[(i + j) % n]; else for (int j = 1; j <= -k; j++) e[i] += c[((i - j) % n + n) % n]; } same(e, Layer3Problems.lc1652DefuseTheBomb(copy(c), k), c, k); } }

    // 1721 Swapping Nodes in a Linked List: swap the values at places k-1 and n-k
    static void p1721() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 25), 0, 100); int k = ri(1, a.length); int[] e = copy(a); int x = e[k - 1]; e[k - 1] = e[a.length - k]; e[a.length - k] = x; same(e, vals(Layer3Problems.lc1721SwappingNodesInALinkedList(node(a), k)), a, k); } }

    // 1734 Decode XORed Permutation: a random permutation of 1..n (n odd) encoded; it must come back
    static void p1734() { for (int t = 0; t < 400; t++) { int n = 2 * ri(1, 20) + 1; int[] p = perm(n); for (int i = 0; i < n; i++) p[i]++; int[] enc = new int[n - 1]; for (int i = 0; i + 1 < n; i++) enc[i] = p[i] ^ p[i + 1]; same(p, Layer3Problems.lc1734DecodeXoredPermutation(copy(enc)), enc); } }

    // 1737 Change Minimum Characters to Satisfy One of Three Conditions: every pair of letters x < y as the top of one text and bottom of the other, and every letter for the third rule
    static void p1737() {
        for (int t = 0; t < 400; t++) {
            String a = rs(ri(1, 12), "abcz"), b = rs(ri(1, 12), "abcy"); long e = Long.MAX_VALUE;
            for (char x = 'a'; x <= 'z'; x++) for (char y = (char) (x + 1); y <= 'z'; y++) { long c1 = 0, c2 = 0; for (char c : a.toCharArray()) { if (c > x) c1++; if (c < y) c2++; } for (char c : b.toCharArray()) { if (c < y) c1++; if (c > x) c2++; } e = Math.min(e, Math.min(c1, c2)); }
            for (char x = 'a'; x <= 'z'; x++) { long c = 0; for (char q : (a + b).toCharArray()) if (q != x) c++; e = Math.min(e, c); }
            same(e, Layer3Problems.lc1737ChangeMinimumCharactersToSatisfyOneOfThreeConditions(a, b), a, b);
        }
    }

    // 1743 Restore the Array From Adjacent Pairs: the answer must hold every value once and have exactly the given pairs (either direction is accepted)
    static void p1743() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(2, 15), -100000, 100000); int[][] pr = new int[a.length - 1][]; for (int i = 0; i + 1 < a.length; i++) pr[i] = rb() ? new int[]{a[i], a[i + 1]} : new int[]{a[i + 1], a[i]}; List<int[]> l = new ArrayList<>(Arrays.asList(pr)); Collections.shuffle(l, rnd); pr = l.toArray(new int[0][]);
            int[] g = Layer3Problems.lc1743RestoreTheArrayFromAdjacentPairs(copy(pr)); int[] rev = new int[a.length]; for (int i = 0; i < a.length; i++) rev[i] = a[a.length - 1 - i];
            check(Arrays.equals(g, a) || Arrays.equals(g, rev), "pairs", pr, "expected", a, "got", g);
        }
    }

    // 1776 Car Fleet II: move the fleets forward event by event; when a fleet catches the one ahead, its front car records the time
    static void p1776() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int[] pos = sorted(distinct(n, 1, 40)); int[][] cars = new int[n][]; for (int i = 0; i < n; i++) cars[i] = new int[]{pos[i], ri(1, 10)};
            double[] e = new double[n]; Arrays.fill(e, -1); List<double[]> fl = new ArrayList<>(); List<Integer> front = new ArrayList<>(); for (int i = 0; i < n; i++) { fl.add(new double[]{cars[i][0], cars[i][1]}); front.add(i); }
            double now = 0;
            while (true) {
                double best = Double.MAX_VALUE; for (int g = 0; g + 1 < fl.size(); g++) if (fl.get(g)[1] > fl.get(g + 1)[1]) best = Math.min(best, (fl.get(g + 1)[0] - fl.get(g)[0]) / (fl.get(g)[1] - fl.get(g + 1)[1]));
                if (best == Double.MAX_VALUE) break;
                now += best; for (double[] f : fl) f[0] += f[1] * best;
                for (int g = fl.size() - 2; g >= 0; g--) if (Math.abs(fl.get(g)[0] - fl.get(g + 1)[0]) < 1e-9) { if (e[front.get(g)] < 0) e[front.get(g)] = now; fl.remove(g); front.remove(g); }
            }
            double[] got = Layer3Problems.lc1776CarFleetII(copy(cars)); boolean ok = got.length == n; for (int i = 0; i < n && ok; i++) if (Math.abs(got[i] - e[i]) > 1e-5) ok = false;
            check(ok, "cars", cars, "expected", e, "got", got);
        }
    }

    // 1797 Design Authentication Manager: a map of expiry times, every token checked on each count
    static void p1797() {
        for (int t = 0; t < 200; t++) {
            int ttl = ri(1, 10); Layer3Problems.lc1797AuthenticationManager m = new Layer3Problems.lc1797AuthenticationManager(ttl); Map<String, Integer> ex = new HashMap<>(); int now = 0;
            for (int s = 0; s < 40; s++) { now += ri(1, 3); String id = rs(1, "abcd"); int op = ri(0, 2); if (op == 0) { if (!ex.containsKey(id) || ex.get(id) <= now) { m.generate(id, now); ex.put(id, now + ttl); } } else if (op == 1) { m.renew(id, now); if (ex.containsKey(id) && ex.get(id) > now) ex.put(id, now + ttl); } else { int e = 0; for (int x : ex.values()) if (x > now) e++; same(e, m.countUnexpiredTokens(now), ex, now); } }
        }
    }

    // 1818 Minimum Absolute Sum Difference: try replacing each place with each value of the first row
    static void p1818() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 15); int[] a = ia(n, 1, 100), b = ia(n, 1, 100); long base = 0; for (int i = 0; i < n; i++) base += Math.abs(a[i] - b[i]); long e = base;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) e = Math.min(e, base - Math.abs(a[i] - b[i]) + Math.abs(a[j] - b[i]));
            same(e % 1000000007L, Layer3Problems.lc1818MinimumAbsoluteSumDifference(copy(a), copy(b)), a, b);
        }
    }

    // 1824 Minimum Sideway Jumps: a shortest-path search over (point, lane), stepping forward for free and sideways for one
    static void p1824() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[] ob = new int[n + 1]; for (int i = 1; i < n; i++) ob[i] = ri(0, 3);
            long[][] d = new long[n + 1][3]; for (long[] r : d) Arrays.fill(r, Long.MAX_VALUE); d[0][1] = 0; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 1});
            while (!q.isEmpty()) { int[] s = q.pollFirst(); int i = s[0], l = s[1]; long c = d[i][l]; if (i < n && ob[i + 1] != l + 1 && d[i + 1][l] > c) { d[i + 1][l] = c; q.addFirst(new int[]{i + 1, l}); } for (int o = 0; o < 3; o++) if (o != l && ob[i] != o + 1 && d[i][o] > c + 1) { d[i][o] = c + 1; q.addLast(new int[]{i, o}); } }
            same(Math.min(d[n][0], Math.min(d[n][1], d[n][2])), Layer3Problems.lc1824MinimumSidewayJumps(copy(ob)), ob);
        }
    }

    // 1888 Minimum Number of Flips to Make the Binary String Alternating: every rotation against both patterns
    static void p1888() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 25), "01"); long e = Long.MAX_VALUE; for (int r = 0; r < s.length(); r++) { String x = s.substring(r) + s.substring(0, r); long a = 0, b = 0; for (int i = 0; i < x.length(); i++) { if (x.charAt(i) - '0' != i % 2) a++; if (x.charAt(i) - '0' != 1 - i % 2) b++; } e = Math.min(e, Math.min(a, b)); } same(e, Layer3Problems.lc1888MinimumNumberOfFlipsToMakeTheBinaryStringAlternating(s), s); } }

    // 1895 Largest Magic Square: every square, every line added directly
    static void p1895() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 7), C = ri(1, 7); int[][] g = grid(R, C, 1, t % 2 == 0 ? 2 : 5); if (t % 5 == 0 && R >= 3 && C >= 3) { int[][] m = {{2, 7, 6}, {9, 5, 1}, {4, 3, 8}}; int r0 = ri(0, R - 3), c0 = ri(0, C - 3); for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) g[r0 + i][c0 + j] = m[i][j]; }
            int e = 1;
            for (int k = 2; k <= Math.min(R, C); k++) for (int r = 0; r + k <= R; r++) for (int c = 0; c + k <= C; c++) { Set<Long> sums = new HashSet<>(); long d1 = 0, d2 = 0; for (int i = 0; i < k; i++) { long rs = 0, cs = 0; for (int j = 0; j < k; j++) { rs += g[r + i][c + j]; cs += g[r + j][c + i]; } sums.add(rs); sums.add(cs); d1 += g[r + i][c + i]; d2 += g[r + i][c + k - 1 - i]; } sums.add(d1); sums.add(d2); if (sums.size() == 1) e = Math.max(e, k); }
            same(e, Layer3Problems.lc1895LargestMagicSquare(copy(g)), g);
        }
    }

    // 1901 Find a Peak Element II: the cell returned must beat its four neighbours (distinct values)
    static void p1901() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 8), C = ri(1, 8); int[] v = distinct(R * C, 1, 1000); int[][] g = new int[R][C]; for (int i = 0; i < R * C; i++) g[i / C][i % C] = v[i];
            int[] p = Layer3Problems.lc1901FindAPeakElementII(copy(g)); boolean ok = p[0] >= 0 && p[0] < R && p[1] >= 0 && p[1] < C;
            if (ok) { int x = g[p[0]][p[1]]; int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; for (int[] q : d) { int y = p[0] + q[0], z = p[1] + q[1]; if (y >= 0 && y < R && z >= 0 && z < C && g[y][z] >= x) ok = false; } }
            check(ok, "grid", g, "got", p);
        }
    }

    // 1906 Minimum Absolute Difference Queries: every pair of different values inside each range
    static void p1906() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(2, 15), 1, t % 2 == 0 ? 5 : 100); int[][] q = new int[ri(1, 8)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, a.length - 2); q[i] = new int[]{l, ri(l + 1, a.length - 1)}; }
            int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { int b = Integer.MAX_VALUE; for (int x = q[i][0]; x <= q[i][1]; x++) for (int y = q[i][0]; y <= q[i][1]; y++) if (a[x] != a[y]) b = Math.min(b, Math.abs(a[x] - a[y])); e[i] = b == Integer.MAX_VALUE ? -1 : b; }
            same(e, Layer3Problems.lc1906MinimumAbsoluteDifferenceQueries(copy(a), copy(q)), a, q);
        }
    }

    // 1922 Count Good Numbers: count every digit string for small n, plus a known answer
    static void p1922() {
        for (int n = 1; n <= 6; n++) { long e = 0; int top = 1; for (int i = 0; i < n; i++) top *= 10; for (int v = 0; v < top; v++) { boolean ok = true; int w = v; for (int place = n - 1; place >= 0; place--, w /= 10) { int d = w % 10; if (place % 2 == 0 ? d % 2 != 0 : !(d == 2 || d == 3 || d == 5 || d == 7)) ok = false; } if (ok) e++; } same(e, Layer3Problems.lc1922CountGoodNumbers(n), n); }
        same(564908303L, Layer3Problems.lc1922CountGoodNumbers(50), 50);
        same(java.math.BigInteger.valueOf(5).modPow(java.math.BigInteger.valueOf(500000000000001L), java.math.BigInteger.valueOf(1000000007)).multiply(java.math.BigInteger.valueOf(4).modPow(java.math.BigInteger.valueOf(500000000000000L), java.math.BigInteger.valueOf(1000000007))).mod(java.math.BigInteger.valueOf(1000000007)).longValue(), Layer3Problems.lc1922CountGoodNumbers(1000000000000001L), "n = 1e15 + 1");
    }

    // 2013 Detect Squares: every pair of stored points with the query, checked as a square, counting repeats
    static void p2013() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc2013DetectSquares d = new Layer3Problems.lc2013DetectSquares(); List<int[]> pts = new ArrayList<>();
            for (int s = 0; s < 30; s++) {
                if (rb()) { int[] p = {ri(0, 4), ri(0, 4)}; d.add(p.clone()); pts.add(p); }
                else { int[] q = {ri(0, 4), ri(0, 4)}; long e = 0; for (int i = 0; i < pts.size(); i++) for (int j = 0; j < pts.size(); j++) for (int k = 0; k < pts.size(); k++) { if (i == j || j == k || i == k) continue; int[] a = pts.get(i), b = pts.get(j), c = pts.get(k); if (a[0] == q[0] && a[1] != q[1] && b[1] == q[1] && b[0] != q[0] && Math.abs(a[1] - q[1]) == Math.abs(b[0] - q[0]) && c[0] == b[0] && c[1] == a[1]) e++; } same(e, d.countSquares(q), pts.size(), q); }
            }
        }
    }

    // 2060 Check if an Original String Exists Given Two Encoded Strings: expand each code into every letter-and-blank pattern, then match the patterns
    static void expand2060(String s, int i, String cur, Set<String> out) {
        if (i == s.length()) { out.add(cur); return; }
        if (!Character.isDigit(s.charAt(i))) { expand2060(s, i + 1, cur + s.charAt(i), out); return; }
        int j = i; while (j < s.length() && Character.isDigit(s.charAt(j))) j++;
        String run = s.substring(i, j); Set<Integer> totals = new HashSet<>(); splits2060(run, 0, 0, totals);
        for (int tot : totals) expand2060(s, j, cur + "?".repeat(tot), out);
    }
    static void splits2060(String run, int at, int sum, Set<Integer> out) { if (at == run.length()) { out.add(sum); return; } for (int e = at + 1; e <= run.length(); e++) splits2060(run, e, sum + Integer.parseInt(run.substring(at, e)), out); }
    static void p2060() {
        for (int t = 0; t < 300; t++) {
            String a = rs(ri(1, 6), "ab12"), b = rs(ri(1, 6), "ab13"); a = a.replaceAll("0", "1"); b = b.replaceAll("0", "1");
            Set<String> x = new HashSet<>(), y = new HashSet<>(); expand2060(a, 0, "", x); expand2060(b, 0, "", y); boolean e = false;
            for (String p : x) for (String q : y) { if (p.length() != q.length()) continue; boolean ok = true; for (int i = 0; i < p.length(); i++) if (p.charAt(i) != '?' && q.charAt(i) != '?' && p.charAt(i) != q.charAt(i)) ok = false; if (ok) e = true; }
            same(e, Layer3Problems.lc2060CheckIfAnOriginalStringExistsGivenTwoEncodedStrings(a, b), a, b);
        }
    }

    // 2100 Find Good Days to Rob the Bank: check the days on both sides of each day
    static void p2100() { for (int t = 0; t < 400; t++) { int[] s = ia(ri(1, 20), 0, 4); int tm = ri(0, 4); List<Integer> e = new ArrayList<>(); for (int i = tm; i + tm < s.length; i++) { boolean ok = true; for (int j = i - tm; j < i; j++) if (s[j] < s[j + 1]) ok = false; for (int j = i; j < i + tm; j++) if (s[j] > s[j + 1]) ok = false; if (ok) e.add(i); } same(e, Layer3Problems.lc2100FindGoodDaysToRobTheBank(copy(s), tm), s, tm); } }

    // ---- chunk 17: 25 problems, Layer3Problems.java from line 4968 (problem 2134) to problem 2475
    // 2134 Minimum Swaps to Group All 1's Together II: every circular window as long as the count of ones
    static void p2134() { for (int t = 0; t < 500; t++) { int[] a = ia(ri(1, 25), 0, 1); int n = a.length, ones = 0; for (int x : a) ones += x; long e = 0; if (ones > 0) { e = Long.MAX_VALUE; for (int s = 0; s < n; s++) { long z = 0; for (int i = 0; i < ones; i++) if (a[(s + i) % n] == 0) z++; e = Math.min(e, z); } } same(e, Layer3Problems.lc2134MinimumSwapsToGroupAll1sTogetherII(copy(a)), a); } }

    // 2135 Count Words Obtained After Adding a Letter: for each target, try every start word plus every letter it lacks
    static String sortL(String s) { char[] c = s.toCharArray(); Arrays.sort(c); return new String(c); }
    static String distinctWord(int len) { List<Character> l = new ArrayList<>(); for (char c = 'a'; c <= 'f'; c++) l.add(c); Collections.shuffle(l, rnd); StringBuilder sb = new StringBuilder(); for (int i = 0; i < len; i++) sb.append(l.get(i)); return sb.toString(); }
    static void p2135() {
        for (int t = 0; t < 300; t++) {
            String[] st = new String[ri(1, 6)], tg = new String[ri(1, 6)]; for (int i = 0; i < st.length; i++) st[i] = distinctWord(ri(1, 4)); for (int i = 0; i < tg.length; i++) tg[i] = distinctWord(ri(1, 5));
            int e = 0; for (String x : tg) { boolean ok = false; for (String s : st) for (char c = 'a'; c <= 'z'; c++) if (s.indexOf(c) < 0 && sortL(s + c).equals(sortL(x))) ok = true; if (ok) e++; }
            same(e, Layer3Problems.lc2135CountWordsObtainedAfterAddingALetter(copy(st), copy(tg)), st, tg);
        }
    }

    // 2172 Maximum AND Sum of Array: every way to put each number in a slot that has room
    static long best2172(int[] a, int i, int[] room, int slots) { if (i == a.length) return 0; long b = Long.MIN_VALUE; for (int s = 1; s <= slots; s++) if (room[s] > 0) { room[s]--; b = Math.max(b, (a[i] & s) + best2172(a, i + 1, room, slots)); room[s]++; } return b; }
    static void p2172() { for (int t = 0; t < 300; t++) { int slots = ri(1, 4); int[] a = ia(ri(1, Math.min(7, 2 * slots)), 1, 15); int[] room = new int[slots + 1]; Arrays.fill(room, 2); same(best2172(a, 0, room, slots), Layer3Problems.lc2172MaximumAndSumOfArray(copy(a), slots), a, slots); } }

    // 2182 Construct String With Repeat Limit: every text built from some of the letters that keeps runs within the limit, the largest
    static String best2182;
    static void build2182(int[] left, StringBuilder cur, int lim) {
        String s = cur.toString(); if (best2182 == null || s.compareTo(best2182) > 0) best2182 = s;
        for (int c = 0; c < 26; c++) if (left[c] > 0) { int run = 0; for (int i = cur.length() - 1; i >= 0 && cur.charAt(i) == 'a' + c; i--) run++; if (run >= lim) continue; left[c]--; cur.append((char) ('a' + c)); build2182(left, cur, lim); cur.setLength(cur.length() - 1); left[c]++; }
    }
    static void p2182() { for (int t = 0; t < 200; t++) { String s = rs(ri(1, 7), "abcc"); int lim = ri(1, 3); int[] left = new int[26]; for (char c : s.toCharArray()) left[c - 'a']++; best2182 = null; build2182(left, new StringBuilder(), lim); same(best2182, Layer3Problems.lc2182ConstructStringWithRepeatLimit(s, lim), s, lim); } }

    // 2197 Replace Non-Coprime Numbers in Array: merge the leftmost neighbouring pair with a common factor until none is left
    static void p2197() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 12 : 100); List<Long> l = new ArrayList<>(); for (int x : a) l.add((long) x);
            while (true) { int i = 0; for (; i + 1 < l.size(); i++) if (java.math.BigInteger.valueOf(l.get(i)).gcd(java.math.BigInteger.valueOf(l.get(i + 1))).longValue() > 1) break; if (i + 1 >= l.size()) break; long x = l.get(i), y = l.get(i + 1); long g = java.math.BigInteger.valueOf(x).gcd(java.math.BigInteger.valueOf(y)).longValue(); l.set(i, x / g * y); l.remove(i + 1); }
            same(l, Layer3Problems.lc2197ReplaceNonCoprimeNumbersInArray(copy(a)), a);
        }
    }

    // 2207 Maximize Number of Subsequences in a String: insert either letter at every place and count the pattern by pairs
    static long count2207(String s, char a, char b) { long c = 0; for (int i = 0; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) if (s.charAt(i) == a && s.charAt(j) == b) c++; return c; }
    static void p2207() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 15), "abc"); String p = rs(2, t % 3 == 0 ? "a" : "ab"); long e = 0; for (int i = 0; i <= s.length(); i++) for (char c : p.toCharArray()) e = Math.max(e, count2207(s.substring(0, i) + c + s.substring(i), p.charAt(0), p.charAt(1))); same(e, Layer3Problems.lc2207MaximizeNumberOfSubsequencesInAString(s, p), s, p); } }

    // 2209 Minimum White Tiles After Covering With Carpets: every set of carpet starts
    static long best2209(String f, int left, int len, boolean[] cov, int from) { long e = 0; for (int i = 0; i < f.length(); i++) if (f.charAt(i) == '1' && !cov[i]) e++; if (left == 0) return e; for (int s = from; s < f.length(); s++) { boolean[] c = cov.clone(); for (int i = s; i < Math.min(f.length(), s + len); i++) c[i] = true; e = Math.min(e, best2209(f, left - 1, len, c, s)); } return e; }
    static void p2209() { for (int t = 0; t < 300; t++) { String f = rs(ri(1, 12), "01"); int k = ri(1, 3), len = ri(1, 4); same(best2209(f, k, len, new boolean[f.length()], 0), Layer3Problems.lc2209MinimumWhiteTilesAfterCoveringWithCarpets(f, k, len), f, k, len); } }

    // 2213 Longest Substring of One Repeating Character: apply each change and measure every run again
    static void p2213() {
        for (int t = 0; t < 300; t++) {
            char[] s = rs(ri(1, 20), "ab").toCharArray(); String in = new String(s); int q = ri(1, 10); StringBuilder qc = new StringBuilder(); int[] qi = new int[q]; int[] e = new int[q];
            for (int i = 0; i < q; i++) { qi[i] = ri(0, s.length - 1); char c = "abc".charAt(ri(0, 2)); qc.append(c); s[qi[i]] = c; int best = 0; for (int x = 0; x < s.length; ) { int y = x; while (y < s.length && s[y] == s[x]) y++; best = Math.max(best, y - x); x = y; } e[i] = best; }
            same(e, Layer3Problems.lc2213LongestSubstringOfOneRepeatingCharacter(in, qc.toString(), copy(qi)), in, qc.toString(), qi);
        }
    }

    // 2225 Find Players With Zero or One Losses: count losses per player by scanning
    static void p2225() {
        for (int t = 0; t < 400; t++) {
            int[][] m = new int[ri(1, 12)][]; Set<String> s = new HashSet<>(); for (int i = 0; i < m.length; i++) { int a, b; do { a = ri(1, 8); b = ri(1, 8); } while (a == b || !s.add(a + "," + b)); m[i] = new int[]{a, b}; }
            TreeSet<Integer> pl = new TreeSet<>(); for (int[] x : m) { pl.add(x[0]); pl.add(x[1]); } List<Integer> z = new ArrayList<>(), o = new ArrayList<>(); for (int p : pl) { int l = 0; for (int[] x : m) if (x[1] == p) l++; if (l == 0) z.add(p); if (l == 1) o.add(p); }
            same(Arrays.asList(z, o), Layer3Problems.lc2225FindPlayersWithZeroOrOneLosses(copy(m)), m);
        }
    }

    // 2227 Encrypt and Decrypt Strings: encrypt by the table; decrypt counts dictionary words whose encryption matches
    static void p2227() {
        for (int t = 0; t < 200; t++) {
            char[] keys = distinctWord(ri(1, 5)).toCharArray(); String[] vals = rsa(keys.length, 2, 2, "xy"); String[] dict = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 8), 1, 3, "abcdef"))).toArray(new String[0]);
            Layer3Problems.lc2227Encrypter en = new Layer3Problems.lc2227Encrypter(copy(keys), copy(vals), copy(dict));
            for (int q = 0; q < 10; q++) {
                String w = rs(ri(1, 3), new String(keys)); StringBuilder e = new StringBuilder(); for (char c : w.toCharArray()) e.append(vals[new String(keys).indexOf(c)]); same(e.toString(), en.encrypt(w), "encrypt", w);
                String code = rs(2 * ri(1, 3), "xy"); int c = 0; for (String d : dict) { StringBuilder x = new StringBuilder(); boolean ok = true; for (char ch : d.toCharArray()) { int k = new String(keys).indexOf(ch); if (k < 0) { ok = false; break; } x.append(vals[k]); } if (ok && x.toString().equals(code)) c++; }
                same(c, en.decrypt(code), "decrypt", code, keys, vals, dict);
            }
        }
    }

    // 2245 Maximum Trailing Zeros in a Cornered Path: every corner, every pair of arm directions and lengths, factors of 2 and 5 counted per cell
    static int fac2245(int x, int p) { int c = 0; while (x % p == 0) { x /= p; c++; } return c; }
    static void p2245() {
        for (int t = 0; t < 200; t++) {
            int R = ri(1, 5), C = ri(1, 5); int[] pool = {1, 2, 4, 5, 10, 25, 8, 20, 3, 1000}; int[][] g = new int[R][C]; for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) g[i][j] = pool[ri(0, pool.length - 1)];
            long e = 0;
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) for (int hd = -1; hd <= 1; hd += 2) for (int vd = -1; vd <= 1; vd += 2) for (int hl = 0; hl < C; hl++) for (int vl = 0; vl < R; vl++) {
                int c2 = fac2245(g[r][c], 2), c5 = fac2245(g[r][c], 5); boolean ok = true;
                for (int k = 1; k <= hl; k++) { int cc = c + hd * k; if (cc < 0 || cc >= C) { ok = false; break; } c2 += fac2245(g[r][cc], 2); c5 += fac2245(g[r][cc], 5); }
                for (int k = 1; k <= vl && ok; k++) { int rr = r + vd * k; if (rr < 0 || rr >= R) { ok = false; break; } c2 += fac2245(g[rr][c], 2); c5 += fac2245(g[rr][c], 5); }
                if (ok) e = Math.max(e, Math.min(c2, c5));
            }
            same(e, Layer3Problems.lc2245MaximumTrailingZerosInACorneredPath(copy(g)), g);
        }
    }

    // 2261 K Divisible Elements Subarrays: a set of every qualifying stretch as a list
    static void p2261() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 6 : 200); int k = ri(1, 3), p = ri(1, 5); Set<List<Integer>> s = new HashSet<>(); for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { int c = 0; for (int q = i; q <= j; q++) if (a[q] % p == 0) c++; if (c <= k) s.add(list(Arrays.copyOfRange(a, i, j + 1))); } same(s.size(), Layer3Problems.lc2261KDivisibleElementsSubarrays(copy(a), k, p), a, k, p); } }

    // 2275 Largest Combination With Bitwise AND Greater Than Zero: every subset
    static void p2275() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 15 : 10000000); int e = 0; for (int m = 1; m < (1 << a.length); m++) { int x = -1; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) x &= a[i]; if (x > 0) e = Math.max(e, Integer.bitCount(m)); } same(e, Layer3Problems.lc2275LargestCombinationWithBitwiseAndGreaterThanZero(copy(a)), a); } }

    // 2285 Maximum Total Importance of Roads: every way to number the cities
    static long best2285(int[] num, int k, int n, int[][] roads, boolean[] used) { if (k == n) { long s = 0; for (int[] r : roads) s += num[r[0]] + num[r[1]]; return s; } long b = 0; for (int v = 1; v <= n; v++) if (!used[v]) { used[v] = true; num[k] = v; b = Math.max(b, best2285(num, k + 1, n, roads, used)); used[v] = false; } return b; }
    static void p2285() { for (int t = 0; t < 200; t++) { int n = ri(2, 7); List<int[]> rs = new ArrayList<>(); Set<String> s = new HashSet<>(); for (int c = ri(1, 10); c > 0; c--) { int a = ri(0, n - 1), b = ri(0, n - 1); if (a != b && s.add(Math.min(a, b) + "," + Math.max(a, b))) rs.add(new int[]{a, b}); } if (rs.isEmpty()) rs.add(new int[]{0, 1}); int[][] r = rs.toArray(new int[0][]); same(best2285(new int[n], 0, n, r, new boolean[n + 1]), Layer3Problems.lc2285MaximumTotalImportanceOfRoads(n, copy(r)), n, r); } }

    // 2300 Successful Pairs of Spells and Potions: every pair
    static void p2300() { for (int t = 0; t < 400; t++) { int[] s = ia(ri(1, 10), 1, 100000), p = ia(ri(1, 10), 1, 100000); long succ = rl(1, 10000000000L); int[] e = new int[s.length]; for (int i = 0; i < s.length; i++) for (int x : p) if ((long) s[i] * x >= succ) e[i]++; same(e, Layer3Problems.lc2300SuccessfulPairsOfSpellsAndPotions(copy(s), copy(p), succ), s, p, succ); } }

    // 2342 Max Sum of a Pair With Equal Sum of Digits: every pair
    static void p2342() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, t % 2 == 0 ? 100 : 1000000000); int e = -1; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (ds3551(a[i]) == ds3551(a[j])) e = Math.max(e, a[i] + a[j]); same(e, Layer3Problems.lc2342MaxSumOfAPairWithEqualSumOfDigits(copy(a)), a); } }

    // 2352 Equal Row and Column Pairs: compare every row with every column
    static void p2352() { for (int t = 0; t < 400; t++) { int n = ri(1, 6); int[][] g = grid(n, n, 1, t % 2 == 0 ? 2 : 3); int e = 0; for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) { boolean ok = true; for (int i = 0; i < n; i++) if (g[r][i] != g[i][c]) ok = false; if (ok) e++; } same(e, Layer3Problems.lc2352EqualRowAndColumnPairs(copy(g)), g); } }

    // 2364 Count Number of Bad Pairs: every pair
    static void p2364() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 25), 1, 30); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (j - i != a[j] - a[i]) e++; same(e, Layer3Problems.lc2364CountNumberOfBadPairs(copy(a)), a); } }

    // 2384 Largest Palindromic Number: every ordering of every choice of digits, kept when a palindrome without a leading zero
    static void pal2384(String rest, String cur, String[] best) {
        if (!cur.isEmpty() && (cur.length() == 1 || cur.charAt(0) != '0') && new StringBuilder(cur).reverse().toString().equals(cur)) { if (best[0] == null || cur.length() > best[0].length() || (cur.length() == best[0].length() && cur.compareTo(best[0]) > 0)) best[0] = cur; }
        Set<Character> tried = new HashSet<>(); for (int i = 0; i < rest.length(); i++) if (tried.add(rest.charAt(i))) pal2384(rest.substring(0, i) + rest.substring(i + 1), cur + rest.charAt(i), best);
    }
    static void p2384() { for (int t = 0; t < 200; t++) { String s = rs(ri(1, 7), t % 2 == 0 ? "009" : "0123"); String[] b = {null}; pal2384(s, "", b); same(b[0], Layer3Problems.lc2384LargestPalindromicNumber(s), s); } }

    // 2420 Find All Good Indices: check k values on each side directly
    static void p2420() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(3, 20), 0, 4); int k = ri(1, (a.length - 1) / 2); List<Integer> e = new ArrayList<>(); for (int i = k; i < a.length - k; i++) { boolean ok = true; for (int j = i - k; j < i - 1; j++) if (a[j] < a[j + 1]) ok = false; for (int j = i + 1; j < i + k; j++) if (a[j] > a[j + 1]) ok = false; if (ok) e.add(i); } same(e, Layer3Problems.lc2420FindAllGoodIndices(copy(a), k), a, k); } }

    // 2438 Range Product Queries of Powers: multiply the powers in each range with BigInteger
    static void p2438() {
        for (int t = 0; t < 400; t++) {
            int n = t % 3 == 0 ? Integer.MAX_VALUE - ri(0, 5) : ri(1, 1000000000); List<Long> pw = new ArrayList<>(); for (int b = 0; b < 31; b++) if ((n >> b & 1) == 1) pw.add(1L << b);
            int[][] q = new int[ri(1, 6)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, pw.size() - 1); q[i] = new int[]{l, ri(l, pw.size() - 1)}; }
            int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { java.math.BigInteger p = java.math.BigInteger.ONE; for (int j = q[i][0]; j <= q[i][1]; j++) p = p.multiply(java.math.BigInteger.valueOf(pw.get(j))); e[i] = p.mod(java.math.BigInteger.valueOf(1000000007)).intValue(); }
            same(e, Layer3Problems.lc2438RangeProductQueriesOfPowers(n, copy(q)), n, q);
        }
    }

    // 2439 Minimize Maximum of Array: try each cap from 0 up, pushing any excess one place left from the right end
    static void p2439() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), 0, 30); long e = -1;
            for (long cap = 0; e < 0; cap++) { long[] b = new long[a.length]; for (int i = 0; i < a.length; i++) b[i] = a[i]; for (int i = a.length - 1; i > 0; i--) if (b[i] > cap) { b[i - 1] += b[i] - cap; b[i] = cap; } if (b[0] <= cap) e = cap; }
            same(e, Layer3Problems.lc2439MinimizeMaximumOfArray(copy(a)), a);
        }
    }

    // 2440 Create Components With Same Value: every set of edges to delete, parts found by a search
    static void p2440() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11); int[][] ed = treeEdges(n); int[] v = ia(n, 1, t % 2 == 0 ? 2 : 6); int e = 0;
            for (int m = 0; m < (1 << ed.length); m++) {
                int[] comp = new int[n]; Arrays.fill(comp, -1); int c = 0; Set<Long> sums = new HashSet<>();
                for (int s = 0; s < n; s++) if (comp[s] < 0) { long sum = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); comp[s] = c; while (!q.isEmpty()) { int u = q.poll(); sum += v[u]; for (int k = 0; k < ed.length; k++) if ((m >> k & 1) == 0) { int w = ed[k][0] == u ? ed[k][1] : ed[k][1] == u ? ed[k][0] : -1; if (w >= 0 && comp[w] < 0) { comp[w] = c; q.add(w); } } } sums.add(sum); c++; }
                if (sums.size() == 1) e = Math.max(e, Integer.bitCount(m));
            }
            same(e, Layer3Problems.lc2440CreateComponentsWithSameValue(copy(v), copy(ed)), v, ed);
        }
    }

    // 2454 Next Greater Element IV: scan right from each place for the second larger value
    static void p2454() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 0, 6); int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) { e[i] = -1; int seen = 0; for (int j = i + 1; j < a.length; j++) if (a[j] > a[i] && ++seen == 2) { e[i] = a[j]; break; } } same(e, Layer3Problems.lc2454NextGreaterElementIV(copy(a)), a); } }

    // 2475 Number of Unequal Triplets in Array: every triple
    static void p2475() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, 5); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] != a[j] && a[j] != a[k] && a[i] != a[k]) e++; same(e, Layer3Problems.lc2475NumberOfUnequalTripletsInArray(copy(a)), a); } }

    // ---- chunk 18: 25 problems, Layer3Problems.java from line 5387 (problem 2477) to problem 2870
    // 2477 Minimum Fuel Cost to Report to the Capital: each road is driven by enough cars for everyone below it; sizes by recursion
    static int size2477(List<List<Integer>> adj, int u, int p, int seats, long[] fuel) { int s = 1; for (int v : adj.get(u)) if (v != p) s += size2477(adj, v, u, seats, fuel); if (p >= 0) fuel[0] += (s + seats - 1) / seats; return s; }
    static void p2477() { for (int t = 0; t < 400; t++) { int n = ri(1, 25); int[][] ed = treeEdges(n); int seats = ri(1, 5); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] e : ed) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); } long[] f = {0}; size2477(adj, 0, -1, seats, f); same(f[0], Layer3Problems.lc2477MinimumFuelCostToReportToTheCapital(copy(ed), seats), ed, seats); } }

    // 2483 Minimum Penalty for a Shop: score each closing hour by counting both sides
    static void p2483() { for (int t = 0; t < 400; t++) { String c = rs(ri(1, 20), "YN"); int e = 0; long best = Long.MAX_VALUE; for (int j = 0; j <= c.length(); j++) { long p = 0; for (int i = 0; i < c.length(); i++) if (i < j ? c.charAt(i) == 'N' : c.charAt(i) == 'Y') p++; if (p < best) { best = p; e = j; } } same(e, Layer3Problems.lc2483MinimumPenaltyForAShop(c), c); } }

    // 2484 Count Palindromic Subsequences: every choice of five places
    static void p2484() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 16), t % 2 == 0 ? "01" : "0123"); int n = s.length(); long e = 0;
            for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) for (int c = b + 1; c < n; c++) for (int d = c + 1; d < n; d++) for (int f = d + 1; f < n; f++) if (s.charAt(a) == s.charAt(f) && s.charAt(b) == s.charAt(d)) e++;
            same(e % 1000000007L, Layer3Problems.lc2484CountPalindromicSubsequences(s), s);
        }
    }

    // 2487 Remove Nodes From Linked List: keep a value when nothing to its right is larger
    static void p2487() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, 8); List<Integer> e = new ArrayList<>(); for (int i = 0; i < a.length; i++) { boolean keep = true; for (int j = i + 1; j < a.length; j++) if (a[j] > a[i]) keep = false; if (keep) e.add(a[i]); } same(e, vals(Layer3Problems.lc2487RemoveNodesFromLinkedList(node(a))), a); } }

    // 2499 Minimum Total Cost to Make Arrays Unequal: a cheapest-path search over every arrangement of the first row, each swap of i and j costing i + j
    static void p2499() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 6); int[] a = ia(n, 1, 3), b = ia(n, 1, 3); Map<String, Long> dist = new HashMap<>(); PriorityQueue<Object[]> pq = new PriorityQueue<>((x, y) -> Long.compare((long) x[0], (long) y[0])); pq.add(new Object[]{0L, a.clone()}); long e = -1;
            while (!pq.isEmpty()) { Object[] top = pq.poll(); long d = (long) top[0]; int[] x = (int[]) top[1]; String k = Arrays.toString(x); if (dist.containsKey(k)) continue; dist.put(k, d); boolean ok = true; for (int i = 0; i < n; i++) if (x[i] == b[i]) ok = false; if (ok) { e = d; break; } for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { int[] y = x.clone(); int z = y[i]; y[i] = y[j]; y[j] = z; if (!dist.containsKey(Arrays.toString(y))) pq.add(new Object[]{d + i + j, y}); } }
            same(e, Layer3Problems.lc2499MinimumTotalCostToMakeArraysUnequal(copy(a), copy(b)), a, b);
        }
    }

    // prime factors with repeats, by trial division
    static List<Integer> pf(int x) { List<Integer> l = new ArrayList<>(); for (int d = 2; (long) d * d <= x; d++) while (x % d == 0) { l.add(d); x /= d; } if (x > 1) l.add(x); return l; }

    // 2507 Smallest Value After Replacing With Sum of Prime Factors: replace until the value stops changing
    static void p2507() { for (int n = 2; n <= 3000; n++) { int x = n; while (true) { int s = 0; for (int p : pf(x)) s += p; if (s == x) break; x = s; } same((long) x, Layer3Problems.lc2507SmallestValueAfterReplacingWithSumOfPrimeFactors(n), n); } }

    // 2521 Distinct Prime Factors of Product of Array: every prime of every value in a set
    static void p2521() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 2, 1000); Set<Integer> s = new HashSet<>(); for (int x : a) s.addAll(pf(x)); same(s.size(), Layer3Problems.lc2521DistinctPrimeFactorsOfProductOfArray(copy(a)), a); } }

    // 2523 Closest Prime Numbers in Range: every pair of primes in the range by trial division
    static void p2523() {
        for (int t = 0; t < 400; t++) {
            int l = ri(1, t % 3 == 0 ? 100 : 100000), r = l + ri(0, 300); List<Integer> ps = new ArrayList<>(); for (int x = l; x <= r; x++) if (prime2614(x)) ps.add(x);
            int[] e = {-1, -1}; for (int i = 0; i < ps.size(); i++) for (int j = i + 1; j < ps.size(); j++) if (e[0] < 0 || ps.get(j) - ps.get(i) < e[1] - e[0] || (ps.get(j) - ps.get(i) == e[1] - e[0] && ps.get(i) < e[0])) { e[0] = ps.get(i); e[1] = ps.get(j); }
            same(e, Layer3Problems.lc2523ClosestPrimeNumbersInRange(l, r), l, r);
        }
    }

    // 2550 Count Collisions of Monkeys on a Polygon: every set of directions for small n, collisions checked; BigInteger for large n
    static void p2550() {
        for (int n = 3; n <= 14; n++) {
            long e = 0;
            for (int m = 0; m < (1 << n); m++) { boolean col = false; int[] at = new int[n]; for (int i = 0; i < n; i++) at[i] = (m >> i & 1) == 1 ? (i + 1) % n : (i + n - 1) % n; Set<Integer> s = new HashSet<>(); for (int x : at) if (!s.add(x)) col = true; for (int i = 0; i < n; i++) { int j = (i + 1) % n; if (at[i] == j && at[j] == i) col = true; } if (col) e++; }
            same(e, Layer3Problems.lc2550CountCollisionsOfMonkeysOnAPolygon(n), n);
        }
        same(java.math.BigInteger.TWO.modPow(java.math.BigInteger.valueOf(1000000000), java.math.BigInteger.valueOf(1000000007)).subtract(java.math.BigInteger.TWO).mod(java.math.BigInteger.valueOf(1000000007)).longValue(), Layer3Problems.lc2550CountCollisionsOfMonkeysOnAPolygon(1000000000), 1000000000);
    }

    // 2552 Count Increasing Quadruplets: every four places
    static void p2552() { for (int t = 0; t < 200; t++) { int n = ri(4, 13); int[] a = perm(n); for (int i = 0; i < n; i++) a[i]++; long e = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) for (int l = k + 1; l < n; l++) if (a[i] < a[k] && a[k] < a[j] && a[j] < a[l]) e++; same(e, Layer3Problems.lc2552CountIncreasingQuadruplets(copy(a)), a); } }

    // 2584 Split the Array to Make Coprime Products: multiply both sides with BigInteger at every cut
    static void p2584() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 12 : 1000); int e = -1;
            for (int i = 0; i + 1 < a.length && e < 0; i++) { java.math.BigInteger x = java.math.BigInteger.ONE, y = java.math.BigInteger.ONE; for (int j = 0; j < a.length; j++) if (j <= i) x = x.multiply(java.math.BigInteger.valueOf(a[j])); else y = y.multiply(java.math.BigInteger.valueOf(a[j])); if (x.gcd(y).equals(java.math.BigInteger.ONE)) e = i; }
            same(e, Layer3Problems.lc2584SplitTheArrayToMakeCoprimeProducts(copy(a)), a);
        }
    }

    // 2587 Rearrange Array to Maximize Prefix Score: every ordering
    static int best2587(List<Integer> rest, long sum) { if (rest.isEmpty()) return 0; int b = 0; Set<Integer> tried = new HashSet<>(); for (int i = 0; i < rest.size(); i++) if (tried.add(rest.get(i))) { List<Integer> r = new ArrayList<>(rest); int x = r.remove(i); long s = sum + x; b = Math.max(b, (s > 0 ? 1 : 0) + best2587(r, s)); } return b; }
    static void p2587() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 7), -10, 10); same(best2587(list(a), 0), Layer3Problems.lc2587RearrangeArrayToMaximizePrefixScore(copy(a)), a); } }

    // 2610 Convert an Array Into a 2D Array With Conditions: the rows must hold distinct values, use every value, and be as few as the most common value's count
    static void p2610() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 20), 1, 5); List<List<Integer>> g = Layer3Problems.lc2610ConvertAnArrayIntoA2DArrayWithConditions(copy(a)); int most = 0; for (int x : a) most = Math.max(most, Collections.frequency(list(a), x));
            List<Integer> all = new ArrayList<>(); boolean ok = g.size() == most; for (List<Integer> r : g) { if (new HashSet<>(r).size() != r.size()) ok = false; all.addAll(r); }
            check(ok && sorted(all).equals(list(sorted(a))), "input", a, "got", g);
        }
    }

    // 2670 Find the Distinct Difference Array: sets of each side for every place
    static void p2670() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, 6); int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) { Set<Integer> l = new HashSet<>(), r = new HashSet<>(); for (int j = 0; j < a.length; j++) (j <= i ? l : r).add(a[j]); e[i] = l.size() - r.size(); } same(e, Layer3Problems.lc2670FindTheDistinctDifferenceArray(copy(a)), a); } }

    // 2673 Make Costs of Paths Equal in a Binary Tree: on the numbered perfect tree, raise the cheaper child path at each node, bottom up
    static long[] path2673(int[] c, int i) { int n = c.length; if (2 * i + 1 >= n) return new long[]{c[i], 0}; long[] l = path2673(c, 2 * i + 1), r = path2673(c, 2 * i + 2); return new long[]{c[i] + Math.max(l[0], r[0]), l[1] + r[1] + Math.abs(l[0] - r[0])}; }
    static void p2673() { for (int t = 0; t < 400; t++) { int n = (1 << ri(1, 7)) - 1; int[] c = ia(n, 1, 10000); same(path2673(c, 0)[1], Layer3Problems.lc2673MakeCostsOfPathsEqualInABinaryTree(n, copy(c)), c); } }

    // 2680 Maximum OR: every way to share the k doublings among the entries
    static long best2680(int[] a, int i, int left, long acc) { if (i == a.length - 1) return acc | ((long) a[i] << left); long b = 0; for (int d = 0; d <= left; d++) b = Math.max(b, best2680(a, i + 1, left - d, acc | ((long) a[i] << d))); return b; }
    static void p2680() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 6), 1, t % 2 == 0 ? 16 : 1000000000); int k = ri(1, 5); same(best2680(a, 0, k, 0), Layer3Problems.lc2680MaximumOr(copy(a), k), a, k); } }

    // 2683 Neighboring Bitwise XOR: try both first bits, rebuild, check the wrap-around
    static void p2683() { for (int t = 0; t < 500; t++) { int[] d = ia(ri(1, 15), 0, 1); boolean e = false; for (int s = 0; s < 2; s++) { int[] o = new int[d.length]; o[0] = s; for (int i = 0; i + 1 < d.length; i++) o[i + 1] = o[i] ^ d[i]; if ((o[d.length - 1] ^ o[0]) == d[d.length - 1]) e = true; } same(e, Layer3Problems.lc2683NeighboringBitwiseXor(copy(d)), d); } }

    // 2761 Prime Pairs With Target Sum: every x by trial division
    static void p2761() { for (int n = 1; n <= 2000; n += (n < 100 ? 1 : 37)) { List<List<Integer>> e = new ArrayList<>(); for (int x = 2; x <= n - x; x++) if (prime2614(x) && prime2614(n - x)) e.add(Arrays.asList(x, n - x)); same(e, Layer3Problems.lc2761PrimePairsWithTargetSum(n), n); } }

    // 2766 Relocate Marbles: a sorted set of positions, moved step by step
    static void p2766() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 10), 1, 20); TreeSet<Integer> s = new TreeSet<>(list(a)); int m = ri(0, 6); int[] f = new int[m], to = new int[m];
            for (int i = 0; i < m; i++) { List<Integer> l = new ArrayList<>(s); f[i] = l.get(ri(0, l.size() - 1)); to[i] = ri(1, 20); s.remove(f[i]); s.add(to[i]); }
            same(new ArrayList<>(s), Layer3Problems.lc2766RelocateMarbles(copy(a), copy(f), copy(to)), a, f, to);
        }
    }

    // 2768 Number of Black Blocks: look at every 2 by 2 block of a small grid
    static void p2768() {
        for (int t = 0; t < 300; t++) {
            int m = ri(2, 8), n = ri(2, 8); Set<String> bl = new HashSet<>(); List<int[]> cs = new ArrayList<>(); for (int k = ri(0, 10); k > 0; k--) { int r = ri(0, m - 1), c = ri(0, n - 1); if (bl.add(r + "," + c)) cs.add(new int[]{r, c}); }
            long[] e = new long[5]; for (int r = 0; r + 1 < m; r++) for (int c = 0; c + 1 < n; c++) { int k = 0; for (int dr = 0; dr < 2; dr++) for (int dc = 0; dc < 2; dc++) if (bl.contains((r + dr) + "," + (c + dc))) k++; e[k]++; }
            same(e, Layer3Problems.lc2768NumberOfBlackBlocks(m, n, cs.toArray(new int[0][])), m, n, cs);
        }
        same(new long[]{(100000L - 1) * (100000L - 1) - 1, 1, 0, 0, 0}, Layer3Problems.lc2768NumberOfBlackBlocks(100000, 100000, new int[][]{{0, 0}}), "corner of a 1e5 grid");
    }

    // 2835 Minimum Operations to Form Subsequence With Target Sum: a breadth-first search over the multisets that halving can make
    static boolean sum2835(List<Integer> l, int target) { boolean[] can = new boolean[target + 1]; can[0] = true; for (int x : l) for (int s = target; s >= x; s--) if (can[s - x]) can[s] = true; return can[target]; }
    static void p2835() {
        for (int t = 0; t < 200; t++) {
            List<Integer> a = new ArrayList<>(); for (int i = ri(1, 4); i > 0; i--) a.add(1 << ri(0, 4)); int target = ri(1, 40); Collections.sort(a);
            int e = -1; Map<String, Integer> d = new HashMap<>(); ArrayDeque<List<Integer>> q = new ArrayDeque<>(); q.add(a); d.put(a.toString(), 0);
            while (!q.isEmpty()) { List<Integer> x = q.poll(); int k = d.get(x.toString()); if (sum2835(x, target)) { e = k; break; } for (int i = 0; i < x.size(); i++) if (x.get(i) > 1 && (i == 0 || !x.get(i).equals(x.get(i - 1)))) { List<Integer> y = new ArrayList<>(x); int v = y.remove(i); y.add(v / 2); y.add(v / 2); Collections.sort(y); if (d.putIfAbsent(y.toString(), k + 1) == null) q.add(y); } }
            same(e, Layer3Problems.lc2835MinimumOperationsToFormSubsequenceWithTargetSum(new ArrayList<>(a), target), a, target);
        }
    }

    // 2850 Minimum Moves to Spread Stones Over Grid: a breadth-first search over stone layouts, one stone one step at a time
    static void p2850() {
        for (int t = 0; t < 40; t++) {
            int[] c = new int[9]; for (int k = 0; k < 9; k++) c[ri(0, 8)]++;
            Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(c.clone()); d.put(Arrays.toString(c), 0); long e = -1;
            while (!q.isEmpty()) { int[] x = q.poll(); int k = d.get(Arrays.toString(x)); boolean done = true; for (int v : x) if (v != 1) done = false; if (done) { e = k; break; } for (int i = 0; i < 9; i++) if (x[i] > 1) for (int j : new int[]{i - 3, i + 3, i % 3 > 0 ? i - 1 : -1, i % 3 < 2 ? i + 1 : -1}) if (j >= 0 && j < 9) { int[] y = x.clone(); y[i]--; y[j]++; if (d.putIfAbsent(Arrays.toString(y), k + 1) == null) q.add(y); } }
            int[][] g = new int[3][3]; for (int i = 0; i < 9; i++) g[i / 3][i % 3] = c[i];
            same(e, Layer3Problems.lc2850MinimumMovesToSpreadStonesOverGrid(copy(g)), g);
        }
    }

    // 2856 Minimum Array Length After Pair Removals: try every removal of two different values, remembering counts already seen
    static int best2856(int[] cnt, Map<String, Integer> memo) { String k = Arrays.toString(cnt); Integer m = memo.get(k); if (m != null) return m; int tot = 0; for (int c : cnt) tot += c; int b = tot; for (int i = 0; i < cnt.length; i++) for (int j = i + 1; j < cnt.length; j++) if (cnt[i] > 0 && cnt[j] > 0) { cnt[i]--; cnt[j]--; b = Math.min(b, best2856(cnt, memo)); cnt[i]++; cnt[j]++; } memo.put(k, b); return b; }
    static void p2856() { for (int t = 0; t < 300; t++) { int[] a = sortedArr(ri(1, 12), 1, 4); int[] cnt = new int[5]; for (int x : a) cnt[x]++; same(best2856(cnt, new HashMap<>()), Layer3Problems.lc2856MinimumArrayLengthAfterPairRemovals(list(a)), a); } }

    // 2862 Maximum Element-Sum of a Complete Subset of Indices: every set of places whose pairwise products are squares
    static boolean sq2862(long x) { long r = (long) Math.sqrt((double) x); while (r * r > x) r--; while ((r + 1) * (r + 1) <= x) r++; return r * r == x; }
    static void p2862() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 13); int[] a = ia(n, 1, 1000); long e = 0;
            for (int m = 1; m < (1 << n); m++) { boolean ok = true; long s = 0; for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) { s += a[i]; for (int j = i + 1; j < n; j++) if ((m >> j & 1) == 1 && !sq2862((long) (i + 1) * (j + 1))) { ok = false; break; } } if (ok) e = Math.max(e, s); }
            same(e, Layer3Problems.lc2862MaximumElementSumOfACompleteSubsetOfIndices(list(a)), a);
        }
    }

    // 2870 Minimum Number of Operations to Make Array Empty: for each count, every split into twos and threes
    static void p2870() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 25), 1, 5); long e = 0; for (int v = 1; v <= 5; v++) { int c = 0; for (int x : a) if (x == v) c++; if (c == 0) continue; long best = -1; for (int three = 0; 3 * three <= c; three++) if ((c - 3 * three) % 2 == 0) { long ops = three + (c - 3 * three) / 2; if (best < 0 || ops < best) best = ops; } if (best < 0) { e = -1; break; } e += best; } same(e, Layer3Problems.lc2870MinimumNumberOfOperationsToMakeArrayEmpty(copy(a)), a); } }

    // ---- chunk 19: 25 problems, Layer3Problems.java from line 5745 (problem 2872) to problem 3179
    // 2872 Maximum Number of K-Divisible Components: every set of edges to cut, parts found by a search
    static void p2872() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11); int[][] ed = treeEdges(n); int k = ri(1, 4); int[] v = ia(n, 0, 6); int tot = 0; for (int x : v) tot += x; v[0] += (k - tot % k) % k;
            int e = 0;
            for (int m = 0; m < (1 << ed.length); m++) {
                int[] comp = new int[n]; Arrays.fill(comp, -1); boolean ok = true; int parts = 0;
                for (int s = 0; s < n; s++) if (comp[s] < 0) { long sum = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); comp[s] = s; while (!q.isEmpty()) { int u = q.poll(); sum += v[u]; for (int j = 0; j < ed.length; j++) if ((m >> j & 1) == 0) { int w = ed[j][0] == u ? ed[j][1] : ed[j][1] == u ? ed[j][0] : -1; if (w >= 0 && comp[w] < 0) { comp[w] = s; q.add(w); } } } if (sum % k != 0) ok = false; parts++; }
                if (ok) e = Math.max(e, parts);
            }
            same(e, Layer3Problems.lc2872MaximumNumberOfKDivisibleComponents(n, copy(ed), copy(v), k), n, ed, v, k);
        }
    }

    // 2897 Apply Operations on Array to Maximize Sum of Squares: every row the AND/OR swaps can reach, the best k squares
    static void p2897() {
        for (int t = 0; t < 150; t++) {
            int[] a = ia(ri(1, 4), 0, 7); int k = ri(1, a.length); Set<String> seen = new HashSet<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); int[] s0 = sorted(a); q.add(s0); seen.add(Arrays.toString(s0)); long e = 0;
            while (!q.isEmpty()) { int[] x = q.poll(); int[] d = sorted(x); long s = 0; for (int i = 0; i < k; i++) s += (long) d[d.length - 1 - i] * d[d.length - 1 - i]; e = Math.max(e, s); for (int i = 0; i < x.length; i++) for (int j = 0; j < x.length; j++) if (i != j) { int[] y = x.clone(); y[i] = x[i] & x[j]; y[j] = x[i] | x[j]; y = sorted(y); if (seen.add(Arrays.toString(y))) q.add(y); } }
            same(e % 1000000007L, Layer3Problems.lc2897ApplyOperationsOnArrayToMaximizeSumOfSquares(list(a), k), a, k);
        }
    }

    // 2910 Minimum Number of Groups to Create a Valid Assignment: for every base size s, split each count into groups of s and s+1 by trying every mix
    static void p2910() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 25), 1, 4); Map<Integer, Integer> c = new HashMap<>(); for (int x : a) c.merge(x, 1, Integer::sum); long e = Long.MAX_VALUE;
            for (int s = 1; s <= a.length; s++) { long g = 0; boolean ok = true; for (int cnt : c.values()) { long best = -1; for (int x = 0; x * s <= cnt; x++) if ((cnt - x * s) % (s + 1) == 0) { long gg = x + (cnt - x * s) / (s + 1); if (best < 0 || gg < best) best = gg; } if (best < 0) { ok = false; break; } g += best; } if (ok) e = Math.min(e, g); }
            same(e, Layer3Problems.lc2910MinimumNumberOfGroupsToCreateAValidAssignment(copy(a)), a);
        }
    }

    // 2930 Number of Strings Which Can Be Rearranged to Contain Substring: count every text of length n with an l, two e's and a t (small n), plus known answers
    static void p2930() {
        for (int n = 1; n <= 4; n++) { long e = 0; int top = 1; for (int i = 0; i < n; i++) top *= 26; for (int v = 0; v < top; v++) { int l = 0, ee = 0, tt = 0, w = v; for (int i = 0; i < n; i++, w /= 26) { int c = w % 26; if (c == 'l' - 'a') l++; if (c == 'e' - 'a') ee++; if (c == 't' - 'a') tt++; } if (l >= 1 && ee >= 2 && tt >= 1) e++; } same(e, Layer3Problems.lc2930NumberOfStringsWhichCanBeRearrangedToContainSubstring(n), n); }
        same(83943898L, Layer3Problems.lc2930NumberOfStringsWhichCanBeRearrangedToContainSubstring(10), 10);
    }

    // 2947 Count Beautiful Substrings I: every stretch counted directly
    static void p2947() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 20), "aebx"); int k = ri(1, 6); long e = 0; for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) { int v = 0, c = 0; for (int q = i; q <= j; q++) if ("aeiou".indexOf(s.charAt(q)) >= 0) v++; else c++; if (v == c && (v * c) % k == 0) e++; } same(e, Layer3Problems.lc2947CountBeautifulSubstringsI(s, k), s, k); } }

    // 2961 Double Modular Exponentiation: BigInteger powers
    static void p2961() {
        for (int t = 0; t < 300; t++) {
            int[][] v = new int[ri(1, 8)][]; for (int i = 0; i < v.length; i++) v[i] = new int[]{ri(1, 1000), ri(1, 1000), ri(1, 1000), ri(1, 1000)}; int tg = ri(0, 3);
            List<Integer> e = new ArrayList<>(); for (int i = 0; i < v.length; i++) { java.math.BigInteger x = java.math.BigInteger.valueOf(v[i][0]).modPow(java.math.BigInteger.valueOf(v[i][1]), java.math.BigInteger.TEN); if (x.modPow(java.math.BigInteger.valueOf(v[i][2]), java.math.BigInteger.valueOf(v[i][3])).intValue() == tg) e.add(i); }
            same(e, Layer3Problems.lc2961DoubleModularExponentiation(copy(v), tg), v, tg);
        }
    }

    // 3002 Maximum Size of a Set After Removals: every choice of half of each row to keep
    static void p3002() {
        for (int t = 0; t < 200; t++) {
            int n = 2 * ri(1, 4); int[] a = ia(n, 1, 6), b = ia(n, 1, 6); int e = 0;
            for (int x = 0; x < (1 << n); x++) { if (Integer.bitCount(x) != n / 2) continue; for (int y = 0; y < (1 << n); y++) { if (Integer.bitCount(y) != n / 2) continue; Set<Integer> s = new HashSet<>(); for (int i = 0; i < n; i++) { if ((x >> i & 1) == 1) s.add(a[i]); if ((y >> i & 1) == 1) s.add(b[i]); } e = Math.max(e, s.size()); } }
            same(e, Layer3Problems.lc3002MaximumSizeOfASetAfterRemovals(copy(a), copy(b)), a, b);
        }
    }

    // 3012 Minimize Length of Array Using Operations: a search over every operation, rows kept sorted
    static void p3012() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(1, 6), 1, 8); Set<String> seen = new HashSet<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(sorted(a)); seen.add(Arrays.toString(sorted(a))); long e = a.length;
            while (!q.isEmpty()) { int[] x = q.poll(); e = Math.min(e, x.length); for (int i = 0; i < x.length; i++) for (int j = 0; j < x.length; j++) if (i != j && x[i] > 0 && x[j] > 0) { int[] y = new int[x.length - 1]; int k = 0; for (int z = 0; z < x.length; z++) if (z != i && z != j) y[k++] = x[z]; y[k] = x[i] % x[j]; y = sorted(y); if (seen.add(Arrays.toString(y))) q.add(y); } }
            same(e, Layer3Problems.lc3012MinimizeLengthOfArrayUsingOperations(copy(a)), a);
        }
    }

    // 3014 / 3016 Minimum Number of Pushes: give each letter a place on a key (at most eight letters per place) by trying every choice
    static long best3014(int[] f, int i, int[] room) { if (i == f.length) return 0; long b = Long.MAX_VALUE; for (int p = 0; p < room.length; p++) if (room[p] > 0) { room[p]--; b = Math.min(b, (long) f[i] * (p + 1) + best3014(f, i + 1, room)); room[p]++; } return b; }
    static void p3014() { for (int t = 0; t < 200; t++) { String w = distinctWord(ri(1, 6)) + (t % 2 == 0 ? "" : "ghijk".substring(0, ri(0, 5))); int[] f = new int[26]; for (char c : w.toCharArray()) f[c - 'a']++; int[] used = Arrays.stream(f).filter(x -> x > 0).toArray(); same(best3014(used, 0, new int[]{8, 8, 8, 8}), Layer3Problems.lc3014MinimumNumberOfPushesToTypeWordI(w), w); } }
    static void p3016() { for (int t = 0; t < 150; t++) { String w = rs(ri(1, 30), "abcdefghijk"); int[] f = new int[26]; for (char c : w.toCharArray()) f[c - 'a']++; int[] used = Arrays.stream(f).filter(x -> x > 0).toArray(); same(best3014(used, 0, new int[]{8, 8}), Layer3Problems.lc3016MinimumNumberOfPushesToTypeWordII(w), w); } }

    // 3021 Alice and Bob Playing Flower Game: every pair x, y with an odd sum
    static void p3021() { for (int n = 1; n <= 40; n++) for (int m = 1; m <= 40; m++) { long e = 0; for (int x = 1; x <= n; x++) for (int y = 1; y <= m; y++) if ((x + y) % 2 == 1) e++; same(e, Layer3Problems.lc3021AliceAndBobPlayingFlowerGame(n, m), n, m); } same(5000000000L, Layer3Problems.lc3021AliceAndBobPlayingFlowerGame(100000, 100000), "1e5 by 1e5"); }

    // 3035 Maximum Palindromes After Operations: every set of words to make palindromes; letter pairs needed must not exceed pairs available
    static void p3035() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(1, 8), 1, 5, "abc"); int pairs = 0; int[] f = new int[26]; for (String x : w) for (char c : x.toCharArray()) f[c - 'a']++; for (int c : f) pairs += c / 2; int e = 0;
            for (int m = 0; m < (1 << w.length); m++) { int need = 0; for (int i = 0; i < w.length; i++) if ((m >> i & 1) == 1) need += w[i].length() / 2; if (need <= pairs) e = Math.max(e, Integer.bitCount(m)); }
            same(e, Layer3Problems.lc3035MaximumPalindromesAfterOperations(copy(w)), (Object) w);
        }
    }

    // 3040 Maximum Number of Operations With the Same Score II: try every move at every step, the first move setting the score
    static long ops3040(int[] a, int l, int r, int target) { if (r - l < 1) return 0; long b = 0; if (a[l] + a[l + 1] == target) b = Math.max(b, 1 + ops3040(a, l + 2, r, target)); if (a[r - 1] + a[r] == target) b = Math.max(b, 1 + ops3040(a, l, r - 2, target)); if (a[l] + a[r] == target) b = Math.max(b, 1 + ops3040(a, l + 1, r - 1, target)); return b; }
    static void p3040() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(2, 12), 1, 3); int n = a.length; long e = 0; for (int tg : new int[]{a[0] + a[1], a[n - 2] + a[n - 1], a[0] + a[n - 1]}) e = Math.max(e, ops3040(a, 0, n - 1, tg)); same(e, Layer3Problems.lc3040MaximumNumberOfOperationsWithTheSameScoreII(copy(a)), a); } }

    // 3045 Count Prefix and Suffix Pairs II: every earlier and later pair checked with startsWith and endsWith
    static void p3045() { for (int t = 0; t < 400; t++) { String[] w = rsa(ri(1, 12), 1, 5, "ab"); long e = 0; for (int i = 0; i < w.length; i++) for (int j = i + 1; j < w.length; j++) if (w[j].startsWith(w[i]) && w[j].endsWith(w[i])) e++; same(e, Layer3Problems.lc3045CountPrefixAndSuffixPairsII(copy(w)), (Object) w); } }

    // 3076 Shortest Uncommon Substring in an Array: each piece of a word, shortest then smallest, tested against every other word with contains
    static void p3076() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(2, 6), 1, 6, "abc"); String[] e = new String[w.length];
            for (int k = 0; k < w.length; k++) { String best = ""; for (int len = 1; len <= w[k].length() && best.isEmpty(); len++) { List<String> ps = new ArrayList<>(); for (int i = 0; i + len <= w[k].length(); i++) ps.add(w[k].substring(i, i + len)); Collections.sort(ps); for (String p : ps) { boolean other = false; for (int j = 0; j < w.length; j++) if (j != k && w[j].contains(p)) other = true; if (!other) { best = p; break; } } } e[k] = best; }
            same(e, Layer3Problems.lc3076ShortestUncommonSubstringInAnArray(copy(w)), (Object) w);
        }
    }

    // 3077 Maximum Strength of K Disjoint Subarrays: every choice of k disjoint non-empty stretches in order
    static long best3077(int[] a, int from, int i, int k, long acc) {
        if (i == k) return acc; long b = Long.MIN_VALUE;
        for (int l = from; l < a.length; l++) { long s = 0; for (int r = l; r < a.length; r++) { s += a[r]; long w = (long) (k - i) * (i % 2 == 0 ? 1 : -1); long rest = best3077(a, r + 1, i + 1, k, acc + w * s); if (rest != Long.MIN_VALUE) b = Math.max(b, rest); } }
        return b;
    }
    static void p3077() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 9), -20, 20); int k = 2 * ri(0, Math.min(2, (a.length - 1) / 2)) + 1; same(best3077(a, 0, 0, k, 0), Layer3Problems.lc3077MaximumStrengthOfKDisjointSubarrays(copy(a), k), a, k); } }

    // 3084 Count Substrings Starting and Ending with Given Character: every start and end
    static void p3084() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 25), "abc"); char c = 'a'; long e = 0; for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) if (s.charAt(i) == c && s.charAt(j) == c) e++; same(e, Layer3Problems.lc3084CountSubstringsStartingAndEndingWithGivenCharacter(s, c), s); } }

    // 3113 Find the Number of Subarrays Where Boundary Elements Are Maximum: every stretch
    static void p3113() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, t % 2 == 0 ? 3 : 10); long e = 0; for (int i = 0; i < a.length; i++) { int mx = 0; for (int j = i; j < a.length; j++) { mx = Math.max(mx, a[j]); if (a[i] == mx && a[j] == mx) e++; } } same(e, Layer3Problems.lc3113FindTheNumberOfSubarraysWhereBoundaryElementsAreMaximum(copy(a)), a); } }

    // 3115 Maximum Prime Difference: every pair of prime places
    static void p3115() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, 100); if (!Arrays.stream(a).anyMatch(Layer3Referee::prime2614)) a[ri(0, a.length - 1)] = 97; long e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) if (prime2614(a[i]) && prime2614(a[j])) e = Math.max(e, j - i); same(e, Layer3Problems.lc3115MaximumPrimeDifference(copy(a)), a); } }

    // 3128 Right Triangles: every triple of ones, checked for a corner sharing a row with one and a column with the other
    static void p3128() {
        for (int t = 0; t < 200; t++) {
            int R = ri(1, 5), C = ri(1, 5); int[][] g = grid(R, C, 0, 1); List<int[]> ones = new ArrayList<>(); for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (g[i][j] == 1) ones.add(new int[]{i, j}); long e = 0;
            for (int x = 0; x < ones.size(); x++) for (int y = x + 1; y < ones.size(); y++) for (int z = y + 1; z < ones.size(); z++) { int[][] p = {ones.get(x), ones.get(y), ones.get(z)}; boolean ok = false; for (int c = 0; c < 3; c++) { int[] a = p[c], b = p[(c + 1) % 3], d = p[(c + 2) % 3]; if ((a[0] == b[0] && a[1] == d[1]) || (a[0] == d[0] && a[1] == b[1])) ok = true; } if (ok) e++; }
            same(e, Layer3Problems.lc3128RightTriangles(copy(g)), g);
        }
    }

    // 3137 Minimum Number of Operations to Make Word K-Periodic: count every block by scanning
    static void p3137() { for (int t = 0; t < 400; t++) { int k = ri(1, 3); String w = rs(k * ri(1, 8), "ab"); int blocks = w.length() / k, most = 0; for (int i = 0; i < blocks; i++) { int c = 0; for (int j = 0; j < blocks; j++) if (w.substring(i * k, i * k + k).equals(w.substring(j * k, j * k + k))) c++; most = Math.max(most, c); } same((long) (blocks - most), Layer3Problems.lc3137MinimumNumberOfOperationsToMakeWordKPeriodic(w, k), w, k); } }

    // 3148 Maximum Difference Score in a Grid: every pair of cells where the second is down and right of the first
    static void p3148() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 6), C = ri(1, 6); if (R * C < 2) C = 2; int[][] g = grid(R, C, 1, 100); long e = Long.MIN_VALUE;
            for (int a = 0; a < R; a++) for (int b = 0; b < C; b++) for (int c = a; c < R; c++) for (int d = b; d < C; d++) if (c != a || d != b) e = Math.max(e, g[c][d] - g[a][b]);
            List<List<Integer>> gl = new ArrayList<>(); for (int[] r : g) gl.add(list(r));
            same(e, Layer3Problems.lc3148MaximumDifferenceScoreInAGrid(gl), g);
        }
    }

    // 3165 Maximum Sum of Subsequence With Non-adjacent Elements: after each update, the take-or-skip table over the whole row
    static void p3165() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), -20, 20); int[][] q = new int[ri(1, 8)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, a.length - 1), ri(-20, 20)};
            int[] cur = copy(a); long e = 0;
            for (int[] x : q) { cur[x[0]] = x[1]; long take = 0, skip = 0; for (int v : cur) { long nt = skip + v, ns = Math.max(take, skip); take = nt; skip = ns; } e = (e + Math.max(take, skip)) % 1000000007L; }
            same(e, Layer3Problems.lc3165MaximumSumOfSubsequenceWithNonAdjacentElements(copy(a), copy(q)), a, q);
        }
    }

    // 3171 Find Subarray With Bitwise OR Closest to K: the OR of every stretch
    static void p3171() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, t % 2 == 0 ? 15 : 1000000000); int k = ri(1, t % 2 == 0 ? 20 : 1000000000); long e = Long.MAX_VALUE; for (int i = 0; i < a.length; i++) { int x = 0; for (int j = i; j < a.length; j++) { x |= a[j]; e = Math.min(e, Math.abs((long) k - x)); } } same(e, Layer3Problems.lc3171FindSubarrayWithBitwiseOrClosestToK(copy(a), k), a, k); } }

    // 3179 Find the N-th Value After K Seconds: a binomial coefficient C(n + k - 1, k) by BigInteger
    static void p3179() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 1000), k = ri(1, 1000); java.math.BigInteger c = java.math.BigInteger.ONE; for (int i = 1; i <= k; i++) c = c.multiply(java.math.BigInteger.valueOf(n - 1 + i)).divide(java.math.BigInteger.valueOf(i));
            same(c.mod(java.math.BigInteger.valueOf(1000000007)).longValue(), Layer3Problems.lc3179FindTheNThValueAfterKSeconds(n, k), n, k);
        }
    }

    // ---- chunk 20: 25 problems, Layer3Problems.java from line 6119 (problem 3206) to problem 3545
    // 3206 Alternating Groups I: each tile as the middle of three around the circle
    static void p3206() { for (int t = 0; t < 400; t++) { int[] c = ia(ri(3, 20), 0, 1); int n = c.length, e = 0; for (int i = 0; i < n; i++) if (c[(i + n - 1) % n] != c[i] && c[i] != c[(i + 1) % n]) e++; same(e, Layer3Problems.lc3206AlternatingGroupsI(copy(c)), c); } }

    // 3209 Number of Subarrays With AND Value of K: the AND of every stretch
    static void p3209() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 0, 7); int k = ri(0, 7); long e = 0; for (int i = 0; i < a.length; i++) { int x = -1; for (int j = i; j < a.length; j++) { x &= a[j]; if (x == k) e++; } } same(e, Layer3Problems.lc3209NumberOfSubarraysWithAndValueOfK(copy(a), k), a, k); } }

    // 3277 Maximum XOR Score Subarray Queries: fold every stretch by neighbour XOR until one value is left, best inside each range
    static int fold3277(int[] a, int l, int r) { int[] x = Arrays.copyOfRange(a, l, r + 1); for (int len = x.length; len > 1; len--) for (int i = 0; i + 1 < len; i++) x[i] ^= x[i + 1]; return x[0]; }
    static void p3277() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(1, 10), 0, t % 2 == 0 ? 7 : 1000); int[][] q = new int[ri(1, 6)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, a.length - 1); q[i] = new int[]{l, ri(l, a.length - 1)}; }
            int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) for (int l = q[i][0]; l <= q[i][1]; l++) for (int r = l; r <= q[i][1]; r++) e[i] = Math.max(e[i], fold3277(a, l, r));
            same(e, Layer3Problems.lc3277MaximumXorScoreSubarrayQueries(copy(a), copy(q)), a, q);
        }
    }

    // 3312 Sorted GCD Pair Queries: list every pair's gcd, sort, look up
    static void p3312() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(2, 15), 1, 30); List<Integer> g = new ArrayList<>(); for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) g.add(java.math.BigInteger.valueOf(a[i]).gcd(java.math.BigInteger.valueOf(a[j])).intValue()); Collections.sort(g);
            long[] q = new long[ri(1, 6)]; for (int i = 0; i < q.length; i++) q[i] = ri(0, g.size() - 1); int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) e[i] = g.get((int) q[i]);
            same(e, Layer3Problems.lc3312SortedGcdPairQueries(copy(a), copy(q)), a, q);
        }
    }

    // 3326 Minimum Division Operations to Make Array Non Decreasing: each value stays or drops to its smallest prime factor; every choice tried
    static void p3326() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 30 : 1000); long e = -1;
            for (int m = 0; m < (1 << a.length); m++) { int[] b = new int[a.length]; boolean ok = true; for (int i = 0; i < a.length; i++) { b[i] = a[i]; if ((m >> i & 1) == 1) { if (a[i] == 1 || pf(a[i]).get(0) == a[i]) { ok = false; break; } b[i] = pf(a[i]).get(0); } } if (!ok) continue; for (int i = 0; i + 1 < a.length; i++) if (b[i] > b[i + 1]) ok = false; if (ok && (e < 0 || Integer.bitCount(m) < e)) e = Integer.bitCount(m); }
            same(e, Layer3Problems.lc3326MinimumDivisionOperationsToMakeArrayNonDecreasing(copy(a)), a);
        }
    }

    // 3332 Maximum Points Tourist Can Earn: every start and every choice on each day
    static long tour3332(int day, int c, int k, int n, int[][] st, int[][] tr) { if (day == k) return 0; long b = st[day][c] + tour3332(day + 1, c, k, n, st, tr); for (int to = 0; to < n; to++) if (to != c) b = Math.max(b, tr[c][to] + tour3332(day + 1, to, k, n, st, tr)); return b; }
    static void p3332() { for (int t = 0; t < 200; t++) { int n = ri(1, 4), k = ri(1, 4); int[][] st = grid(k, n, 1, 20), tr = grid(n, n, 0, 20); for (int i = 0; i < n; i++) tr[i][i] = 0; long e = 0; for (int c = 0; c < n; c++) e = Math.max(e, tour3332(0, c, k, n, st, tr)); same(e, Layer3Problems.lc3332MaximumPointsTouristCanEarn(n, k, copy(st), copy(tr)), n, k, st, tr); } }

    // 3337 Total Characters in String After Transformations II: letter counts stepped round by round
    static void p3337() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 10), "abyz"); int rounds = ri(1, t % 2 == 0 ? 10 : 2000); int[] nums = ia(26, 1, 3); long[] cnt = new long[26]; for (char c : s.toCharArray()) cnt[c - 'a']++;
            for (int r = 0; r < rounds; r++) { long[] nx = new long[26]; for (int c = 0; c < 26; c++) for (int j = 1; j <= nums[c]; j++) nx[(c + j) % 26] = (nx[(c + j) % 26] + cnt[c]) % 1000000007L; cnt = nx; }
            long e = 0; for (long x : cnt) e = (e + x) % 1000000007L;
            same(e, Layer3Problems.lc3337TotalCharactersInStringAfterTransformationsII(s, rounds, copy(nums)), s, rounds, nums);
        }
    }

    // 3348 Smallest Divisible Digit Product II: count up from the number until the digits are zero-free and their product is a multiple of t
    static void p3348() {
        for (int t = 0; t < 300; t++) {
            long num = ri(1, t % 2 == 0 ? 200 : 9999); long tt = ri(1, 60); String e = "-1";
            boolean ok7 = true; for (int p : pf((int) tt)) if (p > 7) ok7 = false;
            if (ok7) for (long x = num; ; x++) { String s = String.valueOf(x); if (s.indexOf('0') >= 0) continue; long prod = 1; for (char c : s.toCharArray()) prod *= c - '0'; if (prod % tt == 0) { e = s; break; } }
            same(e, Layer3Problems.lc3348SmallestDivisibleDigitProductII(String.valueOf(num), tt), num, tt);
        }
    }

    // 3361 Shift Distance Between Two Strings: a cheapest-path search on the 26-letter circle for each letter
    static void p3361() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 8); String s = rs(n, "abcxyz"), u = rs(n, "abcxyz"); int[] nc = ia(26, 0, 10), pc = ia(26, 0, 10); long e = 0;
            for (int i = 0; i < n; i++) { long[] d = new long[26]; Arrays.fill(d, Long.MAX_VALUE); d[s.charAt(i) - 'a'] = 0; boolean[] done = new boolean[26]; for (int it = 0; it < 26; it++) { int b = -1; for (int v = 0; v < 26; v++) if (!done[v] && (b < 0 || d[v] < d[b])) b = v; done[b] = true; int f = (b + 1) % 26, g = (b + 25) % 26; if (d[b] + nc[b] < d[f]) d[f] = d[b] + nc[b]; if (d[b] + pc[b] < d[g]) d[g] = d[b] + pc[b]; } e += d[u.charAt(i) - 'a']; }
            same(e, Layer3Problems.lc3361ShiftDistanceBetweenTwoStrings(s, u, copy(nc), copy(pc)), s, u, nc, pc);
        }
    }

    // 3366 Minimum Array Sum: every choice per value (nothing, halve, subtract, both in either order) within the budgets
    static long best3366(int[] a, int i, int k, int o1, int o2) {
        if (i == a.length) return 0; int x = a[i]; long h = (x + 1) / 2;
        long b = x + best3366(a, i + 1, k, o1, o2);
        if (o1 > 0) b = Math.min(b, h + best3366(a, i + 1, k, o1 - 1, o2));
        if (o2 > 0 && x >= k) b = Math.min(b, x - k + best3366(a, i + 1, k, o1, o2 - 1));
        if (o1 > 0 && o2 > 0) { if (h >= k) b = Math.min(b, h - k + best3366(a, i + 1, k, o1 - 1, o2 - 1)); if (x >= k) b = Math.min(b, (x - k + 1) / 2 + best3366(a, i + 1, k, o1 - 1, o2 - 1)); }
        return b;
    }
    static void p3366() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 7), 0, 30); int k = ri(0, 15), o1 = ri(0, a.length), o2 = ri(0, a.length); same(best3366(a, 0, k, o1, o2), Layer3Problems.lc3366MinimumArraySum(copy(a), k, o1, o2), a, k, o1, o2); } }

    // 3375 Minimum Operations to Make Array Values Equal to K: a search over the rows the allowed lowering moves can reach
    static void p3375() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 6), 1, 6); int k = ri(1, 6); Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(a.clone()); d.put(Arrays.toString(a), 0); int e = -1;
            while (!q.isEmpty()) { int[] x = q.poll(); int dd = d.get(Arrays.toString(x)); boolean all = true; for (int v : x) if (v != k) all = false; if (all) { e = dd; break; } for (int h = 0; h <= 6; h++) { Set<Integer> above = new HashSet<>(); for (int v : x) if (v > h) above.add(v); if (above.size() != 1) continue; int[] y = x.clone(); for (int i = 0; i < y.length; i++) if (y[i] > h) y[i] = h; if (d.putIfAbsent(Arrays.toString(y), dd + 1) == null) q.add(y); } }
            same(e, Layer3Problems.lc3375MinimumOperationsToMakeArrayValuesEqualToK(copy(a), k), a, k);
        }
    }

    // 3439 Reschedule Meetings for Maximum Free Time I: lay the meetings on a small timeline; every set of up to k meetings to move, packed in every order-keeping way, longest free stretch measured
    static int free3439(boolean[] busy) { int best = 0, run = 0; for (boolean b : busy) { run = b ? 0 : run + 1; best = Math.max(best, run); } return best; }
    static int place3439(int T, int[] st, int[] en, boolean[] moved, int i, boolean[] busy, int lastEnd) {
        if (i == st.length) return free3439(busy);
        int len = en[i] - st[i], best = 0;
        if (!moved[i]) { if (st[i] < lastEnd) return 0; for (int x = st[i]; x < en[i]; x++) if (busy[x]) return 0; for (int x = st[i]; x < en[i]; x++) busy[x] = true; best = place3439(T, st, en, moved, i + 1, busy, en[i]); for (int x = st[i]; x < en[i]; x++) busy[x] = false; return best; }
        for (int s = lastEnd; s + len <= T; s++) { boolean ok = true; for (int x = s; x < s + len; x++) if (busy[x]) ok = false; if (!ok) continue; for (int x = s; x < s + len; x++) busy[x] = true; best = Math.max(best, place3439(T, st, en, moved, i + 1, busy, s + len)); for (int x = s; x < s + len; x++) busy[x] = false; }
        return best;
    }
    static void p3439() {
        for (int t = 0; t < 80; t++) {
            int T = ri(2, 12), n = ri(1, 4); List<int[]> m = new ArrayList<>(); int at = 0; for (int i = 0; i < n && at < T; i++) { int s = at + ri(0, 2); if (s >= T) break; int e2 = Math.min(T, s + ri(1, 2)); m.add(new int[]{s, e2}); at = e2; }
            if (m.isEmpty()) { t--; continue; } int[] st = new int[m.size()], en = new int[m.size()]; for (int i = 0; i < m.size(); i++) { st[i] = m.get(i)[0]; en[i] = m.get(i)[1]; } int k = ri(1, m.size()); int e = 0;
            for (int mask = 0; mask < (1 << st.length); mask++) if (Integer.bitCount(mask) <= k) { boolean[] mv = new boolean[st.length]; for (int i = 0; i < st.length; i++) mv[i] = (mask >> i & 1) == 1; e = Math.max(e, place3439(T, st, en, mv, 0, new boolean[T], 0)); }
            same((long) e, Layer3Problems.lc3439RescheduleMeetingsForMaximumFreeTimeI(T, k, copy(st), copy(en)), T, k, st, en);
        }
    }

    // 3447 Assign Elements to Groups with Constraints: for each group, scan the elements in order
    static void p3447() { for (int t = 0; t < 400; t++) { int[] g = ia(ri(1, 10), 1, 30), el = ia(ri(1, 10), 1, 30); int[] e = new int[g.length]; for (int i = 0; i < g.length; i++) { e[i] = -1; for (int j = 0; j < el.length; j++) if (g[i] % el[j] == 0) { e[i] = j; break; } } same(e, Layer3Problems.lc3447AssignElementsToGroupsWithConstraints(copy(g), copy(el)), g, el); } }

    // 3448 Count Substrings Divisible By Last Digit: every stretch read as a number
    static void p3448() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 15), "0123456789"); long e = 0; for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) { int d = s.charAt(j) - '0'; if (d != 0 && new java.math.BigInteger(s.substring(i, j + 1)).mod(java.math.BigInteger.valueOf(d)).signum() == 0) e++; } same(e, Layer3Problems.lc3448CountSubstringsDivisibleByLastDigit(s), s); } }

    // 3459 Length of Longest V-Shaped Diagonal Segment: from every 1, every direction, every turning point, walk and count
    static void p3459() {
        int[][] dir = {{1, 1}, {1, -1}, {-1, -1}, {-1, 1}};
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 0, 2); long e = 0;
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (g[r][c] == 1) for (int d = 0; d < 4; d++) for (int turnAt = 0; turnAt <= 12; turnAt++) {
                int y = r, x = c, len = 1, dd = d; int want = 2;
                for (int step = 1; ; step++) { if (step == turnAt + 1 && turnAt > 0) dd = (d + 1) % 4; int ny = y + dir[dd][0], nx = x + dir[dd][1]; if (ny < 0 || ny >= R || nx < 0 || nx >= C || g[ny][nx] != want) break; y = ny; x = nx; len++; want = 2 - want; }
                e = Math.max(e, len);
            }
            same(e, Layer3Problems.lc3459LengthOfLongestVShapedDiagonalSegment(copy(g)), g);
        }
    }

    // 3469 Find Minimum Cost to Remove Array Elements: follow the rules with every choice of two among the first three
    static long cost3469(List<Integer> l) { if (l.size() < 3) return l.isEmpty() ? 0 : Collections.max(l); long b = Long.MAX_VALUE; int[][] pick = {{0, 1}, {0, 2}, {1, 2}}; for (int[] p : pick) { List<Integer> r = new ArrayList<>(l); int x = r.get(p[0]), y = r.get(p[1]); r.remove(p[1]); r.remove(p[0]); b = Math.min(b, Math.max(x, y) + cost3469(r)); } return b; }
    static void p3469() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 30); same(cost3469(list(a)), Layer3Problems.lc3469FindMinimumCostToRemoveArrayElements(copy(a)), a); } }

    // 3470 Permutations IV: list the alternating permutations in order and take the k-th
    static void alt3470(int n, List<Integer> cur, boolean[] used, List<int[]> out) { if (cur.size() == n) { out.add(arr(cur)); return; } for (int v = 1; v <= n; v++) if (!used[v] && (cur.isEmpty() || (v - cur.get(cur.size() - 1)) % 2 != 0)) { used[v] = true; cur.add(v); alt3470(n, cur, used, out); cur.remove(cur.size() - 1); used[v] = false; } }
    static void p3470() {
        for (int n = 1; n <= 8; n++) { List<int[]> all = new ArrayList<>(); alt3470(n, new ArrayList<>(), new boolean[n + 1], all); for (int t = 0; t < 15; t++) { long k = t < 3 ? t + 1 : t == 3 ? all.size() : t == 4 ? all.size() + 1 : rl(1, all.size() + 2); int[] e = k <= all.size() ? all.get((int) k - 1) : new int[0]; same(e, Layer3Problems.lc3470PermutationsIV(n, k), n, k); } }
        same(new int[0], Layer3Problems.lc3470PermutationsIV(100, 1000000000000000L * 1000), "n 100, k past every count");
    }

    // 3479 Fruits Into Baskets III: each fruit scans the baskets from the left
    static void p3479() { for (int t = 0; t < 400; t++) { int n = ri(1, 15); int[] f = ia(n, 1, 20), b = ia(n, 1, 20); boolean[] used = new boolean[n]; int e = 0; for (int x : f) { int at = -1; for (int i = 0; i < n; i++) if (!used[i] && b[i] >= x) { at = i; break; } if (at < 0) e++; else used[at] = true; } same(e, Layer3Problems.lc3479FruitsIntoBasketsIII(copy(f), copy(b)), f, b); } }

    // 3480 Maximize Subarrays After Removing One Conflicting Pair: drop each pair in turn and count the stretches holding no other pair
    static void p3480() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10); int[][] p = new int[ri(1, 6)][]; for (int i = 0; i < p.length; i++) { int a = ri(1, n), b; do b = ri(1, n); while (b == a); p[i] = new int[]{a, b}; } long e = 0;
            for (int drop = 0; drop < p.length; drop++) { long c = 0; for (int l = 1; l <= n; l++) for (int r = l; r <= n; r++) { boolean ok = true; for (int i = 0; i < p.length; i++) if (i != drop && Math.min(p[i][0], p[i][1]) >= l && Math.max(p[i][0], p[i][1]) <= r) ok = false; if (ok) c++; } e = Math.max(e, c); }
            same(e, Layer3Problems.lc3480MaximizeSubarraysAfterRemovingOneConflictingPair(n, copy(p)), n, p);
        }
    }

    // 3484 Design Spreadsheet: a plain map of cells, formulas read by hand
    static void p3484() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc3484Spreadsheet sh = new Layer3Problems.lc3484Spreadsheet(10); Map<String, Integer> ref = new HashMap<>();
            for (int s = 0; s < 30; s++) {
                String cell = (char) ('A' + ri(0, 2)) + "" + ri(1, 3); int op = ri(0, 2);
                if (op == 0) { int v = ri(0, 100000); sh.setCell(cell, v); ref.put(cell, v); }
                else if (op == 1) { sh.resetCell(cell); ref.remove(cell); }
                else { String a = rb() ? cell : String.valueOf(ri(0, 100000)), b = rb() ? (char) ('A' + ri(0, 2)) + "" + ri(1, 3) : String.valueOf(ri(0, 100000)); int x = Character.isLetter(a.charAt(0)) ? ref.getOrDefault(a, 0) : Integer.parseInt(a), y = Character.isLetter(b.charAt(0)) ? ref.getOrDefault(b, 0) : Integer.parseInt(b); same(x + y, sh.getValue("=" + a + "+" + b), "=" + a + "+" + b, ref); }
            }
        }
    }

    // 3494 Find the Minimum Amount of Time to Brew Potions: for each potion try start times upward until no wizard is still busy
    static void p3494() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 5), m = ri(1, 5); int[] sk = ia(n, 1, 5), mn = ia(m, 1, 5); long[] done = new long[n]; long start = 0;
            for (int j = 0; j < m; j++) { for (long s = start; ; s++) { boolean ok = true; long tm = s; for (int i = 0; i < n; i++) { if (tm < done[i]) { ok = false; break; } tm += (long) sk[i] * mn[j]; } if (ok) { long tm2 = s; for (int i = 0; i < n; i++) { tm2 += (long) sk[i] * mn[j]; done[i] = tm2; } start = s; break; } } }
            same(done[n - 1], Layer3Problems.lc3494FindTheMinimumAmountOfTimeToBrewPotions(copy(sk), copy(mn)), sk, mn);
        }
    }

    // 3495 Minimum Operations to Make Array Elements Zero: a search over the steps each number still needs, two numbers per move
    static void p3495() {
        for (int t = 0; t < 200; t++) {
            int[][] q = new int[ri(1, 3)][]; long e = 0;
            for (int i = 0; i < q.length; i++) {
                int l = ri(1, 300), r = l + ri(1, 4); q[i] = new int[]{l, r}; int[] st = new int[r - l + 1]; for (int x = l; x <= r; x++) { int s = 0, y = x; while (y > 0) { y /= 4; s++; } st[x - l] = s; }
                Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> bq = new ArrayDeque<>(); int[] s0 = sorted(st); bq.add(s0); d.put(Arrays.toString(s0), 0);
                while (!bq.isEmpty()) { int[] x = bq.poll(); int dd = d.get(Arrays.toString(x)); boolean z = true; for (int v : x) if (v > 0) z = false; if (z) { e += dd; break; } for (int a = 0; a < x.length; a++) for (int b = a + 1; b < x.length; b++) { int[] y = x.clone(); y[a] = Math.max(0, y[a] - 1); y[b] = Math.max(0, y[b] - 1); y = sorted(y); if (d.putIfAbsent(Arrays.toString(y), dd + 1) == null) bq.add(y); } }
            }
            same(e, Layer3Problems.lc3495MinimumOperationsToMakeArrayElementsZero(copy(q)), q);
        }
        same(1L, Layer3Problems.lc3495MinimumOperationsToMakeArrayElementsZero(new int[][]{{1, 2}}), "[1,2]");
    }

    // 3525 Find X Value of Array II: apply each change, then multiply out every stretch from the start place
    static void p3525() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 1, 1000000000); int k = ri(1, 5); int[][] q = new int[ri(1, 6)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, a.length - 1), ri(1, 1000000000), ri(0, a.length - 1), ri(0, k - 1)};
            int[] cur = copy(a); int[] e = new int[q.length];
            for (int i = 0; i < q.length; i++) { cur[q[i][0]] = q[i][1]; long p = 1; for (int j = q[i][2]; j < cur.length; j++) { p = p * (cur[j] % k) % k; if (p == q[i][3]) e[i]++; } }
            same(e, Layer3Problems.lc3525FindXValueOfArrayII(copy(a), k, copy(q)), a, k, q);
        }
    }

    // 3542 Minimum Operations to Convert All Elements to Zero: a search over the rows the moves can reach
    static void p3542() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(1, 6), 0, 3); Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(a.clone()); d.put(Arrays.toString(a), 0); int e = -1;
            while (!q.isEmpty()) { int[] x = q.poll(); int dd = d.get(Arrays.toString(x)); boolean z = true; for (int v : x) if (v != 0) z = false; if (z) { e = dd; break; } for (int l = 0; l < x.length; l++) for (int r = l; r < x.length; r++) { int mn = Integer.MAX_VALUE; for (int i = l; i <= r; i++) mn = Math.min(mn, x[i]); if (mn == 0) continue; int[] y = x.clone(); for (int i = l; i <= r; i++) if (y[i] == mn) y[i] = 0; if (d.putIfAbsent(Arrays.toString(y), dd + 1) == null) q.add(y); } }
            same(e, Layer3Problems.lc3542MinimumOperationsToConvertAllElementsToZero(copy(a)), a);
        }
    }

    // 3545 Minimum Deletions for At Most K Distinct Characters: every set of letters to keep
    static void p3545() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 20), "abcdef"); int k = ri(1, 6); int e = Integer.MAX_VALUE;
            for (int m = 0; m < 64; m++) { if (Integer.bitCount(m) > k) continue; int del = 0; for (char c : s.toCharArray()) if ((m >> (c - 'a') & 1) == 0) del++; e = Math.min(e, del); }
            same(e, Layer3Problems.lc3545MinimumDeletionsForAtMostKDistinctCharacters(s, k), s, k);
        }
    }

    // ---- chunk 21: 25 problems, Layer3Problems.java from line 6606 (problem 3546) to problem 451
    // 3546 Equal Sum Grid Partition I: add up both sides of every cut by hand
    static void p3546() { for (int t = 0; t < 400; t++) { int R = ri(1, 5), C = ri(1, 5); int[][] g = grid(R, C, 1, 4); long all = 0; for (int[] r : g) for (int v : r) all += v; boolean e = false; for (int cut = 1; cut < R; cut++) { long s = 0; for (int r = 0; r < cut; r++) for (int v : g[r]) s += v; if (2 * s == all) e = true; } for (int cut = 1; cut < C; cut++) { long s = 0; for (int[] r : g) for (int c = 0; c < cut; c++) s += r[c]; if (2 * s == all) e = true; } same(e, Layer3Problems.lc3546EqualSumGridPartitionI(copy(g)), g); } }

    // 3556 Sum of Largest Prime Substrings: every stretch read as a number, tested by the library's prime test
    static void p3556() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 10), t % 3 == 0 ? "0123456789" : "12357"); TreeSet<Long> pr = new TreeSet<>(); for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) { long v = Long.parseLong(s.substring(i, j)); if (v >= 2 && java.math.BigInteger.valueOf(v).isProbablePrime(40)) pr.add(v); } long e = 0; int c = 0; for (long v : pr.descendingSet()) { if (c++ == 3) break; e += v; } same(e, Layer3Problems.lc3556SumOfLargestPrimeSubstrings(s), s); } }

    // 3563 Lexicographically Smallest String After Adjacent Removals: every string the removals can reach
    static void p3563() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 10), "abcyz"); Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(s); seen.add(s); String e = s;
            while (!q.isEmpty()) { String x = q.poll(); if (x.compareTo(e) < 0) e = x; for (int i = 0; i + 1 < x.length(); i++) { int d = Math.abs(x.charAt(i) - x.charAt(i + 1)); if (d == 1 || d == 25) { String y = x.substring(0, i) + x.substring(i + 2); if (seen.add(y)) q.add(y); } } }
            same(e, Layer3Problems.lc3563LexicographicallySmallestStringAfterAdjacentRemovals(s), s);
        }
    }

    // 3593 Minimum Increments to Equalize Leaf Paths: every set of nodes allowed to rise, checked for whether the paths can be made equal
    static long[] fit3593(int u, int p, List<List<Integer>> adj, int[] cost, int set) {           // {flexible?1:0, value} or null when impossible
        long fixed = -1, base = 0; boolean any = false;
        for (int v : adj.get(u)) if (v != p) { any = true; long[] r = fit3593(v, u, adj, cost, set); if (r == null) return null; if (r[0] == 1) base = Math.max(base, r[1]); else { if (fixed >= 0 && fixed != r[1]) return null; fixed = r[1]; } }
        boolean flex = (set >> u & 1) == 1;
        if (!any) return new long[]{flex ? 1 : 0, cost[u]};
        if (fixed >= 0) { if (base > fixed) return null; return new long[]{flex ? 1 : 0, fixed + cost[u]}; }
        return new long[]{1, base + cost[u]};
    }
    static void p3593() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8); int[][] ed = treeEdges(n); int[] cost = ia(n, 1, 4); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] e2 : ed) { adj.get(e2[0]).add(e2[1]); adj.get(e2[1]).add(e2[0]); }
            int e = n; for (int m = 0; m < (1 << n); m++) if (Integer.bitCount(m) < e && fit3593(0, -1, adj, cost, m) != null) e = Integer.bitCount(m);
            same(e, Layer3Problems.lc3593MinimumIncrementsToEqualizeLeafPaths(n, copy(ed), copy(cost)), n, ed, cost);
        }
    }

    // 3606 Coupon Code Validator: filter by hand and sort with the library
    static void p3606() {
        String[] lines = {"electronics", "grocery", "pharmacy", "restaurant", "invalid", ""}; String[] codes = {"SAVE20", "", "PHARMA5", "SAVE@20", "GROCERY15", "a_b", "x y", "Z9", "save20"};
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); String[] c = new String[n], b = new String[n]; boolean[] a = new boolean[n]; for (int i = 0; i < n; i++) { c[i] = codes[ri(0, codes.length - 1)]; b[i] = lines[ri(0, lines.length - 1)]; a[i] = rb(); }
            List<String[]> keep = new ArrayList<>(); List<String> order = Arrays.asList("electronics", "grocery", "pharmacy", "restaurant");
            for (int i = 0; i < n; i++) if (a[i] && order.contains(b[i]) && !c[i].isEmpty() && c[i].chars().allMatch(ch -> Character.isLetterOrDigit(ch) && ch < 128 || ch == '_')) keep.add(new String[]{b[i], c[i]});
            keep.sort((x, y) -> order.indexOf(x[0]) != order.indexOf(y[0]) ? order.indexOf(x[0]) - order.indexOf(y[0]) : x[1].compareTo(y[1]));
            List<String> e = new ArrayList<>(); for (String[] k : keep) e.add(k[1]);
            same(e, Layer3Problems.lc3606CouponCodeValidator(c.clone(), b.clone(), a.clone()), c, b, a);
        }
    }

    // 3618 Split Array by Prime Indices: test each place for being prime by trial division
    static void p3618() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 30), -100, 100); long s = 0; for (int i = 0; i < a.length; i++) { boolean p = i >= 2; for (int d = 2; d * d <= i; d++) if (i % d == 0) p = false; s += p ? a[i] : -a[i]; } same(Math.abs(s), Layer3Problems.lc3618SplitArrayByPrimeIndices(copy(a)), a); } }

    // 3623 Count Number of Trapezoids I: every pair of level pairs
    static void p3623() {
        for (int t = 0; t < 300; t++) {
            Set<String> seen = new HashSet<>(); List<int[]> pts = new ArrayList<>(); int n = ri(4, 14); while (pts.size() < n) { int x = ri(-5, 5), y = ri(-3, 3); if (seen.add(x + "," + y)) pts.add(new int[]{x, y}); }
            int[][] p = pts.toArray(new int[0][]); List<int[]> pairs = new ArrayList<>(); for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (p[i][1] == p[j][1]) pairs.add(new int[]{i, j});
            long e = 0; for (int i = 0; i < pairs.size(); i++) for (int j = i + 1; j < pairs.size(); j++) if (p[pairs.get(i)[0]][1] != p[pairs.get(j)[0]][1]) e++;
            same(e, Layer3Problems.lc3623CountNumberOfTrapezoidsI(copy(p)), p);
        }
    }

    // 3643 Flip Square Submatrix Vertically: copy the square row r into row k-1-r
    static void p3643() { for (int t = 0; t < 300; t++) { int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 0, 9); int k = ri(1, Math.min(R, C)), x = ri(0, R - k), y = ri(0, C - k); int[][] e = copy(g); for (int r = 0; r < k; r++) for (int c = 0; c < k; c++) e[x + r][y + c] = g[x + k - 1 - r][y + c]; same(e, Layer3Problems.lc3643FlipSquareSubmatrixVertically(copy(g), x, y, k), g, x, y, k); } }

    // 3653 XOR After Range Multiplication Queries I: walk each query with BigInteger and XOR at the end
    static void p3653() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 1, 1000000000); int[][] q = new int[ri(1, 6)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, a.length - 1); q[i] = new int[]{l, ri(l, a.length - 1), ri(1, 3), ri(1, 100000)}; }
            java.math.BigInteger M = java.math.BigInteger.valueOf(1000000007L); java.math.BigInteger[] b = new java.math.BigInteger[a.length]; for (int i = 0; i < a.length; i++) b[i] = java.math.BigInteger.valueOf(a[i]);
            for (int[] x : q) for (int i = x[0]; i <= x[1]; i += x[2]) b[i] = b[i].multiply(java.math.BigInteger.valueOf(x[3])).mod(M);
            long e = 0; for (java.math.BigInteger v : b) e ^= v.longValue();
            same(e, Layer3Problems.lc3653XorAfterRangeMultiplicationQueriesI(copy(a), copy(q)), a, q);
        }
    }

    // 3681 Maximum XOR of Subsequences: every pair of subsequences
    static void p3681() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 7), 0, t % 2 == 0 ? 15 : 1000000000); int n = a.length; int[] x = new int[1 << n]; for (int m = 1; m < (1 << n); m++) x[m] = x[m & (m - 1)] ^ a[Integer.numberOfTrailingZeros(m)]; int e = 0; for (int m = 0; m < (1 << n); m++) for (int m2 = 0; m2 < (1 << n); m2++) e = Math.max(e, x[m] ^ x[m2]); same(e, Layer3Problems.lc3681MaximumXorOfSubsequences(copy(a)), a); } }

    // 3684 Maximize Sum of At Most K Distinct Elements: the distinct values from a sorted set, largest first
    static void p3684() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 1, 10); int k = ri(1, 12); List<Integer> e = new ArrayList<>(); for (int v : new TreeSet<>(list(a)).descendingSet()) if (e.size() < k) e.add(v); same(arr(e), Layer3Problems.lc3684MaximizeSumOfAtMostKDistinctElements(copy(a), k), a, k); } }

    // 3738 Longest Non-Decreasing Subarray After Replacing at Most One Element: try every place and every useful value
    static void p3738() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 0, 5); int e = 0;
            for (int i = -1; i < a.length; i++) for (int v = 0; v <= 5; v++) { int[] b = copy(a); if (i >= 0) b[i] = v; int run = 0; for (int j = 0; j < b.length; j++) { run = j > 0 && b[j - 1] <= b[j] ? run + 1 : 1; e = Math.max(e, run); } }
            same(e, Layer3Problems.lc3738LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement(copy(a)), a);
        }
    }

    // 149 Max Points on a Line: every pair of points, count the points on their line by cross products
    static void p149() {
        for (int t = 0; t < 300; t++) {
            Set<String> seen = new HashSet<>(); List<int[]> pts = new ArrayList<>(); int n = ri(1, 12), w = t % 3 == 0 ? 10000 : 4; while (pts.size() < n) { int x = ri(-w, w), y = ri(-w, w); if (seen.add(x + "," + y)) pts.add(new int[]{x, y}); }
            int[][] p = pts.toArray(new int[0][]); int e = Math.min(n, 2);
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { int c = 0; for (int[] q : p) if ((long) (p[j][0] - p[i][0]) * (q[1] - p[i][1]) == (long) (p[j][1] - p[i][1]) * (q[0] - p[i][0])) c++; e = Math.max(e, c); }
            same(e, Layer3Problems.lc149MaxPointsOnALine(copy(p)), p);
        }
    }

    // 166 Fraction to Recurring Decimal: long division with BigInteger, remembering each remainder's place
    static void p166() {
        same("0.5", Layer3Problems.lc166FractionToRecurringDecimal(1, 2), 1, 2); same("2", Layer3Problems.lc166FractionToRecurringDecimal(2, 1), 2, 1); same("0.(012)", Layer3Problems.lc166FractionToRecurringDecimal(4, 333), 4, 333);
        for (int t = 0; t < 400; t++) {
            long num = t % 4 == 0 ? (rb() ? Integer.MIN_VALUE : Integer.MAX_VALUE) : ri(-1000, 1000), den = t % 5 == 0 ? (rb() ? Integer.MIN_VALUE : -1) : ri(1, 400) * (rb() ? 1 : -1);
            java.math.BigInteger n = java.math.BigInteger.valueOf(num).abs(), d = java.math.BigInteger.valueOf(den).abs(); StringBuilder sb = new StringBuilder(); if (num != 0 && (num < 0) != (den < 0)) sb.append('-');
            sb.append(n.divide(d)); java.math.BigInteger r = n.mod(d);
            if (r.signum() != 0) { sb.append('.'); Map<java.math.BigInteger, Integer> at = new HashMap<>(); while (r.signum() != 0 && !at.containsKey(r)) { at.put(r, sb.length()); r = r.multiply(java.math.BigInteger.TEN); sb.append(r.divide(d)); r = r.mod(d); } if (r.signum() != 0) sb.insert((int) at.get(r), '(').append(')'); }
            same(sb.toString(), Layer3Problems.lc166FractionToRecurringDecimal(num, den), num, den);
        }
    }

    // 220 Contains Duplicate III: every pair within reach
    static void p220() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), -20, 20); if (t % 4 == 0) for (int i = 0; i < a.length; i++) a[i] = rb() ? rnd.nextInt() : (rb() ? Integer.MIN_VALUE + ri(0, 3) : Integer.MAX_VALUE - ri(0, 3)); int k = ri(0, 6), v = t % 4 == 0 ? (rb() ? Integer.MAX_VALUE : ri(0, 5)) : ri(0, 6); boolean e = false; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length && j - i <= k; j++) if (Math.abs((long) a[i] - a[j]) <= v) e = true; same(e, Layer3Problems.lc220ContainsDuplicateIII(copy(a), k, v), a, k, v); } }

    // 234 Palindrome Linked List: compare the values with their reverse
    static void p234() { same(true, Layer3Problems.lc234PalindromeLinkedList(null), "empty"); for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 10), 0, 2); if (rb()) for (int i = 0; i < a.length / 2; i++) a[a.length - 1 - i] = a[i]; boolean e = true; for (int i = 0; i < a.length; i++) if (a[i] != a[a.length - 1 - i]) e = false; same(e, Layer3Problems.lc234PalindromeLinkedList(node(a)), a); } }

    // 257 Binary Tree Paths: a plain recursive walk with a growing string
    static void paths257(Layer2.TreeNode n, String p, List<String> out) { if (n == null) return; String q = p.isEmpty() ? "" + n.val : p + "->" + n.val; if (n.left == null && n.right == null) out.add(q); paths257(n.left, q, out); paths257(n.right, q, out); }
    static void p257() { for (int t = 0; t < 300; t++) { Layer2.TreeNode r = rtree(ri(1, 12), -9, 9); List<String> e = new ArrayList<>(); paths257(r, "", e); same(sorted(e), sorted(Layer3Problems.lc257BinaryTreePaths(copyTree(r))), levels(r)); } }

    // 282 Expression Add Operators: every choice of nothing/+/-/* between digits, evaluated with precedence
    static long eval282(List<Long> nums, List<Character> ops) { long sum = 0, term = nums.get(0); int sign = 1; for (int i = 0; i < ops.size(); i++) { char o = ops.get(i); long v = nums.get(i + 1); if (o == '*') term *= v; else { sum += sign * term; sign = o == '+' ? 1 : -1; term = v; } } return sum + sign * term; }
    static void p282() {
        for (int t = 0; t < 150; t++) {
            String s = rs(ri(1, 7), "0123456789"); long target = rb() ? ri(-50, 100) : 0; List<String> e = new ArrayList<>(); int g = s.length() - 1; int total = 1; for (int i = 0; i < g; i++) total *= 4;
            if (t == 0) { s = "105"; target = 5; }
            if (t == 1) { s = "232"; target = 8; }
            if (t < 2) { g = s.length() - 1; total = 1; for (int i = 0; i < g; i++) total *= 4; }
            for (int m = 0; m < total; m++) {
                StringBuilder ex = new StringBuilder(); List<Long> nums = new ArrayList<>(); List<Character> ops = new ArrayList<>(); String cur = "" + s.charAt(0); boolean ok = true; int mm = m;
                for (int i = 0; i < g; i++) { int o = mm % 4; mm /= 4; if (o == 0) cur += s.charAt(i + 1); else { if (cur.length() > 1 && cur.charAt(0) == '0') ok = false; nums.add(Long.parseLong(cur)); ops.add("+-*".charAt(o - 1)); ex.append(cur).append("+-*".charAt(o - 1)); cur = "" + s.charAt(i + 1); } }
                if (cur.length() > 1 && cur.charAt(0) == '0') ok = false; nums.add(Long.parseLong(cur)); ex.append(cur);
                if (ok && eval282(nums, ops) == target) e.add(ex.toString());
            }
            same(sorted(e), sorted(Layer3Problems.lc282ExpressionAddOperators(s, target)), s, target);
        }
    }

    // 299 Bulls and Cows: count places that match, then the shared digits
    static void p299() { for (int t = 0; t < 400; t++) { int n = ri(1, 10); String a = rs(n, "0123456789".substring(0, ri(1, 10))), b = rs(n, "0123456789".substring(0, ri(1, 10))); int bulls = 0; int[] ca = new int[10], cb = new int[10]; for (int i = 0; i < n; i++) if (a.charAt(i) == b.charAt(i)) bulls++; else { ca[a.charAt(i) - '0']++; cb[b.charAt(i) - '0']++; } int cows = 0; for (int d = 0; d < 10; d++) cows += Math.min(ca[d], cb[d]); same(bulls + "A" + cows + "B", Layer3Problems.lc299BullsAndCows(a, b), a, b); } }

    // 343 Integer Break: every way to write n as a sum, by recursion with a memo
    static long[] memo343 = new long[60];
    static long brk343(int n) { if (memo343[n] > 0) return memo343[n]; long b = n; for (int j = 1; j < n; j++) b = Math.max(b, j * brk343(n - j)); return memo343[n] = b; }
    static void p343() { for (int n = 2; n <= 58; n++) { long e = 0; for (int j = 1; j < n; j++) e = Math.max(e, j * brk343(n - j)); same(e, Layer3Problems.lc343IntegerBreak(n), n); } }

    // 391 Perfect Rectangle: paint unit cells and check every cell of the bounding box is covered exactly once
    static void p391() {
        for (int t = 0; t < 400; t++) {
            int[][] r; if (t % 2 == 0) { int W = ri(1, 5), H = ri(1, 5); List<int[]> parts = new ArrayList<>(); int x0 = ri(-3, 3), y0 = ri(-3, 3); int cx = x0; while (cx < x0 + W) { int w = ri(1, x0 + W - cx); int cy = y0; while (cy < y0 + H) { int h = ri(1, y0 + H - cy); parts.add(new int[]{cx, cy, cx + w, cy + h}); cy += h; } cx += w; } if (rb()) { int[] p0 = parts.get(ri(0, parts.size() - 1)); if (rb()) parts.add(p0.clone()); else parts.remove(p0); } r = parts.isEmpty() ? new int[][]{{0, 0, 1, 1}} : parts.toArray(new int[0][]); }
            else { r = new int[ri(1, 5)][]; for (int i = 0; i < r.length; i++) { int x = ri(0, 4), y = ri(0, 4); r[i] = new int[]{x, y, x + ri(1, 2), y + ri(1, 2)}; } }
            int x1 = 99, y1 = 99, x2 = -99, y2 = -99; for (int[] q : r) { x1 = Math.min(x1, q[0]); y1 = Math.min(y1, q[1]); x2 = Math.max(x2, q[2]); y2 = Math.max(y2, q[3]); }
            int[][] cnt = new int[x2 - x1][y2 - y1]; for (int[] q : r) for (int x = q[0]; x < q[2]; x++) for (int y = q[1]; y < q[3]; y++) cnt[x - x1][y - y1]++;
            boolean e = true; for (int[] row : cnt) for (int c : row) if (c != 1) e = false;
            same(e, Layer3Problems.lc391PerfectRectangle(copy(r)), r);
        }
    }

    // 395 Longest Substring with At Least K Repeating Characters: every stretch counted
    static void p395() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 14), "abc"); int k = ri(1, 4); long e = 0; for (int i = 0; i < s.length(); i++) { int[] f = new int[26]; for (int j = i; j < s.length(); j++) { f[s.charAt(j) - 'a']++; boolean ok = true; for (int c : f) if (c > 0 && c < k) ok = false; if (ok) e = Math.max(e, j - i + 1); } } same(e, Layer3Problems.lc395LongestSubstringWithAtLeastKRepeatingCharacters(s, k), s, k); } }

    // 432 All O`one Data Structure: a plain map; any key with the top or bottom count is accepted
    static void p432() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc432AllOne a = new Layer3Problems.lc432AllOne(); Map<String, Integer> ref = new HashMap<>();
            for (int s = 0; s < 40; s++) {
                String key = "k" + ri(0, 4); int op = ri(0, 3);
                if (op <= 1) { a.inc(key); ref.merge(key, 1, Integer::sum); }
                else if (ref.containsKey(key)) { a.dec(key); if (ref.get(key) == 1) ref.remove(key); else ref.put(key, ref.get(key) - 1); }
                String mx = a.maxKey(), mn = a.minKey();
                if (ref.isEmpty()) { same("", mx, "max of empty"); same("", mn, "min of empty"); }
                else { int hi = Collections.max(ref.values()), lo = Collections.min(ref.values()); check(ref.getOrDefault(mx, -1) == hi, "maxKey", mx, ref); check(ref.getOrDefault(mn, -1) == lo, "minKey", mn, ref); }
            }
        }
    }

    // 447 Number of Boomerangs: every ordered triple
    static void p447() { for (int t = 0; t < 300; t++) { Set<String> seen = new HashSet<>(); List<int[]> pts = new ArrayList<>(); int n = ri(1, 12); while (pts.size() < n) { int x = ri(-4, 4), y = ri(-4, 4); if (seen.add(x + "," + y)) pts.add(new int[]{x, y}); } int[][] p = pts.toArray(new int[0][]); long e = 0; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) for (int k = 0; k < n; k++) if (i != j && i != k && j != k) { long dj = (long) (p[i][0] - p[j][0]) * (p[i][0] - p[j][0]) + (long) (p[i][1] - p[j][1]) * (p[i][1] - p[j][1]), dk = (long) (p[i][0] - p[k][0]) * (p[i][0] - p[k][0]) + (long) (p[i][1] - p[k][1]) * (p[i][1] - p[k][1]); if (dj == dk) e++; } same(e, Layer3Problems.lc447NumberOfBoomerangs(copy(p)), p); } }

    // 451 Sort Characters By Frequency: any answer with the same letters, each letter in one block, blocks by falling count
    static void p451() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), "aAbB1 z"); String got = Layer3Problems.lc451SortCharactersByFrequency(s);
            char[] x = s.toCharArray(), y = got.toCharArray(); Arrays.sort(x); Arrays.sort(y); check(Arrays.equals(x, y), "same letters", s, got);
            Map<Character, Integer> f = new HashMap<>(); for (char c : s.toCharArray()) f.merge(c, 1, Integer::sum);
            boolean ok = true; for (int i = 1; i < got.length(); i++) if (got.charAt(i) != got.charAt(i - 1)) { if (got.substring(0, i).indexOf(got.charAt(i)) >= 0 || f.get(got.charAt(i)) > f.get(got.charAt(i - 1))) ok = false; }
            check(ok, "letters grouped and counts falling", s, got);
        }
    }

    // ---- chunk 22: 25 problems, Layer3Problems.java from line 7121 (problem 466) to problem 781
    // 466 Count The Repetitions: write out s1 n1 times and match s2 greedily
    static void p466() {
        for (int t = 0; t < 300; t++) {
            String s1 = rs(ri(1, 6), "abc"), s2 = rs(ri(1, 4), "abc"); int n1 = ri(1, t % 3 == 0 ? 300 : 20), n2 = ri(1, 4); String big = s1.repeat(n1); int at = 0; long done = 0;
            for (char c : big.toCharArray()) if (c == s2.charAt(at)) { at++; if (at == s2.length()) { at = 0; done++; } }
            same(done / n2, Layer3Problems.lc466CountTheRepetitions(s1, n1, s2, n2), s1, n1, s2, n2);
        }
    }

    // 475 Heaters: for each house the nearest heater by a plain scan
    static void p475() { for (int t = 0; t < 400; t++) { int[] h = ia(ri(1, 10), 1, t % 3 == 0 ? 1000000000 : 30), he = ia(ri(1, 6), 1, t % 3 == 0 ? 1000000000 : 30); long e = 0; for (int x : h) { long near = Long.MAX_VALUE; for (int y : he) near = Math.min(near, Math.abs((long) x - y)); e = Math.max(e, near); } same(e, Layer3Problems.lc475Heaters(copy(h), copy(he)), h, he); } }

    // 497 Random Point in Non-overlapping Rectangles: every pick is inside a rectangle, and each whole point turns up about equally often
    static void p497() {
        for (int t = 0; t < 30; t++) {
            List<int[]> rs = new ArrayList<>(); boolean[][] used = new boolean[12][12]; int tries = 0;
            while (rs.size() < ri(1, 4) && tries++ < 50) { int x = ri(0, 9), y = ri(0, 9), x2 = x + ri(0, 2), y2 = y + ri(0, 2); boolean ok = true; for (int a = x; a <= x2; a++) for (int b = y; b <= y2; b++) if (used[a][b]) ok = false; if (!ok) continue; for (int a = x; a <= x2; a++) for (int b = y; b <= y2; b++) used[a][b] = true; rs.add(new int[]{x - 3, y - 3, x2 - 3, y2 - 3}); }
            if (rs.isEmpty()) rs.add(new int[]{0, 0, 1, 1});
            int[][] r = rs.toArray(new int[0][]); Map<String, Integer> cnt = new HashMap<>(); int pts = 0; for (int[] q : r) pts += (q[2] - q[0] + 1) * (q[3] - q[1] + 1);
            Random g = new Random(t); int draws = pts * 400;
            for (int d = 0; d < draws; d++) { int[] p = Layer3Problems.lc497RandomPointInNonOverlappingRectangles(r, g); boolean in = false; for (int[] q : r) if (p[0] >= q[0] && p[0] <= q[2] && p[1] >= q[1] && p[1] <= q[3]) in = true; if (!in) { check(false, "point outside", p, r); break; } cnt.merge(p[0] + "," + p[1], 1, Integer::sum); }
            check(cnt.size() == pts, "every point reached", cnt.size(), pts, r);
            for (int c : cnt.values()) check(Math.abs(c - 400) < 5 * Math.sqrt(400), "about equal", c, r);
        }
    }

    // 501 Find Mode in Binary Search Tree: build a search tree that keeps repeats, count its values
    static Layer2.TreeNode put501(Layer2.TreeNode n, int v) { if (n == null) return new Layer2.TreeNode(v); if (v <= n.val) n.left = put501(n.left, v); else n.right = put501(n.right, v); return n; }
    static void p501() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 14), -3, 3); Layer2.TreeNode root = null; for (int v : a) root = put501(root, v); Map<Integer, Integer> f = new TreeMap<>(); for (int v : a) f.merge(v, 1, Integer::sum); int top = Collections.max(f.values()); List<Integer> e = new ArrayList<>(); for (int v : f.keySet()) if (f.get(v) == top) e.add(v);
            same(e, sorted(Layer3Problems.lc501FindModeInBinarySearchTree(root)), a);
        }
    }

    // 508 Most Frequent Subtree Sum: count every subtree's sum by recursion
    static int sum508(Layer2.TreeNode n, Map<Integer, Integer> f) { if (n == null) return 0; int s = n.val + sum508(n.left, f) + sum508(n.right, f); f.merge(s, 1, Integer::sum); return s; }
    static void p508() { for (int t = 0; t < 300; t++) { Layer2.TreeNode r = rtree(ri(1, 12), -3, 3); Map<Integer, Integer> f = new TreeMap<>(); sum508(r, f); int top = Collections.max(f.values()); List<Integer> e = new ArrayList<>(); for (int s : f.keySet()) if (f.get(s) == top) e.add(s); same(e, sorted(Layer3Problems.lc508MostFrequentSubtreeSum(copyTree(r))), levels(r)); } }

    // 514 Freedom Trail: a search over (ring place, letters spelled), one step per turn or press
    static void p514() {
        for (int t = 0; t < 300; t++) {
            String ring = rs(ri(1, 8), "abcd"); String key = ""; int kl = ri(1, 5); for (int i = 0; i < kl; i++) key += ring.charAt(ri(0, ring.length() - 1));
            int n = ring.length(); int[][] d = new int[n][kl + 1]; for (int[] row : d) Arrays.fill(row, -1); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0}); d[0][0] = 0; long e = -1;
            while (!q.isEmpty()) { int[] s = q.poll(); int p = s[0], k = s[1], dd = d[p][k]; if (k == kl) { e = dd; break; } int[][] nx = {{(p + 1) % n, k}, {(p + n - 1) % n, k}, {p, ring.charAt(p) == key.charAt(k) ? k + 1 : -1}}; for (int[] x : nx) if (x[1] >= 0 && d[x[0]][x[1]] < 0) { d[x[0]][x[1]] = dd + 1; q.add(x); } }
            same(e, Layer3Problems.lc514FreedomTrail(ring, key), ring, key);
        }
    }

    // 517 Super Washing Machines: a search over states where any machines each pass one dress to a neighbour at once
    static void p517() {
        for (int t = 0; t < 200; t++) {
            int[] m = ia(ri(1, 4), 0, 4); int n = m.length; long tot = 0; for (int v : m) tot += v; long e = -1;
            if (tot % n == 0) { Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(m.clone()); d.put(Arrays.toString(m), 0);
                while (!q.isEmpty()) { int[] x = q.poll(); int dd = d.get(Arrays.toString(x)); boolean even = true; for (int v : x) if (v != tot / n) even = false; if (even) { e = dd; break; } int pw = 1; for (int i = 0; i < n; i++) pw *= 3;
                    for (int c = 1; c < pw; c++) { int[] y = x.clone(); boolean ok = true; int cc = c; for (int i = 0; i < n; i++) { int o = cc % 3; cc /= 3; if (o == 0) continue; int to = o == 1 ? i - 1 : i + 1; if (to < 0 || to >= n || x[i] == 0) { ok = false; break; } y[i]--; y[to]++; } if (ok && d.putIfAbsent(Arrays.toString(y), dd + 1) == null) q.add(y); } } }
            same(e, Layer3Problems.lc517SuperWashingMachines(copy(m)), m);
        }
    }

    // 528 Random Pick with Weight: every pick is a valid place and each place turns up close to its share
    static void p528() {
        for (int t = 0; t < 40; t++) {
            int[] w = ia(ri(1, 6), 1, 10); long tot = 0; for (int x : w) tot += x; int draws = 20000; int[] c = new int[w.length]; Random g = new Random(t);
            for (int d = 0; d < draws; d++) { int i = Layer3Problems.lc528RandomPickWithWeight(w, g); if (i < 0 || i >= w.length) { check(false, "place out of range", i, w); break; } c[i]++; }
            for (int i = 0; i < w.length; i++) { double exp = draws * (double) w[i] / tot, sd = Math.sqrt(exp); check(Math.abs(c[i] - exp) < 5 * sd + 1, "share", i, c[i], exp, w); }
        }
    }

    // 530 Minimum Absolute Difference in BST: every pair of values
    static void p530() { for (int t = 0; t < 300; t++) { int[] sv = sorted(distinct(ri(2, 12), -50, 50)); Layer2.TreeNode r = rbst(sv, 0, sv.length - 1); List<Integer> v = new ArrayList<>(); preorder(r, x -> v.add(x.val)); long e = Long.MAX_VALUE; for (int i = 0; i < v.size(); i++) for (int j = i + 1; j < v.size(); j++) e = Math.min(e, Math.abs((long) v.get(i) - v.get(j))); same(e, Layer3Problems.lc530MinimumAbsoluteDifferenceInBst(copyTree(r)), levels(r)); } }

    // 532 K-diff Pairs in an Array: every pair, kept as a set of value pairs
    static void p532() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), -5, 5); int k = ri(0, 4); Set<String> s = new HashSet<>(); for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) if (i != j && a[j] - a[i] == k) s.add(a[i] + "," + a[j]); same(s.size(), Layer3Problems.lc532KDiffPairsInAnArray(copy(a), k), a, k); } }

    // 551 Student Attendance Record I: count absences and look for LLL
    static void p551() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 10), "PAL"); int a = 0; for (char c : s.toCharArray()) if (c == 'A') a++; same(a < 2 && !s.contains("LLL"), Layer3Problems.lc551StudentAttendanceRecordI(s), s); } }

    // 558 Logical OR of Two Quad-Trees: OR the grids cell by cell and build the expected tree from that
    static void p558() {
        for (int t = 0; t < 300; t++) {
            int sz = 1 << ri(0, 3); int[][] a = grid(sz, sz, 0, 1), b = grid(sz, sz, 0, 1); if (rb()) for (int[] r : a) Arrays.fill(r, ri(0, 1)); int[][] o = new int[sz][sz]; for (int i = 0; i < sz; i++) for (int j = 0; j < sz; j++) o[i][j] = a[i][j] | b[i][j];
            same(quad427(o, 0, 0, sz), show427(Layer3Problems.lc558LogicalOrOfTwoBinaryGridsRepresentedAsQuadTrees(Layer3.quadtree(a, 0, 0, sz), Layer3.quadtree(b, 0, 0, sz))), a, b);
        }
    }

    // 594 Longest Harmonious Subsequence: every subset
    static void p594() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 11), -3, 3); long e = 0; for (int m = 1; m < (1 << a.length); m++) { int lo = 99, hi = -99; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { lo = Math.min(lo, a[i]); hi = Math.max(hi, a[i]); } if (hi - lo == 1) e = Math.max(e, Integer.bitCount(m)); } same(e, Layer3Problems.lc594LongestHarmoniousSubsequence(copy(a)), a); } }

    // 629 K Inverse Pairs Array: count inversions of every permutation
    static void p629() {
        for (int n = 1; n <= 7; n++) { long[] c = new long[30]; for (int[] p : perms(n)) { int inv = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (p[i] > p[j]) inv++; c[inv]++; } for (int k = 0; k <= 25; k++) same(c[k], Layer3Problems.lc629KInversePairsArray(n, k), n, k); }
        same(663677020L, Layer3Problems.lc629KInversePairsArray(1000, 1000), "n 1000 k 1000, known answer");
    }
    static List<int[]> perms(int n) { List<int[]> out = new ArrayList<>(); int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i; permsRec(p, 0, out); return out; }
    static void permsRec(int[] p, int i, List<int[]> out) { if (i == p.length) { out.add(p.clone()); return; } for (int j = i; j < p.length; j++) { int x = p[i]; p[i] = p[j]; p[j] = x; permsRec(p, i + 1, out); x = p[i]; p[i] = p[j]; p[j] = x; } }

    // 638 Shopping Offers: plain recursion over every bundle, no memo
    static long shop638(int[] price, int[][] sp, int[] need) { long b = 0; for (int i = 0; i < need.length; i++) b += (long) need[i] * price[i]; for (int[] o : sp) { int[] r = need.clone(); boolean ok = true; for (int i = 0; i < need.length; i++) { r[i] -= o[i]; if (r[i] < 0) ok = false; } boolean empty = true; for (int i = 0; i < need.length; i++) if (o[i] > 0) empty = false; if (ok && !empty) b = Math.min(b, o[need.length] + shop638(price, sp, r)); } return b; }
    static void p638() { for (int t = 0; t < 300; t++) { int m = ri(1, 3); int[] price = ia(m, 1, 10), need = ia(m, 0, 4); int[][] sp = new int[ri(0, 4)][]; for (int i = 0; i < sp.length; i++) { sp[i] = new int[m + 1]; for (int j = 0; j < m; j++) sp[i][j] = ri(0, 3); sp[i][m] = ri(1, 25); } if (t % 10 == 0 && sp.length > 0) { Arrays.fill(sp[0], 0, m, 0); } same(shop638(price, sp, need), Layer3Problems.lc638ShoppingOffers(copy(price), copy(sp), copy(need)), price, sp, need); } }   // every tenth case holds a bundle of no items, which the limits allow

    // 659 Split Array into Consecutive Subsequences: try every way to hand each value to an open run or a new one
    static boolean split659(int[] a, int i, List<int[]> runs) {           // run = {last, length}
        if (i == a.length) { for (int[] r : runs) if (r[1] < 3) return false; return true; }
        for (int g = 0; g < runs.size(); g++) { int[] r = runs.get(g); if (r[0] == a[i] - 1) { r[0]++; r[1]++; boolean ok = split659(a, i + 1, runs); r[0]--; r[1]--; if (ok) return true; } }
        runs.add(new int[]{a[i], 1}); boolean ok = split659(a, i + 1, runs); runs.remove(runs.size() - 1); return ok;
    }
    static void p659() { for (int t = 0; t < 300; t++) { int[] a = sortedArr(ri(1, 10), 0, 5); same(split659(a, 0, new ArrayList<>()), Layer3Problems.lc659SplitArrayIntoConsecutiveSubsequences(copy(a)), a); } }

    // 689 Maximum Sum of 3 Non-Overlapping Subarrays: every three starts, earliest on a tie
    static void p689() {
        for (int t = 0; t < 300; t++) {
            int k = ri(1, 3); int[] a = ia(ri(3 * k, 12), 1, 5); int n = a.length; long best = -1; int[] e = null;
            for (int i = 0; i + k <= n; i++) for (int j = i + k; j + k <= n; j++) for (int l = j + k; l + k <= n; l++) { long s = 0; for (int x = 0; x < k; x++) s += a[i + x] + a[j + x] + a[l + x]; if (s > best) { best = s; e = new int[]{i, j, l}; } }
            same(e, Layer3Problems.lc689MaximumSumOf3NonOverlappingSubarrays(copy(a), k), a, k);
        }
    }

    // 691 Stickers to Spell Word: a search over the letters still missing
    static void p691() {
        for (int t = 0; t < 200; t++) {
            String[] st = new String[ri(1, 4)]; for (int i = 0; i < st.length; i++) st[i] = rs(ri(1, 4), "abcde"); String target = rs(ri(1, 7), "abcdef");
            Map<String, Integer> d = new HashMap<>(); ArrayDeque<String> q = new ArrayDeque<>(); String s0 = sortStr(target); q.add(s0); d.put(s0, 0); int e = -1;
            while (!q.isEmpty()) { String x = q.poll(); int dd = d.get(x); if (x.isEmpty()) { e = dd; break; } for (String s : st) { StringBuilder left = new StringBuilder(x); for (char c : s.toCharArray()) { int at = left.indexOf("" + c); if (at >= 0) left.deleteCharAt(at); } String y = left.toString(); if (d.putIfAbsent(y, dd + 1) == null) q.add(y); } }
            same(e, Layer3Problems.lc691StickersToSpellWord(st.clone(), target), st, target);
        }
    }
    static String sortStr(String s) { char[] c = s.toCharArray(); Arrays.sort(c); return new String(c); }

    // 692 Top K Frequent Words: count with a map and sort by count, then by word
    static void p692() { for (int t = 0; t < 300; t++) { String[] w = new String[ri(1, 12)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 2), "ab"); Map<String, Integer> f = new HashMap<>(); for (String x : w) f.merge(x, 1, Integer::sum); List<String> keys = new ArrayList<>(f.keySet()); keys.sort((a, b) -> !f.get(a).equals(f.get(b)) ? f.get(b) - f.get(a) : a.compareTo(b)); int k = ri(1, keys.size()); same(new ArrayList<>(keys.subList(0, k)), Layer3Problems.lc692TopKFrequentWords(w.clone(), k), w, k); } }

    // 697 Degree of an Array: every stretch measured against the whole row's degree
    static void p697() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 0, 4); int deg = 0; Map<Integer, Integer> f = new HashMap<>(); for (int v : a) deg = Math.max(deg, f.merge(v, 1, Integer::sum)); long e = Long.MAX_VALUE; for (int i = 0; i < a.length; i++) { Map<Integer, Integer> g = new HashMap<>(); int dg = 0; for (int j = i; j < a.length; j++) { dg = Math.max(dg, g.merge(a[j], 1, Integer::sum)); if (dg == deg) e = Math.min(e, j - i + 1); } } same(e, Layer3Problems.lc697DegreeOfAnArray(copy(a)), a); } }

    // 710 Random Pick with Blacklist: picks avoid the blacklist, stay in range, and spread about evenly
    static void p710() {
        for (int t = 0; t < 40; t++) {
            int n = ri(1, 20); List<Integer> all = new ArrayList<>(); for (int i = 0; i < n; i++) all.add(i); Collections.shuffle(all, rnd); int b = ri(0, n - 1); int[] black = arr(all.subList(0, b)); Set<Integer> bs = new HashSet<>(all.subList(0, b));
            Layer3Problems.lc710Solution s = new Layer3Problems.lc710Solution(n, copy(black), new Random(t)); int[] c = new int[n]; int draws = (n - b) * 500;
            for (int d = 0; d < draws; d++) { int x = s.pick(); if (x < 0 || x >= n || bs.contains(x)) { check(false, "bad pick", x, n, black); break; } c[x]++; }
            for (int i = 0; i < n; i++) if (!bs.contains(i)) check(Math.abs(c[i] - 500) < 5 * Math.sqrt(500), "about even", i, c[i], n, black);
        }
    }

    // 736 Parse Lisp Expression: build random programs together with their values, with scopes tracked as the program is written
    static String[] names736 = {"a", "b", "x1", "add1", "letx"};
    static long gen736(int depth, Deque<Map<String, Long>> env, StringBuilder out) {
        List<String> bound = new ArrayList<>(); for (Map<String, Long> m : env) bound.addAll(m.keySet());
        int kind = depth <= 0 ? ri(0, 1) : ri(0, 4);
        if (kind == 1 && !bound.isEmpty()) { String v = bound.get(ri(0, bound.size() - 1)); out.append(v); for (Map<String, Long> m : env) if (m.containsKey(v)) return m.get(v); }
        if (kind <= 1) { long v = ri(-9, 9); out.append(v); return v; }
        if (kind == 2 || kind == 3) { out.append(kind == 2 ? "(add " : "(mult "); long x = gen736(depth - 1, env, out); out.append(' '); long y = gen736(depth - 1, env, out); out.append(')'); return kind == 2 ? x + y : x * y; }
        out.append("(let"); env.push(new HashMap<>()); int pairs = ri(1, 3);
        for (int i = 0; i < pairs; i++) { String v = names736[ri(0, names736.length - 1)]; out.append(' ').append(v).append(' '); long x = gen736(depth - 1, env, out); env.peek().put(v, x); }
        out.append(' '); long r = gen736(depth - 1, env, out); env.pop(); out.append(')'); return r;
    }
    static void p736() {
        same(14L, Layer3Problems.lc736ParseLispExpression("(let x 2 (mult x (let x 3 y 4 (add x y))))"), "known 14");
        same(2L, Layer3Problems.lc736ParseLispExpression("(let x 3 x 2 x)"), "known 2");
        same(5L, Layer3Problems.lc736ParseLispExpression("(let x 1 y 2 x (add x y) (add x y))"), "known 5");
        for (int t = 0; t < 400; t++) { StringBuilder sb = new StringBuilder(); long v = gen736(ri(1, 4), new ArrayDeque<>(), sb); if (sb.charAt(0) != '(') continue; same(v, Layer3Problems.lc736ParseLispExpression(sb.toString()), sb.toString()); }
    }

    // 741 Cherry Pickup: every pair of down-right paths, cherries on shared cells counted once
    static void paths741(int[][] g, int r, int c, List<Integer> cur, List<List<Integer>> out) { int n = g.length; if (r >= n || c >= n || g[r][c] < 0) return; cur.add(r * n + c); if (r == n - 1 && c == n - 1) out.add(new ArrayList<>(cur)); else { paths741(g, r + 1, c, cur, out); paths741(g, r, c + 1, cur, out); } cur.remove(cur.size() - 1); }
    static void p741() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 4); int[][] g = grid(n, n, -1, 1); g[0][0] = Math.max(g[0][0], 0); g[n - 1][n - 1] = Math.max(g[n - 1][n - 1], 0); List<List<Integer>> ps = new ArrayList<>(); paths741(g, 0, 0, new ArrayList<>(), ps); long e = 0;
            for (List<Integer> p : ps) for (List<Integer> q : ps) { Set<Integer> cells = new HashSet<>(p); cells.addAll(q); long s = 0; for (int x : cells) s += g[x / n][x % n]; e = Math.max(e, s); }
            same(e, Layer3Problems.lc741CherryPickup(copy(g)), g);
        }
    }

    // 764 Largest Plus Sign: try every centre and grow the arms one step at a time
    static void p764() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); List<int[]> ms = new ArrayList<>(); Set<String> seen = new HashSet<>(); int cnt = ri(0, n * n); for (int i = 0; i < cnt; i++) { int r = ri(0, n - 1), c = ri(0, n - 1); if (seen.add(r + "," + c)) ms.add(new int[]{r, c}); } int[][] mines = ms.toArray(new int[0][]);
            int e = 0; for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) for (int k = 1; ; k++) { boolean ok = r - k + 1 >= 0 && r + k - 1 < n && c - k + 1 >= 0 && c + k - 1 < n; for (int d = 0; d < k && ok; d++) for (String s : new String[]{(r + d) + "," + c, (r - d) + "," + c, r + "," + (c + d), r + "," + (c - d)}) if (seen.contains(s)) ok = false; if (!ok) break; e = Math.max(e, k); }
            same(e, Layer3Problems.lc764LargestPlusSign(n, copy(mines)), n, mines);
        }
    }

    // 781 Rabbits in Forest: try every way to put the asked rabbits into colour groups
    static long group781(int[] a, int i, List<int[]> groups) {   // group = {answer, members}
        if (i == a.length) { long s = 0; for (int[] g : groups) s += g[0] + 1; return s; }
        long b = Long.MAX_VALUE;
        for (int x = 0; x < groups.size(); x++) { int[] g = groups.get(x); if (g[0] == a[i] && g[1] < g[0] + 1) { g[1]++; b = Math.min(b, group781(a, i + 1, groups)); g[1]--; } }
        groups.add(new int[]{a[i], 1}); b = Math.min(b, group781(a, i + 1, groups)); groups.remove(groups.size() - 1); return b;
    }
    static void p781() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 8), 0, 3); same(group781(a, 0, new ArrayList<>()), Layer3Problems.lc781RabbitsInForest(copy(a)), a); } }

    // ---- chunk 23: 25 problems, Layer3Problems.java from line 7577 (problem 792) to problem 954
    // 792 Number of Matching Subsequences: a two-finger check for each word
    static boolean sub792(String w, String s) { int i = 0; for (int j = 0; j < s.length() && i < w.length(); j++) if (s.charAt(j) == w.charAt(i)) i++; return i == w.length(); }
    static void p792() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 12), "abc"); String[] w = new String[ri(1, 8)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 4), "abc"); int e = 0; for (String x : w) if (sub792(x, s)) e++; same(e, Layer3Problems.lc792NumberOfMatchingSubsequences(s, w.clone()), s, w); } }

    // 811 Subdomain Visit Count: split every domain at each dot and add up, any order
    static void p811() {
        String[] doms = {"google.mail.com", "yahoo.com", "intel.mail.com", "wiki.org", "a.b.c.d", "com", "mail.com"};
        for (int t = 0; t < 300; t++) {
            String[] cp = new String[ri(1, 5)]; Map<String, Long> f = new TreeMap<>(); for (int i = 0; i < cp.length; i++) { int v = ri(1, 10000); String d = doms[ri(0, doms.length - 1)]; cp[i] = v + " " + d; String[] parts = d.split("\\."); for (int k = 0; k < parts.length; k++) f.merge(String.join(".", Arrays.copyOfRange(parts, k, parts.length)), (long) v, Long::sum); }
            List<String> e = new ArrayList<>(); for (String d : f.keySet()) e.add(f.get(d) + " " + d);
            same(sorted(e), sorted(Layer3Problems.lc811SubdomainVisitCount(cp.clone())), cp);
        }
    }

    // 813 Largest Sum of Averages: every way to cut into at most k groups
    static double avg813(int[] a, int i, int k) { if (i == a.length) return 0; if (k == 0) return -1e18; double b = -1e18; long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; b = Math.max(b, (double) s / (j - i + 1) + avg813(a, j + 1, k - 1)); } return b; }
    static void p813() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 9), 1, 100); int k = ri(1, a.length); same(avg813(a, 0, k), Layer3Problems.lc813LargestSumOfAverages(copy(a), k), a, k); } }

    // 817 Linked List Components: mark the chosen values along the list and count the runs
    static void p817() { for (int t = 0; t < 300; t++) { int n = ri(1, 12); int[] vals = perm(n); List<Integer> pick = new ArrayList<>(); for (int v : vals) if (rb()) pick.add(v); if (pick.isEmpty()) pick.add(vals[0]); Set<Integer> in = new HashSet<>(pick); int e = 0; for (int i = 0; i < n; i++) if (in.contains(vals[i]) && (i == 0 || !in.contains(vals[i - 1]))) e++; same(e, Layer3Problems.lc817LinkedListComponents(node(vals), arr(pick)), vals, pick); } }

    // 819 Most Common Word: split by hand, count, checked only when one word clearly leads
    static void p819() {
        String[] ws = {"Bob", "hit", "a", "ball", "the", "BALL", "flew", "far"}; String[] punct = {" ", ", ", "! ", "?", "'", ";", "."};
        for (int t = 0; t < 400; t++) {
            StringBuilder p = new StringBuilder(); int n = ri(1, 12); for (int i = 0; i < n; i++) p.append(ws[ri(0, ws.length - 1)]).append(punct[ri(0, punct.length - 1)]);
            List<String> ban = new ArrayList<>(); for (String w : new String[]{"hit", "a", "the"}) if (rb()) ban.add(w);
            Map<String, Integer> f = new HashMap<>(); for (String w : p.toString().toLowerCase().split("[^a-z]+")) if (!w.isEmpty() && !ban.contains(w)) f.merge(w, 1, Integer::sum);
            if (f.isEmpty()) continue; int top = Collections.max(f.values()); List<String> lead = new ArrayList<>(); for (String w : f.keySet()) if (f.get(w) == top) lead.add(w); if (lead.size() != 1) continue;
            same(lead.get(0), Layer3Problems.lc819MostCommonWord(p.toString(), ban.toArray(new String[0])), p, ban);
        }
    }

    // 822 Card Flipping Game: every way to flip the cards
    static void p822() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int[] f = ia(n, 1, 6), b = ia(n, 1, 6); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << n); m++) { Set<Integer> front = new HashSet<>(); List<Integer> back = new ArrayList<>(); for (int i = 0; i < n; i++) { boolean fl = (m >> i & 1) == 1; front.add(fl ? b[i] : f[i]); back.add(fl ? f[i] : b[i]); } for (int x : back) if (!front.contains(x)) e = Math.min(e, x); }
            same(e == Long.MAX_VALUE ? 0L : e, Layer3Problems.lc822CardFlippingGame(copy(f), copy(b)), f, b);
        }
    }

    // 825 Friends Of Appropriate Ages: every ordered pair under the three rules as stated
    static void p825() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, 120); if (t % 2 == 0) for (int i = 0; i < a.length; i++) a[i] = ri(10, 30); long e = 0; for (int x = 0; x < a.length; x++) for (int y = 0; y < a.length; y++) if (x != y && !(a[y] <= 0.5 * a[x] + 7 || a[y] > a[x] || (a[y] > 100 && a[x] < 100))) e++; same(e, Layer3Problems.lc825FriendsOfAppropriateAges(copy(a)), a); } }

    // 832 Flipping an Image: build the answer cell by cell
    static void p832() { for (int t = 0; t < 300; t++) { int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 0, 1), e = new int[R][C]; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) e[r][c] = 1 - g[r][C - 1 - c]; same(e, Layer3Problems.lc832FlippingAnImage(copy(g)), g); } }

    // 835 Image Overlap: every slide, count the ones that meet
    static void p835() { for (int t = 0; t < 300; t++) { int n = ri(1, 6); int[][] a = grid(n, n, 0, 1), b = grid(n, n, 0, 1); int e = 0; for (int dr = -n; dr <= n; dr++) for (int dc = -n; dc <= n; dc++) { int c = 0; for (int r = 0; r < n; r++) for (int cc = 0; cc < n; cc++) { int r2 = r + dr, c2 = cc + dc; if (r2 >= 0 && r2 < n && c2 >= 0 && c2 < n && a[r][cc] == 1 && b[r2][c2] == 1) c++; } e = Math.max(e, c); } same(e, Layer3Problems.lc835ImageOverlap(copy(a), copy(b)), a, b); } }

    // 838 Push Dominoes: step the row second by second until nothing moves
    static void p838() {
        for (int t = 0; t < 400; t++) {
            char[] s = rs(ri(1, 14), "..LR").toCharArray(); String in = new String(s); boolean[] moved = new boolean[s.length]; for (int i = 0; i < s.length; i++) moved[i] = s[i] != '.';
            while (true) { char[] nx = s.clone(); boolean ch = false; for (int i = 0; i < s.length; i++) if (s[i] == '.') { boolean fromL = i > 0 && s[i - 1] == 'R', fromR = i + 1 < s.length && s[i + 1] == 'L'; if (fromL && !fromR) { nx[i] = 'R'; ch = true; } else if (fromR && !fromL) { nx[i] = 'L'; ch = true; } } if (!ch) break; s = nx; }
            same(new String(s), Layer3Problems.lc838PushDominoes(in), in);
        }
    }

    // 846 Hand of Straights: take the smallest card left and pull its straight from a sorted map
    static void p846() { for (int t = 0; t < 400; t++) { int[] h = ia(ri(1, 12), 0, 6); int k = ri(1, 4); TreeMap<Integer, Integer> m = new TreeMap<>(); for (int x : h) m.merge(x, 1, Integer::sum); boolean e = true; while (!m.isEmpty() && e) { int x = m.firstKey(); for (int y = x; y < x + k; y++) { Integer c = m.get(y); if (c == null) { e = false; break; } if (c == 1) m.remove(y); else m.put(y, c - 1); } } same(e, Layer3Problems.lc846HandOfStraights(copy(h), k), h, k); } }

    // 850 Rectangle Area II: cut the plane at every edge in both directions and add the covered cells, with BigInteger
    static void p850() {
        for (int t = 0; t < 300; t++) {
            int w = t % 3 == 0 ? 1000000000 : 6; int[][] r = new int[ri(1, 6)][]; for (int i = 0; i < r.length; i++) { int x1 = ri(0, w - 1), y1 = ri(0, w - 1); r[i] = new int[]{x1, y1, ri(x1 + 1, w), ri(y1 + 1, w)}; }
            TreeSet<Integer> xs = new TreeSet<>(), ys = new TreeSet<>(); for (int[] q : r) { xs.add(q[0]); xs.add(q[2]); ys.add(q[1]); ys.add(q[3]); } Integer[] X = xs.toArray(new Integer[0]), Y = ys.toArray(new Integer[0]);
            java.math.BigInteger area = java.math.BigInteger.ZERO; for (int i = 0; i + 1 < X.length; i++) for (int j = 0; j + 1 < Y.length; j++) { boolean cov = false; for (int[] q : r) if (q[0] <= X[i] && X[i + 1] <= q[2] && q[1] <= Y[j] && Y[j + 1] <= q[3]) cov = true; if (cov) area = area.add(java.math.BigInteger.valueOf((long) X[i + 1] - X[i]).multiply(java.math.BigInteger.valueOf((long) Y[j + 1] - Y[j]))); }
            same(area.mod(java.math.BigInteger.valueOf(1000000007L)).longValue(), Layer3Problems.lc850RectangleAreaII(copy(r)), r);
        }
    }

    // 859 Buddy Strings: try every swap
    static void p859() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 7), "abc"), g = rb() ? s : rs(s.length() + (t % 9 == 0 ? 1 : 0), "abc"); if (t % 3 == 0 && s.length() >= 2) { char[] c = s.toCharArray(); int i = ri(0, c.length - 1), j = ri(0, c.length - 1); char x = c[i]; c[i] = c[j]; c[j] = x; g = new String(c); } boolean e = false; if (s.length() == g.length()) for (int i = 0; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) { char[] c = s.toCharArray(); char x = c[i]; c[i] = c[j]; c[j] = x; if (new String(c).equals(g)) e = true; } same(e, Layer3Problems.lc859BuddyStrings(s, g), s, g); } }

    // 895 Maximum Frequency Stack: keep the whole stack as a list; pop the most frequent value nearest the top
    static void p895() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc895FreqStack fs = new Layer3Problems.lc895FreqStack(); List<Integer> st = new ArrayList<>();
            for (int s = 0; s < 40; s++) {
                if (st.isEmpty() || ri(0, 2) > 0) { int x = ri(0, 4); fs.push(x); st.add(x); }
                else { Map<Integer, Integer> f = new HashMap<>(); for (int x : st) f.merge(x, 1, Integer::sum); int top = Collections.max(f.values()); int at = -1; for (int i = st.size() - 1; i >= 0; i--) if (f.get(st.get(i)) == top) { at = i; break; } int e = st.remove(at); same(e, fs.pop(), "pop", st); }
            }
        }
    }

    // 897 Increasing Order Search Tree: every node in sorted order down the right side, no left children
    static void p897() {
        for (int t = 0; t < 300; t++) {
            int[] v = sorted(distinct(ri(1, 12), -50, 50)); Layer2.TreeNode r = rbst(v, 0, v.length - 1); Layer2.TreeNode got = Layer3Problems.lc897IncreasingOrderSearchTree(r);
            List<Integer> seen = new ArrayList<>(); boolean leftFree = true; for (Layer2.TreeNode n = got; n != null; n = n.right) { seen.add(n.val); if (n.left != null) leftFree = false; }
            same(list(v), seen, v); check(leftFree, "no left child", v);
        }
    }

    // 898 Bitwise ORs of Subarrays: every stretch into a set
    static void p898() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 0, t % 2 == 0 ? 15 : 1000000000); Set<Integer> s = new HashSet<>(); for (int i = 0; i < a.length; i++) { int x = 0; for (int j = i; j < a.length; j++) { x |= a[j]; s.add(x); } } same(s.size(), Layer3Problems.lc898BitwiseOrsOfSubarrays(copy(a)), a); } }

    // 903 Valid Permutations for DI Sequence: every order of 0 to n checked against the pattern
    static void p903() { for (int t = 0; t < 120; t++) { String s = rs(ri(1, 7), "DI"); int n = s.length(); long e = 0; for (int[] p : perms(n + 1)) { boolean ok = true; for (int i = 0; i < n; i++) if ((s.charAt(i) == 'I') != (p[i] < p[i + 1])) ok = false; if (ok) e++; } same(e, Layer3Problems.lc903ValidPermutationsForDiSequence(s), s); } }

    // 906 Super Palindromes: count roots one by one for small ranges, and the known count of 70 below 10^18
    static boolean pal906(long x) { String s = String.valueOf(x); return new StringBuilder(s).reverse().toString().equals(s); }
    static void p906() {
        for (int t = 0; t < 60; t++) { long lo = rl(1, 100000000L), hi = rl(lo, 100000000L); if (t % 4 == 0) { lo = ri(1, 1000); hi = lo + ri(0, 1000); } int e = 0; for (long x = 1; x * x <= hi; x++) if (x * x >= lo && pal906(x) && pal906(x * x)) e++; same(e, Layer3Problems.lc906SuperPalindromes(String.valueOf(lo), String.valueOf(hi)), lo, hi); }
        same(4, Layer3Problems.lc906SuperPalindromes("4", "1000"), "4..1000"); same(70, Layer3Problems.lc906SuperPalindromes("1", "999999999999999999"), "all below 10^18, known 70");
    }

    // 914 X of a Kind in a Deck of Cards: try every group size
    static void p914() { for (int t = 0; t < 400; t++) { int[] d = ia(ri(1, 12), 0, 3); Map<Integer, Integer> f = new HashMap<>(); for (int x : d) f.merge(x, 1, Integer::sum); boolean e = false; for (int x = 2; x <= d.length; x++) { boolean ok = true; for (int c : f.values()) if (c % x != 0) ok = false; if (ok) e = true; } same(e, Layer3Problems.lc914XOfAKindInADeckOfCards(copy(d)), d); } }

    // 920 Number of Music Playlists: list every playlist and check both rules
    static void p920() {
        for (int n = 1; n <= 4; n++) for (int goal = n; goal <= 6; goal++) for (int k = 0; k < n; k++) {
            int total = 1; for (int i = 0; i < goal; i++) total *= n; long e = 0;
            for (int c = 0; c < total; c++) { int[] p = new int[goal]; int cc = c; for (int i = 0; i < goal; i++) { p[i] = cc % n; cc /= n; } Set<Integer> all = new HashSet<>(); for (int x : p) all.add(x); if (all.size() != n) continue; boolean ok = true; for (int i = 0; i < goal && ok; i++) for (int j = Math.max(0, i - k); j < i; j++) if (p[j] == p[i]) ok = false; if (ok) e++; }
            same(e, Layer3Problems.lc920NumberOfMusicPlaylists(n, goal, k), n, goal, k);
        }
    }

    // 923 3Sum With Multiplicity: every index triple
    static void p923() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(3, 16), 0, t % 2 == 0 ? 4 : 100); int target = t % 2 == 0 ? ri(0, 12) : ri(0, 300); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] + a[j] + a[k] == target) e++; same(e, Layer3Problems.lc923ThreeSumWithMultiplicity(copy(a), target), a, target); } }

    // 924 Minimize Malware Spread: clean each start in turn and spread the rest by search
    static void p924() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 9); int[][] g = new int[n][n]; for (int i = 0; i < n; i++) { g[i][i] = 1; for (int j = i + 1; j < n; j++) g[i][j] = g[j][i] = ri(0, 3) == 0 ? 1 : 0; }
            int[] init = distinct(ri(1, n - 1), 0, n - 1); int e = -1, bestCnt = Integer.MAX_VALUE;
            for (int rm : sorted(init.clone())) { boolean[] inf = new boolean[n]; ArrayDeque<Integer> q = new ArrayDeque<>(); for (int x : init) if (x != rm) { inf[x] = true; q.add(x); } while (!q.isEmpty()) { int u = q.poll(); for (int v = 0; v < n; v++) if (g[u][v] == 1 && !inf[v]) { inf[v] = true; q.add(v); } } int c = 0; for (boolean b : inf) if (b) c++; if (c < bestCnt) { bestCnt = c; e = rm; } }
            same(e, Layer3Problems.lc924MinimizeMalwareSpread(copy(g), copy(init)), g, init);
        }
    }

    // 936 Stamping The Sequence: any order given must print the target within 10n stamps; when none is given, a search over every stamped state shows none exists
    static void p936() {
        for (int t = 0; t < 300; t++) {
            String stamp = rs(ri(1, 3), "ab"); int n = ri(stamp.length(), 7); String target = rs(n, "ab");
            if (t % 2 == 0) { char[] c = new char[n]; Arrays.fill(c, 'a'); boolean[] hit = new boolean[n]; for (int s = 0; s < 6; s++) { int i = ri(0, n - stamp.length()); for (int j = 0; j < stamp.length(); j++) { c[i + j] = stamp.charAt(j); hit[i + j] = true; } } boolean all = true; for (boolean h : hit) all &= h; if (all) target = new String(c); }
            Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); String s0 = "?".repeat(n); q.add(s0); seen.add(s0); boolean can = false;
            while (!q.isEmpty()) { String x = q.poll(); if (x.equals(target)) { can = true; break; } for (int i = 0; i + stamp.length() <= n; i++) { String y = x.substring(0, i) + stamp + x.substring(i + stamp.length()); if (seen.add(y)) q.add(y); } }
            int[] got = Layer3Problems.lc936StampingTheSequence(stamp, target);
            if (!can) same(0, got.length, "no order exists", stamp, target);
            else { check(got.length > 0 && got.length <= 10 * n, "an order of fitting length", stamp, target, got); char[] c = s0.toCharArray(); for (int i : got) { if (i < 0 || i + stamp.length() > n) { check(false, "stamp off the edge", i, stamp, target); break; } for (int j = 0; j < stamp.length(); j++) c[i + j] = stamp.charAt(j); } same(target, new String(c), "printed", stamp, got); }
        }
    }

    // 940 Distinct Subsequences II: every subsequence into a set
    static void p940() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 12), "abc"); Set<String> all = new HashSet<>(); for (int m = 1; m < (1 << s.length()); m++) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < s.length(); i++) if ((m >> i & 1) == 1) sb.append(s.charAt(i)); all.add(sb.toString()); } same((long) all.size(), Layer3Problems.lc940DistinctSubsequencesII(s), s); } }

    // 954 Array of Doubled Pairs: try every way to pair the values
    static boolean pair954(List<Integer> a) { if (a.isEmpty()) return true; int x = a.get(0); for (int j = 1; j < a.size(); j++) { int y = a.get(j); if (y == 2 * x || x == 2 * y) { List<Integer> r = new ArrayList<>(a); r.remove(j); r.remove(0); if (pair954(r)) return true; } } return false; }
    static void p954() { for (int t = 0; t < 300; t++) { int[] a = ia(2 * ri(0, 4), -4, 4); if (t % 2 == 0) for (int i = 0; i + 1 < a.length; i += 2) a[i + 1] = 2 * a[i]; shuffle(a); same(pair954(list(a)), Layer3Problems.lc954ArrayOfDoubledPairs(copy(a)), a); } }

    // ---- chunk 24: 25 problems, Layer3Problems.java from line 7991 (problem 963) to problem 1335
    // 963 Minimum Area Rectangle II: every corner with two sides at a right angle, fourth corner looked up
    static void p963() {
        for (int t = 0; t < 300; t++) {
            Set<String> seen = new HashSet<>(); List<int[]> pts = new ArrayList<>(); int n = ri(1, 10); while (pts.size() < n) { int x = ri(0, 5), y = ri(0, 5); if (seen.add(x + "," + y)) pts.add(new int[]{x, y}); } int[][] p = pts.toArray(new int[0][]);
            double e = Double.MAX_VALUE; for (int[] a : p) for (int[] b : p) for (int[] c : p) { if (a == b || a == c || b == c) continue; if ((b[0] - a[0]) * (c[0] - a[0]) + (b[1] - a[1]) * (c[1] - a[1]) != 0) continue; if (!seen.contains((b[0] + c[0] - a[0]) + "," + (b[1] + c[1] - a[1]))) continue; e = Math.min(e, Math.hypot(b[0] - a[0], b[1] - a[1]) * Math.hypot(c[0] - a[0], c[1] - a[1])); }
            same(e == Double.MAX_VALUE ? 0.0 : e, Layer3Problems.lc963MinimumAreaRectangleII(copy(p)), p);
        }
    }

    // 964 Least Operators to Express Number: write the target as a sum of signed multiples of powers of x, trying each digit and its borrow, with the known answers
    static Map<String, Long> memo964 = new HashMap<>();
    static long expr964(long t, int k, int x) {
        if (t == 0) return 0; if (k > 40) return Long.MAX_VALUE / 4; String key = t + "," + k + "," + x; Long m = memo964.get(key); if (m != null) return m;
        long cost = k == 0 ? 2 : k; long r = t % x;
        long a = r * cost + expr964(t / x, k + 1, x);
        long b = r == 0 ? Long.MAX_VALUE / 4 : (x - r) * cost + expr964(t / x + 1, k + 1, x);
        memo964.put(key, Math.min(a, b)); return Math.min(a, b);
    }
    static void p964() {
        same(5L, Layer3Problems.lc964LeastOperatorsToExpressNumber(3, 19), "3 19"); same(8L, Layer3Problems.lc964LeastOperatorsToExpressNumber(5, 501), "5 501"); same(3L, Layer3Problems.lc964LeastOperatorsToExpressNumber(100, 100000000), "100 1e8");
        for (int t = 0; t < 300; t++) { int x = ri(2, 12), target = ri(1, t % 2 == 0 ? 300 : 200000000); same(expr964(target, 0, x) - 1, Layer3Problems.lc964LeastOperatorsToExpressNumber(x, target), x, target); }
    }

    // 975 Odd Even Jump: jump from each start by the rules, scanning for each target
    static void p975() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 0, 6); int n = a.length, e = 0;
            for (int s = 0; s < n; s++) { int i = s; boolean odd = true; while (i != n - 1) { int best = -1; for (int j = i + 1; j < n; j++) if (odd ? a[j] >= a[i] && (best < 0 || a[j] < a[best]) : a[j] <= a[i] && (best < 0 || a[j] > a[best])) best = j; if (best < 0) break; i = best; odd = !odd; } if (i == n - 1) e++; }
            same(e, Layer3Problems.lc975OddEvenJump(copy(a)), a);
        }
    }

    // 1002 Find Common Characters: the smallest count of each letter over the words
    static void p1002() { for (int t = 0; t < 300; t++) { String[] w = new String[ri(1, 5)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 8), "abcl"); List<String> e = new ArrayList<>(); for (char c = 'a'; c <= 'z'; c++) { int m = Integer.MAX_VALUE; for (String s : w) { int k = 0; for (char d : s.toCharArray()) if (d == c) k++; m = Math.min(m, k); } for (int i = 0; i < m; i++) e.add("" + c); } same(sorted(e), sorted(Layer3Problems.lc1002FindCommonCharacters(w.clone())), w); } }

    // 1031 Maximum Sum of Two Non-Overlapping Subarrays: every pair of windows that do not overlap
    static void p1031() { for (int t = 0; t < 300; t++) { int f = ri(1, 4), s = ri(1, 4); int[] a = ia(ri(f + s, 12), 0, 20); long e = Long.MIN_VALUE; for (int i = 0; i + f <= a.length; i++) for (int j = 0; j + s <= a.length; j++) if (i + f <= j || j + s <= i) { long x = 0; for (int k = 0; k < f; k++) x += a[i + k]; for (int k = 0; k < s; k++) x += a[j + k]; e = Math.max(e, x); } same(e, Layer3Problems.lc1031MaximumSumOfTwoNonOverlappingSubarrays(copy(a), f, s), a, f, s); } }

    // 1090 Largest Values From Labels: every subset within both limits
    static void p1090() { for (int t = 0; t < 300; t++) { int n = ri(1, 10); int[] v = ia(n, 0, 20), l = ia(n, 0, 3); int want = ri(1, n), lim = ri(1, n); long e = 0; for (int m = 0; m < (1 << n); m++) { if (Integer.bitCount(m) > want) continue; int[] c = new int[4]; long s = 0; boolean ok = true; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (++c[l[i]] > lim) ok = false; s += v[i]; } if (ok) e = Math.max(e, s); } same(e, Layer3Problems.lc1090LargestValuesFromLabels(copy(v), copy(l), want, lim), v, l, want, lim); } }

    // 1095 Find in Mountain Array: a plain scan for the first place, and the book may read at most 100 values
    static void p1095() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, t % 3 == 0 ? 10000 : 12), peak = ri(1, n - 2); int[] a = new int[n]; a[0] = ri(0, 3); for (int i = 1; i <= peak; i++) a[i] = a[i - 1] + ri(1, 3); for (int i = peak + 1; i < n; i++) a[i] = a[i - 1] - ri(1, 3);
            int target = rb() ? a[ri(0, n - 1)] : ri(-5, a[peak] + 2); int e = -1; for (int i = 0; i < n; i++) if (a[i] == target) { e = i; break; }
            int[] calls = {0}; int got = Layer3Problems.lc1095FindInMountainArray(target, n, i -> { calls[0]++; return a[i]; });
            same(e, got, "n", n, "peak", peak, "target", target); check(calls[0] <= 100, "at most 100 reads", calls[0], n);
        }
    }

    // 1125 Smallest Sufficient Team: the smallest covering size by trying every group; the book's team must cover and be that size
    static void p1125() {
        String[] sk = {"java", "nodejs", "reactjs", "aws", "sql", "go"};
        for (int t = 0; t < 200; t++) {
            int r = ri(1, 6), np = ri(1, 8); String[] req = Arrays.copyOf(sk, r); List<List<String>> people = new ArrayList<>(); int[] has = new int[np];
            for (int p = 0; p < np; p++) { List<String> s = new ArrayList<>(); for (int i = 0; i < r; i++) if (ri(0, 2) == 0) { s.add(req[i]); has[p] |= 1 << i; } people.add(s); }
            int all = 0; for (int h : has) all |= h; if (all != (1 << r) - 1) { int p = ri(0, np - 1); for (int i = 0; i < r; i++) if ((all >> i & 1) == 0) { people.get(p).add(req[i]); has[p] |= 1 << i; } }
            int best = np; for (int m = 1; m < (1 << np); m++) { int c = 0; for (int p = 0; p < np; p++) if ((m >> p & 1) == 1) c |= has[p]; if (c == (1 << r) - 1) best = Math.min(best, Integer.bitCount(m)); }
            List<Integer> got = Layer3Problems.lc1125SmallestSufficientTeam(req.clone(), people); int c = 0; for (int p : got) c |= has[p];
            same(best, got.size(), "team size", req, people); check(c == (1 << r) - 1 && new HashSet<>(got).size() == got.size(), "team covers every skill once each", got, req, people);
        }
    }

    // 1128 Number of Equivalent Domino Pairs: every pair
    static void p1128() { for (int t = 0; t < 300; t++) { int[][] d = grid(ri(1, 12), 2, 1, 9); long e = 0; for (int i = 0; i < d.length; i++) for (int j = i + 1; j < d.length; j++) if ((d[i][0] == d[j][0] && d[i][1] == d[j][1]) || (d[i][0] == d[j][1] && d[i][1] == d[j][0])) e++; same(e, Layer3Problems.lc1128NumberOfEquivalentDominoPairs(copy(d)), d); } }

    // 1156 Swap For Longest Repeated Character Substring: try every swap
    static void p1156() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 10), "aab"); long e = 0; for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) { char[] c = s.toCharArray(); char x = c[i]; c[i] = c[j]; c[j] = x; int run = 0; for (int k = 0; k < c.length; k++) { run = k > 0 && c[k] == c[k - 1] ? run + 1 : 1; e = Math.max(e, run); } } same(e, Layer3Problems.lc1156SwapForLongestRepeatedCharacterSubstring(s), s); } }

    // 1157 Online Majority Element In Subarray: count each value in the stretch
    static void p1157() {
        for (int t = 0; t < 100; t++) {
            int[] a = ia(ri(1, 60), 1, 3); Layer3Problems.lc1157MajorityChecker mc = new Layer3Problems.lc1157MajorityChecker(copy(a));
            for (int q = 0; q < 20; q++) { int l = ri(0, a.length - 1), r = ri(l, a.length - 1), len = r - l + 1, th = ri(len / 2 + 1, len); int e = -1; for (int v = 1; v <= 3; v++) { int c = 0; for (int i = l; i <= r; i++) if (a[i] == v) c++; if (c >= th) e = v; } same(e, mc.query(l, r, th), a, l, r, th); }
        }
    }

    // 1169 Invalid Transactions: every pair checked by the two rules, any order
    static void p1169() {
        String[] names = {"alice", "bob"}, cities = {"mtv", "beijing"};
        for (int t = 0; t < 300; t++) {
            String[] tr = new String[ri(1, 8)]; for (int i = 0; i < tr.length; i++) tr[i] = names[ri(0, 1)] + "," + ri(0, 200) + "," + (rb() ? ri(0, 1000) : ri(900, 2000)) + "," + cities[ri(0, 1)];
            List<String> e = new ArrayList<>(); for (int i = 0; i < tr.length; i++) { String[] a = tr[i].split(","); boolean bad = Integer.parseInt(a[2]) > 1000; for (int j = 0; j < tr.length; j++) { String[] b = tr[j].split(","); if (j != i && a[0].equals(b[0]) && !a[3].equals(b[3]) && Math.abs(Integer.parseInt(a[1]) - Integer.parseInt(b[1])) <= 60) bad = true; } if (bad) e.add(tr[i]); }
            same(sorted(e), sorted(Layer3Problems.lc1169InvalidTransactions(tr.clone())), tr);
        }
    }

    // 1170 Compare Strings by Frequency of the Smallest Character: count by hand
    static int f1170(String s) { char m = 'z'; for (char c : s.toCharArray()) if (c < m) m = c; int k = 0; for (char c : s.toCharArray()) if (c == m) k++; return k; }
    static void p1170() { for (int t = 0; t < 300; t++) { String[] q = new String[ri(1, 5)], w = new String[ri(1, 6)]; for (int i = 0; i < q.length; i++) q[i] = rs(ri(1, 10), "abc"); for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 10), "abc"); int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) for (String x : w) if (f1170(q[i]) < f1170(x)) e[i]++; same(e, Layer3Problems.lc1170CompareStringsByFrequencyOfTheSmallestCharacter(q.clone(), w.clone()), q, w); } }

    // 1175 Prime Arrangements: every order checked for n up to 8, and the known answer for 100
    static void p1175() {
        for (int n = 1; n <= 8; n++) { long e = 0; for (int[] p : perms(n)) { boolean ok = true; for (int i = 0; i < n; i++) { boolean pi = isPrime1175(i + 1), pv = isPrime1175(p[i] + 1); if (pi != pv) ok = false; } if (ok) e++; } same(e, Layer3Problems.lc1175PrimeArrangements(n), n); }
        same(682289015L, Layer3Problems.lc1175PrimeArrangements(100), "n 100, known");
    }
    static boolean isPrime1175(int x) { if (x < 2) return false; for (int d = 2; d * d <= x; d++) if (x % d == 0) return false; return true; }

    // 1178 Number of Valid Words for Each Puzzle: check each word against each puzzle
    static void p1178() {
        for (int t = 0; t < 200; t++) {
            String[] w = new String[ri(1, 10)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(4, 8), "abcdefghij"); String[] pz = new String[ri(1, 5)]; for (int i = 0; i < pz.length; i++) { List<Character> l = new ArrayList<>(); for (char c = 'a'; c <= 'j'; c++) l.add(c); Collections.shuffle(l, rnd); StringBuilder sb = new StringBuilder(); for (int k = 0; k < 7; k++) sb.append(l.get(k)); pz[i] = sb.toString(); }
            int[] e = new int[pz.length]; for (int i = 0; i < pz.length; i++) for (String x : w) { boolean ok = x.indexOf(pz[i].charAt(0)) >= 0; for (char c : x.toCharArray()) if (pz[i].indexOf(c) < 0) ok = false; if (ok) e[i]++; }
            same(e, Layer3Problems.lc1178NumberOfValidWordsForEachPuzzle(w.clone(), pz.clone()), w, pz);
        }
    }

    // 1207 Unique Number of Occurrences: count, then look for a repeated count
    static void p1207() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), -3, 3); Map<Integer, Integer> f = new HashMap<>(); for (int x : a) f.merge(x, 1, Integer::sum); same(new HashSet<>(f.values()).size() == f.size(), Layer3Problems.lc1207UniqueNumberOfOccurrences(copy(a)), a); } }

    // 1247 Minimum Swaps to Make Strings Equal: a search over swaps of one letter from each text
    static void p1247() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5); String a = rs(n, "xy"), b = rs(n, "xy"); Map<String, Integer> d = new HashMap<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(a + "|" + b); d.put(a + "|" + b, 0); int e = -1;
            while (!q.isEmpty()) { String s = q.poll(); int dd = d.get(s); String x = s.substring(0, n), y = s.substring(n + 1); if (x.equals(y)) { e = dd; break; } for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { char[] cx = x.toCharArray(), cy = y.toCharArray(); char c = cx[i]; cx[i] = cy[j]; cy[j] = c; String ns = new String(cx) + "|" + new String(cy); if (d.putIfAbsent(ns, dd + 1) == null) q.add(ns); } }
            same(e, Layer3Problems.lc1247MinimumSwapsToMakeStringsEqual(a, b), a, b);
        }
    }

    // 1262 Greatest Sum Divisible by Three: every subset
    static void p1262() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 30); long e = 0; for (int m = 0; m < (1 << a.length); m++) { long s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; if (s % 3 == 0) e = Math.max(e, s); } same(e, Layer3Problems.lc1262GreatestSumDivisibleByThree(copy(a)), a); } }

    // 1269 Number of Ways to Stay in the Same Place After Some Steps: every walk by plain recursion
    static long walk1269(int left, int p, int len) { if (p < 0 || p >= len) return 0; if (left == 0) return p == 0 ? 1 : 0; return walk1269(left - 1, p, len) + walk1269(left - 1, p - 1, len) + walk1269(left - 1, p + 1, len); }
    static void p1269() { for (int s = 1; s <= 10; s++) for (int len = 1; len <= 6; len++) same(walk1269(s, 0, len) % 1000000007L, Layer3Problems.lc1269NumberOfWaysToStayInTheSamePlaceAfterSomeSteps(s, len), s, len); same(4L, Layer3Problems.lc1269NumberOfWaysToStayInTheSamePlaceAfterSomeSteps(3, 2), "3 2"); same(8L, Layer3Problems.lc1269NumberOfWaysToStayInTheSamePlaceAfterSomeSteps(4, 2), "4 2"); same(1L, Layer3Problems.lc1269NumberOfWaysToStayInTheSamePlaceAfterSomeSteps(500, 1), "500 steps, length 1"); }

    // 1296 Divide Array in Sets of K Consecutive Numbers: pull groups from the smallest value of a sorted map
    static void p1296() { for (int t = 0; t < 400; t++) { int[] h = ia(ri(1, 12), 0, 6); int k = ri(1, 4); TreeMap<Integer, Integer> m = new TreeMap<>(); for (int x : h) m.merge(x, 1, Integer::sum); boolean e = true; while (!m.isEmpty() && e) { int x = m.firstKey(); for (int y = x; y < x + k; y++) { Integer c = m.get(y); if (c == null) { e = false; break; } if (c == 1) m.remove(y); else m.put(y, c - 1); } } same(e, Layer3Problems.lc1296DivideArrayInSetsOfKConsecutiveNumbers(copy(h), k), h, k); } }

    // 1297 Maximum Number of Occurrences of a Substring: every allowed length, every stretch
    static void p1297() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 14), "abc"); int ml = ri(1, 3), mn = ri(1, Math.min(4, s.length())), mx = ri(mn, Math.min(5, s.length())); Map<String, Integer> f = new HashMap<>(); for (int len = mn; len <= mx; len++) for (int i = 0; i + len <= s.length(); i++) { String w = s.substring(i, i + len); if (w.chars().distinct().count() <= ml) f.merge(w, 1, Integer::sum); } int e = f.isEmpty() ? 0 : Collections.max(f.values()); same(e, Layer3Problems.lc1297MaximumNumberOfOccurrencesOfASubstring(s, ml, mn, mx), s, ml, mn, mx); } }

    // 1305 All Elements in Two Binary Search Trees: collect both and sort
    static void p1305() { for (int t = 0; t < 300; t++) { int[] v1 = sorted(distinct(ri(0, 8), -20, 20)), v2 = sorted(distinct(ri(0, 8), -20, 20)); Layer2.TreeNode a = v1.length == 0 ? null : rbst(v1, 0, v1.length - 1), b = v2.length == 0 ? null : rbst(v2, 0, v2.length - 1); List<Integer> e = new ArrayList<>(list(v1)); e.addAll(list(v2)); Collections.sort(e); same(arr(e), Layer3Problems.lc1305AllElementsInTwoBinarySearchTrees(a, b), v1, v2); } }

    // 1320 Minimum Distance to Type a Word Using Two Fingers: every way to share the letters between the fingers
    static void p1320() {
        for (int t = 0; t < 300; t++) {
            String w = rs(ri(1, 10), "AGZPYCKE"); int n = w.length(); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << n); m++) { long c = 0; int[] last = {-1, -1}; for (int i = 0; i < n; i++) { int f = m >> i & 1, k = w.charAt(i) - 'A'; if (last[f] >= 0) c += Math.abs(last[f] / 6 - k / 6) + Math.abs(last[f] % 6 - k % 6); last[f] = k; } e = Math.min(e, c); }
            same(e, Layer3Problems.lc1320MinimumDistanceToTypeAWordUsingTwoFingers(w), w);
        }
    }

    // 1332 Remove Palindromic Subsequences: a search over which letters are left, removing any palindromic pick
    static void p1332() {
        same(0, Layer3Problems.lc1332RemovePalindromicSubsequences(""), "empty");
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 8), "ab"); int n = s.length(), full = (1 << n) - 1; int[] d = new int[1 << n]; Arrays.fill(d, -1); d[full] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(full);
            while (!q.isEmpty()) { int m = q.poll(); if (m == 0) break; for (int sub = m; sub > 0; sub = (sub - 1) & m) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) if ((sub >> i & 1) == 1) sb.append(s.charAt(i)); if (sb.toString().equals(sb.reverse().toString()) && d[m & ~sub] < 0) { d[m & ~sub] = d[m] + 1; q.add(m & ~sub); } } }
            same(d[0], Layer3Problems.lc1332RemovePalindromicSubsequences(s), s);
        }
    }

    // 1335 Minimum Difficulty of a Job Schedule: every way to cut the jobs into d days
    static long sched1335(int[] a, int i, int d) { if (d == 0) return i == a.length ? 0 : Long.MAX_VALUE / 4; long b = Long.MAX_VALUE / 4; int hard = 0; for (int j = i; j <= a.length - d; j++) { hard = Math.max(hard, a[j]); b = Math.min(b, hard + sched1335(a, j + 1, d - 1)); } return b; }
    static void p1335() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 9), 0, 20); int d = ri(1, 10); long e = a.length < d ? -1 : sched1335(a, 0, d); same(e, Layer3Problems.lc1335MinimumDifficultyOfAJobSchedule(copy(a), d), a, d); } }

    // ---- chunk 25: 25 problems, Layer3Problems.java from line 8396 (problem 1338) to problem 1575
    // 1338 Reduce Array Size to The Half: every set of values to remove
    static void p1338() { for (int t = 0; t < 300; t++) { int[] a = ia(2 * ri(1, 6), 0, 6); List<Integer> vals = new ArrayList<>(new TreeSet<>(list(a))); int e = vals.size(); for (int m = 0; m < (1 << vals.size()); m++) { int gone = 0; for (int x : a) if ((m >> vals.indexOf(x) & 1) == 1) gone++; if (2 * gone >= a.length) e = Math.min(e, Integer.bitCount(m)); } same(e, Layer3Problems.lc1338ReduceArraySizeToTheHalf(copy(a)), a); } }

    // 1339 Maximum Product of Splitted Binary Tree: cut each edge for real and add up both parts
    static long tsum1339(Layer2.TreeNode n) { return n == null ? 0 : n.val + tsum1339(n.left) + tsum1339(n.right); }
    static void p1339() {
        for (int t = 0; t < 200; t++) {
            Layer2.TreeNode r = rtree(ri(2, 12), 1, t % 2 == 0 ? 10 : 10000); long best = 0; List<Layer2.TreeNode> all = new ArrayList<>(); preorder(r, all::add);
            for (Layer2.TreeNode p : all) for (int side = 0; side < 2; side++) { Layer2.TreeNode kid = side == 0 ? p.left : p.right; if (kid == null) continue; if (side == 0) p.left = null; else p.right = null; long a = tsum1339(r), b = tsum1339(kid); best = Math.max(best, a * b); if (side == 0) p.left = kid; else p.right = kid; }
            same(best % 1000000007L, Layer3Problems.lc1339MaximumProductOfSplittedBinaryTree(copyTree(r)), levels(r));
        }
    }

    // 1380 Lucky Numbers in a Matrix: test every cell, any order
    static void p1380() { for (int t = 0; t < 300; t++) { int R = ri(1, 5), C = ri(1, 5); int[] v = distinct(R * C, 1, 60); int[][] g = new int[R][C]; for (int i = 0; i < R * C; i++) g[i / C][i % C] = v[i]; List<Integer> e = new ArrayList<>(); for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { boolean ok = true; for (int x = 0; x < C; x++) if (g[r][x] < g[r][c]) ok = false; for (int x = 0; x < R; x++) if (g[x][c] > g[r][c]) ok = false; if (ok) e.add(g[r][c]); } same(sorted(e), sorted(Layer3Problems.lc1380LuckyNumbersInAMatrix(copy(g))), g); } }

    // 1386 Cinema Seat Allocation: for each touched row try every set of the three group places
    static void p1386() {
        for (int t = 0; t < 300; t++) {
            int n = t % 3 == 0 ? ri(1, 1000000000) : ri(1, 5); Set<String> seen = new HashSet<>(); List<int[]> rs = new ArrayList<>(); int cnt = ri(0, 10); for (int i = 0; i < cnt; i++) { int r = ri(1, Math.min(n, 5)), c = ri(1, 10); if (seen.add(r + "," + c)) rs.add(new int[]{r, c}); }
            Map<Integer, Set<Integer>> rows = new HashMap<>(); for (int[] s : rs) rows.computeIfAbsent(s[0], x -> new HashSet<>()).add(s[1]);
            long e = 2L * (n - rows.size()); int[] starts = {2, 4, 6};
            for (Set<Integer> taken : rows.values()) { int best = 0; for (int m = 0; m < 8; m++) { boolean[] used = new boolean[11]; boolean ok = true; for (int g = 0; g < 3; g++) if ((m >> g & 1) == 1) for (int s = starts[g]; s < starts[g] + 4; s++) { if (used[s] || taken.contains(s)) ok = false; used[s] = true; } if (ok) best = Math.max(best, Integer.bitCount(m)); } e += best; }
            same((int) e, Layer3Problems.lc1386CinemaSeatAllocation(n, rs.toArray(new int[0][])), n, rs);
        }
    }

    // 1387 Sort Integers by The Power Value: count the steps by hand and sort with the library
    static void p1387() { for (int t = 0; t < 300; t++) { int lo = ri(1, 1000), hi = lo + ri(0, 40), k = ri(1, hi - lo + 1); List<Integer> v = new ArrayList<>(); for (int x = lo; x <= hi; x++) v.add(x); v.sort((a, b) -> { int pa = 0, pb = 0; for (long x = a; x != 1; x = x % 2 == 0 ? x / 2 : 3 * x + 1) pa++; for (long x = b; x != 1; x = x % 2 == 0 ? x / 2 : 3 * x + 1) pb++; return pa != pb ? pa - pb : a - b; }); same((int) v.get(k - 1), Layer3Problems.lc1387SortIntegersByThePowerValue(lo, hi, k), lo, hi, k); } }

    // 1394 Find Lucky Integer in an Array: count each value
    static void p1394() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 1, 5); long e = -1; for (int v = 1; v <= 5; v++) { int c = 0; for (int x : a) if (x == v) c++; if (c == v) e = v; } same(e, Layer3Problems.lc1394FindLuckyIntegerInAnArray(copy(a)), a); } }

    // 1399 Count Largest Group: group by digit sum with a map
    static void p1399() { for (int n = 1; n <= 400; n++) { Map<Integer, Integer> f = new HashMap<>(); for (int i = 1; i <= n; i++) { int s = 0; for (int x = i; x > 0; x /= 10) s += x % 10; f.merge(s, 1, Integer::sum); } int top = Collections.max(f.values()); int e = 0; for (int c : f.values()) if (c == top) e++; same(e, Layer3Problems.lc1399CountLargestGroup(n), n); } { Map<Integer, Integer> f = new HashMap<>(); for (int i = 1; i <= 10000; i++) { int s = 0; for (int x = i; x > 0; x /= 10) s += x % 10; f.merge(s, 1, Integer::sum); } int top = Collections.max(f.values()), e = 0; for (int c : f.values()) if (c == top) e++; same(e, Layer3Problems.lc1399CountLargestGroup(10000), "n 10000"); } }

    // 1417 Reformat The String: any answer must alternate kinds and use the same characters; nothing only when the counts differ by two or more
    static void p1417() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 10), rb() ? "ab1" : "a12"); String got = Layer3Problems.lc1417ReformatTheString(s); int d = 0; for (char c : s.toCharArray()) if (Character.isDigit(c)) d++; boolean can = Math.abs(2 * d - s.length()) <= 1;
            if (!can) same("", got, s); else { char[] x = s.toCharArray(), y = got.toCharArray(); Arrays.sort(x); Arrays.sort(y); check(Arrays.equals(x, y), "same characters", s, got); boolean alt = true; for (int i = 1; i < got.length(); i++) if (Character.isDigit(got.charAt(i)) == Character.isDigit(got.charAt(i - 1))) alt = false; check(alt, "kinds alternate", s, got); }
        }
    }

    // 1418 Display Table of Food Orders: count into a sorted table by hand
    static void p1418() {
        String[] names = {"David", "Corina", "Carla"}, dishes = {"Ceviche", "Fried Chicken", "Water", "Beef Burrito"};
        for (int t = 0; t < 200; t++) {
            List<List<String>> o = new ArrayList<>(); int n = ri(1, 10); for (int i = 0; i < n; i++) o.add(Arrays.asList(names[ri(0, 2)], String.valueOf(ri(1, 12)), dishes[ri(0, 3)]));
            TreeSet<String> ds = new TreeSet<>(); TreeMap<Integer, Map<String, Integer>> tb = new TreeMap<>(); for (List<String> x : o) { ds.add(x.get(2)); tb.computeIfAbsent(Integer.parseInt(x.get(1)), k -> new HashMap<>()).merge(x.get(2), 1, Integer::sum); }
            List<List<String>> e = new ArrayList<>(); List<String> head = new ArrayList<>(); head.add("Table"); head.addAll(ds); e.add(head); for (int tn : tb.keySet()) { List<String> row = new ArrayList<>(); row.add("" + tn); for (String d : ds) row.add("" + tb.get(tn).getOrDefault(d, 0)); e.add(row); }
            same(e, Layer3Problems.lc1418DisplayTableOfFoodOrdersInARestaurant(o), o);
        }
    }

    // 1420 Build Array Where You Can Find The Maximum Exactly K Comparisons: every row, count the new maximums
    static void p1420() {
        for (int n = 1; n <= 6; n++) for (int m = 1; m <= 4; m++) { int total = 1; for (int i = 0; i < n; i++) total *= m; long[] c = new long[n + 2]; for (int x = 0; x < total; x++) { int xx = x, mx = 0, cost = 0; for (int i = 0; i < n; i++) { int v = xx % m + 1; xx /= m; if (v > mx) { mx = v; cost++; } } c[cost]++; } for (int k = 0; k <= n + 1; k++) same(c[k], Layer3Problems.lc1420BuildArrayWhereYouCanFindTheMaximumExactlyKComparisons(n, m, k), n, m, k); }
        for (int[] c : new int[][]{{50, 100, 25}, {37, 17, 7}, {9, 1, 1}}) {             // a plain table, last value by last value, for larger sizes
            long M = 1000000007L; long[][] w = new long[c[1] + 1][c[2] + 2]; for (int v = 1; v <= c[1]; v++) w[v][1] = 1;
            for (int len = 2; len <= c[0]; len++) { long[][] nx = new long[c[1] + 1][c[2] + 2]; for (int mx = 1; mx <= c[1]; mx++) for (int k = 1; k <= c[2]; k++) { if (w[mx][k] == 0) continue; nx[mx][k] = (nx[mx][k] + w[mx][k] * mx) % M; for (int v = mx + 1; v <= c[1]; v++) nx[v][k + 1] = (nx[v][k + 1] + w[mx][k]) % M; } w = nx; }
            long e = 0; for (int mx = 1; mx <= c[1]; mx++) e = (e + w[mx][c[2]]) % M; same(e, Layer3Problems.lc1420BuildArrayWhereYouCanFindTheMaximumExactlyKComparisons(c[0], c[1], c[2]), c);
        }
    }

    // 1452 People Whose List of Favorite Companies Is Not a Subset: plain set containment
    static void p1452() {
        String[] co = {"leetcode", "google", "facebook", "amazon", "microsoft"};
        for (int t = 0; t < 300; t++) {
            List<Set<String>> sets = new ArrayList<>(); List<List<String>> in = new ArrayList<>(); int n = ri(1, 6); while (sets.size() < n) { Set<String> s = new TreeSet<>(); for (String c : co) if (rb()) s.add(c); if (s.isEmpty() || sets.contains(s)) continue; sets.add(s); List<String> l = new ArrayList<>(s); Collections.shuffle(l, rnd); in.add(l); }
            List<Integer> e = new ArrayList<>(); for (int p = 0; p < n; p++) { boolean inside = false; for (int q = 0; q < n; q++) if (q != p && sets.get(q).containsAll(sets.get(p))) inside = true; if (!inside) e.add(p); }
            same(e, Layer3Problems.lc1452PeopleWhoseListOfFavoriteCompaniesIsNotASubsetOfAnotherList(in), in);
        }
    }

    // 1457 Pseudo-Palindromic Paths: walk each path, count the digits at the leaf
    static int pal1457(Layer2.TreeNode n, int[] c) { if (n == null) return 0; c[n.val]++; int r; if (n.left == null && n.right == null) { int odd = 0; for (int x : c) if (x % 2 == 1) odd++; r = odd <= 1 ? 1 : 0; } else r = pal1457(n.left, c) + pal1457(n.right, c); c[n.val]--; return r; }
    static void p1457() { for (int t = 0; t < 300; t++) { Layer2.TreeNode r = rtree(ri(1, 14), 1, 4); same(pal1457(r, new int[10]), Layer3Problems.lc1457PseudoPalindromicPathsInABinaryTree(copyTree(r)), levels(r)); } }

    // 1481 Least Number of Unique Integers after K Removals: every choice of k places to remove
    static void p1481() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 0, 4); int k = ri(0, a.length), e = Integer.MAX_VALUE; for (int m = 0; m < (1 << a.length); m++) if (Integer.bitCount(m) == k) { Set<Integer> s = new HashSet<>(); for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 0) s.add(a[i]); e = Math.min(e, s.size()); } same(e, Layer3Problems.lc1481LeastNumberOfUniqueIntegersAfterKRemovals(copy(a), k), a, k); } }

    // 1488 Avoid Flood in The City: any plan given must keep every lake from flooding; nothing only when every choice of drying fails
    static boolean flood1488(int[] r, int i, Set<Integer> full) {
        if (i == r.length) return true;
        if (r[i] > 0) { if (full.contains(r[i])) return false; full.add(r[i]); boolean ok = flood1488(r, i + 1, full); full.remove(r[i]); return ok; }
        if (flood1488(r, i + 1, full)) return true;
        for (int lake : new ArrayList<>(full)) { full.remove(lake); boolean ok = flood1488(r, i + 1, full); full.add(lake); if (ok) return true; }
        return false;
    }
    static void p1488() {
        for (int t = 0; t < 400; t++) {
            int[] r = ia(ri(1, 10), 0, 3); boolean can = flood1488(r, 0, new HashSet<>()); int[] got = Layer3Problems.lc1488AvoidFloodInTheCity(copy(r));
            if (!can) same(0, got.length, "no plan exists", r);
            else { boolean ok = got.length == r.length; Set<Integer> full = new HashSet<>(); for (int i = 0; ok && i < r.length; i++) { if (r[i] > 0) { if (got[i] != -1 || full.contains(r[i])) ok = false; full.add(r[i]); } else { if (got[i] < 1) ok = false; full.remove(got[i]); } } check(ok, "plan keeps every lake safe", r, got); }
        }
    }

    // 1498 Number of Subsequences That Satisfy the Given Sum Condition: every subset
    static void p1498() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 10); int target = ri(1, 20); long e = 0; for (int m = 1; m < (1 << a.length); m++) { int lo = 99, hi = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { lo = Math.min(lo, a[i]); hi = Math.max(hi, a[i]); } if (lo + hi <= target) e++; } same(e, Layer3Problems.lc1498NumberOfSubsequencesThatSatisfyTheGivenSumCondition(copy(a), target), a, target); } }

    // 1508 Range Sum of Sorted Subarray Sums: list every stretch sum and sort
    static void p1508() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 100); int n = a.length; List<Long> s = new ArrayList<>(); for (int i = 0; i < n; i++) { long x = 0; for (int j = i; j < n; j++) { x += a[j]; s.add(x); } } Collections.sort(s); int l = ri(1, s.size()), r = ri(l, s.size()); long e = 0; for (int i = l - 1; i < r; i++) e += s.get(i); same(e % 1000000007L, Layer3Problems.lc1508RangeSumOfSortedSubarraySums(copy(a), n, l, r), a, l, r); } }

    // 1512 Number of Good Pairs: every pair
    static void p1512() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 4); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] == a[j]) e++; same(e, Layer3Problems.lc1512NumberOfGoodPairs(copy(a)), a); } }

    // 1519 Number of Nodes in the Sub-Tree With the Same Label: for each node, search its subtree away from the root
    static void p1519() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[][] ed = treeEdges(n); String lab = rs(n, "abc"); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] e2 : ed) { adj.get(e2[0]).add(e2[1]); adj.get(e2[1]).add(e2[0]); }
            int[] par = new int[n]; Arrays.fill(par, -2); par[0] = -1; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); while (!q.isEmpty()) { int u = q.poll(); for (int v : adj.get(u)) if (par[v] == -2) { par[v] = u; q.add(v); } }
            int[] e = new int[n]; for (int v = 0; v < n; v++) for (int u = 0; u < n; u++) { int x = u; while (x != -1 && x != v) x = par[x]; if (x == v && lab.charAt(u) == lab.charAt(v)) e[v]++; }
            same(e, Layer3Problems.lc1519NumberOfNodesInTheSubTreeWithTheSameLabel(n, copy(ed), lab), n, ed, lab);
        }
    }

    // 1520 Maximum Number of Non-Overlapping Substrings: list every closed stretch, then try every set of them that do not overlap
    static int[] best1520; static long bestLen1520; static List<int[]> pick1520;
    static void choose1520(List<int[]> sp, int i, List<int[]> cur, long len) { if (i == sp.size()) { if (cur.size() > best1520[0] || (cur.size() == best1520[0] && len < bestLen1520)) { best1520[0] = cur.size(); bestLen1520 = len; pick1520 = new ArrayList<>(cur); } return; } choose1520(sp, i + 1, cur, len); int[] s = sp.get(i); for (int[] c : cur) if (!(s[1] < c[0] || c[1] < s[0])) return; cur.add(s); choose1520(sp, i + 1, cur, len + s[1] - s[0] + 1); cur.remove(cur.size() - 1); }
    static void p1520() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 10), "abcd"); List<int[]> sp = new ArrayList<>();
            for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) { boolean ok = true; for (int k = i; k <= j && ok; k++) { char c = s.charAt(k); if (s.indexOf(c) < i || s.lastIndexOf(c) > j) ok = false; } if (ok) sp.add(new int[]{i, j}); }
            best1520 = new int[]{-1}; bestLen1520 = Long.MAX_VALUE; choose1520(sp, 0, new ArrayList<>(), 0); List<String> e = new ArrayList<>(); for (int[] x : pick1520) e.add(s.substring(x[0], x[1] + 1));
            same(sorted(e), sorted(Layer3Problems.lc1520MaximumNumberOfNonOverlappingSubstrings(s)), s);
        }
    }

    // 1524 Number of Sub-arrays With Odd Sum: every stretch
    static void p1524() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 100); long e = 0; for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s % 2 == 1) e++; } } same(e, Layer3Problems.lc1524NumberOfSubArraysWithOddSum(copy(a)), a); } }

    // 1530 Number of Good Leaf Nodes Pairs: tree distance between every pair of leaves through their common ancestor
    static void p1530() {
        for (int t = 0; t < 300; t++) {
            Layer2.TreeNode r = rtree(ri(1, 14), 1, 9); int dist = ri(1, 8); List<Layer2.TreeNode> all = new ArrayList<>(); preorder(r, all::add); Map<Layer2.TreeNode, Layer2.TreeNode> par = new IdentityHashMap<>(); for (Layer2.TreeNode n : all) { if (n.left != null) par.put(n.left, n); if (n.right != null) par.put(n.right, n); }
            List<Layer2.TreeNode> leaves = new ArrayList<>(); for (Layer2.TreeNode n : all) if (n.left == null && n.right == null) leaves.add(n); long e = 0;
            for (int i = 0; i < leaves.size(); i++) for (int j = i + 1; j < leaves.size(); j++) { Map<Layer2.TreeNode, Integer> up = new IdentityHashMap<>(); int d = 0; for (Layer2.TreeNode x = leaves.get(i); x != null; x = par.get(x)) up.put(x, d++); d = 0; for (Layer2.TreeNode x = leaves.get(j); x != null; x = par.get(x), d++) if (up.containsKey(x)) { if (up.get(x) + d <= dist) e++; break; } }
            same(e, Layer3Problems.lc1530NumberOfGoodLeafNodesPairs(copyTree(r), dist), levels(r), dist);
        }
    }

    // 1531 String Compression II: every set of at most k deletions, code length counted by hand
    static void p1531() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 11), t % 2 == 0 ? "ab" : "abc"); if (t % 7 == 0) s = "a".repeat(ri(1, 12)) + rs(ri(0, 2), "b"); int k = ri(0, Math.min(4, s.length())); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << s.length()); m++) { if (Integer.bitCount(m) > k) continue; StringBuilder sb = new StringBuilder(); for (int i = 0; i < s.length(); i++) if ((m >> i & 1) == 0) sb.append(s.charAt(i)); String x = sb.toString(); long len = 0; for (int i = 0; i < x.length(); ) { int j = i; while (j < x.length() && x.charAt(j) == x.charAt(i)) j++; int run = j - i; len += 1 + (run > 1 ? String.valueOf(run).length() : 0); i = j; } e = Math.min(e, len); }
            same(e, Layer3Problems.lc1531StringCompressionII(s, k), s, k);
        }
    }

    // 1553 Minimum Number of Days to Eat N Oranges: a table over every count up to n for small n, with the known answers
    static void p1553() {
        int N = 3000; long[] d = new long[N + 1]; for (int i = 1; i <= N; i++) { d[i] = d[i - 1] + 1; if (i % 2 == 0) d[i] = Math.min(d[i], d[i / 2] + 1); if (i % 3 == 0) d[i] = Math.min(d[i], d[i / 3] + 1); }
        for (int t = 0; t < 400; t++) { int n = t < 50 ? t + 1 : ri(1, N); same(d[n], Layer3Problems.lc1553MinimumNumberOfDaysToEatNOranges(n), n); }
        same(4L, Layer3Problems.lc1553MinimumNumberOfDaysToEatNOranges(10), 10); same(3L, Layer3Problems.lc1553MinimumNumberOfDaysToEatNOranges(6), 6);
    }

    // 1573 Number of Ways to Split a String: every pair of cuts
    static void p1573() { for (int t = 0; t < 300; t++) { String s = rs(ri(3, 14), t % 4 == 0 ? "0" : "01"); int n = s.length(); long e = 0; for (int i = 1; i < n; i++) for (int j = i + 1; j < n; j++) { int a = 0, b = 0, c = 0; for (int x = 0; x < n; x++) if (s.charAt(x) == '1') { if (x < i) a++; else if (x < j) b++; else c++; } if (a == b && b == c) e++; } same(e, Layer3Problems.lc1573NumberOfWaysToSplitAString(s), s); } }

    // 1575 Count All Possible Routes: every route by plain recursion
    static long route1575(int[] loc, int at, int fin, int fuel) { long w = at == fin ? 1 : 0; for (int nx = 0; nx < loc.length; nx++) if (nx != at && Math.abs(loc[at] - loc[nx]) <= fuel) w += route1575(loc, nx, fin, fuel - Math.abs(loc[at] - loc[nx])); return w; }
    static void p1575() { for (int t = 0; t < 300; t++) { int[] loc = distinct(ri(2, 5), 1, 10); int s = ri(0, loc.length - 1), f = ri(0, loc.length - 1), fuel = ri(1, 9); same(route1575(loc, s, f, fuel) % 1000000007L, Layer3Problems.lc1575CountAllPossibleRoutes(copy(loc), s, f, fuel), loc, s, f, fuel); } }

    // ---- chunk 26: 25 problems, Layer3Problems.java from line 8798 (problem 1616) to problem 1912
    // 1616 Split Two Strings to Make Palindrome: every split point, both ways round
    static void p1616() { for (int t = 0; t < 400; t++) { int n = ri(1, 9); String a = rs(n, "ab"), b = rs(n, "ab"); if (t % 3 == 0) b = new StringBuilder(a).reverse().toString().substring(0, ri(0, n)) + rs(n, "ab").substring(0, 0); if (b.length() < n) b = b + rs(n - b.length(), "ab"); boolean e = false; for (int i = 0; i <= n; i++) for (String x : new String[]{a.substring(0, i) + b.substring(i), b.substring(0, i) + a.substring(i)}) if (new StringBuilder(x).reverse().toString().equals(x)) e = true; same(e, Layer3Problems.lc1616SplitTwoStringsToMakePalindrome(a, b), a, b); } }

    // 1627 Graph Connectivity With Threshold: join cities whose gcd beats the threshold, then search
    static void p1627() {
        for (int t = 0; t < 200; t++) {
            int n = ri(2, 30), th = ri(0, n); int[] comp = new int[n + 1]; Arrays.fill(comp, -1); int id = 0;
            for (int s = 1; s <= n; s++) if (comp[s] < 0) { ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); comp[s] = id; while (!q.isEmpty()) { int u = q.poll(); for (int v = 1; v <= n; v++) if (comp[v] < 0 && java.math.BigInteger.valueOf(u).gcd(java.math.BigInteger.valueOf(v)).intValue() > th) { comp[v] = id; q.add(v); } } id++; }
            int[][] qs = new int[ri(1, 6)][]; List<Boolean> e = new ArrayList<>(); for (int i = 0; i < qs.length; i++) { int a = ri(1, n), b; do b = ri(1, n); while (b == a); qs[i] = new int[]{a, b}; e.add(comp[a] == comp[b]); }
            same(e, Layer3Problems.lc1627GraphConnectivityWithThreshold(n, th, copy(qs)), n, th, qs);
        }
    }

    // 1647 Minimum Deletions to Make Character Frequencies Unique: every choice of new counts
    static void p1647() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), "abcd"); int[] f = new int[4]; for (char c : s.toCharArray()) f[c - 'a']++; long e = Long.MAX_VALUE;
            for (int a = 0; a <= f[0]; a++) for (int b = 0; b <= f[1]; b++) for (int c = 0; c <= f[2]; c++) for (int d = 0; d <= f[3]; d++) { int[] g = {a, b, c, d}; boolean ok = true; for (int i = 0; i < 4; i++) for (int j = i + 1; j < 4; j++) if (g[i] > 0 && g[i] == g[j]) ok = false; if (ok) e = Math.min(e, f[0] - a + f[1] - b + f[2] - c + f[3] - d); }
            same(e, Layer3Problems.lc1647MinimumDeletionsToMakeCharacterFrequenciesUnique(s), s);
        }
    }

    // 1655 Distribute Repeating Integers: try every value for every customer
    static boolean give1655(int[] left, int[] q, int i) { if (i == q.length) return true; for (int v = 0; v < left.length; v++) if (left[v] >= q[i]) { left[v] -= q[i]; boolean ok = give1655(left, q, i + 1); left[v] += q[i]; if (ok) return true; } return false; }
    static void p1655() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 1, 4), q = ia(ri(1, 6), 1, 4); Map<Integer, Integer> f = new HashMap<>(); for (int x : a) f.merge(x, 1, Integer::sum); int[] left = arr(new ArrayList<>(f.values())); same(give1655(left, q, 0), Layer3Problems.lc1655DistributeRepeatingIntegers(copy(a), copy(q)), a, q); } }

    // 1681 Minimum Incompatibility: every way to split into groups, each group built around the first free place
    static long split1681(int[] a, int used, int size) { int n = a.length; if (used == (1 << n) - 1) return 0; int low = Integer.numberOfTrailingZeros(~used); long best = Long.MAX_VALUE / 4; for (int m = 0; m < (1 << n); m++) { if ((m & used) != 0 || (m >> low & 1) == 0 || Integer.bitCount(m) != size) continue; Set<Integer> vals = new HashSet<>(); int lo = 99, hi = -99; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { vals.add(a[i]); lo = Math.min(lo, a[i]); hi = Math.max(hi, a[i]); } if (vals.size() != size) continue; best = Math.min(best, hi - lo + split1681(a, used | m, size)); } return best; }
    static void p1681() { for (int t = 0; t < 200; t++) { int n = new int[]{1, 2, 4, 6, 8}[ri(0, 4)]; int[] a = ia(n, 1, n); List<Integer> ks = new ArrayList<>(); for (int k = 1; k <= n; k++) if (n % k == 0) ks.add(k); int k = ks.get(ri(0, ks.size() - 1)); long e = split1681(a, 0, n / k); same(e >= Long.MAX_VALUE / 4 ? -1L : e, Layer3Problems.lc1681MinimumIncompatibility(copy(a), k), a, k); } }

    // 1719 Number Of Ways To Reconstruct A Tree: every rooted tree on the nodes, keep those with exactly these ancestor pairs
    static void p1719() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 5); int[] lab = distinct(n, 1, 500); List<int[]> pr = new ArrayList<>();
            if (t % 2 == 0) { int[] par = new int[n]; par[0] = -1; for (int i = 1; i < n; i++) par[i] = ri(0, i - 1); for (int i = 1; i < n; i++) for (int x = par[i]; x >= 0; x = par[x]) if (rb() || t % 4 == 0) pr.add(new int[]{lab[x], lab[i]}); }
            else for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (rb()) pr.add(new int[]{lab[i], lab[j]});
            if (pr.isEmpty()) pr.add(new int[]{lab[0], lab[1]});
            Set<Integer> nodes = new TreeSet<>(); Set<String> want = new HashSet<>(); for (int[] p : pr) { nodes.add(p[0]); nodes.add(p[1]); want.add(Math.min(p[0], p[1]) + "," + Math.max(p[0], p[1])); } int[] nd = arr(new ArrayList<>(nodes)); int m = nd.length;
            int total = 1; for (int i = 0; i < m; i++) total *= m + 1; int count = 0;
            for (int c = 0; c < total; c++) { int[] par = new int[m]; int cc = c, roots = 0; for (int i = 0; i < m; i++) { par[i] = cc % (m + 1) - 1; cc /= m + 1; if (par[i] < 0) roots++; if (par[i] == i) roots = 99; } if (roots != 1) continue; Set<String> got = new HashSet<>(); boolean ok = true; for (int i = 0; i < m && ok; i++) { int steps = 0; for (int x = par[i]; x >= 0; x = par[x]) { if (++steps > m) { ok = false; break; } got.add(Math.min(nd[x], nd[i]) + "," + Math.max(nd[x], nd[i])); } } if (ok && got.equals(want)) count++; }
            same(Math.min(count, 2), Layer3Problems.lc1719NumberOfWaysToReconstructATree(pr.toArray(new int[0][])), pr);
        }
    }

    // 1722 Minimize Hamming Distance After Swap Operations: a search over every arrangement the swaps can reach
    static void p1722() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); int[] s = ia(n, 1, 3), tg = ia(n, 1, 3); int[][] sw = new int[ri(0, 4)][]; for (int i = 0; i < sw.length; i++) { int a = ri(0, n - 1), b = ri(0, n - 1); if (a == b) b = (a + 1) % Math.max(n, 1); sw[i] = new int[]{a, b}; } if (n == 1) sw = new int[0][];
            Set<String> seen = new HashSet<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(s.clone()); seen.add(Arrays.toString(s)); int e = n;
            while (!q.isEmpty()) { int[] x = q.poll(); int h = 0; for (int i = 0; i < n; i++) if (x[i] != tg[i]) h++; e = Math.min(e, h); for (int[] w : sw) { int[] y = x.clone(); int z = y[w[0]]; y[w[0]] = y[w[1]]; y[w[1]] = z; if (seen.add(Arrays.toString(y))) q.add(y); } }
            same(e, Layer3Problems.lc1722MinimizeHammingDistanceAfterSwapOperations(copy(s), copy(tg), copy(sw)), s, tg, sw);
        }
    }

    // 1733 Minimum Number of People to Teach: for each language, every set of people to teach it
    static void p1733() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 3), people = ri(2, 6); int[][] lang = new int[people][]; for (int p = 0; p < people; p++) lang[p] = distinct(ri(1, n), 1, n); int[][] fr = new int[ri(1, 5)][]; for (int i = 0; i < fr.length; i++) { int a = ri(1, people), b; do b = ri(1, people); while (b == a); fr[i] = new int[]{Math.min(a, b), Math.max(a, b)}; }
            int e = people; for (int l = 1; l <= n; l++) for (int m = 0; m < (1 << people); m++) { List<Set<Integer>> k = new ArrayList<>(); for (int p = 0; p < people; p++) { Set<Integer> s = new HashSet<>(list(lang[p])); if ((m >> p & 1) == 1) s.add(l); k.add(s); } boolean ok = true; for (int[] f : fr) { Set<Integer> x = new HashSet<>(k.get(f[0] - 1)); x.retainAll(k.get(f[1] - 1)); if (x.isEmpty()) ok = false; } if (ok) e = Math.min(e, Integer.bitCount(m)); }
            same(e, Layer3Problems.lc1733MinimumNumberOfPeopleToTeach(n, copy(lang), copy(fr)), n, lang, fr);
        }
    }

    // 1775 Equal Sum Arrays With Minimum Number of Operations: a search over every set of die faces
    static void p1775() {
        for (int t = 0; t < 100; t++) {
            int[] a = ia(ri(1, 3), 1, 6), b = ia(ri(1, 2), 1, 6); int na = a.length; int[] all = new int[na + b.length]; System.arraycopy(a, 0, all, 0, na); System.arraycopy(b, 0, all, na, b.length);
            Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(all.clone()); d.put(Arrays.toString(all), 0); int e = -1;
            while (!q.isEmpty()) { int[] x = q.poll(); int dd = d.get(Arrays.toString(x)); int s1 = 0, s2 = 0; for (int i = 0; i < x.length; i++) if (i < na) s1 += x[i]; else s2 += x[i]; if (s1 == s2) { e = dd; break; } for (int i = 0; i < x.length; i++) for (int v = 1; v <= 6; v++) { int[] y = x.clone(); y[i] = v; if (d.putIfAbsent(Arrays.toString(y), dd + 1) == null) q.add(y); } }
            same(e, Layer3Problems.lc1775EqualSumArraysWithMinimumNumberOfOperations(copy(a), copy(b)), a, b);
        }
    }

    // 1782 Count Pairs Of Nodes: every pair of nodes, edges touching either counted directly
    static void p1782() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8); int[][] ed = new int[ri(1, 12)][]; for (int i = 0; i < ed.length; i++) { int a = ri(1, n), b; do b = ri(1, n); while (b == a); ed[i] = new int[]{a, b}; } int[] qs = ia(ri(1, 5), 0, ed.length);
            int[] e = new int[qs.length]; for (int a = 1; a <= n; a++) for (int b = a + 1; b <= n; b++) { int inc = 0; for (int[] x : ed) if (x[0] == a || x[1] == a || x[0] == b || x[1] == b) inc++; for (int i = 0; i < qs.length; i++) if (inc > qs[i]) e[i]++; }
            same(e, Layer3Problems.lc1782CountPairsOfNodes(n, copy(ed), copy(qs)), n, ed, qs);
        }
    }

    // 1787 Make the XOR of All Segments Equal to Zero: every repeating pattern of k values with XOR zero
    static void p1787() {
        same(1L, Layer3Problems.lc1787MakeTheXorOfAllSegmentsEqualToZero(new int[]{1}, 1), "[1], k 1");   // the first group must be free to change whole
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 7), 0, 3); int k = ri(1, Math.min(a.length, 5)); long e = Long.MAX_VALUE; int total = 1; for (int i = 0; i < k; i++) total *= 4;
            for (int c = 0; c < total; c++) { int[] p = new int[k]; int cc = c, x = 0; for (int i = 0; i < k; i++) { p[i] = cc % 4; cc /= 4; x ^= p[i]; } if (x != 0) continue; long ch = 0; for (int i = 0; i < a.length; i++) if (a[i] != p[i % k]) ch++; e = Math.min(e, ch); }
            same(e, Layer3Problems.lc1787MakeTheXorOfAllSegmentsEqualToZero(copy(a), k), a, k);
        }
    }

    // 1799 Maximize Score After N Operations: every pairing, larger gcds in later steps
    static void match1799(int[] a, int used, List<Integer> g, long[] best) { int n = a.length; if (used == (1 << n) - 1) { List<Integer> s = new ArrayList<>(g); Collections.sort(s); long v = 0; for (int i = 0; i < s.size(); i++) v += (long) (i + 1) * s.get(i); best[0] = Math.max(best[0], v); return; } int i = Integer.numberOfTrailingZeros(~used); for (int j = i + 1; j < n; j++) if ((used >> j & 1) == 0) { g.add(java.math.BigInteger.valueOf(a[i]).gcd(java.math.BigInteger.valueOf(a[j])).intValue()); match1799(a, used | 1 << i | 1 << j, g, best); g.remove(g.size() - 1); } }
    static void p1799() { for (int t = 0; t < 300; t++) { int[] a = ia(2 * ri(1, 4), 1, 30); long[] b = {0}; match1799(a, 0, new ArrayList<>(), b); same(b[0], Layer3Problems.lc1799MaximizeScoreAfterNOperations(copy(a)), a); } }

    // 1803 Count Pairs With XOR in a Range: every pair
    static void p1803() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 1, t % 2 == 0 ? 20 : 20000); int lo = ri(1, t % 2 == 0 ? 20 : 20000), hi = ri(lo, t % 2 == 0 ? 31 : 20000); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { int x = a[i] ^ a[j]; if (x >= lo && x <= hi) e++; } same(e, Layer3Problems.lc1803CountPairsWithXorInARange(copy(a), lo, hi), a, lo, hi); } }

    // 1814 Count Nice Pairs in an Array: every pair, reversals made with strings
    static void p1814() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 0, t % 2 == 0 ? 120 : 1000000000); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { long ri = Long.parseLong(new StringBuilder("" + a[i]).reverse().toString()), rj = Long.parseLong(new StringBuilder("" + a[j]).reverse().toString()); if ((long) a[i] + rj == (long) a[j] + ri) e++; } same(e % 1000000007L, Layer3Problems.lc1814CountNicePairsInAnArray(copy(a)), a); } }

    // 1815 Maximum Number of Groups Getting Fresh Donuts: every order of the groups
    static void p1815() {
        for (int t = 0; t < 100; t++) {
            int b = ri(1, 6); int[] g = ia(ri(1, 7), 1, 12); long e = 0;
            for (int[] p : perms(g.length)) { long served = 0, fresh = 0; for (int i : p) { if (served % b == 0) fresh++; served += g[i]; } e = Math.max(e, fresh); }
            same(e, Layer3Problems.lc1815MaximumNumberOfGroupsGettingFreshDonuts(b, copy(g)), b, g);
        }
    }

    // 1817 Finding the Users Active Minutes: a set of minutes per user
    static void p1817() { for (int t = 0; t < 300; t++) { int[][] logs = new int[ri(1, 14)][]; for (int i = 0; i < logs.length; i++) logs[i] = new int[]{ri(0, 4), ri(1, 5)}; int k = ri(5, 7); Map<Integer, Set<Integer>> m = new HashMap<>(); for (int[] l : logs) m.computeIfAbsent(l[0], x -> new HashSet<>()).add(l[1]); int[] e = new int[k]; for (Set<Integer> s : m.values()) e[s.size() - 1]++; same(e, Layer3Problems.lc1817FindingTheUsersActiveMinutes(copy(logs), k), logs, k); } }

    // 1825 Finding MK Average: keep the last m values, sort them on each ask
    static void p1825() {
        for (int t = 0; t < 200; t++) {
            int k = ri(1, 3), m = ri(2 * k + 1, 2 * k + 5); Layer3Problems.lc1825MKAverage s = new Layer3Problems.lc1825MKAverage(m, k); List<Integer> all = new ArrayList<>();
            for (int step = 0; step < 40; step++) {
                if (rb()) { int x = ri(1, 10); s.addElement(x); all.add(x); }
                else { int e = -1; if (all.size() >= m) { List<Integer> w = new ArrayList<>(all.subList(all.size() - m, all.size())); Collections.sort(w); long sum = 0; for (int i = k; i < m - k; i++) sum += w.get(i); e = (int) (sum / (m - 2 * k)); } same(e, s.calculateMKAverage(), m, k, all); }
            }
        }
    }

    // 1861 Rotating the Box: turn first, then let stones fall one row at a time until none moves
    static void p1861() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 5), C = ri(1, 6); char[][] b = new char[R][C]; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) b[r][c] = "#.*".charAt(ri(0, 2));
            char[][] e = new char[C][R]; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) e[c][R - 1 - r] = b[r][c];
            boolean moved = true; while (moved) { moved = false; for (int r = C - 2; r >= 0; r--) for (int c = 0; c < R; c++) if (e[r][c] == '#' && e[r + 1][c] == '.') { e[r + 1][c] = '#'; e[r][c] = '.'; moved = true; } }
            char[][] in = new char[R][]; for (int r = 0; r < R; r++) in[r] = b[r].clone(); char[][] got = Layer3Problems.lc1861RotatingTheBox(in); boolean ok = got.length == C; for (int r = 0; ok && r < C; r++) ok = Arrays.equals(e[r], got[r]);
            check(ok, "rotated box", Arrays.deepToString(b), Arrays.deepToString(got), Arrays.deepToString(e));
        }
    }

    // 1862 Sum of Floored Pairs: every ordered pair
    static void p1862() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 1, t % 2 == 0 ? 10 : 100000); long e = 0; for (int x : a) for (int y : a) e += x / y; same(e % 1000000007L, Layer3Problems.lc1862SumOfFlooredPairs(copy(a)), a); } }

    // 1864 Minimum Number of Swaps to Make the Binary String Alternating: a search over swaps of any two places
    static void p1864() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 8), "01"); Map<String, Integer> d = new HashMap<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(s); d.put(s, 0); int e = -1;
            while (!q.isEmpty()) { String x = q.poll(); boolean alt = true; for (int i = 1; i < x.length(); i++) if (x.charAt(i) == x.charAt(i - 1)) alt = false; if (alt) { e = d.get(x); break; } for (int i = 0; i < x.length(); i++) for (int j = i + 1; j < x.length(); j++) { char[] c = x.toCharArray(); char z = c[i]; c[i] = c[j]; c[j] = z; String y = new String(c); if (d.putIfAbsent(y, d.get(x) + 1) == null) q.add(y); } }
            same(e, Layer3Problems.lc1864MinimumNumberOfSwapsToMakeTheBinaryStringAlternating(s), s);
        }
    }

    // 1878 Get Biggest Three Rhombus Sums: collect each border's cells into a set and add them
    static void p1878() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 1, 9); TreeSet<Integer> all = new TreeSet<>();
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) for (int d = 0; r + 2 * d < R && c - d >= 0 && c + d < C; d++) { Set<Integer> cells = new HashSet<>(); for (int k = 0; k <= d; k++) { cells.add((r + k) * C + c + k); cells.add((r + k) * C + c - k); cells.add((r + 2 * d - k) * C + c + k); cells.add((r + 2 * d - k) * C + c - k); } int s = 0; for (int x : cells) s += g[x / C][x % C]; all.add(s); }
            List<Integer> e = new ArrayList<>(); for (int x : all.descendingSet()) if (e.size() < 3) e.add(x);
            same(arr(e), Layer3Problems.lc1878GetBiggestThreeRhombusSumsInAGrid(copy(g)), g);
        }
    }

    // 1883 Minimum Skips to Arrive at Meeting On Time: every set of skipped waits, time kept exactly in units of 1/speed hour
    static void p1883() {
        for (int t = 0; t < 300; t++) {
            int[] d = ia(ri(1, 9), 1, 10); int sp = ri(1, 6), hb = ri(1, 15); int n = d.length, e = -1;
            for (int m = 0; m < (1 << n); m++) { long time = 0; for (int i = 0; i < n; i++) { time += d[i]; if (i < n - 1 && (m >> i & 1) == 0) time = (time + sp - 1) / sp * sp; } int skips = Integer.bitCount(m & ((1 << (n - 1)) - 1)); if ((m >> (n - 1) & 1) == 1) continue; if (time <= (long) hb * sp && (e < 0 || skips < e)) e = skips; }
            same(e, Layer3Problems.lc1883MinimumSkipsToArriveAtMeetingOnTime(copy(d), sp, hb), d, sp, hb);
        }
    }

    // 1897 Redistribute Characters to Make All Strings Equal: each letter's total must split evenly
    static void p1897() { for (int t = 0; t < 400; t++) { String[] w = new String[ri(1, 5)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 5), "abc"); int[] f = new int[26]; for (String x : w) for (char c : x.toCharArray()) f[c - 'a']++; boolean e = true; for (int c : f) if (c % w.length != 0) e = false; same(e, Layer3Problems.lc1897RedistributeCharactersToMakeAllStringsEqual(w.clone()), w); } }

    // 1900 The Earliest and Latest Rounds Where Players Compete: play out every result of every round
    static void rounds1900(List<Integer> pl, int a, int b, int round, int[] out) {
        int n = pl.size(); int ia2 = pl.indexOf(a), ib = pl.indexOf(b); if (ia2 + ib == n - 1) { out[0] = Math.min(out[0], round); out[1] = Math.max(out[1], round); return; }
        int m = n / 2; for (int c = 0; c < (1 << m); c++) { List<Integer> win = new ArrayList<>(); boolean ok = true; for (int i = 0; i < m; i++) { int l = pl.get(i), r = pl.get(n - 1 - i); int w = (c >> i & 1) == 0 ? l : r; if ((l == a || l == b) && w != l) ok = false; if ((r == a || r == b) && w != r) ok = false; win.add(w); } if (!ok) continue; if (n % 2 == 1) win.add(pl.get(n / 2)); Collections.sort(win); rounds1900(win, a, b, round + 1, out); }
    }
    static void p1900() { for (int n = 2; n <= 11; n++) for (int a = 1; a <= n; a++) for (int b = a + 1; b <= n; b++) { List<Integer> pl = new ArrayList<>(); for (int i = 1; i <= n; i++) pl.add(i); int[] out = {99, 0}; rounds1900(pl, a, b, 1, out); same(out, Layer3Problems.lc1900TheEarliestAndLatestRoundsWherePlayersCompete(n, a, b), n, a, b); } }

    // 1912 Design Movie Rental System: plain lists, sorted on each search and report
    static void p1912() {
        for (int t = 0; t < 150; t++) {
            int shops = ri(1, 4); List<int[]> ent = new ArrayList<>(); Set<String> seen = new HashSet<>(); for (int i = 0; i < ri(1, 10); i++) { int s = ri(0, shops - 1), mv = ri(1, 3); if (seen.add(s + "," + mv)) ent.add(new int[]{s, mv, ri(1, 5)}); }
            Layer3Problems.lc1912MovieRentingSystem sys = new Layer3Problems.lc1912MovieRentingSystem(shops, ent.toArray(new int[0][])); Set<String> rented = new HashSet<>();
            for (int step = 0; step < 30; step++) {
                int op = ri(0, 3);
                if (op == 0) { int mv = ri(1, 3); List<int[]> c = new ArrayList<>(); for (int[] e2 : ent) if (e2[1] == mv && !rented.contains(e2[0] + "," + e2[1])) c.add(e2); c.sort((x, y) -> x[2] != y[2] ? x[2] - y[2] : x[0] - y[0]); List<Integer> e = new ArrayList<>(); for (int[] x : c) if (e.size() < 5) e.add(x[0]); same(e, sys.search(mv), "search", mv); }
                else if (op == 1) { List<int[]> free = new ArrayList<>(); for (int[] e2 : ent) if (!rented.contains(e2[0] + "," + e2[1])) free.add(e2); if (free.isEmpty()) continue; int[] x = free.get(ri(0, free.size() - 1)); sys.rent(x[0], x[1]); rented.add(x[0] + "," + x[1]); }
                else if (op == 2) { if (rented.isEmpty()) continue; String k = new ArrayList<>(rented).get(ri(0, rented.size() - 1)); String[] p = k.split(","); sys.drop(Integer.parseInt(p[0]), Integer.parseInt(p[1])); rented.remove(k); }
                else { List<int[]> c = new ArrayList<>(); for (int[] e2 : ent) if (rented.contains(e2[0] + "," + e2[1])) c.add(e2); c.sort((x, y) -> x[2] != y[2] ? x[2] - y[2] : x[0] != y[0] ? x[0] - y[0] : x[1] - y[1]); List<List<Integer>> e = new ArrayList<>(); for (int[] x : c) if (e.size() < 5) e.add(Arrays.asList(x[0], x[1])); same(e, sys.report(), "report"); }
            }
        }
    }

    // ---- chunk 27: 25 problems, Layer3Problems.java from line 9302 (problem 1914) to problem 2130
    // 1914 Cyclically Rotating a Grid: move every ring one step anticlockwise, k times, edge by edge
    static void p1914() {
        for (int t = 0; t < 200; t++) {
            int R = 2 * ri(1, 3), C = 2 * ri(1, 3), k = ri(1, 25); int[][] g = grid(R, C, 0, 99), e = copy(g);
            for (int step = 0; step < k; step++) { int[][] o = copy(e); for (int L = 0; 2 * L < Math.min(R, C); L++) { int top = L, left = L, bottom = R - 1 - L, right = C - 1 - L;
                for (int c = left; c < right; c++) e[top][c] = o[top][c + 1]; for (int r = top; r < bottom; r++) e[r][right] = o[r + 1][right]; for (int c = right; c > left; c--) e[bottom][c] = o[bottom][c - 1]; for (int r = bottom; r > top; r--) e[r][left] = o[r - 1][left]; } }
            same(e, Layer3Problems.lc1914CyclicallyRotatingAGrid(copy(g), k), g, k);
        }
    }

    // 1955 Count Number of Special Subsequences: every subset checked as 0s then 1s then 2s
    static void p1955() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 0, 2); long e = 0; for (int m = 1; m < (1 << a.length); m++) { List<Integer> s = new ArrayList<>(); for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s.add(a[i]); boolean ok = s.get(0) == 0 && s.get(s.size() - 1) == 2 && s.contains(1); for (int i = 1; i < s.size(); i++) if (s.get(i) < s.get(i - 1)) ok = false; if (ok) e++; } same(e, Layer3Problems.lc1955CountNumberOfSpecialSubsequences(copy(a)), a); } }

    // 1959 Minimum Total Space Wasted With K Resizing Operations: every set of cut places, at most k cuts
    static void p1959() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 9), 1, 20); int n = a.length, k = ri(0, n - 1); long e = Long.MAX_VALUE; for (int m = 0; m < (1 << (n - 1)); m++) { if (Integer.bitCount(m) > k) continue; long w = 0; int st = 0; for (int i = 0; i < n; i++) if (i == n - 1 || (m >> i & 1) == 1) { int mx = 0; long s = 0; for (int j = st; j <= i; j++) { mx = Math.max(mx, a[j]); s += a[j]; } w += (long) mx * (i - st + 1) - s; st = i + 1; } e = Math.min(e, w); } same(e, Layer3Problems.lc1959MinimumTotalSpaceWastedWithKResizingOperations(copy(a), k), a, k); } }

    // 1960 Maximum Product of the Length of Two Palindromic Substrings: every pair of odd palindromic stretches that do not overlap
    static void p1960() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(2, 12), t % 2 == 0 ? "ab" : "abc"); int n = s.length(); boolean[][] pal = new boolean[n][n]; for (int i = 0; i < n; i++) for (int j = i; j < n; j++) { String x = s.substring(i, j + 1); pal[i][j] = (j - i) % 2 == 0 && new StringBuilder(x).reverse().toString().equals(x); }
            long e = 0; for (int i = 0; i < n; i++) for (int j = i; j < n; j++) if (pal[i][j]) for (int a = j + 1; a < n; a++) for (int b = a; b < n; b++) if (pal[a][b]) e = Math.max(e, (long) (j - i + 1) * (b - a + 1));
            same(e, Layer3Problems.lc1960MaximumProductOfTheLengthOfTwoPalindromicSubstrings(s), s);
        }
    }

    // 1969 Minimum Non-Zero Product of the Array Elements: the closed form with BigInteger, and the known small answers
    static void p1969() {
        same(1L, Layer3Problems.lc1969MinimumNonZeroProductOfTheArrayElements(1), 1); same(6L, Layer3Problems.lc1969MinimumNonZeroProductOfTheArrayElements(2), 2); same(1512L, Layer3Problems.lc1969MinimumNonZeroProductOfTheArrayElements(3), 3);
        java.math.BigInteger M = java.math.BigInteger.valueOf(1000000007L), two = java.math.BigInteger.valueOf(2);
        for (int p = 1; p <= 60; p++) { java.math.BigInteger top = two.pow(p).subtract(java.math.BigInteger.ONE); java.math.BigInteger e = top.mod(M).multiply(top.subtract(java.math.BigInteger.ONE).mod(M).modPow(two.pow(p - 1).subtract(java.math.BigInteger.ONE), M)).mod(M); same(e.longValue(), Layer3Problems.lc1969MinimumNonZeroProductOfTheArrayElements(p), p); }
    }

    // 1982 Find Array Given Subset Sums: the values given must make exactly the listed subset sums
    static void p1982() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); int[] v = ia(n, -6, 6); int[] sums = new int[1 << n]; for (int m = 0; m < (1 << n); m++) for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) sums[m] += v[i]; shuffle(sums);
            int[] got = Layer3Problems.lc1982FindArrayGivenSubsetSums(n, copy(sums)); boolean ok = got.length == n;
            if (ok) { int[] gs = new int[1 << n]; for (int m = 0; m < (1 << n); m++) for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) gs[m] += got[i]; ok = Arrays.equals(sorted(gs), sorted(copy(sums))); }
            check(ok, "subset sums match", v, got);
        }
    }

    // 1986 Minimum Number of Work Sessions: try every session for every task, one more session at a time
    static boolean fill1986(int[] a, int i, int[] room) { if (i == a.length) return true; Set<Integer> tried = new HashSet<>(); for (int s = 0; s < room.length; s++) if (room[s] >= a[i] && tried.add(room[s])) { room[s] -= a[i]; boolean ok = fill1986(a, i + 1, room); room[s] += a[i]; if (ok) return true; } return false; }
    static void p1986() { for (int t = 0; t < 300; t++) { int st = ri(5, 15); int[] a = ia(ri(1, 10), 1, st); long e = 0; for (int s = 1; s <= a.length; s++) { int[] room = new int[s]; Arrays.fill(room, st); if (fill1986(a, 0, room)) { e = s; break; } } same(e, Layer3Problems.lc1986MinimumNumberOfWorkSessionsToFinishTheTasks(copy(a), st), a, st); } }

    // 1994 The Number of Good Subsets: every subset, its product checked for repeated primes
    static void p1994() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(1, 13), 1, 30); long e = 0;
            for (int m = 1; m < (1 << a.length); m++) { long prod = 1; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) prod *= a[i]; if (prod == 1) continue; boolean ok = true; for (long p = 2; p <= 29; p++) if (prod % (p * p) == 0) ok = false; if (ok) e++; }
            same(e % 1000000007L, Layer3Problems.lc1994TheNumberOfGoodSubsets(copy(a)), a);
        }
    }

    // 1995 Count Special Quadruplets: every quadruple
    static void p1995() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(4, 14), 1, 10); long e = 0; int n = a.length; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) for (int l = k + 1; l < n; l++) if (a[i] + a[j] + a[k] == a[l]) e++; same(e, Layer3Problems.lc1995CountSpecialQuadruplets(copy(a)), a); } }

    // 2001 Number of Pairs of Interchangeable Rectangles: every pair, ratios compared by cross multiplication
    static void p2001() { for (int t = 0; t < 300; t++) { int[][] r = grid(ri(1, 14), 2, 1, t % 2 == 0 ? 6 : 100000); long e = 0; for (int i = 0; i < r.length; i++) for (int j = i + 1; j < r.length; j++) if ((long) r[i][0] * r[j][1] == (long) r[j][0] * r[i][1]) e++; same(e, Layer3Problems.lc2001NumberOfPairsOfInterchangeableRectangles(copy(r)), r); } }

    // 2002 Maximum Product of the Length of Two Palindromic Subsequences: every pair of disjoint picks
    static void p2002() { for (int t = 0; t < 150; t++) { String s = rs(ri(2, 10), "abc"); int n = s.length(); int[] pl = new int[1 << n]; for (int m = 1; m < (1 << n); m++) { StringBuilder b = new StringBuilder(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) b.append(s.charAt(i)); if (b.toString().equals(new StringBuilder(b).reverse().toString())) pl[m] = b.length(); } long e = 0; for (int a = 1; a < (1 << n); a++) for (int b = 1; b < (1 << n); b++) if ((a & b) == 0) e = Math.max(e, (long) pl[a] * pl[b]); same(e, Layer3Problems.lc2002MaximumProductOfTheLengthOfTwoPalindromicSubsequences(s), s); } }

    // 2007 Find Original Array From Doubled Array: any answer must double back to the given row; empty only when no pairing works
    static boolean pair2007(List<Integer> a) { if (a.isEmpty()) return true; int x = a.get(0); for (int j = 1; j < a.size(); j++) if (a.get(j) == 2 * x || x == 2 * a.get(j)) { List<Integer> r = new ArrayList<>(a); r.remove(j); r.remove(0); if (pair2007(r)) return true; } return false; }
    static void p2007() {
        for (int t = 0; t < 300; t++) {
            int[] c = ia(ri(1, 8), 0, 8); if (t % 2 == 0) { c = ia(2 * ri(1, 4), 0, 6); for (int i = 0; i + 1 < c.length; i += 2) c[i + 1] = 2 * c[i]; shuffle(c); }
            boolean can = c.length % 2 == 0 && pair2007(list(c)); int[] got = Layer3Problems.lc2007FindOriginalArrayFromDoubledArray(copy(c));
            if (!can) same(0, got.length, "no original", c); else { List<Integer> both = new ArrayList<>(); for (int x : got) { both.add(x); both.add(2 * x); } same(sorted(list(c)), sorted(both), "doubles back", c, got); }
        }
    }

    // 2014 Longest Subsequence Repeated k Times: every subsequence as a candidate, longest then largest
    static void p2014() {
        for (int t = 0; t < 150; t++) {
            int k = ri(2, 4); String s = rs(ri(1, Math.min(12, 8 * k - 1)), "abc"); String e = "";
            for (int m = 1; m < (1 << s.length()); m++) { StringBuilder b = new StringBuilder(); for (int i = 0; i < s.length(); i++) if ((m >> i & 1) == 1) b.append(s.charAt(i)); String c = b.toString(); if (c.length() < e.length() || (c.length() == e.length() && c.compareTo(e) <= 0)) continue; if (sub792(c.repeat(k), s)) e = c; }
            same(e, Layer3Problems.lc2014LongestSubsequenceRepeatedKTimes(s, k), s, k);
        }
    }

    // 2017 Grid Game: the first robot tries each turning column; the second robot then tries each of its own
    static void p2017() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[][] g = grid(2, n, 1, t % 2 == 0 ? 10 : 100000); long e = Long.MAX_VALUE;
            for (int d = 0; d < n; d++) { int[][] h = copy(g); for (int c = 0; c <= d; c++) h[0][c] = 0; for (int c = d; c < n; c++) h[1][c] = 0; long b = 0; for (int d2 = 0; d2 < n; d2++) { long s = 0; for (int c = 0; c <= d2; c++) s += h[0][c]; for (int c = d2; c < n; c++) s += h[1][c]; b = Math.max(b, s); } e = Math.min(e, b); }
            same(e, Layer3Problems.lc2017GridGame(copy(g)), g);
        }
    }

    // 2029 Stone Game IX: play the game out with every move, remembering states
    static Map<String, Boolean> memo2029 = new HashMap<>();
    static boolean win2029(int c0, int c1, int c2, int sum, boolean alice) {          // true when Alice wins from here
        if (c0 + c1 + c2 == 0) return false; String key = c0 + "," + c1 + "," + c2 + "," + sum + "," + alice; Boolean m = memo2029.get(key); if (m != null) return m;
        boolean moverWins = false; boolean any = false; int[] c = {c0, c1, c2};
        for (int r = 0; r < 3; r++) if (c[r] > 0) { int ns = (sum + r) % 3; if (ns == 0) continue; any = true; c[r]--; boolean aliceWins = win2029(c[0], c[1], c[2], ns, !alice); c[r]++; if (aliceWins == alice) moverWins = true; }
        boolean res = any ? (moverWins == alice) : !alice;   // a player with only losing moves loses
        memo2029.put(key, res); return res;
    }
    static void p2029() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 20); int[] c = new int[3]; for (int x : a) c[x % 3]++; same(win2029(c[0], c[1], c[2], 0, true), Layer3Problems.lc2029StoneGameIX(copy(a)), a); } }

    // 2032 Two Out of Three: sets for each row
    static void p2032() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 6), 1, 8), b = ia(ri(1, 6), 1, 8), c = ia(ri(1, 6), 1, 8); List<Integer> e = new ArrayList<>(); for (int v = 1; v <= 8; v++) { int k = (list(a).contains(v) ? 1 : 0) + (list(b).contains(v) ? 1 : 0) + (list(c).contains(v) ? 1 : 0); if (k >= 2) e.add(v); } same(e, Layer3Problems.lc2032TwoOutOfThree(copy(a), copy(b), copy(c)), a, b, c); } }

    // 2034 Stock Price Fluctuation: a plain map from time to price, scanned on each ask
    static void p2034() {
        for (int t = 0; t < 200; t++) {
            Layer3Problems.lc2034StockPrice sp = new Layer3Problems.lc2034StockPrice(); Map<Integer, Integer> m = new HashMap<>();
            for (int step = 0; step < 40; step++) { if (m.isEmpty() || rb()) { int ts = ri(1, 8), p = ri(1, 20); sp.update(ts, p); m.put(ts, p); } else { int op = ri(0, 2); int e = op == 0 ? m.get(Collections.max(m.keySet())) : op == 1 ? Collections.max(m.values()) : Collections.min(m.values()); int got = op == 0 ? sp.current() : op == 1 ? sp.maximum() : sp.minimum(); same(e, got, op, m); } }
        }
    }

    // 2048 Next Greater Numerically Balanced Number: count digits with a string for each number upward, with known answers
    static boolean bal2048(int x) { String s = "" + x; for (char c : s.toCharArray()) { int d = c - '0', k = 0; for (char e : s.toCharArray()) if (e == c) k++; if (k != d) return false; } return true; }
    static void p2048() {
        for (int t = 0; t < 200; t++) { int n = t < 30 ? t : ri(0, 5000); int e = n + 1; while (!bal2048(e)) e++; same(e, Layer3Problems.lc2048NextGreaterNumericallyBalancedNumber(n), n); }
        same(1224444, Layer3Problems.lc2048NextGreaterNumericallyBalancedNumber(1000000), "1000000");
    }

    // 2049 Count Nodes With the Highest Score: remove each node and measure the parts by search
    static void p2049() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[] par = new int[n]; par[0] = -1; int[] kids = new int[n]; for (int i = 1; i < n; i++) { int p; do p = ri(0, i - 1); while (kids[p] == 2); par[i] = p; kids[p]++; }
            long best = -1; int cnt = 0;
            for (int rm = 0; rm < n; rm++) { int[] comp = new int[n]; Arrays.fill(comp, -1); long score = 1; for (int s = 0; s < n; s++) if (s != rm && comp[s] < 0) { int size = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); comp[s] = s; while (!q.isEmpty()) { int u = q.poll(); size++; for (int v = 0; v < n; v++) if (v != rm && comp[v] < 0 && (par[v] == u || par[u] == v)) { comp[v] = s; q.add(v); } } score *= size; } if (score > best) { best = score; cnt = 1; } else if (score == best) cnt++; }
            same(cnt, Layer3Problems.lc2049CountNodesWithTheHighestScore(copy(par)), par);
        }
    }

    // 2054 Two Best Non-Overlapping Events: every single event and every pair that do not touch
    static void p2054() { for (int t = 0; t < 300; t++) { int[][] ev = new int[ri(1, 10)][]; for (int i = 0; i < ev.length; i++) { int s = ri(1, 20); ev[i] = new int[]{s, ri(s, 22), ri(1, 50)}; } long e = 0; for (int i = 0; i < ev.length; i++) { e = Math.max(e, ev[i][2]); for (int j = 0; j < ev.length; j++) if (ev[i][1] < ev[j][0]) e = Math.max(e, ev[i][2] + ev[j][2]); } same(e, Layer3Problems.lc2054TwoBestNonOverlappingEvents(copy(ev)), ev); } }

    // 2055 Plates Between Candles: for each range find the outer candles and count between them
    static void p2055() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 14), "*|*"); int[][] q = new int[ri(1, 6)][]; int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { int l = ri(0, s.length() - 1), r = ri(l, s.length() - 1); q[i] = new int[]{l, r}; int a = s.indexOf('|', l), b = s.lastIndexOf('|', r); if (a >= 0 && b >= 0 && a < b) for (int x = a; x <= b; x++) if (s.charAt(x) == '*') e[i]++; } same(e, Layer3Problems.lc2055PlatesBetweenCandles(s, copy(q)), s, q); } }

    // 2081 Sum of k-Mirror Numbers: count upward, checking both bases with strings
    static void p2081() {
        for (int k = 2; k <= 9; k++) for (int n = 1; n <= 8; n++) { long sum = 0; int found = 0; for (long x = 1; found < n; x++) { String a = Long.toString(x), b = Long.toString(x, k); if (a.equals(new StringBuilder(a).reverse().toString()) && b.equals(new StringBuilder(b).reverse().toString())) { sum += x; found++; } } same(sum, Layer3Problems.lc2081SumOfKMirrorNumbers(k, n), k, n); }
        same(20379000L, Layer3Problems.lc2081SumOfKMirrorNumbers(7, 17), "k 7, n 17");
    }

    // 2094 Finding 3-Digit Even Numbers: every choice of three different places
    static void p2094() { for (int t = 0; t < 200; t++) { int[] d = ia(ri(3, 8), 0, 9); TreeSet<Integer> e = new TreeSet<>(); for (int i = 0; i < d.length; i++) for (int j = 0; j < d.length; j++) for (int k = 0; k < d.length; k++) if (i != j && j != k && i != k && d[i] != 0 && d[k] % 2 == 0) e.add(d[i] * 100 + d[j] * 10 + d[k]); same(new ArrayList<>(e), Layer3Problems.lc2094Finding3DigitEvenNumbers(copy(d)), d); } }

    // 2122 Recover the Original Array: the answer, with its k, must give back the shuffled row
    static void p2122() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), k = ri(1, 5); int[] o = ia(n, 1, 20); int[] nums = new int[2 * n]; for (int i = 0; i < n; i++) { nums[2 * i] = o[i] - k; nums[2 * i + 1] = o[i] + k; } shuffle(nums);
            int[] got = Layer3Problems.lc2122RecoverTheOriginalArray(copy(nums)); boolean ok = false;
            if (got.length == n) for (int kk = 1; kk <= 40 && !ok; kk++) { List<Integer> b = new ArrayList<>(); for (int x : got) { b.add(x - kk); b.add(x + kk); } if (sorted(b).equals(sorted(list(nums)))) ok = true; }
            check(ok, "gives back the row", nums, got);
        }
    }

    // 2130 Maximum Twin Sum of a Linked List: pair the values from both ends
    static void p2130() { for (int t = 0; t < 300; t++) { int[] a = ia(2 * ri(1, 7), 1, 100); long e = 0; for (int i = 0; i < a.length / 2; i++) e = Math.max(e, a[i] + a[a.length - 1 - i]); same(e, Layer3Problems.lc2130MaximumTwinSumOfALinkedList(node(a)), a); } }

    // ---- chunk 28: 25 problems, Layer3Problems.java from line 9719 (problem 2145) to problem 2434
    // 2145 Count the Hidden Sequences: try every first value and walk the row
    static void p2145() { for (int t = 0; t < 300; t++) { int[] d = ia(ri(1, 8), -4, 4); int lo = ri(-10, 5), hi = lo + ri(0, 15); long e = 0; for (int s = lo; s <= hi; s++) { long x = s; boolean ok = true; for (int v : d) { x += v; if (x < lo || x > hi) ok = false; } if (ok) e++; } same(e, Layer3Problems.lc2145CountTheHiddenSequences(copy(d), lo, hi), d, lo, hi); } }

    // 2157 Groups of Strings: link every pair of words by the three rules on letter sets, then search
    static void p2157() {
        for (int t = 0; t < 200; t++) {
            String[] w = new String[ri(1, 8)]; for (int i = 0; i < w.length; i++) { List<Character> l = new ArrayList<>(Arrays.asList('a', 'b', 'c', 'd', 'e')); Collections.shuffle(l, rnd); StringBuilder b = new StringBuilder(); for (int k = 0; k < ri(1, 3); k++) b.append(l.get(k)); w[i] = b.toString(); }
            int n = w.length; int[] m = new int[n]; for (int i = 0; i < n; i++) for (char c : w[i].toCharArray()) m[i] |= 1 << (c - 'a');
            int[] comp = new int[n]; Arrays.fill(comp, -1); int groups = 0, largest = 0;
            for (int s = 0; s < n; s++) if (comp[s] < 0) { groups++; int size = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); comp[s] = s; while (!q.isEmpty()) { int u = q.poll(); size++; for (int v = 0; v < n; v++) if (comp[v] < 0) { int x = m[u] ^ m[v]; boolean link = Integer.bitCount(x) == 1 || (Integer.bitCount(m[u]) == Integer.bitCount(m[v]) && Integer.bitCount(x) <= 2); if (link) { comp[v] = s; q.add(v); } } } largest = Math.max(largest, size); }
            same(new int[]{groups, largest}, Layer3Problems.lc2157GroupsOfStrings(w.clone()), w);
        }
    }

    // 2163 Minimum Difference in Sums After Removal of Elements: every choice of n values to remove
    static void p2163() { for (int t = 0; t < 200; t++) { int n = ri(1, 3); int[] a = ia(3 * n, 1, 20); long e = Long.MAX_VALUE; for (int m = 0; m < (1 << (3 * n)); m++) { if (Integer.bitCount(m) != n) continue; List<Integer> k = new ArrayList<>(); for (int i = 0; i < 3 * n; i++) if ((m >> i & 1) == 0) k.add(a[i]); long s1 = 0, s2 = 0; for (int i = 0; i < n; i++) { s1 += k.get(i); s2 += k.get(n + i); } e = Math.min(e, s1 - s2); } same(e, Layer3Problems.lc2163MinimumDifferenceInSumsAfterRemovalOfElements(copy(a)), a); } }

    // 2196 Create Binary Tree From Descriptions: describe a random tree in shuffled triples and expect the same tree back
    static void p2196() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[] vals = distinct(n, 1, 100); Layer2.TreeNode[] nd = new Layer2.TreeNode[n]; for (int i = 0; i < n; i++) nd[i] = new Layer2.TreeNode(vals[i]); List<int[]> desc = new ArrayList<>();
            for (int i = 1; i < n; i++) { while (true) { int p = ri(0, i - 1); boolean left = rb(); if (left && nd[p].left == null) { nd[p].left = nd[i]; desc.add(new int[]{vals[p], vals[i], 1}); break; } if (!left && nd[p].right == null) { nd[p].right = nd[i]; desc.add(new int[]{vals[p], vals[i], 0}); break; } } }
            Collections.shuffle(desc, rnd); int[][] d = desc.toArray(new int[0][]);
            same(levels(nd[0]), levels(Layer3Problems.lc2196CreateBinaryTreeFromDescriptions(copy(d))), d);
        }
    }

    // 2222 Number of Ways to Select Buildings: every triple
    static void p2222() { for (int t = 0; t < 300; t++) { String s = rs(ri(3, 16), "01"); long e = 0; int n = s.length(); for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) if (s.charAt(i) != s.charAt(j) && s.charAt(j) != s.charAt(k)) e++; same(e, Layer3Problems.lc2222NumberOfWaysToSelectBuildings(s), s); } }

    // 2234 Maximum Total Beauty of the Gardens: every way to hand out at most the new flowers
    static long beauty2234(int[] a, int i, long left, int target, int full, int partial) {
        if (i == a.length) { long fullCnt = 0, mn = Long.MAX_VALUE; for (int x : a) if (x >= target) fullCnt++; else mn = Math.min(mn, x); return fullCnt * full + (mn == Long.MAX_VALUE ? 0 : mn * partial); }
        long b = 0; for (int add = 0; add <= left; add++) { a[i] += add; b = Math.max(b, beauty2234(a, i + 1, left - add, target, full, partial)); a[i] -= add; } return b;
    }
    static void p2234() { for (int t = 0; t < 300; t++) { int[] f = ia(ri(1, 4), 0, 6); int nf = ri(0, 6), target = ri(1, 6), full = ri(1, 10), partial = ri(1, 10); same(beauty2234(copy(f), 0, nf, target, full, partial), Layer3Problems.lc2234MaximumTotalBeautyOfTheGardens(copy(f), nf, target, full, partial), f, nf, target, full, partial); } }

    // 2244 Minimum Rounds to Complete All Tasks: for each count, every mix of twos and threes
    static void p2244() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, 4); Map<Integer, Integer> f = new HashMap<>(); for (int x : a) f.merge(x, 1, Integer::sum); long e = 0; for (int c : f.values()) { long best = -1; for (int th = 0; 3 * th <= c; th++) if ((c - 3 * th) % 2 == 0) { long r = th + (c - 3 * th) / 2; if (best < 0 || r < best) best = r; } if (best < 0) { e = -1; break; } e += best; } same(e, Layer3Problems.lc2244MinimumRoundsToCompleteAllTasks(copy(a)), a); } }

    // 2250 Count Number of Rectangles Containing Each Point: test every rectangle for every point
    static void p2250() { for (int t = 0; t < 300; t++) { int[][] r = new int[ri(1, 10)][]; for (int i = 0; i < r.length; i++) r[i] = new int[]{ri(1, 30), ri(1, 100)}; int[][] p = new int[ri(1, 6)][]; for (int i = 0; i < p.length; i++) p[i] = new int[]{ri(1, 30), ri(1, 100)}; int[] e = new int[p.length]; for (int i = 0; i < p.length; i++) for (int[] x : r) if (p[i][0] <= x[0] && p[i][1] <= x[1]) e[i]++; same(e, Layer3Problems.lc2250CountNumberOfRectanglesContainingEachPoint(copy(r), copy(p)), r, p); } }

    // 2251 Number of Flowers in Full Bloom: test every flower for every person
    static void p2251() { for (int t = 0; t < 300; t++) { int[][] f = new int[ri(1, 10)][]; for (int i = 0; i < f.length; i++) { int s = ri(1, 20); f[i] = new int[]{s, ri(s, 25)}; } int[] p = ia(ri(1, 6), 1, 26); int[] e = new int[p.length]; for (int i = 0; i < p.length; i++) for (int[] x : f) if (x[0] <= p[i] && p[i] <= x[1]) e[i]++; same(e, Layer3Problems.lc2251NumberOfFlowersInFullBloom(copy(f), copy(p)), f, p); } }

    // 2276 Count Integers in Intervals: a set of every covered number
    static void p2276() { for (int t = 0; t < 200; t++) { Layer3Problems.lc2276CountIntervals c = new Layer3Problems.lc2276CountIntervals(); Set<Integer> s = new HashSet<>(); for (int step = 0; step < 20; step++) { if (rb()) { int l = ri(1, 40), r = ri(l, Math.min(50, l + 10)); c.add(l, r); for (int x = l; x <= r; x++) s.add(x); } else same((long) s.size(), c.count(), "count"); } } }

    // 2286 Booking Concert Tickets in Groups: a plain count of taken seats per row
    static void p2286() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 5), m = ri(1, 8); Layer3Problems.lc2286BookMyShow b = new Layer3Problems.lc2286BookMyShow(n, m); int[] used = new int[n];
            for (int step = 0; step < 20; step++) {
                int k = ri(1, m + 2), maxRow = ri(0, n - 1);
                if (rb()) { int[] e = new int[0]; for (int r = 0; r <= maxRow; r++) if (m - used[r] >= k) { e = new int[]{r, used[r]}; used[r] += k; break; } same(e, b.gather(k, maxRow), "gather", k, maxRow); }
                else { long free = 0; for (int r = 0; r <= maxRow; r++) free += m - used[r]; boolean e = free >= k; if (e) { int left = k; for (int r = 0; r <= maxRow && left > 0; r++) { int take = Math.min(left, m - used[r]); used[r] += take; left -= take; } } same(e, b.scatter(k, maxRow), "scatter", k, maxRow); }
            }
        }
    }

    // 2287 Rearrange Characters to Make Target String: take copies one at a time until the letters run out
    static void p2287() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 20), "abcd"), tg = rs(ri(1, 4), "abc"); StringBuilder left = new StringBuilder(s); long e = 0; outer: while (true) { for (char c : tg.toCharArray()) { int at = left.indexOf("" + c); if (at < 0) break outer; left.deleteCharAt(at); } e++; } same(e, Layer3Problems.lc2287RearrangeCharactersToMakeTargetString(s, tg), s, tg); } }

    // 2289 Steps to Make Array Non-decreasing: play out the rounds of deletions
    static void p2289() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 1, 8); List<Integer> l = list(a); int e = 0; while (true) { List<Integer> nx = new ArrayList<>(); nx.add(l.get(0)); for (int i = 1; i < l.size(); i++) if (l.get(i) >= l.get(i - 1)) nx.add(l.get(i)); if (nx.size() == l.size()) break; l = nx; e++; } same(e, Layer3Problems.lc2289StepsToMakeArrayNonDecreasing(copy(a)), a); } }

    // 2305 Fair Distribution of Cookies: every way to give each bag to a child
    static void p2305() { for (int t = 0; t < 200; t++) { int[] c = ia(ri(2, 7), 1, 20); int k = ri(2, c.length); long e = Long.MAX_VALUE; int total = 1; for (int i = 0; i < c.length; i++) total *= k; for (int x = 0; x < total; x++) { long[] s = new long[k]; int xx = x; for (int v : c) { s[xx % k] += v; xx /= k; } long mx = 0; for (long y : s) mx = Math.max(mx, y); e = Math.min(e, mx); } same(e, Layer3Problems.lc2305FairDistributionOfCookies(copy(c), k), c, k); } }

    // 2322 Minimum Score After Removals on a Tree: cut every pair of edges and XOR each part found by search
    static void p2322() {
        for (int t = 0; t < 200; t++) {
            int n = ri(3, 9); int[] v = ia(n, 1, 30); int[][] ed = treeEdges(n); int best = Integer.MAX_VALUE;
            for (int a = 0; a < ed.length; a++) for (int b = a + 1; b < ed.length; b++) { int[] comp = new int[n]; Arrays.fill(comp, -1); List<Integer> xs = new ArrayList<>(); for (int s = 0; s < n; s++) if (comp[s] < 0) { int x = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); comp[s] = s; while (!q.isEmpty()) { int u = q.poll(); x ^= v[u]; for (int i = 0; i < ed.length; i++) if (i != a && i != b) { int w = ed[i][0] == u ? ed[i][1] : ed[i][1] == u ? ed[i][0] : -1; if (w >= 0 && comp[w] < 0) { comp[w] = s; q.add(w); } } } xs.add(x); } best = Math.min(best, Collections.max(xs) - Collections.min(xs)); }
            same(best, Layer3Problems.lc2322MinimumScoreAfterRemovalsOnATree(copy(v), copy(ed)), v, ed);
        }
    }

    // 2327 Number of People Aware of a Secret: keep every person's learning day and play the days out
    static void p2327() {
        for (int n = 2; n <= 18; n++) for (int f = 2; f <= 8; f++) for (int d = 1; d < f; d++) {
            List<Integer> learned = new ArrayList<>(); learned.add(1);
            for (int day = 2; day <= n; day++) { int tell = 0; for (int x : learned) if (day - x >= d && day - x < f) tell++; for (int i = 0; i < tell; i++) learned.add(day); }
            long e = 0; for (int x : learned) if (n - x < f) e++;
            same(e % 1000000007L, Layer3Problems.lc2327NumberOfPeopleAwareOfASecret(n, d, f), n, d, f);
        }
    }

    // 2332 The Latest Time to Catch a Bus: try every free arrival time and run the buses
    static void p2332() {
        for (int t = 0; t < 300; t++) {
            int[] b = distinct(ri(1, 4), 2, 20), p = distinct(ri(1, 8), 2, 20); int cap = ri(1, 3); int e = -1;
            Set<Integer> taken = new HashSet<>(list(p));
            for (int x = 1; x <= 20; x++) { if (taken.contains(x)) continue; List<Integer> all = new ArrayList<>(list(p)); all.add(x); Collections.sort(all); int[] bs = sorted(b.clone()); int j = 0; boolean got = false; for (int bus : bs) { int on = 0; while (j < all.size() && all.get(j) <= bus && on < cap) { if (all.get(j) == x) got = true; j++; on++; } } if (got) e = x; }
            same(e, Layer3Problems.lc2332TheLatestTimeToCatchABus(copy(b), copy(p), cap), b, p, cap);
        }
    }

    // 2341 Maximum Number of Pairs in Array: remove equal pairs one by one
    static void p2341() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 0, 5); List<Integer> l = list(a); int pairs = 0; boolean moved = true; while (moved) { moved = false; for (int i = 0; i < l.size() && !moved; i++) for (int j = i + 1; j < l.size(); j++) if (l.get(i).equals(l.get(j))) { l.remove(j); l.remove(i); pairs++; moved = true; break; } } same(new int[]{pairs, l.size()}, Layer3Problems.lc2341MaximumNumberOfPairsInArray(copy(a)), a); } }

    // 2349 Design a Number Container System: a plain map from index to number, scanned on each find
    static void p2349() { for (int t = 0; t < 200; t++) { Layer3Problems.lc2349NumberContainers c = new Layer3Problems.lc2349NumberContainers(); Map<Integer, Integer> m = new HashMap<>(); for (int s = 0; s < 30; s++) { if (rb()) { int i = ri(1, 8), x = ri(1, 4); c.change(i, x); m.put(i, x); } else { int x = ri(1, 5); int e = -1; for (int i : new TreeSet<>(m.keySet())) if (m.get(i) == x) { e = i; break; } same(e, c.find(x), "find", x, m); } } } }

    // 2353 Design a Food Rating System: scan all foods of the cuisine on each ask
    static void p2353() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 6); String[] f = new String[n], cu = new String[n]; int[] r = ia(n, 1, 5); for (int i = 0; i < n; i++) { f[i] = "f" + (char) ('a' + i) + rs(ri(0, 2), "xy"); cu[i] = "c" + ri(0, 1); }
            Layer3Problems.lc2353FoodRatings fr = new Layer3Problems.lc2353FoodRatings(f.clone(), cu.clone(), copy(r));
            for (int s = 0; s < 20; s++) { if (rb()) { int i = ri(0, n - 1), nr = ri(1, 5); fr.changeRating(f[i], nr); r[i] = nr; } else { String c = cu[ri(0, n - 1)]; String e = null; int er = -1; for (int i = 0; i < n; i++) if (cu[i].equals(c) && (r[i] > er || (r[i] == er && f[i].compareTo(e) < 0))) { e = f[i]; er = r[i]; } same(e, fr.highestRated(c), c, f, r); } }
        }
    }

    // 2354 Number of Excellent Pairs: every ordered pair of distinct values
    static void p2354() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 64); int k = ri(1, 12); Set<Integer> s = new HashSet<>(list(a)); long e = 0; for (int x : s) for (int y : s) if (Integer.bitCount(x | y) + Integer.bitCount(x & y) >= k) e++; same(e, Layer3Problems.lc2354NumberOfExcellentPairs(copy(a), k), a, k); } }

    // 2365 Task Scheduler II: step day by day, waiting when needed
    static void p2365() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 3); int sp = ri(1, 4); Map<Integer, Long> last = new HashMap<>(); long day = 0; for (int x : a) { day++; while (last.containsKey(x) && day - last.get(x) <= sp) day++; last.put(x, day); } same(day, Layer3Problems.lc2365TaskSchedulerII(copy(a), sp), a, sp); } }

    // 2409 Count Days Spent Together: walk the calendar of a non-leap year day by day
    static void p2409() {
        for (int t = 0; t < 300; t++) {
            java.time.LocalDate base = java.time.LocalDate.of(2023, 1, 1); String[] d = new String[4]; int[] doy = new int[4];
            for (int i = 0; i < 4; i += 2) { int a = ri(0, 364), b = ri(a, 364); doy[i] = a; doy[i + 1] = b; }
            for (int i = 0; i < 4; i++) { java.time.LocalDate x = base.plusDays(doy[i]); d[i] = String.format("%02d-%02d", x.getMonthValue(), x.getDayOfMonth()); }
            long e = 0; for (int x = 0; x < 365; x++) if (x >= doy[0] && x <= doy[1] && x >= doy[2] && x <= doy[3]) e++;
            same(e, Layer3Problems.lc2409CountDaysSpentTogether(d[0], d[1], d[2], d[3]), (Object[]) d);
        }
    }

    // 2423 Remove Letter To Equalize Frequency: delete each place in turn and count
    static void p2423() { for (int t = 0; t < 400; t++) { String w = rs(ri(2, 10), "abc"); boolean e = false; for (int i = 0; i < w.length(); i++) { String x = w.substring(0, i) + w.substring(i + 1); Map<Character, Integer> f = new HashMap<>(); for (char c : x.toCharArray()) f.merge(c, 1, Integer::sum); if (new HashSet<>(f.values()).size() <= 1) e = true; } same(e, Layer3Problems.lc2423RemoveLetterToEqualizeFrequency(w), w); } }

    // 2434 Using a Robot to Print the Lexicographically Smallest String: every sequence of push and write
    static void robot2434(String s, int i, StringBuilder stack, StringBuilder out, String[] best) {
        if (i == s.length() && stack.length() == 0) { String o = out.toString(); if (best[0] == null || o.compareTo(best[0]) < 0) best[0] = o; return; }
        if (i < s.length()) { stack.append(s.charAt(i)); robot2434(s, i + 1, stack, out, best); stack.deleteCharAt(stack.length() - 1); }
        if (stack.length() > 0) { char c = stack.charAt(stack.length() - 1); stack.deleteCharAt(stack.length() - 1); out.append(c); robot2434(s, i, stack, out, best); out.deleteCharAt(out.length() - 1); stack.append(c); }
    }
    static void p2434() { for (int t = 0; t < 200; t++) { String s = rs(ri(1, 8), "abc"); String[] b = {null}; robot2434(s, 0, new StringBuilder(), new StringBuilder(), b); same(b[0], Layer3Problems.lc2434UsingARobotToPrintTheLexicographicallySmallestString(s), s); } }

    // ---- chunk 29: 25 problems, Layer3Problems.java from line 10186 (problem 2451) to problem 2746
    // 2451 Odd String Difference: build words with one odd one out and look for it by comparing difference lists
    static void p2451() {
        for (int t = 0; t < 300; t++) {
            int len = ri(2, 5), n = ri(3, 7); int[] d = ia(len - 1, -2, 2); int odd = ri(0, n - 1); int[] d2 = d.clone(); d2[ri(0, len - 2)] += rb() ? 1 : -1;
            String[] w = new String[n]; for (int i = 0; i < n; i++) { int[] dd = i == odd ? d2 : d; int lo = 0, cur = 0; for (int x : dd) { cur += x; lo = Math.min(lo, cur); } StringBuilder b = new StringBuilder(); int c = ri(-lo, -lo + 5); b.append((char) ('a' + c)); for (int x : dd) { c += x; b.append((char) ('a' + c)); } w[i] = b.toString(); }
            same(w[odd], Layer3Problems.lc2451OddStringDifference(w.clone()), w);
        }
    }

    // 2456 Most Popular Video Creator: total and best video per creator with maps, any order
    static void p2456() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); String[] c = new String[n], id = new String[n]; int[] v = ia(n, 0, 5); for (int i = 0; i < n; i++) { c[i] = "c" + ri(0, 2); id[i] = rs(ri(1, 2), "ab"); }
            Map<String, Long> tot = new HashMap<>(); Map<String, Integer> top = new HashMap<>(); for (int i = 0; i < n; i++) { tot.merge(c[i], (long) v[i], Long::sum); Integer b = top.get(c[i]); if (b == null || v[i] > v[b] || (v[i] == v[b] && id[i].compareTo(id[b]) < 0)) top.put(c[i], i); }
            long best = Collections.max(tot.values()); List<List<String>> e = new ArrayList<>(); for (String k : new TreeSet<>(tot.keySet())) if (tot.get(k) == best) e.add(Arrays.asList(k, id[top.get(k)]));
            List<List<String>> got = new ArrayList<>(Layer3Problems.lc2456MostPopularVideoCreator(c.clone(), id.clone(), copy(v))); got.sort((x, y) -> x.get(0).compareTo(y.get(0)));
            same(e, got, c, id, v);
        }
    }

    // 2458 Height of Binary Tree After Subtree Removal Queries: cut the subtree off for real and measure the height in edges
    static int h2458(Layer2.TreeNode n, int skip) { if (n == null || n.val == skip) return -1; return 1 + Math.max(h2458(n.left, skip), h2458(n.right, skip)); }
    static void p2458() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 14); int[] vals = perm(n); for (int i = 0; i < n; i++) vals[i]++; Layer2.TreeNode[] nd = new Layer2.TreeNode[n]; for (int i = 0; i < n; i++) nd[i] = new Layer2.TreeNode(vals[i]);
            for (int i = 1; i < n; i++) while (true) { int p = ri(0, i - 1); if (rb() && nd[p].left == null) { nd[p].left = nd[i]; break; } if (nd[p].right == null) { nd[p].right = nd[i]; break; } }
            int[] q = new int[ri(1, 5)]; for (int i = 0; i < q.length; i++) q[i] = vals[ri(1, n - 1)]; int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) e[i] = h2458(nd[0], q[i]);
            same(e, Layer3Problems.lc2458HeightOfBinaryTreeAfterSubtreeRemovalQueries(copyTree(nd[0]), copy(q)), levels(nd[0]), q);
        }
    }

    // 2460 Apply Operations to an Array: do the pass, then collect non-zeros and pad with zeros
    static void p2460() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(2, 12), 0, 3), b = a.clone(); for (int i = 0; i + 1 < b.length; i++) if (b[i] == b[i + 1]) { b[i] *= 2; b[i + 1] = 0; } int[] e = new int[b.length]; int k = 0; for (int x : b) if (x != 0) e[k++] = x; same(e, Layer3Problems.lc2460ApplyOperationsToAnArray(copy(a)), a); } }

    // 2461 Maximum Sum of Distinct Subarrays With Length K: every window checked with a set
    static void p2461() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 8); int k = ri(1, a.length); long e = 0; for (int i = 0; i + k <= a.length; i++) { Set<Integer> s = new HashSet<>(); long sum = 0; for (int j = i; j < i + k; j++) { s.add(a[j]); sum += a[j]; } if (s.size() == k) e = Math.max(e, sum); } same(e, Layer3Problems.lc2461MaximumSumOfDistinctSubarraysWithLengthK(copy(a), k), a, k); } }

    // 2463 Minimum Total Distance Traveled: every factory for every robot, within the limits
    static void p2463() {
        for (int t = 0; t < 200; t++) {
            int nr = ri(1, 6), nf = ri(1, 3); int[] r = distinct(nr, -10, 10); int[][] f = new int[nf][]; int[] fp = distinct(nf, -10, 10); int cap = 0; for (int i = 0; i < nf; i++) { f[i] = new int[]{fp[i], ri(0, 3)}; cap += f[i][1]; } if (cap < nr) f[0][1] += nr - cap;
            long e = Long.MAX_VALUE; int total = 1; for (int i = 0; i < nr; i++) total *= nf;
            for (int c = 0; c < total; c++) { int[] used = new int[nf]; long s = 0; int cc = c; boolean ok = true; for (int i = 0; i < nr; i++) { int j = cc % nf; cc /= nf; if (++used[j] > f[j][1]) ok = false; s += Math.abs(r[i] - f[j][0]); } if (ok) e = Math.min(e, s); }
            same(e, Layer3Problems.lc2463MinimumTotalDistanceTraveled(list(r), copy(f)), r, f);
        }
    }

    // 2470 Number of Subarrays With LCM Equal to K: every stretch's LCM with BigInteger
    static void p2470() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 12); int k = ri(1, 24); int e = 0; for (int i = 0; i < a.length; i++) { java.math.BigInteger l = java.math.BigInteger.ONE; for (int j = i; j < a.length; j++) { java.math.BigInteger x = java.math.BigInteger.valueOf(a[j]); l = l.multiply(x).divide(l.gcd(x)); if (l.equals(java.math.BigInteger.valueOf(k))) e++; } } same(e, Layer3Problems.lc2470NumberOfSubarraysWithLcmEqualToK(copy(a), k), a, k); } }

    // 2472 Maximum Number of Non-overlapping Palindrome Substrings: from each place, skip it or take any long-enough palindrome starting there
    static void p2472() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), "ab"); int k = ri(1, 4), n = s.length(); int[] f = new int[n + 1];
            for (int i = n - 1; i >= 0; i--) { f[i] = f[i + 1]; for (int j = i + k - 1; j < n; j++) { String x = s.substring(i, j + 1); if (x.equals(new StringBuilder(x).reverse().toString())) f[i] = Math.max(f[i], 1 + f[j + 1]); } }
            same(f[0], Layer3Problems.lc2472MaximumNumberOfNonOverlappingPalindromeSubstrings(s, k), s, k);
        }
    }

    // 2476 Closest Nodes Queries in a Binary Search Tree: scan every value for each query
    static void p2476() { for (int t = 0; t < 300; t++) { int[] v = sorted(distinct(ri(1, 12), 1, 40)); Layer2.TreeNode r = rbst(v, 0, v.length - 1); List<Integer> q = list(ia(ri(1, 5), 0, 42)); List<List<Integer>> e = new ArrayList<>(); for (int x : q) { int lo = -1, hi = -1; for (int y : v) { if (y <= x) lo = Math.max(lo, y); if (y >= x && (hi < 0 || y < hi)) hi = y; } e.add(Arrays.asList(lo, hi)); } same(e, Layer3Problems.lc2476ClosestNodesQueriesInABinarySearchTree(r, q), v, q); } }

    // 2500 Delete Greatest Value in Each Row: play out the rounds with lists
    static void p2500() { for (int t = 0; t < 300; t++) { int[][] g = grid(ri(1, 5), ri(1, 5), 1, 20); List<List<Integer>> rows = new ArrayList<>(); for (int[] r : g) rows.add(list(r)); long e = 0; while (!rows.get(0).isEmpty()) { int mx = 0; for (List<Integer> r : rows) { int m = Collections.max(r); r.remove((Integer) m); mx = Math.max(mx, m); } e += mx; } same(e, Layer3Problems.lc2500DeleteGreatestValueInEachRow(copy(g)), g); } }

    // 2503 Maximum Number of Points From Grid Queries: a fresh flood from the corner for each query
    static void p2503() {
        for (int t = 0; t < 200; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 1, 10); int[] q = ia(ri(1, 5), 1, 12); int[] e = new int[q.length];
            for (int i = 0; i < q.length; i++) { if (g[0][0] >= q[i]) continue; boolean[][] seen = new boolean[R][C]; ArrayDeque<int[]> d = new ArrayDeque<>(); d.add(new int[]{0, 0}); seen[0][0] = true; while (!d.isEmpty()) { int[] c = d.poll(); e[i]++; for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int r = c[0] + m[0], cc = c[1] + m[1]; if (r >= 0 && r < R && cc >= 0 && cc < C && !seen[r][cc] && g[r][cc] < q[i]) { seen[r][cc] = true; d.add(new int[]{r, cc}); } } } }
            same(e, Layer3Problems.lc2503MaximumNumberOfPointsFromGridQueries(copy(g), copy(q)), g, q);
        }
    }

    // 2506 Count Pairs Of Similar Strings: every pair, letter sets compared
    static void p2506() { for (int t = 0; t < 300; t++) { String[] w = new String[ri(1, 10)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 5), "abc"); long e = 0; for (int i = 0; i < w.length; i++) for (int j = i + 1; j < w.length; j++) { Set<Character> a = new HashSet<>(), b = new HashSet<>(); for (char c : w[i].toCharArray()) a.add(c); for (char c : w[j].toCharArray()) b.add(c); if (a.equals(b)) e++; } same(e, Layer3Problems.lc2506CountPairsOfSimilarStrings(w.clone()), w); } }

    // 2561 Rearranging Fruits: cheapest-cost search over the two baskets, each swap costing the smaller fruit
    static void p2561() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 4); int[] a = ia(n, 1, 4), b = ia(n, 1, 4); long e = -1;
            Map<String, Long> dist = new HashMap<>(); PriorityQueue<Object[]> pq = new PriorityQueue<>((x, y) -> Long.compare((Long) x[0], (Long) y[0])); String s0 = Arrays.toString(sorted(a.clone())) + "|" + Arrays.toString(sorted(b.clone())); pq.add(new Object[]{0L, sorted(a.clone()), sorted(b.clone())}); dist.put(s0, 0L);
            while (!pq.isEmpty()) { Object[] cur = pq.poll(); long dd = (Long) cur[0]; int[] x = (int[]) cur[1], y = (int[]) cur[2]; if (dd > dist.get(Arrays.toString(x) + "|" + Arrays.toString(y))) continue; if (Arrays.equals(x, y)) { e = dd; break; } for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { int[] x2 = x.clone(), y2 = y.clone(); int z = x2[i]; x2[i] = y2[j]; y2[j] = z; x2 = sorted(x2); y2 = sorted(y2); String k = Arrays.toString(x2) + "|" + Arrays.toString(y2); long nd = dd + Math.min(x[i], y[j]); if (!dist.containsKey(k) || nd < dist.get(k)) { dist.put(k, nd); pq.add(new Object[]{nd, x2, y2}); } } }
            same(e, Layer3Problems.lc2561RearrangingFruits(copy(a), copy(b)), a, b);
        }
    }

    // 2564 Substring XOR Queries: for each query, scan stretches by length then by start
    static void p2564() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), "01"); int[][] q = new int[ri(1, 5)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, 20), ri(0, 20)}; int[][] e = new int[q.length][];
            for (int i = 0; i < q.length; i++) { int want = q[i][0] ^ q[i][1]; e[i] = new int[]{-1, -1}; outer: for (int len = 1; len <= s.length(); len++) for (int st = 0; st + len <= s.length(); st++) if (Long.parseLong(s.substring(st, st + len), 2) == want) { e[i] = new int[]{st, st + len - 1}; break outer; } }
            same(e, Layer3Problems.lc2564SubstringXorQueries(s, copy(q)), s, q);
        }
    }

    // 2572 Count the Number of Square-Free Subsets: every subset, product tested for squares
    static void p2572() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 13), 1, 30); long e = 0; for (int m = 1; m < (1 << a.length); m++) { long p = 1; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) p *= a[i]; boolean ok = true; for (long d = 2; d * d <= p; d++) if (p % (d * d) == 0) { ok = false; break; } if (ok) e++; } same(e % 1000000007L, Layer3Problems.lc2572CountTheNumberOfSquareFreeSubsets(copy(a)), a); } }

    // 2601 Prime Subtraction Operation: every choice of prime, or none, for every entry
    static boolean sub2601(int[] a, int i, int prev) { if (i == a.length) return true; if (a[i] > prev && sub2601(a, i + 1, a[i])) return true; for (int p = 2; p < a[i]; p++) if (isPrime1175(p) && a[i] - p > prev && sub2601(a, i + 1, a[i] - p)) return true; return false; }
    static void p2601() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 6), 1, 20); same(sub2601(a, 0, 0), Layer3Problems.lc2601PrimeSubtractionOperation(copy(a)), a); } }

    // 2602 Minimum Operations to Make All Array Elements Equal: add up each distance
    static void p2602() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 20 : 1000000000); int[] q = ia(ri(1, 5), 1, t % 2 == 0 ? 20 : 1000000000); long[] e = new long[q.length]; for (int i = 0; i < q.length; i++) for (int x : a) e[i] += Math.abs((long) x - q[i]); same(e, Layer3Problems.lc2602MinimumOperationsToMakeAllArrayElementsEqual(copy(a), copy(q)), a, q); } }

    // 2653 Sliding Subarray Beauty: sort each window's negatives
    static void p2653() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), -5, 5); int k = ri(1, a.length), x = ri(1, k); int[] e = new int[a.length - k + 1]; for (int i = 0; i + k <= a.length; i++) { List<Integer> neg = new ArrayList<>(); for (int j = i; j < i + k; j++) if (a[j] < 0) neg.add(a[j]); Collections.sort(neg); e[i] = neg.size() >= x ? neg.get(x - 1) : 0; } same(e, Layer3Problems.lc2653SlidingSubarrayBeauty(copy(a), k, x), a, k, x); } }

    // 2681 Power of Heroes: every non-empty group
    static void p2681() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 10 : 1000000000); java.math.BigInteger s = java.math.BigInteger.ZERO; for (int m = 1; m < (1 << a.length); m++) { long mx = 0, mn = Long.MAX_VALUE; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { mx = Math.max(mx, a[i]); mn = Math.min(mn, a[i]); } s = s.add(java.math.BigInteger.valueOf(mx).pow(2).multiply(java.math.BigInteger.valueOf(mn))); } same(s.mod(java.math.BigInteger.valueOf(1000000007L)).longValue(), Layer3Problems.lc2681PowerOfHeroes(copy(a)), a); } }

    // 2709 Greatest Common Divisor Traversal: link places whose values share a factor, then search
    static void p2709() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 9), 1, 30); int n = a.length; boolean[] seen = new boolean[n]; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); seen[0] = true; while (!q.isEmpty()) { int u = q.poll(); for (int v = 0; v < n; v++) if (!seen[v] && java.math.BigInteger.valueOf(a[u]).gcd(java.math.BigInteger.valueOf(a[v])).intValue() > 1) { seen[v] = true; q.add(v); } } boolean e = true; for (boolean b : seen) e &= b; same(e, Layer3Problems.lc2709GreatestCommonDivisorTraversal(copy(a)), a); } }

    // 2713 Maximum Strictly Increasing Cells in a Matrix: longest path by remembered search over larger cells in the same row or column
    static int walk2713(int[][] g, int r, int c, int[][] memo) { if (memo[r][c] > 0) return memo[r][c]; int b = 1; for (int x = 0; x < g[0].length; x++) if (g[r][x] > g[r][c]) b = Math.max(b, 1 + walk2713(g, r, x, memo)); for (int y = 0; y < g.length; y++) if (g[y][c] > g[r][c]) b = Math.max(b, 1 + walk2713(g, y, c, memo)); return memo[r][c] = b; }
    static void p2713() { for (int t = 0; t < 300; t++) { int R = ri(1, 5), C = ri(1, 5); int[][] g = grid(R, C, -3, 3); int[][] memo = new int[R][C]; int e = 0; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) e = Math.max(e, walk2713(g, r, c, memo)); same(e, Layer3Problems.lc2713MaximumStrictlyIncreasingCellsInAMatrix(copy(g)), g); } }

    // 2729 Check if The Number is Fascinating: join as text and sort the digits
    static void p2729() { for (int n = 100; n <= 999; n++) { char[] c = ("" + n + 2 * n + 3 * n).toCharArray(); Arrays.sort(c); same(new String(c).equals("123456789"), Layer3Problems.lc2729CheckIfTheNumberIsFascinating(n), n); } }

    // 2731 Movement of Robots: move in half-second steps, turning both robots round when they meet
    static void p2731() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 6); int[] p = distinct(n, -8, 8); String s = rs(n, "LR"); int d = ri(0, 8); long[] x = new long[n]; int[] dir = new int[n]; for (int i = 0; i < n; i++) { x[i] = 2L * p[i]; dir[i] = s.charAt(i) == 'R' ? 1 : -1; }
            for (int step = 0; step < 2 * d; step++) { for (int i = 0; i < n; i++) x[i] += dir[i]; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (x[i] == x[j]) { dir[i] = -dir[i]; dir[j] = -dir[j]; } }
            long e = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) e += Math.abs(x[i] - x[j]) / 2;
            same(e % 1000000007L, Layer3Problems.lc2731MovementOfRobots(copy(p), s, d), p, s, d);
        }
        same(5L, Layer3Problems.lc2731MovementOfRobots(new int[]{1, 0}, "RL", 2), "known");
    }

    // 2736 Maximum Sum Queries: test every place for every query
    static void p2736() { for (int t = 0; t < 300; t++) { int n = ri(1, 10); int[] a = ia(n, 1, 20), b = ia(n, 1, 20); int[][] q = new int[ri(1, 6)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(1, 21), ri(1, 21)}; int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { e[i] = -1; for (int j = 0; j < n; j++) if (a[j] >= q[i][0] && b[j] >= q[i][1]) e[i] = Math.max(e[i], a[j] + b[j]); } same(e, Layer3Problems.lc2736MaximumSumQueries(copy(a), copy(b), copy(q)), a, b, q); } }

    // 2746 Decremental String Concatenation: every choice of side for every word, joined for real
    static void p2746() {
        for (int t = 0; t < 300; t++) {
            String[] w = new String[ri(1, 8)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 3), "abc"); long e = Long.MAX_VALUE;
            for (int m = 0; m < (1 << (w.length - 1)); m++) { String cur = w[0]; for (int i = 1; i < w.length; i++) { String x = w[i]; if ((m >> (i - 1) & 1) == 0) cur = cur.charAt(cur.length() - 1) == x.charAt(0) ? cur + x.substring(1) : cur + x; else cur = x.charAt(x.length() - 1) == cur.charAt(0) ? x + cur.substring(1) : x + cur; } e = Math.min(e, cur.length()); }
            same(e, Layer3Problems.lc2746DecrementalStringConcatenation(w.clone()), w);
        }
    }

    // ---- chunk 30: 25 problems, Layer3Problems.java from line 10635 (problem 2771) to problem 3085
    // 2771 Longest Non-decreasing Subarray From Two Arrays: every stretch with every choice of row per place
    static void p2771() { for (int t = 0; t < 200; t++) { int n = ri(1, 8); int[] a = ia(n, 1, 6), b = ia(n, 1, 6); long e = 0; for (int i = 0; i < n; i++) for (int j = i; j < n; j++) for (int m = 0; m < (1 << (j - i + 1)); m++) { boolean ok = true; for (int k = i + 1; k <= j; k++) { int p = (m >> (k - 1 - i) & 1) == 0 ? a[k - 1] : b[k - 1], c = (m >> (k - i) & 1) == 0 ? a[k] : b[k]; if (p > c) ok = false; } if (ok) e = Math.max(e, j - i + 1); } same(e, Layer3Problems.lc2771LongestNonDecreasingSubarrayFromTwoArrays(copy(a), copy(b)), a, b); } }

    // 2786 Visit Array Positions to Maximize Score: every set of places that starts at the first
    static void p2786() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 10); int x = ri(1, 10); long e = Long.MIN_VALUE; for (int m = 0; m < (1 << a.length); m++) { if ((m & 1) == 0) continue; long s = 0; int prev = -1; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { s += a[i]; if (prev >= 0 && a[prev] % 2 != a[i] % 2) s -= x; prev = i; } e = Math.max(e, s); } same(e, Layer3Problems.lc2786VisitArrayPositionsToMaximizeScore(copy(a), x), a, x); } }

    // 2808 Minimum Seconds to Equalize a Circular Array: for each value, spread it a second at a time round the circle
    static void p2808() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 4); int n = a.length; long e = Long.MAX_VALUE; for (int v : new HashSet<>(list(a))) { boolean[] has = new boolean[n]; for (int i = 0; i < n; i++) has[i] = a[i] == v; long sec = 0; while (true) { boolean all = true; for (boolean h : has) all &= h; if (all) break; boolean[] nx = has.clone(); for (int i = 0; i < n; i++) if (has[(i + 1) % n] || has[(i + n - 1) % n]) nx[i] = true; has = nx; sec++; } e = Math.min(e, sec); } same(e, Layer3Problems.lc2808MinimumSecondsToEqualizeACircularArray(list(a)), a); } }

    // 2841 Maximum Sum of Almost Unique Subarray: every window counted with a set
    static void p2841() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 5); int k = ri(1, a.length), m = ri(1, k); long e = 0; for (int i = 0; i + k <= a.length; i++) { Set<Integer> s = new HashSet<>(); long sum = 0; for (int j = i; j < i + k; j++) { s.add(a[j]); sum += a[j]; } if (s.size() >= m) e = Math.max(e, sum); } same(e, Layer3Problems.lc2841MaximumSumOfAlmostUniqueSubarray(list(a), m, k), a, m, k); } }

    // 2867 Count Valid Paths in a Tree: every pair of nodes, the path between them found by search
    static void p2867() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 12); int[][] ed = treeEdges(n); for (int[] e2 : ed) { e2[0]++; e2[1]++; } List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i <= n; i++) adj.add(new ArrayList<>()); for (int[] e2 : ed) { adj.get(e2[0]).add(e2[1]); adj.get(e2[1]).add(e2[0]); }
            long e = 0; for (int a = 1; a <= n; a++) { int[] par = new int[n + 1]; Arrays.fill(par, -1); par[a] = a; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(a); while (!q.isEmpty()) { int u = q.poll(); for (int v : adj.get(u)) if (par[v] < 0) { par[v] = u; q.add(v); } } for (int b = a + 1; b <= n; b++) { int primes = 0; for (int x = b; ; x = par[x]) { if (isPrime1175(x)) primes++; if (x == a) break; } if (primes == 1) e++; } }
            same(e, Layer3Problems.lc2867CountValidPathsInATree(n, copy(ed)), n, ed);
        }
    }

    // 2896 Apply Operations to Make Two Strings Equal: cheapest-cost search over every bit string
    static void p2896() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 7); String a = rs(n, "01"), b = rs(n, "01"); int x = ri(1, 5); int s0 = Integer.parseInt(a, 2), goal = Integer.parseInt(b, 2); long[] d = new long[1 << n]; Arrays.fill(d, Long.MAX_VALUE); d[s0] = 0; PriorityQueue<long[]> pq = new PriorityQueue<>((p, q) -> Long.compare(p[0], q[0])); pq.add(new long[]{0, s0});
            while (!pq.isEmpty()) { long[] c = pq.poll(); int u = (int) c[1]; if (c[0] > d[u]) continue; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { long w = j == i + 1 ? Math.min(1, x) : x; int v = u ^ (1 << i) ^ (1 << j); if (d[u] + w < d[v]) { d[v] = d[u] + w; pq.add(new long[]{d[v], v}); } } }
            same(d[goal] == Long.MAX_VALUE ? -1L : d[goal], Layer3Problems.lc2896ApplyOperationsToMakeTwoStringsEqual(a, b, x), a, b, x);
        }
    }

    // 2911 Minimum Changes to Make K Semi-palindromes: every cut into k pieces, each piece's cost found by building its groups
    static long semi2911(String p) { int len = p.length(); long best = Long.MAX_VALUE / 4; for (int d = 1; d < len; d++) { if (len % d != 0) continue; long c = 0; for (int r = 0; r < d; r++) { StringBuilder g = new StringBuilder(); for (int i = r; i < len; i += d) g.append(p.charAt(i)); for (int i = 0; i < g.length() / 2; i++) if (g.charAt(i) != g.charAt(g.length() - 1 - i)) c++; } best = Math.min(best, c); } return best; }
    static long cut2911(String s, int i, int k) { if (k == 0) return i == s.length() ? 0 : Long.MAX_VALUE / 4; long b = Long.MAX_VALUE / 4; for (int j = i + 2; j <= s.length(); j++) { long r = cut2911(s, j, k - 1); if (r < Long.MAX_VALUE / 4) b = Math.min(b, semi2911(s.substring(i, j)) + r); } return b; }
    static void p2911() { for (int t = 0; t < 200; t++) { String s = rs(ri(2, 10), "abc"); int k = ri(1, s.length() / 2); same(cut2911(s, 0, k), Layer3Problems.lc2911MinimumChangesToMakeKSemiPalindromes(s, k), s, k); } }

    // 2919 Minimum Increment Operations to Make Array Beautiful: every set of places to raise up to k
    static void p2919() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(3, 12), 0, 8); int k = ri(0, 8); long e = Long.MAX_VALUE; for (int m = 0; m < (1 << a.length); m++) { long c = 0; boolean[] big = new boolean[a.length]; for (int i = 0; i < a.length; i++) { big[i] = a[i] >= k; if ((m >> i & 1) == 1 && !big[i]) { c += k - a[i]; big[i] = true; } } boolean ok = true; for (int i = 0; i + 2 < a.length; i++) if (!big[i] && !big[i + 1] && !big[i + 2]) ok = false; if (ok) e = Math.min(e, c); } same(e, Layer3Problems.lc2919MinimumIncrementOperationsToMakeArrayBeautiful(copy(a), k), a, k); } }

    // 2933 High-Access Employees: every triple of one person's times, any order
    static void p2933() {
        for (int t = 0; t < 300; t++) {
            List<List<String>> acc = new ArrayList<>(); int n = ri(1, 10); for (int i = 0; i < n; i++) acc.add(Arrays.asList("p" + ri(0, 2), String.format("%02d%02d", ri(0, 23), ri(0, 59))));
            if (t % 2 == 0) { int h = ri(0, 22), m = ri(0, 59); for (int i = 0; i < 3; i++) acc.add(Arrays.asList("q", String.format("%02d%02d", h + (m + 20 * i) / 60, (m + 20 * i) % 60))); }
            Map<String, List<Integer>> tm = new TreeMap<>(); for (List<String> a : acc) tm.computeIfAbsent(a.get(0), x -> new ArrayList<>()).add(Integer.parseInt(a.get(1).substring(0, 2)) * 60 + Integer.parseInt(a.get(1).substring(2)));
            List<String> e = new ArrayList<>(); for (String p : tm.keySet()) { List<Integer> v = tm.get(p); boolean hit = false; for (int i = 0; i < v.size(); i++) for (int j = 0; j < v.size(); j++) for (int k = 0; k < v.size(); k++) if (i != j && j != k && i != k) { int mx = Math.max(v.get(i), Math.max(v.get(j), v.get(k))), mn = Math.min(v.get(i), Math.min(v.get(j), v.get(k))); if (mx - mn < 60) hit = true; } if (hit) e.add(p); }
            same(e, sorted(Layer3Problems.lc2933HighAccessEmployees(acc)), acc);
        }
    }

    // 2940 Find Building Where Alice and Bob Can Meet: scan rightward from the later start
    static void p2940() { for (int t = 0; t < 300; t++) { int[] h = ia(ri(1, 12), 1, 10); int n = h.length; int[][] q = new int[ri(1, 6)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, n - 1), ri(0, n - 1)}; int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { int a = q[i][0], b = q[i][1]; e[i] = -1; for (int j = Math.max(a, b); j < n; j++) if ((j == a || h[a] < h[j]) && (j == b || h[b] < h[j])) { e[i] = j; break; } } same(e, Layer3Problems.lc2940FindBuildingWhereAliceAndBobCanMeet(copy(h), copy(q)), h, q); } }

    // 2953 Count Complete Substrings: every stretch checked against both rules
    static void p2953() { for (int t = 0; t < 300; t++) { String w = rs(ri(1, 14), "abde"); int k = ri(1, 3); long e = 0; for (int i = 0; i < w.length(); i++) for (int j = i; j < w.length(); j++) { int[] f = new int[26]; boolean ok = true; for (int x = i; x <= j; x++) { f[w.charAt(x) - 'a']++; if (x > i && Math.abs(w.charAt(x) - w.charAt(x - 1)) > 2) ok = false; } for (int c : f) if (c != 0 && c != k) ok = false; if (ok) e++; } same(e, Layer3Problems.lc2953CountCompleteSubstrings(w, k), w, k); } }

    // 2963 Count the Number of Good Partitions: every set of cuts
    static void p2963() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 5); int n = a.length; long e = 0; for (int m = 0; m < (1 << (n - 1)); m++) { int[] piece = new int[n]; for (int i = 1; i < n; i++) piece[i] = piece[i - 1] + ((m >> (i - 1) & 1)); Map<Integer, Integer> where = new HashMap<>(); boolean ok = true; for (int i = 0; i < n; i++) { Integer p = where.putIfAbsent(a[i], piece[i]); if (p != null && p != piece[i]) ok = false; } if (ok) e++; } same(e % 1000000007L, Layer3Problems.lc2963CountTheNumberOfGoodPartitions(copy(a)), a); } }

    // 2971 Find Polygon With the Largest Perimeter: every subset of three or more sides
    static void p2971() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(3, 12), 1, 20); long e = -1; for (int m = 0; m < (1 << a.length); m++) { if (Integer.bitCount(m) < 3) continue; long s = 0, mx = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { s += a[i]; mx = Math.max(mx, a[i]); } if (mx < s - mx) e = Math.max(e, s); } same(e, Layer3Problems.lc2971FindPolygonWithTheLargestPerimeter(copy(a)), a); } }

    // 2972 Count the Number of Incremovable Subarrays II: remove every stretch and check what is left
    static void p2972() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 1, 8); if (t % 5 == 0) a = sorted(distinct(ri(1, 10), 1, 30)); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { boolean ok = true; int prev = Integer.MIN_VALUE; for (int x = 0; x < a.length; x++) { if (x >= i && x <= j) continue; if (a[x] <= prev) ok = false; prev = a[x]; } if (ok) e++; } same(e, Layer3Problems.lc2972CountTheNumberOfIncremovableSubarraysII(copy(a)), a); } }

    // 2973 Find Number of Coins to Place in Tree Nodes: collect each subtree's costs and try every triple
    static void p2973() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 10); int[][] ed = treeEdges(n); int[] c = ia(n, -10, 10); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] e2 : ed) { adj.get(e2[0]).add(e2[1]); adj.get(e2[1]).add(e2[0]); }
            int[] par = new int[n]; Arrays.fill(par, -2); par[0] = -1; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); while (!q.isEmpty()) { int u = q.poll(); for (int v : adj.get(u)) if (par[v] == -2) { par[v] = u; q.add(v); } }
            long[] e = new long[n]; for (int v = 0; v < n; v++) { List<Integer> sub = new ArrayList<>(); for (int u = 0; u < n; u++) { int x = u; while (x != -1 && x != v) x = par[x]; if (x == v) sub.add(c[u]); } if (sub.size() < 3) { e[v] = 1; continue; } long b = Long.MIN_VALUE; for (int i = 0; i < sub.size(); i++) for (int j = i + 1; j < sub.size(); j++) for (int k = j + 1; k < sub.size(); k++) b = Math.max(b, (long) sub.get(i) * sub.get(j) * sub.get(k)); e[v] = Math.max(0, b); }
            same(e, Layer3Problems.lc2973FindNumberOfCoinsToPlaceInTreeNodes(copy(ed), copy(c)), ed, c);
        }
    }

    // 2981 Find Longest Special Substring That Occurs Thrice I: every one-letter stretch counted wherever it occurs
    static void p2981() { for (int t = 0; t < 300; t++) { String s = rs(ri(3, 14), "aab"); long e = -1; for (int len = 1; len <= s.length(); len++) for (char c : "ab".toCharArray()) { String p = String.valueOf(c).repeat(len); int k = 0; for (int i = 0; i + len <= s.length(); i++) if (s.startsWith(p, i)) k++; if (k >= 3) e = Math.max(e, len); } same(e, Layer3Problems.lc2981FindLongestSpecialSubstringThatOccursThriceI(s), s); } }

    // 2983 Palindrome Rearrangement Queries: try every order of both stretches' letters
    static void perms2983(char[] c, int i, Set<String> out) { if (i == c.length) { out.add(new String(c)); return; } for (int j = i; j < c.length; j++) { char x = c[i]; c[i] = c[j]; c[j] = x; perms2983(c, i + 1, out); x = c[i]; c[i] = c[j]; c[j] = x; } }
    static void p2983() {
        for (int t = 0; t < 200; t++) {
            int n = 2 * ri(1, 4); String s = rs(n, "ab"); if (t % 2 == 0) { String h = rs(n / 2, "ab"); char[] c = (h + new StringBuilder(h).reverse()).toCharArray(); for (int i = 0; i < 2; i++) { int x = ri(0, n - 1), y = ri(0, n - 1); char z = c[x]; c[x] = c[y]; c[y] = z; } s = new String(c); }
            int[][] q = new int[ri(1, 4)][]; boolean[] e = new boolean[q.length];
            for (int i = 0; i < q.length; i++) { int a = ri(0, n / 2 - 1), b = ri(a, n / 2 - 1), c = ri(n / 2, n - 1), d = ri(c, n - 1); q[i] = new int[]{a, b, c, d}; Set<String> p1 = new HashSet<>(), p2 = new HashSet<>(); perms2983(s.substring(a, b + 1).toCharArray(), 0, p1); perms2983(s.substring(c, d + 1).toCharArray(), 0, p2); for (String x : p1) for (String y : p2) { String w = s.substring(0, a) + x + s.substring(b + 1, c) + y + s.substring(d + 1); if (w.equals(new StringBuilder(w).reverse().toString())) e[i] = true; } }
            same(e, Layer3Problems.lc2983PalindromeRearrangementQueries(s, copy(q)), s, q);
        }
    }

    // 3006 Find Beautiful Indices in the Given Array I: every start of a against every start of b
    static void p3006() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 16), "ab"), a = rs(ri(1, 3), "ab"), b = rs(ri(1, 3), "ab"); int k = ri(1, 6); List<Integer> e = new ArrayList<>(); for (int i = 0; i + a.length() <= s.length(); i++) if (s.startsWith(a, i)) { boolean ok = false; for (int j = 0; j + b.length() <= s.length(); j++) if (s.startsWith(b, j) && Math.abs(i - j) <= k) ok = true; if (ok) e.add(i); } same(e, Layer3Problems.lc3006FindBeautifulIndicesInTheGivenArrayI(s, a, b, k), s, a, b, k); } }

    // 3013 Divide an Array Into Subarrays With Minimum Cost II: every choice of k-1 later starts within dist
    static void p3013() { for (int t = 0; t < 300; t++) { int n = ri(3, 10); int[] a = ia(n, 1, 20); int k = ri(3, n), dist = ri(k - 2, n - 2); long e = Long.MAX_VALUE; for (int m = 0; m < (1 << (n - 1)); m++) { if (Integer.bitCount(m) != k - 1) continue; int first = Integer.numberOfTrailingZeros(m) + 1, last = 31 - Integer.numberOfLeadingZeros(m) + 1; if (last - first > dist) continue; long s = a[0]; for (int i = 1; i < n; i++) if ((m >> (i - 1) & 1) == 1) s += a[i]; e = Math.min(e, s); } same(e, Layer3Problems.lc3013DivideAnArrayIntoSubarraysWithMinimumCostII(copy(a), k, dist), a, k, dist); } }

    // 3020 Find the Maximum Number of Elements in Subset: for each value and each height, build the pattern and see if the row holds it
    static void p3020() {
        int[] pool = {1, 2, 4, 16, 256, 3, 9, 81, 5, 25, 7};
        for (int t = 0; t < 300; t++) {
            int[] a = new int[ri(1, 12)]; for (int i = 0; i < a.length; i++) a[i] = pool[ri(0, pool.length - 1)]; Map<Long, Integer> f = new HashMap<>(); for (int x : a) f.merge((long) x, 1, Integer::sum); long e = 1;
            for (long x : f.keySet()) for (int m = 0; m <= 5; m++) { Map<Long, Integer> need = new HashMap<>(); long v = x; boolean big = false; for (int j = 0; j < m; j++) { need.merge(v, 2, Integer::sum); if (v > 1000000000L / Math.max(v, 1)) { big = true; break; } v = v * v; } if (big) continue; need.merge(v, 1, Integer::sum); boolean ok = true; for (long y : need.keySet()) if (f.getOrDefault(y, 0) < need.get(y)) ok = false; if (ok) e = Math.max(e, 2 * m + 1); }
            same(e, Layer3Problems.lc3020FindTheMaximumNumberOfElementsInSubset(copy(a)), a);
        }
    }

    // 3041 Maximize Consecutive Elements in an Array After Modification: every choice of which entries rise by one
    static void p3041() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 8); long e = 0; for (int m = 0; m < (1 << a.length); m++) { TreeSet<Integer> s = new TreeSet<>(); for (int i = 0; i < a.length; i++) s.add(a[i] + (m >> i & 1)); int run = 0, prev = -9; for (int x : s) { run = x == prev + 1 ? run + 1 : 1; prev = x; e = Math.max(e, run); } } same(e, Layer3Problems.lc3041MaximizeConsecutiveElementsInAnArrayAfterModification(copy(a)), a); } }

    // 3044 Most Frequent Prime: read every line as text and test with the library
    static void p3044() {
        int[][] dirs = {{0, 1}, {1, 1}, {1, 0}, {1, -1}, {0, -1}, {-1, -1}, {-1, 0}, {-1, 1}};
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 5), C = ri(1, 5); int[][] g = grid(R, C, 1, 9); Map<Integer, Integer> f = new HashMap<>();
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) for (int[] d : dirs) { StringBuilder b = new StringBuilder("" + g[r][c]); for (int y = r + d[0], x = c + d[1]; y >= 0 && y < R && x >= 0 && x < C; y += d[0], x += d[1]) { b.append(g[y][x]); int v = Integer.parseInt(b.toString()); if (v > 10 && java.math.BigInteger.valueOf(v).isProbablePrime(30)) f.merge(v, 1, Integer::sum); } }
            int e = -1; for (int v : f.keySet()) if (e < 0 || f.get(v) > f.get(e) || (f.get(v).equals(f.get(e)) && v > e)) e = v;
            same(e, Layer3Problems.lc3044MostFrequentPrime(copy(g)), g);
        }
    }

    // 3071 Minimum Operations to Write the Letter Y: mark the Y cells by walking its three arms, then try both values
    static void p3071() {
        for (int t = 0; t < 300; t++) {
            int n = 2 * ri(1, 4) + 1; int[][] g = grid(n, n, 0, 2); boolean[][] y = new boolean[n][n]; int mid = n / 2; for (int i = 0; i <= mid; i++) { y[i][i] = true; y[i][n - 1 - i] = true; } for (int i = mid; i < n; i++) y[i][mid] = true;
            long e = Long.MAX_VALUE; for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) if (a != b) { long c = 0; for (int r = 0; r < n; r++) for (int cc = 0; cc < n; cc++) if (g[r][cc] != (y[r][cc] ? a : b)) c++; e = Math.min(e, c); }
            same(e, Layer3Problems.lc3071MinimumOperationsToWriteTheLetterYOnAGrid(copy(g)), g);
        }
    }

    // 3081 Replace Question Marks in String to Minimize Its Value: every filling, least value then smallest text
    static void p3081() {
        for (int t = 0; t < 60; t++) {
            String s = rs(ri(1, 6), "ab??c"); int qn = 0; for (char c : s.toCharArray()) if (c == '?') qn++; if (qn > 3) { s = s.replaceFirst("\\?", "a"); qn--; } if (qn > 3) continue;
            String best = null; long bv = Long.MAX_VALUE; int total = 1; for (int i = 0; i < qn; i++) total *= 26;
            for (int m = 0; m < total; m++) { char[] c = s.toCharArray(); int mm = m; for (int i = 0; i < c.length; i++) if (c[i] == '?') { c[i] = (char) ('a' + mm % 26); mm /= 26; } int[] f = new int[26]; long v = 0; for (char ch : c) { v += f[ch - 'a']; f[ch - 'a']++; } String x = new String(c); if (v < bv || (v == bv && x.compareTo(best) < 0)) { bv = v; best = x; } }
            same(best, Layer3Problems.lc3081ReplaceQuestionMarksInStringToMinimizeItsValue(s), s);
        }
    }

    // 3085 Minimum Deletions to Make String K-Special: every choice of new count for each letter
    static void p3085() { for (int t = 0; t < 300; t++) { String w = rs(ri(1, 14), "abc"); int k = ri(0, 4); int[] f = new int[3]; for (char c : w.toCharArray()) f[c - 'a']++; long e = Long.MAX_VALUE; for (int a = 0; a <= f[0]; a++) for (int b = 0; b <= f[1]; b++) for (int c = 0; c <= f[2]; c++) { int lo = 99, hi = 0; for (int x : new int[]{a, b, c}) if (x > 0) { lo = Math.min(lo, x); hi = Math.max(hi, x); } if (hi - lo <= k || hi == 0) e = Math.min(e, f[0] - a + f[1] - b + f[2] - c); } same(e, Layer3Problems.lc3085MinimumDeletionsToMakeStringKSpecial(w, k), w, k); } }

    // ---- chunk 31: 25 problems, Layer3Problems.java from line 11138 (problem 3098) to problem 3318
    // 3098 Find the Sum of Subsequence Powers: every subset of size k
    static void p3098() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(2, 12), -10, 10); int k = ri(2, a.length); long e = 0; for (int m = 0; m < (1 << a.length); m++) { if (Integer.bitCount(m) != k) continue; long g = Long.MAX_VALUE; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((m >> i & 1) == 1 && (m >> j & 1) == 1) g = Math.min(g, Math.abs(a[i] - a[j])); e += g; } same(e % 1000000007L, Layer3Problems.lc3098FindTheSumOfSubsequencePowers(copy(a), k), a, k); } }

    // 3122 Minimum Number of Operations to Satisfy Conditions: every digit for every column, neighbours different
    static void p3122() { for (int t = 0; t < 100; t++) { int R = ri(1, 4), C = ri(1, 4); int[][] g = grid(R, C, 0, 2); long e = Long.MAX_VALUE; int total = 1; for (int i = 0; i < C; i++) total *= 10; for (int x = 0; x < total; x++) { int[] d = new int[C]; int xx = x; for (int c = 0; c < C; c++) { d[c] = xx % 10; xx /= 10; } boolean ok = true; for (int c = 1; c < C; c++) if (d[c] == d[c - 1]) ok = false; if (!ok) continue; long ch = 0; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (g[r][c] != d[c]) ch++; e = Math.min(e, ch); } same(e, Layer3Problems.lc3122MinimumNumberOfOperationsToSatisfyConditions(copy(g)), g); } }

    // 3129 Find All Possible Stable Binary Arrays I: every arrangement of the zeros and ones
    static void p3129() { for (int z = 1; z <= 6; z++) for (int o = 1; o <= 6; o++) for (int lim = 1; lim <= 4; lim++) { int n = z + o; long e = 0; for (int m = 0; m < (1 << n); m++) { if (Integer.bitCount(m) != o) continue; int run = 0, best = 0; for (int i = 0; i < n; i++) { run = i > 0 && ((m >> i) & 1) == ((m >> (i - 1)) & 1) ? run + 1 : 1; best = Math.max(best, run); } if (best <= lim) e++; } same(e, Layer3Problems.lc3129FindAllPossibleStableBinaryArraysI(z, o, lim), z, o, lim); } }

    // 3138 Minimum Length of Anagram Concatenation: for each length, compare the sorted pieces
    static void p3138() { for (int t = 0; t < 300; t++) { String s; if (t % 2 == 0) { String w = rs(ri(1, 4), "abc"); StringBuilder b = new StringBuilder(); for (int i = 0; i < ri(1, 4); i++) { char[] c = w.toCharArray(); for (int x = c.length - 1; x > 0; x--) { int y = ri(0, x); char z = c[x]; c[x] = c[y]; c[y] = z; } b.append(c); } s = b.toString(); } else s = rs(ri(1, 12), "ab"); int e = s.length(); for (int len = 1; len <= s.length(); len++) { if (s.length() % len != 0) continue; String f = sortStr(s.substring(0, len)); boolean ok = true; for (int i = len; i < s.length(); i += len) if (!sortStr(s.substring(i, i + len)).equals(f)) ok = false; if (ok) { e = len; break; } } same(e, Layer3Problems.lc3138MinimumLengthOfAnagramConcatenation(s), s); } }

    // 3153 Sum of Digit Differences of All Pairs: every pair, digit by digit as text
    static void p3153() { for (int t = 0; t < 300; t++) { int len = ri(1, 6); int[] a = new int[ri(2, 10)]; for (int i = 0; i < a.length; i++) a[i] = ri(len == 1 ? 1 : (int) Math.pow(10, len - 1), (int) Math.pow(10, len) - 1); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { String x = "" + a[i], y = "" + a[j]; for (int p = 0; p < len; p++) if (x.charAt(p) != y.charAt(p)) e++; } same(e, Layer3Problems.lc3153SumOfDigitDifferencesOfAllPairs(copy(a)), a); } }

    // 3161 Block Placement Queries: keep the obstacles in a set and measure the gaps up to the point each time
    static void p3161() {
        for (int t = 0; t < 200; t++) {
            List<int[]> q = new ArrayList<>(); Set<Integer> placed = new HashSet<>(); List<Boolean> e = new ArrayList<>();
            for (int s = 0; s < 15; s++) {
                if (rb()) { int x = ri(1, 20); if (placed.contains(x)) continue; placed.add(x); q.add(new int[]{1, x}); }
                else { int x = ri(1, 20), sz = ri(1, 10); q.add(new int[]{2, x, sz}); TreeSet<Integer> pts = new TreeSet<>(); pts.add(0); for (int p : placed) if (p <= x) pts.add(p); pts.add(x); int prev = -1, gap = 0; for (int p : pts) { if (prev >= 0) gap = Math.max(gap, p - prev); prev = p; } e.add(gap >= sz); }
            }
            same(e, Layer3Problems.lc3161BlockPlacementQueries(q.toArray(new int[0][])), q.toArray(new int[0][]));
        }
    }

    // 3164 Find the Number of Good Pairs II: every pair
    static void p3164() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 60), b = ia(ri(1, 10), 1, 12); int k = ri(1, 5); long e = 0; for (int x : a) for (int y : b) if (x % ((long) y * k) == 0) e++; same(e, Layer3Problems.lc3164FindTheNumberOfGoodPairsII(copy(a), copy(b), k), a, b, k); } }

    // 3186 Maximum Total Damage With Spell Casting: every set of spells with no two powers one or two apart
    static void p3186() { for (int t = 0; t < 300; t++) { int[] p = ia(ri(1, 12), 1, 10); long e = 0; for (int m = 0; m < (1 << p.length); m++) { boolean ok = true; long s = 0; for (int i = 0; i < p.length && ok; i++) if ((m >> i & 1) == 1) { s += p[i]; for (int j = 0; j < p.length; j++) if ((m >> j & 1) == 1) { int d = Math.abs(p[i] - p[j]); if (d == 1 || d == 2) ok = false; } } if (ok) e = Math.max(e, s); } same(e, Layer3Problems.lc3186MaximumTotalDamageWithSpellCasting(copy(p)), p); } }

    // 3193 Count the Number of Inversions: every permutation checked against every requirement
    static void p3193() {
        for (int t = 0; t < 200; t++) {
            int n = ri(2, 7); int[] base = perm(n); List<int[]> req = new ArrayList<>(); for (int end = 0; end < n; end++) { if (end != n - 1 && !rb()) continue; int inv = 0; for (int i = 0; i <= end; i++) for (int j = i + 1; j <= end; j++) if (base[i] > base[j]) inv++; if (t % 3 == 0) inv = ri(0, end * (end + 1) / 2); req.add(new int[]{end, inv}); }
            long e = 0; for (int[] p : perms(n)) { boolean ok = true; for (int[] r : req) { int inv = 0; for (int i = 0; i <= r[0]; i++) for (int j = i + 1; j <= r[0]; j++) if (p[i] > p[j]) inv++; if (inv != r[1]) ok = false; } if (ok) e++; }
            same(e, Layer3Problems.lc3193CountTheNumberOfInversions(n, req.toArray(new int[0][])), n, req);
        }
    }

    // 3196 Maximize Total Cost of Alternating Subarrays: every set of cuts
    static void p3196() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), -10, 10); int n = a.length; long e = Long.MIN_VALUE; for (int m = 0; m < (1 << (n - 1)); m++) { long s = 0; int sign = 1; for (int i = 0; i < n; i++) { if (i > 0 && (m >> (i - 1) & 1) == 1) sign = 1; s += sign * a[i]; sign = -sign; } e = Math.max(e, s); } same(e, Layer3Problems.lc3196MaximizeTotalCostOfAlternatingSubarrays(copy(a)), a); } }

    // 3202 Find the Maximum Length of Valid Subsequence II: every subsequence
    static void p3202() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 10); int k = ri(1, 5); long e = 0; for (int m = 1; m < (1 << a.length); m++) { List<Integer> s = new ArrayList<>(); for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s.add(a[i]); boolean ok = true; for (int i = 2; i < s.size(); i++) if ((s.get(i - 1) + s.get(i)) % k != (s.get(0) + s.get(1)) % k) ok = false; if (ok) e = Math.max(e, s.size()); } same(e, Layer3Problems.lc3202FindTheMaximumLengthOfValidSubsequenceII(copy(a), k), a, k); } }

    // 3213 Construct String with Minimum Cost: a table over the target, trying each word with startsWith
    static void p3213() { for (int t = 0; t < 300; t++) { String tg = rs(ri(1, 12), "ab"); String[] w = new String[ri(1, 6)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 3), "ab"); int[] c = ia(w.length, 1, 10); long none = Long.MAX_VALUE / 4; long[] d = new long[tg.length() + 1]; Arrays.fill(d, none); d[0] = 0; for (int i = 0; i < tg.length(); i++) if (d[i] < none) for (int j = 0; j < w.length; j++) if (tg.startsWith(w[j], i)) d[i + w[j].length()] = Math.min(d[i + w[j].length()], d[i] + c[j]); same(d[tg.length()] >= none ? -1L : d[tg.length()], Layer3Problems.lc3213ConstructStringWithMinimumCost(tg, w.clone(), copy(c)), tg, w, c); } }

    // 3225 Maximum Score From Grid Operations: every height for every column, scored cell by cell
    static void p3225() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 4); int[][] g = grid(n, n, 0, 9); long e = 0; int total = 1; for (int i = 0; i < n; i++) total *= n + 1;
            for (int x = 0; x < total; x++) { int[] h = new int[n]; int xx = x; for (int c = 0; c < n; c++) { h[c] = xx % (n + 1); xx /= n + 1; } long s = 0; for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) { if (r < h[c]) continue; boolean nb = (c > 0 && r < h[c - 1]) || (c + 1 < n && r < h[c + 1]); if (nb) s += g[r][c]; } e = Math.max(e, s); }
            same(e, Layer3Problems.lc3225MaximumScoreFromGridOperations(copy(g)), g);
        }
    }

    // 3234 Count the Number of Substrings With Dominant Ones: every stretch
    static void p3234() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 20), t % 2 == 0 ? "01" : "0111"); long e = 0; for (int i = 0; i < s.length(); i++) { long z = 0, o = 0; for (int j = i; j < s.length(); j++) { if (s.charAt(j) == '0') z++; else o++; if (o >= z * z) e++; } } same(e, Layer3Problems.lc3234CountTheNumberOfSubstringsWithDominantOnes(s), s); } }

    // 3250 Find the Count of Monotonic Pairs I: every rising first part, the falling part checked
    static long mono3250(int[] a, int i, int prevUp, int prevDown) { if (i == a.length) return 1; long w = 0; for (int up = prevUp; up <= a[i]; up++) { int down = a[i] - up; if (down <= prevDown) w += mono3250(a, i + 1, up, down); } return w; }
    static void p3250() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 6), 1, t % 2 == 0 ? 6 : 50); if (t % 2 == 1 && a.length > 3) a = Arrays.copyOf(a, 3); same(mono3250(a, 0, 0, Integer.MAX_VALUE) % 1000000007L, Layer3Problems.lc3250FindTheCountOfMonotonicPairsI(copy(a)), a); } }

    // 3259 Maximum Energy Boost From Two Drinks: every plan of A, B or rest per hour, with a rest between different drinks
    static void p3259() {
        for (int t = 0; t < 200; t++) {
            int n = ri(3, 9); int[] a = ia(n, 1, 10), b = ia(n, 1, 10); long e = 0; int total = 1; for (int i = 0; i < n; i++) total *= 3;
            for (int x = 0; x < total; x++) { int[] p = new int[n]; int xx = x; for (int i = 0; i < n; i++) { p[i] = xx % 3; xx /= 3; } boolean ok = true; for (int i = 1; i < n; i++) if (p[i] != 2 && p[i - 1] != 2 && p[i] != p[i - 1]) ok = false; if (!ok) continue; long s = 0; for (int i = 0; i < n; i++) s += p[i] == 0 ? a[i] : p[i] == 1 ? b[i] : 0; e = Math.max(e, s); }
            same(e, Layer3Problems.lc3259MaximumEnergyBoostFromTwoDrinks(copy(a), copy(b)), a, b);
        }
    }

    // 3265 and 3267 Count Almost Equal Pairs: each number keeps its own digits; search every result of up to s swaps in either number
    static Set<Long> swaps3265(int x, int s) { Set<String> cur = new HashSet<>(); cur.add("" + x); Set<String> all = new HashSet<>(cur); for (int r = 0; r < s; r++) { Set<String> nx = new HashSet<>(); for (String w : cur) for (int i = 0; i < w.length(); i++) for (int j = i + 1; j < w.length(); j++) { char[] c = w.toCharArray(); char z = c[i]; c[i] = c[j]; c[j] = z; nx.add(new String(c)); } all.addAll(nx); cur = nx; } Set<Long> out = new HashSet<>(); for (String w : all) out.add(Long.parseLong(w)); return out; }
    static boolean almost3265(int x, int y, int s) { for (int a = 0; a <= s; a++) { Set<Long> fx = swaps3265(x, a), fy = swaps3265(y, s - a); for (long v : fx) if (fy.contains(v)) return true; } return false; }
    static void p3265() { int[] pool = {3, 30, 12, 21, 102, 120, 201, 1023, 3012, 5, 50, 500, 7, 1}; for (int t = 0; t < 200; t++) { int[] a = new int[ri(2, 8)]; for (int i = 0; i < a.length; i++) a[i] = rb() ? pool[ri(0, pool.length - 1)] : ri(1, 999); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (almost3265(a[i], a[j], 1)) e++; same(e, Layer3Problems.lc3265CountAlmostEqualPairsI(copy(a)), a); } }
    static void p3267() { int[] pool = {3, 30, 12, 21, 102, 120, 201, 1023, 3012, 3201, 1230, 5, 50, 500, 7, 1}; for (int t = 0; t < 150; t++) { int[] a = new int[ri(2, 7)]; for (int i = 0; i < a.length; i++) a[i] = rb() ? pool[ri(0, pool.length - 1)] : ri(1, 9999); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (almost3265(a[i], a[j], 2)) e++; same(e, Layer3Problems.lc3267CountAlmostEqualPairsII(copy(a)), a); } }

    // 3266 Final Array State After K Multiplication Operations II: do every step with BigInteger, then take the remainder
    static void p3266() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 5), 1, 20); int k = ri(1, 40), mul = ri(1, 5); java.math.BigInteger[] v = new java.math.BigInteger[a.length]; for (int i = 0; i < a.length; i++) v[i] = java.math.BigInteger.valueOf(a[i]);
            for (int s = 0; s < k; s++) { int b = 0; for (int i = 1; i < v.length; i++) if (v[i].compareTo(v[b]) < 0) b = i; v[b] = v[b].multiply(java.math.BigInteger.valueOf(mul)); }
            int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) e[i] = v[i].mod(java.math.BigInteger.valueOf(1000000007L)).intValue();
            same(e, Layer3Problems.lc3266FinalArrayStateAfterKMultiplicationOperationsII(copy(a), k, mul), a, k, mul);
        }
    }

    // 3276 Select Cells in Grid With Maximum Score: every choice of one cell or none per row
    static void p3276() {
        for (int t = 0; t < 200; t++) {
            int R = ri(1, 4), C = ri(1, 3); List<List<Integer>> g = new ArrayList<>(); for (int r = 0; r < R; r++) g.add(list(ia(C, 1, 6))); long e = 0; int total = 1; for (int i = 0; i < R; i++) total *= C + 1;
            for (int x = 0; x < total; x++) { int xx = x; Set<Integer> used = new HashSet<>(); long s = 0; boolean ok = true; for (int r = 0; r < R; r++) { int c = xx % (C + 1); xx /= C + 1; if (c == C) continue; int v = g.get(r).get(c); if (!used.add(v)) ok = false; s += v; } if (ok) e = Math.max(e, s); }
            same(e, Layer3Problems.lc3276SelectCellsInGridWithMaximumScore(g), g);
        }
    }

    // 3287 Find the Maximum Sequence Value of Array: every set of 2k places, split in the middle
    static void p3287() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(2, 10), 1, 127); int k = ri(1, a.length / 2); int e = 0; for (int m = 0; m < (1 << a.length); m++) { if (Integer.bitCount(m) != 2 * k) continue; int c = 0, x = 0, y = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { if (c < k) x |= a[i]; else y |= a[i]; c++; } e = Math.max(e, x ^ y); } same(e, Layer3Problems.lc3287FindTheMaximumSequenceValueOfArray(copy(a), k), a, k); } }

    // 3290 Maximum Multiplication Score: every four places in order
    static void p3290() { for (int t = 0; t < 300; t++) { int[] a = ia(4, -10, 10), b = ia(ri(4, 10), -10, 10); long e = Long.MIN_VALUE; int n = b.length; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) for (int l = k + 1; l < n; l++) e = Math.max(e, (long) a[0] * b[i] + (long) a[1] * b[j] + (long) a[2] * b[k] + (long) a[3] * b[l]); same(e, Layer3Problems.lc3290MaximumMultiplicationScore(copy(a), copy(b)), a, b); } }

    // 3291 Minimum Number of Valid Strings to Form Target I: a table over the target, trying every prefix of every word
    static void p3291() { for (int t = 0; t < 300; t++) { String tg = rs(ri(1, 12), "abc"); String[] w = new String[ri(1, 4)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 4), "abc"); long none = Long.MAX_VALUE / 4; long[] d = new long[tg.length() + 1]; Arrays.fill(d, none); d[0] = 0; for (int i = 0; i < tg.length(); i++) if (d[i] < none) for (String x : w) for (int len = 1; len <= x.length(); len++) if (tg.startsWith(x.substring(0, len), i)) d[i + len] = Math.min(d[i + len], d[i] + 1); same(d[tg.length()] >= none ? -1L : d[tg.length()], Layer3Problems.lc3291MinimumNumberOfValidStringsToFormTargetI(w.clone(), tg), w, tg); } }

    // 3302 Find the Lexicographically Smallest Valid Sequence: every set of places, at most one letter off, smallest list wins
    static void p3302() {
        for (int t = 0; t < 300; t++) {
            String a = rs(ri(2, 9), "abc"), b = rs(ri(1, a.length() - 1), "abc"); int n = a.length(), m = b.length(); int[] best = null;
            for (int mask = 0; mask < (1 << n); mask++) { if (Integer.bitCount(mask) != m) continue; int[] idx = new int[m]; int k = 0, bad = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { if (a.charAt(i) != b.charAt(k)) bad++; idx[k++] = i; } if (bad > 1) continue; if (best == null || Arrays.compare(idx, best) < 0) best = idx; }
            same(best == null ? new int[0] : best, Layer3Problems.lc3302FindTheLexicographicallySmallestValidSequence(a, b), a, b);
        }
    }

    // 3318 Find X-Sum of All K-Long Subarrays I: count each window and sort by count, then value
    static void p3318() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 6); int k = ri(1, a.length), x = ri(1, k); int[] e = new int[a.length - k + 1]; for (int s = 0; s + k <= a.length; s++) { Map<Integer, Integer> f = new HashMap<>(); for (int i = s; i < s + k; i++) f.merge(a[i], 1, Integer::sum); List<Integer> keys = new ArrayList<>(f.keySet()); keys.sort((p, q) -> !f.get(p).equals(f.get(q)) ? f.get(q) - f.get(p) : q - p); for (int i = 0; i < Math.min(x, keys.size()); i++) e[s] += keys.get(i) * f.get(keys.get(i)); } same(e, Layer3Problems.lc3318FindXSumOfAllKLongSubarraysI(copy(a), k, x), a, k, x); } }

    // ---- chunk 32: 25 problems, Layer3Problems.java from line 11606 (problem 3319) to problem 3471
    // 3319 K-th Largest Perfect Subtree Size: a subtree is perfect when its size is 2^height - 1
    static int size3319(Layer2.TreeNode n) { return n == null ? 0 : 1 + size3319(n.left) + size3319(n.right); }
    static void p3319() {
        for (int t = 0; t < 300; t++) {
            Layer2.TreeNode r = rtree(ri(1, 15), 1, 9); List<Integer> sz = new ArrayList<>(); List<Layer2.TreeNode> all = new ArrayList<>(); preorder(r, all::add);
            for (Layer2.TreeNode x : all) { int s = size3319(x), h = h2458(x, Integer.MIN_VALUE) + 1; if (s == (1 << h) - 1) sz.add(s); } sz.sort(Collections.reverseOrder()); int k = ri(1, 6);
            same(k <= sz.size() ? sz.get(k - 1) : -1, Layer3Problems.lc3319KThLargestPerfectSubtreeSizeInBinaryTree(copyTree(r), k), levels(r), k);
        }
    }

    // 3321 Find X-Sum of All K-Long Subarrays II: count each window afresh and sort
    static void p3321() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 14), 1, t % 2 == 0 ? 6 : 1000000000); if (t % 2 == 1) for (int i = 0; i < a.length; i++) if (rb()) a[i] = a[0]; int k = ri(1, a.length), x = ri(1, k); long[] e = new long[a.length - k + 1]; for (int s = 0; s + k <= a.length; s++) { Map<Integer, Integer> f = new HashMap<>(); for (int i = s; i < s + k; i++) f.merge(a[i], 1, Integer::sum); List<Integer> keys = new ArrayList<>(f.keySet()); keys.sort((p, q) -> !f.get(p).equals(f.get(q)) ? f.get(q) - f.get(p) : Integer.compare(q, p)); for (int i = 0; i < Math.min(x, keys.size()); i++) e[s] += (long) keys.get(i) * f.get(keys.get(i)); } same(e, Layer3Problems.lc3321FindXSumOfAllKLongSubarraysII(copy(a), k, x), a, k, x); } }

    // 3327 Check if DFS Strings Are Palindromes: build each node's string by recursion and reverse it
    static String dfs3327(int u, List<List<Integer>> kids, String s) { StringBuilder b = new StringBuilder(); for (int v : kids.get(u)) b.append(dfs3327(v, kids, s)); return b.append(s.charAt(u)).toString(); }
    static void p3327() { for (int t = 0; t < 300; t++) { int n = ri(1, 12); int[] par = new int[n]; par[0] = -1; for (int i = 1; i < n; i++) par[i] = ri(0, i - 1); String s = rs(n, "ab"); List<List<Integer>> kids = new ArrayList<>(); for (int i = 0; i < n; i++) kids.add(new ArrayList<>()); for (int i = 1; i < n; i++) kids.get(par[i]).add(i); boolean[] e = new boolean[n]; for (int u = 0; u < n; u++) { String x = dfs3327(u, kids, s); e[u] = x.equals(new StringBuilder(x).reverse().toString()); } same(e, Layer3Problems.lc3327CheckIfDfsStringsArePalindromes(copy(par), s), par, s); } }

    // 3333 Find the Original Typed String II: every choice of how much of each run was meant
    static void p3333() { for (int t = 0; t < 300; t++) { String w = rs(ri(1, 10), "aab"); List<Integer> runs = new ArrayList<>(); for (int i = 0; i < w.length(); ) { int j = i; while (j < w.length() && w.charAt(j) == w.charAt(i)) j++; runs.add(j - i); i = j; } int k = ri(1, w.length()); long e = 0; int total = 1; for (int r : runs) total *= r; for (int x = 0; x < total; x++) { int xx = x, len = 0; for (int r : runs) { len += xx % r + 1; xx /= r; } if (len >= k) e++; } same(e % 1000000007L, Layer3Problems.lc3333FindTheOriginalTypedStringII(w, k), w, k); } }

    // 3334 Find the Maximum Factor Score of Array: GCD and LCM with BigInteger after each removal
    static void p3334() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 8), 1, 30); java.math.BigInteger best = java.math.BigInteger.ZERO; for (int skip = -1; skip < a.length; skip++) { java.math.BigInteger g = java.math.BigInteger.ZERO, l = java.math.BigInteger.ONE; boolean any = false; for (int i = 0; i < a.length; i++) if (i != skip) { java.math.BigInteger x = java.math.BigInteger.valueOf(a[i]); g = g.gcd(x); l = l.multiply(x).divide(l.gcd(x)); any = true; } if (any) best = best.max(g.multiply(l)); } same(best.longValue(), Layer3Problems.lc3334FindTheMaximumFactorScoreOfArray(copy(a)), a); } }

    // 3335 Total Characters in String After Transformations I: rewrite the text itself each round
    static void p3335() { for (int t = 0; t < 200; t++) { String s = rs(ri(1, 6), "axyz"); int r = ri(1, 30); String cur = s; for (int i = 0; i < r && cur.length() < 400000; i++) { StringBuilder b = new StringBuilder(); for (char c : cur.toCharArray()) b.append(c == 'z' ? "ab" : String.valueOf((char) (c + 1))); cur = b.toString(); } if (cur.length() >= 400000) continue; same((long) cur.length(), Layer3Problems.lc3335TotalCharactersInStringAfterTransformationsI(s, r), s, r); } }

    // 3336 Find the Number of Subsequences With Equal GCD: put each value in the first, the second or neither
    static void p3336() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 8), 1, 12); long e = 0; int total = 1; for (int i = 0; i < a.length; i++) total *= 3; for (int x = 0; x < total; x++) { int xx = x; long g1 = 0, g2 = 0; boolean h1 = false, h2 = false; for (int v : a) { int c = xx % 3; xx /= 3; if (c == 1) { g1 = java.math.BigInteger.valueOf(g1).gcd(java.math.BigInteger.valueOf(v)).longValue(); h1 = true; } if (c == 2) { g2 = java.math.BigInteger.valueOf(g2).gcd(java.math.BigInteger.valueOf(v)).longValue(); h2 = true; } } if (h1 && h2 && g1 == g2) e++; } same(e % 1000000007L, Layer3Problems.lc3336FindTheNumberOfSubsequencesWithEqualGcd(copy(a)), a); } }

    // 3346 Maximum Frequency After Operations I: every target value and every set of entries to nudge
    static void p3346() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 8), 1, 12); int k = ri(0, 3), ops = ri(0, a.length); int e = 0; for (int v = 0; v <= 15; v++) for (int m = 0; m < (1 << a.length); m++) { if (Integer.bitCount(m) > ops) continue; int c = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1 ? Math.abs(a[i] - v) <= k : a[i] == v) c++; e = Math.max(e, c); } same(e, Layer3Problems.lc3346MaximumFrequencyOfAnElementAfterPerformingOperationsI(copy(a), k, ops), a, k, ops); } }

    // 3364 Minimum Positive Sum Subarray: every stretch of allowed length
    static void p3364() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), -5, 5); int l = ri(1, a.length), r = ri(l, a.length); long e = Long.MAX_VALUE; for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; int len = j - i + 1; if (len >= l && len <= r && s > 0) e = Math.min(e, s); } } same(e == Long.MAX_VALUE ? -1L : e, Layer3Problems.lc3364MinimumPositiveSumSubarray(list(a), l, r), a, l, r); } }

    // 3367 Maximize Sum of Weights after Edge Removals: every set of edges to keep
    static void p3367() { for (int t = 0; t < 300; t++) { int n = ri(2, 9); int[][] te = treeEdges(n); int[][] ed = new int[te.length][]; for (int i = 0; i < te.length; i++) ed[i] = new int[]{te[i][0], te[i][1], ri(1, 20)}; int k = ri(1, 3); long e = 0; for (int m = 0; m < (1 << ed.length); m++) { int[] deg = new int[n]; long s = 0; for (int i = 0; i < ed.length; i++) if ((m >> i & 1) == 1) { deg[ed[i][0]]++; deg[ed[i][1]]++; s += ed[i][2]; } boolean ok = true; for (int d : deg) if (d > k) ok = false; if (ok) e = Math.max(e, s); } same(e, Layer3Problems.lc3367MaximizeSumOfWeightsAfterEdgeRemovals(copy(ed), k), ed, k); } }

    // 3376 Minimum Time to Break Locks I: every order of the locks, minute by minute
    static void p3376() { for (int t = 0; t < 200; t++) { int n = ri(1, 7); int[] s = ia(n, 1, 20); int K = ri(1, 5); long e = Long.MAX_VALUE; for (int[] p : perms(n)) { long time = 0; int x = 1; for (int i : p) { long energy = 0; while (energy < s[i]) { time++; energy += x; } x += K; } e = Math.min(e, time); } same(e, Layer3Problems.lc3376MinimumTimeToBreakLocksI(list(s), K), s, K); } }

    // 3380 Maximum Area Rectangle With Point Constraints I: every pair of x values and pair of y values
    static void p3380() {
        for (int t = 0; t < 300; t++) {
            Set<String> seen = new HashSet<>(); List<int[]> pts = new ArrayList<>(); int n = ri(1, 10); while (pts.size() < n) { int x = ri(0, 4), y = ri(0, 4); if (seen.add(x + "," + y)) pts.add(new int[]{x, y}); } int[][] p = pts.toArray(new int[0][]); int e = -1;
            for (int x1 = 0; x1 <= 4; x1++) for (int x2 = x1 + 1; x2 <= 4; x2++) for (int y1 = 0; y1 <= 4; y1++) for (int y2 = y1 + 1; y2 <= 4; y2++) { if (!seen.contains(x1 + "," + y1) || !seen.contains(x1 + "," + y2) || !seen.contains(x2 + "," + y1) || !seen.contains(x2 + "," + y2)) continue; int in = 0; for (int[] q : p) if (q[0] >= x1 && q[0] <= x2 && q[1] >= y1 && q[1] <= y2) in++; if (in == 4) e = Math.max(e, (x2 - x1) * (y2 - y1)); }
            same(e, Layer3Problems.lc3380MaximumAreaRectangleWithPointConstraintsI(copy(p)), p);
        }
    }

    // 3381 Maximum Subarray Sum With Length Divisible by K: every stretch of a fitting length
    static void p3381() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), -10, 10); int k = ri(1, a.length); long e = Long.MIN_VALUE; for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if ((j - i + 1) % k == 0) e = Math.max(e, s); } } same(e, Layer3Problems.lc3381MaximumSubarraySumWithLengthDivisibleByK(copy(a), k), a, k); } }

    // 3388 Count Beautiful Splits in an Array: every pair of cuts, parts compared directly
    static void p3388() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 0, 2); int n = a.length; long e = 0; for (int i = 1; i < n; i++) for (int j = i + 1; j < n; j++) { int[] p1 = Arrays.copyOfRange(a, 0, i), p2 = Arrays.copyOfRange(a, i, j), p3 = Arrays.copyOfRange(a, j, n); boolean f = p1.length <= p2.length && Arrays.equals(p1, Arrays.copyOf(p2, p1.length)); boolean s = p2.length <= p3.length && Arrays.equals(p2, Arrays.copyOf(p3, p2.length)); if (f || s) e++; } same(e, Layer3Problems.lc3388CountBeautifulSplitsInAnArray(copy(a)), a); } }

    // 3389 Minimum Operations to Make Character Frequencies Equal: a search over letter counts, one delete, insert or next-letter change per step
    static void p3389() {
        for (int t = 0; t < 100; t++) {
            String s = rs(ri(1, 6), "abc"); int L = 6; int[] c0 = new int[L]; for (char c : s.toCharArray()) c0[c - 'a']++; Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(c0); d.put(Arrays.toString(c0), 0); long e = -1;
            while (!q.isEmpty()) { int[] x = q.poll(); int dd = d.get(Arrays.toString(x)); int g = 0; boolean ok = true; for (int v : x) if (v > 0) { if (g == 0) g = v; else if (v != g) ok = false; } if (ok) { e = dd; break; } int tot = 0; for (int v : x) tot += v; for (int i = 0; i < L; i++) { if (x[i] > 0) { int[] y = x.clone(); y[i]--; if (d.putIfAbsent(Arrays.toString(y), dd + 1) == null) q.add(y); if (i + 1 < L) { int[] z = x.clone(); z[i]--; z[i + 1]++; if (d.putIfAbsent(Arrays.toString(z), dd + 1) == null) q.add(z); } } if (tot < 8) { int[] y = x.clone(); y[i]++; if (d.putIfAbsent(Arrays.toString(y), dd + 1) == null) q.add(y); } } }
            same(e, Layer3Problems.lc3389MinimumOperationsToMakeCharacterFrequenciesEqual(s), s);
        }
    }

    // 3396 Minimum Number of Operations to Make Elements in Array Distinct: drop three at a time until distinct
    static void p3396() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 8); List<Integer> l = list(a); long e = 0; while (new HashSet<>(l).size() != l.size()) { l = new ArrayList<>(l.subList(Math.min(3, l.size()), l.size())); e++; } same(e, Layer3Problems.lc3396MinimumNumberOfOperationsToMakeElementsInArrayDistinct(copy(a)), a); } }

    // 3404 Count Special Subsequences: every quadruple with the gaps
    static void p3404() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(7, 14), 1, 6); int n = a.length; long e = 0; for (int p = 0; p < n; p++) for (int q = p + 2; q < n; q++) for (int r = q + 2; r < n; r++) for (int s = r + 2; s < n; s++) if (a[p] * a[r] == a[q] * a[s]) e++; same(e, Layer3Problems.lc3404CountSpecialSubsequences(copy(a)), a); } }

    // 3410 Maximize Subarray Sum After Removing All Occurrences: remove each value (or none) and try every stretch
    static void p3410() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), -5, 5); long e = Long.MIN_VALUE; List<Integer> opts = new ArrayList<>(new HashSet<>(list(a))); opts.add(null); for (Integer v : opts) { List<Integer> b = new ArrayList<>(); for (int x : a) if (v == null || x != v) b.add(x); if (b.isEmpty()) continue; for (int i = 0; i < b.size(); i++) { long s = 0; for (int j = i; j < b.size(); j++) { s += b.get(j); e = Math.max(e, s); } } } same(e, Layer3Problems.lc3410MaximizeSubarraySumAfterRemovingAllOccurrencesOfOneElement(copy(a)), a); } }

    // 3411 Maximum Subarray With Equal Products: every stretch with BigInteger product, GCD and LCM
    static void p3411() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(2, 10), 1, 10); int e = 0; for (int i = 0; i < a.length; i++) { java.math.BigInteger p = java.math.BigInteger.ONE, g = java.math.BigInteger.ZERO, l = java.math.BigInteger.ONE; for (int j = i; j < a.length; j++) { java.math.BigInteger x = java.math.BigInteger.valueOf(a[j]); p = p.multiply(x); g = g.gcd(x); l = l.multiply(x).divide(l.gcd(x)); if (p.equals(g.multiply(l))) e = Math.max(e, j - i + 1); } } same(e, Layer3Problems.lc3411MaximumSubarrayWithEqualProducts(copy(a)), a); } }

    // 3434 Maximum Frequency After Subarray Operation: every stretch and every amount
    static void p3434() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 10), 1, 5); int k = ri(1, 5); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) for (int x = -5; x <= 5; x++) { long c = 0; for (int p = 0; p < a.length; p++) if ((p >= i && p <= j ? a[p] + x : a[p]) == k) c++; e = Math.max(e, c); } same(e, Layer3Problems.lc3434MaximumFrequencyAfterSubarrayOperation(copy(a), k), a, k); } }

    // 3440 Reschedule Meetings for Maximum Free Time II: move each meeting to every free start, order free to change
    static void p3440() {
        for (int t = 0; t < 200; t++) {
            int T = ri(2, 14); List<int[]> m = new ArrayList<>(); int at = 0; while (at < T && m.size() < 4) { int s = at + ri(0, 2); if (s >= T) break; int e2 = Math.min(T, s + ri(1, 3)); m.add(new int[]{s, e2}); at = e2; } if (m.isEmpty()) continue; int n = m.size(); int[] st = new int[n], en = new int[n]; for (int i = 0; i < n; i++) { st[i] = m.get(i)[0]; en[i] = m.get(i)[1]; }
            long e = 0; for (int mv = -1; mv < n; mv++) { int len = mv < 0 ? 0 : en[mv] - st[mv]; for (int s = 0; s + len <= T; s++) { if (mv < 0 && s > 0) break; boolean[] busy = new boolean[T]; boolean ok = true; for (int i = 0; i < n; i++) { int a = i == mv ? s : st[i], b = i == mv ? s + len : en[i]; for (int x = a; x < b; x++) { if (busy[x]) ok = false; busy[x] = true; } } if (!ok) continue; e = Math.max(e, free3439(busy)); } }
            same(e, Layer3Problems.lc3440RescheduleMeetingsForMaximumFreeTimeII(T, copy(st), copy(en)), T, st, en);
        }
    }

    // 3444 Minimum Increments for Target Multiples: give every target to some value, each value rising to the first multiple of its targets' LCM
    static void p3444() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 4), 1, 20), tg = ia(ri(1, 3), 1, 8); int n = a.length, m = tg.length; long e = Long.MAX_VALUE; int total = 1; for (int i = 0; i < m; i++) total *= n; for (int x = 0; x < total; x++) { long[] l = new long[n]; Arrays.fill(l, 1); int xx = x; for (int j = 0; j < m; j++) { int i = xx % n; xx /= n; java.math.BigInteger A = java.math.BigInteger.valueOf(l[i]), B = java.math.BigInteger.valueOf(tg[j]); l[i] = A.multiply(B).divide(A.gcd(B)).longValue(); } long c = 0; for (int i = 0; i < n; i++) { long v = a[i]; while (v % l[i] != 0) { v++; c++; } } e = Math.min(e, c); } same(e, Layer3Problems.lc3444MinimumIncrementsForTargetMultiplesInAnArray(copy(a), copy(tg)), a, tg); } }

    // 3445 Maximum Difference Between Even and Odd Frequency II: every stretch and every pair of digits
    static void p3445() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(3, 12), "01234".substring(0, ri(2, 5))); int k = ri(1, s.length()); long e = Long.MIN_VALUE;
            for (int i = 0; i < s.length(); i++) for (int j = i + k - 1; j < s.length(); j++) { int[] f = new int[5]; for (int x = i; x <= j; x++) f[s.charAt(x) - '0']++; for (int a = 0; a < 5; a++) for (int b = 0; b < 5; b++) if (f[a] % 2 == 1 && f[b] > 0 && f[b] % 2 == 0) e = Math.max(e, f[a] - f[b]); }
            if (e == Long.MIN_VALUE) continue; same(e, Layer3Problems.lc3445MaximumDifferenceBetweenEvenAndOddFrequencyII(s, k), s, k);
        }
    }

    // 3458 Select K Disjoint Special Substrings: list every special stretch, then the most that do not overlap
    static int most3458(List<int[]> sp, int i, int end) { if (i == sp.size()) return 0; int skip = most3458(sp, i + 1, end); int[] x = sp.get(i); return x[0] > end ? Math.max(skip, 1 + most3458(sp, i + 1, x[1])) : skip; }
    static void p3458() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(2, 10), "abcd"); int k = ri(0, 4); List<int[]> sp = new ArrayList<>();
            for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) { if (i == 0 && j == s.length() - 1) continue; boolean ok = true; for (int x = i; x <= j; x++) { char c = s.charAt(x); if (s.indexOf(c) < i || s.lastIndexOf(c) > j) ok = false; } if (ok) sp.add(new int[]{i, j}); }
            sp.sort((x, y) -> x[0] - y[0]); same(k == 0 || most3458(sp, 0, -1) >= k, Layer3Problems.lc3458SelectKDisjointSpecialSubstrings(s, k), s, k);
        }
    }

    // 3471 Find the Largest Almost Missing Integer: count the windows that hold each value
    static void p3471() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 0, 8); int k = ri(1, a.length); long e = -1; for (int v : new HashSet<>(list(a))) { int w = 0; for (int i = 0; i + k <= a.length; i++) { boolean has = false; for (int j = i; j < i + k; j++) if (a[j] == v) has = true; if (has) w++; } if (w == 1) e = Math.max(e, v); } same(e, Layer3Problems.lc3471FindTheLargestAlmostMissingInteger(copy(a), k), a, k); } }

    // ---- chunk 33: 25 problems, Layer3Problems.java from line 12134 (problem 3473) to problem 3700
    // 3473 Sum of K Subarrays With Length at Least M: from each place, skip it or start a stretch of any allowed length
    static long best3473(int[] a, int i, int k, int m, Map<String, Long> memo) {
        if (k == 0) return 0; if (a.length - i < k * m) return Long.MIN_VALUE / 4; String key = i + "," + k; Long c = memo.get(key); if (c != null) return c;
        long b = best3473(a, i + 1, k, m, memo); long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (j - i + 1 >= m) { long r = best3473(a, j + 1, k - 1, m, memo); if (r > Long.MIN_VALUE / 4) b = Math.max(b, s + r); } }
        memo.put(key, b); return b;
    }
    static void p3473() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), -10, 10); int m = ri(1, 3), k = ri(1, Math.max(1, a.length / m)); if (k * m > a.length) continue; same(best3473(a, 0, k, m, new HashMap<>()), Layer3Problems.lc3473SumOfKSubarraysWithLengthAtLeastM(copy(a), k, m), a, k, m); } }

    // 3485 Longest Common Prefix of K Strings After Removal: count every prefix of the words left
    static void p3485() {
        for (int t = 0; t < 300; t++) {
            String[] w = new String[ri(1, 8)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 4), "ab"); int k = ri(1, w.length); int[] e = new int[w.length];
            for (int i = 0; i < w.length; i++) { Map<String, Integer> f = new HashMap<>(); int left = 0; for (int j = 0; j < w.length; j++) if (j != i) { left++; for (int L = 1; L <= w[j].length(); L++) f.merge(w[j].substring(0, L), 1, Integer::sum); } if (left < k) continue; for (String p : f.keySet()) if (f.get(p) >= k) e[i] = Math.max(e[i], p.length()); }
            same(e, Layer3Problems.lc3485LongestCommonPrefixOfKStringsAfterRemoval(w.clone(), k), w, k);
        }
    }

    // 3488 Closest Equal Element Queries: every other place, distance taken both ways round
    static void p3488() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 4); int n = a.length; int[] q = ia(ri(1, 5), 0, n - 1); int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { e[i] = -1; for (int j = 0; j < n; j++) if (j != q[i] && a[j] == a[q[i]]) { int d = Math.abs(j - q[i]); d = Math.min(d, n - d); if (e[i] < 0 || d < e[i]) e[i] = d; } } same(e, Layer3Problems.lc3488ClosestEqualElementQueries(copy(a), copy(q)), a, q); } }

    // 3503 Longest Palindrome After Substring Concatenation I: every piece of each, joined and reversed
    static void p3503() { for (int t = 0; t < 200; t++) { String s = rs(ri(1, 6), "abc"), u = rs(ri(1, 6), "abc"); int e = 0; for (int i = 0; i <= s.length(); i++) for (int j = i; j <= s.length(); j++) for (int a = 0; a <= u.length(); a++) for (int b = a; b <= u.length(); b++) { String c = s.substring(i, j) + u.substring(a, b); if (c.equals(new StringBuilder(c).reverse().toString())) e = Math.max(e, c.length()); } same(e, Layer3Problems.lc3503LongestPalindromeAfterSubstringConcatenationI(s, u), s, u); } }

    // 3510 Minimum Pair Removal to Sort Array II: merge the leftmost smallest-sum pair until the row never falls
    static void p3510() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), -5, 5); List<Long> l = new ArrayList<>(); for (int x : a) l.add((long) x); int e = 0; while (true) { boolean ok = true; for (int i = 1; i < l.size(); i++) if (l.get(i) < l.get(i - 1)) ok = false; if (ok) break; int b = 0; for (int i = 1; i + 1 < l.size(); i++) if (l.get(i) + l.get(i + 1) < l.get(b) + l.get(b + 1)) b = i; l.set(b, l.get(b) + l.get(b + 1)); l.remove(b + 1); e++; } same(e, Layer3Problems.lc3510MinimumPairRemovalToSortArrayII(copy(a)), a); } }

    // 3524 Find X Value of Array I: every stretch's product remainder
    static void p3524() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 1000000000); int k = ri(1, 5); long[] e = new long[k]; for (int i = 0; i < a.length; i++) { long p = 1; for (int j = i; j < a.length; j++) { p = p * (a[j] % k) % k; e[(int) p]++; } } same(e, Layer3Problems.lc3524FindXValueOfArrayI(copy(a), k), a, k); } }

    // 3530 Maximum Profit from Valid Topological Order in DAG: every order that keeps the edges
    static void p3530() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 7); int[] sc = ia(n, 1, 20); int[] rank = perm(n); List<int[]> ed = new ArrayList<>(); for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (rank[i] < rank[j] && ri(0, 3) == 0) ed.add(new int[]{i, j});
            long e = Long.MIN_VALUE; for (int[] p : perms(n)) { int[] pos = new int[n]; for (int i = 0; i < n; i++) pos[p[i]] = i; boolean ok = true; for (int[] x : ed) if (pos[x[0]] > pos[x[1]]) ok = false; if (!ok) continue; long s = 0; for (int i = 0; i < n; i++) s += (long) sc[p[i]] * (i + 1); e = Math.max(e, s); }
            same(e, Layer3Problems.lc3530MaximumProfitFromValidTopologicalOrderInDag(n, ed.toArray(new int[0][]), copy(sc)), n, ed, sc);
        }
    }

    // 3531 Count Covered Buildings: look in all four directions for another building
    static void p3531() { for (int t = 0; t < 300; t++) { int n = ri(1, 5); Set<String> seen = new HashSet<>(); List<int[]> b = new ArrayList<>(); int cnt = ri(1, n * n); for (int i = 0; i < cnt; i++) { int x = ri(1, n), y = ri(1, n); if (seen.add(x + "," + y)) b.add(new int[]{x, y}); } int e = 0; for (int[] p : b) { boolean l = false, r = false, u = false, d = false; for (int[] q : b) { if (q[1] == p[1] && q[0] < p[0]) l = true; if (q[1] == p[1] && q[0] > p[0]) r = true; if (q[0] == p[0] && q[1] < p[1]) d = true; if (q[0] == p[0] && q[1] > p[1]) u = true; } if (l && r && u && d) e++; } same(e, Layer3Problems.lc3531CountCoveredBuildings(n, b.toArray(new int[0][])), n, b); } }

    // 3533 Concatenated Divisibility: every order, joined as a BigInteger, smallest list kept
    static void p3533() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 6), 1, 120); int k = ri(1, 12); int[] best = null; for (int[] p : perms(a.length)) { int[] o = new int[a.length]; StringBuilder b = new StringBuilder(); for (int i = 0; i < a.length; i++) { o[i] = a[p[i]]; b.append(o[i]); } if (new java.math.BigInteger(b.toString()).mod(java.math.BigInteger.valueOf(k)).signum() == 0 && (best == null || Arrays.compare(o, best) < 0)) best = o; } same(best == null ? new int[0] : best, Layer3Problems.lc3533ConcatenatedDivisibility(copy(a), k), a, k); } }

    // 3548 Equal Sum Grid Partition II: every cut, every single cell left out, the part checked for staying connected
    static boolean conn3548(boolean[][] in) { int R = in.length, C = in[0].length, total = 0, sr = -1, sc = -1; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (in[r][c]) { total++; sr = r; sc = c; } if (total == 0) return true; boolean[][] seen = new boolean[R][C]; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc}); seen[sr][sc] = true; int got = 0; while (!q.isEmpty()) { int[] x = q.poll(); got++; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int r = x[0] + d[0], c = x[1] + d[1]; if (r >= 0 && r < R && c >= 0 && c < C && in[r][c] && !seen[r][c]) { seen[r][c] = true; q.add(new int[]{r, c}); } } } return got == total; }
    static void p3548() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 4), C = ri(1, 4); if (R * C < 2) { C = 2; } int[][] g = grid(R, C, 1, 4); boolean e = false;
            for (int dir = 0; dir < 2; dir++) { int lim = dir == 0 ? R : C; for (int cut = 1; cut < lim; cut++) { boolean[][] a = new boolean[R][C]; long sa = 0, sb = 0; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { a[r][c] = dir == 0 ? r < cut : c < cut; if (a[r][c]) sa += g[r][c]; else sb += g[r][c]; } if (sa == sb) e = true; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { boolean side = a[r][c]; long mine = side ? sa : sb, other = side ? sb : sa; if (mine - g[r][c] != other) continue; boolean[][] part = new boolean[R][C]; for (int y = 0; y < R; y++) for (int x = 0; x < C; x++) part[y][x] = a[y][x] == side && !(y == r && x == c); if (conn3548(part)) e = true; } } }
            same(e, Layer3Problems.lc3548EqualSumGridPartitionII(copy(g)), g);
        }
    }

    // 3557 Find Maximum Number of Non Intersecting Substrings: from each place, skip it or take any fitting stretch
    static void p3557() { for (int t = 0; t < 300; t++) { String w = rs(ri(1, 16), "abc"); int n = w.length(); int[] f = new int[n + 1]; for (int i = n - 1; i >= 0; i--) { f[i] = f[i + 1]; for (int j = i + 3; j < n; j++) if (w.charAt(i) == w.charAt(j)) f[i] = Math.max(f[i], 1 + f[j + 1]); } same(f[0], Layer3Problems.lc3557FindMaximumNumberOfNonIntersectingSubstrings(w), w); } }

    // 3569 Maximize Count of Distinct Primes After Split: after each change try every cut with sets
    static void p3569() {
        for (int t = 0; t < 200; t++) {
            int[] a = ia(ri(2, 9), 1, 12); int[][] q = new int[ri(1, 5)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, a.length - 1), ri(1, 12)}; int[] cur = copy(a); int[] e = new int[q.length];
            for (int i = 0; i < q.length; i++) { cur[q[i][0]] = q[i][1]; for (int k = 1; k < cur.length; k++) { Set<Integer> l = new HashSet<>(), r = new HashSet<>(); for (int x = 0; x < cur.length; x++) if (isPrime1175(cur[x])) (x < k ? l : r).add(cur[x]); e[i] = Math.max(e[i], l.size() + r.size()); } }
            same(e, Layer3Problems.lc3569MaximizeCountOfDistinctPrimesAfterSplit(copy(a), copy(q)), a, q);
        }
    }

    // 3572 Maximize Y-Sum by Picking a Triplet of Distinct X-Values: every triple
    static void p3572() { for (int t = 0; t < 300; t++) { int n = ri(1, 10); int[] x = ia(n, 1, 4), y = ia(n, 1, 20); long e = -1; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) if (x[i] != x[j] && x[j] != x[k] && x[i] != x[k]) e = Math.max(e, (long) y[i] + y[j] + y[k]); same(e, Layer3Problems.lc3572MaximizeYSumByPickingATripletOfDistinctXValues(copy(x), copy(y)), x, y); } }

    // 3583 Count Special Triplets: every triple
    static void p3583() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(3, 14), 0, 4); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] == 2 * a[j] && a[k] == 2 * a[j]) e++; same(e, Layer3Problems.lc3583CountSpecialTriplets(copy(a)), a); } }

    // 3588 Find Maximum Area of a Triangle: every triple with a side along an axis, twice the area by the cross product
    static void p3588() { for (int t = 0; t < 300; t++) { int[][] p = new int[ri(1, 9)][]; for (int i = 0; i < p.length; i++) p[i] = new int[]{ri(0, 6), ri(0, 6)}; long e = 0; for (int i = 0; i < p.length; i++) for (int j = 0; j < p.length; j++) for (int k = 0; k < p.length; k++) { if (i == j || j == k || i == k) continue; if (p[i][0] != p[j][0] && p[i][1] != p[j][1]) continue; long cr = Math.abs((long) (p[j][0] - p[i][0]) * (p[k][1] - p[i][1]) - (long) (p[j][1] - p[i][1]) * (p[k][0] - p[i][0])); e = Math.max(e, cr); } same(e == 0 ? -1L : e, Layer3Problems.lc3588FindMaximumAreaOfATriangle(copy(p)), p); } }

    // 3591 Check if Any Element Has Prime Frequency: count and test each count
    static void p3591() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 4); Map<Integer, Integer> f = new HashMap<>(); for (int x : a) f.merge(x, 1, Integer::sum); boolean e = false; for (int c : f.values()) if (isPrime1175(c)) e = true; same(e, Layer3Problems.lc3591CheckIfAnyElementHasPrimeFrequency(copy(a)), a); } }

    // 3598 Longest Common Prefix Between Adjacent Strings After Removals: remove each word and compare the new neighbours
    static void p3598() { for (int t = 0; t < 300; t++) { String[] w = new String[ri(1, 8)]; for (int i = 0; i < w.length; i++) w[i] = rs(ri(1, 4), "ab"); int[] e = new int[w.length]; for (int i = 0; i < w.length; i++) { List<String> l = new ArrayList<>(); for (int j = 0; j < w.length; j++) if (j != i) l.add(w[j]); for (int j = 0; j + 1 < l.size(); j++) { int c = 0; while (c < l.get(j).length() && c < l.get(j + 1).length() && l.get(j).charAt(c) == l.get(j + 1).charAt(c)) c++; e[i] = Math.max(e[i], c); } } same(e, Layer3Problems.lc3598LongestCommonPrefixBetweenAdjacentStringsAfterRemovals(w.clone()), w); } }

    // 3599 Partition Array to Minimize XOR: every way to cut into exactly k pieces
    static void p3599() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 0, 15); int n = a.length, k = ri(1, n); long e = Long.MAX_VALUE; for (int m = 0; m < (1 << (n - 1)); m++) { if (Integer.bitCount(m) != k - 1) continue; long worst = 0; int x = 0; for (int i = 0; i < n; i++) { x ^= a[i]; if (i == n - 1 || (m >> i & 1) == 1) { worst = Math.max(worst, x); x = 0; } } e = Math.min(e, worst); } same(e, Layer3Problems.lc3599PartitionArrayToMinimizeXor(copy(a), k), a, k); } }

    // 3628 Maximum Number of Subsequences After One Inserting: insert each letter at each place (or nothing) and count every LCT
    static long lct3628(String s) { long c = 0; for (int i = 0; i < s.length(); i++) if (s.charAt(i) == 'L') for (int j = i + 1; j < s.length(); j++) if (s.charAt(j) == 'C') for (int k = j + 1; k < s.length(); k++) if (s.charAt(k) == 'T') c++; return c; }
    static void p3628() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 10), "LCTX"); long e = lct3628(s); for (int i = 0; i <= s.length(); i++) for (char c : "LCT".toCharArray()) e = Math.max(e, lct3628(s.substring(0, i) + c + s.substring(i))); same(e, Layer3Problems.lc3628MaximumNumberOfSubsequencesAfterOneInserting(s), s); } }

    // 3640 Trionic Array II: every stretch and every pair of turning points
    static void p3640() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(4, 10), -6, 6); int n = a.length; long e = Long.MIN_VALUE;
            for (int l = 0; l < n; l++) for (int p = l + 1; p < n; p++) for (int q = p + 1; q < n; q++) for (int r = q + 1; r < n; r++) { boolean ok = true; for (int i = l; i < p; i++) if (a[i] >= a[i + 1]) ok = false; for (int i = p; i < q; i++) if (a[i] <= a[i + 1]) ok = false; for (int i = q; i < r; i++) if (a[i] >= a[i + 1]) ok = false; if (!ok) continue; long s = 0; for (int i = l; i <= r; i++) s += a[i]; e = Math.max(e, s); }
            if (e == Long.MIN_VALUE) continue; same(e, Layer3Problems.lc3640TrionicArrayII(copy(a)), a);
        }
    }

    // 3652 Best Time to Buy and Sell Stock using Strategy: rewrite each window for real and add up
    static void p3652() { for (int t = 0; t < 300; t++) { int n = ri(2, 10); int[] p = ia(n, 1, 20), s = ia(n, -1, 1); int k = 2 * ri(1, n / 2); long e = Long.MIN_VALUE; for (int l = -1; l + k <= n; l++) { int[] st = s.clone(); if (l >= 0) for (int i = 0; i < k; i++) st[l + i] = i < k / 2 ? 0 : 1; long v = 0; for (int i = 0; i < n; i++) v += (long) st[i] * p[i]; e = Math.max(e, v); } same(e, Layer3Problems.lc3652BestTimeToBuyAndSellStockUsingStrategy(copy(p), copy(s), k), p, s, k); } }

    // 3663 Find The Least Frequent Digit: count the digits of the text
    static void p3663() { for (int t = 0; t < 400; t++) { int n = t < 50 ? t + 1 : ri(1, 2000000000); String s = "" + n; int e = -1, ec = 99; for (int d = 0; d <= 9; d++) { int c = 0; for (char ch : s.toCharArray()) if (ch - '0' == d) c++; if (c > 0 && c < ec) { e = d; ec = c; } } same(e, Layer3Problems.lc3663FindTheLeastFrequentDigit(n), n); } }

    // 3679 Minimum Discards to Balance Inventory: every set of arrivals to throw away, every window checked
    static void p3679() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 3); int w = ri(1, a.length), m = ri(1, 3); int e = a.length; for (int mask = 0; mask < (1 << a.length); mask++) { if (Integer.bitCount(mask) >= e) continue; boolean ok = true; for (int i = 0; i < a.length && ok; i++) { Map<Integer, Integer> c = new HashMap<>(); for (int j = Math.max(0, i - w + 1); j <= i; j++) if ((mask >> j & 1) == 0 && c.merge(a[j], 1, Integer::sum) > m) ok = false; } if (ok) e = Integer.bitCount(mask); } same(e, Layer3Problems.lc3679MinimumDiscardsToBalanceInventory(copy(a), w, m), a, w, m); } }

    // 3698 Split Array With Minimum Difference: every split, both parts checked
    static void p3698() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(2, 10), 1, 10); if (t % 3 == 0) { a = sorted(distinct(ri(2, 9), 1, 30)); int peak = ri(0, a.length - 1); List<Integer> l = new ArrayList<>(); for (int i = 0; i <= peak; i++) l.add(a[i]); for (int i = a.length - 1; i > peak; i--) l.add(a[i]); a = arr(l); } long e = Long.MAX_VALUE; for (int i = 0; i + 1 < a.length; i++) { boolean ok = true; for (int j = 1; j <= i; j++) if (a[j - 1] >= a[j]) ok = false; for (int j = i + 2; j < a.length; j++) if (a[j - 1] <= a[j]) ok = false; if (!ok) continue; long s1 = 0, s2 = 0; for (int j = 0; j < a.length; j++) if (j <= i) s1 += a[j]; else s2 += a[j]; e = Math.min(e, Math.abs(s1 - s2)); } same(e == Long.MAX_VALUE ? -1L : e, Layer3Problems.lc3698SplitArrayWithMinimumDifference(copy(a)), a); } }

    // 3700 Number of ZigZag Arrays II: list every array for small sizes
    static void p3700() {
        for (int n = 1; n <= 7; n++) for (int l = 1; l <= 3; l++) for (int r = l; r <= l + 3; r++) {
            int m = r - l + 1; int total = 1; for (int i = 0; i < n; i++) total *= m; long e = 0;
            for (int x = 0; x < total; x++) { int[] v = new int[n]; int xx = x; for (int i = 0; i < n; i++) { v[i] = xx % m; xx /= m; } boolean ok = true; for (int i = 1; i < n; i++) if (v[i] == v[i - 1]) ok = false; for (int i = 2; i < n; i++) if ((v[i - 2] < v[i - 1]) == (v[i - 1] < v[i])) ok = false; if (ok) e++; }
            same(e, Layer3Problems.lc3700NumberOfZigzagArraysII(n, l, r), n, l, r);
        }
    }

    // ---- chunk 34: 5 problems, Layer3Problems.java from line 12664 (problem 3709) to problem 3741
    // 3709 Design Exam Scores Tracker: keep the records in a list and add up the ones in range
    static void p3709() { for (int t = 0; t < 200; t++) { Layer3Problems.lc3709ExamTracker tr = new Layer3Problems.lc3709ExamTracker(); List<int[]> rec = new ArrayList<>(); int time = 0; for (int s = 0; s < 30; s++) { if (rb()) { time += ri(1, 3); int sc = ri(1, 1000000000); tr.record(time, sc); rec.add(new int[]{time, sc}); } else { int a = ri(0, time + 2), b = ri(a, time + 3); long e = 0; for (int[] x : rec) if (x[0] >= a && x[0] <= b) e += x[1]; same(e, tr.totalScore(a, b), a, b, rec.size()); } } } }

    // 3722 Lexicographically Smallest String After Reverse: every prefix and suffix reversed with StringBuilder
    static void p3722() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 10), "abc"); String e = null; for (int k = 1; k <= s.length(); k++) for (String x : new String[]{new StringBuilder(s.substring(0, k)).reverse() + s.substring(k), s.substring(0, s.length() - k) + new StringBuilder(s.substring(s.length() - k)).reverse()}) if (e == null || x.compareTo(e) < 0) e = x; same(e, Layer3Problems.lc3722LexicographicallySmallestStringAfterReverse(s), s); } }

    // 3725 Count Ways to Choose Coprime Integers from Rows: every choice of one value per row
    static void p3725() { for (int t = 0; t < 200; t++) { int R = ri(1, 5), C = ri(1, 4); int[][] g = grid(R, C, 1, 150); if (t % 2 == 0) g = grid(R, C, 1, 12); long e = 0; int total = 1; for (int i = 0; i < R; i++) total *= C; for (int x = 0; x < total; x++) { int xx = x; java.math.BigInteger gg = java.math.BigInteger.ZERO; for (int r = 0; r < R; r++) { gg = gg.gcd(java.math.BigInteger.valueOf(g[r][xx % C])); xx /= C; } if (gg.intValue() == 1) e++; } same(e % 1000000007L, Layer3Problems.lc3725CountWaysToChooseCoprimeIntegersFromRows(copy(g)), g); } }

    // 3740 and 3741 Minimum Distance Between Three Equal Elements: every triple of equal values
    static long tri3740(int[] a) { long e = Long.MAX_VALUE; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] == a[j] && a[j] == a[k]) e = Math.min(e, (long) Math.abs(i - j) + Math.abs(j - k) + Math.abs(k - i)); return e == Long.MAX_VALUE ? -1 : e; }
    static void p3740() { for (int t = 0; t < 400; t++) { int n = ri(1, 14); int[] a = ia(n, 1, Math.max(1, Math.min(n, 4))); same((int) tri3740(a), Layer3Problems.lc3740MinimumDistanceBetweenThreeEqualElementsI(copy(a)), a); } }
    static void p3741() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 4); if (t % 3 == 0) for (int i = 0; i < a.length; i++) a[i] = rb() ? 1000000000 : -1000000000 + ri(0, 1); same(tri3740(a), Layer3Problems.lc3741MinimumDistanceBetweenThreeEqualElementsII(copy(a)), a); } }

    // ==== END PROBLEMS
}
