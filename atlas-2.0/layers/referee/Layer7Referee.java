// V1 · 2026-12-21 21:05 CST
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 7 (job 10): every coded problem of Layer7Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer7Referee.java && java -cp OUT Layer7Referee
public class Layer7Referee {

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
        Thread t = new Thread(null, Layer7Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer7Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 7: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS


    // ---- 19 problems, Layer7Problems.java lines 1 to 128
    // 63 Unique Paths II: counts every right-and-down path one step at a time
    static long paths63(int[][] g, int r, int c) {
        if (r >= g.length || c >= g[0].length || g[r][c] == 1) return 0;
        if (r == g.length - 1 && c == g[0].length - 1) return 1;
        return paths63(g, r + 1, c) + paths63(g, r, c + 1);
    }
    static void p63() {
        for (int t = 0; t < 400; t++) {
            int[][] g = grid(ri(1, 7), ri(1, 7), 0, 9); for (int[] row : g) for (int j = 0; j < row.length; j++) row[j] = row[j] < (t % 2 == 0 ? 1 : 3) ? 1 : 0;
            same(paths63(g, 0, 0), Layer7Problems.lc63UniquePathsII(copy(g)), g);
        }
    }

    // 64 Minimum Path Sum: every right-and-down path
    static long min64(int[][] g, int r, int c) {
        if (r == g.length - 1 && c == g[0].length - 1) return g[r][c];
        long best = Long.MAX_VALUE;
        if (r + 1 < g.length) best = Math.min(best, min64(g, r + 1, c));
        if (c + 1 < g[0].length) best = Math.min(best, min64(g, r, c + 1));
        return best + g[r][c];
    }
    static void p64() {
        for (int t = 0; t < 400; t++) { int[][] g = grid(ri(1, 7), ri(1, 7), 0, t % 2 == 0 ? 3 : 200); same(min64(g, 0, 0), Layer7Problems.lc64MinimumPathSum(copy(g)), g); }
    }

    // 127 Word Ladder: every pair of words compared, then Floyd-Warshall over the word graph
    static boolean oneApart(String a, String b) { int d = 0; for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i)) d++; return d == 1; }
    static int ref127(String begin, String end, List<String> list) {
        List<String> ws = new ArrayList<>(); ws.add(begin); for (String w : list) if (!ws.contains(w)) ws.add(w);
        if (!list.contains(end)) return 0;
        int n = ws.size(), INF = 1 << 20; int[][] d = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = i == j ? 0 : oneApart(ws.get(i), ws.get(j)) ? 1 : INF;
        for (int m = 0; m < n; m++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = Math.min(d[i][j], d[i][m] + d[m][j]);
        int e = ws.indexOf(end); return d[0][e] >= INF ? 0 : d[0][e] + 1;
    }
    static void p127() {
        for (int t = 0; t < 400; t++) {
            int L = ri(1, 3); String al = t % 2 == 0 ? "ab" : "abc";
            String begin = rs(L, al); List<String> list = new ArrayList<>(new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 12), L, L, al))));
            String end = rb() && !list.isEmpty() ? list.get(ri(0, list.size() - 1)) : rs(L, al);
            if (end.equals(begin)) end = rs(L, al);
            if (end.equals(begin)) continue;
            same(ref127(begin, end, list), Layer7Problems.lc127WordLadder(begin, end, new ArrayList<>(list)), begin, end, list);
        }
    }

    // 212 Word Search II: a separate depth-first trace on the board for each word
    static boolean trace212(char[][] b, String w, int k, int r, int c, boolean[][] used) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || used[r][c] || b[r][c] != w.charAt(k)) return false;
        if (k == w.length() - 1) return true;
        used[r][c] = true;
        boolean ok = trace212(b, w, k + 1, r + 1, c, used) || trace212(b, w, k + 1, r - 1, c, used) || trace212(b, w, k + 1, r, c + 1, used) || trace212(b, w, k + 1, r, c - 1, used);
        used[r][c] = false; return ok;
    }
    static void p212() {
        for (int t = 0; t < 300; t++) {
            String al = t % 2 == 0 ? "ab" : "abcd"; char[][] b = cgrid(ri(1, 4), ri(1, 4), al);
            String[] words = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 8), 1, 6, al))).toArray(new String[0]);
            List<String> exp = new ArrayList<>();
            for (String w : words) { boolean found = false; for (int r = 0; r < b.length && !found; r++) for (int c = 0; c < b[0].length && !found; c++) found = trace212(b, w, 0, r, c, new boolean[b.length][b[0].length]); if (found) exp.add(w); }
            List<String> got = Layer7Problems.lc212WordSearchII(copy(b), words.clone());
            same(sorted(exp), got == null ? null : sorted(got), b, words);
        }
    }

    // 213 House Robber II: every set of houses with no two neighbours on the circle
    static void p213() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), 0, t % 2 == 0 ? 5 : 1000); int n = a.length; long best = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                boolean ok = true; for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1 && n > 1 && (mask >> ((i + 1) % n) & 1) == 1 && (i + 1) % n != i) ok = false;
                if (!ok) continue; long s = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i]; best = Math.max(best, s);
            }
            same(best, Layer7Problems.lc213HouseRobberII(copy(a)), a);
        }
    }

    // 221 Maximal Square: checks every square
    static void p221() {
        for (int t = 0; t < 400; t++) {
            char[][] g = cgrid(ri(1, 7), ri(1, 7), t % 2 == 0 ? "01" : "0111"); int best = 0;
            for (int i = 0; i < g.length; i++) for (int j = 0; j < g[0].length; j++) for (int k = 1; i + k <= g.length && j + k <= g[0].length; k++) {
                boolean all = true; for (int a = i; a < i + k; a++) for (int c = j; c < j + k; c++) if (g[a][c] != '1') all = false; if (all) best = Math.max(best, k * k); }
            same(best, Layer7Problems.lc221MaximalSquare(copy(g)), g);
        }
    }

    // 337 House Robber III: every set of tree nodes with no parent and child together
    static void p337() {
        for (int t = 0; t < 300; t++) {
            Layer2.TreeNode root = rtree(ri(1, 13), 0, t % 2 == 0 ? 5 : 10000);
            List<Layer2.TreeNode> nodes = new ArrayList<>(); ArrayDeque<Layer2.TreeNode> st = new ArrayDeque<>(); st.push(root);
            while (!st.isEmpty()) { Layer2.TreeNode x = st.pop(); nodes.add(x); if (x.left != null) st.push(x.left); if (x.right != null) st.push(x.right); }
            Map<Layer2.TreeNode, Integer> id = new HashMap<>(); for (int i = 0; i < nodes.size(); i++) id.put(nodes.get(i), i);
            long best = 0;
            for (int mask = 0; mask < (1 << nodes.size()); mask++) {
                boolean ok = true; long s = 0;
                for (int i = 0; i < nodes.size() && ok; i++) if ((mask >> i & 1) == 1) { Layer2.TreeNode x = nodes.get(i); s += x.val;
                    if (x.left != null && (mask >> id.get(x.left) & 1) == 1) ok = false; if (x.right != null && (mask >> id.get(x.right) & 1) == 1) ok = false; }
                if (ok) best = Math.max(best, s);
            }
            same(best, Layer7Problems.lc337HouseRobberIII(copyTree(root)), levels(root));
        }
    }

    // 698 Partition to K Equal Sum Subsets and 473 Matchsticks to Square: tries every way to give each number a group
    static boolean groups(int[] a, int k) {
        int n = a.length, total = 1; for (int i = 0; i < n; i++) total *= k;
        for (int code = 0; code < total; code++) {
            long[] s = new long[k]; int x = code; for (int i = 0; i < n; i++) { s[x % k] += a[i]; x /= k; }
            boolean ok = true; for (int g = 1; g < k; g++) if (s[g] != s[0]) ok = false; if (ok) return true;
        }
        return false;
    }
    static void p698() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int k = ri(1, Math.min(n, 4)); int[] a = ia(n, 1, t % 2 == 0 ? 4 : 30);
            same(groups(a, k), Layer7Problems.lc698PartitionToKEqualSumSubsets(copy(a), k), a, k);
        }
    }
    static void p473() {
        for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 8), 1, t % 2 == 0 ? 3 : 20); same(groups(a, 4), Layer7Problems.lc473MatchsticksToSquare(copy(a)), a); }
    }

    // 752 Open the Lock: a plain breadth-first search over all 10,000 codes held as numbers
    static void p752() {
        for (int t = 0; t < 120; t++) {
            Set<Integer> dead = new HashSet<>(); int nd = ri(0, t % 2 == 0 ? 20 : 400);
            for (int i = 0; i < nd; i++) dead.add(ri(0, 9999));
            if (t % 10 == 0) dead.add(0);
            int target = ri(t % 3 == 0 ? 0 : 1, 9999); dead.remove(target);
            int[] dist = new int[10000]; Arrays.fill(dist, -1); ArrayDeque<Integer> q = new ArrayDeque<>();
            if (!dead.contains(0)) { dist[0] = 0; q.add(0); }
            while (!q.isEmpty()) { int x = q.poll(); for (int p = 1; p <= 1000; p *= 10) for (int d = -1; d <= 1; d += 2) {
                int digit = x / p % 10, nd2 = (digit + d + 10) % 10, y = x + (nd2 - digit) * p; if (dist[y] < 0 && !dead.contains(y)) { dist[y] = dist[x] + 1; q.add(y); } } }
            String[] deadends = dead.stream().map(v -> String.format("%04d", v)).toArray(String[]::new);
            String tg = String.format("%04d", target);
            same(dist[target], Layer7Problems.lc752OpenTheLock(deadends.clone(), tg), tg, deadends.length + " dead codes");
        }
    }

    // 877 Stone Game: full minimax over both ends
    static long diff877(int[] p, int i, int j) { return i > j ? 0 : Math.max(p[i] - diff877(p, i + 1, j), p[j] - diff877(p, i, j - 1)); }
    static void p877() {
        for (int t = 0; t < 300; t++) {
            int[] p = ia(2 * ri(1, 6), 1, 50); int s = 0; for (int v : p) s += v; if (s % 2 == 0) p[0]++;
            same(diff877(p, 0, p.length - 1) > 0, Layer7Problems.lc877StoneGame(copy(p)), p);
        }
    }

    // 913 Cat and Mouse: the win and loss marks are pushed to a fixed point by sweeping every state until nothing changes
    static int ref913(int[][] g) {
        int n = g.length; int[][][] res = new int[n][n][2];      // [mouse][cat][turn 0 mouse, 1 cat]: 0 draw, 1 mouse wins, 2 cat wins
        for (int c = 1; c < n; c++) for (int turn = 0; turn < 2; turn++) { res[0][c][turn] = 1; }
        for (int m = 1; m < n; m++) for (int turn = 0; turn < 2; turn++) res[m][m][turn] = 2;
        for (boolean changed = true; changed; ) {
            changed = false;
            for (int m = 1; m < n; m++) for (int c = 1; c < n; c++) for (int turn = 0; turn < 2; turn++) {
                if (m == c || res[m][c][turn] != 0) continue;
                int me = turn == 0 ? 1 : 2; boolean any = false, all = true, moved = false;
                for (int v : g[turn == 0 ? m : c]) {
                    if (turn == 1 && v == 0) continue; moved = true;
                    int r = turn == 0 ? res[v][c][1] : res[m][v][0];
                    if (r == me) any = true; if (r != 3 - me) all = false;
                }
                int nv = any ? me : (moved && all) ? 3 - me : 0;
                if (nv != 0) { res[m][c][turn] = nv; changed = true; }
            }
        }
        return res[1][2][0];
    }
    static void p913() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 8); List<Set<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new TreeSet<>());
            for (int i = 0, m = ri(n - 1, 2 * n); i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u != v) { adj.get(u).add(v); adj.get(v).add(u); } }
            if (adj.get(1).isEmpty()) { int v = ri(2, n - 1); adj.get(1).add(v); adj.get(v).add(1); }
            boolean nonzero = false; for (int v : adj.get(2)) if (v != 0) nonzero = true;
            if (!nonzero) { int v = 1; while (v == 2) v++; adj.get(2).add(v); adj.get(v).add(2); }
            int[][] g = new int[n][]; for (int i = 0; i < n; i++) g[i] = arr(adj.get(i));
            same(ref913(g), Layer7Problems.lc913CatAndMouse(copy(g)), g);
        }
    }

    // 994 Rotting Oranges: a minute-by-minute simulation
    static void p994() {
        for (int t = 0; t < 400; t++) {
            int[][] g = grid(ri(1, 7), ri(1, 7), 0, 2); int[][] cur = copy(g); int minutes = 0;
            while (true) {
                int[][] nx = copy(cur); boolean change = false;
                for (int r = 0; r < cur.length; r++) for (int c = 0; c < cur[0].length; c++) if (cur[r][c] == 1)
                    for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = r + m[0], b = c + m[1]; if (a >= 0 && b >= 0 && a < cur.length && b < cur[0].length && cur[a][b] == 2) { nx[r][c] = 2; change = true; } }
                if (!change) break; cur = nx; minutes++;
            }
            boolean fresh = false; for (int[] row : cur) for (int v : row) if (v == 1) fresh = true;
            same(fresh ? -1 : minutes, Layer7Problems.lc994RottingOranges(copy(g)), g);
        }
    }

    // 1035 Uncrossed Lines, 1143 Longest Common Subsequence, 583 Delete Operation: the longest common subsequence by trying every subsequence of the first
    static int lcsBrute(List<Integer> a, List<Integer> b) {
        int best = 0;
        for (int mask = 0; mask < (1 << a.size()); mask++) {
            int k = Integer.bitCount(mask); if (k <= best) continue;
            int j = 0, i = 0; for (int x = 0; x < a.size(); x++) if ((mask >> x & 1) == 1) { while (j < b.size() && !b.get(j).equals(a.get(x))) j++; if (j == b.size()) { i = -1; break; } j++; }
            if (i == 0) best = k;
        }
        return best;
    }
    static List<Integer> chars(String s) { List<Integer> l = new ArrayList<>(); for (char c : s.toCharArray()) l.add((int) c); return l; }
    static void p1035() {
        for (int t = 0; t < 300; t++) {
            int top = t % 3 == 0 ? 2 : t % 3 == 1 ? 5 : 2000; int[] a = ia(ri(1, 11), 1, top), b = ia(ri(1, 11), 1, top);
            same(lcsBrute(list(a), list(b)), Layer7Problems.lc1035UncrossedLines(copy(a), copy(b)), a, b);
        }
    }
    static void p1143() {
        for (int t = 0; t < 300; t++) { String a = rs(ri(1, 11), t % 2 == 0 ? "ab" : "abcde"), b = rs(ri(1, 11), t % 2 == 0 ? "ab" : "abcde"); same(lcsBrute(chars(a), chars(b)), Layer7Problems.lc1143LongestCommonSubsequence(a, b), a, b); }
    }
    static void p583() {
        for (int t = 0; t < 300; t++) { String a = rs(ri(1, 11), t % 2 == 0 ? "ab" : "abcde"), b = rs(ri(1, 11), t % 2 == 0 ? "ab" : "abcde"); same(a.length() + b.length() - 2 * lcsBrute(chars(a), chars(b)), Layer7Problems.lc583DeleteOperationForTwoStrings(a, b), a, b); }
    }

    // 1039 Minimum Score Triangulation of Polygon: lists every triangulation (the edge 0..n-1 lies in exactly one triangle) and scores it
    static long tri1039(int[] v, int i, int j) {
        if (j - i < 2) return 0; long best = Long.MAX_VALUE;
        for (int k = i + 1; k < j; k++) best = Math.min(best, tri1039(v, i, k) + tri1039(v, k, j) + (long) v[i] * v[k] * v[j]);
        return best;
    }
    static void p1039() {
        for (int t = 0; t < 300; t++) { int[] v = ia(ri(3, 9), 1, t % 2 == 0 ? 3 : 100); same(tri1039(v, 0, v.length - 1), Layer7Problems.lc1039MinimumScoreTriangulationOfPolygon(copy(v)), v); }
    }

    // 1368 Minimum Cost to Make at Least One Valid Path: Bellman-Ford rounds over every cell and its four moves
    static void p1368() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 1, 4); int[][] dir = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
            int[][] d = new int[R][C]; for (int[] row : d) Arrays.fill(row, 1 << 20); d[0][0] = 0;
            for (boolean ch = true; ch; ) { ch = false;
                for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) for (int k = 0; k < 4; k++) { int a = r + dir[k][0], b = c + dir[k][1];
                    if (a < 0 || b < 0 || a >= R || b >= C) continue; int w = d[r][c] + (g[r][c] == k + 1 ? 0 : 1); if (w < d[a][b]) { d[a][b] = w; ch = true; } } }
            same(d[R - 1][C - 1], Layer7Problems.lc1368MinimumCostToMakeAtLeastOneValidPathInAGrid(copy(g)), g);
        }
    }

    // 882 Reachable Nodes In Subdivided Graph: builds the split graph with every new node, then a breadth-first search
    static void p882() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); List<int[]> es = new ArrayList<>(); Set<Long> pairs = new HashSet<>();
            for (int i = 0, m = ri(0, 2 * n); i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v || !pairs.add((long) Math.min(u, v) * 100 + Math.max(u, v))) continue; es.add(new int[]{u, v, ri(0, 4)}); }
            int maxMoves = ri(0, 12); int total = n; for (int[] e : es) total += e[2];
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < total; i++) adj.add(new ArrayList<>());
            int next = n;
            for (int[] e : es) { int prev = e[0]; for (int k = 0; k < e[2]; k++) { adj.get(prev).add(next); adj.get(next).add(prev); prev = next++; } adj.get(prev).add(e[1]); adj.get(e[1]).add(prev); }
            int[] d = new int[total]; Arrays.fill(d, -1); d[0] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); int cnt = 0;
            while (!q.isEmpty()) { int x = q.poll(); if (d[x] <= maxMoves) cnt++; for (int y : adj.get(x)) if (d[y] < 0) { d[y] = d[x] + 1; q.add(y); } }
            int[][] edges = es.toArray(new int[0][]);
            same(cnt, Layer7Problems.lc882ReachableNodesInSubdividedGraph(copy(edges), maxMoves, n), edges, maxMoves, n);
        }
    }

    // ---- 15 problems, Layer7Problems.java lines 130 to 463
    // 1388 Pizza With 3n Slices: every set of a third of the slices with no two neighbours on the circle
    static void p1388() {
        for (int t = 0; t < 300; t++) {
            int n = 3 * ri(1, 4); int[] a = ia(n, 1, t % 2 == 0 ? 4 : 1000); int pick = n / 3; long best = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) != pick) continue; boolean ok = true;
                for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1 && (mask >> ((i + 1) % n) & 1) == 1) ok = false;
                if (!ok) continue; long s = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i]; best = Math.max(best, s);
            }
            same(best, Layer7Problems.lc1388PizzaWith3nSlices(copy(a)), a);
        }
    }

    // 1514 Path with Maximum Probability: every simple path from start, the best product at the end
    static double best1514;
    static void walk1514(List<List<double[]>> adj, int v, int end, double p, boolean[] used) {
        if (v == end) { best1514 = Math.max(best1514, p); return; }
        used[v] = true; for (double[] e : adj.get(v)) if (!used[(int) e[0]]) walk1514(adj, (int) e[0], end, p * e[1], used); used[v] = false;
    }
    static void p1514() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 7); List<int[]> es = new ArrayList<>(); Set<Long> pairs = new HashSet<>();
            for (int i = 0, m = ri(0, 2 * n); i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u != v && pairs.add((long) Math.min(u, v) * 100 + Math.max(u, v))) es.add(new int[]{u, v}); }
            int[][] edges = es.toArray(new int[0][]); double[] prob = new double[edges.length]; for (int i = 0; i < prob.length; i++) prob[i] = ri(0, 100) / 100.0;
            int s = ri(0, n - 1), e = ri(0, n - 1); while (e == s) e = ri(0, n - 1);
            List<List<double[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (int i = 0; i < edges.length; i++) { adj.get(edges[i][0]).add(new double[]{edges[i][1], prob[i]}); adj.get(edges[i][1]).add(new double[]{edges[i][0], prob[i]}); }
            best1514 = 0; walk1514(adj, s, e, 1, new boolean[n]);
            same(best1514, Layer7Problems.lc1514PathWithMaximumProbability(n, copy(edges), prob.clone(), s, e), n, edges, prob, s, e);
        }
    }

    // 1728 Cat and Mouse II: the literal game with a move limit, solved backward one move at a time until the mouse's winning set stops growing
    static List<Integer> jumps1728(String[] g, int v, int jump) {
        int R = g.length, C = g[0].length(), r = v / C, c = v % C; List<Integer> out = new ArrayList<>(); out.add(v);
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) for (int s = 1; s <= jump; s++) {
            int a = r + d[0] * s, b = c + d[1] * s; if (a < 0 || b < 0 || a >= R || b >= C || g[a].charAt(b) == '#') break; out.add(a * C + b); }
        return out;
    }
    static boolean ref1728(String[] g, int catJump, int mouseJump) {
        int R = g.length, C = g[0].length(), N = R * C, M = 0, K = 0, F = 0;
        for (int i = 0; i < N; i++) { char ch = g[i / C].charAt(i % C); if (ch == 'M') M = i; if (ch == 'C') K = i; if (ch == 'F') F = i; }
        List<List<Integer>> mm = new ArrayList<>(), cm = new ArrayList<>();
        for (int v = 0; v < N; v++) { mm.add(jumps1728(g, v, mouseJump)); cm.add(jumps1728(g, v, catJump)); }
        boolean[][][] win = new boolean[N][N][2];        // the mouse wins from here within the moves counted so far
        for (int h = 1; h <= 2000; h++) {
            boolean[][][] nx = new boolean[N][N][2]; boolean grew = false;
            for (int m = 0; m < N; m++) for (int k = 0; k < N; k++) {
                if (m == k || m == F || k == F) continue;
                boolean w0 = false;
                for (int y : mm.get(m)) if (y != k && (y == F || win[y][k][1])) { w0 = true; break; }
                boolean w1 = true;
                for (int y : cm.get(k)) if (y == m || y == F || !win[m][y][0]) { w1 = false; break; }
                nx[m][k][0] = w0; nx[m][k][1] = w1;
                if (w0 != win[m][k][0] || w1 != win[m][k][1]) grew = true;
            }
            win = nx; if (!grew) break;
        }
        return win[M][K][0];
    }
    static void p1728() {
        for (int t = 0; t < 250; t++) {
            int R = ri(1, 4), C = ri(1, 4); if (R * C < 3) { R = 2; C = 2; }
            char[][] g = new char[R][C]; for (char[] row : g) for (int j = 0; j < C; j++) row[j] = ri(0, 9) < 3 ? '#' : '.';
            List<int[]> cells = new ArrayList<>(); for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) cells.add(new int[]{i, j});
            Collections.shuffle(cells, rnd); g[cells.get(0)[0]][cells.get(0)[1]] = 'C'; g[cells.get(1)[0]][cells.get(1)[1]] = 'M'; g[cells.get(2)[0]][cells.get(2)[1]] = 'F';
            String[] in = new String[R]; for (int i = 0; i < R; i++) in[i] = new String(g[i]);
            int cj = ri(1, 3), mj = ri(1, 3);
            same(ref1728(in, cj, mj), Layer7Problems.lc1728CatAndMouseII(in.clone(), cj, mj), in, cj, mj);
        }
    }

    // 2304 Minimum Path Cost in a Grid: every choice of one column per row
    static long walk2304(int[][] g, int[][] mc, int r, int c) {
        if (r == g.length - 1) return g[r][c]; long best = Long.MAX_VALUE;
        for (int k = 0; k < g[0].length; k++) best = Math.min(best, mc[g[r][c]][k] + walk2304(g, mc, r + 1, k));
        return best + g[r][c];
    }
    static void p2304() {
        for (int t = 0; t < 300; t++) {
            int R = ri(2, 4), C = ri(2, 4); int[] p = perm(R * C); int[][] g = new int[R][C]; for (int i = 0; i < R * C; i++) g[i / C][i % C] = p[i];
            int[][] mc = grid(R * C, C, 1, 100); long best = Long.MAX_VALUE;
            for (int c = 0; c < C; c++) best = Math.min(best, walk2304(g, mc, 0, c));
            same(best, Layer7Problems.lc2304MinimumPathCostInAGrid(copy(g), copy(mc)), g, mc);
        }
    }

    // 2435 Paths in Matrix Whose Sum Is Divisible by K: every right-and-down path
    static long cnt2435(int[][] g, int r, int c, int sum, int k) {
        sum += g[r][c]; if (r == g.length - 1 && c == g[0].length - 1) return sum % k == 0 ? 1 : 0;
        return (r + 1 < g.length ? cnt2435(g, r + 1, c, sum, k) : 0) + (c + 1 < g[0].length ? cnt2435(g, r, c + 1, sum, k) : 0);
    }
    static void p2435() {
        for (int t = 0; t < 300; t++) { int[][] g = grid(ri(1, 6), ri(1, 6), 0, 100); int k = ri(1, 50); same(cnt2435(g, 0, 0, 0, k) % 1_000_000_007L, Layer7Problems.lc2435PathsInMatrixWhoseSumIsDivisibleByK(copy(g), k), g, k); }
    }

    // 2699 Modify Graph Edge Weights: tries every weight from 1 to target+1 for each unknown edge to see whether an answer exists, then checks the method's answer
    static long spath(int n, int[][] es, int s, int d) {
        long INF = Long.MAX_VALUE / 4; long[][] dist = new long[n][n];
        for (long[] row : dist) Arrays.fill(row, INF); for (int i = 0; i < n; i++) dist[i][i] = 0;
        for (int[] e : es) { dist[e[0]][e[1]] = Math.min(dist[e[0]][e[1]], e[2]); dist[e[1]][e[0]] = Math.min(dist[e[1]][e[0]], e[2]); }
        for (int m = 0; m < n; m++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) dist[i][j] = Math.min(dist[i][j], dist[i][m] + dist[m][j]);
        return dist[s][d];
    }
    static void p2699() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6); List<int[]> es = new ArrayList<>(); Set<Long> pairs = new HashSet<>();
            for (int i = 1; i < n; i++) { int u = ri(0, i - 1); pairs.add((long) u * 100 + i); es.add(new int[]{u, i, 0}); }
            for (int i = 0, m = ri(0, n); i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; long key = (long) Math.min(u, v) * 100 + Math.max(u, v); if (pairs.add(key)) es.add(new int[]{u, v, 0}); }
            int unknown = 0;
            for (int[] e : es) { if (unknown < 3 && ri(0, 9) < 4) { e[2] = -1; unknown++; } else e[2] = ri(1, 5); }
            int[][] edges = es.toArray(new int[0][]); int s = ri(0, n - 1), d = ri(0, n - 1); while (d == s) d = ri(0, n - 1); int target = ri(1, 10);
            List<Integer> idx = new ArrayList<>(); for (int i = 0; i < edges.length; i++) if (edges[i][2] == -1) idx.add(i);
            boolean exists = false; int total = 1; for (int i = 0; i < idx.size(); i++) total *= target + 1;
            for (int code = 0; code < total && !exists; code++) { int[][] tr = copy(edges); int x = code; for (int i : idx) { tr[i][2] = 1 + x % (target + 1); x /= target + 1; } exists = spath(n, tr, s, d) == target; }
            int[][] got = Layer7Problems.lc2699ModifyGraphEdgeWeights(n, copy(edges), s, d, target);
            boolean valid = got != null && got.length == edges.length;
            if (valid) for (int i = 0; i < edges.length && valid; i++) valid = got[i][0] == edges[i][0] && got[i][1] == edges[i][1] && got[i][2] >= 1 && got[i][2] <= 2_000_000_000 && (edges[i][2] == -1 || got[i][2] == edges[i][2]);
            if (valid) valid = spath(n, got, s, d) == target;
            check(exists ? valid : got != null && got.length == 0, "input", n, edges, s, d, target, "answer exists", exists, "got", got);
        }
    }

    // 3112 Minimum Time to Visit Disappearing Nodes: Bellman-Ford rounds, an arrival counting only before the node vanishes
    static void p3112() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7); int[][] edges = edges(n, ri(0, 2 * n), true); for (int i = 0; i < edges.length; i++) edges[i] = new int[]{edges[i][0], edges[i][1], ri(1, 6)};
            int[] dis = ia(n, 1, 20); long INF = Long.MAX_VALUE; long[] d = new long[n]; Arrays.fill(d, INF); d[0] = 0;
            for (boolean ch = true; ch; ) { ch = false; for (int[] e : edges) for (int s = 0; s < 2; s++) { int u = e[s], v = e[1 - s];
                if (d[u] == INF) continue; long nd = d[u] + e[2]; if (nd < dis[v] && nd < d[v]) { d[v] = nd; ch = true; } } }
            int[] exp = new int[n]; for (int i = 0; i < n; i++) exp[i] = d[i] == INF ? -1 : (int) d[i];
            same(exp, Layer7Problems.lc3112MinimumTimeToVisitDisappearingNodes(n, copy(edges), copy(dis)), n, edges, dis);
        }
    }

    // 3203 Find Minimum Diameter After Merging Two Trees: tries every joining edge and measures the merged tree by all-pairs search
    static int diameter(int n, List<int[]> es) {
        List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : es) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        int best = 0;
        for (int s = 0; s < n; s++) { int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s);
            while (!q.isEmpty()) { int x = q.poll(); for (int y : adj.get(x)) if (d[y] < 0) { d[y] = d[x] + 1; q.add(y); } } for (int v : d) best = Math.max(best, v); }
        return best;
    }
    static void p3203() {
        for (int t = 0; t < 300; t++) {
            int a = ri(1, 8), b = ri(1, 8); int[][] e1 = treeEdges(a), e2 = treeEdges(b); int best = Integer.MAX_VALUE;
            for (int u = 0; u < a; u++) for (int v = 0; v < b; v++) {
                List<int[]> es = new ArrayList<>(); for (int[] e : e1) es.add(e); for (int[] e : e2) es.add(new int[]{e[0] + a, e[1] + a}); es.add(new int[]{u, v + a});
                best = Math.min(best, diameter(a + b, es));
            }
            same(best, Layer7Problems.lc3203FindMinimumDiameterAfterMergingTwoTrees(copy(e1), copy(e2)), e1, e2);
        }
    }

    // 3286 Find a Safe Walk Through a Grid: breadth-first search over (cell, health left)
    static void p3286() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 5), C = ri(1, 5); if (R * C < 2) C = 2; int[][] g = grid(R, C, 0, 1); int health = ri(1, R + C);
            boolean[][][] seen = new boolean[R][C][health + 1]; ArrayDeque<int[]> q = new ArrayDeque<>(); boolean exp = false;
            int h0 = health - g[0][0]; if (h0 >= 1) { seen[0][0][h0] = true; q.add(new int[]{0, 0, h0}); }
            while (!q.isEmpty()) { int[] p = q.poll(); if (p[0] == R - 1 && p[1] == C - 1) exp = true;
                for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = p[0] + m[0], b = p[1] + m[1]; if (a < 0 || b < 0 || a >= R || b >= C) continue;
                    int h = p[2] - g[a][b]; if (h >= 1 && !seen[a][b][h]) { seen[a][b][h] = true; q.add(new int[]{a, b, h}); } } }
            List<List<Integer>> in = lists(g);
            same(exp, Layer7Problems.lc3286FindASafeWalkThroughAGrid(in, health), in, health);
        }
    }

    // 3316 Find Maximum Removals From Source String: tries every set of marked places to delete
    static void p3316() {
        for (int t = 0; t < 300; t++) {
            String src = rs(ri(1, 11), t % 2 == 0 ? "ab" : "abc"); StringBuilder pb = new StringBuilder(); for (char c : src.toCharArray()) if (ri(0, 2) == 0) pb.append(c);
            if (pb.length() == 0) pb.append(src.charAt(ri(0, src.length() - 1)));
            String pat = pb.toString(); int[] tgt = distinct(ri(1, src.length()), 0, src.length() - 1); Arrays.sort(tgt); int best = 0;
            for (int mask = 0; mask < (1 << tgt.length); mask++) {
                if (Integer.bitCount(mask) <= best) continue; boolean[] gone = new boolean[src.length()]; for (int i = 0; i < tgt.length; i++) if ((mask >> i & 1) == 1) gone[tgt[i]] = true;
                StringBuilder rest = new StringBuilder(); for (int i = 0; i < src.length(); i++) if (!gone[i]) rest.append(src.charAt(i));
                if (isSub(pat, rest.toString())) best = Integer.bitCount(mask);
            }
            same(best, Layer7Problems.lc3316FindMaximumRemovalsFromSourceString(src, pat, copy(tgt)), src, pat, tgt);
        }
    }
    static boolean isSub(String small, String big) { int j = 0; for (int i = 0; i < big.length() && j < small.length(); i++) if (big.charAt(i) == small.charAt(j)) j++; return j == small.length(); }

    // 3418 Maximum Amount of Money Robot Can Earn: every right-and-down path, cancelling its two worst robber cells
    static long best3418;
    static void walk3418(int[][] g, int r, int c, List<Integer> vals) {
        vals.add(g[r][c]);
        if (r == g.length - 1 && c == g[0].length - 1) {
            List<Integer> s = new ArrayList<>(vals); Collections.sort(s); long sum = 0; for (int v : s) sum += v;
            for (int i = 0; i < 2 && i < s.size(); i++) if (s.get(i) < 0) sum -= s.get(i);
            best3418 = Math.max(best3418, sum);
        } else { if (r + 1 < g.length) walk3418(g, r + 1, c, vals); if (c + 1 < g[0].length) walk3418(g, r, c + 1, vals); }
        vals.remove(vals.size() - 1);
    }
    static void p3418() {
        for (int t = 0; t < 300; t++) { int[][] g = grid(ri(1, 6), ri(1, 6), -1000, 1000); best3418 = Long.MIN_VALUE; walk3418(g, 0, 0, new ArrayList<>()); same(best3418, Layer7Problems.lc3418MaximumAmountOfMoneyRobotCanEarn(copy(g)), g); }
    }

    // 3552 Grid Teleportation Traversal: search over (cell, letters already used), each letter's jump usable once, jumps free
    static void p3552() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 5), C = ri(1, 5); char[][] g = new char[R][C];
            for (char[] row : g) for (int j = 0; j < C; j++) { int x = ri(0, 9); row[j] = x < 2 ? '#' : x < 5 ? (char) ('A' + ri(0, 2)) : '.'; }
            if (g[0][0] == '#') g[0][0] = '.';
            int N = R * C; int[] best = new int[N * 8]; Arrays.fill(best, Integer.MAX_VALUE); best[0] = 0; ArrayDeque<int[]> dq = new ArrayDeque<>(); dq.add(new int[]{0, 0, 0});
            while (!dq.isEmpty()) {
                int[] s = dq.pollFirst(); int v = s[0], mask = s[1], d = s[2]; if (d > best[v * 8 + mask]) continue;
                int r = v / C, c = v % C; char ch = g[r][c];
                if (ch >= 'A' && ch <= 'C' && (mask >> (ch - 'A') & 1) == 0) for (int u = 0; u < N; u++) if (u != v && g[u / C][u % C] == ch) {
                    int nm = mask | 1 << (ch - 'A'); if (d < best[u * 8 + nm]) { best[u * 8 + nm] = d; dq.addFirst(new int[]{u, nm, d}); } }
                for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = r + m[0], b = c + m[1]; if (a < 0 || b < 0 || a >= R || b >= C || g[a][b] == '#') continue;
                    int u = a * C + b; if (d + 1 < best[u * 8 + mask]) { best[u * 8 + mask] = d + 1; dq.addLast(new int[]{u, mask, d + 1}); } }
            }
            int exp = Integer.MAX_VALUE; for (int m = 0; m < 8; m++) exp = Math.min(exp, best[(N - 1) * 8 + m]); if (exp == Integer.MAX_VALUE) exp = -1;
            String[] in = new String[R]; for (int i = 0; i < R; i++) in[i] = new String(g[i]);
            same(exp, Layer7Problems.lc3552GridTeleportationTraversal(in.clone()), (Object) in);
        }
    }

    // 3603 Minimum Cost Path with Alternating Directions II: every right-and-down path, played out second by second (enter, then wait unless at the end)
    static long best3603;
    static void walk3603(int m, int n, int[][] w, int r, int c, long cost) {
        if (r == m - 1 && c == n - 1) { best3603 = Math.min(best3603, cost); return; }
        if (r > 0 || c > 0) cost += w[r][c];                     // the wait after a move
        if (r + 1 < m) walk3603(m, n, w, r + 1, c, cost + (long) (r + 2) * (c + 1));
        if (c + 1 < n) walk3603(m, n, w, r, c + 1, cost + (long) (r + 1) * (c + 2));
    }
    static void p3603() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6), n = ri(1, 6); int[][] w = grid(m, n, 1, t % 2 == 0 ? 3 : 100000);
            best3603 = Long.MAX_VALUE; walk3603(m, n, w, 0, 0, 1);
            same(best3603, Layer7Problems.lc3603MinimumCostPathWithAlternatingDirectionsII(m, n, copy(w)), m, n, w);
        }
    }

    // 3604 Minimum Time to Reach Destination in Directed Graph: a clock simulation, waiting allowed at every node
    static void p3604() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7); int[][] es = edges(n, ri(0, 3 * n), true);
            int[][] edges = new int[es.length][]; for (int i = 0; i < es.length; i++) { int a = ri(0, 15); edges[i] = new int[]{es[i][0], es[i][1], a, a + ri(0, 6)}; }
            boolean[] at = new boolean[n]; at[0] = true; int exp = -1;
            for (int time = 0; time <= 40; time++) {
                if (at[n - 1]) { exp = time; break; }
                boolean[] nx = at.clone(); for (int[] e : edges) if (at[e[0]] && e[2] <= time && time <= e[3]) nx[e[1]] = true; at = nx;
            }
            same(exp, Layer7Problems.lc3604MinimumTimeToReachDestinationInDirectedGraph(n, copy(edges)), n, edges);
        }
    }

    // 3742 Maximum Path Score in a Grid: every right-and-down path, kept when its cost fits
    static int best3742;
    static void walk3742(int[][] g, int r, int c, int score, int cost, int k) {
        score += g[r][c]; cost += g[r][c] == 0 ? 0 : 1; if (cost > k) return;
        if (r == g.length - 1 && c == g[0].length - 1) { best3742 = Math.max(best3742, score); return; }
        if (r + 1 < g.length) walk3742(g, r + 1, c, score, cost, k); if (c + 1 < g[0].length) walk3742(g, r, c + 1, score, cost, k);
    }
    static void p3742() {
        for (int t = 0; t < 300; t++) { int[][] g = grid(ri(1, 6), ri(1, 6), 0, 2); int k = ri(0, 8); best3742 = -1; walk3742(g, 0, 0, 0, 0, k); same(best3742, Layer7Problems.lc3742MaximumPathScoreInAGrid(copy(g), k), g, k); }
    }

    // ==== END PROBLEMS
}
