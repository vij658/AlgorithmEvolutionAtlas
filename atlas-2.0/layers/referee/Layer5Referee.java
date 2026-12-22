// V1 · 2026-12-21 21:05 CST
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 5 (job 10): every coded problem of Layer5Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer5Referee.java && java -cp OUT Layer5Referee
public class Layer5Referee {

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
        Thread t = new Thread(null, Layer5Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer5Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 5: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS

    // ---- 44 problems, Layer5Problems.java lines 9 to 217

    // 3 Longest Substring Without Repeating Characters: try every stretch and test it with a set
    static int ref3(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) { Set<Character> seen = new HashSet<>(); for (int j = i; j < s.length() && seen.add(s.charAt(j)); j++) best = Math.max(best, j - i + 1); }
        return best;
    }
    static void p3() {
        String[] fixed = {"", " ", "a", "aa", "abcabcbb", "bbbbb", "pwwkew", "dvdf", "abba", "tmmzuxt", "a b c!a"};
        for (String s : fixed) same(ref3(s), Layer5Problems.lc3LongestSubstringWithoutRepeatingCharacters(s), s);
        for (int t = 0; t < 400; t++) {
            String s = rs(0, 30, t % 3 == 0 ? "ab" : t % 3 == 1 ? "abcdef" : "abcdefghijXYZ019 !~");
            same(ref3(s), Layer5Problems.lc3LongestSubstringWithoutRepeatingCharacters(s), s);
        }
    }

    // 18 4Sum: every quadruple of places, sums in long, sorted quadruples kept in a set
    static List<List<Integer>> ref18(int[] a, int target) {
        Set<List<Integer>> out = new HashSet<>();
        int n = a.length;
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) for (int l = k + 1; l < n; l++)
            if ((long) a[i] + a[j] + a[k] + a[l] == target) { List<Integer> q = new ArrayList<>(Arrays.asList(a[i], a[j], a[k], a[l])); Collections.sort(q); out.add(q); }
        return sortedLists(out, true);
    }
    static void p18() {
        int[][] fa = {{1, 0, -1, 0, -2, 2}, {2, 2, 2, 2, 2}, {}, {1, 2, 3}, {1000000000, 1000000000, 1000000000, 1000000000},
            {-1000000000, -1000000000, -1000000000, -1000000000}, {0, 0, 0, 0}, {1000000000, 1000000000, -1000000000, -1000000000, 0}};
        int[] ft = {0, 8, 0, 6, -294967296, 294967296, 0, 0};
        for (int i = 0; i < fa.length; i++) same(ref18(fa[i], ft[i]), sortedLists(Layer5Problems.lc184Sum(copy(fa[i]), ft[i]), true), fa[i], ft[i]);
        for (int t = 0; t < 400; t++) {
            int[] a; int target;
            if (t % 4 == 3) { a = ia(1, 12, -1000000000, 1000000000); for (int i = 0; i < a.length; i++) if (rb()) a[i] = rb() ? 1000000000 : -1000000000; target = rb() ? ri(-1000000000, 1000000000) : (int) (long) ((long) a[ri(0, a.length - 1)] * (rb() ? 1 : -1)); }
            else { a = ia(0, 12, -6, 6); target = ri(-10, 10); }
            same(ref18(a, target), sortedLists(Layer5Problems.lc184Sum(copy(a), target), true), a, target);
        }
    }

    // 33 Search in Rotated Sorted Array: scan the row for the value
    static int ref33(int[] a, int x) { for (int i = 0; i < a.length; i++) if (a[i] == x) return i; return -1; }
    static void p33() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 20);
            int[] s = distinct(n, t % 5 == 0 ? -10000 : -40, t % 5 == 0 ? 10000 : 40); Arrays.sort(s);
            int r = ri(0, n - 1); int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = s[(i + r) % n];
            int x = rb() ? a[ri(0, n - 1)] : ri(-45, 45);
            same(ref33(a, x), Layer5Problems.lc33SearchInRotatedSortedArray(copy(a), x), a, x);
        }
        int[] one = {5};
        same(-1, Layer5Problems.lc33SearchInRotatedSortedArray(copy(one), 3), one, 3);
        int[] ex = {4, 5, 6, 7, 0, 1, 2};
        same(4, Layer5Problems.lc33SearchInRotatedSortedArray(copy(ex), 0), ex, 0);
    }

    // 34 Find First and Last Position: scan the row for the first and last match
    static int[] ref34(int[] a, int x) {
        int f = -1, l = -1;
        for (int i = 0; i < a.length; i++) if (a[i] == x) { if (f < 0) f = i; l = i; }
        return new int[]{f, l};
    }
    static void p34() {
        int[] e = {};
        same(new int[]{-1, -1}, Layer5Problems.lc34FindFirstAndLastPositionOfElementInSortedArray(copy(e), 0), e, 0);
        for (int t = 0; t < 500; t++) {
            int[] a = t % 5 == 0 ? sortedArr(ri(0, 20), -1000000000, 1000000000) : sortedArr(ri(0, 20), -5, 5);
            int x = (a.length > 0 && rb()) ? a[ri(0, a.length - 1)] : (t % 7 == 0 ? (rb() ? Integer.MAX_VALUE : Integer.MIN_VALUE) : ri(-6, 6));
            same(ref34(a, x), Layer5Problems.lc34FindFirstAndLastPositionOfElementInSortedArray(copy(a), x), a, x);
        }
    }

    // 49 Group Anagrams: put two words together when their sorted letters are equal, compared pair by pair
    static List<List<String>> ref49(String[] w) {
        List<List<String>> groups = new ArrayList<>(); List<String> keys = new ArrayList<>();
        for (String s : w) {
            char[] c = s.toCharArray(); Arrays.sort(c); String k = new String(c);
            int at = -1; for (int i = 0; i < keys.size(); i++) if (keys.get(i).equals(k)) at = i;
            if (at < 0) { keys.add(k); groups.add(new ArrayList<>()); at = keys.size() - 1; }
            groups.get(at).add(s);
        }
        return sortedStringLists(groups, true);
    }
    static void p49() {
        String[][] fixed = {{""}, {"a"}, {"", ""}, {"eat", "tea", "tan", "ate", "nat", "bat"}, {"ab", "ba", "ab"}};
        for (String[] w : fixed) same(ref49(w), sortedStringLists(Layer5Problems.lc49GroupAnagrams(copy(w)), true), (Object) w);
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 15), 0, 4, t % 2 == 0 ? "ab" : "abcz");
            same(ref49(w), sortedStringLists(Layer5Problems.lc49GroupAnagrams(copy(w)), true), (Object) w);
        }
    }

    // 70 Climbing Stairs: count the ways step by step from the bottom
    static void p70() {
        for (int n = 1; n <= 45; n++) {
            long a = 1, b = 1; // ways to reach step i-1 and step i
            for (int i = 2; i <= n; i++) { long c = a + b; a = b; b = c; }
            same(b, Layer5Problems.lc70ClimbingStairs(n), n);
        }
    }

    // 76 Minimum Window Substring: every stretch checked by letter counts; any shortest valid stretch is accepted
    static boolean holds76(String w, String t) {
        int[] c = new int[128]; for (char ch : w.toCharArray()) c[ch]++;
        for (char ch : t.toCharArray()) if (--c[ch] < 0) return false;
        return true;
    }
    static void p76() {
        String[][] fixed = {{"ADOBECODEBANC", "ABC"}, {"a", "a"}, {"a", "aa"}, {"aa", "aa"}, {"ab", "b"}, {"bba", "ab"}, {"a", "b"}};
        List<String[]> cases = new ArrayList<>(Arrays.asList(fixed));
        for (int t = 0; t < 400; t++) cases.add(new String[]{rs(1, 25, t % 2 == 0 ? "abc" : "aAbBcd"), rs(1, 4, t % 2 == 0 ? "abc" : "aAbB")});
        for (String[] c : cases) {
            String s = c[0], tt = c[1];
            int best = -1;
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j <= s.length(); j++) if ((best < 0 || j - i < best) && holds76(s.substring(i, j), tt)) best = j - i;
            String got = Layer5Problems.lc76MinimumWindowSubstring(s, tt);
            boolean ok = best < 0 ? "".equals(got) : got != null && got.length() == best && s.contains(got) && holds76(got, tt);
            check(ok, "input", s, tt, "best length", best, "got", got);
        }
    }

    // 84 Largest Rectangle in Histogram: every stretch of bars times its lowest bar
    static long ref84(int[] h) {
        long best = 0;
        for (int i = 0; i < h.length; i++) { int lo = Integer.MAX_VALUE; for (int j = i; j < h.length; j++) { lo = Math.min(lo, h[j]); best = Math.max(best, (long) lo * (j - i + 1)); } }
        return best;
    }
    static void p84() {
        int[][] fixed = {{2, 1, 5, 6, 2, 3}, {2, 4}, {0}, {10000}, {0, 0, 0}, {1, 1, 1, 1}, {5, 4, 3, 2, 1}, {1, 2, 3, 4, 5}};
        for (int[] h : fixed) same(ref84(h), Layer5Problems.lc84LargestRectangleInHistogram(copy(h)), h);
        for (int t = 0; t < 400; t++) {
            int[] h = t % 4 == 0 ? ia(1, 40, 9000, 10000) : ia(1, 25, 0, t % 2 == 0 ? 5 : 10000);
            same(ref84(h), Layer5Problems.lc84LargestRectangleInHistogram(copy(h)), h);
        }
        int[] big = new int[100000]; Arrays.fill(big, 10000);
        same(1000000000L, Layer5Problems.lc84LargestRectangleInHistogram(copy(big)), "100000 bars of 10000");
    }

    // 99 Recover Binary Search Tree: swap two keys of a random search tree and expect the original tree back
    static void inorder99(Layer2.TreeNode t, List<Layer2.TreeNode> out) { if (t == null) return; inorder99(t.left, out); out.add(t); inorder99(t.right, out); }
    static void p99() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 15);
            int[] v = distinct(n, -50, 50);
            if (t % 4 == 0) for (int q = 0; q < n; q++) v[q] = rnd.nextInt();
            if (t % 9 == 0) { v[0] = Integer.MIN_VALUE; v[1] = Integer.MAX_VALUE; if (n > 2 && (v[2] == Integer.MIN_VALUE || v[2] == Integer.MAX_VALUE)) v[2] = 0; }
            v = sorted(v);
            boolean dupl = false; for (int i = 1; i < n; i++) if (v[i] == v[i - 1]) dupl = true;
            if (dupl) continue;
            Layer2.TreeNode good = rbst(v, 0, n - 1), bad = copyTree(good);
            List<Layer2.TreeNode> nodes = new ArrayList<>(); inorder99(bad, nodes);
            int i = ri(0, n - 1), j = ri(0, n - 1); while (j == i) j = ri(0, n - 1);
            int x = nodes.get(i).val; nodes.get(i).val = nodes.get(j).val; nodes.get(j).val = x;
            List<Integer> before = levels(bad);
            Layer5Problems.lc99RecoverBinarySearchTree(bad);
            same(levels(good), levels(bad), before);
        }
    }

    // 103 Zigzag Level Order: plain level walk, every second level reversed
    static List<List<Integer>> ref103(Layer2.TreeNode root) {
        List<List<Integer>> out = new ArrayList<>();
        List<Layer2.TreeNode> level = new ArrayList<>(); if (root != null) level.add(root);
        while (!level.isEmpty()) {
            List<Integer> vals = new ArrayList<>(); List<Layer2.TreeNode> next = new ArrayList<>();
            for (Layer2.TreeNode p : level) { vals.add(p.val); if (p.left != null) next.add(p.left); if (p.right != null) next.add(p.right); }
            if (out.size() % 2 == 1) Collections.reverse(vals);
            out.add(vals); level = next;
        }
        return out;
    }
    static void p103() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(t < 3 ? t : ri(0, 30), -100, 100);
            same(ref103(r), Layer5Problems.lc103BinaryTreeZigzagLevelOrderTraversal(copyTree(r)), levels(r));
        }
    }

    // 111 Minimum Depth: recursion over the leaves
    static int ref111(Layer2.TreeNode t) {
        if (t == null) return 0;
        if (t.left == null && t.right == null) return 1;
        int best = Integer.MAX_VALUE;
        if (t.left != null) best = Math.min(best, ref111(t.left));
        if (t.right != null) best = Math.min(best, ref111(t.right));
        return best + 1;
    }
    static void p111() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(t < 3 ? t : ri(0, 30), -1000, 1000);
            same(ref111(r), Layer5Problems.lc111MinimumDepthOfBinaryTree(copyTree(r)), levels(r));
        }
        Layer2.TreeNode chain = null; for (int i = 0; i < 2000; i++) chain = new Layer2.TreeNode(i, null, chain);
        same(2000, Layer5Problems.lc111MinimumDepthOfBinaryTree(chain), "right chain of 2000");
    }

    // 122 Stock II: day by day, best money while holding a share and while not holding one
    static long ref122(int[] p) {
        long free = 0, hold = Long.MIN_VALUE / 4;
        for (int x : p) { long f = Math.max(free, hold + x), h = Math.max(hold, free - x); free = f; hold = h; }
        return free;
    }
    static void p122() {
        int[][] fixed = {{7, 1, 5, 3, 6, 4}, {1, 2, 3, 4, 5}, {7, 6, 4, 3, 1}, {5}, {0, 10000}};
        for (int[] p : fixed) same(ref122(p), Layer5Problems.lc122BestTimeToBuyAndSellStockII(copy(p)), p);
        for (int t = 0; t < 400; t++) {
            int[] p = ia(1, 30, 0, t % 2 == 0 ? 10 : 10000);
            same(ref122(p), Layer5Problems.lc122BestTimeToBuyAndSellStockII(copy(p)), p);
        }
    }

    // 123 Stock III: every split day, the best single trade on each side by trying all buy and sell days
    static long one123(int[] p, int from, int to) {
        long best = 0;
        for (int i = from; i < to; i++) for (int j = i + 1; j < to; j++) best = Math.max(best, (long) p[j] - p[i]);
        return best;
    }
    static void p123() {
        int[][] fixed = {{3, 3, 5, 0, 0, 3, 1, 4}, {1, 2, 3, 4, 5}, {7, 6, 4, 3, 1}, {1}, {1, 2, 4, 2, 5, 7, 2, 4, 9, 0}};
        List<int[]> cases = new ArrayList<>(Arrays.asList(fixed));
        for (int t = 0; t < 400; t++) cases.add(ia(1, 20, 0, t % 2 == 0 ? 10 : 100000));
        for (int[] p : cases) {
            long best = 0;
            for (int s = 0; s <= p.length; s++) best = Math.max(best, one123(p, 0, s) + one123(p, s, p.length));
            same(best, Layer5Problems.lc123BestTimeToBuyAndSellStockIII(copy(p)), p);
        }
    }

    // 124 Maximum Path Sum: every pair of nodes, the path through their meeting point summed with parent links
    static void collect124(Layer2.TreeNode t, Layer2.TreeNode par, int d, List<Layer2.TreeNode> nodes, Map<Layer2.TreeNode, Layer2.TreeNode> up, Map<Layer2.TreeNode, Integer> depth) {
        if (t == null) return;
        nodes.add(t); up.put(t, par); depth.put(t, d);
        collect124(t.left, t, d + 1, nodes, up, depth); collect124(t.right, t, d + 1, nodes, up, depth);
    }
    static long ref124(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>(); Map<Layer2.TreeNode, Layer2.TreeNode> up = new HashMap<>(); Map<Layer2.TreeNode, Integer> depth = new HashMap<>();
        collect124(root, null, 0, nodes, up, depth);
        long best = Long.MIN_VALUE;
        for (Layer2.TreeNode a : nodes) for (Layer2.TreeNode b : nodes) {
            long s = 0; Layer2.TreeNode x = a, y = b;
            while (depth.get(x) > depth.get(y)) { s += x.val; x = up.get(x); }
            while (depth.get(y) > depth.get(x)) { s += y.val; y = up.get(y); }
            while (x != y) { s += x.val + (long) y.val; x = up.get(x); y = up.get(y); }
            s += x.val;
            best = Math.max(best, s);
        }
        return best;
    }
    static void p124() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(t < 3 ? 1 : ri(1, 14), t % 3 == 0 ? -1000 : -10, t % 3 == 1 ? -1 : (t % 3 == 0 ? 1000 : 10));
            same(ref124(r), Layer5Problems.lc124BinaryTreeMaximumPathSum(copyTree(r)), levels(r));
        }
    }

    // 128 Longest Consecutive Sequence: from every value count upward while the next whole number is present
    static int ref128(int[] a) {
        Set<Long> s = new HashSet<>(); for (int v : a) s.add((long) v);
        int best = 0;
        for (long v : s) { int len = 0; while (s.contains(v + len)) len++; best = Math.max(best, len); }
        return best;
    }
    static void p128() {
        int[][] fixed = {{}, {0}, {100, 4, 200, 1, 3, 2}, {0, 3, 7, 2, 5, 8, 4, 6, 0, 1}, {Integer.MAX_VALUE, Integer.MAX_VALUE - 1, Integer.MIN_VALUE},
            {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, Integer.MAX_VALUE}, {1, 1, 1}, {-1, 0, 1}};
        for (int[] a : fixed) same(ref128(a), Layer5Problems.lc128LongestConsecutiveSequence(copy(a)), a);
        for (int t = 0; t < 400; t++) {
            int[] a;
            if (t % 5 == 0) { a = ia(0, 15, Integer.MAX_VALUE - 10, Integer.MAX_VALUE); for (int i = 0; i < a.length; i++) if (rb()) a[i] = Integer.MIN_VALUE + (Integer.MAX_VALUE - a[i]); }
            else a = ia(0, 30, t % 2 == 0 ? -10 : -1000000000, t % 2 == 0 ? 10 : 1000000000);
            same(ref128(a), Layer5Problems.lc128LongestConsecutiveSequence(copy(a)), a);
        }
    }

    // 129 Sum Root to Leaf Numbers: write each root-to-leaf path out as a digit string and add the numbers
    static long ref129(Layer2.TreeNode t, String pre) {
        if (t == null) return 0;
        String s = pre + t.val;
        if (t.left == null && t.right == null) return Long.parseLong(s);
        return ref129(t.left, s) + ref129(t.right, s);
    }
    static void p129() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 9), t % 3 == 0 ? 9 : 0, 9);
            long want = ref129(r, "");
            if (want > Integer.MAX_VALUE) continue;
            same(want, Layer5Problems.lc129SumRootToLeafNumbers(copyTree(r)), levels(r));
        }
    }

    // 133 Clone Graph: walk original and copy side by side; values, neighbour order and node identity must match,
    // and no copy may be an original node
    static void p133() {
        same(null, Layer5Problems.lc133CloneGraph(null), "null");
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            Layer5.GraphNode[] g = new Layer5.GraphNode[n];
            for (int i = 0; i < n; i++) g[i] = new Layer5.GraphNode(i + 1);
            Set<Long> used = new HashSet<>();
            for (int i = 1; i < n; i++) { int p = ri(0, i - 1); used.add((long) p * 100 + i); }
            int extra = ri(0, n * 2);
            for (int e = 0; e < extra; e++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; used.add((long) Math.min(u, v) * 100 + Math.max(u, v)); }
            List<Long> es = new ArrayList<>(used); Collections.shuffle(es, rnd);
            for (long e : es) { int u = (int) (e / 100), v = (int) (e % 100); g[u].next.add(g[v]); g[v].next.add(g[u]); }
            Set<Layer5.GraphNode> originals = Collections.newSetFromMap(new IdentityHashMap<>()); originals.addAll(Arrays.asList(g));
            int start = ri(0, n - 1);
            Layer5.GraphNode c = Layer5Problems.lc133CloneGraph(g[start]);
            boolean ok = c != null;
            Map<Layer5.GraphNode, Layer5.GraphNode> map = new IdentityHashMap<>(); Map<Layer5.GraphNode, Layer5.GraphNode> back = new IdentityHashMap<>();
            ArrayDeque<Layer5.GraphNode> q = new ArrayDeque<>();
            if (ok) { map.put(g[start], c); back.put(c, g[start]); q.add(g[start]); }
            while (ok && !q.isEmpty()) {
                Layer5.GraphNode o = q.poll(), k = map.get(o);
                if (k == null || originals.contains(k) || k.val != o.val || k.next.size() != o.next.size()) { ok = false; break; }
                for (int i = 0; i < o.next.size(); i++) {
                    Layer5.GraphNode on = o.next.get(i), kn = k.next.get(i);
                    if (map.containsKey(on)) { if (map.get(on) != kn) { ok = false; break; } }
                    else { if (kn == null || back.containsKey(kn)) { ok = false; break; } map.put(on, kn); back.put(kn, on); q.add(on); }
                }
            }
            ok = ok && map.size() == n;
            List<List<Integer>> adj = new ArrayList<>(); for (Layer5.GraphNode x : g) { List<Integer> l = new ArrayList<>(); for (Layer5.GraphNode y : x.next) l.add(y.val); adj.add(l); }
            check(ok, "adjacency", adj, "start", start + 1);
        }
    }

    // 139 Word Break: mark every prefix length that can be reached by laying down dictionary words
    static boolean ref139(String s, String[] dict) {
        boolean[] reach = new boolean[s.length() + 1]; reach[0] = true;
        for (int i = 0; i < s.length(); i++) if (reach[i]) for (String w : dict) if (s.startsWith(w, i)) reach[i + w.length()] = true;
        return reach[s.length()];
    }
    static void p139() {
        String[] s0 = {"leetcode", "applepenapple", "catsandog", "a", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaab"};
        String[][] d0 = {{"leet", "code"}, {"apple", "pen"}, {"cats", "dog", "sand", "and", "cat"}, {"b"}, {"a", "aa", "aaa", "aaaa"}};
        for (int i = 0; i < s0.length; i++) same(ref139(s0[i], d0[i]), Layer5Problems.lc139WordBreak(s0[i], copy(d0[i])), s0[i], d0[i]);
        for (int t = 0; t < 400; t++) {
            String alpha = t % 2 == 0 ? "ab" : "abc";
            Set<String> d = new LinkedHashSet<>(Arrays.asList(rsa(ri(1, 5), 1, 4, alpha)));
            String[] dict = d.toArray(new String[0]);
            String s;
            if (rb()) { StringBuilder sb = new StringBuilder(); int k = ri(1, 6); for (int i = 0; i < k; i++) sb.append(dict[ri(0, dict.length - 1)]); s = sb.toString(); if (rb() && s.length() > 1) s = s.substring(0, s.length() - 1) + alpha.charAt(ri(0, alpha.length() - 1)); }
            else s = rs(1, 20, alpha);
            same(ref139(s, dict), Layer5Problems.lc139WordBreak(s, copy(dict)), s, dict);
        }
    }

    // 173 BST Iterator: random calls of hasNext and next against the sorted keys
    static void p173() {
        for (int t = 0; t < 300; t++) {
            int n = ri(0, 20);
            int[] v = sorted(distinct(n, t % 3 == 0 ? -1000000 : -50, t % 3 == 0 ? 1000000 : 50));
            Layer2.TreeNode r = rbst(v, 0, n - 1);
            Layer5.BSTIterator it = Layer5Problems.lc173BinarySearchTreeIterator(copyTree(r));
            int pos = 0;
            List<Object> calls = new ArrayList<>();
            while (pos < n || rb()) {
                if (pos < n && rb()) { int got = it.next(); calls.add("next=" + got); same(v[pos], got, levels(r), calls); pos++; }
                else { boolean h = it.hasNext(); calls.add("hasNext=" + h); same(pos < n, h, levels(r), calls); if (pos >= n) break; }
            }
            same(false, it.hasNext(), levels(r), "hasNext at end");
        }
    }

    // 214 Shortest Palindrome: the longest palindromic prefix found by testing each prefix, the rest reversed in front
    static String ref214(String s) {
        for (int k = s.length(); k >= 0; k--) {
            String p = s.substring(0, k);
            if (new StringBuilder(p).reverse().toString().equals(p)) return new StringBuilder(s.substring(k)).reverse() + s;
        }
        return s;
    }
    static void p214() {
        String[] fixed = {"", "a", "aa", "ab", "aacecaaa", "abcd", "abab", "aabba"};
        for (String s : fixed) same(ref214(s), Layer5Problems.lc214ShortestPalindrome(s), s);
        for (int t = 0; t < 400; t++) {
            String s = rs(0, 30, t % 3 == 0 ? "a" + "b" : t % 3 == 1 ? "aab" : "abcdefghijklmnopqrstuvwxyz");
            same(ref214(s), Layer5Problems.lc214ShortestPalindrome(s), s);
        }
        String big = "a".repeat(20000) + "b" + "a".repeat(20000) + "c";
        String want = ref214(big);
        same(want, Layer5Problems.lc214ShortestPalindrome(big), "a*20000 b a*20000 c");
    }

    // 224 Basic Calculator: random expressions built with their value, then a recursive-descent parser in long
    static int pos224;
    static long expr224(String s) {
        long v = 0; int sign = 1; boolean first = true;
        while (pos224 < s.length()) {
            char c = s.charAt(pos224);
            if (c == ' ') { pos224++; continue; }
            if (c == ')') { pos224++; return v; }
            if (c == '+' || c == '-') { sign = c == '-' ? -1 : 1; pos224++; first = false; continue; }
            long a;
            if (c == '(') { pos224++; a = expr224(s); }
            else { long x = 0; while (pos224 < s.length() && Character.isDigit(s.charAt(pos224))) x = x * 10 + (s.charAt(pos224++) - '0'); a = x; }
            v += sign * a; sign = 1; first = false;
        }
        return v;
    }
    static long ref224(String s) { pos224 = 0; return expr224(s); }
    static String sp224() { return ri(0, 3) == 0 ? " " : ""; }
    static String gen224(int depth, boolean big) {
        StringBuilder sb = new StringBuilder();
        if (ri(0, 3) == 0) sb.append('-').append(sp224());
        int k = ri(1, 4);
        for (int i = 0; i < k; i++) {
            if (i > 0) sb.append(sp224()).append(rb() ? '+' : '-').append(sp224());
            if (depth > 0 && ri(0, 2) == 0) sb.append('(').append(sp224()).append(gen224(depth - 1, big)).append(sp224()).append(')');
            else sb.append(big ? ri(0, 100000000) : ri(0, 20));
        }
        return sb.toString();
    }
    static void p224() {
        String[] fixed = {"1 + 1", " 2-1 + 2 ", "(1+(4+5+2)-3)+(6+8)", "-1", "-(2 + 3)", "1-(     -2)", "- (3 + (4 + 5))", "2147483647",
            "-2147483647", "0", "(0)", "((((7))))", "1-(-(-(1)))", "2147483647-2147483647+5", "-(-2147483647)"};
        for (String s : fixed) same(ref224(s), Layer5Problems.lc224BasicCalculator(s), s);
        int done = 0;
        for (int t = 0; t < 600 && done < 450; t++) {
            String s = sp224() + gen224(ri(0, 3), t % 4 == 0) + sp224();
            long want = ref224(s);
            if (want > Integer.MAX_VALUE || want < Integer.MIN_VALUE) continue;
            done++;
            same(want, Layer5Problems.lc224BasicCalculator(s), s);
        }
    }

    // 274 H-Index: try every h from the largest down and count the papers with at least h citations
    static int ref274(int[] c) {
        for (int h = c.length; h > 0; h--) { int k = 0; for (int x : c) if (x >= h) k++; if (k >= h) return h; }
        return 0;
    }
    static void p274() {
        int[][] fixed = {{3, 0, 6, 1, 5}, {1, 3, 1}, {0}, {100}, {0, 0}, {1000, 1000}};
        for (int[] c : fixed) same(ref274(c), Layer5Problems.lc274HIndex(copy(c)), c);
        for (int t = 0; t < 400; t++) { int[] c = ia(1, 30, 0, t % 2 == 0 ? 10 : 1000); same(ref274(c), Layer5Problems.lc274HIndex(copy(c)), c); }
    }

    // 287 Find the Duplicate Number: build the row around a chosen repeated value; the row must stay unchanged
    static void p287() {
        for (int t = 0; t < 400; t++) {
            int n = t < 5 ? 1 + t : ri(1, 25);
            int d = ri(1, n), times = ri(2, n + 1);
            List<Integer> others = new ArrayList<>(); for (int v = 1; v <= n; v++) if (v != d) others.add(v);
            Collections.shuffle(others, rnd);
            int[] a = new int[n + 1]; int i = 0;
            for (int k = 0; k < times; k++) a[i++] = d;
            for (int k = 0; i <= n; k++) a[i++] = others.get(k);
            shuffle(a);
            int[] given = copy(a);
            same(d, Layer5Problems.lc287FindTheDuplicateNumber(given), a);
            same(a, given, "row changed", a);
        }
    }

    // 300 Longest Increasing Subsequence: every subset of places tested for strict rise
    static int ref300(int[] a) {
        int n = a.length, best = 0;
        for (int m = 0; m < (1 << n); m++) {
            long last = Long.MIN_VALUE; boolean ok = true;
            for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) { if (a[i] <= last) ok = false; last = a[i]; }
            if (ok) best = Math.max(best, Integer.bitCount(m));
        }
        return best;
    }
    static void p300() {
        int[][] fixed = {{10, 9, 2, 5, 3, 7, 101, 18}, {0, 1, 0, 3, 2, 3}, {7, 7, 7, 7}, {5}, {-10000, 10000}};
        for (int[] a : fixed) same(ref300(a), Layer5Problems.lc300LongestIncreasingSubsequence(copy(a)), a);
        for (int t = 0; t < 300; t++) { int[] a = ia(1, 14, t % 2 == 0 ? -3 : -10000, t % 2 == 0 ? 3 : 10000); same(ref300(a), Layer5Problems.lc300LongestIncreasingSubsequence(copy(a)), a); }
    }

    // 315 Count of Smaller Numbers After Self: compare every pair
    static void p315() {
        int[][] fixed = {{5, 2, 6, 1}, {-1}, {-1, -1}, {10000, -10000}, {2, 0, 1}};
        List<int[]> cases = new ArrayList<>(Arrays.asList(fixed));
        for (int t = 0; t < 400; t++) cases.add(ia(1, 30, t % 2 == 0 ? -3 : -10000, t % 2 == 0 ? 3 : 10000));
        for (int[] a : cases) {
            List<Integer> want = new ArrayList<>();
            for (int i = 0; i < a.length; i++) { int k = 0; for (int j = i + 1; j < a.length; j++) if (a[j] < a[i]) k++; want.add(k); }
            same(want, Layer5Problems.lc315CountOfSmallerNumbersAfterSelf(copy(a)), a);
        }
    }

    // 332 Reconstruct Itinerary: backtracking that tries the unused tickets in alphabetical order; the first full route wins
    static boolean go332(String at, List<String[]> t, boolean[] used, List<String> route) {
        if (route.size() == t.size() + 1) return true;
        String lastTried = null;
        for (int i = 0; i < t.size(); i++) {
            if (used[i] || !t.get(i)[0].equals(at) || t.get(i)[1].equals(lastTried)) continue;
            lastTried = t.get(i)[1];
            used[i] = true; route.add(t.get(i)[1]);
            if (go332(t.get(i)[1], t, used, route)) return true;
            used[i] = false; route.remove(route.size() - 1);
        }
        return false;
    }
    static List<String> ref332(String[][] tk) {
        List<String[]> t = new ArrayList<>(Arrays.asList(tk));
        t.sort(Comparator.comparing((String[] x) -> x[1]));
        List<String> route = new ArrayList<>(); route.add("JFK");
        go332("JFK", t, new boolean[t.size()], route);
        return route;
    }
    static void p332() {
        String[] airports = {"JFK", "ATL", "SFO", "AAA", "ZZZ", "KUL", "JFL"};
        String[][] ex1 = {{"MUC", "LHR"}, {"JFK", "MUC"}, {"SFO", "SJC"}, {"LHR", "SFO"}};
        String[][] ex2 = {{"JFK", "SFO"}, {"JFK", "ATL"}, {"SFO", "ATL"}, {"ATL", "JFK"}, {"ATL", "SFO"}};
        String[][] ex3 = {{"JFK", "KUL"}, {"JFK", "NRT"}, {"NRT", "JFK"}};
        for (String[][] tk : new String[][][]{ex1, ex2, ex3}) same(ref332(tk), Layer5Problems.lc332ReconstructItinerary(tk), (Object) tk);
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 12), na = ri(2, airports.length);
            String[][] tk = new String[m][]; String at = "JFK";
            for (int i = 0; i < m; i++) { String to = airports[ri(0, na - 1)]; while (to.equals(at)) to = airports[ri(0, na - 1)]; tk[i] = new String[]{at, to}; at = to; }
            for (int i = m - 1; i > 0; i--) { int j = rnd.nextInt(i + 1); String[] x = tk[i]; tk[i] = tk[j]; tk[j] = x; }
            String[][] given = new String[m][]; for (int i = 0; i < m; i++) given[i] = tk[i].clone();
            same(ref332(tk), Layer5Problems.lc332ReconstructItinerary(given), (Object) tk);
        }
    }

    // 347 Top K Frequent Elements: count by scanning, pick k so the answer is unique, compare as sets
    static void p347() {
        int done = 0;
        for (int t = 0; t < 1000 && done < 400; t++) {
            int[] a = t % 4 == 0 ? ia(1, 30, -10000, 10000) : ia(1, 30, -4, 4);
            if (t % 7 == 0) for (int i = 0; i < a.length; i++) if (rb()) a[i] = rb() ? Integer.MAX_VALUE : Integer.MIN_VALUE;
            List<Integer> vals = new ArrayList<>(); List<Integer> cnt = new ArrayList<>();
            for (int x : a) { int at = vals.indexOf(x); if (at < 0) { vals.add(x); cnt.add(1); } else cnt.set(at, cnt.get(at) + 1); }
            List<Integer> fs = new ArrayList<>(cnt); fs.sort(Collections.reverseOrder());
            List<Integer> ks = new ArrayList<>();
            for (int k = 1; k <= fs.size(); k++) if (k == fs.size() || fs.get(k - 1) > fs.get(k)) ks.add(k);
            int k = ks.get(ri(0, ks.size() - 1));
            int cut = fs.get(k - 1);
            List<Integer> want = new ArrayList<>(); for (int i = 0; i < vals.size(); i++) if (cnt.get(i) >= cut) want.add(vals.get(i));
            done++;
            same(sorted(want), sorted(Layer5Problems.lc347TopKFrequentElements(copy(a), k)), a, k);
        }
    }

    // 378 Kth Smallest in a Sorted Matrix: flatten, sort and index
    static void p378() {
        for (int t = 0; t < 400; t++) {
            int n = t < 3 ? 1 : ri(1, 8);
            int[][] g = new int[n][n];
            int base = t % 4 == 0 ? -1000000000 : ri(-10, 10), stepMax = t % 4 == 0 ? 300000000 : 3;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                long lo = base; if (i > 0) lo = Math.max(lo, g[i - 1][j]); if (j > 0) lo = Math.max(lo, g[i][j - 1]);
                g[i][j] = (int) Math.min(1000000000L, lo + ri(0, stepMax));
            }
            int[] flat = new int[n * n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) flat[i * n + j] = g[i][j];
            Arrays.sort(flat);
            int k = ri(1, n * n);
            same(flat[k - 1], Layer5Problems.lc378KthSmallestElementInASortedMatrix(copy(g), k), g, k);
        }
    }

    // 402 Remove K Digits: every way of keeping n-k digits, smallest number kept (leading zeros dropped)
    static String strip402(String s) { int i = 0; while (i < s.length() - 1 && s.charAt(i) == '0') i++; return s.isEmpty() ? "0" : s.substring(i); }
    static boolean less402(String a, String b) { return a.length() != b.length() ? a.length() < b.length() : a.compareTo(b) < 0; }
    static String ref402(String num, int k) {
        int n = num.length(); String best = null;
        for (int m = 0; m < (1 << n); m++) {
            if (Integer.bitCount(m) != k) continue;
            StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 0) sb.append(num.charAt(i));
            String v = strip402(sb.toString());
            if (best == null || less402(v, best)) best = v;
        }
        return best;
    }
    static void p402() {
        String[] fs = {"1432219", "10200", "10", "9", "0", "112", "100000", "1234567890"};
        int[] fk = {3, 1, 2, 1, 0, 1, 1, 9};
        for (int i = 0; i < fs.length; i++) same(ref402(fs[i], fk[i]), Layer5Problems.lc402RemoveKDigits(fs[i], fk[i]), fs[i], fk[i]);
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            String num = n == 1 ? rs(1, "0123456789") : rs(1, "123456789") + rs(n - 1, t % 2 == 0 ? "0123456789" : "019");
            int k = ri(0, n);
            same(ref402(num, k), Layer5Problems.lc402RemoveKDigits(num, k), num, k);
        }
    }

    // 410 Split Array Largest Sum: every placement of k-1 cuts, the smallest largest piece
    static long ref410(int[] a, int k) {
        int n = a.length; long best = Long.MAX_VALUE;
        for (int m = 0; m < (1 << (n - 1)); m++) {
            if (Integer.bitCount(m) != k - 1) continue;
            long cur = 0, worst = 0;
            for (int i = 0; i < n; i++) { cur += a[i]; if (i == n - 1 || (m >> i & 1) == 1) { worst = Math.max(worst, cur); cur = 0; } }
            best = Math.min(best, worst);
        }
        return best;
    }
    static void p410() {
        int[][] fa = {{7, 2, 5, 10, 8}, {1, 2, 3, 4, 5}, {1, 4, 4}, {0}, {0, 0, 0}, {1000000, 1000000, 1000000}};
        int[] fk = {2, 2, 3, 1, 2, 1};
        for (int i = 0; i < fa.length; i++) same(ref410(fa[i], fk[i]), Layer5Problems.lc410SplitArrayLargestSum(copy(fa[i]), fk[i]), fa[i], fk[i]);
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 12, 0, t % 3 == 0 ? 1000000 : 10);
            int k = ri(1, Math.min(50, a.length));
            same(ref410(a, k), Layer5Problems.lc410SplitArrayLargestSum(copy(a), k), a, k);
        }
        int[] big = new int[1000]; Arrays.fill(big, 1000000);
        same(1000000000L, Layer5Problems.lc410SplitArrayLargestSum(copy(big), 1), "1000 values of 10^6, k 1");
    }

    // 424 Longest Repeating Character Replacement: every stretch kept when its commonest letter plus k covers it
    static int ref424(String s, int k) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) { int[] c = new int[128]; int top = 0; for (int j = i; j < s.length(); j++) { top = Math.max(top, ++c[s.charAt(j)]); if (top + k >= j - i + 1) best = Math.max(best, j - i + 1); } }
        return best;
    }
    static void p424() {
        String[] fs = {"ABAB", "AABABBA", "A", "AAAA", "ABCDE", "ABBB"};
        int[] fk = {2, 1, 0, 0, 1, 0};
        for (int i = 0; i < fs.length; i++) same(ref424(fs[i], fk[i]), Layer5Problems.lc424LongestRepeatingCharacterReplacement(fs[i], fk[i]), fs[i], fk[i]);
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 30, t % 2 == 0 ? "AB" : "ABCDEZ"); int k = ri(0, s.length());
            same(ref424(s, k), Layer5Problems.lc424LongestRepeatingCharacterReplacement(s, k), s, k);
        }
    }

    // 430 Flatten a Multilevel List: a random nested list, read by recursion (node, its child list, then the rest)
    static int left430;
    static Layer5.LevelNode build430(int depth, List<Object> shape) {
        int len = ri(1, 4); Layer5.LevelNode head = null, tail = null;
        for (int i = 0; i < len && left430 > 0; i++) {
            Layer5.LevelNode x = new Layer5.LevelNode(ri(-100000, 100000)); left430--;
            shape.add(x.val);
            if (head == null) head = x; else tail.next = x;
            tail = x;
            if (depth > 0 && left430 > 0 && ri(0, 2) == 0) { List<Object> sub = new ArrayList<>(); x.child = build430(depth - 1, sub); shape.add(sub); }
        }
        return head;
    }
    static void read430(Layer5.LevelNode h, List<Integer> out) { for (; h != null; h = h.next) { out.add(h.val); read430(h.child, out); } }
    static void p430() {
        same(new ArrayList<Integer>(), Layer5Problems.lc430FlattenAMultilevelDoublyLinkedList(null), "null");
        for (int t = 0; t < 400; t++) {
            left430 = ri(1, 25);
            List<Object> shape = new ArrayList<>();
            Layer5.LevelNode h = build430(ri(0, 4), shape);
            List<Integer> want = new ArrayList<>(); read430(h, want);
            same(want, Layer5Problems.lc430FlattenAMultilevelDoublyLinkedList(h), shape);
        }
    }

    // 438 Find All Anagrams: every start, the stretch's sorted letters against the pattern's
    static List<Integer> ref438(String s, String p) {
        List<Integer> out = new ArrayList<>(); char[] pc = p.toCharArray(); Arrays.sort(pc);
        for (int i = 0; i + p.length() <= s.length(); i++) { char[] w = s.substring(i, i + p.length()).toCharArray(); Arrays.sort(w); if (Arrays.equals(w, pc)) out.add(i); }
        return out;
    }
    static void p438() {
        String[][] fixed = {{"cbaebabacd", "abc"}, {"abab", "ab"}, {"a", "a"}, {"a", "ab"}, {"aaaa", "aa"}};
        for (String[] c : fixed) same(ref438(c[0], c[1]), Layer5Problems.lc438FindAllAnagramsInAString(c[0], c[1]), c[0], c[1]);
        for (int t = 0; t < 400; t++) {
            String al = t % 2 == 0 ? "ab" : "abcz";
            String s = rs(1, 30, al), p = rs(1, 5, al);
            same(ref438(s, p), Layer5Problems.lc438FindAllAnagramsInAString(s, p), s, p);
        }
    }

    // 450 Delete Node in a BST: the result must be a search tree holding exactly the old keys minus the key
    static void in450(Layer2.TreeNode t, List<Integer> out, int[] guard) { if (t == null) return; if (++guard[0] > 100) return; in450(t.left, out, guard); out.add(t.val); in450(t.right, out, guard); }
    static boolean bst450(Layer2.TreeNode t, long lo, long hi) { return t == null || (t.val > lo && t.val < hi && bst450(t.left, lo, t.val) && bst450(t.right, t.val, hi)); }
    static void p450() {
        same(null, Layer5Problems.lc450DeleteNodeInABST(null, 0), "empty tree, key 0");
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20);
            int[] v = sorted(distinct(n, t % 4 == 0 ? -100000 : -30, t % 4 == 0 ? 100000 : 30));
            Layer2.TreeNode r = rbst(v, 0, n - 1);
            int key = rb() ? v[ri(0, n - 1)] : ri(-31, 31);
            List<Integer> want = new ArrayList<>(); for (int x : v) if (x != key) want.add(x);
            Layer2.TreeNode got = Layer5Problems.lc450DeleteNodeInABST(copyTree(r), key);
            List<Integer> in = new ArrayList<>(); in450(got, in, new int[1]);
            check(in.equals(want) && bst450(got, Long.MIN_VALUE, Long.MAX_VALUE), "tree", levels(r), "key", key, "got", in.size() > 60 ? "too many nodes" : levels(got));
        }
    }

    // 460 LFU Cache: a model keeping value, use count and last-use time per key; evict the fewest uses, then the oldest use
    static void p460() {
        for (int t = 0; t < 400; t++) {
            int cap = ri(1, 4), steps = ri(1, 40), keys = ri(1, 7);
            int[][] st = new int[steps][];
            for (int i = 0; i < steps; i++) st[i] = rb() ? new int[]{0, ri(0, keys)} : new int[]{1, ri(0, keys), ri(0, 100000)};
            Map<Integer, long[]> m = new HashMap<>(); // key -> {value, uses, last}
            List<Integer> want = new ArrayList<>(); long clock = 0;
            for (int[] s : st) {
                clock++;
                long[] e = m.get(s[1]);
                if (s[0] == 0) { if (e == null) want.add(-1); else { e[1]++; e[2] = clock; want.add((int) e[0]); } }
                else if (e != null) { e[0] = s[2]; e[1]++; e[2] = clock; }
                else {
                    if (m.size() == cap) {
                        int victim = -1; long[] ve = null;
                        for (Map.Entry<Integer, long[]> x : m.entrySet()) { long[] y = x.getValue(); if (ve == null || y[1] < ve[1] || (y[1] == ve[1] && y[2] < ve[2])) { ve = y; victim = x.getKey(); } }
                        m.remove(victim);
                    }
                    m.put(s[1], new long[]{s[2], 1, clock});
                }
            }
            same(want, Layer5Problems.lc460LFUCache(cap, copy(st)), cap, st);
        }
    }

    // 474 Ones and Zeroes: every subset of the strings within the budget
    static void p474() {
        for (int t = 0; t < 400; t++) {
            String[] s = rsa(ri(1, 12), 1, 6, "01");
            int m = ri(1, 12), n = ri(1, 12);
            int[] z = new int[s.length], o = new int[s.length];
            for (int i = 0; i < s.length; i++) for (char c : s[i].toCharArray()) if (c == '0') z[i]++; else o[i]++;
            int best = 0;
            for (int mask = 0; mask < (1 << s.length); mask++) { int zz = 0, oo = 0; for (int i = 0; i < s.length; i++) if ((mask >> i & 1) == 1) { zz += z[i]; oo += o[i]; } if (zz <= m && oo <= n) best = Math.max(best, Integer.bitCount(mask)); }
            same(best, Layer5Problems.lc474OnesAndZeroes(copy(s), m, n), s, m, n);
        }
        String[] ex = {"10", "0001", "111001", "1", "0"};
        same(4, Layer5Problems.lc474OnesAndZeroes(copy(ex), 5, 3), ex, 5, 3);
    }

    // 493 Reverse Pairs: every pair compared in long
    static void p493() {
        int[][] fixed = {{1, 3, 2, 3, 1}, {2, 4, 3, 5, 1}, {1}, {Integer.MAX_VALUE, Integer.MAX_VALUE}, {Integer.MAX_VALUE, Integer.MIN_VALUE},
            {Integer.MIN_VALUE, Integer.MIN_VALUE}, {-1, -1}, {-5, -3}, {Integer.MAX_VALUE, 1073741823, 1073741824}};
        List<int[]> cases = new ArrayList<>(Arrays.asList(fixed));
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 30, -10, 10);
            if (t % 3 == 0) for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt();
            if (t % 5 == 0) for (int i = 0; i < a.length; i++) if (rb()) a[i] = rb() ? Integer.MAX_VALUE - ri(0, 2) : Integer.MIN_VALUE + ri(0, 2);
            cases.add(a);
        }
        for (int[] a : cases) {
            long k = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((long) a[i] > 2L * a[j]) k++;
            same(k, Layer5Problems.lc493ReversePairs(copy(a)), a);
        }
    }

    // 529 Minesweeper: the click simulated by recursion over cells
    static void open529(char[][] g, int r, int c) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != 'E') return;
        int k = 0;
        for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) { int nr = r + dr, nc = c + dc; if ((dr != 0 || dc != 0) && nr >= 0 && nc >= 0 && nr < g.length && nc < g[0].length && (g[nr][nc] == 'M' || g[nr][nc] == 'X')) k++; }
        if (k > 0) { g[r][c] = (char) ('0' + k); return; }
        g[r][c] = 'B';
        for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) if (dr != 0 || dc != 0) open529(g, r + dr, c + dc);
    }
    static void click529(char[][] g, int r, int c) { if (g[r][c] == 'M') g[r][c] = 'X'; else open529(g, r, c); }
    static void p529() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 8), C = ri(1, 8);
            char[][] g = new char[R][C];
            double p = t % 3 == 0 ? 0.05 : t % 3 == 1 ? 0.2 : 0.4;
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) g[i][j] = rnd.nextDouble() < p ? 'M' : 'E';
            // some earlier safe clicks, so the board may already show B and digits
            int earlier = ri(0, 2);
            for (int e = 0; e < earlier; e++) { int r = ri(0, R - 1), c = ri(0, C - 1); if (g[r][c] == 'E') open529(g, r, c); }
            List<int[]> can = new ArrayList<>();
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (g[i][j] == 'E' || g[i][j] == 'M') can.add(new int[]{i, j});
            if (can.isEmpty()) continue;
            int[] click = can.get(ri(0, can.size() - 1));
            char[][] want = copy(g); click529(want, click[0], click[1]);
            List<String> rows = new ArrayList<>(); for (char[] row : g) rows.add(new String(row));
            char[][] got = Layer5Problems.lc529Minesweeper(copy(g), click.clone());
            List<String> gotRows = new ArrayList<>(); if (got != null) for (char[] row : got) gotRows.add(new String(row));
            List<String> wantRows = new ArrayList<>(); for (char[] row : want) wantRows.add(new String(row));
            same(wantRows, gotRows, rows, click);
        }
    }

    // 547 Number of Provinces: label the cities by repeated breadth-first sweeps over the matrix
    static void p547() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 14);
            int[][] g = new int[n][n];
            double p = rd(0, 0.5);
            for (int i = 0; i < n; i++) { g[i][i] = 1; for (int j = i + 1; j < n; j++) if (rnd.nextDouble() < p) g[i][j] = g[j][i] = 1; }
            boolean[] seen = new boolean[n]; int groups = 0;
            for (int s = 0; s < n; s++) {
                if (seen[s]) continue; groups++;
                ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s); seen[s] = true;
                while (!q.isEmpty()) { int u = q.poll(); for (int v = 0; v < n; v++) if (g[u][v] == 1 && !seen[v]) { seen[v] = true; q.add(v); } }
            }
            same(groups, Layer5Problems.lc547NumberOfProvinces(copy(g)), g);
        }
    }

    // 552 Student Attendance Record II: all records listed for small n; for larger n the records without an absence
    // (no three lates in a row) times the place of the single absence, and for the largest n a day-by-day count
    static final long MOD552 = 1_000_000_007L;
    static int brute552(int n) {
        int total = 0, all = 1; for (int i = 0; i < n; i++) all *= 3;
        for (int code = 0; code < all; code++) {
            int x = code, abs = 0, run = 0; boolean ok = true;
            for (int i = 0; i < n; i++) { int d = x % 3; x /= 3; if (d == 1) { abs++; run = 0; } else if (d == 2) { run++; if (run >= 3) ok = false; } else run = 0; }
            if (ok && abs < 2) total++;
        }
        return total;
    }
    static void p552() {
        for (int n = 1; n <= 9; n++) same(brute552(n), Layer5Problems.lc552StudentAttendanceRecordII(n), n);
        long[] f = new long[601]; f[0] = 1; f[1] = 2; f[2] = 4;
        for (int i = 3; i <= 600; i++) f[i] = (f[i - 1] + f[i - 2] + f[i - 3]) % MOD552;
        for (int n = 1; n <= 600; n += (n < 100 ? 1 : 7)) {
            long want = f[n];
            for (int i = 0; i < n; i++) want = (want + f[i] * f[n - 1 - i]) % MOD552;
            same(want, Layer5Problems.lc552StudentAttendanceRecordII(n), n);
        }
        for (int n : new int[]{1000, 4321, 50000, 99999, 100000}) {
            // states: no absence / one absence, with the late run ending the record
            long[] noA = {1, 0, 0}, oneA = {0, 0, 0};
            for (int d = 0; d < n; d++) {
                long sNo = (noA[0] + noA[1] + noA[2]) % MOD552, sOne = (oneA[0] + oneA[1] + oneA[2]) % MOD552;
                long[] nNo = {sNo, noA[0], noA[1]};
                long[] nOne = {(sOne + sNo) % MOD552, oneA[0], oneA[1]};
                noA = nNo; oneA = nOne;
            }
            long want = (noA[0] + noA[1] + noA[2] + oneA[0] + oneA[1] + oneA[2]) % MOD552;
            same(want, Layer5Problems.lc552StudentAttendanceRecordII(n), n);
        }
    }

    // 567 Permutation in String: every window of the second string compared by sorted letters
    static void p567() {
        String[][] fixed = {{"ab", "eidbaooo"}, {"ab", "eidboaoo"}, {"a", "a"}, {"ab", "a"}, {"abc", "bbbca"}};
        List<String[]> cases = new ArrayList<>(Arrays.asList(fixed));
        for (int t = 0; t < 400; t++) { String al = t % 2 == 0 ? "ab" : "abcz"; cases.add(new String[]{rs(1, 5, al), rs(1, 25, al)}); }
        for (String[] c : cases) {
            char[] a = c[0].toCharArray(); Arrays.sort(a); boolean want = false;
            for (int i = 0; i + a.length <= c[1].length(); i++) { char[] w = c[1].substring(i, i + a.length).toCharArray(); Arrays.sort(w); if (Arrays.equals(a, w)) want = true; }
            same(want, Layer5Problems.lc567PermutationInString(c[0], c[1]), c[0], c[1]);
        }
    }

    // 687 Longest Univalue Path: every pair of nodes, the path between them walked with parent links
    static void collect687(Layer2.TreeNode t, Layer2.TreeNode par, int d, List<Layer2.TreeNode> nodes, Map<Layer2.TreeNode, Layer2.TreeNode> up, Map<Layer2.TreeNode, Integer> depth) {
        if (t == null) return;
        nodes.add(t); up.put(t, par); depth.put(t, d);
        collect687(t.left, t, d + 1, nodes, up, depth); collect687(t.right, t, d + 1, nodes, up, depth);
    }
    static int ref687(Layer2.TreeNode root) {
        List<Layer2.TreeNode> nodes = new ArrayList<>(); Map<Layer2.TreeNode, Layer2.TreeNode> up = new HashMap<>(); Map<Layer2.TreeNode, Integer> depth = new HashMap<>();
        collect687(root, null, 0, nodes, up, depth);
        int best = 0;
        for (Layer2.TreeNode a : nodes) for (Layer2.TreeNode b : nodes) {
            int v = a.val, len = 0; boolean ok = true; Layer2.TreeNode x = a, y = b;
            while (depth.get(x) > depth.get(y)) { ok &= x.val == v; x = up.get(x); len++; }
            while (depth.get(y) > depth.get(x)) { ok &= y.val == v; y = up.get(y); len++; }
            while (x != y) { ok &= x.val == v && y.val == v; x = up.get(x); y = up.get(y); len += 2; }
            ok &= x.val == v;
            if (ok) best = Math.max(best, len);
        }
        return best;
    }
    static void p687() {
        same(0, Layer5Problems.lc687LongestUnivaluePath(null), "empty tree");
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode r = rtree(ri(1, 16), 0, t % 3 == 0 ? 0 : t % 3 == 1 ? 1 : 3);
            same(ref687(r), Layer5Problems.lc687LongestUnivaluePath(copyTree(r)), levels(r));
        }
    }

    // 713 Subarray Product Less Than K: every stretch, the product grown until it reaches k
    static void p713() {
        int[][] fa = {{10, 5, 2, 6}, {1, 2, 3}, {1, 1, 1}, {1000}, {1000, 1000, 1000}};
        int[] fk = {100, 0, 1, 1000000, 1000000};
        List<Object[]> cases = new ArrayList<>(); for (int i = 0; i < fa.length; i++) cases.add(new Object[]{fa[i], fk[i]});
        for (int t = 0; t < 400; t++) cases.add(new Object[]{ia(1, 30, 1, t % 2 == 0 ? 5 : 1000), t % 3 == 0 ? ri(0, 2) : ri(0, 1000000)});
        for (Object[] c : cases) {
            int[] a = (int[]) c[0]; int k = (Integer) c[1]; long want = 0;
            for (int i = 0; i < a.length; i++) { long p = 1; for (int j = i; j < a.length; j++) { p *= a[j]; if (p >= k) break; want++; } }
            same(want, Layer5Problems.lc713SubarrayProductLessThanK(copy(a), k), a, k);
        }
    }

    // 719 K-th Smallest Pair Distance: all pair gaps sorted
    static void p719() {
        int[][] fa = {{1, 3, 1}, {1, 1, 1}, {1, 6, 1}, {0, 1000000}, {62, 100, 4}};
        int[] fk = {1, 2, 3, 1, 2};
        for (int i = 0; i < fa.length; i++) {
            List<Integer> d = new ArrayList<>(); for (int x = 0; x < fa[i].length; x++) for (int y = x + 1; y < fa[i].length; y++) d.add(Math.abs(fa[i][x] - fa[i][y]));
            Collections.sort(d);
            same(d.get(fk[i] - 1), Layer5Problems.lc719FindKthSmallestPairDistance(copy(fa[i]), fk[i]), fa[i], fk[i]);
        }
        for (int t = 0; t < 400; t++) {
            int[] a = ia(2, 30, 0, t % 2 == 0 ? 10 : 1000000);
            List<Integer> d = new ArrayList<>(); for (int x = 0; x < a.length; x++) for (int y = x + 1; y < a.length; y++) d.add(Math.abs(a[x] - a[y]));
            Collections.sort(d);
            int k = ri(1, d.size());
            same(d.get(k - 1), Layer5Problems.lc719FindKthSmallestPairDistance(copy(a), k), a, k);
        }
    }

    // ---- 44 problems, Layer5Problems.java lines 218 to 679

    // 721 Accounts Merge: join accounts by repeated passes until no two groups share an address
    static List<List<String>> ref721(List<List<String>> acc) {
        List<String> names = new ArrayList<>(); List<Set<String>> groups = new ArrayList<>();
        for (List<String> a : acc) { names.add(a.get(0)); groups.add(new TreeSet<>(a.subList(1, a.size()))); }
        boolean changed = true;
        while (changed) {
            changed = false;
            outer:
            for (int i = 0; i < groups.size(); i++) for (int j = i + 1; j < groups.size(); j++) {
                boolean share = false; for (String e : groups.get(j)) if (groups.get(i).contains(e)) { share = true; break; }
                if (share) { groups.get(i).addAll(groups.get(j)); groups.remove(j); names.remove(j); changed = true; break outer; }
            }
        }
        List<List<String>> out = new ArrayList<>();
        for (int i = 0; i < groups.size(); i++) { List<String> l = new ArrayList<>(); l.add(names.get(i)); l.addAll(groups.get(i)); out.add(l); }
        return out;
    }
    static void p721() {
        String[] nameSet = {"John", "Mary", "Ann", "Bob"};
        for (int t = 0; t < 300; t++) {
            int people = ri(1, 6), emailsN = ri(people, 14);
            int[] owner = new int[emailsN]; for (int e = 0; e < emailsN; e++) owner[e] = e < people ? e : ri(0, people - 1);
            String[] pname = new String[people]; for (int p = 0; p < people; p++) pname[p] = nameSet[ri(0, nameSet.length - 1)];
            List<List<String>> acc = new ArrayList<>();
            int accN = ri(1, 10);
            for (int a = 0; a < accN; a++) {
                int p = ri(0, people - 1);
                List<Integer> mine = new ArrayList<>(); for (int e = 0; e < emailsN; e++) if (owner[e] == p) mine.add(e);
                List<String> row = new ArrayList<>(); row.add(pname[p]);
                int cnt = ri(1, Math.min(4, mine.size()));
                Collections.shuffle(mine, rnd);
                for (int i = 0; i < cnt; i++) row.add((char) ('a' + mine.get(i) % 7) + "" + mine.get(i) + "@mail.com");
                if (t % 10 == 0) row.add(row.get(1));     // an address repeated inside one account
                acc.add(row);
            }
            List<List<String>> in = new ArrayList<>(); for (List<String> r : acc) in.add(new ArrayList<>(r));
            List<List<String>> got = Layer5Problems.lc721AccountsMerge(in);
            same(sortedStringLists(ref721(acc), false), got == null ? null : sortedStringLists(got, false), acc);
        }
    }

    // 732 My Calendar III: after each booking, count the bookings covering every booked start and keep the largest
    static int[] ref732(int[][] b) {
        int[] out = new int[b.length];
        for (int i = 0; i < b.length; i++) {
            int best = 0;
            for (int p = 0; p <= i; p++) { int c = 0; for (int q = 0; q <= i; q++) if (b[q][0] <= b[p][0] && b[p][0] < b[q][1]) c++; best = Math.max(best, c); }
            out[i] = best;
        }
        return out;
    }
    static void p732() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 25); int[][] b = new int[n][];
            for (int i = 0; i < n; i++) {
                if (t % 5 == 0) { int s = ri(0, 1_000_000_000 - 1); b[i] = new int[]{s, (int) Math.min(1_000_000_000L, s + rl(1, 1_000_000_000L))}; }
                else { int s = ri(0, 30); b[i] = new int[]{s, s + ri(1, 10)}; }
            }
            same(ref732(b), Layer5Problems.lc732MyCalendarIII(copy(b)), b);
        }
    }

    // 797 All Paths From Source to Target: a plain walk that lists every path from node 0 to node n-1
    static void walk797(int[][] g, int u, List<Integer> path, List<List<Integer>> out) {
        path.add(u);
        if (u == g.length - 1) out.add(new ArrayList<>(path));
        else for (int v : g[u]) walk797(g, v, path, out);
        path.remove(path.size() - 1);
    }
    static void p797() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 11);
            int[] order = perm(n);                      // a random topological order; edges go forward in it
            int[] pos = new int[n]; for (int i = 0; i < n; i++) pos[order[i]] = i;
            double dens = rd(0.1, 0.9);
            int[][] g = new int[n][];
            for (int u = 0; u < n; u++) { List<Integer> l = new ArrayList<>(); for (int v = 0; v < n; v++) if (pos[v] > pos[u] && rnd.nextDouble() < dens) l.add(v); Collections.shuffle(l, rnd); g[u] = arr(l); }
            List<List<Integer>> exp = new ArrayList<>(); walk797(g, 0, new ArrayList<>(), exp);
            List<List<Integer>> got = Layer5Problems.lc797AllPathsFromSourceToTarget(copy(g));
            same(sortedLists(exp, false), got == null ? null : sortedLists(got, false), g);
        }
    }

    // 862 Shortest Subarray with Sum at Least K: try every stretch with a long running sum
    static int ref862(int[] a, int k) {
        int best = -1;
        for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s >= k) { if (best < 0 || j - i + 1 < best) best = j - i + 1; break; } } }
        return best;
    }
    static void p862() {
        for (int t = 0; t < 400; t++) {
            int[] a; int k;
            if (t % 4 == 0) { a = ia(1, 40, -100000, 100000); k = ri(1, 1_000_000_000); }
            else { a = ia(1, 30, -10, 10); k = ri(1, 30); }
            same(ref862(a, k), Layer5Problems.lc862ShortestSubarrayWithSumAtLeastK(copy(a), k), a, k);
        }
        int[] big = new int[100000]; Arrays.fill(big, 100000);
        same(10000, Layer5Problems.lc862ShortestSubarrayWithSumAtLeastK(big, 1_000_000_000), "100000 x 100000", 1_000_000_000);
    }

    // 875 Koko Eating Bananas: a speed scan from 1 for small piles; for large piles the answer must clear in h hours and the speed one below must not
    static long hours875(int[] p, long s) { long h = 0; for (int x : p) h += (x + s - 1) / s; return h; }
    static void p875() {
        for (int t = 0; t < 400; t++) {
            boolean big = t % 3 == 0;
            int[] p = big ? ia(1, 20, 1, 1_000_000_000) : ia(1, 12, 1, 60);
            int h = big ? (t % 2 == 0 ? ri(p.length, 1_000_000_000) : ri(p.length, p.length + 30)) : ri(p.length, p.length * 8);
            int got = Layer5Problems.lc875KokoEatingBananas(copy(p), h);
            if (!big) { long s = 1; while (hours875(p, s) > h) s++; same((int) s, got, p, h); }
            else check(got >= 1 && hours875(p, got) <= h && (got == 1 || hours875(p, got - 1) > h), "input", p, h, "got", got);
        }
    }

    // 887 Super Egg Drop: the textbook table over (eggs, floors) trying every first floor
    static int[][] table887;
    static void p887() {
        int K = 8, N = 220;
        if (table887 == null) {
            table887 = new int[K + 1][N + 1];
            for (int f = 1; f <= N; f++) table887[1][f] = f;
            for (int e = 2; e <= K; e++) for (int f = 1; f <= N; f++) {
                int best = Integer.MAX_VALUE;
                for (int x = 1; x <= f; x++) best = Math.min(best, 1 + Math.max(table887[e - 1][x - 1], table887[e][f - x]));
                table887[e][f] = best;
            }
        }
        for (int t = 0; t < 400; t++) { int k = ri(1, K), n = ri(1, N); same(table887[k][n], Layer5Problems.lc887SuperEggDrop(k, n), k, n); }
        same(10000, Layer5Problems.lc887SuperEggDrop(1, 10000), 1, 10000);
        same(141, Layer5Problems.lc887SuperEggDrop(2, 10000), 2, 10000);   // 141*142/2 >= 10000 > 140*141/2
        same(14, Layer5Problems.lc887SuperEggDrop(100, 10000), 100, 10000); // 2^14 > 10000 >= 2^13
        same(1, Layer5Problems.lc887SuperEggDrop(100, 1), 100, 1);
    }

    // 907 Sum of Subarray Minimums: every stretch with a running minimum, summed exactly then reduced
    static long ref907(int[] a) {
        long s = 0;
        for (int i = 0; i < a.length; i++) { int m = Integer.MAX_VALUE; for (int j = i; j < a.length; j++) { m = Math.min(m, a[j]); s += m; } }
        return s % 1_000_000_007L;
    }
    static void p907() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 40 == 0 ? ia(ri(1500, 3000), 20000, 30000) : t % 2 == 0 ? ia(1, 30, 1, 30000) : ia(1, 20, 1, 5);
            same(ref907(a), Layer5Problems.lc907SumOfSubarrayMinimums(copy(a)), a.length > 40 ? "length " + a.length : a);
        }
    }

    // 973 K Closest Points to Origin: the answer holds k input points and none left out is nearer than one kept
    static void p973() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25), k = ri(1, n);
            int[][] pts = new int[n][];
            for (int i = 0; i < n; i++) pts[i] = t % 3 == 0 ? new int[]{ri(-10000, 10000), ri(-10000, 10000)} : new int[]{ri(-4, 4), ri(-4, 4)};
            int[][] got = Layer5Problems.lc973KClosestPointsToOrigin(copy(pts), k);
            boolean ok = got != null && got.length == k;
            if (ok) {
                List<String> pool = new ArrayList<>(); for (int[] p : pts) pool.add(p[0] + "," + p[1]);
                long worstKept = -1;
                for (int[] g : got) { if (g == null || g.length != 2 || !pool.remove(g[0] + "," + g[1])) { ok = false; break; } worstKept = Math.max(worstKept, (long) g[0] * g[0] + (long) g[1] * g[1]); }
                if (ok) for (String s : pool) { String[] xy = s.split(","); long x = Long.parseLong(xy[0]), y = Long.parseLong(xy[1]); if (x * x + y * y < worstKept) ok = false; }
            }
            check(ok, "input", pts, k, "got", got);
        }
    }

    // 981 Time Based Key-Value Store: a list of (key, time, value) scanned for the latest time at or before the asked one
    static void p981() {
        for (int t = 0; t < 300; t++) {
            Layer5.TimeMap m = Layer5Problems.lc981TimeBasedKeyValueStore();
            List<Object[]> model = new ArrayList<>();
            int time = 0; List<String> log = new ArrayList<>();
            int ops = ri(1, 40); String keys = t % 2 == 0 ? "ab" : "abcd";
            for (int o = 0; o < ops; o++) {
                String key = rs(1, 2, keys);
                if (rb()) {
                    time += t % 5 == 0 ? ri(1, 2_000_000) : ri(1, 3);
                    String val = rs(1, 3, "xyz");
                    m.set(key, val, time); model.add(new Object[]{key, time, val}); log.add("set " + key + " " + val + " " + time);
                } else {
                    int at = t % 5 == 0 ? ri(1, 10_000_000) : ri(1, time + 3);
                    String exp = ""; int bestT = -1;
                    for (Object[] e : model) if (e[0].equals(key) && (int) e[1] <= at && (int) e[1] > bestT) { bestT = (int) e[1]; exp = (String) e[2]; }
                    String got = m.get(key, at); log.add("get " + key + " " + at);
                    same(exp, got, log);
                }
            }
        }
    }

    // 1004 Max Consecutive Ones III: every stretch, counting its zeros
    static int ref1004(int[] a, int k) {
        int best = 0;
        for (int i = 0; i < a.length; i++) { int z = 0; for (int j = i; j < a.length; j++) { if (a[j] == 0) z++; if (z > k) break; best = Math.max(best, j - i + 1); } }
        return best;
    }
    static void p1004() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 30, 0, 1); int k = ri(0, a.length);
            same(ref1004(a, k), Layer5Problems.lc1004MaxConsecutiveOnesIII(copy(a), k), a, k);
        }
    }

    // 1025 Divisor Game: play the game out from 1 upward, a number wins if some proper divisor move leaves a losing number
    static void p1025() {
        boolean[] win = new boolean[1001];
        for (int x = 2; x <= 1000; x++) for (int d = 1; d < x; d++) if (x % d == 0 && !win[x - d]) { win[x] = true; break; }
        for (int n = 1; n <= 1000; n++) same(win[n], Layer5Problems.lc1025DivisorGame(n), n);
    }

    // 1094 Car Pooling: count the riders on board at every point of the road
    static boolean ref1094(int[][] trips, int cap) {
        for (int x = 0; x <= 1000; x++) { long on = 0; for (int[] tr : trips) if (tr[1] <= x && x < tr[2]) on += tr[0]; if (on > cap) return false; }
        return true;
    }
    static void p1094() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 15); int[][] tr = new int[n][];
            for (int i = 0; i < n; i++) {
                int a = t % 4 == 0 ? ri(0, 999) : ri(0, 20), b = t % 4 == 0 ? ri(a + 1, 1000) : ri(a + 1, Math.min(1000, a + 8));
                tr[i] = new int[]{ri(1, t % 6 == 0 ? 100 : 6), a, b};
            }
            int cap = t % 6 == 0 ? ri(1, 100000) : ri(1, 15);
            same(ref1094(tr, cap), Layer5Problems.lc1094CarPooling(copy(tr), cap), tr, cap);
        }
    }

    // 1122 Relative Sort Array: sort with a comparator that ranks by place in the second row, the rest by value after them
    static void p1122() {
        for (int t = 0; t < 400; t++) {
            int[] a2 = distinct(ri(0, 8), 0, 20);
            int n = ri(Math.max(1, a2.length), 25); int[] a1 = new int[n];
            for (int i = 0; i < n; i++) a1[i] = i < a2.length ? a2[i] : (rb() && a2.length > 0 ? a2[ri(0, a2.length - 1)] : ri(0, t % 5 == 0 ? 1000 : 20));
            shuffle(a1);
            if (a2.length == 0) a2 = new int[]{a1[0]};
            Map<Integer, Integer> rank = new HashMap<>(); for (int i = 0; i < a2.length; i++) rank.put(a2[i], i);
            List<Integer> l = list(a1);
            l.sort((x, y) -> { int rx = rank.getOrDefault(x, 1000 + x), ry = rank.getOrDefault(y, 1000 + y); return Integer.compare(rx, ry); });
            same(arr(l), Layer5Problems.lc1122RelativeSortArray(copy(a1), copy(a2)), a1, a2);
        }
    }

    // 1137 N-th Tribonacci Number: walk the sequence forward
    static void p1137() {
        for (int n = 0; n <= 37; n++) {
            long a = 0, b = 1, c = 1; for (int i = 0; i < n; i++) { long d = a + b + c; a = b; b = c; c = d; }
            same(a, Layer5Problems.lc1137NThTribonacciNumber(n), n);
        }
    }

    // 1140 Stone Game II: the best lead the player to move can get over the other, tried over every take
    static int diff1140(int[] p, int i, int m, Map<Long, Integer> memo) {
        if (i >= p.length) return 0;
        long key = (long) i * 1000 + m; Integer c = memo.get(key); if (c != null) return c;
        int best = Integer.MIN_VALUE, took = 0;
        for (int x = 1; x <= 2 * m && i + x <= p.length; x++) { took += p[i + x - 1]; best = Math.max(best, took - diff1140(p, i + x, Math.max(m, x), memo)); }
        memo.put(key, best); return best;
    }
    static void p1140() {
        for (int t = 0; t < 400; t++) {
            int[] p = t % 5 == 0 ? ia(1, 100, 1, 10000) : ia(1, 15, 1, 20);
            int total = 0; for (int x : p) total += x;
            same((total + diff1140(p, 0, 1, new HashMap<>())) / 2, Layer5Problems.lc1140StoneGameII(copy(p)), p);
        }
    }

    // 1192 Critical Connections in a Network: drop each link and see if the network still holds together
    static boolean joined1192(int n, int[][] e, int skip) {
        boolean[] seen = new boolean[n]; Deque<Integer> q = new ArrayDeque<>(); q.add(0); seen[0] = true; int c = 1;
        while (!q.isEmpty()) { int u = q.poll(); for (int i = 0; i < e.length; i++) if (i != skip) { int v = e[i][0] == u ? e[i][1] : e[i][1] == u ? e[i][0] : -1; if (v >= 0 && !seen[v]) { seen[v] = true; c++; q.add(v); } } }
        return c == n;
    }
    static void p1192() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12);
            Set<String> have = new HashSet<>(); List<int[]> e = new ArrayList<>();
            for (int[] te : treeEdges(n)) { int[] r = rb() ? te : new int[]{te[1], te[0]}; e.add(r); have.add(Math.min(r[0], r[1]) + "," + Math.max(r[0], r[1])); }
            int extra = ri(0, n);
            for (int i = 0; i < extra; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v || !have.add(Math.min(u, v) + "," + Math.max(u, v))) continue; e.add(new int[]{u, v}); }
            int[][] edges = e.toArray(new int[0][]);
            List<List<Integer>> exp = new ArrayList<>();
            for (int i = 0; i < edges.length; i++) if (!joined1192(n, edges, i)) exp.add(Arrays.asList(Math.min(edges[i][0], edges[i][1]), Math.max(edges[i][0], edges[i][1])));
            List<int[]> got = Layer5Problems.lc1192CriticalConnectionsInANetwork(n, copy(edges));
            List<List<Integer>> g = null;
            if (got != null) { g = new ArrayList<>(); for (int[] x : got) g.add(x == null || x.length != 2 ? Arrays.asList(-1) : Arrays.asList(Math.min(x[0], x[1]), Math.max(x[0], x[1]))); }
            same(sortedLists(exp, false), g == null ? null : sortedLists(g, false), n, edges);
        }
    }

    // 1220 Count Vowels Permutation: list every string for small n; for large n count strings by last vowel step by step
    static final String V1220 = "aeiou";
    static boolean follows1220(char x, char y) {
        switch (x) { case 'a': return y == 'e'; case 'e': return y == 'a' || y == 'i'; case 'i': return y != 'i'; case 'o': return y == 'i' || y == 'u'; default: return y == 'a'; }
    }
    static long brute1220(int n, char last, int len) {
        if (len == n) return 1;
        long s = 0; for (char c : V1220.toCharArray()) if (len == 0 || follows1220(last, c)) s += brute1220(n, c, len + 1); return s;
    }
    static void p1220() {
        for (int n = 1; n <= 8; n++) same(brute1220(n, ' ', 0), Layer5Problems.lc1220CountVowelsPermutation(n), n);
        long M = 1_000_000_007L;
        long[] cnt = {1, 1, 1, 1, 1}; Map<Integer, Long> at = new HashMap<>(); at.put(1, 5L);
        for (int len = 2; len <= 20000; len++) {
            long[] nx = new long[5];
            for (int x = 0; x < 5; x++) for (int y = 0; y < 5; y++) if (follows1220(V1220.charAt(x), V1220.charAt(y))) nx[y] = (nx[y] + cnt[x]) % M;
            cnt = nx; long s = 0; for (long c : cnt) s += c; at.put(len, s % M);
        }
        for (int t = 0; t < 120; t++) { int n = t < 5 ? 20000 - t : ri(1, 20000); same(at.get(n), Layer5Problems.lc1220CountVowelsPermutation(n), n); }
    }

    // 1223 Dice Roll Simulation: list every roll sequence for small n; for large n count by the face that ends a full run
    static long brute1223(int n, int[] rm, int last, int run, int len) {
        if (len == n) return 1;
        long s = 0; for (int f = 0; f < 6; f++) { int r = f == last ? run + 1 : 1; if (r <= rm[f]) s += brute1223(n, rm, f, r, len + 1); } return s;
    }
    static long ref1223(int n, int[] rm) {           // end[i][f]: sequences of length i whose last run is face f; built by the length of that run
        long M = 1_000_000_007L; long[][] end = new long[n + 1][6]; long[] tot = new long[n + 1]; tot[0] = 1;
        for (int i = 1; i <= n; i++) {
            for (int f = 0; f < 6; f++) for (int r = 1; r <= rm[f] && r <= i; r++) { long before = i - r == 0 ? 1 : (tot[i - r] - end[i - r][f] + M) % M; end[i][f] = (end[i][f] + before) % M; }
            long s = 0; for (long x : end[i]) s += x; tot[i] = s % M;
        }
        return tot[n];
    }
    static void p1223() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6); int[] rm = ia(6, 1, t % 3 == 0 ? 15 : 3);
            same(brute1223(n, rm, -1, 0, 0), Layer5Problems.lc1223DiceRollSimulation(n, copy(rm)), n, rm);
        }
        for (int t = 0; t < 60; t++) {
            int n = t < 3 ? 5000 : ri(7, 5000); int[] rm = ia(6, 1, 15);
            same(ref1223(n, rm), Layer5Problems.lc1223DiceRollSimulation(n, copy(rm)), n, rm);
        }
    }

    // 1235 Maximum Profit in Job Scheduling: every subset of jobs, kept if no two overlap (touching ends allowed)
    static long ref1235(int[] s, int[] e, int[] p) {
        int n = p.length; long best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            boolean ok = true; long sum = 0;
            for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) { sum += p[i]; for (int j = i + 1; j < n; j++) if ((mask >> j & 1) == 1 && s[i] < e[j] && s[j] < e[i]) { ok = false; break; } }
            if (ok) best = Math.max(best, sum);
        }
        return best;
    }
    static void p1235() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11); int[] s = new int[n], e = new int[n], p = ia(n, 1, 10000);
            for (int i = 0; i < n; i++) {
                if (t % 4 == 0) { s[i] = ri(1, 1_000_000_000 - 1); e[i] = ri(s[i] + 1, 1_000_000_000); }
                else { s[i] = ri(1, 15); e[i] = s[i] + ri(1, 6); }
            }
            same(ref1235(s, e, p), Layer5Problems.lc1235MaximumProfitInJobScheduling(copy(s), copy(e), copy(p)), s, e, p);
        }
    }

    // 1434 Number of Ways to Wear Different Hats to Each Other: try every hat for each person in turn
    static long ways1434(int[][] h, int i, boolean[] used) {
        if (i == h.length) return 1;
        long s = 0; for (int x : h[i]) if (!used[x]) { used[x] = true; s += ways1434(h, i + 1, used); used[x] = false; } return s;
    }
    static void p1434() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5), top = t % 3 == 0 ? 40 : 8; int[][] h = new int[n][];
            for (int i = 0; i < n; i++) h[i] = distinct(ri(1, Math.min(8, top)), 1, top);
            same(ways1434(h, 0, new boolean[41]) % 1_000_000_007L, Layer5Problems.lc1434NumberOfWaysToWearDifferentHatsToEachOther(copy(h)), h);
        }
        for (int n = 1; n <= 10; n++) {                 // everyone likes all forty hats: 40 * 39 * ... falling n times
            int[][] h = new int[n][40]; for (int[] r : h) for (int x = 0; x < 40; x++) r[x] = x + 1;
            long w = 1; for (int i = 0; i < n; i++) w = w * (40 - i) % 1_000_000_007L;
            same(w, Layer5Problems.lc1434NumberOfWaysToWearDifferentHatsToEachOther(h), "n people, all 40 hats", n);
        }
    }

    // 1462 Course Schedule IV: for each question, a walk from u along "comes before" links looking for v
    static boolean reach1462(int n, int[][] pre, int u, int v) {
        boolean[] seen = new boolean[n]; Deque<Integer> q = new ArrayDeque<>(); q.add(u); seen[u] = true;
        while (!q.isEmpty()) { int x = q.poll(); if (x == v) return true; for (int[] p : pre) if (p[0] == x && !seen[p[1]]) { seen[p[1]] = true; q.add(p[1]); } }
        return false;
    }
    static void p1462() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10); int[] order = perm(n); int[] pos = new int[n]; for (int i = 0; i < n; i++) pos[order[i]] = i;
            List<int[]> pl = new ArrayList<>(); double dens = rd(0, 0.5);
            for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) if (pos[a] < pos[b] && rnd.nextDouble() < dens) pl.add(new int[]{a, b});
            Collections.shuffle(pl, rnd);
            int[][] pre = pl.toArray(new int[0][]);
            int qn = ri(1, 15); int[][] qs = new int[qn][];
            for (int i = 0; i < qn; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); while (v == u) v = ri(0, n - 1); qs[i] = new int[]{u, v}; }
            List<Boolean> exp = new ArrayList<>(); for (int[] q : qs) exp.add(reach1462(n, pre, q[0], q[1]));
            same(exp, Layer5Problems.lc1462CourseScheduleIV(n, copy(pre), copy(qs)), n, pre, qs);
        }
    }

    // 1552 Magnetic Force Between Two Balls: every choice of m baskets, keeping the largest smallest gap
    static int ref1552(int[] p, int m) {
        int[] s = sorted(p); int n = s.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != m) continue;
            int prev = -1, gap = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { if (prev >= 0) gap = Math.min(gap, s[i] - s[prev]); prev = i; }
            best = Math.max(best, gap);
        }
        return best;
    }
    static void p1552() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 11), m = ri(2, n);
            int[] p = t % 3 == 0 ? distinct(n, 1, 1_000_000_000) : distinct(n, 1, 40);
            same(ref1552(p, m), Layer5Problems.lc1552MagneticForceBetweenTwoBalls(copy(p), m), p, m);
        }
        same(999_999_999, Layer5Problems.lc1552MagneticForceBetweenTwoBalls(new int[]{1_000_000_000, 1}, 2), new int[]{1_000_000_000, 1}, 2);
    }

    // 1584 Min Cost to Connect All Points: Kruskal over all pairs with plain component labels
    static long ref1584(int[][] p) {
        int n = p.length; List<long[]> e = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) e.add(new long[]{Math.abs((long) p[i][0] - p[j][0]) + Math.abs((long) p[i][1] - p[j][1]), i, j});
        e.sort(Comparator.comparingLong(x -> x[0]));
        int[] comp = new int[n]; for (int i = 0; i < n; i++) comp[i] = i;
        long total = 0;
        for (long[] x : e) { int a = comp[(int) x[1]], b = comp[(int) x[2]]; if (a == b) continue; total += x[0]; for (int i = 0; i < n; i++) if (comp[i] == b) comp[i] = a; }
        return total;
    }
    static void p1584() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 25), lim = t % 3 == 0 ? 1_000_000 : 6;
            Set<String> seen = new HashSet<>(); List<int[]> l = new ArrayList<>();
            while (l.size() < n) { int x = ri(-lim, lim), y = ri(-lim, lim); if (seen.add(x + "," + y)) l.add(new int[]{x, y}); if (seen.size() >= (2 * lim + 1) * (2 * lim + 1)) break; }
            int[][] p = l.toArray(new int[0][]);
            same(ref1584(p), Layer5Problems.lc1584MinCostToConnectAllPoints(copy(p)), p);
        }
    }

    // 1808 Maximize Number of Nice Divisors: best product of parts summing to n by a table over all splits; large n by the threes rule with BigInteger powers
    static void p1808() {
        long[] best = new long[61]; best[1] = 1;
        for (int n = 2; n <= 60; n++) { best[n] = n; for (int a = 1; a < n; a++) best[n] = Math.max(best[n], a * best[n - a]); }
        long M = 1_000_000_007L;
        for (int n = 1; n <= 60; n++) same(best[n] % M, Layer5Problems.lc1808MaximizeNumberOfNiceDivisors(n), n);
        java.math.BigInteger three = java.math.BigInteger.valueOf(3), mod = java.math.BigInteger.valueOf(M);
        for (int t = 0; t < 200; t++) {
            int n = t < 4 ? 1_000_000_000 - t : ri(61, 1_000_000_000);
            int q = n / 3, r = n % 3; long exp;
            if (r == 0) exp = three.modPow(java.math.BigInteger.valueOf(q), mod).longValue();
            else if (r == 1) exp = three.modPow(java.math.BigInteger.valueOf(q - 1), mod).longValue() * 4 % M;
            else exp = three.modPow(java.math.BigInteger.valueOf(q), mod).longValue() * 2 % M;
            same(exp, Layer5Problems.lc1808MaximizeNumberOfNiceDivisors(n), n);
        }
    }

    // 1971 Find if Path Exists in Graph: a breadth-first walk over the edge list
    static void p1971() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12); Set<String> have = new HashSet<>(); List<int[]> l = new ArrayList<>();
            int m = ri(0, n * 2);
            for (int i = 0; i < m && n > 1; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v || !have.add(Math.min(u, v) + "," + Math.max(u, v))) continue; l.add(new int[]{u, v}); }
            int[][] e = l.toArray(new int[0][]); int s = ri(0, n - 1), d = ri(0, n - 1);
            boolean[] seen = new boolean[n]; Deque<Integer> q = new ArrayDeque<>(); q.add(s); seen[s] = true;
            while (!q.isEmpty()) { int x = q.poll(); for (int[] ed : e) { int y = ed[0] == x ? ed[1] : ed[1] == x ? ed[0] : -1; if (y >= 0 && !seen[y]) { seen[y] = true; q.add(y); } } }
            same(seen[d], Layer5Problems.lc1971FindIfPathExistsInGraph(n, copy(e), s, d), n, e, s, d);
        }
    }

    // 2097 Valid Arrangement of Pairs: the answer uses each pair once and each pair ends where the next one starts
    static void p2097() {
        for (int t = 0; t < 300; t++) {
            int nodes = ri(2, 6), len = ri(1, 18);
            int[] names = distinct(nodes, 0, t % 3 == 0 ? 1_000_000_000 : 30);
            List<int[]> pairs = new ArrayList<>(); Set<String> used = new HashSet<>();
            int cur = ri(0, nodes - 1);
            for (int i = 0; i < len; i++) {
                int nx = -1;
                for (int tries = 0; tries < 20; tries++) { int c = ri(0, nodes - 1); if (c != cur && !used.contains(cur + "," + c)) { nx = c; break; } }
                if (nx < 0) break;
                used.add(cur + "," + nx); pairs.add(new int[]{names[cur], names[nx]}); cur = nx;
            }
            Collections.shuffle(pairs, rnd);
            int[][] in = pairs.toArray(new int[0][]);
            int[][] got = Layer5Problems.lc2097ValidArrangementOfPairs(copy(in));
            boolean ok = got != null && got.length == in.length;
            if (ok) {
                List<String> pool = new ArrayList<>(); for (int[] p : in) pool.add(p[0] + "," + p[1]);
                for (int i = 0; i < got.length && ok; i++) {
                    if (got[i] == null || got[i].length != 2 || !pool.remove(got[i][0] + "," + got[i][1])) ok = false;
                    else if (i > 0 && got[i - 1][1] != got[i][0]) ok = false;
                }
            }
            check(ok, "input", in, "got", got);
        }
    }

    // 2218 Maximum Value of K Coins From Piles: every count taken from each pile, keeping those that total k
    static long best2218(List<List<Integer>> piles, int i, int left) {
        if (i == piles.size()) return left == 0 ? 0 : Long.MIN_VALUE;
        long best = Long.MIN_VALUE, top = 0;
        for (int c = 0; c <= piles.get(i).size() && c <= left; c++) {
            if (c > 0) top += piles.get(i).get(c - 1);
            long rest = best2218(piles, i + 1, left - c); if (rest != Long.MIN_VALUE) best = Math.max(best, top + rest);
        }
        return best;
    }
    static void p2218() {
        for (int t = 0; t < 300; t++) {
            int pn = ri(1, 5); List<List<Integer>> piles = new ArrayList<>(); int total = 0;
            for (int i = 0; i < pn; i++) { int[] c = ia(1, 5, 1, t % 3 == 0 ? 100000 : 20); piles.add(list(c)); total += c.length; }
            int k = ri(1, total);
            List<List<Integer>> in = new ArrayList<>(); for (List<Integer> p : piles) in.add(new ArrayList<>(p));
            same(best2218(piles, 0, k), Layer5Problems.lc2218MaximumValueOfKCoinsFromPiles(in, k), piles, k);
        }
    }

    // 3670 Maximum Product of Two Integers With No Common Bits: every pair of places
    static long ref3670(int[] a) {
        long best = 0;
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((a[i] & a[j]) == 0) best = Math.max(best, (long) a[i] * a[j]);
        return best;
    }
    static void p3670() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 10 == 0 ? ia(2, 30, 1, 1_000_000) : t % 3 == 1 ? ia(2, 20, 1, 4096) : ia(2, 6, 1, 7);
            same(ref3670(a), Layer5Problems.lc3670MaximumProductOfTwoIntegersWithNoCommonBits(copy(a)), a);
        }
        int[] edge = {1 << 19, (1 << 19) - 1, 1_000_000, 48575};
        same(ref3670(edge), Layer5Problems.lc3670MaximumProductOfTwoIntegersWithNoCommonBits(copy(edge)), edge);
    }

    // 227 Basic Calculator II: split into numbers and signs, fold * and / into terms left to right, then add the terms
    static Long ref227(String s) {
        List<Long> nums = new ArrayList<>(); List<Character> ops = new ArrayList<>();
        int i = 0; String t = s.replace(" ", "");
        while (i < t.length()) {
            if (Character.isDigit(t.charAt(i))) { long v = 0; while (i < t.length() && Character.isDigit(t.charAt(i))) v = v * 10 + (t.charAt(i++) - '0'); nums.add(v); }
            else ops.add(t.charAt(i++));
        }
        List<Long> terms = new ArrayList<>(); List<Character> signs = new ArrayList<>();
        long cur = nums.get(0);
        for (int k = 0; k < ops.size(); k++) {
            char o = ops.get(k); long v = nums.get(k + 1);
            if (o == '*') cur = cur * v; else if (o == '/') cur = cur / v;
            else { terms.add(cur); signs.add(o); cur = v; }
            if (Math.abs(cur) > Integer.MAX_VALUE) return null;
        }
        terms.add(cur);
        long r = terms.get(0);
        for (int k = 0; k < signs.size(); k++) { r = signs.get(k) == '+' ? r + terms.get(k + 1) : r - terms.get(k + 1); if (Math.abs(r) > Integer.MAX_VALUE) return null; }
        return r;
    }
    static void p227() {
        String[] fixed = {"3+2*2", " 3/2 ", " 3+5 / 2 ", "0", "2147483647", "1-1", "14-3/2", "1*2*3*4*5/6", "100000000/1/2/3", "0-2147483647", "1 + 1"};
        for (String s : fixed) same(ref227(s), Layer5Problems.lc227BasicCalculatorII(s), s);
        int done = 0;
        for (int t = 0; t < 2000 && done < 400; t++) {
            StringBuilder sb = new StringBuilder(); int terms = ri(1, 7);
            for (int k = 0; k < terms; k++) {
                if (k > 0) sb.append(rs(0, 1, " ")).append("+-*/".charAt(ri(0, 3))).append(rs(0, 1, " "));
                int v = t % 7 == 0 ? (int) rl(0, Integer.MAX_VALUE) : ri(0, 40);
                if (k > 0 && sb.charAt(sb.length() - 1 - (sb.charAt(sb.length() - 1) == ' ' ? 1 : 0)) == '/' && v == 0) v = 1;
                sb.append(v);
            }
            String s = rs(0, 2, " ") + sb + rs(0, 2, " ");
            Long r = ref227(s); if (r == null) continue;
            done++; same(r, Layer5Problems.lc227BasicCalculatorII(s), s);
        }
    }

    // 233 Number of Digit One: count the ones of every number for small n; for large n count place by place
    static long ref233(long n) {
        long total = 0;
        for (long p = 1; p <= n; p *= 10) { long high = n / (p * 10), d = n / p % 10, low = n % p; total += high * p + (d > 1 ? p : d == 1 ? low + 1 : 0); }
        return total;
    }
    static void p233() {
        long run = 0;
        for (int n = 0; n <= 3000; n++) {
            for (char c : String.valueOf(n).toCharArray()) if (c == '1') run++;
            if (n % 10 == 0 || n < 120) { same(run, ref233(n), "reference self-check", n); same(run, Layer5Problems.lc233NumberOfDigitOne(n), n); }
        }
        for (int t = 0; t < 200; t++) { int n = t < 5 ? 1_000_000_000 - t : ri(0, 1_000_000_000); same(ref233(n), Layer5Problems.lc233NumberOfDigitOne(n), n); }
        same(ref233(1111111110), Layer5Problems.lc233NumberOfDigitOne(1111111110), 1111111110);
    }

    // 375 Guess Number Higher or Lower II: top-down search over ranges, each guess paying its number plus the worse side
    static int cost375(int lo, int hi, int[][] memo) {
        if (lo >= hi) return 0;
        if (memo[lo][hi] != 0) return memo[lo][hi];
        int best = Integer.MAX_VALUE;
        for (int g = lo; g <= hi; g++) best = Math.min(best, g + Math.max(cost375(lo, g - 1, memo), cost375(g + 1, hi, memo)));
        return memo[lo][hi] = best;
    }
    static void p375() {
        int[][] memo = new int[202][202];
        for (int n = 1; n <= 200; n++) same(cost375(1, n, memo), Layer5Problems.lc375GuessNumberHigherOrLowerII(n), n);
        same(0, Layer5Problems.lc375GuessNumberHigherOrLowerII(1), 1);
        same(1, Layer5Problems.lc375GuessNumberHigherOrLowerII(2), 2);
        same(16, Layer5Problems.lc375GuessNumberHigherOrLowerII(10), 10);
    }

    // 376 Wiggle Subsequence: every subsequence checked for differences that switch sign
    static int ref376(int[] a) {
        int n = a.length, best = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            int prev = -1, lastSign = 0, len = 0; boolean ok = true;
            for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) {
                if (prev >= 0) { int d = Integer.signum(a[i] - a[prev]); if (d == 0 || d == lastSign) ok = false; lastSign = d; }
                prev = i; len++;
            }
            if (ok) best = Math.max(best, len);
        }
        return best;
    }
    static void p376() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 12, 0, 1000) : ia(1, 12, 0, 3);
            same(ref376(a), Layer5Problems.lc376WiggleSubsequence(copy(a)), a);
        }
    }

    // 403 Frog Jump: search over (stone, last jump) states from the first stone with a first jump of 1
    static boolean ref403(int[] st) {
        Map<Long, Integer> at = new HashMap<>(); for (int i = 0; i < st.length; i++) at.put((long) st[i], i);
        Set<String> seen = new HashSet<>(); Deque<long[]> q = new ArrayDeque<>();
        if (at.containsKey((long) st[0] + 1)) { q.add(new long[]{st[0] + 1L, 1}); seen.add((st[0] + 1L) + ":1"); }
        if (st.length == 1) return true;
        while (!q.isEmpty()) {
            long[] c = q.poll(); if (c[0] == st[st.length - 1]) return true;
            for (long k = c[1] - 1; k <= c[1] + 1; k++) if (k > 0 && at.containsKey(c[0] + k) && seen.add((c[0] + k) + ":" + k)) q.add(new long[]{c[0] + k, k});
        }
        return false;
    }
    static void p403() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 14); int[] st = new int[n]; st[0] = 0;
            for (int i = 1; i < n; i++) st[i] = st[i - 1] + (t % 2 == 0 ? ri(1, i + 1) : ri(1, 3));
            if (t % 10 == 0) { st[n - 1] = Integer.MAX_VALUE; if (st[n - 2] >= st[n - 1]) st[n - 2] = st[n - 1] - 1; }
            same(ref403(st), Layer5Problems.lc403FrogJump(copy(st)), st);
        }
        int[] tall = {0, 1, 3, 6, 10, 15, Integer.MAX_VALUE - 1, Integer.MAX_VALUE};
        same(false, Layer5Problems.lc403FrogJump(tall), tall);
    }

    // 472 Concatenated Words: for each word, try every first piece taken from the other words and split the rest the same way
    static boolean split472(String w, Set<String> dict, int from, int pieces, String self) {
        if (from == w.length()) return pieces >= 2;
        for (int end = from + 1; end <= w.length(); end++) { String p = w.substring(from, end); if (!p.equals(self) && dict.contains(p) && split472(w, dict, end, pieces + 1, self)) return true; }
        return false;
    }
    static void p472() {
        for (int t = 0; t < 300; t++) {
            Set<String> ws = new LinkedHashSet<>(); int base = ri(1, 6);
            for (int i = 0; i < base; i++) ws.add(rs(1, 3, "ab"));
            List<String> b = new ArrayList<>(ws); int joined = ri(0, 6);
            for (int i = 0; i < joined; i++) { StringBuilder sb = new StringBuilder(); int parts = ri(1, 3); for (int k = 0; k < parts; k++) sb.append(b.get(ri(0, b.size() - 1))); if (rb()) sb.append(rs(0, 1, "abc")); ws.add(sb.toString()); }
            String[] words = ws.toArray(new String[0]);
            List<String> exp = new ArrayList<>(); for (String w : words) if (split472(w, ws, 0, 0, w)) exp.add(w);
            List<String> got = Layer5Problems.lc472ConcatenatedWords(copy(words));
            same(sorted(exp), got == null ? null : sorted(got), words);
        }
    }

    // 600 Non-negative Integers without Consecutive Ones: test every number for small n; for large n a tight walk down the bits with memory
    static long walk600(int n, int bit, boolean tight, boolean lastOne, Map<String, Long> memo) {
        if (bit < 0) return 1;
        String key = bit + ":" + tight + ":" + lastOne; Long c = memo.get(key); if (c != null) return c;
        int limit = tight ? (n >> bit & 1) : 1; long s = 0;
        for (int d = 0; d <= limit; d++) { if (d == 1 && lastOne) continue; s += walk600(n, bit - 1, tight && d == limit, d == 1, memo); }
        memo.put(key, s); return s;
    }
    static void p600() {
        long run = 0;
        for (int n = 0; n <= 4096; n++) {
            if ((n & (n >> 1)) == 0) run++;
            if (n >= 1 && (n < 300 || n % 7 == 0)) { same(run, walk600(n, 30, true, false, new HashMap<>()), "reference self-check", n); same(run, Layer5Problems.lc600NonNegativeIntegersWithoutConsecutiveOnes(n), n); }
        }
        for (int t = 0; t < 200; t++) { int n = t < 4 ? 1_000_000_000 - t : ri(1, 1_000_000_000); same(walk600(n, 30, true, false, new HashMap<>()), Layer5Problems.lc600NonNegativeIntegersWithoutConsecutiveOnes(n), n); }
    }

    // 673 Number of Longest Increasing Subsequence: every subsequence of places checked for strict rise
    static int ref673(int[] a) {
        int n = a.length, best = 0, count = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            int prev = -1, len = 0; boolean ok = true;
            for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) { if (prev >= 0 && a[prev] >= a[i]) ok = false; prev = i; len++; }
            if (!ok) continue;
            if (len > best) { best = len; count = 1; } else if (len == best) count++;
        }
        return count;
    }
    static void p673() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 12, -1_000_000, 1_000_000) : ia(1, 12, 0, 4);
            same(ref673(a), Layer5Problems.lc673NumberOfLongestIncreasingSubsequence(copy(a)), a);
        }
    }

    // 695 Max Area of Island: a breadth-first fill from every unseen land cell
    static int ref695(int[][] g) {
        int r = g.length, c = g[0].length, best = 0; boolean[][] seen = new boolean[r][c];
        for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1 && !seen[i][j]) {
            int area = 0; Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{i, j}); seen[i][j] = true;
            while (!q.isEmpty()) { int[] p = q.poll(); area++; int[][] ds = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] d : ds) { int x = p[0] + d[0], y = p[1] + d[1]; if (x >= 0 && y >= 0 && x < r && y < c && g[x][y] == 1 && !seen[x][y]) { seen[x][y] = true; q.add(new int[]{x, y}); } } }
            best = Math.max(best, area);
        }
        return best;
    }
    static void p695() {
        for (int t = 0; t < 400; t++) {
            int r = t % 20 == 0 ? 50 : ri(1, 8), c = t % 20 == 0 ? 50 : ri(1, 8);
            int[][] g = new int[r][c]; double dens = rd(0, 1);
            for (int[] row : g) for (int j = 0; j < c; j++) row[j] = rnd.nextDouble() < dens ? 1 : 0;
            same(ref695(g), Layer5Problems.lc695MaxAreaOfIsland(copy(g)), r * c > 64 ? "a " + r + "x" + c + " grid" : g);
        }
    }

    // 699 Falling Squares: cut the line at every square edge and keep a height for each piece
    static List<Integer> ref699(int[][] pos) {
        TreeSet<Long> cuts = new TreeSet<>(); for (int[] p : pos) { cuts.add((long) p[0]); cuts.add((long) p[0] + p[1]); }
        Long[] xs = cuts.toArray(new Long[0]); long[] h = new long[xs.length];
        List<Integer> out = new ArrayList<>(); long best = 0;
        for (int[] p : pos) {
            long l = p[0], r = (long) p[0] + p[1], base = 0;
            for (int i = 0; i + 1 < xs.length; i++) if (xs[i] >= l && xs[i + 1] <= r) base = Math.max(base, h[i]);
            for (int i = 0; i + 1 < xs.length; i++) if (xs[i] >= l && xs[i + 1] <= r) h[i] = base + p[1];
            best = Math.max(best, base + p[1]); out.add((int) best);
        }
        return out;
    }
    static void p699() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20); int[][] pos = new int[n][];
            for (int i = 0; i < n; i++) pos[i] = t % 4 == 0 ? new int[]{ri(1, 100_000_000), ri(1, 1_000_000)} : new int[]{ri(1, 12), ri(1, 4)};
            same(ref699(pos), Layer5Problems.lc699FallingSquares(copy(pos)), pos);
        }
        int[][] tower = new int[1000][]; for (int i = 0; i < 1000; i++) tower[i] = new int[]{100_000_000, 1_000_000};
        same(ref699(tower), Layer5Problems.lc699FallingSquares(copy(tower)), "1000 squares of side 1e6 at 1e8");
    }

    // 731 My Calendar II: a booking is refused if some start inside it is already covered twice by kept bookings
    static boolean[] ref731(int[][] b) {
        List<int[]> kept = new ArrayList<>(); boolean[] out = new boolean[b.length];
        for (int i = 0; i < b.length; i++) {
            List<int[]> all = new ArrayList<>(kept); all.add(b[i]); boolean ok = true;
            for (int[] p : all) { int x = p[0]; if (x < b[i][0] || x >= b[i][1]) continue; int c = 0; for (int[] q : all) if (q[0] <= x && x < q[1]) c++; if (c >= 3) ok = false; }
            out[i] = ok; if (ok) kept.add(b[i]);
        }
        return out;
    }
    static void p731() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 25); int[][] b = new int[n][];
            for (int i = 0; i < n; i++) {
                if (t % 5 == 0) { int s = ri(0, 1_000_000_000 - 1); b[i] = new int[]{s, (int) Math.min(1_000_000_000L, s + rl(1, 1_000_000_000L))}; }
                else { int s = ri(0, 30); b[i] = new int[]{s, s + ri(1, 10)}; }
            }
            same(ref731(b), Layer5Problems.lc731MyCalendarII(copy(b)), b);
        }
    }

    // 893 Groups of Special-Equivalent Strings: two words are joined when their even-place and odd-place letter counts match; count the groups
    static void p893() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15), len = ri(1, t % 4 == 0 ? 20 : 4);
            String[] w = rsa(n, len, len, t % 2 == 0 ? "ab" : "abcz");
            int[] group = new int[n]; for (int i = 0; i < n; i++) group[i] = i;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
                int[] ce = new int[26], co = new int[26];
                for (int k = 0; k < len; k++) { int d = (k % 2 == 0) ? 1 : 0; (d == 1 ? ce : co)[w[i].charAt(k) - 'a']++; (d == 1 ? ce : co)[w[j].charAt(k) - 'a']--; }
                boolean eqv = true; for (int x = 0; x < 26; x++) if (ce[x] != 0 || co[x] != 0) eqv = false;
                if (eqv) { int gi = group[i], gj = group[j]; for (int x = 0; x < n; x++) if (group[x] == gj) group[x] = gi; }
            }
            Set<Integer> gs = new HashSet<>(); for (int g : group) gs.add(g);
            same(gs.size(), Layer5Problems.lc893GroupsOfSpecialEquivalentStrings(copy(w)), w);
        }
    }

    // 960 Delete Columns to Make Sorted III: every set of kept columns, kept if each row reads in order on them
    static int ref960(String[] s) {
        int m = s[0].length(), best = m;
        for (int mask = 0; mask < (1 << m); mask++) {
            boolean ok = true;
            for (String r : s) { int prev = -1; for (int j = 0; j < m && ok; j++) if ((mask >> j & 1) == 1) { if (prev >= 0 && r.charAt(prev) > r.charAt(j)) ok = false; prev = j; } }
            if (ok) best = Math.min(best, m - Integer.bitCount(mask));
        }
        return best;
    }
    static void p960() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), m = ri(1, 10);
            String[] s = rsa(n, m, m, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            same(ref960(s), Layer5Problems.lc960DeleteColumnsToMakeSortedIII(copy(s)), s);
        }
    }

    // 1000 Minimum Cost to Merge Stones: search over every row of piles, trying each run of k neighbours to merge
    static long ref1000(List<Integer> piles, int k, Map<List<Integer>, Long> memo) {
        if (piles.size() == 1) return 0;
        if (piles.size() < k) return Long.MAX_VALUE;
        Long c = memo.get(piles); if (c != null) return c;
        long best = Long.MAX_VALUE;
        for (int i = 0; i + k <= piles.size(); i++) {
            int sum = 0; for (int j = i; j < i + k; j++) sum += piles.get(j);
            List<Integer> nx = new ArrayList<>(piles.subList(0, i)); nx.add(sum); nx.addAll(piles.subList(i + k, piles.size()));
            long r = ref1000(nx, k, memo); if (r != Long.MAX_VALUE) best = Math.min(best, r + sum);
        }
        memo.put(new ArrayList<>(piles), best); return best;
    }
    static void p1000() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 9), k = ri(2, t % 4 == 0 ? 30 : 4);
            int[] st = ia(n, 1, t % 3 == 0 ? 100 : 9);
            long r = ref1000(list(st), k, new HashMap<>());
            same(r == Long.MAX_VALUE ? -1L : r, Layer5Problems.lc1000MinimumCostToMergeStones(copy(st), k), st, k);
        }
        int[] thirty = new int[30]; Arrays.fill(thirty, 100);
        same(3000, Layer5Problems.lc1000MinimumCostToMergeStones(copy(thirty), 30), "thirty piles of 100", 30);
        same(-1, Layer5Problems.lc1000MinimumCostToMergeStones(new int[]{3, 2, 4, 1}, 3), new int[]{3, 2, 4, 1}, 3);
    }

    // 1022 Sum of Root To Leaf Binary Numbers: collect each root-to-leaf path as text and read it in base two
    static void paths1022(Layer2.TreeNode t, String above, List<String> out) {
        if (t == null) return;
        String here = above + t.val;
        if (t.left == null && t.right == null) out.add(here); else { paths1022(t.left, here, out); paths1022(t.right, here, out); }
    }
    static void p1022() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode root = rtree(ri(1, t % 5 == 0 ? 60 : 15), 0, 1);
            List<String> ps = new ArrayList<>(); paths1022(root, "", ps);
            java.math.BigInteger s = java.math.BigInteger.ZERO; for (String p : ps) s = s.add(new java.math.BigInteger(p, 2));
            if (s.bitLength() > 31) continue;            // the problem promises the answer fits an int
            same(s.longValue(), Layer5Problems.lc1022SumOfRootToLeafBinaryNumbers(copyTree(root)), levels(root));
        }
        same(22, Layer5Problems.lc1022SumOfRootToLeafBinaryNumbers(new Layer2.TreeNode(1, new Layer2.TreeNode(0, new Layer2.TreeNode(0), new Layer2.TreeNode(1)), new Layer2.TreeNode(1, new Layer2.TreeNode(0), new Layer2.TreeNode(1)))), "1,0,1,0,1,0,1");
        same(0, Layer5Problems.lc1022SumOfRootToLeafBinaryNumbers(new Layer2.TreeNode(0)), "single 0");
    }

    // 1036 Escape a Large Maze: everything outside the box around the walls and the source is open and joined, so a
    // breadth-first walk inside that box grown by one (cut to the grid) either meets the target or steps outside the box
    static boolean ref1036(int[][] blocked, int[] s, int[] e) {
        final int N = 1_000_000;
        int r0 = s[0], r1 = s[0], c0 = s[1], c1 = s[1];
        for (int[] b : blocked) { r0 = Math.min(r0, b[0]); r1 = Math.max(r1, b[0]); c0 = Math.min(c0, b[1]); c1 = Math.max(c1, b[1]); }
        boolean eInside = e[0] >= r0 && e[0] <= r1 && e[1] >= c0 && e[1] <= c1;
        int R0 = Math.max(0, r0 - 1), C0 = Math.max(0, c0 - 1), R1 = Math.min(N - 1, r1 + 1), C1 = Math.min(N - 1, c1 + 1);
        int h = R1 - R0 + 1, w = C1 - C0 + 1; boolean[][] wall = new boolean[h][w], seen = new boolean[h][w];
        for (int[] b : blocked) wall[b[0] - R0][b[1] - C0] = true;
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{s[0], s[1]}); seen[s[0] - R0][s[1] - C0] = true;
        int[][] ds = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] p = q.poll();
            if (p[0] == e[0] && p[1] == e[1]) return true;
            if (!eInside && (p[0] < r0 || p[0] > r1 || p[1] < c0 || p[1] > c1)) return true;
            for (int[] d : ds) { int x = p[0] + d[0], y = p[1] + d[1]; if (x >= R0 && y >= C0 && x <= R1 && y <= C1 && !wall[x - R0][y - C0] && !seen[x - R0][y - C0]) { seen[x - R0][y - C0] = true; q.add(new int[]{x, y}); } }
        }
        return false;
    }
    static void p1036() {
        final int N = 1_000_000;
        for (int t = 0; t < 300; t++) {
            int kind = t % 4, span = t % 3 == 0 ? 6 : 12, nb = ri(0, t % 5 == 0 ? 60 : 25);
            int br = kind == 0 ? 0 : kind == 1 ? N - span : kind == 2 ? ri(0, 999_000) : 0;
            int bc = kind == 0 ? 0 : kind == 1 ? N - span : kind == 2 ? ri(0, 999_000) : N - span;
            Set<String> used = new HashSet<>(); List<int[]> bl = new ArrayList<>();
            for (int i = 0; i < nb; i++) { int[] c = {br + ri(0, span - 1), bc + ri(0, span - 1)}; if (used.add(c[0] + "," + c[1])) bl.add(c); }
            if (kind != 2 && t % 3 != 1) {               // a diagonal fence across the corner, so a short wall really cuts it off
                int d = ri(2, Math.min(span, 8)); int cr = kind == 1 ? N - 1 : 0, cc = kind == 0 ? 0 : N - 1, sr = cr == 0 ? 1 : -1, sc = cc == 0 ? 1 : -1;
                for (int i = 0; i < d; i++) { int[] c = {cr + sr * i, cc + sc * (d - 1 - i)}; if (used.add(c[0] + "," + c[1])) bl.add(c); }
            }
            int[] s, e;
            do { s = new int[]{br + ri(0, span - 1), bc + ri(0, span - 1)}; } while (used.contains(s[0] + "," + s[1]));
            do { e = rb() ? new int[]{br + ri(0, span - 1), bc + ri(0, span - 1)} : new int[]{ri(0, N - 1), ri(0, N - 1)}; } while (used.contains(e[0] + "," + e[1]) || (e[0] == s[0] && e[1] == s[1]));
            int[][] blocked = bl.toArray(new int[0][]);
            same(ref1036(blocked, s, e), Layer5Problems.lc1036EscapeALargeMaze(copy(blocked), s.clone(), e.clone()), blocked, s, e);
            same(ref1036(blocked, s, e), Layer5Problems.lc1036EscapeALargeMaze(copy(blocked), e.clone(), s.clone()), blocked, e, s);
        }
        same(false, Layer5Problems.lc1036EscapeALargeMaze(new int[][]{{0, 1}, {1, 0}}, new int[]{0, 0}, new int[]{0, 2}), "corner walled", "0,0", "0,2");
        same(true, Layer5Problems.lc1036EscapeALargeMaze(new int[0][], new int[]{0, 0}, new int[]{999_999, 999_999}), "no walls", "0,0", "999999,999999");
    }

    // ---- 44 problems, Layer5Problems.java lines 680 to 1474

    // 1124 Longest Well-Performing Interval: try every stretch and keep a running balance of tiring days
    static void p1124() {
        for (int t = 0; t < 400; t++) {
            int[] h = t < 10 ? ia(ri(1, 3), 0, 16) : t % 3 == 0 ? ia(ri(1, 30), 7, 10) : ia(ri(1, 30), 0, 16);
            int best = 0;
            for (int i = 0; i < h.length; i++) { int s = 0; for (int j = i; j < h.length; j++) { s += h[j] > 8 ? 1 : -1; if (s > 0) best = Math.max(best, j - i + 1); } }
            same(best, Layer5Problems.lc1124LongestWellPerformingInterval(copy(h)), h);
        }
    }

    // 1155 Number of Dice Rolls With Target Sum: every roll listed for tiny cases, a plain per-die count table otherwise
    static long ref1155(int n, int k, int target) {
        long[] w = new long[target + 1]; w[0] = 1;
        for (int d = 0; d < n; d++) {
            long[] nw = new long[target + 1];
            for (int s = 0; s <= target; s++) if (w[s] != 0) for (int f = 1; f <= k && s + f <= target; f++) nw[s + f] = (nw[s + f] + w[s]) % 1_000_000_007L;
            w = nw;
        }
        return w[target];
    }
    static int brute1155(int n, int k, int target) { if (n == 0) return target == 0 ? 1 : 0; int c = 0; for (int f = 1; f <= k; f++) c += brute1155(n - 1, k, target - f); return c; }
    static void p1155() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 4), k = ri(1, 6), target = ri(1, 26);
            same(brute1155(n, k, target), Layer5Problems.lc1155NumberOfDiceRollsWithTargetSum(n, k, target), n, k, target);
        }
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 30), k = ri(1, 30), target = t % 4 == 0 ? ri(1, 1000) : ri(n, Math.min(1000, n * k));
            same(ref1155(n, k, target), Layer5Problems.lc1155NumberOfDiceRollsWithTargetSum(n, k, target), n, k, target);
        }
        same(ref1155(30, 30, 500), Layer5Problems.lc1155NumberOfDiceRollsWithTargetSum(30, 30, 500), 30, 30, 500);
    }

    // 1203 Sort Items by Groups Respecting Dependencies: a validity check of the order, and a search over all permutations for whether any order exists
    static boolean ok1203(int[] order, int n, int m, int[] group, int[][] before) {
        if (order == null || order.length != n) return false;
        int[] pos = new int[n]; Arrays.fill(pos, -1);
        for (int i = 0; i < n; i++) { int v = order[i]; if (v < 0 || v >= n || pos[v] >= 0) return false; pos[v] = i; }
        for (int i = 0; i < n; i++) for (int b : before[i]) if (pos[b] > pos[i]) return false;
        for (int g = 0; g < m; g++) {
            int lo = n, hi = -1, cnt = 0;
            for (int i = 0; i < n; i++) if (group[i] == g) { lo = Math.min(lo, pos[i]); hi = Math.max(hi, pos[i]); cnt++; }
            if (cnt > 0 && hi - lo + 1 != cnt) return false;
        }
        return true;
    }
    static boolean any1203(int[] cur, int k, boolean[] used, int n, int m, int[] group, int[][] before) {
        if (k == n) return ok1203(cur, n, m, group, before);
        for (int v = 0; v < n; v++) if (!used[v]) { used[v] = true; cur[k] = v; if (any1203(cur, k + 1, used, n, m, group, before)) return true; used[v] = false; }
        return false;
    }
    static void p1203() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7), m = ri(1, n);
            int[] group = ia(n, -1, m - 1);
            double p = t % 3 == 0 ? 0.05 : t % 3 == 1 ? 0.15 : 0.3;
            int[][] before = new int[n][];
            for (int i = 0; i < n; i++) { List<Integer> b = new ArrayList<>(); for (int j = 0; j < n; j++) if (j != i && rnd.nextDouble() < p) b.add(j); before[i] = arr(b); }
            boolean exists = any1203(new int[n], 0, new boolean[n], n, m, group, before);
            int[] got = Layer5Problems.lc1203SortItemsByGroupsRespectingDependencies(n, m, copy(group), copy(before));
            if (exists) check(ok1203(got, n, m, group, before), "input", n, m, group, before, "an order exists, got", got);
            else check(got != null && got.length == 0, "input", n, m, group, before, "no order exists, got", got);
        }
    }

    // 1218 Longest Arithmetic Subsequence of Given Difference: for each end, the best over every earlier place holding the value one step below
    static void p1218() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 4 == 0 ? ia(ri(1, 30), -10000, 10000) : ia(ri(1, 30), -6, 6);
            int d = t % 4 == 0 ? ri(-10000, 10000) : ri(-3, 3);
            int[] len = new int[a.length]; int best = 0;
            for (int i = 0; i < a.length; i++) { len[i] = 1; for (int j = 0; j < i; j++) if (a[j] + d == a[i]) len[i] = Math.max(len[i], len[j] + 1); best = Math.max(best, len[i]); }
            same(best, Layer5Problems.lc1218LongestArithmeticSubsequenceOfGivenDifference(copy(a), d), a, d);
        }
    }

    // 1361 Validate Binary Tree Nodes: every node has at most one parent, one root, and a walk from the root meets all n nodes once
    static boolean ref1361(int n, int[] l, int[] r) {
        int[] in = new int[n];
        for (int i = 0; i < n; i++) { if (l[i] >= 0) in[l[i]]++; if (r[i] >= 0) in[r[i]]++; }
        int root = -1;
        for (int i = 0; i < n; i++) { if (in[i] > 1) return false; if (in[i] == 0) { if (root >= 0) return false; root = i; } }
        if (root < 0) return false;
        boolean[] seen = new boolean[n]; Deque<Integer> st = new ArrayDeque<>(); st.push(root); int cnt = 0;
        while (!st.isEmpty()) { int v = st.pop(); if (seen[v]) return false; seen[v] = true; cnt++; if (l[v] >= 0) st.push(l[v]); if (r[v] >= 0) st.push(r[v]); }
        return cnt == n;
    }
    static void p1361() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 8);
            int[] l = new int[n], r = new int[n]; Arrays.fill(l, -1); Arrays.fill(r, -1);
            for (int i = 1; i < n; i++) { while (true) { int p = ri(0, i - 1); if (l[p] < 0 && (r[p] >= 0 || rb())) { l[p] = i; break; } if (r[p] < 0) { r[p] = i; break; } } }
            int[] q = perm(n), L = new int[n], R = new int[n];
            for (int i = 0; i < n; i++) { L[q[i]] = l[i] < 0 ? -1 : q[l[i]]; R[q[i]] = r[i] < 0 ? -1 : q[r[i]]; }
            int muts = t % 3 == 0 ? 0 : ri(1, 2);
            for (int c = 0; c < muts; c++) { int i = ri(0, n - 1); if (rb()) L[i] = ri(-1, n - 1); else R[i] = ri(-1, n - 1); }
            same(ref1361(n, L, R), Layer5Problems.lc1361ValidateBinaryTreeNodes(n, copy(L), copy(R)), n, L, R);
        }
    }

    // 1391 Check if There is a Valid Path in a Grid: openings as bit masks, cells joined when both open toward each other, then a search
    static void p1391() {
        int[] mask = {0, 8 | 2, 1 | 4, 8 | 4, 2 | 4, 8 | 1, 2 | 1};    // up 1, right 2, down 4, left 8
        int[] dr = {-1, 0, 1, 0}, dc = {0, 1, 0, -1};
        for (int t = 0; t < 500; t++) {
            int rows = ri(1, 5), cols = ri(1, 5);
            int[][] g = grid(rows, cols, 1, 6);
            boolean[][] seen = new boolean[rows][cols]; seen[0][0] = true;
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0});
            while (!q.isEmpty()) {
                int[] p = q.poll();
                for (int d = 0; d < 4; d++) {
                    if ((mask[g[p[0]][p[1]]] & (1 << d)) == 0) continue;
                    int r = p[0] + dr[d], c = p[1] + dc[d];
                    if (r < 0 || c < 0 || r >= rows || c >= cols || seen[r][c]) continue;
                    if ((mask[g[r][c]] & (1 << ((d + 2) % 4))) == 0) continue;
                    seen[r][c] = true; q.add(new int[]{r, c});
                }
            }
            same(seen[rows - 1][cols - 1], Layer5Problems.lc1391CheckIfThereIsAValidPathInAGrid(copy(g)), g);
        }
    }

    // 1411 Number of Ways to Paint N x 3 Grid: all 27 row colourings, keep the proper ones, and roll a table over rows
    static void p1411() {
        List<int[]> rows = new ArrayList<>();
        for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 3; c++) if (a != b && b != c) rows.add(new int[]{a, b, c});
        int R = rows.size();
        long[] w = new long[R]; Arrays.fill(w, 1);
        for (int n = 1; n <= 5000; n++) {
            if (n > 1) {
                long[] nw = new long[R];
                for (int i = 0; i < R; i++) for (int j = 0; j < R; j++) {
                    int[] x = rows.get(i), y = rows.get(j);
                    if (x[0] != y[0] && x[1] != y[1] && x[2] != y[2]) nw[j] = (nw[j] + w[i]) % 1_000_000_007L;
                }
                w = nw;
            }
            if (n <= 400 || n % 50 == 0 || n == 5000) { long s = 0; for (long v : w) s = (s + v) % 1_000_000_007L; same(s, Layer5Problems.lc1411NumberOfWaysToPaintNx3Grid(n), n); }
        }
    }

    // 1449 Form Largest Integer With Digits That Add up to Target: a table of best digit counts per cost, compared by length then by the count of each digit from 9 down
    static boolean better1449(int[] a, int[] b) {     // a[0] = length, a[d] = count of digit d
        if (b == null) return true;
        if (a[0] != b[0]) return a[0] > b[0];
        for (int d = 9; d >= 1; d--) if (a[d] != b[d]) return a[d] > b[d];
        return false;
    }
    static String ref1449(int[] cost, int target) {
        int[][] best = new int[target + 1][]; best[0] = new int[10];
        for (int t = 1; t <= target; t++) for (int d = 1; d <= 9; d++) {
            int c = cost[d - 1];
            if (c > t || best[t - c] == null) continue;
            int[] cand = best[t - c].clone(); cand[0]++; cand[d]++;
            if (better1449(cand, best[t])) best[t] = cand;
        }
        if (best[target] == null) return "0";
        StringBuilder sb = new StringBuilder();
        for (int d = 9; d >= 1; d--) for (int i = 0; i < best[target][d]; i++) sb.append(d);
        return sb.toString();
    }
    static void p1449() {
        for (int t = 0; t < 400; t++) {
            int[] cost; int target;
            if (t % 5 == 0) { cost = ia(9, 1, 5000); target = ri(1, 5000); }
            else if (t % 5 == 1) { cost = ia(9, 2, 9); target = ri(1, 40); }
            else { cost = ia(9, 1, 20); target = ri(1, 100); }
            same(ref1449(cost, target), Layer5Problems.lc1449FormLargestIntegerWithDigitsThatAddUpToTarget(copy(cost), target), cost, target);
        }
        int[] c = {4, 3, 2, 5, 6, 7, 2, 5, 5};
        same(ref1449(c, 9), Layer5Problems.lc1449FormLargestIntegerWithDigitsThatAddUpToTarget(copy(c), 9), c, 9);
    }

    // 1473 Paint House III: try every colouring of the unpainted houses and count the runs
    static long best1473;
    static void rec1473(int i, int[] col, int[] houses, int[][] cost, int n, int target, long sum) {
        int m = houses.length;
        if (i == m) { int runs = 1; for (int j = 1; j < m; j++) if (col[j] != col[j - 1]) runs++; if (runs == target) best1473 = Math.min(best1473, sum); return; }
        if (houses[i] != 0) { col[i] = houses[i]; rec1473(i + 1, col, houses, cost, n, target, sum); return; }
        for (int c = 1; c <= n; c++) { col[i] = c; rec1473(i + 1, col, houses, cost, n, target, sum + cost[i][c - 1]); }
    }
    static void p1473() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), n = ri(1, m <= 5 ? 4 : 3), target = ri(1, m);
            int[] houses = new int[m];
            for (int i = 0; i < m; i++) houses[i] = rnd.nextInt(3) == 0 ? ri(1, n) : 0;
            int[][] cost = grid(m, n, 1, t % 3 == 0 ? 10000 : 10);
            best1473 = Long.MAX_VALUE;
            rec1473(0, new int[m], houses, cost, n, target, 0);
            long exp = best1473 == Long.MAX_VALUE ? -1 : best1473;
            same(exp, Layer5Problems.lc1473PaintHouseIII(copy(houses), copy(cost), m, n, target), houses, cost, m, n, target);
        }
    }

    // 1493 Longest Subarray of 1's After Deleting One Element: delete each place in turn and measure the longest run of ones
    static void p1493() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(t % 4 == 0 ? 10 : 3) == 0 ? 0 : 1;
            if (t % 7 == 0) Arrays.fill(a, t % 2);
            int best = 0;
            for (int del = 0; del < n; del++) { int run = 0; for (int i = 0; i < n; i++) { if (i == del) continue; run = a[i] == 1 ? run + 1 : 0; best = Math.max(best, run); } }
            same(best, Layer5Problems.lc1493LongestSubarrayOf1SAfterDeletingOneElement(copy(a)), a);
        }
    }

    // 1504 Count Submatrices With All Ones: every rectangle checked cell by cell
    static void p1504() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 6), C = ri(1, 6);
            int[][] g = new int[R][C];
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) g[i][j] = rnd.nextInt(t % 3 == 0 ? 10 : 3) == 0 ? 0 : 1;
            int cnt = 0;
            for (int a = 0; a < R; a++) for (int b = a; b < R; b++) for (int c = 0; c < C; c++) for (int d = c; d < C; d++) {
                boolean ok = true;
                for (int i = a; i <= b && ok; i++) for (int j = c; j <= d; j++) if (g[i][j] == 0) { ok = false; break; }
                if (ok) cnt++;
            }
            same(cnt, Layer5Problems.lc1504CountSubmatricesWithAllOnes(copy(g)), g);
        }
    }

    // 1579 Remove Max Number of Edges to Keep Graph Fully Traversable: every subset of edges to keep, checked for both walkers
    static int find1579(int[] p, int x) { while (p[x] != x) x = p[x]; return x; }
    static boolean conn1579(int n, int[][] e, int keep, int other) {
        int[] p = new int[n + 1]; for (int i = 0; i <= n; i++) p[i] = i;
        int comps = n;
        for (int i = 0; i < e.length; i++) if ((keep >> i & 1) == 1 && (e[i][0] == 3 || e[i][0] == other)) {
            int a = find1579(p, e[i][1]), b = find1579(p, e[i][2]); if (a != b) { p[a] = b; comps--; }
        }
        return comps == 1;
    }
    static void p1579() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6), m = ri(1, 10);
            Set<String> seen = new HashSet<>(); List<int[]> es = new ArrayList<>();
            for (int tries = 0; es.size() < m && tries < 100; tries++) {
                int ty = ri(1, 3), u = ri(1, n), v = ri(1, n); if (u == v) continue; if (u > v) { int x = u; u = v; v = x; }
                if (seen.add(ty + " " + u + " " + v)) es.add(new int[]{ty, u, v});
            }
            int[][] e = es.toArray(new int[0][]);
            int minKeep = -1;
            for (int keep = 0; keep < 1 << e.length; keep++) if (conn1579(n, e, keep, 1) && conn1579(n, e, keep, 2)) {
                int c = Integer.bitCount(keep); if (minKeep < 0 || c < minKeep) minKeep = c;
            }
            same(minKeep < 0 ? -1 : e.length - minKeep, Layer5Problems.lc1579RemoveMaxNumberOfEdgesToKeepGraphFullyTraversable(n, copy(e)), n, e);
        }
    }

    // 1595 Minimum Cost to Connect Two Groups of Points: every set of links, keeping those that touch every point of both groups
    static void p1595() {
        for (int t = 0; t < 300; t++) {
            int a = ri(1, 4), b = ri(1, Math.min(a, 3));
            int[][] c = grid(a, b, 0, t % 3 == 0 ? 3 : 100);
            int best = Integer.MAX_VALUE;
            for (int mask = 0; mask < 1 << (a * b); mask++) {
                boolean[] ra = new boolean[a], cb = new boolean[b]; int s = 0;
                for (int i = 0; i < a; i++) for (int j = 0; j < b; j++) if ((mask >> (i * b + j) & 1) == 1) { ra[i] = true; cb[j] = true; s += c[i][j]; }
                boolean ok = true; for (boolean x : ra) ok &= x; for (boolean x : cb) ok &= x;
                if (ok) best = Math.min(best, s);
            }
            same(best, Layer5Problems.lc1595MinimumCostToConnectTwoGroupsOfPoints(lists(c)), c);
        }
    }

    // 1608 Special Array With X Elements Greater Than or Equal X: try every x from 0 to n
    static void p1608() {
        for (int t = 0; t < 500; t++) {
            int[] a = t % 3 == 0 ? ia(ri(1, 100), 0, 1000) : ia(ri(1, 20), 0, 25);
            int exp = -1;
            for (int x = 0; x <= a.length; x++) { int c = 0; for (int v : a) if (v >= x) c++; if (c == x) exp = x; }
            same(exp, Layer5Problems.lc1608SpecialArrayWithXElementsGreaterThanOrEqualX(copy(a)), a);
        }
    }

    // 1751 Maximum Number of Events That Can Be Attended II: every subset of at most k events that share no day
    static void p1751() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10), k = ri(1, n);
            int[][] ev = new int[n][];
            for (int i = 0; i < n; i++) { int s = ri(1, 20); ev[i] = new int[]{s, s + ri(0, 5), t % 3 == 0 ? ri(900000, 1000000) : ri(1, 20)}; }
            long best = 0;
            for (int mask = 0; mask < 1 << n; mask++) {
                if (Integer.bitCount(mask) > k) continue;
                boolean ok = true; long s = 0;
                for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) {
                    s += ev[i][2];
                    for (int j = i + 1; j < n; j++) if ((mask >> j & 1) == 1 && !(ev[i][1] < ev[j][0] || ev[j][1] < ev[i][0])) { ok = false; break; }
                }
                if (ok) best = Math.max(best, s);
            }
            same(best, Layer5Problems.lc1751MaximumNumberOfEventsThatCanBeAttendedII(copy(ev), k), ev, k);
        }
    }

    // 1871 Jump Game VII: a search that tries every jump length from every reached place
    static void p1871() {
        for (int t = 0; t < 500; t++) {
            int n = ri(2, 25);
            String s = "0" + rs(n - 1, t % 3 == 0 ? "0001" : "01");
            int mn = ri(1, n - 1), mx = ri(mn, n - 1);
            boolean[] reach = new boolean[n]; reach[0] = true;
            for (int i = 0; i < n; i++) if (reach[i]) for (int j = i + mn; j <= Math.min(n - 1, i + mx); j++) if (s.charAt(j) == '0') reach[j] = true;
            same(reach[n - 1], Layer5Problems.lc1871JumpGameVII(s, mn, mx), s, mn, mx);
        }
    }

    // 1884 Egg Drop With 2 Eggs and N Floors: try every first drop, the broken egg then scans floor by floor
    static void p1884() {
        int[] f = new int[1001];
        for (int n = 1; n <= 1000; n++) {
            f[n] = Integer.MAX_VALUE;
            for (int x = 1; x <= n; x++) f[n] = Math.min(f[n], 1 + Math.max(x - 1, f[n - x]));
            same(f[n], Layer5Problems.lc1884EggDropWith2EggsAndNFloors(n), n);
        }
    }

    // 2024 Maximize the Confusion of an Exam: every stretch, needing at most k changes to the rarer answer
    static void p2024() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 30), t % 3 == 0 ? "TTTF" : "TF");
            int k = ri(1, s.length());
            int best = 0;
            for (int i = 0; i < s.length(); i++) { int ct = 0, cf = 0; for (int j = i; j < s.length(); j++) { if (s.charAt(j) == 'T') ct++; else cf++; if (Math.min(ct, cf) <= k) best = Math.max(best, j - i + 1); } }
            same(best, Layer5Problems.lc2024MaximizeTheConfusionOfAnExam(s, k), s, k);
        }
    }

    // 2025 Maximum Number of Ways to Partition an Array: count pivots for the row as is and for each single change to k
    static int pivots2025(int[] a) {
        long total = 0; for (int v : a) total += v;
        long pre = 0; int c = 0;
        for (int p = 1; p < a.length; p++) { pre += a[p - 1]; if (pre == total - pre) c++; }
        return c;
    }
    static void p2025() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 14);
            int[] a; int k;
            if (t % 3 == 0) { a = ia(n, -100000, 100000); k = rb() ? ri(-100000, 100000) : a[ri(0, n - 1)]; }
            else { a = ia(n, -3, 3); k = ri(-4, 4); }
            int best = pivots2025(a);
            for (int j = 0; j < n; j++) { int[] b = a.clone(); b[j] = k; best = Math.max(best, pivots2025(b)); }
            same(best, Layer5Problems.lc2025MaximumNumberOfWaysToPartitionAnArray(copy(a), k), a, k);
        }
        int[] big = new int[100]; Arrays.fill(big, 100000); big[0] = -100000;
        int best = pivots2025(big); for (int j = 0; j < 100; j++) { int[] b = big.clone(); b[j] = -100000; best = Math.max(best, pivots2025(b)); }
        same(best, Layer5Problems.lc2025MaximumNumberOfWaysToPartitionAnArray(copy(big), -100000), big, -100000);
    }

    // 2030 Smallest K-Length Subsequence With Occurrences of a Letter: every subsequence of length k with enough of the letter, the smallest kept
    static void p2030() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 14), t % 3 == 0 ? "ab" : "abcd");
            char letter = s.charAt(ri(0, s.length() - 1));
            int cnt = 0; for (char ch : s.toCharArray()) if (ch == letter) cnt++;
            int rep = ri(1, cnt), k = ri(rep, s.length());
            String best = null;
            for (int mask = 0; mask < 1 << s.length(); mask++) {
                if (Integer.bitCount(mask) != k) continue;
                StringBuilder sb = new StringBuilder(); int c = 0;
                for (int i = 0; i < s.length(); i++) if ((mask >> i & 1) == 1) { sb.append(s.charAt(i)); if (s.charAt(i) == letter) c++; }
                if (c >= rep && (best == null || sb.toString().compareTo(best) < 0)) best = sb.toString();
            }
            same(best, Layer5Problems.lc2030SmallestKLengthSubsequenceWithOccurrencesOfALetter(s, k, letter, rep), s, k, letter, rep);
        }
    }

    // 2099 Find Subsequence of Length K With the Largest Sum: the answer must be a subsequence of length k whose sum is the sum of the k largest values
    static void p2099() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 2 == 0 ? ia(ri(1, 20), -100000, 100000) : ia(ri(1, 20), -3, 3);
            int k = ri(1, a.length);
            int[] s = sorted(a); long want = 0; for (int i = 0; i < k; i++) want += s[s.length - 1 - i];
            int[] got = Layer5Problems.lc2099FindSubsequenceOfLengthKWithTheLargestSum(copy(a), k);
            boolean ok = got != null && got.length == k;
            if (ok) {
                long sum = 0; int j = 0;
                for (int v : got) { sum += v; while (j < a.length && a[j] != v) j++; if (j == a.length) { ok = false; break; } j++; }
                ok &= sum == want;
            }
            check(ok, "input", a, k, "best sum", want, "got", got);
        }
    }

    // 2320 Count Number of Ways to Place Houses: a table over plots with the two sides' choices as a 2-bit state
    static void p2320() {
        long[] w = {1, 0, 0, 0};          // before any plot: nothing placed
        for (int n = 1; n <= 10000; n++) {
            long[] nw = new long[4];
            for (int s = 0; s < 4; s++) for (int s2 = 0; s2 < 4; s2++) if ((s & s2) == 0) nw[s2] = (nw[s2] + w[s]) % 1_000_000_007L;
            w = nw;
            if (n <= 1500 || n % 500 == 0) { long tot = (w[0] + w[1] + w[2] + w[3]) % 1_000_000_007L; same(tot, Layer5Problems.lc2320CountNumberOfWaysToPlaceHouses(n), n); }
        }
    }

    // 2370 Longest Ideal Subsequence: for each end, the best over every earlier place whose letter is close enough
    static void p2370() {
        for (int t = 0; t < 400; t++) {
            String s = t % 3 == 0 ? rs(ri(1, 50), "abcdefghijklmnopqrstuvwxyz") : rs(ri(1, 40), "acegz");
            int k = t % 4 == 0 ? 25 : ri(0, 5);
            int[] len = new int[s.length()]; int best = 0;
            for (int i = 0; i < s.length(); i++) { len[i] = 1; for (int j = 0; j < i; j++) if (Math.abs(s.charAt(i) - s.charAt(j)) <= k) len[i] = Math.max(len[i], len[j] + 1); best = Math.max(best, len[i]); }
            same(best, Layer5Problems.lc2370LongestIdealSubsequence(s, k), s, k);
        }
    }

    // 2415 Reverse Odd Levels of Binary Tree: the perfect tree as an array in level order, each odd level's slice reversed
    static Layer2.TreeNode build2415(int[] v, int i) { return i >= v.length ? null : new Layer2.TreeNode(v[i], build2415(v, 2 * i + 1), build2415(v, 2 * i + 2)); }
    static void p2415() {
        for (int t = 0; t < 300; t++) {
            int depth = t < 3 ? t : ri(0, 6);
            int size = (1 << (depth + 1)) - 1;
            int[] v = ia(size, 0, t % 2 == 0 ? 100000 : 9);
            int[] e = v.clone();
            for (int d = 1; d <= depth; d += 2) { int lo = (1 << d) - 1, hi = (1 << (d + 1)) - 2; for (int i = lo, j = hi; i < j; i++, j--) { int x = e[i]; e[i] = e[j]; e[j] = x; } }
            Layer2.TreeNode got = Layer5Problems.lc2415ReverseOddLevelsOfBinaryTree(build2415(v, 0));
            same(list(e), levels(got), v);
        }
    }

    // 2466 Count Ways To Build Good Strings: every build listed for tiny limits; otherwise each length counted as a sum of binomials over block counts
    static long[] fact2466, inv2466;
    static long pow2466(long b, long e) { long r = 1; b %= 1_000_000_007L; while (e > 0) { if ((e & 1) == 1) r = r * b % 1_000_000_007L; b = b * b % 1_000_000_007L; e >>= 1; } return r; }
    static int list2466(int len, int low, int high, int zero, int one) { if (len > high) return 0; return (len >= low ? 1 : 0) + list2466(len + zero, low, high, zero, one) + list2466(len + one, low, high, zero, one); }
    static long ref2466(int low, int high, int zero, int one) {
        long tot = 0;
        for (int L = low; L <= high; L++) for (int a = 0; a * zero <= L; a++) {
            int rest = L - a * zero; if (rest % one != 0) continue; int b = rest / one;
            tot = (tot + fact2466[a + b] * inv2466[a] % 1_000_000_007L * inv2466[b]) % 1_000_000_007L;
        }
        return tot;
    }
    static void p2466() {
        int N = 100001; fact2466 = new long[N + 1]; inv2466 = new long[N + 1]; fact2466[0] = 1;
        for (int i = 1; i <= N; i++) fact2466[i] = fact2466[i - 1] * i % 1_000_000_007L;
        inv2466[N] = pow2466(fact2466[N], 1_000_000_005L);
        for (int i = N; i > 0; i--) inv2466[i - 1] = inv2466[i] * i % 1_000_000_007L;
        for (int t = 0; t < 250; t++) {
            int high = ri(1, 14), low = ri(1, high), zero = ri(1, high), one = ri(1, high);
            same(list2466(0, low, high, zero, one), Layer5Problems.lc2466CountWaysToBuildGoodStrings(low, high, zero, one), low, high, zero, one);
        }
        for (int t = 0; t < 60; t++) {
            int high = ri(1, 3000), low = ri(1, high), zero = ri(1, t % 2 == 0 ? 5 : high), one = ri(1, t % 3 == 0 ? 5 : high);
            same(ref2466(low, high, zero, one), Layer5Problems.lc2466CountWaysToBuildGoodStrings(low, high, zero, one), low, high, zero, one);
        }
        for (int t = 0; t < 4; t++) {
            int high = 100000, low = ri(1, high), zero = ri(300, 2000), one = ri(300, 2000);
            same(ref2466(low, high, zero, one), Layer5Problems.lc2466CountWaysToBuildGoodStrings(low, high, zero, one), low, high, zero, one);
        }
    }

    // 2492 Minimum Score of a Path Between Two Cities: a search over (city, smallest road so far) states from city 1
    static void p2492() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 8);
            Set<Long> pairs = new HashSet<>(); List<int[]> rs = new ArrayList<>();
            int wmax = t % 3 == 0 ? 10000 : 20;
            int prev = 1;
            for (int step = 0; step < ri(0, 3); step++) { int x = ri(1, n); if (x != prev && pairs.add(Math.min(x, prev) * 100L + Math.max(x, prev))) rs.add(new int[]{prev, x, ri(1, wmax)}); prev = x; }
            if (prev != n && pairs.add(Math.min(prev, n) * 100L + Math.max(prev, n))) rs.add(new int[]{prev, n, ri(1, wmax)});
            for (int e = ri(0, 8); e > 0; e--) { int u = ri(1, n), v = ri(1, n); if (u != v && pairs.add(Math.min(u, v) * 100L + Math.max(u, v))) rs.add(new int[]{u, v, ri(1, wmax)}); }
            Collections.shuffle(rs, rnd);
            int[][] roads = rs.toArray(new int[0][]);
            Set<Long> seen = new HashSet<>(); Deque<long[]> q = new ArrayDeque<>();
            q.add(new long[]{1, Long.MAX_VALUE}); seen.add(1L * 1_000_000 + 0);
            long best = Long.MAX_VALUE;
            while (!q.isEmpty()) {
                long[] s = q.poll();
                if (s[0] == n) best = Math.min(best, s[1]);
                for (int[] r : roads) for (int side = 0; side < 2; side++) {
                    if (r[side] != s[0]) continue;
                    long nm = Math.min(s[1], r[2]); int to = r[1 - side];
                    if (seen.add(to * 1_000_000L + nm % 1_000_000)) q.add(new long[]{to, nm});
                }
            }
            same(best, Layer5Problems.lc2492MinimumScoreOfAPathBetweenTwoCities(n, copy(roads)), n, roads);
        }
    }

    // 2518 Number of Great Partitions: every assignment of the values to the two groups
    static void p2518() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 14);
            int[] a = t % 4 == 0 ? ia(n, 1, 1000000000) : ia(n, 1, 20);
            int k = t % 4 == 0 ? ri(1, 1000) : ri(1, 60);
            long cnt = 0;
            for (int mask = 0; mask < 1 << n; mask++) { long s1 = 0, s2 = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s1 += a[i]; else s2 += a[i]; if (s1 >= k && s2 >= k) cnt++; }
            same(cnt, Layer5Problems.lc2518NumberOfGreatPartitions(copy(a), k), a, k);
        }
    }

    // 2556 Disconnect Path in a Binary Matrix by at Most One Flip: try clearing each inner one and test for a right-and-down path
    static boolean path2556(int[][] g) {
        int R = g.length, C = g[0].length; boolean[][] r = new boolean[R][C];
        for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (g[i][j] == 1) r[i][j] = (i == 0 && j == 0) || (i > 0 && r[i - 1][j]) || (j > 0 && r[i][j - 1]);
        return r[R - 1][C - 1];
    }
    static void p2556() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 6), C = ri(R == 1 ? 2 : 1, 6);
            int[][] g = new int[R][C];
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) g[i][j] = rnd.nextInt(t % 2 == 0 ? 4 : 6) == 0 ? 0 : 1;
            g[0][0] = 1; g[R - 1][C - 1] = 1;
            boolean exp = !path2556(g);
            for (int i = 0; i < R && !exp; i++) for (int j = 0; j < C && !exp; j++) {
                if ((i == 0 && j == 0) || (i == R - 1 && j == C - 1) || g[i][j] == 0) continue;
                int[][] h = copy(g); h[i][j] = 0; if (!path2556(h)) exp = true;
            }
            same(exp, Layer5Problems.lc2556DisconnectPathInABinaryMatrixByAtMostOneFlip(copy(g)), g);
        }
    }

    // 2608 Shortest Cycle in a Graph: for each edge, the shortest way between its ends without it, plus one
    static void p2608() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 9), maxM = n * (n - 1) / 2, m = ri(1, Math.min(14, maxM));
            Set<Integer> pairs = new HashSet<>(); List<int[]> es = new ArrayList<>();
            while (es.size() < m) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u != v && pairs.add(Math.min(u, v) * 100 + Math.max(u, v))) es.add(new int[]{u, v}); }
            int[][] e = es.toArray(new int[0][]);
            int best = Integer.MAX_VALUE;
            for (int skip = 0; skip < e.length; skip++) {
                int[] dist = new int[n]; Arrays.fill(dist, -1); dist[e[skip][0]] = 0;
                Deque<Integer> q = new ArrayDeque<>(); q.add(e[skip][0]);
                while (!q.isEmpty()) { int v = q.poll(); for (int i = 0; i < e.length; i++) if (i != skip) for (int s = 0; s < 2; s++) if (e[i][s] == v && dist[e[i][1 - s]] < 0) { dist[e[i][1 - s]] = dist[v] + 1; q.add(e[i][1 - s]); } }
                if (dist[e[skip][1]] >= 0) best = Math.min(best, dist[e[skip][1]] + 1);
            }
            same(best == Integer.MAX_VALUE ? -1 : best, Layer5Problems.lc2608ShortestCycleInAGraph(n, copy(e)), n, e);
        }
    }

    // 2685 Count the Number of Complete Components: parts found by a walk on an adjacency matrix, then every pair in a part checked for an edge
    static void p2685() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10), maxM = n * (n - 1) / 2, m = ri(0, Math.min(maxM, t % 2 == 0 ? 6 : 20));
            boolean[][] adj = new boolean[n][n]; List<int[]> es = new ArrayList<>();
            while (es.size() < m) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u != v && !adj[u][v]) { adj[u][v] = adj[v][u] = true; es.add(new int[]{u, v}); } }
            int[] comp = new int[n]; Arrays.fill(comp, -1); int cc = 0;
            for (int s = 0; s < n; s++) if (comp[s] < 0) { Deque<Integer> st = new ArrayDeque<>(); st.push(s); comp[s] = cc; while (!st.isEmpty()) { int v = st.pop(); for (int w = 0; w < n; w++) if (adj[v][w] && comp[w] < 0) { comp[w] = cc; st.push(w); } } cc++; }
            int cnt = 0;
            for (int c = 0; c < cc; c++) { boolean ok = true; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (comp[i] == c && comp[j] == c && !adj[i][j]) ok = false; if (ok) cnt++; }
            int[][] e = es.toArray(new int[0][]);
            same(cnt, Layer5Problems.lc2685CountTheNumberOfCompleteComponents(n, copy(e)), n, e);
        }
    }

    // 2801 Count Stepping Numbers in Range: direct test of each number for small bounds; a memoised digit walk over the string for long bounds
    static boolean step2801(int x) { String s = String.valueOf(x); for (int i = 1; i < s.length(); i++) if (Math.abs(s.charAt(i) - s.charAt(i - 1)) != 1) return false; return true; }
    static long upTo2801(String s) {         // stepping numbers in [1, s]
        Map<String, Long> memo = new HashMap<>();
        return walk2801(s, 0, -1, true, memo);
    }
    static long walk2801(String s, int pos, int last, boolean tight, Map<String, Long> memo) {
        if (pos == s.length()) return last >= 0 ? 1 : 0;
        String key = pos + " " + last + " " + tight;
        Long m = memo.get(key); if (m != null) return m;
        long r = 0; int cap = tight ? s.charAt(pos) - '0' : 9;
        for (int d = 0; d <= cap; d++) {
            boolean nt = tight && d == cap;
            if (last < 0) r += walk2801(s, pos + 1, d == 0 ? -1 : d, nt, memo);
            else if (Math.abs(d - last) == 1) r += walk2801(s, pos + 1, d, nt, memo);
        }
        r %= 1_000_000_007L; memo.put(key, r); return r;
    }
    static String big2801(int len) { StringBuilder sb = new StringBuilder(); sb.append((char) ('1' + rnd.nextInt(9))); for (int i = 1; i < len; i++) sb.append((char) ('0' + rnd.nextInt(10))); return sb.toString(); }
    static String stepLike2801(int len) { StringBuilder sb = new StringBuilder(); int d = ri(1, 9); sb.append(d); for (int i = 1; i < len; i++) { d = d == 0 ? 1 : d == 9 ? 8 : rb() ? d + 1 : d - 1; sb.append(d); } return sb.toString(); }
    static void p2801() {
        int N = 100000; int[] pre = new int[N + 1];
        for (int x = 1; x <= N; x++) pre[x] = pre[x - 1] + (step2801(x) ? 1 : 0);
        for (int t = 0; t < 400; t++) {
            int hi = t % 2 == 0 ? ri(1, 200) : ri(1, N), lo = ri(1, hi);
            if (t % 5 == 0) { int x = ri(1, N); while (!step2801(x)) x--; if (x >= 1) { lo = x; hi = Math.max(hi, lo); } }
            same((long) (pre[hi] - pre[lo - 1]), Layer5Problems.lc2801CountSteppingNumbersInRange(String.valueOf(lo), String.valueOf(hi)), lo, hi);
        }
        for (int t = 0; t < 150; t++) {
            String a = t % 3 == 0 ? stepLike2801(ri(1, 100)) : big2801(ri(1, 100)), b = t % 4 == 0 ? stepLike2801(ri(1, 100)) : big2801(ri(1, 100));
            if (a.length() > b.length() || (a.length() == b.length() && a.compareTo(b) > 0)) { String x = a; a = b; b = x; }
            long exp = ((upTo2801(b) - upTo2801(a) + (stepLike2801Check(a) ? 1 : 0)) % 1_000_000_007L + 1_000_000_007L) % 1_000_000_007L;
            same(exp, Layer5Problems.lc2801CountSteppingNumbersInRange(a, b), a, b);
        }
        String h = "1" + "0".repeat(99);
        same((upTo2801(h) - upTo2801("1") + 1 + 1_000_000_007L) % 1_000_000_007L, Layer5Problems.lc2801CountSteppingNumbersInRange("1", h), "1", h);
    }
    static boolean stepLike2801Check(String s) { for (int i = 1; i < s.length(); i++) if (Math.abs(s.charAt(i) - s.charAt(i - 1)) != 1) return false; return true; }

    // 2827 Number of Beautiful Integers in the Range: direct test of each number for short ranges; a memoised digit walk for wide ones
    static boolean nice2827(long x, int k) { if (x % k != 0) return false; int e = 0, o = 0; for (char c : String.valueOf(x).toCharArray()) if ((c - '0') % 2 == 0) e++; else o++; return e == o; }
    static long upTo2827(long x, int k) {
        if (x <= 0) return 0;
        String s = String.valueOf(x);
        Map<String, Long> memo = new HashMap<>();
        return walk2827(s, 0, 0, 0, true, false, k, memo);
    }
    static long walk2827(String s, int pos, int rem, int bal, boolean tight, boolean started, int k, Map<String, Long> memo) {
        if (pos == s.length()) return started && rem == 0 && bal == 0 ? 1 : 0;
        String key = pos + " " + rem + " " + bal + " " + tight + " " + started;
        Long m = memo.get(key); if (m != null) return m;
        long r = 0; int cap = tight ? s.charAt(pos) - '0' : 9;
        for (int d = 0; d <= cap; d++) {
            boolean nt = tight && d == cap;
            if (!started && d == 0) r += walk2827(s, pos + 1, 0, 0, nt, false, k, memo);
            else r += walk2827(s, pos + 1, (rem * 10 + d) % k, bal + (d % 2 == 0 ? 1 : -1), nt, true, k, memo);
        }
        memo.put(key, r); return r;
    }
    static void p2827() {
        for (int t = 0; t < 300; t++) {
            int k = ri(1, 20);
            int hi = t % 3 == 0 ? ri(1, 200) : t % 3 == 1 ? ri(1, 100000) : ri(1, 1000000000), lo = Math.max(1, hi - ri(0, 20000));
            if (t % 7 == 0) lo = ri(1, hi);
            long exp;
            if (hi - lo <= 20000) { exp = 0; for (long x = lo; x <= hi; x++) if (nice2827(x, k)) exp++; }
            else exp = upTo2827(hi, k) - upTo2827(lo - 1, k);
            same(exp, Layer5Problems.lc2827NumberOfBeautifulIntegersInTheRange(lo, hi, k), lo, hi, k);
        }
        for (int k = 1; k <= 20; k++) same(upTo2827(1000000000, k), Layer5Problems.lc2827NumberOfBeautifulIntegersInTheRange(1, 1000000000, k), 1, 1000000000, k);
        // cross-check of the digit walk against direct counting
        for (int k = 1; k <= 20; k++) { long c = 0; for (int x = 1; x <= 20000; x++) if (nice2827(x, k)) c++; check(c == upTo2827(20000, k), "reference self-check", k); }
    }

    // 2830 Maximize the Profit as the Salesman: a table over houses, each step either leaving the house unsold or closing an offer that ends there
    static void p2830() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15), m = ri(1, 12);
            List<List<Integer>> offers = new ArrayList<>();
            for (int i = 0; i < m; i++) { int s = ri(0, n - 1); offers.add(Arrays.asList(s, ri(s, Math.min(n - 1, s + 5)), ri(1, t % 3 == 0 ? 1000 : 5))); }
            long[] f = new long[n + 1];
            for (int i = 0; i < n; i++) { f[i + 1] = f[i]; for (List<Integer> o : offers) if (o.get(1) == i) f[i + 1] = Math.max(f[i + 1], f[o.get(0)] + o.get(2)); }
            List<List<Integer>> cp = new ArrayList<>(); for (List<Integer> o : offers) cp.add(new ArrayList<>(o));
            same(f[n], Layer5Problems.lc2830MaximizeTheProfitAsTheSalesman(n, cp), n, offers);
        }
    }

    // 2901 Longest Unequal Adjacent Groups Subsequence II: every subset of the words, the answer checked for order, the neighbour rules and the best length
    static boolean link2901(String a, String b) { if (a.length() != b.length()) return false; int d = 0; for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i)) d++; return d == 1; }
    static void p2901() {
        String[] pool = {"a", "b", "aa", "ab", "ba", "bb", "aaa", "aab", "aba", "abb", "baa", "bab", "bba", "bbb"};
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            List<String> ps = new ArrayList<>(Arrays.asList(pool)); Collections.shuffle(ps, rnd);
            String[] w = ps.subList(0, n).toArray(new String[0]);
            int[] g = ia(n, 1, t % 3 == 0 ? 2 : n);
            int best = 0;
            for (int mask = 1; mask < 1 << n; mask++) {
                int prev = -1; boolean ok = true;
                for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) { if (prev >= 0 && (g[prev] == g[i] || !link2901(w[prev], w[i]))) ok = false; prev = i; }
                if (ok) best = Math.max(best, Integer.bitCount(mask));
            }
            List<String> got = Layer5Problems.lc2901LongestUnequalAdjacentGroupsSubsequenceII(copy(w), copy(g));
            boolean ok = got != null && got.size() == best;
            if (ok) {
                Map<String, Integer> idx = new HashMap<>(); for (int i = 0; i < n; i++) idx.put(w[i], i);
                int prev = -1;
                for (String s : got) { Integer i = idx.get(s); if (i == null || i <= prev || (prev >= 0 && (g[prev] == g[i] || !link2901(w[prev], w[i])))) { ok = false; break; } prev = i; }
            }
            check(ok, "input", w, g, "best length", best, "got", got);
        }
    }

    // 2902 Count of Sub-Multisets With Bounded Sum: every choice of how many of each value for short rows; a plain take-0-to-c table for longer rows
    static void p2902() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] a = t % 3 == 0 ? ia(n, 0, 3) : ia(n, 0, 10);
            int sum = 0; for (int v : a) sum += v;
            int l = ri(0, sum + 2), r = ri(l, sum + 4);
            TreeMap<Integer, Integer> cnt = new TreeMap<>(); for (int v : a) cnt.merge(v, 1, Integer::sum);
            int[] vals = arr(cnt.keySet()), cs = arr(cnt.values());
            long total = 0; int[] pick = new int[vals.length];
            while (true) {
                long s = 0; for (int i = 0; i < vals.length; i++) s += (long) vals[i] * pick[i];
                if (s >= l && s <= r) total++;
                int i = 0; while (i < vals.length && pick[i] == cs[i]) { pick[i] = 0; i++; }
                if (i == vals.length) break; pick[i]++;
            }
            same(total, Layer5Problems.lc2902CountOfSubMultisetsWithBoundedSum(list(a), l, r), a, l, r);
        }
        for (int t = 0; t < 40; t++) {
            int n = ri(1, 200);
            int[] a = t % 4 == 0 ? ia(n, 0, 2) : ia(n, 0, 20);
            if (t % 10 == 9) { a = ia(ri(1, 3), 5000, 7000); n = a.length; }
            int sum = 0; for (int v : a) sum += v;
            int l = ri(0, sum), r = Math.min(20000, ri(l, sum + 10));
            TreeMap<Integer, Integer> cnt = new TreeMap<>(); for (int v : a) cnt.merge(v, 1, Integer::sum);
            long[] w = new long[r + 1]; w[0] = 1;
            for (Map.Entry<Integer, Integer> e : cnt.entrySet()) {
                int v = e.getKey(), c = e.getValue(); long[] nw = new long[r + 1];
                for (int s = 0; s <= r; s++) if (w[s] != 0) for (int j = 0; j <= c && s + (long) v * j <= r; j++) nw[s + v * j] = (nw[s + v * j] + w[s]) % 1_000_000_007L;
                if (v == 0) { for (int s = 0; s <= r; s++) nw[s] = w[s] * (c + 1) % 1_000_000_007L; }
                w = nw;
            }
            long tot = 0; for (int s = l; s <= r; s++) tot = (tot + w[s]) % 1_000_000_007L;
            same(tot, Layer5Problems.lc2902CountOfSubMultisetsWithBoundedSum(list(a), l, r), a, l, r);
        }
    }

    // 2915 Length of the Longest Subsequence That Sums to Target: every subset
    static void p2915() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 14);
            int[] a = t % 4 == 0 ? ia(n, 1, 1000) : ia(n, 1, 12);
            int target = t % 4 == 0 ? ri(1, 1000) : ri(1, 50);
            int best = -1;
            for (int mask = 0; mask < 1 << n; mask++) { int s = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i]; if (s == target) best = Math.max(best, Integer.bitCount(mask)); }
            same(best, Layer5Problems.lc2915LengthOfTheLongestSubsequenceThatSumsToTarget(list(a), target), a, target);
        }
    }

    // 3082 Find the Sum of the Power of All Subsequences: every outer subsequence and every inner one of it, counting inner sums equal to k
    static void p3082() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 9);
            int[] a = t % 4 == 0 ? ia(n, 1, 10000) : ia(n, 1, 8);
            int k = t % 4 == 0 ? ri(1, 100) : ri(1, 20);
            long tot = 0;
            for (int outer = 0; outer < 1 << n; outer++) for (int inner = outer; ; inner = (inner - 1) & outer) {
                int s = 0; for (int i = 0; i < n; i++) if ((inner >> i & 1) == 1) s += a[i];
                if (s == k) tot++;
                if (inner == 0) break;
            }
            same(tot % 1_000_000_007L, Layer5Problems.lc3082FindTheSumOfThePowerOfAllSubsequences(copy(a), k), a, k);
        }
        // a longer row: each subset T summing to k is counted once for every outer set holding it, 2^(n-|T|) of them
        for (int t = 0; t < 30; t++) {
            int n = ri(10, 18); int[] a = ia(n, 1, 10); int k = ri(1, 40);
            long tot = 0;
            for (int mask = 0; mask < 1 << n; mask++) { int s = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i]; if (s == k) tot = (tot + (1L << (n - Integer.bitCount(mask)))) % 1_000_000_007L; }
            same(tot, Layer5Problems.lc3082FindTheSumOfThePowerOfAllSubsequences(copy(a), k), a, k);
        }
    }

    // 3176 Find the Maximum Length of a Good Subsequence I: every subset, counting neighbour changes
    static void p3176() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] a = t % 4 == 0 ? ia(n, 1, 1000000000) : ia(n, 1, 3);
            if (t % 4 == 0) for (int i = 0; i < n; i++) if (rb()) a[i] = a[ri(0, n - 1)];
            int k = ri(0, Math.min(n, 25));
            int best = 0;
            for (int mask = 1; mask < 1 << n; mask++) {
                int prev = -1, ch = 0;
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { if (prev >= 0 && a[prev] != a[i]) ch++; prev = i; }
                if (ch <= k) best = Math.max(best, Integer.bitCount(mask));
            }
            same(best, Layer5Problems.lc3176FindTheMaximumLengthOfAGoodSubsequenceI(copy(a), k), a, k);
        }
    }

    // 3260 Find the Largest Palindrome Divisible by K: palindromes listed from the largest down for short lengths; for long lengths the answer is checked as a divisible n-digit palindrome
    static boolean valid3260(String s, int n, int k) {
        if (s == null || s.length() != n || s.charAt(0) == '0') return false;
        int r = 0;
        for (int i = 0; i < n; i++) { char c = s.charAt(i); if (c < '0' || c > '9' || c != s.charAt(n - 1 - i)) return false; r = (r * 10 + c - '0') % k; }
        return r == 0;
    }
    static void p3260() {
        for (int n = 1; n <= 10; n++) for (int k = 1; k <= 9; k++) {
            int h = (n + 1) / 2; String exp = null;
            for (long half = (long) Math.pow(10, h) - 1; half >= (long) Math.pow(10, h - 1) && exp == null; half--) {
                String a = String.valueOf(half), b = new StringBuilder(a.substring(0, n / 2)).reverse().toString(), p = a + b;
                if (Long.parseLong(p) % k == 0) exp = p;
            }
            same(exp, Layer5Problems.lc3260FindTheLargestPalindromeDivisibleByK(n, k), n, k);
        }
        for (int t = 0; t < 120; t++) {
            int n = t < 60 ? ri(11, 60) : ri(1000, 100000), k = ri(1, 9);
            String got = Layer5Problems.lc3260FindTheLargestPalindromeDivisibleByK(n, k);
            check(valid3260(got, n, k), "input", n, k, "got", got == null ? null : got.length() > 80 ? got.substring(0, 80) + "..." : got);
            // all nines divides by 1, 3 and 9 and is the largest n-digit number, so it must be the answer there
            if (k == 1 || k == 3 || k == 9) check("9".repeat(n).equals(got), "input", n, k, "expected all nines");
        }
    }

    // 3297 Count Substrings That Can Be Rearranged to Contain a String I: every stretch with letter counts compared to word2's
    static void p3297() {
        for (int t = 0; t < 400; t++) {
            String w1 = rs(ri(1, 30), t % 3 == 0 ? "ab" : "abc"), w2 = rs(ri(1, 4), t % 3 == 0 ? "ab" : "abc");
            int[] need = new int[26]; for (char c : w2.toCharArray()) need[c - 'a']++;
            long cnt = 0;
            for (int i = 0; i < w1.length(); i++) { int[] have = new int[26]; for (int j = i; j < w1.length(); j++) { have[w1.charAt(j) - 'a']++; boolean ok = true; for (int c = 0; c < 26; c++) if (have[c] < need[c]) ok = false; if (ok) cnt++; } }
            same(cnt, Layer5Problems.lc3297CountSubstringsThatCanBeRearrangedToContainAStringI(w1, w2), w1, w2);
        }
    }

    // 3409 Longest Subsequence With Decreasing Adjacent Difference: every subset, checking that the steps never grow
    static void p3409() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12);
            int[] a = t % 4 == 0 ? ia(n, 1, 300) : ia(n, 1, 8);
            int best = 0;
            for (int mask = 1; mask < 1 << n; mask++) {
                int prev = -1, step = Integer.MAX_VALUE; boolean ok = true;
                for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) { if (prev >= 0) { int d = Math.abs(a[i] - a[prev]); if (d > step) ok = false; step = d; } prev = i; }
                if (ok) best = Math.max(best, Integer.bitCount(mask));
            }
            same(best, Layer5Problems.lc3409LongestSubsequenceWithDecreasingAdjacentDifference(copy(a)), a);
        }
    }

    // 3414 Maximum Score of Non-overlapping Intervals: every set of at most four intervals sharing no point, ties broken by the smaller sorted index list
    static boolean less3414(List<Integer> a, List<Integer> b) {
        for (int i = 0; i < Math.min(a.size(), b.size()); i++) if (!a.get(i).equals(b.get(i))) return a.get(i) < b.get(i);
        return a.size() < b.size();
    }
    static void p3414() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) {
                if (t % 4 == 0) { int l = ri(1, 1000000000 - 5); iv[i] = new int[]{l, Math.min(1000000000, l + ri(0, 400000000)), ri(1, 1000000000)}; }
                else { int l = ri(1, 20); iv[i] = new int[]{l, l + ri(0, 6), ri(1, t % 2 == 0 ? 3 : 10)}; }
            }
            long bestW = -1; List<Integer> best = null;
            for (int mask = 1; mask < 1 << n; mask++) {
                if (Integer.bitCount(mask) > 4) continue;
                List<Integer> ids = new ArrayList<>(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) ids.add(i);
                boolean ok = true; long w = 0;
                for (int x = 0; x < ids.size(); x++) { w += iv[ids.get(x)][2]; for (int y = x + 1; y < ids.size(); y++) { int[] p = iv[ids.get(x)], q = iv[ids.get(y)]; if (!(p[1] < q[0] || q[1] < p[0])) ok = false; } }
                if (ok && (w > bestW || (w == bestW && less3414(ids, best)))) { bestW = w; best = ids; }
            }
            List<List<Integer>> in = new ArrayList<>(); for (int[] r : iv) in.add(new ArrayList<>(Arrays.asList(r[0], r[1], r[2])));
            same(best, Layer5Problems.lc3414MaximumScoreOfNonOverlappingIntervals(in), iv);
        }
    }

    // 3429 Paint House IV: every colouring of the row, keeping those with different neighbours and different mirror houses
    static void p3429() {
        for (int t = 0; t < 300; t++) {
            int n = 2 * ri(1, 4);
            int[][] cost = grid(n, 3, 0, t % 3 == 0 ? 100000 : 5);
            long best = Long.MAX_VALUE; int[] col = new int[n];
            for (int code = 0; code < Math.pow(3, n); code++) {
                int x = code; for (int i = 0; i < n; i++) { col[i] = x % 3; x /= 3; }
                boolean ok = true;
                for (int i = 0; i + 1 < n; i++) if (col[i] == col[i + 1]) ok = false;
                for (int i = 0; i < n / 2; i++) if (col[i] == col[n - 1 - i]) ok = false;
                if (!ok) continue;
                long s = 0; for (int i = 0; i < n; i++) s += cost[i][col[i]];
                best = Math.min(best, s);
            }
            same(best, Layer5Problems.lc3429PaintHouseIV(n, copy(cost)), n, cost);
        }
    }

    // 3430 Maximum and Minimum Sums of at Most Size K Subarrays: every stretch of length up to k, with a running max and min
    static long ref3430(int[] a, int k) {
        long tot = 0;
        for (int i = 0; i < a.length; i++) { int mx = a[i], mn = a[i]; for (int j = i; j < a.length && j - i + 1 <= k; j++) { mx = Math.max(mx, a[j]); mn = Math.min(mn, a[j]); tot += (long) mx + mn; } }
        return tot;
    }
    static void p3430() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[] a = t % 3 == 0 ? ia(n, -1000000, 1000000) : ia(n, -3, 3);
            int k = ri(1, n);
            same(ref3430(a, k), Layer5Problems.lc3430MaximumAndMinimumSumsOfAtMostSizeKSubarrays(copy(a), k), a, k);
        }
        for (int t = 0; t < 4; t++) {
            int n = 3000; int[] a = t < 2 ? ia(n, 999000, 1000000) : ia(n, -1000000, 1000000);
            if (t == 3) { for (int i = 0; i < n; i++) a[i] = 1000000 - i; }
            int k = t % 2 == 0 ? n : ri(1, n);
            same(ref3430(a, k), Layer5Problems.lc3430MaximumAndMinimumSumsOfAtMostSizeKSubarrays(copy(a), k), "n=" + n, k);
        }
    }

    // ---- 44 problems, Layer5Problems.java lines 1475 to 2284

    // 3490 Count Beautiful Numbers: test every number's digit product against its digit sum, with prefix counts
    static boolean beau3490(long x) { long p = 1, s = 0; for (; x > 0; x /= 10) { p *= x % 10; s += x % 10; } return p % s == 0; }
    static long[] pre3490;
    static void p3490() {
        int N = 100000;
        pre3490 = new long[N + 1];
        for (int x = 1; x <= N; x++) pre3490[x] = pre3490[x - 1] + (beau3490(x) ? 1 : 0);
        for (int t = 0; t < 300; t++) {
            int l, r;
            if (t < 10) { l = ri(1, 12); r = ri(l, 25); }
            else { l = ri(1, N); r = ri(l, Math.min(N, l + (t % 2 == 0 ? 500 : N))); }
            same(pre3490[r] - pre3490[l - 1], Layer5Problems.lc3490CountBeautifulNumbers(l, r), l, r);
        }
        for (int t = 0; t < 12; t++) {
            int r = t < 4 ? 999_999_999 : ri(100_000_000, 999_999_999), l = Math.max(1, r - ri(0, 3000));
            long c = 0; for (long x = l; x <= r; x++) if (beau3490(x)) c++;
            same(c, Layer5Problems.lc3490CountBeautifulNumbers(l, r), l, r);
        }
    }

    // 3562 Maximum Profit from Trading Stocks with Discounts: try every set of buyers, price halved when the boss is in the set
    static void p3562() {
        for (int t = 0; t < 300; t++) {
            int n = t < 5 ? 1 : ri(1, 10);
            int[] present = ia(n, 1, 50), future = ia(n, 1, 50);
            int budget = t % 3 == 0 ? ri(1, 30) : ri(1, 160);
            int[] boss = new int[n]; boss[0] = -1;
            int[] order = new int[n]; order[0] = 0;
            int[] p = perm(n - 1);
            for (int i = 1; i < n; i++) order[i] = p[i - 1] + 1;
            int[][] hier = new int[n - 1][];
            for (int i = 1; i < n; i++) { int b = order[ri(0, i - 1)]; boss[order[i]] = b; hier[i - 1] = new int[]{b + 1, order[i] + 1}; }
            long best = 0;
            for (int m = 0; m < (1 << n); m++) {
                long cost = 0, prof = 0;
                for (int v = 0; v < n; v++) if ((m >> v & 1) == 1) {
                    int c = boss[v] >= 0 && (m >> boss[v] & 1) == 1 ? present[v] / 2 : present[v];
                    cost += c; prof += future[v] - c;
                }
                if (cost <= budget) best = Math.max(best, prof);
            }
            same(best, Layer5Problems.lc3562MaximumProfitFromTradingStocksWithDiscounts(n, copy(present), copy(future), copy(hier), budget), n, present, future, hier, budget);
        }
    }

    // 3753 Total Waviness of Numbers in Range II: count peaks and valleys of every number's digits, with prefix sums
    static long wav3753(long x) {
        String s = Long.toString(x); long c = 0;
        for (int i = 1; i + 1 < s.length(); i++) { char a = s.charAt(i - 1), b = s.charAt(i), d = s.charAt(i + 1); if ((b > a && b > d) || (b < a && b < d)) c++; }
        return c;
    }
    static void p3753() {
        int N = 200000;
        long[] pre = new long[N + 1];
        for (int x = 1; x <= N; x++) pre[x] = pre[x - 1] + wav3753(x);
        for (int t = 0; t < 300; t++) {
            int a, b;
            if (t < 10) { a = ri(1, 150); b = ri(a, 200); }
            else { a = ri(1, N); b = ri(a, Math.min(N, a + (t % 2 == 0 ? 1000 : N))); }
            same(pre[b] - pre[a - 1], Layer5Problems.lc3753TotalWavinessOfNumbersInRangeII(a, b), a, b);
        }
        for (int t = 0; t < 30; t++) {
            long b = t < 3 ? 1_000_000_000_000_000L : rl(1_000_000L, 1_000_000_000_000_000L), a = Math.max(1, b - rl(0, 2000));
            long c = 0; for (long x = a; x <= b; x++) c += wav3753(x);
            same(c, Layer5Problems.lc3753TotalWavinessOfNumbersInRangeII(a, b), a, b);
        }
    }

    // 3791 Number of Balanced Integers in a Range: test each number's alternating digit sum directly, with prefix counts
    static boolean bal3791(long x) {
        String s = Long.toString(x); if (s.length() < 2) return false;
        int a = 0; for (int i = 0; i < s.length(); i++) a += (i % 2 == 0 ? 1 : -1) * (s.charAt(i) - '0');
        return a == 0;
    }
    static void p3791() {
        int N = 200000;
        long[] pre = new long[N + 1];
        for (int x = 1; x <= N; x++) pre[x] = pre[x - 1] + (bal3791(x) ? 1 : 0);
        for (int t = 0; t < 300; t++) {
            int a, b;
            if (t < 10) { a = ri(1, 30); b = ri(a, 150); }
            else { a = ri(1, N); b = ri(a, Math.min(N, a + (t % 2 == 0 ? 1000 : N))); }
            same(pre[b] - pre[a - 1], Layer5Problems.lc3791NumberOfBalancedIntegersInARange(a, b), a, b);
        }
        for (int t = 0; t < 30; t++) {
            long b = t < 3 ? 1_000_000_000_000_000L : rl(1_000_000L, 1_000_000_000_000_000L), a = Math.max(1, b - rl(0, 2000));
            long c = 0; for (long x = a; x <= b; x++) if (bal3791(x)) c++;
            same(c, Layer5Problems.lc3791NumberOfBalancedIntegersInARange(a, b), a, b);
        }
    }

    // 30 Substring with Concatenation of All Words: at every start cut the window into word-sized pieces and compare sorted lists
    static void p30() {
        for (int t = 0; t < 400; t++) {
            int w = ri(1, 3), m = ri(1, 4);
            String alpha = t % 2 == 0 ? "ab" : "abc";
            String[] words = new String[m];
            for (int i = 0; i < m; i++) words[i] = rs(w, alpha);
            StringBuilder sb = new StringBuilder(rs(0, 6, alpha));
            if (rb()) { List<String> l = new ArrayList<>(Arrays.asList(words)); Collections.shuffle(l, rnd); for (String x : l) sb.append(x); }
            sb.append(rs(0, 20, alpha));
            String s = sb.toString();
            List<String> want = new ArrayList<>(Arrays.asList(words)); Collections.sort(want);
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i + m * w <= s.length(); i++) {
                List<String> got = new ArrayList<>(); for (int j = 0; j < m; j++) got.add(s.substring(i + j * w, i + (j + 1) * w));
                Collections.sort(got); if (got.equals(want)) exp.add(i);
            }
            List<Integer> got = Layer5Problems.lc30SubstringWithConcatenationOfAllWords(s, copy(words));
            same(exp, got == null ? null : sorted(got), s, words);
        }
    }

    // 368 Largest Divisible Subset: the best size over every subset, then the answer must be such a subset of that size
    static void p368() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] a = distinct(n, 1, t % 3 == 0 ? 2000 : 64);
            if (t % 7 == 0) a = new int[]{ri(1, 2000)};
            n = a.length;
            int best = 0;
            for (int m = 1; m < (1 << n); m++) {
                boolean ok = true;
                for (int i = 0; i < n && ok; i++) for (int j = 0; j < n && ok; j++) if ((m >> i & 1) == 1 && (m >> j & 1) == 1 && a[i] % a[j] != 0 && a[j] % a[i] != 0) ok = false;
                if (ok) best = Math.max(best, Integer.bitCount(m));
            }
            List<Integer> got = Layer5Problems.lc368LargestDivisibleSubset(copy(a));
            boolean ok = got != null && got.size() == best && new HashSet<>(got).size() == got.size() && list(a).containsAll(got);
            if (ok) for (int x : got) for (int y : got) if (x % y != 0 && y % x != 0) ok = false;
            check(ok, "input", a, "best size", best, "got", got);
        }
    }

    // 446 Arithmetic Slices II - Subsequence: check every subset of three or more places for equal steps
    static void p446() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] a = t % 5 == 0 ? new int[n] : t % 5 == 1 ? ia(n, 0, 1) : ia(n, -4, 4);
            if (t % 5 == 0) for (int i = 0; i < n; i++) a[i] = rb() ? rnd.nextInt() : rb() ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            long c = 0;
            for (int m = 0; m < (1 << n); m++) {
                if (Integer.bitCount(m) < 3) continue;
                List<Long> v = new ArrayList<>(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) v.add((long) a[i]);
                boolean ok = true; for (int i = 2; i < v.size(); i++) if (v.get(i) - v.get(i - 1) != v.get(1) - v.get(0)) ok = false;
                if (ok) c++;
            }
            same(c, Layer5Problems.lc446ArithmeticSlicesIISubsequence(copy(a)), a);
        }
    }

    // 525 Contiguous Array: count zeros and ones of every stretch
    static void p525() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 30), 0, 1);
            int best = 0;
            for (int i = 0; i < a.length; i++) { int b = 0; for (int j = i; j < a.length; j++) { b += a[j] == 1 ? 1 : -1; if (b == 0) best = Math.max(best, j - i + 1); } }
            same(best, Layer5Problems.lc525ContiguousArray(copy(a)), a);
        }
    }

    // 753 Cracking the Safe: the answer must have length k^n + n - 1, use digits below k and hold every code
    static void p753() {
        for (int n = 1; n <= 4; n++) for (int k = 1; k <= 10; k++) {
            int total = 1; for (int i = 0; i < n; i++) total *= k;
            if (total > 4096) continue;
            String s = Layer5Problems.lc753CrackingTheSafe(n, k);
            boolean ok = s != null && s.length() == total + n - 1;
            if (ok) for (char ch : s.toCharArray()) if (ch < '0' || ch >= '0' + k) ok = false;
            if (ok) { Set<String> seen = new HashSet<>(); for (int i = 0; i + n <= s.length(); i++) seen.add(s.substring(i, i + n)); ok = seen.size() == total; }
            check(ok, "n", n, "k", k, "got", s);
        }
    }

    // 837 New 21 Game: the chance from each score as the average over the next draw, computed top-down
    static double ref837(int x, int n, int k, int m, Double[] memo) {
        if (x >= k) return x <= n ? 1.0 : 0.0;
        if (memo[x] != null) return memo[x];
        double s = 0; for (int d = 1; d <= m; d++) s += ref837(x + d, n, k, m, memo);
        return memo[x] = s / m;
    }
    static void p837() {
        for (int t = 0; t < 400; t++) {
            int k = t < 5 ? 0 : ri(0, 60), n = ri(k, k + 70), m = ri(1, t % 4 == 0 ? 120 : 20);
            if (t % 9 == 0) { k = ri(1, 30); n = k; }
            same(ref837(0, n, k, m, new Double[k + 1]), Layer5Problems.lc837New21Game(n, k, m), n, k, m);
        }
    }

    // 873 Length of Longest Fibonacci Subsequence: from every first pair follow the sums through a set
    static void p873() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 18);
            int[] a = sorted(distinct(n, 1, t % 3 == 0 ? 200 : 40));
            if (t % 10 == 0) { a = new int[n]; a[0] = ri(1, 3); a[1] = a[0] + ri(1, 3); for (int i = 2; i < n; i++) a[i] = a[i - 1] + a[i - 2]; }
            Set<Integer> have = new HashSet<>(list(a));
            int best = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
                long x = a[i], y = a[j]; int len = 2;
                while (have.contains((int) (x + y)) && x + y <= Integer.MAX_VALUE) { long z = x + y; x = y; y = z; len++; }
                if (len >= 3) best = Math.max(best, len);
            }
            same(best, Layer5Problems.lc873LengthOfLongestFibonacciSubsequence(copy(a)), a);
        }
    }

    // 1027 Longest Arithmetic Sequence: from every first pair, extend greedily to the next match of the step
    static void p1027() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 30), 0, t % 3 == 0 ? 500 : 8);
            int n = a.length, best = 2;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
                int d = a[j] - a[i], last = a[j], len = 2;
                for (int q = j + 1; q < n; q++) if (a[q] - last == d) { last = a[q]; len++; }
                best = Math.max(best, len);
            }
            same(best, Layer5Problems.lc1027LongestArithmeticSubsequence(copy(a)), a);
        }
    }

    // 1171 Remove Zero Sum Consecutive Nodes from Linked List: every list reachable by deleting zero-sum runs; the answer must be one with none left
    static void p1171() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 9), t % 2 == 0 ? -3 : -6, t % 2 == 0 ? 3 : 6);
            Set<List<Integer>> seen = new HashSet<>(), finals = new HashSet<>();
            Deque<List<Integer>> q = new ArrayDeque<>(); q.add(list(a)); seen.add(list(a));
            while (!q.isEmpty()) {
                List<Integer> cur = q.poll(); boolean any = false;
                for (int i = 0; i < cur.size(); i++) { int s = 0; for (int j = i; j < cur.size(); j++) { s += cur.get(j); if (s == 0) {
                    any = true; List<Integer> nx = new ArrayList<>(cur.subList(0, i)); nx.addAll(cur.subList(j + 1, cur.size()));
                    if (seen.add(nx)) q.add(nx); } } }
                if (!any) finals.add(cur);
            }
            List<Integer> got = list(vals(Layer5Problems.lc1171RemoveZeroSumConsecutiveNodesFromLinkedList(node(copy(a)))));
            check(finals.contains(got), "input", a, "allowed", finals, "got", got);
        }
    }

    // 1306 Jump Game III: breadth-first search over both jumps
    static void p1306() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20);
            int[] a = ia(n, 0, n); if (t % 4 == 0) for (int i = 0; i < n; i++) if (a[i] == 0) a[i] = 1;
            int st = ri(0, n - 1);
            boolean[] vis = new boolean[n]; Deque<Integer> q = new ArrayDeque<>(); q.add(st); vis[st] = true; boolean found = false;
            while (!q.isEmpty()) { int v = q.poll(); if (a[v] == 0) found = true; for (int w : new int[]{v - a[v], v + a[v]}) if (w >= 0 && w < n && !vis[w]) { vis[w] = true; q.add(w); } }
            same(found, Layer5Problems.lc1306JumpGameIII(copy(a), st), a, st);
        }
    }

    // 1348 Tweet Counts Per Frequency: walk the chunks one by one and count the matching tweets in each
    static void p1348() {
        String[] freqs = {"minute", "hour", "day"};
        for (int t = 0; t < 400; t++) {
            int m = ri(0, 20), span = t % 3 == 0 ? 300 : 200000;
            String[][] tw = new String[m][];
            for (int i = 0; i < m; i++) tw[i] = new String[]{rs(1, "ab"), String.valueOf(ri(0, span))};
            String f = freqs[ri(0, 2)]; int size = f.equals("minute") ? 60 : f.equals("hour") ? 3600 : 86400;
            int start = ri(0, span), end = Math.min(start + ri(0, 10000), span + 100);
            String name = rs(1, "ab");
            List<Integer> exp = new ArrayList<>();
            for (long lo = start; lo <= end; lo += size) {
                long hi = Math.min(lo + size - 1, end); int c = 0;
                for (String[] x : tw) { int tm = Integer.parseInt(x[1]); if (x[0].equals(name) && tm >= lo && tm <= hi) c++; }
                exp.add(c);
            }
            String[][] tc = new String[m][]; for (int i = 0; i < m; i++) tc[i] = tw[i].clone();
            same(exp, Layer5Problems.lc1348TweetCountsPerFrequency(tc, f, name, start, end), tw, f, name, start, end);
        }
    }

    // 1483 Kth Ancestor of a Tree Node: walk up the parent array k times
    static void p1483() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 40);
            int[] lab = perm(n); int z = 0; for (int i = 0; i < n; i++) if (lab[i] == 0) z = i; int tmp = lab[0]; lab[0] = lab[z]; lab[z] = tmp;
            int[] par = new int[n]; par[0] = -1;
            for (int i = 1; i < n; i++) par[lab[i]] = lab[ri(0, i - 1)];
            int[][] qs = new int[ri(1, 10)][];
            for (int i = 0; i < qs.length; i++) qs[i] = new int[]{ri(0, n - 1), ri(1, n)};
            int[] exp = new int[qs.length];
            for (int i = 0; i < qs.length; i++) { int v = qs[i][0]; for (int s = 0; s < qs[i][1] && v >= 0; s++) v = par[v]; exp[i] = v; }
            same(exp, Layer5Problems.lc1483KthAncestorOfATreeNode(n, copy(par), copy(qs)), n, par, qs);
        }
    }

    // 1542 Find Longest Awesome Substring: count digits of every stretch, at most one odd count
    static void p1542() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 30), t % 3 == 0 ? "0123456789" : "123");
            int best = 0;
            for (int i = 0; i < s.length(); i++) { int[] c = new int[10]; for (int j = i; j < s.length(); j++) { c[s.charAt(j) - '0']++; int odd = 0; for (int x : c) odd += x % 2; if (odd <= 1) best = Math.max(best, j - i + 1); } }
            same(best, Layer5Problems.lc1542FindLongestAwesomeSubstring(s), s);
        }
    }

    // 1559 Detect Cycles in 2D Grid: union-find over same-letter neighbours; an edge inside one set closes a loop
    static int find1559(int[] p, int x) { while (p[x] != x) x = p[x] = p[p[x]]; return x; }
    static void p1559() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 6), c = ri(1, 6);
            char[][] g = cgrid(r, c, t % 3 == 0 ? "a" : t % 3 == 1 ? "ab" : "abc");
            int[] p = new int[r * c]; for (int i = 0; i < p.length; i++) p[i] = i;
            boolean cyc = false;
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                if (j + 1 < c && g[i][j] == g[i][j + 1]) { int x = find1559(p, i * c + j), y = find1559(p, i * c + j + 1); if (x == y) cyc = true; else p[x] = y; }
                if (i + 1 < r && g[i][j] == g[i + 1][j]) { int x = find1559(p, i * c + j), y = find1559(p, (i + 1) * c + j); if (x == y) cyc = true; else p[x] = y; }
            }
            same(cyc, Layer5Problems.lc1559DetectCyclesIn2DGrid(copy(g)), g);
        }
    }

    // 1673 Find the Most Competitive Subsequence: the smallest of all k-subsets in order, compared one by one
    static void p1673() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12), k = ri(1, n);
            int[] a = ia(n, 0, t % 2 == 0 ? 4 : 1_000_000_000);
            int[] best = null;
            for (int m = 0; m < (1 << n); m++) {
                if (Integer.bitCount(m) != k) continue;
                int[] s = new int[k]; int q = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) s[q++] = a[i];
                if (best == null || Arrays.compare(s, best) < 0) best = s;
            }
            same(best, Layer5Problems.lc1673FindTheMostCompetitiveSubsequence(copy(a), k), a, k);
        }
    }

    // 1695 Maximum Erasure Value: sum every stretch with no repeated value
    static void p1695() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 30), 1, t % 3 == 0 ? 10000 : 8);
            long best = 0;
            for (int i = 0; i < a.length; i++) { Set<Integer> s = new HashSet<>(); long sum = 0; for (int j = i; j < a.length && s.add(a[j]); j++) { sum += a[j]; best = Math.max(best, sum); } }
            same(best, Layer5Problems.lc1695MaximumErasureValue(copy(a)), a);
        }
    }

    // 1745 Palindrome Partitioning IV: try every pair of cuts and test the three pieces directly
    static boolean pal1745(String s) { return new StringBuilder(s).reverse().toString().equals(s); }
    static void p1745() {
        for (int t = 0; t < 400; t++) {
            String s = t % 4 == 0 ? rs(ri(1, 4), "ab") + rs(ri(1, 4), "ab") : rs(ri(3, 20), t % 2 == 0 ? "ab" : "abc");
            if (s.length() < 3) s = s + "aaa".substring(s.length());
            if (t % 5 == 0) { String x = rs(ri(1, 4), "ab"); String y = rs(ri(1, 3), "ab"); s = x + new StringBuilder(x).reverse() + "c" + y + new StringBuilder(y).reverse() + rs(1, "ab"); }
            boolean exp = false;
            for (int i = 1; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) if (pal1745(s.substring(0, i)) && pal1745(s.substring(i, j)) && pal1745(s.substring(j))) exp = true;
            same(exp, Layer5Problems.lc1745PalindromePartitioningIV(s), s);
        }
    }

    // 1793 Maximum Score of a Good Subarray: every stretch holding k, its minimum times its length
    static void p1793() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25); int[] a = ia(n, 1, t % 3 == 0 ? 20000 : 6); int k = ri(0, n - 1);
            long best = 0;
            for (int i = 0; i <= k; i++) for (int j = k; j < n; j++) { int mn = Integer.MAX_VALUE; for (int q = i; q <= j; q++) mn = Math.min(mn, a[q]); best = Math.max(best, (long) mn * (j - i + 1)); }
            same(best, Layer5Problems.lc1793MaximumScoreOfAGoodSubarray(copy(a), k), a, k);
        }
    }

    // 1856 Maximum Subarray Min-Product: every stretch, its minimum times its sum, the best taken modulo 1e9+7
    static void p1856() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 30), 1, t % 3 == 0 ? 10_000_000 : 6);
            if (t % 7 == 0) Arrays.fill(a, 10_000_000);
            long best = 0;
            for (int i = 0; i < a.length; i++) { long mn = Long.MAX_VALUE, s = 0; for (int j = i; j < a.length; j++) { mn = Math.min(mn, a[j]); s += a[j]; best = Math.max(best, mn * s); } }
            same(best % 1_000_000_007L, Layer5Problems.lc1856MaximumSubarrayMinProduct(copy(a)), a);
        }
    }

    // 1896 Minimum Cost to Change the Final Value of Expression: try every set of changed symbols, smallest first, evaluating left to right
    static int ev1896(char[] e, int[] at) {
        int v = op1896(e, at);
        while (at[0] < e.length && e[at[0]] != ')') { char o = e[at[0]++]; int w = op1896(e, at); v = o == '&' ? (v & w) : (v | w); }
        return v;
    }
    static int op1896(char[] e, int[] at) { char c = e[at[0]++]; if (c == '(') { int v = ev1896(e, at); at[0]++; return v; } return c - '0'; }
    static String gen1896(int depth) {
        int parts = ri(1, depth <= 0 ? 2 : 3); StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts; i++) {
            if (i > 0) sb.append(rb() ? '&' : '|');
            if (depth > 0 && ri(0, 3) == 0) sb.append('(').append(gen1896(depth - 1)).append(')'); else sb.append(rb() ? '1' : '0');
        }
        return sb.toString();
    }
    static void p1896() {
        String[] fixed = {"1", "0", "1&0", "1|0", "(0&0)&(0&0&0)", "(0|(1|0&1))", "1&(0|1)", "0|0|0|0"};
        int cases = 0;
        for (int t = 0; t < 300 + fixed.length; t++) {
            String s = t < fixed.length ? fixed[t] : gen1896(ri(0, 3));
            char[] e = s.toCharArray();
            List<Integer> pos = new ArrayList<>(); for (int i = 0; i < e.length; i++) if (e[i] != '(' && e[i] != ')') pos.add(i);
            if (pos.size() > 15) continue;
            int base = ev1896(e, new int[]{0}), best = Integer.MAX_VALUE;
            for (int m = 1; m < (1 << pos.size()); m++) {
                if (Integer.bitCount(m) >= best) continue;
                char[] f = e.clone();
                for (int i = 0; i < pos.size(); i++) if ((m >> i & 1) == 1) { int p = pos.get(i); f[p] = f[p] == '0' ? '1' : f[p] == '1' ? '0' : f[p] == '&' ? '|' : '&'; }
                if (ev1896(f, new int[]{0}) != base) best = Integer.bitCount(m);
            }
            cases++;
            same(best, Layer5Problems.lc1896MinimumCostToChangeTheFinalValueOfExpression(s), s);
        }
        check(cases >= 250, "too few cases", cases);
    }

    // 1911 Maximum Alternating Subsequence Sum: every non-empty subsequence, plus at even places and minus at odd
    static void p1911() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(ri(1, 13), 1, t % 3 == 0 ? 100000 : 9);
            long best = Long.MIN_VALUE;
            for (int m = 1; m < (1 << a.length); m++) { long s = 0; int q = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += (q++ % 2 == 0 ? a[i] : -a[i]); best = Math.max(best, s); }
            same(best, Layer5Problems.lc1911MaximumAlternatingSubsequenceSum(copy(a)), a);
        }
    }

    // 1915 Number of Wonderful Substrings: count letters of every stretch, at most one odd count
    static void p1915() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 30), t % 2 == 0 ? "abcdefghij" : "ab");
            long c = 0;
            for (int i = 0; i < s.length(); i++) { int[] f = new int[10]; for (int j = i; j < s.length(); j++) { f[s.charAt(j) - 'a']++; int odd = 0; for (int x : f) odd += x % 2; if (odd <= 1) c++; } }
            same(c, Layer5Problems.lc1915NumberOfWonderfulSubstrings(s), s);
        }
    }

    // 2008 Maximum Earnings From Taxi: a table over road points, best earning on arriving at each point
    static void p2008() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 40), m = ri(1, 15);
            int[][] rides = new int[m][];
            for (int i = 0; i < m; i++) { int a = ri(1, n - 1), b = ri(a + 1, n); rides[i] = new int[]{a, b, ri(1, t % 3 == 0 ? 100000 : 5)}; }
            long[] best = new long[n + 1];
            for (int p = 2; p <= n; p++) { best[p] = best[p - 1]; for (int[] r : rides) if (r[1] == p) best[p] = Math.max(best[p], best[r[0]] + r[1] - r[0] + r[2]); }
            same(best[n], Layer5Problems.lc2008MaximumEarningsFromTaxi(n, copy(rides)), n, rides);
        }
    }

    // 2115 Find All Possible Recipes from Given Supplies: mark recipes made again and again until nothing changes
    static void p2115() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 7), sCount = ri(0, 5);
            String[] recipes = new String[r]; for (int i = 0; i < r; i++) recipes[i] = "r" + i;
            List<String> pool = new ArrayList<>(); for (String x : recipes) pool.add(x); for (int i = 0; i < 6; i++) pool.add("s" + i);
            List<List<String>> ing = new ArrayList<>();
            for (int i = 0; i < r; i++) {
                List<String> p = new ArrayList<>(pool); p.remove("r" + i); Collections.shuffle(p, rnd);
                ing.add(new ArrayList<>(p.subList(0, ri(1, 3))));
            }
            List<String> sp = new ArrayList<>(); for (int i = 0; i < 6; i++) sp.add("s" + i); Collections.shuffle(sp, rnd);
            String[] supplies = sp.subList(0, sCount).toArray(new String[0]);
            Set<String> have = new HashSet<>(Arrays.asList(supplies));
            boolean changed = true;
            while (changed) { changed = false; for (int i = 0; i < r; i++) if (!have.contains(recipes[i]) && have.containsAll(ing.get(i))) { have.add(recipes[i]); changed = true; } }
            List<String> exp = new ArrayList<>(); for (String x : recipes) if (have.contains(x)) exp.add(x);
            List<List<String>> ic = new ArrayList<>(); for (List<String> l : ing) ic.add(new ArrayList<>(l));
            List<String> got = Layer5Problems.lc2115FindAllPossibleRecipesFromGivenSupplies(copy(recipes), ic, copy(supplies));
            same(sorted(exp), got == null ? null : sorted(got), recipes, ing, supplies);
        }
    }

    // 2188 Minimum Time to Finish the Race: every stint length on every tyre summed directly, then a table over laps
    static void p2188() {
        for (int t = 0; t < 300; t++) {
            boolean big = t % 4 == 0;
            int[][] tires = new int[ri(1, 4)][];
            for (int i = 0; i < tires.length; i++) tires[i] = new int[]{ri(1, big ? 100000 : 10), ri(1, big ? 100000 : 4)};
            int change = ri(1, big ? 100000 : 20), laps = big ? ri(1, 1000) : ri(1, 30);
            long cap = 1L << 60;
            long[] stint = new long[laps + 1]; Arrays.fill(stint, cap);
            for (int[] tr : tires) { long lap = tr[0], s = 0; for (int j = 1; j <= laps; j++) { s += lap; if (s >= cap) break; stint[j] = Math.min(stint[j], s); if (lap > cap / tr[1]) lap = cap; else lap *= tr[1]; } }
            long[] best = new long[laps + 1]; Arrays.fill(best, cap); best[0] = 0;
            for (int i = 1; i <= laps; i++) for (int j = 1; j <= i; j++) if (stint[j] < cap && best[i - j] < cap) best[i] = Math.min(best[i], best[i - j] + stint[j] + (i - j > 0 ? change : 0));
            same(best[laps], Layer5Problems.lc2188MinimumTimeToFinishTheRace(copy(tires), change, laps), tires, change, laps);
        }
    }

    // 2302 Count Subarrays With Score Less Than K: score every stretch directly
    static void p2302() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 30), 1, t % 3 == 0 ? 100000 : 10);
            long k = t % 3 == 0 ? rl(1, 1_000_000_000_000_000L) : t % 3 == 1 ? rl(1, 3_000_000L) : rl(1, 300);
            long c = 0;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s * (j - i + 1) < k) c++; } }
            same(c, Layer5Problems.lc2302CountSubarraysWithScoreLessThanK(copy(a), k), a, k);
        }
    }

    // 2334 Subarray With Elements Greater Than Varying Threshold: the answer must be -1 exactly when no stretch works, else a length some stretch of it works for
    static boolean fits2334(int[] a, int th, int len) {
        for (int i = 0; i + len <= a.length; i++) { boolean ok = true; for (int j = i; j < i + len; j++) if ((long) a[j] * len <= th) { ok = false; break; } if (ok) return true; }
        return false;
    }
    static void p2334() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 25), 1, t % 3 == 0 ? 1_000_000_000 : 20);
            int th = t % 3 == 0 ? ri(1, 1_000_000_000) : ri(1, 120);
            boolean any = false; for (int len = 1; len <= a.length; len++) if (fits2334(a, th, len)) any = true;
            int got = Layer5Problems.lc2334SubarrayWithElementsGreaterThanVaryingThreshold(copy(a), th);
            check(any ? got >= 1 && got <= a.length && fits2334(a, th, got) : got == -1, "input", a, th, "some length works", any, "got", got);
        }
    }

    // 2359 Find Closest Node to Given Two Nodes: walk each start along its single out-edge to get the distances, then scan
    static void p2359() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 15);
            int[] e = new int[n];
            for (int i = 0; i < n; i++) { if (ri(0, 4) == 0) e[i] = -1; else { int w = ri(0, n - 2); e[i] = w >= i ? w + 1 : w; } }
            int a = ri(0, n - 1), b = t % 5 == 0 ? a : ri(0, n - 1);
            int[] d1 = new int[n], d2 = new int[n]; Arrays.fill(d1, -1); Arrays.fill(d2, -1);
            for (int v = a, d = 0; v >= 0 && d1[v] < 0; v = e[v], d++) d1[v] = d;
            for (int v = b, d = 0; v >= 0 && d2[v] < 0; v = e[v], d++) d2[v] = d;
            int best = -1;
            for (int v = 0; v < n; v++) if (d1[v] >= 0 && d2[v] >= 0 && (best < 0 || Math.max(d1[v], d2[v]) < Math.max(d1[best], d2[best]))) best = v;
            same(best, Layer5Problems.lc2359FindClosestNodeToGivenTwoNodes(copy(e), a, b), e, a, b);
        }
    }

    // 2369 Check if There is a Valid Partition For The Array: plain recursion over the first piece
    static boolean ref2369(int[] a, int i) {
        if (i == a.length) return true;
        if (i + 2 <= a.length && a[i] == a[i + 1] && ref2369(a, i + 2)) return true;
        return i + 3 <= a.length && ((a[i] == a[i + 1] && a[i + 1] == a[i + 2]) || (a[i + 1] == a[i] + 1 && a[i + 2] == a[i] + 2)) && ref2369(a, i + 3);
    }
    static void p2369() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 20), 1, t % 2 == 0 ? 3 : 6);
            if (t % 4 == 0) { List<Integer> l = new ArrayList<>(); while (l.size() < 14) { int x = ri(1, 1_000_000); int k = ri(0, 2); if (k == 0) { l.add(x); l.add(x); } else if (k == 1) { l.add(x); l.add(x); l.add(x); } else { l.add(x); l.add(x + 1); l.add(x + 2); } } if (rb()) l.set(ri(0, l.size() - 1), ri(1, 3)); a = arr(l); }
            same(ref2369(a, 0), Layer5Problems.lc2369CheckIfThereIsAValidPartitionForTheArray(copy(a)), a);
        }
    }

    // 2385 Amount of Time for Binary Tree to Be Infected: farthest node from start, by a walk with a parent map
    static void par2385(Layer2.TreeNode t, Layer2.TreeNode p, Map<Layer2.TreeNode, Layer2.TreeNode> par) { if (t == null) return; par.put(t, p); par2385(t.left, t, par); par2385(t.right, t, par); }
    static void p2385() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            Layer2.TreeNode root = rtree(n, 0, 0);
            int[] vals = distinct(n, 1, 100000);
            List<Layer2.TreeNode> all = new ArrayList<>(); Deque<Layer2.TreeNode> st = new ArrayDeque<>(); st.push(root);
            while (!st.isEmpty()) { Layer2.TreeNode x = st.pop(); all.add(x); if (x.left != null) st.push(x.left); if (x.right != null) st.push(x.right); }
            for (int i = 0; i < n; i++) all.get(i).val = vals[i];
            Layer2.TreeNode s = all.get(ri(0, n - 1));
            Map<Layer2.TreeNode, Layer2.TreeNode> par = new HashMap<>(); par2385(root, null, par);
            Map<Layer2.TreeNode, Integer> dist = new HashMap<>(); Deque<Layer2.TreeNode> q = new ArrayDeque<>(); q.add(s); dist.put(s, 0); int far = 0;
            while (!q.isEmpty()) { Layer2.TreeNode x = q.poll(); far = Math.max(far, dist.get(x)); for (Layer2.TreeNode y : new Layer2.TreeNode[]{x.left, x.right, par.get(x)}) if (y != null && !dist.containsKey(y)) { dist.put(y, dist.get(x) + 1); q.add(y); } }
            same(far, Layer5Problems.lc2385AmountOfTimeForBinaryTreeToBeInfected(copyTree(root), s.val), levels(root), s.val);
        }
    }

    // 2392 Build a Matrix With Conditions: possible exactly when both order lists have no loop (peeling free nodes); a grid answer must hold every condition
    static boolean acyclic2392(int k, int[][] c) {
        boolean[] gone = new boolean[k + 1]; int left = k; boolean progress = true;
        while (progress) { progress = false; for (int v = 1; v <= k; v++) if (!gone[v]) { boolean free = true; for (int[] p : c) if (p[1] == v && !gone[p[0]]) free = false; if (free) { gone[v] = true; left--; progress = true; } } }
        return left == 0;
    }
    static void p2392() {
        for (int t = 0; t < 400; t++) {
            int k = ri(2, 7);
            int[][] rc = new int[ri(1, t % 2 == 0 ? 4 : 10)][], cc = new int[ri(1, t % 2 == 0 ? 4 : 10)][];
            for (int[][] c : new int[][][]{rc, cc}) for (int i = 0; i < c.length; i++) { int a = ri(1, k), b = ri(1, k - 1); if (b >= a) b++; c[i] = new int[]{a, b}; }
            boolean possible = acyclic2392(k, rc) && acyclic2392(k, cc);
            int[][] g = Layer5Problems.lc2392BuildAMatrixWithConditions(k, copy(rc), copy(cc));
            boolean ok;
            if (!possible) ok = g != null && g.length == 0;
            else {
                ok = g != null && g.length == k;
                int[] r = new int[k + 1], c = new int[k + 1]; int count = 0;
                for (int i = 0; ok && i < k; i++) { if (g[i].length != k) { ok = false; break; } for (int j = 0; j < k; j++) if (g[i][j] != 0) { int v = g[i][j]; if (v < 1 || v > k || r[v] != 0) ok = false; else { r[v] = i + 1; c[v] = j + 1; count++; } } }
                ok = ok && count == k;
                if (ok) { for (int[] p : rc) if (r[p[0]] >= r[p[1]]) ok = false; for (int[] p : cc) if (c[p[0]] >= c[p[1]]) ok = false; }
            }
            check(ok, "k", k, "rows", rc, "cols", cc, "possible", possible, "got", g);
        }
    }

    // 2488 Count Subarrays With Median K: sort every stretch and read its left middle
    static void p2488() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20); int[] a = perm(n); for (int i = 0; i < n; i++) a[i]++; int k = ri(1, n);
            int c = 0;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) { int[] s = Arrays.copyOfRange(a, i, j + 1); Arrays.sort(s); if (s[(s.length - 1) / 2] == k) c++; }
            same(c, Layer5Problems.lc2488CountSubarraysWithMedianK(copy(a), k), a, k);
        }
    }

    // 2501 Longest Square Streak in an Array: over sorted distinct values, a streak length per value from its exact square root
    static void p2501() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(2, 20), 2, t % 3 == 0 ? 100000 : 300);
            if (t % 2 == 0) { int x = ri(2, 4); for (int i = 0; i < a.length; i++) if (rb()) { a[i] = x; if ((long) x * x <= 100000) x *= x; } }
            int[] s = sorted(a);
            Map<Long, Integer> len = new HashMap<>(); int best = 0;
            for (int v : s) { long r = (long) Math.sqrt(v); while (r * r > v) r--; while ((r + 1) * (r + 1) <= v) r++; int l = r * r == v && len.containsKey(r) ? len.get(r) + 1 : 1; len.put((long) v, l); best = Math.max(best, l); }
            same(best >= 2 ? best : -1, Layer5Problems.lc2501LongestSquareStreakInAnArray(copy(a)), a);
        }
    }

    // 2569 Handling Sum Queries After Update: plain arrays, every flip and add done element by element
    static void p2569() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20);
            int[] a = ia(n, 0, 1), b = ia(n, 0, t % 3 == 0 ? 1_000_000_000 : 9);
            int[][] qs = new int[ri(1, 30)][];
            for (int i = 0; i < qs.length; i++) { int ty = ri(1, 3); if (ty == 1) { int l = ri(0, n - 1); qs[i] = new int[]{1, l, ri(l, n - 1)}; } else if (ty == 2) qs[i] = new int[]{2, ri(1, t % 3 == 0 ? 1_000_000 : 5), 0}; else qs[i] = new int[]{3, 0, 0}; }
            int[] x = a.clone(); long[] y = new long[n]; for (int i = 0; i < n; i++) y[i] = b[i];
            List<Long> exp = new ArrayList<>();
            for (int[] q : qs) {
                if (q[0] == 1) for (int i = q[1]; i <= q[2]; i++) x[i] ^= 1;
                else if (q[0] == 2) for (int i = 0; i < n; i++) y[i] += (long) q[1] * x[i];
                else { long s = 0; for (long v : y) s += v; exp.add(s); }
            }
            same(exp, Layer5Problems.lc2569HandlingSumQueriesAfterUpdate(copy(a), copy(b), copy(qs)), a, b, qs);
        }
    }

    // 2581 Count Number of Possible Root Nodes: root the tree at every node in turn and count the right guesses
    static void p2581() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12);
            int[][] e = treeEdges(n); int[] lab = perm(n);
            for (int[] x : e) { x[0] = lab[x[0]]; x[1] = lab[x[1]]; if (rb()) { int s = x[0]; x[0] = x[1]; x[1] = s; } }
            List<int[]> gl = new ArrayList<>();
            for (int[] x : e) { int c = ri(0, 3); if (c == 1 || c == 3) gl.add(new int[]{x[0], x[1]}); if (c == 2 || c == 3) gl.add(new int[]{x[1], x[0]}); }
            if (gl.isEmpty()) gl.add(new int[]{e[0][0], e[0][1]});
            Collections.shuffle(gl, rnd);
            int[][] g = gl.toArray(new int[0][]);
            int k = ri(0, g.length);
            int count = 0;
            for (int root = 0; root < n; root++) {
                int[] par = new int[n]; Arrays.fill(par, -2); par[root] = -1; Deque<Integer> q = new ArrayDeque<>(); q.add(root);
                while (!q.isEmpty()) { int v = q.poll(); for (int[] x : e) { int w = x[0] == v ? x[1] : x[1] == v ? x[0] : -1; if (w >= 0 && par[w] == -2) { par[w] = v; q.add(w); } } }
                int right = 0; for (int[] x : g) if (par[x[1]] == x[0]) right++;
                if (right >= k) count++;
            }
            same(count, Layer5Problems.lc2581CountNumberOfPossibleRootNodes(copy(e), copy(g), k), e, g, k);
        }
    }

    // 2585 Number of Ways to Earn Points: recursion choosing how many of each type, counted exactly (small) or memoised top-down modulo the prime (large)
    static long ways2585(int[][] ty, int i, int left) {
        if (left == 0) return 1;
        if (i == ty.length) return 0;
        long s = 0; for (int c = 0; c <= ty[i][0] && c * ty[i][1] <= left; c++) s += ways2585(ty, i + 1, left - c * ty[i][1]);
        return s;
    }
    static long waysMemo2585(int[][] ty, int i, int left, Long[][] memo) {
        if (left == 0) return 1;
        if (i == ty.length) return 0;
        if (memo[i][left] != null) return memo[i][left];
        long s = 0; for (int c = 0; c <= ty[i][0] && c * ty[i][1] <= left; c++) s = (s + waysMemo2585(ty, i + 1, left - c * ty[i][1], memo)) % 1_000_000_007L;
        return memo[i][left] = s;
    }
    static void p2585() {
        for (int t = 0; t < 350; t++) {
            boolean big = t >= 300;
            int[][] ty = new int[big ? ri(20, 50) : ri(1, 5)][];
            for (int i = 0; i < ty.length; i++) ty[i] = new int[]{ri(1, big ? 50 : 5), ri(1, big ? 50 : 6)};
            int target = big ? ri(500, 1000) : ri(1, 30);
            long exp = big ? waysMemo2585(ty, 0, target, new Long[ty.length + 1][target + 1]) : ways2585(ty, 0, target) % 1_000_000_007L;
            same(exp, Layer5Problems.lc2585NumberOfWaysToEarnPoints(target, copy(ty)), target, ty);
        }
    }

    // 2641 Cousins in Binary Tree II: level sums by breadth-first walk, each child gets its level sum less its own and its sibling's values
    static void p2641() {
        for (int t = 0; t < 400; t++) {
            Layer2.TreeNode root = rtree(ri(1, 30), 1, t % 3 == 0 ? 10000 : 9);
            Layer2.TreeNode exp = copyTree(root);
            List<List<Layer2.TreeNode>> lv = new ArrayList<>(); List<Layer2.TreeNode> cur = new ArrayList<>(); cur.add(exp);
            while (!cur.isEmpty()) { lv.add(cur); List<Layer2.TreeNode> nx = new ArrayList<>(); for (Layer2.TreeNode x : cur) { if (x.left != null) nx.add(x.left); if (x.right != null) nx.add(x.right); } cur = nx; }
            Map<Layer2.TreeNode, Integer> newVal = new HashMap<>(); newVal.put(exp, 0);
            for (int d = 0; d + 1 < lv.size(); d++) {
                long sum = 0; for (Layer2.TreeNode x : lv.get(d + 1)) sum += x.val;
                for (Layer2.TreeNode x : lv.get(d)) { long kids = (x.left == null ? 0 : x.left.val) + (x.right == null ? 0 : x.right.val); if (x.left != null) newVal.put(x.left, (int) (sum - kids)); if (x.right != null) newVal.put(x.right, (int) (sum - kids)); }
            }
            for (Map.Entry<Layer2.TreeNode, Integer> en : newVal.entrySet()) en.getKey().val = en.getValue();
            same(levels(exp), levels(Layer5Problems.lc2641CousinsInBinaryTreeII(copyTree(root))), levels(root));
        }
    }

    // 2707 Extra Characters in a String: plain recursion, skip a letter or take a dictionary word
    static int ref2707(String s, int i, Set<String> w) {
        if (i == s.length()) return 0;
        int best = 1 + ref2707(s, i + 1, w);
        for (int j = i + 1; j <= s.length(); j++) if (w.contains(s.substring(i, j))) best = Math.min(best, ref2707(s, j, w));
        return best;
    }
    static void p2707() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 14), t % 2 == 0 ? "ab" : "abc");
            String[] d = rsa(ri(1, 6), 1, 4, t % 2 == 0 ? "ab" : "abc");
            same(ref2707(s, 0, new HashSet<>(Arrays.asList(d))), Layer5Problems.lc2707ExtraCharactersInAString(s, copy(d)), s, d);
        }
    }

    // 2767 Partition String Into Minimum Beautiful Substrings: plain recursion over pieces, checked against the binary forms of the powers of five
    static Set<String> pow2767() { Set<String> p = new HashSet<>(); for (long v = 1; v < (1L << 40); v *= 5) p.add(Long.toBinaryString(v)); return p; }
    static int ref2767(String s, int i, Set<String> p) {
        if (i == s.length()) return 0;
        int best = Integer.MAX_VALUE;
        for (int j = i + 1; j <= s.length(); j++) if (p.contains(s.substring(i, j))) { int r = ref2767(s, j, p); if (r != Integer.MAX_VALUE) best = Math.min(best, r + 1); }
        return best;
    }
    static void p2767() {
        Set<String> p = pow2767();
        List<String> pl = new ArrayList<>(p); Collections.sort(pl);
        for (int t = 0; t < 400; t++) {
            String s;
            if (t % 3 == 0) { StringBuilder sb = new StringBuilder(); while (sb.length() < 10) { String x = pl.get(ri(0, pl.size() - 1)); if (x.length() <= 15 - sb.length()) sb.append(x); } s = sb.toString(); if (rb()) { int q = ri(0, s.length() - 1); s = s.substring(0, q) + (s.charAt(q) == '0' ? '1' : '0') + s.substring(q + 1); } }
            else s = rs(ri(1, 15), "01");
            int r = ref2767(s, 0, p);
            same(r == Integer.MAX_VALUE ? -1 : r, Layer5Problems.lc2767PartitionStringIntoMinimumBeautifulSubstrings(s), s);
        }
    }

    // 2770 Maximum Number of Jumps to Reach the Last Index: plain recursion over every next jump
    static int ref2770(int[] a, int i, long target) {
        if (i == a.length - 1) return 0;
        int best = -1;
        for (int j = i + 1; j < a.length; j++) if (Math.abs((long) a[j] - a[i]) <= target) { int r = ref2770(a, j, target); if (r >= 0) best = Math.max(best, r + 1); }
        return best;
    }
    static void p2770() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 13);
            boolean big = t % 3 == 0;
            int[] a = big ? ia(n, -1_000_000_000, 1_000_000_000) : ia(n, -5, 5);
            if (big && rb()) for (int i = 0; i < n; i++) if (rb()) a[i] = rb() ? -1_000_000_000 : 1_000_000_000;
            int target = big ? (t % 2 == 0 ? 2_000_000_000 : ri(0, 2_000_000_000)) : ri(0, 6);
            same(ref2770(a, 0, target), Layer5Problems.lc2770MaximumNumberOfJumpsToReachTheLastIndex(copy(a), target), a, target);
        }
    }

    // ---- 44 problems, Layer5Problems.java lines 2285 to 3215

    // 2826 Sorting Three Groups: try every set of kept positions and keep the largest one that never falls
    static void p2826() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? ri(1, 3) : ri(1, 12);
            int[] a = ia(n, 1, 3);
            int best = 0;
            for (int m = 0; m < (1 << n); m++) {
                int last = 0, c = 0; boolean ok = true;
                for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) { if (a[i] < last) ok = false; last = a[i]; c++; }
                if (ok) best = Math.max(best, c);
            }
            same(n - best, Layer5Problems.lc2826SortingThreeGroups(list(a)), a);
        }
    }

    // 2836 Maximize Value of Function in a Ball Passing Game: walk the passes from each start, find where the walk
    // enters its cycle, and add the cycle sum the number of whole times it is gone round
    static long walk2836(int[] r, int s, long k) {
        int n = r.length;
        int[] firstAt = new int[n]; Arrays.fill(firstAt, -1);
        List<Long> pre = new ArrayList<>(); pre.add(0L);       // pre.get(i): ids of the first i receivers
        int v = s;
        for (int i = 1; ; i++) {
            v = r[v];
            if (firstAt[v] >= 0) {
                int j = firstAt[v], len = i - j;
                long cyc = pre.get(i - 1) - pre.get(j - 1);
                long rem = k - (j - 1), full = rem / len, part = rem % len;
                return s + pre.get(j - 1) + full * cyc + (pre.get((int) (j - 1 + part)) - pre.get(j - 1));
            }
            firstAt[v] = i;
            pre.add(pre.get(i - 1) + v);
            if (i == k) return s + pre.get(i);
        }
    }
    static void p2836() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, 25);
            int[] r = ia(n, 0, n - 1);
            long k = t % 3 == 0 ? rl(1, 10_000_000_000L) : ri(1, 60);
            long best = 0;
            for (int s = 0; s < n; s++) best = Math.max(best, walk2836(r, s, k));
            same(best, Layer5Problems.lc2836MaximizeValueOfFunctionInABallPassingGame(list(r), k), r, k);
        }
        // a long chain into a large self loop, the biggest sums
        for (int t = 0; t < 5; t++) {
            int n = 100_000; int[] r = new int[n];
            for (int i = 0; i < n; i++) r[i] = Math.min(n - 1, i + 1 + t);
            long k = 10_000_000_000L - t;
            long best = 0;
            for (int s = n - 30; s < n; s++) best = Math.max(best, walk2836(r, s, k));
            same(best, Layer5Problems.lc2836MaximizeValueOfFunctionInABallPassingGame(list(r), k), "chain", n, t, k);
        }
    }

    // 2999 Count the Number of Powerful Integers: check every number of a small range; for large ranges list every
    // prefix with small digits, or, for limit 9, count the prefixes by whole division
    static boolean ok2999(long x, int limit, String s) {
        String d = Long.toString(x);
        if (!d.endsWith(s)) return false;
        for (char c : d.toCharArray()) if (c - '0' > limit) return false;
        return true;
    }
    static long prefixes2999(long p, long pmax, int limit, long lo, long hi, long shift, long suf) {
        long c = 0;
        long x = p * shift + suf;
        if (x >= lo && x <= hi) c++;
        if (p == 0) { for (int d = 1; d <= limit; d++) if (d <= pmax) c += prefixes2999(d, pmax, limit, lo, hi, shift, suf); return c; }
        if (p > pmax / 10) return c;
        for (int d = 0; d <= limit; d++) if (p * 10 + d <= pmax) c += prefixes2999(p * 10 + d, pmax, limit, lo, hi, shift, suf);
        return c;
    }
    static String suffix2999(int len, int limit) {
        StringBuilder sb = new StringBuilder(); sb.append((char) ('0' + ri(1, limit)));
        for (int i = 1; i < len; i++) sb.append((char) ('0' + ri(0, limit)));
        return sb.toString();
    }
    static void p2999() {
        for (int t = 0; t < 300; t++) {
            int limit = ri(1, 9);
            String s = suffix2999(ri(1, 3), limit);
            long finish = rl(Long.parseLong(s), 20000), start = rl(1, finish);
            long c = 0;
            for (long x = start; x <= finish; x++) if (ok2999(x, limit, s)) c++;
            same(c, Layer5Problems.lc2999CountTheNumberOfPowerfulIntegers(start, finish, limit, s), start, finish, limit, s);
        }
        for (int t = 0; t < 40; t++) {
            int limit = ri(1, 2);
            String s = suffix2999(ri(5, 8), limit);
            long suf = Long.parseLong(s), shift = 1; for (int i = 0; i < s.length(); i++) shift *= 10;
            long finish = rl(suf, 1_000_000_000_000_000L), start = t % 2 == 0 ? 1 : rl(1, finish);
            long c = finish < suf ? 0 : prefixes2999(0, (finish - suf) / shift, limit, start, finish, shift, suf);
            same(c, Layer5Problems.lc2999CountTheNumberOfPowerfulIntegers(start, finish, limit, s), start, finish, limit, s);
        }
        for (int t = 0; t < 100; t++) {
            String s = suffix2999(ri(1, 6), 9);
            long suf = Long.parseLong(s), shift = 1; for (int i = 0; i < s.length(); i++) shift *= 10;
            long finish = t < 5 ? 1_000_000_000_000_000L : rl(suf, 1_000_000_000_000_000L), start = t < 5 ? 1 : rl(1, finish);
            long hiP = Math.floorDiv(finish - suf, shift), loP = Math.max(0, Math.floorDiv(start - suf + shift - 1, shift));
            long c = Math.max(0, hiP - loP + 1);
            same(c, Layer5Problems.lc2999CountTheNumberOfPowerfulIntegers(start, finish, 9, s), start, finish, 9, s);
        }
    }

    // 3144 Minimum Substring Partition of Equal Character Frequency: try every way to cut the string
    static boolean bal3144(String s) {
        int[] c = new int[26]; for (char ch : s.toCharArray()) c[ch - 'a']++;
        int v = 0; for (int x : c) if (x > 0) { if (v == 0) v = x; else if (v != x) return false; }
        return true;
    }
    static void p3144() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 13), t % 2 == 0 ? "ab" : "abc");
            int n = s.length(), best = Integer.MAX_VALUE;
            for (int m = 0; m < (1 << (n - 1)); m++) {
                int start = 0, pieces = 0; boolean ok = true;
                for (int i = 1; i <= n && ok; i++) if (i == n || (m >> (i - 1) & 1) == 1) { if (!bal3144(s.substring(start, i))) ok = false; pieces++; start = i; }
                if (ok) best = Math.min(best, pieces);
            }
            same(best, Layer5Problems.lc3144MinimumSubstringPartitionOfEqualCharacterFrequency(s), s);
        }
    }

    // 3281 Maximize Score of Numbers in Ranges: try every pick in small ranges; for two or three large ranges the
    // ends go to the extremes and the middle pick sits as near the centre as its range allows
    static int pick3281(int[] st, int d, int i, long[] chosen) {
        if (i == st.length) {
            long m = Long.MAX_VALUE;
            for (int a = 0; a < st.length; a++) for (int b = a + 1; b < st.length; b++) m = Math.min(m, Math.abs(chosen[a] - chosen[b]));
            return (int) m;
        }
        int best = 0;
        for (int v = 0; v <= d; v++) { chosen[i] = (long) st[i] + v; best = Math.max(best, pick3281(st, d, i + 1, chosen)); }
        return best;
    }
    static void p3281() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 4), d = ri(0, 6);
            int[] st = ia(n, 0, 12);
            same(pick3281(st, d, 0, new long[n]), Layer5Problems.lc3281MaximizeScoreOfNumbersInRanges(copy(st), d), st, d);
        }
        for (int t = 0; t < 100; t++) {
            int a = ri(0, 1_000_000_000), b = ri(0, 1_000_000_000), d = ri(0, 1_000_000_000);
            if ((long) Math.abs(a - b) + d > Integer.MAX_VALUE) d = Integer.MAX_VALUE - Math.abs(a - b);
            int[] st = {a, b};
            same(Math.abs(a - b) + d, Layer5Problems.lc3281MaximizeScoreOfNumbersInRanges(copy(st), d), st, d);
        }
        for (int t = 0; t < 100; t++) {
            int[] st = ia(3, 0, 1_000_000_000); int d = ri(0, 1_000_000_000);
            if (t % 4 == 0) { st = new int[]{0, 1_000_000_000, 1_000_000_000}; d = 1_000_000_000; }
            long[] s = {st[0], st[1], st[2]}; Arrays.sort(s);
            long lo = s[0], hi = s[2] + d, best = 0;
            long mid = Math.floorDiv(lo + hi, 2);
            for (long m : new long[]{mid - 1, mid, mid + 1, s[1], s[1] + d}) {
                long mm = Math.max(s[1], Math.min(s[1] + d, m));
                best = Math.max(best, Math.min(mm - lo, hi - mm));
            }
            same(best, Layer5Problems.lc3281MaximizeScoreOfNumbersInRanges(copy(st), d), st, d);
        }
    }

    // 3298 Count Substrings That Can Be Rearranged to Contain a String II: count letters of every substring
    static long ref3298(String w1, String w2) {
        int[] need = new int[26]; for (char c : w2.toCharArray()) need[c - 'a']++;
        long cnt = 0;
        for (int i = 0; i < w1.length(); i++) {
            int[] have = new int[26];
            for (int j = i; j < w1.length(); j++) {
                have[w1.charAt(j) - 'a']++;
                boolean ok = true; for (int c = 0; c < 26; c++) if (have[c] < need[c]) { ok = false; break; }
                if (ok) cnt++;
            }
        }
        return cnt;
    }
    static void p3298() {
        for (int t = 0; t < 400; t++) {
            String abc = t % 3 == 0 ? "ab" : "abc";
            String w1 = rs(ri(1, 30), abc), w2 = rs(ri(1, 5), abc);
            same(ref3298(w1, w2), Layer5Problems.lc3298CountSubstringsThatCanBeRearrangedToContainAStringII(w1, w2), w1, w2);
        }
        // a long run of one letter: every substring counts, more than an int holds
        int n = 1_000_000;
        String w = rs(n, "a");
        same((long) n * (n + 1) / 2, Layer5Problems.lc3298CountSubstringsThatCanBeRearrangedToContainAStringII(w, "a"), "a x 1000000", "a");
        same((long) (n - 1) * n / 2, Layer5Problems.lc3298CountSubstringsThatCanBeRearrangedToContainAStringII(w, "aa"), "a x 1000000", "aa");
    }

    // 3311 Construct 2D Grid Matching Graph Layout: the answer is checked, not compared: every node once, and the
    // pairs of side-by-side cells are exactly the edges
    static boolean valid3311(int n, int[][] edges, int[][] g) {
        if (g == null || g.length == 0) return false;
        int cols = g[0].length; if (cols == 0) return false;
        Set<Long> want = new HashSet<>(), got = new HashSet<>();
        for (int[] e : edges) want.add((long) Math.min(e[0], e[1]) * n + Math.max(e[0], e[1]));
        boolean[] seen = new boolean[n]; int cells = 0;
        for (int i = 0; i < g.length; i++) {
            if (g[i].length != cols) return false;
            for (int j = 0; j < cols; j++) {
                int v = g[i][j]; if (v < 0 || v >= n || seen[v]) return false; seen[v] = true; cells++;
                if (i + 1 < g.length) got.add((long) Math.min(v, g[i + 1][j]) * n + Math.max(v, g[i + 1][j]));
                if (j + 1 < cols) got.add((long) Math.min(v, g[i][j + 1]) * n + Math.max(v, g[i][j + 1]));
            }
        }
        return cells == n && want.equals(got);
    }
    static void p3311() {
        for (int t = 0; t < 400; t++) {
            int r, c;
            do { r = ri(1, 7); c = ri(1, 7); } while (r * c < 2);
            if (t < 20) { r = 1; c = ri(2, 12); }
            int n = r * c; int[] lab = perm(n);
            List<int[]> es = new ArrayList<>();
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) {
                if (i + 1 < r) es.add(rb() ? new int[]{lab[i * c + j], lab[(i + 1) * c + j]} : new int[]{lab[(i + 1) * c + j], lab[i * c + j]});
                if (j + 1 < c) es.add(rb() ? new int[]{lab[i * c + j], lab[i * c + j + 1]} : new int[]{lab[i * c + j + 1], lab[i * c + j]});
            }
            Collections.shuffle(es, rnd);
            int[][] edges = es.toArray(new int[0][]);
            int[][] g = Layer5Problems.lc3311Construct2dGridMatchingGraphLayout(n, copy(edges));
            check(valid3311(n, edges, g), "input", r + "x" + c, n, edges, "got", g);
        }
    }

    // 3372 Maximize the Number of Target Nodes After Connecting Trees I: all distances by Floyd, then every node of
    // the second tree tried as the far end of the new edge
    static int[][] dist3372(int n, int[][] edges) {
        int[][] d = new int[n][n];
        for (int[] row : d) Arrays.fill(row, 1 << 20);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] e : edges) { d[e[0]][e[1]] = 1; d[e[1]][e[0]] = 1; }
        for (int m = 0; m < n; m++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) d[i][j] = Math.min(d[i][j], d[i][m] + d[m][j]);
        return d;
    }
    static int[][] tree3372(int n) {
        int[] lab = perm(n); int[][] e = treeEdges(n);
        for (int[] x : e) { x[0] = lab[x[0]]; x[1] = lab[x[1]]; if (rb()) { int s = x[0]; x[0] = x[1]; x[1] = s; } }
        return e;
    }
    static void p3372() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 14), m = ri(2, 14), k = t < 20 ? 0 : t < 40 ? 1 : ri(0, 16);
            int[][] e1 = tree3372(n), e2 = tree3372(m);
            int[][] d1 = dist3372(n, e1), d2 = dist3372(m, e2);
            int[] want = new int[n];
            for (int i = 0; i < n; i++) {
                int own = 0; for (int v = 0; v < n; v++) if (d1[i][v] <= k) own++;
                int far = 0;
                for (int j = 0; j < m; j++) { int c = 0; for (int v = 0; v < m; v++) if (d2[j][v] + 1 <= k) c++; far = Math.max(far, c); }
                want[i] = own + far;
            }
            same(want, Layer5Problems.lc3372MaximizeTheNumberOfTargetNodesAfterConnectingTreesI(copy(e1), copy(e2), k), e1, e2, k);
        }
    }

    // 3453 Separate Squares I: the area below a line is piecewise straight between square edges, so walk the pieces
    // in height order and solve inside the piece where half the area is reached
    static double ref3453(int[][] sq) {
        double total = 0; TreeSet<Long> ys = new TreeSet<>();
        for (int[] s : sq) { total += (double) s[2] * s[2]; ys.add((long) s[1]); ys.add((long) s[1] + s[2]); }
        double half = total / 2, below = 0;
        Long[] y = ys.toArray(new Long[0]);
        for (int i = 0; i + 1 < y.length; i++) {
            double width = 0;
            for (int[] s : sq) if (s[1] <= y[i] && (long) s[1] + s[2] >= y[i + 1]) width += s[2];
            double seg = width * (y[i + 1] - y[i]);
            if (below + seg >= half) return width == 0 ? y[i] : y[i] + (half - below) / width;
            below += seg;
        }
        return y[y.length - 1];
    }
    static void p3453() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 6);
            boolean big = t % 4 == 3;
            int[][] sq = new int[n][];
            for (int i = 0; i < n; i++) sq[i] = big ? new int[]{ri(0, 1_000_000_000), ri(0, 1_000_000_000 - 400_000), ri(1, 400_000)} : new int[]{ri(0, 10), ri(0, 10), ri(1, 6)};
            double want = ref3453(sq), got = Layer5Problems.lc3453SeparateSquaresI(copy(sq));
            check(Math.abs(want - got) <= 1e-5, "input", sq, "expected", want, "got", got);
        }
    }

    // 3462 Maximum Sum With at Most K Elements: try every set of cells within the row limits and the count k
    static void p3462() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 4), c = ri(1, 12 / r);
            int[][] g = grid(r, c, 0, t % 3 == 0 ? 100_000 : 5);
            int[] lim = ia(r, 0, c);
            int sumLim = 0; for (int x : lim) sumLim += x;
            int k = ri(0, Math.min(r * c, sumLim));
            long best = 0;
            for (int m = 0; m < (1 << (r * c)); m++) {
                if (Integer.bitCount(m) > k) continue;
                boolean ok = true; long s = 0;
                for (int i = 0; i < r && ok; i++) {
                    int cnt = 0;
                    for (int j = 0; j < c; j++) if ((m >> (i * c + j) & 1) == 1) { cnt++; s += g[i][j]; }
                    if (cnt > lim[i]) ok = false;
                }
                if (ok) best = Math.max(best, s);
            }
            same(best, Layer5Problems.lc3462MaximumSumWithAtMostKElements(copy(g), copy(lim), k), g, lim, k);
        }
        // the largest case: every cell at the top value, the sum past an int
        int[][] g = new int[500][500]; for (int[] row : g) Arrays.fill(row, 100_000);
        int[] lim = new int[500]; Arrays.fill(lim, 500);
        same(250_000L * 100_000, Layer5Problems.lc3462MaximumSumWithAtMostKElements(g, lim, 250_000), "500x500 of 100000");
    }

    // 3463 Check If Digits Are Equal in String After Operations II: carry out the rounds of neighbour sums
    static boolean ref3463(String s) {
        int[] d = new int[s.length()]; for (int i = 0; i < d.length; i++) d[i] = s.charAt(i) - '0';
        for (int len = d.length; len > 2; len--) for (int i = 0; i + 1 < len; i++) d[i] = (d[i] + d[i + 1]) % 10;
        return d[0] == d[1];
    }
    static void p3463() {
        for (int t = 0; t < 400; t++) {
            String s = t < 100 ? rs(ri(3, 12), "0123456789") : t % 5 == 0 ? rs(ri(3, 300), "05") : rs(ri(3, 300), "0123456789");
            same(ref3463(s), Layer5Problems.lc3463CheckIfDigitsAreEqualInStringAfterOperationsII(s), s);
        }
        for (int t = 0; t < 10; t++) { String s = rs(ri(900, 1200), t % 2 == 0 ? "19" : "0123456789"); same(ref3463(s), Layer5Problems.lc3463CheckIfDigitsAreEqualInStringAfterOperationsII(s), s); }
    }

    // 3464 Maximize the Distance Between Points on a Square: try every choice of k points, Manhattan distances
    static int best3464(int[][] p, int k, int from, int[] chosen, int cnt) {
        if (cnt == k) {
            long m = Long.MAX_VALUE;
            for (int a = 0; a < k; a++) for (int b = a + 1; b < k; b++)
                m = Math.min(m, (long) Math.abs(p[chosen[a]][0] - p[chosen[b]][0]) + Math.abs(p[chosen[a]][1] - p[chosen[b]][1]));
            return (int) m;
        }
        int best = 0;
        for (int i = from; i <= p.length - (k - cnt); i++) { chosen[cnt] = i; best = Math.max(best, best3464(p, k, i + 1, chosen, cnt + 1)); }
        return best;
    }
    static int[] onSide3464(int side) {
        int e = ri(0, 3), v = ri(0, side);
        return e == 0 ? new int[]{0, v} : e == 1 ? new int[]{side, v} : e == 2 ? new int[]{v, 0} : new int[]{v, side};
    }
    static void p3464() {
        for (int t = 0; t < 400; t++) {
            int side = t % 4 == 3 ? ri(1, 1_000_000_000) : ri(1, 8);
            int n = (int) Math.min(4L * side, ri(4, 10));
            Set<Long> seen = new HashSet<>(); int[][] p = new int[n][];
            for (int i = 0; i < n; i++) { int[] q; do q = onSide3464(side); while (!seen.add((long) q[0] * 2_000_000_007L + q[1])); p[i] = q; }
            int k = ri(4, n);
            same(best3464(p, k, 0, new int[k], 0), Layer5Problems.lc3464MaximizeTheDistanceBetweenPointsOnASquare(side, copy(p), k), side, p, k);
        }
    }

    // 3478 Choose K Elements With Maximum Sum: for each index sort the allowed values and add the k largest
    static void p3478() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25), hi = t % 3 == 0 ? 1_000_000 : 6;
            int[] a = ia(n, 1, hi), b = ia(n, 1, t % 2 == 0 ? 1_000_000 : 9);
            int k = ri(1, n);
            long[] want = new long[n];
            for (int i = 0; i < n; i++) {
                List<Integer> c = new ArrayList<>();
                for (int j = 0; j < n; j++) if (a[j] < a[i]) c.add(b[j]);
                c.sort(Collections.reverseOrder());
                for (int x = 0; x < Math.min(k, c.size()); x++) want[i] += c.get(x);
            }
            same(want, Layer5Problems.lc3478ChooseKElementsWithMaximumSum(copy(a), copy(b), k), a, b, k);
        }
    }

    // 3532 Path Existence Queries in a Graph I: join every close pair by union-find and compare roots
    static int root3532(int[] p, int x) { while (p[x] != x) x = p[x]; return x; }
    static void p3532() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 20), md = ri(0, 5);
            int[] nums = sortedArr(n, 0, t % 3 == 0 ? 100_000 : 30);
            int[][] q = new int[ri(1, 20)][];
            for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, n - 1), ri(0, n - 1)};
            int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (Math.abs(nums[i] - nums[j]) <= md) p[root3532(p, i)] = root3532(p, j);
            boolean[] want = new boolean[q.length];
            for (int i = 0; i < q.length; i++) want[i] = root3532(p, q[i][0]) == root3532(p, q[i][1]);
            same(want, Layer5Problems.lc3532PathExistenceQueriesInAGraphI(n, copy(nums), md, copy(q)), n, nums, md, q);
        }
    }

    // 3534 Path Existence Queries in a Graph II: breadth-first search over every close pair from each query's start
    static void p3534() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15), md = t % 3 == 0 ? ri(0, 100_000) : ri(0, 8);
            int[] nums = ia(n, t % 3 == 0 ? 0 : 1, t % 3 == 0 ? 100_000 : 30);
            int[][] q = new int[ri(1, 15)][];
            for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, n - 1), ri(0, n - 1)};
            int[] want = new int[q.length];
            for (int i = 0; i < q.length; i++) {
                int[] d = new int[n]; Arrays.fill(d, -1); d[q[i][0]] = 0;
                ArrayDeque<Integer> dq = new ArrayDeque<>(); dq.add(q[i][0]);
                while (!dq.isEmpty()) { int u = dq.poll(); for (int v = 0; v < n; v++) if (d[v] < 0 && Math.abs(nums[u] - nums[v]) <= md) { d[v] = d[u] + 1; dq.add(v); } }
                want[i] = d[q[i][1]];
            }
            same(want, Layer5Problems.lc3534PathExistenceQueriesInAGraphII(n, copy(nums), md, copy(q)), n, nums, md, q);
        }
    }

    // 3575 Maximum Good Subtree Score: for every node try every set of its subtree's nodes and keep the best set
    // whose values use no digit twice; the maxima are added and reduced at the end
    static int digits3575(long x) { int m = 0; for (char c : Long.toString(x).toCharArray()) { int d = c - '0'; if ((m >> d & 1) == 1) return -1; m |= 1 << d; } return m; }
    static void p3575() {
        int[] fancy = {987654321, 123456789, 102345678, 1_000_000_000, 98765432, 10, 5, 7, 46, 203, 999999999};
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[] lab = new int[n]; for (int i = 0; i < n; i++) lab[i] = i;
            for (int i = n - 1; i > 1; i--) { int j = ri(1, i); int s = lab[i]; lab[i] = lab[j]; lab[j] = s; }
            int[] par = new int[n]; par[0] = -1;
            for (int i = 1; i < n; i++) par[lab[i]] = lab[ri(0, i - 1)];
            int[] vals = new int[n];
            for (int i = 0; i < n; i++) vals[i] = t % 4 == 0 ? fancy[ri(0, fancy.length - 1)] : t % 4 == 1 ? ri(1, 1_000_000_000) : ri(1, 99);
            long total = 0;
            for (int v = 0; v < n; v++) {
                List<Integer> sub = new ArrayList<>();
                for (int u = 0; u < n; u++) { int w = u; while (w != -1 && w != v) w = par[w]; if (w == v) sub.add(u); }
                long best = 0;
                for (int m = 0; m < (1 << sub.size()); m++) {
                    int used = 0; long s = 0; boolean ok = true;
                    for (int i = 0; i < sub.size() && ok; i++) if ((m >> i & 1) == 1) {
                        int d = digits3575(vals[sub.get(i)]);
                        if (d < 0 || (used & d) != 0) ok = false; else { used |= d; s += vals[sub.get(i)]; }
                    }
                    if (ok) best = Math.max(best, s);
                }
                total += best;
            }
            same(total % 1_000_000_007L, Layer5Problems.lc3575MaximumGoodSubtreeScore(copy(vals), copy(par)), vals, par);
        }
    }

    // 3645 Maximum Total from Optimal Activation Order: search every activation order, the state being the elements
    // that can no longer be switched on and the ones now on
    static long act3645(int[] val, int[] lim, int done, int on, Map<Long, Long> memo) {
        long key = (long) done << 20 | on;
        Long m = memo.get(key); if (m != null) return m;
        int n = val.length; long best = 0;
        for (int i = 0; i < n; i++) {
            if ((done >> i & 1) == 1 || Integer.bitCount(on) >= lim[i]) continue;
            int nd = done | 1 << i, no = on | 1 << i, x = Integer.bitCount(no);
            for (int j = 0; j < n; j++) if (lim[j] <= x) { nd |= 1 << j; no &= ~(1 << j); }
            best = Math.max(best, val[i] + act3645(val, lim, nd, no, memo));
        }
        memo.put(key, best);
        return best;
    }
    static void p3645() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9);
            int[] val = ia(n, 1, t % 3 == 0 ? 100_000 : 20), lim = ia(n, 1, n);
            same(act3645(val, lim, 0, 0, new HashMap<>()), Layer5Problems.lc3645MaximumTotalFromOptimalActivationOrder(copy(val), copy(lim)), val, lim);
        }
    }

    // 3704 Count No-Zero Pairs That Sum to N: try every first number
    static boolean noZero3704(long x) { for (; x > 0; x /= 10) if (x % 10 == 0) return false; return true; }
    static void p3704() {
        long[] fixed = {2, 3, 9, 10, 11, 19, 20, 99, 100, 101, 110, 111, 1000, 1001, 9999, 10000, 11111, 99999, 100000, 111111};
        for (int t = 0; t < 320; t++) {
            long n = t < fixed.length ? fixed[t] : t % 2 == 0 ? rl(2, 2000) : rl(2, 300_000);
            long c = 0;
            for (long a = 1; a < n; a++) if (noZero3704(a) && noZero3704(n - a)) c++;
            same(c, Layer5Problems.lc3704CountNoZeroPairsThatSumToN(n), n);
        }
    }

    // 3728 Stable Subarrays With Equal Boundary and Interior Sum: every pair of ends with a running interior sum
    static void p3728() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 25);
            int[] a = t % 4 == 3 ? ia(n, -1_000_000_000, 1_000_000_000) : ia(n, -3, 3);
            if (t % 8 == 7) for (int i = 0; i < n; i++) a[i] = rb() ? 1_000_000_000 : rb() ? 0 : -1_000_000_000;
            long c = 0;
            for (int l = 0; l < n; l++) { long s = 0; for (int r = l + 2; r < n; r++) { s += a[r - 1]; if (a[l] == a[r] && s == a[l]) c++; } }
            same(c, Layer5Problems.lc3728StableSubarraysWithEqualBoundaryAndInteriorSum(copy(a)), a);
        }
    }

    // 3739 Count Subarrays With Majority Element II: count the target in every stretch
    static void p3739() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[] a = t % 5 == 0 ? ia(n, -1_000_000_000, 1_000_000_000) : ia(n, 1, 3);
            int target = t % 5 == 0 && rb() ? a[ri(0, n - 1)] : ri(1, 4);
            long c = 0;
            for (int l = 0; l < n; l++) { int hit = 0; for (int r = l; r < n; r++) { if (a[r] == target) hit++; if (2 * hit > r - l + 1) c++; } }
            same(c, Layer5Problems.lc3739CountSubarraysWithMajorityElementII(copy(a), target), a, target);
        }
    }

    // 3747 Count Distinct Integers After Removing Zeros: remove the zeros of every number up to n and count the
    // new results as they come; for 10^d - 1 and 10^15 the count of zero-free numbers is 9 + 9^2 + ... + 9^d
    static int[] table3747;
    static void p3747() {
        int top = 200_000;
        if (table3747 == null) {
            table3747 = new int[top + 1];
            boolean[] seen = new boolean[top + 1];
            for (int x = 1; x <= top; x++) {
                int y = Integer.parseInt(Integer.toString(x).replace("0", ""));
                table3747[x] = table3747[x - 1] + (seen[y] ? 0 : 1); seen[y] = true;
            }
        }
        for (int t = 0; t < 400; t++) {
            int n = t < 30 ? t + 1 : t % 2 == 0 ? ri(1, 2000) : ri(1, top);
            same(table3747[n], Layer5Problems.lc3747CountDistinctIntegersAfterRemovingZeros(n), n);
        }
        long p = 1, sum = 0, ten = 1;
        for (int d = 1; d <= 15; d++) {
            p *= 9; sum += p; ten *= 10;
            same(sum, Layer5Problems.lc3747CountDistinctIntegersAfterRemovingZeros(ten - 1), ten - 1);
            same(sum, Layer5Problems.lc3747CountDistinctIntegersAfterRemovingZeros(ten), ten);
        }
    }

    // 3786 Total Sum of Interaction Cost in Tree Groups: breadth-first distances from every node, pairs in one group
    static void p3786() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[][] e = tree3372(n);
            int[] g = ia(n, 1, t % 3 == 0 ? 20 : 3);
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (int[] x : e) { adj.get(x[0]).add(x[1]); adj.get(x[1]).add(x[0]); }
            long total = 0;
            for (int s = 0; s < n; s++) {
                int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0;
                ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(s);
                while (!q.isEmpty()) { int u = q.poll(); for (int v : adj.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } }
                for (int v = s + 1; v < n; v++) if (g[v] == g[s]) total += d[v];
            }
            same(total, Layer5Problems.lc3786TotalSumOfInteractionCostInTreeGroups(n, copy(e), copy(g)), n, e, g);
        }
    }

    // 140 Word Break II: try every way to cut the string and keep those whose pieces are all words
    static void p140() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 14), t % 4 == 0 ? "a" : "ab");
            Set<String> d = new LinkedHashSet<>(); int w = ri(1, 8);
            for (int i = 0; i < w; i++) d.add(rs(ri(1, 4), t % 4 == 0 ? "a" : "ab"));
            if (t % 3 == 0) d.add(s.substring(0, ri(1, s.length())));
            String[] dict = d.toArray(new String[0]);
            int n = s.length(); List<String> want = new ArrayList<>();
            for (int m = 0; m < (1 << (n - 1)); m++) {
                List<String> parts = new ArrayList<>(); int start = 0; boolean ok = true;
                for (int i = 1; i <= n && ok; i++) if (i == n || (m >> (i - 1) & 1) == 1) { String piece = s.substring(start, i); if (!d.contains(piece)) ok = false; parts.add(piece); start = i; }
                if (ok) want.add(String.join(" ", parts));
            }
            List<String> got = Layer5Problems.lc140WordBreakII(s, copy(dict));
            same(sorted(want), got == null ? null : sorted(got), s, dict);
        }
    }

    // 275 H-Index II: try every h and count the papers with at least h citations
    static void p275() {
        for (int t = 0; t < 400; t++) {
            int[] c = sortedArr(ri(1, 30), 0, t % 3 == 0 ? 1000 : 40);
            int best = 0;
            for (int h = 0; h <= c.length; h++) { int cnt = 0; for (int x : c) if (x >= h) cnt++; if (cnt >= h) best = h; }
            same(best, Layer5Problems.lc275HIndexII(copy(c)), c);
        }
        int[] big = new int[100_000]; Arrays.fill(big, 1000);
        same(1000, Layer5Problems.lc275HIndexII(big), "100000 x 1000");
    }

    // 321 Create Maximum Number: the best string for each (place in row 1, place in row 2, digits left), trying
    // every next digit from either row that still leaves enough digits
    static String best321(int[] a, int[] b, int i, int j, int r, Map<Integer, String> memo) {
        if (r == 0) return "";
        int key = (i * 64 + j) * 64 + r;
        String m = memo.get(key); if (m != null) return m;
        String best = null;
        for (int p = i; p < a.length; p++) if ((a.length - p - 1) + (b.length - j) >= r - 1) {
            String s = (char) ('0' + a[p]) + best321(a, b, p + 1, j, r - 1, memo);
            if (best == null || s.compareTo(best) > 0) best = s;
        }
        for (int q = j; q < b.length; q++) if ((a.length - i) + (b.length - q - 1) >= r - 1) {
            String s = (char) ('0' + b[q]) + best321(a, b, i, q + 1, r - 1, memo);
            if (best == null || s.compareTo(best) > 0) best = s;
        }
        memo.put(key, best);
        return best;
    }
    static void p321() {
        for (int t = 0; t < 400; t++) {
            String dig = t % 3 == 0 ? "01" : t % 3 == 1 ? "0123" : "0123456789";
            int[] a = new int[ri(1, 7)], b = new int[ri(1, 7)];
            for (int i = 0; i < a.length; i++) a[i] = dig.charAt(ri(0, dig.length() - 1)) - '0';
            for (int i = 0; i < b.length; i++) b[i] = dig.charAt(ri(0, dig.length() - 1)) - '0';
            int k = ri(1, a.length + b.length);
            String s = best321(a, b, 0, 0, k, new HashMap<>());
            int[] want = new int[k]; for (int i = 0; i < k; i++) want[i] = s.charAt(i) - '0';
            same(want, Layer5Problems.lc321CreateMaximumNumber(copy(a), copy(b), k), a, b, k);
        }
    }

    // 668 Kth Smallest Number in Multiplication Table: list and sort the whole table
    static void p668() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 30), n = ri(1, 30), k = ri(1, m * n);
            int[] all = new int[m * n]; int x = 0;
            for (int i = 1; i <= m; i++) for (int j = 1; j <= n; j++) all[x++] = i * j;
            Arrays.sort(all);
            same(all[k - 1], Layer5Problems.lc668KthSmallestNumberInMultiplicationTable(m, n, k), m, n, k);
        }
        same(1, Layer5Problems.lc668KthSmallestNumberInMultiplicationTable(30000, 30000, 1), 30000, 30000, 1);
        same(900_000_000, Layer5Problems.lc668KthSmallestNumberInMultiplicationTable(30000, 30000, 900_000_000), 30000, 30000, 900_000_000);
        same(899_970_000, Layer5Problems.lc668KthSmallestNumberInMultiplicationTable(30000, 30000, 899_999_999), 30000, 30000, 899_999_999);
        same(12345, Layer5Problems.lc668KthSmallestNumberInMultiplicationTable(1, 30000, 12345), 1, 30000, 12345);
        same(29999, Layer5Problems.lc668KthSmallestNumberInMultiplicationTable(30000, 1, 29999), 30000, 1, 29999);
    }

    // 749 Contain Virus: day by day, find the regions, wall the most threatening one and let the others spread;
    // inputs where two regions tie for the most threatened cells are left out (the puzzle promises no tie)
    static int ref749(int[][] start) {
        int r = start.length, c = start[0].length; int[][] g = copy(start); int walls = 0;
        int[][] dir = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (true) {
            boolean[][] seen = new boolean[r][c];
            List<List<int[]>> regs = new ArrayList<>(); List<Set<Integer>> thr = new ArrayList<>(); List<Integer> wl = new ArrayList<>();
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (g[i][j] == 1 && !seen[i][j]) {
                List<int[]> reg = new ArrayList<>(); Set<Integer> th = new HashSet<>(); int w = 0;
                ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{i, j}); seen[i][j] = true;
                while (!q.isEmpty()) {
                    int[] p = q.poll(); reg.add(p);
                    for (int[] d : dir) {
                        int a = p[0] + d[0], b = p[1] + d[1];
                        if (a < 0 || b < 0 || a >= r || b >= c) continue;
                        if (g[a][b] == 0) { th.add(a * c + b); w++; }
                        else if (g[a][b] == 1 && !seen[a][b]) { seen[a][b] = true; q.add(new int[]{a, b}); }
                    }
                }
                regs.add(reg); thr.add(th); wl.add(w);
            }
            int best = -1, bestSize = 0; boolean tie = false;
            for (int i = 0; i < regs.size(); i++) {
                int sz = thr.get(i).size();
                if (sz > bestSize) { best = i; bestSize = sz; tie = false; } else if (sz == bestSize && sz > 0) tie = true;
            }
            if (best < 0) return walls;
            if (tie) return -1;
            walls += wl.get(best);
            for (int[] p : regs.get(best)) g[p[0]][p[1]] = 2;
            for (int i = 0; i < regs.size(); i++) if (i != best) for (int cell : thr.get(i)) g[cell / c][cell % c] = 1;
        }
    }
    static void p749() {
        int done = 0;
        for (int t = 0; t < 3000 && done < 400; t++) {
            int r = ri(1, 9), c = ri(1, 9);
            int pct = ri(5, 40);
            int[][] g = new int[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) g[i][j] = ri(1, 100) <= pct ? 1 : 0;
            int want = ref749(g);
            if (want < 0) continue;
            done++;
            same(want, Layer5Problems.lc749ContainVirus(copy(g)), g);
        }
        check(done >= 300, "too few inputs without a tie", done);
    }

    // 770 Basic Calculator IV: the expression is turned to postfix by the shunting-yard method and the postfix is
    // evaluated on polynomials kept as maps from "x*y" variable keys to coefficients
    static String[] vars770 = {"a", "b", "e", "x", "ab", "ba", "temp"};
    static String atom770(Set<String> used) {
        if (rb()) return Integer.toString(ri(0, 12));
        String v = vars770[ri(0, vars770.length - 1)]; used.add(v); return v;
    }
    static String expr770(int depth, Set<String> used) {
        StringBuilder sb = new StringBuilder();
        int terms = ri(1, 3);
        for (int i = 0; i < terms; i++) {
            if (i > 0) sb.append(new String[]{" + ", " - ", " * "}[ri(0, 2)]);
            if (depth > 0 && ri(1, 10) <= 4) sb.append('(').append(expr770(depth - 1, used)).append(')');
            else sb.append(atom770(used));
        }
        return sb.toString();
    }
    static Map<String, Long> mul770(Map<String, Long> p, Map<String, Long> q) {
        Map<String, Long> out = new HashMap<>();
        for (Map.Entry<String, Long> a : p.entrySet()) for (Map.Entry<String, Long> b : q.entrySet()) {
            List<String> vs = new ArrayList<>();
            if (!a.getKey().isEmpty()) vs.addAll(Arrays.asList(a.getKey().split("\\*")));
            if (!b.getKey().isEmpty()) vs.addAll(Arrays.asList(b.getKey().split("\\*")));
            Collections.sort(vs);
            out.merge(String.join("*", vs), a.getValue() * b.getValue(), Long::sum);
        }
        return out;
    }
    static List<String> ref770(String expr, Map<String, Integer> given) {
        List<String> toks = new ArrayList<>();
        for (String w : expr.split(" ")) {
            int i = 0; while (i < w.length() && w.charAt(i) == '(') { toks.add("("); i++; }
            int j = w.length(); int close = 0; while (j > i && w.charAt(j - 1) == ')') { j--; close++; }
            if (j > i) toks.add(w.substring(i, j));
            for (int x = 0; x < close; x++) toks.add(")");
        }
        List<String> post = new ArrayList<>(); ArrayDeque<String> ops = new ArrayDeque<>();
        for (String tk : toks) {
            if (tk.equals("(")) ops.push(tk);
            else if (tk.equals(")")) { while (!ops.peek().equals("(")) post.add(ops.pop()); ops.pop(); }
            else if ("+-*".contains(tk) && tk.length() == 1) {
                int pr = tk.equals("*") ? 2 : 1;
                while (!ops.isEmpty() && !ops.peek().equals("(") && (ops.peek().equals("*") ? 2 : 1) >= pr) post.add(ops.pop());
                ops.push(tk);
            } else post.add(tk);
        }
        while (!ops.isEmpty()) post.add(ops.pop());
        ArrayDeque<Map<String, Long>> st = new ArrayDeque<>();
        for (String tk : post) {
            if (tk.equals("+") || tk.equals("-") || tk.equals("*")) {
                Map<String, Long> b = st.pop(), a = st.pop();
                if (tk.equals("*")) st.push(mul770(a, b));
                else { Map<String, Long> s = new HashMap<>(a); long sg = tk.equals("+") ? 1 : -1; for (Map.Entry<String, Long> e : b.entrySet()) s.merge(e.getKey(), sg * e.getValue(), Long::sum); st.push(s); }
            } else {
                Map<String, Long> m = new HashMap<>();
                if (Character.isDigit(tk.charAt(0))) m.put("", Long.parseLong(tk));
                else if (given.containsKey(tk)) m.put("", (long) given.get(tk));
                else m.put(tk, 1L);
                st.push(m);
            }
        }
        Map<String, Long> res = st.pop();
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, Long> e : res.entrySet()) if (e.getValue() != 0) keys.add(e.getKey());
        keys.sort((x, y) -> {
            int dx = x.isEmpty() ? 0 : x.split("\\*").length, dy = y.isEmpty() ? 0 : y.split("\\*").length;
            return dx != dy ? dy - dx : x.compareTo(y);
        });
        List<String> out = new ArrayList<>();
        for (String k : keys) out.add(k.isEmpty() ? Long.toString(res.get(k)) : res.get(k) + "*" + k);
        return out;
    }
    static void p770() {
        String[][] fixed = {{"e + 8 - a + 5"}, {"e - 8 + temp - pressure"}, {"(e + 8) * (e - 8)"}, {"7 - 7"}, {"a * b * c + b * a * c * 4"},
            {"((a - b) * (b - c) + (c - a)) * ((a - b) + (b - c) * (c - a))"}, {"0"}, {"x * 0"}, {"a - a + b"}};
        for (String[] f : fixed) same(ref770(f[0], new HashMap<>()), Layer5Problems.lc770BasicCalculatorIV(f[0], new String[0], new int[0]), f[0]);
        for (int t = 0; t < 400; t++) {
            Set<String> used = new TreeSet<>();
            String e = expr770(ri(0, 3), used);
            List<String> ev = new ArrayList<>(); List<Integer> vals = new ArrayList<>();
            for (String v : used) if (ri(1, 3) == 1) { ev.add(v); vals.add(ri(0, 5)); }
            Map<String, Integer> given = new HashMap<>(); for (int i = 0; i < ev.size(); i++) given.put(ev.get(i), vals.get(i));
            same(ref770(e, given), Layer5Problems.lc770BasicCalculatorIV(e, ev.toArray(new String[0]), arr(vals)), e, ev, vals);
        }
    }

    // 786 K-th Smallest Prime Fraction: list every fraction and sort by cross products
    static int[] primes786;
    static void p786() {
        if (primes786 == null) {
            List<Integer> ps = new ArrayList<>();
            for (int x = 2; x <= 30000; x++) { boolean pr = true; for (int d = 2; d * d <= x; d++) if (x % d == 0) { pr = false; break; } if (pr) ps.add(x); }
            primes786 = arr(ps);
        }
        for (int t = 0; t < 400; t++) {
            int cnt = t % 4 == 3 ? ri(1, 40) : ri(1, 11);
            int hiIdx = t % 4 == 3 ? primes786.length - 1 : 24;
            TreeSet<Integer> pick = new TreeSet<>();
            if (t % 8 == 7) for (int i = primes786.length - cnt; i < primes786.length; i++) pick.add(primes786[i]);
            while (pick.size() < cnt) pick.add(primes786[ri(0, hiIdx)]);
            int[] a = new int[cnt + 1]; a[0] = 1; int x = 1; for (int p : pick) a[x++] = p;
            List<int[]> fr = new ArrayList<>();
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) fr.add(new int[]{a[i], a[j]});
            fr.sort((p, q) -> Long.compare((long) p[0] * q[1], (long) q[0] * p[1]));
            int k = ri(1, fr.size());
            same(fr.get(k - 1), Layer5Problems.lc786KthSmallestPrimeFraction(copy(a), k), a, k);
        }
    }

    // 805 Split Array With Same Average: try every group that is neither empty nor everything
    static void p805() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 14);
            int[] a = ia(n, 0, t % 3 == 0 ? 10_000 : 12);
            long total = 0; for (int x : a) total += x;
            boolean want = false;
            for (int m = 1; m < (1 << n) - 1 && !want; m++) { long s = 0; int c = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { s += a[i]; c++; } if (s * n == total * c) want = true; }
            same(want, Layer5Problems.lc805SplitArrayWithSameAverage(copy(a)), a);
        }
    }

    // 857 Minimum Cost to Hire K Workers: try every group of k; the group pays its highest wage-per-quality rate
    static void p857() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9), k = ri(1, n), hi = t % 3 == 0 ? 10_000 : 10;
            int[] q = ia(n, 1, hi), w = ia(n, 1, hi);
            double best = Double.MAX_VALUE;
            for (int m = 0; m < (1 << n); m++) {
                if (Integer.bitCount(m) != k) continue;
                int top = -1; long sq = 0;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { sq += q[i]; if (top < 0 || (long) w[i] * q[top] > (long) w[top] * q[i]) top = i; }
                best = Math.min(best, sq * (double) w[top] / q[top]);
            }
            same(best, Layer5Problems.lc857MinimumCostToHireKWorkers(copy(q), copy(w), k), q, w, k);
        }
    }

    // 928 Minimize Malware Spread II: take out each infected node in turn and spread the rest by breadth-first search
    static void p928() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12), pct = ri(5, 50);
            int[][] g = new int[n][n];
            for (int i = 0; i < n; i++) { g[i][i] = 1; for (int j = i + 1; j < n; j++) if (ri(1, 100) <= pct) { g[i][j] = 1; g[j][i] = 1; } }
            int[] init = distinct(ri(1, n - 1), 0, n - 1);
            int best = -1, bestCount = Integer.MAX_VALUE;
            for (int u : init) {
                boolean[] inf = new boolean[n]; ArrayDeque<Integer> q = new ArrayDeque<>();
                for (int v : init) if (v != u) { inf[v] = true; q.add(v); }
                while (!q.isEmpty()) { int x = q.poll(); for (int y = 0; y < n; y++) if (y != u && g[x][y] == 1 && !inf[y]) { inf[y] = true; q.add(y); } }
                int c = 0; for (boolean b : inf) if (b) c++;
                if (c < bestCount || (c == bestCount && u < best)) { bestCount = c; best = u; }
            }
            same(best, Layer5Problems.lc928MinimizeMalwareSpreadII(copy(g), copy(init)), g, init);
        }
    }

    // 992 Subarrays with K Different Integers: count the different values of every stretch
    static void p992() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[] a = ia(n, 1, t % 2 == 0 ? 3 : n);
            int k = ri(1, t % 2 == 0 ? Math.min(3, n) : n);
            int c = 0;
            for (int l = 0; l < n; l++) { Set<Integer> s = new HashSet<>(); for (int r = l; r < n; r++) { s.add(a[r]); if (s.size() == k) c++; } }
            same(c, Layer5Problems.lc992SubarraysWithKDifferentIntegers(copy(a), k), a, k);
        }
    }

    // 1074 Number of Submatrices That Sum to Target: add up every rectangle directly
    static void p1074() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, 6), c = ri(1, 6);
            int[][] g = grid(r, c, t % 4 == 3 ? -1000 : -2, t % 4 == 3 ? 1000 : 2);
            int target = t % 4 == 3 ? g[ri(0, r - 1)][ri(0, c - 1)] : ri(-3, 3);
            int cnt = 0;
            for (int a = 0; a < r; a++) for (int b = a; b < r; b++) for (int x = 0; x < c; x++) for (int y = x; y < c; y++) {
                long s = 0; for (int i = a; i <= b; i++) for (int j = x; j <= y; j++) s += g[i][j];
                if (s == target) cnt++;
            }
            same(cnt, Layer5Problems.lc1074NumberOfSubmatricesThatSumToTarget(copy(g), target), g, target);
        }
    }

    // 1311 Get Watched Videos by Your Friends: breadth-first distances, count the videos of those at the level, sort
    static void p1311() {
        String[] names = {"a", "b", "c", "ab", "ba", "bb", "abc"};
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 12), pct = ri(10, 40);
            List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (ri(1, 100) <= pct) { adj.get(i).add(j); adj.get(j).add(i); }
            int[][] fr = new int[n][];
            for (int i = 0; i < n; i++) { Collections.shuffle(adj.get(i), rnd); fr[i] = arr(adj.get(i)); }
            List<List<String>> wv = new ArrayList<>();
            for (int i = 0; i < n; i++) { Set<String> s = new LinkedHashSet<>(); int m = ri(1, 3); while (s.size() < m) s.add(names[ri(0, names.length - 1)]); wv.add(new ArrayList<>(s)); }
            int id = ri(0, n - 1), level = ri(1, Math.min(n, 4));
            int[] d = new int[n]; Arrays.fill(d, -1); d[id] = 0;
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(id);
            while (!q.isEmpty()) { int u = q.poll(); for (int v : adj.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } }
            Map<String, Integer> cnt = new HashMap<>();
            for (int i = 0; i < n; i++) if (d[i] == level) for (String v : wv.get(i)) cnt.merge(v, 1, Integer::sum);
            List<String> want = new ArrayList<>(cnt.keySet());
            want.sort((x, y) -> !cnt.get(x).equals(cnt.get(y)) ? cnt.get(x) - cnt.get(y) : x.compareTo(y));
            same(want, Layer5Problems.lc1311GetWatchedVideosByYourFriends(wv, copy(fr), id, level), wv, fr, id, level);
        }
    }

    // 1383 Maximum Performance of a Team: try every team of at most k, then reduce the best
    static void p1383() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10), k = ri(1, n);
            int[] sp = ia(n, 1, t % 3 == 0 ? 10 : 100_000), ef = ia(n, 1, t % 3 == 0 ? 10 : 100_000_000);
            long best = 0;
            for (int m = 1; m < (1 << n); m++) {
                if (Integer.bitCount(m) > k) continue;
                long s = 0; int lo = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { s += sp[i]; lo = Math.min(lo, ef[i]); }
                best = Math.max(best, s * lo);
            }
            same(best % 1_000_000_007L, Layer5Problems.lc1383MaximumPerformanceOfATeam(n, copy(sp), copy(ef), k), n, sp, ef, k);
        }
    }

    // 1397 Find All Good Strings: walk every string from s1 to s2 and test it for the evil word; for long strings
    // with evil one letter at an end of the alphabet the answer is 25^n
    static void p1397() {
        String al = "abcdefghijklmnopqrstuvwxyz";
        for (int t = 0; t < 320; t++) {
            int n = t < 300 ? ri(1, 3) : 4;
            String a = rs(n, al), b = rs(n, al);
            if (a.compareTo(b) > 0) { String s = a; a = b; b = s; }
            if (t % 10 == 0) b = a;
            String evil = t % 3 == 0 ? rs(1, al) : t % 3 == 1 ? rs(2, al) : (n >= 2 ? a.substring(0, 2) : rs(ri(1, 3), al));
            char[] cur = a.toCharArray(); long cnt = 0;
            while (true) {
                String s = new String(cur);
                if (!s.contains(evil)) cnt++;
                if (s.equals(b)) break;
                int i = n - 1; while (cur[i] == 'z') { cur[i] = 'a'; i--; } cur[i]++;
            }
            same(cnt, Layer5Problems.lc1397FindAllGoodStrings(n, a, b, evil), n, a, b, evil);
        }
        for (int n : new int[]{5, 50, 499, 500}) {
            long want = java.math.BigInteger.valueOf(25).modPow(java.math.BigInteger.valueOf(n), java.math.BigInteger.valueOf(1_000_000_007L)).longValue();
            String as = "a".repeat(n), zs = "z".repeat(n);
            same(want, Layer5Problems.lc1397FindAllGoodStrings(n, as, zs, "z"), n, "a..a", "z..z", "z");
            same(want, Layer5Problems.lc1397FindAllGoodStrings(n, as, zs, "a"), n, "a..a", "z..z", "a");
        }
    }

    // 1406 Stone Game III: the full game tree, each player maximising their own lead
    static int lead1406(int[] v, int i) {
        if (i >= v.length) return 0;
        int best = Integer.MIN_VALUE, took = 0;
        for (int x = 0; x < 3 && i + x < v.length; x++) { took += v[i + x]; best = Math.max(best, took - lead1406(v, i + x + 1)); }
        return best;
    }
    static void p1406() {
        for (int t = 0; t < 400; t++) {
            int[] v = ia(ri(1, 12), t % 3 == 0 ? -1000 : -3, t % 3 == 0 ? 1000 : 3);
            int d = lead1406(v, 0);
            same(d > 0 ? "Alice" : d < 0 ? "Bob" : "Tie", Layer5Problems.lc1406StoneGameIII(copy(v)), v);
        }
    }

    // 1563 Stone Game V: plain recursion over every split of every row piece
    static long play1563(int[] v, int i, int j) {
        if (i == j) return 0;
        long best = 0;
        for (int k = i; k < j; k++) {
            long l = 0, r = 0; for (int x = i; x <= k; x++) l += v[x]; for (int x = k + 1; x <= j; x++) r += v[x];
            if (l < r) best = Math.max(best, l + play1563(v, i, k));
            else if (l > r) best = Math.max(best, r + play1563(v, k + 1, j));
            else best = Math.max(best, l + Math.max(play1563(v, i, k), play1563(v, k + 1, j)));
        }
        return best;
    }
    static void p1563() {
        for (int t = 0; t < 300; t++) {
            int[] v = ia(ri(1, 9), 1, t % 3 == 0 ? 1_000_000 : 6);
            same(play1563(v, 0, v.length - 1), Layer5Problems.lc1563StoneGameV(copy(v)), v);
        }
    }

    // 1626 Best Team With No Conflicts: try every team and reject any with a younger player scoring above an older one
    static void p1626() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] sc = ia(n, 1, t % 3 == 0 ? 1_000_000 : 8), ag = ia(n, 1, t % 3 == 0 ? 1000 : 5);
            long best = 0;
            for (int m = 0; m < (1 << n); m++) {
                boolean ok = true; long s = 0;
                for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) {
                    s += sc[i];
                    for (int j = 0; j < n; j++) if ((m >> j & 1) == 1 && ag[i] < ag[j] && sc[i] > sc[j]) { ok = false; break; }
                }
                if (ok) best = Math.max(best, s);
            }
            same(best, Layer5Problems.lc1626BestTeamWithNoConflicts(copy(sc), copy(ag)), sc, ag);
        }
    }

    // 1687 Delivering Boxes from Storage to Ports: try every way to cut the boxes into trips; a trip costs one move
    // per change of port along it, one to the first port and one back
    static void p1687() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 11), ports = ri(1, 3), maxW = ri(1, 10), maxB = ri(1, n);
            int[][] bx = new int[n][]; for (int i = 0; i < n; i++) bx[i] = new int[]{ri(1, ports), ri(1, maxW)};
            int best = Integer.MAX_VALUE;
            for (int m = 0; m < (1 << (n - 1)); m++) {
                int start = 0, trips = 0; boolean ok = true;
                for (int i = 1; i <= n && ok; i++) if (i == n || (m >> (i - 1) & 1) == 1) {
                    long w = 0; for (int x = start; x < i; x++) w += bx[x][1];
                    if (i - start > maxB || w > maxW) ok = false;
                    trips += 2; for (int x = start + 1; x < i; x++) if (bx[x][0] != bx[x - 1][0]) trips++;
                    start = i;
                }
                if (ok) best = Math.min(best, trips);
            }
            same(best, Layer5Problems.lc1687DeliveringBoxesFromStorageToPorts(copy(bx), ports, maxB, maxW), bx, ports, maxB, maxW);
        }
    }

    // 1691 Maximum Height by Stacking Cuboids: search over every box in each of its six turns, a box going on top
    // when each side is at most the side below
    static int[][] TURNS1691 = {{0, 1, 2}, {0, 2, 1}, {1, 0, 2}, {1, 2, 0}, {2, 0, 1}, {2, 1, 0}};
    static int stack1691(int[][] c, int mask, int last, int o, Map<Integer, Integer> memo) {
        int key = (mask * 8 + last) * 8 + o;
        Integer m = memo.get(key); if (m != null) return m;
        int[] lo = c[last]; int[] tl = TURNS1691[o];
        int best = 0;
        for (int j = 0; j < c.length; j++) if ((mask >> j & 1) == 0) for (int p = 0; p < 6; p++) {
            int[] tp = TURNS1691[p];
            if (c[j][tp[0]] <= lo[tl[0]] && c[j][tp[1]] <= lo[tl[1]] && c[j][tp[2]] <= lo[tl[2]])
                best = Math.max(best, c[j][tp[2]] + stack1691(c, mask | 1 << j, j, p, memo));
        }
        memo.put(key, best);
        return best;
    }
    static void p1691() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7);
            int[][] c = grid(n, 3, 1, t % 3 == 0 ? 100 : 5);
            Map<Integer, Integer> memo = new HashMap<>(); int best = 0;
            for (int i = 0; i < n; i++) for (int o = 0; o < 6; o++) best = Math.max(best, c[i][TURNS1691[o][2]] + stack1691(c, 1 << i, i, o, memo));
            same(best, Layer5Problems.lc1691MaximumHeightByStackingCuboids(copy(c)), c);
        }
    }

    // 1735 Count Ways to Make Array With Product: ordered factorisations built one place at a time over the
    // divisors of k; for n = 10^4 the closed forms of a prime, a prime square and two primes
    static long ways1735(int n, int k) {
        List<Integer> ds = new ArrayList<>(); for (int d = 1; d <= k; d++) if (k % d == 0) ds.add(d);
        long[] f = new long[ds.size()]; Arrays.fill(f, 1);
        for (int step = 1; step < n; step++) {
            long[] g = new long[ds.size()];
            for (int i = 0; i < ds.size(); i++) for (int j = 0; j <= i; j++) if (ds.get(i) % ds.get(j) == 0) g[i] = (g[i] + f[j]) % 1_000_000_007L;
            f = g;
        }
        return f[ds.size() - 1];
    }
    static void p1735() {
        for (int t = 0; t < 150; t++) {
            int[][] q = new int[ri(1, 4)][];
            for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(1, 40), t % 3 == 0 ? ri(1, 10_000) : ri(1, 300)};
            int[] want = new int[q.length];
            for (int i = 0; i < q.length; i++) want[i] = (int) ways1735(q[i][0], q[i][1]);
            same(want, Layer5Problems.lc1735CountWaysToMakeArrayWithProduct(copy(q)), q);
        }
        long M = 1_000_000_007L, n = 10_000;
        int[][] q = {{10_000, 1}, {10_000, 9973}, {10_000, 9409}, {10_000, 9991}, {1, 10_000}, {10_000, 2}, {2, 10_000}};
        int[] want = {1, (int) n, (int) (n * (n + 1) / 2 % M), (int) (n * n % M), 1, (int) n, (int) ways1735(2, 10_000)};
        same(want, Layer5Problems.lc1735CountWaysToMakeArrayWithProduct(copy(q)), q);
    }

    // 1851 Minimum Interval to Include Each Query: for each query look at every interval
    static void p1851() {
        for (int t = 0; t < 400; t++) {
            boolean big = t % 4 == 3;
            int top = big ? 10_000_000 : 30;
            int[][] iv = new int[ri(1, 12)][];
            for (int i = 0; i < iv.length; i++) { int a = ri(1, top), b = ri(1, top); if (big && rb()) { a = ri(top - 20, top); b = ri(1, top); } iv[i] = new int[]{Math.min(a, b), Math.max(a, b)}; }
            int[] q = ia(ri(1, 12), 1, top + (big ? 0 : 5));
            if (big) for (int i = 0; i < q.length; i += 2) q[i] = ri(top - 20, top);
            int[] want = new int[q.length];
            for (int i = 0; i < q.length; i++) {
                int b = -1;
                for (int[] x : iv) if (x[0] <= q[i] && q[i] <= x[1]) { int len = x[1] - x[0] + 1; if (b < 0 || len < b) b = len; }
                want[i] = b;
            }
            int[][] ivc = copy(iv);
            same(want, Layer5Problems.lc1851MinimumIntervalToIncludeEachQuery(ivc, copy(q)), iv, q);
        }
    }

    // ---- 43 problems, Layer5Problems.java lines 3216 to 4850
    static final long MOD56 = 1_000_000_007L;

    // 1857 Largest Color Value in a Directed Graph: a colour walk finds a cycle, else every path is walked with colour counts
    static int ref1857(String colors, int[][] edges) {
        int n = colors.length();
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayList<>());
        for (int[] e : edges) out.get(e[0]).add(e[1]);
        int[] state = new int[n];
        for (int s = 0; s < n; s++) if (cyc1857(s, out, state)) return -1;
        int[] best = {0};
        for (int s = 0; s < n; s++) walk1857(s, out, colors, new int[26], best);
        return best[0];
    }
    static boolean cyc1857(int v, List<List<Integer>> out, int[] state) {
        if (state[v] == 1) return true;
        if (state[v] == 2) return false;
        state[v] = 1;
        for (int w : out.get(v)) if (cyc1857(w, out, state)) return true;
        state[v] = 2;
        return false;
    }
    static void walk1857(int v, List<List<Integer>> out, String colors, int[] cnt, int[] best) {
        int c = colors.charAt(v) - 'a';
        cnt[c]++;
        best[0] = Math.max(best[0], cnt[c]);
        for (int w : out.get(v)) walk1857(w, out, colors, cnt, best);
        cnt[c]--;
    }
    static void p1857() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8), m = ri(0, 12);
            int[] lab = perm(n);
            int[][] e = new int[m][];
            boolean dag = t % 3 != 0;
            for (int i = 0; i < m; i++) {
                int u = ri(0, n - 1), v = ri(0, n - 1);
                if (dag) { if (u == v) { if (n == 1) { e = Arrays.copyOf(e, i); break; } v = (u + 1) % n; } if (u > v) { int x = u; u = v; v = x; } e[i] = new int[]{lab[u], lab[v]}; }
                else e[i] = new int[]{u, v};
            }
            String colors = rs(n, t % 2 == 0 ? "ab" : "abcz");
            same(ref1857(colors, e), Layer5Problems.lc1857LargestColorValueInADirectedGraph(colors, copy(e)), colors, e);
        }
        same(-1, Layer5Problems.lc1857LargestColorValueInADirectedGraph("a", new int[][]{{0, 0}}), "a", "self loop");
        same(1, Layer5Problems.lc1857LargestColorValueInADirectedGraph("a", new int[0][]), "a", "no edges");
    }

    // 1866 Number of Ways to Rearrange Sticks With K Sticks Visible: every permutation counted for small n; coefficients of x(x+1)...(x+n-1) for larger n
    static long[] perms1866(int n) {                 // count of permutations of n by number of left-to-right maxima
        long[] out = new long[n + 1];
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        while (true) {
            int vis = 0, mx = -1;
            for (int x : a) if (x > mx) { mx = x; vis++; }
            out[vis]++;
            int i = n - 2;
            while (i >= 0 && a[i] >= a[i + 1]) i--;
            if (i < 0) break;
            int j = n - 1;
            while (a[j] <= a[i]) j--;
            int x = a[i]; a[i] = a[j]; a[j] = x;
            for (int l = i + 1, r = n - 1; l < r; l++, r--) { x = a[l]; a[l] = a[r]; a[r] = x; }
        }
        return out;
    }
    static long[] poly1866(int n) {                  // coefficients of x(x+1)...(x+n-1) modulo the prime
        long[] c = {1};
        for (int i = 0; i < n; i++) {
            long[] d = new long[c.length + 1];
            for (int j = 0; j < c.length; j++) { d[j + 1] = (d[j + 1] + c[j]) % MOD56; d[j] = (d[j] + c[j] * i) % MOD56; }
            c = d;
        }
        return c;
    }
    static void p1866() {
        for (int n = 1; n <= 8; n++) {
            long[] w = perms1866(n);
            for (int k = 1; k <= n; k++) same(w[k] % MOD56, Layer5Problems.lc1866NumberOfWaysToRearrangeSticksWithKSticksVisible(n, k), n, k);
        }
        for (int t = 0; t < 300; t++) {
            int n = t < 6 ? 1000 - t : ri(1, 120);
            long[] c = poly1866(n);
            int k = t % 10 == 0 ? n : t % 10 == 1 ? 1 : ri(1, n);
            same(c[k], Layer5Problems.lc1866NumberOfWaysToRearrangeSticksWithKSticksVisible(n, k), n, k);
        }
    }

    // 2104 Sum of Subarray Ranges: every stretch with a running largest and smallest
    static void p2104() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 30, -1_000_000_000, 1_000_000_000) : t % 3 == 1 ? ia(1, 30, -3, 3) : ia(1, 30, 999_999_990, 1_000_000_000);
            if (t % 7 == 0) for (int i = 0; i < a.length; i++) a[i] = rb() ? 1_000_000_000 : -1_000_000_000;
            long sum = 0;
            for (int i = 0; i < a.length; i++) { long mx = a[i], mn = a[i]; for (int j = i; j < a.length; j++) { mx = Math.max(mx, a[j]); mn = Math.min(mn, a[j]); sum += mx - mn; } }
            same(sum, Layer5Problems.lc2104SumOfSubarrayRanges(copy(a)), a);
        }
    }

    // 2192 All Ancestors of a Node in a Directed Acyclic Graph: for each node, a walk backwards along the edges
    static void p2192() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[] lab = perm(n);
            Set<List<Integer>> seen = new LinkedHashSet<>();
            int m = ri(0, n * (n - 1) / 2);
            for (int i = 0; i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; if (u > v) { int x = u; u = v; v = x; } seen.add(Arrays.asList(lab[u], lab[v])); }
            int[][] e = new int[seen.size()][]; int q = 0;
            for (List<Integer> p : seen) e[q++] = new int[]{p.get(0), p.get(1)};
            List<List<Integer>> exp = new ArrayList<>();
            for (int target = 0; target < n; target++) {
                boolean[] r = new boolean[n]; Deque<Integer> st = new ArrayDeque<>(); st.push(target);
                while (!st.isEmpty()) { int v = st.pop(); for (int[] x : e) if (x[1] == v && !r[x[0]]) { r[x[0]] = true; st.push(x[0]); } }
                List<Integer> l = new ArrayList<>(); for (int i = 0; i < n; i++) if (r[i]) l.add(i);
                exp.add(l);
            }
            same(exp, Layer5Problems.lc2192AllAncestorsOfANodeInADirectedAcyclicGraph(n, copy(e)), n, e);
        }
    }

    // 2281 Sum of Total Strength of Wizards: every stretch with a running minimum and sum, reduced modulo the prime
    static void p2281() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, t % 10 == 0 ? 300 : 40, 1, 1_000_000_000) : t % 3 == 1 ? ia(1, 40, 1, 5) : ia(1, 40, 999_999_000, 1_000_000_000);
            long total = 0;
            for (int i = 0; i < a.length; i++) { long mn = Long.MAX_VALUE, s = 0; for (int j = i; j < a.length; j++) { mn = Math.min(mn, a[j]); s += a[j]; total = (total + (mn % MOD56) * (s % MOD56)) % MOD56; } }
            same(total, Layer5Problems.lc2281SumOfTotalStrengthOfWizards(copy(a)), a);
        }
    }

    // 2316 Count Unreachable Pairs of Nodes in an Undirected Graph: a search from every node, counting pairs not found
    static void p2316() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            Set<List<Integer>> s = new LinkedHashSet<>();
            int m = ri(0, n);
            for (int i = 0; i < m && n > 1; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; if (s.contains(Arrays.asList(v, u))) continue; s.add(Arrays.asList(u, v)); }
            int[][] e = new int[s.size()][]; int q = 0;
            for (List<Integer> p : s) e[q++] = new int[]{p.get(0), p.get(1)};
            long cnt = 0;
            for (int a = 0; a < n; a++) {
                boolean[] r = new boolean[n]; r[a] = true; Deque<Integer> st = new ArrayDeque<>(); st.push(a);
                while (!st.isEmpty()) { int v = st.pop(); for (int[] x : e) { int w = x[0] == v ? x[1] : x[1] == v ? x[0] : -1; if (w >= 0 && !r[w]) { r[w] = true; st.push(w); } } }
                for (int b = a + 1; b < n; b++) if (!r[b]) cnt++;
            }
            same(cnt, Layer5Problems.lc2316CountUnreachablePairsOfNodesInAnUndirectedGraph(n, copy(e)), n, e);
        }
        same(100000L * 99999 / 2, Layer5Problems.lc2316CountUnreachablePairsOfNodesInAnUndirectedGraph(100000, new int[0][]), 100000, "no edges");
        same(100000L * 99999 / 2 - 1, Layer5Problems.lc2316CountUnreachablePairsOfNodesInAnUndirectedGraph(100000, new int[][]{{5, 99999}}), 100000, "one edge");
    }

    // 2338 Count the Number of Ideal Arrays: a table by length of how many arrays end at each value, summed over divisors
    static long ref2338(int n, int maxV) {
        long[] w = new long[maxV + 1];
        for (int v = 1; v <= maxV; v++) w[v] = 1;
        for (int len = 2; len <= n; len++) {
            long[] nx = new long[maxV + 1];
            for (int v = 1; v <= maxV; v++) if (w[v] != 0) for (int u = v; u <= maxV; u += v) nx[u] = (nx[u] + w[v]) % MOD56;
            w = nx;
        }
        long s = 0; for (long x : w) s = (s + x) % MOD56; return s;
    }
    static void p2338() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 30), mv = ri(1, 60);
            same(ref2338(n, mv), Layer5Problems.lc2338CountTheNumberOfIdealArrays(n, mv), n, mv);
        }
        int[][] big = {{1000, 300}, {10000, 40}, {2, 10000}, {3, 10000}, {10000, 1}, {5000, 64}, {9999, 128}};
        for (int[] c : big) same(ref2338(c[0], c[1]), Layer5Problems.lc2338CountTheNumberOfIdealArrays(c[0], c[1]), c[0], c[1]);
    }

    // 2407 Longest Increasing Subsequence II: the quadratic table over earlier smaller values within k
    static void p2407() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 4 == 0 ? ia(1, 60, 1, 100000) : ia(1, 30, 1, 30);
            int k = t % 4 == 0 ? ri(1, 100000) : ri(1, 10);
            int[] d = new int[a.length]; int best = 0;
            for (int i = 0; i < a.length; i++) { d[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i] && a[i] - a[j] <= k) d[i] = Math.max(d[i], d[j] + 1); best = Math.max(best, d[i]); }
            same(best, Layer5Problems.lc2407LongestIncreasingSubsequenceII(copy(a), k), a, k);
        }
    }

    // 2471 Minimum Number of Operations to Sort a Binary Tree by Level: each level sorted by selection, counting the swaps that move something
    static Layer2.TreeNode tree2471(int n, int[] vals, int[] at) {
        if (n == 0) return null;
        int left = ri(0, n - 1);
        Layer2.TreeNode r = new Layer2.TreeNode(vals[at[0]++]);
        r.left = tree2471(left, vals, at); r.right = tree2471(n - 1 - left, vals, at);
        return r;
    }
    static List<List<Integer>> levels2471(Layer2.TreeNode root) {
        List<List<Integer>> out = new ArrayList<>();
        List<Layer2.TreeNode> cur = new ArrayList<>(); if (root != null) cur.add(root);
        while (!cur.isEmpty()) {
            List<Integer> l = new ArrayList<>(); List<Layer2.TreeNode> nx = new ArrayList<>();
            for (Layer2.TreeNode x : cur) { l.add(x.val); if (x.left != null) nx.add(x.left); if (x.right != null) nx.add(x.right); }
            out.add(l); cur = nx;
        }
        return out;
    }
    static void p2471() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 30);
            int[] vals = t % 3 == 0 ? distinct(n, 1, 100000) : distinct(n, 1, n + 3);
            Layer2.TreeNode root = tree2471(n, vals, new int[1]);
            int swaps = 0;
            for (List<Integer> l : levels2471(root)) {
                int[] a = arr(l);
                for (int i = 0; i < a.length; i++) { int m = i; for (int j = i + 1; j < a.length; j++) if (a[j] < a[m]) m = j; if (m != i) { int x = a[i]; a[i] = a[m]; a[m] = x; swaps++; } }
            }
            same(swaps, Layer5Problems.lc2471MinimumNumberOfOperationsToSortABinaryTreeByLevel(copyTree(root)), levels(root));
        }
    }

    // 2583 Kth Largest Sum in a Binary Tree: level sums by a plain level walk, sorted from largest
    static void p2583() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 40);
            Layer2.TreeNode root = rtree(n, t % 2 == 0 ? 1 : 999_000, 1_000_000);
            List<Long> sums = new ArrayList<>();
            for (List<Integer> l : levels2471(root)) { long s = 0; for (int v : l) s += v; sums.add(s); }
            sums.sort(Collections.reverseOrder());
            int k = ri(1, n);
            long exp = k <= sums.size() ? sums.get(k - 1) : -1;
            same(exp, Layer5Problems.lc2583KthLargestSumInABinaryTree(copyTree(root), k), levels(root), k);
        }
    }

    // 2818 Apply Operations to Maximize Score: every stretch's multiplier found directly, the k largest multiplied
    static int pscore2818(int x) { int c = 0; for (int p = 2; (long) p * p <= x; p++) if (x % p == 0) { c++; while (x % p == 0) x /= p; } if (x > 1) c++; return c; }
    static void p2818() {
        int[] pool = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 15, 30, 42, 60, 97, 210, 2310, 30030, 99991, 100000, 65536, 46189};
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = t % 3 == 0 ? ri(1, 100000) : pool[ri(0, t % 3 == 1 ? 9 : pool.length - 1)];
            List<Long> mult = new ArrayList<>();
            for (int l = 0; l < n; l++) { int bi = l; for (int r = l; r < n; r++) { if (pscore2818(a[r]) > pscore2818(a[bi])) bi = r; mult.add((long) a[bi]); } }
            mult.sort(Collections.reverseOrder());
            int k = t % 5 == 0 ? mult.size() : ri(1, mult.size());
            long res = 1;
            for (int i = 0; i < k; i++) res = res * mult.get(i) % MOD56;
            same(res, Layer5Problems.lc2818ApplyOperationsToMaximizeScore(list(a), k), a, k);
        }
    }

    // 2846 Minimum Edge Weight Equilibrium Queries in a Tree: the path found by parents from one end, its weights counted
    static void p2846() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 15);
            int[][] te = treeEdges(n); int[] lab = perm(n);
            int[][] e = new int[te.length][];
            for (int i = 0; i < te.length; i++) e[i] = new int[]{lab[te[i][0]], lab[te[i][1]], t % 2 == 0 ? ri(1, 3) : ri(1, 26)};
            int qn = ri(1, 10);
            int[][] q = new int[qn][];
            for (int i = 0; i < qn; i++) q[i] = new int[]{ri(0, n - 1), ri(0, n - 1)};
            int[] exp = new int[qn];
            for (int i = 0; i < qn; i++) {
                int a = q[i][0], b = q[i][1];
                int[] par = new int[n], pw = new int[n]; Arrays.fill(par, -2); par[a] = -1;
                Deque<Integer> dq = new ArrayDeque<>(); dq.add(a);
                while (!dq.isEmpty()) { int v = dq.poll(); for (int[] x : e) { int w = x[0] == v ? x[1] : x[1] == v ? x[0] : -1; if (w >= 0 && par[w] == -2) { par[w] = v; pw[w] = x[2]; dq.add(w); } } }
                int[] cnt = new int[27]; int len = 0, most = 0;
                for (int v = b; v != a; v = par[v]) { cnt[pw[v]]++; len++; most = Math.max(most, cnt[pw[v]]); }
                exp[i] = len - most;
            }
            same(exp, Layer5Problems.lc2846MinimumEdgeWeightEquilibriumQueriesInATree(n, copy(e), copy(q)), n, e, q);
        }
    }

    // 2916 Subarrays Distinct Element Sum of Squares II: every stretch with a growing set
    static void p2916() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 40, 1, 100000) : ia(1, 40, 1, t % 3 == 1 ? 3 : 8);
            long total = 0;
            for (int i = 0; i < a.length; i++) { Set<Integer> s = new HashSet<>(); for (int j = i; j < a.length; j++) { s.add(a[j]); total = (total + (long) s.size() * s.size()) % MOD56; } }
            same(total, Layer5Problems.lc2916SubarraysDistinctElementSumOfSquaresII(copy(a)), a);
        }
        int[] big = new int[100000]; for (int i = 0; i < big.length; i++) big[i] = i + 1;
        long exp = 0; for (long len = 1; len <= 100000; len++) exp = (exp + (100001 - len) % MOD56 * (len * len % MOD56)) % MOD56;
        same(exp, Layer5Problems.lc2916SubarraysDistinctElementSumOfSquaresII(big), "1..100000");
    }

    // 2945 Find Maximum Non-decreasing Array Length: every way of cutting the row into pieces, keeping those whose sums never fall
    static void p2945() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 13, 1, 100000) : ia(1, 13, 1, t % 3 == 1 ? 3 : 10);
            int n = a.length, best = 0;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                long prev = Long.MIN_VALUE, s = 0; int pieces = 0; boolean ok = true;
                for (int i = 0; i < n; i++) { s += a[i]; if (i == n - 1 || (mask >> i & 1) == 1) { if (s < prev) { ok = false; break; } prev = s; s = 0; pieces++; } }
                if (ok) best = Math.max(best, pieces);
            }
            same(best, Layer5Problems.lc2945FindMaximumNonDecreasingArrayLength(copy(a)), a);
        }
    }

    // 2949 Count Beautiful Substrings II: every stretch counted by vowels and consonants
    static void p2949() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 50, t % 2 == 0 ? "ab" : "aeioubxz");
            int k = t % 4 == 0 ? ri(1, 1000) : ri(1, 12);
            long cnt = 0;
            for (int i = 0; i < s.length(); i++) { int v = 0, c = 0; for (int j = i; j < s.length(); j++) { if ("aeiou".indexOf(s.charAt(j)) >= 0) v++; else c++; if (v == c && ((long) v * c) % k == 0) cnt++; } }
            same(cnt, Layer5Problems.lc2949CountBeautifulSubstringsII(s, k), s, k);
        }
    }

    // 3026 Maximum Good Subarray Sum: every pair of ends whose values differ by exactly k
    static void p3026() {
        for (int t = 0; t < 400; t++) {
            int[] a; int k;
            if (t % 3 == 0) { a = ia(2, 30, -1_000_000_000, 1_000_000_000); k = ri(1, 1_000_000_000); a[ri(0, a.length - 1)] = rb() ? 1_000_000_000 : -1_000_000_000; if (rb()) { int i = ri(0, a.length - 1), j = ri(0, a.length - 1); long v = (long) a[i] + (rb() ? k : -k); if (v >= -1_000_000_000 && v <= 1_000_000_000) a[j] = (int) v; } }
            else { a = ia(2, 30, -5, 5); k = ri(1, 4); }
            long best = Long.MIN_VALUE;
            for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (j > i && Math.abs((long) a[i] - a[j]) == k) best = Math.max(best, s); } }
            same(best == Long.MIN_VALUE ? 0L : best, Layer5Problems.lc3026MaximumGoodSubarraySum(copy(a), k), a, k);
        }
        same(0L, Layer5Problems.lc3026MaximumGoodSubarraySum(new int[]{1_000_000_000, 1_000_000_000}, 1_000_000_000), "equal values, no good pair");
        same(-1_000_000_000L, Layer5Problems.lc3026MaximumGoodSubarraySum(new int[]{-1_000_000_000, 0}, 1_000_000_000), "negative best");
        same(1_000_000_000L, Layer5Problems.lc3026MaximumGoodSubarraySum(new int[]{1_000_000_000, -1_000_000_000, 1_000_000_000, 0}, 1_000_000_000), "far apart");
    }

    // 3134 Find the Median of the Uniqueness Array: every stretch's distinct count, sorted, the lower middle taken
    static void p3134() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 40, 1, 100000) : ia(1, 40, 1, t % 3 == 1 ? 3 : 7);
            List<Integer> u = new ArrayList<>();
            for (int i = 0; i < a.length; i++) { Set<Integer> s = new HashSet<>(); for (int j = i; j < a.length; j++) { s.add(a[j]); u.add(s.size()); } }
            Collections.sort(u);
            same(u.get((u.size() - 1) / 2), Layer5Problems.lc3134FindTheMedianOfTheUniquenessArray(copy(a)), a);
        }
    }

    // 3251 Find the Count of Monotonic Pairs II: every never-falling first row tried place by place
    static long count3251(int[] a, int i, int prev1, int prev2) {
        if (i == a.length) return 1;
        long c = 0;
        for (int v = prev1; v <= a[i]; v++) if (a[i] - v <= prev2) c += count3251(a, i + 1, v, a[i] - v);
        return c;
    }
    static void p3251() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 4 == 0 ? ia(1, 3, 1, 60) : ia(1, 7, 1, t % 4 == 1 ? 3 : 8);
            same(count3251(a, 0, 0, Integer.MAX_VALUE) % MOD56, Layer5Problems.lc3251FindTheCountOfMonotonicPairsII(copy(a)), a);
        }
    }

    // 3256 Maximum Value Sum by Placing Three Rooks I: every three rows with every three different columns
    static long ref3256(int[][] b) {
        int r = b.length, c = b[0].length; long best = Long.MIN_VALUE;
        for (int i = 0; i < r; i++) for (int j = i + 1; j < r; j++) for (int l = j + 1; l < r; l++)
            for (int x = 0; x < c; x++) for (int y = 0; y < c; y++) for (int z = 0; z < c; z++)
                if (x != y && y != z && x != z) best = Math.max(best, (long) b[i][x] + b[j][y] + b[l][z]);
        return best;
    }
    static int[][] board3256(int t) {
        int r = ri(3, 6), c = ri(3, 6);
        return t % 3 == 0 ? grid(r, c, -1_000_000_000, 1_000_000_000) : t % 3 == 1 ? grid(r, c, -3, 3) : grid(r, c, -1_000_000_000, -999_999_990);
    }
    static void p3256() {
        for (int t = 0; t < 300; t++) { int[][] b = board3256(t); same(ref3256(b), Layer5Problems.lc3256MaximumValueSumByPlacingThreeRooksI(copy(b)), b); }
    }
    // 3257 Maximum Value Sum by Placing Three Rooks II: the same brute force over rows and columns
    static void p3257() {
        for (int t = 0; t < 300; t++) { int[][] b = board3256(t + 1); same(ref3256(b), Layer5Problems.lc3257MaximumValueSumByPlacingThreeRooksII(copy(b)), b); }
        int[][] big = new int[3][3]; for (int[] row : big) Arrays.fill(row, 1_000_000_000);
        same(3_000_000_000L, Layer5Problems.lc3257MaximumValueSumByPlacingThreeRooksII(big), "3x3 of 1e9");
    }

    // 3317 Find the Number of Possible Ways for an Event: every stage assignment for small cases; choose busy stages times onto-maps by inclusion-exclusion otherwise
    static long pow3317(long b, long e) { long r = 1; b %= MOD56; while (e > 0) { if ((e & 1) == 1) r = r * b % MOD56; b = b * b % MOD56; e >>= 1; } return r; }
    static long formula3317(int n, int x, int y) {
        long[][] ch = new long[x + 1][x + 1];
        for (int i = 0; i <= x; i++) { ch[i][0] = 1; for (int j = 1; j <= i; j++) ch[i][j] = (ch[i - 1][j - 1] + ch[i - 1][j]) % MOD56; }
        long total = 0;
        for (int k = 1; k <= Math.min(x, n); k++) {
            long onto = 0;                          // maps of n performers onto exactly these k stages
            for (int j = 0; j <= k; j++) { long term = ch[k][j] * pow3317(k - j, n) % MOD56; onto = (onto + (j % 2 == 0 ? term : MOD56 - term)) % MOD56; }
            total = (total + ch[x][k] * onto % MOD56 * pow3317(y, k)) % MOD56;
        }
        return total;
    }
    static void p3317() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), x = ri(1, 5), y = t % 3 == 0 ? ri(1, 1000) : ri(1, 4);
            int[] st = new int[n]; long total = 0;
            while (true) {
                boolean[] used = new boolean[x]; int busy = 0;
                for (int s : st) if (!used[s]) { used[s] = true; busy++; }
                total = (total + pow3317(y, busy)) % MOD56;
                int i = 0; while (i < n && st[i] == x - 1) st[i++] = 0;
                if (i == n) break; st[i]++;
            }
            same(total, Layer5Problems.lc3317FindTheNumberOfPossibleWaysForAnEvent(n, x, y), n, x, y);
        }
        for (int t = 0; t < 40; t++) {
            int n = t == 0 ? 1000 : ri(1, 1000), x = t == 0 ? 1000 : ri(1, t < 10 ? 1000 : 60), y = t == 0 ? 1000 : ri(1, 1000);
            same(formula3317(n, x, y), Layer5Problems.lc3317FindTheNumberOfPossibleWaysForAnEvent(n, x, y), n, x, y);
        }
    }

    // 3347 Maximum Frequency of an Element After Performing Operations II: every target value tried (all of them for small values, the window ends for large)
    static int score3347(int[] a, int k, int ops, long target) {
        int eqc = 0, reach = 0;
        for (int x : a) { if (x == target) eqc++; else if (Math.abs((long) x - target) <= k) reach++; }
        return eqc + Math.min(ops, reach);
    }
    static void p3347() {
        for (int t = 0; t < 400; t++) {
            int best = 0;
            int[] a; int k, ops;
            if (t % 3 != 0) {
                a = ia(1, 15, 1, 30); k = ri(0, 10); ops = ri(0, a.length);
                for (long tg = -20; tg <= 50; tg++) best = Math.max(best, score3347(a, k, ops, tg));
            } else {
                a = ia(1, 15, 1, 1_000_000_000); k = ri(0, 1_000_000_000); ops = ri(0, a.length);
                if (rb()) for (int i = 0; i < a.length; i++) a[i] = rb() ? 1_000_000_000 : ri(999_999_990, 1_000_000_000);
                if (rb()) k = ri(0, 10);
                for (int x : a) for (long d = -1; d <= 1; d++) { best = Math.max(best, score3347(a, k, ops, x + d * k)); best = Math.max(best, score3347(a, k, ops, x + d)); }
            }
            same(best, Layer5Problems.lc3347MaximumFrequencyOfAnElementAfterPerformingOperationsII(copy(a), k, ops), a, k, ops);
        }
    }

    // 3352 Count K-Reducible Numbers Less Than N: every number below the limit reduced by set-bit counts
    static void p3352() {
        for (int t = 0; t < 400; t++) {
            long n = t < 20 ? t + 1 : t % 4 == 0 ? (1L << ri(1, 14)) : rl(1, 20000);
            int k = ri(1, 5);
            long cnt = 0;
            for (long x = 1; x < n; x++) { long y = x; int r = 0; while (y != 1) { y = Long.bitCount(y); r++; } if (r <= k) cnt++; }
            String s = Long.toBinaryString(n);
            same(cnt % MOD56, Layer5Problems.lc3352CountKReducibleNumbersLessThanN(s, k), s, k);
        }
        for (int t = 0; t < 15; t++) {                   // long limits: numbers below s counted by ones with a remembered bit walk
            String s = "1" + rs(ri(0, 799), t % 2 == 0 ? "01" : "0001");
            int k = ri(1, 5), n = s.length();
            long[][][] memo = new long[n + 1][n + 2][2];
            for (long[][] x : memo) for (long[] y : x) Arrays.fill(y, -1);
            long cnt = 0;
            for (int c = 1; c <= n; c++) {
                int r = 0; for (long y = c; y != 1; y = Long.bitCount(y)) r++;
                if (r + 1 <= k) cnt = (cnt + below3352(s, 0, c, 1, memo)) % MOD56;
            }
            same(cnt, Layer5Problems.lc3352CountKReducibleNumbersLessThanN(s, k), s, k);
        }
    }
    static long below3352(String s, int pos, int need, int tight, long[][][] memo) {   // strings of the remaining length with 'need' ones, below s when tight
        if (need < 0) return 0;
        if (pos == s.length()) return need == 0 && tight == 0 ? 1 : 0;
        if (memo[pos][need][tight] >= 0) return memo[pos][need][tight];
        int lim = tight == 1 ? s.charAt(pos) - '0' : 1;
        long c = 0;
        for (int b = 0; b <= lim; b++) c = (c + below3352(s, pos + 1, need - b, tight == 1 && b == lim ? 1 : 0, memo)) % MOD56;
        return memo[pos][need][tight] = c;
    }

    // 3435 Frequencies of Shortest Supersequences: every string over the used letters by length until some contain all words, their letter counts collected
    static boolean sub3435(String w, char[] s) { int i = 0; for (char c : s) if (i < w.length() && w.charAt(i) == c) i++; return i == w.length(); }
    static void p3435() {
        for (int t = 0; t < 250; t++) {
            int m = ri(1, 4);
            List<Character> pool = new ArrayList<>(); for (char c = 'a'; c <= 'p'; c++) pool.add(c);
            Collections.shuffle(pool, rnd);
            char[] lets = new char[m]; for (int i = 0; i < m; i++) lets[i] = pool.get(i);
            Set<String> ws = new LinkedHashSet<>();
            int wn = ri(1, 6);
            for (int i = 0; i < wn; i++) ws.add("" + lets[ri(0, m - 1)] + lets[ri(0, m - 1)]);
            String[] words = ws.toArray(new String[0]);
            Set<Character> used = new TreeSet<>(); for (String w : words) for (char c : w.toCharArray()) used.add(c);
            char[] u = new char[used.size()]; int q = 0; for (char c : used) u[q++] = c;
            Set<List<Integer>> found = new HashSet<>();
            for (int len = u.length; found.isEmpty(); len++) {
                int[] idx = new int[len]; char[] s = new char[len];
                while (true) {
                    for (int i = 0; i < len; i++) s[i] = u[idx[i]];
                    boolean ok = true; for (String w : words) if (!sub3435(w, s)) { ok = false; break; }
                    if (ok) { List<Integer> c = new ArrayList<>(Collections.nCopies(26, 0)); for (char ch : s) c.set(ch - 'a', c.get(ch - 'a') + 1); found.add(c); }
                    int i = 0; while (i < len && idx[i] == u.length - 1) idx[i++] = 0;
                    if (i == len) break; idx[i]++;
                }
            }
            same(sortedLists(found, false), sortedLists(Layer5Problems.lc3435FrequenciesOfShortestSupersequences(copy(words)), false), words);
        }
    }

    // 3454 Separate Squares II: union area counted cell by cell on a unit grid, the line placed inside the row where half is reached
    static double ref3454(int[][] sq) {
        int top = 0, right = 0;
        for (int[] s : sq) { top = Math.max(top, s[1] + s[2]); right = Math.max(right, s[0] + s[2]); }
        int[] w = new int[top];
        for (int y = 0; y < top; y++) for (int x = 0; x < right; x++) {
            boolean in = false; for (int[] s : sq) if (x >= s[0] && x < s[0] + s[2] && y >= s[1] && y < s[1] + s[2]) { in = true; break; }
            if (in) w[y]++;
        }
        double total = 0; for (int v : w) total += v;
        double half = total / 2, sofar = 0;
        for (int y = 0; y < top; y++) { if (w[y] > 0 && sofar + w[y] >= half) return y + (half - sofar) / w[y]; sofar += w[y]; }
        return top;
    }
    static void p3454() {
        for (int t = 0; t < 400; t++) {
            int cnt = ri(1, 5);
            int[][] sq = new int[cnt][];
            for (int i = 0; i < cnt; i++) sq[i] = new int[]{ri(0, 8), t % 4 == 0 ? ri(0, 20) : ri(0, 8), ri(1, 4)};
            double exp = ref3454(sq);
            if (t % 3 == 0) {
                int f = t % 2 == 0 ? 100_000_000 : 1000;
                int[][] big = copy(sq); for (int[] s : big) { s[0] *= f; s[1] *= f; s[2] *= f; }
                double got = Layer5Problems.lc3454SeparateSquaresII(copy(big));
                check(Math.abs(got - exp * f) <= 1e-5 * Math.max(1, exp * f) , "input", big, "expected", exp * f, "got", got);
            } else {
                double got = Layer5Problems.lc3454SeparateSquaresII(copy(sq));
                check(Math.abs(got - exp) <= 1e-6, "input", sq, "expected", exp, "got", got);
            }
        }
    }

    // 3489 Zero Array Transformation IV: for each count of leading queries, every subset of the queries covering each place is tried
    static void p3489() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 5), qn = ri(1, 8);
            int[] a = ia(n, 0, t % 3 == 0 ? 2 : 8);
            int[][] q = new int[qn][];
            for (int i = 0; i < qn; i++) { int l = ri(0, n - 1), r = ri(l, n - 1); q[i] = new int[]{l, r, ri(1, 4)}; }
            int exp = -1;
            for (int p = 0; p <= qn && exp < 0; p++) {
                boolean all = true;
                for (int i = 0; i < n && all; i++) {
                    List<Integer> cov = new ArrayList<>(); for (int j = 0; j < p; j++) if (q[j][0] <= i && i <= q[j][1]) cov.add(q[j][2]);
                    boolean ok = false;
                    for (int mask = 0; mask < (1 << cov.size()) && !ok; mask++) { int s = 0; for (int b = 0; b < cov.size(); b++) if ((mask >> b & 1) == 1) s += cov.get(b); ok = s == a[i]; }
                    all = ok;
                }
                if (all) exp = p;
            }
            same(exp, Layer5Problems.lc3489ZeroArrayTransformationIV(copy(a), copy(q)), a, q);
        }
    }

    // 3493 Properties Graph: shared distinct values counted with sets, parts found by repeated relabelling
    static void p3493() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9), m = ri(1, 5);
            int[][] pr = grid(n, m, 1, t % 2 == 0 ? 4 : 10);
            int k = ri(1, m);
            int[] lab = new int[n]; for (int i = 0; i < n; i++) lab[i] = i;
            boolean changed = true;
            while (changed) {
                changed = false;
                for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j && lab[i] != lab[j]) {
                    Set<Integer> a = new HashSet<>(list(pr[i])), b = new HashSet<>(list(pr[j])); a.retainAll(b);
                    if (a.size() >= k) { int lo = Math.min(lab[i], lab[j]), hi = Math.max(lab[i], lab[j]); for (int x = 0; x < n; x++) if (lab[x] == hi) lab[x] = lo; changed = true; }
                }
            }
            Set<Integer> parts = new HashSet<>(); for (int l : lab) parts.add(l);
            same(parts.size(), Layer5Problems.lc3493PropertiesGraph(copy(pr), k), pr, k);
        }
    }

    // 3519 Count Numbers with Non-Decreasing Digits: a plain loop for small limits; a remembered digit walk with a tight flag for long ones
    static boolean nd3519(long x, int b) { int prev = b; while (x > 0) { int d = (int) (x % b); if (d > prev) return false; prev = d; x /= b; } return true; }
    static long upto3519(java.math.BigInteger n, int b) {     // non-falling numbers in 0..n
        if (n.signum() < 0) return 0;
        String d = n.toString(b);
        Long[][][] memo = new Long[d.length() + 1][b][2];
        return walk3519(d, 0, 0, 1, b, memo);
    }
    static long walk3519(String d, int pos, int prev, int tight, int b, Long[][][] memo) {
        if (pos == d.length()) return 1;
        if (memo[pos][prev][tight] != null) return memo[pos][prev][tight];
        int lim = tight == 1 ? Character.digit(d.charAt(pos), b) : b - 1;
        long c = 0;
        for (int x = prev; x <= lim; x++) c = (c + walk3519(d, pos + 1, x, tight == 1 && x == lim ? 1 : 0, b, memo)) % MOD56;
        return memo[pos][prev][tight] = c;
    }
    static void p3519() {
        for (int t = 0; t < 300; t++) {
            int b = ri(2, 10);
            long l = ri(1, 3000), r = ri((int) l, 3000);
            if (t % 5 == 0) r = l;
            long cnt = 0; for (long x = l; x <= r; x++) if (nd3519(x, b)) cnt++;
            same(cnt, Layer5Problems.lc3519CountNumbersWithNonDecreasingDigits(String.valueOf(l), String.valueOf(r), b), l, r, b);
        }
        for (int t = 0; t < 100; t++) {
            int b = ri(2, 10);
            String rs1 = ri(1, 9) + rs(ri(0, 99), "0123456789"), ls1 = ri(1, 9) + rs(ri(0, rs1.length() - 1), "0123456789");
            java.math.BigInteger L = new java.math.BigInteger(ls1), R = new java.math.BigInteger(rs1);
            if (L.compareTo(R) > 0) { java.math.BigInteger x = L; L = R; R = x; }
            if (t == 0) { L = java.math.BigInteger.ONE; R = java.math.BigInteger.TEN.pow(100); }
            long exp = ((upto3519(R, b) - upto3519(L.subtract(java.math.BigInteger.ONE), b)) % MOD56 + MOD56) % MOD56;
            same(exp, Layer5Problems.lc3519CountNumbersWithNonDecreasingDigits(L.toString(), R.toString(), b), L.toString(), R.toString(), b);
        }
    }

    // 3543 Maximum Weighted K-Edge Path: every path of exactly k edges walked from every node
    static int walk3543(int v, int left, int sum, int[][] e, int t) {
        if (left == 0) return sum < t ? sum : -1;
        int best = -1;
        for (int[] x : e) if (x[0] == v) best = Math.max(best, walk3543(x[1], left - 1, sum + x[2], e, t));
        return best;
    }
    static void p3543() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7);
            int[] lab = perm(n);
            Set<List<Integer>> s = new LinkedHashSet<>();
            int m = ri(0, n * (n - 1) / 2);
            for (int i = 0; i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u == v) continue; if (u > v) { int x = u; u = v; v = x; } s.add(Arrays.asList(lab[u], lab[v])); }
            int[][] e = new int[s.size()][]; int q = 0;
            for (List<Integer> p : s) e[q++] = new int[]{p.get(0), p.get(1), ri(0, 10)};
            int k = ri(0, 4), tt = ri(1, 40);
            int exp = -1; for (int v = 0; v < n; v++) exp = Math.max(exp, walk3543(v, k, 0, e, tt));
            same(exp, Layer5Problems.lc3543MaximumWeightedKEdgePath(n, copy(e), k, tt), n, e, k, tt);
        }
    }

    // 3553 Minimum Weighted Subgraph With the Required Paths II: the edges of the paths from both sources to the destination are united and summed
    static Set<Integer> path3553(int n, int[][] e, int a, int b) {   // edge indices on the path from a to b
        int[] par = new int[n], pe = new int[n]; Arrays.fill(par, -2); par[a] = -1;
        Deque<Integer> dq = new ArrayDeque<>(); dq.add(a);
        while (!dq.isEmpty()) { int v = dq.poll(); for (int i = 0; i < e.length; i++) { int w = e[i][0] == v ? e[i][1] : e[i][1] == v ? e[i][0] : -1; if (w >= 0 && par[w] == -2) { par[w] = v; pe[w] = i; dq.add(w); } } }
        Set<Integer> s = new HashSet<>(); for (int v = b; v != a; v = par[v]) s.add(pe[v]); return s;
    }
    static void p3553() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 12);
            int[][] te = treeEdges(n); int[] lab = perm(n);
            int[][] e = new int[n - 1][];
            for (int i = 0; i < n - 1; i++) e[i] = new int[]{lab[te[i][0]], lab[te[i][1]], t % 2 == 0 ? ri(1, 5) : ri(1, 10000)};
            int qn = ri(1, 8); int[][] q = new int[qn][];
            for (int i = 0; i < qn; i++) { int[] d = distinct(3, 0, n - 1); q[i] = d; }
            long[] exp = new long[qn];
            for (int i = 0; i < qn; i++) { Set<Integer> u = path3553(n, e, q[i][0], q[i][2]); u.addAll(path3553(n, e, q[i][1], q[i][2])); for (int x : u) exp[i] += e[x][2]; }
            same(exp, Layer5Problems.lc3553MinimumWeightedSubgraphWithTheRequiredPathsII(copy(e), copy(q)), e, q);
        }
    }

    // 3558 Number of Ways to Assign Edge Weights I: depth of the deepest node by a level walk, then every 1/2 assignment of its path checked for an odd cost
    static int[] depth3558(int n, int[][] e, int root) {      // depth of nodes 1..n from root, -1 unseen
        int[] d = new int[n + 1]; Arrays.fill(d, -1); d[root] = 0;
        Deque<Integer> dq = new ArrayDeque<>(); dq.add(root);
        while (!dq.isEmpty()) { int v = dq.poll(); for (int[] x : e) { int w = x[0] == v ? x[1] : x[1] == v ? x[0] : -1; if (w >= 0 && d[w] < 0) { d[w] = d[v] + 1; dq.add(w); } } }
        return d;
    }
    static long odd3558(int d) { long c = 0; for (int mask = 0; mask < (1 << d); mask++) { int cost = 0; for (int i = 0; i < d; i++) cost += (mask >> i & 1) == 1 ? 2 : 1; if (cost % 2 == 1) c++; } return c; }
    static int[][] tree1Based3558(int n) {
        int[][] te = treeEdges(n); int[] lab = perm(n);
        int[][] e = new int[n - 1][];
        for (int i = 0; i < n - 1; i++) e[i] = new int[]{lab[te[i][0]] + 1, lab[te[i][1]] + 1};
        return e;
    }
    static void p3558() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 15);
            int[][] e = t % 5 == 0 ? new int[n - 1][] : tree1Based3558(n);
            if (t % 5 == 0) for (int i = 1; i < n; i++) e[i - 1] = new int[]{i, i + 1};      // a path from 1
            int[] d = depth3558(n, e, 1); int mx = 0; for (int i = 1; i <= n; i++) mx = Math.max(mx, d[i]);
            same(odd3558(mx), Layer5Problems.lc3558NumberOfWaysToAssignEdgeWeightsI(copy(e)), e);
        }
    }

    // 3559 Number of Ways to Assign Edge Weights II: path length by a level walk from one end, every assignment counted
    static void p3559() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 12);
            int[][] e = tree1Based3558(n);
            int qn = ri(1, 6); int[][] q = new int[qn][];
            for (int i = 0; i < qn; i++) q[i] = new int[]{ri(1, n), ri(1, n)};
            int[] exp = new int[qn];
            for (int i = 0; i < qn; i++) exp[i] = (int) odd3558(depth3558(n, e, q[i][0])[q[i][1]]);
            same(exp, Layer5Problems.lc3559NumberOfWaysToAssignEdgeWeightsII(copy(e), copy(q)), e, q);
        }
    }

    // 3585 Find Weighted Median Node in Tree: the path listed node by node from u, the first place where twice the walked weight reaches the total
    static void p3585() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[][] te = treeEdges(n); int[] lab = perm(n);
            int[][] e = new int[te.length][];
            for (int i = 0; i < te.length; i++) e[i] = new int[]{lab[te[i][0]], lab[te[i][1]], t % 3 == 0 ? ri(1, 1_000_000_000) : ri(1, 4)};
            int qn = ri(1, 6); int[][] q = new int[qn][];
            for (int i = 0; i < qn; i++) q[i] = new int[]{ri(0, n - 1), ri(0, n - 1)};
            int[] exp = new int[qn];
            for (int i = 0; i < qn; i++) {
                int u = q[i][0], v = q[i][1];
                int[] par = new int[n]; long[] pw = new long[n]; Arrays.fill(par, -2); par[v] = -1;
                Deque<Integer> dq = new ArrayDeque<>(); dq.add(v);
                while (!dq.isEmpty()) { int x = dq.poll(); for (int[] y : e) { int w = y[0] == x ? y[1] : y[1] == x ? y[0] : -1; if (w >= 0 && par[w] == -2) { par[w] = x; pw[w] = y[2]; dq.add(w); } } }
                long total = 0; for (int x = u; x != v; x = par[x]) total += pw[x];
                long walked = 0; int x = u;
                while (2 * walked < total) { walked += pw[x]; x = par[x]; }
                exp[i] = x;
            }
            same(exp, Layer5Problems.lc3585FindWeightedMedianNodeInTree(n, copy(e), copy(q)), n, e, q);
        }
    }

    // 3590 Kth Smallest Path XOR Sum: each node's root XOR by walking parents, the subtree found by walking up from every node
    static void p3590() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] lab = new int[n]; int[] pm = perm(n - 1 > 0 ? n - 1 : 0); lab[0] = 0; for (int i = 1; i < n; i++) lab[i] = pm[i - 1] + 1;
            int[] par = new int[n]; par[0] = -1;
            for (int i = 1; i < n; i++) par[lab[i]] = lab[ri(0, i - 1)];
            int[] vals = t % 3 == 0 ? ia(n, 0, 100000) : ia(n, 0, 3);
            int qn = ri(1, 6); int[][] q = new int[qn][];
            for (int i = 0; i < qn; i++) q[i] = new int[]{ri(0, n - 1), ri(1, n)};
            int[] xr = new int[n];
            for (int v = 0; v < n; v++) { int x = 0; for (int w = v; w != -1; w = par[w]) x ^= vals[w]; xr[v] = x; }
            int[] exp = new int[qn];
            for (int i = 0; i < qn; i++) {
                TreeSet<Integer> s = new TreeSet<>();
                for (int v = 0; v < n; v++) for (int w = v; w != -1; w = par[w]) if (w == q[i][0]) { s.add(xr[v]); break; }
                List<Integer> l = new ArrayList<>(s);
                exp[i] = q[i][1] <= l.size() ? l.get(q[i][1] - 1) : -1;
            }
            same(exp, Layer5Problems.lc3590KthSmallestPathXorSum(copy(par), copy(vals), copy(q)), par, vals, q);
        }
    }

    // 3621 Number of Integers With Popcount-Depth Equal to K I: a plain loop for small limits; a remembered walk over the bits with a tight flag for large ones
    static int depth3621(long x) { int d = 0; while (x != 1) { x = Long.bitCount(x); d++; } return d; }
    static long upto3621(long n, int k) {                  // numbers in 1..n with depth k
        long[][][] memo = new long[64][65][2]; for (long[][] a : memo) for (long[] b : a) Arrays.fill(b, -1);
        long[] byOnes = new long[65];
        for (int c = 1; c <= 64; c++) byOnes[c] = bits3621(n, 62, c, 1, memo);
        long total = 0;
        for (int c = 1; c <= 64; c++) if (1 + depth3621(c) == k) total += byOnes[c];
        if (k == 0) return 1;
        if (k == 1) total -= 1;                            // 1 has depth 0, not 1
        return total;
    }
    static long bits3621(long n, int pos, int need, int tight, long[][][] memo) {   // numbers from 0 with bits pos..0 having 'need' ones, at most n's bits when tight
        if (need < 0) return 0;
        if (pos < 0) return need == 0 ? 1 : 0;
        if (memo[pos][need][tight] >= 0) return memo[pos][need][tight];
        int lim = tight == 1 ? (int) (n >> pos & 1) : 1;
        long c = 0;
        for (int b = 0; b <= lim; b++) c += bits3621(n, pos - 1, need - b, tight == 1 && b == lim ? 1 : 0, memo);
        return memo[pos][need][tight] = c;
    }
    static void p3621() {
        for (int t = 0; t < 300; t++) {
            long n = t < 30 ? t + 1 : rl(1, 5000);
            int k = ri(0, 5);
            long cnt = 0; for (long x = 1; x <= n; x++) if (depth3621(x) == k) cnt++;
            same(cnt, Layer5Problems.lc3621NumberOfIntegersWithPopcountDepthEqualToKI(n, k), n, k);
        }
        for (int t = 0; t < 200; t++) {
            long n = t == 0 ? 1_000_000_000_000_000L : t == 1 ? (1L << 49) : t == 2 ? (1L << 49) - 1 : rl(5000, 1_000_000_000_000_000L);
            int k = ri(0, 5);
            long got = Layer5Problems.lc3621NumberOfIntegersWithPopcountDepthEqualToKI(n, k);
            same(upto3621(n, k), got, n, k);
            long prev = Layer5Problems.lc3621NumberOfIntegersWithPopcountDepthEqualToKI(n - 1, k);
            check(got - prev == (depth3621(n) == k ? 1 : 0), "step from n-1 to n", n, k, "got", got, prev);
        }
    }

    // 3654 Minimum Sum After Divisible Sum Deletions: every reachable row after deletions, searched as sets of kept places
    static void p3654() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 4 == 0 ? ia(1, 8, 1, 1_000_000) : ia(1, 8, 1, 20);
            int k = t % 4 == 0 ? ri(1, 100000) : ri(1, 10);
            int n = a.length, full = (1 << n) - 1;
            boolean[] seen = new boolean[1 << n]; Deque<Integer> dq = new ArrayDeque<>(); dq.add(full); seen[full] = true;
            long best = Long.MAX_VALUE;
            while (!dq.isEmpty()) {
                int mask = dq.poll();
                List<Integer> kept = new ArrayList<>(); long s = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { kept.add(i); s += a[i]; }
                best = Math.min(best, s);
                for (int l = 0; l < kept.size(); l++) { long sum = 0; int rm = 0; for (int r = l; r < kept.size(); r++) { sum += a[kept.get(r)]; rm |= 1 << kept.get(r); if (sum % k == 0 && !seen[mask & ~rm]) { seen[mask & ~rm] = true; dq.add(mask & ~rm); } } }
            }
            same(best, Layer5Problems.lc3654MinimumSumAfterDivisibleSumDeletions(copy(a), k), a, k);
        }
    }

    // 3685 Subsequence Sum After Capping Elements: for each cap, the capped row's reachable sums by a plain table
    static void p3685() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] a = ia(n, 1, n);
            int k = t % 3 == 0 ? ri(1, 4000) : ri(1, 40);
            boolean[] exp = new boolean[n];
            for (int x = 1; x <= n; x++) {
                boolean[] r = new boolean[k + 1]; r[0] = true;
                for (int v : a) { int c = Math.min(v, x); for (int s = k; s >= c; s--) if (r[s - c]) r[s] = true; }
                exp[x - 1] = r[k];
            }
            same(exp, Layer5Problems.lc3685SubsequenceSumAfterCappingElements(copy(a), k), a, k);
        }
    }

    // 3714 Longest Balanced Substring II: every stretch with letter counts, the present letters compared
    static void p3714() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t % 10 == 9 ? 300 : 50, t % 4 == 0 ? "a" : t % 4 == 1 ? "ab" : t % 4 == 2 ? "bc" : "abc");
            int best = 0;
            for (int i = 0; i < s.length(); i++) {
                int[] c = new int[3];
                for (int j = i; j < s.length(); j++) {
                    c[s.charAt(j) - 'a']++;
                    int v = -1; boolean ok = true;
                    for (int x : c) if (x > 0) { if (v < 0) v = x; else if (v != x) ok = false; }
                    if (ok) best = Math.max(best, j - i + 1);
                }
            }
            same(best, Layer5Problems.lc3714LongestBalancedSubstringII(s), s);
        }
    }

    // 3721 Longest Balanced Subarray II: every stretch with sets of its even and odd values
    static void p3721() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 40, 1, 100000) : ia(1, t % 10 == 1 ? 300 : 40, 1, t % 3 == 1 ? 4 : 9);
            int best = 0;
            for (int i = 0; i < a.length; i++) { Set<Integer> ev = new HashSet<>(), od = new HashSet<>(); for (int j = i; j < a.length; j++) { (a[j] % 2 == 0 ? ev : od).add(a[j]); if (ev.size() == od.size()) best = Math.max(best, j - i + 1); } }
            same(best, Layer5Problems.lc3721LongestBalancedSubarrayII(copy(a)), a);
        }
    }

    // 3755 Find Maximum Balanced XOR Subarray Length: every stretch with a running XOR and even/odd counts
    static void p3755() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 40, 0, 1_000_000_000) : ia(1, 40, 0, t % 3 == 1 ? 3 : 7);
            int best = 0;
            for (int i = 0; i < a.length; i++) { int x = 0, ev = 0, od = 0; for (int j = i; j < a.length; j++) { x ^= a[j]; if (a[j] % 2 == 0) ev++; else od++; if (x == 0 && ev == od) best = Math.max(best, j - i + 1); } }
            same(best, Layer5Problems.lc3755FindMaximumBalancedXorSubarrayLength(copy(a)), a);
        }
    }

    // 3757 Number of Effective Subsequences: every non-empty set of places removed, the OR of the rest compared
    static void p3757() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 20 == 0 ? ia(1, 13, 1, 1_000_000) : t % 3 == 0 ? ia(1, 13, 1, 1023) : ia(1, 13, 1, t % 3 == 1 ? 7 : 15);
            int n = a.length, total = 0; for (int x : a) total |= x;
            long cnt = 0;
            for (int mask = 1; mask < (1 << n); mask++) { int o = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 0) o |= a[i]; if (o < total) cnt++; }
            same(cnt % MOD56, Layer5Problems.lc3757NumberOfEffectiveSubsequences(copy(a)), a);
        }
    }

    // 3811 Number of Alternating XOR Partitions: every set of cut places, block XORs checked against the alternating targets
    static void p3811() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 4 == 0 ? ia(1, 13, 0, 100000) : ia(1, 13, 0, 3);
            int t1 = t % 4 == 0 ? (rb() ? a[0] : ri(0, 100000)) : ri(0, 3), t2 = t % 4 == 0 ? ri(0, 100000) : ri(0, 3);
            int n = a.length; long cnt = 0;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                int x = 0, b = 0; boolean ok = true;
                for (int i = 0; i < n && ok; i++) { x ^= a[i]; if (i == n - 1 || (mask >> i & 1) == 1) { if (x != (b % 2 == 0 ? t1 : t2)) ok = false; x = 0; b++; } }
                if (ok) cnt++;
            }
            same(cnt % MOD56, Layer5Problems.lc3811NumberOfAlternatingXorPartitions(copy(a), t1, t2), a, t1, t2);
        }
    }

    // 3826 Minimum Partition Score: every choice of k-1 cut places
    static long cut3826(int[] a, int from, int left) {
        long s = 0, best = Long.MAX_VALUE;
        if (left == 1) { for (int i = from; i < a.length; i++) s += a[i]; return s * (s + 1) / 2; }
        for (int end = from; end <= a.length - left; end++) {
            s += a[end];
            long rest = cut3826(a, end + 1, left - 1);
            best = Math.min(best, s * (s + 1) / 2 + rest);
        }
        return best;
    }
    static void p3826() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(1, 11, 1, 10000) : ia(1, t % 10 == 1 ? 16 : 11, 1, t % 3 == 1 ? 3 : 10);
            int k = ri(1, a.length);
            same(cut3826(a, 0, k), Layer5Problems.lc3826MinimumPartitionScore(copy(a), k), a, k);
        }
    }

    // ==== END PROBLEMS
}
