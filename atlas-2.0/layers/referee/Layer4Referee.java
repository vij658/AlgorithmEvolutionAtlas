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

    // ---- problems 142 to 386 (chunk 2)
    // 142 Linked List Cycle II: build the loop at a known place and expect that very node
    static void p142() {
        for (int t = 0; t < 400; t++) {
            int n = ri(0, 12); int pos = n == 0 ? -1 : ri(-1, n - 1);
            Layer1.ListNode[] ns = new Layer1.ListNode[n]; for (int i = 0; i < n; i++) ns[i] = new Layer1.ListNode(ri(-3, 3));
            for (int i = 0; i + 1 < n; i++) ns[i].next = ns[i + 1]; if (pos >= 0) ns[n - 1].next = ns[pos];
            Layer1.ListNode g = Layer4Problems.lc142LinkedListCycleII(n == 0 ? null : ns[0]);
            check(g == (pos < 0 ? null : ns[pos]), "length", n, "loop at", pos);
        }
    }
    // 143 Reorder List: take from the two ends of an array in turn
    static void p143() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 0, 50); int[] e = new int[a.length];
            for (int i = 0, l = 0, r = a.length - 1; l <= r; ) { e[i++] = a[l++]; if (l <= r) e[i++] = a[r--]; }
            same(e, vals(Layer4Problems.lc143ReorderList(node(a))), a);
        }
    }
    // 144 Binary Tree Preorder Traversal: recursion
    static void p144() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtree(ri(0, 15), -9, 9); same(pre(r), Layer4Problems.lc144BinaryTreePreorderTraversal(copyTree(r)), levels(r)); } }
    // 145 Binary Tree Postorder Traversal: recursion
    static void p145() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtree(ri(0, 15), -9, 9); same(post(r), Layer4Problems.lc145BinaryTreePostorderTraversal(copyTree(r)), levels(r)); } }
    // 146 LRU Cache: a list of keys in use order, the oldest dropped first
    static void p146() {
        for (int t = 0; t < 200; t++) {
            int cap = ri(1, 4); Layer4.LRUCache c = Layer4Problems.lc146LruCache(cap);
            List<Integer> order = new ArrayList<>(); Map<Integer, Integer> val = new HashMap<>(); List<String> ops = new ArrayList<>();
            for (int s = 0; s < 40; s++) {
                int k = ri(0, 6);
                if (rb()) {
                    int e = val.containsKey(k) ? val.get(k) : -1; if (e >= 0) { order.remove((Integer) k); order.add(k); }
                    ops.add("get " + k); int g = c.get(k);
                    if (g != e) { same(e, g, cap, ops); break; } checks++;
                } else {
                    int v = ri(0, 99); ops.add("put " + k + " " + v);
                    if (val.containsKey(k)) order.remove((Integer) k); else if (order.size() == cap) { val.remove(order.remove(0)); }
                    order.add(k); val.put(k, v); c.put(k, v);
                }
            }
        }
    }
    // 148 Sort List: the values sorted
    static void p148() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), -20, 20); same(sorted(a), vals(Layer4Problems.lc148SortList(node(a))), a); } }
    // 151 Reverse Words in a String: split on runs of spaces, join backwards
    static void p151() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 25), "ab  c"); if (s.trim().isEmpty()) s = s + "x";
            List<String> w = new ArrayList<>(); for (String p : s.split(" ")) if (!p.isEmpty()) w.add(p); Collections.reverse(w);
            same(String.join(" ", w), Layer4Problems.lc151ReverseWordsInAString(s), s);
        }
    }
    // 152 Maximum Product Subarray: every stretch multiplied out
    static void p152() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), -4, 4); long b = Long.MIN_VALUE;
            for (int i = 0; i < a.length; i++) { long p = 1; for (int j = i; j < a.length; j++) { p *= a[j]; b = Math.max(b, p); } }
            same(b, Layer4Problems.lc152MaximumProductSubarray(copy(a)), a);
        }
    }
    // 153 Find Minimum in Rotated Sorted Array: the plain minimum
    static void p153() {
        for (int t = 0; t < 400; t++) {
            int[] s = distinct(ri(1, 20), -5000, 5000); Arrays.sort(s); int k = ri(0, s.length - 1); int[] a = new int[s.length];
            for (int i = 0; i < s.length; i++) a[i] = s[(i + k) % s.length];
            same(s[0], Layer4Problems.lc153FindMinimumInRotatedSortedArray(copy(a)), a);
        }
    }
    // 189 Rotate Array: place i moves to (i + k) mod n
    static void p189() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); int k = t % 5 == 0 ? ri(0, 100000) : ri(0, 2 * n); int[] a = ia(n, -9, 9); int[] e = new int[n];
            for (int i = 0; i < n; i++) e[(int) ((i + (long) k) % n)] = a[i];
            same(e, Layer4Problems.lc189RotateArray(copy(a), k), a, k);
        }
    }
    // 199 Binary Tree Right Side View: the last value of each level, by levels
    static void p199() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 15), -9, 9); List<Integer> e = new ArrayList<>(); List<Layer2.TreeNode> lv = new ArrayList<>(); if (r != null) lv.add(r);
            while (!lv.isEmpty()) { e.add(lv.get(lv.size() - 1).val); List<Layer2.TreeNode> nx = new ArrayList<>(); for (Layer2.TreeNode p : lv) { if (p.left != null) nx.add(p.left); if (p.right != null) nx.add(p.right); } lv = nx; }
            same(e, Layer4Problems.lc199BinaryTreeRightSideView(copyTree(r)), levels(r));
        }
    }
    // 202 Happy Number: follow the sums until 1 or a value seen before
    static void p202() {
        for (int t = 0; t < 400; t++) {
            int n = t < 100 ? t + 1 : t % 3 == 0 ? Integer.MAX_VALUE - ri(0, 1000) : ri(1, 1000000);
            Set<Integer> seen = new HashSet<>(); int x = n;
            while (x != 1 && seen.add(x)) { int s = 0; for (char c : String.valueOf(x).toCharArray()) s += (c - '0') * (c - '0'); x = s; }
            same(x == 1, Layer4Problems.lc202HappyNumber(n), n);
        }
    }
    // 215 Kth Largest Element: sort and count from the top
    static void p215() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), -10, 10); int k = ri(1, a.length); same(sorted(a)[a.length - k], Layer4Problems.lc215KthLargestElementInAnArray(copy(a), k), a, k); } }
    // 229 Majority Element II: count each value
    static void p229() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), -2, t % 2 == 0 ? 1 : 4); Map<Integer, Integer> c = new TreeMap<>(); for (int v : a) c.merge(v, 1, Integer::sum);
            List<Integer> e = new ArrayList<>(); for (Map.Entry<Integer, Integer> x : c.entrySet()) if (x.getValue() * 3 > a.length) e.add(x.getKey());
            same(e, Layer4Problems.lc229MajorityElementII(copy(a)), a);
        }
    }
    // 230 Kth Smallest Element in a BST: the inorder walk
    static void p230() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rbstN(ri(1, 15), -50, 50); int k = ri(1, size(r)); same(in(r).get(k - 1), Layer4Problems.lc230KthSmallestElementInABst(copyTree(r), k), levels(r), k); } }
    // 235 and 236 Lowest Common Ancestor: the deepest node whose subtree holds both keys
    static boolean holds(Layer2.TreeNode t, int v) { return t != null && (t.val == v || holds(t.left, v) || holds(t.right, v)); }
    static int lcaRef(Layer2.TreeNode r, int p, int q) { Layer2.TreeNode best = null; for (Layer2.TreeNode x : nodes(r)) if (holds(x, p) && holds(x, q) && (best == null || height(x) < height(best))) best = x; return best.val; }
    static void p235() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rbstN(ri(2, 15), -30, 30); List<Integer> v = in(r); int p = v.get(ri(0, v.size() - 1)), q = v.get(ri(0, v.size() - 1)); if (p == q) { t--; continue; }
            same(lcaRef(r, p, q), Layer4Problems.lc235LowestCommonAncestorOfABinarySearchTree(copyTree(r), p, q), levels(r), p, q);
        }
    }
    static void p236() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtreeDistinct(ri(2, 15)); int n = size(r); int p = ri(1, n), q = ri(1, n); if (p == q) { t--; continue; }
            same(lcaRef(r, p, q), Layer4Problems.lc236LowestCommonAncestorOfABinaryTree(copyTree(r), p, q), levels(r), p, q);
        }
    }
    // 238 Product of Array Except Self: multiply all the others for each place
    static void p238() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 10), -4, 4); int[] e = new int[a.length];
            for (int i = 0; i < a.length; i++) { int p = 1; for (int j = 0; j < a.length; j++) if (j != i) p *= a[j]; e[i] = p; }
            same(e, Layer4Problems.lc238ProductOfArrayExceptSelf(copy(a)), a);
        }
    }
    // 239 Sliding Window Maximum: scan each window
    static void p239() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 20), -10, 10); int k = ri(1, a.length); int[] e = new int[a.length - k + 1];
            for (int i = 0; i + k <= a.length; i++) { int m = Integer.MIN_VALUE; for (int j = i; j < i + k; j++) m = Math.max(m, a[j]); e[i] = m; }
            same(e, Layer4Problems.lc239SlidingWindowMaximum(copy(a), k), a, k);
        }
    }
    // 241 Different Ways to Add Parentheses: every operator taken last, both sides recursively, as an interval table
    static void p241() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6); int[] num = ia(m, 0, 20); char[] op = new char[m - 1]; StringBuilder sb = new StringBuilder().append(num[0]);
            for (int i = 0; i < m - 1; i++) { op[i] = "+-*".charAt(ri(0, 2)); sb.append(op[i]).append(num[i + 1]); }
            List<Integer>[][] w = new List[m][m];
            for (int len = 1; len <= m; len++) for (int i = 0; i + len - 1 < m; i++) {
                int j = i + len - 1; List<Integer> l = new ArrayList<>(); if (len == 1) l.add(num[i]);
                for (int k = i; k < j; k++) for (int x : w[i][k]) for (int y : w[k + 1][j]) l.add(op[k] == '+' ? x + y : op[k] == '-' ? x - y : x * y);
                w[i][j] = l;
            }
            List<Integer> e = new ArrayList<>(w[0][m - 1]); Collections.sort(e);
            same(e, Layer4Problems.lc241DifferentWaysToAddParentheses(sb.toString()), sb.toString());
        }
    }
    // 242 Valid Anagram: sort both texts
    static void p242() { for (int t = 0; t < 400; t++) { String a = rs(ri(1, 10), "abc"), b = t % 2 == 0 ? new String(srt(a)) : rs(ri(1, 10), "abc"); if (t % 4 == 0) { List<Character> l = new ArrayList<>(); for (char c : a.toCharArray()) l.add(c); Collections.shuffle(l, rnd); StringBuilder sb = new StringBuilder(); for (char c : l) sb.append(c); b = sb.toString(); } same(srt(a).equals(srt(b)), Layer4Problems.lc242ValidAnagram(a, b), a, b); } }
    // 264 Ugly Number II: test each number by dividing out 2, 3 and 5
    static void p264() {
        List<Long> u = new ArrayList<>();
        for (long x = 1; u.size() < 1690; x++) { long y = x; for (long d : new long[]{2, 3, 5}) while (y % d == 0) y /= d; if (y == 1) u.add(x); if (u.size() >= 600) break; }
        for (int n = 1; n <= u.size(); n++) same(u.get(n - 1), Layer4Problems.lc264UglyNumberII(n), n);
        same(2123366400L, Layer4Problems.lc264UglyNumberII(1690), 1690);
    }
    // 297 Serialize and Deserialize: the tree read back is the same tree
    static void p297() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 15), t % 2 == 0 ? -1000 : -9, t % 2 == 0 ? 1000 : 9);
            Layer2.TreeNode g = Layer4Problems.lc297SerializeAndDeserializeBinaryTree(copyTree(r));
            check(sameTree(r, g), "input", levels(r), "got", levels(g));
        }
    }
    // 304 Range Sum Query 2D: add up the rectangle cell by cell
    static void p304() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] m = grid(R, C, -100000, 100000); int r1 = ri(0, R - 1), r2 = ri(r1, R - 1), c1 = ri(0, C - 1), c2 = ri(c1, C - 1);
            long s = 0; for (int i = r1; i <= r2; i++) for (int j = c1; j <= c2; j++) s += m[i][j];
            same(s, Layer4Problems.lc304RangeSumQuery2dImmutable(copy(m), r1, c1, r2, c2), m, r1, c1, r2, c2);
        }
    }
    // 307 Range Sum Query - Mutable: a plain array, summed on each query
    static void p307() {
        for (int t = 0; t < 100; t++) {
            int n = ri(1, 12); int[] a = ia(n, -100, 100); Layer4Problems.lc307NumArray o = new Layer4Problems.lc307NumArray(a.clone());
            for (int s = 0; s < 30; s++) {
                if (rb()) { int i = ri(0, n - 1), v = ri(-100, 100); a[i] = v; o.update(i, v); }
                else { int l = ri(0, n - 1), r = ri(l, n - 1); long e = 0; for (int i = l; i <= r; i++) e += a[i]; same(e, o.sumRange(l, r), a, l, r); }
            }
        }
    }
    // 336 Palindrome Pairs: every ordered pair of different places, joined and tested
    static void p336() {
        for (int t = 0; t < 300; t++) {
            Set<String> ws = new LinkedHashSet<>(); int n = ri(1, 8); while (ws.size() < n) ws.add(rs(ri(0, 4), t % 2 == 0 ? "ab" : "abc"));
            String[] w = ws.toArray(new String[0]); List<String> e = new ArrayList<>();
            for (int i = 0; i < w.length; i++) for (int j = 0; j < w.length; j++) if (i != j && pal(w[i] + w[j])) e.add(i + "," + j);
            Collections.sort(e);
            same(e, Layer4Problems.lc336PalindromePairs(copy(w)), (Object) w);
        }
    }
    // 338 Counting Bits: Integer.bitCount
    static void p338() { for (int n : new int[]{0, 1, 2, 5, 16, 100, 1000, 100000}) { int[] e = new int[n + 1]; for (int i = 0; i <= n; i++) e[i] = Integer.bitCount(i); same(e, Layer4Problems.lc338CountingBits(n), n); } }
    // 365 Water and Jug Problem: search every pair of jug levels
    static void p365() {
        for (int t = 0; t < 400; t++) {
            int x = ri(1, 15), y = ri(1, 15), z = ri(0, 32);
            Set<Long> seen = new HashSet<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0}); seen.add(0L); boolean ok = false;
            while (!q.isEmpty()) {
                int[] s = q.poll(); if (s[0] + s[1] == z) { ok = true; break; }
                int a = s[0], b = s[1], ab = Math.min(a, y - b), ba = Math.min(b, x - a);
                int[][] nx = {{x, b}, {a, y}, {0, b}, {a, 0}, {a - ab, b + ab}, {a + ba, b - ba}};
                for (int[] u : nx) if (seen.add((long) u[0] * 100 + u[1])) q.add(u);
            }
            same(ok, Layer4Problems.lc365WaterAndJugProblem(x, y, z), x, y, z);
        }
    }
    // 380 Insert Delete GetRandom: a HashSet for the answers; random picks must be members and reach every member
    static void p380() {
        for (int t = 0; t < 100; t++) {
            Layer4.RandomizedSet o = Layer4Problems.lc380RandomizedSet(t); Set<Integer> s = new HashSet<>();
            for (int k = 0; k < 60; k++) {
                int v = ri(-5, 5);
                if (rnd.nextInt(3) > 0) same(s.add(v), o.insert(v), "insert", v); else same(s.remove(v), o.remove(v), "remove", v);
                if (!s.isEmpty()) { int g = o.getRandom(); check(s.contains(g), "random pick", g, "not in", s); }
            }
            if (!s.isEmpty()) { Map<Integer, Integer> c = new HashMap<>(); for (int k = 0; k < 600 * s.size(); k++) c.merge(o.getRandom(), 1, Integer::sum); boolean fair = c.keySet().equals(s); for (int x : c.values()) if (x < 400 || x > 800) fair = false; check(fair, "picks", c, "set", s); }
        }
    }
    // 386 Lexicographical Numbers: sort 1..n as texts
    static void p386() { for (int n : new int[]{1, 9, 10, 13, 99, 100, 101, 1000, 5000}) { List<String> s = new ArrayList<>(); for (int i = 1; i <= n; i++) s.add(String.valueOf(i)); Collections.sort(s); List<Integer> e = new ArrayList<>(); for (String x : s) e.add(Integer.parseInt(x)); same(e, Layer4Problems.lc386LexicographicalNumbers(n), n); } }

    // ---- problems 387 to 841 (chunk 3)
    // 387 First Unique Character: count each letter over the whole text for every place
    static void p387() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 15), t % 2 == 0 ? "abc" : "abcdefghij"); int e = -1;
            for (int i = 0; i < s.length() && e < 0; i++) { int c = 0; for (int j = 0; j < s.length(); j++) if (s.charAt(j) == s.charAt(i)) c++; if (c == 1) e = i; }
            same(e, Layer4Problems.lc387FirstUniqueCharacterInAString(s), s);
        }
    }
    // 394 Decode String: build a random encoded text together with its expansion
    static String[] gen394(int depth) {
        StringBuilder enc = new StringBuilder(), dec = new StringBuilder(); int parts = ri(1, 3);
        for (int p = 0; p < parts; p++) {
            if (depth > 0 && rb()) { int k = ri(1, 12); String[] in = gen394(depth - 1); enc.append(k).append('[').append(in[0]).append(']'); for (int i = 0; i < k; i++) dec.append(in[1]); }
            else { String w = rs(ri(1, 3), "abxy"); enc.append(w); dec.append(w); }
        }
        return new String[]{enc.toString(), dec.toString()};
    }
    static void p394() { for (int t = 0; t < 400; t++) { String[] x = gen394(ri(0, 3)); if (x[1].length() > 100000) continue; same(x[1], Layer4Problems.lc394DecodeString(x[0]), x[0]); } same("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", Layer4Problems.lc394DecodeString("100[a]"), "100[a]"); }
    // 435 Non-overlapping Intervals: the largest set that can stay, by trying every subset (touching ends do not overlap)
    static boolean fits(int[][] iv, int m) { for (int i = 0; i < iv.length; i++) if ((m >> i & 1) == 1) for (int j = i + 1; j < iv.length; j++) if ((m >> j & 1) == 1 && Math.max(iv[i][0], iv[j][0]) < Math.min(iv[i][1], iv[j][1])) return false; return true; }
    static int[][] intervals(int n, int lo, int hi) { int[][] a = new int[n][]; for (int i = 0; i < n; i++) { int x = ri(lo, hi - 1); a[i] = new int[]{x, ri(x + 1, hi)}; } return a; }
    static void p435() {
        for (int t = 0; t < 300; t++) {
            int[][] iv = intervals(ri(1, 10), -10, 10); int best = 0;
            for (int m = 0; m < (1 << iv.length); m++) if (fits(iv, m)) best = Math.max(best, Integer.bitCount(m));
            same(iv.length - best, Layer4Problems.lc435NonOverlappingIntervals(copy(iv)), (Object) iv);
        }
    }
    // 452 Minimum Number of Arrows: the smallest set of right ends that hits every balloon, by trying every subset
    static void p452() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 9); int[][] b = new int[n][]; for (int i = 0; i < n; i++) { int x = ri(-10, 10); b[i] = new int[]{x, ri(x, 12)}; }
            if (t % 10 == 0) for (int i = 0; i < n; i++) { b[i][0] = rb() ? Integer.MIN_VALUE : b[i][0]; b[i][1] = rb() ? Integer.MAX_VALUE : b[i][1]; }
            int best = n;
            for (int m = 1; m < (1 << n); m++) { if (Integer.bitCount(m) >= best) continue; boolean all = true; for (int[] q : b) { boolean hit = false; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1 && b[i][1] >= q[0] && b[i][1] <= q[1]) hit = true; if (!hit) { all = false; break; } } if (all) best = Integer.bitCount(m); }
            same(best, Layer4Problems.lc452MinimumNumberOfArrowsToBurstBalloons(copy(b)), (Object) b);
        }
    }
    // 454 4Sum II: four loops
    static void p454() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); int[] a = ia(n, -4, 4), b = ia(n, -4, 4), c = ia(n, -4, 4), d = ia(n, -4, 4); long e = 0;
            for (int x : a) for (int y : b) for (int z : c) for (int w : d) if (x + y + z + w == 0) e++;
            same(e, Layer4Problems.lc454FourSumII(copy(a), copy(b), copy(c), copy(d)), a, b, c, d);
        }
    }
    // 456 132 Pattern: every triple of places
    static void p456() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), t % 2 == 0 ? -3 : -1000000000, t % 2 == 0 ? 3 : 1000000000); boolean e = false;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] < a[k] && a[k] < a[j]) e = true;
            same(e, Layer4Problems.lc456OneThreeTwoPattern(copy(a)), a);
        }
    }
    // 462 Minimum Moves II: try every value between the least and the greatest as the meeting value
    static void p462() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), -30, 30); long best = Long.MAX_VALUE;
            for (int v = -30; v <= 30; v++) { long s = 0; for (int x : a) s += Math.abs(x - v); best = Math.min(best, s); }
            same(best, Layer4Problems.lc462MinimumMovesToEqualArrayElementsII(copy(a)), a);
        }
        same(4000000000L, Layer4Problems.lc462MinimumMovesToEqualArrayElementsII(new int[]{-1000000000, 1000000000, 1000000000, -1000000000}), "four extremes");
    }
    // 480 Sliding Window Median: sort each window
    static void p480() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 5 == 0 ? new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE} : ia(ri(1, 15), -10, 10); int k = ri(1, a.length);
            double[] e = new double[a.length - k + 1];
            for (int i = 0; i + k <= a.length; i++) { int[] w = sorted(Arrays.copyOfRange(a, i, i + k)); e[i] = k % 2 == 1 ? w[k / 2] : ((double) w[k / 2 - 1] + (double) w[k / 2]) / 2.0; }
            same(e, Layer4Problems.lc480SlidingWindowMedian(copy(a), k), a, k);
        }
    }
    // 509 Fibonacci Number: add up from the start
    static void p509() { long a = 0, b = 1; for (int n = 0; n <= 90; n++) { same(a, Layer4Problems.lc509FibonacciNumber(n), n); long c = a + b; a = b; b = c; } }
    // 543 Diameter of Binary Tree: the longest shortest path, by a search from every node
    static void p543() {
        for (int t = 0; t < 300; t++) {
            Layer2.TreeNode r = rtree(ri(1, 15), 0, 9); List<Layer2.TreeNode> ns = nodes(r); int n = ns.size();
            Map<Layer2.TreeNode, Integer> at = new IdentityHashMap<>(); for (int i = 0; i < n; i++) at.put(ns.get(i), i);
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (Layer2.TreeNode p : ns) for (Layer2.TreeNode c : new Layer2.TreeNode[]{p.left, p.right}) if (c != null) { adj.get(at.get(p)).add(at.get(c)); adj.get(at.get(c)).add(at.get(p)); }
            int best = 0;
            for (int s = 0; s < n; s++) { int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); while (!q.isEmpty()) { int u = q.poll(); best = Math.max(best, d[u]); for (int v : adj.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } }
            same(best, Layer4Problems.lc543DiameterOfBinaryTree(copyTree(r)), levels(r));
        }
    }
    // 554 Brick Wall: for every inner line position, count the rows whose bricks it cuts through
    static void p554() {
        for (int t = 0; t < 300; t++) {
            int w = ri(2, 12), rows = ri(1, 8); int[][] wall = new int[rows][];
            for (int i = 0; i < rows; i++) { List<Integer> b = new ArrayList<>(); int left = w; while (left > 0) { int x = ri(1, Math.min(left, 4)); b.add(x); left -= x; } wall[i] = arr(b); }
            int best = rows;
            for (int x = 1; x < w; x++) { int cut = 0; for (int[] row : wall) { int s = 0; boolean edge = false; for (int v : row) { s += v; if (s == x) edge = true; } if (!edge) cut++; } best = Math.min(best, cut); }
            same(best, Layer4Problems.lc554BrickWall(copy(wall)), (Object) wall);
        }
    }
    // 572 Subtree of Another Tree: compare the small tree with the subtree under every node
    static void p572() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 12), 1, 2); List<Layer2.TreeNode> ns = nodes(r);
            Layer2.TreeNode s = t % 2 == 0 ? copyTree(ns.get(ri(0, ns.size() - 1))) : rtree(ri(1, 4), 1, 2);
            if (t % 4 == 0) { List<Layer2.TreeNode> sn = nodes(s); sn.get(ri(0, sn.size() - 1)).val = ri(1, 2); }
            boolean e = false; for (Layer2.TreeNode x : ns) if (sameTree(x, s)) e = true;
            same(e, Layer4Problems.lc572SubtreeOfAnotherTree(copyTree(r), copyTree(s)), levels(r), levels(s));
        }
    }
    // 621 Task Scheduler: simulate, each slot running the ready task with the most copies left (or idling)
    static void p621() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), t % 2 == 0 ? "AB" : "ABCDEF"); int n = ri(0, 5);
            int[] left = new int[26], ready = new int[26]; for (char c : s.toCharArray()) left[c - 'A']++;
            long time = 0; int rem = s.length();
            while (rem > 0) { int pick = -1; for (int c = 0; c < 26; c++) if (left[c] > 0 && ready[c] <= time && (pick < 0 || left[c] > left[pick])) pick = c; if (pick >= 0) { left[pick]--; rem--; ready[pick] = (int) time + n + 1; } time++; }
            same(time, Layer4Problems.lc621TaskScheduler(s.toCharArray(), n), s, n);
        }
    }
    // 652 Find Duplicate Subtrees: write every subtree as (value left right) and keep the texts seen twice or more
    static String code652(Layer2.TreeNode t, Map<String, Integer> c) { if (t == null) return "()"; String s = "(" + t.val + code652(t.left, c) + code652(t.right, c) + ")"; c.merge(s, 1, Integer::sum); return s; }
    static void p652() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 15), t % 2 == 0 ? 0 : -1, 1); Map<String, Integer> c = new HashMap<>(); code652(r, c);
            List<String> e = new ArrayList<>(); for (Map.Entry<String, Integer> x : c.entrySet()) if (x.getValue() > 1) e.add(x.getKey()); Collections.sort(e);
            same(e, Layer4Problems.lc652FindDuplicateSubtrees(copyTree(r)), levels(r));
        }
    }
    // 654 Maximum Binary Tree: the plain recursive build at the largest value
    static Layer2.TreeNode max654(int[] a, int l, int r) { if (l > r) return null; int m = l; for (int i = l; i <= r; i++) if (a[i] > a[m]) m = i; return new Layer2.TreeNode(a[m], max654(a, l, m - 1), max654(a, m + 1, r)); }
    static void p654() { for (int t = 0; t < 400; t++) { int[] a = distinct(ri(1, 15), 0, 1000); Layer2.TreeNode g = Layer4Problems.lc654MaximumBinaryTree(copy(a)); Layer2.TreeNode e = max654(a, 0, a.length - 1); check(sameTree(e, g), "input", a, "expected", levels(e), "got", levels(g)); } }
    // 658 Find K Closest Elements: sort by distance, then value, take k, sort
    static void p658() {
        for (int t = 0; t < 400; t++) {
            int[] a = sortedArr(ri(1, 15), -20, 20); int k = ri(1, a.length), x = ri(-25, 25);
            List<Integer> l = list(a); l.sort((p, q) -> Math.abs(p - x) != Math.abs(q - x) ? Integer.compare(Math.abs(p - x), Math.abs(q - x)) : Integer.compare(p, q));
            List<Integer> e = new ArrayList<>(l.subList(0, k)); Collections.sort(e);
            same(e, Layer4Problems.lc658FindKClosestElements(copy(a), k, x), a, k, x);
        }
    }
    // 669 Trim a BST: rebuild by inserting the kept keys in the original preorder (relative structure kept), then its postorder
    static Layer2.TreeNode ins(Layer2.TreeNode t, int v) { if (t == null) return new Layer2.TreeNode(v); if (v < t.val) t.left = ins(t.left, v); else t.right = ins(t.right, v); return t; }
    static void p669() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rbstN(ri(1, 15), 0, 30); int lo = ri(0, 30), hi = ri(lo, 30); Layer2.TreeNode e = null;
            for (int v : pre(r)) if (v >= lo && v <= hi) e = ins(e, v);
            same(post(e), Layer4Problems.lc669TrimABinarySearchTree(copyTree(r), lo, hi), levels(r), lo, hi);
        }
    }
    // 670 Maximum Swap: try every pair of digits
    static void p670() {
        for (int t = 0; t < 400; t++) {
            int num = t % 3 == 0 ? ri(0, 99) : t % 3 == 1 ? ri(0, 99999999) : ri(0, 99) * 1000000 + ri(0, 9);
            char[] d = String.valueOf(num).toCharArray(); long best = num;
            for (int i = 0; i < d.length; i++) for (int j = i + 1; j < d.length; j++) { char[] c = d.clone(); char x = c[i]; c[i] = c[j]; c[j] = x; best = Math.max(best, Long.parseLong(new String(c))); }
            same((int) best, Layer4Problems.lc670MaximumSwap(num), num);
        }
    }
    // 690 Employee Importance: a random tree of employees, add up a search from the id
    static void p690() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] ids = distinct(n, 1, 2000); int[] imp = ia(n, -100, 100); int[] boss = new int[n];
            for (int i = 1; i < n; i++) boss[i] = ri(0, i - 1);
            int[][] emp = new int[n][]; for (int i = 0; i < n; i++) { List<Integer> r = new ArrayList<>(); r.add(ids[i]); r.add(imp[i]); for (int j = 1; j < n; j++) if (boss[j] == i) r.add(ids[j]); emp[i] = arr(r); }
            List<int[]> sh = new ArrayList<>(Arrays.asList(emp)); Collections.shuffle(sh, rnd); int[][] input = sh.toArray(new int[0][]);
            int s = ri(0, n - 1); long e = 0; for (int j = 0; j < n; j++) { int x = j; while (x != s && x != 0) x = boss[x]; if (x == s) e += imp[j]; }
            same(e, Layer4Problems.lc690EmployeeImportance(copy(input), ids[s]), input, ids[s]);
        }
    }
    // 703 Kth Largest in a Stream: keep everything, sort after each add
    static void p703() {
        for (int t = 0; t < 200; t++) {
            int k = ri(1, 5); int[] st = ia(ri(k - 1, 8), -10, 10); Layer4.KthLargestStream o = Layer4Problems.lc703KthLargestElementInAStream(k, copy(st)); List<Integer> all = list(st);
            for (int s = 0; s < 20; s++) { int v = ri(-10, 10); all.add(v); List<Integer> c = new ArrayList<>(all); c.sort(Collections.reverseOrder()); same(c.get(k - 1), o.add(v), st, k, "add", v); }
        }
    }
    // 705 Design HashSet: java.util.HashSet
    static void p705() {
        for (int t = 0; t < 100; t++) {
            Layer4Problems.lc705MyHashSet o = new Layer4Problems.lc705MyHashSet(); Set<Integer> s = new HashSet<>();
            for (int k = 0; k < 80; k++) { int v = t % 2 == 0 ? ri(0, 10) : ri(0, 1000000); int op = ri(0, 2); if (op == 0) { s.add(v); o.add(v); } else if (op == 1) { s.remove(v); o.remove(v); } else same(s.contains(v), o.contains(v), "contains", v); }
        }
    }
    // 735 Asteroid Collision: repeat single crashes of a right mover meeting a left mover until none is left
    static void p735() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 12), 1, 5); for (int i = 0; i < a.length; i++) if (rb()) a[i] = -a[i];
            List<Integer> l = list(a); boolean ch = true;
            while (ch) { ch = false; for (int i = 0; i + 1 < l.size(); i++) if (l.get(i) > 0 && l.get(i + 1) < 0) { int x = l.get(i), y = -l.get(i + 1); if (x > y) l.remove(i + 1); else if (x < y) l.remove(i); else { l.remove(i + 1); l.remove(i); } ch = true; break; } }
            same(l, list(Layer4Problems.lc735AsteroidCollision(copy(a))), a);
        }
    }
    // 739 Daily Temperatures: look ahead from each day
    static void p739() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 20), 30, t % 2 == 0 ? 33 : 100); int[] e = new int[a.length];
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[j] > a[i]) { e[i] = j - i; break; }
            same(e, Layer4Problems.lc739DailyTemperatures(copy(a)), a);
        }
    }
    // 744 Smallest Letter Greater Than Target: scan for the first letter above the target, else the first letter
    static void p744() {
        for (int t = 0; t < 400; t++) {
            char[] l = rs(ri(2, 10), "acegxyz").toCharArray(); Arrays.sort(l); if (l[0] == l[l.length - 1]) { t--; continue; }
            char x = (char) ('a' + ri(0, 25)); char e = l[0]; for (char c : l) if (c > x) { e = c; break; }
            same(e, Layer4Problems.lc744FindSmallestLetterGreaterThanTarget(copy(l), x), new String(l), x);
        }
    }
    // 745 Prefix and Suffix Search: scan the words from the back
    static void p745() {
        for (int t = 0; t < 200; t++) {
            String[] w = rsa(ri(1, 8), 1, 5, "ab"); Layer4.WordFilter o = Layer4Problems.lc745PrefixAndSuffixSearch(copy(w));
            for (int s = 0; s < 15; s++) {
                String p = rs(ri(1, 3), "ab"), q = rs(ri(1, 3), "ab"); int e = -1;
                for (int i = w.length - 1; i >= 0; i--) if (w[i].startsWith(p) && w[i].endsWith(q)) { e = i; break; }
                same(e, o.find(p, q), w, p, q);
            }
        }
    }
    // 767 Reorganize String: possible exactly when no letter fills more than half (rounded up); then any valid answer
    static void p767() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 15), t % 2 == 0 ? "aab" : "abc"); int[] c = new int[26]; int mx = 0; for (char ch : s.toCharArray()) mx = Math.max(mx, ++c[ch - 'a']);
            String g = Layer4Problems.lc767ReorganizeString(s); boolean can = mx <= (s.length() + 1) / 2;
            boolean ok = can ? g != null && srt(g).equals(srt(s)) : "".equals(g);
            if (ok && can) for (int i = 0; i + 1 < g.length(); i++) if (g.charAt(i) == g.charAt(i + 1)) ok = false;
            check(ok, "input", s, "possible", can, "got", g);
        }
    }
    // 787 Cheapest Flights: search every path with at most k stops
    static long best787;
    static void dfs787(List<int[]>[] out, int u, int dst, int left, long cost) { if (u == dst) { best787 = Math.min(best787, cost); return; } if (left < 0) return; for (int[] e : out[u]) dfs787(out, e[1], dst, left - 1, cost + e[2]); }
    static void p787() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6); Set<Long> used = new HashSet<>(); List<int[]> fl = new ArrayList<>();
            for (int i = ri(0, n * (n - 1)); i > 0; i--) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v || !used.add((long) u * 10 + v)) continue; fl.add(new int[]{u, v, ri(1, 50)}); }
            int[][] f = fl.toArray(new int[0][]); int s = ri(0, n - 1), d = ri(0, n - 1); if (s == d) { t--; continue; } int k = ri(0, n - 1);
            List<int[]>[] out = new List[n]; for (int i = 0; i < n; i++) out[i] = new ArrayList<>(); for (int[] e : f) out[e[0]].add(e);
            best787 = Long.MAX_VALUE; dfs787(out, s, d, k, 0);
            same(best787 == Long.MAX_VALUE ? -1L : best787, Layer4Problems.lc787CheapestFlightsWithinKStops(n, copy(f), s, d, k), n, f, s, d, k);
        }
    }
    // 823 Binary Trees With Factors: count trees under each value by recursion over factor pairs
    static long trees823(long v, Set<Long> in, Map<Long, Long> memo) {
        Long m = memo.get(v); if (m != null) return m; long w = 1;
        for (long a : in) if (v % a == 0 && in.contains(v / a)) w = (w + trees823(a, in, memo) * trees823(v / a, in, memo)) % 1_000_000_007L;
        memo.put(v, w); return w;
    }
    static void p823() {
        for (int t = 0; t < 300; t++) {
            int[] a = distinct(ri(1, 10), 2, t % 2 == 0 ? 20 : 200); Set<Long> in = new HashSet<>(); for (int v : a) in.add((long) v); Map<Long, Long> memo = new HashMap<>(); long e = 0;
            for (long v : in) e = (e + trees823(v, in, memo)) % 1_000_000_007L;
            same(e, Layer4Problems.lc823BinaryTreesWithFactors(copy(a)), a);
        }
        int[] pw = new int[30]; for (int i = 0; i < 30; i++) pw[i] = 2 << i; Set<Long> in = new HashSet<>(); for (int v : pw) in.add((long) v); Map<Long, Long> memo = new HashMap<>(); long e = 0; for (long v : in) e = (e + trees823(v, in, memo)) % 1_000_000_007L;
        same(e, Layer4Problems.lc823BinaryTreesWithFactors(pw.clone()), "powers of two from 2 to 2^30");
    }
    // 834 Sum of Distances in Tree: a search from every node
    static void p834() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 15); int[][] e = treeEdges(n); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
            long[] ans = new long[n];
            for (int s = 0; s < n; s++) { int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); while (!q.isEmpty()) { int u = q.poll(); ans[s] += d[u]; for (int v : adj.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } }
            same(ans, Layer4Problems.lc834SumOfDistancesInTree(n, copy(e)), n, e);
        }
    }
    // 841 Keys and Rooms: repeat opening every room whose key is held until nothing changes
    static void p841() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10); List<List<Integer>> rooms = new ArrayList<>(); for (int i = 0; i < n; i++) { List<Integer> k = new ArrayList<>(); for (int j = ri(0, 2); j > 0; j--) k.add(ri(0, n - 1)); rooms.add(k); }
            boolean[] open = new boolean[n]; open[0] = true; boolean ch = true;
            while (ch) { ch = false; for (int i = 0; i < n; i++) if (open[i]) for (int k : rooms.get(i)) if (!open[k]) { open[k] = true; ch = true; } }
            boolean e = true; for (boolean b : open) e &= b;
            same(e, Layer4Problems.lc841KeysAndRooms(rooms), rooms);
        }
    }

    // ---- problems 901 to 324 (chunk 4)
    // 901 Online Stock Span: count back from today
    static void p901() {
        for (int t = 0; t < 200; t++) {
            Layer4.StockSpanner o = Layer4Problems.lc901OnlineStockSpan(); List<Integer> p = new ArrayList<>();
            for (int s = 0; s < 25; s++) { int x = ri(1, t % 2 == 0 ? 5 : 100); p.add(x); int c = 0; for (int i = p.size() - 1; i >= 0 && p.get(i) <= x; i--) c++; same(c, o.next(x), p); }
        }
    }
    // 938 Range Sum of BST: add every key in range
    static void p938() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rbstN(ri(1, 15), 1, 100); int lo = ri(1, 100), hi = ri(lo, 100); long e = 0; for (int v : in(r)) if (v >= lo && v <= hi) e += v; same(e, Layer4Problems.lc938RangeSumOfBst(copyTree(r), lo, hi), levels(r), lo, hi); } }
    // 952 Largest Component by Common Factor: join every pair with a gcd above 1, search the groups
    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static void p952() {
        for (int t = 0; t < 300; t++) {
            int[] a = distinct(ri(1, 14), 1, t % 2 == 0 ? 40 : 2000); int n = a.length; boolean[] seen = new boolean[n]; int best = 0;
            for (int s = 0; s < n; s++) { if (seen[s]) continue; int c = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); seen[s] = true; while (!q.isEmpty()) { int u = q.poll(); c++; for (int v = 0; v < n; v++) if (!seen[v] && gcd(a[u], a[v]) > 1) { seen[v] = true; q.add(v); } } best = Math.max(best, c); }
            same(best, Layer4Problems.lc952LargestComponentSizeByCommonFactor(copy(a)), a);
        }
    }
    // 969 Pancake Sorting: apply the flips and check the row ends sorted, within 10 n flips
    static void p969() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12); int[] a = perm(n); for (int i = 0; i < n; i++) a[i]++;
            List<Integer> f = Layer4Problems.lc969PancakeSorting(copy(a)); int[] b = a.clone(); boolean ok = f != null && f.size() <= 10 * n;
            if (ok) for (int k : f) { if (k < 1 || k > n) { ok = false; break; } for (int i = 0, j = k - 1; i < j; i++, j--) { int x = b[i]; b[i] = b[j]; b[j] = x; } }
            check(ok && Arrays.equals(b, sorted(a)), "input", a, "flips", f);
        }
    }
    // 979 Distribute Coins: each edge carries the surplus of the side below it, counted node by node
    static long sumT(Layer2.TreeNode t) { return t == null ? 0 : t.val + sumT(t.left) + sumT(t.right); }
    static void p979() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12); Layer2.TreeNode r = rtree(n, 0, 0); List<Layer2.TreeNode> ns = nodes(r);
            for (int c = 0; c < n; c++) ns.get(ri(0, n - 1)).val++;
            long e = 0; for (Layer2.TreeNode x : ns) if (x != r) e += Math.abs(sumT(x) - size(x));
            same(e, Layer4Problems.lc979DistributeCoinsInBinaryTree(copyTree(r)), levels(r));
        }
    }
    // 1008 BST from Preorder: insert the values one by one into an empty search tree
    static void p1008() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rbstN(ri(1, 15), 1, 1000); int[] p = arr(pre(r)); Layer2.TreeNode e = null; for (int v : p) e = ins(e, v); Layer2.TreeNode g = Layer4Problems.lc1008ConstructBinarySearchTreeFromPreorderTraversal(p.clone()); check(sameTree(e, g), "input", p, "got", levels(g)); } }
    // 1011 Capacity To Ship: try every capacity upward, loading each day as full as it goes
    static void p1011() {
        for (int t = 0; t < 300; t++) {
            int[] w = ia(ri(1, 12), 1, 20); int d = ri(1, w.length); long cap = 1;
            for (; ; cap++) { int days = 1; long load = 0; boolean ok = true; for (int x : w) { if (x > cap) { ok = false; break; } if (load + x > cap) { days++; load = 0; } load += x; } if (ok && days <= d) break; }
            same(cap, Layer4Problems.lc1011CapacityToShipPackagesWithinDDays(copy(w), d), w, d);
        }
    }
    // 1038 BST to Greater Sum Tree: for each key, the sum of keys at least as large, in key order
    static void p1038() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rbstN(ri(1, 15), 0, 100); List<Integer> v = in(r); List<Integer> e = new ArrayList<>(); for (int x : v) { int s = 0; for (int y : v) if (y >= x) s += y; e.add(s); } same(e, Layer4Problems.lc1038BinarySearchTreeToGreaterSumTree(copyTree(r)), levels(r)); } }
    // 1048 Longest String Chain: longest path where the next word is one letter longer and holds the word as a subsequence
    static boolean pred1048(String a, String b) { if (b.length() != a.length() + 1) return false; int i = 0; for (int j = 0; j < b.length() && i < a.length(); j++) if (a.charAt(i) == b.charAt(j)) i++; return i == a.length(); }
    static int chain1048(String[] w, int i, int[] memo) { if (memo[i] > 0) return memo[i]; int b = 1; for (int j = 0; j < w.length; j++) if (pred1048(w[i], w[j])) b = Math.max(b, 1 + chain1048(w, j, memo)); return memo[i] = b; }
    static void p1048() {
        for (int t = 0; t < 400; t++) {
            Set<String> s = new LinkedHashSet<>(); int n = ri(1, 12); while (s.size() < n) s.add(rs(ri(1, 5), "ab")); String[] w = s.toArray(new String[0]);
            int[] memo = new int[w.length]; int e = 0; for (int i = 0; i < w.length; i++) e = Math.max(e, chain1048(w, i, memo));
            same(e, Layer4Problems.lc1048LongestStringChain(copy(w)), (Object) w);
        }
    }
    // 1109 Corporate Flight Bookings: add each booking seat by seat
    static void p1109() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12); int[][] b = new int[ri(1, 8)][]; long[] e = new long[n];
            for (int i = 0; i < b.length; i++) { int f = ri(1, n), l = ri(f, n), s = ri(1, 10000); b[i] = new int[]{f, l, s}; for (int j = f; j <= l; j++) e[j - 1] += s; }
            same(e, Layer4Problems.lc1109CorporateFlightBookings(copy(b), n), b, n);
        }
    }
    // 1146 Snapshot Array: keep a full copy of the array at every snap
    static void p1146() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 6); Layer4.SnapshotArray o = Layer4Problems.lc1146SnapshotArray(n); int[] cur = new int[n]; List<int[]> snaps = new ArrayList<>();
            for (int s = 0; s < 40; s++) {
                int op = ri(0, 2);
                if (op == 0) { int i = ri(0, n - 1), v = ri(0, 9); cur[i] = v; o.set(i, v); }
                else if (op == 1) { same(snaps.size(), o.snap(), "snap"); snaps.add(cur.clone()); }
                else if (!snaps.isEmpty()) { int id = ri(0, snaps.size() - 1), i = ri(0, n - 1); same(snaps.get(id)[i], o.get(i, id), "get", i, id); }
            }
        }
    }
    // 1310 XOR Queries: xor each stretch directly
    static void p1310() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, 1000000000); int[][] q = new int[ri(1, 8)][]; int[] e = new int[q.length];
            for (int i = 0; i < q.length; i++) { int l = ri(0, a.length - 1), r = ri(l, a.length - 1); q[i] = new int[]{l, r}; for (int j = l; j <= r; j++) e[i] ^= a[j]; }
            same(e, Layer4Problems.lc1310XorQueriesOfASubarray(copy(a), copy(q)), a, q);
        }
    }
    // 1349 Maximum Students Taking Exam: every set of good seats, with no pair side by side or diagonally in front
    static void p1349() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 4), C = ri(1, 4); char[][] g = cgrid(R, C, t % 2 == 0 ? ".#" : "..#");
            List<int[]> ok = new ArrayList<>(); for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (g[i][j] == '.') ok.add(new int[]{i, j});
            int best = 0;
            for (int m = 0; m < (1 << ok.size()); m++) {
                boolean fine = true;
                for (int x = 0; x < ok.size() && fine; x++) if ((m >> x & 1) == 1) for (int y = 0; y < ok.size(); y++) if (y != x && (m >> y & 1) == 1) {
                    int[] a = ok.get(x), b = ok.get(y);
                    if (a[0] == b[0] && Math.abs(a[1] - b[1]) == 1) fine = false;
                    if (a[0] - b[0] == 1 && Math.abs(a[1] - b[1]) == 1) fine = false;
                }
                if (fine) best = Math.max(best, Integer.bitCount(m));
            }
            same((long) best, Layer4Problems.lc1349MaximumStudentsTakingExam(copy(g)), (Object) g);
        }
    }
    // 1392 Longest Happy Prefix: try every length from the longest proper one down
    static void p1392() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 20), t % 2 == 0 ? "a" : t % 3 == 0 ? "ab" : "abc"); String e = "";
            for (int l = s.length() - 1; l > 0; l--) if (s.substring(0, l).equals(s.substring(s.length() - l))) { e = s.substring(0, l); break; }
            same(e, Layer4Problems.lc1392LongestHappyPrefix(s), s);
        }
    }
    // 1448 Count Good Nodes: compare each node with every node on its path from the root
    static int good1448(Layer2.TreeNode t, List<Integer> path) { if (t == null) return 0; boolean g = true; for (int v : path) if (v > t.val) g = false; path.add(t.val); int c = (g ? 1 : 0) + good1448(t.left, path) + good1448(t.right, path); path.remove(path.size() - 1); return c; }
    static void p1448() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtree(ri(1, 15), -5, 5); same(good1448(r, new ArrayList<>()), Layer4Problems.lc1448CountGoodNodesInBinaryTree(copyTree(r)), levels(r)); } }
    // 1489 Critical and Pseudo-Critical Edges: list every spanning tree of least weight
    static void p1489() {
        for (int t = 0; t < 200; t++) {
            int n = ri(2, 5); List<int[]> el = new ArrayList<>(); Set<Long> used = new HashSet<>();
            for (int i = 1; i < n; i++) { int u = ri(0, i - 1); used.add((long) u * 10 + i); el.add(new int[]{u, i, ri(1, 4)}); }
            for (int k = ri(0, 5); k > 0; k--) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; int a = Math.min(u, v), b = Math.max(u, v); if (!used.add((long) a * 10 + b)) continue; el.add(new int[]{a, b, ri(1, 4)}); }
            Collections.shuffle(el, rnd); int[][] e = el.toArray(new int[0][]); int m = e.length;
            int best = Integer.MAX_VALUE; List<Integer> masks = new ArrayList<>();
            for (int mask = 0; mask < (1 << m); mask++) {
                if (Integer.bitCount(mask) != n - 1) continue;
                int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i; int w = 0; boolean tree = true;
                for (int i = 0; i < m && tree; i++) if ((mask >> i & 1) == 1) { int a = e[i][0], b = e[i][1]; while (p[a] != a) a = p[a]; while (p[b] != b) b = p[b]; if (a == b) tree = false; else { p[a] = b; w += e[i][2]; } }
                if (!tree) continue;
                if (w < best) { best = w; masks.clear(); } if (w == best) masks.add(mask);
            }
            List<Integer> crit = new ArrayList<>(), pseudo = new ArrayList<>();
            for (int i = 0; i < m; i++) { int in = 0; for (int mk : masks) if ((mk >> i & 1) == 1) in++; if (in == masks.size()) crit.add(i); else if (in > 0) pseudo.add(i); }
            List<List<Integer>> g = Layer4Problems.lc1489FindCriticalAndPseudoCriticalEdgesInMinimumSpanningTree(n, copy(e));
            boolean ok = g != null && g.size() == 2 && sorted(g.get(0)).equals(crit) && sorted(g.get(1)).equals(pseudo);
            check(ok, "input", n, e, "expected", crit, pseudo, "got", g);
        }
    }
    // 1541 Minimum Insertions to Balance: a 0-1 search over (place, open count, half a closer pair) where each insertion costs 1
    static int ref1541(String s) {
        int n = s.length(), K = n + 3; int[][][] d = new int[n + 1][K + 1][2]; for (int[][] a : d) for (int[] b : a) Arrays.fill(b, Integer.MAX_VALUE);
        ArrayDeque<int[]> q = new ArrayDeque<>(); d[0][0][0] = 0; q.add(new int[]{0, 0, 0});
        while (!q.isEmpty()) {
            int[] c = q.pollFirst(); int i = c[0], k = c[1], h = c[2], dist = d[i][k][h];
            for (int ch = 0; ch < 2; ch++) for (int read = 0; read < 2; read++) {      // ch 0 is '(', 1 is ')'; read 1 takes it from s, read 0 inserts it
                if (read == 1 && (i >= n || (s.charAt(i) == '(') != (ch == 0))) continue;
                int ni = i + read, nk = k, nh = h;
                if (ch == 0) { if (h == 1 || k + 1 > K) continue; nk = k + 1; } else if (h == 0) { if (k == 0) continue; nh = 1; } else { nh = 0; nk = k - 1; }
                int nd = dist + (read == 1 ? 0 : 1);
                if (nd < d[ni][nk][nh]) { d[ni][nk][nh] = nd; if (read == 1) q.addFirst(new int[]{ni, nk, nh}); else q.addLast(new int[]{ni, nk, nh}); }
            }
        }
        return d[n][0][0];
    }
    static void p1541() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 18), t % 3 == 0 ? "(()" : "()"); same(ref1541(s), Layer4Problems.lc1541MinimumInsertionsToBalanceAParenthesesString(s), s); } }
    // 1755 Closest Subsequence Sum: every subset
    static void p1755() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 14), t % 2 == 0 ? -20 : -10000000, t % 2 == 0 ? 20 : 10000000); int goal = t % 2 == 0 ? ri(-100, 100) : ri(-1000000000, 1000000000); long best = Long.MAX_VALUE;
            for (int m = 0; m < (1 << a.length); m++) { long s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; best = Math.min(best, Math.abs(s - goal)); }
            same(best, Layer4Problems.lc1755ClosestSubsequenceSum(copy(a), goal), a, goal);
        }
    }
    // 1830 Minimum Operations to Make String Sorted: the place of the text among its distinct orderings
    static void p1830() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 7), t % 2 == 0 ? "ab" : "abcd"); TreeSet<String> all = new TreeSet<>(); perm1830("", s, all);
            same((long) all.headSet(s).size(), Layer4Problems.lc1830MinimumNumberOfOperationsToMakeStringSorted(s), s);
        }
        same(0L, Layer4Problems.lc1830MinimumNumberOfOperationsToMakeStringSorted("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), "all a");
    }
    static void perm1830(String p, String rest, Set<String> out) { if (rest.isEmpty()) { out.add(p); return; } for (int i = 0; i < rest.length(); i++) perm1830(p + rest.charAt(i), rest.substring(0, i) + rest.substring(i + 1), out); }
    // 2223 Sum of Scores: compare each suffix with the text character by character
    static void p2223() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 25), t % 2 == 0 ? "ab" : "a"); long e = 0;
            for (int i = 0; i < s.length(); i++) { int k = 0; while (i + k < s.length() && s.charAt(k) == s.charAt(i + k)) k++; e += k; }
            same(e, Layer4Problems.lc2223SumOfScoresOfBuiltStrings(s), s);
        }
    }
    // 2273 Removing Anagrams: keep a word unless its sorted letters match the last kept word's
    static void p2273() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 10), 1, 3, "ab"); List<String> e = new ArrayList<>();
            for (String x : w) if (e.isEmpty() || !srt(e.get(e.size() - 1)).equals(srt(x))) e.add(x);
            same(e, Layer4Problems.lc2273FindResultantArrayAfterRemovingAnagrams(copy(w)), (Object) w);
        }
    }
    // 3295 Report Spam Message: count the message words found in the banned list
    static void p3295() {
        for (int t = 0; t < 400; t++) {
            String[] m = rsa(ri(1, 8), 1, 2, "ab"), b = rsa(ri(1, 4), 1, 2, "abc"); Set<String> bs = new HashSet<>(Arrays.asList(b)); int c = 0; for (String x : m) if (bs.contains(x)) c++;
            same(c >= 2, Layer4Problems.lc3295ReportSpamMessage(copy(m), copy(b)), m, b);
        }
    }
    // 3408 Design Task Manager: a plain map of tasks, scanned for the top one on each run
    static void p3408() {
        for (int t = 0; t < 150; t++) {
            Map<Integer, int[]> live = new HashMap<>(); List<List<Integer>> start = new ArrayList<>(); int nextId = 1;
            for (int i = ri(1, 4); i > 0; i--) { int u = ri(1, 3), p = ri(0, 5); start.add(Arrays.asList(u, nextId, p)); live.put(nextId++, new int[]{u, p}); }
            Layer4Problems.lc3408TaskManager o = new Layer4Problems.lc3408TaskManager(start); List<String> ops = new ArrayList<>();
            for (int s = 0; s < 40; s++) {
                int op = ri(0, 3);
                if (op == 0) { int u = ri(1, 3), p = ri(0, 5); live.put(nextId, new int[]{u, p}); o.add(u, nextId, p); ops.add("add " + u + " " + nextId + " " + p); nextId++; }
                else if (op == 1 && !live.isEmpty()) { List<Integer> ks = new ArrayList<>(live.keySet()); int id = ks.get(ri(0, ks.size() - 1)), p = ri(0, 5); live.get(id)[1] = p; o.edit(id, p); ops.add("edit " + id + " " + p); }
                else if (op == 2 && !live.isEmpty()) { List<Integer> ks = new ArrayList<>(live.keySet()); int id = ks.get(ri(0, ks.size() - 1)); live.remove(id); o.rmv(id); ops.add("rmv " + id); }
                else {
                    int best = -1; for (int id : live.keySet()) if (best < 0 || live.get(id)[1] > live.get(best)[1] || (live.get(id)[1] == live.get(best)[1] && id > best)) best = id;
                    int e = best < 0 ? -1 : live.remove(best)[0]; ops.add("execTop"); same(e, o.execTop(), start, ops);
                }
            }
        }
    }
    // 16 3Sum Closest: every triple; the answer must be a triple sum at the least distance
    static void p16() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(3, 12), -50, 50); int target = ri(-150, 150); long bd = Long.MAX_VALUE; Set<Long> sums = new HashSet<>();
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) { long s = a[i] + a[j] + a[k]; sums.add(s); bd = Math.min(bd, Math.abs(s - target)); }
            long g = Layer4Problems.lc16ThreeSumClosest(copy(a), target);
            check(sums.contains(g) && Math.abs(g - target) == bd, "input", a, target, "best distance", bd, "got", g);
        }
    }
    // 24 Swap Nodes in Pairs: swap neighbours in an array
    static void p24() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 15), 0, 100); int[] e = a.clone(); for (int i = 0; i + 1 < e.length; i += 2) { int x = e[i]; e[i] = e[i + 1]; e[i + 1] = x; } same(e, vals(Layer4Problems.lc24SwapNodesInPairs(node(a))), a); } }
    // 113 Path Sum II: list every root-to-leaf path
    static void paths113(Layer2.TreeNode t, List<Integer> cur, List<List<Integer>> out) { if (t == null) return; cur.add(t.val); if (t.left == null && t.right == null) out.add(new ArrayList<>(cur)); paths113(t.left, cur, out); paths113(t.right, cur, out); cur.remove(cur.size() - 1); }
    static void p113() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(0, 12), -3, 3); List<List<Integer>> all = new ArrayList<>(); paths113(r, new ArrayList<>(), all);
            int target = !all.isEmpty() && rb() ? all.get(ri(0, all.size() - 1)).stream().mapToInt(Integer::intValue).sum() : ri(-6, 6);
            List<List<Integer>> e = new ArrayList<>(); for (List<Integer> p : all) if (p.stream().mapToInt(Integer::intValue).sum() == target) e.add(p);
            same(sortedLists(e, false), sortedLists(Layer4Problems.lc113PathSumII(copyTree(r), target), false), levels(r), target);
        }
    }
    // 154 Find Minimum in Rotated Sorted Array II: the plain minimum
    static void p154() {
        for (int t = 0; t < 400; t++) {
            int[] s = sortedArr(ri(1, 15), -3, 3); int k = ri(0, s.length - 1); int[] a = new int[s.length]; for (int i = 0; i < s.length; i++) a[i] = s[(i + k) % s.length];
            same(s[0], Layer4Problems.lc154FindMinimumInRotatedSortedArrayII(copy(a)), a);
        }
    }
    // 209 Minimum Size Subarray Sum: every stretch
    static void p209() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 1, 10); int target = ri(1, 60); int e = 0;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s >= target) { if (e == 0 || j - i + 1 < e) e = j - i + 1; break; } } }
            same(e, Layer4Problems.lc209MinimumSizeSubarraySum(target, copy(a)), target, a);
        }
    }
    // 313 Super Ugly Number: test each number by dividing out the given primes
    static void p313() {
        int[] P = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29};
        for (int t = 0; t < 100; t++) {
            int k = ri(1, 5); int[] pr = new int[k]; List<Integer> pool = new ArrayList<>(list(P)); Collections.shuffle(pool, rnd); for (int i = 0; i < k; i++) pr[i] = pool.get(i); Arrays.sort(pr);
            TreeSet<Long> u = new TreeSet<>(); u.add(1L); ArrayDeque<Long> q = new ArrayDeque<>(); q.add(1L);      // every product of the primes up to a bound, by a search
            while (!q.isEmpty()) { long v = q.poll(); for (int p : pr) { long w = v * p; if (w <= 100000 && u.add(w)) q.add(w); } }
            List<Long> ul = new ArrayList<>(u); int n = ri(1, Math.min(60, ul.size())); long x = ul.get(n - 1);
            same(x, Layer4Problems.lc313SuperUglyNumber(n, copy(pr)), n, pr);
        }
    }
    // 324 Wiggle Sort II: the answer is a reordering that goes strictly low, high, low; inputs are made so one exists
    static void p324() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 14); int[] w = new int[n]; for (int i = 0; i < n; i++) w[i] = i % 2 == 0 ? ri(0, 3) : ri(4, 7);
            for (int i = 1; i < n; i++) if (i % 2 == 1 && w[i] <= w[i - 1]) w[i] = w[i - 1] + 1;
            int[] a = w.clone(); shuffle(a);
            int[] g = Layer4Problems.lc324WiggleSortII(copy(a)); boolean ok = g != null && Arrays.equals(sorted(g), sorted(a));
            for (int i = 1; ok && i < g.length; i++) if (i % 2 == 1 ? g[i] <= g[i - 1] : g[i] >= g[i - 1]) ok = false;
            check(ok, "input", a, "got", g);
        }
    }

    // ---- problems 381 to 1442 (chunk 5)
    // 381 RandomizedCollection: a plain list for the answers; picks must be members and follow the counts
    static void p381() {
        for (int t = 0; t < 100; t++) {
            Layer4Problems.lc381RandomizedCollection o = new Layer4Problems.lc381RandomizedCollection(t); List<Integer> l = new ArrayList<>();
            for (int k = 0; k < 60; k++) {
                int v = ri(-3, 3);
                if (rnd.nextInt(3) > 0) { boolean e = !l.contains(v); l.add(v); same(e, o.insert(v), "insert", v); }
                else same(l.remove((Integer) v), o.remove(v), "remove", v);
                if (!l.isEmpty()) { int g = o.getRandom(); check(l.contains(g), "pick", g, "not in", l); }
            }
            if (!l.isEmpty()) {
                Map<Integer, Integer> want = new HashMap<>(); for (int v : l) want.merge(v, 1, Integer::sum);
                Map<Integer, Integer> c = new HashMap<>(); int N = 400 * l.size(); for (int k = 0; k < N; k++) c.merge(o.getRandom(), 1, Integer::sum);
                boolean fair = c.keySet().equals(want.keySet()); for (int v : want.keySet()) { double exp = 400.0 * want.get(v); if (fair && Math.abs(c.get(v) - exp) > 0.25 * exp + 60) fair = false; }
                check(fair, "picks", c, "counts", want);
            }
        }
    }
    // 409 Longest Palindrome: all pairs of each letter, plus one middle letter if any count is odd
    static void p409() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 20), t % 2 == 0 ? "aAb" : "abcdeABC"); Map<Character, Integer> c = new HashMap<>(); for (char x : s.toCharArray()) c.merge(x, 1, Integer::sum); int e = 0; boolean odd = false; for (int v : c.values()) { e += v / 2 * 2; if (v % 2 == 1) odd = true; } same(e + (odd ? 1 : 0), Layer4Problems.lc409LongestPalindrome(s), s); } }
    // 440 K-th Smallest in Lexicographical Order: sort 1..n as texts
    static void p440() {
        for (int t = 0; t < 120; t++) {
            int n = t < 20 ? t + 1 : ri(1, 3000); List<String> s = new ArrayList<>(); for (int i = 1; i <= n; i++) s.add(String.valueOf(i)); Collections.sort(s);
            for (int r = 0; r < 5; r++) { int k = ri(1, n); same(Integer.parseInt(s.get(k - 1)), Layer4Problems.lc440KThSmallestInLexicographicalOrder(n, k), n, k); }
        }
    }
    // 449 Serialize and Deserialize BST: the tree read back is the same tree
    static void p449() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = t % 10 == 0 ? null : rbstN(ri(1, 15), 0, 10000); Layer2.TreeNode g = Layer4Problems.lc449SerializeAndDeserializeBst(copyTree(r)); check(sameTree(r, g), "input", levels(r), "got", levels(g)); } }
    // 491 Increasing Subsequences: every subset of places, kept once when non-decreasing and at least two long
    static void p491() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), -3, 3); Set<List<Integer>> s = new HashSet<>();
            for (int m = 0; m < (1 << a.length); m++) { if (Integer.bitCount(m) < 2) continue; List<Integer> l = new ArrayList<>(); boolean ok = true; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { if (!l.isEmpty() && a[i] < l.get(l.size() - 1)) ok = false; l.add(a[i]); } if (ok) s.add(l); }
            same(sortedLists(s, false), sortedLists(Layer4Problems.lc491IncreasingSubsequences(copy(a)), false), a);
        }
    }
    // 557 Reverse Words III: reverse each word between single spaces
    static void p557() { for (int t = 0; t < 400; t++) { String[] w = rsa(ri(1, 6), 1, 6, "abcXY'"); StringBuilder e = new StringBuilder(); for (int i = 0; i < w.length; i++) { if (i > 0) e.append(' '); e.append(new StringBuilder(w[i]).reverse()); } String s = String.join(" ", w); same(e.toString(), Layer4Problems.lc557ReverseWordsInAStringIII(s), s); } }
    // 611 Valid Triangle Number: every triple of places, each side shorter than the other two together
    static void p611() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 14), 0, t % 2 == 0 ? 6 : 1000); long e = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if (a[i] + a[j] > a[k] && a[i] + a[k] > a[j] && a[j] + a[k] > a[i]) e++;
            same(e, Layer4Problems.lc611ValidTriangleNumber(copy(a)), a);
        }
    }
    // 879 Profitable Schemes: every subset of crimes
    static void p879() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 10); int n = ri(1, 10), mp = ri(0, 10); int[] g = ia(m, 1, 5), p = ia(m, 0, 5); long e = 0;
            for (int mask = 0; mask < (1 << m); mask++) { int pe = 0, pr = 0; for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) { pe += g[i]; pr += p[i]; } if (pe <= n && pr >= mp) e++; }
            same(e, Layer4Problems.lc879ProfitableSchemes(n, mp, copy(g), copy(p)), n, mp, g, p);
        }
    }
    // 880 Decoded String at Index: build the decoded text when it is short
    static void p880() {
        for (int t = 0; t < 400; t++) {
            StringBuilder s = new StringBuilder(rs(ri(1, 3), "abc")); for (int i = ri(0, 5); i > 0; i--) s.append(rb() ? rs(1, "23456789") : rs(ri(1, 2), "abc"));
            StringBuilder d = new StringBuilder(); boolean big = false;
            for (char c : s.toString().toCharArray()) { if (Character.isDigit(c)) { String x = d.toString(); for (int r = 1; r < c - '0'; r++) d.append(x); } else d.append(c); if (d.length() > 200000) { big = true; break; } }
            if (big) { t--; continue; }
            for (int r = 0; r < 5; r++) { long k = ri(1, d.length()); same(d.charAt((int) k - 1), Layer4Problems.lc880DecodedStringAtIndex(s.toString(), k), s.toString(), k); }
        }
    }
    // 987 Vertical Order Traversal: gather (column, row, value) for every node by recursion and sort
    static void spots987(Layer2.TreeNode t, int c, int r, List<int[]> out) { if (t == null) return; out.add(new int[]{c, r, t.val}); spots987(t.left, c - 1, r + 1, out); spots987(t.right, c + 1, r + 1, out); }
    static void p987() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 15), 0, t % 2 == 0 ? 3 : 1000); List<int[]> sp = new ArrayList<>(); spots987(r, 0, 0, sp);
            sp.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] != b[1] ? a[1] - b[1] : a[2] - b[2]);
            List<List<Integer>> e = new ArrayList<>(); Integer col = null; for (int[] x : sp) { if (col == null || x[0] != col) { e.add(new ArrayList<>()); col = x[0]; } e.get(e.size() - 1).add(x[2]); }
            same(e, Layer4Problems.lc987VerticalOrderTraversalOfABinaryTree(copyTree(r)), levels(r));
        }
    }
    // 995 K Consecutive Bit Flips: each start flipped at most once and order does not matter, so try every set of starts
    static void p995() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12), k = ri(1, n); int[] a = ia(n, 0, 1); int best = -1;
            for (int m = 0; m < (1 << (n - k + 1)); m++) { int[] b = a.clone(); for (int s = 0; s <= n - k; s++) if ((m >> s & 1) == 1) for (int i = s; i < s + k; i++) b[i] ^= 1; boolean all = true; for (int x : b) if (x == 0) all = false; if (all && (best < 0 || Integer.bitCount(m) < best)) best = Integer.bitCount(m); }
            same(best, Layer4Problems.lc995MinimumNumberOfKConsecutiveBitFlips(copy(a), k), a, k);
        }
    }
    // 996 Number of Squareful Arrays: every distinct ordering by recursion, each neighbouring sum tested
    static void p996() {
        for (int t = 0; t < 200; t++) {
            int[] a = t % 3 == 0 ? ia(ri(1, 7), 0, 3) : ia(ri(1, 7), 0, 20); long e = 0;
            for (List<Integer> p : allPerms(a)) { boolean ok = true; for (int i = 1; i < p.size(); i++) { int s = p.get(i - 1) + p.get(i), r = 0; while (r * r < s) r++; if (r * r != s) ok = false; } if (ok) e++; }
            same(e, Layer4Problems.lc996NumberOfSquarefulArrays(copy(a)), a);
        }
    }
    // 998 Maximum Binary Tree II: the maximum tree of the list with the new value added at the end
    static void p998() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(2, 15), 1, 100); int[] b = Arrays.copyOf(a, a.length - 1);
            Layer2.TreeNode e = max654(a, 0, a.length - 1), g = Layer4Problems.lc998MaximumBinaryTreeII(max654(b, 0, b.length - 1), a[a.length - 1]);
            check(sameTree(e, g), "input", b, a[a.length - 1], "expected", levels(e), "got", levels(g));
        }
    }
    // 1010 Pairs of Songs: every pair
    static void p1010() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 20), 1, t % 2 == 0 ? 120 : 500); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((a[i] + a[j]) % 60 == 0) e++; same(e, Layer4Problems.lc1010PairsOfSongsWithTotalDurationsDivisibleBy60(copy(a)), a); } }
    // 1053 Previous Permutation With One Swap: every swap, keep the largest row still below the input
    static int cmpArr(int[] x, int[] y) { for (int i = 0; i < x.length; i++) if (x[i] != y[i]) return Integer.compare(x[i], y[i]); return 0; }
    static void p1053() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 10), 1, t % 2 == 0 ? 3 : 9); int[] best = null;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { int[] b = a.clone(); int x = b[i]; b[i] = b[j]; b[j] = x; if (cmpArr(b, a) < 0 && (best == null || cmpArr(b, best) > 0)) best = b; }
            same(best == null ? a : best, Layer4Problems.lc1053PreviousPermutationWithOneSwap(copy(a)), a);
        }
    }
    // 1110 Delete Nodes And Return Forest: a node is a root when it stays and its parent is gone or absent
    static void roots1110(Layer2.TreeNode t, boolean parentGone, Set<Integer> del, List<Integer> out) { if (t == null) return; boolean d = del.contains(t.val); if (!d && parentGone) out.add(t.val); roots1110(t.left, d, del, out); roots1110(t.right, d, del, out); }
    static void p1110() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtreeDistinct(ri(1, 15)); int n = size(r); int[] del = distinct(ri(0, n), 1, n);
            Set<Integer> ds = new HashSet<>(list(del)); List<Integer> e = new ArrayList<>(); roots1110(r, true, ds, e); Collections.sort(e);
            same(e, Layer4Problems.lc1110DeleteNodesAndReturnForest(copyTree(r), del.clone()), levels(r), del);
        }
    }
    // 1190 Reverse Substrings Between Parentheses: build random nested text, expand it by recursion
    static int at1190;
    static String exp1190(String s) { StringBuilder sb = new StringBuilder(); while (at1190 < s.length()) { char c = s.charAt(at1190++); if (c == '(') sb.append(new StringBuilder(exp1190(s)).reverse()); else if (c == ')') break; else sb.append(c); } return sb.toString(); }
    static String gen1190(int d) { StringBuilder sb = new StringBuilder(); for (int i = ri(0, 3); i > 0; i--) { if (d > 0 && rb()) sb.append('(').append(gen1190(d - 1)).append(')'); else sb.append(rs(ri(1, 3), "abcd")); } return sb.toString(); }
    static void p1190() { for (int t = 0; t < 400; t++) { String s = gen1190(ri(0, 4)); at1190 = 0; same(exp1190(s), Layer4Problems.lc1190ReverseSubstringsBetweenEachPairOfParentheses(s), s); } }
    // 1208 Get Equal Substrings Within Budget: every stretch
    static void p1208() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15); String s = rs(n, "abcz"), u = rs(n, "abcz"); int c = ri(0, 30), e = 0;
            for (int i = 0; i < n; i++) { int cost = 0; for (int j = i; j < n; j++) { cost += Math.abs(s.charAt(j) - u.charAt(j)); if (cost <= c) e = Math.max(e, j - i + 1); } }
            same(e, Layer4Problems.lc1208GetEqualSubstringsWithinBudget(s, u, c), s, u, c);
        }
    }
    // 1234 Replace the Substring for Balanced String: every stretch, counting the letters outside it
    static void p1234() {
        for (int t = 0; t < 300; t++) {
            int n = 4 * ri(1, 5); String s = rs(n, t % 2 == 0 ? "QWER" : "QQWE"); int e = n;
            for (int i = 0; i <= n; i++) for (int j = i; j <= n; j++) { int[] c = new int[128]; for (int k = 0; k < n; k++) if (k < i || k >= j) c[s.charAt(k)]++; if (c['Q'] <= n / 4 && c['W'] <= n / 4 && c['E'] <= n / 4 && c['R'] <= n / 4) e = Math.min(e, j - i); }
            same(e, Layer4Problems.lc1234ReplaceTheSubstringForBalancedString(s), s);
        }
    }
    // 1283 Smallest Divisor Given a Threshold: try divisors upward
    static void p1283() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 1, t % 2 == 0 ? 50 : 1000000); int th = ri(a.length, a.length + 40); long d = 1;
            for (; ; d++) { long s = 0; for (int x : a) s += (x + d - 1) / d; if (s <= th) break; if (d > 1000000) break; }
            same(d, Layer4Problems.lc1283FindTheSmallestDivisorGivenAThreshold(copy(a), th), a, th);
        }
    }
    // 1300 Sum of Mutated Array: try every cap from 0 to the largest value, the smaller cap on ties
    static void p1300() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 10), 1, 40); int target = ri(1, 400); long bv = -1, bd = Long.MAX_VALUE; int mx = 0; for (int x : a) mx = Math.max(mx, x);
            for (int v = 0; v <= mx; v++) { long s = 0; for (int x : a) s += Math.min(x, v); if (Math.abs(s - target) < bd) { bd = Math.abs(s - target); bv = v; } }
            same(bv, Layer4Problems.lc1300SumOfMutatedArrayClosestToTarget(copy(a), target), a, target);
        }
    }
    // 1314 Matrix Block Sum: add each square cell by cell
    static void p1314() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 7), C = ri(1, 7), k = ri(0, 4); int[][] m = grid(R, C, 1, 100); long[][] e = new long[R][C];
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) for (int x = Math.max(0, i - k); x <= Math.min(R - 1, i + k); x++) for (int y = Math.max(0, j - k); y <= Math.min(C - 1, j + k); y++) e[i][j] += m[x][y];
            same(e, Layer4Problems.lc1314MatrixBlockSum(copy(m), k), m, k);
        }
    }
    // 1334 City With the Smallest Number of Neighbours: relax every edge n times from each city
    static void p1334() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 7); List<int[]> el = new ArrayList<>(); Set<Long> used = new HashSet<>();
            for (int k = ri(1, n * (n - 1) / 2); k > 0; k--) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; int a = Math.min(u, v), b = Math.max(u, v); if (!used.add((long) a * 10 + b)) continue; el.add(new int[]{a, b, ri(1, 10)}); }
            int[][] e = el.toArray(new int[0][]); int th = ri(1, 15); int best = -1, few = Integer.MAX_VALUE;
            for (int s = 0; s < n; s++) {
                long[] d = new long[n]; Arrays.fill(d, Long.MAX_VALUE / 4); d[s] = 0;
                for (int r = 0; r < n; r++) for (int[] x : e) { d[x[1]] = Math.min(d[x[1]], d[x[0]] + x[2]); d[x[0]] = Math.min(d[x[0]], d[x[1]] + x[2]); }
                int c = 0; for (int j = 0; j < n; j++) if (j != s && d[j] <= th) c++;
                if (c <= few) { few = c; best = s; }
            }
            same(best, Layer4Problems.lc1334FindTheCityWithTheSmallestNumberOfNeighborsAtAThresholdDistance(n, copy(e), th), n, e, th);
        }
    }
    // 1346 Check If N and Its Double Exist: every ordered pair of places
    static void p1346() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(2, 10), -10, 10); boolean e = false; for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) if (i != j && a[i] == 2 * a[j]) e = true; same(e, Layer4Problems.lc1346CheckIfNAndItsDoubleExist(copy(a)), a); } }
    // 1347 Steps to Make Two Strings Anagram: remove matching letters one by one, count what is left of t
    static void p1347() { for (int t = 0; t < 400; t++) { int n = ri(1, 12); String s = rs(n, "abc"), u = rs(n, "abcd"); List<Character> l = new ArrayList<>(); for (char c : u.toCharArray()) l.add(c); for (char c : s.toCharArray()) l.remove((Character) c); same((long) l.size(), Layer4Problems.lc1347MinimumNumberOfStepsToMakeTwoStringsAnagram(s, u), s, u); } }
    // 1365 How Many Numbers Are Smaller: compare with every other value
    static void p1365() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(2, 15), 0, t % 2 == 0 ? 5 : 100); int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) for (int x : a) if (x < a[i]) e[i]++; same(e, Layer4Problems.lc1365HowManyNumbersAreSmallerThanTheCurrentNumber(copy(a)), a); } }
    // 1376 Time Needed to Inform All Employees: for each employee, add the inform times of everyone above them
    static void p1376() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12); int[] order = perm(n); int head = order[0]; int[] mg = new int[n]; mg[head] = -1;
            for (int i = 1; i < n; i++) mg[order[i]] = order[ri(0, i - 1)];
            int[] it = new int[n]; for (int i = 0; i < n; i++) { boolean has = false; for (int j = 0; j < n; j++) if (mg[j] == i) has = true; it[i] = has ? ri(1, 20) : 0; }
            long e = 0; for (int i = 0; i < n; i++) { long s = 0; for (int x = mg[i]; x != -1; x = mg[x]) s += it[x]; e = Math.max(e, s); }
            same(e, Layer4Problems.lc1376TimeNeededToInformAllEmployees(n, head, copy(mg), copy(it)), n, head, mg, it);
        }
    }
    // 1400 Construct K Palindrome Strings: enough letters, and no more odd-count letters than k
    static void p1400() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 12), "abcd"); int k = ri(1, 14); int[] c = new int[26]; for (char x : s.toCharArray()) c[x - 'a']++; int odd = 0; for (int v : c) odd += v % 2; same(k <= s.length() && odd <= k, Layer4Problems.lc1400ConstructKPalindromeStrings(s, k), s, k); } }
    // 1438 Longest Subarray With Limited Difference: every stretch
    static void p1438() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 1, 20); int lim = ri(0, 10), e = 0;
            for (int i = 0; i < a.length; i++) { int lo = a[i], hi = a[i]; for (int j = i; j < a.length; j++) { lo = Math.min(lo, a[j]); hi = Math.max(hi, a[j]); if (hi - lo <= lim) e = Math.max(e, j - i + 1); } }
            same(e, Layer4Problems.lc1438LongestContinuousSubarrayWithAbsoluteDiffLessThanOrEqualToLimit(copy(a), lim), a, lim);
        }
    }
    // 1442 Count Triplets of Equal XOR: every i < j <= k
    static void p1442() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 3 : 100); long e = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j; k < a.length; k++) { int x = 0, y = 0; for (int p = i; p < j; p++) x ^= a[p]; for (int p = j; p <= k; p++) y ^= a[p]; if (x == y) e++; }
            same(e, Layer4Problems.lc1442CountTripletsThatCanFormTwoArraysOfEqualXor(copy(a)), a);
        }
    }

    // ---- problems 1475 to 2226 (chunk 6)
    // 1475 Final Prices With a Special Discount: look ahead for the first price at most this one
    static void p1475() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 5 : 1000); int[] e = a.clone(); for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[j] <= a[i]) { e[i] = a[i] - a[j]; break; } same(e, Layer4Problems.lc1475FinalPricesWithASpecialDiscountInAShop(copy(a)), a); } }
    // 1482 Days to Make m Bouquets: try each day, counting full runs of bloomed neighbours
    static void p1482() {
        for (int t = 0; t < 400; t++) {
            int[] b = ia(ri(1, 12), 1, t % 2 == 0 ? 10 : 1000000000); int m = ri(1, 5), k = ri(1, 4); long e = -1;
            if ((long) m * k <= b.length) { TreeSet<Integer> days = new TreeSet<>(list(b)); for (int d : days) { int made = 0, run = 0; for (int x : b) { run = x <= d ? run + 1 : 0; if (run == k) { made++; run = 0; } } if (made >= m) { e = d; break; } } }
            same(e, Layer4Problems.lc1482MinimumNumberOfDaysToMakeMBouquets(copy(b), m, k), b, m, k);
        }
    }
    // 1497 Array Pairs Divisible by k: try every pairing by recursion
    static boolean pair1497(List<Integer> l, int k) { if (l.isEmpty()) return true; int a = l.remove(0); for (int i = 0; i < l.size(); i++) { int b = l.get(i); if (Math.floorMod(a + b, k) == 0) { l.remove(i); boolean ok = pair1497(l, k); l.add(i, b); if (ok) { l.add(0, a); return true; } } } l.add(0, a); return false; }
    static void p1497() { for (int t = 0; t < 400; t++) { int[] a = ia(2 * ri(1, 5), -20, 20); int k = ri(1, 8); same(pair1497(list(a), k), Layer4Problems.lc1497CheckIfArrayPairsAreDivisibleByK(copy(a), k), a, k); } }
    // 1546 Non-Overlapping Subarrays With Sum Target: a table over prefixes, every last stretch tried
    static void p1546() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), -3, 3); int target = ri(-4, 4); int n = a.length; int[] dp = new int[n + 1];
            for (int i = 1; i <= n; i++) { dp[i] = dp[i - 1]; long s = 0; for (int j = i - 1; j >= 0; j--) { s += a[j]; if (s == target) dp[i] = Math.max(dp[i], dp[j] + 1); } }
            same(dp[n], Layer4Problems.lc1546MaximumNumberOfNonOverlappingSubarraysWithSumEqualsTarget(copy(a), target), a, target);
        }
    }
    // 1567 Longest Subarray With Positive Product: every stretch, tracking the sign
    static void p1567() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), -2, 2); int e = 0; for (int i = 0; i < a.length; i++) { int sg = 1; for (int j = i; j < a.length; j++) { sg *= Integer.signum(a[j]); if (sg > 0) e = Math.max(e, j - i + 1); } } same(e, Layer4Problems.lc1567MaximumLengthOfSubarrayWithPositiveProduct(copy(a)), a); } }
    // 1577 Square Equal to Product: every triple of both kinds
    static void p1577() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 1, t % 2 == 0 ? 6 : 100000), b = ia(ri(1, 10), 1, t % 2 == 0 ? 6 : 100000); long e = 0;
            for (int x : a) for (int j = 0; j < b.length; j++) for (int k = j + 1; k < b.length; k++) if ((long) x * x == (long) b[j] * b[k]) e++;
            for (int x : b) for (int j = 0; j < a.length; j++) for (int k = j + 1; k < a.length; k++) if ((long) x * x == (long) a[j] * a[k]) e++;
            same(e, Layer4Problems.lc1577NumberOfWaysWhereSquareOfNumberIsEqualToProductOfTwoNumbers(copy(a), copy(b)), a, b);
        }
    }
    // 1593 Split Into Max Unique Substrings: every set of cut points
    static void p1593() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 12), t % 2 == 0 ? "ab" : "abc"); int e = 0;
            for (int m = 0; m < (1 << (s.length() - 1)); m++) { Set<String> parts = new HashSet<>(); int st = 0, c = 0; boolean ok = true; for (int i = 1; i <= s.length(); i++) if (i == s.length() || (m >> (i - 1) & 1) == 1) { if (!parts.add(s.substring(st, i))) ok = false; c++; st = i; } if (ok) e = Math.max(e, c); }
            same(e, Layer4Problems.lc1593SplitAStringIntoTheMaxNumberOfUniqueSubstrings(s), s);
        }
    }
    // 1636 Sort by Increasing Frequency: count with a loop, sort boxed values with the rule
    static void p1636() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), -5, 5); Integer[] b = new Integer[a.length]; for (int i = 0; i < a.length; i++) b[i] = a[i];
            Arrays.sort(b, (x, y) -> { int fx = 0, fy = 0; for (int v : a) { if (v == x) fx++; if (v == y) fy++; } return fx != fy ? fx - fy : y - x; });
            int[] e = new int[a.length]; for (int i = 0; i < a.length; i++) e[i] = b[i];
            same(e, Layer4Problems.lc1636SortArrayByIncreasingFrequency(copy(a)), a);
        }
    }
    // 1649 Create Sorted Array: count smaller and larger among those already in, by a scan
    static void p1649() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 30), 1, t % 2 == 0 ? 5 : 100000); long e = 0;
            for (int i = 0; i < a.length; i++) { long lt = 0, gt = 0; for (int j = 0; j < i; j++) { if (a[j] < a[i]) lt++; if (a[j] > a[i]) gt++; } e = (e + Math.min(lt, gt)) % 1_000_000_007L; }
            same(e, Layer4Problems.lc1649CreateSortedArrayThroughInstructions(copy(a)), a);
        }
    }
    // 1658 Reduce X to Zero: every count from the left with every count from the right
    static void p1658() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), 1, 10); int x = ri(1, 50); int n = a.length, e = -1;
            for (int i = 0; i <= n; i++) for (int j = 0; i + j <= n; j++) { long s = 0; for (int p = 0; p < i; p++) s += a[p]; for (int p = n - j; p < n; p++) s += a[p]; if (s == x && (e < 0 || i + j < e)) e = i + j; }
            same(e, Layer4Problems.lc1658MinimumOperationsToReduceXToZero(copy(a), x), a, x);
        }
    }
    // 1674 Make Array Complementary: try every pair sum, each pair costing 0, 1 or 2 changes
    static void p1674() {
        for (int t = 0; t < 400; t++) {
            int lim = ri(1, 8); int[] a = ia(2 * ri(1, 6), 1, lim); int n = a.length; long best = Long.MAX_VALUE;
            for (int s = 2; s <= 2 * lim; s++) { long c = 0; for (int i = 0; i < n / 2; i++) { int x = a[i], y = a[n - 1 - i]; if (x + y == s) continue; if ((s - x >= 1 && s - x <= lim) || (s - y >= 1 && s - y <= lim)) c += 1; else c += 2; } best = Math.min(best, c); }
            same(best, Layer4Problems.lc1674MinimumMovesToMakeArrayComplementary(copy(a), lim), a, lim);
        }
    }
    // 1679 Max K-Sum Pairs: the largest matching by recursion
    static int match1679(int[] a, boolean[] used, int i, int k) { while (i < a.length && used[i]) i++; if (i >= a.length) return 0; used[i] = true; int best = match1679(a, used, i + 1, k); for (int j = i + 1; j < a.length; j++) if (!used[j] && a[i] + a[j] == k) { used[j] = true; best = Math.max(best, 1 + match1679(a, used, i + 1, k)); used[j] = false; } used[i] = false; return best; }
    static void p1679() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 6); int k = ri(2, 10); same((long) match1679(a, new boolean[a.length], 0, k), Layer4Problems.lc1679MaxNumberOfKSumPairs(copy(a), k), a, k); } }
    // 1711 Count Good Meals: every pair, tested for a single set bit
    static void p1711() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 0, t % 2 == 0 ? 8 : 1 << 20); if (t % 7 == 0) a[0] = 1 << 20; long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { int s = a[i] + a[j]; if (s > 0 && (s & (s - 1)) == 0) e++; } same(e, Layer4Problems.lc1711CountGoodMeals(copy(a)), a); } }
    // 1723 Minimum Time to Finish All Jobs: every assignment of jobs to workers
    static void p1723() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 7), k = ri(1, Math.min(n, 4)); int[] j = ia(n, 1, 20); long best = Long.MAX_VALUE; int total = 1; for (int i = 0; i < n; i++) total *= k;
            for (int c = 0; c < total; c++) { long[] w = new long[k]; int x = c; for (int i = 0; i < n; i++) { w[x % k] += j[i]; x /= k; } long m = 0; for (long v : w) m = Math.max(m, v); best = Math.min(best, m); }
            same(best, Layer4Problems.lc1723FindMinimumTimeToFinishAllJobs(copy(j), k), j, k);
        }
    }
    // 1760 Minimum Limit of Balls: try caps upward, splits needed per bag counted by repeated subtraction
    static void p1760() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 8), 1, 40); int ops = ri(1, 20); long cap = 1;
            for (; ; cap++) { long need = 0; for (int x : a) { long left = x; while (left > cap) { left -= cap; need++; } } if (need <= ops) break; }
            same(cap, Layer4Problems.lc1760MinimumLimitOfBallsInABag(copy(a), ops), a, ops);
        }
    }
    // 1833 Maximum Ice Cream Bars: every subset that fits the coins
    static void p1833() { for (int t = 0; t < 300; t++) { int[] c = ia(ri(1, 12), 1, 20); int coins = ri(1, 80), e = 0; for (int m = 0; m < (1 << c.length); m++) { long s = 0; for (int i = 0; i < c.length; i++) if ((m >> i & 1) == 1) s += c[i]; if (s <= coins) e = Math.max(e, Integer.bitCount(m)); } same(e, Layer4Problems.lc1833MaximumIceCreamBars(copy(c), coins), c, coins); } }
    // 1865 Finding Pairs With a Certain Sum: count every pair on each query
    static void p1865() {
        for (int t = 0; t < 150; t++) {
            int[] a = ia(ri(1, 8), 1, 10), b = ia(ri(1, 8), 1, 10); Layer4Problems.lc1865FindSumPairs o = new Layer4Problems.lc1865FindSumPairs(a.clone(), b.clone());
            for (int s = 0; s < 25; s++) { if (rb()) { int i = ri(0, b.length - 1), v = ri(1, 5); b[i] += v; o.add(i, v); } else { int tot = ri(2, 30); long e = 0; for (int x : a) for (int y : b) if (x + y == tot) e++; same(e, o.count(tot), a, b, tot); } }
        }
    }
    // 1870 Minimum Speed to Arrive on Time: try speeds upward with exact whole-number arithmetic in hundredths of an hour
    static void p1870() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); int[] d = ia(n, 1, 30); int cents = ri(1, 100 * (n + 2)); double hour = cents / 100.0; long e = -1;
            for (long s = 1; s <= 5000; s++) { long whole = 0; for (int i = 0; i + 1 < n; i++) whole += (d[i] + s - 1) / s; if (100 * (whole * s + d[n - 1]) <= (long) cents * s) { e = s; break; } }
            same(e, Layer4Problems.lc1870MinimumSpeedToArriveOnTime(copy(d), hour), d, hour);
        }
    }
    // 1886 Matrix Obtained By Rotation: compare the target with the four turns built by index
    static void p1886() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 4); int[][] m = grid(n, n, 0, 1), g = m; int[][] target = grid(n, n, 0, 1); boolean e = false;
            if (rb()) { target = m; for (int r = ri(0, 3); r > 0; r--) { int[][] x = new int[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) x[j][n - 1 - i] = target[i][j]; target = x; } }
            for (int r = 0; r < 4; r++) { if (Arrays.deepEquals(g, target)) e = true; int[][] x = new int[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) x[j][n - 1 - i] = g[i][j]; g = x; }
            same(e, Layer4Problems.lc1886DetermineWhetherMatrixCanBeObtainedByRotation(copy(m), copy(target)), m, target);
        }
    }
    // 1954 Minimum Garden Perimeter: count the apples cell by cell for small plots; the closed sum checked step by step for large needs
    static void p1954() {
        long[] apples = new long[41];
        for (int k = 1; k <= 40; k++) { long s = 0; for (int x = -k; x <= k; x++) for (int y = -k; y <= k; y++) s += Math.abs(x) + Math.abs(y); apples[k] = s; }
        for (int t = 0; t < 300; t++) { long need = t < 100 ? t + 1 : rl(1, apples[40]); int k = 1; while (apples[k] < need) k++; same(8L * k, Layer4Problems.lc1954MinimumGardenPerimeterToCollectEnoughApples(need), need); }
        for (long need : new long[]{1000000000000000L, 999999999999999L, 123456789012345L}) { long k = 1; while (2 * k * (k + 1) * (2 * k + 1) < need) k++; same(8 * k, Layer4Problems.lc1954MinimumGardenPerimeterToCollectEnoughApples(need), need); }
    }
    // 1968 Not Equal to Average of Neighbours: a reordering with no middle value the mean of its neighbours
    static void p1968() {
        for (int t = 0; t < 400; t++) {
            int[] a = distinct(ri(3, 15), 0, t % 2 == 0 ? 20 : 100000); int[] g = Layer4Problems.lc1968ArrayWithElementsNotEqualToAverageOfNeighbors(copy(a));
            boolean ok = g != null && Arrays.equals(sorted(g), sorted(a)); for (int i = 1; ok && i + 1 < g.length; i++) if (g[i - 1] + g[i + 1] == 2 * g[i]) ok = false;
            check(ok, "input", a, "got", g);
        }
    }
    // 2006 Pairs With Absolute Difference K: every pair
    static void p2006() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, 10); int k = ri(1, 5); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (Math.abs(a[i] - a[j]) == k) e++; same(e, Layer4Problems.lc2006CountNumberOfPairsWithAbsoluteDifferenceK(copy(a), k), a, k); } }
    // 2019 Score of Students: the right value by precedence, every bracketing by an interval table
    static void p2019() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6); int[] d = ia(m, 0, 9); char[] op = new char[m - 1]; StringBuilder sb = new StringBuilder().append(d[0]);
            for (int i = 0; i < m - 1; i++) { op[i] = rb() ? '+' : '*'; sb.append(op[i]).append(d[i + 1]); }
            int right = 0, prod = d[0]; for (int i = 0; i < m - 1; i++) { if (op[i] == '*') prod *= d[i + 1]; else { right += prod; prod = d[i + 1]; } } right += prod;
            Set<Integer>[][] w = new Set[m][m];
            for (int len = 1; len <= m; len++) for (int i = 0; i + len - 1 < m; i++) { int j = i + len - 1; Set<Integer> s = new HashSet<>(); if (len == 1) s.add(d[i]); for (int k = i; k < j; k++) for (int x : w[i][k]) for (int y : w[k + 1][j]) { int v = op[k] == '+' ? x + y : x * y; if (v <= 1000) s.add(v); } w[i][j] = s; }
            List<Integer> pool = new ArrayList<>(w[0][m - 1]); int[] ans = new int[ri(1, 10)];
            for (int i = 0; i < ans.length; i++) ans[i] = rb() ? right : rb() && !pool.isEmpty() ? pool.get(ri(0, pool.size() - 1)) : ri(0, 1000);
            int e = 0; for (int x : ans) e += x == right ? 5 : w[0][m - 1].contains(x) ? 2 : 0;
            same(e, Layer4Problems.lc2019TheScoreOfStudentsSolvingMathExpression(sb.toString(), copy(ans)), sb.toString(), ans);
        }
    }
    // 2033 Uni-Value Grid: try every target from the least to the greatest value in steps of x
    static void p2033() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 4), C = ri(1, 4), x = ri(1, 4); int base = ri(1, 5); int[][] g = new int[R][C];
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) g[i][j] = t % 4 == 0 ? ri(1, 20) : base + x * ri(0, 6);
            int lo = Integer.MAX_VALUE, hi = 0; boolean ok = true; for (int[] r : g) for (int v : r) { lo = Math.min(lo, v); hi = Math.max(hi, v); if ((v - g[0][0]) % x != 0) ok = false; }
            long e = -1; if (ok) { e = Long.MAX_VALUE; for (int v = lo; v <= hi; v += x) { long s = 0; for (int[] r : g) for (int c : r) s += Math.abs(c - v) / x; e = Math.min(e, s); } }
            same(e, Layer4Problems.lc2033MinimumOperationsToMakeAUniValueGrid(copy(g), x), g, x);
        }
    }
    // 2035 Partition Into Two Equal Halves: every subset of exactly half the places
    static void p2035() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 6); int[] a = ia(2 * n, t % 2 == 0 ? -20 : -10000000, t % 2 == 0 ? 20 : 10000000); long tot = 0; for (int v : a) tot += v; long best = Long.MAX_VALUE;
            for (int m = 0; m < (1 << (2 * n)); m++) { if (Integer.bitCount(m) != n) continue; long s = 0; for (int i = 0; i < 2 * n; i++) if ((m >> i & 1) == 1) s += a[i]; best = Math.min(best, Math.abs(tot - 2 * s)); }
            same(best, Layer4Problems.lc2035PartitionArrayIntoTwoArraysToMinimizeSumDifference(copy(a)), a);
        }
    }
    // 2064 Minimized Maximum of Products: try caps upward
    static void p2064() {
        for (int t = 0; t < 400; t++) {
            int[] q = ia(ri(1, 6), 1, 30); int n = ri(q.length, q.length + 10); long cap = 1;
            for (; ; cap++) { long st = 0; for (int x : q) st += (x + cap - 1) / cap; if (st <= n) break; }
            same(cap, Layer4Problems.lc2064MinimizedMaximumOfProductsDistributedToAnyStore(n, copy(q)), n, q);
        }
    }
    // 2074 Reverse Nodes in Even Length Groups: cut the array into groups of growing size, reverse those of even length
    static void p2074() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 25), 0, 99); List<Integer> e = new ArrayList<>(); int i = 0, g = 1;
            while (i < a.length) { List<Integer> grp = new ArrayList<>(); for (int j = i; j < Math.min(a.length, i + g); j++) grp.add(a[j]); if (grp.size() % 2 == 0) Collections.reverse(grp); e.addAll(grp); i += g; g++; }
            same(e, list(vals(Layer4Problems.lc2074ReverseNodesInEvenLengthGroups(node(a)))), a);
        }
    }
    // 2089 Target Indices After Sorting: sort and collect
    static void p2089() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 4 : 100); int x = ri(1, 4); int[] s = sorted(a); List<Integer> e = new ArrayList<>(); for (int i = 0; i < s.length; i++) if (s[i] == x) e.add(i); same(e, Layer4Problems.lc2089FindTargetIndicesAfterSortingArray(copy(a), x), a, x); } }
    // 2141 Maximum Running Time of N Computers: scan every time from the top down; a time works when the batteries, each capped at it, hold n times it
    static void p2141() {
        for (int t = 0; t < 300; t++) {
            int[] b = ia(ri(1, 8), 1, 30); int n = ri(1, b.length); long tot = 0; for (int x : b) tot += x; long e = 0;
            for (long T = tot / n; T >= 0; T--) { long p = 0; for (int x : b) p += Math.min(x, T); if (p >= n * T) { e = T; break; } }
            same(e, Layer4Problems.lc2141MaximumRunningTimeOfNComputers(n, copy(b)), n, b);
        }
    }
    // 2156 Substring With Given Hash Value: hash every window directly
    static long hash2156(String s, int from, int k, long p, long m) { long h = 0, pw = 1; for (int i = 0; i < k; i++) { h = (h + (s.charAt(from + i) - 'a' + 1) * pw) % m; pw = pw * p % m; } return h; }
    static void p2156() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 20), t % 2 == 0 ? "ab" : "abcz"); int k = ri(1, s.length()); int p = ri(1, 1000000000), m = ri(1, 1000000000);
            int at = ri(0, s.length() - k); int hv = (int) hash2156(s, at, k, p, m); String e = null;
            for (int i = 0; i + k <= s.length(); i++) if (hash2156(s, i, k, p, m) == hv) { e = s.substring(i, i + k); break; }
            same(e, Layer4Problems.lc2156FindSubstringWithGivenHashValue(s, p, m, k, hv), s, p, m, k, hv);
        }
    }
    // 2186 Steps to Make Two Strings Anagram II: both lengths less twice the letters they share
    static void p2186() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 12), "abc"), u = rs(ri(1, 12), "abcd"); List<Character> l = new ArrayList<>(); for (char c : u.toCharArray()) l.add(c); int common = 0; for (char c : s.toCharArray()) if (l.remove((Character) c)) common++; same((long) s.length() + u.length() - 2L * common, Layer4Problems.lc2186MinimumNumberOfStepsToMakeTwoStringsAnagramII(s, u), s, u); } }
    // 2187 Minimum Time to Complete Trips: try times upward
    static void p2187() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 6), 1, 10); int tr = ri(1, 40); long T = 1; for (; ; T++) { long c = 0; for (int x : a) c += T / x; if (c >= tr) break; } same(T, Layer4Problems.lc2187MinimumTimeToCompleteTrips(copy(a), tr), a, tr); } }
    // 2226 Maximum Candies to K Children: try shares from the top down
    static void p2226() { for (int t = 0; t < 400; t++) { int[] c = ia(ri(1, 8), 1, 40); long k = rl(1, 60); long e = 0; for (long s = 40; s >= 1; s--) { long kids = 0; for (int x : c) kids += x / s; if (kids >= k) { e = s; break; } } same(e, Layer4Problems.lc2226MaximumCandiesAllocatedToKChildren(copy(c), k), c, k); } }

    // ---- problems 2246 to 3639 (chunk 7)
    // 2246 Longest Path With Different Adjacent Characters: every pair of nodes, the path between them tested
    static void p2246() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[] par = new int[n]; par[0] = -1; for (int i = 1; i < n; i++) par[i] = ri(0, i - 1); String s = rs(n, t % 2 == 0 ? "ab" : "abc"); int best = 1;
            for (int u = 0; u < n; u++) for (int v = 0; v < n; v++) {
                List<Integer> pu = new ArrayList<>(), pv = new ArrayList<>(); for (int x = u; x != -1; x = par[x]) pu.add(x); for (int x = v; x != -1; x = par[x]) pv.add(x);
                int lca = -1; for (int x : pu) if (pv.contains(x)) { lca = x; break; }
                List<Integer> path = new ArrayList<>(); for (int x : pu) { path.add(x); if (x == lca) break; } List<Integer> tail = new ArrayList<>(); for (int x : pv) { if (x == lca) break; tail.add(x); } Collections.reverse(tail); path.addAll(tail);
                boolean ok = true; for (int i = 1; i < path.size(); i++) if (s.charAt(path.get(i)) == s.charAt(path.get(i - 1))) ok = false;
                if (ok) best = Math.max(best, path.size());
            }
            same(best, Layer4Problems.lc2246LongestPathWithDifferentAdjacentCharacters(copy(par), s), par, s);
        }
    }
    // 2368 Reachable Nodes With Restrictions: a search from 0 that never enters a restricted node
    static void p2368() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12); int[][] e = treeEdges(n); int[] res = distinct(ri(1, n - 1), 1, n - 1); Set<Integer> rs = new HashSet<>(list(res));
            boolean[] seen = new boolean[n]; seen[0] = true; boolean ch = true; int c = 1;
            while (ch) { ch = false; for (int[] x : e) for (int d = 0; d < 2; d++) { int a = x[d], b = x[1 - d]; if (seen[a] && !seen[b] && !rs.contains(b)) { seen[b] = true; c++; ch = true; } } }
            same(c, Layer4Problems.lc2368ReachableNodesWithRestrictions(n, copy(e), copy(res)), n, e, res);
        }
    }
    // 2433 Original Array of Prefix Xor: build a random row, its prefix xors, and expect the row back
    static void p2433() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 0, 1000000); int[] p = new int[a.length]; int x = 0; for (int i = 0; i < a.length; i++) { x ^= a[i]; p[i] = x; } same(a, Layer4Problems.lc2433FindTheOriginalArrayOfPrefixXor(p.clone()), p); } }
    // 2441 Largest Positive With Its Negative: every pair
    static void p2441() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), -8, 8); for (int i = 0; i < a.length; i++) if (a[i] == 0) a[i] = 1; long e = -1; for (int x : a) for (int y : a) if (x > 0 && y == -x) e = Math.max(e, x); same(e, Layer4Problems.lc2441LargestPositiveIntegerThatExistsWithItsNegative(copy(a)), a); } }
    // 2448 Minimum Cost to Make Array Equal: try every target from the least to the greatest value
    static void p2448() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10); int[] a = ia(n, 1, 30), c = ia(n, 1, t % 2 == 0 ? 5 : 1000000); long best = Long.MAX_VALUE;
            for (int v = 1; v <= 30; v++) { long s = 0; for (int i = 0; i < n; i++) s += (long) Math.abs(a[i] - v) * c[i]; best = Math.min(best, s); }
            same(best, Layer4Problems.lc2448MinimumCostToMakeArrayEqual(copy(a), copy(c)), a, c);
        }
    }
    // 2508 Add Edges to Make Degrees Even: try no edge, every new edge, and every two new edges
    static void p2508() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 7); boolean[][] has = new boolean[n + 1][n + 1]; List<List<Integer>> el = new ArrayList<>();
            for (int k = ri(1, n * (n - 1) / 2); k > 0; k--) { int u = ri(1, n), v = ri(1, n); if (u == v || has[u][v]) continue; has[u][v] = has[v][u] = true; el.add(Arrays.asList(u, v)); }
            if (el.isEmpty()) { t--; continue; }
            int[] deg = new int[n + 1]; for (List<Integer> x : el) { deg[x.get(0)]++; deg[x.get(1)]++; }
            List<int[]> free = new ArrayList<>(); for (int u = 1; u <= n; u++) for (int v = u + 1; v <= n; v++) if (!has[u][v]) free.add(new int[]{u, v});
            boolean e = even2508(deg, null, null);
            for (int i = 0; i < free.size() && !e; i++) { if (even2508(deg, free.get(i), null)) e = true; for (int j = i + 1; j < free.size() && !e; j++) if (even2508(deg, free.get(i), free.get(j))) e = true; }
            same(e, Layer4Problems.lc2508AddEdgesToMakeDegreesOfAllNodesEven(n, el), n, el);
        }
    }
    static boolean even2508(int[] deg, int[] a, int[] b) { int[] d = deg.clone(); for (int[] x : new int[][]{a, b}) if (x != null) { d[x[0]]++; d[x[1]]++; } for (int v : d) if (v % 2 == 1) return false; return true; }
    // 2517 Maximum Tastiness: every set of k prices
    static void p2517() {
        for (int t = 0; t < 300; t++) {
            int[] p = ia(ri(2, 10), 1, 50); int k = ri(2, p.length); long best = 0;
            for (int m = 0; m < (1 << p.length); m++) { if (Integer.bitCount(m) != k) continue; long g = Long.MAX_VALUE; for (int i = 0; i < p.length; i++) for (int j = i + 1; j < p.length; j++) if ((m >> i & 1) == 1 && (m >> j & 1) == 1) g = Math.min(g, Math.abs(p[i] - p[j])); best = Math.max(best, g); }
            same(best, Layer4Problems.lc2517MaximumTastinessOfCandyBasket(copy(p), k), p, k);
        }
    }
    // 2568 Minimum Impossible OR: every subset's or, then the first positive number missing
    static void p2568() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 10), 1, t % 2 == 0 ? 8 : 40); Set<Integer> ors = new HashSet<>();
            for (int m = 1; m < (1 << a.length); m++) { int o = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) o |= a[i]; ors.add(o); }
            int e = 1; while (ors.contains(e)) e++;
            same(e, Layer4Problems.lc2568MinimumImpossibleOr(copy(a)), a);
        }
    }
    // 2616 Minimize the Maximum Difference of Pairs: every way to choose p disjoint pairs
    static int pairs2616(int[] a, boolean[] used, int p) { if (p == 0) return 0; int best = Integer.MAX_VALUE; int i = 0; while (i < a.length && used[i]) i++; if (i >= a.length) return best; used[i] = true; for (int j = i + 1; j < a.length; j++) if (!used[j]) { used[j] = true; int r = pairs2616(a, used, p - 1); if (r != Integer.MAX_VALUE) best = Math.min(best, Math.max(r, Math.abs(a[i] - a[j]))); used[j] = false; } used[i] = false; if (a.length - countUsed(used) - 1 >= 2 * p) { used[i] = true; int r = pairs2616(a, used, p); used[i] = false; best = Math.min(best, r); } return best; }
    static int countUsed(boolean[] u) { int c = 0; for (boolean b : u) if (b) c++; return c; }
    static void p2616() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 9), 0, 30); int p = ri(0, a.length / 2); same((long) (p == 0 ? 0 : pairs2616(a, new boolean[a.length], p)), Layer4Problems.lc2616MinimizeTheMaximumDifferenceOfPairs(copy(a), p), a, p); } }
    // 2711 Distinct Values on Diagonals: walk each diagonal with a HashSet
    static void p2711() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 1, 4); int[][] e = new int[R][C];
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { Set<Integer> a = new HashSet<>(), b = new HashSet<>(); for (int d = 1; r - d >= 0 && c - d >= 0; d++) a.add(g[r - d][c - d]); for (int d = 1; r + d < R && c + d < C; d++) b.add(g[r + d][c + d]); e[r][c] = Math.abs(a.size() - b.size()); }
            same(e, Layer4Problems.lc2711DifferenceOfNumberOfDistinctValuesOnDiagonals(copy(g)), (Object) g);
        }
    }
    // 2730 Longest Semi-Repetitive Substring: every stretch, counting equal neighbours
    static void p2730() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 15), t % 2 == 0 ? "01" : "0123"); int e = 0; for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) { int c = 0; for (int k = i + 1; k <= j; k++) if (s.charAt(k) == s.charAt(k - 1)) c++; if (c <= 1) e = Math.max(e, j - i + 1); } same(e, Layer4Problems.lc2730FindTheLongestSemiRepetitiveSubstring(s), s); } }
    // 2742 Painting the Walls: every set of paid walls whose time plus count covers all walls
    static void p2742() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] c = ia(n, 1, 100), tm = ia(n, 1, 4); long best = Long.MAX_VALUE;
            for (int m = 1; m < (1 << n); m++) { long cost = 0, cover = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { cost += c[i]; cover += tm[i] + 1; } if (cover >= n) best = Math.min(best, cost); }
            same(best, Layer4Problems.lc2742PaintingTheWalls(copy(c), copy(tm)), c, tm);
        }
    }
    // 2751 Robot Collisions: move every robot half a step at a time and resolve meetings
    static void p2751() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int[] pos = distinct(n, 1, 20), h = ia(n, 1, 6); String dir = rs(n, "LR");
            int[] x = new int[n], hp = h.clone(); for (int i = 0; i < n; i++) x[i] = 2 * pos[i];
            for (int step = 0; step < 100; step++) {
                for (int i = 0; i < n; i++) if (hp[i] > 0) x[i] += dir.charAt(i) == 'R' ? 1 : -1;
                for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j && hp[i] > 0 && hp[j] > 0 && x[i] == x[j]) {
                    if (hp[i] > hp[j]) { hp[j] = 0; hp[i]--; } else if (hp[i] < hp[j]) { hp[i] = 0; hp[j]--; } else { hp[i] = 0; hp[j] = 0; }
                }
            }
            List<Integer> e = new ArrayList<>(); for (int i = 0; i < n; i++) if (hp[i] > 0) e.add(hp[i]);
            same(e, Layer4Problems.lc2751RobotCollisions(copy(pos), copy(h), dir), pos, h, dir);
        }
    }
    // 2785 Sort Vowels: pull the vowels out, sort the characters, put them back in order
    static void p2785() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 20), "aeiouAEIOUbcXZ"); List<Character> v = new ArrayList<>(); for (char c : s.toCharArray()) if ("aeiouAEIOU".indexOf(c) >= 0) v.add(c); Collections.sort(v); StringBuilder e = new StringBuilder(); int j = 0; for (char c : s.toCharArray()) e.append("aeiouAEIOU".indexOf(c) >= 0 ? v.get(j++) : c); same(e.toString(), Layer4Problems.lc2785SortVowelsInAString(s), s); } }
    // 2787 Sum of Powers: recursion over bases, each taken or not
    static long pow2787(int n, int x, int b, Map<Long, Long> memo) {
        if (n == 0) return 1; long p = 1; for (int i = 0; i < x; i++) p *= b; if (p > n) return 0;
        long key = (long) n * 1000 + b; Long m = memo.get(key); if (m != null) return m;
        long r = (pow2787(n, x, b + 1, memo) + pow2787(n - (int) p, x, b + 1, memo)) % 1_000_000_007L; memo.put(key, r); return r;
    }
    static void p2787() { for (int t = 0; t < 300; t++) { int n = ri(1, t % 2 == 0 ? 60 : 150), x = ri(1, 5); same(pow2787(n, x, 1, new HashMap<>()), Layer4Problems.lc2787WaysToExpressAnIntegerAsSumOfPowers(n, x), n, x); } }
    // 2840 Strings Equal With Operations II: a search over every text reachable by swaps an even distance apart
    static void p2840() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7); String a = rs(n, "ab"), b = t % 2 == 0 ? rs(n, "ab") : a; if (t % 4 == 1) { char[] c = b.toCharArray(); for (int k = 0; k < 3; k++) { int i = ri(0, n - 1), j = ri(0, n - 1); if ((j - i) % 2 == 0) { char x = c[i]; c[i] = c[j]; c[j] = x; } } b = new String(c); }
            Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(a); seen.add(a);
            while (!q.isEmpty()) { String s = q.poll(); for (int i = 0; i < n; i++) for (int j = i + 2; j < n; j += 2) { char[] c = s.toCharArray(); char x = c[i]; c[i] = c[j]; c[j] = x; String u = new String(c); if (seen.add(u)) q.add(u); } }
            same(seen.contains(b), Layer4Problems.lc2840CheckIfStringsCanBeMadeEqualWithOperationsII(a, b), a, b);
        }
    }
    // 2857 Pairs of Points With Distance k: every pair
    static void p2857() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12), k = ri(0, 10); List<List<Integer>> pts = new ArrayList<>(); for (int i = 0; i < n; i++) pts.add(Arrays.asList(ri(0, 8), ri(0, 8)));
            long e = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if ((pts.get(i).get(0) ^ pts.get(j).get(0)) + (pts.get(i).get(1) ^ pts.get(j).get(1)) == k) e++;
            same(e, Layer4Problems.lc2857CountPairsOfPointsWithDistanceK(pts, k), pts, k);
        }
    }
    // 2858 Minimum Edge Reversals: from each root, count the edges that point toward the root
    static void p2858() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[][] e = treeEdges(n); for (int[] x : e) if (rb()) { int s = x[0]; x[0] = x[1]; x[1] = s; }
            int[] ans = new int[n];
            for (int r = 0; r < n; r++) { int[] d = new int[n]; Arrays.fill(d, -1); d[r] = 0; boolean ch = true; while (ch) { ch = false; for (int[] x : e) { if (d[x[0]] >= 0 && d[x[1]] < 0) { d[x[1]] = d[x[0]] + 1; ch = true; } if (d[x[1]] >= 0 && d[x[0]] < 0) { d[x[0]] = d[x[1]] + 1; ch = true; } } } for (int[] x : e) if (d[x[1]] < d[x[0]]) ans[r]++; }
            same(ans, Layer4Problems.lc2858MinimumEdgeReversalsSoEveryNodeIsReachable(n, copy(e)), n, e);
        }
    }
    // 2861 Maximum Number of Alloys: for each machine, count alloys upward until the budget runs out
    static void p2861() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 4), k = ri(1, 3), budget = ri(0, 200); List<List<Integer>> comp = new ArrayList<>(); for (int i = 0; i < k; i++) comp.add(list(ia(n, 1, 5)));
            List<Integer> stock = list(ia(n, 0, 30)), cost = list(ia(n, 1, 10)); long best = 0;
            for (List<Integer> c : comp) for (long a = 1; ; a++) { long s = 0; for (int j = 0; j < n; j++) s += Math.max(0, c.get(j) * a - stock.get(j)) * cost.get(j); if (s > budget) break; best = Math.max(best, a); }
            same(best, Layer4Problems.lc2861MaximumNumberOfAlloys(n, k, budget, comp, stock, cost), n, k, budget, comp, stock, cost);
        }
    }
    // 2904 Shortest Beautiful String: every stretch with exactly k ones, shortest then smallest
    static void p2904() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 15), t % 2 == 0 ? "01" : "001"); int k = ri(1, 4); String e = "";
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) { String w = s.substring(i, j); int c = 0; for (char x : w.toCharArray()) if (x == '1') c++; if (c == k && (e.isEmpty() || w.length() < e.length() || (w.length() == e.length() && w.compareTo(e) < 0))) e = w; }
            same(e, Layer4Problems.lc2904ShortestAndLexicographicallySmallestBeautifulString(s, k), s, k);
        }
    }
    // 2913 Distinct Element Sum of Squares I: every stretch with a HashSet
    static void p2913() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 1, 5); long e = 0; for (int i = 0; i < a.length; i++) { Set<Integer> d = new HashSet<>(); for (int j = i; j < a.length; j++) { d.add(a[j]); e += (long) d.size() * d.size(); } } same(e, Layer4Problems.lc2913SubarraysDistinctElementSumOfSquaresI(list(a)), a); } }
    // 2958 Longest Subarray With at Most K Frequency: every stretch
    static void p2958() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 4); int k = ri(1, 3), e = 0; for (int i = 0; i < a.length; i++) { Map<Integer, Integer> c = new HashMap<>(); for (int j = i; j < a.length; j++) { if (c.merge(a[j], 1, Integer::sum) > k) break; e = Math.max(e, j - i + 1); } } same(e, Layer4Problems.lc2958LengthOfLongestSubarrayWithAtMostKFrequency(copy(a), k), a, k); } }
    // 3031 Time to Revert Word II: the first second at which what is left is a start of the word (or nothing is left)
    static void p3031() { for (int t = 0; t < 400; t++) { String w = rs(ri(1, 20), t % 2 == 0 ? "a" : t % 3 == 0 ? "ab" : "abc"); int k = ri(1, w.length()); int e = 1; while (e * k < w.length() && !w.startsWith(w.substring(e * k))) e++; same(e, Layer4Problems.lc3031MinimumTimeToRevertWordToInitialStateII(w, k), w, k); } }
    // 3036 Subarrays That Match a Pattern II: test every start
    static void p3036() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 15), 1, 3); int[] p = ia(ri(1, a.length - 1), -1, 1); int e = 0;
            for (int i = 0; i + p.length < a.length; i++) { boolean ok = true; for (int k = 0; k < p.length; k++) if (Integer.signum(a[i + k + 1] - a[i + k]) != p[k]) ok = false; if (ok) e++; }
            same(e, Layer4Problems.lc3036NumberOfSubarraysThatMatchAPatternII(copy(a), copy(p)), a, p);
        }
    }
    // 3070 Submatrices with Top-Left Element and Sum at most k: add up each box
    static void p3070() { for (int t = 0; t < 300; t++) { int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 0, 10); int k = ri(0, 100), e = 0; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { long s = 0; for (int i = 0; i <= r; i++) for (int j = 0; j <= c; j++) s += g[i][j]; if (s <= k) e++; } same(e, Layer4Problems.lc3070CountSubmatricesWithTopLeftElementAndSumLessThanK(copy(g), k), g, k); } }
    // 3090 Maximum Length Substring With Two Occurrences: every stretch
    static void p3090() { for (int t = 0; t < 400; t++) { String s = rs(ri(2, 15), t % 2 == 0 ? "ab" : "abcd"); int e = 0; for (int i = 0; i < s.length(); i++) { int[] c = new int[26]; for (int j = i; j < s.length(); j++) { if (++c[s.charAt(j) - 'a'] > 2) break; e = Math.max(e, j - i + 1); } } same(e, Layer4Problems.lc3090MaximumLengthSubstringWithTwoOccurrences(s), s); } }
    // 3184 and 3185 Pairs That Form a Complete Day: every pair
    static long days318x(int[] a) { long e = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((a[i] + (long) a[j]) % 24 == 0) e++; return e; }
    static void p3184() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 48 : 1000000000); same(days318x(a), Layer4Problems.lc3184CountPairsThatFormACompleteDayI(copy(a)), a); } }
    static void p3185() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 48 : 1000000000); same(days318x(a), Layer4Problems.lc3185CountPairsThatFormACompleteDayII(copy(a)), a); } }
    // 3224 Minimum Array Changes: try every common gap, each pair costing 0, 1 or 2 changes
    static void p3224() {
        for (int t = 0; t < 400; t++) {
            int k = ri(0, 8); int[] a = ia(2 * ri(1, 5), 0, k); int n = a.length; long best = Long.MAX_VALUE;
            for (int X = 0; X <= k; X++) { long c = 0; for (int i = 0; i < n / 2; i++) { int x = a[i], y = a[n - 1 - i]; if (Math.abs(x - y) == X) continue; boolean one = false; for (int v = 0; v <= k; v++) if (Math.abs(v - x) == X || Math.abs(v - y) == X) one = true; c += one ? 1 : 2; } best = Math.min(best, c); }
            same((int) best, Layer4Problems.lc3224MinimumArrayChangesToMakeDifferencesEqual(copy(a), k), a, k);
        }
    }
    // 3241 Time Taken to Mark All Nodes: from each start, add up the costs along every path
    static void p3241() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[][] e = treeEdges(n); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
            int[] ans = new int[n];
            for (int s = 0; s < n; s++) { long[] tm = new long[n]; Arrays.fill(tm, -1); tm[s] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); while (!q.isEmpty()) { int u = q.poll(); for (int v : adj.get(u)) if (tm[v] < 0) { tm[v] = tm[u] + (v % 2 == 1 ? 1 : 2); q.add(v); } } long m = 0; for (long x : tm) m = Math.max(m, x); ans[s] = (int) m; }
            same(ans, Layer4Problems.lc3241TimeTakenToMarkAllNodes(copy(e)), (Object) e);
        }
    }
    // 3355 Zero Array Transformation I: count the ranges over each place
    static void p3355() { for (int t = 0; t < 400; t++) { int n = ri(1, 10); int[] a = ia(n, 0, 3); int[][] q = new int[ri(1, 6)][]; int[] cover = new int[n]; for (int i = 0; i < q.length; i++) { int l = ri(0, n - 1), r = ri(l, n - 1); q[i] = new int[]{l, r}; for (int j = l; j <= r; j++) cover[j]++; } boolean e = true; for (int i = 0; i < n; i++) if (a[i] > cover[i]) e = false; same(e, Layer4Problems.lc3355ZeroArrayTransformationI(copy(a), copy(q)), a, q); } }
    // 3639 Minimum Time to Activate String: at each time, count the stretches with a star directly
    static void p3639() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] ord = perm(n); long k = rl(1, (long) n * (n + 1) / 2 + (t % 5 == 0 ? 3 : 0)); int e = -1;
            boolean[] star = new boolean[n];
            for (int tm = 0; tm < n; tm++) { star[ord[tm]] = true; long c = 0; for (int i = 0; i < n; i++) { boolean has = false; for (int j = i; j < n; j++) { has |= star[j]; if (has) c++; } } if (c >= k) { e = tm; break; } }
            same(e, Layer4Problems.lc3639MinimumTimeToActivateString(rs(n, "abc"), copy(ord), (int) k), n, ord, k);
        }
    }

    // ---- problems 3719 to 1621 (chunk 8)
    // 3719 Longest Balanced Subarray I: every stretch with two HashSets
    static void p3719() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 6); int e = 0; for (int i = 0; i < a.length; i++) { Set<Integer> ev = new HashSet<>(), od = new HashSet<>(); for (int j = i; j < a.length; j++) { (a[j] % 2 == 0 ? ev : od).add(a[j]); if (ev.size() == od.size()) e = Math.max(e, j - i + 1); } } same(e, Layer4Problems.lc3719LongestBalancedSubarrayI(copy(a)), a); } }
    // 109 Sorted List to BST: the inorder walk gives the list back and every node is balanced
    static void p109() { for (int t = 0; t < 400; t++) { int[] a = distinct(ri(1, 30), -100, 100); Arrays.sort(a); Layer2.TreeNode g = Layer4Problems.lc109ConvertSortedListToBinarySearchTree(node(a)); check(list(a).equals(in(g)) && balanced108(g), "input", a, "got", levels(g)); } }
    // 385 Mini Parser: build a random nested list, write it out, and expect the same structure back
    static Object gen385(int d) { if (d == 0 || rnd.nextInt(3) == 0) return ri(-50, 50); List<Object> l = new ArrayList<>(); for (int i = ri(0, 3); i > 0; i--) l.add(gen385(d - 1)); return l; }
    static String text385(Object o) { if (o instanceof Integer) return o.toString(); StringBuilder sb = new StringBuilder("["); List<?> l = (List<?>) o; for (int i = 0; i < l.size(); i++) { if (i > 0) sb.append(','); sb.append(text385(l.get(i))); } return sb.append(']').toString(); }
    static void p385() { for (int t = 0; t < 400; t++) { Object o = gen385(ri(0, 4)); String s = text385(o); Object g = Layer4Problems.lc385MiniParser(s); check(g != null && text385(g).equals(s) && (o instanceof Integer) == (g instanceof Integer), "input", s, "got", g); } }
    // 556 Next Greater Element III: every ordering of the digits, the smallest above n that fits 32 bits
    static void p556() {
        for (int t = 0; t < 300; t++) {
            int n = t % 3 == 0 ? ri(1, 99) : ri(1, 9999999); int[] d = new int[String.valueOf(n).length()]; for (int i = 0; i < d.length; i++) d[i] = String.valueOf(n).charAt(i) - '0';
            long best = Long.MAX_VALUE; for (List<Integer> p : allPerms(d)) { long v = 0; for (int x : p) v = v * 10 + x; if (v > n && v < best) best = v; }
            same(best == Long.MAX_VALUE || best > Integer.MAX_VALUE ? -1 : (int) best, Layer4Problems.lc556NextGreaterElementIII(n), n);
        }
        same(-1, Layer4Problems.lc556NextGreaterElementIII(1999999999), 1999999999);
        same(2147483647, Layer4Problems.lc556NextGreaterElementIII(2147483476), 2147483476);
        same(-1, Layer4Problems.lc556NextGreaterElementIII(2147483647), 2147483647);
    }
    // 798 Smallest Rotation with Highest Score: score every rotation
    static void p798() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12); int[] a = ia(n, 0, n - 1); int bk = 0, bs = -1;
            for (int k = 0; k < n; k++) { int s = 0; for (int i = 0; i < n; i++) if (a[(i + k) % n] <= i) s++; if (s > bs) { bs = s; bk = k; } }
            same(bk, Layer4Problems.lc798SmallestRotationWithHighestScore(copy(a)), a);
        }
    }
    // 851 Loud and Rich: for each person, search everyone richer by the given pairs, pick the quietest
    static void p851() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[] wealth = perm(n); List<int[]> pr = new ArrayList<>(); Set<Long> used = new HashSet<>();
            for (int k = ri(0, n * 2); k > 0; k--) { int a = ri(0, n - 1), b = ri(0, n - 1); if (wealth[a] <= wealth[b] || !used.add((long) a * 100 + b)) continue; pr.add(new int[]{a, b}); }
            int[][] rich = pr.toArray(new int[0][]); int[] q = perm(n); int[] e = new int[n];
            for (int x = 0; x < n; x++) { boolean[] in = new boolean[n]; in[x] = true; boolean ch = true; while (ch) { ch = false; for (int[] r : rich) if (in[r[1]] && !in[r[0]]) { in[r[0]] = true; ch = true; } } int best = x; for (int y = 0; y < n; y++) if (in[y] && q[y] < q[best]) best = y; e[x] = best; }
            same(e, Layer4Problems.lc851LoudAndRich(copy(rich), copy(q)), rich, q);
        }
    }
    // 865 and 1123 Deepest Nodes: the deepest node whose subtree holds every deepest node
    static int deep865(Layer2.TreeNode r) {
        int H = height(r); Map<Layer2.TreeNode, Integer> dep = new IdentityHashMap<>(); depth865(r, 1, dep); List<Integer> deepest = new ArrayList<>(); for (Map.Entry<Layer2.TreeNode, Integer> e : dep.entrySet()) if (e.getValue() == H) deepest.add(e.getKey().val);
        Layer2.TreeNode best = null; for (Layer2.TreeNode x : nodes(r)) { boolean all = true; for (int v : deepest) if (!holds(x, v)) all = false; if (all && (best == null || dep.get(x) > dep.get(best))) best = x; } return best.val;
    }
    static void depth865(Layer2.TreeNode t, int d, Map<Layer2.TreeNode, Integer> m) { if (t == null) return; m.put(t, d); depth865(t.left, d + 1, m); depth865(t.right, d + 1, m); }
    static void p865() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtreeDistinct(ri(1, 15)); same(deep865(r), Layer4Problems.lc865SmallestSubtreeWithAllTheDeepestNodes(copyTree(r)), levels(r)); } }
    static void p1123() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtreeDistinct(ri(1, 15)); same(deep865(r), Layer4Problems.lc1123LowestCommonAncestorOfDeepestLeaves(copyTree(r)), levels(r)); } }
    // 888 Fair Candy Swap: the pair returned must be one box of each and leave the totals equal
    static void p888() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 8), 1, 20), b = ia(ri(1, 8), 1, 20); long sa = 0, sb = 0; for (int x : a) sa += x; for (int x : b) sb += x; boolean any = false;
            for (int x : a) for (int y : b) if (sa - x + y == sb - y + x) any = true;
            if (!any) { t--; continue; }
            int[] g = Layer4Problems.lc888FairCandySwap(copy(a), copy(b));
            check(g != null && g.length == 2 && list(a).contains(g[0]) && list(b).contains(g[1]) && sa - g[0] + g[1] == sb - g[1] + g[0], "input", a, b, "got", g);
        }
    }
    // 889 Tree from Preorder and Postorder: any tree whose two walks are the given ones
    static void p889() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtreeDistinct(ri(1, 15)); int[] p = arr(pre(r)), q = arr(post(r)); Layer2.TreeNode g = Layer4Problems.lc889ConstructBinaryTreeFromPreorderAndPostorderTraversal(p.clone(), q.clone()); check(pre(g).equals(list(p)) && post(g).equals(list(q)), "input", p, q, "got", levels(g)); } }
    // 956 Tallest Billboard: put each rod on the left, on the right, or aside
    static void p956() {
        for (int t = 0; t < 200; t++) {
            int[] r = ia(ri(1, 9), 1, 20); int n = r.length, total = 1, best = 0; for (int i = 0; i < n; i++) total *= 3;
            for (int c = 0; c < total; c++) { int x = c, a = 0, b = 0; for (int i = 0; i < n; i++) { int s = x % 3; x /= 3; if (s == 1) a += r[i]; else if (s == 2) b += r[i]; } if (a == b) best = Math.max(best, a); }
            same(best, Layer4Problems.lc956TallestBillboard(copy(r)), r);
        }
    }
    // 957 Prison Cells After N Days: run the rule day by day
    static void p957() {
        for (int t = 0; t < 200; t++) {
            int[] c = ia(8, 0, 1); int n = t < 50 ? t : ri(1, 20000); int[] cur = c.clone();
            for (int d = 0; d < n; d++) { int[] nx = new int[8]; for (int i = 1; i < 7; i++) nx[i] = cur[i - 1] == cur[i + 1] ? 1 : 0; cur = nx; }
            same(cur, Layer4Problems.lc957PrisonCellsAfterNDays(copy(c), n), c, n);
        }
    }
    // 1024 Video Stitching: every set of clips, kept when they cover [0, time] without a gap
    static void p1024() {
        for (int t = 0; t < 300; t++) {
            int time = ri(0, 12); int[][] cl = new int[ri(1, 9)][]; for (int i = 0; i < cl.length; i++) { int s = ri(0, 12); cl[i] = new int[]{s, ri(s, 14)}; }
            int best = -1;
            for (int m = 0; m < (1 << cl.length); m++) {
                List<int[]> ch = new ArrayList<>(); for (int i = 0; i < cl.length; i++) if ((m >> i & 1) == 1) ch.add(cl[i]); ch.sort((x, y) -> x[0] - y[0]);
                int reach = 0; boolean gap = false; for (int[] x : ch) { if (x[0] > reach) { gap = true; break; } reach = Math.max(reach, x[1]); }
                if (time == 0 || (!gap && reach >= time)) if (best < 0 || Integer.bitCount(m) < best) best = Integer.bitCount(m);
            }
            same(best, Layer4Problems.lc1024VideoStitching(copy(cl), time), cl, time);
        }
    }
    // 1040 Moving Stones II: search the game itself; each move takes an end stone to a free place where it is no longer an end
    static Map<String, Integer> lo1040, hi1040;
    static int[] game1040(int[] s) {
        String key = Arrays.toString(s); if (lo1040.containsKey(key)) return new int[]{lo1040.get(key), hi1040.get(key)};
        int n = s.length; if (s[n - 1] - s[0] == n - 1) { lo1040.put(key, 0); hi1040.put(key, 0); return new int[]{0, 0}; }
        int lo = Integer.MAX_VALUE, hi = 0; Set<Integer> occ = new HashSet<>(list(s));
        for (int end : new int[]{0, n - 1}) for (int p = s[0]; p <= s[n - 1]; p++) {
            if (occ.contains(p)) continue; int[] nx = s.clone(); nx[end] = p; Arrays.sort(nx); if (nx[0] == p || nx[n - 1] == p) continue;
            int[] r = game1040(nx); lo = Math.min(lo, r[0] + 1); hi = Math.max(hi, r[1] + 1);
        }
        lo1040.put(key, lo); hi1040.put(key, hi); return new int[]{lo, hi};
    }
    static void p1040() { lo1040 = new HashMap<>(); hi1040 = new HashMap<>(); for (int t = 0; t < 300; t++) { int[] s = distinct(ri(3, 5), 1, 13); int[] ss = sorted(s); same(game1040(ss), Layer4Problems.lc1040MovingStonesUntilConsecutiveII(copy(s)), s); } }
    // 1054 Distant Barcodes: a reordering with no equal neighbours (inputs always allow one)
    static void p1054() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 2 : 5); Map<Integer, Integer> c = new HashMap<>(); int mx = 0; for (int v : a) mx = Math.max(mx, c.merge(v, 1, Integer::sum)); if (mx > (a.length + 1) / 2) { t--; continue; }
            int[] g = Layer4Problems.lc1054DistantBarcodes(copy(a)); boolean ok = g != null && Arrays.equals(sorted(g), sorted(a)); for (int i = 1; ok && i < g.length; i++) if (g[i] == g[i - 1]) ok = false;
            check(ok, "input", a, "got", g);
        }
    }
    // 1080 Insufficient Nodes: keep a node when its best root-to-leaf sum through it reaches the limit
    static long best1080(Layer2.TreeNode t, long above) { long s = above + t.val; if (t.left == null && t.right == null) return s; long b = Long.MIN_VALUE; if (t.left != null) b = Math.max(b, best1080(t.left, s)); if (t.right != null) b = Math.max(b, best1080(t.right, s)); return b; }
    static Layer2.TreeNode keep1080(Layer2.TreeNode t, long above, int lim) { if (t == null || best1080(t, above) < lim) return null; return new Layer2.TreeNode(t.val, keep1080(t.left, above + t.val, lim), keep1080(t.right, above + t.val, lim)); }
    static void p1080() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rtree(ri(1, 15), -5, 5); int lim = ri(-8, 8); Layer2.TreeNode e = keep1080(r, 0, lim), g = Layer4Problems.lc1080InsufficientNodesInRootToLeafPaths(copyTree(r), lim); check(sameTree(e, g), "input", levels(r), lim, "expected", levels(e), "got", levels(g)); } }
    // 1139 Largest 1-Bordered Square: every square, its border checked cell by cell
    static void p1139() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 7), C = ri(1, 7); int[][] g = grid(R, C, 0, t % 3 == 0 ? 1 : 3); for (int[] row : g) for (int j = 0; j < row.length; j++) row[j] = row[j] > 0 ? 1 : 0; int best = 0;
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) for (int k = 1; r + k <= R && c + k <= C; k++) { boolean ok = true; for (int i = 0; i < k; i++) if (g[r][c + i] == 0 || g[r + k - 1][c + i] == 0 || g[r + i][c] == 0 || g[r + i][c + k - 1] == 0) ok = false; if (ok) best = Math.max(best, k * k); }
            same(best, Layer4Problems.lc1139Largest1BorderedSquare(copy(g)), (Object) g);
        }
    }
    // 1261 Find Elements in a Contaminated Tree: recover the keys by recursion, answer lookups from a set
    static void keys1261(Layer2.TreeNode t, int v, Set<Integer> out) { if (t == null) return; out.add(v); keys1261(t.left, 2 * v + 1, out); keys1261(t.right, 2 * v + 2, out); }
    static void p1261() {
        for (int t = 0; t < 200; t++) {
            Layer2.TreeNode r = rtree(ri(1, 15), -1, -1); Set<Integer> k = new HashSet<>(); keys1261(r, 0, k); Layer4Problems.lc1261FindElements o = new Layer4Problems.lc1261FindElements(copyTree(r));
            for (int s = 0; s < 20; s++) { int x = ri(0, 40); same(k.contains(x), o.find(x), levels(r), x); }
        }
    }
    // 1298 Maximum Candies from Boxes: repeat opening any held, unlocked, unused box until nothing changes
    static void p1298() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int[] st = ia(n, 0, 1), cand = ia(n, 0, 20); int[][] keys = new int[n][], cont = new int[n][];
            int[] owner = new int[n]; for (int i = 0; i < n; i++) owner[i] = ri(-1, n - 1);
            List<Integer> init = new ArrayList<>(); for (int i = 0; i < n; i++) if (owner[i] == -1 || owner[i] == i) init.add(i);
            for (int i = 0; i < n; i++) { List<Integer> c = new ArrayList<>(); for (int j = 0; j < n; j++) if (owner[j] == i && j != i) c.add(j); cont[i] = arr(c); keys[i] = distinct(ri(0, Math.min(2, n)), 0, n - 1); }
            int[] initial = arr(init); boolean[] have = new boolean[n], open = new boolean[n], used = new boolean[n]; for (int b : initial) have[b] = true; for (int i = 0; i < n; i++) open[i] = st[i] == 1;
            long e = 0; boolean ch = true; while (ch) { ch = false; for (int b = 0; b < n; b++) if (have[b] && open[b] && !used[b]) { used[b] = true; ch = true; e += cand[b]; for (int k : keys[b]) open[k] = true; for (int c : cont[b]) have[c] = true; } }
            same(e, Layer4Problems.lc1298MaximumCandiesYouCanGetFromBoxes(copy(st), copy(cand), copy(keys), copy(cont), copy(initial)), st, cand, keys, cont, initial);
        }
    }
    // 1316 Distinct Echo Substrings: every even piece whose halves match, in a HashSet
    static void p1316() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 20), t % 2 == 0 ? "a" : "ab"); Set<String> e = new HashSet<>(); for (int i = 0; i < s.length(); i++) for (int j = i + 2; j <= s.length(); j += 2) { String w = s.substring(i, j); if (w.substring(0, w.length() / 2).equals(w.substring(w.length() / 2))) e.add(w); } same(e.size(), Layer4Problems.lc1316DistinctEchoSubstrings(s), s); } }
    // 1326 Taps to Water a Garden: every set of taps, kept when their ranges cover [0, n] without a gap
    static void p1326() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[] r = ia(n + 1, 0, 3); int best = -1;
            for (int m = 1; m < (1 << (n + 1)); m++) { if (best >= 0 && Integer.bitCount(m) >= best) continue; List<int[]> iv = new ArrayList<>(); for (int i = 0; i <= n; i++) if ((m >> i & 1) == 1) iv.add(new int[]{i - r[i], i + r[i]}); iv.sort((x, y) -> x[0] - y[0]); int reach = 0; boolean gap = false; for (int[] x : iv) { if (x[0] > reach) { gap = true; break; } reach = Math.max(reach, x[1]); } if (!gap && reach >= n) best = Integer.bitCount(m); }
            same(best, Layer4Problems.lc1326MinimumNumberOfTapsToOpenToWaterAGarden(n, copy(r)), n, r);
        }
    }
    // 1371 Vowels in Even Counts: every piece, counting each vowel
    static void p1371() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 20), t % 2 == 0 ? "aeb" : "aeioubx"); int e = 0; for (int i = 0; i < s.length(); i++) { int[] c = new int[128]; for (int j = i; j < s.length(); j++) { c[s.charAt(j)]++; if (c['a'] % 2 == 0 && c['e'] % 2 == 0 && c['i'] % 2 == 0 && c['o'] % 2 == 0 && c['u'] % 2 == 0) e = Math.max(e, j - i + 1); } } same(e, Layer4Problems.lc1371FindTheLongestSubstringContainingVowelsInEvenCounts(s), s); } }
    // 1377 Frog Position After T Seconds: carry the whole chance distribution second by second
    static void p1377() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10); int[][] e = treeEdges(n); int[][] e1 = new int[e.length][]; for (int i = 0; i < e.length; i++) e1[i] = new int[]{e[i][0] + 1, e[i][1] + 1};
            List<List<Integer>> kids = new ArrayList<>(); for (int i = 0; i < n; i++) kids.add(new ArrayList<>()); for (int[] x : e) kids.get(x[0]).add(x[1]);   // treeEdges points from an earlier node to a later one, so node 0 is the root
            int T = ri(1, 8), target = ri(1, n); double[] p = new double[n]; p[0] = 1;
            for (int s = 0; s < T; s++) { double[] q = new double[n]; for (int v = 0; v < n; v++) { if (p[v] == 0) continue; if (kids.get(v).isEmpty()) q[v] += p[v]; else for (int w : kids.get(v)) q[w] += p[v] / kids.get(v).size(); } p = q; }
            same(p[target - 1], Layer4Problems.lc1377FrogPositionAfterTSeconds(n, copy(e1), T, target), n, e1, T, target);
        }
    }
    // 1409 Queries on a Permutation With Key: move items in a plain list
    static void p1409() { for (int t = 0; t < 400; t++) { int m = ri(1, 10); int[] q = ia(ri(1, 12), 1, m); List<Integer> l = new ArrayList<>(); for (int i = 1; i <= m; i++) l.add(i); int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { int at = l.indexOf(q[i]); e[i] = at; l.remove(at); l.add(0, q[i]); } same(e, Layer4Problems.lc1409QueriesOnAPermutationWithKey(copy(q), m), q, m); } }
    // 1460 Two Arrays Equal by Reversing: a search over every row reachable by reversals (short rows)
    static void p1460() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5); int[] a = ia(n, 1, 3), b = t % 2 == 0 ? ia(n, 1, 3) : a.clone(); if (t % 2 == 1) shuffle(b);
            Set<List<Integer>> seen = new HashSet<>(); ArrayDeque<List<Integer>> q = new ArrayDeque<>(); q.add(list(b)); seen.add(list(b));
            while (!q.isEmpty()) { List<Integer> s = q.poll(); for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { List<Integer> u = new ArrayList<>(s); Collections.reverse(u.subList(i, j + 1)); if (seen.add(u)) q.add(u); } }
            same(seen.contains(list(a)), Layer4Problems.lc1460MakeTwoArraysEqualByReversingSubArrays(copy(a), copy(b)), a, b);
        }
    }
    // 1466 Reorder Routes: an edge needs flipping when it points away from city 0
    static void p1466() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12); int[][] e = treeEdges(n); for (int[] x : e) if (rb()) { int s = x[0]; x[0] = x[1]; x[1] = s; }
            int[] d = new int[n]; Arrays.fill(d, -1); d[0] = 0; boolean ch = true; while (ch) { ch = false; for (int[] x : e) { if (d[x[0]] >= 0 && d[x[1]] < 0) { d[x[1]] = d[x[0]] + 1; ch = true; } if (d[x[1]] >= 0 && d[x[0]] < 0) { d[x[0]] = d[x[1]] + 1; ch = true; } } }
            int c = 0; for (int[] x : e) if (d[x[1]] > d[x[0]]) c++;
            same(c, Layer4Problems.lc1466ReorderRoutesToMakeAllPathsLeadToTheCityZero(n, copy(e)), n, e);
        }
    }
    // 1499 Max Value of Equation: every pair close enough in x
    static void p1499() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12); int[] xs = distinct(n, -30, 30); Arrays.sort(xs); int[][] p = new int[n][]; for (int i = 0; i < n; i++) p[i] = new int[]{xs[i], ri(-20, 20)};
            int k = ri(1, 15); long e = Long.MIN_VALUE; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (p[j][0] - p[i][0] <= k) e = Math.max(e, (long) p[i][1] + p[j][1] + p[j][0] - p[i][0]);
            if (e == Long.MIN_VALUE) { t--; continue; }
            same(e, Layer4Problems.lc1499MaxValueOfEquation(copy(p), k), p, k);
        }
    }
    // 1526 Increments to Form a Target: lift the whole stretch to its minimum, then solve each part above it on its own
    static long inc1526(int[] a, int l, int r, int base) { if (l > r) return 0; int m = Integer.MAX_VALUE; for (int i = l; i <= r; i++) m = Math.min(m, a[i]); long ops = m - base; int s = l; for (int i = l; i <= r + 1; i++) if (i == r + 1 || a[i] == m) { ops += inc1526(a, s, i - 1, m); s = i + 1; } return ops; }
    static void p1526() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 4 : 100000); same(inc1526(a, 0, a.length - 1, 0), Layer4Problems.lc1526MinimumNumberOfIncrementsOnSubarraysToFormATargetArray(copy(a)), a); } }
    // 1610 Maximum Visible Points: start the view at each point's direction, count what falls inside, wrapping round
    static void p1610() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); List<List<Integer>> pts = new ArrayList<>(); for (int i = 0; i < n; i++) pts.add(Arrays.asList(ri(-3, 3), ri(-3, 3))); int ang = t % 3 == 0 ? ri(0, 10) * 45 % 360 : ri(0, 359); List<Integer> loc = Arrays.asList(ri(-1, 1), ri(-1, 1));
            int same0 = 0; List<Double> a = new ArrayList<>(); for (List<Integer> p : pts) { int dx = p.get(0) - loc.get(0), dy = p.get(1) - loc.get(1); if (dx == 0 && dy == 0) same0++; else a.add(Math.toDegrees(Math.atan2(dy, dx))); }
            int best = 0; for (double s : a) { int c = 0; for (double x : a) { double d = x - s; while (d < -1e-9) d += 360; if (d <= ang + 1e-9) c++; } best = Math.max(best, c); }
            same(best + same0, Layer4Problems.lc1610MaximumNumberOfVisiblePoints(pts, ang, loc), pts, ang, loc);
        }
    }
    // 1621 Sets of K Non-Overlapping Segments: count by recursion over the next segment's ends
    static long seg1621(int n, int from, int k, Map<Long, Long> memo) {
        if (k == 0) return 1; long key = ((long) from * 1000 + k); Long m = memo.get(key); if (m != null) return m; long c = 0;
        for (int a = from; a < n; a++) for (int b = a + 1; b < n; b++) c = (c + seg1621(n, b, k - 1, memo)) % 1_000_000_007L;
        memo.put(key, c); return c;
    }
    static void p1621() { for (int n = 2; n <= 30; n++) for (int k = 1; k < n; k += (n < 10 ? 1 : 3)) same(seg1621(n, 0, k, new HashMap<>()), Layer4Problems.lc1621NumberOfSetsOfKNonOverlappingLineSegments(n, k), n, k); }

    // ---- problems 1622 to 2831 (chunk 9)
    // 1622 Fancy Sequence: a plain list where every add and multiply touches each value
    static void p1622() {
        final long P = 1_000_000_007L;
        for (int t = 0; t < 150; t++) {
            Layer4Problems.lc1622Fancy o = new Layer4Problems.lc1622Fancy(); List<Long> l = new ArrayList<>(); List<String> ops = new ArrayList<>();
            for (int s = 0; s < 40; s++) {
                int op = ri(0, 3);
                if (op == 0) { int v = ri(1, 100); l.add((long) v); o.append(v); ops.add("append " + v); }
                else if (op == 1) { int v = ri(1, 100); for (int i = 0; i < l.size(); i++) l.set(i, (l.get(i) + v) % P); o.addAll(v); ops.add("addAll " + v); }
                else if (op == 2) { int v = ri(1, 100); for (int i = 0; i < l.size(); i++) l.set(i, l.get(i) * v % P); o.multAll(v); ops.add("multAll " + v); }
                else { int i = ri(0, l.size() + 1); same(i < l.size() ? l.get(i) : -1L, o.getIndex(i), ops, "get", i); }
            }
        }
    }
    // 1625 Smallest String After Operations: every reachable rotation with every number of additions on odd places (and on even places when b is odd)
    static void p1625() {
        for (int t = 0; t < 300; t++) {
            int n = 2 * ri(1, 4); String s = rs(n, "0123456789"); int a = ri(1, 9), b = ri(1, n - 1); String best = null;
            Set<Integer> rots = new HashSet<>(); int r = 0; do { rots.add(r); r = (r + b) % n; } while (r != 0);
            for (int rot : rots) for (int x = 0; x < 10; x++) for (int y = 0; y < (b % 2 == 1 ? 10 : 1); y++) {
                String u = s.substring(n - rot) + s.substring(0, n - rot); char[] c = u.toCharArray();
                for (int i = 0; i < n; i++) c[i] = (char) ('0' + (c[i] - '0' + (i % 2 == 1 ? x : y) * a) % 10);
                String v = new String(c); if (best == null || v.compareTo(best) < 0) best = v;
            }
            same(best, Layer4Problems.lc1625LexicographicallySmallestStringAfterApplyingOperations(s, a, b), s, a, b);
        }
    }
    // 1641 Count Sorted Vowel Strings: count non-decreasing words by recursion on the last vowel
    static long vow1641(int n, int last) { if (n == 0) return 1; long c = 0; for (int v = last; v < 5; v++) c += vow1641(n - 1, v); return c; }
    static void p1641() { for (int n = 1; n <= 18; n++) same(vow1641(n, 0), Layer4Problems.lc1641CountSortedVowelStrings(n), n); }
    // 1643 Kth Smallest Instructions: list every arrangement of the moves in order
    static void gen1643(int h, int v, String cur, List<String> out) { if (h == 0 && v == 0) { out.add(cur); return; } if (h > 0) gen1643(h - 1, v, cur + "H", out); if (v > 0) gen1643(h, v - 1, cur + "V", out); }
    static void p1643() { for (int t = 0; t < 200; t++) { int down = ri(1, 6), right = ri(1, 6); List<String> all = new ArrayList<>(); gen1643(right, down, "", all); int k = ri(1, all.size()); same(all.get(k - 1), Layer4Problems.lc1643KthSmallestInstructions(new int[]{down, right}, k), down, right, k); } }
    // 1726 Tuple with Same Product: every ordered four places, all different
    static void p1726() {
        for (int t = 0; t < 200; t++) {
            int[] a = distinct(ri(1, 10), 1, t % 2 == 0 ? 12 : 30); long e = 0; int n = a.length;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) for (int k = 0; k < n; k++) for (int l = 0; l < n; l++) if (i != j && i != k && i != l && j != k && j != l && k != l && a[i] * a[j] == a[k] * a[l]) e++;
            same(e, Layer4Problems.lc1726TupleWithSameProduct(copy(a)), a);
        }
    }
    // 1738 Kth Largest XOR Coordinate Value: xor each top-left box cell by cell, sort
    static void p1738() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 5), C = ri(1, 5); int[][] m = grid(R, C, 0, t % 2 == 0 ? 3 : 1000000); List<Integer> v = new ArrayList<>();
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { int x = 0; for (int i = 0; i <= r; i++) for (int j = 0; j <= c; j++) x ^= m[i][j]; v.add(x); }
            v.sort(Collections.reverseOrder()); int k = ri(1, v.size());
            same(v.get(k - 1), Layer4Problems.lc1738FindKthLargestXorCoordinateValue(copy(m), k), m, k);
        }
    }
    // 1854 Maximum Population Year: count the living in every year
    static void p1854() { for (int t = 0; t < 300; t++) { int[][] lg = new int[ri(1, 10)][]; for (int i = 0; i < lg.length; i++) { int b = ri(1950, 2049); lg[i] = new int[]{b, ri(b + 1, 2050)}; } int by = 1950, bc = -1; for (int y = 1950; y <= 2050; y++) { int c = 0; for (int[] x : lg) if (x[0] <= y && y < x[1]) c++; if (c > bc) { bc = c; by = y; } } same(by, Layer4Problems.lc1854MaximumPopulationYear(copy(lg)), (Object) lg); } }
    // 1893 All Integers in a Range Covered: test each number against each interval
    static void p1893() { for (int t = 0; t < 400; t++) { int[][] r = new int[ri(1, 5)][]; for (int i = 0; i < r.length; i++) { int a = ri(1, 50); r[i] = new int[]{a, ri(a, 50)}; } int l = ri(1, 50), h = ri(l, 50); boolean e = true; for (int x = l; x <= h; x++) { boolean c = false; for (int[] y : r) if (y[0] <= x && x <= y[1]) c = true; if (!c) e = false; } same(e, Layer4Problems.lc1893CheckIfAllTheIntegersInARangeAreCovered(copy(r), l, h), r, l, h); } }
    // 1931 Painting a Grid With Three Colours: colour cell by cell with backtracking and count
    static long paint1931(int[][] g, int i, int m, int n) { if (i == m * n) return 1; int r = i / n, c = i % n; long s = 0; for (int x = 0; x < 3; x++) { if (r > 0 && g[r - 1][c] == x) continue; if (c > 0 && g[r][c - 1] == x) continue; g[r][c] = x; s += paint1931(g, i + 1, m, n); } g[r][c] = -1; return s % 1_000_000_007L; }
    static void p1931() { for (int m = 1; m <= 5; m++) for (int n = 1; m * n <= 12; n++) same(paint1931(new int[m][n], 0, m, n), Layer4Problems.lc1931PaintingAGridWithThreeDifferentColors(m, n), m, n); }
    // 1943 Describe the Painting: the set of colours over each unit, pieces cut where the set changes
    static void p1943() {
        for (int t = 0; t < 300; t++) {
            int k = ri(1, 6); int[][] seg = new int[k][]; int[] col = distinct(k, 1, 30); for (int i = 0; i < k; i++) { int a = ri(1, 12); seg[i] = new int[]{a, ri(a + 1, 14), col[i]}; }
            List<List<Long>> e = new ArrayList<>(); Set<Integer> prev = null; int start = 0;
            for (int x = 1; x <= 14; x++) {
                Set<Integer> cur = new TreeSet<>(); if (x < 14) for (int[] s : seg) if (s[0] <= x && x < s[1]) cur.add(s[2]);
                if (prev != null && !cur.equals(prev)) { if (!prev.isEmpty()) { long sum = 0; for (int c : prev) sum += c; e.add(Arrays.asList((long) start, (long) x, sum)); } start = x; }
                if (prev == null) start = x; prev = cur;
            }
            List<List<Long>> g = new ArrayList<>(); for (long[] p : Layer4Problems.lc1943DescribeThePainting(copy(seg))) g.add(Arrays.asList(p[0], p[1], p[2]));
            same(e, g, (Object) seg);
        }
    }
    // 1948 Delete Duplicate Folders: compare every two folders' contents by recursion, delete the ones with a twin, list what stays
    static class F1948 { TreeMap<String, F1948> kids = new TreeMap<>(); }
    static boolean same1948(F1948 a, F1948 b) { if (!a.kids.keySet().equals(b.kids.keySet())) return false; for (String k : a.kids.keySet()) if (!same1948(a.kids.get(k), b.kids.get(k))) return false; return true; }
    static void all1948(F1948 f, List<F1948> out) { for (F1948 k : f.kids.values()) { out.add(k); all1948(k, out); } }
    static void kept1948(F1948 f, Set<F1948> gone, String path, List<String> out) { for (Map.Entry<String, F1948> e : f.kids.entrySet()) { if (gone.contains(e.getValue())) continue; String p = path + "/" + e.getKey(); out.add(p); kept1948(e.getValue(), gone, p, out); } }
    static void p1948() {
        for (int t = 0; t < 300; t++) {
            F1948 root = new F1948(); List<List<String>> paths = new ArrayList<>(); Set<String> have = new HashSet<>();
            for (int i = ri(1, 10); i > 0; i--) { List<String> p = new ArrayList<>(); for (int d = ri(1, 3); d > 0; d--) p.add(rs(1, "abc")); for (int j = 1; j <= p.size(); j++) { List<String> pre = new ArrayList<>(p.subList(0, j)); if (have.add(pre.toString())) paths.add(pre); } }
            for (List<String> p : paths) { F1948 f = root; for (String nm : p) f = f.kids.computeIfAbsent(nm, x -> new F1948()); }
            List<F1948> all = new ArrayList<>(); all1948(root, all); Set<F1948> gone = Collections.newSetFromMap(new IdentityHashMap<>());
            for (F1948 a : all) for (F1948 b : all) if (a != b && !a.kids.isEmpty() && same1948(a, b)) gone.add(a);
            List<String> e = new ArrayList<>(); kept1948(root, gone, "", e); Collections.sort(e);
            List<String> g = new ArrayList<>(); for (List<String> p : Layer4Problems.lc1948DeleteDuplicateFoldersInSystem(paths)) g.add("/" + String.join("/", p)); Collections.sort(g);
            same(e, g, paths);
        }
    }
    // 2003 Smallest Missing Genetic Value: gather each subtree's values and count up from 1
    static void p2003() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] par = new int[n]; par[0] = -1; for (int i = 1; i < n; i++) par[i] = ri(0, i - 1); int[] v = distinct(n, 1, t % 2 == 0 ? n + 1 : 2 * n); int[] e = new int[n];
            for (int x = 0; x < n; x++) { Set<Integer> s = new HashSet<>(); for (int y = 0; y < n; y++) { int z = y; while (z != -1 && z != x) z = par[z]; if (z == x) s.add(v[y]); } int m = 1; while (s.contains(m)) m++; e[x] = m; }
            same(e, Layer4Problems.lc2003SmallestMissingGeneticValueInEachSubtree(copy(par), copy(v)), par, v);
        }
    }
    // 2016 Maximum Difference Between Increasing Elements: every pair
    static void p2016() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(2, 12), 1, t % 2 == 0 ? 5 : 1000000000); long e = -1; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[j] > a[i]) e = Math.max(e, a[j] - a[i]); same(e, Layer4Problems.lc2016MaximumDifferenceBetweenIncreasingElements(copy(a)), a); } }
    // 2053 Kth Distinct String: count each text by a scan, walk in order
    static void p2053() { for (int t = 0; t < 400; t++) { String[] a = rsa(ri(1, 10), 1, 2, "ab"); int k = ri(1, 5); String e = ""; int c = 0; for (String x : a) { int f = 0; for (String y : a) if (y.equals(x)) f++; if (f == 1 && ++c == k) { e = x; break; } } same(e, Layer4Problems.lc2053KthDistinctStringInAnArray(copy(a), k), a, k); } }
    // 2065 Maximum Path Quality: a search over states (node, nodes visited, time used); a state at node 0 scores its visited values
    static void p2065() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5); List<int[]> el = new ArrayList<>(); Set<Long> used = new HashSet<>();
            for (int k = ri(0, n * (n - 1) / 2); k > 0; k--) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; int a = Math.min(u, v), b = Math.max(u, v); if (!used.add((long) a * 10 + b)) continue; el.add(new int[]{a, b, ri(1, 5)}); }
            int[][] e = el.toArray(new int[0][]); int[] val = ia(n, 0, 20); int maxT = ri(1, 14);
            Set<Long> seen = new HashSet<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 1, 0}); seen.add(0L * 1000 + 1 * 20); long best = val[0];
            while (!q.isEmpty()) {
                int[] s = q.poll(); if (s[0] == 0) { long qv = 0; for (int i = 0; i < n; i++) if ((s[1] >> i & 1) == 1) qv += val[i]; best = Math.max(best, qv); }
                for (int[] x : e) for (int d = 0; d < 2; d++) if (x[d] == s[0] && s[2] + x[2] <= maxT) { int w = x[1 - d], m = s[1] | (1 << w), tm = s[2] + x[2]; long key = ((long) w * 100 + m) * 100 + tm; if (seen.add(key)) q.add(new int[]{w, m, tm}); }
            }
            same(best, Layer4Problems.lc2065MaximumPathQualityOfAGraph(copy(val), copy(e), maxT), val, e, maxT);
        }
    }
    // 2080 Range Frequency Queries: count in the stretch on each query
    static void p2080() { for (int t = 0; t < 150; t++) { int[] a = ia(ri(1, 15), 1, 5); Layer4Problems.lc2080RangeFreqQuery o = new Layer4Problems.lc2080RangeFreqQuery(a.clone()); for (int s = 0; s < 20; s++) { int l = ri(0, a.length - 1), r = ri(l, a.length - 1), v = ri(1, 6); long e = 0; for (int i = l; i <= r; i++) if (a[i] == v) e++; same(e, o.query(l, r, v), a, l, r, v); } } }
    // 2101 Detonate the Maximum Bombs: from each bomb, spread blasts until nothing new goes off
    static void p2101() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[][] b = new int[n][]; for (int i = 0; i < n; i++) b[i] = new int[]{ri(-10, 10), ri(-10, 10), ri(1, 8)}; int best = 0;
            for (int s = 0; s < n; s++) { boolean[] on = new boolean[n]; on[s] = true; boolean ch = true; while (ch) { ch = false; for (int i = 0; i < n; i++) if (on[i]) for (int j = 0; j < n; j++) if (!on[j]) { long dx = b[i][0] - b[j][0], dy = b[i][1] - b[j][1]; if (dx * dx + dy * dy <= (long) b[i][2] * b[i][2]) { on[j] = true; ch = true; } } } int c = 0; for (boolean x : on) if (x) c++; best = Math.max(best, c); }
            same(best, Layer4Problems.lc2101DetonateTheMaximumBombs(copy(b)), (Object) b);
        }
    }
    // 2165 Smallest Rearranged Number: every ordering of the digits, no leading zero
    static void p2165() {
        for (int t = 0; t < 200; t++) {
            long num = t % 10 == 0 ? 0 : rl(-9999999, 9999999); String ds = String.valueOf(Math.abs(num)); int[] d = new int[ds.length()]; for (int i = 0; i < d.length; i++) d[i] = ds.charAt(i) - '0';
            long best = num >= 0 ? Long.MAX_VALUE : Long.MAX_VALUE;
            for (List<Integer> p : allPerms(d)) { if (p.size() > 1 && p.get(0) == 0) continue; long v = 0; for (int x : p) v = v * 10 + x; if (num < 0) v = -v; best = Math.min(best, v); }
            same(best, Layer4Problems.lc2165SmallestValueOfTheRearrangedNumber(num), num);
        }
    }
    // 2221 Triangular Sum: the last value is the row weighted by a Pascal row taken mod 10
    static void p2221() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 30), 0, 9); int n = a.length; int[] pas = new int[n]; pas[0] = 1;
            for (int r = 1; r < n; r++) for (int i = r; i > 0; i--) pas[i] = (pas[i] + pas[i - 1]) % 10;
            int e = 0; for (int i = 0; i < n; i++) e = (e + pas[i] * a[i]) % 10;
            same(e, Layer4Problems.lc2221FindTriangularSumOfAnArray(copy(a)), a);
        }
    }
    // 2231 Largest Number After Parity Swaps: a search over every number reachable by swapping same-parity digits
    static void p2231() {
        for (int t = 0; t < 300; t++) {
            int num = ri(1, 9999999); String s = String.valueOf(num); Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(s); seen.add(s); long best = num;
            while (!q.isEmpty()) { String u = q.poll(); best = Math.max(best, Long.parseLong(u)); for (int i = 0; i < u.length(); i++) for (int j = i + 1; j < u.length(); j++) if ((u.charAt(i) - u.charAt(j)) % 2 == 0) { char[] c = u.toCharArray(); char x = c[i]; c[i] = c[j]; c[j] = x; String w = new String(c); if (seen.add(w)) q.add(w); } }
            same(best, Layer4Problems.lc2231LargestNumberAfterDigitSwapsByParity(num), num);
        }
    }
    // 2360 Longest Cycle in a Graph: from each node, follow the arrows n steps and see whether it comes back
    static void p2360() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12); int[] e = new int[n]; for (int i = 0; i < n; i++) { e[i] = ri(-1, n - 1); if (e[i] == i) e[i] = -1; } long best = -1;
            for (int s = 0; s < n; s++) { int v = e[s]; for (int k = 1; k <= n && v != -1; k++) { if (v == s) { best = Math.max(best, k); break; } v = e[v]; } }
            same(best, Layer4Problems.lc2360LongestCycleInAGraph(copy(e)), e);
        }
    }
    // 2381 Shifting Letters II: apply each shift letter by letter
    static void p2381() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 12), "abyz"); int[][] sh = new int[ri(1, 8)][]; char[] c = s.toCharArray(); for (int i = 0; i < sh.length; i++) { int l = ri(0, s.length() - 1), r = ri(l, s.length() - 1), d = ri(0, 1); sh[i] = new int[]{l, r, d}; for (int j = l; j <= r; j++) c[j] = (char) ('a' + Math.floorMod(c[j] - 'a' + (d == 1 ? 1 : -1), 26)); } same(new String(c), Layer4Problems.lc2381ShiftingLettersII(s, copy(sh)), s, sh); } }
    // 2400 Ways to Reach a Position After k Steps: a walk table, step by step
    static void p2400() {
        for (int t = 0; t < 300; t++) {
            int a = ri(1, 30), b = ri(1, 30), k = ri(1, t % 3 == 0 ? 200 : 30); int off = 300; long[] w = new long[2 * off + 1]; w[a + off] = 1;
            for (int s = 0; s < k; s++) { long[] nx = new long[w.length]; for (int i = 1; i + 1 < w.length; i++) if (w[i] != 0) { nx[i - 1] = (nx[i - 1] + w[i]) % 1_000_000_007L; nx[i + 1] = (nx[i + 1] + w[i]) % 1_000_000_007L; } w = nx; }
            same(w[b + off], Layer4Problems.lc2400NumberOfWaysToReachAPositionAfterExactlyKSteps(a, b, k), a, b, k);
        }
    }
    // 2401 Longest Nice Subarray: every stretch, every pair inside tested for a shared bit
    static void p2401() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 16 : 1000000000); int e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { boolean ok = true; for (int x = i; x <= j; x++) for (int y = x + 1; y <= j; y++) if ((a[x] & a[y]) != 0) ok = false; if (ok) e = Math.max(e, j - i + 1); } same(e, Layer4Problems.lc2401LongestNiceSubarray(copy(a)), a); } }
    // 2426 Pairs Satisfying Inequality: every pair
    static void p2426() { for (int t = 0; t < 400; t++) { int n = ri(2, 12); int[] a = ia(n, -10000, 10000), b = ia(n, -10000, 10000); if (t % 2 == 0) { a = ia(n, -3, 3); b = ia(n, -3, 3); } int d = ri(-10000, 10000); if (t % 2 == 0) d = ri(-3, 3); long e = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (a[i] - a[j] <= b[i] - b[j] + d) e++; same(e, Layer4Problems.lc2426NumberOfPairsSatisfyingInequality(copy(a), copy(b), d), a, b, d); } }
    // 2509 Cycle Length Queries: list each node's ancestors by halving and meet them
    static void p2509() {
        for (int t = 0; t < 200; t++) {
            int n = ri(2, 30); int top = (1 << n) - 1; int[][] q = new int[ri(1, 6)][]; int[] e = new int[q.length];
            for (int i = 0; i < q.length; i++) { int a = ri(1, Math.min(top, 1000000)), b = ri(1, Math.min(top, 1000000)); if (a == b) b = a == 1 ? 2 : a - 1; q[i] = new int[]{a, b}; List<Integer> pa = new ArrayList<>(); for (int x = a; x >= 1; x /= 2) pa.add(x); int steps = 0, x = b; while (!pa.contains(x)) { x /= 2; steps++; } e[i] = steps + pa.indexOf(x) + 1; }
            same(e, Layer4Problems.lc2509CycleLengthQueriesInATree(n, copy(q)), n, q);
        }
    }
    // 2516 Take K of Each Character: every count from the left with every count from the right
    static void p2516() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 14), "abc"); int k = ri(0, 3), n = s.length(), e = -1;
            for (int i = 0; i <= n; i++) for (int j = 0; i + j <= n; j++) { int[] c = new int[3]; for (int p = 0; p < i; p++) c[s.charAt(p) - 'a']++; for (int p = n - j; p < n; p++) c[s.charAt(p) - 'a']++; if (c[0] >= k && c[1] >= k && c[2] >= k && (e < 0 || i + j < e)) e = i + j; }
            same(e, Layer4Problems.lc2516TakeKOfEachCharacterFromLeftAndRight(s, k), s, k);
        }
    }
    // 2536 Increment Submatrices by One: add each rectangle cell by cell
    static void p2536() { for (int t = 0; t < 300; t++) { int n = ri(1, 8); int[][] q = new int[ri(1, 6)][]; int[][] e = new int[n][n]; for (int i = 0; i < q.length; i++) { int r1 = ri(0, n - 1), r2 = ri(r1, n - 1), c1 = ri(0, n - 1), c2 = ri(c1, n - 1); q[i] = new int[]{r1, c1, r2, c2}; for (int r = r1; r <= r2; r++) for (int c = c1; c <= c2; c++) e[r][c]++; } same(e, Layer4Problems.lc2536IncrementSubmatricesByOne(n, copy(q)), n, q); } }
    // 2538 Max and Min Price Sum: for each root, the costliest path from it less the cheapest, which is the root alone
    static long far2538(List<List<Integer>> adj, int v, int p, int[] price) { long b = 0; for (int w : adj.get(v)) if (w != p) b = Math.max(b, far2538(adj, w, v, price)); return price[v] + b; }
    static void p2538() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[][] e = treeEdges(n); int[] pr = ia(n, 1, 20); List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
            long best = 0; for (int r = 0; r < n; r++) best = Math.max(best, far2538(adj, r, -1, pr) - pr[r]);
            same(best, Layer4Problems.lc2538DifferenceBetweenMaximumAndMinimumPriceSum(n, copy(e), copy(pr)), n, e, pr);
        }
    }
    // 2607 Make K-Subarray Sums Equal: places joined by steps of k around the circle form groups; each group moves to its best member value
    static void p2607() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12), k = ri(1, n); int[] a = ia(n, 1, 20); boolean[] seen = new boolean[n]; long e = 0;
            for (int s = 0; s < n; s++) { if (seen[s]) continue; List<Integer> g = new ArrayList<>(); for (int i = s; !seen[i]; i = (i + k) % n) { seen[i] = true; g.add(a[i]); } long best = Long.MAX_VALUE; for (int v : g) { long c = 0; for (int x : g) c += Math.abs(x - v); best = Math.min(best, c); } e += best; }
            same(e, Layer4Problems.lc2607MakeKSubarraySumsEqual(copy(a), k), a, k);
        }
    }
    // 2744 Maximum Number of String Pairs: every pair of distinct two-letter words
    static void p2744() { for (int t = 0; t < 400; t++) { Set<String> s = new LinkedHashSet<>(); int n = ri(1, 12); while (s.size() < n) s.add(rs(2, "abcd")); String[] w = s.toArray(new String[0]); int e = 0; for (int i = 0; i < w.length; i++) for (int j = i + 1; j < w.length; j++) if (w[i].equals(new StringBuilder(w[j]).reverse().toString())) e++; same(e, Layer4Problems.lc2744FindMaximumNumberOfStringPairs(copy(w)), (Object) w); } }
    // 2831 Longest Equal Subarray: for every stretch and value, delete the others if there are at most k
    static void p2831() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 3); int k = ri(0, 4), e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) for (int v = 1; v <= 3; v++) { int c = 0; for (int x = i; x <= j; x++) if (a[x] == v) c++; if (j - i + 1 - c <= k) e = Math.max(e, c); } same(e, Layer4Problems.lc2831FindTheLongestEqualSubarray(list(a), k), a, k); } }

    // ---- problems 2839 to 715 (chunk 10)
    // 2839 Strings Equal With Operations I: a search over every text reachable by swapping places two apart
    static void p2839() {
        for (int t = 0; t < 400; t++) {
            String a = rs(4, "abc"), b = t % 2 == 0 ? rs(4, "abc") : new String(new char[]{a.charAt(ri(0, 1) * 2), a.charAt(1), a.charAt(2), a.charAt(3)});
            if (t % 4 == 1) { char[] c = a.toCharArray(); if (rb()) { char x = c[0]; c[0] = c[2]; c[2] = x; } if (rb()) { char x = c[1]; c[1] = c[3]; c[3] = x; } b = new String(c); }
            Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(a); seen.add(a);
            while (!q.isEmpty()) { String s = q.poll(); for (int i = 0; i + 2 < 4; i++) { char[] c = s.toCharArray(); char x = c[i]; c[i] = c[i + 2]; c[i + 2] = x; String u = new String(c); if (seen.add(u)) q.add(u); } }
            same(seen.contains(b), Layer4Problems.lc2839CheckIfStringsCanBeMadeEqualWithOperationsI(a, b), a, b);
        }
    }
    // 2848 Points That Intersect With Cars: test each point against each car
    static void p2848() { for (int t = 0; t < 400; t++) { List<List<Integer>> c = new ArrayList<>(); for (int i = ri(1, 6); i > 0; i--) { int a = ri(1, 100); c.add(Arrays.asList(a, ri(a, 100))); } int e = 0; for (int x = 1; x <= 100; x++) { boolean h = false; for (List<Integer> y : c) if (y.get(0) <= x && x <= y.get(1)) h = true; if (h) e++; } same(e, Layer4Problems.lc2848PointsThatIntersectWithCars(c), c); } }
    // 2906 Construct Product Matrix: multiply every other cell modulo 12345
    static void p2906() { for (int t = 0; t < 300; t++) { int R = ri(1, 4), C = ri(1, 4); int[][] g = grid(R, C, 1, t % 2 == 0 ? 20 : 1000000000); int[][] e = new int[R][C]; for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) { long p = 1; for (int x = 0; x < R; x++) for (int y = 0; y < C; y++) if (x != i || y != j) p = p * (g[x][y] % 12345) % 12345; e[i][j] = (int) p; } same(e, Layer4Problems.lc2906ConstructProductMatrix(copy(g)), (Object) g); } }
    // 2926 Maximum Balanced Subsequence Sum: every non-empty subset of places
    static void p2926() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), t % 3 == 0 ? -10 : -5, t % 3 == 0 ? -1 : 10); if (t % 7 == 0) a[0] = rb() ? 1000000000 : -1000000000; long best = Long.MIN_VALUE;
            for (int m = 1; m < (1 << a.length); m++) { long s = 0; int last = -1; boolean ok = true; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { if (last >= 0 && (long) a[i] - a[last] < i - last) ok = false; s += a[i]; last = i; } if (ok) best = Math.max(best, s); }
            same(best, Layer4Problems.lc2926MaximumBalancedSubsequenceSum(copy(a)), a);
        }
    }
    // 2976 Minimum Cost to Convert String I: relax every priced change until nothing improves
    static void p2976() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); String s = rs(n, "abcd"), u = rs(n, "abcd"); int m = ri(0, 8); char[] o = new char[m], c = new char[m]; int[] cost = new int[m];
            for (int i = 0; i < m; i++) { o[i] = (char) ('a' + ri(0, 3)); c[i] = (char) ('a' + ri(0, 3)); if (o[i] == c[i]) c[i] = (char) ('a' + (c[i] - 'a' + 1) % 4); cost[i] = ri(1, 20); }
            long INF = Long.MAX_VALUE / 4; long[][] d = new long[26][26]; for (long[] r : d) Arrays.fill(r, INF); for (int i = 0; i < 26; i++) d[i][i] = 0;
            boolean ch = true; while (ch) { ch = false; for (int f = 0; f < 26; f++) for (int i = 0; i < m; i++) if (d[f][o[i] - 'a'] < INF && d[f][o[i] - 'a'] + cost[i] < d[f][c[i] - 'a']) { d[f][c[i] - 'a'] = d[f][o[i] - 'a'] + cost[i]; ch = true; } }
            long e = 0; for (int i = 0; i < n; i++) { long x = d[s.charAt(i) - 'a'][u.charAt(i) - 'a']; if (x >= INF) { e = -1; break; } e += x; }
            same(e, Layer4Problems.lc2976MinimumCostToConvertStringI(s, u, copy(o), copy(c), copy(cost)), s, u, new String(o), new String(c), cost);
        }
    }
    // 2998 Make X and Y Equal: a search over numbers up to twice the larger plus room
    static void p2998() {
        for (int t = 0; t < 300; t++) {
            int x = ri(1, t % 2 == 0 ? 60 : 3000), y = ri(1, t % 2 == 0 ? 60 : 3000); int L = 2 * Math.max(x, y) + 30; int[] d = new int[L + 1]; Arrays.fill(d, -1); d[x] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(x);
            while (!q.isEmpty()) { int v = q.poll(); List<Integer> nx = new ArrayList<>(); nx.add(v - 1); nx.add(v + 1); if (v % 11 == 0) nx.add(v / 11); if (v % 5 == 0) nx.add(v / 5); for (int w : nx) if (w >= 0 && w <= L && d[w] < 0) { d[w] = d[v] + 1; q.add(w); } }
            same(d[y], Layer4Problems.lc2998MinimumNumberOfOperationsToMakeXAndYEqual(x, y), x, y);
        }
    }
    // 3080 Mark Elements by Queries: mark by scanning for the smallest unmarked values, smaller place on ties
    static void p3080() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[] a = ia(n, 1, 5); int[][] q = new int[ri(1, n)][]; for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, n - 1), ri(0, n)};
            boolean[] mk = new boolean[n]; long[] e = new long[q.length];
            for (int i = 0; i < q.length; i++) { mk[q[i][0]] = true; for (int c = 0; c < q[i][1]; c++) { int b = -1; for (int j = 0; j < n; j++) if (!mk[j] && (b < 0 || a[j] < a[b])) b = j; if (b < 0) break; mk[b] = true; } long s = 0; for (int j = 0; j < n; j++) if (!mk[j]) s += a[j]; e[i] = s; }
            same(e, Layer4Problems.lc3080MarkElementsOnArrayByPerformingQueries(copy(a), copy(q)), a, q);
        }
    }
    // 3092 Most Frequent IDs: keep every count and scan for the largest after each step
    static void p3092() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 15); int[] id = new int[n], f = new int[n]; Map<Integer, Long> c = new HashMap<>(); long[] e = new long[n];
            for (int i = 0; i < n; i++) { id[i] = ri(1, 4); long have = c.getOrDefault(id[i], 0L); f[i] = rb() || have == 0 ? ri(1, t % 2 == 0 ? 5 : 100000) : -ri(1, (int) Math.min(have, 100000)); c.put(id[i], have + f[i]); long m = 0; for (long v : c.values()) m = Math.max(m, v); e[i] = m; }
            same(e, Layer4Problems.lc3092MostFrequentIDs(copy(id), copy(f)), id, f);
        }
    }
    // 3154 Ways to Reach the K-th Stair: count move sequences by recursion over (stair, jump, last move down)
    static long stair3154(long i, int j, boolean canDown, long k, Map<String, Long> memo) {
        if (i > k + 1) return 0; String key = i + "," + j + "," + canDown; Long m = memo.get(key); if (m != null) return m;
        long w = (i == k ? 1 : 0); if (canDown && i > 0) w += stair3154(i - 1, j, false, k, memo); w += stair3154(i + (1L << j), j + 1, true, k, memo);
        memo.put(key, w); return w;
    }
    static void p3154() { for (int k = 0; k <= 200; k++) same(stair3154(1, 0, true, k, new HashMap<>()), Layer4Problems.lc3154FindNumberOfWaysToReachTheKThStair(k), k); for (int k : new int[]{1023, 1024, 1025, 1 << 20, (1 << 20) - 1, 1000000000}) same(stair3154(1, 0, true, k, new HashMap<>()), Layer4Problems.lc3154FindNumberOfWaysToReachTheKThStair(k), k); }
    // 3187 Peaks in Array: recount the peaks inside the range on each query
    static void p3187() {
        for (int t = 0; t < 200; t++) {
            int n = ri(3, 12); int[] a = ia(n, 1, 5); int[] start = a.clone(); int[][] q = new int[ri(1, 12)][]; List<Integer> e = new ArrayList<>();
            for (int i = 0; i < q.length; i++) {
                if (rb()) { int l = ri(0, n - 1), r = ri(l, n - 1); q[i] = new int[]{1, l, r}; int c = 0; for (int j = l + 1; j < r; j++) if (a[j] > a[j - 1] && a[j] > a[j + 1]) c++; e.add(c); }
                else { int j = ri(0, n - 1), v = ri(1, 5); q[i] = new int[]{2, j, v}; a[j] = v; }
            }
            same(e, Layer4Problems.lc3187PeaksInArray(start.clone(), copy(q)), start, q);
        }
    }
    // 3212 Submatrices With Equal X and Y: count each box cell by cell
    static void p3212() { for (int t = 0; t < 300; t++) { int R = ri(1, 6), C = ri(1, 6); char[][] g = cgrid(R, C, "XY."); int e = 0; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { int x = 0, y = 0; for (int i = 0; i <= r; i++) for (int j = 0; j <= c; j++) { if (g[i][j] == 'X') x++; if (g[i][j] == 'Y') y++; } if (x > 0 && x == y) e++; } same(e, Layer4Problems.lc3212CountSubmatricesWithEqualFrequencyOfXAndY(copy(g)), (Object) g); } }
    // 3275 K-th Nearest Obstacle: keep every distance, sort after each new one
    static void p3275() { for (int t = 0; t < 300; t++) { int k = ri(1, 4); int[][] q = new int[ri(1, 12)][]; int[] e = new int[q.length]; List<Integer> d = new ArrayList<>(); for (int i = 0; i < q.length; i++) { q[i] = new int[]{ri(-1000000000, 1000000000) / (t % 2 == 0 ? 100000000 : 1), ri(-1000000000, 1000000000) / (t % 2 == 0 ? 100000000 : 1)}; d.add(Math.abs(q[i][0]) + Math.abs(q[i][1])); List<Integer> s = new ArrayList<>(d); Collections.sort(s); e[i] = s.size() < k ? -1 : s.get(k - 1); } same(e, Layer4Problems.lc3275KThNearestObstacleQueries(copy(q), k), q, k); } }
    // 3303 First Almost Equal Substring: count mismatches at every start
    static void p3303() { for (int t = 0; t < 400; t++) { String s = rs(ri(2, 20), t % 2 == 0 ? "ab" : "abc"); String p = rs(ri(1, s.length() - 1), t % 2 == 0 ? "ab" : "abc"); int e = -1; for (int i = 0; i + p.length() <= s.length(); i++) { int mis = 0; for (int j = 0; j < p.length(); j++) if (s.charAt(i + j) != p.charAt(j)) mis++; if (mis <= 1) { e = i; break; } } same(e, Layer4Problems.lc3303FindTheOccurrenceOfFirstAlmostEqualSubstring(s, p), s, p); } }
    // 3310 Remove Methods From Project: the group is everything k reaches; keep all if an outside method calls into it
    static void p3310() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10), k = ri(0, n - 1); List<int[]> el = new ArrayList<>(); Set<Long> used = new HashSet<>(); for (int i = ri(0, 2 * n); i > 0; i--) { int a = ri(0, n - 1), b = ri(0, n - 1); if (a == b || !used.add((long) a * 100 + b)) continue; el.add(new int[]{a, b}); }
            int[][] inv = el.toArray(new int[0][]); boolean[] sus = new boolean[n]; sus[k] = true; boolean ch = true; while (ch) { ch = false; for (int[] x : inv) if (sus[x[0]] && !sus[x[1]]) { sus[x[1]] = true; ch = true; } }
            boolean into = false; for (int[] x : inv) if (!sus[x[0]] && sus[x[1]]) into = true;
            List<Integer> e = new ArrayList<>(); for (int i = 0; i < n; i++) if (into || !sus[i]) e.add(i);
            same(e, Layer4Problems.lc3310RemoveMethodsFromProject(n, k, copy(inv)), n, k, inv);
        }
    }
    // 3331 Subtree Sizes After Changes: find each node's new parent by climbing the original tree, then count descendants by climbing the new one
    static void p3331() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] par = new int[n]; par[0] = -1; for (int i = 1; i < n; i++) par[i] = ri(0, i - 1); String s = rs(n, t % 2 == 0 ? "ab" : "abc");
            int[] np = par.clone(); for (int v = 1; v < n; v++) { int x = par[v]; while (x != -1 && s.charAt(x) != s.charAt(v)) x = par[x]; if (x != -1) np[v] = x; }
            int[] e = new int[n]; for (int v = 0; v < n; v++) for (int x = v; x != -1; x = np[x]) e[x]++;
            same(e, Layer4Problems.lc3331FindSubtreeSizesAfterChanges(copy(par), s), par, s);
        }
    }
    // 3365 Rearrange K Substrings: cut both texts into k pieces and compare the sorted pieces
    static void p3365() {
        for (int t = 0; t < 400; t++) {
            int k = ri(1, 5), len = ri(1, 3); String s = rs(k * len, "ab"); List<String> ps = new ArrayList<>(); for (int i = 0; i < k; i++) ps.add(s.substring(i * len, (i + 1) * len));
            String u; if (rb()) { List<String> sh = new ArrayList<>(ps); Collections.shuffle(sh, rnd); u = String.join("", sh); } else { char[] c = s.toCharArray(); for (int i = c.length - 1; i > 0; i--) { int j = ri(0, i); char x = c[i]; c[i] = c[j]; c[j] = x; } u = new String(c); }
            List<String> pu = new ArrayList<>(); for (int i = 0; i < k; i++) pu.add(u.substring(i * len, (i + 1) * len)); List<String> a = new ArrayList<>(ps), b = new ArrayList<>(pu); Collections.sort(a); Collections.sort(b);
            same(a.equals(b), Layer4Problems.lc3365RearrangeKSubstringsToFormTargetString(s, u, k), s, u, k);
        }
    }
    // 3426 Manhattan Distances of All Arrangements: every set of k cells, every pair inside it
    static void p3426() {
        for (int m = 1; m <= 3; m++) for (int n = 1; m * n <= 9; n++) for (int k = 2; k <= m * n; k++) {
            int cells = m * n; long e = 0;
            for (int mask = 0; mask < (1 << cells); mask++) { if (Integer.bitCount(mask) != k) continue; for (int a = 0; a < cells; a++) if ((mask >> a & 1) == 1) for (int b = a + 1; b < cells; b++) if ((mask >> b & 1) == 1) e += Math.abs(a / n - b / n) + Math.abs(a % n - b % n); }
            same(e % 1_000_000_007L, Layer4Problems.lc3426ManhattanDistancesOfAllArrangementsOfPieces(m, n, k), m, n, k);
        }
    }
    // 3517 Smallest Palindromic Rearrangement I: every ordering of the letters that reads the same both ways, the smallest
    static void p3517() {
        for (int t = 0; t < 200; t++) {
            String h = rs(ri(0, 3), "abc"), mid = rb() ? rs(1, "abc") : ""; String s = h + mid + new StringBuilder(h).reverse(); if (s.isEmpty()) s = "a";
            TreeSet<String> all = new TreeSet<>(); perm1830("", s, all); String e = null; for (String x : all) if (pal(x)) { e = x; break; }
            same(e, Layer4Problems.lc3517SmallestPalindromicRearrangementI(s), s);
        }
    }
    // 3528 Unit Conversion I: multiply down the tree from unit 0 by recursion
    static void conv3528(int v, long amt, List<int[]>[] out, long[] res) { res[v] = amt; for (int[] e : out[v]) conv3528(e[1], amt * e[2] % 1_000_000_007L, out, res); }
    static void p3528() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[][] c = new int[n - 1][]; int[] order = perm(n); int z = 0; for (int i = 0; i < n; i++) if (order[i] == 0) z = i; order[z] = order[0]; order[0] = 0;
            for (int i = 1; i < n; i++) c[i - 1] = new int[]{order[ri(0, i - 1)], order[i], ri(1, 1000000000)};
            List<int[]>[] out = new List[n]; for (int i = 0; i < n; i++) out[i] = new ArrayList<>(); for (int[] x : c) out[x[0]].add(x); long[] r = new long[n]; conv3528(0, 1, out, r);
            int[] e = new int[n]; for (int i = 0; i < n; i++) e[i] = (int) r[i];
            List<int[]> sh = new ArrayList<>(Arrays.asList(c)); Collections.shuffle(sh, rnd);
            same(e, Layer4Problems.lc3528UnitConversionI(sh.toArray(new int[0][])), (Object) c);
        }
    }
    // 3597 Partition String: grow a piece letter by letter and cut when it is new
    static void p3597() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 25), t % 2 == 0 ? "a" : "ab"); Set<String> seen = new HashSet<>(); List<String> e = new ArrayList<>(); String cur = ""; for (char c : s.toCharArray()) { cur += c; if (seen.add(cur)) { e.add(cur); cur = ""; } } same(e, Layer4Problems.lc3597PartitionString(s), s); } }
    // 3690 Split and Merge Array Transformation: a search over lists, each move lifting out a stretch and putting it back anywhere
    static void p3690() {
        for (int t = 0; t < 100; t++) {
            int n = ri(1, 5); int[] a = ia(n, 1, t % 2 == 0 ? 2 : 5); int[] b = a.clone(); shuffle(b);
            Map<List<Integer>, Integer> d = new HashMap<>(); ArrayDeque<List<Integer>> q = new ArrayDeque<>(); d.put(list(a), 0); q.add(list(a));
            while (!q.isEmpty()) { List<Integer> s = q.poll(); for (int l = 0; l < n; l++) for (int r = l; r < n; r++) { List<Integer> rest = new ArrayList<>(s.subList(0, l)); rest.addAll(s.subList(r + 1, n)); List<Integer> piece = s.subList(l, r + 1); for (int at = 0; at <= rest.size(); at++) { List<Integer> u = new ArrayList<>(rest); u.addAll(at, piece); if (!d.containsKey(u)) { d.put(u, d.get(s) + 1); q.add(u); } } } }
            same(d.get(list(b)), Layer4Problems.lc3690SplitAndMergeArrayTransformation(copy(a), copy(b)), a, b);
        }
    }
    // 3761 Mirror Pairs: every pair, the first value's digits reversed against the second
    static void p3761() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 30 : 200); for (int i = 0; i < a.length; i++) if (t % 3 == 0 && rb()) a[i] *= 10; int e = -1;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (Long.parseLong(new StringBuilder(String.valueOf(a[i])).reverse().toString()) == a[j] && (e < 0 || j - i < e)) e = j - i;
            same(e, Layer4Problems.lc3761MinimumAbsoluteDistanceBetweenMirrorPairs(copy(a)), a);
        }
    }
    // 187 Repeated DNA Sequences: count every ten-letter window in a map
    static void p187() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 40), t % 2 == 0 ? "AC" : "ACGT"); Map<String, Integer> c = new HashMap<>(); for (int i = 0; i + 10 <= s.length(); i++) c.merge(s.substring(i, i + 10), 1, Integer::sum); List<String> e = new ArrayList<>(); for (Map.Entry<String, Integer> x : c.entrySet()) if (x.getValue() > 1) e.add(x.getKey()); Collections.sort(e); same(e, Layer4Problems.lc187RepeatedDnaSequences(s), s); } }
    // 327 Count of Range Sum: every stretch
    static void p327() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), t % 2 == 0 ? -5 : -1000000000, t % 2 == 0 ? 5 : 1000000000); if (t % 9 == 0) { a[0] = Integer.MIN_VALUE; a[a.length - 1] = Integer.MAX_VALUE; } int lo = ri(-10, 10), hi = ri(lo, 10); long e = 0; for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s >= lo && s <= hi) e++; } } same(e, Layer4Problems.lc327CountOfRangeSum(copy(a), lo, hi), a, lo, hi); } }
    // 352 Data Stream as Disjoint Intervals: keep the set of numbers and rebuild the runs on each ask
    static void p352() {
        for (int t = 0; t < 150; t++) {
            Layer4Problems.lc352SummaryRanges o = new Layer4Problems.lc352SummaryRanges(); TreeSet<Integer> s = new TreeSet<>();
            for (int k = 0; k < 30; k++) { int v = ri(0, 25); s.add(v); o.addNum(v); List<List<Integer>> e = new ArrayList<>(); Integer st = null, prev = null; for (int x : s) { if (st == null) st = x; else if (x != prev + 1) { e.add(Arrays.asList(st, prev)); st = x; } prev = x; } e.add(Arrays.asList(st, prev)); same(e, lists(o.getIntervals()), s); }
        }
    }
    // 355 Design Twitter: one list of every post; each feed scans it from the newest
    static void p355() {
        for (int t = 0; t < 150; t++) {
            Layer4Problems.lc355Twitter o = new Layer4Problems.lc355Twitter(); List<int[]> posts = new ArrayList<>(); Set<Long> fol = new HashSet<>(); int tid = 0; List<String> ops = new ArrayList<>();
            for (int k = 0; k < 50; k++) {
                int op = ri(0, 3), a = ri(1, 4), b = ri(1, 4);
                if (op == 0) { posts.add(new int[]{a, tid}); o.postTweet(a, tid); ops.add("post " + a + " " + tid); tid++; }
                else if (op == 1) { if (a != b) fol.add((long) a * 10 + b); o.follow(a, b); ops.add("follow " + a + " " + b); }
                else if (op == 2) { fol.remove((long) a * 10 + b); o.unfollow(a, b); ops.add("unfollow " + a + " " + b); }
                else { List<Integer> e = new ArrayList<>(); for (int i = posts.size() - 1; i >= 0 && e.size() < 10; i--) { int u = posts.get(i)[0]; if (u == a || fol.contains((long) a * 10 + u)) e.add(posts.get(i)[1]); } same(e, o.getNewsFeed(a), ops, "feed", a); }
            }
        }
    }
    // 363 Max Sum of Rectangle No Larger Than K: every rectangle
    static void p363() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 5), C = ri(1, 5); int[][] m = grid(R, C, -10, 10); int k = ri(-10, 30); long best = Long.MIN_VALUE;
            for (int r1 = 0; r1 < R; r1++) for (int r2 = r1; r2 < R; r2++) for (int c1 = 0; c1 < C; c1++) for (int c2 = c1; c2 < C; c2++) { long s = 0; for (int i = r1; i <= r2; i++) for (int j = c1; j <= c2; j++) s += m[i][j]; if (s <= k) best = Math.max(best, s); }
            if (best == Long.MIN_VALUE) { t--; continue; }
            same(best, Layer4Problems.lc363MaxSumOfRectangleNoLargerThanK(copy(m), k), m, k);
        }
    }
    // 407 Trapping Rain Water II: each cell's water level is the lowest of its neighbours' levels, found by repeating until nothing drops
    static void p407() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 7), C = ri(1, 7); int[][] h = grid(R, C, 0, t % 2 == 0 ? 4 : 20); int[][] lv = new int[R][C];
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) lv[r][c] = (r == 0 || c == 0 || r == R - 1 || c == C - 1) ? h[r][c] : Integer.MAX_VALUE;
            boolean ch = true; while (ch) { ch = false; for (int r = 1; r < R - 1; r++) for (int c = 1; c < C - 1; c++) { int m = Math.min(Math.min(lv[r - 1][c], lv[r + 1][c]), Math.min(lv[r][c - 1], lv[r][c + 1])); int v = Math.max(h[r][c], m); if (v < lv[r][c]) { lv[r][c] = v; ch = true; } } }
            long e = 0; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) e += lv[r][c] - h[r][c];
            same(e, Layer4Problems.lc407TrappingRainWaterII(copy(h)), (Object) h);
        }
    }
    // 464 Can I Win: the full game tree over sets of used numbers
    static boolean win464(int used, int total, int max, int desired, Map<Integer, Boolean> memo) {
        Boolean m = memo.get(used); if (m != null) return m; boolean w = false;
        for (int i = 1; i <= max && !w; i++) if ((used >> i & 1) == 0) { if (total + i >= desired) w = true; else if (!win464(used | (1 << i), total + i, max, desired, memo)) w = true; }
        memo.put(used, w); return w;
    }
    static void p464() {
        for (int max = 1; max <= 10; max++) for (int d = 0; d <= 60; d += (max < 6 ? 1 : 3)) {
            boolean e = d <= 0 || (max * (max + 1) / 2 >= d && win464(0, 0, max, d, new HashMap<>()));
            same(e, Layer4Problems.lc464CanIWin(max, d), max, d);
        }
    }
    // 715 Range Module: a flag for each unit cell [i, i+1)
    static void p715() {
        for (int t = 0; t < 150; t++) {
            Layer4Problems.lc715RangeModule o = new Layer4Problems.lc715RangeModule(); boolean[] on = new boolean[40]; List<String> ops = new ArrayList<>();
            for (int k = 0; k < 40; k++) {
                int l = ri(1, 38), r = ri(l + 1, 39), op = ri(0, 2);
                if (op == 0) { for (int i = l; i < r; i++) on[i] = true; o.addRange(l, r); ops.add("add " + l + " " + r); }
                else if (op == 1) { for (int i = l; i < r; i++) on[i] = false; o.removeRange(l, r); ops.add("remove " + l + " " + r); }
                else { boolean e = true; for (int i = l; i < r; i++) if (!on[i]) e = false; same(e, o.queryRange(l, r), ops, "query", l, r); }
            }
        }
    }

    // ---- problems 726 to 1802 (chunk 11)
    // 726 Number of Atoms: build a random formula together with its counts
    static String gen726(int d, Map<String, Integer> out, int mult) {
        String[] el = {"H", "He", "O", "Li", "Mg"}; StringBuilder sb = new StringBuilder();
        for (int i = ri(1, 3); i > 0; i--) {
            if (d > 0 && rnd.nextInt(3) == 0) { int k = ri(1, 4); Map<String, Integer> in = new HashMap<>(); sb.append('(').append(gen726(d - 1, in, 1)).append(')'); if (k > 1) sb.append(k); for (Map.Entry<String, Integer> e : in.entrySet()) out.merge(e.getKey(), e.getValue() * k * mult, Integer::sum); }
            else { String e = el[ri(0, el.length - 1)]; int k = ri(1, 12); sb.append(e); if (k > 1) sb.append(k); out.merge(e, k * mult, Integer::sum); }
        }
        return sb.toString();
    }
    static void p726() { for (int t = 0; t < 400; t++) { Map<String, Integer> c = new TreeMap<>(); String f = gen726(ri(0, 3), c, 1); StringBuilder e = new StringBuilder(); for (Map.Entry<String, Integer> x : c.entrySet()) e.append(x.getKey()).append(x.getValue() > 1 ? String.valueOf(x.getValue()) : ""); same(e.toString(), Layer4Problems.lc726NumberOfAtoms(f), f); } }
    // 793 Preimage Size of Factorial Zeroes: count every x whose factorial has k trailing zeros
    static long zeros793(long x) { long z = 0; for (long p = 5; p <= x; p *= 5) z += x / p; return z; }
    static void p793() { for (int k = 0; k <= 300; k++) { int c = 0; for (long x = 0; x <= 5L * k + 10; x++) if (zeros793(x) == k) c++; same(c, Layer4Problems.lc793PreimageSizeOfFactorialZeroesFunction(k), k); } }
    // 878 Nth Magical Number: count up through the numbers
    static void p878() { for (int t = 0; t < 300; t++) { int n = ri(1, 200), a = ri(2, 40), b = ri(2, 40); long x = 0; int c = 0; while (c < n) { x++; if (x % a == 0 || x % b == 0) c++; } same(x % 1_000_000_007L, Layer4Problems.lc878NthMagicalNumber(n, a, b), n, a, b); } }
    // 899 Orderly Queue: a search over every text reachable by moving one of the first k letters to the end
    static void p899() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 7), t % 2 == 0 ? "ab" : "abcd"); int k = ri(1, s.length()); Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(s); seen.add(s); String best = s;
            while (!q.isEmpty()) { String u = q.poll(); if (u.compareTo(best) < 0) best = u; for (int i = 0; i < k; i++) { String w = u.substring(0, i) + u.substring(i + 1) + u.charAt(i); if (seen.add(w)) q.add(w); } }
            same(best, Layer4Problems.lc899OrderlyQueue(s, k), s, k);
        }
    }
    // 911 Online Election: for each query, count the votes so far; the tied leader with the latest vote wins
    static void p911() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 12); int[] per = ia(n, 0, 3); int[] tm = distinct(n, 0, 100); Arrays.sort(tm); Layer4Problems.lc911TopVotedCandidate o = new Layer4Problems.lc911TopVotedCandidate(per.clone(), tm.clone());
            for (int s = 0; s < 15; s++) { int q = ri(tm[0], 110); int[] c = new int[4], last = new int[4]; Arrays.fill(last, -1); for (int i = 0; i < n && tm[i] <= q; i++) { c[per[i]]++; last[per[i]] = i; } int b = -1; for (int p = 0; p < 4; p++) if (c[p] > 0 && (b < 0 || c[p] > c[b] || (c[p] == c[b] && last[p] > last[b]))) b = p; same(b, o.q(q), per, tm, q); }
        }
    }
    // 1044 Longest Duplicate Substring: the longest length found twice by trying every pair of starts; any such piece is right
    static void p1044() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(2, 20), t % 2 == 0 ? "ab" : "abc"); int L = 0;
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) { int k = 0; while (j + k < s.length() && s.charAt(i + k) == s.charAt(j + k)) k++; L = Math.max(L, k); }
            String g = Layer4Problems.lc1044LongestDuplicateSubstring(s); boolean ok = g != null && g.length() == L && (L == 0 || s.indexOf(g) != s.lastIndexOf(g));
            check(ok, "input", s, "longest", L, "got", g);
        }
    }
    // 1051 Height Checker: compare with a sorted copy
    static void p1051() { for (int t = 0; t < 400; t++) { int[] h = ia(ri(1, 15), 1, 100); int[] s = sorted(h); long e = 0; for (int i = 0; i < h.length; i++) if (h[i] != s[i]) e++; same(e, Layer4Problems.lc1051HeightChecker(copy(h)), h); } }
    // 1147 Longest Chunked Palindrome: the best over every matching end piece, by recursion on the middle
    static int chunk1147(String s) { if (s.isEmpty()) return 0; int best = 1; for (int len = 1; 2 * len <= s.length(); len++) if (s.substring(0, len).equals(s.substring(s.length() - len))) best = Math.max(best, 2 + chunk1147(s.substring(len, s.length() - len))); return best; }
    static void p1147() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 16), t % 2 == 0 ? "ab" : "a"); same(chunk1147(s), Layer4Problems.lc1147LongestChunkedPalindromeDecomposition(s), s); } }
    // 1177 Can Make Palindrome from Substring: count the letters with odd counts in each piece
    static void p1177() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 15), "abcd"); int[][] q = new int[ri(1, 6)][]; boolean[] e = new boolean[q.length];
            for (int i = 0; i < q.length; i++) { int l = ri(0, s.length() - 1), r = ri(l, s.length() - 1), k = ri(0, 3); q[i] = new int[]{l, r, k}; int[] c = new int[26]; for (int j = l; j <= r; j++) c[s.charAt(j) - 'a']++; int odd = 0; for (int x : c) odd += x % 2; e[i] = odd / 2 <= k; }
            same(e, Layer4Problems.lc1177CanMakePalindromeFromSubstring(s, copy(q)), s, q);
        }
    }
    // 1187 Make Array Strictly Increasing: try every choice of keeping or replacing each value
    static int best1187;
    static void dfs1187(int[] a, int[] b, int i, long last, int used) { if (used >= best1187) return; if (i == a.length) { best1187 = used; return; } if (a[i] > last) dfs1187(a, b, i + 1, a[i], used); for (int v : b) if (v > last) dfs1187(a, b, i + 1, v, used + 1); }
    static void p1187() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 6), 0, 10), b = ia(ri(1, 5), 0, 10); best1187 = Integer.MAX_VALUE; dfs1187(a, b, 0, Long.MIN_VALUE, 0); same(best1187 == Integer.MAX_VALUE ? -1 : best1187, Layer4Problems.lc1187MakeArrayStrictlyIncreasing(copy(a), copy(b)), a, b); } }
    // 1201 Ugly Number III: count up through the numbers
    static void p1201() { for (int t = 0; t < 300; t++) { int n = ri(1, 150), a = ri(1, 20), b = ri(1, 20), c = ri(1, 20); long x = 0; int k = 0; while (k < n) { x++; if (x % a == 0 || x % b == 0 || x % c == 0) k++; } same(x, Layer4Problems.lc1201UglyNumberIII(n, a, b, c), n, a, b, c); } }
    // 1292 Largest Square With Sum at most Threshold: every square
    static void p1292() { for (int t = 0; t < 300; t++) { int R = ri(1, 6), C = ri(1, 6); int[][] m = grid(R, C, 0, 10); int th = ri(0, 80); long e = 0; for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) for (int k = 1; r + k <= R && c + k <= C; k++) { long s = 0; for (int i = r; i < r + k; i++) for (int j = c; j < c + k; j++) s += m[i][j]; if (s <= th) e = Math.max(e, k); } same(e, Layer4Problems.lc1292MaximumSideLengthOfASquareWithSumLessThanOrEqualToThreshold(copy(m), th), m, th); } }
    // 1340 Jump Game V: the longest jump path from each place by memoised recursion
    static int jump1340(int[] a, int d, int i, int[] memo) { if (memo[i] > 0) return memo[i]; int b = 1; for (int j = 0; j < a.length; j++) { if (j == i || Math.abs(j - i) > d || a[j] >= a[i]) continue; boolean clear = true; for (int k = Math.min(i, j) + 1; k < Math.max(i, j); k++) if (a[k] >= a[i]) clear = false; if (clear) b = Math.max(b, 1 + jump1340(a, d, j, memo)); } return memo[i] = b; }
    static void p1340() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 8); int d = ri(1, a.length); int[] memo = new int[a.length]; long e = 0; for (int i = 0; i < a.length; i++) e = Math.max(e, jump1340(a, d, i, memo)); same(e, Layer4Problems.lc1340JumpGameV(copy(a), d), a, d); } }
    // 1358 Substrings Containing All Three Characters: every piece
    static void p1358() { for (int t = 0; t < 400; t++) { String s = rs(ri(3, 20), "abc"); long e = 0; for (int i = 0; i < s.length(); i++) { boolean[] h = new boolean[3]; for (int j = i; j < s.length(); j++) { h[s.charAt(j) - 'a'] = true; if (h[0] && h[1] && h[2]) e++; } } same(e, Layer4Problems.lc1358NumberOfSubstringsContainingAllThreeCharacters(s), s); } }
    // 1363 Largest Multiple of Three: every non-empty subset, its digits in falling order, the largest value that three divides
    static void p1363() {
        for (int t = 0; t < 300; t++) {
            int[] d = ia(ri(1, 10), 0, 9); java.math.BigInteger best = null;
            for (int m = 1; m < (1 << d.length); m++) { List<Integer> l = new ArrayList<>(); int s = 0; for (int i = 0; i < d.length; i++) if ((m >> i & 1) == 1) { l.add(d[i]); s += d[i]; } if (s % 3 != 0) continue; l.sort(Collections.reverseOrder()); StringBuilder sb = new StringBuilder(); for (int x : l) sb.append(x); java.math.BigInteger v = new java.math.BigInteger(sb.toString()); if (best == null || v.compareTo(best) > 0) best = v; }
            same(best == null ? "" : best.toString(), Layer4Problems.lc1363LargestMultipleOfThree(copy(d)), d);
        }
    }
    // 1367 Linked List in Binary Tree: every downward path from every node
    static boolean down1367(Layer2.TreeNode t, int[] v, int i) { if (i == v.length) return true; if (t == null || t.val != v[i]) return false; return down1367(t.left, v, i + 1) || down1367(t.right, v, i + 1); }
    static void p1367() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 15), 1, 2); int[] v = ia(ri(1, 4), 1, 2); boolean e = false; for (Layer2.TreeNode x : nodes(r)) if (down1367(x, v, 0)) e = true;
            same(e, Layer4Problems.lc1367LinkedListInBinaryTree(node(v), copyTree(r)), levels(r), v);
        }
    }
    // 1373 Maximum Sum BST: test each subtree's inorder walk for strict growth
    static void p1373() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = t % 3 == 0 ? rbstN(ri(1, 12), -20, 20) : rtree(ri(1, 12), -5, 5); if (t % 3 == 0) { List<Layer2.TreeNode> ns = nodes(r); ns.get(ri(0, ns.size() - 1)).val += ri(-10, 10); }
            long e = 0; for (Layer2.TreeNode x : nodes(r)) { List<Integer> v = in(x); boolean ok = true; for (int i = 1; i < v.size(); i++) if (v.get(i) <= v.get(i - 1)) ok = false; if (ok) { long s = 0; for (int y : v) s += y; e = Math.max(e, s); } }
            same(e, Layer4Problems.lc1373MaximumSumBstInBinaryTree(copyTree(r)), levels(r));
        }
    }
    // 1381 Custom Stack With Increment: a plain list
    static void p1381() {
        for (int t = 0; t < 150; t++) {
            int max = ri(1, 6); Layer4Problems.lc1381CustomStack o = new Layer4Problems.lc1381CustomStack(max); List<Long> l = new ArrayList<>(); List<String> ops = new ArrayList<>();
            for (int s = 0; s < 40; s++) { int op = ri(0, 2); if (op == 0) { int x = ri(1, 100); if (l.size() < max) l.add((long) x); o.push(x); ops.add("push " + x); } else if (op == 1) { long e = l.isEmpty() ? -1 : l.remove(l.size() - 1); ops.add("pop"); same(e, o.pop(), ops); } else { int k = ri(1, 8), v = ri(1, 100); for (int i = 0; i < Math.min(k, l.size()); i++) l.set(i, l.get(i) + v); o.increment(k, v); ops.add("inc " + k + " " + v); } }
        }
    }
    // 1382 Balance a BST: same keys in order, and every node balanced
    static void p1382() { for (int t = 0; t < 400; t++) { Layer2.TreeNode r = rbstN(ri(1, 25), 1, 100); List<Integer> k = in(r); Layer2.TreeNode g = Layer4Problems.lc1382BalanceABinarySearchTree(copyTree(r)); check(in(g).equals(k) && balanced108(g), "input", levels(r), "got", levels(g)); } }
    // 1444 Ways of Cutting a Pizza: recursion over every cut, apples counted cell by cell
    static boolean apple1444(String[] p, int r1, int c1, int r2, int c2) { for (int i = r1; i <= r2; i++) for (int j = c1; j <= c2; j++) if (p[i].charAt(j) == 'A') return true; return false; }
    static long cut1444(String[] p, int r, int c, int k) {
        int R = p.length, C = p[0].length(); if (!apple1444(p, r, c, R - 1, C - 1)) return 0; if (k == 1) return 1; long w = 0;
        for (int nr = r + 1; nr < R; nr++) if (apple1444(p, r, c, nr - 1, C - 1)) w += cut1444(p, nr, c, k - 1);
        for (int nc = c + 1; nc < C; nc++) if (apple1444(p, r, c, R - 1, nc - 1)) w += cut1444(p, r, nc, k - 1);
        return w % 1_000_000_007L;
    }
    static void p1444() { for (int t = 0; t < 300; t++) { int R = ri(1, 5), C = ri(1, 5); String[] p = new String[R]; for (int i = 0; i < R; i++) p[i] = rs(C, "A.."); int k = ri(1, 4); same(cut1444(p, 0, 0, k), Layer4Problems.lc1444NumberOfWaysOfCuttingAPizza(copy(p), k), p, k); } }
    // 1467 Two Boxes With Equal Distinct Colours: every half of the labelled balls is one equally likely split
    static void p1467() {
        for (int t = 0; t < 200; t++) {
            int[] b = ia(ri(1, 4), 1, 3); int tot = 0; for (int x : b) tot += x; if (tot % 2 == 1 || tot > 10) { t--; continue; }
            int[] colour = new int[tot]; int at = 0; for (int c = 0; c < b.length; c++) for (int i = 0; i < b[c]; i++) colour[at++] = c;
            long good = 0, all = 0; for (int m = 0; m < (1 << tot); m++) { if (Integer.bitCount(m) != tot / 2) continue; boolean[] l = new boolean[b.length], r = new boolean[b.length]; for (int i = 0; i < tot; i++) if ((m >> i & 1) == 1) l[colour[i]] = true; else r[colour[i]] = true; int cl = 0, cr = 0; for (int c = 0; c < b.length; c++) { if (l[c]) cl++; if (r[c]) cr++; } all++; if (cl == cr) good++; }
            same((double) good / all, Layer4Problems.lc1467ProbabilityOfATwoBoxesHavingTheSameNumberOfDistinctBalls(b.clone()), b);
        }
    }
    // 1477 Two Non-overlapping Sub-arrays With Target Sum: every pair of separate stretches
    static void p1477() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, 4); int target = ri(1, 8); List<int[]> st = new ArrayList<>();
            for (int i = 0; i < a.length; i++) { int s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s == target) st.add(new int[]{i, j}); } }
            long e = -1; for (int[] x : st) for (int[] y : st) if (x[1] < y[0]) { long L = (x[1] - x[0] + 1) + (y[1] - y[0] + 1); if (e < 0 || L < e) e = L; }
            same(e, Layer4Problems.lc1477FindTwoNonOverlappingSubArraysEachWithTargetSum(copy(a), target), a, target);
        }
    }
    // 1478 Allocate Mailboxes: every choice of k mailbox spots, each house walking to the nearest
    static void p1478() {
        for (int t = 0; t < 200; t++) {
            int[] h = distinct(ri(1, 8), 1, 15); int k = ri(1, Math.min(3, h.length)); long best = Long.MAX_VALUE;
            for (int a = 1; a <= 15; a++) for (int b = (k >= 2 ? a + 1 : 16); b <= (k >= 2 ? 15 : 16); b++) for (int c = (k >= 3 ? b + 1 : 16); c <= (k >= 3 ? 15 : 16); c++) {
                long s = 0; for (int x : h) { long d = Math.abs(x - a); if (k >= 2) d = Math.min(d, Math.abs(x - b)); if (k >= 3) d = Math.min(d, Math.abs(x - c)); s += d; } best = Math.min(best, s);
            }
            same(best, Layer4Problems.lc1478AllocateMailboxes(copy(h), k), h, k);
        }
    }
    // 1505 Smallest Integer After k Adjacent Swaps: a search over every text reachable in at most k swaps
    static void p1505() {
        for (int t = 0; t < 200; t++) {
            String s = rs(ri(1, 6), t % 2 == 0 ? "019" : "0123456789"); int k = ri(1, 8); Set<String> seen = new HashSet<>(); List<String> layer = new ArrayList<>(); layer.add(s); seen.add(s); String best = s;
            for (int step = 0; step < k; step++) { List<String> nx = new ArrayList<>(); for (String u : layer) for (int i = 0; i + 1 < u.length(); i++) { char[] c = u.toCharArray(); char x = c[i]; c[i] = c[i + 1]; c[i + 1] = x; String w = new String(c); if (seen.add(w)) { nx.add(w); if (w.compareTo(best) < 0) best = w; } } layer = nx; }
            same(best, Layer4Problems.lc1505MinimumPossibleIntegerAfterAtMostKAdjacentSwapsOnDigits(s, k), s, k);
        }
    }
    // 1510 Stone Game IV: game recursion with a memo
    static boolean win1510(int n, Map<Integer, Boolean> memo) { if (memo.containsKey(n)) return memo.get(n); boolean w = false; for (int j = 1; j * j <= n && !w; j++) if (!win1510(n - j * j, memo)) w = true; memo.put(n, w); return w; }
    static void p1510() { Map<Integer, Boolean> memo = new HashMap<>(); for (int n = 1; n <= 400; n++) same(win1510(n, memo), Layer4Problems.lc1510StoneGameIV(n), n); }
    // 1569 Reorder Array to Get Same BST: every ordering builds a tree; count those with the same shape, less one
    static void p1569() {
        for (int t = 0; t < 100; t++) {
            int[] a = perm(ri(1, 7)); for (int i = 0; i < a.length; i++) a[i]++; Layer2.TreeNode base = null; for (int v : a) base = ins(base, v); long c = 0;
            for (List<Integer> p : allPerms(a)) { Layer2.TreeNode x = null; for (int v : p) x = ins(x, v); if (sameTree(x, base)) c++; }
            same(c - 1, Layer4Problems.lc1569NumberOfWaysToReorderArrayToGetSameBst(copy(a)), a);
        }
    }
    // 1589 Maximum Sum of Any Permutation: try every ordering of the values
    static void p1589() {
        for (int t = 0; t < 150; t++) {
            int[] a = ia(ri(1, 7), 0, 10); int[][] rq = new int[ri(1, 5)][]; for (int i = 0; i < rq.length; i++) { int l = ri(0, a.length - 1); rq[i] = new int[]{l, ri(l, a.length - 1)}; } long best = 0;
            for (List<Integer> p : allPerms(a)) { long s = 0; for (int[] r : rq) for (int j = r[0]; j <= r[1]; j++) s += p.get(j); best = Math.max(best, s); }
            same(best % 1_000_000_007L, Layer4Problems.lc1589MaximumSumObtainedOfAnyPermutation(copy(a), copy(rq)), a, rq);
        }
    }
    // 1648 Sell Diminishing-Valued Balls: sell one ball at a time from the colour with the most left
    static void p1648() {
        for (int t = 0; t < 300; t++) {
            int[] inv = ia(ri(1, 6), 1, t % 2 == 0 ? 10 : 1000); long tot = 0; for (int x : inv) tot += x; int orders = (int) Math.min(tot, ri(1, 400)); int[] c = inv.clone(); long e = 0;
            for (int s = 0; s < orders; s++) { int b = 0; for (int i = 1; i < c.length; i++) if (c[i] > c[b]) b = i; e = (e + c[b]) % 1_000_000_007L; c[b]--; }
            same(e, Layer4Problems.lc1648SellDiminishingValuedColoredBalls(copy(inv), orders), inv, orders);
        }
    }
    // 1703 Adjacent Swaps for K Consecutive Ones: a search over rows by neighbour swaps until k ones sit together
    static void p1703() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10); int[] a = ia(n, 0, 1); int ones = 0; for (int x : a) ones += x; if (ones == 0) { t--; continue; } int k = ri(1, ones);
            int start = 0; for (int i = 0; i < n; i++) start |= a[i] << i; int[] d = new int[1 << n]; Arrays.fill(d, -1); d[start] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(start); long e = -1;
            while (!q.isEmpty()) { int s = q.poll(); int run = 0; boolean ok = false; for (int i = 0; i < n; i++) { run = (s >> i & 1) == 1 ? run + 1 : 0; if (run >= k) ok = true; } if (ok) { e = d[s]; break; } for (int i = 0; i + 1 < n; i++) { int x = s >> i & 1, y = s >> (i + 1) & 1; if (x == y) continue; int u = s ^ (1 << i) ^ (1 << (i + 1)); if (d[u] < 0) { d[u] = d[s] + 1; q.add(u); } } }
            same(e, Layer4Problems.lc1703MinimumAdjacentSwapsForKConsecutiveOnes(copy(a), k), a, k);
        }
    }
    // 1712 Ways to Split Into Three: every pair of cuts
    static void p1712() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(3, 15), 0, t % 2 == 0 ? 3 : 10000); long e = 0; int n = a.length; for (int i = 1; i < n; i++) for (int j = i + 1; j < n; j++) { long x = 0, y = 0, z = 0; for (int p = 0; p < i; p++) x += a[p]; for (int p = i; p < j; p++) y += a[p]; for (int p = j; p < n; p++) z += a[p]; if (x <= y && y <= z) e++; } same(e, Layer4Problems.lc1712WaysToSplitArrayIntoThreeSubarrays(copy(a)), a); } }
    // 1766 Tree of Coprimes: climb from each node to the first ancestor with gcd 1
    static void p1766() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[][] e = treeEdges(n); int[] v = ia(n, 1, 50); int[] par = new int[n]; par[0] = -1;
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
            boolean[] seen = new boolean[n]; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); seen[0] = true; while (!q.isEmpty()) { int u = q.poll(); for (int w : adj.get(u)) if (!seen[w]) { seen[w] = true; par[w] = u; q.add(w); } }
            int[] ex = new int[n]; for (int x = 0; x < n; x++) { ex[x] = -1; for (int a = par[x]; a != -1; a = par[a]) if (gcd(v[a], v[x]) == 1) { ex[x] = a; break; } }
            same(ex, Layer4Problems.lc1766TreeOfCoprimes(copy(v), copy(e)), v, e);
        }
    }
    // 1802 Maximum Value at a Given Index: try values upward, the least array for each built place by place
    static void p1802() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10), idx = ri(0, n - 1), ms = ri(n, 60); long e = 1;
            for (long v = 1; ; v++) { long s = 0; for (int i = 0; i < n; i++) s += Math.max(1, v - Math.abs(i - idx)); if (s > ms) break; e = v; }
            same(e, Layer4Problems.lc1802MaximumValueAtAGivenIndexInABoundedArray(n, idx, ms), n, idx, ms);
        }
        same(1000000000L, Layer4Problems.lc1802MaximumValueAtAGivenIndexInABoundedArray(1, 0, 1000000000), 1, 0, 1000000000);
    }

    // ---- problems 1838 to 2389 (chunk 12)
    // 1838 Frequency of the Most Frequent Element: every subset, raised to its largest value within k
    static void p1838() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 10); int k = ri(0, 15), e = 0; for (int m = 1; m < (1 << a.length); m++) { long mx = 0, s = 0; int c = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { mx = Math.max(mx, a[i]); s += a[i]; c++; } if (mx * c - s <= k) e = Math.max(e, c); } same(e, Layer4Problems.lc1838FrequencyOfTheMostFrequentElement(copy(a), k), a, k); } }
    // 1850 Swaps to Reach the Kth Smallest Number: list the orderings to find the k-th next, then a search by neighbour swaps
    static void p1850() {
        for (int t = 0; t < 200; t++) {
            int n = ri(2, 6); int[] d = ia(n, 0, t % 2 == 0 ? 2 : 9); List<List<Integer>> all = allPerms(d); int at = all.indexOf(list(d)); if (at + 1 >= all.size()) { t--; continue; } int k = ri(1, Math.min(8, all.size() - 1 - at));
            StringBuilder sb = new StringBuilder(); for (int x : d) sb.append(x); String s = sb.toString(); StringBuilder tg = new StringBuilder(); for (int x : all.get(at + k)) tg.append(x); String goal = tg.toString();
            Map<String, Integer> dist = new HashMap<>(); ArrayDeque<String> q = new ArrayDeque<>(); q.add(s); dist.put(s, 0);
            while (!q.isEmpty() && !dist.containsKey(goal)) { String u = q.poll(); for (int i = 0; i + 1 < n; i++) { char[] c = u.toCharArray(); char x = c[i]; c[i] = c[i + 1]; c[i + 1] = x; String w = new String(c); if (!dist.containsKey(w)) { dist.put(w, dist.get(u) + 1); q.add(w); } } }
            same(dist.get(goal), Layer4Problems.lc1850MinimumAdjacentSwapsToReachTheKthSmallestNumber(s, k), s, k);
        }
    }
    // 1872 Stone Game VIII: the game itself; the row is always one merged stone then the untouched rest
    static long game1872(long[] pre, int i, int n, Map<Integer, Long> memo) { if (i >= n) return 0; Long m = memo.get(i); if (m != null) return m; long best = Long.MIN_VALUE; for (int j = i + 1; j <= n; j++) best = Math.max(best, pre[j] - game1872(pre, j, n, memo)); memo.put(i, best); return best; }
    static void p1872() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(2, 12), -10, 10); long[] pre = new long[a.length + 1]; for (int i = 0; i < a.length; i++) pre[i + 1] = pre[i] + a[i]; same(game1872(pre, 1, a.length, new HashMap<>()), Layer4Problems.lc1872StoneGameVIII(copy(a)), a); } }
    // 1889 Minimum Space Wasted: put each package in each supplier's smallest box that fits
    static void p1889() {
        for (int t = 0; t < 300; t++) {
            int[] pk = ia(ri(1, 8), 1, 20); int[][] bx = new int[ri(1, 4)][]; for (int i = 0; i < bx.length; i++) bx[i] = distinct(ri(1, 4), 1, 25); long best = -1;
            for (int[] b : bx) { long w = 0; boolean ok = true; for (int p : pk) { int s = Integer.MAX_VALUE; for (int x : b) if (x >= p) s = Math.min(s, x); if (s == Integer.MAX_VALUE) ok = false; else w += s - p; } if (ok && (best < 0 || w < best)) best = w; }
            same(best < 0 ? -1 : best % 1_000_000_007L, Layer4Problems.lc1889MinimumSpaceWastedFromPackaging(copy(pk), copy(bx)), pk, bx);
        }
    }
    // 1898 Maximum Removable Characters: try removal counts from the top down
    static void p1898() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), "ab"); String p = ""; for (int i = 0; i < s.length(); i++) if (rnd.nextInt(3) == 0) p += s.charAt(i); int[] rem = distinct(ri(1, s.length()), 0, s.length() - 1); long e = 0;
            for (int k = rem.length; k >= 0; k--) { boolean[] gone = new boolean[s.length()]; for (int i = 0; i < k; i++) gone[rem[i]] = true; int j = 0; for (int i = 0; i < s.length() && j < p.length(); i++) if (!gone[i] && s.charAt(i) == p.charAt(j)) j++; if (j == p.length()) { e = k; break; } }
            same(e, Layer4Problems.lc1898MaximumNumberOfRemovableCharacters(s, p, copy(rem)), s, p, rem);
        }
    }
    // 1916 Ways to Build Rooms: every ordering of the rooms, kept when each comes after its parent
    static void p1916() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 7); int[] pr = new int[n]; pr[0] = -1; for (int i = 1; i < n; i++) pr[i] = ri(0, i - 1); int[] ids = new int[n]; for (int i = 0; i < n; i++) ids[i] = i; long c = 0;
            for (List<Integer> o : allPerms(ids)) { int[] pos = new int[n]; for (int i = 0; i < n; i++) pos[o.get(i)] = i; boolean ok = true; for (int i = 1; i < n; i++) if (pos[pr[i]] > pos[i]) ok = false; if (ok) c++; }
            same(c % 1_000_000_007L, Layer4Problems.lc1916CountWaysToBuildRoomsInAnAntColony(copy(pr)), pr);
        }
    }
    // 1923 Longest Common Subpath: every stretch of the first path, looked for in every other path
    static void p1923() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 4); int[][] p = new int[ri(2, 4)][]; for (int i = 0; i < p.length; i++) { int L = ri(1, 10); p[i] = new int[L]; for (int j = 0; j < L; j++) { p[i][j] = ri(0, n - 1); if (j > 0 && p[i][j] == p[i][j - 1]) p[i][j] = (p[i][j] + 1) % Math.max(2, n); } }
            long best = 0; for (int i = 0; i < p[0].length; i++) for (int j = i; j < p[0].length; j++) { List<Integer> w = list(Arrays.copyOfRange(p[0], i, j + 1)); boolean all = true; for (int[] q : p) if (Collections.indexOfSubList(list(q), w) < 0) all = false; if (all) best = Math.max(best, w.size()); }
            same(best, Layer4Problems.lc1923LongestCommonSubpath(Math.max(n, 2), copy(p)), n, p);
        }
    }
    // 1932 Merge BSTs: a search over every order of grafting a tree onto a matching leaf; any valid merged tree counts
    static boolean merge1932(List<Layer2.TreeNode> ts, Layer2.TreeNode[] out) {
        if (ts.size() == 1) { if (isBST(ts.get(0), Long.MIN_VALUE, Long.MAX_VALUE)) { out[0] = ts.get(0); return true; } return false; }
        for (int a = 0; a < ts.size(); a++) for (Layer2.TreeNode leaf : nodes(ts.get(a))) { if (leaf.left != null || leaf.right != null) continue; for (int b = 0; b < ts.size(); b++) if (b != a && ts.get(b).val == leaf.val) {
            List<Layer2.TreeNode> nx = new ArrayList<>(); Layer2.TreeNode A = copyTree(ts.get(a)); for (Layer2.TreeNode x : nodes(A)) if (x.left == null && x.right == null && x.val == leaf.val) { x.left = copyTree(ts.get(b).left); x.right = copyTree(ts.get(b).right); break; }
            nx.add(A); for (int c = 0; c < ts.size(); c++) if (c != a && c != b) nx.add(ts.get(c)); if (merge1932(nx, out)) return true; } }
        return false;
    }
    static void p1932() {
        for (int t = 0; t < 300; t++) {
            Layer2.TreeNode big = rbstN(ri(2, 9), 1, 20); List<Layer2.TreeNode> parts = new ArrayList<>();
            for (Layer2.TreeNode x : nodes(big)) if (x.left != null || x.right != null) parts.add(new Layer2.TreeNode(x.val, x.left == null ? null : new Layer2.TreeNode(x.left.val), x.right == null ? null : new Layer2.TreeNode(x.right.val)));
            if (t % 3 == 0) { List<Layer2.TreeNode> ns = new ArrayList<>(); for (Layer2.TreeNode p : parts) ns.addAll(nodes(p)); Layer2.TreeNode x = ns.get(ri(0, ns.size() - 1)); x.val = ri(1, 20); }
            Set<Integer> roots = new HashSet<>(); boolean dup = false; for (Layer2.TreeNode p : parts) if (!roots.add(p.val)) dup = true; if (dup) { t--; continue; }
            Collections.shuffle(parts, rnd); List<Layer2.TreeNode> in1 = new ArrayList<>(); for (Layer2.TreeNode p : parts) in1.add(copyTree(p));
            Layer2.TreeNode[] e = {null}; boolean can = merge1932(new ArrayList<>(parts), e);
            List<Layer2.TreeNode> in2 = new ArrayList<>(); for (Layer2.TreeNode p : parts) in2.add(copyTree(p));
            Layer2.TreeNode g = Layer4Problems.lc1932MergeBstsToCreateSingleBst(in2);
            boolean ok = can ? g != null && isBST(g, Long.MIN_VALUE, Long.MAX_VALUE) && sameTree(g, e[0]) : g == null;
            List<List<Integer>> show = new ArrayList<>(); for (Layer2.TreeNode p : in1) show.add(levels(p));
            check(ok, "input", show, "possible", can, "got", levels(g));
        }
    }
    // 1938 Maximum Genetic Difference: climb from the node to the root trying every gene on the way
    static void p1938() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[] order = perm(n); int[] par = new int[n]; par[order[0]] = -1; for (int i = 1; i < n; i++) par[order[i]] = order[ri(0, i - 1)];
            int[][] q = new int[ri(1, 6)][]; int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) { q[i] = new int[]{ri(0, n - 1), ri(0, 200000)}; int b = 0; for (int x = q[i][0]; x != -1; x = par[x]) b = Math.max(b, x ^ q[i][1]); e[i] = b; }
            same(e, Layer4Problems.lc1938MaximumGeneticDifferenceQuery(copy(par), copy(q)), par, q);
        }
    }
    // 1993 Operations on Tree: plain loops over the lock table, descendants found by climbing from every node
    static void p1993() {
        for (int t = 0; t < 150; t++) {
            int n = ri(1, 8); int[] par = new int[n]; par[0] = -1; for (int i = 1; i < n; i++) par[i] = ri(0, i - 1); int[] lk = new int[n];
            Layer4Problems.lc1993LockingTree o = new Layer4Problems.lc1993LockingTree(par.clone()); List<String> ops = new ArrayList<>();
            for (int s = 0; s < 30; s++) {
                int op = ri(0, 2), v = ri(0, n - 1), u = ri(1, 3); boolean e;
                if (op == 0) { e = lk[v] == 0; if (e) lk[v] = u; ops.add("lock " + v + " " + u); same(e, o.lock(v, u), ops); }
                else if (op == 1) { e = lk[v] == u; if (e) lk[v] = 0; ops.add("unlock " + v + " " + u); same(e, o.unlock(v, u), ops); }
                else {
                    boolean anc = false; for (int x = v; x != -1; x = par[x]) if (lk[x] != 0) anc = true; boolean desc = false;
                    for (int w = 0; w < n; w++) if (w != v && lk[w] != 0) for (int x = par[w]; x != -1; x = par[x]) if (x == v) desc = true;
                    e = !anc && desc; if (e) { for (int w = 0; w < n; w++) for (int x = par[w]; x != -1; x = par[x]) if (x == v) lk[w] = 0; lk[v] = u; }
                    ops.add("upgrade " + v + " " + u); same(e, o.upgrade(v, u), ops);
                }
            }
        }
    }
    // 1998 GCD Sort: places are linked when their values share a factor; each linked group must hold the values sorting puts there
    static void p1998() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 10), 2, t % 2 == 0 ? 15 : 60); int n = a.length; int[] comp = new int[n]; Arrays.fill(comp, -1); int c = 0;
            for (int s = 0; s < n; s++) { if (comp[s] >= 0) continue; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); comp[s] = c; while (!q.isEmpty()) { int u = q.poll(); for (int v = 0; v < n; v++) if (comp[v] < 0 && gcd(a[u], a[v]) > 1) { comp[v] = c; q.add(v); } } c++; }
            int[] s = sorted(a); boolean e = true; for (int g = 0; g < c; g++) { List<Integer> x = new ArrayList<>(), y = new ArrayList<>(); for (int i = 0; i < n; i++) if (comp[i] == g) { x.add(a[i]); y.add(s[i]); } Collections.sort(x); Collections.sort(y); if (!x.equals(y)) e = false; }
            same(e, Layer4Problems.lc1998GcdSortOfAnArray(copy(a)), a);
        }
    }
    // 2009 Make Array Continuous: try every run of n values and keep the distinct values already inside it
    static void p2009() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 10), 1, 20); int n = a.length; Set<Integer> s = new HashSet<>(list(a)); int keep = 0; for (int st = -n; st <= 21; st++) { int c = 0; for (int v = st; v < st + n; v++) if (s.contains(v)) c++; keep = Math.max(keep, c); } same(n - keep, Layer4Problems.lc2009MinimumNumberOfOperationsToMakeArrayContinuous(copy(a)), a); } }
    // 2023 Pairs of Strings Joining to Target: every ordered pair of different places
    static void p2023() { for (int t = 0; t < 400; t++) { String[] a = rsa(ri(2, 8), 1, 3, "ab"); String g = rs(ri(2, 5), "ab"); long e = 0; for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) if (i != j && (a[i] + a[j]).equals(g)) e++; same(e, Layer4Problems.lc2023NumberOfPairsOfStringsWithConcatenationEqualToTarget(copy(a), g), a, g); } }
    // 2040 Kth Smallest Product of Two Sorted Arrays: all products, sorted
    static void p2040() {
        for (int t = 0; t < 300; t++) {
            int[] a = sortedArr(ri(1, 8), t % 2 == 0 ? -5 : -100000, t % 2 == 0 ? 5 : 100000), b = sortedArr(ri(1, 8), t % 2 == 0 ? -5 : -100000, t % 2 == 0 ? 5 : 100000);
            List<Long> p = new ArrayList<>(); for (int x : a) for (int y : b) p.add((long) x * y); Collections.sort(p); long k = ri(1, p.size());
            same(p.get((int) k - 1), Layer4Problems.lc2040KthSmallestProductOfTwoSortedArrays(copy(a), copy(b), k), a, b, k);
        }
    }
    // 2070 Most Beautiful Item for Each Query: scan every item per query
    static void p2070() { for (int t = 0; t < 300; t++) { int[][] it = new int[ri(1, 8)][]; for (int i = 0; i < it.length; i++) it[i] = new int[]{ri(1, 20), ri(1, 50)}; int[] q = ia(ri(1, 6), 1, 25); int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) for (int[] x : it) if (x[0] <= q[i]) e[i] = Math.max(e[i], x[1]); same(e, Layer4Problems.lc2070MostBeautifulItemForEachQuery(copy(it), copy(q)), it, q); } }
    // 2071 Maximum Tasks You Can Assign: every matching of tasks to workers, each with or without a pill
    static int best2071(int[] tk, int[] w, boolean[] used, int i, int pills, int st) { if (i == tk.length) return 0; int b = best2071(tk, w, used, i + 1, pills, st); for (int j = 0; j < w.length; j++) if (!used[j]) { used[j] = true; if (w[j] >= tk[i]) b = Math.max(b, 1 + best2071(tk, w, used, i + 1, pills, st)); else if (pills > 0 && w[j] + st >= tk[i]) b = Math.max(b, 1 + best2071(tk, w, used, i + 1, pills - 1, st)); used[j] = false; } return b; }
    static void p2071() { for (int t = 0; t < 300; t++) { int[] tk = ia(ri(1, 5), 1, 20), w = ia(ri(1, 5), 0, 20); int pills = ri(0, 3), st = ri(0, 10); same((long) best2071(tk, w, new boolean[w.length], 0, pills, st), Layer4Problems.lc2071MaximumNumberOfTasksYouCanAssign(copy(tk), copy(w), pills, st), tk, w, pills, st); } }
    // 2096 Step-By-Step Directions: a search over the tree as a graph, remembering each move
    static void p2096() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtreeDistinct(ri(2, 15)); int n = size(r); int s = ri(1, n), d = ri(1, n); if (s == d) { t--; continue; }
            Map<Integer, Layer2.TreeNode> byVal = new HashMap<>(); Map<Integer, Integer> parent = new HashMap<>(); for (Layer2.TreeNode x : nodes(r)) { byVal.put(x.val, x); if (x.left != null) parent.put(x.left.val, x.val); if (x.right != null) parent.put(x.right.val, x.val); }
            Map<Integer, String> path = new HashMap<>(); path.put(s, ""); ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s);
            while (!q.isEmpty()) { int u = q.poll(); Layer2.TreeNode x = byVal.get(u); Object[][] nx = {{parent.get(u), "U"}, {x.left == null ? null : x.left.val, "L"}, {x.right == null ? null : x.right.val, "R"}}; for (Object[] m : nx) if (m[0] != null && !path.containsKey((Integer) m[0])) { path.put((Integer) m[0], path.get(u) + m[1]); q.add((Integer) m[0]); } }
            same(path.get(d), Layer4Problems.lc2096StepByStepDirectionsFromABinaryTreeNodeToAnother(copyTree(r), s, d), levels(r), s, d);
        }
    }
    // 2106 Maximum Fruits Harvested: every reach to the left and right that fits in k steps
    static void p2106() {
        for (int t = 0; t < 400; t++) {
            int[] pos = distinct(ri(1, 8), 0, 30); Arrays.sort(pos); int[][] f = new int[pos.length][]; for (int i = 0; i < pos.length; i++) f[i] = new int[]{pos[i], ri(1, 20)}; int st = ri(0, 30), k = ri(0, 20); long e = 0;
            for (int L = 0; L <= k; L++) for (int R = 0; R <= k; R++) { if (Math.min(2 * L + R, 2 * R + L) > k) continue; long s = 0; for (int[] x : f) if (x[0] >= st - L && x[0] <= st + R) s += x[1]; e = Math.max(e, s); }
            same(e, Layer4Problems.lc2106MaximumFruitsHarvestedAfterAtMostKSteps(copy(f), st, k), f, st, k);
        }
    }
    // 2131 Longest Palindrome From Two-Letter Words: every ordering of every subset of words, joined and tested
    static int best2131;
    static void dfs2131(String[] w, boolean[] used, String cur) { if (cur.length() > best2131 && pal(cur)) best2131 = cur.length(); for (int i = 0; i < w.length; i++) if (!used[i]) { used[i] = true; dfs2131(w, used, cur + w[i]); used[i] = false; } }
    static void p2131() { for (int t = 0; t < 200; t++) { String[] w = new String[ri(1, 6)]; for (int i = 0; i < w.length; i++) w[i] = rs(2, t % 2 == 0 ? "ab" : "abc"); best2131 = 0; dfs2131(w, new boolean[w.length], ""); same((long) best2131, Layer4Problems.lc2131LongestPalindromeByConcatenatingTwoLetterWords(copy(w)), (Object) w); } }
    // 2132 Stamping the Grid: mark every cell under every stamp that fits on empty cells, then look for an empty cell left bare
    static void p2132() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 0, t % 3 == 0 ? 1 : 5); for (int[] row : g) for (int j = 0; j < row.length; j++) row[j] = row[j] == 1 ? 1 : 0; int h = ri(1, R), w = ri(1, C); boolean[][] cov = new boolean[R][C];
            for (int r = 0; r + h <= R; r++) for (int c = 0; c + w <= C; c++) { boolean ok = true; for (int i = r; i < r + h; i++) for (int j = c; j < c + w; j++) if (g[i][j] == 1) ok = false; if (ok) for (int i = r; i < r + h; i++) for (int j = c; j < c + w; j++) cov[i][j] = true; }
            boolean e = true; for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (g[i][j] == 0 && !cov[i][j]) e = false;
            same(e, Layer4Problems.lc2132StampingTheGrid(copy(g), h, w), g, h, w);
        }
    }
    // 2146 K Highest Ranked Items: distances by a search, then a sort by the four keys
    static void p2146() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 6), C = ri(1, 6); int[][] g = grid(R, C, 0, 6); int sr = ri(0, R - 1), sc = ri(0, C - 1); if (g[sr][sc] == 0) g[sr][sc] = 1; int lo = ri(1, 6), hi = ri(lo, 6), k = ri(1, 6);
            int[][] d = new int[R][C]; for (int[] x : d) Arrays.fill(x, -1); d[sr][sc] = 0; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc});
            while (!q.isEmpty()) { int[] u = q.poll(); for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int r = u[0] + m[0], c = u[1] + m[1]; if (r >= 0 && c >= 0 && r < R && c < C && g[r][c] != 0 && d[r][c] < 0) { d[r][c] = d[u[0]][u[1]] + 1; q.add(new int[]{r, c}); } } }
            List<int[]> it = new ArrayList<>(); for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (d[r][c] >= 0 && g[r][c] > 1 && g[r][c] >= lo && g[r][c] <= hi) it.add(new int[]{d[r][c], g[r][c], r, c});
            it.sort((x, y) -> { for (int i = 0; i < 4; i++) if (x[i] != y[i]) return Integer.compare(x[i], y[i]); return 0; });
            List<List<Integer>> e = new ArrayList<>(); for (int i = 0; i < Math.min(k, it.size()); i++) e.add(Arrays.asList(it.get(i)[2], it.get(i)[3]));
            List<List<Integer>> got = new ArrayList<>(); for (int[] x : Layer4Problems.lc2146KHighestRankedItemsWithinAPriceRange(copy(g), new int[]{lo, hi}, new int[]{sr, sc}, k)) got.add(list(x));
            same(e, got, g, lo, hi, sr, sc, k);
        }
    }
    // 2179 Count Good Triplets: every triple of values, their order checked in both rows
    static void p2179() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 10); int[] a = perm(n), b = perm(n); int[] pa = new int[n], pb = new int[n]; for (int i = 0; i < n; i++) { pa[a[i]] = i; pb[b[i]] = i; } long e = 0;
            for (int x = 0; x < n; x++) for (int y = 0; y < n; y++) for (int z = 0; z < n; z++) if (pa[x] < pa[y] && pa[y] < pa[z] && pb[x] < pb[y] && pb[y] < pb[z]) e++;
            same(e, Layer4Problems.lc2179CountGoodTripletsInAnArray(copy(a), copy(b)), a, b);
        }
    }
    // 2271 Maximum White Tiles Covered by a Carpet: lay the carpet from every start and count the white tiles under it
    static void p2271() {
        for (int t = 0; t < 300; t++) {
            List<int[]> tl = new ArrayList<>(); int x = ri(1, 5); for (int i = ri(1, 5); i > 0; i--) { int len = ri(1, 5); tl.add(new int[]{x, x + len - 1}); x += len + ri(1, 4); }
            Collections.shuffle(tl, rnd); int[][] tiles = tl.toArray(new int[0][]); int cl = ri(1, 15); long e = 0;
            for (int s = 0; s <= x; s++) { long c = 0; for (int[] y : tiles) for (int p = y[0]; p <= y[1]; p++) if (p >= s && p < s + cl) c++; e = Math.max(e, c); }
            same(e, Layer4Problems.lc2271MaximumWhiteTilesCoveredByACarpet(copy(tiles), cl), tiles, cl);
        }
    }
    // 2306 Naming a Company: every ordered pair of ideas, first letters swapped, both new names free
    static void p2306() {
        for (int t = 0; t < 300; t++) {
            Set<String> s = new LinkedHashSet<>(); int n = ri(1, 10); while (s.size() < n) s.add(rs(1, "abc") + rs(ri(1, 2), "xy")); String[] w = s.toArray(new String[0]); long e = 0;
            for (int i = 0; i < w.length; i++) for (int j = 0; j < w.length; j++) if (i != j) { String a = w[j].charAt(0) + w[i].substring(1), b = w[i].charAt(0) + w[j].substring(1); if (!s.contains(a) && !s.contains(b)) e++; }
            same(e, Layer4Problems.lc2306NamingACompany(copy(w)), (Object) w);
        }
    }
    // 2333 Minimum Sum of Squared Difference: every way to spend the changes over the gaps
    static long best2333(int[] d, int i, long k) { if (i == d.length) { return 0; } long b = Long.MAX_VALUE; for (long use = 0; use <= Math.min(k, d[i]); use++) { long x = d[i] - use; b = Math.min(b, x * x + best2333(d, i + 1, k - use)); } return b; }
    static void p2333() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5); int[] a = ia(n, 0, 8), b = ia(n, 0, 8); int k1 = ri(0, 6), k2 = ri(0, 6); int[] d = new int[n]; for (int i = 0; i < n; i++) d[i] = Math.abs(a[i] - b[i]);
            same(best2333(d, 0, k1 + k2), Layer4Problems.lc2333MinimumSumOfSquaredDifference(copy(a), copy(b), k1, k2), a, b, k1, k2);
        }
    }
    // 2336 Smallest Number in Infinite Set: a TreeSet holding 1 to 1000
    static void p2336() {
        for (int t = 0; t < 150; t++) {
            Layer4Problems.lc2336SmallestInfiniteSet o = new Layer4Problems.lc2336SmallestInfiniteSet(); TreeSet<Integer> s = new TreeSet<>(); for (int i = 1; i <= 1000; i++) s.add(i); List<String> ops = new ArrayList<>();
            for (int k = 0; k < 40; k++) { if (rb()) { ops.add("pop"); same(s.pollFirst(), o.popSmallest(), ops); } else { int v = ri(1, 15); s.add(v); o.addBack(v); ops.add("add " + v); } }
        }
    }
    // 2389 Longest Subsequence With Limited Sum: every subset per query
    static void p2389() { for (int t = 0; t < 200; t++) { int[] a = ia(ri(1, 10), 1, 10); int[] q = ia(ri(1, 5), 1, 40); int[] e = new int[q.length]; for (int i = 0; i < q.length; i++) for (int m = 0; m < (1 << a.length); m++) { int s = 0; for (int j = 0; j < a.length; j++) if ((m >> j & 1) == 1) s += a[j]; if (s <= q[i]) e[i] = Math.max(e[i], Integer.bitCount(m)); } same(e, Layer4Problems.lc2389LongestSubsequenceWithLimitedSum(copy(a), copy(q)), a, q); } }

    // ---- problems 2398 to 2799 (chunk 13)
    // 2398 Maximum Robots Within Budget: every stretch
    static void p2398() { for (int t = 0; t < 400; t++) { int n = ri(1, 12); int[] c = ia(n, 1, 20), r = ia(n, 1, 10); long b = rl(1, 200); int e = 0; for (int i = 0; i < n; i++) { long mx = 0, s = 0; for (int j = i; j < n; j++) { mx = Math.max(mx, c[j]); s += r[j]; if (mx + (j - i + 1) * s <= b) e = Math.max(e, j - i + 1); } } same(e, Layer4Problems.lc2398MaximumNumberOfRobotsWithinBudget(copy(c), copy(r), b), c, r, b); } }
    // 2442 Distinct Integers After Reverse: a HashSet of each value and its reversed digits
    static void p2442() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 120 : 1000000); Set<Integer> s = new HashSet<>(); for (int x : a) { s.add(x); s.add(Integer.parseInt(new StringBuilder(String.valueOf(x)).reverse().toString())); } same(s.size(), Layer4Problems.lc2442CountNumberOfDistinctIntegersAfterReverseOperations(copy(a)), a); } }
    // 2467 Most Profitable Path: Bob's path by parents, then every root-to-leaf path of Alice added up second by second
    static void p2467() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[][] e = treeEdges(n); int[] amt = new int[n]; for (int i = 0; i < n; i++) amt[i] = 2 * ri(-50, 50); int bob = ri(1, n - 1);
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
            int[] par = new int[n]; Arrays.fill(par, -2); par[0] = -1; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); List<Integer> ord = new ArrayList<>(); while (!q.isEmpty()) { int u = q.poll(); ord.add(u); for (int w : adj.get(u)) if (par[w] == -2) { par[w] = u; q.add(w); } }
            int[] bt = new int[n]; Arrays.fill(bt, Integer.MAX_VALUE); int tt = 0; for (int v = bob; v != -1; v = par[v]) bt[v] = tt++;
            long best = Long.MIN_VALUE;
            for (int leaf = 1; leaf < n; leaf++) { boolean isLeaf = true; for (int w : adj.get(leaf)) if (par[w] == leaf) isLeaf = false; if (!isLeaf) continue; List<Integer> path = new ArrayList<>(); for (int v = leaf; v != -1; v = par[v]) path.add(0, v); long inc = 0; for (int s = 0; s < path.size(); s++) { int v = path.get(s); inc += s < bt[v] ? amt[v] : s == bt[v] ? amt[v] / 2 : 0; } best = Math.max(best, inc); }
            same(best, Layer4Problems.lc2467MostProfitablePathInATree(copy(e), bob, copy(amt)), e, bob, amt);
        }
    }
    // 2513 Minimize the Maximum of Two Arrays: try maxima upward; split 1..x into numbers only the first list may use, only the second, or both
    static void p2513() {
        for (int t = 0; t < 400; t++) {
            int d1 = ri(2, 8), d2 = ri(2, 8), u1 = ri(1, 15), u2 = ri(1, 15); long x = 1;
            for (; ; x++) { int a = 0, b = 0, both = 0; for (int v = 1; v <= x; v++) { boolean ok1 = v % d1 != 0, ok2 = v % d2 != 0; if (ok1 && ok2) both++; else if (ok1) a++; else if (ok2) b++; } if (Math.max(0, u1 - a) + Math.max(0, u2 - b) <= both) break; }
            same(x, Layer4Problems.lc2513MinimizeTheMaximumOfTwoArrays(d1, d2, u1, u2), d1, d2, u1, u2);
        }
    }
    // 2514 Count Anagrams: count each word's distinct orderings by listing them (few cases: the method tests 10^9+7 for primality on every inverse, which is slow)
    static void p2514() {
        for (int t = 0; t < 60; t++) {
            String[] w = rsa(ri(1, 4), 1, 5, t % 2 == 0 ? "ab" : "abc"); long e = 1;
            for (String x : w) { int[] c = new int[x.length()]; for (int i = 0; i < c.length; i++) c[i] = x.charAt(i); e = e * allPerms(c).size() % 1_000_000_007L; }
            same(e, Layer4Problems.lc2514CountAnagrams(String.join(" ", w)), String.join(" ", w));
        }
    }
    // 2528 Maximize the Minimum Powered City: every way to place the k new stations
    static long best2528;
    static void place2528(int[] st, int r, int k, int from) { if (k == 0 || from == st.length) { if (k == 0) { long m = Long.MAX_VALUE; for (int i = 0; i < st.length; i++) { long p = 0; for (int j = Math.max(0, i - r); j <= Math.min(st.length - 1, i + r); j++) p += st[j]; m = Math.min(m, p); } best2528 = Math.max(best2528, m); } return; } for (int i = from; i < st.length; i++) { st[i]++; place2528(st, r, k - 1, i); st[i]--; } }
    static void p2528() { for (int t = 0; t < 300; t++) { int[] st = ia(ri(1, 6), 0, 5); int r = ri(0, 3), k = ri(0, 4); best2528 = 0; place2528(st.clone(), r, k, 0); same(best2528, Layer4Problems.lc2528MaximizeTheMinimumPoweredCity(copy(st), r, k), st, r, k); } }
    // 2537 Count Good Subarrays: every stretch, counting equal pairs
    static void p2537() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 3); int k = ri(1, 8); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { int pr = 0; for (int x = i; x <= j; x++) for (int y = x + 1; y <= j; y++) if (a[x] == a[y]) pr++; if (pr >= k) e++; } same(e, Layer4Problems.lc2537CountTheNumberOfGoodSubarrays(copy(a), k), a, k); } }
    // 2555 Maximize Win From Two Segments: every pair of segment starts, counting prizes under either
    static void p2555() { for (int t = 0; t < 300; t++) { int[] p = sortedArr(ri(1, 12), 1, 20); int k = ri(0, 6); long e = 0; for (int a = 0; a <= 20; a++) for (int b = a; b <= 20; b++) { long c = 0; for (int x : p) if ((x >= a && x <= a + k) || (x >= b && x <= b + k)) c++; e = Math.max(e, c); } same(e, Layer4Problems.lc2555MaximizeWinFromTwoSegments(copy(p), k), p, k); } }
    // 2560 House Robber IV: every set of houses with no neighbours side by side, at least k of them
    static void p2560() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 20); int k = ri(1, (a.length + 1) / 2); long e = Long.MAX_VALUE; for (int m = 0; m < (1 << a.length); m++) { if ((m & (m >> 1)) != 0 || Integer.bitCount(m) < k) continue; long mx = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) mx = Math.max(mx, a[i]); e = Math.min(e, mx); } same(e, Layer4Problems.lc2560HouseRobberIV(copy(a), k), a, k); } }
    // 2588 Beautiful Subarrays: every stretch whose xor is zero
    static void p2588() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 0, t % 2 == 0 ? 3 : 1000000); long e = 0; for (int i = 0; i < a.length; i++) { int x = 0; for (int j = i; j < a.length; j++) { x ^= a[j]; if (x == 0) e++; } } same(e, Layer4Problems.lc2588CountTheNumberOfBeautifulSubarrays(copy(a)), a); } }
    // 2594 Minimum Time to Repair Cars: try times upward; each mechanic fixes the most cars c with rank times c squared within it
    static void p2594() { for (int t = 0; t < 300; t++) { int[] r = ia(ri(1, 5), 1, 10); int cars = ri(1, 20); long T = 1; for (; ; T++) { long f = 0; for (int x : r) { long c = 0; while ((long) x * (c + 1) * (c + 1) <= T) c++; f += c; } if (f >= cars) break; } same(T, Layer4Problems.lc2594MinimumTimeToRepairCars(copy(r), cars), r, cars); } }
    // 2659 Make Array Empty: run the queue move by move
    static void p2659() { for (int t = 0; t < 400; t++) { int[] a = distinct(ri(1, 12), -50, 50); ArrayDeque<Integer> q = new ArrayDeque<>(list(a)); long e = 0; while (!q.isEmpty()) { int m = Collections.min(q); int f = q.pollFirst(); e++; if (f != m) q.addLast(f); } same(e, Layer4Problems.lc2659MakeArrayEmpty(copy(a)), a); } }
    // 2747 Count Zero Request Servers: for each query, scan every log
    static void p2747() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); int[][] lg = new int[ri(1, 10)][]; for (int i = 0; i < lg.length; i++) lg[i] = new int[]{ri(1, n), ri(1, 30)}; int x = ri(1, 10); int[] q = ia(ri(1, 6), x + 1, 35); int[] e = new int[q.length];
            for (int i = 0; i < q.length; i++) { Set<Integer> busy = new HashSet<>(); for (int[] l : lg) if (l[1] >= q[i] - x && l[1] <= q[i]) busy.add(l[0]); e[i] = n - busy.size(); }
            same(e, Layer4Problems.lc2747CountZeroRequestServers(n, copy(lg), x, copy(q)), n, lg, x, q);
        }
    }
    // 2762 Continuous Subarrays: every stretch, its largest and smallest
    static void p2762() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 15), 1, t % 2 == 0 ? 4 : 10); long e = 0; for (int i = 0; i < a.length; i++) { int lo = a[i], hi = a[i]; for (int j = i; j < a.length; j++) { lo = Math.min(lo, a[j]); hi = Math.max(hi, a[j]); if (hi - lo <= 2) e++; } } same(e, Layer4Problems.lc2762ContinuousSubarrays(copy(a)), a); } }
    // 2772 Make All Elements Zero: try every count of windows at every start
    static void p2772() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), k = ri(1, n); int[] a = ia(n, 0, 3); int w = n - k + 1, total = 1; for (int i = 0; i < w; i++) total *= 4; boolean e = false;
            for (int c = 0; c < total && !e; c++) { int[] b = a.clone(); int x = c; for (int s = 0; s < w; s++) { int cnt = x % 4; x /= 4; for (int i = s; i < s + k; i++) b[i] -= cnt; } boolean z = true; for (int v : b) if (v != 0) z = false; if (z) e = true; }
            same(e, Layer4Problems.lc2772ApplyOperationsToMakeAllArrayElementsEqualToZero(copy(a), k), a, k);
        }
    }
    // 2779 Maximum Beauty After the Operation: try every meeting value
    static void p2779() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 0, 30); int k = ri(0, 6), e = 0; for (int v = -10; v <= 40; v++) { int c = 0; for (int x : a) if (Math.abs(x - v) <= k) c++; e = Math.max(e, c); } same(e, Layer4Problems.lc2779MaximumBeautyOfAnArrayAfterApplyingOperation(copy(a), k), a, k); } }
    // 2781 Longest Valid Substring: every stretch, checked for every forbidden word
    static void p2781() { for (int t = 0; t < 300; t++) { String w = rs(ri(1, 15), "ab"); List<String> f = Arrays.asList(rsa(ri(1, 3), 1, 3, "ab")); int e = 0; for (int i = 0; i < w.length(); i++) for (int j = i; j <= w.length(); j++) { String s = w.substring(i, j); boolean ok = true; for (String x : f) if (s.contains(x)) ok = false; if (ok) e = Math.max(e, j - i); } same(e, Layer4Problems.lc2781LengthOfTheLongestValidSubstring(w, f), w, f); } }
    // 2791 Paths That Can Form a Palindrome: every pair of nodes, the letters on the path between them counted
    static void p2791() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); List<Integer> par = new ArrayList<>(); par.add(-1); for (int i = 1; i < n; i++) par.add(ri(0, i - 1)); String s = rs(n, t % 2 == 0 ? "ab" : "abc"); long e = 0;
            for (int u = 0; u < n; u++) for (int v = u + 1; v < n; v++) {
                List<Integer> au = new ArrayList<>(); for (int x = u; x != -1; x = par.get(x)) au.add(x); int l = v; while (!au.contains(l)) l = par.get(l);
                int[] c = new int[26]; for (int x = u; x != l; x = par.get(x)) c[s.charAt(x) - 'a']++; for (int x = v; x != l; x = par.get(x)) c[s.charAt(x) - 'a']++;
                int odd = 0; for (int y : c) odd += y % 2; if (odd <= 1) e++;
            }
            same(e, Layer4Problems.lc2791CountPathsThatCanFormAPalindromeInATree(par, s), par, s);
        }
    }
    // 2799 Count Complete Subarrays: every stretch with a HashSet
    static void p2799() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 4); int all = new HashSet<>(list(a)).size(); long e = 0; for (int i = 0; i < a.length; i++) { Set<Integer> s = new HashSet<>(); for (int j = i; j < a.length; j++) { s.add(a[j]); if (s.size() == all) e++; } } same(e, Layer4Problems.lc2799CountCompleteSubarraysInAnArray(copy(a)), a); } }

    // ---- problems 2809 to 3261 (chunk 14)
    // 2809 Minimum Time to Make Array Sum At Most x: every sequence of resets, one per second
    static boolean reach2809(long[] a, int[] b, int t, long x) { if (t == 0) { long s = 0; for (long v : a) s += v; return s <= x; } for (int i = 0; i < a.length; i++) { long[] c = a.clone(); for (int j = 0; j < c.length; j++) c[j] += b[j]; c[i] = 0; if (reach2809(c, b, t - 1, x)) return true; } return false; }
    static void p2809() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 4); int[] a = ia(n, 1, 10), b = ia(n, 0, 5); int x = ri(0, 40); int e = -1;
            for (int s = 0; s <= n + 1 && e < 0; s++) { long[] st = new long[n]; for (int i = 0; i < n; i++) st[i] = a[i]; if (reach2809(st, b, s, x)) e = s; }
            same(e, Layer4Problems.lc2809MinimumTimeToMakeArraySumAtMostX(list(a), list(b), x), a, b, x);
        }
    }
    // 2842 K-Subsequences With Maximum Beauty: every set of k places with different letters
    static void p2842() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 12), t % 2 == 0 ? "abc" : "abcde"); int k = ri(1, 5); int[] f = new int[26]; for (char c : s.toCharArray()) f[c - 'a']++; long best = -1, cnt = 0;
            for (int m = 0; m < (1 << s.length()); m++) { if (Integer.bitCount(m) != k) continue; int used = 0; long b = 0; boolean ok = true; for (int i = 0; i < s.length(); i++) if ((m >> i & 1) == 1) { int c = s.charAt(i) - 'a'; if ((used >> c & 1) == 1) ok = false; used |= 1 << c; b += f[c]; } if (!ok) continue; if (b > best) { best = b; cnt = 0; } if (b == best) cnt++; }
            same(cnt % 1_000_000_007L, Layer4Problems.lc2842CountKSubsequencesOfAStringWithMaximumBeauty(s, k), s, k);
        }
    }
    // 2851 String Transformation: count move sequences by the total rotation, step by step
    static void p2851() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6); String s = rs(n, t % 2 == 0 ? "ab" : "a"); int off = ri(0, n - 1); String u = s.substring(n - off) + s.substring(0, n - off); if (t % 5 == 0) u = rs(n, "ab"); long k = ri(1, 15);
            long[] w = new long[n]; w[0] = 1; for (int step = 0; step < k; step++) { long[] nx = new long[n]; for (int r = 0; r < n; r++) for (int l = 1; l < n; l++) nx[(r + l) % n] = (nx[(r + l) % n] + w[r]) % 1_000_000_007L; w = nx; }
            long e = 0; for (int r = 0; r < n; r++) if ((s.substring(n - r) + s.substring(0, n - r)).equals(u)) e = (e + w[r]) % 1_000_000_007L;
            same(e, Layer4Problems.lc2851StringTransformation(s, u, k), s, u, k);
        }
    }
    // 2866 Beautiful Towers II: for each peak, the tallest heights falling away from it
    static void p2866() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 5 : 1000000000); int n = a.length; long best = 0;
            for (int p = 0; p < n; p++) { long s = a[p]; long h = a[p]; for (int j = p - 1; j >= 0; j--) { h = Math.min(h, a[j]); s += h; } h = a[p]; for (int j = p + 1; j < n; j++) { h = Math.min(h, a[j]); s += h; } best = Math.max(best, s); }
            same(best, Layer4Problems.lc2866BeautifulTowersII(list(a)), a);
        }
    }
    // 2875 Minimum Size Subarray in Infinite Array: every start in one copy and every length up to the target
    static void p2875() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 6), 1, 5); int target = ri(1, 40); long e = -1; for (int st = 0; st < a.length; st++) { long s = 0; for (int L = 1; L <= target; L++) { s += a[(st + L - 1) % a.length]; if (s == target && (e < 0 || L < e)) e = L; if (s >= target) break; } } same(e, Layer4Problems.lc2875MinimumSizeSubarrayInInfiniteArray(copy(a), target), a, target); } }
    // 2876 Count Visited Nodes: walk from each node until a node repeats
    static void p2876() { for (int t = 0; t < 400; t++) { int n = ri(2, 12); List<Integer> e = new ArrayList<>(); for (int i = 0; i < n; i++) { int v = ri(0, n - 1); if (v == i) v = (v + 1) % n; e.add(v); } int[] ex = new int[n]; for (int s = 0; s < n; s++) { Set<Integer> seen = new HashSet<>(); int v = s; while (seen.add(v)) v = e.get(v); ex[s] = seen.size(); } same(ex, Layer4Problems.lc2876CountVisitedNodesInADirectedGraph(e), e); } }
    // 2929 Distribute Candies II: three loops
    static void p2929() { for (int n = 1; n <= 30; n++) for (int lim = 1; lim <= 30; lim += 2) { long e = 0; for (int a = 0; a <= lim; a++) for (int b = 0; b <= lim; b++) { int c = n - a - b; if (c >= 0 && c <= lim) e++; } same(e, Layer4Problems.lc2929DistributeCandiesAmongChildrenII(n, lim), n, lim); } }
    // 2935 Maximum Strong Pair XOR II: every pair, a value with itself included
    static void p2935() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 20 : 1 << 20); int e = 0; for (int x : a) for (int y : a) if (Math.abs(x - y) <= Math.min(x, y)) e = Math.max(e, x ^ y); same(e, Layer4Problems.lc2935MaximumStrongPairXorII(copy(a)), a); } }
    // 2944 Minimum Coins for Fruits: every set of bought fruit, kept when every fruit is bought or given free
    static void p2944() {
        for (int t = 0; t < 300; t++) {
            int[] p = ia(ri(1, 12), 1, 20); int n = p.length; long best = Long.MAX_VALUE;
            for (int m = 1; m < (1 << n); m++) { long c = 0; boolean[] got = new boolean[n + 1]; for (int j = 1; j <= n; j++) if ((m >> (j - 1) & 1) == 1) { c += p[j - 1]; for (int i = j; i <= Math.min(n, 2 * j); i++) got[i] = true; } boolean all = true; for (int i = 1; i <= n; i++) if (!got[i]) all = false; if (all) best = Math.min(best, c); }
            same(best, Layer4Problems.lc2944MinimumNumberOfCoinsForFruits(copy(p)), p);
        }
    }
    // 2954 Infection Sequences: count orders over sets of the infected, each step infecting a neighbour of the infected
    static void p2954() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10); int[] sick = distinct(ri(1, n - 1), 0, n - 1); Arrays.sort(sick); int start = 0; for (int x : sick) start |= 1 << x;
            long[] ways = new long[1 << n]; ways[start] = 1;
            for (int m = 0; m < (1 << n); m++) { if (ways[m] == 0 || (m & start) != start) continue; for (int i = 0; i < n; i++) if ((m >> i & 1) == 0 && ((i > 0 && (m >> (i - 1) & 1) == 1) || (i + 1 < n && (m >> (i + 1) & 1) == 1))) ways[m | 1 << i] = (ways[m | 1 << i] + ways[m]) % 1_000_000_007L; }
            same(ways[(1 << n) - 1], Layer4Problems.lc2954CountTheNumberOfInfectionSequences(n, copy(sick)), n, sick);
        }
    }
    // 2959 Sets of Closing Branches: every set of open branches, shortest roads by relaxation among them
    static void p2959() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 6); int[][] rd = new int[ri(0, 8)][]; for (int i = 0; i < rd.length; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (n > 1) while (v == u) v = ri(0, n - 1); rd[i] = new int[]{u, v, ri(1, 10)}; } if (n == 1) rd = new int[0][]; int md = ri(1, 20), e = 0;
            for (int open = 0; open < (1 << n); open++) {
                long[][] d = new long[n][n]; for (long[] r : d) Arrays.fill(r, Long.MAX_VALUE / 4); for (int i = 0; i < n; i++) d[i][i] = 0;
                for (int rep = 0; rep < n; rep++) for (int[] r : rd) if ((open >> r[0] & 1) == 1 && (open >> r[1] & 1) == 1) for (int s = 0; s < n; s++) { d[s][r[1]] = Math.min(d[s][r[1]], d[s][r[0]] + r[2]); d[s][r[0]] = Math.min(d[s][r[0]], d[s][r[1]] + r[2]); }
                boolean ok = true; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if ((open >> i & 1) == 1 && (open >> j & 1) == 1 && d[i][j] > md) ok = false; if (ok) e++;
            }
            same(e, Layer4Problems.lc2959NumberOfPossibleSetsOfClosingBranches(n, md, copy(rd)), n, md, rd);
        }
    }
    // 2962 Max Element at Least K Times: every stretch
    static void p2962() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 4); int k = ri(1, 4); int mx = 0; for (int x : a) mx = Math.max(mx, x); long e = 0; for (int i = 0; i < a.length; i++) { int c = 0; for (int j = i; j < a.length; j++) { if (a[j] == mx) c++; if (c >= k) e++; } } same(e, Layer4Problems.lc2962CountSubarraysWhereMaxElementAppearsAtLeastKTimes(copy(a), k), a, k); } }
    // 2967 Make Array Equalindromic: try every palindromic target up to 2000
    static void p2967() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, t % 2 == 0 ? 30 : 1000); long e = Long.MAX_VALUE; for (int p = 1; p <= 2000; p++) { if (!pal(String.valueOf(p))) continue; long s = 0; for (int x : a) s += Math.abs(x - p); e = Math.min(e, s); } same(e, Layer4Problems.lc2967MinimumCostToMakeArrayEqualindromic(copy(a)), a); } }
    // 2968 Maximize Frequency Score: every subset, moved to its cheapest common value
    static void p2968() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 10), 1, 15); long k = rl(0, 20); int e = 0; for (int m = 1; m < (1 << a.length); m++) { long best = Long.MAX_VALUE; for (int v = 1; v <= 15; v++) { long c = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) c += Math.abs(a[i] - v); best = Math.min(best, c); } if (best <= k) e = Math.max(e, Integer.bitCount(m)); } same(e, Layer4Problems.lc2968ApplyOperationsToMaximizeFrequencyScore(copy(a), k), a, k); } }
    // 2975 Maximum Square Area by Removing Fences: every pair of kept fences in both directions
    static void p2975() {
        for (int t = 0; t < 300; t++) {
            int m = ri(3, 20), n = ri(3, 20); int[] h = distinct(ri(1, Math.min(5, m - 2)), 2, m - 1), v = distinct(ri(1, Math.min(5, n - 2)), 2, n - 1);
            List<Integer> hs = new ArrayList<>(list(h)), vs = new ArrayList<>(list(v)); hs.add(1); hs.add(m); vs.add(1); vs.add(n); long best = -1;
            for (int a : hs) for (int b : hs) for (int c : vs) for (int d : vs) if (a < b && c < d && b - a == d - c) best = Math.max(best, (long) (b - a) * (b - a));
            same(best, Layer4Problems.lc2975MaximumSquareAreaByRemovingFencesFromAField(m, n, copy(h), copy(v)), m, n, h, v);
        }
    }
    // 2977 Minimum Cost to Convert String II: shortest change costs by relaxation, then a recursion over where the next piece ends
    static long conv2977(String s, String u, int i, Map<String, Map<String, Long>> d, Map<Integer, Long> memo) {
        if (i == s.length()) return 0; Long m = memo.get(i); if (m != null) return m; long INF = Long.MAX_VALUE / 4, best = INF;
        if (s.charAt(i) == u.charAt(i)) best = conv2977(s, u, i + 1, d, memo);
        for (int j = i + 1; j <= s.length(); j++) { String a = s.substring(i, j), b = u.substring(i, j); if (d.containsKey(a) && d.get(a).containsKey(b)) { long r = conv2977(s, u, j, d, memo); if (r < INF) best = Math.min(best, d.get(a).get(b) + r); } }
        memo.put(i, best); return best;
    }
    static void p2977() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); String s = rs(n, "ab"), u = rs(n, "ab"); int m = ri(0, 6); String[] o = new String[m], c = new String[m]; int[] cost = new int[m];
            for (int i = 0; i < m; i++) { int L = ri(1, 3); o[i] = rs(L, "ab"); c[i] = rs(L, "ab"); if (o[i].equals(c[i])) c[i] = (c[i].charAt(0) == 'a' ? "b" : "a") + c[i].substring(1); cost[i] = ri(1, 10); }
            Map<String, Map<String, Long>> d = new HashMap<>(); for (int i = 0; i < m; i++) { d.computeIfAbsent(o[i], x -> new HashMap<>()).merge(c[i], (long) cost[i], Math::min); d.computeIfAbsent(o[i], x -> new HashMap<>()).putIfAbsent(o[i], 0L); d.computeIfAbsent(c[i], x -> new HashMap<>()).putIfAbsent(c[i], 0L); }
            boolean ch = true; while (ch) { ch = false; for (String a : d.keySet()) for (String b : new ArrayList<>(d.get(a).keySet())) if (d.containsKey(b)) for (Map.Entry<String, Long> x : new ArrayList<>(d.get(b).entrySet())) { long v = d.get(a).get(b) + x.getValue(); if (v < d.get(a).getOrDefault(x.getKey(), Long.MAX_VALUE)) { d.get(a).put(x.getKey(), v); ch = true; } } }
            long r = conv2977(s, u, 0, d, new HashMap<>());
            same(r >= Long.MAX_VALUE / 4 ? -1 : r, Layer4Problems.lc2977MinimumCostToConvertStringII(s, u, copy(o), copy(c), copy(cost)), s, u, o, c, cost);
        }
    }
    // 3003 Maximize Partitions After Operations: every single change (or none), each cut greedily with a set of letters
    static int pieces3003(String s, int k) { int p = 0; Set<Character> cur = new HashSet<>(); for (char c : s.toCharArray()) { cur.add(c); if (cur.size() > k) { p++; cur.clear(); cur.add(c); } } return p + 1; }
    static void p3003() { for (int t = 0; t < 200; t++) { String s = rs(ri(1, 10), t % 2 == 0 ? "ab" : "abc"); int k = ri(1, 3); int e = pieces3003(s, k); for (int i = 0; i < s.length(); i++) for (char c = 'a'; c <= 'z'; c++) e = Math.max(e, pieces3003(s.substring(0, i) + c + s.substring(i + 1), k)); same(e, Layer4Problems.lc3003MaximizeTheNumberOfPartitionsAfterOperations(s, k), s, k); } }
    // 3007 Sum of Prices at most k: add up each number's priced bits until the total passes k
    static void p3007() { for (int t = 0; t < 300; t++) { long k = rl(1, 400); int x = ri(1, 8); long tot = 0, num = 0; while (true) { long nx = num + 1, p = 0; for (int b = x; b <= 40; b += x) if ((nx >> (b - 1) & 1) == 1) p++; if (tot + p > k) break; tot += p; num = nx; } same(num, Layer4Problems.lc3007MaximumNumberThatSumOfThePricesIsLessThanOrEqualToK(k, x), k, x); } }
    // 3008 Beautiful Indices II: every start of a against every start of b
    static void p3008() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 20), "ab"), a = rs(ri(1, 3), "ab"), b = rs(ri(1, 3), "ab"); int k = ri(1, 6); List<Integer> e = new ArrayList<>(); for (int i = 0; i + a.length() <= s.length(); i++) if (s.startsWith(a, i)) { boolean ok = false; for (int j = 0; j + b.length() <= s.length(); j++) if (s.startsWith(b, j) && Math.abs(i - j) <= k) ok = true; if (ok) e.add(i); } same(e, Layer4Problems.lc3008FindBeautifulIndicesInTheGivenArrayII(s, a, b, k), s, a, b, k); } }
    // 3017 Houses at a Certain Distance II: a search from every house over the street and the shortcut
    static void p3017() {
        for (int n = 2; n <= 12; n++) for (int x = 1; x <= n; x++) for (int y = 1; y <= n; y += 2) {
            long[] e = new long[n];
            for (int s = 1; s <= n; s++) { int[] d = new int[n + 1]; Arrays.fill(d, -1); d[s] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); while (!q.isEmpty()) { int u = q.poll(); List<Integer> nx = new ArrayList<>(); if (u > 1) nx.add(u - 1); if (u < n) nx.add(u + 1); if (u == x) nx.add(y); if (u == y) nx.add(x); for (int w : nx) if (d[w] < 0) { d[w] = d[u] + 1; q.add(w); } } for (int j = 1; j <= n; j++) if (j != s) e[d[j] - 1]++; }
            same(e, Layer4Problems.lc3017CountTheNumberOfHousesAtACertainDistanceII(n, x, y), n, x, y);
        }
    }
    // 3048 Earliest Second to Mark Indices I: a search over (second, values left, marked places)
    static void p3048() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 3), m = ri(1, 7); int[] a = ia(n, 0, 2), ci = new int[m]; for (int i = 0; i < m; i++) ci[i] = ri(1, n);
            Set<String> layer = new HashSet<>(); layer.add(Arrays.toString(a) + "|0"); int e = -1;
            for (int s = 1; s <= m && e < 0; s++) {
                Set<String> nx = new HashSet<>();
                for (String st : layer) { String[] p = st.split("\\|"); String[] vs = p[0].substring(1, p[0].length() - 1).split(", "); int[] v = new int[n]; for (int i = 0; i < n; i++) v[i] = Integer.parseInt(vs[i]); int mk = Integer.parseInt(p[1]);
                    nx.add(Arrays.toString(v) + "|" + mk);
                    for (int i = 0; i < n; i++) if (v[i] > 0) { int[] w = v.clone(); w[i]--; nx.add(Arrays.toString(w) + "|" + mk); }
                    int j = ci[s - 1] - 1; if (v[j] == 0) nx.add(Arrays.toString(v) + "|" + (mk | 1 << j)); }
                layer = nx; for (String st : layer) if (st.endsWith("|" + ((1 << n) - 1))) e = s;
            }
            same(e, Layer4Problems.lc3048EarliestSecondToMarkIndicesI(copy(a), copy(ci)), a, ci);
        }
    }
    // 3067 Connectable Servers: from each server, distances and first branches by a search, then every pair of servers
    static void p3067() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10); int[][] e = treeEdges(n); int[][] ew = new int[e.length][]; for (int i = 0; i < e.length; i++) ew[i] = new int[]{e[i][0], e[i][1], ri(1, 6)}; int sp = ri(1, 4);
            List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] x : ew) { adj.get(x[0]).add(new int[]{x[1], x[2]}); adj.get(x[1]).add(new int[]{x[0], x[2]}); }
            int[] ans = new int[n];
            for (int c = 0; c < n; c++) { long[] d = new long[n]; int[] br = new int[n]; Arrays.fill(d, -1); d[c] = 0; br[c] = -1; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(c); while (!q.isEmpty()) { int u = q.poll(); for (int[] w : adj.get(u)) if (d[w[0]] < 0) { d[w[0]] = d[u] + w[1]; br[w[0]] = u == c ? w[0] : br[u]; q.add(w[0]); } } for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) if (a != c && b != c && d[a] % sp == 0 && d[b] % sp == 0 && br[a] != br[b]) ans[c]++; }
            same(ans, Layer4Problems.lc3067CountPairsOfConnectableServersInAWeightedTreeNetwork(copy(ew), sp), ew, sp);
        }
    }
    // 3072 Distribute Elements Into Two Arrays II: count the larger values on each side by a scan
    static void p3072() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(3, 14), 1, t % 2 == 0 ? 4 : 1000000000); List<Integer> x = new ArrayList<>(), y = new ArrayList<>(); x.add(a[0]); y.add(a[1]);
            for (int i = 2; i < a.length; i++) { int gx = 0, gy = 0; for (int v : x) if (v > a[i]) gx++; for (int v : y) if (v > a[i]) gy++; if (gx > gy || (gx == gy && x.size() <= y.size())) x.add(a[i]); else y.add(a[i]); }
            List<Integer> e = new ArrayList<>(x); e.addAll(y); same(e, list(Layer4Problems.lc3072DistributeElementsIntoTwoArraysII(copy(a))), a);
        }
    }
    // 3097 Shortest Subarray With OR at Least K II: every stretch
    static void p3097() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 12), 0, t % 2 == 0 ? 8 : 1000); int k = ri(0, t % 2 == 0 ? 15 : 1023), e = -1; for (int i = 0; i < a.length; i++) { int o = 0; for (int j = i; j < a.length; j++) { o |= a[j]; if (o >= k) { if (e < 0 || j - i + 1 < e) e = j - i + 1; break; } } } same(e, Layer4Problems.lc3097ShortestSubarrayWithOrAtLeastKII(copy(a), k), a, k); } }
    // 3116 Kth Smallest Amount With One Coin: list the multiples of every coin, keep each amount once, sort
    static void p3116() { for (int t = 0; t < 300; t++) { int[] c = distinct(ri(1, 6), 1, 25); int k = ri(1, 60); TreeSet<Long> s = new TreeSet<>(); for (int x : c) for (long m = 1; m <= 60; m++) s.add(m * x); List<Long> l = new ArrayList<>(s); same(l.get(k - 1), Layer4Problems.lc3116KthSmallestAmountWithSingleDenominationCombination(copy(c), k), c, k); } }
    // 3180 and 3181 Maximum Total Reward: every subset taken in rising order, each value above the total before it
    static int reward318x(int[] a) { int best = 0; for (int m = 0; m < (1 << a.length); m++) { List<Integer> l = new ArrayList<>(); for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) l.add(a[i]); Collections.sort(l); int s = 0; boolean ok = true; for (int v : l) { if (v <= s) ok = false; s += v; } if (ok) best = Math.max(best, s); } return best; }
    static void p3180() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 10 : 2000); same(reward318x(a), Layer4Problems.lc3180MaximumTotalRewardUsingOperationsI(copy(a)), a); } }
    static void p3181() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, t % 2 == 0 ? 10 : 50000); same(reward318x(a), Layer4Problems.lc3181MaximumTotalRewardUsingOperationsII(copy(a)), a); } }
    // 3217 Delete Nodes Present in Array: filter the values
    static void p3217() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 6), 1, 5), v = ia(ri(1, 12), 1, 5); Set<Integer> g = new HashSet<>(list(a)); List<Integer> e = new ArrayList<>(); for (int x : v) if (!g.contains(x)) e.add(x); Layer1.ListNode h = Layer4Problems.lc3217DeleteNodesFromLinkedListPresentInArray(copy(a), node(v)); same(e, h == null ? new ArrayList<Integer>() : list(vals(h)), a, v); } }
    // 3261 K-Constraint II: count the good stretches inside each range directly
    static void p3261() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), "01"); int k = ri(1, 4); int[][] q = new int[ri(1, 6)][]; long[] e = new long[q.length];
            for (int i = 0; i < q.length; i++) { int l = ri(0, s.length() - 1), r = ri(l, s.length() - 1); q[i] = new int[]{l, r}; for (int a = l; a <= r; a++) { int z = 0, o = 0; for (int b = a; b <= r; b++) { if (s.charAt(b) == '0') z++; else o++; if (z <= k || o <= k) e[i]++; } } }
            same(e, Layer4Problems.lc3261CountSubstringsThatSatisfyKConstraintII(s, k, copy(q)), s, k, q);
        }
    }

    // ---- problems 3272 to 3505 (chunk 15)
    // 3272 Count of Good Integers: every n-digit number, its digits tried in every order for a palindrome that k divides
    static void p3272() {
        for (int n = 1; n <= 5; n++) for (int k = 1; k <= 9; k++) {
            long lo = 1; for (int i = 1; i < n; i++) lo *= 10; Map<String, Boolean> good = new HashMap<>(); long e = 0;
            for (long v = lo; v < lo * 10; v++) {
                String key = srt(Long.toString(v)); Boolean g = good.get(key);
                if (g == null) { g = false; int[] d = new int[n]; for (int i = 0; i < n; i++) d[i] = key.charAt(i) - '0'; for (List<Integer> p : allPerms(d)) { if (p.get(0) == 0) continue; StringBuilder sb = new StringBuilder(); for (int x : p) sb.append(x); if (pal(sb.toString()) && Long.parseLong(sb.toString()) % k == 0) { g = true; break; } } good.put(key, g); }
                if (g) e++;
            }
            same(e, Layer4Problems.lc3272FindTheCountOfGoodIntegers(n, k), n, k);
        }
    }
    // 3283 Moves to Kill All Pawns: knight distances by a search, then the whole game, one player maximising and the other minimising
    static int[][] knight3283(int sr, int sc) { int[][] d = new int[50][50]; for (int[] r : d) Arrays.fill(r, -1); d[sr][sc] = 0; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc}); int[][] J = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}}; while (!q.isEmpty()) { int[] u = q.poll(); for (int[] j : J) { int r = u[0] + j[0], c = u[1] + j[1]; if (r >= 0 && c >= 0 && r < 50 && c < 50 && d[r][c] < 0) { d[r][c] = d[u[0]][u[1]] + 1; q.add(new int[]{r, c}); } } } return d; }
    static int game3283(int r, int c, int[][] pos, boolean[] gone, boolean alice) { int best = alice ? -1 : Integer.MAX_VALUE; boolean any = false; int[][] d = knight3283(r, c); for (int i = 0; i < pos.length; i++) if (!gone[i]) { any = true; gone[i] = true; int v = d[pos[i][0]][pos[i][1]] + game3283(pos[i][0], pos[i][1], pos, gone, !alice); gone[i] = false; best = alice ? Math.max(best, v) : Math.min(best, v); } return any ? best : 0; }
    static void p3283() {
        for (int t = 0; t < 30; t++) {
            int p = ri(1, 3); Set<Integer> used = new HashSet<>(); int kx = ri(0, 49), ky = ri(0, 49); used.add(kx * 50 + ky); int[][] pos = new int[p][]; for (int i = 0; i < p; i++) { int r, c; do { r = ri(0, 49); c = ri(0, 49); } while (!used.add(r * 50 + c)); pos[i] = new int[]{r, c}; }
            same(game3283(kx, ky, pos, new boolean[p], true), Layer4Problems.lc3283MaximumNumberOfMovesToKillAllPawns(kx, ky, copy(pos)), kx, ky, pos);
        }
    }
    // 3292 Fewest Valid Strings to Form Target II: recursion over where the next word prefix ends
    static void p3292() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(1, 4), 1, 4, "ab"); String tg = rs(ri(1, 12), "ab"); int n = tg.length(); int[] f = new int[n + 1]; Arrays.fill(f, Integer.MAX_VALUE); f[n] = 0;
            for (int i = n - 1; i >= 0; i--) for (String x : w) for (int L = 1; L <= x.length() && i + L <= n; L++) if (tg.startsWith(x.substring(0, L), i) && f[i + L] != Integer.MAX_VALUE) f[i] = Math.min(f[i], f[i + L] + 1);
            same(f[0] == Integer.MAX_VALUE ? -1 : f[0], Layer4Problems.lc3292MinimumNumberOfValidStringsToFormTargetII(copy(w), tg), w, tg);
        }
    }
    // 3296 Seconds to Make Mountain Height Zero: try times upward; each worker cuts while its next cut fits
    static void p3296() { for (int t = 0; t < 300; t++) { int h = ri(1, 25); int[] w = ia(ri(1, 4), 1, 6); long T = 1; for (; ; T++) { long cut = 0; for (int x : w) { long used = 0, c = 0; while (used + (long) x * (c + 1) <= T) { c++; used += (long) x * c; } cut += c; } if (cut >= h) break; } same(T, Layer4Problems.lc3296MinimumNumberOfSecondsToMakeMountainHeightZero(h, copy(w)), h, w); } }
    // 3305 and 3306 Every Vowel and k Consonants: every stretch
    static long vow330x(String s, int k) { long e = 0; for (int i = 0; i < s.length(); i++) { Set<Character> v = new HashSet<>(); int c = 0; for (int j = i; j < s.length(); j++) { char x = s.charAt(j); if ("aeiou".indexOf(x) >= 0) v.add(x); else c++; if (v.size() == 5 && c == k) e++; } } return e; }
    static void p3305() { for (int t = 0; t < 300; t++) { String s = rs(ri(5, 20), "aeioubc"); int k = ri(0, 3); same(vow330x(s, k), Layer4Problems.lc3305CountOfSubstringsContainingEveryVowelAndKConsonantsI(s, k), s, k); } }
    static void p3306() { for (int t = 0; t < 300; t++) { String s = rs(ri(5, 20), "aeioubc"); int k = ri(0, 3); same(vow330x(s, k), Layer4Problems.lc3306CountOfSubstringsContainingEveryVowelAndKConsonantsII(s, k), s, k); } }
    // 3325 Substrings With K-Frequency Characters I: every stretch
    static void p3325() { for (int t = 0; t < 400; t++) { String s = rs(ri(1, 15), "abc"); int k = ri(1, 4); long e = 0; for (int i = 0; i < s.length(); i++) { int[] c = new int[26]; boolean ok = false; for (int j = i; j < s.length(); j++) { if (++c[s.charAt(j) - 'a'] >= k) ok = true; if (ok) e++; } } same(e, Layer4Problems.lc3325CountSubstringsWithKFrequencyCharactersI(s, k), s, k); } }
    // 3343 Balanced Permutations: every distinct ordering of the digits
    static void p3343() { for (int t = 0; t < 200; t++) { String s = rs(ri(1, 7), t % 2 == 0 ? "0123" : "123456789"); int[] d = new int[s.length()]; for (int i = 0; i < d.length; i++) d[i] = s.charAt(i) - '0'; long e = 0; for (List<Integer> p : allPerms(d)) { int a = 0, b = 0; for (int i = 0; i < p.size(); i++) if (i % 2 == 0) a += p.get(i); else b += p.get(i); if (a == b) e++; } same(e % 1_000_000_007L, Layer4Problems.lc3343CountNumberOfBalancedPermutations(s), s); } }
    // 3356 Zero Array Transformation II: try counts of leading queries upward, adding up each one's reach place by place
    static void p3356() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8); int[] a = ia(n, 0, 5); int[][] q = new int[ri(1, 8)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, n - 1); q[i] = new int[]{l, ri(l, n - 1), ri(1, 3)}; } int e = -1;
            for (int k = 0; k <= q.length && e < 0; k++) { int[] cov = new int[n]; for (int i = 0; i < k; i++) for (int j = q[i][0]; j <= q[i][1]; j++) cov[j] += q[i][2]; boolean ok = true; for (int j = 0; j < n; j++) if (cov[j] < a[j]) ok = false; if (ok) e = k; }
            same(e, Layer4Problems.lc3356ZeroArrayTransformationII(copy(a), copy(q)), a, q);
        }
    }
    // 3362 Zero Array Transformation III: every set of kept queries; the fewest that still cover each value
    static void p3362() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); int[] a = ia(n, 0, 2); int[][] q = new int[ri(1, 9)][]; for (int i = 0; i < q.length; i++) { int l = ri(0, n - 1); q[i] = new int[]{l, ri(l, n - 1)}; } int kept = -1;
            for (int m = 0; m < (1 << q.length); m++) { if (kept >= 0 && Integer.bitCount(m) >= kept) continue; int[] cov = new int[n]; for (int i = 0; i < q.length; i++) if ((m >> i & 1) == 1) for (int j = q[i][0]; j <= q[i][1]; j++) cov[j]++; boolean ok = true; for (int j = 0; j < n; j++) if (cov[j] < a[j]) ok = false; if (ok) kept = Integer.bitCount(m); }
            same(kept < 0 ? -1 : q.length - kept, Layer4Problems.lc3362ZeroArrayTransformationIII(copy(a), copy(q)), a, q);
        }
    }
    // 3387 Two Days of Conversions: rates from each currency's own worth (no arbitrage); try every currency to hold overnight
    static void p3387() {
        for (int t = 0; t < 300; t++) {
            String[] cur = {"A", "B", "C", "D", "E"}; double[] w1 = new double[5], w2 = new double[5]; for (int i = 0; i < 5; i++) { w1[i] = ri(1, 9); w2[i] = ri(1, 9); }
            List<List<String>> p1 = new ArrayList<>(), p2 = new ArrayList<>(); List<Double> r1 = new ArrayList<>(), r2 = new ArrayList<>();
            for (int i = ri(0, 5); i > 0; i--) { int a = ri(0, 4), b = ri(0, 4); if (a == b) continue; p1.add(Arrays.asList(cur[a], cur[b])); r1.add(w1[a] / w1[b]); }
            for (int i = ri(0, 5); i > 0; i--) { int a = ri(0, 4), b = ri(0, 4); if (a == b) continue; p2.add(Arrays.asList(cur[a], cur[b])); r2.add(w2[a] / w2[b]); }
            int st = ri(0, 4); boolean[] in1 = reach3387(st, p1, cur), in2 = reach3387(st, p2, cur); double e = 1.0;
            for (int x = 0; x < 5; x++) if (in1[x] && in2[x]) e = Math.max(e, (w1[st] / w1[x]) * (w2[x] / w2[st]));
            double[] a1 = new double[r1.size()], a2 = new double[r2.size()]; for (int i = 0; i < a1.length; i++) a1[i] = r1.get(i); for (int i = 0; i < a2.length; i++) a2[i] = r2.get(i);
            same(e, Layer4Problems.lc3387MaximizeAmountAfterTwoDaysOfConversions(cur[st], p1, a1, p2, a2), cur[st], p1, a1, p2, a2);
        }
    }
    static boolean[] reach3387(int s, List<List<String>> p, String[] cur) { boolean[] in = new boolean[5]; in[s] = true; boolean ch = true; while (ch) { ch = false; for (List<String> x : p) { int a = x.get(0).charAt(0) - 'A', b = x.get(1).charAt(0) - 'A'; if (in[a] != in[b]) { in[a] = in[b] = true; ch = true; } } } return in; }
    // 3398 and 3399 Smallest Substring With Identical Characters: every set of at most numOps flips
    static int run339x(String s, int ops) { int n = s.length(), best = n; for (int m = 0; m < (1 << n); m++) { if (Integer.bitCount(m) > ops) continue; int mx = 0, run = 0; char prev = 0; for (int i = 0; i < n; i++) { char c = (m >> i & 1) == 1 ? (s.charAt(i) == '0' ? '1' : '0') : s.charAt(i); run = c == prev ? run + 1 : 1; prev = c; mx = Math.max(mx, run); } best = Math.min(best, mx); } return best; }
    static void p3398() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 12), t % 2 == 0 ? "01" : "0001"); int k = ri(0, s.length()); same(run339x(s, k), Layer4Problems.lc3398SmallestSubstringWithIdenticalCharactersI(s, k), s, k); } }
    static void p3399() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 12), t % 2 == 0 ? "01" : "0001"); int k = ri(0, s.length()); same(run339x(s, k), Layer4Problems.lc3399SmallestSubstringWithIdenticalCharactersII(s, k), s, k); } }
    // 3405 Arrays with K Matching Adjacent Elements: every array
    static void p3405() {
        for (int n = 1; n <= 6; n++) for (int m = 1; m <= 4; m++) for (int k = 0; k < n; k++) {
            int total = 1; for (int i = 0; i < n; i++) total *= m; long e = 0;
            for (int c = 0; c < total; c++) { int x = c, prev = -1, eq = 0; for (int i = 0; i < n; i++) { int v = x % m; x /= m; if (v == prev) eq++; prev = v; } if (eq == k) e++; }
            same(e, Layer4Problems.lc3405CountTheNumberOfArraysWithKMatchingAdjacentElements(n, m, k), n, m, k);
        }
    }
    // 3413 Maximum Coins From K Consecutive Bags: add up the bags under the window from every start
    static void p3413() {
        for (int t = 0; t < 300; t++) {
            List<int[]> sg = new ArrayList<>(); int x = ri(1, 4); for (int i = ri(1, 5); i > 0; i--) { int len = ri(1, 5); sg.add(new int[]{x, x + len - 1, ri(1, 10)}); x += len + ri(0, 3); }
            Collections.shuffle(sg, rnd); int[][] c = sg.toArray(new int[0][]); int k = ri(1, 12); long e = 0;
            for (int s = -12; s <= x; s++) { long sum = 0; for (int[] y : c) for (int p = y[0]; p <= y[1]; p++) if (p >= s && p < s + k) sum += y[2]; e = Math.max(e, sum); }
            same(e, Layer4Problems.lc3413MaximumCoinsFromKConsecutiveBags(copy(c), k), c, k);
        }
    }
    // 3419 Minimize the Maximum Edge Weight: try limits upward; every node must reach node 0 by the light edges
    static void p3419() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 7); List<int[]> el = new ArrayList<>(); for (int i = ri(1, 12); i > 0; i--) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; el.add(new int[]{u, v, ri(1, 10)}); } if (el.isEmpty()) { t--; continue; }
            int[][] e = el.toArray(new int[0][]); int th = ri(1, 3), ans = -1;
            for (int L = 1; L <= 10 && ans < 0; L++) { boolean[] r = new boolean[n]; r[0] = true; boolean ch = true; while (ch) { ch = false; for (int[] x : e) if (x[2] <= L && r[x[1]] && !r[x[0]]) { r[x[0]] = true; ch = true; } } boolean all = true; for (boolean b : r) all &= b; if (all) ans = L; }
            same(ans, Layer4Problems.lc3419MinimizeTheMaximumEdgeWeightOfGraph(n, copy(e), th), n, e, th);
        }
    }
    // 3425 Longest Special Path: every downward path between a node and a descendant, tested for repeated values
    static void p3425() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12); int[][] e = treeEdges(n); int[][] ew = new int[e.length][]; for (int i = 0; i < e.length; i++) ew[i] = new int[]{e[i][0], e[i][1], ri(1, 6)}; int[] v = ia(n, 0, 4);
            int[] par = new int[n], pw = new int[n]; par[0] = -1; for (int[] x : ew) { par[x[1]] = x[0]; pw[x[1]] = x[2]; }   // treeEdges points from parent to child
            long bl = -1, bn = 0;
            for (int d = 0; d < n; d++) { Set<Integer> seen = new HashSet<>(); long len = 0; int nodes = 0, prev = -1; for (int x = d; x != -1; x = par[x]) { if (!seen.add(v[x])) break; nodes++; if (prev >= 0) len += pw[prev]; prev = x; if (len > bl || (len == bl && nodes < bn)) { bl = len; bn = nodes; } } }
            same(new int[]{(int) bl, (int) bn}, Layer4Problems.lc3425LongestSpecialPath(copy(ew), copy(v)), ew, v);
        }
    }
    // 3428 Max and Min Sums of Subsequences of Size at most K: every subset
    static void p3428() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 0, 1000000000); int k = ri(1, a.length); long e = 0; for (int m = 1; m < (1 << a.length); m++) { if (Integer.bitCount(m) > k) continue; long lo = Long.MAX_VALUE, hi = Long.MIN_VALUE; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { lo = Math.min(lo, a[i]); hi = Math.max(hi, a[i]); } e = (e + lo + hi) % 1_000_000_007L; } same(e, Layer4Problems.lc3428MaximumAndMinimumSumsOfAtMostSizeKSubsequences(copy(a), k), a, k); } }
    // 3449 Maximize the Minimum Game Score: every walk of at most m moves starting before the first place
    static long best3449;
    static void walk3449(int[] p, long[] sc, int at, int left) { long mn = Long.MAX_VALUE; for (long x : sc) mn = Math.min(mn, x); best3449 = Math.max(best3449, mn); if (left == 0) return; for (int d = -1; d <= 1; d += 2) { int nx = at + d; if (nx < 0 || nx >= p.length) continue; sc[nx] += p[nx]; walk3449(p, sc, nx, left - 1); sc[nx] -= p[nx]; } }
    static void p3449() { for (int t = 0; t < 200; t++) { int[] p = ia(ri(2, 4), 1, 6); int m = ri(1, 9); best3449 = 0; walk3449(p, new long[p.length], -1, m); same(best3449, Layer4Problems.lc3449MaximizeTheMinimumGameScore(copy(p), m), p, m); } }
    // 3455 Shortest Matching Substring: every piece of s, matched against the three parts of the pattern
    static void p3455() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), "ab"); String a = rs(ri(0, 2), "ab"), b = rs(ri(0, 2), "ab"), c = rs(ri(0, 2), "ab"); String p = a + "*" + b + "*" + c; int e = -1;
            for (int i = 0; i <= s.length(); i++) for (int j = i; j <= s.length(); j++) { String u = s.substring(i, j); if (u.length() < a.length() + b.length() + c.length() || !u.startsWith(a) || !u.endsWith(c)) continue; String mid = u.substring(a.length(), u.length() - c.length()); if (mid.contains(b) && (e < 0 || u.length() < e)) e = u.length(); }
            same(e, Layer4Problems.lc3455ShortestMatchingSubstring(s, p), s, p);
        }
    }
    // 3505 K Subarrays Equal: every choice of k separate windows, each window moved to its cheapest common value
    static long best3505;
    static void pick3505(int[] a, int x, int k, int from, long cost) { if (cost >= best3505) return; if (k == 0) { best3505 = cost; return; } for (int s = from; s + x <= a.length; s++) { long c = Long.MAX_VALUE; for (int v = -20; v <= 20; v++) { long d = 0; for (int j = s; j < s + x; j++) d += Math.abs(a[j] - v); c = Math.min(c, d); } pick3505(a, x, k - 1, s + x, cost + c); } }
    static void p3505() { for (int t = 0; t < 200; t++) { int x = ri(2, 4); int k = ri(1, 3); int n = ri(x * k, Math.min(12, x * k + 4)); int[] a = ia(n, -10, 10); best3505 = Long.MAX_VALUE; pick3505(a, x, k, 0, 0); same(best3505, Layer4Problems.lc3505MinimumOperationsToMakeElementsWithinKSubarraysEqual(copy(a), x, k), a, x, k); } }

    // ---- problems 3508 to 3733 (chunk 16)
    // 3508 Implement Router: a plain list of the packets held, scanned on every call
    static void p3508() {
        for (int t = 0; t < 150; t++) {
            int lim = ri(1, 4); Layer4Problems.lc3508Router o = new Layer4Problems.lc3508Router(lim); List<int[]> mem = new ArrayList<>(); int time = 1; List<String> ops = new ArrayList<>();
            for (int s = 0; s < 40; s++) {
                int op = ri(0, 2);
                if (op == 0) { int a = ri(1, 2), d = ri(1, 3); time += ri(0, 1); boolean dup = false; for (int[] p : mem) if (p[0] == a && p[1] == d && p[2] == time) dup = true; if (!dup) { if (mem.size() == lim) mem.remove(0); mem.add(new int[]{a, d, time}); } ops.add("add " + a + " " + d + " " + time); same(!dup, o.addPacket(a, d, time), ops); }
                else if (op == 1) { int[] e = mem.isEmpty() ? new int[0] : mem.remove(0); ops.add("forward"); same(e, o.forwardPacket(), ops); }
                else { int d = ri(1, 3), lo = ri(1, time), hi = ri(lo, time + 1); int c = 0; for (int[] p : mem) if (p[1] == d && p[2] >= lo && p[2] <= hi) c++; ops.add("count " + d + " " + lo + " " + hi); same(c, o.getCount(d, lo, hi), ops); }
            }
        }
    }
    // 3515 Shortest Path in a Weighted Tree: keep the weights and walk from node 1 for every distance asked
    static void p3515() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 9); int[][] e = new int[n - 1][]; for (int i = 2; i <= n; i++) e[i - 2] = new int[]{ri(1, i - 1), i, ri(1, 10)}; int[][] w = new int[n + 1][n + 1]; for (int[] x : e) { w[x[0]][x[1]] = x[2]; w[x[1]][x[0]] = x[2]; }
            int[][] q = new int[ri(1, 10)][]; List<Integer> ans = new ArrayList<>();
            for (int i = 0; i < q.length; i++) {
                if (n > 1 && rb()) { int[] x = e[ri(0, e.length - 1)]; int nw = ri(1, 10); q[i] = rb() ? new int[]{1, x[0], x[1], nw} : new int[]{1, x[1], x[0], nw}; w[x[0]][x[1]] = w[x[1]][x[0]] = nw; }
                else { int x = ri(1, n); q[i] = new int[]{2, x}; long[] d = new long[n + 1]; Arrays.fill(d, -1); d[1] = 0; ArrayDeque<Integer> qq = new ArrayDeque<>(); qq.add(1); while (!qq.isEmpty()) { int u = qq.poll(); for (int v = 1; v <= n; v++) if (w[u][v] > 0 && d[v] < 0) { d[v] = d[u] + w[u][v]; qq.add(v); } } ans.add((int) d[x]); }
            }
            same(ans, Layer4Problems.lc3515ShortestPathInAWeightedTree(n, copy(e), copy(q)), n, e, q);
        }
    }
    // 3518 Smallest Palindromic Rearrangement II: list every distinct palindrome of the letters, take the k-th
    static void p3518() {
        for (int t = 0; t < 200; t++) {
            String h = rs(ri(0, 5), t % 2 == 0 ? "ab" : "abc"), mid = rb() ? rs(1, "abc") : ""; String s = h + mid + new StringBuilder(h).reverse(); if (s.isEmpty()) s = "a";
            TreeSet<String> halves = new TreeSet<>(); perm1830("", s.substring(0, s.length() / 2), halves); List<String> all = new ArrayList<>(); String m = s.length() % 2 == 1 ? s.substring(s.length() / 2, s.length() / 2 + 1) : ""; for (String x : halves) all.add(x + m + new StringBuilder(x).reverse());
            int k = ri(1, all.size() + 2); same(k <= all.size() ? all.get(k - 1) : "", Layer4Problems.lc3518SmallestPalindromicRearrangementII(s, k), s, k);
        }
    }
    // 3527 Most Common Response: count the days each response appears on, the smallest text on ties
    static void p3527() { for (int t = 0; t < 300; t++) { List<List<String>> r = new ArrayList<>(); for (int i = ri(1, 5); i > 0; i--) r.add(Arrays.asList(rsa(ri(1, 4), 1, 2, "ab"))); Map<String, Integer> c = new TreeMap<>(); for (List<String> d : r) for (String x : new HashSet<>(d)) c.merge(x, 1, Integer::sum); String e = null; for (Map.Entry<String, Integer> x : c.entrySet()) if (e == null || x.getValue() > c.get(e)) e = x.getKey(); same(e, Layer4Problems.lc3527FindTheMostCommonResponse(r), r); } }
    // 3529 Overlapping Horizontal and Vertical Substrings: mark every cell of every match read across and down
    static void p3529() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 5), C = ri(1, 5); char[][] g = cgrid(R, C, "ab"); String p = rs(ri(1, 4), "ab"); boolean[][] h = new boolean[R][C], v = new boolean[R][C]; int n = R * C;
            for (int s = 0; s + p.length() <= n; s++) { boolean ok = true; for (int j = 0; j < p.length(); j++) { int c = s + j; if (g[c / C][c % C] != p.charAt(j)) ok = false; } if (ok) for (int j = 0; j < p.length(); j++) { int c = s + j; h[c / C][c % C] = true; } }
            for (int s = 0; s + p.length() <= n; s++) { boolean ok = true; for (int j = 0; j < p.length(); j++) { int c = s + j; if (g[c % R][c / R] != p.charAt(j)) ok = false; } if (ok) for (int j = 0; j < p.length(); j++) { int c = s + j; v[c % R][c / R] = true; } }
            int e = 0; for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (h[i][j] && v[i][j]) e++;
            same(e, Layer4Problems.lc3529CountCellsInOverlappingHorizontalAndVerticalSubstrings(copy(g), p), g, p);
        }
    }
    // 3568 Clean the Classroom: a search over (cell, litter taken, energy left)
    static void p3568() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 4), C = ri(1, 4); char[][] g = cgrid(R, C, ".....LLXR"); int sr = ri(0, R - 1), sc = ri(0, C - 1); g[sr][sc] = 'S'; int en = ri(1, 6);
            String[] room = new String[R]; for (int i = 0; i < R; i++) room[i] = new String(g[i]); int[][] id = new int[R][C]; int L = 0; for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) id[i][j] = g[i][j] == 'L' ? L++ : -1;
            Map<String, Integer> d = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc, 0, en}); d.put(sr + "," + sc + ",0," + en, 0); int e = -1;
            while (!q.isEmpty()) { int[] s = q.poll(); int ds = d.get(s[0] + "," + s[1] + "," + s[2] + "," + s[3]); if (s[2] == (1 << L) - 1) { e = ds; break; } if (s[3] == 0) continue; for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int r = s[0] + m[0], c = s[1] + m[1]; if (r < 0 || c < 0 || r >= R || c >= C || g[r][c] == 'X') continue; int ne = g[r][c] == 'R' ? en : s[3] - 1; int mk = id[r][c] >= 0 ? s[2] | 1 << id[r][c] : s[2]; String key = r + "," + c + "," + mk + "," + ne; if (!d.containsKey(key)) { d.put(key, ds + 1); q.add(new int[]{r, c, mk, ne}); } } }
            same(e, Layer4Problems.lc3568MinimumMovesToCleanTheClassroom(room, en), (Object) room, en);
        }
    }
    // 3578 Partitions With Max-Min Difference at most K: every set of cut points
    static void p3578() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 8); int k = ri(0, 5); long e = 0; int n = a.length; for (int m = 0; m < (1 << (n - 1)); m++) { int st = 0; boolean ok = true; for (int i = 1; i <= n; i++) if (i == n || (m >> (i - 1) & 1) == 1) { int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; for (int j = st; j < i; j++) { lo = Math.min(lo, a[j]); hi = Math.max(hi, a[j]); } if (hi - lo > k) ok = false; st = i; } if (ok) e++; } same(e % 1_000_000_007L, Layer4Problems.lc3578CountPartitionsWithMaxMinDifferenceAtMostK(copy(a), k), a, k); } }
    // 3589 Prime-Gap Balanced Subarrays: every stretch, its primes tested by trial division
    static boolean prime3589(int x) { if (x < 2) return false; for (int d = 2; d * d <= x; d++) if (x % d == 0) return false; return true; }
    static void p3589() { for (int t = 0; t < 400; t++) { int[] a = ia(ri(1, 14), 1, 30); int k = ri(0, 15); long e = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { int c = 0, lo = Integer.MAX_VALUE, hi = 0; for (int x = i; x <= j; x++) if (prime3589(a[x])) { c++; lo = Math.min(lo, a[x]); hi = Math.max(hi, a[x]); } if (c >= 2 && hi - lo <= k) e++; } same(e, Layer4Problems.lc3589CountPrimeGapBalancedSubarrays(copy(a), k), a, k); } }
    // 3600 Spanning Tree Stability with Upgrades: every spanning tree holding the required edges, with the weakest optional ones doubled
    static void p3600() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 5); List<int[]> el = new ArrayList<>(); for (int i = ri(1, 7); i > 0; i--) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; el.add(new int[]{u, v, ri(1, 20), rnd.nextInt(4) == 0 ? 1 : 0}); }
            int[][] e = el.toArray(new int[0][]); int m = e.length, k = ri(0, 2), best = -1;
            for (int mask = 0; mask < (1 << m); mask++) {
                if (Integer.bitCount(mask) != n - 1) continue; boolean ok = true; for (int i = 0; i < m; i++) if (e[i][3] == 1 && (mask >> i & 1) == 0) ok = false; if (!ok) continue;
                int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i; List<Integer> opt = new ArrayList<>(); int must = Integer.MAX_VALUE;
                for (int i = 0; i < m && ok; i++) if ((mask >> i & 1) == 1) { int a = e[i][0], b = e[i][1]; while (p[a] != a) a = p[a]; while (p[b] != b) b = p[b]; if (a == b) ok = false; else p[a] = b; if (e[i][3] == 1) must = Math.min(must, e[i][2]); else opt.add(e[i][2]); }
                if (!ok) continue; Collections.sort(opt); for (int i = 0; i < Math.min(k, opt.size()); i++) opt.set(i, opt.get(i) * 2); int s = must; for (int x : opt) s = Math.min(s, x); best = Math.max(best, s);
            }
            same(best, Layer4Problems.lc3600MaximizeSpanningTreeStabilityWithUpgrades(n, copy(e), k), n, e, k);
        }
    }
    // 3620 Network Recovery Pathways: every path from 0 to the last node through online nodes
    static int best3620;
    static void path3620(int[][] e, boolean[] on, int u, long cost, int mn, long k, int n) { if (cost > k) return; if (u == n - 1) { best3620 = Math.max(best3620, mn); return; } for (int[] x : e) if (x[0] == u && on[x[1]]) path3620(e, on, x[1], cost + x[2], Math.min(mn, x[2]), k, n); }
    static void p3620() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6); List<int[]> el = new ArrayList<>(); for (int i = ri(1, 10); i > 0; i--) { int u = ri(0, n - 2), v = ri(u + 1, n - 1); el.add(new int[]{u, v, ri(0, 10)}); } int[][] e = el.toArray(new int[0][]);
            boolean[] on = new boolean[n]; for (int i = 0; i < n; i++) on[i] = i == 0 || i == n - 1 || rnd.nextInt(4) > 0; long k = rl(0, 30); best3620 = -1; path3620(e, on, 0, 0, Integer.MAX_VALUE, k, n);
            same(best3620, Layer4Problems.lc3620NetworkRecoveryPathways(copy(e), on.clone(), k), e, on, k);
        }
    }
    // 3624 Popcount-Depth Queries II: keep the values and count by a direct depth for each query
    static int depth3624(long x) { int d = 0; while (x != 1) { x = Long.bitCount(x); d++; } return d; }
    static void p3624() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 8); long[] a = new long[n]; for (int i = 0; i < n; i++) a[i] = rl(1, 1L << 20); long[] start = a.clone(); long[][] q = new long[ri(1, 10)][]; List<Integer> e = new ArrayList<>();
            for (int i = 0; i < q.length; i++) { if (rb()) { int l = ri(0, n - 1), r = ri(l, n - 1), k = ri(0, 5); q[i] = new long[]{1, l, r, k}; int c = 0; for (int j = l; j <= r; j++) if (depth3624(a[j]) == k) c++; e.add(c); } else { int j = ri(0, n - 1); long v = rl(1, 1L << 20); q[i] = new long[]{2, j, v}; a[j] = v; } }
            same(e, list(Layer4Problems.lc3624NumberOfIntegersWithPopcountDepthEqualToKII(start.clone(), copy3624(q))), start, q);
        }
    }
    static long[][] copy3624(long[][] q) { long[][] c = new long[q.length][]; for (int i = 0; i < q.length; i++) c[i] = q[i].clone(); return c; }
    // 3629 Prime Teleportation: a search with every move listed, neighbours and every multiple of a prime value
    static void p3629() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 12), 1, 20); int n = a.length; int[] d = new int[n]; Arrays.fill(d, -1); d[0] = 0; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0);
            while (!q.isEmpty()) { int i = q.poll(); List<Integer> nx = new ArrayList<>(); nx.add(i - 1); nx.add(i + 1); if (prime3589(a[i])) for (int j = 0; j < n; j++) if (j != i && a[j] % a[i] == 0) nx.add(j); for (int j : nx) if (j >= 0 && j < n && d[j] < 0) { d[j] = d[i] + 1; q.add(j); } }
            same(d[n - 1], Layer4Problems.lc3629MinimumJumpsToReachEndViaPrimeTeleportation(copy(a)), a);
        }
    }
    // 3634 Minimum Removals to Balance Array: every subset that stays, largest within k times smallest
    static void p3634() { for (int t = 0; t < 300; t++) { int[] a = ia(ri(1, 12), 1, 30); int k = ri(1, 4), keep = 0; for (int m = 1; m < (1 << a.length); m++) { long lo = Long.MAX_VALUE, hi = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) { lo = Math.min(lo, a[i]); hi = Math.max(hi, a[i]); } if (hi <= k * lo) keep = Math.max(keep, Integer.bitCount(m)); } same(a.length - keep, Layer4Problems.lc3634MinimumRemovalsToBalanceArray(copy(a), k), a, k); } }
    // 3649 Number of Perfect Pairs: every pair, tested by the definition with |a-b| and |a+b|
    static void p3649() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 12), t % 2 == 0 ? -10 : -1000000000, t % 2 == 0 ? 10 : 1000000000); long e = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) { long x = a[i], y = a[j], d = Math.abs(x - y), s = Math.abs(x + y); if (Math.min(d, s) <= Math.min(Math.abs(x), Math.abs(y)) && Math.max(d, s) >= Math.max(Math.abs(x), Math.abs(y))) e++; }
            same(e, Layer4Problems.lc3649NumberOfPerfectPairs(copy(a)), a);
        }
    }
    // 3655 XOR After Range Multiplication II: apply each query place by place
    static void p3655() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 15); int[] a = ia(n, 1, 1000000000); int[][] q = new int[ri(1, 8)][]; long[] v = new long[n]; for (int i = 0; i < n; i++) v[i] = a[i];
            for (int i = 0; i < q.length; i++) { int l = ri(0, n - 1), r = ri(l, n - 1), k = ri(1, n), m = ri(1, 100000); q[i] = new int[]{l, r, k, m}; for (int j = l; j <= r; j += k) v[j] = v[j] * m % 1_000_000_007L; }
            int e = 0; for (long x : v) e ^= (int) x;
            same(e, Layer4Problems.lc3655XorAfterRangeMultiplicationQueriesII(copy(a), copy(q)), a, q);
        }
    }
    // 3694 Points Reachable After Substring Removal: walk the moves without each stretch
    static void p3694() { for (int t = 0; t < 300; t++) { String s = rs(ri(1, 15), "UDLR"); int k = ri(1, s.length()); Set<String> e = new HashSet<>(); for (int i = 0; i + k <= s.length(); i++) { int x = 0, y = 0; for (int j = 0; j < s.length(); j++) { if (j >= i && j < i + k) continue; char c = s.charAt(j); if (c == 'U') y++; else if (c == 'D') y--; else if (c == 'R') x++; else x--; } e.add(x + "," + y); } same(e.size(), Layer4Problems.lc3694DistinctPointsReachableAfterSubstringRemoval(s, k), s, k); } }
    // 3715 Perfect Square Ancestors: multiply each node with each ancestor and test for a square
    static void p3715() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12); int[][] e = treeEdges(n); int[] v = ia(n, 1, 50); int[] par = new int[n]; par[0] = -1; for (int[] x : e) par[x[1]] = x[0]; long c = 0;
            for (int x = 0; x < n; x++) for (int a = par[x]; a != -1; a = par[a]) { long p = (long) v[x] * v[a], r = (long) Math.sqrt((double) p); while (r * r > p) r--; while ((r + 1) * (r + 1) <= p) r++; if (r * r == p) c++; }
            int[][] sh = copy(e); for (int[] x : sh) if (rb()) { int s = x[0]; x[0] = x[1]; x[1] = s; }
            same(c, Layer4Problems.lc3715SumOfPerfectSquareAncestors(n, sh, copy(v)), n, e, v);
        }
    }
    // 3720 Smallest Permutation Greater Than Target: every distinct ordering of s, the smallest above target
    static void p3720() { for (int t = 0; t < 300; t++) { int n = ri(1, 6); String s = rs(n, t % 2 == 0 ? "ab" : "abc"), tg = rs(n, "abc"); TreeSet<String> all = new TreeSet<>(); perm1830("", s, all); String e = all.higher(tg); same(e == null ? "" : e, Layer4Problems.lc3720LexicographicallySmallestPermutationGreaterThanTarget(s, tg), s, tg); } }
    // 3733 Time to Complete All Deliveries: hour by hour, every pair of delivery counts reachable when each hour goes to one free drone
    static void p3733() {
        for (int t = 0; t < 300; t++) {
            int[] d = {ri(1, 8), ri(1, 8)}, r = {ri(2, 5), ri(2, 5)}; Set<Long> st = new HashSet<>(); st.add(0L); long T = 0;
            while (true) { T++; Set<Long> nx = new HashSet<>(); for (long s : st) { long a = s / 100, b = s % 100; nx.add(s); if (T % r[0] != 0) nx.add(Math.min(a + 1, d[0]) * 100 + b); if (T % r[1] != 0) nx.add(a * 100 + Math.min(b + 1, d[1])); } st = nx; if (st.contains((long) d[0] * 100 + d[1])) break; }
            same(T, Layer4Problems.lc3733MinimumTimeToCompleteAllDeliveries(d.clone(), r.clone()), d, r);
        }
    }

    // ==== END PROBLEMS
}
