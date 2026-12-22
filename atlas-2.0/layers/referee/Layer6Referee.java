// V1 · 2026-12-21 21:05 CST
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 6 (job 10): every coded problem of Layer6Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer6Referee.java && java -cp OUT Layer6Referee
public class Layer6Referee {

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
        Thread t = new Thread(null, Layer6Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer6Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 6: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS

    // ---- 43 problems, Layer6Problems.java lines 9 to 246
    // 62 Unique Paths: the binomial C(m+n-2, m-1) in BigInteger, only for grids whose answer fits the stated 2e9 bound
    static long ref62(int m, int n) {
        java.math.BigInteger r = java.math.BigInteger.ONE;
        int a = m + n - 2, b = Math.min(m - 1, n - 1);
        for (int i = 1; i <= b; i++) r = r.multiply(java.math.BigInteger.valueOf(a - b + i)).divide(java.math.BigInteger.valueOf(i));
        return r.min(java.math.BigInteger.valueOf(Long.MAX_VALUE)).longValue();
    }
    static void p62() {
        int[][] fixed = {{1, 1}, {1, 100}, {100, 1}, {3, 7}, {3, 2}, {17, 18}, {18, 17}, {2, 100}, {16, 16}};
        for (int[] f : fixed) same(ref62(f[0], f[1]), Layer6Problems.lc62UniquePaths(f[0], f[1]), f[0], f[1]);
        int done = 0;
        for (int t = 0; t < 3000 && done < 400; t++) {
            int m = t % 3 == 0 ? ri(1, 100) : ri(1, 20), n = t % 3 == 0 ? ri(1, 5) : ri(1, 20);
            if (rb()) { int x = m; m = n; n = x; }
            long r = ref62(m, n);
            if (r > 2_000_000_000L) continue;
            done++;
            same(r, Layer6Problems.lc62UniquePaths(m, n), m, n);
        }
    }

    // 79 Word Search: plain depth-first search from every cell with a visited grid
    static boolean dfs79(char[][] b, String w, int k, int i, int j, boolean[][] used) {
        if (i < 0 || j < 0 || i >= b.length || j >= b[0].length || used[i][j] || b[i][j] != w.charAt(k)) return false;
        if (k == w.length() - 1) return true;
        used[i][j] = true;
        boolean ok = dfs79(b, w, k + 1, i + 1, j, used) || dfs79(b, w, k + 1, i - 1, j, used) || dfs79(b, w, k + 1, i, j + 1, used) || dfs79(b, w, k + 1, i, j - 1, used);
        used[i][j] = false;
        return ok;
    }
    static boolean ref79(char[][] b, String w) {
        for (int i = 0; i < b.length; i++) for (int j = 0; j < b[0].length; j++) if (dfs79(b, w, 0, i, j, new boolean[b.length][b[0].length])) return true;
        return false;
    }
    static void p79() {
        same(true, Layer6Problems.lc79WordSearch(new char[][]{"ABCE".toCharArray(), "SFCS".toCharArray(), "ADEE".toCharArray()}, "ABCCED"), "ABCCED");
        same(false, Layer6Problems.lc79WordSearch(new char[][]{"ABCE".toCharArray(), "SFCS".toCharArray(), "ADEE".toCharArray()}, "ABCB"), "ABCB");
        same(true, Layer6Problems.lc79WordSearch(new char[][]{"a".toCharArray()}, "a"), "a");
        same(false, Layer6Problems.lc79WordSearch(new char[][]{"a".toCharArray()}, "aa"), "aa");
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 5), c = ri(1, 5);
            String al = t % 3 == 0 ? "ab" : t % 3 == 1 ? "abc" : "aB";
            char[][] b = cgrid(r, c, al);
            String w;
            if (t % 2 == 0) { // a real walk, maybe reusing a cell
                StringBuilder sb = new StringBuilder(); int i = ri(0, r - 1), j = ri(0, c - 1), len = ri(1, Math.min(15, r * c + 1));
                int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int k = 0; k < len; k++) { sb.append(b[i][j]); int[] s = d[ri(0, 3)]; if (i + s[0] >= 0 && i + s[0] < r && j + s[1] >= 0 && j + s[1] < c) { i += s[0]; j += s[1]; } }
                w = sb.toString();
            } else w = rs(ri(1, Math.min(15, r * c + 1)), al);
            same(ref79(b, w), Layer6Problems.lc79WordSearch(copy(b), w), b, w);
        }
    }

    // 81 Search in Rotated Sorted Array II: a linear scan
    static void p81() {
        same(true, Layer6Problems.lc81SearchInRotatedSortedArrayII(new int[]{2, 5, 6, 0, 0, 1, 2}, 0), "fixed 1");
        same(false, Layer6Problems.lc81SearchInRotatedSortedArrayII(new int[]{2, 5, 6, 0, 0, 1, 2}, 3), "fixed 2");
        same(true, Layer6Problems.lc81SearchInRotatedSortedArrayII(new int[]{1, 0, 1, 1, 1}, 0), "fixed 3");
        same(true, Layer6Problems.lc81SearchInRotatedSortedArrayII(new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 13, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, 13), "fixed 4");
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 15);
            int[] s = t % 4 == 0 ? sortedArr(n, -10000, 10000) : sortedArr(n, 0, ri(0, 5));
            int k = ri(0, n - 1);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = s[(i + k) % n];
            int target = t % 2 == 0 ? a[ri(0, n - 1)] : (t % 4 == 0 ? ri(-10000, 10000) : ri(-1, 6));
            boolean exp = false;
            for (int v : a) if (v == target) exp = true;
            same(exp, Layer6Problems.lc81SearchInRotatedSortedArrayII(copy(a), target), a, target);
        }
    }

    // 85 Maximal Rectangle: every pair of corners, checked cell by cell
    static int ref85(char[][] g) {
        int r = g.length, c = g[0].length, best = 0;
        for (int a = 0; a < r; a++) for (int b = 0; b < c; b++) for (int x = a; x < r; x++) for (int y = b; y < c; y++) {
            boolean ok = true;
            for (int i = a; i <= x && ok; i++) for (int j = b; j <= y; j++) if (g[i][j] != '1') { ok = false; break; }
            if (ok) best = Math.max(best, (x - a + 1) * (y - b + 1));
        }
        return best;
    }
    static void p85() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 6), c = ri(1, 6);
            char[][] g = cgrid(r, c, t % 4 == 0 ? "1" : t % 4 == 1 ? "0" : t % 4 == 2 ? "0111" : "01");
            same(ref85(g), Layer6Problems.lc85MaximalRectangle(copy(g)), g);
        }
    }

    // 87 Scramble String: the recursive definition straight, memoised on the pair of strings
    static boolean ref87(String a, String b, Map<String, Boolean> memo) {
        if (a.equals(b)) return true;
        String key = a + "|" + b;
        Boolean m = memo.get(key);
        if (m != null) return m;
        int n = a.length(); boolean ok = false;
        for (int i = 1; i < n && !ok; i++) {
            if (ref87(a.substring(0, i), b.substring(0, i), memo) && ref87(a.substring(i), b.substring(i), memo)) ok = true;
            else if (ref87(a.substring(0, i), b.substring(n - i), memo) && ref87(a.substring(i), b.substring(0, n - i), memo)) ok = true;
        }
        memo.put(key, ok);
        return ok;
    }
    static String scramble87(String s) {
        if (s.length() <= 1) return s;
        int i = ri(1, s.length() - 1);
        String x = scramble87(s.substring(0, i)), y = scramble87(s.substring(i));
        return rb() ? y + x : x + y;
    }
    static void p87() {
        same(true, Layer6Problems.lc87ScrambleString("great", "rgeat"), "great", "rgeat");
        same(false, Layer6Problems.lc87ScrambleString("abcde", "caebd"), "abcde", "caebd");
        same(true, Layer6Problems.lc87ScrambleString("a", "a"), "a", "a");
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            String a = rs(n, t % 2 == 0 ? "abc" : "abcdefgh"), b;
            if (t % 3 == 0) b = scramble87(a);
            else if (t % 3 == 1) { char[] c = a.toCharArray(); for (int i = c.length - 1; i > 0; i--) { int j = ri(0, i); char x = c[i]; c[i] = c[j]; c[j] = x; } b = new String(c); }
            else b = rs(n, "abc");
            same(ref87(a, b, new HashMap<>()), Layer6Problems.lc87ScrambleString(a, b), a, b);
        }
    }

    // 91 Decode Ways: try one digit or two digits at each place, memoised on the position
    static long ref91(String s, int i, long[] memo) {
        if (i == s.length()) return 1;
        if (memo[i] >= 0) return memo[i];
        long r = 0;
        if (s.charAt(i) != '0') {
            r += ref91(s, i + 1, memo);
            if (i + 1 < s.length()) { int v = Integer.parseInt(s.substring(i, i + 2)); if (v <= 26) r += ref91(s, i + 2, memo); }
        }
        return memo[i] = Math.min(r, 1L << 40);
    }
    static long r91(String s) { long[] m = new long[s.length()]; Arrays.fill(m, -1); return ref91(s, 0, m); }
    static void p91() {
        String[] fixed = {"0", "10", "12", "226", "06", "100", "101", "27", "2101", "1111111111111111111111111111111111111111111", "1201234", "301"};
        for (String s : fixed) same(r91(s), Layer6Problems.lc91DecodeWays(s), s);
        for (int t = 0; t < 400; t++) {
            String s = t % 4 == 0 ? rs(ri(1, 100), "12") + rs(0, 2, "0123") : t % 4 == 1 ? rs(ri(1, 20), "0123456789") : rs(ri(1, 30), "1206");
            long r = r91(s);
            if (r > Integer.MAX_VALUE) continue;
            same(r, Layer6Problems.lc91DecodeWays(s), s);
        }
    }

    // 96 Unique Binary Search Trees: the Catalan number C(2n, n)/(n+1) in BigInteger (only n = 1..19 exist)
    static void p96() {
        for (int n = 1; n <= 19; n++) {
            java.math.BigInteger r = java.math.BigInteger.ONE;
            for (int i = 1; i <= n; i++) r = r.multiply(java.math.BigInteger.valueOf(n + i)).divide(java.math.BigInteger.valueOf(i));
            r = r.divide(java.math.BigInteger.valueOf(n + 1));
            same(r.longValue(), Layer6Problems.lc96UniqueBinarySearchTrees(n), n);
        }
    }

    // 130 Surrounded Regions: for each O, a search of its region to see whether it reaches the border
    static char[][] ref130(char[][] b) {
        int r = b.length, c = b[0].length; char[][] out = copy(b);
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (b[i][j] == 'O') {
            boolean[][] seen = new boolean[r][c]; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{i, j}); seen[i][j] = true; boolean border = false;
            while (!q.isEmpty()) {
                int[] p = q.poll();
                if (p[0] == 0 || p[1] == 0 || p[0] == r - 1 || p[1] == c - 1) border = true;
                int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] s : d) { int x = p[0] + s[0], y = p[1] + s[1]; if (x >= 0 && y >= 0 && x < r && y < c && !seen[x][y] && b[x][y] == 'O') { seen[x][y] = true; q.add(new int[]{x, y}); } }
            }
            if (!border) out[i][j] = 'X';
        }
        return out;
    }
    static void p130() {
        for (int t = 0; t < 400; t++) {
            char[][] b = cgrid(ri(1, 7), ri(1, 7), t % 3 == 0 ? "XO" : t % 3 == 1 ? "XXO" : "XOO");
            char[][] g = copy(b);
            Layer6Problems.lc130SurroundedRegions(g);
            same(ref130(b), g, b);
        }
    }

    // 132 Palindrome Partitioning II: every way to cut the string (all 2^(n-1) cut sets)
    static boolean pal132(String s, int i, int j) { while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false; return true; }
    static int ref132(String s) {
        int n = s.length(), best = n - 1;
        for (int mask = 0; mask < (1 << (n - 1)); mask++) {
            int start = 0; boolean ok = true;
            for (int i = 0; i < n && ok; i++) if (i == n - 1 || (mask >> i & 1) == 1) { if (!pal132(s, start, i)) ok = false; start = i + 1; }
            if (ok) best = Math.min(best, Integer.bitCount(mask));
        }
        return best;
    }
    static void p132() {
        String[] fixed = {"a", "ab", "aab", "aaaa", "abcba", "abcd", "abacaba", "aabbaa"};
        for (String s : fixed) same(ref132(s), Layer6Problems.lc132PalindromePartitioningII(s), s);
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 13), t % 3 == 0 ? "a" + "b" : t % 3 == 1 ? "abc" : "aab");
            same(ref132(s), Layer6Problems.lc132PalindromePartitioningII(s), s);
        }
    }

    // 188 Best Time to Buy and Sell Stock IV: try every buy day and sell day for each trade, recursively
    static int ref188(int[] p, int i, int k) {
        if (k == 0 || i >= p.length) return 0;
        int best = ref188(p, i + 1, k);
        for (int j = i + 1; j < p.length; j++) if (p[j] > p[i]) best = Math.max(best, p[j] - p[i] + ref188(p, j, k - 1));
        return best;
    }
    static void p188() {
        same(2, Layer6Problems.lc188BestTimeToBuyAndSellStockIV(2, new int[]{2, 4, 1}), "fixed 1");
        same(7, Layer6Problems.lc188BestTimeToBuyAndSellStockIV(2, new int[]{3, 2, 6, 5, 0, 3}), "fixed 2");
        same(0, Layer6Problems.lc188BestTimeToBuyAndSellStockIV(1, new int[]{5}), "fixed 3");
        same(0, Layer6Problems.lc188BestTimeToBuyAndSellStockIV(100, new int[]{5, 4, 3}), "fixed 4");
        for (int t = 0; t < 400; t++) {
            int[] p = ia(ri(1, 9), 0, t % 3 == 0 ? 1000 : 10);
            int k = t % 5 == 0 ? ri(1, 100) : ri(1, 4);
            same(ref188(p, 0, k), Layer6Problems.lc188BestTimeToBuyAndSellStockIV(k, copy(p)), k, p);
        }
    }

    // 198 House Robber: every subset of houses with no two side by side
    static void p198() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 0, t % 3 == 0 ? 400 : 5);
            long best = 0;
            for (int m = 0; m < (1 << a.length); m++) { if ((m & (m >> 1)) != 0) continue; long s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; best = Math.max(best, s); }
            same(best, Layer6Problems.lc198HouseRobber(copy(a)), a);
        }
    }

    // 200 Number of Islands: label cells by repeated relaxation to the smallest id in reach, then count the ids
    static int ref200(char[][] g) {
        int r = g.length, c = g[0].length; int[][] id = new int[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) id[i][j] = g[i][j] == '1' ? i * c + j : -1;
        boolean ch = true;
        while (ch) {
            ch = false;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (id[i][j] >= 0) {
                int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] s : d) { int x = i + s[0], y = j + s[1]; if (x >= 0 && y >= 0 && x < r && y < c && id[x][y] >= 0 && id[x][y] < id[i][j]) { id[i][j] = id[x][y]; ch = true; } }
            }
        }
        Set<Integer> s = new HashSet<>(); for (int[] row : id) for (int v : row) if (v >= 0) s.add(v);
        return s.size();
    }
    static void p200() {
        for (int t = 0; t < 400; t++) {
            char[][] g = cgrid(ri(1, 8), ri(1, 8), t % 3 == 0 ? "01" : t % 3 == 1 ? "001" : "011");
            same(ref200(g), Layer6Problems.lc200NumberOfIslands(copy(g)), g);
        }
    }

    // 207 / 210 Course Schedule: can the courses be ordered? Peel off, round by round, the courses whose prerequisites are all taken
    static boolean ref207(int n, int[][] pre) {
        boolean[] taken = new boolean[n]; int cnt = 0; boolean ch = true;
        while (ch) {
            ch = false;
            for (int v = 0; v < n; v++) if (!taken[v]) {
                boolean ok = true;
                for (int[] p : pre) if (p[0] == v && !taken[p[1]]) ok = false;
                if (ok) { taken[v] = true; cnt++; ch = true; }
            }
        }
        return cnt == n;
    }
    static int[][] pre207(int n, int m, boolean dag) {
        Set<Long> seen = new HashSet<>(); List<int[]> l = new ArrayList<>(); int[] order = perm(n);
        for (int t = 0; t < m * 3 && l.size() < m; t++) {
            int a = ri(0, n - 1), b = ri(0, n - 1);
            if (a == b) continue;
            if (dag) { int ia = 0, ib = 0; for (int i = 0; i < n; i++) { if (order[i] == a) ia = i; if (order[i] == b) ib = i; } if (ib > ia) { int x = a; a = b; b = x; } }
            if (seen.add((long) a * 1000 + b)) l.add(new int[]{a, b});
        }
        return l.toArray(new int[0][]);
    }
    static void p207() {
        same(true, Layer6Problems.lc207CourseSchedule(2, new int[][]{{1, 0}}), "fixed 1");
        same(false, Layer6Problems.lc207CourseSchedule(2, new int[][]{{1, 0}, {0, 1}}), "fixed 2");
        same(true, Layer6Problems.lc207CourseSchedule(1, new int[0][]), "fixed 3");
        same(false, Layer6Problems.lc207CourseSchedule(3, new int[][]{{1, 1}}), "fixed self loop");
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8); int[][] pre = pre207(n, ri(0, n * 2), t % 2 == 0);
            same(ref207(n, pre), Layer6Problems.lc207CourseSchedule(n, copy(pre)), n, pre);
        }
    }
    static void p210() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8); int[][] pre = t == 0 ? new int[0][] : pre207(n, ri(0, n * 2), t % 2 == 0);
            boolean can = ref207(n, pre);
            int[] got = Layer6Problems.lc210CourseScheduleII(n, copy(pre));
            boolean ok;
            if (!can) ok = got != null && got.length == 0;
            else {
                ok = got != null && got.length == n;
                int[] pos = new int[n]; Arrays.fill(pos, -1);
                if (ok) for (int i = 0; i < n; i++) { if (got[i] < 0 || got[i] >= n || pos[got[i]] >= 0) { ok = false; break; } pos[got[i]] = i; }
                if (ok) for (int[] p : pre) if (pos[p[1]] > pos[p[0]]) ok = false;
            }
            check(ok, "input", n, pre, "possible", can, "got", got);
        }
    }

    // 218 The Skyline Problem: the height on every stretch between two consecutive edges, as the tallest building covering it; a point where it changes
    static List<List<Integer>> ref218(int[][] b) {
        TreeSet<Long> xs = new TreeSet<>(); for (int[] q : b) { xs.add((long) q[0]); xs.add((long) q[1]); }
        List<List<Integer>> out = new ArrayList<>(); long prev = 0;
        for (long x : xs) {
            long h = 0; for (int[] q : b) if (q[0] <= x && x < q[1]) h = Math.max(h, q[2]);
            if (h != prev) { out.add(Arrays.asList((int) x, (int) h)); prev = h; }
        }
        return out;
    }
    static void p218() {
        int[][] f1 = {{2, 9, 10}, {3, 7, 15}, {5, 12, 12}, {15, 20, 10}, {19, 24, 8}};
        same(ref218(f1), Layer6Problems.lc218TheSkylineProblem(copy(f1)), f1);
        int[][] f2 = {{0, 2, 3}, {2, 5, 3}};
        same(ref218(f2), Layer6Problems.lc218TheSkylineProblem(copy(f2)), f2);
        int[][] f3 = {{0, Integer.MAX_VALUE, Integer.MAX_VALUE}};
        same(ref218(f3), Layer6Problems.lc218TheSkylineProblem(copy(f3)), f3);
        int[][] f4 = {{1, 2, 1}, {1, 2, 2}, {1, 2, 3}};
        same(ref218(f4), Layer6Problems.lc218TheSkylineProblem(copy(f4)), f4);
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8); int[][] b = new int[n][];
            for (int i = 0; i < n; i++) {
                if (t % 5 == 0) { int l = ri(Integer.MAX_VALUE - 20, Integer.MAX_VALUE - 1); b[i] = new int[]{l, ri(l + 1, Integer.MAX_VALUE), ri(Integer.MAX_VALUE - 3, Integer.MAX_VALUE)}; }
                else { int l = ri(0, 15); b[i] = new int[]{l, ri(l + 1, 20), ri(1, t % 2 == 0 ? 3 : 10)}; }
            }
            Arrays.sort(b, (x, y) -> Integer.compare(x[0], y[0]));
            same(ref218(b), Layer6Problems.lc218TheSkylineProblem(copy(b)), b);
        }
    }

    // 309 Best Time to Buy and Sell Stock with Cooldown: each day skip, buy or sell, every branch tried
    static int ref309(int[] p, int i, int held) {
        if (i >= p.length) return 0;
        int best = ref309(p, i + 1, held);
        if (held < 0) best = Math.max(best, ref309(p, i + 1, p[i]));
        else best = Math.max(best, p[i] - held + ref309(p, i + 2, -1));
        return best;
    }
    static void p309() {
        same(3, Layer6Problems.lc309BestTimeToBuyAndSellStockWithCooldown(new int[]{1, 2, 3, 0, 2}), "fixed 1");
        same(0, Layer6Problems.lc309BestTimeToBuyAndSellStockWithCooldown(new int[]{1}), "fixed 2");
        for (int t = 0; t < 400; t++) {
            int[] p = ia(ri(1, 12), 0, t % 3 == 0 ? 1000 : 6);
            same(ref309(p, 0, -1), Layer6Problems.lc309BestTimeToBuyAndSellStockWithCooldown(copy(p)), p);
        }
    }

    // 310 Minimum Height Trees: the height of the tree from every root by breadth-first search, keep the smallest
    static List<Integer> ref310(int n, int[][] e) {
        List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
        int[] h = new int[n]; int best = Integer.MAX_VALUE;
        for (int s = 0; s < n; s++) {
            int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); int mx = 0;
            while (!q.isEmpty()) { int v = q.poll(); mx = Math.max(mx, d[v]); for (int w : adj.get(v)) if (d[w] < 0) { d[w] = d[v] + 1; q.add(w); } }
            h[s] = mx; best = Math.min(best, mx);
        }
        List<Integer> out = new ArrayList<>(); for (int s = 0; s < n; s++) if (h[s] == best) out.add(s);
        return out;
    }
    static void p310() {
        for (int t = 0; t < 400; t++) {
            int n = t == 0 ? 1 : t == 1 ? 2 : ri(1, 30);
            int[][] e = treeEdges(n); int[] pm = perm(n);
            for (int[] x : e) { x[0] = pm[x[0]]; x[1] = pm[x[1]]; if (rb()) { int y = x[0]; x[0] = x[1]; x[1] = y; } }
            List<Integer> got = Layer6Problems.lc310MinimumHeightTrees(n, copy(e));
            same(ref310(n, e), got == null ? null : sorted(got), n, e);
        }
    }

    // 312 Burst Balloons: every order of bursting, by recursion over the remaining list
    static int ref312(List<Integer> l) {
        if (l.isEmpty()) return 0;
        int best = 0;
        for (int i = 0; i < l.size(); i++) {
            int left = i == 0 ? 1 : l.get(i - 1), right = i == l.size() - 1 ? 1 : l.get(i + 1);
            List<Integer> r = new ArrayList<>(l); r.remove(i);
            best = Math.max(best, left * l.get(i) * right + ref312(r));
        }
        return best;
    }
    static void p312() {
        same(167, Layer6Problems.lc312BurstBalloons(new int[]{3, 1, 5, 8}), "fixed 1");
        same(10, Layer6Problems.lc312BurstBalloons(new int[]{1, 5}), "fixed 2");
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 6), 0, t % 2 == 0 ? 100 : 5);
            same(ref312(list(a)), Layer6Problems.lc312BurstBalloons(copy(a)), a);
        }
    }

    // 316 Remove Duplicate Letters: every subsequence that has each distinct letter once, the smallest one
    static String ref316(String s) {
        int n = s.length(); Set<Character> all = new HashSet<>(); for (char c : s.toCharArray()) all.add(c);
        String best = null;
        for (int m = 1; m < (1 << n); m++) {
            if (Integer.bitCount(m) != all.size()) continue;
            StringBuilder sb = new StringBuilder(); Set<Character> got = new HashSet<>(); boolean ok = true;
            for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (!got.add(s.charAt(i))) { ok = false; break; } sb.append(s.charAt(i)); }
            if (ok && (best == null || sb.toString().compareTo(best) < 0)) best = sb.toString();
        }
        return best;
    }
    static void p316() {
        same("abc", Layer6Problems.lc316RemoveDuplicateLetters("bcabc"), "bcabc");
        same("acdb", Layer6Problems.lc316RemoveDuplicateLetters("cbacdcbc"), "cbacdcbc");
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 13), t % 3 == 0 ? "ab" : t % 3 == 1 ? "abcd" : "zyxwa");
            same(ref316(s), Layer6Problems.lc316RemoveDuplicateLetters(s), s);
        }
    }

    // 322 Coin Change: breadth-first search over reachable amounts, sums in long
    static int ref322(int[] coins, int amount) {
        int[] d = new int[amount + 1]; Arrays.fill(d, -1); d[0] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
        while (!q.isEmpty()) { int v = q.poll(); for (int c : coins) { long w = (long) v + c; if (w <= amount && d[(int) w] < 0) { d[(int) w] = d[v] + 1; q.add((int) w); } } }
        return d[amount];
    }
    static void p322() {
        same(3, Layer6Problems.lc322CoinChange(new int[]{1, 2, 5}, 11), "fixed 1");
        same(-1, Layer6Problems.lc322CoinChange(new int[]{2}, 3), "fixed 2");
        same(0, Layer6Problems.lc322CoinChange(new int[]{1}, 0), "fixed 3");
        same(-1, Layer6Problems.lc322CoinChange(new int[]{Integer.MAX_VALUE}, 10000), "fixed 4");
        same(2, Layer6Problems.lc322CoinChange(new int[]{Integer.MAX_VALUE, 5000}, 10000), "fixed 5");
        for (int t = 0; t < 400; t++) {
            int[] coins = t % 4 == 0 ? distinct(ri(1, 12), 1, Integer.MAX_VALUE - 1) : distinct(ri(1, 5), 1, 30);
            if (t % 4 == 0 && rb()) coins[0] = ri(1, 50);
            if (t % 7 == 0) coins[coins.length - 1] = Integer.MAX_VALUE;
            if (t % 7 == 0 && coins.length > 1 && coins[0] == Integer.MAX_VALUE) coins[0] = 3;
            int amount = t % 5 == 0 ? ri(0, 10000) : ri(0, 60);
            Set<Integer> chk = new HashSet<>(); for (int c : coins) chk.add(c);
            if (chk.size() != coins.length) continue;
            same(ref322(coins, amount), Layer6Problems.lc322CoinChange(copy(coins), amount), coins, amount);
        }
    }

    // 329 Longest Increasing Path in a Matrix: depth-first search of every rising path with no memo
    static int dfs329(int[][] g, int i, int j) {
        int best = 1; int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] s : d) { int x = i + s[0], y = j + s[1]; if (x >= 0 && y >= 0 && x < g.length && y < g[0].length && g[x][y] > g[i][j]) best = Math.max(best, 1 + dfs329(g, x, y)); }
        return best;
    }
    static void p329() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 4), c = ri(1, 4);
            int[][] g = t % 4 == 0 ? grid(r, c, Integer.MAX_VALUE - 5, Integer.MAX_VALUE) : t % 4 == 1 ? grid(r, c, 1, Integer.MAX_VALUE) : grid(r, c, 0, 9);
            int best = 0; for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) best = Math.max(best, dfs329(g, i, j));
            same(best, Layer6Problems.lc329LongestIncreasingPathInAMatrix(copy(g)), g);
        }
        int[][] snake = {{1, 2, 3, 4}, {8, 7, 6, 5}, {9, 10, 11, 12}, {16, 15, 14, 13}};
        same(16, Layer6Problems.lc329LongestIncreasingPathInAMatrix(copy(snake)), snake);
    }

    // 416 Partition Equal Subset Sum: every subset, is one of them half the total
    static void p416() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 16), 1, t % 2 == 0 ? 100 : 6);
            long tot = 0; for (int v : a) tot += v;
            boolean exp = false;
            for (int m = 0; m < (1 << a.length) && !exp; m++) { long s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; if (2 * s == tot) exp = true; }
            same(exp, Layer6Problems.lc416PartitionEqualSubsetSum(copy(a)), a);
        }
    }

    // 417 Pacific Atlantic Water Flow: from each cell, a search over cells reached by flowing to an equal or lower neighbour
    static List<List<Integer>> ref417(int[][] h) {
        int r = h.length, c = h[0].length; List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
            boolean[][] seen = new boolean[r][c]; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{i, j}); seen[i][j] = true; boolean pac = false, atl = false;
            while (!q.isEmpty()) {
                int[] p = q.poll();
                if (p[0] == 0 || p[1] == 0) pac = true;
                if (p[0] == r - 1 || p[1] == c - 1) atl = true;
                int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] s : d) { int x = p[0] + s[0], y = p[1] + s[1]; if (x >= 0 && y >= 0 && x < r && y < c && !seen[x][y] && h[x][y] <= h[p[0]][p[1]]) { seen[x][y] = true; q.add(new int[]{x, y}); } }
            }
            if (pac && atl) out.add(Arrays.asList(i, j));
        }
        return out;
    }
    static void p417() {
        for (int t = 0; t < 400; t++) {
            int[][] h = grid(ri(1, 7), ri(1, 7), 0, t % 3 == 0 ? 100000 : 4);
            List<List<Integer>> got = Layer6Problems.lc417PacificAtlanticWaterFlow(copy(h));
            same(sortedLists(ref417(h), false), got == null ? null : sortedLists(got, false), h);
        }
    }

    // 437 Path Sum III: from every node, walk every downward path, sums in long
    static int walk437(Layer2.TreeNode t, long sum, long target) {
        if (t == null) return 0;
        sum += t.val;
        return (sum == target ? 1 : 0) + walk437(t.left, sum, target) + walk437(t.right, sum, target);
    }
    static int ref437(Layer2.TreeNode t, int target) { return t == null ? 0 : walk437(t, 0, target) + ref437(t.left, target) + ref437(t.right, target); }
    static void p437() {
        same(0, Layer6Problems.lc437PathSumIII(null, 0), "empty tree");
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode tr; int target;
            if (t % 4 == 0) { tr = rtree(ri(1, 12), 1_000_000_000 - 3, 1_000_000_000); if (rb()) negate437(tr); target = ri(-1000, 1000); }
            else if (t % 4 == 1) { tr = rtree(ri(1, 12), -1_000_000_000, 1_000_000_000); target = ri(-1000, 1000); }
            else { tr = rtree(ri(0, 20), -3, 3); target = ri(-4, 4); }
            same(ref437(tr, target), Layer6Problems.lc437PathSumIII(copyTree(tr), target), levels(tr), target);
        }
        // a chain whose running sum passes the int range and wraps onto the target
        Layer2.TreeNode chain = new Layer2.TreeNode(1_000_000_000, new Layer2.TreeNode(1_000_000_000, new Layer2.TreeNode(1_000_000_000, new Layer2.TreeNode(1_000_000_000, new Layer2.TreeNode(1_000_000_000, new Layer2.TreeNode(-294_967_296, null, null), null), null), null), null), null);
        same(ref437(chain, 705_032_704 - 1_000_000_000), Layer6Problems.lc437PathSumIII(copyTree(chain), 705_032_704 - 1_000_000_000), levels(chain), "target", 705_032_704 - 1_000_000_000);
    }
    static void negate437(Layer2.TreeNode t) { if (t == null) return; t.val = -t.val; negate437(t.left); negate437(t.right); }

    // 486 Predict the Winner: full game tree, the best score difference for the player to move
    static long ref486(int[] a, int i, int j) { if (i > j) return 0; return Math.max(a[i] - ref486(a, i + 1, j), a[j] - ref486(a, i, j - 1)); }
    static void p486() {
        same(false, Layer6Problems.lc486PredictTheWinner(new int[]{1, 5, 2}), "fixed 1");
        same(true, Layer6Problems.lc486PredictTheWinner(new int[]{1, 5, 233, 7}), "fixed 2");
        same(true, Layer6Problems.lc486PredictTheWinner(new int[]{0}), "fixed 3");
        same(true, Layer6Problems.lc486PredictTheWinner(new int[]{2, 2}), "fixed tie");
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), 0, t % 3 == 0 ? 10_000_000 : 5);
            same(ref486(a, 0, a.length - 1) >= 0, Layer6Problems.lc486PredictTheWinner(copy(a)), a);
        }
    }

    // 494 Target Sum: every choice of signs
    static void p494() {
        same(5, Layer6Problems.lc494TargetSum(new int[]{1, 1, 1, 1, 1}, 3), "fixed 1");
        same(1, Layer6Problems.lc494TargetSum(new int[]{1}, 1), "fixed 2");
        same(2, Layer6Problems.lc494TargetSum(new int[]{0}, 0), "fixed 3");
        same(0, Layer6Problems.lc494TargetSum(new int[]{1000}, -1000 + 1), "fixed 4");
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 14), 0, t % 3 == 0 ? 1000 : 3);
            int target = t % 3 == 0 ? ri(-1000, 1000) : ri(-8, 8);
            int cnt = 0;
            for (int m = 0; m < (1 << a.length); m++) { long s = 0; for (int i = 0; i < a.length; i++) s += (m >> i & 1) == 1 ? a[i] : -a[i]; if (s == target) cnt++; }
            same(cnt, Layer6Problems.lc494TargetSum(copy(a), target), a, target);
        }
    }

    // 526 Beautiful Arrangement: place values one position at a time, counting every complete order (n is only 1..15)
    static int ref526(int n, int pos, boolean[] used) {
        if (pos > n) return 1;
        int c = 0;
        for (int v = 1; v <= n; v++) if (!used[v] && (v % pos == 0 || pos % v == 0)) { used[v] = true; c += ref526(n, pos + 1, used); used[v] = false; }
        return c;
    }
    static void p526() {
        for (int n = 1; n <= 15; n++) same(ref526(n, 1, new boolean[n + 1]), Layer6Problems.lc526BeautifulArrangement(n), n);
    }

    // 542 01 Matrix: with no walls the step distance is the smallest |di| + |dj| to any zero
    static void p542() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            int[][] g = grid(r, c, 0, 1);
            if (t % 3 == 0) { for (int[] row : g) Arrays.fill(row, 1); }
            g[ri(0, r - 1)][ri(0, c - 1)] = 0;
            int[][] exp = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) { int b = Integer.MAX_VALUE; for (int x = 0; x < r; x++) for (int y = 0; y < c; y++) if (g[x][y] == 0) b = Math.min(b, Math.abs(x - i) + Math.abs(y - j)); exp[i][j] = b; }
            same(exp, Layer6Problems.lc542ZeroOneMatrix(copy(g)), g);
        }
    }

    // 546 Remove Boxes: every choice of a same-colour stretch to remove next, memoised on the remaining row
    static int ref546(List<Integer> l, Map<List<Integer>, Integer> memo) {
        if (l.isEmpty()) return 0;
        Integer m = memo.get(l); if (m != null) return m;
        int best = 0;
        for (int i = 0; i < l.size(); i++) for (int j = i; j < l.size() && l.get(j).equals(l.get(i)); j++) {
            List<Integer> r = new ArrayList<>(l.subList(0, i)); r.addAll(l.subList(j + 1, l.size()));
            best = Math.max(best, (j - i + 1) * (j - i + 1) + ref546(r, memo));
        }
        memo.put(l, best);
        return best;
    }
    static void p546() {
        same(23, Layer6Problems.lc546RemoveBoxes(new int[]{1, 3, 2, 2, 2, 3, 4, 3, 1}), "fixed 1");
        same(9, Layer6Problems.lc546RemoveBoxes(new int[]{1, 1, 1}), "fixed 2");
        same(1, Layer6Problems.lc546RemoveBoxes(new int[]{1}), "fixed 3");
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 9), 1, t % 3 == 0 ? 100 : t % 3 == 1 ? 2 : 3);
            same(ref546(list(a), new HashMap<>()), Layer6Problems.lc546RemoveBoxes(copy(a)), a);
        }
    }

    // 560 Subarray Sum Equals K: every stretch summed directly
    static void p560() {
        same(2, Layer6Problems.lc560SubarraySumEqualsK(new int[]{1, 1, 1}, 2), "fixed 1");
        same(2, Layer6Problems.lc560SubarraySumEqualsK(new int[]{1, 2, 3}, 3), "fixed 2");
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 25), t % 3 == 0 ? -1000 : -2, t % 3 == 0 ? 1000 : 2);
            int k = t % 3 == 0 ? (rb() ? ri(-3000, 3000) : ri(-10_000_000, 10_000_000)) : ri(-3, 3);
            int cnt = 0;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s == k) cnt++; } }
            same(cnt, Layer6Problems.lc560SubarraySumEqualsK(copy(a), k), a, k);
        }
    }

    // 647 Palindromic Substrings: every substring checked against its reverse
    static void p647() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 25), t % 3 == 0 ? "a" : t % 3 == 1 ? "ab" : "abc");
            int cnt = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) { String x = s.substring(i, j); if (new StringBuilder(x).reverse().toString().equals(x)) cnt++; }
            same(cnt, Layer6Problems.lc647PalindromicSubstrings(s), s);
        }
    }

    // 653 Two Sum IV - Input is a BST: every pair of different nodes
    static void vals653(Layer2.TreeNode t, List<Integer> out) { if (t == null) return; out.add(t.val); vals653(t.left, out); vals653(t.right, out); }
    static void p653() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15);
            int[] v = sorted(t % 3 == 0 ? distinct(n, -10000, 10000) : distinct(n, -12, 12));
            Layer2.TreeNode tr = rbst(v, 0, n - 1);
            int k = t % 2 == 0 ? (n >= 2 ? v[ri(0, n - 1)] + v[ri(0, n - 1)] : 2 * v[0]) : (t % 3 == 0 ? ri(-100000, 100000) : ri(-25, 25));
            List<Integer> l = new ArrayList<>(); vals653(tr, l);
            boolean exp = false;
            for (int i = 0; i < l.size(); i++) for (int j = i + 1; j < l.size(); j++) if ((long) l.get(i) + l.get(j) == k) exp = true;
            same(exp, Layer6Problems.lc653TwoSumIVInputIsABST(copyTree(tr), k), levels(tr), k);
        }
    }

    // 664 Strange Printer: breadth-first search over what the paper shows, one painted stretch per move
    static int ref664(String s) {
        int n = s.length();
        String letters = ""; for (char c : s.toCharArray()) if (letters.indexOf(c) < 0) letters += c;
        int base = letters.length() + 1; // digit 0 is a blank cell
        int target = 0; for (int i = 0; i < n; i++) target = target * base + letters.indexOf(s.charAt(i)) + 1;
        int states = 1; for (int i = 0; i < n; i++) states *= base;
        int[] dist = new int[states]; Arrays.fill(dist, -1); dist[0] = 0;
        int[] pw = new int[n + 1]; pw[0] = 1; for (int i = 1; i <= n; i++) pw[i] = pw[i - 1] * base;
        ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
        while (!q.isEmpty()) {
            int st = q.poll();
            if (st == target) return dist[st];
            for (int a = 0; a < n; a++) for (int b = a; b < n; b++) for (int c = 1; c < base; c++) {
                int ns = st;
                for (int p = a; p <= b; p++) { int place = pw[n - 1 - p]; int dig = ns / place % base; ns += (c - dig) * place; }
                if (dist[ns] < 0) { dist[ns] = dist[st] + 1; q.add(ns); }
            }
        }
        return -1;
    }
    static void p664() {
        same(2, Layer6Problems.lc664StrangePrinter("aaabbb"), "aaabbb");
        same(2, Layer6Problems.lc664StrangePrinter("aba"), "aba");
        same(1, Layer6Problems.lc664StrangePrinter("a"), "a");
        for (int t = 0; t < 300; t++) {
            String s = t % 3 == 0 ? rs(ri(1, 7), "ab") : rs(ri(1, 6), "abc");
            same(ref664(s), Layer6Problems.lc664StrangePrinter(s), s);
        }
    }

    // 714 Best Time to Buy and Sell Stock with Transaction Fee: each day skip, buy or sell (paying the fee), every branch tried
    static long ref714(int[] p, int i, int held, int fee) {
        if (i >= p.length) return 0;
        long best = ref714(p, i + 1, held, fee);
        if (held < 0) best = Math.max(best, ref714(p, i + 1, p[i], fee));
        else best = Math.max(best, (long) p[i] - held - fee + ref714(p, i + 1, -1, fee));
        return best;
    }
    static void p714() {
        same(8, Layer6Problems.lc714BestTimeToBuyAndSellStockWithTransactionFee(new int[]{1, 3, 2, 8, 4, 9}, 2), "fixed 1");
        same(6, Layer6Problems.lc714BestTimeToBuyAndSellStockWithTransactionFee(new int[]{1, 3, 7, 5, 10, 3}, 3), "fixed 2");
        for (int t = 0; t < 400; t++) {
            int[] p = ia(ri(1, 12), 1, t % 3 == 0 ? 50000 : 8);
            int fee = t % 3 == 0 ? ri(0, 50000) : ri(0, 3);
            same(ref714(p, 0, -1, fee), Layer6Problems.lc714BestTimeToBuyAndSellStockWithTransactionFee(copy(p), fee), p, fee);
        }
    }

    // 733 Flood Fill: grow the region by repeated sweeps until nothing new joins, then paint it
    static void p733() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            int[][] g = grid(r, c, 0, t % 3 == 0 ? 1 : 2);
            if (t % 5 == 0) g = grid(r, c, 0, 65535);
            int sr = ri(0, r - 1), sc = ri(0, c - 1), color = t % 4 == 0 ? g[sr][sc] : ri(0, t % 5 == 0 ? 65535 : 3);
            boolean[][] in = new boolean[r][c]; in[sr][sc] = true; boolean ch = true;
            while (ch) { ch = false; for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (!in[i][j] && g[i][j] == g[sr][sc] && ((i > 0 && in[i - 1][j]) || (j > 0 && in[i][j - 1]) || (i < r - 1 && in[i + 1][j]) || (j < c - 1 && in[i][j + 1]))) { in[i][j] = true; ch = true; } }
            int[][] exp = copy(g);
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (in[i][j]) exp[i][j] = color;
            same(exp, Layer6Problems.lc733FloodFill(copy(g), sr, sc, color), g, sr, sc, color);
        }
    }

    // 746 Min Cost Climbing Stairs: every way to climb, by plain recursion (stairs kept short)
    static int ref746(int[] c, int i) { if (i >= c.length) return 0; return c[i] + Math.min(ref746(c, i + 1), ref746(c, i + 2)); }
    static void p746() {
        same(15, Layer6Problems.lc746MinCostClimbingStairs(new int[]{10, 15, 20}), "fixed 1");
        same(6, Layer6Problems.lc746MinCostClimbingStairs(new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1}), "fixed 2");
        for (int t = 0; t < 400; t++) {
            int[] c = ia(ri(2, 18), 0, t % 2 == 0 ? 999 : 4);
            same(Math.min(ref746(c, 0), ref746(c, 1)), Layer6Problems.lc746MinCostClimbingStairs(copy(c)), c);
        }
    }

    // 785 Is Graph Bipartite?: every two-colouring of the nodes
    static void p785() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            List<Set<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new TreeSet<>());
            int m = t % 3 == 0 ? ri(0, n) : ri(0, n * 2);
            for (int[] e : edges(n, m, false)) if (e[0] != e[1]) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
            int[][] g = new int[n][]; for (int i = 0; i < n; i++) { g[i] = arr(adj.get(i)); if (rb()) shuffle(g[i]); }
            boolean exp = false;
            for (int mask = 0; mask < (1 << n) && !exp; mask++) { boolean ok = true; for (int v = 0; v < n && ok; v++) for (int w : g[v]) if ((mask >> v & 1) == (mask >> w & 1)) { ok = false; break; } if (ok) exp = true; }
            same(exp, Layer6Problems.lc785IsGraphBipartite(copy(g)), g);
        }
    }

    // 802 Find Eventual Safe States: a node is unsafe exactly when some walk of n steps starts there (it must hit a cycle)
    static void p802() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[][] g = new int[n][];
            for (int i = 0; i < n; i++) { TreeSet<Integer> s = new TreeSet<>(); int deg = ri(0, t % 2 == 0 ? 2 : 3); for (int k = 0; k < deg; k++) { int w = ri(0, n - 1); if (t % 3 != 0 && w == i) continue; s.add(w); } g[i] = arr(s); }
            boolean[] can = new boolean[n]; Arrays.fill(can, true); // can[v]: a walk of k steps starts at v
            for (int k = 0; k < n; k++) { boolean[] nx = new boolean[n]; for (int v = 0; v < n; v++) for (int w : g[v]) if (can[w]) nx[v] = true; can = nx; }
            List<Integer> exp = new ArrayList<>(); for (int v = 0; v < n; v++) if (!can[v]) exp.add(v);
            same(exp, Layer6Problems.lc802FindEventualSafeStates(copy(g)), g);
        }
    }

    // 808 Soup Servings: the four pours in millilitres, recursion memoised on the two amounts left; past 5000 mL the answer is within 1e-5 of 1
    static double ref808(int a, int b, Map<Long, Double> memo) {
        if (a <= 0 && b <= 0) return 0.5;
        if (a <= 0) return 1.0;
        if (b <= 0) return 0.0;
        long key = (long) a * 2_000_000L + b;
        Double m = memo.get(key); if (m != null) return m;
        double r = 0.25 * (ref808(a - 100, b, memo) + ref808(a - 75, b - 25, memo) + ref808(a - 50, b - 50, memo) + ref808(a - 25, b - 75, memo));
        memo.put(key, r);
        return r;
    }
    static void p808() {
        int[] fixed = {0, 1, 24, 25, 26, 50, 100, 101, 1000, 4800, 5000};
        for (int n : fixed) { double e = ref808(n, n, new HashMap<>()), g = Layer6Problems.lc808SoupServings(n); check(Math.abs(e - g) <= 1e-5, "input", n, "expected", e, "got", g); }
        for (int t = 0; t < 300; t++) {
            int n = t % 3 == 0 ? ri(0, 5000) : ri(0, 600);
            double e = ref808(n, n, new HashMap<>()), g = Layer6Problems.lc808SoupServings(n);
            check(Math.abs(e - g) <= 1e-5, "input", n, "expected", e, "got", g);
        }
        int[] big = {5001, 10000, 123456, 999_999_999, 1_000_000_000};
        for (int n : big) { double g = Layer6Problems.lc808SoupServings(n); check(g >= 1 - 1e-5 && g <= 1.0, "input", n, "expected about 1", "got", g); }
    }

    // 902 Numbers At Most N Given Digit Set: list every number built from the digits (up to n's length) and count those <= n
    static long ref902(int[] d, int n) {
        int len = String.valueOf(n).length(); long cnt = 0;
        List<Long> cur = new ArrayList<>(); cur.add(0L);
        for (int l = 1; l <= len; l++) {
            List<Long> nx = new ArrayList<>();
            for (long x : cur) for (int v : d) { long y = x * 10 + v; nx.add(y); if (y <= n) cnt++; }
            cur = nx;
        }
        return cnt;
    }
    static void p902() {
        for (int t = 0; t < 400; t++) {
            int k = t % 2 == 0 ? ri(1, 3) : ri(1, 9);
            int[] d = sorted(distinct(k, 1, 9));
            int n = k <= 3 ? (t % 4 == 0 ? 1_000_000_000 : ri(1, 1_000_000_000)) : (t % 3 == 0 ? ri(1, 100) : ri(1, 200000));
            if (k > 3 && t % 3 != 0 && n > 99999) { if (k > 5) n = ri(1, 99999); }
            String[] ds = new String[k]; for (int i = 0; i < k; i++) ds[i] = String.valueOf(d[i]);
            same(ref902(d, n), Layer6Problems.lc902NumbersAtMostNGivenDigitSet(copy(ds), n), ds, n);
        }
        String[] nine = {"1", "2", "3", "4", "5", "6", "7", "8", "9"};
        long e = 0, p = 1; for (int l = 1; l <= 9; l++) { p *= 9; e += p; } // all 9-digit-or-shorter numbers without a zero are below 1e9
        same(e, Layer6Problems.lc902NumbersAtMostNGivenDigitSet(nine, 1_000_000_000), "all nine digits", 1_000_000_000);
    }

    // 904 Fruit Into Baskets: every stretch, counting its kinds with a set
    static void p904() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[] a = ia(n, 0, Math.min(n - 1, t % 3 == 0 ? 2 : t % 3 == 1 ? 3 : n - 1));
            int best = 0;
            for (int i = 0; i < n; i++) { Set<Integer> s = new HashSet<>(); for (int j = i; j < n; j++) { s.add(a[j]); if (s.size() > 2) break; best = Math.max(best, j - i + 1); } }
            same(best, Layer6Problems.lc904FruitIntoBaskets(copy(a)), a);
        }
    }

    // 974 Subarray Sums Divisible by K: every stretch summed directly, tested with Math.floorMod
    static void p974() {
        same(7, Layer6Problems.lc974SubarraySumsDivisibleByK(new int[]{4, 5, 0, -2, -3, 1}, 5), "fixed 1");
        same(0, Layer6Problems.lc974SubarraySumsDivisibleByK(new int[]{5}, 9), "fixed 2");
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 25), t % 3 == 0 ? -10000 : -5, t % 3 == 0 ? 10000 : 5);
            int k = t % 3 == 0 ? ri(2, 10000) : ri(2, 7);
            int cnt = 0;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (Math.floorMod(s, (long) k) == 0) cnt++; } }
            same(cnt, Layer6Problems.lc974SubarraySumsDivisibleByK(copy(a), k), a, k);
        }
    }

    // 1049 Last Stone Weight II: simulate every choice of pair to smash, memoised on the sorted pile
    static int ref1049(List<Integer> pile, Map<List<Integer>, Integer> memo) {
        if (pile.isEmpty()) return 0;
        if (pile.size() == 1) return pile.get(0);
        Integer m = memo.get(pile); if (m != null) return m;
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < pile.size(); i++) for (int j = i + 1; j < pile.size(); j++) {
            List<Integer> r = new ArrayList<>();
            for (int k = 0; k < pile.size(); k++) if (k != i && k != j) r.add(pile.get(k));
            int d = Math.abs(pile.get(i) - pile.get(j)); if (d > 0) r.add(d);
            Collections.sort(r);
            best = Math.min(best, ref1049(r, memo));
        }
        memo.put(pile, best);
        return best;
    }
    static void p1049() {
        same(1, Layer6Problems.lc1049LastStoneWeightII(new int[]{2, 7, 4, 1, 8, 1}), "fixed 1");
        same(5, Layer6Problems.lc1049LastStoneWeightII(new int[]{31, 26, 33, 21, 40}), "fixed 2");
        same(7, Layer6Problems.lc1049LastStoneWeightII(new int[]{7}), "fixed 3");
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 7), 1, t % 2 == 0 ? 100 : 6);
            same(ref1049(sorted(list(a)), new HashMap<>()), Layer6Problems.lc1049LastStoneWeightII(copy(a)), a);
        }
    }

    // ---- 43 problems, Layer6Problems.java lines 247 to 862

    // 1081 Smallest Subsequence of Distinct Characters: every subsequence tried, the smallest one using each letter once kept
    static String ref1081(String s) {
        int n = s.length(); String best = null;
        Set<Character> all = new HashSet<>(); for (char ch : s.toCharArray()) all.add(ch);
        for (int m = 1; m < (1 << n); m++) {
            if (Integer.bitCount(m) != all.size()) continue;
            StringBuilder sb = new StringBuilder(); Set<Character> seen = new HashSet<>(); boolean ok = true;
            for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) { if (!seen.add(s.charAt(i))) ok = false; sb.append(s.charAt(i)); }
            if (!ok) continue;
            String t = sb.toString();
            if (best == null || t.compareTo(best) < 0) best = t;
        }
        return best;
    }
    static void p1081() {
        String[] fixed = {"a", "bcabc", "cbacdcbc", "aaaa", "abcd", "dcba", "abacb", "zyxzyx"};
        for (String s : fixed) same(ref1081(s), Layer6Problems.lc1081SmallestSubsequenceOfDistinctCharacters(s), s);
        for (int t = 0; t < 350; t++) {
            String s = rs(ri(1, 12), t % 3 == 0 ? "ab" : t % 3 == 1 ? "abc" : "abcde");
            same(ref1081(s), Layer6Problems.lc1081SmallestSubsequenceOfDistinctCharacters(s), s);
        }
    }

    // 1162 As Far from Land as Possible: for each water cell the smallest |di|+|dj| to any land, the largest of those
    static int ref1162(int[][] g) {
        int n = g.length, best = -1; boolean land = false, water = false;
        for (int[] row : g) for (int v : row) { if (v == 1) land = true; else water = true; }
        if (!land || !water) return -1;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (g[i][j] == 0) {
            int d = Integer.MAX_VALUE;
            for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) if (g[a][b] == 1) d = Math.min(d, Math.abs(a - i) + Math.abs(b - j));
            best = Math.max(best, d);
        }
        return best;
    }
    static void p1162() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? ri(1, 2) : ri(1, 8);
            int[][] g = new int[n][n];
            int mode = t % 4;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) g[i][j] = mode == 0 ? (rnd.nextInt(10) == 0 ? 1 : 0) : mode == 1 ? (rnd.nextInt(10) == 0 ? 0 : 1) : ri(0, 1);
            same(ref1162(g), Layer6Problems.lc1162AsFarFromLandAsPossible(copy(g)), g);
        }
    }

    // 1425 Constrained Subset Sum: every non-empty set of places with neighbouring picks at most k apart (small n), a plain O(n k) table (larger n)
    static int ref1425(int[] a, int k) {
        int n = a.length;
        if (n <= 13) {
            long best = Long.MIN_VALUE;
            for (int m = 1; m < (1 << n); m++) {
                long s = 0; int last = -1; boolean ok = true;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (last >= 0 && i - last > k) { ok = false; break; } s += a[i]; last = i; }
                if (ok) best = Math.max(best, s);
            }
            return (int) best;
        }
        long[] f = new long[n]; long best = Long.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            long b = 0;
            for (int j = Math.max(0, i - k); j < i; j++) b = Math.max(b, f[j]);
            f[i] = a[i] + b; best = Math.max(best, f[i]);
        }
        return (int) best;
    }
    static void p1425() {
        for (int t = 0; t < 400; t++) {
            int n = t < 300 ? ri(1, 12) : ri(14, 200);
            int[] a = t % 5 == 0 ? ia(n, -10000, -1) : t % 5 == 1 ? ia(n, 9000, 10000) : ia(n, -10000, 10000);
            int k = ri(1, n);
            same(ref1425(a, k), Layer6Problems.lc1425ConstrainedSubsetSum(copy(a), k), a, k);
        }
    }

    // 1547 Minimum Cost to Cut a Stick: the first cut of a piece tried in every way, recursively, without a table
    static long ref1547(int lo, int hi, int[] cuts) {
        long best = Long.MAX_VALUE; boolean any = false;
        for (int c : cuts) if (c > lo && c < hi) { any = true; best = Math.min(best, (hi - lo) + ref1547(lo, c, cuts) + ref1547(c, hi, cuts)); }
        return any ? best : 0;
    }
    static void p1547() {
        same(10L, (long) Layer6Problems.lc1547MinimumCostToCutAStick(5, new int[]{1, 3, 4}), 5, "[1,3,4]");
        for (int t = 0; t < 400; t++) {
            int n = t % 3 == 0 ? ri(1000000 - 10, 1000000) : t % 3 == 1 ? ri(2, 12) : ri(2, 1000);
            int m = ri(1, Math.min(n - 1, 7));
            int[] cuts = distinct(m, 1, n - 1);
            same(ref1547(0, n, cuts), (long) Layer6Problems.lc1547MinimumCostToCutAStick(n, copy(cuts)), n, cuts);
        }
    }

    // 1591 Strange Printer II: every order of the colours tried, each printing its bounding box, compared with the target
    static boolean perm1591(List<Integer> cols, int[][] box, int[][] target, boolean[] used, int[] order, int at) {
        if (at == cols.size()) {
            int r = target.length, c = target[0].length; int[][] g = new int[r][c];
            for (int col : order) { int[] b = box[col]; for (int i = b[0]; i <= b[2]; i++) for (int j = b[1]; j <= b[3]; j++) g[i][j] = col; }
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] != target[i][j]) return false;
            return true;
        }
        for (int x = 0; x < cols.size(); x++) if (!used[x]) {
            used[x] = true; order[at] = cols.get(x);
            if (perm1591(cols, box, target, used, order, at + 1)) return true;
            used[x] = false;
        }
        return false;
    }
    static boolean ref1591(int[][] g) {
        int[][] box = new int[61][];
        List<Integer> cols = new ArrayList<>();
        for (int i = 0; i < g.length; i++) for (int j = 0; j < g[0].length; j++) {
            int v = g[i][j];
            if (box[v] == null) { box[v] = new int[]{i, j, i, j}; cols.add(v); }
            else { box[v][0] = Math.min(box[v][0], i); box[v][1] = Math.min(box[v][1], j); box[v][2] = Math.max(box[v][2], i); box[v][3] = Math.max(box[v][3], j); }
        }
        return perm1591(cols, box, g, new boolean[cols.size()], new int[cols.size()], 0);
    }
    static void p1591() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 5), c = ri(1, 5);
            int[] colours = distinct(ri(1, 6), 1, 60);
            int[][] g = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = colours[0];
            if (t % 3 == 2) { for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = colours[ri(0, colours.length - 1)]; }
            else {
                for (int x = 1; x < colours.length; x++) {            // print rectangles in turn
                    int a = ri(0, r - 1), b = ri(a, r - 1), d = ri(0, c - 1), e = ri(d, c - 1);
                    for (int i = a; i <= b; i++) for (int j = d; j <= e; j++) g[i][j] = colours[x];
                }
                if (t % 3 == 1) g[ri(0, r - 1)][ri(0, c - 1)] = colours[ri(0, colours.length - 1)];
            }
            same(ref1591(g), Layer6Problems.lc1591StrangePrinterII(copy(g)), g);
        }
        int[][] loop = {{1, 2, 1}, {2, 1, 2}, {1, 2, 1}};
        same(false, Layer6Problems.lc1591StrangePrinterII(copy(loop)), loop);
        int[][] one = {{60}};
        same(true, Layer6Problems.lc1591StrangePrinterII(copy(one)), one);
    }

    // 1696 Jump Game VI: every set of landing places holding the first and last with gaps at most k
    static long ref1696(int[] a, int k) {
        int n = a.length; long best = Long.MIN_VALUE;
        for (int m = 0; m < (1 << n); m++) {
            if ((m & 1) == 0 || (m >> (n - 1) & 1) == 0) continue;
            long s = 0; int last = -1; boolean ok = true;
            for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { if (last >= 0 && i - last > k) { ok = false; break; } s += a[i]; last = i; }
            if (ok) best = Math.max(best, s);
        }
        return best;
    }
    static void p1696() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 13);
            int[] a = t % 4 == 0 ? ia(n, -10000, -9000) : ia(n, -10000, 10000);
            int k = ri(1, n);
            same(ref1696(a, k), (long) Layer6Problems.lc1696JumpGameVI(copy(a), k), a, k);
        }
    }

    // 1765 Map of Highest Peak: the answer is checked for the rules (water 0, land >= 0, neighbours within 1) and for the tallest peak, the largest distance to water
    static void p1765() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 7), c = ri(1, 7);
            int[][] w = new int[r][c];
            int p = t % 3 == 0 ? 15 : t % 3 == 1 ? 3 : 2;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) w[i][j] = rnd.nextInt(p) == 0 ? 1 : 0;
            w[ri(0, r - 1)][ri(0, c - 1)] = 1;
            int peak = 0;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                int d = Integer.MAX_VALUE;
                for (int a = 0; a < r; a++) for (int b = 0; b < c; b++) if (w[a][b] == 1) d = Math.min(d, Math.abs(a - i) + Math.abs(b - j));
                peak = Math.max(peak, d);
            }
            int[][] h = Layer6Problems.lc1765MapOfHighestPeak(copy(w));
            boolean ok = h != null && h.length == r;
            int top = -1;
            for (int i = 0; ok && i < r; i++) {
                if (h[i] == null || h[i].length != c) { ok = false; break; }
                for (int j = 0; j < c; j++) {
                    if (w[i][j] == 1 && h[i][j] != 0) ok = false;
                    if (h[i][j] < 0) ok = false;
                    if (i + 1 < r && h[i + 1] != null && h[i + 1].length == c && Math.abs(h[i][j] - h[i + 1][j]) > 1) ok = false;
                    if (j + 1 < c && Math.abs(h[i][j] - h[i][j + 1]) > 1) ok = false;
                    top = Math.max(top, h[i][j]);
                }
            }
            check(ok && top == peak, "input", w, "tallest expected", peak, "got", h);
        }
    }

    // 1879 Minimum XOR Sum of Two Arrays: every pairing tried
    static long ref1879(int[] a, int[] b, boolean[] used, int i) {
        if (i == a.length) return 0;
        long best = Long.MAX_VALUE;
        for (int j = 0; j < b.length; j++) if (!used[j]) { used[j] = true; best = Math.min(best, (a[i] ^ b[j]) + ref1879(a, b, used, i + 1)); used[j] = false; }
        return best;
    }
    static void p1879() {
        for (int t = 0; t < 350; t++) {
            int n = ri(1, 7);
            int hi = t % 3 == 0 ? 10000000 : t % 3 == 1 ? 7 : 1000;
            int[] a = ia(n, t % 5 == 0 ? hi - 5 : 0, hi), b = ia(n, 0, hi);
            same(ref1879(a, b, new boolean[n], 0), (long) Layer6Problems.lc1879MinimumXORSumOfTwoArrays(copy(a), copy(b)), a, b);
        }
    }

    // 1947 Maximum Compatibility Score Sum: every assignment of mentors to students tried
    static int ref1947(int[][] s, int[][] m, boolean[] used, int i) {
        if (i == s.length) return 0;
        int best = 0;
        for (int j = 0; j < m.length; j++) if (!used[j]) {
            int score = 0; for (int q = 0; q < s[i].length; q++) if (s[i][q] == m[j][q]) score++;
            used[j] = true; best = Math.max(best, score + ref1947(s, m, used, i + 1)); used[j] = false;
        }
        return best;
    }
    static void p1947() {
        for (int t = 0; t < 350; t++) {
            int m = ri(1, 7), q = ri(1, 8);
            int[][] s = grid(m, q, 0, 1), me = grid(m, q, 0, 1);
            same(ref1947(s, me, new boolean[m], 0), Layer6Problems.lc1947MaximumCompatibilityScoreSum(copy(s), copy(me)), s, me);
        }
    }

    // 2059 Minimum Operations to Convert Number: a breadth-first search over values, a step out of 0..1000 only counts when it hits the goal
    static int ref2059(int[] nums, int start, int goal) {
        int[] d = new int[1001]; Arrays.fill(d, -1); d[start] = 0;
        ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(start);
        while (!q.isEmpty()) {
            int x = q.poll();
            for (int v : nums) for (long y : new long[]{(long) x + v, (long) x - v, x ^ v}) {
                if (y == goal) return d[x] + 1;
                if (y >= 0 && y <= 1000 && d[(int) y] < 0) { d[(int) y] = d[x] + 1; q.add((int) y); }
            }
        }
        return -1;
    }
    static void p2059() {
        for (int t = 0; t < 350; t++) {
            int len = ri(1, 4);
            int[] nums = t % 3 == 0 ? distinct(len, -1000000000, 1000000000) : t % 3 == 1 ? distinct(len, -60, 60) : distinct(len, -1500, 1500);
            int start = ri(0, 1000), goal;
            int g = ri(0, 3);
            if (g == 0) goal = ri(-1000000000, 1000000000);
            else if (g == 1) { int x = ri(0, 1000), v = nums[ri(0, len - 1)]; int op = ri(0, 2); long y = op == 0 ? (long) x + v : op == 1 ? (long) x - v : x ^ v; goal = (int) y; }
            else goal = ri(0, 1000);
            if (goal == start) continue;
            same(ref2059(nums, start, goal), Layer6Problems.lc2059MinimumOperationsToConvertNumber(copy(nums), start, goal), nums, start, goal);
        }
    }

    // 2376 Count Special Integers (shared list for 357 and 1012): every positive number up to 1,987,654,320 with all digits different, listed in rising order
    static int[] dd2376 = null; static int ddn2376 = 0;
    static void gen2376(long v, int used, int left) {
        if (left == 0) { if (v <= Integer.MAX_VALUE) { if (ddn2376 == dd2376.length) dd2376 = Arrays.copyOf(dd2376, dd2376.length * 2); dd2376[ddn2376++] = (int) v; } return; }
        for (int d = 0; d <= 9; d++) if ((used >> d & 1) == 0) gen2376(v * 10 + d, used | 1 << d, left - 1);
    }
    static long upTo2376(long n) {                        // how many positive numbers <= n have all digits different
        if (dd2376 == null) {
            dd2376 = new int[1 << 20];
            for (int len = 1; len <= 10; len++) for (int first = 1; first <= (len == 10 ? 2 : 9); first++) gen2376(first, 1 << first, len - 1);
        }
        int lo = 0, hi = ddn2376;
        while (lo < hi) { int m = (lo + hi) >>> 1; if (dd2376[m] <= n) lo = m + 1; else hi = m; }
        return lo;
    }
    static boolean uniq2376(long x) { int used = 0; do { int d = (int) (x % 10); if ((used >> d & 1) == 1) return false; used |= 1 << d; x /= 10; } while (x > 0); return true; }
    static void p2376() {
        int[] small = new int[100001];
        for (int x = 1; x <= 100000; x++) small[x] = small[x - 1] + (uniq2376(x) ? 1 : 0);
        int[] fixed = {1, 9, 10, 11, 20, 100, 135, 999, 1000, 987654321, 1023456789, 1234567890, 1987654320, 1987654321, 2000000000, 999999999};
        for (int n : fixed) same(upTo2376(n), (long) Layer6Problems.lc2376CountSpecialIntegers(n), n);
        for (int t = 0; t < 400; t++) {
            if (t % 2 == 0) { int n = ri(1, 100000); same((long) small[n], (long) Layer6Problems.lc2376CountSpecialIntegers(n), n); }
            else { int n = t % 4 == 1 ? ri(1, 2000000000) : ri(1000000000, 2000000000); same(upTo2376(n), (long) Layer6Problems.lc2376CountSpecialIntegers(n), n); }
        }
    }

    // 334 Increasing Triplet Subsequence: every three places tried
    static void p334() {
        int[][] fixed = {{1}, {1, 2}, {1, 2, 3}, {3, 2, 1}, {2, 1, 5, 0, 4, 6}, {5, 4, 3, 2, 1}, {Integer.MIN_VALUE, 0, Integer.MAX_VALUE},
            {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE}, {1, 1, 1, 2, 2, 2}, {20, 100, 10, 12, 5, 13}};
        for (int[] a : fixed) same(ref334(a), Layer6Problems.lc334IncreasingTripletSubsequence(copy(a)), a);
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? IntStream.range(0, ri(1, 12)).map(i -> rnd.nextInt()).toArray() : t % 3 == 1 ? ia(ri(1, 12), 0, 3) : ia(ri(1, 30), -50, 50);
            same(ref334(a), Layer6Problems.lc334IncreasingTripletSubsequence(copy(a)), a);
        }
    }
    static boolean ref334(int[] a) {
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] < a[j] && a[j] < a[k]) return true;
        return false;
    }

    // 357 Count Numbers with Unique Digits: a direct count below 10^n (n <= 6), the shared list beyond; only nine inputs exist
    static void p357() {
        long pow = 1;
        for (int n = 0; n <= 8; n++) {
            same(1 + upTo2376(pow - 1), (long) Layer6Problems.lc357CountNumbersWithUniqueDigits(n), n);
            if (n <= 6) { long c = 0; for (long x = 0; x < pow; x++) if (uniq2376(x)) c++; same(c, (long) Layer6Problems.lc357CountNumbersWithUniqueDigits(n), n); }
            pow *= 10;
        }
    }

    // 523 Continuous Subarray Sum: every stretch of two or more items summed in a long
    static boolean ref523(int[] a, int k) {
        for (int i = 0; i < a.length; i++) { long s = a[i]; for (int j = i + 1; j < a.length; j++) { s += a[j]; if (s % k == 0) return true; } }
        return false;
    }
    static void p523() {
        int[][] fa = {{23, 2, 4, 6, 7}, {23, 2, 6, 4, 7}, {23, 2, 6, 4, 7}, {0}, {0, 0}, {5, 0, 0, 0}, {1, 0}, {Integer.MAX_VALUE}, {1073741823, 1073741824}, {6}};
        int[] fk = {6, 6, 13, 1, 1, 3, 2, Integer.MAX_VALUE, Integer.MAX_VALUE, 6};
        for (int i = 0; i < fa.length; i++) same(ref523(fa[i], fk[i]), Layer6Problems.lc523ContinuousSubarraySum(copy(fa[i]), fk[i]), fa[i], fk[i]);
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25); int[] a; int k;
            if (t % 3 == 0) { a = ia(n, 0, 20); k = ri(1, 30); }
            else if (t % 3 == 1) { a = ia(n, 0, 1000000000); k = ri(1, Integer.MAX_VALUE); }
            else { a = ia(n, 0, 6); k = ri(1, 4); }
            long sum = 0; for (int i = 0; i < n; i++) { if (sum + a[i] > Integer.MAX_VALUE) a[i] = (int) (Integer.MAX_VALUE - sum); sum += a[i]; }
            if (t % 7 == 0 && sum > 0) k = (int) Math.min(Integer.MAX_VALUE, sum);
            same(ref523(a, k), Layer6Problems.lc523ContinuousSubarraySum(copy(a), k), a, k);
        }
    }

    // 639 Decode Ways II: each letter code 1..26 matched against the string at each place ('*' matches any digit 1..9), counted with a memo
    static long ref639(String s, int i, long[] memo) {
        if (i == s.length()) return 1;
        if (memo[i] >= 0) return memo[i];
        long w = 0;
        for (int code = 1; code <= 26; code++) {
            String d = String.valueOf(code);
            if (i + d.length() > s.length()) continue;
            boolean ok = true;
            for (int x = 0; x < d.length(); x++) { char c = s.charAt(i + x), e = d.charAt(x); if (!(c == e || (c == '*' && e != '0'))) ok = false; }
            if (ok) w = (w + ref639(s, i + d.length(), memo)) % 1000000007L;
        }
        return memo[i] = w;
    }
    static void p639() {
        String[] fixed = {"*", "1*", "2*", "**", "0", "10", "*0", "3*", "*1*1*0", "1", "27", "226"};
        for (String s : fixed) { long[] m = new long[s.length()]; Arrays.fill(m, -1); same(ref639(s, 0, m), (long) Layer6Problems.lc639DecodeWaysII(s), s); }
        for (int t = 0; t < 400; t++) {
            String s = t < 380 ? rs(ri(1, 12), t % 2 == 0 ? "012*" : "0123456789**") : rs(ri(500, 3000), "12**");
            long[] m = new long[s.length()]; Arrays.fill(m, -1);
            same(ref639(s, 0, m), (long) Layer6Problems.lc639DecodeWaysII(s), s.length() > 60 ? "length " + s.length() : s);
        }
    }

    // 790 Domino and Tromino Tiling: a cell-by-cell placement count over the 2-by-n board with the filled state of the next four cells remembered
    static final int[][][] shapes790 = {                     // cells as {column offset, row}; row-0 anchor and row-1 anchor shapes
        {{0, 0}, {0, 1}}, {{0, 0}, {1, 0}}, {{0, 1}, {1, 1}},
        {{0, 0}, {0, 1}, {1, 0}}, {{0, 0}, {0, 1}, {1, 1}}, {{0, 0}, {1, 0}, {1, 1}}, {{0, 1}, {1, 0}, {1, 1}}};
    static long ref790(int n) {
        long p = 1000000007L;
        long[][] f = new long[2 * n + 1][16];
        f[2 * n][0] = 1;
        for (int k = 2 * n - 1; k >= 0; k--) for (int mask = 0; mask < 16; mask++) {
            if ((mask & 1) == 1) { f[k][mask] = f[k + 1][mask >> 1]; continue; }
            int col = k / 2, row = k % 2; long w = 0;
            for (int[][] sh : shapes790) {
                int minK = Integer.MAX_VALUE; boolean ok = true; int nm = mask;
                for (int[] cell : sh) minK = Math.min(minK, (col + cell[0]) * 2 + cell[1]);
                if (minK != k) continue;                     // the shape's first cell is the anchor
                for (int[] cell : sh) {
                    int cc = col + cell[0], kk = cc * 2 + cell[1], off = kk - k;
                    if (cc >= n || off > 3 || (nm >> off & 1) == 1) { ok = false; break; }
                    nm |= 1 << off;
                }
                if (ok) w = (w + f[k + 1][nm >> 1]) % p;
            }
            f[k][mask] = w;
        }
        return f[0][0];
    }
    static void p790() {
        long[] known = {0, 1, 2, 5, 11, 24, 53, 117, 258, 569, 1255};
        for (int n = 1; n <= 10; n++) same(known[n], (long) Layer6Problems.lc790DominoAndTrominoTiling(n), n);
        for (int n = 1; n <= 1000; n += (n < 60 ? 1 : 3)) same(ref790(n), (long) Layer6Problems.lc790DominoAndTrominoTiling(n), n);
    }

    // 930 Binary Subarrays With Sum: every stretch summed
    static void p930() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[] a = t % 4 == 0 ? ia(n, 0, 0) : t % 4 == 1 ? ia(n, 1, 1) : ia(n, 0, 1);
            int goal = ri(0, n);
            if (t % 3 == 0) goal = ri(0, Math.min(n, 3));
            long c = 0;
            for (int i = 0; i < n; i++) { int s = 0; for (int j = i; j < n; j++) { s += a[j]; if (s == goal) c++; } }
            same(c, (long) Layer6Problems.lc930BinarySubarraysWithSum(copy(a), goal), a, goal);
        }
    }

    // 1012 Numbers With Repeated Digits: a direct count up to n (small n), n less the shared list's count (large n)
    static void p1012() {
        int[] small = new int[100001];
        for (int x = 1; x <= 100000; x++) small[x] = small[x - 1] + (uniq2376(x) ? 0 : 1);
        int[] fixed = {1, 10, 11, 20, 100, 1000, 1000000000, 999999999, 987654321, 123456789};
        for (int n : fixed) same(n - upTo2376(n), (long) Layer6Problems.lc1012NumbersWithRepeatedDigits(n), n);
        for (int t = 0; t < 400; t++) {
            if (t % 2 == 0) { int n = ri(1, 100000); same((long) small[n], (long) Layer6Problems.lc1012NumbersWithRepeatedDigits(n), n); }
            else { int n = ri(1, 1000000000); same(n - upTo2376(n), (long) Layer6Problems.lc1012NumbersWithRepeatedDigits(n), n); }
        }
    }

    // 1034 Coloring A Border: the region found by a stack walk, a cell is border when on the grid's edge or next to a cell outside the region
    static int[][] ref1034(int[][] g, int row, int col, int color) {
        int r = g.length, c = g[0].length; boolean[][] in = new boolean[r][c];
        ArrayDeque<int[]> st = new ArrayDeque<>(); st.push(new int[]{row, col}); in[row][col] = true;
        int[][] dd = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!st.isEmpty()) { int[] x = st.pop(); for (int[] d : dd) { int a = x[0] + d[0], b = x[1] + d[1]; if (a >= 0 && b >= 0 && a < r && b < c && !in[a][b] && g[a][b] == g[row][col]) { in[a][b] = true; st.push(new int[]{a, b}); } } }
        int[][] out = copy(g);
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (in[i][j]) {
            boolean border = i == 0 || j == 0 || i == r - 1 || j == c - 1;
            for (int[] d : dd) { int a = i + d[0], b = j + d[1]; if (a >= 0 && b >= 0 && a < r && b < c && !in[a][b]) border = true; }
            if (border) out[i][j] = color;
        }
        return out;
    }
    static void p1034() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 7), c = ri(1, 7);
            int[][] g = t % 3 == 0 ? grid(r, c, 1, 2) : t % 3 == 1 ? grid(r, c, 1000, 1000) : grid(r, c, 1, 4);
            if (t % 3 == 1) for (int x = 0; x < 3; x++) g[ri(0, r - 1)][ri(0, c - 1)] = ri(1, 1000);
            int row = ri(0, r - 1), col = ri(0, c - 1), color = t % 4 == 0 ? g[row][col] : ri(1, 4);
            same(ref1034(g, row, col, color), Layer6Problems.lc1034ColoringABorder(copy(g), row, col, color), g, row, col, color);
        }
    }

    // 1091 Shortest Path in Binary Matrix: path lengths relaxed over the eight neighbours until nothing changes
    static int ref1091(int[][] g) {
        int n = g.length;
        if (g[0][0] == 1 || g[n - 1][n - 1] == 1) return -1;
        int inf = Integer.MAX_VALUE / 2; int[][] d = new int[n][n];
        for (int[] row : d) Arrays.fill(row, inf);
        d[0][0] = 1; boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (g[i][j] == 0)
                for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                    int x = i + a, y = j + b;
                    if (x >= 0 && y >= 0 && x < n && y < n && g[x][y] == 0 && d[x][y] + 1 < d[i][j]) { d[i][j] = d[x][y] + 1; changed = true; }
                }
        }
        return d[n - 1][n - 1] >= inf ? -1 : d[n - 1][n - 1];
    }
    static void p1091() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 8);
            int[][] g = new int[n][n];
            int q = t % 3 == 0 ? 2 : t % 3 == 1 ? 3 : 5;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) g[i][j] = rnd.nextInt(q) == 0 ? 1 : 0;
            if (t % 5 != 0) { g[0][0] = 0; g[n - 1][n - 1] = 0; }
            same(ref1091(g), Layer6Problems.lc1091ShortestPathInBinaryMatrix(copy(g)), g);
        }
    }

    // 1254 Number of Closed Islands: groups of 0 cells found by a stack walk, counted when no cell sits on the edge
    static int ref1254(int[][] g) {
        int r = g.length, c = g[0].length, count = 0; boolean[][] seen = new boolean[r][c];
        int[][] dd = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 0 && !seen[i][j]) {
            boolean closed = true; ArrayDeque<int[]> st = new ArrayDeque<>(); st.push(new int[]{i, j}); seen[i][j] = true;
            while (!st.isEmpty()) {
                int[] x = st.pop();
                if (x[0] == 0 || x[1] == 0 || x[0] == r - 1 || x[1] == c - 1) closed = false;
                for (int[] d : dd) { int a = x[0] + d[0], b = x[1] + d[1]; if (a >= 0 && b >= 0 && a < r && b < c && !seen[a][b] && g[a][b] == 0) { seen[a][b] = true; st.push(new int[]{a, b}); } }
            }
            if (closed) count++;
        }
        return count;
    }
    static void p1254() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            int[][] g = new int[r][c]; int q = t % 3 + 2;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = rnd.nextInt(q) == 0 ? 0 : 1;
            if (t % 4 == 0) for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (i == 0 || j == 0 || i == r - 1 || j == c - 1) g[i][j] = 1;
            same(ref1254(g), Layer6Problems.lc1254NumberOfClosedIslands(copy(g)), g);
        }
    }

    // 1278 Palindrome Partitioning III: every choice of k-1 cut places, each piece's changes counted by comparing ends
    static int ref1278(String s, int k) {
        int n = s.length(), best = Integer.MAX_VALUE;
        for (int m = 0; m < (1 << (n - 1)); m++) {
            if (Integer.bitCount(m) != k - 1) continue;
            int cost = 0, start = 0;
            for (int i = 0; i < n; i++) if (i == n - 1 || (m >> i & 1) == 1) {
                for (int a = start, b = i; a < b; a++, b--) if (s.charAt(a) != s.charAt(b)) cost++;
                start = i + 1;
            }
            best = Math.min(best, cost);
        }
        return best;
    }
    static void p1278() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 12), t % 2 == 0 ? "ab" : "abcd");
            int k = ri(1, s.length());
            same(ref1278(s, k), Layer6Problems.lc1278PalindromePartitioningIII(s, k), s, k);
        }
    }

    // 1416 Restore The Array: every last-free split tried from each place with a memo, a piece read as a number only when short enough
    static long ref1416(String s, long k, int i, long[] memo) {
        if (i == s.length()) return 1;
        if (memo[i] >= 0) return memo[i];
        long w = 0;
        if (s.charAt(i) != '0')
            for (int j = i + 1; j <= s.length() && j - i <= 18; j++) {
                long v = Long.parseLong(s.substring(i, j));
                if (v > k) break;
                w = (w + ref1416(s, k, j, memo)) % 1000000007L;
            }
        return memo[i] = w;
    }
    static void p1416() {
        for (int t = 0; t < 400; t++) {
            String s = t < 360 ? rs(1, "123456789") + rs(ri(0, 13), t % 2 == 0 ? "0001" : "0123456789") : rs(1, "123456789") + rs(ri(200, 2000), "1111111110");
            long k = t % 4 == 0 ? 1000000000 : t % 4 == 1 ? ri(1, 30) : t % 4 == 2 ? ri(1, 1000000000) : ri(1, 1000);
            long[] memo = new long[s.length()]; Arrays.fill(memo, -1);
            same(ref1416(s, k, 0, memo), (long) Layer6Problems.lc1416RestoreTheArray(s, (int) k), s.length() > 60 ? "length " + s.length() : s, k);
        }
    }

    // 1590 Make Sum Divisible by P: every proper stretch tried, sums in long
    static int ref1590(int[] a, int p) {
        long total = 0; for (int x : a) total += x;
        if (total % p == 0) return 0;
        int n = a.length, best = -1;
        for (int i = 0; i < n; i++) { long s = 0; for (int j = i; j < n; j++) { s += a[j]; if (j - i + 1 < n && (total - s) % p == 0 && (best < 0 || j - i + 1 < best)) best = j - i + 1; } }
        return best;
    }
    static void p1590() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20); int[] a; int p;
            if (t % 3 == 0) { a = ia(n, 1, 1000000000); p = ri(1, 1000000000); }
            else if (t % 3 == 1) { a = ia(n, 1, 20); p = ri(1, 12); }
            else { a = ia(n, 999999990, 1000000000); p = ri(1, 50); }
            same(ref1590(a, p), Layer6Problems.lc1590MakeSumDivisibleByP(copy(a), p), a, p);
        }
    }

    // 1690 Stone Game VII: the full game tree, each player taking the move best for their own lead
    static int ref1690(int[] a, int i, int j) {
        if (i >= j) return 0;
        int sum = 0; for (int x = i; x <= j; x++) sum += a[x];
        return Math.max(sum - a[i] - ref1690(a, i + 1, j), sum - a[j] - ref1690(a, i, j - 1));
    }
    static void p1690() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 12), t % 3 == 0 ? 1000 : 1, 1000);
            if (t % 3 == 1) a = ia(a.length, 1, 5);
            same(ref1690(a, 0, a.length - 1), Layer6Problems.lc1690StoneGameVII(copy(a)), a);
        }
    }

    // 1905 Count Sub Islands: islands of the second grid found by a stack walk, counted when every cell is land in the first
    static int ref1905(int[][] g1, int[][] g2) {
        int r = g2.length, c = g2[0].length, count = 0; boolean[][] seen = new boolean[r][c];
        int[][] dd = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g2[i][j] == 1 && !seen[i][j]) {
            boolean sub = true; ArrayDeque<int[]> st = new ArrayDeque<>(); st.push(new int[]{i, j}); seen[i][j] = true;
            while (!st.isEmpty()) {
                int[] x = st.pop(); if (g1[x[0]][x[1]] == 0) sub = false;
                for (int[] d : dd) { int a = x[0] + d[0], b = x[1] + d[1]; if (a >= 0 && b >= 0 && a < r && b < c && !seen[a][b] && g2[a][b] == 1) { seen[a][b] = true; st.push(new int[]{a, b}); } }
            }
            if (sub) count++;
        }
        return count;
    }
    static void p1905() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            int[][] g1 = new int[r][c], g2 = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) { g1[i][j] = rnd.nextInt(5) == 0 ? 0 : 1; g2[i][j] = rnd.nextInt(t % 2 == 0 ? 2 : 3) == 0 ? 0 : 1; }
            same(ref1905(g1, g2), Layer6Problems.lc1905CountSubIslands(copy(g1), copy(g2)), g1, g2);
        }
    }

    // 1926 Nearest Exit from Entrance in Maze: step counts relaxed over open side neighbours until stable, the nearest open border cell other than the entrance
    static int ref1926(char[][] m, int[] e) {
        int r = m.length, c = m[0].length, inf = Integer.MAX_VALUE / 2; int[][] d = new int[r][c];
        for (int[] row : d) Arrays.fill(row, inf);
        d[e[0]][e[1]] = 0; boolean changed = true;
        int[][] dd = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (changed) {
            changed = false;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (m[i][j] == '.')
                for (int[] x : dd) { int a = i + x[0], b = j + x[1]; if (a >= 0 && b >= 0 && a < r && b < c && m[a][b] == '.' && d[a][b] + 1 < d[i][j]) { d[i][j] = d[a][b] + 1; changed = true; } }
        }
        int best = -1;
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++)
            if ((i == 0 || j == 0 || i == r - 1 || j == c - 1) && m[i][j] == '.' && !(i == e[0] && j == e[1]) && d[i][j] < inf && (best < 0 || d[i][j] < best)) best = d[i][j];
        return best;
    }
    static void p1926() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 7), c = ri(1, 7);
            char[][] m = cgrid(r, c, t % 2 == 0 ? ".+" : "..+");
            int[] e = {ri(0, r - 1), ri(0, c - 1)};
            if (t % 3 == 0) { e[0] = ri(1, Math.max(1, r - 2)) % r; e[1] = ri(1, Math.max(1, c - 2)) % c; }
            m[e[0]][e[1]] = '.';
            same(ref1926(m, e), Layer6Problems.lc1926NearestExitFromEntranceInMaze(copy(m), e.clone()), m, e);
        }
    }

    // 1964 Find the Longest Valid Obstacle Course at Each Position: for each place, one more than the best earlier place with a value not above it
    static void p1964() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[] a = t % 3 == 0 ? ia(n, 1, 3) : t % 3 == 1 ? ia(n, 1, 10000000) : ia(n, 9999990, 10000000);
            int[] f = new int[n];
            for (int i = 0; i < n; i++) { f[i] = 1; for (int j = 0; j < i; j++) if (a[j] <= a[i]) f[i] = Math.max(f[i], f[j] + 1); }
            same(f, Layer6Problems.lc1964FindTheLongestValidObstacleCourseAtEachPosition(copy(a)), a);
        }
    }

    // 2045 Second Minimum Time to Reach Destination: walk lengths that reach node n found step by step, the time of the second shortest one simulated with the lights
    static int ref2045(int n, int[][] edges, int time, int change) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        boolean[] at = new boolean[n + 1]; at[1] = true;
        int first = -1;
        for (int len = 1; len <= 4 * n + 4; len++) {
            boolean[] nx = new boolean[n + 1];
            for (int v = 1; v <= n; v++) if (at[v]) for (int w : adj.get(v)) nx[w] = true;
            at = nx;
            if (at[n]) {
                if (first < 0) first = len;
                else {
                    long t = 0;
                    for (int s = 0; s < len; s++) { if ((t / change) % 2 == 1) t = (t / change + 1) * change; t += time; }
                    return (int) t;
                }
            }
        }
        return -1;
    }
    static void p2045() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 8);
            Set<Long> seen = new HashSet<>(); List<int[]> es = new ArrayList<>();
            for (int[] e : treeEdges(n)) { int a = e[0] + 1, b = e[1] + 1; seen.add((long) Math.min(a, b) * 100 + Math.max(a, b)); es.add(new int[]{a, b}); }
            int extra = ri(0, n);
            for (int x = 0; x < extra; x++) { int a = ri(1, n), b = ri(1, n); if (a == b || !seen.add((long) Math.min(a, b) * 100 + Math.max(a, b))) continue; es.add(new int[]{a, b}); }
            int[][] edges = es.toArray(new int[0][]);
            int time = t % 3 == 0 ? ri(990, 1000) : ri(1, 1000), change = t % 4 == 0 ? ri(1, 5) : ri(1, 1000);
            same(ref2045(n, edges, time, change), Layer6Problems.lc2045SecondMinimumTimeToReachDestination(n, copy(edges), time, change), n, edges, time, change);
        }
    }

    // 2111 Minimum Operations to Make the Array K-Increasing: each chain keeps its longest non-falling subsequence (quadratic table), the rest change
    static void p2111() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25);
            int[] a = t % 3 == 0 ? ia(n, 1, 3) : t % 3 == 1 ? ia(n, 1, 100000) : ia(n, 1, 8);
            int k = ri(1, n), ops = 0;
            for (int s = 0; s < k; s++) {
                List<Integer> ch = new ArrayList<>(); for (int i = s; i < n; i += k) ch.add(a[i]);
                int[] f = new int[ch.size()]; int keep = 0;
                for (int i = 0; i < f.length; i++) { f[i] = 1; for (int j = 0; j < i; j++) if (ch.get(j) <= ch.get(i)) f[i] = Math.max(f[i], f[j] + 1); keep = Math.max(keep, f[i]); }
                ops += ch.size() - keep;
            }
            same(ops, Layer6Problems.lc2111MinimumOperationsToMakeTheArrayKIncreasing(copy(a), k), a, k);
        }
    }

    // 2140 Solving Questions With Brainpower: every choice of solve or skip tried (small), a plain table from the back (large, for long totals)
    static long ref2140(int[][] q, int i) {
        if (i >= q.length) return 0;
        return Math.max(ref2140(q, i + 1), q[i][0] + ref2140(q, i + q[i][1] + 1));
    }
    static void p2140() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15);
            int[][] q = new int[n][];
            for (int i = 0; i < n; i++) q[i] = new int[]{t % 3 == 0 ? ri(99990, 100000) : ri(1, 100000), t % 2 == 0 ? ri(1, 3) : ri(1, 100000)};
            same(ref2140(q, 0), Layer6Problems.lc2140SolvingQuestionsWithBrainpower(copy(q)), q);
        }
        for (int t = 0; t < 5; t++) {
            int n = 100000; int[][] q = new int[n][];
            for (int i = 0; i < n; i++) q[i] = new int[]{ri(90000, 100000), ri(1, 2)};
            long[] f = new long[n + 1];
            for (int i = n - 1; i >= 0; i--) f[i] = Math.max(f[i + 1], q[i][0] + f[Math.min(n, i + q[i][1] + 1)]);
            same(f[0], Layer6Problems.lc2140SolvingQuestionsWithBrainpower(copy(q)), "100000 questions near the limit");
        }
    }

    // 2266 Count Number of Texts: from each place, a letter of 1..3 (1..4 for keys 7 and 9) equal presses, counted with a memo
    static long ref2266(String s, int i, long[] memo) {
        if (i == s.length()) return 1;
        if (memo[i] >= 0) return memo[i];
        int max = s.charAt(i) == '7' || s.charAt(i) == '9' ? 4 : 3; long w = 0;
        for (int len = 1; len <= max && i + len <= s.length(); len++) {
            if (s.charAt(i + len - 1) != s.charAt(i)) break;
            w = (w + ref2266(s, i + len, memo)) % 1000000007L;
        }
        return memo[i] = w;
    }
    static void p2266() {
        String[] fixed = {"2", "22233", "222222222222222222222222222222222222", "7777", "9999999", "23456789"};
        for (String s : fixed) { long[] m = new long[s.length()]; Arrays.fill(m, -1); same(ref2266(s, 0, m), (long) Layer6Problems.lc2266CountNumberOfTexts(s), s); }
        for (int t = 0; t < 400; t++) {
            String s;
            if (t < 380) { StringBuilder sb = new StringBuilder(); int runs = ri(1, 5); for (int x = 0; x < runs; x++) { char ch = "23456789".charAt(ri(0, 7)); for (int y = ri(1, 7); y > 0; y--) sb.append(ch); } s = sb.toString(); }
            else s = rs(ri(1000, 3000), t % 2 == 0 ? "7" : "79");
            long[] m = new long[s.length()]; Arrays.fill(m, -1);
            same(ref2266(s, 0, m), (long) Layer6Problems.lc2266CountNumberOfTexts(s), s.length() > 60 ? "length " + s.length() : s);
        }
    }

    // 2328 Number of Increasing Paths in a Grid: every rising path walked out one by one (small grids), counted with a memo (larger grids)
    static long walk2328(int[][] g, int i, int j) {
        long c = 1; int[][] dd = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dd) { int a = i + d[0], b = j + d[1]; if (a >= 0 && b >= 0 && a < g.length && b < g[0].length && g[a][b] > g[i][j]) c += walk2328(g, a, b); }
        return c;
    }
    static long memo2328(int[][] g, int i, int j, long[][] m) {
        if (m[i][j] > 0) return m[i][j];
        long c = 1; int[][] dd = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dd) { int a = i + d[0], b = j + d[1]; if (a >= 0 && b >= 0 && a < g.length && b < g[0].length && g[a][b] > g[i][j]) c = (c + memo2328(g, a, b, m)) % 1000000007L; }
        return m[i][j] = c;
    }
    static void p2328() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 4), c = ri(1, 4);
            int[][] g = t % 3 == 0 ? grid(r, c, 1, 2) : t % 3 == 1 ? grid(r, c, 1, 16) : grid(r, c, 99990, 100000);
            long total = 0; for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) total += walk2328(g, i, j);
            same(total % 1000000007L, (long) Layer6Problems.lc2328NumberOfIncreasingPathsInAGrid(copy(g)), g);
        }
        for (int t = 0; t < 10; t++) {                       // a rising snake makes the counts pass the modulus
            int r = 40, c = 40; int[][] g = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = t % 2 == 0 ? i + j + 1 : ri(1, 100000);
            long[][] m = new long[r][c]; long total = 0;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) total = (total + memo2328(g, i, j, m)) % 1000000007L;
            same(total, (long) Layer6Problems.lc2328NumberOfIncreasingPathsInAGrid(copy(g)), "40x40 grid", t % 2 == 0 ? "i+j+1" : "random");
        }
    }

    // 2612 Minimum Reverse Operations: a breadth-first search where every window holding the 1 is tried
    static int[] ref2612(int n, int p, int[] banned, int k) {
        boolean[] ban = new boolean[n]; for (int b : banned) ban[b] = true;
        int[] d = new int[n]; Arrays.fill(d, -1); d[p] = 0;
        ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(p);
        while (!q.isEmpty()) {
            int i = q.poll();
            for (int s = 0; s + k <= n; s++) if (s <= i && i <= s + k - 1) {
                int j = s + (s + k - 1) - i;
                if (!ban[j] && d[j] < 0) { d[j] = d[i] + 1; q.add(j); }
            }
        }
        return d;
    }
    static void p2612() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 16), p = ri(0, n - 1), k = ri(1, n);
            List<Integer> bl = new ArrayList<>();
            for (int i = 0; i < n; i++) if (i != p && rnd.nextInt(t % 2 == 0 ? 6 : 3) == 0) bl.add(i);
            Collections.shuffle(bl, rnd);
            int[] banned = arr(bl);
            same(ref2612(n, p, banned, k), Layer6Problems.lc2612MinimumReverseOperations(n, p, copy(banned), k), n, p, banned, k);
        }
    }

    // 2719 Count of Integers: a direct loop (small bounds), a top-down digit count with BigInteger bounds (bounds to 22 digits)
    static long down2719(String s, int pos, int sum, boolean tight, int lo, int hi, Map<String, Long> memo) {
        if (sum > hi) return 0;
        if (pos == s.length()) return sum >= lo ? 1 : 0;
        String key = pos + "," + sum + "," + tight;
        Long known = memo.get(key); if (known != null) return known;
        long w = 0; int top = tight ? s.charAt(pos) - '0' : 9;
        for (int d = 0; d <= top; d++) w = (w + down2719(s, pos + 1, sum + d, tight && d == top, lo, hi, memo)) % 1000000007L;
        memo.put(key, w);
        return w;
    }
    static long ref2719(String a, String b, int lo, int hi) {
        String am1 = new java.math.BigInteger(a).subtract(java.math.BigInteger.ONE).toString();
        long x = down2719(b, 0, 0, true, lo, hi, new HashMap<>()), y = down2719(am1, 0, 0, true, lo, hi, new HashMap<>());
        return ((x - y) % 1000000007L + 1000000007L) % 1000000007L;
    }
    static void p2719() {
        for (int t = 0; t < 400; t++) {
            String a, b; int lo, hi; long expected;
            if (t % 2 == 0) {
                int x = ri(1, 3000), y = ri(x, 3000); lo = ri(1, 30); hi = ri(lo, 40);
                long c = 0; for (int v = x; v <= y; v++) { int s = 0; for (int w = v; w > 0; w /= 10) s += w % 10; if (s >= lo && s <= hi) c++; }
                a = String.valueOf(x); b = String.valueOf(y); expected = c;
            } else {
                java.math.BigInteger x = new java.math.BigInteger(rs(1, "123456789") + rs(ri(0, 21), "0123456789"));
                java.math.BigInteger y = new java.math.BigInteger(rs(1, "123456789") + rs(ri(0, 21), "0123456789"));
                if (t % 5 == 1) y = java.math.BigInteger.TEN.pow(22);
                if (x.compareTo(y) > 0) { java.math.BigInteger z = x; x = y; y = z; }
                a = x.toString(); b = y.toString(); lo = ri(1, 400); hi = ri(lo, 400);
                if (t % 3 == 0) { lo = ri(1, 60); hi = ri(lo, 120); }
                expected = ref2719(a, b, lo, hi);
            }
            same(expected, (long) Layer6Problems.lc2719CountOfIntegers(a, b, lo, hi), a, b, lo, hi);
        }
    }

    // 2845 Count of Interesting Subarrays: every stretch counted directly
    static void p2845() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25); int modulo = t % 3 == 0 ? ri(1, 1000000000) : ri(1, 4);
            int k = t % 3 == 0 && t % 2 == 0 ? ri(0, 2) : ri(0, modulo - 1);
            if (k >= modulo) k = modulo - 1;
            int[] a = t % 3 == 0 ? ia(n, 1, 1000000000) : ia(n, 1, 9);
            if (t % 3 == 0) for (int i = 0; i < n; i++) if (rb()) { long v = k + (long) modulo * ri(0, 1); if (v == 0 || v > 1000000000L) v = k > 0 ? k : modulo; a[i] = (int) v; }   // items with remainder k
            long c = 0;
            for (int i = 0; i < n; i++) { long cnt = 0; for (int j = i; j < n; j++) { if (a[j] % modulo == k) cnt++; if (cnt % modulo == k) c++; } }
            same(c, Layer6Problems.lc2845CountOfInterestingSubarrays(list(a), modulo, k), a, modulo, k);
        }
    }

    // 3243 Shortest Distance After Road Addition Queries I: roads only go forward, so distances are filled city by city after each new road
    static void p3243() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 12);
            List<int[]> all = new ArrayList<>();
            for (int u = 0; u < n; u++) for (int v = u + 2; v < n; v++) all.add(new int[]{u, v});
            Collections.shuffle(all, rnd);
            int m = ri(1, Math.min(all.size(), 10));
            int[][] qs = all.subList(0, m).toArray(new int[0][]);
            int[] expected = new int[m];
            List<int[]> roads = new ArrayList<>();
            for (int x = 0; x < m; x++) {
                roads.add(qs[x]);
                int[] d = new int[n];
                for (int v = 1; v < n; v++) { d[v] = d[v - 1] + 1; for (int[] r : roads) if (r[1] == v) d[v] = Math.min(d[v], d[r[0]] + 1); }
                expected[x] = d[n - 1];
            }
            same(expected, Layer6Problems.lc3243ShortestDistanceAfterRoadAdditionQueriesI(n, copy(qs)), n, qs);
        }
    }

    // 3573 Best Time to Buy and Sell Stock V: every sequence of opening, closing or waiting tried day by day, no close and open on one day
    static long ref3573(int[] p, int k, int day, int state, long open, int used) {
        if (day == p.length) return state == 0 ? 0 : Long.MIN_VALUE / 4;
        long best = ref3573(p, k, day + 1, state, open, used);
        if (state == 0 && used < k) {
            best = Math.max(best, ref3573(p, k, day + 1, 1, p[day], used + 1));
            best = Math.max(best, ref3573(p, k, day + 1, 2, p[day], used + 1));
        } else if (state == 1) best = Math.max(best, p[day] - open + ref3573(p, k, day + 1, 0, 0, used));
        else if (state == 2) best = Math.max(best, open - p[day] + ref3573(p, k, day + 1, 0, 0, used));
        return best;
    }
    static void p3573() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 10), k = ri(1, n / 2);
            int[] p = t % 3 == 0 ? ia(n, 1, 1000000000) : t % 3 == 1 ? ia(n, 1, 10) : ia(n, 999999990, 1000000000);
            if (t % 7 == 0) for (int i = 0; i < n; i++) p[i] = i % 2 == 0 ? 1 : 1000000000;
            same(ref3573(p, k, 0, 0, 0, 0), Layer6Problems.lc3573BestTimeToBuyAndSellStockV(copy(p), k), p, k);
        }
    }

    // 3665 Twisted Mirror Path Count: every path walked out, a mirror forcing the turn when it is entered
    static long walk3665(int[][] g, int i, int j, int dir) {    // dir: 0 arrived moving right, 1 moving down, -1 start
        int r = g.length, c = g[0].length;
        if (i >= r || j >= c) return 0;
        if (i == r - 1 && j == c - 1) return 1;
        if (g[i][j] == 1 && dir >= 0) return dir == 0 ? walk3665(g, i + 1, j, 1) : walk3665(g, i, j + 1, 0);
        return walk3665(g, i, j + 1, 0) + walk3665(g, i + 1, j, 1);
    }
    static void p3665() {
        for (int t = 0; t < 400; t++) {
            int r = ri(2, 7), c = ri(2, 7);
            int[][] g = new int[r][c]; int q = t % 3 + 2;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = rnd.nextInt(q) == 0 ? 1 : 0;
            g[0][0] = 0; g[r - 1][c - 1] = 0;
            same(walk3665(g, 0, 0, -1) % 1000000007L, (long) Layer6Problems.lc3665TwistedMirrorPathCount(copy(g)), g);
        }
    }

    // 3693 Climbing Stairs II: every sequence of jumps of 1 to 3 tried
    static long ref3693(int at, int n, int[] costs) {
        if (at == n) return 0;
        long best = Long.MAX_VALUE;
        for (int j = 1; j <= 3 && at + j <= n; j++) best = Math.min(best, costs[at + j - 1] + (long) j * j + ref3693(at + j, n, costs));
        return best;
    }
    static void p3693() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 14);
            int[] costs = t % 3 == 0 ? ia(n, 1, 3) : t % 3 == 1 ? ia(n, 1, 10000) : ia(n, 9990, 10000);
            same(ref3693(0, n, costs), (long) Layer6Problems.lc3693ClimbingStairsII(n, copy(costs)), n, costs);
        }
    }

    // 3729 Count Distinct Subarrays Divisible by K in Sorted Array: the value lists of all stretches with a total divisible by k, gathered in a set
    static void p3729() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25); int[] a; int k;
            if (t % 3 == 0) { a = sortedArr(n, 1, 3); k = ri(1, 6); }
            else if (t % 3 == 1) { a = sortedArr(n, 999999990, 1000000000); k = ri(1, 1000000000); if (rb()) k = ri(1, 7); }
            else { a = sortedArr(n, 1, 12); k = ri(1, 12); }
            Set<List<Integer>> got = new HashSet<>();
            for (int i = 0; i < n; i++) { long s = 0; List<Integer> l = new ArrayList<>(); for (int j = i; j < n; j++) { s += a[j]; l.add(a[j]); if (s % k == 0) got.add(new ArrayList<>(l)); } }
            same((long) got.size(), Layer6Problems.lc3729CountDistinctSubarraysDivisibleByKInSortedArray(copy(a), k), a, k);
        }
    }

    // 3825 Longest Strictly Increasing Subsequence With Non-Zero Bitwise AND: every subsequence tried
    static int ref3825(int[] a) {
        int n = a.length, best = 0;
        for (int m = 1; m < (1 << n); m++) {
            int last = -1, and = -1, len = 0; boolean ok = true;
            for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) { if (len > 0 && a[i] <= last) ok = false; last = a[i]; and &= a[i]; len++; }
            if (ok && and != 0) best = Math.max(best, len);
        }
        return best;
    }
    static void p3825() {
        int[][] fixed = {{0}, {0, 0, 0}, {1}, {5, 4, 3, 2, 1}, {1, 2, 4, 8}, {1, 3, 5, 7}, {1000000000, 999999999}};
        for (int[] a : fixed) same(ref3825(a), Layer6Problems.lc3825LongestStrictlyIncreasingSubsequenceWithNonZeroBitwiseAND(copy(a)), a);
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] a = t % 3 == 0 ? ia(n, 0, 15) : t % 3 == 1 ? ia(n, 0, 1000000000) : ia(n, 0, 3);
            same(ref3825(a), Layer6Problems.lc3825LongestStrictlyIncreasingSubsequenceWithNonZeroBitwiseAND(copy(a)), a);
        }
    }

    // 95 Unique Binary Search Trees II: every tree must be a search tree on 1..n, the shapes all different, and their number the Catalan number C(2n,n)/(n+1)
    static boolean bst95(Layer2.TreeNode t, int lo, int hi, List<Integer> inorder) {
        if (t == null) return true;
        if (t.val < lo || t.val > hi) return false;
        boolean ok = bst95(t.left, lo, t.val - 1, inorder);
        inorder.add(t.val);
        return ok && bst95(t.right, t.val + 1, hi, inorder);
    }
    static void p95() {
        for (int n = 1; n <= 8; n++) {
            List<Layer2.TreeNode> got = Layer6Problems.lc95UniqueBinarySearchTreesII(n);
            java.math.BigInteger cat = java.math.BigInteger.ONE;
            for (int i = 0; i < n; i++) cat = cat.multiply(java.math.BigInteger.valueOf(2L * n - i)).divide(java.math.BigInteger.valueOf(i + 1));
            cat = cat.divide(java.math.BigInteger.valueOf(n + 1));
            same(cat.longValue(), (long) (got == null ? -1 : got.size()), n);
            if (got == null) continue;
            Set<String> shapes = new HashSet<>();
            List<Integer> want = new ArrayList<>(); for (int i = 1; i <= n; i++) want.add(i);
            for (Layer2.TreeNode t : got) {
                List<Integer> in = new ArrayList<>();
                boolean ok = bst95(t, 1, n, in) && in.equals(want);
                boolean fresh = shapes.add(String.valueOf(levels(t)));
                check(ok && fresh, "n", n, "tree", levels(t), ok ? "repeated shape" : "not a search tree on 1..n");
            }
        }
    }

    // ---- 40 problems, Layer6Problems.java lines 863 to 1790
    // 279 Perfect Squares: a plain table of the fewest squares for every total up to 10000
    static int[] sq279;
    static int ref279(int n) {
        if (sq279 == null) {
            sq279 = new int[10001];
            for (int i = 1; i <= 10000; i++) { int b = Integer.MAX_VALUE; for (int j = 1; j * j <= i; j++) b = Math.min(b, sq279[i - j * j] + 1); sq279[i] = b; }
        }
        return sq279[n];
    }
    static void p279() {
        for (int n = 1; n <= 200; n++) same(ref279(n), Layer6Problems.lc279PerfectSquares(n), n);
        int[] fixed = {10000, 9999, 9998, 7, 28, 9973, 4096};
        for (int n : fixed) same(ref279(n), Layer6Problems.lc279PerfectSquares(n), n);
        for (int t = 0; t < 250; t++) { int n = ri(1, 10000); same(ref279(n), Layer6Problems.lc279PerfectSquares(n), n); }
    }

    // 740 Delete and Earn: every set of distinct values with no two one apart (small), or a take/skip walk over values (large)
    static int ref740(int[] a) {
        TreeMap<Integer, Integer> sum = new TreeMap<>();
        for (int v : a) sum.merge(v, v, Integer::sum);
        Integer[] vs = sum.keySet().toArray(new Integer[0]);
        int k = vs.length;
        if (k <= 12) {
            int best = 0;
            for (int m = 0; m < (1 << k); m++) {
                boolean ok = true; int s = 0;
                for (int i = 0; i < k && ok; i++) if ((m >> i & 1) == 1) {
                    s += sum.get(vs[i]);
                    if (i + 1 < k && (m >> (i + 1) & 1) == 1 && vs[i + 1] - vs[i] == 1) ok = false;
                }
                if (ok) best = Math.max(best, s);
            }
            return best;
        }
        long take = 0, skip = 0; int prev = Integer.MIN_VALUE;
        for (int v : vs) {
            long nt, ns = Math.max(take, skip);
            if (v == prev + 1) nt = skip + sum.get(v); else nt = Math.max(take, skip) + sum.get(v);
            take = nt; skip = ns; prev = v;
        }
        return (int) Math.max(take, skip);
    }
    static void p740() {
        int[][] fixed = {{1}, {3, 4, 2}, {2, 2, 3, 3, 3, 4}, {10000}, {1, 10000}, {5, 5, 5, 5}};
        for (int[] a : fixed) same(ref740(a), Layer6Problems.lc740DeleteAndEarn(copy(a)), a);
        for (int t = 0; t < 300; t++) { int[] a = ia(1, 25, 1, ri(1, 12)); same(ref740(a), Layer6Problems.lc740DeleteAndEarn(copy(a)), a); }
        for (int t = 0; t < 20; t++) { int[] a = ia(ri(1000, 20000), 1, t % 2 == 0 ? 10000 : 40); same(ref740(a), Layer6Problems.lc740DeleteAndEarn(copy(a)), "length " + a.length); }
        int[] big = new int[20000]; Arrays.fill(big, 10000);
        same(ref740(big), Layer6Problems.lc740DeleteAndEarn(copy(big)), "20000 copies of 10000");
    }

    // 773 Sliding Puzzle: breadth-first search outward from the solved board over all 720 boards, by grid coordinates
    static Map<String, Integer> d773;
    static void p773() {
        if (d773 == null) {
            d773 = new HashMap<>(); ArrayDeque<String> q = new ArrayDeque<>(); d773.put("123450", 0); q.add("123450");
            while (!q.isEmpty()) {
                String s = q.poll(); int z = s.indexOf('0'), zr = z / 3, zc = z % 3;
                int[][] dd = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
                for (int[] d : dd) { int nr = zr + d[0], nc = zc + d[1]; if (nr < 0 || nr > 1 || nc < 0 || nc > 2) continue;
                    char[] c = s.toCharArray(); int o = nr * 3 + nc; c[z] = c[o]; c[o] = '0'; String u = new String(c);
                    if (!d773.containsKey(u)) { d773.put(u, d773.get(s) + 1); q.add(u); } }
            }
        }
        List<int[]> all = new ArrayList<>();
        perms773(new int[6], new boolean[6], 0, all);
        for (int[] p : all) {
            int[][] b = {{p[0], p[1], p[2]}, {p[3], p[4], p[5]}};
            StringBuilder sb = new StringBuilder(); for (int v : p) sb.append(v);
            same(d773.getOrDefault(sb.toString(), -1), Layer6Problems.lc773SlidingPuzzle(copy(b)), b);
        }
    }
    static void perms773(int[] cur, boolean[] used, int i, List<int[]> out) {
        if (i == 6) { out.add(cur.clone()); return; }
        for (int v = 0; v < 6; v++) if (!used[v]) { used[v] = true; cur[i] = v; perms773(cur, used, i + 1, out); used[v] = false; }
    }

    // 815 Bus Routes: grow the set of reached stops one bus ride at a time
    static int ref815(int[][] routes, int s, int t) {
        if (s == t) return 0;
        Set<Integer> reached = new HashSet<>(); reached.add(s);
        boolean[] used = new boolean[routes.length];
        for (int k = 1; k <= routes.length; k++) {
            List<Integer> take = new ArrayList<>();
            for (int b = 0; b < routes.length; b++) if (!used[b]) for (int x : routes[b]) if (reached.contains(x)) { take.add(b); break; }
            if (take.isEmpty()) return -1;
            for (int b : take) { used[b] = true; for (int x : routes[b]) reached.add(x); }
            if (reached.contains(t)) return k;
        }
        return -1;
    }
    static void p815() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), hi = t % 5 == 0 ? 1_000_000 : 10;
            int[][] routes = new int[m][];
            for (int b = 0; b < m; b++) routes[b] = t % 5 == 0 ? distinct(ri(1, 5), 0, hi) : distinct(ri(1, Math.min(5, hi + 1)), 0, hi);
            int s, g;
            if (t % 5 == 0) { s = routes[ri(0, m - 1)][0]; g = rb() ? routes[ri(0, m - 1)][0] : ri(0, hi); }
            else if (t % 5 < 3) { s = routes[ri(0, m - 1)][0]; int[] rr = routes[ri(0, m - 1)]; g = rr[ri(0, rr.length - 1)]; }
            else { s = ri(0, hi + 1); g = ri(0, hi + 1); }
            same(ref815(routes, s, g), Layer6Problems.lc815BusRoutes(copy(routes), s, g), routes, s, g);
        }
        same(0, Layer6Problems.lc815BusRoutes(new int[][]{{1, 2}}, 7, 7), "source equals target off every route");
    }

    // 863 All Nodes Distance K in Binary Tree: distance through the lowest common ancestor of the root-to-node paths
    static void path863(Layer2.TreeNode t, List<Layer2.TreeNode> cur, Map<Layer2.TreeNode, List<Layer2.TreeNode>> out) {
        if (t == null) return;
        cur.add(t); out.put(t, new ArrayList<>(cur));
        path863(t.left, cur, out); path863(t.right, cur, out);
        cur.remove(cur.size() - 1);
    }
    static void p863() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            Layer2.TreeNode root = rtree(n, 0, 0);
            int[] vals = perm(Math.max(n, 1) + ri(0, 10));
            Map<Layer2.TreeNode, List<Layer2.TreeNode>> paths = new LinkedHashMap<>();
            path863(root, new ArrayList<>(), paths);
            List<Layer2.TreeNode> nodes = new ArrayList<>(paths.keySet());
            for (int i = 0; i < nodes.size(); i++) nodes.get(i).val = vals[i];
            Layer2.TreeNode target = nodes.get(ri(0, nodes.size() - 1));
            int k = t % 10 == 0 ? ri(0, 1000) : ri(0, 8);
            List<Integer> exp = new ArrayList<>();
            List<Layer2.TreeNode> pt = paths.get(target);
            for (Layer2.TreeNode x : nodes) {
                List<Layer2.TreeNode> px = paths.get(x); int c = 0;
                while (c < pt.size() && c < px.size() && pt.get(c) == px.get(c)) c++;
                if (pt.size() + px.size() - 2 * c == k) exp.add(x.val);
            }
            List<Integer> lv = levels(root);
            same(sorted(exp), sorted(Layer6Problems.lc863AllNodesDistanceKInBinaryTree(root, target, k)), lv, target.val, k);
        }
    }

    // 886 Possible Bipartition: try every two-colouring of the people
    static void p886() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            List<int[]> d = new ArrayList<>(); Set<Integer> seen = new HashSet<>();
            int m = n < 2 ? 0 : ri(0, Math.min(14, n * (n - 1) / 2));
            while (d.size() < m) { int a = ri(1, n), b = ri(1, n); if (a == b) continue; int x = Math.min(a, b), y = Math.max(a, b); if (seen.add(x * 100 + y)) d.add(new int[]{x, y}); }
            int[][] dis = d.toArray(new int[0][]);
            boolean exp = false;
            for (int mask = 0; mask < (1 << n) && !exp; mask++) { boolean ok = true; for (int[] e : dis) if ((mask >> (e[0] - 1) & 1) == (mask >> (e[1] - 1) & 1)) { ok = false; break; } exp = ok; }
            same(exp, Layer6Problems.lc886PossibleBipartition(n, copy(dis)), n, dis);
        }
    }

    // 894 All Possible Full Binary Trees: every tree is full with n zero nodes, no shape twice, and the count is the Catalan number
    static String shape894(Layer2.TreeNode t) { return t == null ? "." : "(" + shape894(t.left) + shape894(t.right) + ")"; }
    static boolean full894(Layer2.TreeNode t) { if (t == null) return true; if ((t.left == null) != (t.right == null)) return false; return t.val == 0 && full894(t.left) && full894(t.right); }
    static int size894(Layer2.TreeNode t) { return t == null ? 0 : 1 + size894(t.left) + size894(t.right); }
    static void p894() {
        for (int n = 1; n <= 20; n++) {
            List<Layer2.TreeNode> got = Layer6Problems.lc894AllPossibleFullBinaryTrees(n);
            long cat = 0;
            if (n % 2 == 1) { int h = n / 2; java.math.BigInteger c = java.math.BigInteger.ONE; for (int i = 0; i < h; i++) c = c.multiply(java.math.BigInteger.valueOf(2L * (2 * i + 1))).divide(java.math.BigInteger.valueOf(i + 2)); cat = c.longValue(); }
            same(cat, got == null ? -1 : got.size(), "count for n", n);
            if (got == null) continue;
            Set<String> shapes = new HashSet<>();
            boolean ok = true;
            for (Layer2.TreeNode x : got) { if (x == null || !full894(x) || size894(x) != n || !shapes.add(shape894(x))) { ok = false; break; } }
            check(ok, "n", n, "a tree is not full, has the wrong size or repeats a shape");
        }
    }

    // 909 Snakes and Ladders: relax every roll from every square until nothing improves
    static int ref909(int[][] b) {
        int n = b.length, last = n * n, inf = Integer.MAX_VALUE / 2;
        int[] at = new int[last + 1];
        for (int s = 1; s <= last; s++) { int r = (s - 1) / n, c = (s - 1) % n; if (r % 2 == 1) c = n - 1 - c; at[s] = b[n - 1 - r][c]; }
        int[] d = new int[last + 1]; Arrays.fill(d, inf); d[1] = 0;
        boolean ch = true;
        while (ch) { ch = false;
            for (int s = 1; s < last; s++) if (d[s] < inf) for (int r = 1; r <= 6 && s + r <= last; r++) { int to = at[s + r] == -1 ? s + r : at[s + r]; if (d[s] + 1 < d[to]) { d[to] = d[s] + 1; ch = true; } } }
        return d[last] >= inf ? -1 : d[last];
    }
    static void p909() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, t % 10 == 0 ? 20 : 6);
            int[][] b = new int[n][n];
            double p = rd(0, 0.6);
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) b[i][j] = rnd.nextDouble() < p ? ri(1, n * n) : -1;
            b[n - 1][0] = -1;                                   // square 1
            int lr = (n - 1) % 2 == 1 ? 0 : n - 1;              // square n*n sits in the top row
            b[0][lr] = -1;
            same(ref909(b), Layer6Problems.lc909SnakesAndLadders(copy(b)), b);
        }
    }

    // 943 Find the Shortest Superstring: every order of the words merged with the most overlap; the answer must contain every word and be that short
    static int best943;
    static void perm943(String[] w, int[] ord, boolean[] used, int i) {
        if (i == w.length) {
            String s = w[ord[0]];
            for (int k = 1; k < ord.length; k++) { String x = w[ord[k]]; int o = 0; for (int L = Math.min(s.length(), x.length()); L > 0; L--) if (s.endsWith(x.substring(0, L))) { o = L; break; } s = s + x.substring(o); }
            best943 = Math.min(best943, s.length()); return;
        }
        for (int v = 0; v < w.length; v++) if (!used[v]) { used[v] = true; ord[i] = v; perm943(w, ord, used, i + 1); used[v] = false; }
    }
    static void p943() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); String al = t % 2 == 0 ? "ab" : "abc";
            List<String> ws = new ArrayList<>();
            int tries = 0;
            while (ws.size() < n && tries++ < 200) {
                String w = rs(ri(1, 5), al); boolean ok = true;
                for (String x : ws) if (x.contains(w) || w.contains(x)) { ok = false; break; }
                if (ok) ws.add(w);
            }
            String[] w = ws.toArray(new String[0]);
            best943 = Integer.MAX_VALUE; perm943(w, new int[w.length], new boolean[w.length], 0);
            String got = Layer6Problems.lc943FindTheShortestSuperstring(copy(w));
            boolean ok = got != null && got.length() == best943;
            if (ok) for (String x : w) if (!got.contains(x)) ok = false;
            check(ok, "input", w, "shortest length", best943, "got", got);
        }
    }

    // 1020 Number of Enclaves: mark land joined to the edge by repeating until nothing changes, then count the rest
    static void p1020() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 10), c = ri(1, 10);
            int[][] g = grid(r, c, 0, 0); double pl = rd(0.3, 0.9);
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = rnd.nextDouble() < pl ? 1 : 0;
            boolean[][] out = new boolean[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1 && (i == 0 || j == 0 || i == r - 1 || j == c - 1)) out[i][j] = true;
            boolean ch = true;
            while (ch) { ch = false; for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1 && !out[i][j]) {
                if ((i > 0 && out[i - 1][j]) || (j > 0 && out[i][j - 1]) || (i + 1 < r && out[i + 1][j]) || (j + 1 < c && out[i][j + 1])) { out[i][j] = true; ch = true; } } }
            int exp = 0; for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1 && !out[i][j]) exp++;
            same(exp, Layer6Problems.lc1020NumberOfEnclaves(copy(g)), g);
        }
    }

    // 1219 Path with Maximum Gold: try every simple path from every gold cell
    static int dfs1219(int[][] g, boolean[][] on, int i, int j) {
        on[i][j] = true; int best = 0;
        int[][] dd = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        for (int[] d : dd) { int a = i + d[0], b = j + d[1]; if (a >= 0 && b >= 0 && a < g.length && b < g[0].length && g[a][b] > 0 && !on[a][b]) best = Math.max(best, dfs1219(g, on, a, b)); }
        on[i][j] = false; return best + g[i][j];
    }
    static void p1219() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 5), c = ri(1, 5);
            double p = rd(0.2, 1.0);
            int[][] g = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = rnd.nextDouble() < p ? ri(1, 100) : 0;
            int exp = 0;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] > 0) exp = Math.max(exp, dfs1219(g, new boolean[r][c], i, j));
            int[][] in = copy(g);
            same(exp, Layer6Problems.lc1219PathWithMaximumGold(in), g);
        }
    }

    // 1248 Count Number of Nice Subarrays: count odd numbers in every stretch
    static void p1248() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 40, 1, t % 4 == 0 ? 100000 : 10);
            int odds = 0; for (int v : a) if (v % 2 == 1) odds++;
            int k = t % 5 == 0 || odds == 0 ? ri(1, a.length) : ri(1, odds);
            int exp = 0;
            for (int i = 0; i < a.length; i++) { int odd = 0; for (int j = i; j < a.length; j++) { if (a[j] % 2 == 1) odd++; if (odd == k) exp++; } }
            same(exp, Layer6Problems.lc1248CountNumberOfNiceSubarrays(copy(a), k), a, k);
        }
    }

    // 1671 Minimum Number of Removals to Make Mountain Array: every kept subset (small), or a quadratic rise/fall table (larger)
    static boolean mountain1671(List<Integer> x) {
        int n = x.size(), i = 0;
        if (n < 3) return false;
        while (i + 1 < n && x.get(i) < x.get(i + 1)) i++;
        if (i == 0 || i == n - 1) return false;
        while (i + 1 < n && x.get(i) > x.get(i + 1)) i++;
        return i == n - 1;
    }
    static int brute1671(int[] a) {
        int n = a.length, best = -1;
        for (int m = 0; m < (1 << n); m++) { if (Integer.bitCount(m) <= best) continue; List<Integer> x = new ArrayList<>(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) x.add(a[i]); if (mountain1671(x)) best = x.size(); }
        return best < 0 ? -1 : n - best;
    }
    static int quad1671(int[] a) {
        int n = a.length; int[] up = new int[n], dn = new int[n];
        for (int i = 0; i < n; i++) { up[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i]) up[i] = Math.max(up[i], up[j] + 1); }
        for (int i = n - 1; i >= 0; i--) { dn[i] = 1; for (int j = i + 1; j < n; j++) if (a[j] < a[i]) dn[i] = Math.max(dn[i], dn[j] + 1); }
        int best = -1; for (int i = 0; i < n; i++) if (up[i] > 1 && dn[i] > 1) best = Math.max(best, up[i] + dn[i] - 1);
        return best < 0 ? -1 : n - best;
    }
    static void p1671() {
        int done = 0;
        while (done < 300) {
            int[] a = ia(3, 12, 1, ri(2, 8));
            int e = brute1671(a); if (e < 0) continue;
            done++;
            same(e, Layer6Problems.lc1671MinimumNumberOfRemovalsToMakeMountainArray(copy(a)), a);
        }
        done = 0;
        while (done < 100) {
            int[] a = ia(3, 200, 1, rb() ? 1_000_000_000 : 50);
            int e = quad1671(a); if (e < 0) continue;
            done++;
            same(e, Layer6Problems.lc1671MinimumNumberOfRemovalsToMakeMountainArray(copy(a)), a);
        }
    }

    // 1713 Minimum Operations to Make a Subsequence: target length minus the longest common subsequence by the quadratic table
    static void p1713() {
        for (int t = 0; t < 400; t++) {
            boolean big = t % 5 == 0;
            int[] target = big ? distinct(ri(1, 15), 1_000_000_000 - 30, 1_000_000_000) : distinct(ri(1, 12), 1, 20);
            int[] arr = big ? ia(ri(1, 20), 1_000_000_000 - 35, 1_000_000_000) : ia(ri(1, 20), 1, 20);
            int n = target.length, m = arr.length; int[][] L = new int[n + 1][m + 1];
            for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) L[i][j] = target[i - 1] == arr[j - 1] ? L[i - 1][j - 1] + 1 : Math.max(L[i - 1][j], L[i][j - 1]);
            same(n - L[n][m], Layer6Problems.lc1713MinimumOperationsToMakeASubsequence(copy(target), copy(arr)), target, arr);
        }
    }

    // 1981 Minimize the Difference Between Target and Chosen Elements: every choice (small), or a boolean table of reachable totals (large)
    static int brute1981(int[][] m, int row, int sum, int target) {
        if (row == m.length) return Math.abs(sum - target);
        int best = Integer.MAX_VALUE; for (int v : m[row]) best = Math.min(best, brute1981(m, row + 1, sum + v, target)); return best;
    }
    static void p1981() {
        for (int t = 0; t < 350; t++) {
            int[][] m = grid(ri(1, 4), ri(1, 4), 1, 70); int target = ri(1, 800);
            same(brute1981(m, 0, 0, target), Layer6Problems.lc1981MinimizeTheDifferenceBetweenTargetAndChosenElements(copy(m), target), m, target);
        }
        for (int t = 0; t < 4; t++) {
            int[][] m = grid(70, 70, t < 2 ? 1 : 60, 70); int target = t % 2 == 0 ? 800 : 1;
            boolean[] r = new boolean[1]; r[0] = true;
            for (int[] row : m) { boolean[] nx = new boolean[r.length + 70]; for (int s = 0; s < r.length; s++) if (r[s]) for (int v : row) nx[s + v] = true; r = nx; }
            int best = Integer.MAX_VALUE; for (int s = 0; s < r.length; s++) if (r[s]) best = Math.min(best, Math.abs(s - target));
            same(best, Layer6Problems.lc1981MinimizeTheDifferenceBetweenTargetAndChosenElements(copy(m), target), "70 by 70 case", t, target);
        }
    }

    // 1992 Find All Groups of Farmland: rectangles are placed by the test, so the answer is known; compare as a set
    static void p1992() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 9), c = ri(1, 9);
            int[][] g = new int[r][c]; List<int[]> rects = new ArrayList<>();
            int want = ri(0, 7);
            for (int a = 0; a < 40 && rects.size() < want; a++) {
                int i1 = ri(0, r - 1), j1 = ri(0, c - 1), i2 = ri(i1, Math.min(r - 1, i1 + 3)), j2 = ri(j1, Math.min(c - 1, j1 + 3));
                boolean ok = true;
                for (int i = i1; i <= i2 && ok; i++) for (int j = j1; j <= j2 && ok; j++) {
                    if (g[i][j] == 1) ok = false;
                    if (i == i1 && i > 0 && g[i - 1][j] == 1) ok = false;
                    if (i == i2 && i + 1 < r && g[i + 1][j] == 1) ok = false;
                    if (j == j1 && j > 0 && g[i][j - 1] == 1) ok = false;
                    if (j == j2 && j + 1 < c && g[i][j + 1] == 1) ok = false;
                }
                if (!ok) continue;
                for (int i = i1; i <= i2; i++) for (int j = j1; j <= j2; j++) g[i][j] = 1;
                rects.add(new int[]{i1, j1, i2, j2});
            }
            int[][] got = Layer6Problems.lc1992FindAllGroupsOfFarmland(copy(g));
            same(rowsSorted(rects.toArray(new int[0][])), got == null ? null : rowsSorted(got), g);
        }
    }

    // 2312 Selling Pieces of Wood: memoised try of every full cut, both directions, at every place
    static long ref2312(int h, int w, long[][] price, long[][] memo) {
        if (memo[h][w] >= 0) return memo[h][w];
        long b = price[h][w];
        for (int k = 1; k < h; k++) b = Math.max(b, ref2312(k, w, price, memo) + ref2312(h - k, w, price, memo));
        for (int k = 1; k < w; k++) b = Math.max(b, ref2312(h, k, price, memo) + ref2312(h, w - k, price, memo));
        return memo[h][w] = b;
    }
    static void p2312() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 9), n = ri(1, 9);
            int cnt = ri(1, Math.min(12, m * n));
            Set<Integer> used = new HashSet<>(); List<int[]> ps = new ArrayList<>();
            while (ps.size() < cnt) { int h = ri(1, m), w = ri(1, n); if (used.add(h * 100 + w)) ps.add(new int[]{h, w, t % 3 == 0 ? ri(999_000, 1_000_000) : ri(1, 20)}); }
            int[][] prices = ps.toArray(new int[0][]);
            long[][] price = new long[m + 1][n + 1]; for (int[] p : prices) price[p[0]][p[1]] = p[2];
            long[][] memo = new long[m + 1][n + 1]; for (long[] row : memo) Arrays.fill(row, -1);
            same(ref2312(m, n, price, memo), Layer6Problems.lc2312SellingPiecesOfWood(m, n, copy(prices)), m, n, prices);
        }
        int[][] one = {{1, 1, 1_000_000}};
        same(200L * 200 * 1_000_000, Layer6Problems.lc2312SellingPiecesOfWood(200, 200, one), "200 by 200, unit piece worth 1e6");
    }

    // 2603 Collect Coins in a Tree: every set of stops that sees every coin within two edges; cost is twice the edges of the smallest subtree joining them
    static int ref2603(int[] coins, int[][] e) {
        int n = coins.length, inf = 1000;
        int[][] d = new int[n][n];
        for (int[] row : d) Arrays.fill(row, inf);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] x : e) { d[x[0]][x[1]] = 1; d[x[1]][x[0]] = 1; }
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
        int coinMask = 0; for (int i = 0; i < n; i++) if (coins[i] == 1) coinMask |= 1 << i;
        int[] cover = new int[n];
        for (int v = 0; v < n; v++) for (int u = 0; u < n; u++) if (coins[u] == 1 && d[v][u] <= 2) cover[v] |= 1 << u;
        int[] side = new int[e.length];                         // nodes nearer to e[0] than to e[1]
        for (int k = 0; k < e.length; k++) for (int v = 0; v < n; v++) if (d[v][e[k][0]] < d[v][e[k][1]]) side[k] |= 1 << v;
        int all = (1 << n) - 1, best = Integer.MAX_VALUE;
        for (int s = 1; s <= all; s++) {
            int cv = 0; for (int v = 0; v < n; v++) if ((s >> v & 1) == 1) cv |= cover[v];
            if ((cv & coinMask) != coinMask) continue;
            int cnt = 0; for (int k = 0; k < e.length; k++) if ((s & side[k]) != 0 && (s & ~side[k] & all) != 0) cnt++;
            best = Math.min(best, 2 * cnt);
        }
        return best;
    }
    static void p2603() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t % 2 == 0 ? 14 : 10);
            int[][] e = treeEdges(n);
            if (t % 3 != 0) for (int i = 1; i < n; i++) e[i - 1][0] = ri(Math.max(0, i - 2), i - 1);   // long thin trees
            int[] lab = perm(n);
            for (int[] x : e) { x[0] = lab[x[0]]; x[1] = lab[x[1]]; if (rb()) { int z = x[0]; x[0] = x[1]; x[1] = z; } }
            int[] coins = new int[n]; double p = rd(0, 0.6); for (int i = 0; i < n; i++) coins[i] = rnd.nextDouble() < p ? 1 : 0;
            same(ref2603(coins, e), Layer6Problems.lc2603CollectCoinsInATree(copy(coins), copy(e)), coins, e);
        }
    }

    // 2617 Minimum Number of Visited Cells in a Grid: plain breadth-first search trying every jump
    static void p2617() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 6), c = ri(1, 6);
            int[][] g = grid(r, c, 0, t % 3 == 0 ? r * c : 2);
            int[][] d = new int[r][c]; for (int[] row : d) Arrays.fill(row, -1);
            d[0][0] = 1; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0});
            while (!q.isEmpty()) { int[] p = q.poll(); int i = p[0], j = p[1];
                for (int s = 1; s <= g[i][j]; s++) { if (j + s < c && d[i][j + s] < 0) { d[i][j + s] = d[i][j] + 1; q.add(new int[]{i, j + s}); } if (i + s < r && d[i + s][j] < 0) { d[i + s][j] = d[i][j] + 1; q.add(new int[]{i + s, j}); } } }
            same(d[r - 1][c - 1], Layer6Problems.lc2617MinimumNumberOfVisitedCellsInAGrid(copy(g)), g);
        }
    }

    // 2658 Maximum Number of Fish in a Grid: union-find over water cells, then the largest group total
    static int find2658(int[] p, int x) { while (p[x] != x) x = p[x] = p[p[x]]; return x; }
    static void p2658() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 10), c = ri(1, 10);
            int[][] g = grid(r, c, 0, 10);
            if (rb()) for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (rb()) g[i][j] = 0;
            int[] par = new int[r * c]; for (int i = 0; i < r * c; i++) par[i] = i;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] > 0) {
                if (i + 1 < r && g[i + 1][j] > 0) par[find2658(par, i * c + j)] = find2658(par, (i + 1) * c + j);
                if (j + 1 < c && g[i][j + 1] > 0) par[find2658(par, i * c + j)] = find2658(par, i * c + j + 1);
            }
            Map<Integer, Integer> tot = new HashMap<>();
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] > 0) tot.merge(find2658(par, i * c + j), g[i][j], Integer::sum);
            int exp = 0; for (int v : tot.values()) exp = Math.max(exp, v);
            same(exp, Layer6Problems.lc2658MaximumNumberOfFishInAGrid(copy(g)), g);
        }
    }

    // 2741 Special Permutations: count every order by backtracking (small), and 14 powers of two give 14! mod 1e9+7
    static long count2741(int[] a, boolean[] used, int last, int left) {
        if (left == 0) return 1;
        long w = 0;
        for (int i = 0; i < a.length; i++) if (!used[i] && (last < 0 || a[i] % a[last] == 0 || a[last] % a[i] == 0)) { used[i] = true; w += count2741(a, used, i, left - 1); used[i] = false; }
        return w;
    }
    static void p2741() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8);
            int[] a;
            if (t % 3 == 0) { a = distinct(n, 1, 24); }
            else if (t % 3 == 1) { Set<Integer> s = new LinkedHashSet<>(); while (s.size() < n) s.add((1 << ri(0, 6)) * (rb() ? 1 : 3)); a = arr(s); }
            else { Set<Integer> s = new LinkedHashSet<>(); while (s.size() < n) s.add(ri(1, 4) * (int) Math.pow(10, ri(0, 8))); a = arr(s); }
            same(count2741(a, new boolean[n], -1, n) % 1_000_000_007L, Layer6Problems.lc2741SpecialPermutations(copy(a)), a);
        }
        int[] pw = new int[14]; for (int i = 0; i < 14; i++) pw[i] = 1 << i;
        long f = 1; for (int i = 2; i <= 14; i++) f = f * i % 1_000_000_007L;
        same(f, Layer6Problems.lc2741SpecialPermutations(copy(pw)), pw);
        int[] big = {1_000_000_000, 500_000_000, 1, 999_999_937};
        same(count2741(big, new boolean[4], -1, 4), Layer6Problems.lc2741SpecialPermutations(copy(big)), big);
    }

    // 3149 Find the Minimum Cost Array Permutation: every order in alphabetical order, keep the first with the least cyclic cost
    static void p3149() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 7);
            int[] nums = perm(n);
            int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i;
            int best = Integer.MAX_VALUE; int[] bestP = null;
            while (true) {
                int s = 0; for (int i = 0; i < n; i++) s += Math.abs(p[i] - nums[p[(i + 1) % n]]);
                if (s < best) { best = s; bestP = p.clone(); }
                int i = n - 2; while (i >= 0 && p[i] > p[i + 1]) i--;
                if (i < 0) break;
                int j = n - 1; while (p[j] < p[i]) j--;
                int z = p[i]; p[i] = p[j]; p[j] = z;
                for (int a = i + 1, b = n - 1; a < b; a++, b--) { z = p[a]; p[a] = p[b]; p[b] = z; }
            }
            same(bestP, Layer6Problems.lc3149FindTheMinimumCostArrayPermutation(copy(nums)), nums);
        }
    }

    // 354 Russian Doll Envelopes: sort by width, then the quadratic chain table with both sides strictly larger
    static void p354() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 40); int hi = t % 5 == 0 ? 100000 : ri(1, 8);
            int[][] env = new int[n][]; for (int i = 0; i < n; i++) env[i] = new int[]{ri(1, hi), ri(1, hi)};
            int[][] s = copy(env); Arrays.sort(s, (x, y) -> Integer.compare(x[0], y[0]));
            int[] dp = new int[n]; int exp = 0;
            for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (s[j][0] < s[i][0] && s[j][1] < s[i][1]) dp[i] = Math.max(dp[i], dp[j] + 1); exp = Math.max(exp, dp[i]); }
            same(exp, Layer6Problems.lc354RussianDollEnvelopes(copy(env)), env);
        }
    }

    // 675 Cut Off Trees for Golf Event: breadth-first search between each tree and the next taller one
    static int bfs675(int[][] g, int si, int sj, int ti, int tj) {
        int r = g.length, c = g[0].length; int[][] d = new int[r][c]; for (int[] row : d) Arrays.fill(row, -1);
        d[si][sj] = 0; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{si, sj});
        int[][] dd = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        while (!q.isEmpty()) { int[] p = q.poll(); if (p[0] == ti && p[1] == tj) return d[ti][tj];
            for (int[] x : dd) { int a = p[0] + x[0], b = p[1] + x[1]; if (a >= 0 && b >= 0 && a < r && b < c && g[a][b] != 0 && d[a][b] < 0) { d[a][b] = d[p[0]][p[1]] + 1; q.add(new int[]{a, b}); } } }
        return -1;
    }
    static void p675() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 6), c = ri(1, 6);
            int[] hs = distinct(r * c, 2, t % 4 == 0 ? 1_000_000_000 : 60);
            int[][] g = new int[r][c]; double p0 = rd(0, 0.35);
            int trees = 0;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) { double x = rnd.nextDouble(); g[i][j] = x < p0 ? 0 : x < 0.6 ? 1 : hs[i * c + j]; if (g[i][j] > 1) trees++; }
            if (g[0][0] == 0) g[0][0] = 1;
            if (trees == 0) { int i = ri(0, r - 1), j = ri(0, c - 1); g[i][j] = hs[i * c + j]; }
            List<int[]> ts = new ArrayList<>();
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] > 1) ts.add(new int[]{g[i][j], i, j});
            ts.sort((x, y) -> Integer.compare(x[0], y[0]));
            int exp = 0, ci = 0, cj = 0;
            for (int[] x : ts) { int d = bfs675(g, ci, cj, x[1], x[2]); if (d < 0) { exp = -1; break; } exp += d; ci = x[1]; cj = x[2]; }
            same(exp, Layer6Problems.lc675CutOffTreesForGolfEvent(lists(copy(g))), g);
        }
    }

    // 827 Making A Large Island: flip each water cell in turn and measure the largest island by flood fill
    static int largest827(int[][] g) {
        int n = g.length, best = 0; boolean[][] seen = new boolean[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (g[i][j] == 1 && !seen[i][j]) {
            int cnt = 0; ArrayDeque<int[]> st = new ArrayDeque<>(); st.push(new int[]{i, j}); seen[i][j] = true;
            while (!st.isEmpty()) { int[] p = st.pop(); cnt++; int[][] dd = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
                for (int[] d : dd) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && b >= 0 && a < n && b < n && g[a][b] == 1 && !seen[a][b]) { seen[a][b] = true; st.push(new int[]{a, b}); } } }
            best = Math.max(best, cnt);
        }
        return best;
    }
    static void p827() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7); int[][] g = grid(n, n, 0, 1);
            if (t % 10 == 0) for (int[] row : g) Arrays.fill(row, t % 20 == 0 ? 1 : 0);
            int exp = largest827(g);
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (g[i][j] == 0) { g[i][j] = 1; exp = Math.max(exp, largest827(g)); g[i][j] = 0; }
            same(exp, Layer6Problems.lc827MakingALargeIsland(copy(g)), g);
        }
    }

    // 847 Shortest Path Visiting All Nodes: all-pairs distances, then the best open order of all nodes by a subset table
    static void p847() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            boolean[][] a = new boolean[n][n];
            for (int[] e : treeEdges(n)) { a[e[0]][e[1]] = a[e[1]][e[0]] = true; }
            int extra = ri(0, n * 2); for (int k = 0; k < extra; k++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u != v) a[u][v] = a[v][u] = true; }
            int[] lab = perm(n);
            int[][] graph = new int[n][];
            for (int i = 0; i < n; i++) { List<Integer> l = new ArrayList<>(); for (int j = 0; j < n; j++) if (a[i][j]) l.add(lab[j]); graph[lab[i]] = arr(l); }
            int inf = 1 << 20; int[][] d = new int[n][n];
            for (int i = 0; i < n; i++) { Arrays.fill(d[i], inf); d[i][i] = 0; for (int j : graph[i]) d[i][j] = 1; }
            for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
            int[][] dp = new int[1 << n][n]; for (int[] row : dp) Arrays.fill(row, inf);
            for (int i = 0; i < n; i++) dp[1 << i][i] = 0;
            for (int m = 1; m < (1 << n); m++) for (int v = 0; v < n; v++) if (dp[m][v] < inf) for (int w = 0; w < n; w++) if ((m >> w & 1) == 0) dp[m | 1 << w][w] = Math.min(dp[m | 1 << w][w], dp[m][v] + d[v][w]);
            int exp = inf; for (int v = 0; v < n; v++) exp = Math.min(exp, dp[(1 << n) - 1][v]);
            same(exp, Layer6Problems.lc847ShortestPathVisitingAllNodes(copy(graph)), graph);
        }
    }

    // 854 K-Similar Strings: breadth-first search over every swap of two places
    static void p854() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, t % 4 == 0 ? 7 : 6);
            String s1 = rs(n, t % 2 == 0 ? "abc" : "abcdef");
            int[] p = perm(n); char[] c = new char[n]; for (int i = 0; i < n; i++) c[i] = s1.charAt(p[i]);
            String s2 = new String(c);
            Map<String, Integer> d = new HashMap<>(); ArrayDeque<String> q = new ArrayDeque<>(); d.put(s1, 0); q.add(s1);
            while (!q.isEmpty() && !d.containsKey(s2)) { String s = q.poll();
                for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { char[] x = s.toCharArray(); char z = x[i]; x[i] = x[j]; x[j] = z; String u = new String(x); if (!d.containsKey(u)) { d.put(u, d.get(s) + 1); q.add(u); } } }
            same(d.get(s2), Layer6Problems.lc854KSimilarStrings(s1, s2), s1, s2);
        }
    }

    // 934 Shortest Bridge: the least city-block distance between a cell of one island and a cell of the other, minus one
    static int[][] lab934(int[][] g) {
        int n = g.length; int[][] lab = new int[n][n]; for (int[] row : lab) Arrays.fill(row, -1); int k = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (g[i][j] == 1 && lab[i][j] < 0) {
            ArrayDeque<int[]> st = new ArrayDeque<>(); st.push(new int[]{i, j}); lab[i][j] = k;
            while (!st.isEmpty()) { int[] p = st.pop(); int[][] dd = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
                for (int[] d : dd) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && b >= 0 && a < n && b < n && g[a][b] == 1 && lab[a][b] < 0) { lab[a][b] = k; st.push(new int[]{a, b}); } } }
            k++;
        }
        return k == 2 ? lab : null;
    }
    static void p934() {
        int done = 0;
        while (done < 400) {
            int n = ri(2, 8); int[][] g = grid(n, n, 0, 0); double p = rd(0.1, 0.5);
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) g[i][j] = rnd.nextDouble() < p ? 1 : 0;
            int[][] lab = lab934(g); if (lab == null) continue;
            done++;
            int exp = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (lab[i][j] == 0) for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) if (lab[a][b] == 1) exp = Math.min(exp, Math.abs(i - a) + Math.abs(j - b) - 1);
            same(exp, Layer6Problems.lc934ShortestBridge(copy(g)), g);
        }
    }

    // 1284 Minimum Number of Flips to Convert Binary Matrix to Zero Matrix: every set of cells to press once
    static void p1284() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 3), c = ri(1, 3); int[][] g = grid(r, c, 0, 1);
            int cells = r * c, exp = -1;
            for (int m = 0; m < (1 << cells); m++) {
                int[][] x = copy(g);
                for (int k = 0; k < cells; k++) if ((m >> k & 1) == 1) { int i = k / c, j = k % c; x[i][j] ^= 1; if (i > 0) x[i - 1][j] ^= 1; if (i + 1 < r) x[i + 1][j] ^= 1; if (j > 0) x[i][j - 1] ^= 1; if (j + 1 < c) x[i][j + 1] ^= 1; }
                boolean zero = true; for (int[] row : x) for (int v : row) if (v != 0) zero = false;
                if (zero && (exp < 0 || Integer.bitCount(m) < exp)) exp = Integer.bitCount(m);
            }
            same(exp, Layer6Problems.lc1284MinimumNumberOfFlipsToConvertBinaryMatrixToZeroMatrix(copy(g)), g);
        }
    }

    // 1345 Jump Game IV: breadth-first search that scans the whole array for equal values at every step
    static void p1345() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 40);
            int[] a = t % 4 == 0 ? ia(n, -100_000_000, -99_999_996) : ia(n, -3, 3);
            if (t % 8 == 1) a = ia(n, -100_000_000, 100_000_000);
            int[] d = new int[n]; Arrays.fill(d, -1); d[0] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
            while (!q.isEmpty()) { int i = q.poll();
                for (int j = 0; j < n; j++) if (d[j] < 0 && (j == i - 1 || j == i + 1 || a[j] == a[i])) { d[j] = d[i] + 1; q.add(j); } }
            same(d[n - 1], Layer6Problems.lc1345JumpGameIV(copy(a)), a);
        }
    }

    // 1494 Parallel Courses II: breadth-first search over taken sets, each term taking any allowed group of at most k ready courses
    static void p1494() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8), k = ri(1, n);
            int[] ord = perm(n);
            Set<Integer> seen = new HashSet<>(); List<int[]> rel = new ArrayList<>();
            int m = n < 2 ? 0 : ri(0, Math.min(12, n * (n - 1) / 2));
            for (int a = 0; a < 60 && rel.size() < m; a++) { int x = ri(0, n - 1), y = ri(0, n - 1); if (x >= y) continue; if (seen.add(x * 16 + y)) rel.add(new int[]{ord[x] + 1, ord[y] + 1}); }
            int[][] rels = rel.toArray(new int[0][]);
            int[] pre = new int[n]; for (int[] e : rels) pre[e[1] - 1] |= 1 << (e[0] - 1);
            int full = (1 << n) - 1; int[] d = new int[1 << n]; Arrays.fill(d, -1); d[0] = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
            while (!q.isEmpty() && d[full] < 0) { int mask = q.poll(); int avail = 0;
                for (int v = 0; v < n; v++) if ((mask >> v & 1) == 0 && (pre[v] & mask) == pre[v]) avail |= 1 << v;
                for (int s = avail; s > 0; s = (s - 1) & avail) if (Integer.bitCount(s) <= k && d[mask | s] < 0) { d[mask | s] = d[mask] + 1; q.add(mask | s); } }
            same(d[full], Layer6Problems.lc1494ParallelCoursesII(n, copy(rels), k), n, rels, k);
        }
    }

    // 1568 Minimum Number of Days to Disconnect Island: 0 if not one island, 1 if removing some single cell breaks it, else 2
    static int islands1568(int[][] g) {
        int r = g.length, c = g[0].length, k = 0; boolean[][] s = new boolean[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1 && !s[i][j]) { k++;
            ArrayDeque<int[]> st = new ArrayDeque<>(); st.push(new int[]{i, j}); s[i][j] = true;
            while (!st.isEmpty()) { int[] p = st.pop(); int[][] dd = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
                for (int[] d : dd) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && b >= 0 && a < r && b < c && g[a][b] == 1 && !s[a][b]) { s[a][b] = true; st.push(new int[]{a, b}); } } } }
        return k;
    }
    static void p1568() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 5), c = ri(1, 5); int[][] g = grid(r, c, 0, 0); double p = rd(0.3, 1.0);
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = rnd.nextDouble() < p ? 1 : 0;
            int exp;
            if (islands1568(g) != 1) exp = 0;
            else { exp = 2; for (int i = 0; i < r && exp == 2; i++) for (int j = 0; j < c && exp == 2; j++) if (g[i][j] == 1) { g[i][j] = 0; if (islands1568(g) != 1) exp = 1; g[i][j] = 1; } }
            same(exp, Layer6Problems.lc1568MinimumNumberOfDaysToDisconnectIsland(copy(g)), g);
        }
    }

    // 2039 The Time When the Network Becomes Idle: breadth-first distances, then each server's resends simulated second by patience step
    static int ref2039(int[][] e, int[] pat) {
        int n = pat.length; List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
        int[] d = new int[n]; Arrays.fill(d, -1); d[0] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
        while (!q.isEmpty()) { int v = q.poll(); for (int w : adj.get(v)) if (d[w] < 0) { d[w] = d[v] + 1; q.add(w); } }
        long latest = 0;
        for (int v = 1; v < n; v++) { long trip = 2L * d[v], last = 0; for (long s = pat[v]; s < trip; s += pat[v]) last = s; latest = Math.max(latest, last + trip); }
        return (int) (latest + 1);
    }
    static void p2039() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 10);
            List<int[]> es = new ArrayList<>(); Set<Integer> seen = new HashSet<>();
            for (int[] x : treeEdges(n)) { es.add(x); seen.add(Math.min(x[0], x[1]) * 100 + Math.max(x[0], x[1])); }
            int extra = ri(0, n); for (int k = 0; k < extra; k++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u != v && seen.add(Math.min(u, v) * 100 + Math.max(u, v))) es.add(new int[]{u, v}); }
            int[] lab = perm(n); lab[0] = 0; for (int i = 1; i < n; i++) lab[i] = i;   // keep master at 0, then shuffle the others' names
            int[] sh = perm(n - 1); for (int i = 1; i < n; i++) lab[i] = sh[i - 1] + 1;
            int[][] e = new int[es.size()][]; for (int i = 0; i < e.length; i++) e[i] = new int[]{lab[es.get(i)[0]], lab[es.get(i)[1]]};
            int[] pat = ia(n, 1, t % 4 == 0 ? 100000 : 6); pat[0] = 0;
            same(ref2039(e, pat), Layer6Problems.lc2039TheTimeWhenTheNetworkBecomesIdle(copy(e), copy(pat)), e, pat);
        }
        int n = 100000; int[][] path = new int[n - 1][]; for (int i = 0; i + 1 < n; i++) path[i] = new int[]{i, i + 1};
        int[] pat = new int[n]; Arrays.fill(pat, 1); pat[0] = 0;
        same(4 * (n - 1), Layer6Problems.lc2039TheTimeWhenTheNetworkBecomesIdle(copy(path), copy(pat)), "path of 100000, patience 1 (last resend at 2d-1, back at 4d-1)");
        Arrays.fill(pat, 100000); pat[0] = 0;
        same(ref2039(path, pat), Layer6Problems.lc2039TheTimeWhenTheNetworkBecomesIdle(copy(path), copy(pat)), "path of 100000, patience 100000");
    }

    // 2127 Maximum Employees to Be Invited to a Meeting: try every seating of every group round the table
    static int best2127;
    static void seat2127(int[] f, int[] seq, int len, boolean[] used) {
        int n = f.length;
        if (len >= 2) {                                         // close the circle here and test both ends
            int first = seq[0], last = seq[len - 1];
            boolean ok = (f[first] == seq[1] || f[first] == last) && (f[last] == seq[len - 2] || f[last] == first);
            if (ok && len > best2127) best2127 = len;
        }
        if (len == n) return;
        for (int v = seq[0] + 1; v < n; v++) if (!used[v]) {
            if (len >= 2) { int mid = seq[len - 1]; if (f[mid] != seq[len - 2] && f[mid] != v) continue; }
            used[v] = true; seq[len] = v; seat2127(f, seq, len + 1, used); used[v] = false;
        }
    }
    static void p2127() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8); int[] f = new int[n];
            for (int i = 0; i < n; i++) { int v = ri(0, n - 2); f[i] = v >= i ? v + 1 : v; }
            best2127 = 0;
            for (int s = 0; s < n; s++) { int[] seq = new int[n]; boolean[] used = new boolean[n]; seq[0] = s; used[s] = true; seat2127(f, seq, 1, used); }
            same(best2127, Layer6Problems.lc2127MaximumEmployeesToBeInvitedToAMeeting(copy(f)), f);
        }
    }

    // 2258 Escape the Spreading Fire: simulate each wait minute by minute (you move, then the fire spreads)
    static boolean escapes2258(int[][] g, int wait) {
        int r = g.length, c = g[0].length;
        boolean[][] fire = new boolean[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) fire[i][j] = g[i][j] == 1;
        for (int w = 0; w < wait; w++) { fire = spread2258(g, fire); if (fire[0][0]) return false; }
        if (fire[0][0]) return false;
        boolean[][] me = new boolean[r][c]; me[0][0] = true;
        int[][] dd = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        for (int step = 0; step < 2 * r * c + 5; step++) {
            boolean[][] nx = new boolean[r][c]; boolean any = false;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (me[i][j]) { nx[i][j] = true;
                for (int[] d : dd) { int a = i + d[0], b = j + d[1]; if (a >= 0 && b >= 0 && a < r && b < c && g[a][b] != 2 && !fire[a][b]) nx[a][b] = true; } }
            if (nx[r - 1][c - 1]) return true;
            fire = spread2258(g, fire);
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) { if (fire[i][j]) nx[i][j] = false; if (nx[i][j]) any = true; }
            if (!any) return false;
            me = nx;
        }
        return false;
    }
    static boolean[][] spread2258(int[][] g, boolean[][] f) {
        int r = g.length, c = g[0].length; boolean[][] nx = new boolean[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (f[i][j]) { nx[i][j] = true;
            if (i > 0 && g[i - 1][j] != 2) nx[i - 1][j] = true; if (i + 1 < r && g[i + 1][j] != 2) nx[i + 1][j] = true;
            if (j > 0 && g[i][j - 1] != 2) nx[i][j - 1] = true; if (j + 1 < c && g[i][j + 1] != 2) nx[i][j + 1] = true; }
        return nx;
    }
    static void p2258() {
        for (int t = 0; t < 400; t++) {
            int r = ri(2, t % 2 == 0 ? 5 : 7), c = ri(2, t % 2 == 0 ? 5 : 7); int[][] g = new int[r][c];
            double pf = t % 2 == 0 ? rd(0, 0.2) : 0, pw = t % 4 == 3 ? rd(0, 0.12) : rd(0, 0.35);
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) { double x = rnd.nextDouble(); g[i][j] = x < pf ? 1 : x < pf + pw ? 2 : 0; }
            if (t % 4 == 1) for (int f = ri(1, 2); f > 0; f--) g[ri(0, r - 1)][ri(0, c - 1)] = 1;
            if (t % 4 == 3) g[ri(0, r - 1)][ri(0, c - 1)] = 1;   // one fire in a mostly open field
            g[0][0] = 0; g[r - 1][c - 1] = 0;
            int lim = r * c + 2, exp;
            if (!escapes2258(g, 0)) exp = -1;
            else if (escapes2258(g, lim)) exp = 1_000_000_000;
            else { exp = 0; while (escapes2258(g, exp + 1)) exp++; }
            same(exp, Layer6Problems.lc2258EscapeTheSpreadingFire(copy(g)), g);
        }
        int found = 0;                                          // walls that slow the fire give answers between 1 and the limit; search for some
        for (int a = 0; a < 20000 && found < 80; a++) {
            int r = ri(3, 7), c = ri(3, 7); int[][] g = new int[r][c]; double pw = rd(0.2, 0.45);
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = rnd.nextDouble() < pw ? 2 : 0;
            g[ri(0, r - 1)][ri(0, c - 1)] = 1; g[0][0] = 0; g[r - 1][c - 1] = 0;
            if (!escapes2258(g, 1) || escapes2258(g, r * c + 2)) continue;
            int exp = 1; while (escapes2258(g, exp + 1)) exp++;
            found++;
            same(exp, Layer6Problems.lc2258EscapeTheSpreadingFire(copy(g)), g);
        }
        check(found >= 40, "only", found, "middle cases found");
        int[][][] fixed = {{{0, 0, 0}, {0, 2, 0}, {1, 2, 0}}, {{0, 0, 0, 0, 0, 0}, {2, 2, 2, 2, 2, 0}, {1, 0, 0, 0, 0, 0}}, {{0, 1}, {0, 0}}, {{0, 2}, {2, 0}}, {{0, 0}, {0, 0}}};
        for (int[][] g : fixed) {
            int r = g.length, c = g[0].length, lim = r * c + 2, exp;
            if (!escapes2258(g, 0)) exp = -1; else if (escapes2258(g, lim)) exp = 1_000_000_000; else { exp = 0; while (escapes2258(g, exp + 1)) exp++; }
            same(exp, Layer6Problems.lc2258EscapeTheSpreadingFire(copy(g)), g);
        }
    }

    // 2493 Divide Nodes Into the Maximum Number of Groups: per component, try every labelling and keep the widest valid spread
    static void p2493() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 6);
            Set<Integer> seen = new HashSet<>(); List<int[]> es = new ArrayList<>();
            int m = n < 2 ? 0 : ri(0, Math.min(9, n * (n - 1) / 2));
            while (es.size() < m) { int a = ri(1, n), b = ri(1, n); if (a == b) continue; if (seen.add(Math.min(a, b) * 10 + Math.max(a, b))) es.add(new int[]{a, b}); }
            int[][] e = es.toArray(new int[0][]);
            int[] comp = new int[n + 1]; for (int i = 1; i <= n; i++) comp[i] = i;
            boolean ch = true; while (ch) { ch = false; for (int[] x : e) { int lo = Math.min(comp[x[0]], comp[x[1]]); if (comp[x[0]] != lo || comp[x[1]] != lo) { comp[x[0]] = comp[x[1]] = lo; ch = true; } } }
            int exp = 0;
            for (int root = 1; root <= n && exp >= 0; root++) {
                if (comp[root] != root) continue;
                List<Integer> mem = new ArrayList<>(); for (int v = 1; v <= n; v++) if (comp[v] == root) mem.add(v);
                int s = mem.size(), total = 1; for (int i = 0; i < s; i++) total *= s;
                int best = -1; int[] lab = new int[n + 1];
                for (int code = 0; code < total; code++) {
                    int x = code; for (int v : mem) { lab[v] = x % s; x /= s; }
                    boolean ok = true; for (int[] ed : e) if (comp[ed[0]] == root && Math.abs(lab[ed[0]] - lab[ed[1]]) != 1) { ok = false; break; }
                    if (!ok) continue;
                    int lo = s, hi = -1; for (int v : mem) { lo = Math.min(lo, lab[v]); hi = Math.max(hi, lab[v]); }
                    best = Math.max(best, hi - lo + 1);
                }
                if (best < 0) exp = -1; else exp += best;
            }
            same(exp, Layer6Problems.lc2493DivideNodesIntoTheMaximumNumberOfGroups(n, copy(e)), n, e);
        }
    }

    // 3288 Length of the Longest Increasing Path: memoised longest chain ending at and starting from the given point
    static int chain3288(int[][] p, int i, int dir, int[] memo) {
        if (memo[i] > 0) return memo[i];
        int b = 1;
        for (int j = 0; j < p.length; j++) if (dir * (p[j][0] - p[i][0]) > 0 && dir * (p[j][1] - p[i][1]) > 0) b = Math.max(b, 1 + chain3288(p, j, dir, memo));
        return memo[i] = b;
    }
    static void p3288() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 40), hi = t % 5 == 0 ? 1_000_000_000 : 8;
            Set<Long> seen = new HashSet<>(); List<int[]> ps = new ArrayList<>();
            for (int a = 0; a < 200 && ps.size() < n; a++) { int x = ri(0, hi), y = ri(0, hi); if (seen.add((long) x * 2_000_000_007L + y)) ps.add(new int[]{x, y}); }
            int[][] p = ps.toArray(new int[0][]); int k = ri(0, p.length - 1);
            int exp = chain3288(p, k, -1, new int[p.length]) + chain3288(p, k, 1, new int[p.length]) - 1;
            same(exp, Layer6Problems.lc3288LengthOfTheLongestIncreasingPath(copy(p), k), p, k);
        }
    }

    // 3373 Maximize the Number of Target Nodes After Connecting Trees II: try joining each node to each node of tree two, counting even distances
    static int[][] dist3373(int[][] e) {
        int n = e.length + 1; int[][] d = new int[n][n];
        for (int[] row : d) Arrays.fill(row, 1000); for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] x : e) d[x[0]][x[1]] = d[x[1]][x[0]] = 1;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
        return d;
    }
    static void p3373() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 9), m = ri(2, 9);
            int[][] e1 = treeEdges(n), e2 = treeEdges(m);
            int[] l1 = perm(n), l2 = perm(m);
            for (int[] x : e1) { x[0] = l1[x[0]]; x[1] = l1[x[1]]; if (rb()) { int z = x[0]; x[0] = x[1]; x[1] = z; } }
            for (int[] x : e2) { x[0] = l2[x[0]]; x[1] = l2[x[1]]; if (rb()) { int z = x[0]; x[0] = x[1]; x[1] = z; } }
            int[][] d1 = dist3373(e1), d2 = dist3373(e2);
            int[] exp = new int[n];
            for (int i = 0; i < n; i++) {
                int own = 0; for (int x = 0; x < n; x++) if (d1[i][x] % 2 == 0) own++;
                int best = 0; for (int j = 0; j < m; j++) { int c = 0; for (int x = 0; x < m; x++) if (d2[j][x] % 2 == 1) c++; best = Math.max(best, c); }
                exp[i] = own + best;
            }
            same(exp, Layer6Problems.lc3373MaximizeTheNumberOfTargetNodesAfterConnectingTreesII(copy(e1), copy(e2)), e1, e2);
        }
    }

    // 3393 Count Paths With the Given XOR Value: walk every right-or-down path (small), and a plain per-xor table on two 300 by 300 grids
    static long paths3393(int[][] g, int i, int j, int x, int k) {
        x ^= g[i][j];
        if (i == g.length - 1 && j == g[0].length - 1) return x == k ? 1 : 0;
        long w = 0; if (i + 1 < g.length) w += paths3393(g, i + 1, j, x, k); if (j + 1 < g[0].length) w += paths3393(g, i, j + 1, x, k); return w;
    }
    static void p3393() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 6), c = ri(1, 6); int[][] g = grid(r, c, 0, t % 2 == 0 ? 15 : 3); int k = ri(0, 15);
            if (t % 3 != 0) { k = 0; int i = 0, j = 0; k ^= g[0][0]; while (i < r - 1 || j < c - 1) { if (i < r - 1 && (j == c - 1 || rb())) i++; else j++; k ^= g[i][j]; } }
            same(paths3393(g, 0, 0, 0, k), Layer6Problems.lc3393CountPathsWithTheGivenXORValue(copy(g), k), g, k);
        }
        for (int t = 0; t < 2; t++) {
            int[][] g = grid(300, 300, 0, 15); int k = ri(0, 15); long md = 1_000_000_007L;
            long[][] prev = new long[300][16];
            for (int i = 0; i < 300; i++) { long[][] cur = new long[300][16];
                for (int j = 0; j < 300; j++) { if (i == 0 && j == 0) { cur[0][g[0][0]] = 1; continue; }
                    for (int x = 0; x < 16; x++) { long w = 0; if (i > 0) w += prev[j][x]; if (j > 0) w += cur[j - 1][x]; cur[j][x ^ g[i][j]] = (cur[j][x ^ g[i][j]] + w) % md; } }
                prev = cur; }
            same(prev[299][k], Layer6Problems.lc3393CountPathsWithTheGivenXORValue(copy(g), k), "300 by 300 grid", t, k);
        }
    }

    // 3619 Count Islands With Total Value Divisible by K: union-find over positive cells, sums in 64 bits
    static int find3619(int[] p, int x) { while (p[x] != x) x = p[x] = p[p[x]]; return x; }
    static void p3619() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 8), c = ri(1, 8);
            boolean big = t % 3 == 0;
            int[][] g = grid(r, c, 0, big ? 1_000_000 : 6);
            double pz = rd(0, 0.6); for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (rnd.nextDouble() < pz) g[i][j] = 0;
            int k = big ? (rb() ? ri(1, 1_000_000) : ri(1, 7)) : ri(1, 7);
            int[] par = new int[r * c]; for (int i = 0; i < r * c; i++) par[i] = i;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] > 0) {
                if (i + 1 < r && g[i + 1][j] > 0) par[find3619(par, i * c + j)] = find3619(par, (i + 1) * c + j);
                if (j + 1 < c && g[i][j + 1] > 0) par[find3619(par, i * c + j)] = find3619(par, i * c + j + 1);
            }
            Map<Integer, Long> tot = new HashMap<>();
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] > 0) tot.merge(find3619(par, i * c + j), (long) g[i][j], Long::sum);
            int exp = 0; for (long v : tot.values()) if (v % k == 0) exp++;
            same(exp, Layer6Problems.lc3619CountIslandsWithTotalValueDivisibleByK(copy(g), k), g, k);
        }
        int[][] g = new int[40][40]; for (int[] row : g) Arrays.fill(row, 1_000_000);
        same(1, Layer6Problems.lc3619CountIslandsWithTotalValueDivisibleByK(copy(g), 1_000_000), "40 by 40 of 1e6, k 1e6");
        same(0, Layer6Problems.lc3619CountIslandsWithTotalValueDivisibleByK(copy(g), 999_999), "40 by 40 of 1e6, k 999999");
    }

    // ==== END PROBLEMS
}
