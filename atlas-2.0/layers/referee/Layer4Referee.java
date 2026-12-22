// V1 · 2026-12-21 20:59 CST
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 4 (job 10): every coded problem of Layer4Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer4Referee.java && java -cp OUT Layer4Referee
public class Layer4Referee {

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
        Thread t = new Thread(null, Layer4Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer4Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 4: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ---- more trees and lists for layer 4
    static List<Integer> pre(Layer2.TreeNode t) { List<Integer> o = new ArrayList<>(); pre(t, o); return o; }
    static void pre(Layer2.TreeNode t, List<Integer> o) { if (t == null) return; o.add(t.val); pre(t.left, o); pre(t.right, o); }
    static List<Integer> in(Layer2.TreeNode t) { List<Integer> o = new ArrayList<>(); in(t, o); return o; }
    static void in(Layer2.TreeNode t, List<Integer> o) { if (t == null) return; in(t.left, o); o.add(t.val); in(t.right, o); }
    static List<Integer> post(Layer2.TreeNode t) { List<Integer> o = new ArrayList<>(); post(t, o); return o; }
    static void post(Layer2.TreeNode t, List<Integer> o) { if (t == null) return; post(t.left, o); post(t.right, o); o.add(t.val); }
    static int height(Layer2.TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }
    static int size(Layer2.TreeNode t) { return t == null ? 0 : 1 + size(t.left) + size(t.right); }
    static Layer2.TreeNode mirror(Layer2.TreeNode t) { return t == null ? null : new Layer2.TreeNode(t.val, mirror(t.right), mirror(t.left)); }
    static List<Layer2.TreeNode> nodes(Layer2.TreeNode t) { List<Layer2.TreeNode> o = new ArrayList<>(); nodes(t, o); return o; }
    static void nodes(Layer2.TreeNode t, List<Layer2.TreeNode> o) { if (t == null) return; o.add(t); nodes(t.left, o); nodes(t.right, o); }
    // A random tree whose n values are all different (a shuffled 1..n plus an offset).
    static Layer2.TreeNode rtreeDistinct(int n) { int[] v = perm(n); int[] k = {0}; return rtreeVals(n, v, k); }
    static Layer2.TreeNode rtreeVals(int n, int[] v, int[] k) { if (n == 0) return null; int left = ri(0, n - 1); Layer2.TreeNode t = new Layer2.TreeNode(v[k[0]++] + 1); t.left = rtreeVals(left, v, k); t.right = rtreeVals(n - 1 - left, v, k); return t; }
    // A random binary search tree of n distinct values from [lo, hi].
    static Layer2.TreeNode rbstN(int n, int lo, int hi) { int[] v = distinct(n, lo, hi); Arrays.sort(v); return rbst(v, 0, n - 1); }
    // A tree from LeetCode's level order (null for a missing child).
    static Layer2.TreeNode fromLevels(Integer... v) {
        if (v.length == 0 || v[0] == null) return null;
        Layer2.TreeNode root = new Layer2.TreeNode(v[0]); List<Layer2.TreeNode> q = new ArrayList<>(); q.add(root); int i = 1;
        for (int h = 0; h < q.size() && i < v.length; h++) {
            Layer2.TreeNode p = q.get(h);
            if (i < v.length) { if (v[i] != null) { p.left = new Layer2.TreeNode(v[i]); q.add(p.left); } i++; }
            if (i < v.length) { if (v[i] != null) { p.right = new Layer2.TreeNode(v[i]); q.add(p.right); } i++; }
        }
        return root;
    }
    static boolean isBST(Layer2.TreeNode t, long lo, long hi) { return t == null || (t.val > lo && t.val < hi && isBST(t.left, lo, t.val) && isBST(t.right, t.val, hi)); }
    static int[] arrOf(List<Integer> l) { return arr(l); }
    static String srt(String s) { char[] c = s.toCharArray(); Arrays.sort(c); return new String(c); }
    // All orderings of a (as lists), in lexicographic order, without repeats: plain recursion over every place.
    static final Comparator<List<Integer>> LEX = (x, y) -> { for (int i = 0; i < Math.min(x.size(), y.size()); i++) { int d = Integer.compare(x.get(i), y.get(i)); if (d != 0) return d; } return Integer.compare(x.size(), y.size()); };
    static List<List<Integer>> allPerms(int[] a) {
        TreeSet<List<Integer>> set = new TreeSet<>(LEX); permRec(a, new boolean[a.length], new ArrayList<>(), set);
        return new ArrayList<>(set);
    }
    static void permRec(int[] a, boolean[] used, List<Integer> cur, Set<List<Integer>> out) {
        if (cur.size() == a.length) { out.add(new ArrayList<>(cur)); return; }
        for (int i = 0; i < a.length; i++) if (!used[i]) { used[i] = true; cur.add(a[i]); permRec(a, used, cur, out); cur.remove(cur.size() - 1); used[i] = false; }
    }

    // ==== BEGIN PROBLEMS

    // ---- problems 1 to 138 (chunk 1)
    // 1 Two Sum: try every pair; inputs are made with exactly one answering pair
    static void p1() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12); int[] a = ia(n, -20, 20); int target = ri(-40, 40);
            int cnt = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (a[i] + a[j] == target) cnt++;
            if (cnt != 1) { t--; continue; }
            int[] got = Layer4Problems.lc1TwoSum(copy(a), target);
            check(got != null && got.length == 2 && got[0] != got[1] && got[0] >= 0 && got[1] >= 0 && got[0] < n && got[1] < n && a[got[0]] + a[got[1]] == target, "input", a, target, "got", got);
        }
    }
    // 15 3Sum: every triple of places, the value triples kept once
    static void p15() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(0, 14), t % 3 == 0 ? -3 : -8, t % 3 == 0 ? 3 : 8);
            Set<List<Integer>> s = new HashSet<>();
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++)
                if (a[i] + a[j] + a[k] == 0) { int[] x = {a[i], a[j], a[k]}; Arrays.sort(x); s.add(list(x)); }
            same(sortedLists(s, true), sortedLists(Layer4Problems.lc15ThreeSum(copy(a)), true), a);
        }
    }
    // 23 Merge k Sorted Lists: all values together, sorted
    static void p23() {
        for (int t = 0; t < 400; t++) {
            int k = ri(0, 6); Layer1.ListNode[] ls = new Layer1.ListNode[k]; List<Integer> all = new ArrayList<>(); List<int[]> raw = new ArrayList<>();
            for (int i = 0; i < k; i++) { int[] v = sortedArr(ri(0, 6), -10, 10); raw.add(v); for (int x : v) all.add(x); ls[i] = v.length == 0 ? null : node(v); }
            Collections.sort(all);
            Layer1.ListNode h = Layer4Problems.lc23MergeKSortedLists(ls);
            same(all, list(h == null ? new int[0] : vals(h)), raw);
        }
    }
    // 25 Reverse Nodes in k-Group: reverse each full block of k in an array
    static void p25() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15), k = ri(1, n); int[] a = ia(n, 0, 99); int[] e = a.clone();
            for (int s = 0; s + k <= n; s += k) for (int i = s, j = s + k - 1; i < j; i++, j--) { int x = e[i]; e[i] = e[j]; e[j] = x; }
            same(e, vals(Layer4Problems.lc25ReverseNodesInKGroup(node(a), k)), a, k);
        }
    }
    // 31 Next Permutation: list every distinct ordering, take the one after this, or the first after the last
    static void p31() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 6), 0, t % 2 == 0 ? 2 : 9);
            List<List<Integer>> all = allPerms(a); int at = -1;
            for (int i = 0; i < all.size(); i++) if (all.get(i).equals(list(a))) at = i;
            same(all.get((at + 1) % all.size()), list(Layer4Problems.lc31NextPermutation(copy(a))), a);
        }
    }
    // 35 Search Insert Position: count the values below the target
    static void p35() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(1, 15), -30, 30); Arrays.sort(a); int x = ri(-35, 35);
            int c = 0; for (int v : a) if (v < x) c++;
            same(c, Layer4Problems.lc35SearchInsertPosition(copy(a), x), a, x);
        }
    }
    // 40 Combination Sum II: every subset of places, the sorted value lists kept once
    static void p40() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, 8); int target = ri(1, 20);
            Set<List<Integer>> s = new HashSet<>();
            for (int m = 0; m < (1 << a.length); m++) { List<Integer> l = new ArrayList<>(); int sum = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { l.add(a[i]); sum += a[i]; } if (sum == target) { Collections.sort(l); s.add(l); } }
            same(sortedLists(s, true), sortedLists(Layer4Problems.lc40CombinationSumII(copy(a), target), true), a, target);
        }
    }
    // 42 Trapping Rain Water: at each bar, the lower of the highest bars on both sides, minus the bar
    static void p42() {
        for (int t = 0; t < 400; t++) {
            int[] h = ia(ri(1, 20), 0, t % 2 == 0 ? 5 : 100000);
            long w = 0;
            for (int i = 0; i < h.length; i++) { int l = 0, r = 0; for (int j = 0; j <= i; j++) l = Math.max(l, h[j]); for (int j = i; j < h.length; j++) r = Math.max(r, h[j]); w += Math.min(l, r) - h[i]; }
            same(w, Layer4Problems.lc42TrappingRainWater(copy(h)), h);
        }
    }
    // 45 Jump Game II: fewest jumps by a quadratic table; only rows whose end is reachable
    static void p45() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int[] a = ia(n, 0, 4); int[] d = new int[n]; Arrays.fill(d, Integer.MAX_VALUE); d[0] = 0;
            for (int i = 0; i < n; i++) if (d[i] != Integer.MAX_VALUE) for (int j = i + 1; j <= Math.min(n - 1, i + a[i]); j++) d[j] = Math.min(d[j], d[i] + 1);
            if (d[n - 1] == Integer.MAX_VALUE) { t--; continue; }
            same(d[n - 1], Layer4Problems.lc45JumpGameII(copy(a)), a);
        }
    }
    // 47 Permutations II: every ordering by recursion, kept once
    static void p47() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 6), -2, 2);
            same(allPerms(a), sortedLists(Layer4Problems.lc47PermutationsII(copy(a)), false), a);
        }
    }
    // 48 Rotate Image: the cell (i, j) moves to (j, n-1-i)
    static void p48() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int[][] m = grid(n, n, -50, 50); int[][] e = new int[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) e[j][n - 1 - i] = m[i][j];
            same(e, Layer4Problems.lc48RotateImage(copy(m)), (Object) m);
        }
    }
    // 52 N-Queens II: the known counts for n = 1 to 9
    static void p52() {
        long[] known = {1, 0, 0, 2, 10, 4, 40, 92, 352};
        for (int n = 1; n <= 9; n++) same(known[n - 1], Layer4Problems.lc52NQueensII(n), n);
    }
    // 60 Permutation Sequence: list every ordering of 1..n, take the k-th
    static void p60() {
        for (int n = 1; n <= 7; n++) {
            int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = i + 1;
            List<List<Integer>> all = allPerms(a);
            for (int k = 1; k <= all.size(); k += (n <= 5 ? 1 : 7)) {
                StringBuilder sb = new StringBuilder(); for (int v : all.get(k - 1)) sb.append(v);
                same(sb.toString(), Layer4Problems.lc60PermutationSequence(n, k), n, k);
            }
        }
    }
    // 92 Reverse Linked List II: reverse the slice of an array
    static void p92() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12); int l = ri(1, n), r = ri(l, n); int[] a = ia(n, -9, 9); int[] e = a.clone();
            for (int i = l - 1, j = r - 1; i < j; i++, j--) { int x = e[i]; e[i] = e[j]; e[j] = x; }
            same(e, vals(Layer4Problems.lc92ReverseLinkedListII(node(a), l, r)), a, l, r);
        }
    }
    // 98 Validate Binary Search Tree: every key against every key below it on each side
    static boolean bst98(Layer2.TreeNode t) {
        if (t == null) return true;
        for (int v : in(t.left)) if (v >= t.val) return false;
        for (int v : in(t.right)) if (v <= t.val) return false;
        return bst98(t.left) && bst98(t.right);
    }
    static void p98() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = t % 3 == 0 ? rbstN(ri(1, 10), -20, 20) : rtree(ri(1, 8), t % 2 == 0 ? -3 : -100, t % 2 == 0 ? 3 : 100);
            if (t % 3 == 0 && t % 2 == 0) { List<Layer2.TreeNode> ns = nodes(r); ns.get(ri(0, ns.size() - 1)).val += ri(-3, 3); }
            same(bst98(r), Layer4Problems.lc98ValidateBinarySearchTree(copyTree(r)), levels(r));
        }
        same(true, Layer4Problems.lc98ValidateBinarySearchTree(fromLevels(Integer.MAX_VALUE)), "[max]");
        same(true, Layer4Problems.lc98ValidateBinarySearchTree(fromLevels(Integer.MIN_VALUE, null, Integer.MAX_VALUE)), "[min,null,max]");
        same(false, Layer4Problems.lc98ValidateBinarySearchTree(fromLevels(1, 1)), "[1,1]");
    }
    // 101 Symmetric Tree: compare the tree with a built mirror copy
    static void p101() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r;
            if (t % 2 == 0) { Layer2.TreeNode h = rtree(ri(0, 5), 1, 3); r = new Layer2.TreeNode(ri(1, 3), h, mirror(h)); if (t % 4 == 0 && h != null) { List<Layer2.TreeNode> ns = nodes(r); ns.get(ri(0, ns.size() - 1)).val = ri(1, 3); } }
            else r = rtree(ri(1, 7), 1, 2);
            same(sameTree(r, mirror(r)), Layer4Problems.lc101SymmetricTree(copyTree(r)), levels(r));
        }
    }
    // 105 Construct Binary Tree from Preorder and Inorder: rebuild a random tree of distinct values from its walks
    static void p105() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtreeDistinct(ri(1, 15));
            Layer2.TreeNode g = Layer4Problems.lc105ConstructBinaryTreeFromPreorderAndInorderTraversal(arr(pre(r)), arr(in(r)));
            check(sameTree(r, g), "input", levels(r), "got", levels(g));
        }
    }
    // 106 Construct Binary Tree from Inorder and Postorder: the same with the postorder walk
    static void p106() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtreeDistinct(ri(1, 15));
            Layer2.TreeNode g = Layer4Problems.lc106ConstructBinaryTreeFromInorderAndPostorderTraversal(arr(in(r)), arr(post(r)));
            check(sameTree(r, g), "input", levels(r), "got", levels(g));
        }
    }
    // 108 Convert Sorted Array to BST: the inorder walk gives the row back and every node is balanced
    static boolean balanced108(Layer2.TreeNode t) { return t == null || (Math.abs(height(t.left) - height(t.right)) <= 1 && balanced108(t.left) && balanced108(t.right)); }
    static void p108() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(1, 30), -100, 100); Arrays.sort(a);
            Layer2.TreeNode g = Layer4Problems.lc108ConvertSortedArrayToBinarySearchTree(copy(a));
            check(list(a).equals(in(g)) && balanced108(g), "input", a, "got", levels(g));
        }
    }
    // 112 Path Sum: list every root-to-leaf sum
    static void sums112(Layer2.TreeNode t, long acc, Set<Long> out) { if (t == null) return; acc += t.val; if (t.left == null && t.right == null) out.add(acc); sums112(t.left, acc, out); sums112(t.right, acc, out); }
    static void p112() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 10), -5, 5); Set<Long> s = new HashSet<>(); sums112(r, 0, s);
            int target = t % 2 == 0 && !s.isEmpty() ? (int) (long) new ArrayList<>(s).get(ri(0, s.size() - 1)) : ri(-10, 10);
            same(s.contains((long) target), Layer4Problems.lc112PathSum(copyTree(r), target), levels(r), target);
        }
        same(false, Layer4Problems.lc112PathSum(null, 0), "empty", 0);
    }
    // 114 Flatten Binary Tree to Linked List: the chain must be the preorder walk
    static void p114() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 12), -9, 9);
            same(pre(r), Layer4Problems.lc114FlattenBinaryTreeToLinkedList(copyTree(r)), levels(r));
        }
    }
    // 121 Best Time to Buy and Sell Stock: every buy day with every later sell day
    static void p121() {
        for (int t = 0; t < 400; t++) {
            int[] p = ia(ri(1, 20), 0, t % 2 == 0 ? 10 : 10000); long b = 0;
            for (int i = 0; i < p.length; i++) for (int j = i + 1; j < p.length; j++) b = Math.max(b, p[j] - p[i]);
            same(b, Layer4Problems.lc121BestTimeToBuyAndSellStock(copy(p)), p);
        }
    }
    // 131 Palindrome Partitioning: every set of cut points, kept when all pieces read the same both ways
    static boolean pal(String s) { return new StringBuilder(s).reverse().toString().equals(s); }
    static void p131() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 10), t % 2 == 0 ? "ab" : "abc");
            List<List<String>> e = new ArrayList<>();
            for (int m = 0; m < (1 << (s.length() - 1)); m++) {
                List<String> parts = new ArrayList<>(); int st = 0; boolean ok = true;
                for (int i = 1; i <= s.length(); i++) if (i == s.length() || (m >> (i - 1) & 1) == 1) { String p = s.substring(st, i); if (!pal(p)) ok = false; parts.add(p); st = i; }
                if (ok) e.add(parts);
            }
            same(sortedStringLists(e, false), sortedStringLists(Layer4Problems.lc131PalindromePartitioning(s), false), s);
        }
    }
    // 137 Single Number II: build a row of triples and one single, shuffled
    static void p137() {
        for (int t = 0; t < 400; t++) {
            int k = ri(0, 6); int[] v = distinct(k + 1, -1000, 1000); if (t % 5 == 0) v[0] = t % 10 == 0 ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            if (t % 5 == 0 && new HashSet<>(list(v)).size() != v.length) continue;
            List<Integer> l = new ArrayList<>(); l.add(v[0]); for (int i = 1; i <= k; i++) { l.add(v[i]); l.add(v[i]); l.add(v[i]); }
            Collections.shuffle(l, rnd); int[] a = arr(l);
            same(v[0], Layer4Problems.lc137SingleNumberII(a.clone()), a);
        }
    }
    // 138 Copy List with Random Pointer: values, next and random places match, and no node is shared
    static void p138() {
        for (int t = 0; t < 300; t++) {
            int n = ri(0, 10); Layer4.RNode[] ns = new Layer4.RNode[n];
            for (int i = 0; i < n; i++) ns[i] = new Layer4.RNode(ri(-5, 5));
            for (int i = 0; i < n; i++) { if (i + 1 < n) ns[i].next = ns[i + 1]; ns[i].random = rb() ? null : ns[ri(0, n - 1)]; }
            Map<Layer4.RNode, Integer> at = new IdentityHashMap<>(); for (int i = 0; i < n; i++) at.put(ns[i], i);
            Layer4.RNode g = Layer4Problems.lc138CopyListWithRandomPointer(n == 0 ? null : ns[0]);
            List<Layer4.RNode> gs = new ArrayList<>(); for (Layer4.RNode p = g; p != null && gs.size() <= n; p = p.next) gs.add(p);
            boolean ok = gs.size() == n;
            Map<Layer4.RNode, Integer> gat = new IdentityHashMap<>(); for (int i = 0; i < gs.size(); i++) gat.put(gs.get(i), i);
            for (int i = 0; ok && i < n; i++) {
                Layer4.RNode c = gs.get(i);
                if (at.containsKey(c) || c.val != ns[i].val) ok = false;
                else if (ns[i].random == null ? c.random != null : !Objects.equals(gat.get(c.random), at.get(ns[i].random))) ok = false;
            }
            for (int i = 0; i < n; i++) { if (ns[i].next != (i + 1 < n ? ns[i + 1] : null)) ok = false; }
            check(ok, "a random list of", n, "nodes was not copied deeply");
        }
    }

    // ==== END PROBLEMS
}
