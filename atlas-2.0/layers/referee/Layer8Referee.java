// V1 · 2026-12-21 21:05 CST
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
        for (int t = 1; t <= 300; t++) { int target = t <= 200 ? t : ri(1, 1000); same(ref818(target), Layer8Problems.lc818RaceCar(target), target); }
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

    // ==== END PROBLEMS
}
