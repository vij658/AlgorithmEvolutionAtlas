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

    // ==== END PROBLEMS
}
