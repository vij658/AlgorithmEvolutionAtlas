// V1 · 2026-12-21 21:11 CST
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 8 (job 10): every coded problem of Layer8Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer8Referee.java && java -cp OUT Layer8Referee
public class Layer8Referee {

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
        Thread t = new Thread(null, Layer8Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer8Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 8: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS


    // ---- 21 problems, Layer8Problems.java lines 1 to 200
    // 44 Wildcard Matching: plain backtracking, a star tries every run length
    static boolean ref44(String s, int i, String p, int j) {
        if (j == p.length()) return i == s.length();
        char c = p.charAt(j);
        if (c == '*') { for (int k = i; k <= s.length(); k++) if (ref44(s, k, p, j + 1)) return true; return false; }
        return i < s.length() && (c == '?' || c == s.charAt(i)) && ref44(s, i + 1, p, j + 1);
    }
    static void p44() {
        for (int t = 0; t < 600; t++) {
            String s = rs(ri(0, 8), "ab"), p = rs(ri(0, 7), t % 3 == 0 ? "ab?*" : "ab*");
            if (t % 7 == 0) p = s;
            same(ref44(s, 0, p, 0), Layer8Problems.lc44WildcardMatching(s, p), s, p);
        }
    }

    // 72 Edit Distance: breadth-first search over all short strings, one edit per step
    static int bfsEdits(String a, String b, String alphabet) {
        int cap = Math.max(a.length(), b.length());
        Map<String, Integer> dist = new HashMap<>(); ArrayDeque<String> q = new ArrayDeque<>(); dist.put(a, 0); q.add(a);
        while (!q.isEmpty()) {
            String x = q.poll(); int d = dist.get(x);
            if (x.equals(b)) return d;
            List<String> next = new ArrayList<>();
            for (int i = 0; i < x.length(); i++) next.add(x.substring(0, i) + x.substring(i + 1));
            for (int i = 0; i < x.length(); i++) for (char c : alphabet.toCharArray()) next.add(x.substring(0, i) + c + x.substring(i + 1));
            if (x.length() < cap) for (int i = 0; i <= x.length(); i++) for (char c : alphabet.toCharArray()) next.add(x.substring(0, i) + c + x.substring(i));
            for (String y : next) if (!dist.containsKey(y)) { dist.put(y, d + 1); q.add(y); }
        }
        return -1;
    }
    static void p72() {
        for (int t = 0; t < 300; t++) {
            String al = t % 2 == 0 ? "ab" : "abc";
            String a = rs(ri(0, 6), al), b = rs(ri(0, 6), al);
            same(bfsEdits(a, b, al), Layer8Problems.lc72EditDistance(a, b), a, b);
        }
    }

    // 97 Interleaving String: plain backtracking, take the next letter from either string
    static boolean ref97(String a, int i, String b, int j, String c) {
        if (i + j == c.length()) return i == a.length() && j == b.length();
        return (i < a.length() && a.charAt(i) == c.charAt(i + j) && ref97(a, i + 1, b, j, c))
            || (j < b.length() && b.charAt(j) == c.charAt(i + j) && ref97(a, i, b, j + 1, c));
    }
    static void p97() {
        for (int t = 0; t < 500; t++) {
            String a = rs(ri(0, 7), "ab"), b = rs(ri(0, 7), "ab"), c;
            if (t % 2 == 0) {                                        // a true merge
                StringBuilder sb = new StringBuilder(); int i = 0, j = 0;
                while (i < a.length() || j < b.length()) { if (j == b.length() || (i < a.length() && rb())) sb.append(a.charAt(i++)); else sb.append(b.charAt(j++)); }
                c = sb.toString();
                if (t % 4 == 0 && c.length() > 0) { int k = ri(0, c.length() - 1); c = c.substring(0, k) + (c.charAt(k) == 'a' ? 'b' : 'a') + c.substring(k + 1); }
            } else c = rs(ri(0, 14), "ab");
            same(ref97(a, 0, b, 0, c), Layer8Problems.lc97InterleavingString(a, b, c), a, b, c);
        }
    }

    // 115 Distinct Subsequences: tries every set of positions of s
    static void p115() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 13), t % 2 == 0 ? "ab" : "abc"), tt = rs(ri(1, 4), t % 2 == 0 ? "ab" : "abc");
            int n = s.length(), cnt = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) != tt.length()) continue;
                StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
                if (sb.toString().equals(tt)) cnt++;
            }
            same(cnt, Layer8Problems.lc115DistinctSubsequences(s, tt), s, tt);
        }
    }

    // 120 Triangle: tries every path down the triangle
    static long walk120(int[][] tri, int r, int c) { return r == tri.length - 1 ? tri[r][c] : tri[r][c] + Math.min(walk120(tri, r + 1, c), walk120(tri, r + 1, c + 1)); }
    static void p120() {
        for (int t = 0; t < 400; t++) {
            int rows = ri(1, 9);
            int[][] tri = new int[rows][]; for (int r = 0; r < rows; r++) tri[r] = ia(r + 1, -10000, 10000);
            List<List<Integer>> in = lists(tri);
            same(walk120(tri, 0, 0), Layer8Problems.lc120Triangle(in), in);
        }
    }

    // 174 Dungeon Game: every down-right path, each needing 1 more than its deepest running loss; the best path wins
    static int best174;
    static void walk174(int[][] g, int r, int c, int sum, int low) {
        sum += g[r][c]; low = Math.min(low, sum);
        if (r == g.length - 1 && c == g[0].length - 1) { best174 = Math.min(best174, Math.max(1, 1 - low)); return; }
        if (r + 1 < g.length) walk174(g, r + 1, c, sum, low);
        if (c + 1 < g[0].length) walk174(g, r, c + 1, sum, low);
    }
    static void p174() {
        for (int t = 0; t < 400; t++) {
            int[][] g = grid(ri(1, 6), ri(1, 6), t % 3 == 0 ? -10 : -1000, t % 3 == 0 ? 10 : 1000);
            best174 = Integer.MAX_VALUE; walk174(g, 0, 0, 0, 0);
            same(best174, Layer8Problems.lc174DungeonGame(copy(g)), g);
        }
    }

    // 377 Combination Sum IV: counts ordered sequences by trying every next number
    static long ways377(int[] nums, int left) { if (left == 0) return 1; long w = 0; for (int v : nums) if (v <= left) w += ways377(nums, left - v); return w; }
    static void p377() {
        for (int t = 0; t < 300; t++) {
            int[] nums = distinct(ri(1, 5), 1, 12); int target = ri(1, 16);
            same(ways377(nums, target), Layer8Problems.lc377CombinationSumIV(copy(nums), target), nums, target);
        }
    }

    // 516 Longest Palindromic Subsequence: tries every subsequence
    static int lps(String s) {
        int n = s.length(), best = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            int k = Integer.bitCount(mask); if (k <= best) continue;
            StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
            if (sb.toString().equals(sb.reverse().toString())) best = k;
        }
        return best;
    }
    static void p516() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 13), t % 2 == 0 ? "ab" : "abcd");
            same(lps(s), Layer8Problems.lc516LongestPalindromicSubsequence(s), s);
        }
    }

    // 518 Coin Change II: chooses how many of each coin, coin by coin
    static long ways518(int[] coins, int i, int left) {
        if (i == coins.length) return left == 0 ? 1 : 0;
        long w = 0; for (int k = 0; k * coins[i] <= left; k++) w += ways518(coins, i + 1, left - k * coins[i]); return w;
    }
    static void p518() {
        for (int t = 0; t < 300; t++) {
            int[] coins = distinct(ri(1, 5), 1, 15); int amount = t == 0 ? 0 : ri(0, 40);
            same(ways518(coins, 0, amount), Layer8Problems.lc518CoinChangeII(amount, copy(coins)), amount, coins);
        }
    }

    // 688 Knight Probability in Chessboard: walks every one of the 8^k move sequences
    static long stays688(int n, int k, int r, int c) {
        if (r < 0 || c < 0 || r >= n || c >= n) return 0;
        if (k == 0) return 1;
        int[][] mv = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}};
        long s = 0; for (int[] m : mv) s += stays688(n, k - 1, r + m[0], c + m[1]); return s;
    }
    static void p688() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7), k = ri(0, 5), r = ri(0, n - 1), c = ri(0, n - 1);
            double exp = stays688(n, k, r, c) / Math.pow(8, k);
            same(exp, Layer8Problems.lc688KnightProbabilityInChessboard(n, k, r, c), n, k, r, c);
        }
    }

    // 712 Minimum ASCII Delete Sum: keeps the heaviest subsequence of s1 that is also one of s2, deletes the rest
    static boolean isSub(String small, String big) { int j = 0; for (int i = 0; i < big.length() && j < small.length(); i++) if (big.charAt(i) == small.charAt(j)) j++; return j == small.length(); }
    static void p712() {
        for (int t = 0; t < 300; t++) {
            String a = rs(ri(1, 10), "abcz"), b = rs(ri(1, 10), "abcz");
            int total = 0; for (char ch : (a + b).toCharArray()) total += ch;
            int keep = 0;
            for (int mask = 0; mask < (1 << a.length()); mask++) {
                StringBuilder sb = new StringBuilder(); int w = 0;
                for (int i = 0; i < a.length(); i++) if ((mask >> i & 1) == 1) { sb.append(a.charAt(i)); w += a.charAt(i); }
                if (w > keep && isSub(sb.toString(), b)) keep = w;
            }
            same(total - 2 * keep, Layer8Problems.lc712MinimumAsciiDeleteSumForTwoStrings(a, b), a, b);
        }
    }

    // 718 Maximum Length of Repeated Subarray: compares every pair of start places
    static void p718() {
        for (int t = 0; t < 400; t++) {
            int top = t % 3 == 0 ? 1 : t % 3 == 1 ? 3 : 100;
            int[] a = ia(ri(1, 30), 0, top), b = ia(ri(1, 30), 0, top);
            int best = 0;
            for (int i = 0; i < a.length; i++) for (int j = 0; j < b.length; j++) { int k = 0; while (i + k < a.length && j + k < b.length && a[i + k] == b[j + k]) k++; best = Math.max(best, k); }
            same(best, Layer8Problems.lc718MaximumLengthOfRepeatedSubarray(copy(a), copy(b)), a, b);
        }
    }

    // 743 Network Delay Time: Floyd-Warshall over all pairs, then the farthest node from k
    static void p743() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8); List<int[]> es = new ArrayList<>();
            for (int u = 1; u <= n; u++) for (int v = 1; v <= n; v++) if (u != v && ri(0, 9) < (t % 2 == 0 ? 3 : 6)) es.add(new int[]{u, v, ri(0, t % 3 == 0 ? 3 : 100)});
            int[][] times = es.toArray(new int[0][]); int k = ri(1, n);
            long INF = Long.MAX_VALUE / 4; long[][] d = new long[n + 1][n + 1];
            for (long[] row : d) Arrays.fill(row, INF); for (int i = 1; i <= n; i++) d[i][i] = 0;
            for (int[] e : times) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
            for (int m = 1; m <= n; m++) for (int i = 1; i <= n; i++) for (int j = 1; j <= n; j++) d[i][j] = Math.min(d[i][j], d[i][m] + d[m][j]);
            long far = 0; for (int v = 1; v <= n; v++) far = Math.max(far, d[k][v]);
            same(far >= INF ? -1 : far, Layer8Problems.lc743NetworkDelayTime(copy(times), n, k), times, n, k);
        }
    }

    // 818 Race Car: breadth-first search over (position, speed) with a much wider position window
    static int ref818(int target) {
        int bound = 4 * target + 20; Set<Long> seen = new HashSet<>(); ArrayDeque<long[]> q = new ArrayDeque<>();
        q.add(new long[]{0, 1}); seen.add(1L);
        for (int d = 0; ; d++) for (int s = q.size(); s > 0; s--) {
            long[] x = q.poll(); if (x[0] == target) return d;
            long[][] nx = {{x[0] + x[1], x[1] * 2}, {x[0], x[1] > 0 ? -1 : 1}};
            for (long[] y : nx) if (Math.abs(y[0]) <= bound && seen.add(y[0] * 4_000_000L + y[1] + 2_000_000L)) q.add(y);
        }
    }
    static void p818() {
        for (int t = 1; t <= 300; t++) { int target = t <= 200 ? t : t <= 290 ? ri(1, 1000) : t == 300 ? 10000 : ri(1000, 10000); same(ref818(target), Layer8Problems.lc818RaceCar(target), target); }
    }

    // 864 Shortest Path to Get All Keys: tries every order of the keys, with a plain search between neighbours of the order
    static int seg864(char[][] g, int sr, int sc, int tr, int tc, int keys) {
        int R = g.length, C = g[0].length; int[][] d = new int[R][C]; for (int[] row : d) Arrays.fill(row, -1);
        ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc}); d[sr][sc] = 0; int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        while (!q.isEmpty()) { int[] p = q.poll(); if (p[0] == tr && p[1] == tc) return d[tr][tc];
            for (int k = 0; k < 4; k++) { int a = p[0] + dr[k], b = p[1] + dc[k];
                if (a < 0 || b < 0 || a >= R || b >= C || d[a][b] >= 0) continue; char ch = g[a][b];
                if (ch == '#' || (ch >= 'A' && ch <= 'F' && (keys >> (ch - 'A') & 1) == 0)) continue;
                d[a][b] = d[p[0]][p[1]] + 1; q.add(new int[]{a, b}); } }
        return -1;
    }
    static int best864;
    static void order864(char[][] g, int[][] pos, int r, int c, int keys, int cost, int all) {
        if (keys == all) { best864 = Math.min(best864, cost); return; }
        for (int k = 0; k < pos.length; k++) if ((keys >> k & 1) == 0) { int d = seg864(g, r, c, pos[k][0], pos[k][1], keys); if (d >= 0) order864(g, pos, pos[k][0], pos[k][1], keys | 1 << k, cost + d, all); }
    }
    static void p864() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 6), C = ri(1, 6); if (R * C < 3) { R = 2; C = 2; }
            int nk = ri(1, Math.min(3, R * C - 1));
            char[][] g = new char[R][C]; for (char[] row : g) for (int j = 0; j < C; j++) row[j] = ri(0, 9) < 3 ? '#' : '.';
            List<int[]> cells = new ArrayList<>(); for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) cells.add(new int[]{i, j});
            Collections.shuffle(cells, rnd);
            g[cells.get(0)[0]][cells.get(0)[1]] = '@';
            int[][] pos = new int[nk][]; int at = 1;
            for (int k = 0; k < nk; k++) { pos[k] = cells.get(at++); g[pos[k][0]][pos[k][1]] = (char) ('a' + k); }
            for (int k = 0; k < nk && at < cells.size(); k++) if (rb()) { int[] p = cells.get(at++); g[p[0]][p[1]] = (char) ('A' + k); }
            String[] in = new String[R]; for (int i = 0; i < R; i++) in[i] = new String(g[i]);
            best864 = Integer.MAX_VALUE; order864(g, pos, cells.get(0)[0], cells.get(0)[1], 0, 0, (1 << nk) - 1);
            same(best864 == Integer.MAX_VALUE ? -1 : best864, Layer8Problems.lc864ShortestPathToGetAllKeys(in.clone()), (Object) in);
        }
    }

    // 968 Binary Tree Cameras: tries every set of camera nodes
    static void p968() {
        for (int t = 0; t < 300; t++) {
            Layer2.TreeNode root = rtree(ri(1, 13), 0, 0);
            List<Layer2.TreeNode> nodes = new ArrayList<>(); Map<Layer2.TreeNode, Layer2.TreeNode> parent = new HashMap<>();
            ArrayDeque<Layer2.TreeNode> st = new ArrayDeque<>(); st.push(root);
            while (!st.isEmpty()) { Layer2.TreeNode x = st.pop(); nodes.add(x); for (Layer2.TreeNode ch : new Layer2.TreeNode[]{x.left, x.right}) if (ch != null) { parent.put(ch, x); st.push(ch); } }
            int n = nodes.size(), best = n; Map<Layer2.TreeNode, Integer> id = new HashMap<>(); for (int i = 0; i < n; i++) id.put(nodes.get(i), i);
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) >= best) continue;
                boolean ok = true;
                for (int i = 0; i < n && ok; i++) {
                    Layer2.TreeNode x = nodes.get(i); boolean w = (mask >> i & 1) == 1;
                    if (parent.containsKey(x) && (mask >> id.get(parent.get(x)) & 1) == 1) w = true;
                    if (x.left != null && (mask >> id.get(x.left) & 1) == 1) w = true;
                    if (x.right != null && (mask >> id.get(x.right) & 1) == 1) w = true;
                    ok = w;
                }
                if (ok) best = Integer.bitCount(mask);
            }
            same(best, Layer8Problems.lc968BinaryTreeCameras(copyTree(root)), levels(root));
        }
    }

    // 1092 Shortest Common Supersequence: the answer must hold both strings and be as short as the longest common subsequence allows (found by trying every subsequence)
    static void p1092() {
        for (int t = 0; t < 300; t++) {
            String a = rs(ri(1, 10), "abc"), b = rs(ri(1, 10), "abc");
            int lcs = 0;
            for (int mask = 0; mask < (1 << a.length()); mask++) {
                int k = Integer.bitCount(mask); if (k <= lcs) continue;
                StringBuilder sb = new StringBuilder(); for (int i = 0; i < a.length(); i++) if ((mask >> i & 1) == 1) sb.append(a.charAt(i));
                if (isSub(sb.toString(), b)) lcs = k;
            }
            String got = Layer8Problems.lc1092ShortestCommonSupersequence(a, b);
            check(got != null && got.length() == a.length() + b.length() - lcs && isSub(a, got) && isSub(b, got), "input", a, b, "length wanted", a.length() + b.length() - lcs, "got", got);
        }
    }

    // 1129 Shortest Path with Alternating Colors: grows the set of walk ends one length at a time, for each colour of the last edge
    static void p1129() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            int[][] red = edges(n, ri(0, 2 * n), true), blue = edges(n, ri(0, 2 * n), true);
            int[] exp = new int[n]; Arrays.fill(exp, -1); exp[0] = 0;
            boolean[] endRed = new boolean[n], endBlue = new boolean[n];
            boolean[] lastRed = new boolean[n], lastBlue = new boolean[n];
            for (int[] e : red) if (e[0] == 0) lastRed[e[1]] = true;
            for (int[] e : blue) if (e[0] == 0) lastBlue[e[1]] = true;
            for (int len = 1; len <= 2 * n + 2; len++) {
                for (int v = 0; v < n; v++) if ((lastRed[v] || lastBlue[v]) && exp[v] < 0) exp[v] = len;
                boolean[] nr = new boolean[n], nb = new boolean[n];
                for (int[] e : red) if (lastBlue[e[0]]) nr[e[1]] = true;
                for (int[] e : blue) if (lastRed[e[0]]) nb[e[1]] = true;
                lastRed = nr; lastBlue = nb;
            }
            same(exp, Layer8Problems.lc1129ShortestPathWithAlternatingColors(n, copy(red), copy(blue)), n, red, blue);
        }
    }

    // 1210 Minimum Moves to Reach Target with Rotations: breadth-first search over the two cells of the snake, moves taken from the statement
    static void p1210() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 7); int[][] g = grid(n, n, 0, 9);
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = row[j] < (t % 2 == 0 ? 2 : 4) ? 1 : 0;
            g[0][0] = g[0][1] = 0; if (t % 3 == 0) g[n - 1][n - 1] = g[n - 1][n - 2] = 0;
            Map<List<Integer>, Integer> dist = new HashMap<>(); ArrayDeque<List<Integer>> q = new ArrayDeque<>();
            List<Integer> s0 = Arrays.asList(0, 0, 0, 1); dist.put(s0, 0); q.add(s0); int exp = -1;
            while (!q.isEmpty()) {
                List<Integer> s = q.poll(); int r1 = s.get(0), c1 = s.get(1), r2 = s.get(2), c2 = s.get(3), d = dist.get(s);
                if (r1 == n - 1 && c1 == n - 2 && r2 == n - 1 && c2 == n - 1) { exp = d; break; }
                List<List<Integer>> nx = new ArrayList<>();
                if (c1 + 1 < n && c2 + 1 < n && g[r1][c1 + 1] == 0 && g[r2][c2 + 1] == 0) nx.add(Arrays.asList(r1, c1 + 1, r2, c2 + 1));
                if (r1 + 1 < n && r2 + 1 < n && g[r1 + 1][c1] == 0 && g[r2 + 1][c2] == 0) nx.add(Arrays.asList(r1 + 1, c1, r2 + 1, c2));
                boolean flat = r1 == r2;
                if (flat && r1 + 1 < n && g[r1 + 1][c1] == 0 && g[r1 + 1][c1 + 1] == 0) nx.add(Arrays.asList(r1, c1, r1 + 1, c1));
                if (!flat && c1 + 1 < n && g[r1][c1 + 1] == 0 && g[r1 + 1][c1 + 1] == 0) nx.add(Arrays.asList(r1, c1, r1, c1 + 1));
                for (List<Integer> y : nx) if (!dist.containsKey(y)) { dist.put(y, d + 1); q.add(y); }
            }
            same(exp, Layer8Problems.lc1210MinimumMovesToReachTargetWithRotations(copy(g)), g);
        }
    }

    // 1277 Count Square Submatrices with All Ones: checks every square
    static void p1277() {
        for (int t = 0; t < 400; t++) {
            int[][] g = grid(ri(1, 7), ri(1, 7), 0, 1); if (t % 3 == 0) for (int[] row : g) for (int j = 0; j < row.length; j++) if (rb()) row[j] = 1;
            int cnt = 0;
            for (int i = 0; i < g.length; i++) for (int j = 0; j < g[0].length; j++) for (int k = 1; i + k <= g.length && j + k <= g[0].length; k++) {
                boolean all = true; for (int a = i; a < i + k; a++) for (int b = j; b < j + k; b++) if (g[a][b] != 1) all = false; if (all) cnt++;
            }
            same(cnt, Layer8Problems.lc1277CountSquareSubmatricesWithAllOnes(copy(g)), g);
        }
    }

    // 2050 Parallel Courses III: a clock simulation, a course starts the moment its last prerequisite ends
    static void p2050() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9); int[] order = perm(n); List<int[]> rel = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (ri(0, 9) < 3) rel.add(new int[]{order[i] + 1, order[j] + 1});
            int[][] relations = rel.toArray(new int[0][]); int[] time = ia(n, 1, t % 2 == 0 ? 3 : 20);
            int[] left = time.clone(); boolean[] done = new boolean[n]; int clock = 0, finished = 0;
            while (finished < n) {
                boolean[] running = new boolean[n];
                for (int c = 0; c < n; c++) if (!done[c]) { boolean ready = true; for (int[] r : relations) if (r[1] - 1 == c && !done[r[0] - 1]) ready = false; running[c] = ready; }
                clock++;
                for (int c = 0; c < n; c++) if (running[c] && --left[c] == 0) { done[c] = true; finished++; }
            }
            same(clock, Layer8Problems.lc2050ParallelCoursesIII(n, copy(relations), copy(time)), n, relations, time);
        }
    }

    // ---- 22 problems, Layer8Problems.java lines 200 to 735
    // 1263 Minimum Moves to Move a Box: pushes counted in rounds; each round floods the player's walk without pushing, then tries every push
    static int ref1263(char[][] g) {
        int R = g.length, C = g[0].length, box = 0, pl = 0, tg = 0;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { if (g[r][c] == 'B') box = r * C + c; if (g[r][c] == 'S') pl = r * C + c; if (g[r][c] == 'T') tg = r * C + c; }
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        Set<Long> seen = new HashSet<>(); List<int[]> frontier = new ArrayList<>(); frontier.add(new int[]{box, pl});
        for (int pushes = 0; !frontier.isEmpty(); pushes++) {
            List<int[]> all = new ArrayList<>();                   // close the frontier under plain walking
            ArrayDeque<int[]> q = new ArrayDeque<>();
            for (int[] s : frontier) if (seen.add((long) s[0] * 10000 + s[1])) { q.add(s); all.add(s); }
            while (!q.isEmpty()) { int[] s = q.poll(); int pr = s[1] / C, pc = s[1] % C;
                for (int k = 0; k < 4; k++) { int a = pr + dr[k], b = pc + dc[k]; if (a < 0 || b < 0 || a >= R || b >= C || g[a][b] == '#' || a * C + b == s[0]) continue;
                    int[] y = {s[0], a * C + b}; if (seen.add((long) y[0] * 10000 + y[1])) { q.add(y); all.add(y); } } }
            for (int[] s : all) if (s[0] == tg) return pushes;
            List<int[]> next = new ArrayList<>();
            for (int[] s : all) { int pr = s[1] / C, pc = s[1] % C;
                for (int k = 0; k < 4; k++) { int a = pr + dr[k], b = pc + dc[k]; if (a * C + b != s[0] || a < 0 || b < 0 || a >= R || b >= C) continue;
                    int a2 = a + dr[k], b2 = b + dc[k]; if (a2 < 0 || b2 < 0 || a2 >= R || b2 >= C || g[a2][b2] == '#') continue;
                    next.add(new int[]{a2 * C + b2, a * C + b}); } }
            frontier = next;
        }
        return -1;
    }
    static void p1263() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 6), C = ri(1, 6); if (R * C < 3) { R = 2; C = 2; }
            char[][] g = new char[R][C]; for (char[] row : g) for (int j = 0; j < C; j++) row[j] = ri(0, 9) < 3 ? '#' : '.';
            List<int[]> cells = new ArrayList<>(); for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) cells.add(new int[]{i, j});
            Collections.shuffle(cells, rnd);
            g[cells.get(0)[0]][cells.get(0)[1]] = 'S'; g[cells.get(1)[0]][cells.get(1)[1]] = 'B'; g[cells.get(2)[0]][cells.get(2)[1]] = 'T';
            same(ref1263(copy(g)), Layer8Problems.lc1263MinimumMovesToMoveABoxToTheirTargetLocation(copy(g)), (Object) g);
        }
    }

    // 1293 Shortest Path with Obstacles Elimination: tries every set of at most k blocks to clear, with a plain search each time
    static int bfsGrid(int[][] g, boolean[] cleared, List<int[]> blocks) {
        int R = g.length, C = g[0].length; boolean[][] open = new boolean[R][C];
        for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) open[i][j] = g[i][j] == 0;
        for (int i = 0; i < blocks.size(); i++) if (cleared[i]) open[blocks.get(i)[0]][blocks.get(i)[1]] = true;
        if (!open[0][0]) return -1;
        int[][] d = new int[R][C]; for (int[] row : d) Arrays.fill(row, -1); d[0][0] = 0; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0});
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        while (!q.isEmpty()) { int[] p = q.poll(); for (int k = 0; k < 4; k++) { int a = p[0] + dr[k], b = p[1] + dc[k];
            if (a < 0 || b < 0 || a >= R || b >= C || !open[a][b] || d[a][b] >= 0) continue; d[a][b] = d[p[0]][p[1]] + 1; q.add(new int[]{a, b}); } }
        return d[R - 1][C - 1];
    }
    static void p1293() {
        for (int t = 0; t < 400; t++) {
            int R = ri(1, 5), C = ri(1, 5); int[][] g = grid(R, C, 0, 9);
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = row[j] < 4 ? 1 : 0;
            g[0][0] = 0; g[R - 1][C - 1] = 0;
            List<int[]> blocks = new ArrayList<>(); for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) if (g[i][j] == 1) blocks.add(new int[]{i, j});
            int k = ri(1, 4), best = -1;
            for (int mask = 0; mask < (1 << blocks.size()); mask++) {
                if (Integer.bitCount(mask) > k) continue;
                boolean[] cl = new boolean[blocks.size()]; for (int i = 0; i < cl.length; i++) cl[i] = (mask >> i & 1) == 1;
                int d = bfsGrid(g, cl, blocks); if (d >= 0 && (best < 0 || d < best)) best = d;
            }
            same(best, Layer8Problems.lc1293ShortestPathInAGridWithObstaclesElimination(copy(g), k), g, k);
        }
    }

    // 1463 Cherry Pickup II: every path of each robot, all pairs of paths
    static void paths1463(int rows, int cols, int r, int c, int[] path, List<int[]> out) {
        if (c < 0 || c >= cols) return; path[r] = c;
        if (r == rows - 1) { out.add(path.clone()); return; }
        for (int d = -1; d <= 1; d++) paths1463(rows, cols, r + 1, c + d, path, out);
    }
    static void p1463() {
        for (int t = 0; t < 300; t++) {
            int R = ri(1, 5), C = ri(2, 5); int[][] g = grid(R, C, 0, 100);
            List<int[]> a = new ArrayList<>(), b = new ArrayList<>(); paths1463(R, C, 0, 0, new int[R], a); paths1463(R, C, 0, C - 1, new int[R], b);
            int best = 0;
            for (int[] x : a) for (int[] y : b) { int s = 0; for (int r = 0; r < R; r++) s += g[r][x[r]] + (x[r] == y[r] ? 0 : g[r][y[r]]); best = Math.max(best, s); }
            same(best, Layer8Problems.lc1463CherryPickupII(copy(g)), g);
        }
    }

    // 1659 Maximize Grid Happiness: tries every filling of the grid with empty, introvert and extrovert
    static void p1659() {
        for (int t = 0; t < 200; t++) {
            int m = ri(1, 3), n = ri(1, Math.min(5, 8 / m)), in = ri(0, Math.min(6, m * n)), ex = ri(0, Math.min(6, m * n));
            int cells = m * n, best = 0, total = 1; for (int i = 0; i < cells; i++) total *= 3;
            int[] kind = new int[cells];
            for (int code = 0; code < total; code++) {
                int x = code, ci = 0, ce = 0; for (int i = 0; i < cells; i++) { kind[i] = x % 3; x /= 3; if (kind[i] == 1) ci++; if (kind[i] == 2) ce++; }
                if (ci > in || ce > ex) continue;
                int h = 0;
                for (int i = 0; i < cells; i++) {
                    if (kind[i] == 0) continue; int r = i / n, c = i % n, nb = 0;
                    if (r > 0 && kind[i - n] != 0) nb++; if (r < m - 1 && kind[i + n] != 0) nb++; if (c > 0 && kind[i - 1] != 0) nb++; if (c < n - 1 && kind[i + 1] != 0) nb++;
                    h += kind[i] == 1 ? 120 - 30 * nb : 40 + 20 * nb;
                }
                best = Math.max(best, h);
            }
            same(best, Layer8Problems.lc1659MaximizeGridHappiness(m, n, in, ex), m, n, in, ex);
        }
    }

    // 1771 Maximize Palindrome Length From Subsequences: every nonempty subsequence of each word, joined
    static List<String> subs(String s) { List<String> out = new ArrayList<>(); for (int mask = 1; mask < (1 << s.length()); mask++) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < s.length(); i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i)); out.add(sb.toString()); } return out; }
    static boolean pal(String s) { for (int i = 0, j = s.length() - 1; i < j; i++, j--) if (s.charAt(i) != s.charAt(j)) return false; return true; }
    static void p1771() {
        for (int t = 0; t < 300; t++) {
            String a = rs(ri(1, 6), t % 2 == 0 ? "ab" : "abc"), b = rs(ri(1, 6), t % 2 == 0 ? "ab" : "abc");
            int best = 0; for (String x : subs(a)) for (String y : subs(b)) if (x.length() + y.length() > best && pal(x + y)) best = x.length() + y.length();
            same(best, Layer8Problems.lc1771MaximizePalindromeLengthFromSubsequences(a, b), a, b);
        }
    }

    // 1928 Minimum Cost to Reach Destination in Time: walks every trip within the time limit
    static long best1928;
    static void walk1928(List<int[]> es, int[] fee, int at, int timeLeft, long cost) {
        if (at == fee.length - 1) best1928 = Math.min(best1928, cost);
        for (int[] e : es) for (int s = 0; s < 2; s++) if (e[s] == at && e[2] <= timeLeft) walk1928(es, fee, e[1 - s], timeLeft - e[2], cost + fee[e[1 - s]]);
    }
    static void p1928() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 5); List<int[]> es = new ArrayList<>();
            for (int i = 0, m = ri(n - 1, 2 * n); i < m; i++) { int u = ri(0, n - 1), v = ri(0, n - 1); if (u != v) es.add(new int[]{u, v, ri(2, 6)}); }
            int maxTime = ri(2, 14); int[] fee = ia(n, 1, t % 2 == 0 ? 3 : 1000);
            best1928 = Long.MAX_VALUE; walk1928(es, fee, 0, maxTime, fee[0]);
            int[][] edges = es.toArray(new int[0][]);
            same(best1928 == Long.MAX_VALUE ? -1 : best1928, Layer8Problems.lc1928MinimumCostToReachDestinationInTime(maxTime, copy(edges), copy(fee)), maxTime, edges, fee);
        }
    }

    // 2573 Find the String with LCP: tries every word in dictionary order and builds its table directly
    static int[][] lcpOf(String w) { int n = w.length(); int[][] l = new int[n][n]; for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) { int k = 0; while (i + k < n && j + k < n && w.charAt(i + k) == w.charAt(j + k)) k++; l[i][j] = k; } return l; }
    static void p2573() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5); int[][] lcp = lcpOf(rs(n, t % 2 == 0 ? "ab" : "abcde"));
            if (t % 3 == 1) { int i = ri(0, n - 1), j = ri(0, n - 1); lcp[i][j] = ri(0, n); }
            if (t % 3 == 2) { int i = ri(0, n - 1), j = ri(0, n - 1); lcp[i][j] = lcp[j][i] = ri(0, n); }
            String exp = ""; int total = 1; for (int i = 0; i < n; i++) total *= n;
            for (int code = 0; code < total && exp.isEmpty(); code++) {
                char[] w = new char[n]; int x = code; for (int i = n - 1; i >= 0; i--) { w[i] = (char) ('a' + x % n); x /= n; }
                if (Arrays.deepEquals(lcpOf(new String(w)), lcp)) exp = new String(w);
            }
            same(exp, Layer8Problems.lc2573FindTheStringWithLcp(copy(lcp)), lcp);
        }
    }

    // 2577 Minimum Time to Visit a Cell In a Grid: second-by-second flood over (cell, time), a move every second
    static void p2577() {
        for (int t = 0; t < 300; t++) {
            int R = ri(2, 5), C = ri(2, 5); int[][] g = grid(R, C, 0, t % 2 == 0 ? 6 : 20); g[0][0] = 0;
            int limit = 30 + 2 * R * C; boolean[][] now = new boolean[R][C]; now[0][0] = true; int exp = -1;
            for (int time = 0; time <= limit && exp < 0; time++) {
                if (now[R - 1][C - 1]) { exp = time; break; }
                boolean[][] nx = new boolean[R][C];
                for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (now[r][c]) for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int a = r + m[0], b = c + m[1]; if (a >= 0 && b >= 0 && a < R && b < C && g[a][b] <= time + 1) nx[a][b] = true; }
                now = nx;
            }
            same(exp, Layer8Problems.lc2577MinimumTimeToVisitACellInAGrid(copy(g)), g);
        }
    }

    // 3341 and 3342 Find Minimum Time to Reach Last Room: second-by-second flood over (cell, moves made so far even or odd), waiting allowed
    static int ref3341(int[][] mt, boolean alternating) {
        int R = mt.length, C = mt[0].length; int top = 0; for (int[] row : mt) for (int v : row) top = Math.max(top, v);
        int limit = top + 4 * R * C + 10;
        boolean[][][] at = new boolean[R][C][2]; at[0][0][0] = true;
        Map<Integer, List<int[]>> arrive = new HashMap<>();             // arrivals scheduled for a later second
        for (int time = 0; time <= limit; time++) {
            for (int[] a : arrive.getOrDefault(time, Collections.emptyList())) at[a[0]][a[1]][a[2]] = true;
            if (at[R - 1][C - 1][0] || at[R - 1][C - 1][1]) return time;
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) for (int p = 0; p < 2; p++) if (at[r][c][p])
                for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int a = r + m[0], b = c + m[1]; if (a < 0 || b < 0 || a >= R || b >= C || mt[a][b] > time) continue;
                    int land = time + (alternating && p == 1 ? 2 : 1);
                    arrive.computeIfAbsent(land, z -> new ArrayList<>()).add(new int[]{a, b, 1 - p});
                }
        }
        return -1;
    }
    static void p3341() {
        for (int t = 0; t < 300; t++) {
            int[][] g = grid(ri(2, 5), ri(2, 5), 0, t % 2 == 0 ? 5 : 25); g[0][0] = 0;
            same(ref3341(g, false), Layer8Problems.lc3341FindMinimumTimeToReachLastRoomI(copy(g)), g);
        }
    }
    static void p3342() {
        for (int t = 0; t < 300; t++) {
            int[][] g = grid(ri(2, 5), ri(2, 5), 0, t % 2 == 0 ? 5 : 25); g[0][0] = 0;
            same(ref3341(g, true), Layer8Problems.lc3342FindMinimumTimeToReachLastRoomII(copy(g)), g);
        }
    }

    // 3472 Longest Palindromic Subsequence After at Most K Operations: every subsequence, priced by the circular distance of each mirrored pair
    static void p3472() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 11), t % 2 == 0 ? "abyz" : "amnz"); int k = ri(1, 30), best = 0;
            for (int mask = 1; mask < (1 << s.length()); mask++) {
                int len = Integer.bitCount(mask); if (len <= best) continue;
                StringBuilder sb = new StringBuilder(); for (int i = 0; i < s.length(); i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
                int cost = 0; for (int i = 0, j = len - 1; i < j; i++, j--) { int d = Math.abs(sb.charAt(i) - sb.charAt(j)); cost += Math.min(d, 26 - d); }
                if (cost <= k) best = len;
            }
            same(best, Layer8Problems.lc3472LongestPalindromicSubsequenceAfterAtMostKOperations(s, k), s, k);
        }
    }

    // 1638 Count Substrings That Differ by One Character: every pair of starts and every length
    static void p1638() {
        for (int t = 0; t < 300; t++) {
            String a = rs(ri(1, 12), t % 2 == 0 ? "ab" : "abc"), b = rs(ri(1, 12), t % 2 == 0 ? "ab" : "abc"); int cnt = 0;
            for (int i = 0; i < a.length(); i++) for (int j = 0; j < b.length(); j++) for (int L = 1; i + L <= a.length() && j + L <= b.length(); L++) {
                int diff = 0; for (int x = 0; x < L; x++) if (a.charAt(i + x) != b.charAt(j + x)) diff++; if (diff == 1) cnt++; }
            same(cnt, Layer8Problems.lc1638CountSubstringsThatDifferByOneCharacter(a, b), a, b);
        }
    }

    // 1654 Minimum Jumps to Reach Home: breadth-first search with a far wider window
    static void p1654() {
        for (int t = 0; t < 400; t++) {
            boolean big = t >= 360;                                  // the last cases go to the problem's limits (2000)
            int a = big ? ri(1, 2000) : ri(1, 30), b = big ? ri(1, 2000) : ri(1, 30), x = big ? ri(0, 2000) : ri(0, 60);
            int[] forb = big ? distinct(ri(1, 1000), 1, 2000) : distinct(ri(1, 8), 1, 80); final int xx = x;
            forb = Arrays.stream(forb).filter(v -> v != xx).toArray(); if (forb.length == 0) forb = new int[]{x + 1};
            int bound = 20000; boolean[][] seen = new boolean[bound + 1][2]; for (int f : forb) seen[f][0] = seen[f][1] = true;
            ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0}); seen[0][0] = true; int exp = -1;
            outer:
            for (int d = 0; !q.isEmpty(); d++) for (int s = q.size(); s > 0; s--) { int[] p = q.poll(); if (p[0] == x) { exp = d; break outer; }
                if (p[0] + a <= bound && !seen[p[0] + a][0]) { seen[p[0] + a][0] = true; q.add(new int[]{p[0] + a, 0}); }
                if (p[1] == 0 && p[0] - b >= 0 && !seen[p[0] - b][1]) { seen[p[0] - b][1] = true; q.add(new int[]{p[0] - b, 1}); } }
            same(exp, Layer8Problems.lc1654MinimumJumpsToReachHome(copy(forb), a, b, x), forb, a, b, x);
        }
    }

    // 2662 Minimum Cost of a Path With Special Roads: Floyd-Warshall over start, target and every road end
    static void p2662() {
        for (int t = 0; t < 400; t++) {
            int[] st = {ri(1, 20), ri(1, 20)}, tg = {ri(st[0], 25), ri(st[1], 25)}; int k = ri(0, 6);
            int[][] roads = new int[k][]; for (int i = 0; i < k; i++) roads[i] = new int[]{ri(1, 25), ri(1, 25), ri(1, 25), ri(1, 25), ri(1, t % 2 == 0 ? 5 : 40)};
            int P = 2 + 2 * k; int[][] pt = new int[P][]; pt[0] = st; pt[1] = tg;
            for (int i = 0; i < k; i++) { pt[2 + 2 * i] = new int[]{roads[i][0], roads[i][1]}; pt[3 + 2 * i] = new int[]{roads[i][2], roads[i][3]}; }
            long[][] d = new long[P][P];
            for (int i = 0; i < P; i++) for (int j = 0; j < P; j++) d[i][j] = Math.abs(pt[i][0] - pt[j][0]) + Math.abs(pt[i][1] - pt[j][1]);
            for (int i = 0; i < k; i++) d[2 + 2 * i][3 + 2 * i] = Math.min(d[2 + 2 * i][3 + 2 * i], roads[i][4]);
            for (int m = 0; m < P; m++) for (int i = 0; i < P; i++) for (int j = 0; j < P; j++) d[i][j] = Math.min(d[i][j], d[i][m] + d[m][j]);
            same(d[0][1], Layer8Problems.lc2662MinimumCostOfAPathWithSpecialRoads(st.clone(), tg.clone(), copy(roads)), st, tg, roads);
        }
    }

    // 3592 Inverse Coin Change: tries every set of coin sizes up to n
    static long ways(int amount, List<Integer> coins) { long[] w = new long[amount + 1]; w[0] = 1; for (int c : coins) for (int s = c; s <= amount; s++) w[s] += w[s - c]; return w[amount]; }
    static void p3592() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 9); int[] nw = new int[n]; List<Integer> base = new ArrayList<>(); for (int c = 1; c <= n; c++) if (rb()) base.add(c);
            for (int i = 1; i <= n; i++) nw[i - 1] = (int) ways(i, base);
            if (t % 3 == 1) nw[ri(0, n - 1)] += ri(-1, 2); if (t % 3 == 2) nw[ri(0, n - 1)] = ri(0, 4);
            for (int i = 0; i < n; i++) nw[i] = Math.max(0, nw[i]);
            List<Integer> exp = new ArrayList<>();
            for (int mask = 0; mask < (1 << n); mask++) {
                List<Integer> cs = new ArrayList<>(); for (int c = 1; c <= n; c++) if ((mask >> (c - 1) & 1) == 1) cs.add(c);
                boolean ok = true; for (int i = 1; i <= n && ok; i++) ok = ways(i, cs) == nw[i - 1];
                if (ok) { exp = cs; break; }
            }
            same(exp, Layer8Problems.lc3592InverseCoinChange(copy(nw)), nw);
        }
    }

    // 1639 Number of Ways to Form a Target String: every rising choice of columns, times the words holding each letter there
    static long ways1639(String[] w, String tg, int col, int j) {
        if (j == tg.length()) return 1; long s = 0;
        for (int c = col; c < w[0].length(); c++) { int cnt = 0; for (String x : w) if (x.charAt(c) == tg.charAt(j)) cnt++; if (cnt > 0) s += cnt * ways1639(w, tg, c + 1, j + 1); }
        return s;
    }
    static void p1639() {
        for (int t = 0; t < 300; t++) {
            int L = ri(1, 9); String[] w = new String[ri(1, 5)]; for (int i = 0; i < w.length; i++) w[i] = rs(L, t % 2 == 0 ? "ab" : "abc");
            String tg = rs(ri(1, Math.min(L, 5)), t % 2 == 0 ? "ab" : "abc");
            same(ways1639(w, tg, 0, 0) % 1_000_000_007L, Layer8Problems.lc1639NumberOfWaysToFormATargetStringGivenADictionary(w.clone(), tg), w, tg);
        }
    }

    // 1937 Maximum Number of Points with Cost: every choice of one column per row
    static long best1937(int[][] p, int r, int prev) {
        long best = Long.MIN_VALUE;
        for (int c = 0; c < p[0].length; c++) { long v = p[r][c] - (prev < 0 ? 0 : Math.abs(c - prev)) + (r + 1 < p.length ? best1937(p, r + 1, c) : 0); best = Math.max(best, v); }
        return best;
    }
    static void p1937() {
        for (int t = 0; t < 300; t++) {
            int[][] p = grid(ri(1, 5), ri(1, 5), 0, t % 2 == 0 ? 5 : 100000);
            same(best1937(p, 0, -1), Layer8Problems.lc1937MaximumNumberOfPointsWithCost(copy(p)), p);
        }
    }

    // 1977 Number of Ways to Separate Numbers: every way to cut the digits, compared as big numbers
    static void p1977() {
        for (int t = 0; t < 300; t++) {
            String num = rs(ri(1, 13), t % 3 == 0 ? "01" : t % 3 == 1 ? "12" : "0123456789"); int n = num.length(); long cnt = 0;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                List<String> parts = new ArrayList<>(); int from = 0;
                for (int i = 1; i <= n; i++) if (i == n || (mask >> (i - 1) & 1) == 1) { parts.add(num.substring(from, i)); from = i; }
                boolean ok = true; java.math.BigInteger last = java.math.BigInteger.ZERO;
                for (String p : parts) { if (p.charAt(0) == '0') { ok = false; break; } java.math.BigInteger v = new java.math.BigInteger(p); if (v.compareTo(last) < 0) { ok = false; break; } last = v; }
                if (ok) cnt++;
            }
            same(cnt % 1_000_000_007L, Layer8Problems.lc1977NumberOfWaysToSeparateNumbers(num), num);
        }
    }

    // 2430 Maximum Deletions on a String: plain recursion over every allowed step
    static int ref2430(String s) { int best = 1; for (int l = 1; 2 * l <= s.length(); l++) if (s.substring(0, l).equals(s.substring(l, 2 * l))) best = Math.max(best, 1 + ref2430(s.substring(l))); return best; }
    static void p2430() {
        for (int t = 0; t < 300; t++) { String s = rs(ri(1, 14), t % 3 == 0 ? "a" : t % 3 == 1 ? "ab" : "abc"); same(ref2430(s), Layer8Problems.lc2430MaximumDeletionsOnAString(s), s); }
    }

    // 2812 Find the Safest Path in a Grid: the largest limit under which cells at least that far from every thief still join the corners
    static void p2812() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7); int[][] g = grid(n, n, 0, 99); for (int[] row : g) for (int j = 0; j < n; j++) row[j] = row[j] < (t % 2 == 0 ? 20 : 4) ? 1 : 0;
            g[ri(0, n - 1)][ri(0, n - 1)] = 1;
            int[][] near = new int[n][n];
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) { int d = Integer.MAX_VALUE; for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) if (g[a][b] == 1) d = Math.min(d, Math.abs(a - r) + Math.abs(b - c)); near[r][c] = d; }
            int exp = 0;
            for (int lim = 2 * n; lim >= 0; lim--) {
                if (near[0][0] < lim) continue; boolean[][] seen = new boolean[n][n]; seen[0][0] = true; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0});
                while (!q.isEmpty()) { int[] p = q.poll(); for (int[] m : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = p[0] + m[0], b = p[1] + m[1];
                    if (a < 0 || b < 0 || a >= n || b >= n || seen[a][b] || near[a][b] < lim) continue; seen[a][b] = true; q.add(new int[]{a, b}); } }
                if (seen[n - 1][n - 1]) { exp = lim; break; }
            }
            List<List<Integer>> in = lists(g);
            same(exp, Layer8Problems.lc2812FindTheSafestPathInAGrid(in), in);
        }
    }

    // 3504 Longest Palindrome After Substring Concatenation II: every substring of s (maybe empty) joined to every substring of t (maybe empty)
    static void p3504() {
        for (int t = 0; t < 300; t++) {
            String s = rs(ri(1, 8), t % 2 == 0 ? "ab" : "abc"), u = rs(ri(1, 8), t % 2 == 0 ? "ab" : "abc"); int best = 0;
            for (int i = 0; i <= s.length(); i++) for (int j = i; j <= s.length(); j++) for (int a = 0; a <= u.length(); a++) for (int b = a; b <= u.length(); b++) {
                String x = s.substring(i, j) + u.substring(a, b); if (x.length() > best && pal(x)) best = x.length(); }
            same(best, Layer8Problems.lc3504LongestPalindromeAfterSubstringConcatenationII(s, u), s, u);
        }
    }

    // 3594 Minimum Time to Transport All Individuals: relaxes every move over all states until nothing improves (no priority queue)
    static void p3594() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 4), k = ri(1, 3), m = ri(1, 4); int[] time = ia(n, 1, 10); double[] mul = new double[m];
            for (int i = 0; i < m; i++) mul[i] = ri(10, 50) / 10.0;
            int full = (1 << n) - 1; double INF = 1e18; double[][][] best = new double[1 << n][m][2];
            for (double[][] a : best) for (double[] b : a) Arrays.fill(b, INF); best[full][0][0] = 0;
            for (boolean changed = true; changed; ) {
                changed = false;
                for (int w = 0; w <= full; w++) for (int st = 0; st < m; st++) for (int side = 0; side < 2; side++) {
                    double cur = best[w][st][side]; if (cur >= INF || w == 0) continue;
                    if (side == 0) for (int g = w; g > 0; g = (g - 1) & w) { if (Integer.bitCount(g) > k) continue; int slow = 0; for (int i = 0; i < n; i++) if ((g >> i & 1) == 1) slow = Math.max(slow, time[i]);
                        double d = slow * mul[st]; int ns = (st + (int) Math.floor(d)) % m; if (cur + d < best[w & ~g][ns][1] - 1e-12) { best[w & ~g][ns][1] = cur + d; changed = true; } }
                    else for (int i = 0; i < n; i++) if ((w >> i & 1) == 0) { double d = time[i] * mul[st]; int ns = (st + (int) Math.floor(d)) % m;
                        if (cur + d < best[w | 1 << i][ns][0] - 1e-12) { best[w | 1 << i][ns][0] = cur + d; changed = true; } }
                }
            }
            double exp = INF; for (int st = 0; st < m; st++) exp = Math.min(exp, best[0][st][1]);
            same(exp >= INF ? -1.0 : exp, Layer8Problems.lc3594MinimumTimeToTransportAllIndividuals(n, k, m, copy(time), mul.clone()), n, k, m, time, mul);
        }
    }

    // ==== END PROBLEMS
}
