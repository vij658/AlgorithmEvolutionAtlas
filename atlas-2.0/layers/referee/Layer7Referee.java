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

    // ==== END PROBLEMS
}
