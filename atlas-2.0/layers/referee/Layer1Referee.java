import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

// The referee for layer 1 (job 10): every coded problem of Layer1Problems is run against plain reference code
// (brute force, a simulation or a known answer) on small random inputs with a fixed seed. Each method pNUMBER
// tests one problem. Run: javac --release 11 -d OUT layers/java/*.java layers/referee/Layer1Referee.java && java -cp OUT Layer1Referee
public class Layer1Referee {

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

    // ---- running
    // The tests run on a thread with a large stack, so deep reference recursion needs no java flag.
    // With problem numbers as arguments, only those problems run.
    static final Set<Integer> only = new HashSet<>();

    public static void main(String[] args) throws InterruptedException {
        for (String a : args) only.add(Integer.parseInt(a));
        Thread t = new Thread(null, Layer1Referee::runAll, "referee", 1L << 29);
        t.start();
        t.join();
        if (!wrongs.isEmpty()) System.exit(1);
    }

    static void runAll() {
        long start = System.nanoTime();
        List<Method> ms = new ArrayList<>();
        for (Method m : Layer1Referee.class.getDeclaredMethods())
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
        System.out.println("Layer 1: " + ms.size() + " problems, " + checks + " checks, " + wrongs.size() + " wrong ("
                + (System.nanoTime() - start) / 1_000_000 + " ms)");
    }

    // ==== BEGIN PROBLEMS

    // ---- 48 problems, Layer1Problems.java lines 9 to 552
    // 6 ZigZag Conversion: walk the rows down and up one letter at a time, then join the rows
    static void p6() {
        String alpha = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ,.";
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t < 350 ? 30 : 1000, alpha);
            int rows = t % 10 == 0 ? 1 : ri(1, t < 350 ? 12 : 1000);
            same(ref6(s, rows), Layer1Problems.lc6ZigzagConversion(s, rows), s, rows);
        }
    }
    static String ref6(String s, int rows) {
        List<StringBuilder> b = new ArrayList<>();
        for (int i = 0; i < rows; i++) b.add(new StringBuilder());
        int r = 0, dir = 1;
        for (char ch : s.toCharArray()) {
            b.get(r).append(ch);
            if (rows == 1) continue;
            if (r == 0) dir = 1; else if (r == rows - 1) dir = -1;
            r += dir;
        }
        StringBuilder out = new StringBuilder();
        for (StringBuilder x : b) out.append(x);
        return out.toString();
    }

    // 12 Integer to Roman: greedy over the thirteen value-symbol pairs, largest first
    static void p12() {
        for (int n = 1; n <= 3999; n++) same(ref12(n), Layer1Problems.lc12IntegerToRoman(n), n);
    }
    static String ref12(int n) {
        int[] v = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] s = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < v.length; i++) while (n >= v[i]) { out.append(s[i]); n -= v[i]; }
        return out.toString();
    }

    // 14 Longest Common Prefix: grow the prefix while every word has the same next letter
    static void p14() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 50 ? 3 : 20);
            String base = rs(0, 12, "abc");
            String[] w = new String[n];
            for (int i = 0; i < n; i++) {
                int keep = ri(0, base.length());
                w[i] = rb() ? base.substring(0, keep) + rs(0, 4, "abc") : rs(0, 6, "ab");
                if (t % 7 == 0) w[i] = base;
            }
            same(ref14(w), Layer1Problems.lc14LongestCommonPrefix(copy(w)), (Object) w);
        }
    }
    static String ref14(String[] w) {
        int len = 0;
        while (true) {
            boolean ok = true;
            for (String x : w) if (x.length() <= len || x.charAt(len) != w[0].charAt(len)) { ok = false; break; }
            if (!ok) break;
            len++;
        }
        return w[0].substring(0, len);
    }

    // 58 Length of Last Word: split on spaces and take the last piece's length
    static void p58() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t < 300 ? 15 : 200, "ab  ");
            if (s.trim().isEmpty()) s = s + "a" + rs(0, 3, " ");
            String[] parts = s.trim().split(" +");
            same(parts[parts.length - 1].length(), Layer1Problems.lc58LengthOfLastWord(s), s);
        }
        same(1, Layer1Problems.lc58LengthOfLastWord("a"), "a");
    }

    // 66 Plus One: schoolbook addition with a carry from the right
    static void p66() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 300 ? 6 : 100);
            int[] d = ia(n, 0, 9);
            if (t % 5 == 0) Arrays.fill(d, 9);
            if (n > 1 && d[0] == 0) d[0] = ri(1, 9);
            if (t == 0) d = new int[]{0};
            int[] in = copy(d);
            same(ref66(d), Layer1Problems.lc66PlusOne(copy(d)), in);
        }
    }
    static int[] ref66(int[] d) {
        int[] r = d.clone();
        int carry = 1;
        for (int i = r.length - 1; i >= 0 && carry > 0; i--) { int s = r[i] + carry; r[i] = s % 10; carry = s / 10; }
        if (carry == 0) return r;
        int[] out = new int[r.length + 1]; out[0] = 1; System.arraycopy(r, 0, out, 1, r.length); return out;
    }

    // 89 Gray Code: check the list starts at 0, holds every n-bit number once, and neighbours (wrapping) differ in one bit
    static void p89() {
        for (int n = 1; n <= 16; n++) {
            List<Integer> g = Layer1Problems.lc89GrayCode(n);
            int size = 1 << n;
            check(g.size() == size, "n", n, "size", g.size());
            if (g.size() != size) continue;
            check(g.get(0) == 0, "n", n, "first", g.get(0));
            boolean[] seen = new boolean[size];
            int bad = -1, far = -1;
            for (int i = 0; i < size; i++) {
                int v = g.get(i);
                if (v < 0 || v >= size || seen[v]) { if (bad < 0) bad = i; continue; }
                seen[v] = true;
                int x = v ^ g.get((i + 1) % size);
                if (x == 0 || (x & (x - 1)) != 0) { if (far < 0) far = i; }
            }
            check(bad < 0, "n", n, "bad or repeated value at", bad);
            check(far < 0, "n", n, "neighbours differ in more than one bit at", far);
        }
    }

    // 160 Intersection of Two Linked Lists: put every node of the first list in an identity set, walk the second
    static void p160() {
        for (int t = 0; t < 400; t++) {
            int la = ri(0, 8), lb = ri(0, 8), lc = ri(0, 8);
            if (la + lc == 0) la = 1;
            if (lb + lc == 0) lb = 1;
            Layer1.ListNode tail = node(ia(lc, 1, 5));
            Layer1.ListNode a = join160(node(ia(la, 1, 5)), tail), b = join160(node(ia(lb, 1, 5)), tail);
            Set<Layer1.ListNode> inA = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Layer1.ListNode p = a; p != null; p = p.next) inA.add(p);
            Layer1.ListNode want = null;
            for (Layer1.ListNode p = b; p != null; p = p.next) if (inA.contains(p)) { want = p; break; }
            int[] av = vals(a), bv = vals(b);
            Layer1.ListNode got = Layer1Problems.lc160IntersectionOfTwoLinkedLists(a, b);
            check(got == want, "a", av, "b", bv, "shared tail length", lc);
            check(Arrays.equals(av, vals(a)) && Arrays.equals(bv, vals(b)), "lists changed", av, bv);
        }
    }
    static Layer1.ListNode join160(Layer1.ListNode head, Layer1.ListNode tail) {
        if (head == null) return tail;
        Layer1.ListNode p = head;
        while (p.next != null) p = p.next;
        p.next = tail;
        return head;
    }

    // 165 Compare Version Numbers: strip leading zeros of each part, pad with zeros, compare as big numbers
    static void p165() {
        for (int t = 0; t < 500; t++) {
            String a = gen165(), b = t % 6 == 0 ? a : gen165();
            if (t % 5 == 0) b = a + ".0" + (rb() ? ".00" : "");
            same(ref165(a, b), Layer1Problems.lc165CompareVersionNumbers(a, b), a, b);
        }
        same(0, Layer1Problems.lc165CompareVersionNumbers("2147483647", "2147483647.0"), "max");
    }
    static String gen165() {
        int parts = ri(1, 4);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts; i++) {
            if (i > 0) sb.append('.');
            int kind = ri(0, 4);
            if (kind == 0) sb.append(rs(1, 3, "0"));
            else if (kind == 1) sb.append(rs(0, 2, "0")).append(ri(0, 3));
            else if (kind == 2) sb.append((int) rl(0, Integer.MAX_VALUE));
            else sb.append(ri(0, 12));
        }
        return sb.toString();
    }
    static int ref165(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            java.math.BigInteger p = new java.math.BigInteger(i < x.length ? x[i] : "0"), q = new java.math.BigInteger(i < y.length ? y[i] : "0");
            int c = p.compareTo(q);
            if (c != 0) return c < 0 ? -1 : 1;
        }
        return 0;
    }

    // 190 Reverse Bits: move each of the 32 bits to its mirrored place one at a time
    static void p190() {
        for (int t = 0; t < 500; t++) {
            int n = t < 4 ? new int[]{0, -1, 1, Integer.MIN_VALUE}[t] : (t % 3 == 0 ? 1 << ri(0, 31) : rnd.nextInt());
            int r = 0;
            for (int i = 0; i < 32; i++) if (((n >>> i) & 1) == 1) r |= 1 << (31 - i);
            same(r, Layer1Problems.lc190ReverseBits(n), n);
        }
    }

    // 201 Bitwise AND of Numbers Range: AND every number of the range one by one
    static void p201() {
        for (int t = 0; t < 500; t++) {
            int left, right;
            if (t < 200) { left = ri(0, 300); right = ri(left, 300); }
            else { left = (int) rl(0, Integer.MAX_VALUE); right = (int) Math.min((long) Integer.MAX_VALUE, (long) left + ri(0, 3000)); }
            if (t == 1) { left = Integer.MAX_VALUE; right = Integer.MAX_VALUE; }
            if (t == 2) { left = Integer.MAX_VALUE - 5; right = Integer.MAX_VALUE; }
            int and = left;
            for (long v = left; v <= right; v++) and &= (int) v;
            same(and, Layer1Problems.lc201BitwiseAndOfNumbersRange(left, right), left, right);
        }
    }

    // 231 Power of Two: keep doubling 1 and see if n is met
    static void p231() {
        for (int t = 0; t < 500; t++) {
            int n = t < 6 ? new int[]{0, 1, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, 1 << 30}[t] : (t % 3 == 0 ? (1 << ri(0, 30)) + ri(-1, 1) : rnd.nextInt());
            boolean want = false;
            for (long p = 1; p <= Integer.MAX_VALUE; p *= 2) if (p == n) want = true;
            same(want, Layer1Problems.lc231PowerOfTwo(n), n);
        }
    }

    // 292 Nim Game: game table, a heap wins when some move of 1 to 3 leaves a losing heap
    static void p292() {
        int lim = 3000;
        boolean[] win = new boolean[lim + 1];
        for (int n = 1; n <= lim; n++) for (int k = 1; k <= 3 && k <= n; k++) if (!win[n - k]) win[n] = true;
        for (int n = 1; n <= lim; n++) same(win[n], Layer1Problems.lc292NimGame(n), n);
        for (int t = 0; t < 200; t++) { int n = ri(lim, Integer.MAX_VALUE); same(n % 4 != 0, Layer1Problems.lc292NimGame(n), n); }
    }

    // 331 Verify Preorder Serialization of a Binary Tree: recursive parse that must use every token exactly
    static void p331() {
        for (int t = 0; t < 500; t++) {
            List<String> tok = new ArrayList<>();
            if (t % 2 == 0) gen331(tok, ri(0, 4));
            else { int n = ri(1, 15); for (int i = 0; i < n; i++) tok.add(rb() ? "#" : String.valueOf(ri(0, 100))); }
            if (t % 4 == 2 && !tok.isEmpty()) {        // spoil a valid one a little
                int i = ri(0, tok.size() - 1);
                if (rb()) tok.remove(i); else tok.add(i, rb() ? "#" : "7");
                if (tok.isEmpty()) tok.add("#");
            }
            String s = String.join(",", tok);
            int[] pos = {0};
            boolean want = parse331(tok, pos) && pos[0] == tok.size();
            same(want, Layer1Problems.lc331VerifyPreorderSerializationOfABinaryTree(s), s);
        }
    }
    static void gen331(List<String> tok, int depth) {
        if (depth == 0 || ri(0, 3) == 0) { tok.add("#"); return; }
        tok.add(String.valueOf(ri(0, 100)));
        gen331(tok, depth - 1); gen331(tok, depth - 1);
    }
    static boolean parse331(List<String> tok, int[] pos) {
        if (pos[0] >= tok.size()) return false;
        String x = tok.get(pos[0]++);
        if (x.equals("#")) return true;
        return parse331(tok, pos) && parse331(tok, pos);
    }

    // 393 UTF-8 Validation: read each character's length from its first byte with masks, then check its follow-on bytes
    static void p393() {
        for (int t = 0; t < 500; t++) {
            List<Integer> d = new ArrayList<>();
            int chars = ri(1, 6);
            for (int c = 0; c < chars; c++) {
                int len = ri(1, 4);
                if (len == 1) d.add(ri(0, 127));
                else {
                    d.add(len == 2 ? ri(0xC0, 0xDF) : len == 3 ? ri(0xE0, 0xEF) : ri(0xF0, 0xF7));
                    for (int k = 1; k < len; k++) d.add(ri(0x80, 0xBF));
                }
            }
            if (t % 3 == 1) d.set(ri(0, d.size() - 1), ri(0, 255));
            if (t % 3 == 2) { if (rb() && d.size() > 1) d.remove(ri(0, d.size() - 1)); else d.add(ri(0, d.size()), ri(0, 255)); }
            if (t % 10 == 9) { d.clear(); int n = ri(1, 6); for (int i = 0; i < n; i++) d.add(ri(0, 255)); }
            int[] a = arr(d);
            same(ref393(a), Layer1Problems.lc393Utf8Validation(copy(a)), a);
        }
    }
    static boolean ref393(int[] a) {
        int i = 0;
        while (i < a.length) {
            int b = a[i], len;
            if ((b & 0x80) == 0) len = 1;
            else if ((b & 0xE0) == 0xC0) len = 2;
            else if ((b & 0xF0) == 0xE0) len = 3;
            else if ((b & 0xF8) == 0xF0) len = 4;
            else return false;
            if (i + len > a.length) return false;
            for (int k = 1; k < len; k++) if ((a[i + k] & 0xC0) != 0x80) return false;
            i += len;
        }
        return true;
    }

    // 419 Battleships in a Board: count connected groups of X cells by flood fill on a valid board
    static void p419() {
        for (int t = 0; t < 400; t++) {
            int r = ri(1, t < 300 ? 8 : 40), c = ri(1, t < 300 ? 8 : 40);
            char[][] b = new char[r][c];
            for (char[] row : b) Arrays.fill(row, '.');
            int tries = ri(0, r * c);
            for (int k = 0; k < tries; k++) {
                int len = ri(1, Math.max(r, c)), sr = ri(0, r - 1), sc = ri(0, c - 1);
                boolean down = rb();
                int er = down ? sr + len - 1 : sr, ec = down ? sc : sc + len - 1;
                if (er >= r || ec >= c) continue;
                boolean free = true;
                for (int i = sr - 1; i <= er + 1 && free; i++) for (int j = sc - 1; j <= ec + 1; j++)
                    if (i >= 0 && j >= 0 && i < r && j < c && b[i][j] == 'X') { free = false; break; }
                if (!free) continue;
                for (int i = sr; i <= er; i++) for (int j = sc; j <= ec; j++) b[i][j] = 'X';
            }
            char[][] in = copy(b);
            int want = 0;
            boolean[][] seen = new boolean[r][c];
            for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) if (b[i][j] == 'X' && !seen[i][j]) { want++; fill419(b, seen, i, j); }
            same(want, Layer1Problems.lc419BattleshipsInABoard(copy(b)), (Object) in);
        }
    }
    static void fill419(char[][] b, boolean[][] seen, int i, int j) {
        if (i < 0 || j < 0 || i >= b.length || j >= b[0].length || seen[i][j] || b[i][j] != 'X') return;
        seen[i][j] = true;
        fill419(b, seen, i + 1, j); fill419(b, seen, i - 1, j); fill419(b, seen, i, j + 1); fill419(b, seen, i, j - 1);
    }

    // 434 Number of Segments in a String: split on spaces and count the non-empty pieces
    static void p434() {
        for (int t = 0; t < 500; t++) {
            String s = t == 0 ? "" : rs(0, t < 300 ? 12 : 300, "ab!@#$%^&*()_+-=',.:9    ");
            int want = 0;
            for (String p : s.split(" ")) if (!p.isEmpty()) want++;
            same(want, Layer1Problems.lc434NumberOfSegmentsInAString(s), s);
        }
    }

    // 461 Hamming Distance: compare the two numbers bit by bit
    static void p461() {
        for (int t = 0; t < 500; t++) {
            int x = t < 3 ? new int[]{0, Integer.MAX_VALUE, 1}[t] : (int) rl(0, Integer.MAX_VALUE), y = t % 4 == 0 ? x : (int) rl(0, Integer.MAX_VALUE);
            int want = 0;
            for (int i = 0; i < 32; i++) if (((x >> i) & 1) != ((y >> i) & 1)) want++;
            same(want, Layer1Problems.lc461HammingDistance(x, y), x, y);
        }
    }

    // 470 Implement Rand10() Using Rand7(): properties only; every answer is 1..10, and over all 49 first pairs of draws
    // the answers given without a redraw are spread exactly evenly over 1..10; random draws look roughly uniform
    static void p470() {
        int[] even = new int[11];
        int quick = 0;
        for (int a = 1; a <= 7; a++) for (int b = 1; b <= 7; b++) {
            final int[] feed = {a, b};
            final int[] calls = {0};
            IntSupplier r7 = () -> { int i = calls[0]++; return i < 2 ? feed[i] : ri(1, 7); };
            int v = Layer1Problems.lc470ImplementRand10UsingRand7(r7);
            check(v >= 1 && v <= 10, "out of range", v);
            if (calls[0] == 2 && v >= 1 && v <= 10) { even[v]++; quick++; }
        }
        check(quick > 0, "never answered from the first two draws");
        for (int v = 2; v <= 10; v++) check(even[v] == even[1], "uneven answers from first draws", even);
        int[] count = new int[11];
        int draws = 20000;
        for (int i = 0; i < draws; i++) {
            int v = Layer1Problems.lc470ImplementRand10UsingRand7(() -> ri(1, 7));
            check(v >= 1 && v <= 10, "out of range", v);
            if (v >= 1 && v <= 10) count[v]++;
        }
        for (int v = 1; v <= 10; v++) check(Math.abs(count[v] - draws / 10) < 300, "far from uniform", count);
    }

    // 482 License Key Formatting: drop dashes, upper-case, then cut groups of k from the right end
    static void p482() {
        for (int t = 0; t < 500; t++) {
            String s = rs(1, t < 300 ? 15 : 300, "aB3z-Y--");
            int k = t % 5 == 0 ? ri(1, 10000) : ri(1, 6);
            same(ref482(s, k), Layer1Problems.lc482LicenseKeyFormatting(s, k), s, k);
        }
        same("", Layer1Problems.lc482LicenseKeyFormatting("---", 2), "---", 2);
    }
    static String ref482(String s, int k) {
        StringBuilder chars = new StringBuilder();
        for (char ch : s.toCharArray()) if (ch != '-') chars.append(Character.toUpperCase(ch));
        List<String> groups = new ArrayList<>();
        int end = chars.length();
        while (end > 0) { int st = Math.max(0, end - k); groups.add(0, chars.substring(st, end)); end = st; }
        return String.join("-", groups);
    }

    // 520 Detect Capital: the word equals its upper form, its lower form, or a capital followed by a lower tail
    static void p520() {
        for (int t = 0; t < 500; t++) {
            String w = rs(1, t < 300 ? 5 : 100, t % 2 == 0 ? "aB" : "abcXYZ");
            if (t % 7 == 0) w = w.toUpperCase();
            if (t % 7 == 1) w = Character.toUpperCase(w.charAt(0)) + w.substring(1).toLowerCase();
            boolean want = w.equals(w.toUpperCase()) || w.equals(w.toLowerCase())
                || (Character.isUpperCase(w.charAt(0)) && w.substring(1).equals(w.substring(1).toLowerCase()));
            same(want, Layer1Problems.lc520DetectCapital(w), w);
        }
    }

    // 539 Minimum Time Difference: every pair of times, the shorter way round the clock
    static void p539() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, t < 300 ? 8 : 60);
            List<String> times = new ArrayList<>();
            int[] mins = new int[n];
            for (int i = 0; i < n; i++) {
                mins[i] = t % 3 == 0 ? (rb() ? ri(0, 30) : ri(1410, 1439)) : ri(0, 1439);
                if (i > 0 && t % 9 == 0) mins[i] = mins[0];
                times.add((mins[i] / 60 < 10 ? "0" : "") + mins[i] / 60 + ":" + (mins[i] % 60 < 10 ? "0" : "") + mins[i] % 60);
            }
            int want = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { int d = Math.abs(mins[i] - mins[j]); want = Math.min(want, Math.min(d, 1440 - d)); }
            same(want, Layer1Problems.lc539MinimumTimeDifference(new ArrayList<>(times)), times);
        }
    }

    // 561 Array Partition: try every way to pair the numbers and keep the best sum of minimums
    static void p561() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 4);
            int[] a = t % 6 == 0 ? ia(2 * n, -3, 3) : ia(2 * n, -10000, 10000);
            same(ref561(a, new boolean[a.length]), Layer1Problems.lc561ArrayPartition(copy(a)), a);
        }
    }
    static int ref561(int[] a, boolean[] used) {
        int i = 0;
        while (i < a.length && used[i]) i++;
        if (i == a.length) return 0;
        used[i] = true;
        int best = Integer.MIN_VALUE;
        for (int j = i + 1; j < a.length; j++) if (!used[j]) {
            used[j] = true;
            best = Math.max(best, Math.min(a[i], a[j]) + ref561(a, used));
            used[j] = false;
        }
        used[i] = false;
        return best;
    }

    // 566 Reshape the Matrix: read the cells into one flat list and lay them out again, or give back the input
    static void p566() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] mat = grid(m, n, -1000, 1000);
            int r, c;
            if (t % 3 == 0) { r = ri(1, 12); c = ri(1, 12); }
            else { int cells = m * n; List<Integer> ds = new ArrayList<>(); for (int d = 1; d <= cells; d++) if (cells % d == 0) ds.add(d); r = ds.get(ri(0, ds.size() - 1)); c = cells / r; }
            int[][] want;
            if (r * c != m * n) want = copy(mat);
            else {
                List<Integer> flat = new ArrayList<>();
                for (int[] row : mat) for (int v : row) flat.add(v);
                want = new int[r][c];
                for (int i = 0; i < r * c; i++) want[i / c][i % c] = flat.get(i);
            }
            same(want, Layer1Problems.lc566ReshapeTheMatrix(copy(mat), r, c), mat, r, c);
        }
    }

    // 593 Valid Square: try every order of the four points as a closed path; equal non-zero sides and right angles
    static void p593() {
        for (int t = 0; t < 500; t++) {
            int[][] p = new int[4][];
            int lim = t % 2 == 0 ? 4 : 10000;
            if (t % 3 == 0) {
                int dx = ri(-lim / 2, lim / 2), dy = ri(-lim / 2, lim / 2), x = ri(-lim / 2, lim / 2), y = ri(-lim / 2, lim / 2);
                if (t % 9 == 0) { dx = 0; dy = 0; }
                p[0] = new int[]{x, y}; p[1] = new int[]{x + dx, y + dy}; p[2] = new int[]{x + dx - dy, y + dy + dx}; p[3] = new int[]{x - dy, y + dx};
                if (t % 6 == 3) p[ri(0, 3)][ri(0, 1)] += ri(-1, 1);
                for (int[] q : p) { q[0] = Math.max(-10000, Math.min(10000, q[0])); q[1] = Math.max(-10000, Math.min(10000, q[1])); }
            } else if (t % 3 == 1) {             // rhombus or rectangle shapes close to squares
                int a = ri(1, 3), b = ri(1, 3);
                p[0] = new int[]{0, 0}; p[1] = new int[]{a, b}; p[2] = new int[]{a + b, b + a * (rb() ? 1 : 0)}; p[3] = new int[]{b, a};
            } else for (int i = 0; i < 4; i++) p[i] = ia(2, -2, 2);
            List<int[]> order = new ArrayList<>(Arrays.asList(p));
            Collections.shuffle(order, rnd);
            int[][] q = order.toArray(new int[0][]);
            same(ref593(q), Layer1Problems.lc593ValidSquare(copy(q[0]), copy(q[1]), copy(q[2]), copy(q[3])), q);
        }
    }
    static boolean ref593(int[][] p) {
        int[][] orders = {{0, 1, 2, 3}, {0, 1, 3, 2}, {0, 2, 1, 3}};
        for (int[] o : orders) {
            boolean ok = true;
            long side = -1;
            for (int i = 0; i < 4 && ok; i++) {
                int[] a = p[o[i]], b = p[o[(i + 1) % 4]], c = p[o[(i + 2) % 4]];
                long ux = b[0] - a[0], uy = b[1] - a[1], vx = c[0] - b[0], vy = c[1] - b[1];
                long len = ux * ux + uy * uy;
                if (len == 0 || (side >= 0 && len != side) || ux * vx + uy * vy != 0) ok = false;
                side = len;
            }
            if (ok) return true;
        }
        return false;
    }

    // 628 Maximum Product of Three Numbers: every triple of positions
    static void p628() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(3, t < 300 ? 8 : 40, t % 2 == 0 ? -5 : -1000, t % 2 == 0 ? 5 : 1000);
            int want = Integer.MIN_VALUE;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) want = Math.max(want, a[i] * a[j] * a[k]);
            same(want, Layer1Problems.lc628MaximumProductOfThreeNumbers(copy(a)), a);
        }
    }

    // 640 Solve the Equation: read each side character by character into x count and number, then solve a*x = b
    static void p640() {
        int done = 0;
        while (done < 400) {
            String eq = side640() + "=" + side640();
            long[] l = parse640(eq.substring(0, eq.indexOf('='))), r = parse640(eq.substring(eq.indexOf('=') + 1));
            long a = l[0] - r[0], b = r[1] - l[1];
            String want;
            if (a == 0) want = b == 0 ? "Infinite solutions" : "No solution";
            else { if (b % a != 0) continue; want = "x=" + (b / a); }
            done++;
            same(want, Layer1Problems.lc640SolveTheEquation(eq), eq);
        }
        same("Infinite solutions", Layer1Problems.lc640SolveTheEquation("0x=0"), "0x=0");
        same("x=0", Layer1Problems.lc640SolveTheEquation("-x=0"), "-x=0");
    }
    static String side640() {
        int terms = ri(1, 4);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < terms; i++) {
            if (i > 0) sb.append(rb() ? '+' : '-'); else if (ri(0, 3) == 0) sb.append('-');
            int kind = ri(0, 2);
            if (kind == 0) sb.append('x');
            else if (kind == 1) sb.append(ri(0, 12)).append('x');
            else sb.append(ri(0, 30));
        }
        return sb.toString();
    }
    static long[] parse640(String s) {
        long xs = 0, num = 0;
        int i = 0;
        while (i < s.length()) {
            int sign = 1;
            if (s.charAt(i) == '+' || s.charAt(i) == '-') { if (s.charAt(i) == '-') sign = -1; i++; }
            long v = 0; boolean digits = false;
            while (i < s.length() && Character.isDigit(s.charAt(i))) { v = v * 10 + (s.charAt(i) - '0'); i++; digits = true; }
            if (i < s.length() && s.charAt(i) == 'x') { xs += sign * (digits ? v : 1); i++; }
            else num += sign * v;
        }
        return new long[]{xs, num};
    }

    // 657 Robot Return to Origin: count the four kinds of move and compare opposites
    static void p657() {
        for (int t = 0; t < 500; t++) {
            String m = rs(1, t < 300 ? 8 : 400, "UDLR");
            if (t % 4 == 0) m = m + new StringBuilder(m).reverse().toString().replace('U', 'u').replace('D', 'U').replace('u', 'D').replace('L', 'l').replace('R', 'L').replace('l', 'R');
            int u = 0, d = 0, l = 0, r = 0;
            for (char ch : m.toCharArray()) { if (ch == 'U') u++; if (ch == 'D') d++; if (ch == 'L') l++; if (ch == 'R') r++; }
            same(u == d && l == r, Layer1Problems.lc657RobotReturnToOrigin(m), m);
        }
    }

    // 661 Image Smoother: for each cell, sum the cells of the 3 by 3 box that lie on the image, divide by their count
    static void p661() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, t < 360 ? 5 : 30), n = ri(1, t < 360 ? 5 : 30);
            int[][] g = grid(m, n, 0, 255);
            int[][] want = new int[m][n];
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) {
                int s = 0, c = 0;
                for (int a = i - 1; a <= i + 1; a++) for (int b = j - 1; b <= j + 1; b++) if (a >= 0 && b >= 0 && a < m && b < n) { s += g[a][b]; c++; }
                want[i][j] = s / c;
            }
            same(want, Layer1Problems.lc661ImageSmoother(copy(g)), (Object) g);
        }
    }

    // 672 Bulb Switcher II: press the buttons for real, keeping the set of light patterns after each press
    static void p672() {
        for (int t = 0; t < 300; t++) {
            int n = t < 100 ? ri(1, 4) : ri(1, 11), m = t % 5 == 0 ? ri(0, 1000) : ri(0, 8);
            same(ref672(n, m), Layer1Problems.lc672BulbSwitcherII(n, m), n, m);
        }
    }
    static int ref672(int n, int m) {
        int all = (1 << n) - 1;
        int[] masks = new int[4];
        for (int j = 1; j <= n; j++) {
            masks[0] |= 1 << (j - 1);
            if (j % 2 == 0) masks[1] |= 1 << (j - 1);
            if (j % 2 == 1) masks[2] |= 1 << (j - 1);
            if (j % 3 == 1) masks[3] |= 1 << (j - 1);
        }
        Set<Integer> cur = new HashSet<>(Collections.singleton(all));
        List<Set<Integer>> hist = new ArrayList<>();
        hist.add(cur);
        for (int step = 1; step <= m; step++) {
            Set<Integer> next = new HashSet<>();
            for (int s : cur) for (int b : masks) next.add(s ^ b);
            hist.add(next);
            cur = next;
            if (step >= 2 && hist.get(step).equals(hist.get(step - 2))) return hist.get(step - ((m - step) % 2)).size();
        }
        return cur.size();
    }

    // 684 Redundant Connection: from the last edge back, drop one edge and see if the rest is a connected tree
    static void p684() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, t < 250 ? 10 : 60);
            int[][] tr = treeEdges(n);
            Set<Long> have = new HashSet<>();
            List<int[]> e = new ArrayList<>();
            for (int[] x : tr) { e.add(new int[]{x[0] + 1, x[1] + 1}); have.add(key684(x[0] + 1, x[1] + 1)); }
            int u, v;
            do { u = ri(1, n); v = ri(1, n); } while (u == v || have.contains(key684(u, v)));
            e.add(new int[]{u, v});
            Collections.shuffle(e, rnd);
            for (int[] x : e) if (rb()) { int s = x[0]; x[0] = x[1]; x[1] = s; }
            int[][] edges = e.toArray(new int[0][]);
            for (int[] x : edges) if (x[0] > x[1]) { int s = x[0]; x[0] = x[1]; x[1] = s; }   // the judge lists each edge small end first
            int[] want = null;
            for (int i = edges.length - 1; i >= 0 && want == null; i--) if (tree684(n, edges, i)) want = edges[i].clone();
            same(want, Layer1Problems.lc684RedundantConnection(copy(edges)), (Object) edges);
        }
    }
    static long key684(int u, int v) { return (long) Math.min(u, v) * 100000 + Math.max(u, v); }
    static boolean tree684(int n, int[][] edges, int skip) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < edges.length; i++) if (i != skip) { adj.get(edges[i][0]).add(edges[i][1]); adj.get(edges[i][1]).add(edges[i][0]); }
        boolean[] seen = new boolean[n + 1];
        Deque<Integer> st = new ArrayDeque<>(); st.push(1); seen[1] = true; int cnt = 1;
        while (!st.isEmpty()) { int x = st.pop(); for (int y : adj.get(x)) if (!seen[y]) { seen[y] = true; cnt++; st.push(y); } }
        return cnt == n;
    }

    // 693 Binary Number with Alternating Bits: walk the bits from the low end checking each differs from the next
    static void p693() {
        for (int t = 0; t < 500; t++) {
            int n;
            if (t < 64) n = t + 1;
            else if (t % 3 == 0) { int len = ri(1, 31); n = 0; for (int i = 0; i < len; i++) n = n * 2 + ((len - i) % 2 == 1 ? 1 : 0); if (rb()) n ^= 1 << ri(0, 31 - Integer.numberOfLeadingZeros(n)); }
            else n = ri(1, Integer.MAX_VALUE);
            if (n <= 0) n = 1;
            boolean want = true;
            int x = n;
            while (x > 1) { if ((x & 1) == ((x >> 1) & 1)) want = false; x >>= 1; }
            same(want, Layer1Problems.lc693BinaryNumberWithAlternatingBits(n), n);
        }
        same(true, Layer1Problems.lc693BinaryNumberWithAlternatingBits(0x55555555), 0x55555555);
        same(true, Layer1Problems.lc693BinaryNumberWithAlternatingBits(0x2AAAAAAA), 0x2AAAAAAA);
    }

    // 709 To Lower Case: map A..Z to a..z one character at a time
    static void p709() {
        for (int t = 0; t < 400; t++) {
            StringBuilder sb = new StringBuilder();
            int n = ri(1, 100);
            for (int i = 0; i < n; i++) sb.append((char) ri(32, 126));
            String s = sb.toString();
            StringBuilder w = new StringBuilder();
            for (char ch : s.toCharArray()) w.append(ch >= 'A' && ch <= 'Z' ? (char) (ch + 32) : ch);
            same(w.toString(), Layer1Problems.lc709ToLowerCase(s), s);
        }
    }

    // 728 Self Dividing Numbers: test each number of the range against its decimal digits
    static void p728() {
        for (int t = 0; t < 300; t++) {
            int left = t == 0 ? 1 : ri(1, 10000), right = t == 0 ? 10000 : Math.min(10000, left + ri(0, 300));
            List<Integer> want = new ArrayList<>();
            for (int v = left; v <= right; v++) {
                boolean ok = true;
                for (char ch : String.valueOf(v).toCharArray()) if (ch == '0' || v % (ch - '0') != 0) ok = false;
                if (ok) want.add(v);
            }
            same(want, Layer1Problems.lc728SelfDividingNumbers(left, right), left, right);
        }
    }

    // 729 My Calendar I: keep every accepted stretch in a list and test a new one against all of them
    static void p729() {
        for (int t = 0; t < 300; t++) {
            int q = ri(1, t < 250 ? 15 : 200), span = t % 3 == 0 ? 1000000000 : 30;
            int[][] req = new int[q][];
            for (int i = 0; i < q; i++) { int s = ri(0, span - 1); int e = ri(s + 1, Math.min(span, s + (t % 3 == 0 ? 300000000 : 8))); req[i] = new int[]{s, e}; }
            List<int[]> booked = new ArrayList<>();
            boolean[] want = new boolean[q];
            for (int i = 0; i < q; i++) {
                boolean ok = true;
                for (int[] b : booked) if (req[i][0] < b[1] && b[0] < req[i][1]) ok = false;
                if (ok) booked.add(req[i]);
                want[i] = ok;
            }
            same(want, Layer1Problems.lc729MyCalendarI(copy(req)), (Object) req);
        }
    }

    // 754 Reach a Number: the set of reachable positions after each move, until the target is in it
    static void p754() {
        for (int t = 0; t < 400; t++) {
            int target = t < 300 ? ri(1, 60) * (rb() ? 1 : -1) : (t < 302 ? (t == 300 ? 1 : -1) : ri(1, 250) * (rb() ? 1 : -1));
            Set<Integer> cur = new HashSet<>(Collections.singleton(0));
            int k = 0;
            while (!cur.contains(target)) {
                k++;
                Set<Integer> next = new HashSet<>();
                for (int p : cur) { next.add(p + k); next.add(p - k); }
                cur = next;
            }
            same(k, Layer1Problems.lc754ReachANumber(target), target);
        }
        same(44723, Layer1Problems.lc754ReachANumber(1000000000), 1000000000);
    }

    // 766 Toeplitz Matrix: compare every cell with the one up and to its left
    static void p766() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] g = grid(m, n, 0, t % 2 == 0 ? 2 : 99);
            if (t % 3 == 0) { int[] diag = ia(m + n, 0, 99); for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) g[i][j] = diag[i - j + n]; if (rb()) g[ri(0, m - 1)][ri(0, n - 1)] = ri(0, 99); }
            boolean want = true;
            for (int i = 1; i < m; i++) for (int j = 1; j < n; j++) if (g[i][j] != g[i - 1][j - 1]) want = false;
            same(want, Layer1Problems.lc766ToeplitzMatrix(copy(g)), (Object) g);
        }
    }

    // 779 K-th Symbol in Grammar: build the rows for small n; for larger n go down the halves recursively
    static void p779() {
        String row = "0";
        for (int n = 1; n <= 12; n++) {
            for (int k = 1; k <= row.length(); k++) same(row.charAt(k - 1) - '0', Layer1Problems.lc779KthSymbolInGrammar(n, k), n, k);
            StringBuilder nx = new StringBuilder();
            for (char ch : row.toCharArray()) nx.append(ch == '0' ? "01" : "10");
            row = nx.toString();
        }
        for (int t = 0; t < 400; t++) {
            int n = ri(13, 30);
            int k = (int) rl(1, 1L << (n - 1));
            if (t == 0) { n = 30; k = 1 << 29; }
            same(ref779(n, k), Layer1Problems.lc779KthSymbolInGrammar(n, k), n, k);
        }
    }
    static int ref779(int n, long k) {
        if (n == 1) return 0;
        long half = 1L << (n - 2);
        return k <= half ? ref779(n - 1, k) : 1 - ref779(n - 1, k - half);
    }

    // 789 Escape The Ghosts: on a small board, a ghost catches you if it can stand on the target no later than you (step counts by search)
    static void p789() {
        for (int t = 0; t < 300; t++) {
            int lim = t < 180 ? 6 : 10000;
            int g = ri(1, t < 180 ? 4 : 100);
            int[][] ghosts = new int[g][];
            for (int i = 0; i < g; i++) ghosts[i] = ia(2, -lim, lim);
            int[] target = ia(2, -lim, lim);
            boolean want = true;
            if (lim <= 6) {
                int mine = bfs789(0, 0, target, lim + 2);
                for (int[] q : ghosts) if (bfs789(q[0], q[1], target, lim + 2) <= mine) want = false;
            } else {
                long mine = Math.abs((long) target[0]) + Math.abs((long) target[1]);
                for (int[] q : ghosts) if (Math.abs((long) q[0] - target[0]) + Math.abs((long) q[1] - target[1]) <= mine) want = false;
            }
            same(want, Layer1Problems.lc789EscapeTheGhosts(copy(ghosts), copy(target)), ghosts, target);
        }
    }
    static int bfs789(int sx, int sy, int[] target, int lim) {
        int w = 2 * lim + 1;
        int[] dist = new int[w * w];
        Arrays.fill(dist, -1);
        Deque<Integer> q = new ArrayDeque<>();
        int s = (sx + lim) * w + (sy + lim);
        dist[s] = 0; q.add(s);
        int goal = (target[0] + lim) * w + (target[1] + lim);
        while (!q.isEmpty()) {
            int c = q.poll();
            if (c == goal) return dist[c];
            int x = c / w, y = c % w;
            int[][] st = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : st) { int nx = x + d[0], ny = y + d[1]; if (nx >= 0 && ny >= 0 && nx < w && ny < w && dist[nx * w + ny] < 0) { dist[nx * w + ny] = dist[c] + 1; q.add(nx * w + ny); } }
        }
        return Integer.MAX_VALUE;
    }

    // 824 Goat Latin: per word, move a leading consonant to the end, add "ma" and one more "a" per word position
    static void p824() {
        for (int t = 0; t < 400; t++) {
            int words = ri(1, t < 300 ? 5 : 25);
            String[] w = rsa(words, 1, 5, "aEiObcdXYZ");
            String s = String.join(" ", w);
            if (s.length() > 150) s = s.substring(0, 150).trim();
            String[] ws = s.split(" ");
            StringBuilder want = new StringBuilder(), as = new StringBuilder();
            for (int i = 0; i < ws.length; i++) {
                as.append('a');
                String x = ws[i];
                if ("aeiouAEIOU".indexOf(x.charAt(0)) < 0) x = x.substring(1) + x.charAt(0);
                if (i > 0) want.append(' ');
                want.append(x).append("ma").append(as);
            }
            same(want.toString(), Layer1Problems.lc824GoatLatin(s), s);
        }
    }

    // 831 Masking Personal Information: lower-case an email and star its name; for a phone keep the digits, star all but the last four
    static void p831() {
        for (int t = 0; t < 400; t++) {
            String s;
            if (rb()) s = rs(2, 8, "abcXYZ") + "@" + rs(2, 6, "deqRS") + "." + rs(2, 4, "comNET");
            else {
                int nd = ri(10, 13);
                StringBuilder sb = new StringBuilder();
                if (rb()) sb.append('+');
                for (int i = 0; i < nd; i++) { sb.append((char) ('0' + ri(0, 9))); if (ri(0, 3) == 0) sb.append("-() ".charAt(ri(0, 3))); }
                s = sb.toString().trim();
            }
            same(ref831(s), Layer1Problems.lc831MaskingPersonalInformation(s), s);
        }
    }
    static String ref831(String s) {
        int at = s.indexOf('@');
        if (at >= 0) {
            String name = s.substring(0, at).toLowerCase(), rest = s.substring(at).toLowerCase();
            return name.charAt(0) + "*****" + name.charAt(name.length() - 1) + rest;
        }
        StringBuilder d = new StringBuilder();
        for (char ch : s.toCharArray()) if (ch >= '0' && ch <= '9') d.append(ch);
        String last = d.substring(d.length() - 4);
        String local = "***-***-" + last;
        int extra = d.length() - 10;
        if (extra == 0) return local;
        StringBuilder stars = new StringBuilder("+");
        for (int i = 0; i < extra; i++) stars.append('*');
        return stars + "-" + local;
    }

    // 836 Rectangle Overlap: the overlap widths on both axes are positive
    static void p836() {
        for (int t = 0; t < 500; t++) {
            int lim = t % 4 == 0 ? 1000000000 : 4;
            int[] a = rect836(lim), b = rect836(lim);
            long w = Math.min((long) a[2], b[2]) - Math.max((long) a[0], b[0]), h = Math.min((long) a[3], b[3]) - Math.max((long) a[1], b[1]);
            same(w > 0 && h > 0, Layer1Problems.lc836RectangleOverlap(copy(a), copy(b)), a, b);
        }
    }
    static int[] rect836(int lim) {
        int x1 = ri(-lim, lim - 1), y1 = ri(-lim, lim - 1);
        return new int[]{x1, y1, ri(x1 + 1, lim), ri(y1 + 1, lim)};
    }

    // 860 Lemonade Change: search every way of giving change (for a 20, a ten and a five, or three fives)
    static void p860() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 300 ? 10 : 18);
            int[] bills = new int[n];
            for (int i = 0; i < n; i++) { int k = ri(0, 9); bills[i] = k < 5 ? 5 : k < 8 ? 10 : 20; }
            same(ref860(bills, 0, 0, 0), Layer1Problems.lc860LemonadeChange(copy(bills)), bills);
        }
    }
    static boolean ref860(int[] b, int i, int fives, int tens) {
        if (i == b.length) return true;
        if (b[i] == 5) return ref860(b, i + 1, fives + 1, tens);
        if (b[i] == 10) return fives > 0 && ref860(b, i + 1, fives - 1, tens + 1);
        return (fives > 0 && tens > 0 && ref860(b, i + 1, fives - 1, tens - 1)) || (fives >= 3 && ref860(b, i + 1, fives - 3, tens));
    }

    // 861 Score After Flipping Matrix: try every set of row flips and every set of column flips on small matrices
    static void p861() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 5), n = ri(1, 5);
            int[][] g = grid(m, n, 0, 1);
            int best = 0;
            for (int rm = 0; rm < (1 << m); rm++) for (int cm = 0; cm < (1 << n); cm++) {
                int score = 0;
                for (int i = 0; i < m; i++) { int v = 0; for (int j = 0; j < n; j++) v = v * 2 + (g[i][j] ^ ((rm >> i) & 1) ^ ((cm >> j) & 1)); score += v; }
                best = Math.max(best, score);
            }
            same(best, Layer1Problems.lc861ScoreAfterFlippingMatrix(copy(g)), (Object) g);
        }
    }

    // 867 Transpose Matrix: cell (i, j) goes to (j, i)
    static void p867() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 7), n = ri(1, 7);
            int[][] g = grid(m, n, -1000000000, 1000000000);
            int[][] want = new int[n][m];
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) want[j][i] = g[i][j];
            same(want, Layer1Problems.lc867TransposeMatrix(copy(g)), (Object) g);
        }
    }

    // 892 Surface Area of 3D Shapes: build the cubes and count every face that has no cube against it
    static void p892() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5), hmax = t % 2 == 0 ? 3 : 8;
            int[][] g = grid(n, n, 0, hmax);
            boolean[][][] cube = new boolean[n + 2][n + 2][hmax + 2];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) for (int h = 0; h < g[i][j]; h++) cube[i + 1][j + 1][h + 1] = true;
            int want = 0;
            int[][] d = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
            for (int i = 1; i <= n; i++) for (int j = 1; j <= n; j++) for (int h = 1; h <= hmax; h++) if (cube[i][j][h])
                for (int[] e : d) if (!cube[i + e[0]][j + e[1]][h + e[2]]) want++;
            same(want, Layer1Problems.lc892SurfaceAreaOf3dShapes(copy(g)), (Object) g);
        }
    }

    // 932 Beautiful Array: check the answer is an order of 1..n with no middle element equal to the average of an outer pair
    static void p932() {
        for (int n = 1; n <= 1000; n += (n < 120 ? 1 : 97)) {
            int[] a = Layer1Problems.lc932BeautifulArray(n);
            check(a.length == n, "n", n, "length", a.length);
            if (a.length != n) continue;
            int[] pos = new int[n + 1];
            Arrays.fill(pos, -1);
            boolean perm = true;
            for (int i = 0; i < n; i++) { if (a[i] < 1 || a[i] > n || pos[a[i]] >= 0) perm = false; else pos[a[i]] = i; }
            check(perm, "n", n, "not an order of 1..n", a);
            if (!perm) continue;
            boolean ok = true;
            for (int i = 0; i < n && ok; i++) for (int j = i + 2; j < n; j++) {
                int s = a[i] + a[j];
                if (s % 2 == 0) { int p = pos[s / 2]; if (p > i && p < j) { ok = false; break; } }
            }
            check(ok, "n", n, "a middle value is an average", a);
        }
    }

    // 941 Valid Mountain Array: find the strict rise, then require a strict fall to the end, both non-empty
    static void p941() {
        for (int t = 0; t < 500; t++) {
            int[] a;
            if (t % 2 == 0) {
                int n = ri(1, 9);
                a = ia(n, 0, t % 4 == 0 ? 3 : 10000);
            } else {
                int up = ri(0, 5), down = ri(0, 5);
                a = new int[up + down + 1];
                a[up] = ri(20, 40);
                for (int i = up - 1; i >= 0; i--) a[i] = a[i + 1] - ri(1, 3);
                for (int i = up + 1; i < a.length; i++) a[i] = a[i - 1] - ri(1, 3);
                if (t % 3 == 0) a[ri(0, a.length - 1)] += ri(-2, 2);
                for (int i = 0; i < a.length; i++) a[i] = Math.max(0, a[i]);
            }
            int n = a.length, peak = -1;
            boolean ok = n >= 3;
            for (int i = 1; i < n && ok; i++) {
                if (a[i] == a[i - 1]) ok = false;
                else if (a[i] < a[i - 1]) { if (peak < 0) peak = i - 1; }
                else if (peak >= 0) ok = false;
            }
            if (peak <= 0) ok = false;
            same(ok, Layer1Problems.lc941ValidMountainArray(copy(a)), a);
        }
    }

    // 944 Delete Columns to Make Sorted: count columns with some letter smaller than the one above it
    static void p944() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t < 300 ? 5 : 100), w = ri(1, t < 300 ? 5 : 50);
            String[] s = rsa(n, w, w, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            int want = 0;
            for (int c = 0; c < w; c++) for (int r = 1; r < n; r++) if (s[r].charAt(c) < s[r - 1].charAt(c)) { want++; break; }
            same(want, Layer1Problems.lc944DeleteColumnsToMakeSorted(copy(s)), (Object) s);
        }
    }

    

    // ---- 48 problems, Layer1Problems.java lines 553 to 1126
    // 976 Largest Perimeter Triangle: try every triple of lengths and keep the biggest valid perimeter
    static void p976() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 9);
            int[] a = t < 30 ? ia(n, 1, 3) : ia(n, 1, t % 2 == 0 ? 20 : 1000000);
            int best = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) {
                long x = a[i], y = a[j], z = a[k];
                if (x + y > z && x + z > y && y + z > x) best = (int) Math.max(best, x + y + z);
            }
            same(best, Layer1Problems.lc976LargestPerimeterTriangle(copy(a)), a);
        }
    }

    // 985 Sum of Even Numbers After Queries: apply each update and sum the even values from scratch
    static void p985() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8);
            int[] a = ia(n, -10000, 10000);
            if (t < 20) a = ia(n, -3, 3);
            int q = ri(1, 10);
            int[][] qs = new int[q][];
            for (int i = 0; i < q; i++) qs[i] = new int[]{t < 20 ? ri(-3, 3) : ri(-10000, 10000), ri(0, n - 1)};
            int[] cur = a.clone();
            int[] exp = new int[q];
            for (int i = 0; i < q; i++) {
                cur[qs[i][1]] += qs[i][0];
                int s = 0;
                for (int v : cur) if (v % 2 == 0) s += v;
                exp[i] = s;
            }
            same(exp, Layer1Problems.lc985SumOfEvenNumbersAfterQueries(copy(a), copy(qs)), a, qs);
        }
    }

    // 1015 Smallest Integer Divisible by K: build 1, 11, 111 ... with big numbers up to a safe length
    static void p1015() {
        for (int t = 0; t < 300; t++) {
            int k = t < 60 ? t + 1 : ri(1, 150);
            java.math.BigInteger x = java.math.BigInteger.ZERO, K = java.math.BigInteger.valueOf(k);
            int exp = -1;
            for (int len = 1; len <= k + 1; len++) {
                x = x.multiply(java.math.BigInteger.TEN).add(java.math.BigInteger.ONE);
                if (x.mod(K).signum() == 0) { exp = len; break; }
            }
            same(exp, Layer1Problems.lc1015SmallestIntegerDivisibleByK(k), k);
        }
        // larger k: compare with a plain remainder walk run longer than needed
        for (int t = 0; t < 40; t++) {
            int k = ri(1, 100000);
            long r = 0; int exp = -1;
            for (int len = 1; len <= 2 * k + 2; len++) { r = (r * 10 + 1) % k; if (r == 0) { exp = len; break; } }
            same(exp, Layer1Problems.lc1015SmallestIntegerDivisibleByK(k), k);
        }
    }

    // 1018 Binary Prefix Divisible By 5: read each prefix as a big binary number and test it
    static void p1018() {
        for (int t = 0; t < 300; t++) {
            int[] bits = ia(ri(1, 80), 0, 1);
            List<Boolean> exp = new ArrayList<>();
            java.math.BigInteger x = java.math.BigInteger.ZERO;
            for (int b : bits) {
                x = x.shiftLeft(1).add(java.math.BigInteger.valueOf(b));
                exp.add(x.mod(java.math.BigInteger.valueOf(5)).signum() == 0);
            }
            same(exp, Layer1Problems.lc1018BinaryPrefixDivisibleBy5(copy(bits)), bits);
        }
    }

    // 1033 Moving Stones Until Consecutive: breadth-first search over stone positions for the fewest and a longest-path search for the most
    static int[] ref1033(int a, int b, int c) {
        int[] s = {a, b, c}; Arrays.sort(s);
        Map<Integer, Integer> dist = new HashMap<>();
        ArrayDeque<int[]> dq = new ArrayDeque<>();
        dq.add(s); dist.put((s[0] * 128 + s[1]) * 128 + s[2], 0);
        int fewest = -1;
        while (!dq.isEmpty()) {
            int[] u = dq.poll(); int d = dist.get((u[0] * 128 + u[1]) * 128 + u[2]);
            if (u[1] == u[0] + 1 && u[2] == u[1] + 1) { fewest = d; break; }
            for (int[] v : moves1033(u)) {
                int key = (v[0] * 128 + v[1]) * 128 + v[2];
                if (!dist.containsKey(key)) { dist.put(key, d + 1); dq.add(v); }
            }
        }
        int most = most1033(s, new HashMap<Integer, Integer>());
        return new int[]{fewest, most};
    }
    static List<int[]> moves1033(int[] u) {
        List<int[]> out = new ArrayList<>();
        for (int end = 0; end < 3; end += 2) {
            int[] rest = end == 0 ? new int[]{u[1], u[2]} : new int[]{u[0], u[1]};
            for (int p = u[0] + 1; p < u[2]; p++) {              // any free place strictly between the two ends
                if (p == u[1]) continue;
                int[] v = {rest[0], rest[1], p}; Arrays.sort(v); out.add(v);
            }
        }
        return out;
    }
    static int most1033(int[] u, Map<Integer, Integer> memo) {
        int key = (u[0] * 128 + u[1]) * 128 + u[2];
        Integer m = memo.get(key); if (m != null) return m;
        int best = 0;
        for (int[] v : moves1033(u)) best = Math.max(best, 1 + most1033(v, memo));
        memo.put(key, best);
        return best;
    }
    static void p1033() {
        for (int t = 0; t < 300; t++) {
            int hi = t < 250 ? 10 : 22;
            int[] d = distinct(3, 1, hi);
            same(ref1033(d[0], d[1], d[2]), Layer1Problems.lc1033MovingStonesUntilConsecutive(d[0], d[1], d[2]), d);
        }
    }

    // 1046 Last Stone Weight: simulate with a sorted list
    static void p1046() {
        for (int t = 0; t < 400; t++) {
            int[] s = t < 30 ? ia(ri(1, 4), 1, 2) : ia(ri(1, 30), 1, 1000);
            List<Integer> l = new ArrayList<>(list(s));
            while (l.size() > 1) {
                Collections.sort(l);
                int y = l.remove(l.size() - 1), x = l.remove(l.size() - 1);
                if (x != y) l.add(y - x);
            }
            same(l.isEmpty() ? 0 : l.get(0), Layer1Problems.lc1046LastStoneWeight(copy(s)), s);
        }
    }

    // 1078 Occurrences After Bigram: walk the word list and collect the word after each matching pair
    static void p1078() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            String[] w = rsa(n, 1, 2, "ab");
            String text = String.join(" ", w);
            String f = rs(1, 2, "ab"), s = rs(1, 2, "ab");
            List<String> exp = new ArrayList<>();
            for (int i = 0; i + 2 < n; i++) if (w[i].equals(f) && w[i + 1].equals(s)) exp.add(w[i + 2]);
            same(exp, Layer1Problems.lc1078OccurrencesAfterBigram(text, f, s), text, f, s);
        }
    }

    // 1108 Defanging an IP Address: build the address from its four numbers joined by the bracketed dot
    static void p1108() {
        for (int t = 0; t < 300; t++) {
            int[] p = ia(4, 0, t < 20 ? 9 : 255);
            String ip = p[0] + "." + p[1] + "." + p[2] + "." + p[3];
            same(p[0] + "[.]" + p[1] + "[.]" + p[2] + "[.]" + p[3], Layer1Problems.lc1108DefangingAnIpAddress(ip), ip);
        }
    }

    // 1138 Alphabet Board Path: replay the moves on the board, check they stay on it, spell the word, and use the fewest moves
    static void p1138() {
        String[] board = {"abcde", "fghij", "klmno", "pqrst", "uvwxy", "z"};
        for (int t = 0; t < 400; t++) {
            String target = t < 30 ? rs(1, 3, "zaeuy") : rs(1, 30, "abcdefghijklmnopqrstuvwxyz");
            String got = Layer1Problems.lc1138AlphabetBoardPath(target);
            int r = 0, c = 0, moves = 0;
            boolean ok = true;
            StringBuilder spelled = new StringBuilder();
            for (char ch : got.toCharArray()) {
                if (ch == 'U') r--; else if (ch == 'D') r++; else if (ch == 'L') c--; else if (ch == 'R') c++;
                else if (ch == '!') { spelled.append(board[r].charAt(c)); continue; }
                else ok = false;
                moves++;
                if (r < 0 || r >= 6 || c < 0 || c >= board[r].length()) { ok = false; break; }
            }
            int need = 0, pr = 0, pc = 0;
            for (char ch : target.toCharArray()) {
                int k = ch - 'a', tr = k / 5, tc = k % 5;
                need += Math.abs(tr - pr) + Math.abs(tc - pc);
                pr = tr; pc = tc;
            }
            check(ok && spelled.toString().equals(target) && moves == need, "target", target, "got", got);
        }
    }

    // 1154 Day of the Year: java.time gives the day of year
    static void p1154() {
        for (int t = 0; t < 400; t++) {
            java.time.LocalDate d = java.time.LocalDate.ofEpochDay(rl(java.time.LocalDate.of(1900, 1, 1).toEpochDay(), java.time.LocalDate.of(2019, 12, 31).toEpochDay()));
            if (t == 0) d = java.time.LocalDate.of(1900, 3, 1);
            if (t == 1) d = java.time.LocalDate.of(2000, 12, 31);
            if (t == 2) d = java.time.LocalDate.of(2016, 2, 29);
            String s = d.toString();
            same(d.getDayOfYear(), Layer1Problems.lc1154DayOfTheYear(s), s);
        }
    }

    // 1185 Day of the Week: java.time gives the weekday
    static void p1185() {
        String[] names = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        for (int t = 0; t < 400; t++) {
            java.time.LocalDate d = java.time.LocalDate.ofEpochDay(rl(java.time.LocalDate.of(1971, 1, 1).toEpochDay(), java.time.LocalDate.of(2100, 12, 31).toEpochDay()));
            if (t == 0) d = java.time.LocalDate.of(1971, 1, 1);
            if (t == 1) d = java.time.LocalDate.of(2100, 12, 31);
            if (t == 2) d = java.time.LocalDate.of(2100, 3, 1);
            if (t == 3) d = java.time.LocalDate.of(2000, 2, 29);
            same(names[d.getDayOfWeek().getValue() - 1], Layer1Problems.lc1185DayOfTheWeek(d.getDayOfMonth(), d.getMonthValue(), d.getYear()), d.toString());
        }
    }

    // 1221 Split a String in Balanced Strings: dynamic programme over cut points (most balanced pieces)
    static void p1221() {
        for (int t = 0; t < 400; t++) {
            int half = ri(1, 8);
            char[] a = new char[2 * half];
            for (int i = 0; i < half; i++) { a[i] = 'L'; a[half + i] = 'R'; }
            for (int i = a.length - 1; i > 0; i--) { int j = ri(0, i); char x = a[i]; a[i] = a[j]; a[j] = x; }
            String s = new String(a);
            int n = s.length();
            int[] best = new int[n + 1];
            Arrays.fill(best, -1); best[0] = 0;
            for (int j = 1; j <= n; j++) for (int i = 0; i < j; i++) {
                if (best[i] < 0) continue;
                int l = 0; for (int k = i; k < j; k++) l += s.charAt(k) == 'L' ? 1 : -1;
                if (l == 0) best[j] = Math.max(best[j], best[i] + 1);
            }
            same(best[n], Layer1Problems.lc1221SplitAStringInBalancedStrings(s), s);
        }
    }

    // 1222 Queens That Can Attack the King: each queen attacks if it is on a line with the king and no other queen sits between
    static void p1222() {
        for (int t = 0; t < 400; t++) {
            int[] cells = distinct(ri(2, 64), 0, 63);
            int[] king = {cells[0] / 8, cells[0] % 8};
            int[][] qs = new int[cells.length - 1][];
            for (int i = 1; i < cells.length; i++) qs[i - 1] = new int[]{cells[i] / 8, cells[i] % 8};
            List<List<Integer>> exp = new ArrayList<>();
            boolean[][] on = new boolean[8][8];
            for (int[] q : qs) on[q[0]][q[1]] = true;
            for (int[] q : qs) {
                int dr = q[0] - king[0], dc = q[1] - king[1];
                if (!(dr == 0 || dc == 0 || Math.abs(dr) == Math.abs(dc))) continue;
                int sr = Integer.signum(dr), sc = Integer.signum(dc), steps = Math.max(Math.abs(dr), Math.abs(dc));
                boolean blocked = false;
                for (int k = 1; k < steps; k++) if (on[king[0] + k * sr][king[1] + k * sc]) blocked = true;
                if (!blocked) exp.add(Arrays.asList(q[0], q[1]));
            }
            same(sortedLists(exp, false), sortedLists(Layer1Problems.lc1222QueensThatCanAttackTheKing(copy(qs), copy(king)), false), qs, king);
        }
    }

    // 1252 Cells with Odd Values in a Matrix: add to the whole row and column directly, then count odd cells
    static void p1252() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] idx = new int[ri(1, 12)][];
            for (int i = 0; i < idx.length; i++) idx[i] = new int[]{ri(0, m - 1), ri(0, n - 1)};
            int[][] g = new int[m][n];
            for (int[] p : idx) { for (int c = 0; c < n; c++) g[p[0]][c]++; for (int r = 0; r < m; r++) g[r][p[1]]++; }
            int cnt = 0;
            for (int[] row : g) for (int v : row) if (v % 2 == 1) cnt++;
            same(cnt, Layer1Problems.lc1252CellsWithOddValuesInAMatrix(m, n, copy(idx)), m, n, idx);
        }
    }

    // 1253 Reconstruct a 2-Row Binary Matrix: try every choice of rows for the one-columns; any valid matrix is accepted
    static void p1253() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[] cs = ia(n, 0, 2);
            int upper = ri(0, n), lower = ri(0, n);
            if (t % 3 == 0) {               // often pick sums that can work
                int u = 0, l = 0;
                for (int v : cs) { if (v == 2) { u++; l++; } else if (v == 1) { if (rb()) u++; else l++; } }
                upper = u; lower = l;
            }
            List<Integer> ones = new ArrayList<>();
            int twos = 0;
            for (int c = 0; c < n; c++) { if (cs[c] == 1) ones.add(c); if (cs[c] == 2) twos++; }
            boolean exists = false;
            for (int mask = 0; mask < (1 << ones.size()) && !exists; mask++)
                if (twos + Integer.bitCount(mask) == upper && twos + ones.size() - Integer.bitCount(mask) == lower) exists = true;
            List<List<Integer>> got = Layer1Problems.lc1253ReconstructA2RowBinaryMatrix(upper, lower, copy(cs));
            if (!exists) { check(got.isEmpty(), "input", upper, lower, cs, "expected empty, got", got); continue; }
            boolean ok = got.size() == 2 && got.get(0).size() == n && got.get(1).size() == n;
            if (ok) {
                int su = 0, sl = 0;
                for (int c = 0; c < n; c++) {
                    int a = got.get(0).get(c), b = got.get(1).get(c);
                    if ((a != 0 && a != 1) || (b != 0 && b != 1) || a + b != cs[c]) ok = false;
                    su += a; sl += b;
                }
                ok &= su == upper && sl == lower;
            }
            check(ok, "input", upper, lower, cs, "got", got);
        }
    }

    // 1260 Shift 2D Grid: shift one step at a time, k times
    static void p1260() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 5), n = ri(1, 5), k = ri(0, 100);
            int[][] g = grid(m, n, -1000, 1000);
            int[][] cur = copy(g);
            for (int s = 0; s < k; s++) {
                int[][] nx = new int[m][n];
                for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) {
                    if (j + 1 < n) nx[i][j + 1] = cur[i][j];
                    else if (i + 1 < m) nx[i + 1][0] = cur[i][j];
                    else nx[0][0] = cur[i][j];
                }
                cur = nx;
            }
            same(cur, Layer1Problems.lc1260Shift2dGrid(copy(g), k), g, k);
        }
    }

    // 1266 Minimum Time Visiting All Points: breadth-first search on a small bounded board between consecutive points
    static void p1266() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 6);
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) p[i] = new int[]{ri(-6, 6), ri(-6, 6)};
            int total = 0;
            for (int i = 0; i + 1 < n; i++) total += bfs1266(p[i], p[i + 1]);
            same(total, Layer1Problems.lc1266MinimumTimeVisitingAllPoints(copy(p)), p);
        }
        for (int t = 0; t < 200; t++) {             // wide range: the step count by direct walking
            int n = ri(1, 10);
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) p[i] = new int[]{ri(-1000, 1000), ri(-1000, 1000)};
            int total = 0;
            for (int i = 0; i + 1 < n; i++) {
                int x = p[i][0], y = p[i][1];
                while (x != p[i + 1][0] || y != p[i + 1][1]) { x += Integer.signum(p[i + 1][0] - x); y += Integer.signum(p[i + 1][1] - y); total++; }
            }
            same(total, Layer1Problems.lc1266MinimumTimeVisitingAllPoints(copy(p)), p);
        }
    }
    static int bfs1266(int[] a, int[] b) {
        int off = 10, size = 21;
        int[][] d = new int[size][size];
        for (int[] r : d) Arrays.fill(r, -1);
        ArrayDeque<int[]> q = new ArrayDeque<>();
        d[a[0] + off][a[1] + off] = 0; q.add(new int[]{a[0] + off, a[1] + off});
        while (!q.isEmpty()) {
            int[] u = q.poll();
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) {
                int x = u[0] + dx, y = u[1] + dy;
                if (x < 0 || y < 0 || x >= size || y >= size || d[x][y] >= 0) continue;
                d[x][y] = d[u[0]][u[1]] + 1; q.add(new int[]{x, y});
            }
        }
        return d[b[0] + off][b[1] + off];
    }

    // 1275 Find Winner on a Tic Tac Toe Game: play random legal games that stop at a win and judge by checking all eight lines
    static void p1275() {
        int[][] lines = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}};
        for (int t = 0; t < 400; t++) {
            int[] order = perm(9);
            int[] board = new int[9];
            int stopAt = ri(1, 9);
            List<int[]> moves = new ArrayList<>();
            String exp = null;
            for (int i = 0; i < stopAt; i++) {
                int cell = order[i];
                board[cell] = i % 2 == 0 ? 1 : 2;
                moves.add(new int[]{cell / 3, cell % 3});
                for (int[] ln : lines) if (board[ln[0]] != 0 && board[ln[0]] == board[ln[1]] && board[ln[1]] == board[ln[2]]) exp = board[ln[0]] == 1 ? "A" : "B";
                if (exp != null) break;
            }
            if (exp == null) exp = moves.size() == 9 ? "Draw" : "Pending";
            int[][] mv = moves.toArray(new int[0][]);
            same(exp, Layer1Problems.lc1275FindWinnerOnATicTacToeGame(copy(mv)), mv);
        }
    }

    // 1281 Subtract the Product and Sum of Digits of an Integer: digits from the decimal string
    static void p1281() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? t + 1 : (t % 2 == 0 ? ri(1, 1000) : ri(1, 100000));
            int p = 1, s = 0;
            for (char ch : String.valueOf(n).toCharArray()) { p *= ch - '0'; s += ch - '0'; }
            same(p - s, Layer1Problems.lc1281SubtractTheProductAndSumOfDigitsOfAnInteger(n), n);
        }
    }

    // 1304 Find N Unique Integers Sum up to Zero: check length, distinctness and zero sum
    static void p1304() {
        for (int n = 1; n <= 1000; n += (n < 40 ? 1 : 7)) {
            int[] got = Layer1Problems.lc1304FindNUniqueIntegersSumUpToZero(n);
            Set<Integer> s = new HashSet<>();
            long sum = 0;
            for (int v : got) { s.add(v); sum += v; }
            check(got.length == n && s.size() == n && sum == 0, "n", n, "got", got);
        }
    }

    // 1309 Decrypt String from Alphabet to Integer Mapping: encode a random word, then decoding must give it back
    static void p1309() {
        for (int t = 0; t < 400; t++) {
            String w = t < 20 ? rs(1, 3, "aijz") : rs(1, 25, "abcdefghijklmnopqrstuvwxyz");
            StringBuilder enc = new StringBuilder();
            for (char ch : w.toCharArray()) { int v = ch - 'a' + 1; enc.append(v); if (v >= 10) enc.append('#'); }
            same(w, Layer1Problems.lc1309DecryptStringFromAlphabetToIntegerMapping(enc.toString()), enc.toString());
        }
    }

    // 1313 Decompress Run-Length Encoded List: expand each pair directly
    static void p1313() {
        for (int t = 0; t < 400; t++) {
            int pairs = ri(1, 10);
            int[] a = new int[2 * pairs];
            for (int i = 0; i < pairs; i++) { a[2 * i] = ri(1, 6); a[2 * i + 1] = ri(1, 100); }
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < pairs; i++) for (int k = 0; k < a[2 * i]; k++) exp.add(a[2 * i + 1]);
            same(exp, Layer1Problems.lc1313DecompressRunLengthEncodedList(copy(a)), a);
        }
    }

    // 1317 Convert Integer to the Sum of Two No-Zero Integers: check both parts are positive, zero-free and add to n
    static void p1317() {
        for (int t = 0; t < 400; t++) {
            int n = t < 120 ? t + 2 : ri(2, 10000);
            if (t == 120) n = 10000;
            int[] got = Layer1Problems.lc1317ConvertIntegerToTheSumOfTwoNoZeroIntegers(n);
            boolean ok = got.length == 2 && got[0] > 0 && got[1] > 0 && got[0] + got[1] == n
                    && String.valueOf(got[0]).indexOf('0') < 0 && String.valueOf(got[1]).indexOf('0') < 0;
            check(ok, "n", n, "got", got);
        }
    }

    // 1318 Minimum Flips to Make a OR b Equal to c: for small values, try every pair a', b' and count differing bits
    static void p1318() {
        for (int t = 0; t < 300; t++) {
            int a = ri(1, 31), b = ri(1, 31), c = ri(1, 31);
            int best = Integer.MAX_VALUE;
            for (int x = 0; x < 32; x++) for (int y = 0; y < 32; y++)
                if ((x | y) == c) best = Math.min(best, Integer.bitCount(x ^ a) + Integer.bitCount(y ^ b));
            same(best, Layer1Problems.lc1318MinimumFlipsToMakeAOrBEqualToC(a, b, c), a, b, c);
        }
        for (int t = 0; t < 200; t++) {           // full range: count bit by bit with plain shifts
            int a = ri(1, 1000000000), b = ri(1, 1000000000), c = ri(1, 1000000000);
            int f = 0;
            for (int i = 0; i < 32; i++) {
                int x = (a >> i) & 1, y = (b >> i) & 1, z = (c >> i) & 1;
                if (z == 1) { if (x == 0 && y == 0) f++; } else f += x + y;
            }
            same(f, Layer1Problems.lc1318MinimumFlipsToMakeAOrBEqualToC(a, b, c), a, b, c);
        }
    }

    // 1323 Maximum 69 Number: try every single-digit change and keep the largest
    static void p1323() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 4, "69");
            int num = Integer.parseInt(s), best = num;
            for (int i = 0; i < s.length(); i++) {
                char[] a = s.toCharArray(); a[i] = a[i] == '6' ? '9' : '6';
                best = Math.max(best, Integer.parseInt(new String(a)));
            }
            same(best, Layer1Problems.lc1323Maximum69Number(num), num);
        }
    }

    // 1324 Print Words Vertically: pad each column with spaces and trim the right end of each row
    static void p1324() {
        for (int t = 0; t < 300; t++) {
            String[] w = rsa(ri(1, 8), 1, 6, "ABC");
            String s = String.join(" ", w);
            int tall = 0; for (String x : w) tall = Math.max(tall, x.length());
            List<String> exp = new ArrayList<>();
            for (int r = 0; r < tall; r++) {
                StringBuilder b = new StringBuilder();
                for (String x : w) b.append(r < x.length() ? x.charAt(r) : ' ');
                int end = b.length(); while (end > 0 && b.charAt(end - 1) == ' ') end--;
                exp.add(b.substring(0, end));
            }
            same(exp, Layer1Problems.lc1324PrintWordsVertically(s), s);
        }
    }

    // 1328 Break a Palindrome: try every single-letter change and keep the smallest non-palindrome
    static void p1328() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9);
            char[] h = rs((n + 1) / 2, t < 100 ? "ab" : "abcz").toCharArray();
            char[] a = new char[n];
            for (int i = 0; i < n; i++) a[i] = h[Math.min(i, n - 1 - i)];
            String p = new String(a);
            String best = null;
            for (int i = 0; i < n; i++) for (char ch = 'a'; ch <= 'z'; ch++) {
                if (ch == a[i]) continue;
                char[] b = a.clone(); b[i] = ch;
                String s = new String(b);
                if (!new StringBuilder(s).reverse().toString().equals(s) && (best == null || s.compareTo(best) < 0)) best = s;
            }
            same(best == null ? "" : best, Layer1Problems.lc1328BreakAPalindrome(p), p);
        }
    }

    // 1344 Angle Between Hands of a Clock: hand positions in degrees from twelve, smaller of the two angles
    static void p1344() {
        for (int h = 1; h <= 12; h++) for (int m = 0; m < 60; m += (h % 2 == 0 ? 1 : 3)) {
            double mh = m * 6.0, hh = (h % 12) * 30.0 + m / 2.0;
            double d = Math.abs(mh - hh); if (d > 180) d = 360 - d;
            same(d, Layer1Problems.lc1344AngleBetweenHandsOfAClock(h, m), h, m);
        }
    }

    // 1357 Apply Discount Every n Orders: a plain till with a map of prices and a customer counter
    static void p1357() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), discount = ri(0, 100);
            int k = ri(1, 8);
            int[] products = distinct(k, 1, 200), prices = ia(k, 1, 1000);
            Map<Integer, Integer> pm = new HashMap<>();
            for (int i = 0; i < k; i++) pm.put(products[i], prices[i]);
            int calls = ri(1, 12);
            int[][][] orders = new int[calls][][];
            double[] exp = new double[calls];
            for (int c = 0; c < calls; c++) {
                int[] pick = distinct(ri(1, k), 0, k - 1);
                orders[c] = new int[pick.length][];
                double bill = 0;
                for (int j = 0; j < pick.length; j++) {
                    orders[c][j] = new int[]{products[pick[j]], ri(1, 1000)};
                    bill += (double) pm.get(orders[c][j][0]) * orders[c][j][1];
                }
                if ((c + 1) % n == 0) bill = bill - bill * discount / 100.0;
                exp[c] = bill;
            }
            same(exp, Layer1Problems.lc1357ApplyDiscountEveryNOrders(n, discount, copy(products), copy(prices), orders), n, discount, products, prices);
        }
    }

    // 1360 Number of Days Between Two Dates: java.time epoch days
    static void p1360() {
        long lo = java.time.LocalDate.of(1971, 1, 1).toEpochDay(), hi = java.time.LocalDate.of(2100, 12, 31).toEpochDay();
        for (int t = 0; t < 400; t++) {
            java.time.LocalDate a = java.time.LocalDate.ofEpochDay(rl(lo, hi));
            java.time.LocalDate b = t % 5 == 0 ? a.plusDays(ri(0, 3)) : java.time.LocalDate.ofEpochDay(rl(lo, hi));
            if (b.toEpochDay() > hi) b = a;
            if (t == 1) { a = java.time.LocalDate.of(1971, 1, 1); b = java.time.LocalDate.of(2100, 12, 31); }
            same((int) Math.abs(a.toEpochDay() - b.toEpochDay()), Layer1Problems.lc1360NumberOfDaysBetweenTwoDates(a.toString(), b.toString()), a.toString(), b.toString());
        }
    }

    // 1374 Generate a String With Characters That Have Odd Count: check length, lowercase letters, odd counts
    static void p1374() {
        for (int n = 1; n <= 500; n++) {
            String got = Layer1Problems.lc1374GenerateAStringWithCharactersThatHaveOddCount(n);
            int[] cnt = new int[26];
            boolean ok = got.length() == n;
            for (char ch : got.toCharArray()) { if (ch < 'a' || ch > 'z') ok = false; else cnt[ch - 'a']++; }
            for (int c : cnt) if (c != 0 && c % 2 == 0) ok = false;
            check(ok, "n", n, "got", got);
        }
    }

    // 1389 Create Target Array in the Given Order: insert into an ArrayList
    static void p1389() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] nums = ia(n, 0, 100), index = new int[n];
            for (int i = 0; i < n; i++) index[i] = ri(0, i);
            List<Integer> l = new ArrayList<>();
            for (int i = 0; i < n; i++) l.add(index[i], nums[i]);
            same(l, Layer1Problems.lc1389CreateTargetArrayInTheGivenOrder(copy(nums), copy(index)), nums, index);
        }
    }

    // 1403 Minimum Subsequence in Non-Increasing Order: try every subset; fewest items, then largest sum, listed largest first
    static void p1403() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = t < 30 ? ia(n, 1, 2) : ia(n, 1, 100);
            long total = 0; for (int v : a) total += v;
            int bestMask = -1, bestCnt = 99; long bestSum = -1;
            for (int mask = 1; mask < (1 << n); mask++) {
                long s = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i];
                if (s <= total - s) continue;
                int c = Integer.bitCount(mask);
                if (c < bestCnt || (c == bestCnt && s > bestSum)) { bestCnt = c; bestSum = s; bestMask = mask; }
            }
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < n; i++) if ((bestMask >> i & 1) == 1) exp.add(a[i]);
            exp.sort(Collections.reverseOrder());
            same(exp, Layer1Problems.lc1403MinimumSubsequenceInNonIncreasingOrder(copy(a)), a);
        }
    }

    // 1486 XOR Operation in an Array: xor the terms in a loop
    static void p1486() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 1000), start = ri(0, 1000);
            int x = 0; for (int i = 0; i < n; i++) x ^= start + 2 * i;
            same(x, Layer1Problems.lc1486XorOperationInAnArray(n, start), n, start);
        }
    }

    // 1502 Can Make Arithmetic Progression From Sequence: try every ordering of a short list
    static void p1502() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6);
            int[] a;
            if (t % 3 == 0) { int s = ri(-50, 50), d = ri(-5, 5); a = new int[n]; for (int i = 0; i < n; i++) a[i] = s + d * i; shuffle(a); if (rb()) a[ri(0, n - 1)] += ri(-1, 1); }
            else a = ia(n, -4, 4);
            boolean exp = perms1502(a, 0);
            same(exp, Layer1Problems.lc1502CanMakeArithmeticProgressionFromSequence(copy(a)), a);
        }
    }
    static boolean perms1502(int[] a, int k) {
        if (k == a.length) {
            for (int i = 2; i < a.length; i++) if (a[i] - a[i - 1] != a[1] - a[0]) return false;
            return true;
        }
        for (int i = k; i < a.length; i++) {
            int x = a[k]; a[k] = a[i]; a[i] = x;
            boolean ok = perms1502(a, k + 1);
            x = a[k]; a[k] = a[i]; a[i] = x;
            if (ok) return true;
        }
        return false;
    }

    // 1507 Reformat Date: java.time formats the date after building the day with its English ending
    static void p1507() {
        String[] mon = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        long lo = java.time.LocalDate.of(1900, 1, 1).toEpochDay(), hi = java.time.LocalDate.of(2100, 12, 31).toEpochDay();
        for (int t = 0; t < 400; t++) {
            java.time.LocalDate d = java.time.LocalDate.ofEpochDay(rl(lo, hi));
            int day = d.getDayOfMonth();
            String suf = (day % 10 == 1 && day != 11) ? "st" : (day % 10 == 2 && day != 12) ? "nd" : (day % 10 == 3 && day != 13) ? "rd" : "th";
            String in = day + suf + " " + mon[d.getMonthValue() - 1] + " " + d.getYear();
            same(d.toString(), Layer1Problems.lc1507ReformatDate(in), in);
        }
    }

    // 1545 Find Kth Bit in Nth Binary String: build the strings directly
    static void p1545() {
        List<String> built = new ArrayList<>();
        built.add("0");
        for (int i = 1; i < 12; i++) {
            String s = built.get(i - 1);
            StringBuilder inv = new StringBuilder();
            for (int j = s.length() - 1; j >= 0; j--) inv.append(s.charAt(j) == '0' ? '1' : '0');
            built.add(s + "1" + inv);
        }
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int k = ri(1, (1 << n) - 1);
            same(built.get(n - 1).charAt(k - 1), Layer1Problems.lc1545FindKthBitInNthBinaryString(n, k), n, k);
        }
    }

    // 1551 Minimum Operations to Make Array Equal: each item below the mean climbs to it; sum those climbs
    static void p1551() {
        for (int n = 1; n <= 10000; n += (n < 100 ? 1 : 97)) {
            long ops = 0;
            for (int i = 0; i < n; i++) { int v = 2 * i + 1; if (v < n) ops += n - v; }
            same(ops, Layer1Problems.lc1551MinimumOperationsToMakeArrayEqual(n), n);
        }
        same(25000000L, Layer1Problems.lc1551MinimumOperationsToMakeArrayEqual(10000), 10000);
    }

    // 1556 Thousand Separator: insert dots into the decimal string from the right
    static void p1556() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? t : (t % 3 == 0 ? ri(0, 100000) : (int) rl(0, Integer.MAX_VALUE));
            if (t == 20) n = Integer.MAX_VALUE;
            if (t == 21) n = 1000;
            String s = String.valueOf(n);
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < s.length(); i++) { if (i > 0 && (s.length() - i) % 3 == 0) b.append('.'); b.append(s.charAt(i)); }
            same(b.toString(), Layer1Problems.lc1556ThousandSeparator(n), n);
        }
    }

    // 1560 Most Visited Sector in a Circular Track: walk the marathon sector by sector and count visits
    static void p1560() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 8), m = ri(1, 8);
            int[] r = new int[m + 1];
            r[0] = ri(1, n);
            for (int i = 1; i <= m; i++) { int x; do { x = ri(1, n); } while (x == r[i - 1]); r[i] = x; }
            int[] cnt = new int[n + 1];
            int cur = r[0]; cnt[cur]++;
            for (int i = 1; i <= m; i++) while (cur != r[i]) { cur = cur % n + 1; cnt[cur]++; }
            int mx = 0; for (int v : cnt) mx = Math.max(mx, v);
            List<Integer> exp = new ArrayList<>();
            for (int s = 1; s <= n; s++) if (cnt[s] == mx) exp.add(s);
            same(exp, Layer1Problems.lc1560MostVisitedSectorInACircularTrack(n, copy(r)), n, r);
        }
    }

    // 1561 Maximum Number of Coins You Can Get: try every way to split the piles into triples (small sizes)
    static void p1561() {
        for (int t = 0; t < 300; t++) {
            int k = ri(1, 3);
            int[] p = t < 20 ? ia(3 * k, 1, 2) : ia(3 * k, 1, 10000);
            same(best1561(p, new boolean[p.length], p.length), Layer1Problems.lc1561MaximumNumberOfCoinsYouCanGet(copy(p)), p);
        }
    }
    static int best1561(int[] p, boolean[] used, int left) {
        if (left == 0) return 0;
        int first = 0; while (used[first]) first++;
        used[first] = true;
        int best = 0;
        for (int j = first + 1; j < p.length; j++) if (!used[j]) for (int k = j + 1; k < p.length; k++) if (!used[k]) {
            used[j] = used[k] = true;
            int[] tr = {p[first], p[j], p[k]}; Arrays.sort(tr);
            best = Math.max(best, tr[1] + best1561(p, used, left - 3));
            used[j] = used[k] = false;
        }
        used[first] = false;
        return best;
    }

    // 1572 Matrix Diagonal Sum: add every cell on either diagonal once
    static void p1572() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 9);
            int[][] g = grid(n, n, 1, 100);
            int s = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i == j || i + j == n - 1) s += g[i][j];
            same(s, Layer1Problems.lc1572MatrixDiagonalSum(copy(g)), g);
        }
    }

    // 1576 Replace All ?'s to Avoid Consecutive Repeating Characters: check fixed letters kept, all letters lowercase, no equal neighbours
    static void p1576() {
        for (int t = 0; t < 400; t++) {
            String s;
            do { s = rs(1, 12, t < 100 ? "ab?" : "abcz??"); } while (bad1576(s));
            String got = Layer1Problems.lc1576ReplaceAllSToAvoidConsecutiveRepeatingCharacters(s);
            boolean ok = got.length() == s.length();
            for (int i = 0; ok && i < s.length(); i++) {
                char g = got.charAt(i);
                if (g < 'a' || g > 'z') ok = false;
                if (s.charAt(i) != '?' && s.charAt(i) != g) ok = false;
                if (i > 0 && got.charAt(i - 1) == g) ok = false;
            }
            check(ok, "s", s, "got", got);
        }
    }
    static boolean bad1576(String s) {           // the input itself never has two equal letters side by side
        for (int i = 1; i < s.length(); i++) if (s.charAt(i) != '?' && s.charAt(i) == s.charAt(i - 1)) return true;
        return false;
    }

    // 1598 Crawler Log Folder: keep a stack of folder names
    static void p1598() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 15);
            String[] logs = new String[n];
            for (int i = 0; i < n; i++) { int k = ri(0, 2); logs[i] = k == 0 ? "../" : k == 1 ? "./" : rs(1, 3, "ab1") + "/"; }
            ArrayDeque<String> st = new ArrayDeque<>();
            for (String l : logs) { if (l.equals("../")) { if (!st.isEmpty()) st.pop(); } else if (!l.equals("./")) st.push(l); }
            same(st.size(), Layer1Problems.lc1598CrawlerLogFolder(copy(logs)), logs);
        }
    }

    // 1603 Design Parking System: three counters that run down as cars park
    static void p1603() {
        for (int t = 0; t < 400; t++) {
            int big = ri(0, 4), med = ri(0, 4), small = ri(0, 4);
            int[] cars = ia(ri(1, 15), 1, 3);
            int[] left = {0, big, med, small};
            boolean[] exp = new boolean[cars.length];
            for (int i = 0; i < cars.length; i++) { if (left[cars[i]] > 0) { left[cars[i]]--; exp[i] = true; } }
            same(exp, Layer1Problems.lc1603DesignParkingSystem(big, med, small, copy(cars)), big, med, small, cars);
        }
    }

    // 1611 Minimum One Bit Operations to Make Integers Zero: breadth-first search from 0 over the two moves for small values
    static void p1611() {
        int lim = 1 << 12;
        int[] d = new int[lim];
        Arrays.fill(d, -1);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        d[0] = 0; q.add(0);
        while (!q.isEmpty()) {
            int u = q.poll();
            List<Integer> nb = new ArrayList<>();
            nb.add(u ^ 1);
            for (int i = 1; i < 12; i++) {
                boolean prevOne = ((u >> (i - 1)) & 1) == 1;
                boolean lowerZero = (u & ((1 << (i - 1)) - 1)) == 0;
                if (prevOne && lowerZero) nb.add(u ^ (1 << i));
            }
            for (int v : nb) if (v < lim && d[v] < 0) { d[v] = d[u] + 1; q.add(v); }
        }
        for (int n = 0; n < lim; n += (n < 600 ? 1 : 7)) same(d[n], Layer1Problems.lc1611MinimumOneBitOperationsToMakeIntegersZero(n), n);
        // large values: the known recurrence f(2^k) = 2^(k+1) - 1 and f(n) = f(2^k) - f(n - 2^k) for the top bit k
        for (int t = 0; t < 200; t++) {
            int n = ri(0, 1000000000);
            same(rec1611(n), Layer1Problems.lc1611MinimumOneBitOperationsToMakeIntegersZero(n), n);
        }
    }
    static long rec1611(int n) {
        if (n == 0) return 0;
        int k = 31 - Integer.numberOfLeadingZeros(n);
        return ((1L << (k + 1)) - 1) - rec1611(n ^ (1 << k));
    }

    // 1630 Arithmetic Subarrays: for each query, try the sorted copy of the range and compare all gaps
    static void p1630() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 10);
            int[] a = t % 2 == 0 ? ia(n, -3, 3) : ia(n, -100000, 100000);
            if (t % 5 == 0) { int s = ri(-50, 50), d = ri(-4, 4); for (int i = 0; i < n; i++) a[i] = s + d * i; }
            int m = ri(1, 8);
            int[] l = new int[m], r = new int[m];
            List<Boolean> exp = new ArrayList<>();
            for (int q = 0; q < m; q++) {
                l[q] = ri(0, n - 2); r[q] = ri(l[q] + 1, n - 1);
                int[] part = Arrays.copyOfRange(a, l[q], r[q] + 1);
                exp.add(perms1502(part, 0));
            }
            same(exp, Layer1Problems.lc1630ArithmeticSubarrays(copy(a), copy(l), copy(r)), a, l, r);
        }
    }

    // 1656 Design an Ordered Stream: keep a map of filled ids and a pointer that walks on through filled ids
    static void p1656() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            int[] ids = perm(n);
            for (int i = 0; i < n; i++) ids[i]++;
            String[] values = rsa(n, 5, 5, "abcde");
            Map<Integer, String> have = new HashMap<>();
            int ptr = 1;
            List<List<String>> exp = new ArrayList<>();
            for (int k = 0; k < n; k++) {
                have.put(ids[k], values[k]);
                List<String> chunk = new ArrayList<>();
                while (have.containsKey(ptr)) { chunk.add(have.get(ptr)); ptr++; }
                exp.add(chunk);
            }
            same(exp, Layer1Problems.lc1656DesignAnOrderedStream(n, copy(ids), copy(values)), n, ids, values);
        }
    }
    

    // ---- 48 problems, Layer1Problems.java lines 1127 to 1629
    // 1678 Goal Parser Interpretation: the method reads a command of G, () and (al); compared with plain string replacement
    static void p1678() {
        String[] parts = {"G", "()", "(al)"};
        for (int t = 0; t < 400; t++) {
            int n = t < 3 ? 1 : ri(1, 30);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append(t < 3 ? parts[t] : parts[ri(0, 2)]);
            String c = sb.toString();
            String exp = c.replace("()", "o").replace("(al)", "al");
            same(exp, Layer1Problems.lc1678GoalParserInterpretation(c), c);
        }
    }

    // 1704 Determine if String Halves Are Alike: the method compares vowel counts of the halves; counted directly here
    static boolean ref1704(String s) {
        int h = s.length() / 2, x = 0, y = 0;
        for (int i = 0; i < s.length(); i++) if ("aeiouAEIOU".indexOf(s.charAt(i)) >= 0) { if (i < h) x++; else y++; }
        return x == y;
    }
    static void p1704() {
        for (int t = 0; t < 400; t++) {
            int n = 2 * ri(1, 15);
            String s = rs(n, t % 2 == 0 ? "aeAEbcBC" : "abcdefghijklmnopqrstuvwxyzAEIOUXYZ");
            same(ref1704(s), Layer1Problems.lc1704DetermineIfStringHalvesAreAlike(s), s);
        }
    }

    // 1710 Maximum Units on a Truck: the method takes the richest boxes first; here every box is listed and the best truckSize summed
    static void p1710() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 8);
            int[][] b = new int[m][];
            for (int i = 0; i < m; i++) b[i] = new int[]{ri(1, 10), t % 5 == 0 ? 7 : ri(1, 1000)};
            int truck = t % 7 == 0 ? ri(60, 1000000) : ri(1, 40);
            List<Integer> all = new ArrayList<>();
            for (int[] x : b) for (int j = 0; j < x[0]; j++) all.add(x[1]);
            all.sort(Collections.reverseOrder());
            int exp = 0;
            for (int j = 0; j < Math.min(truck, all.size()); j++) exp += all.get(j);
            int[][] in = copy(b);
            same(exp, Layer1Problems.lc1710MaximumUnitsOnATruck(in, truck), b, truck);
        }
        int[][] big = new int[1000][];
        for (int i = 0; i < 1000; i++) big[i] = new int[]{1000, 1000};
        same(1000000000, Layer1Problems.lc1710MaximumUnitsOnATruck(big, 1000000), "1000 x [1000,1000]", 1000000);
    }

    // 1716 Calculate Money in Leetcode Bank: the method uses a closed form; here each day is simulated
    static void p1716() {
        for (int n = 1; n <= 1000; n++) {
            int total = 0;
            for (int d = 0; d < n; d++) total += d / 7 + 1 + d % 7;
            same(total, Layer1Problems.lc1716CalculateMoneyInLeetcodeBank(n), n);
        }
    }

    // 1742 Maximum Number of Balls in a Box: the method counts balls per digit-sum box; here digit sums come from the decimal text
    static void p1742() {
        for (int t = 0; t < 300; t++) {
            int low, high;
            if (t == 0) { low = 1; high = 1; }
            else if (t == 1) { low = 100000; high = 100000; }
            else if (t == 2) { low = 1; high = 20000; }
            else { low = ri(1, 100000); high = Math.min(100000, low + ri(0, 100)); }
            Map<Integer, Integer> cnt = new HashMap<>();
            int best = 0;
            for (int b = low; b <= high; b++) {
                int s = 0; for (char c : Integer.toString(b).toCharArray()) s += c - '0';
                int v = cnt.merge(s, 1, Integer::sum); best = Math.max(best, v);
            }
            same(best, Layer1Problems.lc1742MaximumNumberOfBallsInABox(low, high), low, high);
        }
    }

    // 1752 Check if Array Is Sorted and Rotated: the method counts drops around the circle; here every rotation is tried
    static void p1752() {
        for (int t = 0; t < 500; t++) {
            int n = ri(1, 8);
            int[] a;
            if (t % 3 == 0) { a = sortedArr(n, 1, 6); int r = ri(0, n - 1); int[] b = new int[n]; for (int i = 0; i < n; i++) b[i] = a[(i + r) % n]; a = b; }
            else a = ia(n, 1, t % 2 == 0 ? 3 : 100);
            boolean exp = false;
            for (int r = 0; r < n && !exp; r++) {
                boolean ok = true;
                for (int i = 0; i + 1 < n; i++) if (a[(i + r) % n] > a[(i + 1 + r) % n]) ok = false;
                exp = ok;
            }
            same(exp, Layer1Problems.lc1752CheckIfArrayIsSortedAndRotated(copy(a)), a);
        }
    }

    // 1753 Maximum Score From Removing Stones: the method uses a closed form; here every order of turns is searched with memo
    static Map<Long, Integer> memo1753 = new HashMap<>();
    static int ref1753(int a, int b, int c) {
        int[] s = {a, b, c}; Arrays.sort(s);
        long key = s[0] * 1000000L + s[1] * 1000L + s[2];
        Integer m = memo1753.get(key);
        if (m != null) return m;
        int best = 0;
        if (s[0] > 0 && s[1] > 0) best = Math.max(best, 1 + ref1753(s[0] - 1, s[1] - 1, s[2]));
        if (s[0] > 0 && s[2] > 0) best = Math.max(best, 1 + ref1753(s[0] - 1, s[1], s[2] - 1));
        if (s[1] > 0 && s[2] > 0) best = Math.max(best, 1 + ref1753(s[0], s[1] - 1, s[2] - 1));
        memo1753.put(key, best);
        return best;
    }
    static void p1753() {
        for (int t = 0; t < 400; t++) {
            int a = ri(1, 25), b = ri(1, 25), c = t % 4 == 0 ? ri(1, 60) : ri(1, 25);
            same(ref1753(a, b, c), Layer1Problems.lc1753MaximumScoreFromRemovingStones(a, b, c), a, b, c);
        }
        same(150000, Layer1Problems.lc1753MaximumScoreFromRemovingStones(100000, 100000, 100000), 100000, 100000, 100000);
        same(2, Layer1Problems.lc1753MaximumScoreFromRemovingStones(1, 1, 100000), 1, 1, 100000);
    }

    // 1758 Minimum Changes To Make Alternating Binary String: the method counts mismatches against one pattern; here both patterns are built
    static void p1758() {
        for (int t = 0; t < 400; t++) {
            String s = t < 2 ? (t == 0 ? "0" : "1") : rs(1, 40, t % 3 == 0 ? "0" : "01");
            int x = 0, y = 0;
            for (int i = 0; i < s.length(); i++) { if (s.charAt(i) != "01".charAt(i % 2)) x++; if (s.charAt(i) != "10".charAt(i % 2)) y++; }
            same(Math.min(x, y), Layer1Problems.lc1758MinimumChangesToMakeAlternatingBinaryString(s), s);
        }
    }

    // 1784 Check if Binary String Has at Most One Segment of Ones: the method counts restarts of 1s; here the 1s are split into runs
    static void p1784() {
        for (int t = 0; t < 400; t++) {
            String s = "1" + rs(0, 20, t % 2 == 0 ? "01" : "0001");
            int runs = 0;
            for (String part : s.split("0+")) if (!part.isEmpty()) runs++;
            same(runs <= 1, Layer1Problems.lc1784CheckIfBinaryStringHasAtMostOneSegmentOfOnes(s), s);
        }
    }

    // 1785 Minimum Elements to Add to Form a Given Sum: the method divides the gap by limit rounding up; here limit-sized steps are counted
    static void p1785() {
        for (int t = 0; t < 400; t++) {
            int limit = t % 3 == 0 ? ri(1, 5) : ri(1, 1000000);
            int[] nums = ia(1, 10, -limit, limit);
            int goal = t % 5 == 0 ? (t % 10 == 0 ? 1000000000 : -1000000000) : ri(-50, 50);
            long sum = 0; for (int x : nums) sum += x;
            long gap = Math.abs((long) goal - sum);
            long cnt = gap / limit;
            if (cnt * limit < gap) cnt++;
            if (limit <= 5 && gap <= 200) {           // tiny cases: add the largest step that does not overshoot, one at a time
                long left = gap, c2 = 0; while (left > 0) { left -= Math.min(left, limit); c2++; }
                check(c2 == cnt, "reference disagrees", gap, limit);
            }
            same(cnt, Layer1Problems.lc1785MinimumElementsToAddToFormAGivenSum(copy(nums), limit, goal), nums, limit, goal);
        }
        int[] big = new int[100000]; Arrays.fill(big, -1);
        same(1000100000, Layer1Problems.lc1785MinimumElementsToAddToFormAGivenSum(big, 1, 1000000000), "1e5 x -1", 1, 1000000000);
        Arrays.fill(big, 1000000);
        same(101000, Layer1Problems.lc1785MinimumElementsToAddToFormAGivenSum(big, 1000000, -1000000000), "1e5 x 1e6", 1000000, -1000000000);
    }

    // 1790 Check if One String Swap Can Make Strings Equal: the method looks at the differing places; here every swap of a is tried
    static void p1790() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7);
            String a = rs(n, t % 2 == 0 ? "ab" : "abcd"), b;
            if (t % 3 == 0) { char[] c = a.toCharArray(); int i = ri(0, n - 1), j = ri(0, n - 1); char k = c[i]; c[i] = c[j]; c[j] = k; b = new String(c); }
            else b = rs(n, t % 2 == 0 ? "ab" : "abcd");
            boolean exp = a.equals(b);
            for (int i = 0; i < n && !exp; i++) for (int j = i + 1; j < n && !exp; j++) {
                char[] c = a.toCharArray(); char k = c[i]; c[i] = c[j]; c[j] = k;
                if (new String(c).equals(b)) exp = true;
            }
            same(exp, Layer1Problems.lc1790CheckIfOneStringSwapCanMakeStringsEqual(a, b), a, b);
        }
    }

    // 1792 Maximum Average Pass Ratio: the method gives each extra student to the class with the largest gain; here every split is tried
    static double best1792;
    static void ref1792(int[][] cls, int i, int left, int[] add) {
        if (i == cls.length - 1) {
            add[i] = left;
            double s = 0;
            for (int j = 0; j < cls.length; j++) s += (double) (cls[j][0] + add[j]) / (cls[j][1] + add[j]);
            best1792 = Math.max(best1792, s / cls.length);
            return;
        }
        for (int x = 0; x <= left; x++) { add[i] = x; ref1792(cls, i + 1, left - x, add); }
    }
    static void p1792() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 4);
            int[][] c = new int[m][];
            for (int i = 0; i < m; i++) { int tot = t % 6 == 0 ? ri(1, 100000) : ri(1, 8); c[i] = new int[]{ri(0, tot), tot}; }
            int extra = ri(1, 7);
            best1792 = -1;
            ref1792(c, 0, extra, new int[m]);
            same(best1792, Layer1Problems.lc1792MaximumAveragePassRatio(copy(c), extra), c, extra);
        }
        int[][] big = {{1, 100000}, {99999, 100000}, {0, 1}};
        best1792 = -1; ref1792(big, 0, 5, new int[3]);
        same(best1792, Layer1Problems.lc1792MaximumAveragePassRatio(copy(big), 5), big, 5);
    }

    // 1812 Determine Color of a Chessboard Square: the method reads the letter and digit; here the board is painted square by square
    static void p1812() {
        boolean[][] white = new boolean[8][8];
        for (int f = 0; f < 8; f++) for (int r = 0; r < 8; r++) white[f][r] = (f == 0 && r == 0) ? false : (r == 0 ? !white[f - 1][0] : !white[f][r - 1]);
        for (int f = 0; f < 8; f++) for (int r = 0; r < 8; r++) {
            String sq = "" + (char) ('a' + f) + (char) ('1' + r);
            same(white[f][r], Layer1Problems.lc1812DetermineColorOfAChessboardSquare(sq), sq);
        }
    }

    // 1816 Truncate Sentence: the method cuts at the k-th space; here the words are split and joined back
    static void p1816() {
        for (int t = 0; t < 400; t++) {
            int w = ri(1, 8);
            String[] words = rsa(w, 1, 5, t % 2 == 0 ? "aB" : "abcdefXYZ");
            String s = String.join(" ", words);
            int k = t % 4 == 0 ? w : ri(1, w);
            same(String.join(" ", Arrays.copyOf(words, k)), Layer1Problems.lc1816TruncateSentence(s, k), s, k);
        }
    }

    // 1844 Replace All Digits with Characters: the method shifts each digit's letter; here each pair is rebuilt by stepping letters
    static void p1844() {
        for (int t = 0; t < 400; t++) {
            int n = t == 0 ? 1 : ri(1, 20);
            StringBuilder sb = new StringBuilder(), exp = new StringBuilder();
            char last = 'a';
            for (int i = 0; i < n; i++) {
                if (i % 2 == 0) { last = (char) ('a' + ri(0, 25)); sb.append(last); exp.append(last); }
                else { int d = ri(0, Math.min(9, 'z' - last)); sb.append((char) ('0' + d)); char c = last; for (int j = 0; j < d; j++) c++; exp.append(c); }
            }
            same(exp.toString(), Layer1Problems.lc1844ReplaceAllDigitsWithCharacters(sb.toString()), sb.toString());
        }
    }

    // 1845 Seat Reservation Manager: the method keeps free seats in a min-heap; here a boolean row is searched from seat 1
    static void p1845() {
        for (int t = 0; t < 300; t++) {
            int n = t == 0 ? 1 : ri(1, 10);
            boolean[] taken = new boolean[n + 1];
            List<Integer> ops = new ArrayList<>(), exp = new ArrayList<>();
            int q = ri(1, 30);
            for (int i = 0; i < q; i++) {
                List<Integer> held = new ArrayList<>();
                for (int s = 1; s <= n; s++) if (taken[s]) held.add(s);
                boolean reserve = held.size() < n && (held.isEmpty() || rb());
                if (reserve) {
                    int s = 1; while (taken[s]) s++;
                    taken[s] = true; exp.add(s); ops.add(0);
                } else {
                    int s = held.get(ri(0, held.size() - 1)); taken[s] = false; ops.add(s);
                }
            }
            int[] o = arr(ops);
            same(exp, Layer1Problems.lc1845SeatReservationManager(n, o), n, o);
        }
        int[] o = new int[20000]; List<Integer> exp = new ArrayList<>();
        for (int i = 0; i < 20000; i++) exp.add(i + 1);
        same(exp, Layer1Problems.lc1845SeatReservationManager(100000, o), 100000, "2e4 reserves");
    }

    // 1859 Sorting the Sentence: the method places each word by its last digit; here the tagged words are sorted by the tag
    static void p1859() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9);
            String[] words = rsa(n, 1, 6, "abcXYZ");
            int[] p = perm(n);
            String[] tagged = new String[n];
            for (int i = 0; i < n; i++) tagged[i] = words[p[i]] + (p[i] + 1);
            String s = String.join(" ", tagged);
            String[] sortedT = tagged.clone();
            Arrays.sort(sortedT, Comparator.comparingInt(w -> w.charAt(w.length() - 1)));
            StringBuilder exp = new StringBuilder();
            for (int i = 0; i < n; i++) exp.append(i > 0 ? " " : "").append(sortedT[i], 0, sortedT[i].length() - 1);
            same(exp.toString(), Layer1Problems.lc1859SortingTheSentence(s), s);
        }
    }

    // 1903 Largest Odd Number in String: the method cuts after the last odd digit; here every prefix is tried, longest odd one kept
    static void p1903() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 12);
            String num = (char) ('1' + ri(0, 8)) + rs(n - 1, t % 2 == 0 ? "02468" : "0123456789");
            if (t == 0) num = "0";
            String exp = "";
            for (int len = 1; len <= num.length(); len++) if ((num.charAt(len - 1) - '0') % 2 == 1) exp = num.substring(0, len);
            same(exp, Layer1Problems.lc1903LargestOddNumberInString(num), num);
        }
    }

    // 1929 Concatenation of Array: the method copies with wrap-around; here the list is written out twice
    static void p1929() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 10, 1, 1000);
            int[] exp = new int[2 * a.length];
            for (int i = 0; i < a.length; i++) { exp[i] = a[i]; exp[i + a.length] = a[i]; }
            same(exp, Layer1Problems.lc1929ConcatenationOfArray(copy(a)), a);
        }
    }

    // 1945 Sum of Digits of String After Convert: the method sums letter digit sums then repeats; here the joined number text is built and summed k times
    static void p1945() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t % 5 == 0 ? 100 : 8, t % 3 == 0 ? "z" : "abcdefghijklmnopqrstuvwxyz");
            int k = ri(1, 10);
            StringBuilder sb = new StringBuilder();
            for (char c : s.toCharArray()) sb.append(c - 'a' + 1);
            String cur = sb.toString();
            for (int r = 0; r < k; r++) { int sum = 0; for (char c : cur.toCharArray()) sum += c - '0'; cur = Integer.toString(sum); }
            same(Integer.parseInt(cur), Layer1Problems.lc1945SumOfDigitsOfStringAfterConvert(s, k), s, k);
        }
    }

    // 1961 Check If String Is a Prefix of Array: the method joins words until long enough; here every prefix join is compared
    static void p1961() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 5), 1, 3, "ab");
            String s;
            if (t % 3 == 0) { StringBuilder sb = new StringBuilder(); int k = ri(1, w.length); for (int i = 0; i < k; i++) sb.append(w[i]); s = sb.toString(); if (t % 6 == 0 && s.length() > 1) s = s.substring(0, s.length() - 1); }
            else s = rs(1, 8, "ab");
            boolean exp = false;
            StringBuilder sb = new StringBuilder();
            for (String x : w) { sb.append(x); if (sb.toString().equals(s)) exp = true; }
            same(exp, Layer1Problems.lc1961CheckIfStringIsAPrefixOfArray(s, copy(w)), s, w);
        }
    }

    // 1962 Remove Stones to Minimize the Total: the method halves the largest pile k times with a heap; here the largest is found by scanning
    static void p1962() {
        for (int t = 0; t < 400; t++) {
            int[] p = ia(1, 8, 1, t % 3 == 0 ? 10 : 10000);
            int k = ri(1, 30);
            int[] a = copy(p);
            for (int r = 0; r < k; r++) { int m = 0; for (int i = 1; i < a.length; i++) if (a[i] > a[m]) m = i; a[m] -= a[m] / 2; }
            int exp = 0; for (int x : a) exp += x;
            same(exp, Layer1Problems.lc1962RemoveStonesToMinimizeTheTotal(copy(p), k), p, k);
        }
    }

    // 1974 Minimum Time to Type Word Using Special Typewriter: the method takes the shorter way round each time; here the pointer walks both ways step by step
    static void p1974() {
        for (int t = 0; t < 400; t++) {
            String w = rs(1, 15, t % 3 == 0 ? "anz" : "abcdefghijklmnopqrstuvwxyz");
            int at = 0, total = 0;
            for (char c : w.toCharArray()) {
                int target = c - 'a', cw = 0, ccw = 0, p = at;
                while (p != target) { p = (p + 1) % 26; cw++; }
                p = at; while (p != target) { p = (p + 25) % 26; ccw++; }
                total += Math.min(cw, ccw) + 1; at = target;
            }
            same(total, Layer1Problems.lc1974MinimumTimeToTypeWordUsingSpecialTypewriter(w), w);
        }
    }

    // 1980 Find Unique Binary String: the method flips the diagonal; checked that the answer has length n, is binary and is not in the list
    static void p1980() {
        for (int t = 0; t < 250; t++) {
            int n = t < 2 ? 1 : ri(1, 16);
            int[] vals = distinct(n, 0, (1 << n) - 1);
            String[] nums = new String[n];
            Set<String> set = new HashSet<>();
            for (int i = 0; i < n; i++) {
                StringBuilder sb = new StringBuilder();
                for (int b = n - 1; b >= 0; b--) sb.append((vals[i] >> b) & 1);
                nums[i] = sb.toString(); set.add(nums[i]);
            }
            String got = Layer1Problems.lc1980FindUniqueBinaryString(copy(nums));
            check(got != null && got.length() == n && got.matches("[01]*") && !set.contains(got), "input", nums, "got", got);
        }
    }

    // 2011 Final Value of Variable After Performing Operations: the method folds +1 and -1; here each operation is matched by name
    static void p2011() {
        String[] kinds = {"++X", "X++", "--X", "X--"};
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 20);
            String[] ops = new String[n];
            int x = 0;
            for (int i = 0; i < n; i++) { ops[i] = kinds[ri(0, 3)]; if (ops[i].equals("++X") || ops[i].equals("X++")) x++; else x--; }
            same(x, Layer1Problems.lc2011FinalValueOfVariableAfterPerformingOperations(ops), ops);
        }
    }

    // 2022 Convert 1D Array Into 2D Array: the method pours the list into rows; here the grid is filled with a running counter
    static void p2022() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int len = t % 2 == 0 ? m * n : ri(1, 40);
            int[] a = ia(len, 1, 100000);
            int[][] exp;
            if (len != m * n) exp = new int[0][0];
            else { exp = new int[m][n]; int k = 0; for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) exp[r][c] = a[k++]; }
            same(exp, Layer1Problems.lc2022Convert1dArrayInto2dArray(copy(a), m, n), a, m, n);
        }
        same(new int[0][0], Layer1Problems.lc2022Convert1dArrayInto2dArray(new int[]{1, 2, 3}, 40000, 40000), "[1, 2, 3]", 40000, 40000);
    }

    // 2027 Minimum Moves to Convert String: the method sweeps left to right; here a breadth-first search over which places are still X
    static int ref2027(String s) {
        int n = s.length(), start = 0;
        for (int i = 0; i < n; i++) if (s.charAt(i) == 'X') start |= 1 << i;
        int[] dist = new int[1 << n]; Arrays.fill(dist, -1); dist[start] = 0;
        ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(start);
        while (!q.isEmpty()) {
            int m = q.poll();
            if (m == 0) return dist[m];
            for (int i = 0; i + 3 <= n; i++) { int nm = m & ~(7 << i); if (dist[nm] < 0) { dist[nm] = dist[m] + 1; q.add(nm); } }
        }
        return -1;
    }
    static void p2027() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(3, 10), t % 4 == 0 ? "X" : (t % 4 == 1 ? "O" : "XO"));
            same(ref2027(s), Layer1Problems.lc2027MinimumMovesToConvertString(s), s);
        }
    }

    // 2042 Check if Numbers Are Ascending in a Sentence: the method compares each number with the one before; here all numbers are collected first
    static void p2042() {
        for (int t = 0; t < 400; t++) {
            int w = ri(2, 8);
            String[] tok = new String[w];
            int numbers = 0;
            for (int i = 0; i < w; i++) {
                if (rb() || (w - i) <= 2 - numbers) { tok[i] = Integer.toString(t % 2 == 0 ? ri(1, 99) : ri(1, 6)); numbers++; }
                else tok[i] = rs(1, 4, "abcxyz");
            }
            String s = String.join(" ", tok);
            List<Integer> nums = new ArrayList<>();
            for (String x : tok) if (x.matches("[0-9]+")) nums.add(Integer.parseInt(x));
            boolean exp = true;
            for (int i = 1; i < nums.size(); i++) if (nums.get(i) <= nums.get(i - 1)) exp = false;
            same(exp, Layer1Problems.lc2042CheckIfNumbersAreAscendingInASentence(s), s);
        }
    }

    // 2043 Simple Bank System: the method runs the commands on a table of balances; here a map of accounts is simulated
    static void p2043() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5);
            long[] bal = la(n, 0, t % 3 == 0 ? 1000000000000L : 20);
            Map<Integer, Long> acct = new HashMap<>();
            for (int i = 0; i < n; i++) acct.put(i + 1, bal[i]);
            int q = ri(1, 15);
            String[] cmd = new String[q];
            boolean[] exp = new boolean[q];
            for (int k = 0; k < q; k++) {
                int kind = ri(0, 2), a = ri(1, n + 2), b = ri(1, n + 2);
                long money = t % 3 == 0 ? rl(0, 1000000000000L) : rl(0, 25);
                if (kind == 0) {
                    cmd[k] = "transfer " + a + " " + b + " " + money;
                    exp[k] = acct.containsKey(a) && acct.containsKey(b) && acct.get(a) >= money;
                    if (exp[k]) { acct.put(a, acct.get(a) - money); acct.put(b, acct.get(b) + money); }
                } else if (kind == 1) {
                    cmd[k] = "deposit " + a + " " + money;
                    exp[k] = acct.containsKey(a);
                    if (exp[k]) acct.put(a, acct.get(a) + money);
                } else {
                    cmd[k] = "withdraw " + a + " " + money;
                    exp[k] = acct.containsKey(a) && acct.get(a) >= money;
                    if (exp[k]) acct.put(a, acct.get(a) - money);
                }
            }
            same(exp, Layer1Problems.lc2043SimpleBankSystem(copy(bal), cmd), bal, cmd);
        }
    }

    // 2047 Number of Valid Words in a Sentence: the method checks each token's characters; here each token is matched against a pattern
    static void p2047() {
        java.util.regex.Pattern ok = java.util.regex.Pattern.compile("([a-z]+(-[a-z]+)?)?[!.,]?");
        for (int t = 0; t < 500; t++) {
            String s = rs(1, 25, t % 2 == 0 ? "ab -!.,1  " : "abc- !");
            if (s.trim().isEmpty()) s = s + "a";
            int exp = 0;
            for (String tok : s.trim().split(" +")) if (ok.matcher(tok).matches()) exp++;
            same(exp, Layer1Problems.lc2047NumberOfValidWordsInASentence(s), s);
        }
    }

    // 2057 Smallest Index With Equal Value: the method stops at the first match; here every place is checked from the left
    static void p2057() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 30, 0, 9);
            int exp = -1;
            for (int i = a.length - 1; i >= 0; i--) if (i % 10 == a[i]) exp = i;
            same(exp, Layer1Problems.lc2057SmallestIndexWithEqualValue(copy(a)), a);
        }
    }

    // 2075 Decode the Slanted Ciphertext: the method reads the diagonals back; here a text is encoded the cipher's way and must come back
    static String enc2075(String text, int rows) {
        if (text.isEmpty()) return "";
        for (int cols = 1; ; cols++) {
            char[][] g = new char[rows][cols];
            for (char[] r : g) Arrays.fill(r, ' ');
            int k = 0;
            for (int c = 0; c < cols && k < text.length(); c++)
                for (int r = 0; r < rows && c + r < cols && k < text.length(); r++) g[r][c + r] = text.charAt(k++);
            if (k < text.length()) continue;
            StringBuilder sb = new StringBuilder();
            for (char[] r : g) sb.append(r);
            return sb.toString();
        }
    }
    static void p2075() {
        for (int t = 0; t < 400; t++) {
            String text = t == 0 ? "" : rs(0, 15, t % 3 == 0 ? "a " : "abc  ");
            int e = text.length(); while (e > 0 && text.charAt(e - 1) == ' ') e--;
            text = text.substring(0, e);
            int rows = t % 5 == 0 ? 1 : ri(1, 6);
            String enc = enc2075(text, rows);
            same(text, Layer1Problems.lc2075DecodeTheSlantedCiphertext(enc, rows), enc, rows);
        }
    }

    // 2103 Rings and Rods: the method keeps a colour mask per rod; here each rod's colours go into a set
    static void p2103() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, t % 2 == 0 ? 100 : 6);
            StringBuilder sb = new StringBuilder();
            List<Set<Character>> rods = new ArrayList<>();
            for (int i = 0; i < 10; i++) rods.add(new HashSet<>());
            for (int i = 0; i < n; i++) { char c = "RGB".charAt(ri(0, 2)); int r = t % 3 == 0 ? ri(0, 1) : ri(0, 9); sb.append(c).append(r); rods.get(r).add(c); }
            int exp = 0; for (Set<Character> s : rods) if (s.size() == 3) exp++;
            same(exp, Layer1Problems.lc2103RingsAndRods(sb.toString()), sb.toString());
        }
    }

    // 2124 Check if All A's Appears Before All B's: the method looks for "ba"; here the last a and first b are compared
    static void p2124() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 12, t % 3 == 0 ? "a" : "ab");
            same(s.lastIndexOf('a') < (s.indexOf('b') < 0 ? Integer.MAX_VALUE : s.indexOf('b')), Layer1Problems.lc2124CheckIfAllAsAppearsBeforeAllBs(s), s);
        }
    }

    // 2129 Capitalize the Title: the method capitalises words longer than two letters; here each word is rebuilt letter by letter
    static void p2129() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 6), 1, 5, "abcXYZ");
            String s = String.join(" ", w);
            StringBuilder exp = new StringBuilder();
            for (int i = 0; i < w.length; i++) {
                if (i > 0) exp.append(' ');
                for (int j = 0; j < w[i].length(); j++) {
                    char c = w[i].charAt(j);
                    exp.append(j == 0 && w[i].length() > 2 ? Character.toUpperCase(c) : Character.toLowerCase(c));
                }
            }
            same(exp.toString(), Layer1Problems.lc2129CapitalizeTheTitle(s), s);
        }
    }

    // 2138 Divide a String Into Groups of Size k: the method fills groups by index; here the string is padded and cut with substring
    static void p2138() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t % 4 == 0 ? 100 : 12, "abcde");
            int k = t % 5 == 0 ? 100 : ri(1, 8);
            char fill = (char) ('a' + ri(0, 25));
            StringBuilder p = new StringBuilder(s);
            while (p.length() % k != 0) p.append(fill);
            List<String> exp = new ArrayList<>();
            for (int i = 0; i < p.length(); i += k) exp.add(p.substring(i, i + k));
            same(exp, Layer1Problems.lc2138DivideAStringIntoGroupsOfSizeK(s, k, fill), s, k, fill);
        }
    }

    // 2139 Minimum Moves to Reach Target Score: the method walks back greedily; here a breadth-first search forward from 1
    static int ref2139(int target, int maxD) {
        int[][] dist = new int[target + 1][maxD + 1];
        for (int[] r : dist) Arrays.fill(r, -1);
        ArrayDeque<int[]> q = new ArrayDeque<>();
        dist[1][0] = 0; q.add(new int[]{1, 0});
        while (!q.isEmpty()) {
            int[] s = q.poll();
            if (s[0] == target) return dist[s[0]][s[1]];
            int d = dist[s[0]][s[1]];
            if (s[0] + 1 <= target && dist[s[0] + 1][s[1]] < 0) { dist[s[0] + 1][s[1]] = d + 1; q.add(new int[]{s[0] + 1, s[1]}); }
            if (s[1] < maxD && 2 * s[0] <= target && dist[2 * s[0]][s[1] + 1] < 0) { dist[2 * s[0]][s[1] + 1] = d + 1; q.add(new int[]{2 * s[0], s[1] + 1}); }
        }
        return -1;
    }
    static void p2139() {
        for (int t = 0; t < 400; t++) {
            int target = t == 0 ? 1 : ri(1, 300), md = ri(0, 10);
            same(ref2139(target, md), Layer1Problems.lc2139MinimumMovesToReachTargetScore(target, md), target, md);
        }
        same(999999999, Layer1Problems.lc2139MinimumMovesToReachTargetScore(1000000000, 0), 1000000000, 0);
    }

    // 2177 Find Three Consecutive Integers That Sum to a Given Number: the method divides by 3; here start values near num/3 are tried
    static void p2177() {
        for (int t = 0; t < 400; t++) {
            long num = t < 4 ? t : (t % 3 == 0 ? rl(0, 1000000000000000L) : rl(0, 300));
            long[] exp = new long[0];
            for (long x = num / 3 - 3; x <= num / 3 + 3; x++) if (x + (x + 1) + (x + 2) == num) exp = new long[]{x, x + 1, x + 2};
            same(exp, Layer1Problems.lc2177FindThreeConsecutiveIntegersThatSumToAGivenNumber(num), num);
        }
    }

    // 2185 Counting Words With a Given Prefix: the method compares letters up to the first mismatch; here String.startsWith counts
    static void p2185() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 8), 1, 5, "ab");
            String pref = rs(1, 4, "ab");
            int exp = 0; for (String x : w) if (x.startsWith(pref)) exp++;
            same(exp, Layer1Problems.lc2185CountingWordsWithAGivenPrefix(copy(w), pref), w, pref);
        }
    }

    // 2201 Count Artifacts That Can Be Extracted: the method marks dug cells in a grid; here dug cells go in a set and each artifact is checked
    static void p2201() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            boolean[][] used = new boolean[n][n];
            List<int[]> arts = new ArrayList<>();
            int tries = ri(1, 12);
            for (int i = 0; i < tries; i++) {
                int r1 = ri(0, n - 1), c1 = ri(0, n - 1), h = ri(1, 4), w = ri(1, 4);
                if (h * w > 4) continue;
                int r2 = r1 + h - 1, c2 = c1 + w - 1;
                if (r2 >= n || c2 >= n) continue;
                boolean free = true;
                for (int r = r1; r <= r2; r++) for (int c = c1; c <= c2; c++) if (used[r][c]) free = false;
                if (!free) continue;
                for (int r = r1; r <= r2; r++) for (int c = c1; c <= c2; c++) used[r][c] = true;
                arts.add(new int[]{r1, c1, r2, c2});
            }
            if (arts.isEmpty()) arts.add(new int[]{0, 0, 0, 0});
            int cells = n * n, nd = ri(1, cells);
            int[] pick = distinct(nd, 0, cells - 1);
            int[][] dig = new int[nd][];
            Set<Integer> dug = new HashSet<>();
            for (int i = 0; i < nd; i++) { dig[i] = new int[]{pick[i] / n, pick[i] % n}; dug.add(pick[i]); }
            int exp = 0;
            for (int[] a : arts) {
                boolean all = true;
                for (int r = a[0]; r <= a[2]; r++) for (int c = a[1]; c <= a[3]; c++) if (!dug.contains(r * n + c)) all = false;
                if (all) exp++;
            }
            int[][] ar = arts.toArray(new int[0][]);
            same(exp, Layer1Problems.lc2201CountArtifactsThatCanBeExtracted(n, copy(ar), copy(dig)), n, ar, dig);
        }
    }

    // 2310 Sum of Numbers With Units Digit K: the method tries counts 1 to 10; here a fewest-coins table over all positive numbers ending in k
    static int ref2310(int num, int k) {
        int INF = Integer.MAX_VALUE / 2;
        int[] best = new int[num + 1]; Arrays.fill(best, INF); best[0] = 0;
        for (int v = 1; v <= num; v++)
            for (int c = (k == 0 ? 10 : k); c <= v; c += 10) best[v] = Math.min(best[v], best[v - c] + 1);
        return best[num] >= INF ? -1 : best[num];
    }
    static void p2310() {
        for (int t = 0; t < 400; t++) {
            int num = t < 10 ? t : (t % 40 == 0 ? ri(0, 3000) : ri(0, 200)), k = ri(0, 9);
            same(ref2310(num, k), Layer1Problems.lc2310SumOfNumbersWithUnitsDigitK(num, k), num, k);
        }
    }

    // 2413 Smallest Even Multiple: the method doubles odd n; here counting up to the first number divisible by 2 and n
    static void p2413() {
        for (int n = 1; n <= 150; n++) {
            int x = 1; while (x % 2 != 0 || x % n != 0) x++;
            same(x, Layer1Problems.lc2413SmallestEvenMultiple(n), n);
        }
    }

    // 2446 Determine if Two Events Have Conflict: the method compares minute ranges; here every minute of the day is checked
    static String time2446(int m) { return String.format("%02d:%02d", m / 60, m % 60); }
    static void p2446() {
        for (int t = 0; t < 400; t++) {
            int span = t % 2 == 0 ? 1440 : 30;
            int a = ri(0, span - 1), b = ri(a, span - 1), c = ri(0, span - 1), d = ri(c, span - 1);
            if (t % 7 == 0) { c = b; d = ri(c, span - 1); }
            boolean exp = false;
            for (int m = 0; m < 1440; m++) if (a <= m && m <= b && c <= m && m <= d) exp = true;
            String[] e1 = {time2446(a), time2446(b)}, e2 = {time2446(c), time2446(d)};
            same(exp, Layer1Problems.lc2446DetermineIfTwoEventsHaveConflict(e1, e2), e1, e2);
        }
    }

    // 2481 Minimum Cuts to Divide a Circle: the method uses n/2 diameters for even n and n radii for odd n; checked against that known rule
    static void p2481() {
        for (int n = 1; n <= 100; n++) {
            int exp;
            if (n == 1) exp = 0;
            else if (n % 2 == 0) exp = n / 2;
            else exp = n;
            same(exp, Layer1Problems.lc2481MinimumCutsToDivideACircle(n), n);
        }
    }

    // 2530 Maximal Score After Applying K Operations: the method uses a max-heap; here the largest is found by scanning each round
    static void p2530() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 8, 1, t % 3 == 0 ? 10 : 1000000000);
            int k = ri(1, 30);
            long[] b = new long[a.length]; for (int i = 0; i < a.length; i++) b[i] = a[i];
            long score = 0;
            for (int r = 0; r < k; r++) { int m = 0; for (int i = 1; i < b.length; i++) if (b[i] > b[m]) m = i; score += b[m]; b[m] = (b[m] + 2) / 3; }
            same(score, Layer1Problems.lc2530MaximalScoreAfterApplyingKOperations(copy(a), k), a, k);
        }
    }

    // 2553 Separate the Digits in an Array: the method lists each number's digits; here the decimal text of each number is read
    static void p2553() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 8, 1, t % 2 == 0 ? 100000 : 20);
            List<Integer> exp = new ArrayList<>();
            for (int x : a) for (char c : Integer.toString(x).toCharArray()) exp.add(c - '0');
            same(exp, Layer1Problems.lc2553SeparateTheDigitsInAnArray(copy(a)), a);
        }
    }

    // 2595 Number of Even and Odd Bits: the method tests each bit; here the binary text is read from the right
    static void p2595() {
        for (int n = 1; n <= 1000; n++) {
            String b = Integer.toBinaryString(n);
            int ev = 0, od = 0;
            for (int i = 0; i < b.length(); i++) if (b.charAt(b.length() - 1 - i) == '1') { if (i % 2 == 0) ev++; else od++; }
            same(new int[]{ev, od}, Layer1Problems.lc2595NumberOfEvenAndOddBits(n), n);
        }
    }

    // 2652 Sum Multiples: the method folds the numbers divisible by 3, 5 or 7; here a plain loop adds them
    static void p2652() {
        for (int n = 1; n <= 1000; n++) {
            int s = 0; for (int x = 1; x <= n; x++) if (x % 3 == 0 || x % 5 == 0 || x % 7 == 0) s += x;
            same(s, Layer1Problems.lc2652SumMultiples(n), n);
        }
    }

    

    // ---- 48 problems, Layer1Problems.java lines 1630 to 2214
    // 2877 Create a DataFrame from List: the pairs come back as a two-column table, row for row
    static void p2877() {
        for (int t = 0; t < 300; t++) {
            int n = t == 0 ? 1 : ri(1, 8);
            int[][] data = new int[n][];
            for (int i = 0; i < n; i++) data[i] = new int[]{ri(1, 1000), ri(1, 100)};
            int[][] exp = new int[n][2];
            for (int i = 0; i < n; i++) { exp[i][0] = data[i][0]; exp[i][1] = data[i][1]; }
            same(exp, Layer1Problems.lc2877CreateADataFrameFromList(copy(data)), data);
        }
    }

    // 2878 Get the Size of a DataFrame: row count and column count of a table
    static void p2878() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 10), c = ri(1, 6);
            int[][] g = grid(r, c, -50, 50);
            same(new int[]{r, c}, Layer1Problems.lc2878GetTheSizeOfADataFrame(copy(g)), g);
        }
    }

    // 2879 Display the First Three Rows: at most the first three rows, unchanged
    static void p2879() {
        for (int t = 0; t < 300; t++) {
            int r = t < 4 ? t + 1 : ri(1, 10), c = ri(1, 5);
            int[][] g = grid(r, c, -100, 100);
            int keep = r < 3 ? r : 3;
            int[][] exp = new int[keep][];
            for (int i = 0; i < keep; i++) exp[i] = g[i].clone();
            same(exp, Layer1Problems.lc2879DisplayTheFirstThreeRows(copy(g)), g);
        }
    }

    // 2885 Rename Columns: the four columns get their fixed new names
    static void p2885() {
        String[] want = {"student_id", "first_name", "last_name", "age_in_years"};
        for (int t = 0; t < 200; t++) {
            String[] h = rsa(4, 1, 6, "abcdefghij_");
            same(want, Layer1Problems.lc2885RenameColumns(copy(h)), h);
        }
    }

    // 2886 Change Data Type: the decimal grade column is cut to a whole number, other columns stay
    static void p2886() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 6), c = ri(2, 4), gc = ri(0, c - 1);
            double[][] g = new double[r][c];
            int[][] exp = new int[r][c];
            for (int i = 0; i < r; i++)
                for (int j = 0; j < c; j++) {
                    if (j == gc) {
                        int whole = ri(0, 100), tenths = ri(0, 9);
                        g[i][j] = whole + tenths / 10.0;
                        exp[i][j] = whole;
                    } else { int v = ri(1, 500); g[i][j] = v; exp[i][j] = v; }
                }
            double[][] in = new double[r][];
            for (int i = 0; i < r; i++) in[i] = g[i].clone();
            same(exp, Layer1Problems.lc2886ChangeDataType(in, gc), g, gc);
        }
    }

    // 2887 Fill Missing Data: missing cells of the quantity column become zero
    static void p2887() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 6), c = ri(2, 4), col = ri(0, c - 1);
            Integer[][] g = new Integer[r][c];
            int[][] exp = new int[r][c];
            for (int i = 0; i < r; i++)
                for (int j = 0; j < c; j++) {
                    int v = ri(0, 300);
                    if (j == col && (t % 7 == 0 || rb())) { g[i][j] = null; exp[i][j] = 0; }
                    else { g[i][j] = v; exp[i][j] = v; }
                }
            Integer[][] in = new Integer[r][];
            for (int i = 0; i < r; i++) in[i] = g[i].clone();
            same(exp, Layer1Problems.lc2887FillMissingData(in, col), g, col);
        }
    }

    // 2888 Reshape Data: Concatenate: rows of the first table, then rows of the second
    static void p2888() {
        for (int t = 0; t < 300; t++) {
            int c = ri(1, 4), ra = ri(0, 4), rb2 = ra == 0 ? ri(1, 4) : ri(0, 4);
            int[][] a = grid(ra, c, -9, 99), b = grid(rb2, c, -9, 99);
            List<int[]> rows = new ArrayList<>();
            for (int[] x : a) rows.add(x.clone());
            for (int[] x : b) rows.add(x.clone());
            same(rows.toArray(new int[0][]), Layer1Problems.lc2888ReshapeDataConcatenate(copy(a), copy(b)), a, b);
        }
    }

    // 2980 Check if Bitwise OR Has Trailing Zeros: try every subset of two or more and test the OR's lowest bit
    static void p2980() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(2, 8, 1, 100);
            int n = a.length;
            boolean exp = false;
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) < 2) continue;
                int or = 0;
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) or |= a[i];
                if ((or & 1) == 0) exp = true;
            }
            same(exp, Layer1Problems.lc2980CheckIfBitwiseOrHasTrailingZeros(copy(a)), a);
        }
    }

    // 3274 Check if Two Chessboard Squares Have the Same Color: paint the board by walking it and compare
    static void p3274() {
        boolean[][] dark = new boolean[8][8];
        for (int f = 0; f < 8; f++) for (int r = 0; r < 8; r++) dark[f][r] = (f == 0 && r == 0) || (r > 0 ? !dark[f][r - 1] : !dark[f - 1][r]);
        for (int fa = 0; fa < 8; fa++) for (int ra = 0; ra < 8; ra++) for (int fb = 0; fb < 8; fb++) for (int rb3 = 0; rb3 < 8; rb3++) {
            String a = "" + (char) ('a' + fa) + (char) ('1' + ra), b = "" + (char) ('a' + fb) + (char) ('1' + rb3);
            same(dark[fa][ra] == dark[fb][rb3], Layer1Problems.lc3274CheckIfTwoChessboardSquaresHaveTheSameColor(a, b), a, b);
        }
    }

    // 3648 Minimum Sensors to Cover Grid: exact search on tiny grids, and greedy sweeps per axis on larger ones
    static int greedy3648(int len, int k) { int cnt = 0, covered = 0; while (covered < len) { cnt++; covered += 2 * k + 1; } return cnt; }
    static int exact3648(int n, int m, int k) {
        int cells = n * m, best = Integer.MAX_VALUE;
        long[] cover = new long[cells];
        for (int p = 0; p < cells; p++) for (int q = 0; q < cells; q++)
            if (Math.abs(p / m - q / m) <= k && Math.abs(p % m - q % m) <= k) cover[p] |= 1L << q;
        long full = (1L << cells) - 1;
        for (int mask = 1; mask < (1 << cells); mask++) {
            int bc = Integer.bitCount(mask);
            if (bc >= best) continue;
            long got = 0;
            for (int p = 0; p < cells; p++) if ((mask >> p & 1) == 1) got |= cover[p];
            if (got == full) best = bc;
        }
        return best;
    }
    static void p3648() {
        for (int t = 0; t < 60; t++) {
            int n = ri(1, 4), m = ri(1, 4), k = ri(0, 2);
            same((long) exact3648(n, m, k), Layer1Problems.lc3648MinimumSensorsToCoverGrid(n, m, k), n, m, k);
        }
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 1000), m = ri(1, 1000), k = ri(0, 1000);
            same((long) greedy3648(n, k) * greedy3648(m, k), Layer1Problems.lc3648MinimumSensorsToCoverGrid(n, m, k), n, m, k);
        }
    }

    // 342 Power of Four: compare with the list of all powers of four that fit in an int
    static void p342() {
        Set<Integer> pw = new HashSet<>();
        for (long v = 1; v <= Integer.MAX_VALUE; v *= 4) pw.add((int) v);
        List<Integer> cases = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 8, 16, 64, -4, -1, -16, Integer.MIN_VALUE, Integer.MAX_VALUE, 1 << 30, 1 << 31, 1 << 29));
        for (int v : pw) { cases.add(v); cases.add(v + 1); cases.add(v - 1); cases.add(v * 2); cases.add(-v); }
        for (int t = 0; t < 200; t++) cases.add(rnd.nextInt());
        for (int t = 0; t < 100; t++) cases.add(ri(-100, 300));
        for (int x : cases) same(pw.contains(x), Layer1Problems.lc342PowerOfFour(x), x);
    }

    // 478 Generate Random Point in a Circle: every point lies in the circle, and the points spread evenly over it
    static void p478() {
        for (int t = 0; t < 300; t++) {
            double r = rd(0.01, 100), xc = rd(-100, 100), yc = rd(-100, 100);
            double[] p = Layer1Problems.lc478GenerateRandomPointInACircle(r, xc, yc, rnd::nextDouble);
            double dx = p[0] - xc, dy = p[1] - yc;
            check(p.length == 2 && dx * dx + dy * dy <= r * r * (1 + 1e-9), "outside", r, xc, yc, p);
        }
        int N = 20000, inner = 0, q1 = 0, right = 0;
        double sx = 0, sy = 0;
        for (int t = 0; t < N; t++) {
            double[] p = Layer1Problems.lc478GenerateRandomPointInACircle(2, 5, -1, rnd::nextDouble);
            double dx = p[0] - 5, dy = p[1] + 1;
            if (dx * dx + dy * dy <= 1) inner++;
            if (dx > 0 && dy > 0) q1++;
            if (dx > 0) right++;
            sx += dx; sy += dy;
        }
        check(Math.abs(inner / (double) N - 0.25) < 0.02, "inner half radius share", inner);
        check(Math.abs(q1 / (double) N - 0.25) < 0.02, "first quarter share", q1);
        check(Math.abs(right / (double) N - 0.5) < 0.02, "right half share", right);
        check(Math.abs(sx / N) < 0.05 && Math.abs(sy / N) < 0.05, "mean off centre", sx / N, sy / N);
    }

    // 500 Keyboard Row: keep the words whose letters all sit in one row, checked row by row
    static void p500() {
        String[] rows = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        String letters = "qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM";
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            String[] w = new String[n];
            for (int i = 0; i < n; i++) {
                if (rb()) { String row = rows[ri(0, 2)]; w[i] = rs(1, 6, row + row.toUpperCase()); }
                else w[i] = rs(1, 6, letters);
            }
            List<String> exp = new ArrayList<>();
            for (String s : w) {
                boolean ok = false;
                for (String row : rows) {
                    boolean all = true;
                    for (char ch : s.toLowerCase().toCharArray()) if (row.indexOf(ch) < 0) all = false;
                    if (all) ok = true;
                }
                if (ok) exp.add(s);
            }
            same(exp, Layer1Problems.lc500KeyboardRow(copy(w)), w);
        }
    }

    // 504 Base 7: repeated division by 7 with the sign put in front
    static void p504() {
        List<Integer> cases = new ArrayList<>(Arrays.asList(0, 1, -1, 6, 7, -7, 48, 49, -49, 10000000, -10000000, 100, -7));
        for (int t = 0; t < 300; t++) cases.add(ri(-10000000, 10000000));
        for (int t = 0; t < 100; t++) cases.add(ri(-400, 400));
        for (int x : cases) {
            String exp;
            if (x == 0) exp = "0";
            else {
                StringBuilder sb = new StringBuilder();
                int v = Math.abs(x);
                while (v > 0) { sb.append((char) ('0' + v % 7)); v /= 7; }
                if (x < 0) sb.append('-');
                exp = sb.reverse().toString();
            }
            same(exp, Layer1Problems.lc504Base7(x), x);
        }
    }

    // 665 Non-decreasing Array: try changing each position to every useful value (or nothing) and test the order
    static boolean nondec665(int[] a) { for (int i = 1; i < a.length; i++) if (a[i] < a[i - 1]) return false; return true; }
    static void p665() {
        for (int t = 0; t < 400; t++) {
            int[] a = t < 5 ? ia(1, 1, -5, 5) : ia(1, 8, -5, 5);
            boolean exp = nondec665(a);
            for (int i = 0; i < a.length && !exp; i++) {
                int[] b = a.clone();
                for (int v = -6; v <= 6 && !exp; v++) { b[i] = v; if (nondec665(b)) exp = true; }
            }
            same(exp, Layer1Problems.lc665NonDecreasingArray(copy(a)), a);
        }
    }

    // 738 Monotone Increasing Digits: list every number whose digits never drop, then pick the largest not above n
    static void build738(long v, int last, List<Long> out) {
        if (v > 1000000000L) return;
        out.add(v);
        for (int d = Math.max(last, v == 0 ? 1 : last); d <= 9; d++) build738(v * 10 + d, d, out);
    }
    static void p738() {
        List<Long> mono = new ArrayList<>();
        build738(0, 0, mono);
        Collections.sort(mono);
        List<Integer> cases = new ArrayList<>(Arrays.asList(0, 1, 9, 10, 100, 1000, 332, 1234, 120, 101, 1000000000, 999999999, 989998));
        for (int t = 0; t < 300; t++) cases.add(ri(0, 100000));
        for (int t = 0; t < 200; t++) cases.add(ri(0, 1000000000));
        for (int t = 0; t < 100; t++) {
            int len = ri(1, 9);
            StringBuilder sb = new StringBuilder();
            sb.append((char) ('1' + ri(0, 8)));
            for (int i = 1; i < len; i++) sb.append(rb() ? sb.charAt(i - 1) : (char) ('0' + ri(0, 9)));
            cases.add(Integer.parseInt(sb.toString()));
        }
        for (int n : cases) {
            int lo = 0, hi = mono.size() - 1;                     // last listed value not above n
            while (lo < hi) { int mid = (lo + hi + 1) >>> 1; if (mono.get(mid) <= n) lo = mid; else hi = mid - 1; }
            long exp = mono.get(lo);
            same(exp, Layer1Problems.lc738MonotoneIncreasingDigits(n), n);
        }
    }

    // 788 Rotated Digits: turn each number's digits by a table and compare with the original
    static void p788() {
        int[] rot = {0, 1, 5, -1, -1, 2, 9, -1, 8, 6};
        int[] good = new int[10001];
        for (int x = 1; x <= 10000; x++) {
            String s = Integer.toString(x);
            StringBuilder r = new StringBuilder();
            boolean ok = true;
            for (char ch : s.toCharArray()) { int d = rot[ch - '0']; if (d < 0) { ok = false; break; } r.append((char) ('0' + d)); }
            good[x] = good[x - 1] + (ok && !r.toString().equals(s) ? 1 : 0);
        }
        List<Integer> cases = new ArrayList<>(Arrays.asList(1, 2, 10, 9999, 10000, 857));
        for (int t = 0; t < 40; t++) cases.add(ri(1, 10000));
        for (int t = 0; t < 60; t++) cases.add(ri(1, 300));
        for (int n : cases) same(good[n], Layer1Problems.lc788RotatedDigits(n), n);
    }

    // 955 Delete Columns to Make Sorted II: try every set of kept columns, keep the largest that leaves the words in order
    static void p955() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 6), w = ri(1, 7);
            String alpha = t % 3 == 0 ? "ab" : "abcd";
            String[] s = rsa(n, w, w, alpha);
            int best = w;
            for (int mask = 0; mask < (1 << w); mask++) {
                String[] kept = new String[n];
                for (int i = 0; i < n; i++) {
                    StringBuilder sb = new StringBuilder();
                    for (int c = 0; c < w; c++) if ((mask >> c & 1) == 1) sb.append(s[i].charAt(c));
                    kept[i] = sb.toString();
                }
                boolean ok = true;
                for (int i = 0; i + 1 < n; i++) if (kept[i].compareTo(kept[i + 1]) > 0) ok = false;
                if (ok) best = Math.min(best, w - Integer.bitCount(mask));
            }
            same(best, Layer1Problems.lc955DeleteColumnsToMakeSortedII(copy(s)), s);
        }
    }

    // 1017 Convert to Base -2: search every 0/1 string by length and keep the shortest that reads back to n
    static void p1017() {
        Map<Long, String> table = new HashMap<>();
        table.put(0L, "0");
        for (int len = 1; len <= 15; len++)
            for (int mask = 1 << (len - 1); mask < (1 << len); mask++) {
                long v = 0, w = 1;
                for (int i = 0; i < len; i++) { if ((mask >> i & 1) == 1) v += w; w *= -2; }
                if (!table.containsKey(v)) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = len - 1; i >= 0; i--) sb.append((mask >> i & 1) == 1 ? '1' : '0');
                    table.put(v, sb.toString());
                }
            }
        List<Integer> cases = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 1000, 10000));
        for (int t = 0; t < 300; t++) cases.add(ri(0, 10000));
        for (int n : cases) same(table.get((long) n), Layer1Problems.lc1017ConvertToBase2(n), n);
        for (int n : new int[]{1000000000, 999999999, 123456789}) {
            String got = Layer1Problems.lc1017ConvertToBase2(n);
            long v = 0, w = 1;
            for (int i = got.length() - 1; i >= 0; i--) { if (got.charAt(i) == '1') v += w; w *= -2; }
            check(v == n && got.charAt(0) == '1' && got.matches("[01]+"), n, got);
        }
    }

    // 1089 Duplicate Zeros: build the stretched list in a new array and cut it to the old length
    static void p1089() {
        for (int t = 0; t < 400; t++) {
            int[] a = t < 3 ? ia(1, 1, 0, 1) : ia(1, 10, 0, 3);
            if (t % 10 == 0) Arrays.fill(a, 0);
            List<Integer> b = new ArrayList<>();
            for (int v : a) { b.add(v); if (v == 0) b.add(0); }
            int[] exp = new int[a.length];
            for (int i = 0; i < a.length; i++) exp[i] = b.get(i);
            int[] in = copy(a);
            int[] got = Layer1Problems.lc1089DuplicateZeros(in);
            same(exp, got, a);
            same(exp, in, "in place", a);
        }
    }

    // 1319 Number of Operations to Make Network Connected: count components by graph search, -1 with too few cables
    static void p1319() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9);
            List<int[]> all = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) all.add(new int[]{i, j});
            Collections.shuffle(all, rnd);
            int m = ri(Math.min(1, all.size()), all.size());
            if (all.isEmpty()) m = 0;
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) e[i] = rb() ? all.get(i).clone() : new int[]{all.get(i)[1], all.get(i)[0]};
            int exp;
            if (m < n - 1) exp = -1;
            else {
                boolean[] vis = new boolean[n];
                int comps = 0;
                for (int s = 0; s < n; s++) {
                    if (vis[s]) continue;
                    comps++;
                    Deque<Integer> st = new ArrayDeque<>(); st.push(s); vis[s] = true;
                    while (!st.isEmpty()) {
                        int u = st.pop();
                        for (int[] x : e) {
                            int v = x[0] == u ? x[1] : x[1] == u ? x[0] : -1;
                            if (v >= 0 && !vis[v]) { vis[v] = true; st.push(v); }
                        }
                    }
                }
                exp = comps - 1;
            }
            same(exp, Layer1Problems.lc1319NumberOfOperationsToMakeNetworkConnected(n, copy(e)), n, e);
        }
    }

    // 1780 Check if Number is a Sum of Powers of Three: list every sum of different powers of three and look n up
    static void p1780() {
        Set<Integer> sums = new HashSet<>();
        int[] pw = new int[15];
        pw[0] = 1;
        for (int i = 1; i < 15; i++) pw[i] = pw[i - 1] * 3;
        for (int mask = 0; mask < (1 << 15); mask++) { long s = 0; for (int i = 0; i < 15; i++) if ((mask >> i & 1) == 1) s += pw[i]; if (s <= 10000000) sums.add((int) s); }
        List<Integer> cases = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 12, 91, 21, 10000000, 9999999, 4782969));
        for (int t = 0; t < 200; t++) cases.add(ri(1, 2000));
        for (int t = 0; t < 200; t++) cases.add(ri(1, 10000000));
        Integer[] sl = sums.toArray(new Integer[0]);
        for (int t = 0; t < 100; t++) { int v = sl[ri(0, sl.length - 1)]; if (v >= 1) cases.add(v); }
        for (int n : cases) same(sums.contains(n), Layer1Problems.lc1780CheckIfNumberIsASumOfPowersOfThree(n), n);
    }

    // 1909 Remove One Element to Make the Array Strictly Increasing: remove each item in turn and test
    static void p1909() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(2, 8, 1, 8);
            boolean exp = false;
            for (int skip = 0; skip < a.length; skip++) {
                boolean ok = true;
                int prev = Integer.MIN_VALUE;
                for (int i = 0; i < a.length; i++) { if (i == skip) continue; if (a[i] <= prev) ok = false; prev = a[i]; }
                if (ok) exp = true;
            }
            same(exp, Layer1Problems.lc1909RemoveOneElementToMakeTheArrayStrictlyIncreasing(copy(a)), a);
        }
    }

    // 1920 Build Array from Permutation: read nums[nums[i]] for each i
    static void p1920() {
        for (int t = 0; t < 300; t++) {
            int[] a = perm(ri(1, 12));
            int[] exp = new int[a.length];
            for (int i = 0; i < a.length; i++) exp[i] = a[a[i]];
            same(exp, Layer1Problems.lc1920BuildArrayFromPermutation(copy(a)), a);
        }
    }

    // 2076 Process Restricted Friend Requests: keep a group label per person, merge a copy, and look for a broken rule
    static void p2076() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 8);
            int[][] res = new int[ri(0, 5)][];
            for (int i = 0; i < res.length; i++) { int x = ri(0, n - 1), y = ri(0, n - 1); while (y == x) y = ri(0, n - 1); res[i] = new int[]{x, y}; }
            int[][] req = new int[ri(1, 10)][];
            for (int i = 0; i < req.length; i++) { int x = ri(0, n - 1), y = ri(0, n - 1); while (y == x) y = ri(0, n - 1); req[i] = new int[]{x, y}; }
            int[] label = new int[n];
            for (int i = 0; i < n; i++) label[i] = i;
            boolean[] exp = new boolean[req.length];
            for (int k = 0; k < req.length; k++) {
                int[] next = label.clone();
                int from = label[req[k][1]], to = label[req[k][0]];
                for (int i = 0; i < n; i++) if (next[i] == from) next[i] = to;
                boolean ok = true;
                for (int[] r : res) if (next[r[0]] == next[r[1]]) ok = false;
                if (ok) label = next;
                exp[k] = ok;
            }
            same(exp, Layer1Problems.lc2076ProcessRestrictedFriendRequests(n, copy(res), copy(req)), n, res, req);
        }
    }

    // 2092 Find All People With Secret: walk the moments in time order and spread the secret inside each moment until it stops
    static void p2092() {
        for (int t = 0; t < 400; t++) {
            int n = ri(2, 8);
            int[][] m = new int[ri(1, 10)][];
            for (int i = 0; i < m.length; i++) { int x = ri(0, n - 1), y = ri(0, n - 1); while (y == x) y = ri(0, n - 1); m[i] = new int[]{x, y, ri(1, 4)}; }
            int first = ri(1, n - 1);
            boolean[] know = new boolean[n];
            know[0] = true; know[first] = true;
            for (int time = 1; time <= 4; time++) {
                boolean changed = true;
                while (changed) {
                    changed = false;
                    for (int[] x : m) if (x[2] == time && know[x[0]] != know[x[1]]) { know[x[0]] = true; know[x[1]] = true; changed = true; }
                }
            }
            List<Integer> exp = new ArrayList<>();
            for (int p = 0; p < n; p++) if (know[p]) exp.add(p);
            same(exp, sorted(Layer1Problems.lc2092FindAllPeopleWithSecret(n, copy(m), first)), n, m, first);
        }
    }

    // 2109 Adding Spaces to a String: put a space before each chosen position while copying the letters
    static void p2109() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 10, "abcXYZ");
            int k = ri(0, s.length());
            int[] sp = distinct(k, 0, s.length() - 1);
            Arrays.sort(sp);
            Set<Integer> at = new HashSet<>(list(sp));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < s.length(); i++) { if (at.contains(i)) sb.append(' '); sb.append(s.charAt(i)); }
            same(sb.toString(), Layer1Problems.lc2109AddingSpacesToAString(s, copy(sp)), s, sp);
        }
    }

    // 2208 Minimum Operations to Halve Array Sum: try every count of halvings per item, with exact whole-number sums
    static int best2208;
    static void search2208(int[] a, int i, int used, long cut, long need, int n) {
        if (used >= best2208) return;
        if (cut >= need) { best2208 = used; return; }
        if (i == a.length) return;
        for (int c = 0; c <= n; c++) search2208(a, i + 1, used + c, cut + (long) a[i] * ((1L << n) - (1L << (n - c))), need, n);
    }
    static void p2208() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 5, 1, t % 4 == 0 ? 3 : 1000);
            int n = a.length;
            long total = 0;
            for (int v : a) total += v;
            best2208 = Integer.MAX_VALUE;
            search2208(a, 0, 0, 0, total << (n - 1), n);
            same(best2208, Layer1Problems.lc2208MinimumOperationsToHalveArraySum(copy(a)), a);
        }
    }

    // 2309 Greatest English Letter in Upper and Lower Case: test letters from Z down for both cases
    static void p2309() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 12, t % 2 == 0 ? "abcxyzABCXYZ" : "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
            String exp = "";
            for (char c = 'Z'; c >= 'A'; c--) if (s.indexOf(c) >= 0 && s.indexOf(Character.toLowerCase(c)) >= 0) { exp = String.valueOf(c); break; }
            same(exp, Layer1Problems.lc2309GreatestEnglishLetterInUpperAndLowerCase(s), s);
        }
    }

    // 2319 Check if Matrix Is X-Matrix: look at every cell against the two diagonals
    static void p2319() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 6);
            int[][] g = new int[n][n];
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
                boolean d = r == c || r + c == n - 1;
                g[r][c] = d ? ri(1, 9) : 0;
                if (ri(0, 3 * n * n) == 0) g[r][c] = ri(0, 3);
            }
            boolean exp = true;
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
                boolean d = r == c || r + c == n - 1;
                if (d && g[r][c] == 0) exp = false;
                if (!d && g[r][c] != 0) exp = false;
            }
            same(exp, Layer1Problems.lc2319CheckIfMatrixIsXMatrix(copy(g)), g);
        }
    }

    // 2351 First Letter to Appear Twice: for each end position, look back for an earlier copy
    static void p2351() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 10, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            int c = ri(0, s.length() - 1);
            s = s + s.charAt(c);
            char exp = 0;
            outer:
            for (int j = 0; j < s.length(); j++) for (int i = 0; i < j; i++) if (s.charAt(i) == s.charAt(j)) { exp = s.charAt(j); break outer; }
            same(exp, Layer1Problems.lc2351FirstLetterToAppearTwice(s), s);
        }
    }

    // 2357 Make Array Zero by Subtracting Equal Amounts: simulate the moves
    static void p2357() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, 10, 0, t % 3 == 0 ? 3 : 100);
            int[] b = a.clone();
            int moves = 0;
            while (true) {
                int mn = Integer.MAX_VALUE;
                for (int v : b) if (v > 0) mn = Math.min(mn, v);
                if (mn == Integer.MAX_VALUE) break;
                for (int i = 0; i < b.length; i++) if (b[i] > 0) b[i] -= mn;
                moves++;
            }
            same(moves, Layer1Problems.lc2357MakeArrayZeroBySubtractingEqualAmounts(copy(a)), a);
        }
    }

    // 2396 Strictly Palindromic Number: write n in every base and test each for a palindrome
    static void p2396() {
        for (int n = 4; n <= 300; n++) {
            boolean exp = true;
            for (int b = 2; b <= n - 2; b++) {
                List<Integer> d = new ArrayList<>();
                for (int v = n; v > 0; v /= b) d.add(v % b);
                for (int i = 0; i < d.size(); i++) if (!d.get(i).equals(d.get(d.size() - 1 - i))) exp = false;
            }
            same(exp, Layer1Problems.lc2396StrictlyPalindromicNumber(n), n);
        }
        for (int n : new int[]{100000, 99999, 65536}) same(false, Layer1Problems.lc2396StrictlyPalindromicNumber(n), n);
    }

    // 2399 Check Distances Between Same Letters: find both copies of each letter and compare the gap
    static void p2399() {
        for (int t = 0; t < 400; t++) {
            int k = ri(1, 6);
            int[] letters = distinct(k, 0, t % 2 == 0 ? 5 : 25);
            List<Integer> slots = new ArrayList<>();
            for (int v : letters) { slots.add(v); slots.add(v); }
            Collections.shuffle(slots, rnd);
            StringBuilder sb = new StringBuilder();
            for (int v : slots) sb.append((char) ('a' + v));
            String s = sb.toString();
            int[] dist = ia(26, 0, 50);
            for (int v : letters) if (rnd.nextInt(4) != 0) dist[v] = s.lastIndexOf('a' + v) - s.indexOf('a' + v) - 1;
            boolean exp = true;
            for (int v : letters) if (s.lastIndexOf('a' + v) - s.indexOf('a' + v) - 1 != dist[v]) exp = false;
            same(exp, Layer1Problems.lc2399CheckDistancesBetweenSameLetters(s, copy(dist)), s, dist);
        }
    }

    // 2482 Difference Between Ones and Zeros in Row and Column: count ones and zeros along each row and column per cell
    static void p2482() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[][] g = grid(m, n, 0, 1);
            int[][] exp = new int[m][n];
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
                int ones = 0, zeros = 0;
                for (int j = 0; j < n; j++) if (g[r][j] == 1) ones++; else zeros++;
                for (int i = 0; i < m; i++) if (g[i][c] == 1) ones++; else zeros++;
                exp[r][c] = ones - zeros;
            }
            same(exp, Layer1Problems.lc2482DifferenceBetweenOnesAndZerosInRowAndColumn(copy(g)), g);
        }
    }

    // 2490 Circular Sentence: compare each word's last letter with the next word's first, wrapping around
    static void p2490() {
        for (int t = 0; t < 400; t++) {
            int k = ri(1, 5);
            String[] w = rsa(k, 1, 4, t % 2 == 0 ? "abAB" : "abcdefgABC");
            String sent = String.join(" ", w);
            boolean exp = true;
            for (int i = 0; i < k; i++) if (w[i].charAt(w[i].length() - 1) != w[(i + 1) % k].charAt(0)) exp = false;
            same(exp, Layer1Problems.lc2490CircularSentence(sent), sent);
        }
    }

    // 2544 Alternating Digit Sum: read the decimal string and add digits with flipping signs
    static void p2544() {
        List<Integer> cases = new ArrayList<>(Arrays.asList(1, 9, 10, 11, 521, 111, 886996, 1000000000, 999999999));
        for (int t = 0; t < 300; t++) cases.add(ri(1, 1000000000));
        for (int t = 0; t < 100; t++) cases.add(ri(1, 1000));
        for (int n : cases) {
            String s = Integer.toString(n);
            int exp = 0;
            for (int i = 0; i < s.length(); i++) exp += (i % 2 == 0 ? 1 : -1) * (s.charAt(i) - '0');
            same(exp, Layer1Problems.lc2544AlternatingDigitSum(n), n);
        }
    }

    // 2558 Take Gifts From the Richest Pile: k times find the biggest pile by a scan and take its whole square root
    static long root2558(long v) { long r = 0; while ((r + 1) * (r + 1) <= v) r++; return r; }
    static void p2558() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, 8, 1, t % 3 == 0 ? 20 : 1000000);
            int k = ri(1, 12);
            long[] b = new long[a.length];
            for (int i = 0; i < a.length; i++) b[i] = a[i];
            for (int s = 0; s < k; s++) {
                int bi = 0;
                for (int i = 1; i < b.length; i++) if (b[i] > b[bi]) bi = i;
                b[bi] = root2558(b[bi]);
            }
            long exp = 0;
            for (long v : b) exp += v;
            same(exp, Layer1Problems.lc2558TakeGiftsFromTheRichestPile(copy(a), k), a, k);
        }
        int[] big = {1000000000, 999999999, 1, 64};
        same(31622L + 177 + 1 + 64, Layer1Problems.lc2558TakeGiftsFromTheRichestPile(copy(big), 3), big, 3);
    }

    // 2672 Number of Adjacent Elements With the Same Color: recount equal coloured neighbours after each query
    static void p2672() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7);
            int[][] q = new int[ri(1, 10)][];
            for (int i = 0; i < q.length; i++) q[i] = new int[]{ri(0, n - 1), ri(1, 3)};
            int[] col = new int[n], exp = new int[q.length];
            for (int i = 0; i < q.length; i++) {
                col[q[i][0]] = q[i][1];
                int c = 0;
                for (int j = 0; j + 1 < n; j++) if (col[j] != 0 && col[j] == col[j + 1]) c++;
                exp[i] = c;
            }
            same(exp, Layer1Problems.lc2672NumberOfAdjacentElementsWithTheSameColor(n, copy(q)), n, q);
        }
    }

    // 2710 Remove Trailing Zeros From a String: chop zeros off the end one by one
    static void p2710() {
        for (int t = 0; t < 400; t++) {
            String num = (char) ('1' + ri(0, 8)) + rs(0, 8, t % 2 == 0 ? "0" + "0123456789" : "01");
            String exp = num;
            while (exp.endsWith("0")) exp = exp.substring(0, exp.length() - 1);
            same(exp, Layer1Problems.lc2710RemoveTrailingZerosFromAString(num), num);
        }
    }

    // 2716 Minimize String Length: run the deletion of a nearest copy until nothing changes, then measure
    static void p2716() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, 10, t % 2 == 0 ? "abc" : "abcdefghij");
            StringBuilder b = new StringBuilder(s);
            boolean changed = true;
            while (changed) {
                changed = false;
                for (int i = 0; i < b.length() && !changed; i++)
                    for (int j = i + 1; j < b.length(); j++) if (b.charAt(j) == b.charAt(i)) { b.deleteCharAt(j); changed = true; break; }
            }
            same(b.length(), Layer1Problems.lc2716MinimizeStringLength(s), s);
        }
    }

    // 2717 Semi-Ordered Permutation: breadth-first search over neighbour swaps until 1 leads and n trails
    static void p2717() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 6);
            int[] a = perm(n);
            for (int i = 0; i < n; i++) a[i]++;
            Map<String, Integer> dist = new HashMap<>();
            Deque<int[]> qu = new ArrayDeque<>();
            dist.put(Arrays.toString(a), 0); qu.add(a.clone());
            int exp = -1;
            while (!qu.isEmpty()) {
                int[] x = qu.poll();
                int d = dist.get(Arrays.toString(x));
                if (x[0] == 1 && x[n - 1] == n) { exp = d; break; }
                for (int i = 0; i + 1 < n; i++) {
                    int[] y = x.clone(); int tmp = y[i]; y[i] = y[i + 1]; y[i + 1] = tmp;
                    String key = Arrays.toString(y);
                    if (!dist.containsKey(key)) { dist.put(key, d + 1); qu.add(y); }
                }
            }
            same(exp, Layer1Problems.lc2717SemiOrderedPermutation(copy(a)), a);
        }
    }

    // 2828 Check if a String Is an Acronym of Words: join the first letters and compare
    static void p2828() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 6), 1, 4, "abc");
            StringBuilder sb = new StringBuilder();
            for (String x : w) sb.append(x.charAt(0));
            String s = rb() ? sb.toString() : rs(1, 7, "abc");
            same(sb.toString().equals(s), Layer1Problems.lc2828CheckIfAStringIsAnAcronymOfWords(new ArrayList<>(Arrays.asList(w)), s), w, s);
        }
    }

    // 2843 Count Symmetric Integers: check every number in the range by its decimal string
    static void p2843() {
        for (int t = 0; t < 300; t++) {
            int lo = ri(1, 10000), hi = ri(lo, Math.min(10000, lo + (t % 25 == 0 ? 10000 : 200)));
            int exp = 0;
            for (int x = lo; x <= hi; x++) {
                String s = Integer.toString(x);
                if (s.length() % 2 != 0) continue;
                int h = s.length() / 2, a = 0, b = 0;
                for (int i = 0; i < h; i++) { a += s.charAt(i) - '0'; b += s.charAt(i + h) - '0'; }
                if (a == b) exp++;
            }
            same(exp, Layer1Problems.lc2843CountSymmetricIntegers(lo, hi), lo, hi);
        }
    }

    // 2869 Minimum Operations to Collect Elements: take from the end and stop once 1..k are all held
    static void p2869() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 10);
            int[] a = ia(n, 1, n);
            int k = ri(1, n);
            for (int v = 1; v <= k; v++) {                        // make sure every number up to k is present
                boolean has = false;
                for (int x : a) if (x == v) has = true;
                if (!has) { int pos; do { pos = ri(0, n - 1); } while (a[pos] <= k && count2869(a, a[pos]) == 1); a[pos] = v; }
            }
            Set<Integer> held = new HashSet<>();
            int exp = 0;
            for (int i = n - 1; i >= 0; i--) {
                exp++;
                if (a[i] <= k) held.add(a[i]);
                if (held.size() == k) break;
            }
            same(exp, Layer1Problems.lc2869MinimumOperationsToCollectElements(list(a), k), a, k);
        }
    }
    static int count2869(int[] a, int v) { int c = 0; for (int x : a) if (x == v) c++; return c; }

    // 2881 Create a New Column: each row gets one more cell holding twice its salary
    static void p2881() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 6), c = ri(1, 4), sc = ri(0, c - 1);
            int[][] g = grid(r, c, 1, 100000);
            int[][] exp = new int[r][c + 1];
            for (int i = 0; i < r; i++) { for (int j = 0; j < c; j++) exp[i][j] = g[i][j]; exp[i][c] = g[i][sc] * 2; }
            same(exp, Layer1Problems.lc2881CreateANewColumn(copy(g), sc), g, sc);
        }
    }

    // 2884 Modify Columns: the salary column is doubled, the rest stays
    static void p2884() {
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 6), c = ri(1, 4), sc = ri(0, c - 1);
            int[][] g = grid(r, c, 1, 100000);
            int[][] exp = copy(g);
            for (int i = 0; i < r; i++) exp[i][sc] *= 2;
            same(exp, Layer1Problems.lc2884ModifyColumns(copy(g), sc), g, sc);
        }
    }

    // 2942 Find Words Containing Character: the places of words where indexOf finds the letter
    static void p2942() {
        for (int t = 0; t < 400; t++) {
            String[] w = rsa(ri(1, 8), 1, 5, t % 2 == 0 ? "abc" : "abcdefghijklmnopqrstuvwxyz");
            char x = (char) ('a' + ri(0, t % 2 == 0 ? 3 : 25));
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < w.length; i++) if (w[i].indexOf(x) >= 0) exp.add(i);
            same(exp, sorted(Layer1Problems.lc2942FindWordsContainingCharacter(copy(w), x)), w, x);
        }
    }

    

    // ---- 48 problems, Layer1Problems.java lines 2215 to 2840
    // 2951 Find the Peaks: a direct scan of inner places against both neighbours
    static void p2951() {
        for (int t = 0; t < 400; t++) {
            int[] m = t < 50 ? ia(ri(3, 6), 1, 2) : ia(ri(3, 100), 1, t % 2 == 0 ? 5 : 100);
            List<Integer> exp = new ArrayList<>();
            for (int i = 1; i + 1 < m.length; i++) if (m[i] > m[i - 1] && m[i] > m[i + 1]) exp.add(i);
            same(exp, Layer1Problems.lc2951FindThePeaks(copy(m)), m);
        }
    }

    // 2956 Find Common Elements Between Two Arrays: count items of each list found anywhere in the other
    static void p2956() {
        for (int t = 0; t < 400; t++) {
            int hi = t % 3 == 0 ? 5 : 100;
            int[] a = ia(ri(1, 100), 1, hi), b = ia(ri(1, 100), 1, hi);
            if (t < 20) { a = ia(1, 1, 3); b = ia(1, 1, 3); }
            int ca = 0, cb = 0;
            for (int x : a) { boolean f = false; for (int y : b) if (x == y) f = true; if (f) ca++; }
            for (int y : b) { boolean f = false; for (int x : a) if (x == y) f = true; if (f) cb++; }
            same(new int[]{ca, cb}, Layer1Problems.lc2956FindCommonElementsBetweenTwoArrays(copy(a), copy(b)), a, b);
        }
    }

    // 3066 Minimum Operations to Exceed Threshold Value II: simulate on a sorted list; inputs where it cannot finish are skipped
    static Integer ref3066(int[] nums, long k) {
        List<Long> l = new ArrayList<>();
        for (int x : nums) l.add((long) x);
        int ops = 0;
        while (true) {
            Collections.sort(l);
            if (l.get(0) >= k) return ops;
            if (l.size() < 2) return null;
            long x = l.remove(0), y = l.remove(0);
            l.add(2 * x + y);
            ops++;
        }
    }
    static void p3066() {
        int done = 0;
        for (int t = 0; done < 400 && t < 5000; t++) {
            int[] nums; int k;
            if (t % 3 == 0) { nums = ia(ri(2, 12), 1, 1_000_000_000); k = ri(1, 1_000_000_000); }
            else if (t % 3 == 1) { nums = ia(ri(2, 12), 1, 20); k = ri(1, 60); }
            else { nums = ia(ri(2, 8), 1, 3); k = ri(1, 1_000_000_000); }
            Integer exp = ref3066(nums, k);
            if (exp == null) continue;
            done++;
            same(exp, Layer1Problems.lc3066MinimumOperationsToExceedThresholdValueII(copy(nums), k), nums, k);
        }
    }

    // 3120 Count the Number of Special Characters I: for each letter look for its small and capital forms
    static void p3120() {
        for (int t = 0; t < 400; t++) {
            String w = rs(ri(1, 50), t % 2 == 0 ? "abcABCdD" : "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
            int exp = 0;
            for (char c = 'a'; c <= 'z'; c++) if (w.indexOf(c) >= 0 && w.indexOf(Character.toUpperCase(c)) >= 0) exp++;
            same(exp, Layer1Problems.lc3120CountTheNumberOfSpecialCharactersI(w), w);
        }
    }

    // 3142 Check if Grid Satisfies Conditions: check every cell against the one below and the one to its right
    static void p3142() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 10), n = ri(1, 10);
            int[][] g;
            if (t % 2 == 0) {                                   // build a grid that holds, then maybe break one cell
                int[] row = new int[n];
                for (int c = 0; c < n; c++) { row[c] = ri(0, 9); while (c > 0 && row[c] == row[c - 1]) row[c] = ri(0, 9); }
                g = new int[m][];
                for (int r = 0; r < m; r++) g[r] = row.clone();
                if (rb()) g[ri(0, m - 1)][ri(0, n - 1)] = ri(0, 9);
            } else g = grid(m, n, 0, ri(0, 9));
            boolean exp = true;
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
                if (r + 1 < m && g[r][c] != g[r + 1][c]) exp = false;
                if (c + 1 < n && g[r][c] == g[r][c + 1]) exp = false;
            }
            same(exp, Layer1Problems.lc3142CheckIfGridSatisfiesConditions(copy(g)), g);
        }
    }

    // 3159 Find Occurrences of an Element in an Array: walk the list counting appearances of x for each query
    static void p3159() {
        for (int t = 0; t < 400; t++) {
            int[] nums = ia(ri(1, 30), 1, ri(1, 5));
            int[] qs = ia(ri(1, 30), 1, ri(1, 35));
            int x = ri(1, 6);
            int[] exp = new int[qs.length];
            for (int q = 0; q < qs.length; q++) {
                exp[q] = -1; int seen = 0;
                for (int i = 0; i < nums.length; i++) if (nums[i] == x && ++seen == qs[q]) { exp[q] = i; break; }
            }
            same(exp, Layer1Problems.lc3159FindOccurrencesOfAnElementInAnArray(copy(nums), copy(qs), x), nums, qs, x);
        }
    }

    // 3210 Find the Encrypted String: move k steps round the string one step at a time
    static void p3210() {
        for (int t = 0; t < 400; t++) {
            String s = rs(ri(1, 100), t % 2 == 0 ? "ab" : "abcdefghijklmnopqrstuvwxyz");
            int k = t % 3 == 0 ? ri(1, 10000) : ri(1, 250);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < s.length(); i++) { int j = i; for (int step = 0; step < k; step++) j = (j + 1) % s.length(); sb.append(s.charAt(j)); }
            same(sb.toString(), Layer1Problems.lc3210FindTheEncryptedString(s, k), s, k);
        }
    }

    // 3222 Find the Winning Player in Coin Game: play the forced game turn by turn
    static void p3222() {
        for (int x = 1; x <= 100; x++) for (int y = 1; y <= 100; y += (x % 7 == 0 ? 1 : 3)) {
            int a = x, b = y; boolean alice = true; String exp;
            while (true) {
                if (a < 1 || b < 4) { exp = alice ? "Bob" : "Alice"; break; }
                a -= 1; b -= 4; alice = !alice;
            }
            same(exp, Layer1Problems.lc3222FindTheWinningPlayerInCoinGame(x, y), x, y);
        }
    }

    // 3242 Design Neighbor Sum Service: find the value by search, then add the side or corner neighbours
    static void p3242() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 10);
            int[] p = perm(n * n);
            int[][] g = new int[n][n];
            for (int i = 0; i < n * n; i++) g[i / n][i % n] = p[i];
            String[] ops = new String[ri(1, 30)];
            int[] exp = new int[ops.length];
            for (int q = 0; q < ops.length; q++) {
                boolean adj = rb(); int v = ri(0, n * n - 1);
                ops[q] = (adj ? "adjacent " : "diagonal ") + v;
                int r0 = -1, c0 = -1;
                for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (g[r][c] == v) { r0 = r; c0 = c; }
                int s = 0;
                for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    boolean side = dr == 0 || dc == 0;
                    if (side != adj) continue;
                    int r = r0 + dr, c = c0 + dc;
                    if (r >= 0 && r < n && c >= 0 && c < n) s += g[r][c];
                }
                exp[q] = s;
            }
            same(exp, Layer1Problems.lc3242DesignNeighborSumService(copy(g), copy(ops)), g, ops);
        }
    }

    // 3285 Find Indices of Stable Mountains: list places after a mountain above the threshold
    static void p3285() {
        for (int t = 0; t < 400; t++) {
            int[] h = ia(ri(2, 100), 1, t % 2 == 0 ? 6 : 100);
            int th = ri(1, t % 2 == 0 ? 6 : 100);
            List<Integer> exp = new ArrayList<>();
            for (int i = 1; i < h.length; i++) if (h[i - 1] > th) exp.add(i);
            same(exp, Layer1Problems.lc3285FindIndicesOfStableMountains(copy(h), th), h, th);
        }
    }

    // 3315 Construct the Minimum Bitwise Array II: try every x for small primes; for big ones every x = p - 2^t (all solutions have that form)
    static boolean prime3315(int p) { if (p < 2) return false; for (long d = 2; d * d <= p; d++) if (p % d == 0) return false; return true; }
    static int ref3315(int p) {
        if (p <= 5000) { for (int x = 0; x <= p; x++) if ((x | (x + 1)) == p) return x; return -1; }
        long best = -1;
        for (int t = 0; t < 31; t++) { long x = (long) p - (1L << t); if (x >= 0 && (x | (x + 1)) == p && (best < 0 || x < best)) best = x; }
        return (int) best;
    }
    static void p3315() {
        for (int t = 0; t < 200; t++) {
            List<Integer> nums = new ArrayList<>();
            int len = ri(1, 8);
            while (nums.size() < len) { int p = t % 2 == 0 ? ri(2, 5000) : ri(2, 1_000_000_000); if (prime3315(p)) nums.add(p); }
            if (t == 0) { nums.clear(); nums.add(2); nums.add(3); }
            int[] exp = new int[nums.size()];
            for (int i = 0; i < exp.length; i++) exp[i] = ref3315(nums.get(i));
            same(exp, Layer1Problems.lc3315ConstructTheMinimumBitwiseArrayII(new ArrayList<>(nums)), nums);
        }
    }

    // 3392 Count Subarrays of Length Three With a Condition: compare the outer sum with half the middle as a double
    static void p3392() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 2 == 0 ? ia(ri(3, 100), -100, 100) : ia(ri(3, 30), -4, 4);
            int exp = 0;
            for (int i = 0; i + 2 < a.length; i++) if ((double) (a[i] + a[i + 2]) == a[i + 1] / 2.0) exp++;
            same(exp, Layer1Problems.lc3392CountSubarraysOfLengthThreeWithACondition(copy(a)), a);
        }
    }

    // 3513 Number of Unique XOR Triplets I: all xors of three items with repeats allowed, as a set
    static void p3513() {
        for (int t = 0; t < 300; t++) {
            int n = t < 20 ? t + 1 : ri(1, 200);
            int[] a = perm(n); for (int i = 0; i < n; i++) a[i]++;
            boolean[] two = new boolean[1024], three = new boolean[1024];
            for (int i = 0; i < n; i++) for (int j = i; j < n; j++) two[a[i] ^ a[j]] = true;
            for (int v = 0; v < 1024; v++) if (two[v]) for (int k = 0; k < n; k++) three[v ^ a[k]] = true;
            int exp = 0; for (boolean b : three) if (b) exp++;
            same(exp, Layer1Problems.lc3513NumberOfUniqueXorTripletsI(copy(a)), n);
        }
    }

    // 3602 Hexadecimal and Hexatrigesimal Conversion: Java's own radix printing of n squared and n cubed
    static void p3602() {
        for (int n = 1; n <= 1000; n += (n < 60 ? 1 : 7)) {
            long sq = (long) n * n, cu = sq * n;
            String exp = Long.toString(sq, 16).toUpperCase() + Long.toString(cu, 36).toUpperCase();
            same(exp, Layer1Problems.lc3602HexadecimalAndHexatrigesimalConversion(n), n);
        }
        same(Long.toString(1000000L, 16).toUpperCase() + Long.toString(1000000000L, 36).toUpperCase(),
             Layer1Problems.lc3602HexadecimalAndHexatrigesimalConversion(1000), 1000);
    }

    // 3637 Trionic Array I: try every pair of turning points p < q and check the three strict runs
    static void p3637() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 12);
            int[] a = t % 2 == 0 ? ia(n, -3, 3) : ia(n, -1000, 1000);
            if (t % 4 == 1 && n >= 4) {                                    // build a rise, a fall and a rise, then maybe nudge one item
                int p = ri(1, n - 3), q = ri(p + 1, n - 2), v = ri(-100, 100);
                for (int i = 0; i < n; i++) { a[i] = v; v += (i < p || i >= q) ? ri(1, 5) : -ri(1, 5); }
                if (rb()) a[ri(0, n - 1)] += ri(-3, 3);
            }
            boolean exp = false;
            for (int p = 1; p < n; p++) for (int q = p + 1; q < n - 1; q++) {
                boolean ok = true;
                for (int i = 1; i <= p; i++) if (a[i] <= a[i - 1]) ok = false;
                for (int i = p + 1; i <= q; i++) if (a[i] >= a[i - 1]) ok = false;
                for (int i = q + 1; i < n; i++) if (a[i] <= a[i - 1]) ok = false;
                if (ok) exp = true;
            }
            same(exp, Layer1Problems.lc3637TrionicArrayI(copy(a)), a);
        }
    }

    // 3678 Smallest Absent Positive Greater Than Average: count up from 1, comparing x * n with the sum exactly
    static void p3678() {
        for (int t = 0; t < 400; t++) {
            int[] a = t % 3 == 0 ? ia(ri(1, 100), -100, 100) : t % 3 == 1 ? ia(ri(1, 10), -5, 8) : ia(ri(1, 100), 90, 100);
            long sum = 0; for (int x : a) sum += x;
            int exp = 1;
            while (true) {
                boolean in = false; for (int x : a) if (x == exp) in = true;
                if ((long) exp * a.length > sum && !in) break;
                exp++;
            }
            same(exp, Layer1Problems.lc3678SmallestAbsentPositiveGreaterThanAverage(copy(a)), a);
        }
    }

    // 36 Valid Sudoku: compare every pair of filled cells that share a row, a column or a box
    static void p36() {
        for (int t = 0; t < 400; t++) {
            char[][] b = new char[9][9];
            if (t % 2 == 0) {                                    // a solved board with blanks, sometimes with one cell overwritten
                int[] d = perm(9);
                double keep = rd(0.05, 1.0);
                for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) {
                    int v = d[(3 * (r % 3) + r / 3 + c) % 9] + 1;
                    b[r][c] = rnd.nextDouble() < keep ? (char) ('0' + v) : '.';
                }
                if (rb()) b[ri(0, 8)][ri(0, 8)] = (char) ('0' + ri(1, 9));
            } else {
                double fill = rd(0.0, 0.25);
                for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) b[r][c] = rnd.nextDouble() < fill ? (char) ('0' + ri(1, 9)) : '.';
            }
            boolean exp = true;
            for (int i = 0; i < 81; i++) for (int j = i + 1; j < 81; j++) {
                int r1 = i / 9, c1 = i % 9, r2 = j / 9, c2 = j % 9;
                if (b[r1][c1] == '.' || b[r1][c1] != b[r2][c2]) continue;
                if (r1 == r2 || c1 == c2 || (r1 / 3 == r2 / 3 && c1 / 3 == c2 / 3)) exp = false;
            }
            same(exp, Layer1Problems.lc36ValidSudoku(copy(b)), b);
        }
    }

    // 284 Peeking Iterator: random peek, next and hasNext calls against a plain index into the list
    static void p284() {
        for (int t = 0; t < 300; t++) {
            List<Integer> items = new ArrayList<>();
            for (int v : ia(ri(0, 20), 1, 1000)) items.add(v);
            Layer1Problems.Lc284PeekingIterator it = Layer1Problems.lc284PeekingIterator(new ArrayList<>(items).iterator());
            int pos = 0;
            for (int s = 0; s < 60; s++) {
                int op = ri(0, 2);
                if (op == 0) same(pos < items.size(), it.hasNext(), items, "hasNext at", pos);
                else if (pos < items.size()) {
                    if (op == 1) same(items.get(pos), it.peek(), items, "peek at", pos);
                    else { same(items.get(pos), it.next(), items, "next at", pos); pos++; }
                }
            }
            if (items.size() > 0) same(items, Layer1Problems.lc284ReadWithPeeks(new ArrayList<>(items)), items);
        }
    }

    // 405 Convert a Number to Hexadecimal: Java's own unsigned hex printing
    static void p405() {
        int[] fixed = {0, 1, -1, 15, 16, 26, Integer.MIN_VALUE, Integer.MAX_VALUE, -16};
        for (int v : fixed) same(Integer.toHexString(v), Layer1Problems.lc405ConvertANumberToHexadecimal(v), v);
        for (int t = 0; t < 400; t++) {
            int v = t % 2 == 0 ? rnd.nextInt() : ri(-300, 300);
            same(Integer.toHexString(v), Layer1Problems.lc405ConvertANumberToHexadecimal(v), v);
        }
    }

    // 455 Assign Cookies: try every way of giving distinct cookies to children (small sizes)
    static int best455(int[] g, int[] s, int child, boolean[] used) {
        if (child == g.length) return 0;
        int best = best455(g, s, child + 1, used);              // this child gets nothing
        for (int j = 0; j < s.length; j++) if (!used[j] && s[j] >= g[child]) {
            used[j] = true; best = Math.max(best, 1 + best455(g, s, child + 1, used)); used[j] = false;
        }
        return best;
    }
    static void p455() {
        for (int t = 0; t < 400; t++) {
            int[] g = ia(ri(1, 6), 1, t % 2 == 0 ? 5 : Integer.MAX_VALUE), s = ia(ri(0, 6), 1, t % 2 == 0 ? 5 : Integer.MAX_VALUE);
            int exp = best455(g, s, 0, new boolean[s.length]);
            same(exp, Layer1Problems.lc455AssignCookies(copy(g), copy(s)), g, s);
        }
    }

    // 765 Couples Holding Hands: breadth-first search over seatings for few couples; the swap-partner-in greedy for more
    static int bfs765(int[] row) {
        Map<String, Integer> dist = new HashMap<>();
        ArrayDeque<int[]> q = new ArrayDeque<>();
        dist.put(Arrays.toString(row), 0); q.add(row.clone());
        while (true) {
            int[] cur = q.poll(); int d = dist.get(Arrays.toString(cur));
            boolean done = true;
            for (int i = 0; i < cur.length; i += 2) if (cur[i] / 2 != cur[i + 1] / 2) done = false;
            if (done) return d;
            for (int i = 0; i < cur.length; i++) for (int j = i + 1; j < cur.length; j++) {
                int[] nx = cur.clone(); int tmp = nx[i]; nx[i] = nx[j]; nx[j] = tmp;
                String key = Arrays.toString(nx);
                if (!dist.containsKey(key)) { dist.put(key, d + 1); q.add(nx); }
            }
        }
    }
    static int greedy765(int[] row) {
        int[] r = row.clone(); int swaps = 0;
        for (int i = 0; i < r.length; i += 2) {
            int want = r[i] ^ 1;
            if (r[i + 1] == want) continue;
            for (int j = i + 2; j < r.length; j++) if (r[j] == want) { r[j] = r[i + 1]; r[i + 1] = want; swaps++; break; }
        }
        return swaps;
    }
    static void p765() {
        for (int t = 0; t < 300; t++) {
            int n = t < 150 ? ri(1, 3) : ri(1, 30);
            int[] row = perm(2 * n);
            int exp = n <= 3 ? bfs765(row) : greedy765(row);
            same(exp, Layer1Problems.lc765CouplesHoldingHands(copy(row)), row);
        }
    }

    // 839 Similar String Groups: graph search where two words link when equal or one swap apart
    static boolean sim839(String a, String b) {
        List<Integer> d = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i)) d.add(i);
        if (d.isEmpty()) return true;
        return d.size() == 2 && a.charAt(d.get(0)) == b.charAt(d.get(1)) && a.charAt(d.get(1)) == b.charAt(d.get(0));
    }
    static void p839() {
        for (int t = 0; t < 300; t++) {
            int len = ri(1, 7);
            char[] base = rs(len, t % 2 == 0 ? "ab" : "abcdef").toCharArray();
            String[] w = new String[ri(1, 12)];
            for (int i = 0; i < w.length; i++) {
                char[] c = base.clone();
                int sw = ri(0, 3);
                for (int s = 0; s < sw; s++) { int x = ri(0, len - 1), y = ri(0, len - 1); char tmp = c[x]; c[x] = c[y]; c[y] = tmp; }
                w[i] = new String(c);
            }
            boolean[] seen = new boolean[w.length]; int groups = 0;
            for (int i = 0; i < w.length; i++) if (!seen[i]) {
                groups++; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(i); seen[i] = true;
                while (!q.isEmpty()) { int u = q.poll(); for (int v = 0; v < w.length; v++) if (!seen[v] && sim839(w[u], w[v])) { seen[v] = true; q.add(v); } }
            }
            same(groups, Layer1Problems.lc839SimilarStringGroups(copy(w)), w);
        }
    }

    // 947 Most Stones Removed with Same Row or Column: search every removal order on few stones; stones minus linked groups on more
    static int best947(List<int[]> st, Map<String, Integer> memo) {
        StringBuilder key = new StringBuilder();
        for (int[] s : st) key.append(s[0]).append(',').append(s[1]).append(';');
        Integer m = memo.get(key.toString()); if (m != null) return m;
        int best = 0;
        for (int i = 0; i < st.size(); i++) {
            boolean ok = false;
            for (int j = 0; j < st.size(); j++) if (j != i && (st.get(i)[0] == st.get(j)[0] || st.get(i)[1] == st.get(j)[1])) ok = true;
            if (!ok) continue;
            List<int[]> rest = new ArrayList<>(st); rest.remove(i);
            best = Math.max(best, 1 + best947(rest, memo));
        }
        memo.put(key.toString(), best);
        return best;
    }
    static int groups947(int[][] st) {
        boolean[] seen = new boolean[st.length]; int g = 0;
        for (int i = 0; i < st.length; i++) if (!seen[i]) {
            g++; ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(i); seen[i] = true;
            while (!q.isEmpty()) { int u = q.poll(); for (int v = 0; v < st.length; v++) if (!seen[v] && (st[u][0] == st[v][0] || st[u][1] == st[v][1])) { seen[v] = true; q.add(v); } }
        }
        return g;
    }
    static void p947() {
        for (int t = 0; t < 300; t++) {
            int small = t % 3;
            int hi = small == 2 ? 10000 : 3;
            int n = small == 0 ? ri(1, 7) : ri(1, Math.min(30, (hi + 1) * (hi + 1)));
            Set<String> used = new HashSet<>(); int[][] st = new int[n][];
            for (int i = 0; i < n; i++) { int x, y; do { x = ri(0, hi); y = ri(0, hi); } while (!used.add(x + "," + y)); st[i] = new int[]{x, y}; }
            int exp = small == 0 ? best947(new ArrayList<>(Arrays.asList(copy(st))), new HashMap<>()) : n - groups947(st);
            same(exp, Layer1Problems.lc947MostStonesRemovedWithSameRowOrColumn(copy(st)), st);
        }
    }

    // 959 Regions Cut By Slashes: draw each cell as 3 by 3 pixels and flood fill the open ones
    static void p959() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 7);
            String[] g = new String[n];
            for (int i = 0; i < n; i++) g[i] = rs(n, t % 4 == 0 ? " " : t % 4 == 1 ? "/\\" : "/\\ ");
            int m = 3 * n; boolean[][] wall = new boolean[m][m];
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
                char ch = g[r].charAt(c);
                for (int k = 0; k < 3; k++) {
                    if (ch == '/') wall[3 * r + k][3 * c + 2 - k] = true;
                    if (ch == '\\') wall[3 * r + k][3 * c + k] = true;
                }
            }
            int regions = 0;
            for (int i = 0; i < m; i++) for (int j = 0; j < m; j++) if (!wall[i][j]) {
                regions++; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{i, j}); wall[i][j] = true;
                while (!q.isEmpty()) {
                    int[] p = q.poll();
                    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] d : dirs) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < m && b >= 0 && b < m && !wall[a][b]) { wall[a][b] = true; q.add(new int[]{a, b}); } }
                }
            }
            same(regions, Layer1Problems.lc959RegionsCutBySlashes(copy(g)), g);
        }
    }

    // 1354 Construct Target Array With Multiple Sums: search forward from all ones, never passing the target at any place
    static boolean reach1354(int[] target) {
        int n = target.length;
        Set<String> seen = new HashSet<>(); ArrayDeque<int[]> q = new ArrayDeque<>();
        int[] start = new int[n]; Arrays.fill(start, 1);
        q.add(start); seen.add(Arrays.toString(start));
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            if (Arrays.equals(cur, target)) return true;
            long sum = 0; for (int v : cur) sum += v;
            for (int i = 0; i < n; i++) {
                if (sum > target[i] || sum == cur[i]) continue;
                int[] nx = cur.clone(); nx[i] = (int) sum;
                if (seen.add(Arrays.toString(nx))) q.add(nx);
            }
        }
        return false;
    }
    static void p1354() {
        for (int t = 0; t < 400; t++) {
            int[] target;
            if (t % 4 == 3) {                                    // a long random forward walk: always reachable
                target = new int[ri(1, 6)]; Arrays.fill(target, 1);
                int steps = ri(0, 40);
                for (int s = 0; s < steps; s++) { long sum = 0; for (int v : target) sum += v; int i = ri(0, target.length - 1); if (sum > 1_000_000_000L) break; target[i] = (int) sum; }
                same(true, Layer1Problems.lc1354ConstructTargetArrayWithMultipleSums(copy(target)), target);
                continue;
            }
            int n = ri(1, 4);
            target = ia(n, 1, n <= 2 ? 40 : n == 3 ? 20 : 10);
            same(reach1354(target), Layer1Problems.lc1354ConstructTargetArrayWithMultipleSums(copy(target)), target);
        }
        same(false, Layer1Problems.lc1354ConstructTargetArrayWithMultipleSums(new int[]{1_000_000_000}), "one big");
        same(true, Layer1Problems.lc1354ConstructTargetArrayWithMultipleSums(new int[]{1_000_000_000, 1}), "big and one");
    }

    // 1402 Reducing Dishes: every subset, cooked in rising order
    static void p1402() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = t % 2 == 0 ? ia(n, -1000, 1000) : ia(n, -10, 10);
            int best = 0;
            for (int mask = 0; mask < (1 << n); mask++) {
                List<Integer> pick = new ArrayList<>();
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) pick.add(a[i]);
                Collections.sort(pick);
                int s = 0; for (int i = 0; i < pick.size(); i++) s += (i + 1) * pick.get(i);
                best = Math.max(best, s);
            }
            same(best, Layer1Problems.lc1402ReducingDishes(copy(a)), a);
        }
    }

    // 1515 Best Position for a Service Centre: nested ternary search on the convex total distance
    static double cost1515(int[][] p, double x, double y) { double s = 0; for (int[] q : p) s += Math.sqrt((x - q[0]) * (x - q[0]) + (y - q[1]) * (y - q[1])); return s; }
    static double inner1515(int[][] p, double x) {
        double lo = 0, hi = 100;
        for (int i = 0; i < 64; i++) { double a = lo + (hi - lo) / 3, b = hi - (hi - lo) / 3; if (cost1515(p, x, a) < cost1515(p, x, b)) hi = b; else lo = a; }
        return cost1515(p, x, (lo + hi) / 2);
    }
    static double ref1515(int[][] p) {
        double lo = 0, hi = 100;
        for (int i = 0; i < 64; i++) { double a = lo + (hi - lo) / 3, b = hi - (hi - lo) / 3; if (inner1515(p, a) < inner1515(p, b)) hi = b; else lo = a; }
        return inner1515(p, (lo + hi) / 2);
    }
    static void p1515() {
        int[][] corner = {{1, 1}, {2, 2}, {3, 2}, {1, 4}, {0, 1}, {4, 1}, {0, 3}, {0, 3}, {2, 2}, {2, 1}};   // axis steps alone stall at (2, 2)
        check(Math.abs(ref1515(corner) - Layer1Problems.lc1515BestPositionForAServiceCentre(copy(corner))) <= 1e-5, "input", corner);
        for (int t = 0; t < 40; t++) {
            int n = t < 32 ? ri(1, 12) : ri(1, 50);
            int[][] p = grid(n, 2, 0, t % 2 == 0 ? 4 : 100);
            if (t % 7 == 6) { int x = ri(0, 100); for (int[] q : p) q[0] = x; }        // all on one vertical line
            double exp = ref1515(p), got = Layer1Problems.lc1515BestPositionForAServiceCentre(copy(p));
            check(Math.abs(exp - got) <= 1e-5, "input", p, "expected", exp, "got", got);
        }
    }

    // 1801 Number of Orders in the Backlog: match orders against plain lists, searching for the best price each time
    static int ref1801(int[][] orders) {
        List<long[]> buy = new ArrayList<>(), sell = new ArrayList<>();
        for (int[] o : orders) {
            long amt = o[1];
            List<long[]> other = o[2] == 0 ? sell : buy;
            while (amt > 0) {
                int bi = -1;
                for (int i = 0; i < other.size(); i++) {
                    long pr = other.get(i)[0];
                    boolean fits = o[2] == 0 ? pr <= o[0] : pr >= o[0];
                    if (!fits) continue;
                    if (bi < 0 || (o[2] == 0 ? pr < other.get(bi)[0] : pr > other.get(bi)[0])) bi = i;
                }
                if (bi < 0) break;
                long k = Math.min(amt, other.get(bi)[1]);
                amt -= k; other.get(bi)[1] -= k;
                if (other.get(bi)[1] == 0) other.remove(bi);
            }
            if (amt > 0) (o[2] == 0 ? buy : sell).add(new long[]{o[0], amt});
        }
        long left = 0;
        for (long[] x : buy) left += x[1];
        for (long[] x : sell) left += x[1];
        return (int) (left % 1_000_000_007L);
    }
    static void p1801() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 25);
            int[][] orders = new int[n][];
            for (int i = 0; i < n; i++) orders[i] = t % 3 == 0
                ? new int[]{ri(1, 1_000_000_000), ri(1, 1_000_000_000), ri(0, 1)}
                : new int[]{ri(1, 6), ri(1, 5), ri(0, 1)};
            same(ref1801(orders), Layer1Problems.lc1801NumberOfOrdersInTheBacklog(copy(orders)), orders);
        }
    }

    // 2037 Minimum Number of Moves to Seat Everyone: every assignment of students to seats (few people)
    static int best2037(int[] seats, int[] st, int i, boolean[] used) {
        if (i == st.length) return 0;
        int best = Integer.MAX_VALUE;
        for (int j = 0; j < seats.length; j++) if (!used[j]) { used[j] = true; best = Math.min(best, Math.abs(seats[j] - st[i]) + best2037(seats, st, i + 1, used)); used[j] = false; }
        return best;
    }
    static void p2037() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7);
            int[] seats = ia(n, 1, t % 2 == 0 ? 5 : 100), st = ia(n, 1, t % 2 == 0 ? 5 : 100);
            same(best2037(seats, st, 0, new boolean[n]), Layer1Problems.lc2037MinimumNumberOfMovesToSeatEveryone(copy(seats), copy(st)), seats, st);
        }
    }

    // 2126 Destroying Asteroids: keep absorbing any asteroid that fits until none does
    static void p2126() {
        for (int t = 0; t < 400; t++) {
            int mass = t % 2 == 0 ? ri(1, 20) : ri(1, 100000);
            int[] a = t % 2 == 0 ? ia(ri(1, 12), 1, 40) : ia(ri(1, 12), 1, 100000);
            boolean[] gone = new boolean[a.length]; long m = mass; boolean moved = true;
            while (moved) { moved = false; for (int i = 0; i < a.length; i++) if (!gone[i] && a[i] <= m) { gone[i] = true; m += a[i]; moved = true; } }
            boolean exp = true; for (boolean g : gone) if (!g) exp = false;
            same(exp, Layer1Problems.lc2126DestroyingAsteroids(mass, copy(a)), mass, a);
        }
        int[] big = new int[100000]; Arrays.fill(big, 100000);
        same(true, Layer1Problems.lc2126DestroyingAsteroids(100000, big), "mass 1e5 and 1e5 asteroids of 1e5");
    }

    // 2133 Check if Every Row and Column Contains All Numbers: a sorted copy of each row and column must be 1..n
    static void p2133() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 8);
            int[][] m = new int[n][n];
            if (t % 3 != 2) {
                int[] p = perm(n), q = perm(n);
                for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) m[r][c] = (p[r] + q[c]) % n + 1;
                if (t % 3 == 1) m[ri(0, n - 1)][ri(0, n - 1)] = ri(1, n);
            } else m = grid(n, n, 1, n);
            boolean exp = true;
            for (int i = 0; i < n; i++) {
                int[] row = new int[n], col = new int[n];
                for (int j = 0; j < n; j++) { row[j] = m[i][j]; col[j] = m[j][i]; }
                Arrays.sort(row); Arrays.sort(col);
                for (int j = 0; j < n; j++) if (row[j] != j + 1 || col[j] != j + 1) exp = false;
            }
            same(exp, Layer1Problems.lc2133CheckIfEveryRowAndColumnContainsAllNumbers(copy(m)), m);
        }
    }

    // 2144 Minimum Cost of Buying Candies With Discount: every buying order, taken in threes where the third may be free
    static int best2144(int[] c, int[] order, boolean[] used, int k) {
        if (k == c.length) {
            int s = 0;
            for (int i = 0; i < c.length; i += 3) {
                if (i + 2 < c.length) s += c[order[i]] + c[order[i + 1]] + (c[order[i + 2]] <= Math.min(c[order[i]], c[order[i + 1]]) ? 0 : c[order[i + 2]]);
                else for (int j = i; j < c.length; j++) s += c[order[j]];
            }
            return s;
        }
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < c.length; i++) if (!used[i]) { used[i] = true; order[k] = i; best = Math.min(best, best2144(c, order, used, k + 1)); used[i] = false; }
        return best;
    }
    static void p2144() {
        for (int t = 0; t < 200; t++) {
            int[] c = ia(ri(1, 7), 1, t % 2 == 0 ? 4 : 100);
            same(best2144(c, new int[c.length], new boolean[c.length], 0), Layer1Problems.lc2144MinimumCostOfBuyingCandiesWithDiscount(copy(c)), c);
        }
    }

    // 2160 Minimum Sum of Four Digit Number After Splitting Digits: every order of the digits and every cut point
    static void p2160() {
        for (int t = 0; t < 400; t++) {
            int num = t < 10 ? 1000 + t * 1111 % 9000 : ri(1000, 9999);
            String s = Integer.toString(num);
            int best = Integer.MAX_VALUE;
            int[][] perms = new int[24][]; int cnt = 0;
            for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) for (int c = 0; c < 4; c++) for (int d = 0; d < 4; d++)
                if (a != b && a != c && a != d && b != c && b != d && c != d) perms[cnt++] = new int[]{a, b, c, d};
            for (int[] p : perms) {
                String w = "" + s.charAt(p[0]) + s.charAt(p[1]) + s.charAt(p[2]) + s.charAt(p[3]);
                for (int cut = 1; cut <= 3; cut++) best = Math.min(best, Integer.parseInt(w.substring(0, cut)) + Integer.parseInt(w.substring(cut)));
            }
            same(best, Layer1Problems.lc2160MinimumSumOfFourDigitNumberAfterSplittingDigits(num), num);
        }
    }

    // 2164 Sort Even and Odd Indices Independently: bubble sort each set of places in place
    static void p2164() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(ri(1, 100), 1, t % 2 == 0 ? 5 : 100);
            if (t < 5) a = ia(t + 1, 1, 100);
            int[] e = a.clone();
            for (int pass = 0; pass < e.length; pass++)
                for (int i = 0; i + 2 < e.length; i++) {
                    boolean swap = i % 2 == 0 ? e[i] > e[i + 2] : e[i] < e[i + 2];
                    if (swap) { int tmp = e[i]; e[i] = e[i + 2]; e[i + 2] = tmp; }
                }
            same(e, Layer1Problems.lc2164SortEvenAndOddIndicesIndependently(copy(a)), a);
        }
    }

    // 2195 Append K Integers With Minimal Sum: count up from 1 skipping present numbers; for huge k, a binary search on the last number taken
    static long big2195(int[] nums, long k) {
        TreeSet<Long> s = new TreeSet<>(); for (int x : nums) s.add((long) x);
        long lo = 1, hi = 3_000_000_000L;
        while (lo < hi) { long mid = (lo + hi) / 2; if (mid - s.headSet(mid, true).size() >= k) hi = mid; else lo = mid + 1; }
        long sum = lo * (lo + 1) / 2;
        for (long x : s.headSet(lo, true)) sum -= x;
        return sum;
    }
    static void p2195() {
        for (int t = 0; t < 400; t++) {
            int[] nums; int k;
            if (t % 4 == 3) { nums = ia(ri(1, 30), 1, 1_000_000_000); if (rb()) for (int i = 0; i < nums.length; i++) nums[i] = ri(1, 200); k = ri(1, 100_000_000); same(big2195(nums, k), Layer1Problems.lc2195AppendKIntegersWithMinimalSum(copy(nums), k), nums, k); continue; }
            nums = t % 2 == 0 ? ia(ri(1, 20), 1, 30) : ia(ri(1, 20), 1, 1_000_000_000);
            k = ri(1, 300);
            Set<Integer> s = new HashSet<>(); for (int x : nums) s.add(x);
            long sum = 0; int taken = 0;
            for (int v = 1; taken < k; v++) if (!s.contains(v)) { sum += v; taken++; }
            same(sum, Layer1Problems.lc2195AppendKIntegersWithMinimalSum(copy(nums), k), nums, k);
        }
    }

    // 2233 Maximum Product After K Increments: every way to share out the k increments, exact products in BigInteger
    static java.math.BigInteger best2233(int[] a, int i, int left) {
        if (i == a.length - 1) return java.math.BigInteger.valueOf(a[i] + left);
        java.math.BigInteger best = null;
        for (int give = 0; give <= left; give++) {
            java.math.BigInteger v = java.math.BigInteger.valueOf(a[i] + give).multiply(best2233(a, i + 1, left - give));
            if (best == null || v.compareTo(best) > 0) best = v;
        }
        return best;
    }
    static void p2233() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 4), k = ri(1, 8);
            int[] a = t % 3 == 0 ? ia(n, 0, 1_000_000) : ia(n, 0, 5);
            int exp = best2233(a, 0, k).mod(java.math.BigInteger.valueOf(1_000_000_007L)).intValue();
            same(exp, Layer1Problems.lc2233MaximumProductAfterKIncrements(copy(a), k), a, k);
        }
    }

    // 2249 Count Lattice Points Inside a Circle: collect the points of each circle's square into a set
    static void p2249() {
        for (int t = 0; t < 200; t++) {
            int m = t % 10 == 0 ? ri(1, 200) : ri(1, 6);
            int[][] cs = new int[m][];
            for (int i = 0; i < m; i++) { int x = ri(1, 100), y = ri(1, 100); cs[i] = new int[]{x, y, ri(1, Math.min(x, y))}; }
            Set<Integer> pts = new HashSet<>();
            for (int[] c : cs) for (int x = c[0] - c[2]; x <= c[0] + c[2]; x++) for (int y = c[1] - c[2]; y <= c[1] + c[2]; y++)
                if ((x - c[0]) * (x - c[0]) + (y - c[1]) * (y - c[1]) <= c[2] * c[2]) pts.add(x * 1000 + y);
            same(pts.size(), Layer1Problems.lc2249CountLatticePointsInsideACircle(copy(cs)), cs);
        }
    }

    // 2280 Minimum Lines to Represent a Line Chart: sort by day and count changes of the slope as a reduced fraction
    static long gcd2280(long a, long b) { a = Math.abs(a); b = Math.abs(b); while (b != 0) { long t = a % b; a = b; b = t; } return a; }
    static void p2280() {
        for (int t = 0; t < 400; t++) {
            int[][] p;
            if (t % 2 == 0) {
                int n = ri(1, 10); int[] days = distinct(n, 1, 15); p = new int[n][];
                for (int i = 0; i < n; i++) p[i] = new int[]{days[i], ri(1, 4)};
            } else {                                              // long straight pieces with big numbers
                List<int[]> l = new ArrayList<>(); long d = ri(1, 1000), pr = 500_000_000;
                l.add(new int[]{(int) d, (int) pr});
                int pieces = ri(1, 4);
                for (int s = 0; s < pieces; s++) {
                    long dx = rb() ? ri(1, 3) : ri(1, 100_000_000), dy = rb() ? ri(-3, 3) : ri(-60_000_000, 60_000_000);
                    int cnt = ri(1, 3);
                    for (int c = 0; c < cnt; c++) { d += dx; pr += dy; if (d > 1_000_000_000L || pr < 1 || pr > 1_000_000_000L) break; l.add(new int[]{(int) d, (int) pr}); }
                }
                p = l.toArray(new int[0][]);
                List<int[]> sh = new ArrayList<>(Arrays.asList(p)); Collections.shuffle(sh, rnd); p = sh.toArray(new int[0][]);
            }
            int[][] s = copy(p);
            Arrays.sort(s, (x, y) -> Integer.compare(x[0], y[0]));
            int lines = 0; long pdx = 0, pdy = 0;
            for (int i = 1; i < s.length; i++) {
                long dx = (long) s[i][0] - s[i - 1][0], dy = (long) s[i][1] - s[i - 1][1], g = gcd2280(dx, dy);
                dx /= g; dy /= g;
                if (i == 1 || dx != pdx || dy != pdy) lines++;
                pdx = dx; pdy = dy;
            }
            same(lines, Layer1Problems.lc2280MinimumLinesToRepresentALineChart(copy(p)), p);
        }
    }

    // 2325 Decode the Message: look up each message letter's first place among the key's distinct letters
    static void p2325() {
        for (int t = 0; t < 300; t++) {
            int[] order = perm(26);
            StringBuilder key = new StringBuilder();
            for (int i = 0; i < 26; i++) {
                key.append((char) ('a' + order[i]));
                int extra = ri(0, 2);
                for (int e = 0; e < extra; e++) key.append(rb() ? ' ' : (char) ('a' + ri(0, 25)));
            }
            if (rb()) key.insert(0, "  ");
            String msg = rs(ri(1, 60), "abcdefghijklmnopqrstuvwxyz  ");
            StringBuilder firsts = new StringBuilder();
            for (char c : key.toString().toCharArray()) if (c != ' ' && firsts.indexOf(String.valueOf(c)) < 0) firsts.append(c);
            StringBuilder exp = new StringBuilder();
            for (char c : msg.toCharArray()) exp.append(c == ' ' ? ' ' : (char) ('a' + firsts.indexOf(String.valueOf(c))));
            same(exp.toString(), Layer1Problems.lc2325DecodeTheMessage(key.toString(), msg), key.toString(), msg);
        }
    }

    // 2335 Minimum Amount of Time to Fill Cups: a table of fewest seconds over every amount triple, built from smaller triples
    static int[][][] table2335;
    static void p2335() {
        if (table2335 == null) {
            int[][][] d = new int[101][101][101];
            for (int a = 0; a <= 100; a++) for (int b = 0; b <= 100; b++) for (int c = 0; c <= 100; c++) {
                if (a + b + c == 0) continue;
                int best = Integer.MAX_VALUE;
                if (a > 0) best = Math.min(best, d[a - 1][b][c]);
                if (b > 0) best = Math.min(best, d[a][b - 1][c]);
                if (c > 0) best = Math.min(best, d[a][b][c - 1]);
                if (a > 0 && b > 0) best = Math.min(best, d[a - 1][b - 1][c]);
                if (a > 0 && c > 0) best = Math.min(best, d[a - 1][b][c - 1]);
                if (b > 0 && c > 0) best = Math.min(best, d[a][b - 1][c - 1]);
                d[a][b][c] = best + 1;
            }
            table2335 = d;
        }
        for (int t = 0; t < 400; t++) {
            int[] a = t % 2 == 0 ? ia(3, 0, 100) : ia(3, 0, 5);
            same(table2335[a[0]][a[1]][a[2]], Layer1Problems.lc2335MinimumAmountOfTimeToFillCups(copy(a)), a);
        }
    }

    // 2358 Maximum Number of Groups Entering a Competition: keep adding a group one bigger while students remain
    static void p2358() {
        for (int t = 0; t < 400; t++) {
            int n = t < 100 ? t + 1 : t % 2 == 0 ? ri(1, 100000) : ri(1, 300);
            int[] g = ia(Math.min(n, 300), 1, 100000);
            if (n > 300) g = ia(n, 1, 100000);
            int left = g.length, k = 0;
            while (left >= k + 1) { k++; left -= k; }
            same(k, Layer1Problems.lc2358MaximumNumberOfGroupsEnteringACompetition(copy(g)), g.length);
        }
    }

    // 2367 Number of Arithmetic Triplets: every triple of places
    static void p2367() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, t % 2 == 0 ? 15 : 200);
            int hi = t % 2 == 0 ? 30 : 200;
            int[] a = distinct(Math.min(n, hi + 1), 0, hi); Arrays.sort(a);
            int diff = ri(1, 50);
            if (t % 3 == 0) diff = ri(1, 5);
            int exp = 0;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++)
                if (a[j] - a[i] == diff && a[k] - a[j] == diff) exp++;
            same(exp, Layer1Problems.lc2367NumberOfArithmeticTriplets(copy(a), diff), a, diff);
        }
    }

    // 2386 Find the K-Sum of an Array: list every subsequence sum, sort high to low, take the k-th
    static void p2386() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 11);
            int[] a = t % 2 == 0 ? ia(n, -1_000_000_000, 1_000_000_000) : ia(n, -4, 4);
            long[] sums = new long[1 << n];
            for (int mask = 0; mask < (1 << n); mask++) { long s = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i]; sums[mask] = s; }
            Arrays.sort(sums);
            int k = ri(1, Math.min(2000, 1 << n));
            if (t % 5 == 0) k = Math.min(2000, 1 << n);
            same(sums[sums.length - k], Layer1Problems.lc2386FindTheKSumOfAnArray(copy(a), k), a, k);
        }
    }

    // 2411 Smallest Subarrays With Maximum Bitwise OR: for each start the full OR to the end, then the first end that reaches it
    static void p2411() {
        for (int t = 0; t < 300; t++) {
            int[] a = t % 3 == 0 ? ia(ri(1, 30), 0, 1_000_000_000) : t % 3 == 1 ? ia(ri(1, 30), 0, 8) : ia(ri(1, 10), 0, 1);
            int[] exp = new int[a.length];
            for (int i = 0; i < a.length; i++) {
                int full = 0; for (int j = i; j < a.length; j++) full |= a[j];
                int cur = 0;
                for (int j = i; j < a.length; j++) { cur |= a[j]; if (cur == full) { exp[i] = j - i + 1; break; } }
            }
            same(exp, Layer1Problems.lc2411SmallestSubarraysWithMaximumBitwiseOr(copy(a)), a);
        }
    }

    // 2449 Minimum Number of Operations to Make Arrays Similar: breadth-first search over sorted lists for small ones
    static int bfs2449(int[] nums, int[] target, int cap) {
        int[] goal = sorted(target), start = sorted(nums);
        Map<String, Integer> dist = new HashMap<>(); ArrayDeque<int[]> q = new ArrayDeque<>();
        dist.put(Arrays.toString(start), 0); q.add(start);
        while (!q.isEmpty()) {
            int[] cur = q.poll(); int d = dist.get(Arrays.toString(cur));
            if (Arrays.equals(cur, goal)) return d;
            for (int i = 0; i < cur.length; i++) for (int j = 0; j < cur.length; j++) {
                if (i == j || cur[i] + 2 > cap || cur[j] - 2 < 1) continue;
                int[] nx = cur.clone(); nx[i] += 2; nx[j] -= 2; Arrays.sort(nx);
                String key = Arrays.toString(nx);
                if (!dist.containsKey(key)) { dist.put(key, d + 1); q.add(nx); }
            }
        }
        return -1;
    }
    static void p2449() {
        for (int t = 0; t < 200; t++) {
            int n = ri(1, 4);
            int[] nums = ia(n, 1, 10), target = nums.clone();
            int moves = ri(0, 6);
            for (int s = 0; s < moves && n > 1; s++) { int i = ri(0, n - 1), j = ri(0, n - 1); if (i != j && target[j] - 2 >= 1 && target[i] + 2 <= 10) { target[i] += 2; target[j] -= 2; } }
            shuffle(target);
            int exp = bfs2449(nums, target, 12);
            same(exp, Layer1Problems.lc2449MinimumNumberOfOperationsToMakeArraysSimilar(copy(nums), copy(target)), nums, target);
        }
    }

    // 2497 Maximum Star Sum of a Graph: every centre with every subset of at most k neighbours
    static void p2497() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 8);
            int[] vals = t % 2 == 0 ? ia(n, -10000, 10000) : ia(n, -3, 3);
            List<int[]> all = new ArrayList<>();
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (rb()) all.add(rb() ? new int[]{i, j} : new int[]{j, i});
            Collections.shuffle(all, rnd);
            int[][] e = all.subList(0, ri(0, all.size())).toArray(new int[0][]);
            int k = ri(0, n - 1);
            int best = Integer.MIN_VALUE;
            for (int c = 0; c < n; c++) {
                List<Integer> nb = new ArrayList<>();
                for (int[] x : e) { if (x[0] == c) nb.add(vals[x[1]]); if (x[1] == c) nb.add(vals[x[0]]); }
                for (int mask = 0; mask < (1 << nb.size()); mask++) {
                    if (Integer.bitCount(mask) > k) continue;
                    int s = vals[c]; for (int i = 0; i < nb.size(); i++) if ((mask >> i & 1) == 1) s += nb.get(i);
                    best = Math.max(best, s);
                }
            }
            same(best, Layer1Problems.lc2497MaximumStarSumOfAGraph(copy(vals), copy(e), k), vals, e, k);
        }
    }

    // 2551 Put Marbles in Bags: every choice of k - 1 cut places, scoring each bag by its two end weights
    static void p2551() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10), k = ri(1, n);
            int[] w = t % 2 == 0 ? ia(n, 1, 1_000_000_000) : ia(n, 1, 5);
            long mx = Long.MIN_VALUE, mn = Long.MAX_VALUE;
            for (int mask = 0; mask < (1 << (n - 1)); mask++) {
                if (Integer.bitCount(mask) != k - 1) continue;
                long s = 0; int start = 0;
                for (int i = 0; i < n; i++) if (i == n - 1 || (mask >> i & 1) == 1) { s += (long) w[start] + w[i]; start = i + 1; }
                mx = Math.max(mx, s); mn = Math.min(mn, s);
            }
            same(mx - mn, Layer1Problems.lc2551PutMarblesInBags(copy(w), k), w, k);
        }
    }

    // 2578 Split With Minimum Sum: every split of the digits into two non-empty groups, each written smallest first
    static void p2578() {
        for (int t = 0; t < 400; t++) {
            int num = t % 3 == 0 ? ri(10, 1_000_000_000) : t % 3 == 1 ? ri(10, 9999) : Integer.parseInt(rs(1, "123456789") + rs(ri(1, 8), "0011"));
            char[] d = Integer.toString(num).toCharArray();
            long best = Long.MAX_VALUE;
            for (int mask = 1; mask < (1 << d.length) - 1; mask++) {
                List<Character> a = new ArrayList<>(), b = new ArrayList<>();
                for (int i = 0; i < d.length; i++) if ((mask >> i & 1) == 1) a.add(d[i]); else b.add(d[i]);
                Collections.sort(a); Collections.sort(b);
                long x = 0, y = 0;
                for (char c : a) x = x * 10 + (c - '0');
                for (char c : b) y = y * 10 + (c - '0');
                best = Math.min(best, x + y);
            }
            same(best, Layer1Problems.lc2578SplitWithMinimumSum(num), num);
        }
    }

    

    // ---- 48 problems, Layer1Problems.java lines 2841 to 3577
    // 2589 Minimum Time to Complete All Tasks: tries every set of seconds on a short timeline and keeps the smallest that serves all tasks
    static void p2589() {
        for (int t = 0; t < 300; t++) {
            int T = ri(1, 10), m = ri(1, 6);
            int[][] tasks = new int[m][];
            for (int i = 0; i < m; i++) { int s = ri(1, T), e = ri(s, T); tasks[i] = new int[]{s, e, ri(1, e - s + 1)}; }
            int best = Integer.MAX_VALUE;
            for (int mask = 0; mask < (1 << T); mask++) {
                boolean ok = true;
                for (int[] k : tasks) { int c = 0; for (int s = k[0]; s <= k[1]; s++) if ((mask >> (s - 1) & 1) == 1) c++; if (c < k[2]) { ok = false; break; } }
                if (ok) best = Math.min(best, Integer.bitCount(mask));
            }
            same(best, Layer1Problems.lc2589MinimumTimeToCompleteAllTasks(copy(tasks)), tasks);
        }
        int[][] wide = {{1, 2000, 2000}, {1, 1, 1}, {2000, 2000, 1}};
        same(2000, Layer1Problems.lc2589MinimumTimeToCompleteAllTasks(copy(wide)), wide);
    }

    // 2611 Mice and Cheese: tries every set of exactly k cheeses for the first mouse
    static void p2611() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10), k = ri(0, n);
            int[] r1 = ia(n, 1, t < 50 ? 3 : 1000), r2 = ia(n, 1, t < 50 ? 3 : 1000);
            int best = Integer.MIN_VALUE;
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) != k) continue;
                int s = 0; for (int i = 0; i < n; i++) s += (mask >> i & 1) == 1 ? r1[i] : r2[i];
                best = Math.max(best, s);
            }
            same(best, Layer1Problems.lc2611MiceAndCheese(copy(r1), copy(r2), k), r1, r2, k);
        }
    }

    // 2708 Maximum Strength of a Group: multiplies out every non-empty subset
    static void p2708() {
        for (int t = 0; t < 400; t++) {
            int n = t < 380 ? ri(1, 10) : 13;
            int[] a = t < 60 ? ia(n, -2, 2) : ia(n, -9, 9);
            long best = Long.MIN_VALUE;
            for (int mask = 1; mask < (1 << n); mask++) { long p = 1; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) p *= a[i]; best = Math.max(best, p); }
            same(best, Layer1Problems.lc2708MaximumStrengthOfAGroup(copy(a)), a);
        }
    }

    // 2829 Determine the Minimum Sum of a k-avoiding Array: builds the array by taking each number from 1 up unless its partner is already in
    static long ref2829(long n, long k) {
        Set<Long> in = new HashSet<>(); long sum = 0;
        for (long x = 1; in.size() < n; x++) if (!in.contains(k - x)) { in.add(x); sum += x; }
        return sum;
    }
    static void p2829() {
        for (int n = 1; n <= 50; n++) for (int k = 1; k <= 50; k++)
            same(ref2829(n, k), Layer1Problems.lc2829DetermineTheMinimumSumOfAKAvoidingArray(n, k), n, k);
    }

    // 2834 Find the Minimum Possible Sum of a Beautiful Array: the same greedy build for small sizes, exact big-number sums for large ones
    static void p2834() {
        for (int n = 1; n <= 40; n++) for (int k = 1; k <= 40; k++)
            same(ref2829(n, k) % 1_000_000_007L, (long) Layer1Problems.lc2834FindTheMinimumPossibleSumOfABeautifulArray(n, k), n, k);
        for (int t = 0; t < 300; t++) {
            int n = t < 10 ? 1_000_000_000 : ri(1, 1_000_000_000), k = t < 5 ? 1_000_000_000 : ri(1, 1_000_000_000);
            java.math.BigInteger N = java.math.BigInteger.valueOf(n);
            long low = Math.min(n, k / 2), high = n - low;
            java.math.BigInteger L = java.math.BigInteger.valueOf(low), H = java.math.BigInteger.valueOf(high), K = java.math.BigInteger.valueOf(k);
            java.math.BigInteger s = L.multiply(L.add(java.math.BigInteger.ONE)).shiftRight(1)
                .add(H.multiply(K).add(H.multiply(H.subtract(java.math.BigInteger.ONE)).shiftRight(1)));
            same(s.mod(java.math.BigInteger.valueOf(1_000_000_007L)).longValue(), (long) Layer1Problems.lc2834FindTheMinimumPossibleSumOfABeautifulArray(n, k), n, k, N);
        }
    }

    // 2889 Reshape Data: Pivot: fills the month-by-city table cell by cell, unseen cells staying 0
    static void p2889() {
        for (int t = 0; t < 300; t++) {
            int months = ri(1, 12), cities = ri(1, 5);
            String[] order = new String[cities];
            for (int c = 0; c < cities; c++) order[c] = "C" + c + rs(0, 3, "xyz");
            List<int[]> cells = new ArrayList<>();
            for (int m = 1; m <= months; m++) for (int c = 0; c < cities; c++) if (t < 30 || rb()) cells.add(new int[]{m, c});
            Collections.shuffle(cells, rnd);
            int r = cells.size();
            String[] city = new String[r]; int[] month = new int[r], temp = new int[r];
            int[][] exp = new int[months][cities];
            for (int i = 0; i < r; i++) { month[i] = cells.get(i)[0]; city[i] = order[cells.get(i)[1]]; temp[i] = ri(-50, 50); exp[month[i] - 1][cells.get(i)[1]] = temp[i]; }
            String[] shuffled = copy(order);
            same(exp, Layer1Problems.lc2889ReshapeDataPivot(copy(city), copy(month), copy(temp), copy(order), months), city, month, temp, shuffled, months);
        }
    }

    // 2890 Reshape Data: Melt: writes four rows per product in quarter order
    static void p2890() {
        for (int t = 0; t < 300; t++) {
            int n = ri(0, 6);
            int[][] rep = new int[n][];
            for (int i = 0; i < n; i++) rep[i] = new int[]{ri(1, 1000), ri(0, 999), ri(0, 999), ri(0, 999), ri(0, 999)};
            List<int[]> exp = new ArrayList<>();
            for (int[] row : rep) for (int q = 1; q <= 4; q++) exp.add(new int[]{row[0], q, row[q]});
            same(exp, Layer1Problems.lc2890ReshapeDataMelt(copy(rep)), rep);
        }
    }

    // 2931 Maximum Spending After Buying Items: tries every buying order by memoised search over how many items each shop has sold
    static long ref2931(int[][] v, int[] taken, Map<String, Long> memo) {
        String key = Arrays.toString(taken);
        Long got = memo.get(key); if (got != null) return got;
        int day = 1; for (int x : taken) day += x;
        long best = 0; boolean any = false;
        for (int s = 0; s < v.length; s++) if (taken[s] < v[s].length) {
            any = true;
            int price = v[s][v[s].length - 1 - taken[s]];
            taken[s]++; best = Math.max(best, (long) price * day + ref2931(v, taken, memo)); taken[s]--;
        }
        if (!any) best = 0;
        memo.put(key, best);
        return best;
    }
    static void p2931() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 3), n = ri(1, 4);
            int[][] v = new int[m][];
            for (int s = 0; s < m; s++) { int[] r = ia(n, 1, t < 50 ? 3 : 1_000_000); Arrays.sort(r); for (int i = 0; i < n / 2; i++) { int x = r[i]; r[i] = r[n - 1 - i]; r[n - 1 - i] = x; } v[s] = r; }
            same(ref2931(v, new int[m], new HashMap<>()), Layer1Problems.lc2931MaximumSpendingAfterBuyingItems(copy(v)), v);
        }
    }

    // 2966 Divide Array Into Arrays With Max Difference: a search over all splits into threes decides if one exists; any valid split is accepted
    static boolean can2966(int[] a, boolean[] used, int left, int k) {
        if (left == 0) return true;
        int f = 0; while (used[f]) f++;
        used[f] = true;
        for (int i = f + 1; i < a.length; i++) if (!used[i]) { used[i] = true;
            for (int j = i + 1; j < a.length; j++) if (!used[j]) {
                int hi = Math.max(a[f], Math.max(a[i], a[j])), lo = Math.min(a[f], Math.min(a[i], a[j]));
                if (hi - lo <= k) { used[j] = true; boolean ok = can2966(a, used, left - 3, k); used[j] = false; if (ok) { used[i] = false; used[f] = false; return true; } }
            }
            used[i] = false; }
        used[f] = false;
        return false;
    }
    static void p2966() {
        for (int t = 0; t < 300; t++) {
            int n = 3 * ri(1, 3), k = ri(1, 6);
            int[] a = ia(n, 1, t < 100 ? 6 : 20);
            boolean exists = can2966(a, new boolean[n], n, k);
            int[][] got = Layer1Problems.lc2966DivideArrayIntoArraysWithMaxDifference(copy(a), k);
            if (!exists) { check(got.length == 0, "input", a, k, "expected empty, got", got); continue; }
            boolean ok = got.length == n / 3;
            List<Integer> all = new ArrayList<>();
            for (int[] g : got) { if (g.length != 3) { ok = false; break; } for (int x : g) all.add(x); int hi = Math.max(g[0], Math.max(g[1], g[2])), lo = Math.min(g[0], Math.min(g[1], g[2])); if (hi - lo > k) ok = false; }
            ok = ok && sorted(all).equals(sorted(list(a)));
            check(ok, "input", a, k, "got invalid split", got);
        }
    }

    // 2974 Minimum Number Game: plays the rounds literally, Alice removing the minimum, Bob the next, Bob appending first
    static void p2974() {
        for (int t = 0; t < 300; t++) {
            int n = 2 * ri(1, 6);
            int[] a = ia(n, 1, t < 50 ? 3 : 100);
            List<Integer> left = list(a), arr = new ArrayList<>();
            while (!left.isEmpty()) {
                Integer x = Collections.min(left); left.remove(x);
                Integer y = Collections.min(left); left.remove(y);
                arr.add(y); arr.add(x);
            }
            same(arr, Layer1Problems.lc2974MinimumNumberGame(copy(a)), a);
        }
    }

    // 3022 Minimize OR of Remaining Elements Using Operations: tries every way to cut the list into runs, each run merged by AND, with at most k merges
    static void p3022() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 9), k = ri(0, n - 1);
            int[] a = t < 100 ? ia(n, 0, 7) : ia(n, 0, (1 << 30) - 1);
            int best = Integer.MAX_VALUE;
            for (int cuts = 0; cuts < (1 << (n - 1)); cuts++) {
                int segs = Integer.bitCount(cuts) + 1;
                if (n - segs > k) continue;
                int or = 0, cur = a[0];
                for (int i = 1; i < n; i++) { if ((cuts >> (i - 1) & 1) == 1) { or |= cur; cur = a[i]; } else cur &= a[i]; }
                or |= cur;
                best = Math.min(best, or);
            }
            same(best, Layer1Problems.lc3022MinimizeOrOfRemainingElementsUsingOperations(copy(a), k), a, k);
        }
    }

    // 3068 Find the Maximum Sum of Node Values: explores every flip pattern reachable by edge moves on the tree
    static void p3068() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 8), k = t < 50 ? ri(1, 7) : ri(1, 1_000_000_000);
            int[] nums = t < 50 ? ia(n, 0, 7) : ia(n, 0, 1_000_000_000);
            int[][] e = treeEdges(n);
            boolean[] seen = new boolean[1 << n];
            ArrayDeque<Integer> q = new ArrayDeque<>(); q.add(0); seen[0] = true;
            long best = Long.MIN_VALUE;
            while (!q.isEmpty()) {
                int m = q.poll();
                long s = 0; for (int i = 0; i < n; i++) s += (m >> i & 1) == 1 ? (nums[i] ^ k) : nums[i];
                best = Math.max(best, s);
                for (int[] ed : e) { int m2 = m ^ (1 << ed[0]) ^ (1 << ed[1]); if (!seen[m2]) { seen[m2] = true; q.add(m2); } }
            }
            same(best, Layer1Problems.lc3068FindTheMaximumSumOfNodeValues(copy(nums), k, copy(e)), nums, k, e);
        }
    }

    // 3075 Maximize Happiness of Selected Children: plays every ordered choice of k children, lowering the rest after each pick
    static long ref3075(int[] cur, boolean[] taken, int left) {
        if (left == 0) return 0;
        long best = 0;
        for (int i = 0; i < cur.length; i++) if (!taken[i]) {
            int[] next = cur.clone(); taken[i] = true;
            for (int j = 0; j < next.length; j++) if (!taken[j] && next[j] > 0) next[j]--;
            best = Math.max(best, cur[i] + ref3075(next, taken, left - 1));
            taken[i] = false;
        }
        return best;
    }
    static void p3075() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6), k = ri(1, n);
            int[] h = t < 100 ? ia(n, 1, 4) : ia(n, 1, 100_000_000);
            same(ref3075(h, new boolean[n], k), Layer1Problems.lc3075MaximizeHappinessOfSelectedChildren(copy(h), k), h, k);
        }
    }

    // 3083 Existence of a Substring in a String and Its Reverse: checks every two-letter piece against the reversed text
    static void p3083() {
        for (int t = 0; t < 400; t++) {
            String s = rs(1, t < 200 ? 8 : 100, t < 100 ? "ab" : t < 300 ? "abcde" : "abcdefghijklmnopqrstuvwxyz");
            String r = new StringBuilder(s).reverse().toString();
            boolean exp = false;
            for (int i = 0; i + 1 < s.length(); i++) if (r.contains(s.substring(i, i + 2))) exp = true;
            same(exp, Layer1Problems.lc3083ExistenceOfASubstringInAStringAndItsReverse(s), s);
        }
    }

    // 3133 Minimum Array End: walks upward from x, taking each next number that keeps every bit of x, n - 1 times
    static void p3133() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, t < 100 ? 10 : 300), x = t < 100 ? ri(1, 16) : ri(1, 255);
            long cur = x;
            for (int i = 1; i < n; i++) { cur++; while ((cur & x) != x) cur++; }
            same(cur, Layer1Problems.lc3133MinimumArrayEnd(n, x), n, x);
        }
        same(100_000_000L, Layer1Problems.lc3133MinimumArrayEnd(1, 100_000_000), 1, 100_000_000);
        for (int t = 0; t < 200; t++) {                       // large sizes: the answer must be exactly the n-th number holding all of x's bits
            int n = ri(1, 100_000_000), x = ri(1, 100_000_000);
            long r = Layer1Problems.lc3133MinimumArrayEnd(n, x);
            check((r & x) == x && count3133(r, x) == n && count3133(r - 1, x) == n - 1, "input", n, x, "got", r);
        }
    }
    // How many y in [0, r] keep every bit of x, counted bit by bit from the top.
    static long count3133(long r, long x) {
        if (r < 0) return 0;
        long cnt = 0;
        for (int b = 62; b >= 0; b--) {
            long rb = r >> b & 1, xb = x >> b & 1;
            if (rb == 1 && xb == 0) { int free = 0; for (int c = 0; c < b; c++) if ((x >> c & 1) == 0) free++; cnt += 1L << free; }
            if (rb == 0 && xb == 1) return cnt;
        }
        return cnt + 1;
    }

    // 3146 Permutation Difference between Two Strings: adds up the place differences letter by letter
    static void p3146() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 26);
            int[] p = perm(26), q = perm(n);
            StringBuilder s = new StringBuilder(), u = new StringBuilder();
            for (int i = 0; i < n; i++) s.append((char) ('a' + p[i]));
            for (int i = 0; i < n; i++) u.append(s.charAt(q[i]));
            int exp = 0;
            for (int i = 0; i < n; i++) exp += Math.abs(i - u.toString().indexOf(s.charAt(i)));
            same(exp, Layer1Problems.lc3146PermutationDifferenceBetweenTwoStrings(s.toString(), u.toString()), s.toString(), u.toString());
        }
    }

    // 3170 Lexicographically Minimum String After Removing Stars: branches over every tied smallest letter a star may delete and keeps the smallest result
    static String ref3170(String s) {
        int star = s.indexOf('*');
        if (star < 0) return s;
        char least = 'z' + 1;
        for (int i = 0; i < star; i++) if (s.charAt(i) < least) least = s.charAt(i);
        String best = null;
        for (int i = 0; i < star; i++) if (s.charAt(i) == least) {
            String next = s.substring(0, i) + s.substring(i + 1, star) + s.substring(star + 1);
            String r = ref3170(next);
            if (best == null || r.compareTo(best) < 0) best = r;
        }
        return best;
    }
    static void p3170() {
        for (int t = 0; t < 400; t++) {
            int n = ri(1, 11);
            StringBuilder sb = new StringBuilder(); int avail = 0;
            String alpha = t < 150 ? "ab" : "abc";
            for (int i = 0; i < n; i++) {
                if (avail > 0 && ri(0, 2) == 0) { sb.append('*'); avail--; }
                else { sb.append(alpha.charAt(ri(0, alpha.length() - 1))); avail++; }
            }
            String s = sb.toString();
            same(ref3170(s), Layer1Problems.lc3170LexicographicallyMinimumStringAfterRemovingStars(s), s);
        }
    }

    // 3244 Shortest Distance After Road Addition Queries II: breadth-first search over the roads after each new shortcut
    static void p3244() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 12), want = ri(1, 6);
            List<int[]> qs = new ArrayList<>();
            for (int tries = 0; tries < 50 && qs.size() < want; tries++) {
                int u = ri(0, n - 3), v = ri(u + 2, n - 1);
                boolean ok = true;
                for (int[] q : qs) if ((q[0] == u && q[1] == v) || (q[0] < u && u < q[1] && q[1] < v) || (u < q[0] && q[0] < v && v < q[1])) ok = false;
                if (ok) qs.add(new int[]{u, v});
            }
            int[][] queries = qs.toArray(new int[0][]);
            List<List<Integer>> adj = new ArrayList<>();
            for (int i = 0; i < n; i++) { adj.add(new ArrayList<>()); if (i + 1 < n) adj.get(i).add(i + 1); }
            int[] exp = new int[queries.length];
            for (int q = 0; q < queries.length; q++) {
                adj.get(queries[q][0]).add(queries[q][1]);
                int[] d = new int[n]; Arrays.fill(d, -1); d[0] = 0;
                ArrayDeque<Integer> dq = new ArrayDeque<>(); dq.add(0);
                while (!dq.isEmpty()) { int x = dq.poll(); for (int y : adj.get(x)) if (d[y] < 0) { d[y] = d[x] + 1; dq.add(y); } }
                exp[q] = d[n - 1];
            }
            same(exp, Layer1Problems.lc3244ShortestDistanceAfterRoadAdditionQueriesII(n, copy(queries)), n, queries);
        }
    }

    // 3264 Final Array State After K Multiplication Operations I: k times scans for the first smallest item and multiplies it
    static void p3264() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10), k = ri(1, 10), mul = ri(1, 5);
            int[] a = ia(n, 1, t < 100 ? 3 : 100);
            int[] e = a.clone();
            for (int s = 0; s < k; s++) { int b = 0; for (int i = 1; i < n; i++) if (e[i] < e[b]) b = i; e[b] *= mul; }
            same(e, Layer1Problems.lc3264FinalArrayStateAfterKMultiplicationOperationsI(copy(a), k, mul), a, k, mul);
        }
    }

    // 3301 Maximize the Total Height of Unique Towers: tries every assignment of distinct heights within the limits
    static long ref3301(int[] mx, int i, boolean[] used) {
        if (i == mx.length) return 0;
        long best = -1;
        for (int h = 1; h <= mx[i]; h++) if (!used[h]) {
            used[h] = true; long r = ref3301(mx, i + 1, used); used[h] = false;
            if (r >= 0) best = Math.max(best, r + h);
        }
        return best;
    }
    static void p3301() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 5);
            int[] mx = ia(n, 1, t < 100 ? 3 : 7);
            same(ref3301(mx, 0, new boolean[8]), Layer1Problems.lc3301MaximizeTheTotalHeightOfUniqueTowers(copy(mx)), mx);
        }
        int[] big = {1_000_000_000, 1_000_000_000, 999_999_999};
        same(2_999_999_997L, Layer1Problems.lc3301MaximizeTheTotalHeightOfUniqueTowers(copy(big)), big);
    }

    // 3307 Find the K-th Character in String Game II: builds the word step by step until it is long enough and reads the letter
    static void p3307() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, t < 250 ? 12 : 100);
            int[] ops = ia(m, 0, 1);
            long len = m >= 12 ? 4096 : 1L << m;
            long k = rl(1, Math.min(len, 4096));
            StringBuilder w = new StringBuilder("a");
            for (int i = 0; w.length() < k; i++) {
                int L = w.length();
                for (int j = 0; j < L; j++) { char c = w.charAt(j); w.append(ops[i] == 1 ? (char) ('a' + (c - 'a' + 1) % 26) : c); }
            }
            same(w.charAt((int) k - 1), Layer1Problems.lc3307FindTheKThCharacterInStringGameII(k, copy(ops)), k, ops);
        }
    }

    // 3424 Minimum Cost to Make Arrays Identical: the plain cost, or the fixed cost plus the best of every rearrangement
    static long best3424(int[] a, int[] b, int i, boolean[] used) {
        if (i == b.length) return 0;
        long best = Long.MAX_VALUE;
        for (int j = 0; j < a.length; j++) if (!used[j]) { used[j] = true; best = Math.min(best, Math.abs((long) a[j] - b[i]) + best3424(a, b, i + 1, used)); used[j] = false; }
        return best;
    }
    static void p3424() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 6);
            int[] a = t < 100 ? ia(n, -3, 3) : ia(n, -100_000, 100_000), b = t < 100 ? ia(n, -3, 3) : ia(n, -100_000, 100_000);
            long k = t < 100 ? rl(0, 10) : rl(0, 20_000_000_000L);
            long plain = 0; for (int i = 0; i < n; i++) plain += Math.abs((long) a[i] - b[i]);
            long exp = Math.min(plain, k + best3424(a, b, 0, new boolean[n]));
            same(exp, Layer1Problems.lc3424MinimumCostToMakeArraysIdentical(copy(a), copy(b), k), a, b, k);
        }
    }

    // 3457 Eat Pizzas!: memoised search over every choice of four pizzas for each day in turn
    static long ref3457(int[] p, int mask, Map<Integer, Long> memo) {
        int n = p.length, full = (1 << n) - 1;
        if (mask == full) return 0;
        Long got = memo.get(mask); if (got != null) return got;
        int day = Integer.bitCount(mask) / 4 + 1;
        int rest = full & ~mask;
        long best = Long.MIN_VALUE;
        for (int sub = rest; sub > 0; sub = (sub - 1) & rest) {
            if (Integer.bitCount(sub) != 4) continue;
            int[] g = new int[4]; int c = 0;
            for (int i = 0; i < n; i++) if ((sub >> i & 1) == 1) g[c++] = p[i];
            Arrays.sort(g);
            long gain = day % 2 == 1 ? g[3] : g[2];
            best = Math.max(best, gain + ref3457(p, mask | sub, memo));
        }
        memo.put(mask, best);
        return best;
    }
    static void p3457() {
        for (int t = 0; t < 100; t++) {
            int n = 4 * ri(1, t < 85 ? 2 : 3);
            int[] p = ia(n, 1, t < 40 ? 3 : 100_000);
            same(ref3457(p, 0, new HashMap<>()), Layer1Problems.lc3457EatPizzas(copy(p)), p);
        }
    }

    // 3627 Maximum Median Sum of Subsequences of Size 3: tries every split into threes and sums their medians
    static long ref3627(int[] a, boolean[] used, int left) {
        if (left == 0) return 0;
        int f = 0; while (used[f]) f++;
        used[f] = true; long best = Long.MIN_VALUE;
        for (int i = f + 1; i < a.length; i++) if (!used[i]) { used[i] = true;
            for (int j = i + 1; j < a.length; j++) if (!used[j]) {
                used[j] = true;
                int[] g = {a[f], a[i], a[j]}; Arrays.sort(g);
                best = Math.max(best, g[1] + ref3627(a, used, left - 3));
                used[j] = false;
            }
            used[i] = false; }
        used[f] = false;
        return best;
    }
    static void p3627() {
        for (int t = 0; t < 300; t++) {
            int n = 3 * ri(1, 3);
            int[] a = ia(n, 1, t < 100 ? 4 : 1_000_000_000);
            same(ref3627(a, new boolean[n], n), Layer1Problems.lc3627MaximumMedianSumOfSubsequencesOfSize3(copy(a)), a);
        }
    }

    // 273 Integer to English Words: spells the number by its own recursive splitting into billions, millions, thousands and the rest
    static final String[] W273 = {"Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve",
        "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
    static final String[] T273 = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};
    static String ref273(long v) {
        if (v < 20) return W273[(int) v];
        if (v < 100) return T273[(int) (v / 10)] + (v % 10 == 0 ? "" : " " + W273[(int) (v % 10)]);
        if (v < 1000) return W273[(int) (v / 100)] + " Hundred" + (v % 100 == 0 ? "" : " " + ref273(v % 100));
        long[] size = {1_000_000_000L, 1_000_000L, 1000L};
        String[] name = {"Billion", "Million", "Thousand"};
        for (int i = 0; i < 3; i++) if (v >= size[i]) return ref273(v / size[i]) + " " + name[i] + (v % size[i] == 0 ? "" : " " + ref273(v % size[i]));
        return "";
    }
    static void p273() {
        int[] fixed = {0, 1, 9, 10, 11, 19, 20, 21, 99, 100, 101, 110, 999, 1000, 1001, 1010, 100000, 1000000, 1000010, 1_000_000_000, Integer.MAX_VALUE, 2_000_000_000};
        for (int v : fixed) same(ref273(v), Layer1Problems.lc273IntegerToEnglishWords(v), v);
        for (int t = 0; t < 400; t++) {
            int v = t < 100 ? ri(0, 2000) : t < 200 ? ri(0, 2_000_000) : (int) rl(0, Integer.MAX_VALUE);
            if (t % 7 == 0) v = (v / 1000) * 1000;
            same(ref273(v), Layer1Problems.lc273IntegerToEnglishWords(v), v);
        }
    }

    // 373 Find K Pairs with Smallest Sums: lists all pairs, sorts by sum; any answer with the right sums drawn from the real pairs passes
    static void p373() {
        for (int t = 0; t < 300; t++) {
            int n1 = ri(1, 6), n2 = ri(1, 6);
            int lim = t < 100 ? 3 : 1_000_000_000;
            int[] a = sortedArr(n1, t >= 200 ? lim - 5 : -lim, lim), b = sortedArr(n2, t >= 250 ? -lim : -lim, t >= 250 ? -lim + 5 : lim);
            if (t >= 200 && t < 250) { a = sortedArr(n1, lim - 5, lim); b = sortedArr(n2, lim - 5, lim); }
            int k = ri(1, n1 * n2);
            List<long[]> all = new ArrayList<>();
            Map<String, Integer> pool = new HashMap<>();
            for (int x : a) for (int y : b) { all.add(new long[]{(long) x + y}); pool.merge(x + "," + y, 1, Integer::sum); }
            all.sort((p, q) -> Long.compare(p[0], q[0]));
            List<Long> exp = new ArrayList<>(); for (int i = 0; i < k; i++) exp.add(all.get(i)[0]);
            List<int[]> got = Layer1Problems.lc373FindKPairsWithSmallestSums(copy(a), copy(b), k);
            List<Long> sums = new ArrayList<>(); boolean ok = got.size() == k;
            for (int[] p : got) { sums.add((long) p[0] + p[1]); Integer c = pool.get(p[0] + "," + p[1]); if (c == null || c == 0) ok = false; else pool.put(p[0] + "," + p[1], c - 1); }
            ok = ok && sorted(sums).equals(exp);
            check(ok, "input", a, b, k, "expected sums", exp, "got", got);
        }
    }

    // 468 Validate IP Address: checks the two formats by hand, part by part
    static String ref468(String ip) {
        String[] v4 = ip.split("\\.", -1);
        if (v4.length == 4 && ip.indexOf(':') < 0) {
            boolean ok = true;
            for (String p : v4) {
                if (p.length() < 1 || p.length() > 3) { ok = false; break; }
                for (char c : p.toCharArray()) if (c < '0' || c > '9') ok = false;
                if (!ok) break;
                if (p.length() > 1 && p.charAt(0) == '0') ok = false;
                if (ok && Integer.parseInt(p) > 255) ok = false;
            }
            if (ok) return "IPv4";
        }
        String[] v6 = ip.split(":", -1);
        if (v6.length == 8 && ip.indexOf('.') < 0) {
            boolean ok = true;
            for (String p : v6) {
                if (p.length() < 1 || p.length() > 4) { ok = false; break; }
                for (char c : p.toCharArray()) if ("0123456789abcdefABCDEF".indexOf(c) < 0) ok = false;
            }
            if (ok) return "IPv6";
        }
        return "Neither";
    }
    static String gen468() {
        StringBuilder sb = new StringBuilder();
        int kind = ri(0, 3);
        if (kind == 0) { for (int i = 0; i < 4; i++) { if (i > 0) sb.append('.'); sb.append(rb() ? String.valueOf(ri(0, 300)) : rs(1, 3, "0123456789")); } }
        else if (kind == 1) { for (int i = 0; i < 8; i++) { if (i > 0) sb.append(':'); sb.append(rs(1, ri(0, 5) == 0 ? 5 : 4, "0123456789abcdefABCDEFg")); } }
        else if (kind == 2) sb.append(rs(1, 20, "0123456789aF.:"));
        else { for (int i = 0; i < 4; i++) { if (i > 0) sb.append('.'); sb.append(ri(0, 255)); } }
        String s = sb.toString();
        if (ri(0, 3) == 0 && s.length() > 0) {
            int at = ri(0, s.length() - 1);
            int op = ri(0, 2);
            String ch = String.valueOf("0.:aG9".charAt(ri(0, 5)));
            s = op == 0 ? s.substring(0, at) + ch + s.substring(at) : op == 1 ? s.substring(0, at) + s.substring(at + 1) : s + ch;
        }
        return s.isEmpty() ? "1" : s;
    }
    static void p468() {
        String[] fixed = {"1.1.1.1", "0.0.0.0", "255.255.255.255", "256.1.1.1", "1.1.1.01", "1.1.1", "1..1.1", ".1.1.1", "1.1.1.1:", "::::::::", "0:0:0:0:0:0:0:0",
            "2001:db8:85a3:0:0:8A2E:0370:7334", "2001:0db8:85a3::8A2E:037j:7334", "02001:0db8:85a3:0000:0000:8a2e:0370:7334", "1:1:1:1:1:1:1:1:", "12..33.4", "1e1.4.5.6"};
        for (String s : fixed) same(ref468(s), Layer1Problems.lc468ValidateIpAddress(s), s);
        for (int t = 0; t < 500; t++) { String s = gen468(); same(ref468(s), Layer1Problems.lc468ValidateIpAddress(s), s); }
    }

    // 722 Remove Comments: joins the lines with newlines, strips comments in one pass over the whole text, splits again and drops empty lines
    static List<String> ref722(String[] src) {
        String all = String.join("\n", src);
        StringBuilder out = new StringBuilder();
        boolean block = false;
        int i = 0;
        while (i < all.length()) {
            if (block) { if (all.startsWith("*/", i)) { block = false; i += 2; } else i++; }
            else if (all.startsWith("/*", i)) { block = true; i += 2; }
            else if (all.startsWith("//", i)) { while (i < all.length() && all.charAt(i) != '\n') i++; }
            else out.append(all.charAt(i++));
        }
        if (block) return null;
        List<String> res = new ArrayList<>();
        for (String line : out.toString().split("\n", -1)) if (!line.isEmpty()) res.add(line);
        return res;
    }
    static void p722() {
        int done = 0;
        for (int t = 0; done < 400 && t < 5000; t++) {
            String[] src = rsa(ri(1, 6), 1, 8, t % 2 == 0 ? "a/*" : "ab /*");
            List<String> exp = ref722(src);
            if (exp == null) continue;
            done++;
            same(exp, Layer1Problems.lc722RemoveComments(copy(src)), src);
        }
    }

    // 761 Special Binary String: breadth-first search over every string reachable by swapping two neighbouring special pieces
    static boolean special761(String s, int from, int to) {
        int bal = 0;
        for (int i = from; i < to; i++) { bal += s.charAt(i) == '1' ? 1 : -1; if (bal < 0) return false; }
        return bal == 0 && to > from;
    }
    static String ref761(String s) {
        Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>();
        seen.add(s); q.add(s); String best = s;
        int n = s.length();
        while (!q.isEmpty()) {
            String x = q.poll();
            if (x.compareTo(best) > 0) best = x;
            for (int i = 0; i < n; i++) for (int j = i + 2; j < n; j += 2) if (special761(x, i, j))
                for (int k = j + 2; k <= n; k += 2) if (special761(x, j, k)) {
                    String y = x.substring(0, i) + x.substring(j, k) + x.substring(i, j) + x.substring(k);
                    if (seen.add(y)) q.add(y);
                }
        }
        return best;
    }
    static void p761() {
        for (int t = 0; t < 250; t++) {
            int m = ri(1, t < 100 ? 4 : 6);
            StringBuilder sb = new StringBuilder(); int open = 0, used = 0;
            while (sb.length() < 2 * m) {
                if (used < m && (open == 0 || rb())) { sb.append('1'); open++; used++; } else { sb.append('0'); open--; }
            }
            String s = sb.toString();
            same(ref761(s), Layer1Problems.lc761SpecialBinaryString(s), s);
        }
    }

    // 782 Transform to Chessboard: breadth-first search over row swaps and column swaps until a chessboard shows up
    static boolean chess782(int[][] b) {
        int n = b.length;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) { if (r + 1 < n && b[r][c] == b[r + 1][c]) return false; if (c + 1 < n && b[r][c] == b[r][c + 1]) return false; }
        return true;
    }
    static long key782(int[][] b) { long k = 0; for (int[] row : b) for (int v : row) k = k * 2 + v; return k; }
    static int ref782(int[][] start) {
        int n = start.length;
        Map<Long, Integer> dist = new HashMap<>(); ArrayDeque<int[][]> q = new ArrayDeque<>();
        dist.put(key782(start), 0); q.add(start);
        while (!q.isEmpty()) {
            int[][] b = q.poll(); int d = dist.get(key782(b));
            if (chess782(b)) return d;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
                int[][] r = copy(b); int[] tmp = r[i]; r[i] = r[j]; r[j] = tmp;
                if (dist.putIfAbsent(key782(r), d + 1) == null) q.add(r);
                int[][] c = copy(b); for (int x = 0; x < n; x++) { int v = c[x][i]; c[x][i] = c[x][j]; c[x][j] = v; }
                if (dist.putIfAbsent(key782(c), d + 1) == null) q.add(c);
            }
        }
        return -1;
    }
    static void p782() {
        for (int t = 0; t < 160; t++) {
            int n = t < 158 ? ri(2, 4) : 5;
            int[][] b = new int[n][n];
            if (t % 4 == 0) b = grid(n, n, 0, 1);
            else {
                int[] rp = perm(n), cp = perm(n); int base = ri(0, 1);
                for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) b[r][c] = (rp[r] + cp[c] + base) % 2;
                if (t % 4 == 1) b[ri(0, n - 1)][ri(0, n - 1)] ^= 1;
            }
            same(ref782(b), Layer1Problems.lc782TransformToChessboard(copy(b)), b);
        }
    }

    // 810 Chalkboard XOR Game: plays the game out with memoised search over which numbers are left
    static boolean win810(int[] a, int mask, Map<Integer, Boolean> memo) {
        Boolean got = memo.get(mask); if (got != null) return got;
        int x = 0; for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) x ^= a[i];
        boolean w = x == 0;
        for (int i = 0; !w && i < a.length; i++) if ((mask >> i & 1) == 1 && !win810(a, mask & ~(1 << i), memo)) w = true;
        memo.put(mask, w);
        return w;
    }
    static void p810() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 10);
            int[] a = ia(n, 0, t < 150 ? 3 : 65535);
            same(win810(a, (1 << n) - 1, new HashMap<>()), Layer1Problems.lc810ChalkboardXorGame(copy(a)), a);
        }
    }

    // 816 Ambiguous Coordinates: tries every comma place and every decimal point, keeping numbers that read back unchanged in their shortest form
    static boolean ok816(String num) {
        return new java.math.BigDecimal(num).stripTrailingZeros().toPlainString().equals(num);
    }
    static List<String> forms816(String p) {
        List<String> out = new ArrayList<>();
        for (int d = 1; d <= p.length(); d++) { String f = d == p.length() ? p : p.substring(0, d) + "." + p.substring(d); if (ok816(f)) out.add(f); }
        return out;
    }
    static void p816() {
        for (int t = 0; t < 300; t++) {
            String digits = rs(2, t < 290 ? 8 : 10, t < 200 ? "01" : "0123456789");
            String s = "(" + digits + ")";
            List<String> exp = new ArrayList<>();
            for (int cut = 1; cut < digits.length(); cut++)
                for (String a : forms816(digits.substring(0, cut))) for (String b : forms816(digits.substring(cut))) exp.add("(" + a + ", " + b + ")");
            same(sortedStrings(exp), sortedStrings(Layer1Problems.lc816AmbiguousCoordinates(s)), s);
        }
    }

    // 828 Count Unique Characters of All Substrings of a Given String: counts letters seen once in every substring directly
    static void p828() {
        for (int t = 0; t < 300; t++) {
            String s = rs(1, 30, t < 100 ? "AB" : t < 200 ? "ABCDE" : "ABCDEFGHIJKLMNOPQRSTUVWXYZ");
            long exp = 0;
            for (int i = 0; i < s.length(); i++) { int[] cnt = new int[26]; int once = 0;
                for (int j = i; j < s.length(); j++) { int c = s.charAt(j) - 'A'; cnt[c]++; if (cnt[c] == 1) once++; else if (cnt[c] == 2) once--; exp += once; } }
            same(exp, Layer1Problems.lc828CountUniqueCharactersOfAllSubstringsOfAGivenString(s), s);
        }
    }

    // 829 Consecutive Numbers Sum: tries every starting number and adds terms until the sum reaches n; large n by counting odd divisors
    static void p829() {
        for (int n = 1; n <= 400; n++) {
            int ways = 0;
            for (int s = 1; s <= n; s++) { long sum = 0; for (int x = s; sum < n; x++) sum += x; if (sum == n) ways++; }
            same(ways, Layer1Problems.lc829ConsecutiveNumbersSum(n), n);
        }
        for (int t = 0; t < 100; t++) {
            int n = t == 0 ? 1_000_000_000 : ri(1, 1_000_000_000);
            int odd = 0; for (long d = 1; d * d <= n; d++) if (n % d == 0) { if (d % 2 == 1) odd++; long e = n / d; if (e != d && e % 2 == 1) odd++; }
            same(odd, Layer1Problems.lc829ConsecutiveNumbersSum(n), n);
        }
    }

    // 833 Find And Replace in String: marks where each matching source starts, then rebuilds the text in one pass
    static void p833() {
        int done = 0;
        for (int t = 0; done < 400 && t < 5000; t++) {
            String s = rs(1, 12, t % 2 == 0 ? "ab" : "abc");
            int k = ri(1, 5);
            int[] idx = new int[k]; String[] src = new String[k], tgt = new String[k];
            for (int i = 0; i < k; i++) {
                idx[i] = ri(0, s.length() - 1);
                int len = ri(1, Math.min(3, s.length() - idx[i] + 1));
                src[i] = rb() && idx[i] + len <= s.length() ? s.substring(idx[i], idx[i] + len) : rs(len, "abc");
                tgt[i] = rs(1, 4, "xyz");
            }
            int[] startAt = new int[s.length()]; Arrays.fill(startAt, -1);
            boolean[] covered = new boolean[s.length()]; boolean bad = false;
            for (int i = 0; i < k; i++) if (s.startsWith(src[i], idx[i])) {
                for (int p = idx[i]; p < idx[i] + src[i].length(); p++) { if (covered[p]) bad = true; covered[p] = true; }
                startAt[idx[i]] = i;
            }
            if (bad) continue;
            done++;
            StringBuilder exp = new StringBuilder();
            for (int p = 0; p < s.length(); ) {
                if (startAt[p] >= 0) { exp.append(tgt[startAt[p]]); p += src[startAt[p]].length(); } else exp.append(s.charAt(p++));
            }
            same(exp.toString(), Layer1Problems.lc833FindAndReplaceInString(s, copy(idx), copy(src), copy(tgt)), s, idx, src, tgt);
        }
    }

    // 840 Magic Squares In Grid: checks every 3 by 3 block for the digits 1 to 9 and all eight line sums of 15
    static void p840() {
        int[][] base = {{2, 7, 6}, {9, 5, 1}, {4, 3, 8}};
        for (int t = 0; t < 300; t++) {
            int r = ri(1, 10), c = ri(1, 10);
            int[][] g = grid(r, c, t < 100 ? 1 : 0, t < 100 ? 9 : 15);
            for (int e = 0; e < 3 && r >= 3 && c >= 3; e++) {
                int[][] m = copy(base);
                for (int z = ri(0, 3); z > 0; z--) { int[][] q = new int[3][3]; for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) q[j][2 - i] = m[i][j]; m = q; }
                if (rb()) for (int[] row : m) { int x = row[0]; row[0] = row[2]; row[2] = x; }
                int r0 = ri(0, r - 3), c0 = ri(0, c - 3);
                for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) g[r0 + i][c0 + j] = m[i][j];
                if (ri(0, 4) == 0) g[r0 + ri(0, 2)][c0 + ri(0, 2)] = ri(0, 15);
            }
            int exp = 0;
            for (int i = 0; i + 3 <= r; i++) for (int j = 0; j + 3 <= c; j++) {
                boolean ok = true; boolean[] seen = new boolean[16];
                for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) { int v = g[i + a][j + b]; if (v < 1 || v > 9 || seen[v]) ok = false; else seen[v] = true; }
                for (int a = 0; a < 3 && ok; a++) {
                    if (g[i + a][j] + g[i + a][j + 1] + g[i + a][j + 2] != 15) ok = false;
                    if (g[i][j + a] + g[i + 1][j + a] + g[i + 2][j + a] != 15) ok = false;
                }
                if (ok && g[i][j] + g[i + 1][j + 1] + g[i + 2][j + 2] == 15 && g[i][j + 2] + g[i + 1][j + 1] + g[i + 2][j] == 15) exp++;
            }
            same(exp, Layer1Problems.lc840MagicSquaresInGrid(copy(g)), g);
        }
    }

    // 891 Sum of Subsequence Widths: adds largest minus smallest over every non-empty subsequence
    static void p891() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 12);
            int[] a = ia(n, 1, t < 100 ? 3 : 100_000);
            long exp = 0;
            for (int mask = 1; mask < (1 << n); mask++) { int hi = Integer.MIN_VALUE, lo = Integer.MAX_VALUE; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { hi = Math.max(hi, a[i]); lo = Math.min(lo, a[i]); } exp += hi - lo; }
            same(exp % 1_000_000_007L, (long) Layer1Problems.lc891SumOfSubsequenceWidths(copy(a)), a);
        }
    }

    // 900 RLE Iterator: expands the runs into the plain list and walks a pointer through it
    static void p900() {
        for (int t = 0; t < 400; t++) {
            int runs = ri(1, 5);
            int[] enc = new int[2 * runs];
            List<Integer> flat = new ArrayList<>();
            for (int r = 0; r < runs; r++) { enc[2 * r] = ri(0, 5); enc[2 * r + 1] = ri(0, t < 100 ? 3 : 1_000_000_000); for (int c = 0; c < enc[2 * r]; c++) flat.add(enc[2 * r + 1]); }
            int[] calls = ia(ri(1, 8), 1, 6);
            if (t % 10 == 0) calls[ri(0, calls.length - 1)] = 1_000_000_000;
            int[] exp = new int[calls.length];
            long ptr = 0;
            for (int i = 0; i < calls.length; i++) {
                if (ptr + calls[i] > flat.size()) { exp[i] = -1; ptr = flat.size(); }
                else { ptr += calls[i]; exp[i] = flat.get((int) ptr - 1); }
            }
            same(exp, Layer1Problems.lc900RleIterator(copy(enc), copy(calls)), enc, calls);
        }
        for (int t = 0; t < 200; t++) {                       // huge runs: count items used so far and find the run holding the last one
            int runs = ri(1, 6);
            int[] enc = new int[2 * runs];
            for (int r = 0; r < runs; r++) { enc[2 * r] = rb() ? ri(0, 3) : ri(0, 1_000_000_000); enc[2 * r + 1] = ri(0, 1_000_000_000); }
            int[] calls = new int[ri(1, 8)];
            for (int i = 0; i < calls.length; i++) calls[i] = rb() ? ri(1, 3) : ri(1, 1_000_000_000);
            long total = 0; for (int r = 0; r < runs; r++) total += enc[2 * r];
            int[] exp = new int[calls.length];
            long used = 0;
            for (int i = 0; i < calls.length; i++) {
                if (used + calls[i] > total) { exp[i] = -1; used = total; continue; }
                used += calls[i];
                long pre = 0; for (int r = 0; r < runs; r++) { pre += enc[2 * r]; if (pre >= used) { exp[i] = enc[2 * r + 1]; break; } }
            }
            same(exp, Layer1Problems.lc900RleIterator(copy(enc), copy(calls)), enc, calls);
        }
    }

    // 927 Three Equal Parts: tries every pair of cuts; the method's cuts must be valid, or no cut may exist when it reports none
    static long val927(int[] a, int from, int to) { long v = 0; for (int i = from; i < to; i++) v = v * 2 + a[i]; return v; }
    static boolean fits927(int[] a, int i, int j) {
        int n = a.length;
        if (i < 0 || i + 1 >= j || j > n - 1) return false;
        long x = val927(a, 0, i + 1), y = val927(a, i + 1, j), z = val927(a, j, n);
        return x == y && y == z;
    }
    static void p927() {
        for (int t = 0; t < 400; t++) {
            int n = ri(3, 14);
            int[] a;
            if (t % 3 == 0) {
                int[] part = ia(ri(1, 4), 0, 1); List<Integer> l = new ArrayList<>();
                for (int r = 0; r < 3; r++) { for (int z = ri(0, 2); z > 0; z--) l.add(0); for (int v : part) l.add(v); }
                a = arr(l);
                if (a.length < 3) a = new int[]{0, 0, 0};
            } else a = ia(n, 0, t % 5 == 0 ? 0 : 1);
            boolean exists = false;
            for (int i = 0; i < a.length && !exists; i++) for (int j = i + 2; j < a.length; j++) if (fits927(a, i, j)) { exists = true; break; }
            int[] got = Layer1Problems.lc927ThreeEqualParts(copy(a));
            if (!exists) same(new int[]{-1, -1}, got, a);
            else check(got.length == 2 && fits927(a, got[0], got[1]), "input", a, "got invalid cuts", got);
        }
    }

    // 953 Verifying an Alien Dictionary: maps each word to the normal alphabet by its rank and compares neighbours as plain strings
    static void p953() {
        for (int t = 0; t < 400; t++) {
            int[] p = perm(26);
            StringBuilder ord = new StringBuilder(); for (int v : p) ord.append((char) ('a' + v));
            String order = ord.toString();
            String alpha = t < 200 ? order.substring(0, 3) : "abcdefghijklmnopqrstuvwxyz";
            String[] w = rsa(ri(1, 6), 1, t < 200 ? 4 : 20, alpha);
            if (t % 3 == 0) {
                String[] m = new String[w.length]; for (int i = 0; i < w.length; i++) m[i] = map953(w[i], order);
                Integer[] ix = new Integer[w.length]; for (int i = 0; i < ix.length; i++) ix[i] = i;
                Arrays.sort(ix, (x, y) -> m[x].compareTo(m[y]));
                String[] s2 = new String[w.length]; for (int i = 0; i < ix.length; i++) s2[i] = w[ix[i]]; w = s2;
            }
            boolean exp = true;
            for (int i = 1; i < w.length; i++) if (map953(w[i - 1], order).compareTo(map953(w[i], order)) > 0) exp = false;
            same(exp, Layer1Problems.lc953VerifyingAnAlienDictionary(copy(w), order), w, order);
        }
    }
    static String map953(String w, String order) { StringBuilder sb = new StringBuilder(); for (char c : w.toCharArray()) sb.append((char) ('a' + order.indexOf(c))); return sb.toString(); }

    // 999 Available Captures for Rook: walks from the rook in the four directions until something stops it
    static void p999() {
        for (int t = 0; t < 400; t++) {
            char[][] b = new char[8][8];
            for (int r = 0; r < 8; r++) for (int c = 0; c < 8; c++) { int x = ri(0, 9); b[r][c] = x < 6 ? '.' : x < 8 ? 'p' : 'B'; }
            int rr = ri(0, 7), rc = ri(0, 7); b[rr][rc] = 'R';
            int exp = 0;
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : dirs) {
                int r = rr + d[0], c = rc + d[1];
                while (r >= 0 && r < 8 && c >= 0 && c < 8 && b[r][c] == '.') { r += d[0]; c += d[1]; }
                if (r >= 0 && r < 8 && c >= 0 && c < 8 && b[r][c] == 'p') exp++;
            }
            same(exp, Layer1Problems.lc999AvailableCapturesForRook(copy(b)), b);
        }
    }

    // 1016 Binary String With Substrings Representing 1 To N: collects the value of every substring and checks 1 to n are all there
    static void p1016() {
        for (int t = 0; t < 400; t++) {
            String s = t < 350 ? rs(1, 12, t % 4 == 0 ? "1" : "01") : rs(1, 1000, "01");
            int n = t < 150 ? ri(1, 40) : t < 350 ? ri(1, 2000) : ri(1, 1_000_000_000);
            Set<Long> vals = new HashSet<>();
            for (int i = 0; i < s.length(); i++) { long v = 0; for (int j = i; j < s.length() && v <= n; j++) { v = v * 2 + (s.charAt(j) - '0'); if (v >= 1 && v <= n) vals.add(v); } }
            same(vals.size() == n, Layer1Problems.lc1016BinaryStringWithSubstringsRepresenting1ToN(s, n), s, n);
        }
        same(true, Layer1Problems.lc1016BinaryStringWithSubstringsRepresenting1ToN("1", 1), "1", 1);
    }

    // 1202 Smallest String With Swaps: breadth-first search over every string the swaps can reach
    static void p1202() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, 7);
            String s = rs(n, t < 100 ? "ab" : "abcd");
            int m = n < 2 ? 0 : ri(0, 6);
            List<List<Integer>> pairs = new ArrayList<>();
            for (int i = 0; i < m; i++) pairs.add(Arrays.asList(ri(0, n - 1), ri(0, n - 1)));
            Set<String> seen = new HashSet<>(); ArrayDeque<String> q = new ArrayDeque<>(); seen.add(s); q.add(s); String best = s;
            while (!q.isEmpty()) {
                String x = q.poll(); if (x.compareTo(best) < 0) best = x;
                for (List<Integer> p : pairs) { char[] c = x.toCharArray(); char z = c[p.get(0)]; c[p.get(0)] = c[p.get(1)]; c[p.get(1)] = z; String y = new String(c); if (seen.add(y)) q.add(y); }
            }
            same(best, Layer1Problems.lc1202SmallestStringWithSwaps(s, pairs), s, pairs);
        }
    }

    // 1353 Maximum Number of Events That Can Be Attended: memoised search day by day over which events were already attended
    static int ref1353(int[][] ev, int day, int first, int last, int mask, int[][] memo) {
        if (day > last) return 0;
        if (memo[day - first][mask] >= 0) return memo[day - first][mask];
        int best = ref1353(ev, day + 1, first, last, mask, memo);
        for (int i = 0; i < ev.length; i++) if ((mask >> i & 1) == 0 && ev[i][0] <= day && day <= ev[i][1])
            best = Math.max(best, 1 + ref1353(ev, day + 1, first, last, mask | 1 << i, memo));
        return memo[day - first][mask] = best;
    }
    static void p1353() {
        for (int t = 0; t < 250; t++) {
            int n = ri(1, 7), shift = t % 5 == 0 ? 99_990 : 0;
            int[][] ev = new int[n][];
            for (int i = 0; i < n; i++) { int s = ri(1, 8); ev[i] = new int[]{s + shift, Math.min(10, s + ri(0, 3)) + shift}; }
            int first = Integer.MAX_VALUE, last = 0; for (int[] e : ev) { first = Math.min(first, e[0]); last = Math.max(last, e[1]); }
            int[][] memo = new int[last - first + 1][1 << n]; for (int[] row : memo) Arrays.fill(row, -1);
            same(ref1353(ev, first, first, last, 0, memo), Layer1Problems.lc1353MaximumNumberOfEventsThatCanBeAttended(copy(ev)), ev);
        }
    }

    // 1395 Count Number of Teams: checks every triple in line order
    static void p1395() {
        for (int t = 0; t < 300; t++) {
            int n = ri(3, 40);
            int[] r = distinct(n, 1, t < 100 ? 50 : 100_000);
            int exp = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++)
                if ((r[i] < r[j] && r[j] < r[k]) || (r[i] > r[j] && r[j] > r[k])) exp++;
            same(exp, Layer1Problems.lc1395CountNumberOfTeams(copy(r)), r);
        }
    }

    // 1404 Number of Steps to Reduce a Number in Binary Representation to One: runs the steps on a big integer
    static void p1404() {
        for (int t = 0; t < 400; t++) {
            String s = "1" + rs(0, t < 200 ? 10 : 499, t % 7 == 0 ? "1" : "01");
            java.math.BigInteger v = new java.math.BigInteger(s, 2);
            int steps = 0;
            while (!v.equals(java.math.BigInteger.ONE)) { v = v.testBit(0) ? v.add(java.math.BigInteger.ONE) : v.shiftRight(1); steps++; }
            same(steps, Layer1Problems.lc1404NumberOfStepsToReduceANumberInBinaryRepresentationToOne(s), s);
        }
    }

    // 1405 Longest Happy String: the answer must be happy and within the counts; its length must match a memoised search for the longest possible
    static int ref1405(int[] left, int last, int run, int[] cap, int[] memo) {
        int key = (((left[0] * (cap[1] + 1) + left[1]) * (cap[2] + 1) + left[2]) * 4 + (last + 1)) * 3 + run;
        if (memo[key] >= 0) return memo[key];
        int best = 0;
        for (int c = 0; c < 3; c++) if (left[c] > 0 && !(c == last && run == 2)) {
            left[c]--; best = Math.max(best, 1 + ref1405(left, c, c == last ? run + 1 : 1, cap, memo)); left[c]++;
        }
        return memo[key] = best;
    }
    static void p1405() {
        for (int t = 0; t < 400; t++) {
            int a = ri(0, t < 300 ? 8 : 100), b = ri(0, t < 300 ? 8 : 100), c = ri(0, t < 300 ? 8 : 100);
            if (t % 5 == 0) { b = ri(0, 2); c = ri(0, 1); }
            if (a + b + c == 0) a = 1;
            String got = Layer1Problems.lc1405LongestHappyString(a, b, c);
            int ca = 0, cb = 0, cc = 0; boolean ok = true;
            for (int i = 0; i < got.length(); i++) {
                char ch = got.charAt(i);
                if (ch == 'a') ca++; else if (ch == 'b') cb++; else if (ch == 'c') cc++; else ok = false;
                if (i >= 2 && got.charAt(i - 1) == ch && got.charAt(i - 2) == ch) ok = false;
            }
            ok = ok && ca <= a && cb <= b && cc <= c;
            int best;
            if (t < 300) { int[] memo = new int[(a + 1) * (b + 1) * (c + 1) * 12]; Arrays.fill(memo, -1); best = ref1405(new int[]{a, b, c}, -1, 0, new int[]{a, b, c}, memo); }
            else { int[] x = {a, b, c}; Arrays.sort(x); best = x[2] <= 2L * (x[0] + x[1] + 1) ? a + b + c : 2 * (x[0] + x[1] + 1) + x[0] + x[1]; }
            check(ok && got.length() == best, "input", a, b, c, "longest", best, "got", got);
        }
    }

    // 1465 Maximum Area of a Piece of Cake After Horizontal and Vertical Cuts: lists every piece between neighbouring cuts and takes the largest area
    static void p1465() {
        for (int t = 0; t < 300; t++) {
            boolean big = t >= 200;
            int h = big ? ri(2, 1_000_000_000) : ri(2, 12), w = big ? ri(2, 1_000_000_000) : ri(2, 12);
            if (t == 200) { h = 1_000_000_000; w = 1_000_000_000; }
            int[] hc = distinct(ri(1, Math.min(h - 1, 6)), 1, h - 1), vc = distinct(ri(1, Math.min(w - 1, 6)), 1, w - 1);
            List<Integer> hs = list(hc), vs = list(vc); hs.add(0); hs.add(h); vs.add(0); vs.add(w);
            Collections.sort(hs); Collections.sort(vs);
            long best = 0;
            for (int i = 1; i < hs.size(); i++) for (int j = 1; j < vs.size(); j++) best = Math.max(best, (long) (hs.get(i) - hs.get(i - 1)) * (vs.get(j) - vs.get(j - 1)));
            same(best % 1_000_000_007L, (long) Layer1Problems.lc1465MaximumAreaOfAPieceOfCakeAfterHorizontalAndVerticalCuts(h, w, copy(hc), copy(vc)), h, w, hc, vc);
        }
    }

    

    // ---- 43 problems, Layer1Problems.java lines 3578 to 4192
    // 1470 Shuffle the Array: places nums[i] and nums[n+i] side by side, one after the other
    static void p1470() {
        for (int t = 0; t < 300; t++) {
            int n = t < 5 ? 1 : ri(1, t < 280 ? 20 : 500);
            int[] a = ia(2 * n, 1, 1000);
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < n; i++) { exp.add(a[i]); exp.add(a[n + i]); }
            same(exp, Layer1Problems.lc1470ShuffleTheArray(copy(a), n), a, n);
        }
    }

    // 1582 Special Positions in a Binary Matrix: checks each 1 against every cell of its row and column
    static void p1582() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, t < 250 ? 6 : 30), n = ri(1, t < 250 ? 6 : 30);
            int[][] g = grid(m, n, 0, 1);
            if (t % 7 == 0) g = grid(m, n, 0, 0);
            if (t % 11 == 0) { g = grid(m, n, 0, 0); for (int i = 0; i < Math.min(m, n); i++) g[i][i] = 1; }
            if (rb()) for (int[] r : g) for (int j = 0; j < n; j++) if (ri(0, 2) > 0) r[j] = 0;
            int exp = 0;
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
                if (g[r][c] != 1) continue;
                boolean ok = true;
                for (int k = 0; k < n; k++) if (k != c && g[r][k] == 1) ok = false;
                for (int k = 0; k < m; k++) if (k != r && g[k][c] == 1) ok = false;
                if (ok) exp++;
            }
            same(exp, Layer1Problems.lc1582SpecialPositionsInABinaryMatrix(copy(g)), g);
        }
    }

    // 1583 Count Unhappy Friends: for each person, scans the friends listed before the partner for a mutual wish
    static void p1583() {
        for (int t = 0; t < 300; t++) {
            int n = 2 * ri(1, t < 250 ? 4 : 20);
            int[][] pref = new int[n][];
            for (int x = 0; x < n; x++) {
                List<Integer> o = new ArrayList<>();
                for (int y = 0; y < n; y++) if (y != x) o.add(y);
                Collections.shuffle(o, rnd);
                pref[x] = arr(o);
            }
            int[] p = perm(n);
            int[][] pairs = new int[n / 2][];
            for (int i = 0; i < n / 2; i++) pairs[i] = rb() ? new int[]{p[2 * i], p[2 * i + 1]} : new int[]{p[2 * i + 1], p[2 * i]};
            int[] partner = new int[n];
            for (int[] q : pairs) { partner[q[0]] = q[1]; partner[q[1]] = q[0]; }
            int exp = 0;
            for (int x = 0; x < n; x++) {
                boolean unhappy = false;
                for (int i = 0; i < n - 1 && pref[x][i] != partner[x]; i++) {
                    int u = pref[x][i];
                    for (int j = 0; j < n - 1 && pref[u][j] != partner[u]; j++) if (pref[u][j] == x) unhappy = true;
                }
                if (unhappy) exp++;
            }
            same(exp, Layer1Problems.lc1583CountUnhappyFriends(n, copy(pref), copy(pairs)), n, pref, pairs);
        }
    }

    // 1588 Sum of All Odd Length Subarrays: adds up every odd-length run directly
    static void p1588() {
        for (int t = 0; t < 300; t++) {
            int n = t < 5 ? 1 : ri(1, 100);
            int[] a = t % 10 == 0 ? ia(n, 1000, 1000) : ia(n, 1, 1000);
            long exp = 0;
            for (int i = 0; i < n; i++) for (int j = i; j < n; j += 2) for (int k = i; k <= j; k++) exp += a[k];
            same(exp, Layer1Problems.lc1588SumOfAllOddLengthSubarrays(copy(a)), a);
        }
    }

    // 1606 Find Servers That Handled Most Number of Requests: walks the servers from i mod k for every request
    static void p1606() {
        for (int t = 0; t < 300; t++) {
            int k = ri(1, t < 200 ? 4 : 12);
            int len = ri(1, 40);
            int[] arrival = new int[len];
            int cur = 0;
            for (int i = 0; i < len; i++) { cur += ri(1, 4); arrival[i] = cur; }
            int[] load = ia(len, 1, t % 9 == 0 ? 1 : 15);
            if (t % 13 == 0) { load = ia(len, 999_000_000, 1_000_000_000); }
            long[] end = new long[k];
            int[] served = new int[k];
            for (int i = 0; i < len; i++)
                for (int j = 0; j < k; j++) {
                    int s = (i + j) % k;
                    if (end[s] <= arrival[i]) { end[s] = (long) arrival[i] + load[i]; served[s]++; break; }
                }
            int most = 0;
            for (int v : served) most = Math.max(most, v);
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < k; i++) if (served[i] == most) exp.add(i);
            same(exp, Layer1Problems.lc1606FindServersThatHandledMostNumberOfRequests(k, copy(arrival), copy(load)), k, arrival, load);
        }
    }

    // 1632 Rank Transform of a Matrix: raises ranks over all row and column pairs until nothing changes
    static void p1632() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 5), n = ri(1, 5);
            int[][] g = t % 10 == 0 ? grid(m, n, 7, 7) : grid(m, n, t % 3 == 0 ? -1_000_000_000 : -3, t % 3 == 0 ? 1_000_000_000 : 3);
            int[][] r = new int[m][n];
            for (int[] row : r) Arrays.fill(row, 1);
            boolean changed = true;
            while (changed) {
                changed = false;
                for (int a = 0; a < m * n; a++) for (int b = 0; b < m * n; b++) {
                    int r1 = a / n, c1 = a % n, r2 = b / n, c2 = b % n;
                    if (a == b || (r1 != r2 && c1 != c2)) continue;
                    int need = g[r1][c1] < g[r2][c2] ? r[r1][c1] + 1 : g[r1][c1] == g[r2][c2] ? r[r1][c1] : 0;
                    if (r[r2][c2] < need) { r[r2][c2] = need; changed = true; }
                }
            }
            same(r, Layer1Problems.lc1632RankTransformOfAMatrix(copy(g)), g);
        }
    }

    // 1680 Concatenation of Consecutive Binary Numbers: feeds the bits of 1..n one at a time, keeping the remainder
    static void p1680() {
        for (int t = 0; t < 300; t++) {
            int n = t < 20 ? t + 1 : t < 299 ? ri(1, 400) : 100000;
            long r = 0;
            for (int i = 1; i <= n; i++) {
                String b = Integer.toBinaryString(i);
                for (int j = 0; j < b.length(); j++) r = (r * 2 + (b.charAt(j) - '0')) % 1_000_000_007L;
            }
            same((int) r, Layer1Problems.lc1680ConcatenationOfConsecutiveBinaryNumbers(n), n);
        }
    }

    // 1739 Building Boxes: the most boxes f floor boxes can hold, then the least f that holds n
    static long cap1739(long f) {
        long k = 0;
        while ((k + 1) * (k + 2) / 2 <= f) k++;
        long extra = f - k * (k + 1) / 2, tetra = k * (k + 1) * (k + 2) / 6;
        return tetra + extra * (extra + 1) / 2;
    }
    static void p1739() {
        long f = 0;
        int n = 1;
        for (; n <= 3000; n++) {                       // every n in a row
            while (cap1739(f) < n) f++;
            same((int) f, Layer1Problems.lc1739BuildingBoxes(n), n);
        }
        for (int t = 0; t < 100; t++) {                // large n, the least f by binary search
            int big = t == 0 ? 1_000_000_000 : ri(3000, 1_000_000_000);
            long lo = 1, hi = 2_000_000;
            while (lo < hi) { long mid = (lo + hi) / 2; if (cap1739(mid) >= big) hi = mid; else lo = mid + 1; }
            same((int) lo, Layer1Problems.lc1739BuildingBoxes(big), big);
        }
    }

    // 1835 Find XOR Sum of All Pairs Bitwise AND: xors the AND of every pair
    static void p1835() {
        for (int t = 0; t < 300; t++) {
            int[] a = ia(1, t < 50 ? 3 : 30, 0, t % 2 == 0 ? 15 : 1_000_000_000), b = ia(1, 30, 0, t % 2 == 0 ? 15 : 1_000_000_000);
            int exp = 0;
            for (int x : a) for (int y : b) exp ^= x & y;
            same(exp, Layer1Problems.lc1835FindXorSumOfAllPairsBitwiseAnd(copy(a), copy(b)), a, b);
        }
    }

    // 1881 Maximum Value after Insertion: tries every insertion place and keeps the largest value
    static int cmp1881(String p, String q) {          // compares two integers written as text, same length
        boolean np = p.charAt(0) == '-', nq = q.charAt(0) == '-';
        if (np != nq) return np ? -1 : 1;
        int c = p.compareTo(q);
        return np ? -c : c;
    }
    static void p1881() {
        for (int t = 0; t < 400; t++) {
            String digits = rs(1, t < 300 ? 6 : 40, t % 5 == 0 ? "5" : "123456789");
            String n = rb() ? "-" + digits : digits;
            int x = ri(1, 9);
            String best = null;
            for (int i = n.charAt(0) == '-' ? 1 : 0; i <= n.length(); i++) {
                String c = n.substring(0, i) + x + n.substring(i);
                if (best == null || cmp1881(c, best) > 0) best = c;
            }
            same(best, Layer1Problems.lc1881MaximumValueAfterInsertion(n, x), n, x);
        }
    }

    // 1904 The Number of Full Rounds You Have Played: lists the quarter-hour rounds and counts those fully inside
    static String hm1904(int m) { return (m / 60 < 10 ? "0" : "") + m / 60 + ":" + (m % 60 < 10 ? "0" : "") + m % 60; }
    static void p1904() {
        for (int t = 0; t < 400; t++) {
            int in = t % 4 == 0 ? 15 * ri(0, 95) : ri(0, 1439), out = t % 3 == 0 ? 15 * ri(0, 95) : ri(0, 1439);
            if (t % 17 == 0) out = (in + ri(1, 14)) % 1440;
            if (in == out) out = (out + 1) % 1440;
            int end = out < in ? out + 1440 : out;
            int exp = 0;
            for (int s = 0; s + 15 <= 2 * 1440; s += 15) if (s >= in && s + 15 <= end) exp++;
            same(exp, Layer1Problems.lc1904TheNumberOfFullRoundsYouHavePlayed(hm1904(in), hm1904(out)), hm1904(in), hm1904(out));
        }
    }

    // 1921 Eliminate Maximum Number of Monsters: plays minute by minute, always shooting the closest-in-time monster
    static void p1921() {
        for (int t = 0; t < 300; t++) {
            int n = ri(1, t < 200 ? 6 : 40);
            int hi = t % 2 == 0 ? 8 : 100000;
            int[] d = ia(n, 1, hi), s = ia(n, 1, t % 3 == 0 ? 1 : hi);
            boolean[] dead = new boolean[n];
            int killed = 0;
            for (int minute = 0; killed < n; minute++) {
                boolean lost = false;
                for (int i = 0; i < n; i++) if (!dead[i] && d[i] - (long) s[i] * minute <= 0) lost = true;
                if (lost) break;
                int pick = -1;                       // smallest d/s, compared without division
                for (int i = 0; i < n; i++) if (!dead[i] && (pick < 0 || (long) d[i] * s[pick] < (long) d[pick] * s[i])) pick = i;
                dead[pick] = true;
                killed++;
            }
            same(killed, Layer1Problems.lc1921EliminateMaximumNumberOfMonsters(copy(d), copy(s)), d, s);
        }
    }

    // 1930 Unique Length-3 Palindromic Subsequences: collects every palindromic triple of positions in a set
    static void p1930() {
        for (int t = 0; t < 300; t++) {
            String s = rs(3, t < 200 ? 10 : 25, t % 3 == 0 ? "ab" : t % 3 == 1 ? "abcd" : "abcdefghijklmnopqrstuvwxyz");
            if (t % 25 == 0) s = rs(ri(3, 10), "z");
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) for (int k = j + 1; k < s.length(); k++)
                if (s.charAt(i) == s.charAt(k)) seen.add("" + s.charAt(i) + s.charAt(j) + s.charAt(k));
            same(seen.size(), Layer1Problems.lc1930UniqueLength3PalindromicSubsequences(s), s);
        }
    }

    // 1946 Largest Number After Mutating Substring: tries every substring (and none) and keeps the largest text
    static void p1946() {
        for (int t = 0; t < 400; t++) {
            String num = rs(1, t < 300 ? 7 : 25, t % 4 == 0 ? "012" : "0123456789");
            int[] ch = ia(10, 0, 9);
            if (t % 9 == 0) for (int i = 0; i < 10; i++) ch[i] = i;
            String best = num;
            for (int i = 0; i < num.length(); i++) for (int j = i; j < num.length(); j++) {
                StringBuilder b = new StringBuilder(num);
                for (int k = i; k <= j; k++) b.setCharAt(k, (char) ('0' + ch[num.charAt(k) - '0']));
                if (b.toString().compareTo(best) > 0) best = b.toString();
            }
            same(best, Layer1Problems.lc1946LargestNumberAfterMutatingSubstring(num, copy(ch)), num, ch);
        }
    }

    // 2028 Find Missing Observations: checks the answer adds up and uses dice faces, or that no answer can exist
    static void p2028() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 8), n = ri(1, 8), mean = ri(1, 6);
            int[] rolls = ia(m, 1, 6);
            long need = (long) mean * (m + n);
            for (int v : rolls) need -= v;
            boolean possible = need >= n && need <= 6L * n;
            int[] got = Layer1Problems.lc2028FindMissingObservations(copy(rolls), mean, n);
            if (!possible) { check(got.length == 0, "input", rolls, mean, n, "expected empty, got", got); continue; }
            boolean ok = got.length == n;
            long s = 0;
            for (int v : got) { s += v; ok &= v >= 1 && v <= 6; }
            check(ok && s == need, "input", rolls, mean, n, "got", got, "needed sum", need);
        }
    }

    // 2102 Sequentially Ordinal Rank Tracker: keeps every place in a list, sorts it and reads the i-th on each get
    static void p2102() {
        for (int t = 0; t < 200; t++) {
            int adds = ri(1, t < 150 ? 10 : 60);
            List<String> ops = new ArrayList<>();
            Set<String> used = new HashSet<>();
            int added = 0, gets = 0;
            List<String[]> places = new ArrayList<>();
            List<String> exp = new ArrayList<>();
            while (added < adds || gets < added) {
                boolean doAdd = added < adds && (gets == added || rb());
                if (doAdd) {
                    String name;
                    do { name = rs(1, 10, t % 2 == 0 ? "ab" : "abcxyz"); } while (!used.add(name));
                    int score = t % 5 == 0 ? 7 : ri(1, t % 3 == 0 ? 3 : 100000);
                    ops.add("add " + name + " " + score);
                    places.add(new String[]{name, String.valueOf(score)});
                    added++;
                } else {
                    List<String[]> s = new ArrayList<>(places);
                    s.sort((x, y) -> { int a = Integer.parseInt(x[1]), b = Integer.parseInt(y[1]); return a != b ? b - a : x[0].compareTo(y[0]); });
                    exp.add(s.get(gets)[0]);
                    ops.add("get");
                    gets++;
                }
                if (rnd.nextInt(10) == 0 && gets == added && added >= 1 && rb()) break;
            }
            String[] o = ops.toArray(new String[0]);
            same(exp, Layer1Problems.lc2102SequentiallyOrdinalRankTracker(copy(o)), (Object) o);
        }
    }

    // 2117 Abbreviating the Product of a Range: multiplies exactly with big integers and cuts the text by hand
    static java.math.BigInteger prod2117(int lo, int hi) {   // the exact product, halves multiplied together
        if (hi - lo < 8) { java.math.BigInteger p = java.math.BigInteger.ONE; for (int i = lo; i <= hi; i++) p = p.multiply(java.math.BigInteger.valueOf(i)); return p; }
        int mid = (lo + hi) / 2;
        return prod2117(lo, mid).multiply(prod2117(mid + 1, hi));
    }
    static void p2117() {
        for (int t = 0; t < 250; t++) {
            int left, right;
            if (t < 245) { left = ri(1, t < 100 ? 30 : 10000); right = Math.min(10000, left + ri(0, t < 200 ? 30 : 120)); }
            else if (t < 248) { left = ri(1, 10000); right = Math.min(10000, left + ri(0, 300)); }
            else { left = t == 248 ? 1 : 9400; right = t == 248 ? 600 : 10000; }
            String s = prod2117(left, right).toString();
            int z = 0;
            while (s.charAt(s.length() - 1 - z) == '0') z++;
            String core = s.substring(0, s.length() - z);
            String exp = core.length() > 10 ? core.substring(0, 5) + "..." + core.substring(core.length() - 5) + "e" + z : core + "e" + z;
            same(exp, Layer1Problems.lc2117AbbreviatingTheProductOfARange(left, right), left, right);
        }
    }

    // 2166 Design Bitset: a plain array of booleans, every operation done bit by bit
    static void p2166() {
        for (int t = 0; t < 250; t++) {
            int size = t < 10 ? 1 : ri(1, t < 200 ? 10 : 100);
            if (t == 249) size = 64;
            int len = ri(1, 60);
            boolean[] b = new boolean[size];
            String[] ops = new String[len];
            List<String> exp = new ArrayList<>();
            String[] kinds = {"fix", "unfix", "flip", "all", "one", "count", "toString"};
            for (int i = 0; i < len; i++) {
                String k = kinds[ri(0, 6)];
                if (k.equals("fix") || k.equals("unfix")) {
                    int idx = ri(0, size - 1);
                    ops[i] = k + " " + idx;
                    b[idx] = k.equals("fix");
                } else {
                    ops[i] = k;
                    int c = 0;
                    for (boolean v : b) if (v) c++;
                    if (k.equals("flip")) for (int j = 0; j < size; j++) b[j] = !b[j];
                    else if (k.equals("all")) exp.add(String.valueOf(c == size));
                    else if (k.equals("one")) exp.add(String.valueOf(c > 0));
                    else if (k.equals("count")) exp.add(String.valueOf(c));
                    else { StringBuilder sb = new StringBuilder(); for (boolean v : b) sb.append(v ? '1' : '0'); exp.add(sb.toString()); }
                }
            }
            same(exp, Layer1Problems.lc2166DesignBitset(size, copy(ops)), size, ops);
        }
    }

    // 2180 Count Integers With Even Digit Sum: adds the digits of each number from 1 to num
    static void p2180() {
        for (int k = 0; k < 400; k++) {
            int num = k < 300 ? k + 1 : k == 399 ? 1000 : ri(301, 1000);
            int exp = 0;
            for (int i = 1; i <= num; i++) { int s = 0; for (int x = i; x > 0; x /= 10) s += x % 10; if (s % 2 == 0) exp++; }
            same(exp, Layer1Problems.lc2180CountIntegersWithEvenDigitSum(num), num);
        }
    }

    // 2424 Longest Uploaded Prefix: on each question, counts up from 1 while the videos are there
    static void p2424() {
        for (int t = 0; t < 300; t++) {
            int n = t < 5 ? 1 : ri(1, t < 250 ? 10 : 200);
            int[] order = perm(n);
            int ups = ri(0, n);
            List<Integer> ops = new ArrayList<>();
            boolean[] have = new boolean[n + 2];
            List<Integer> exp = new ArrayList<>();
            int u = 0;
            ops.add(0);
            exp.add(0);
            while (u < ups) {
                if (rb()) { int v = order[u++] + 1; ops.add(v); have[v] = true; }
                else { ops.add(0); int p = 0; while (have[p + 1]) p++; exp.add(p); }
            }
            ops.add(0); int p = 0; while (have[p + 1]) p++; exp.add(p);
            int[] o = arr(ops);
            same(exp, Layer1Problems.lc2424LongestUploadedPrefix(n, copy(o)), n, o);
        }
    }

    // 2520 Count the Digits That Divide a Number: reads digits from the decimal text and tests each
    static void p2520() {
        for (int t = 0; t < 400; t++) {
            int num = t < 9 ? t + 1 : Integer.parseInt(rs(1, 9, t % 3 == 0 ? "12" : "123456789"));
            if (t == 399) num = 999_999_999;
            String s = String.valueOf(num);
            int exp = 0;
            for (char c : s.toCharArray()) if (num % (c - '0') == 0) exp++;
            same(exp, Layer1Problems.lc2520CountTheDigitsThatDivideANumber(num), num);
        }
    }

    // 2575 Find the Divisibility Array of a String: takes each prefix as a big integer and tests divisibility
    static void p2575() {
        for (int t = 0; t < 300; t++) {
            String w = rs(1, t < 200 ? 12 : 60, t % 4 == 0 ? "0" : "0123456789");
            int m = t % 5 == 0 ? ri(1, 10) : t % 5 == 1 ? 1_000_000_000 - ri(0, 10) : ri(1, 1_000_000_000);
            int[] exp = new int[w.length()];
            java.math.BigInteger bm = java.math.BigInteger.valueOf(m);
            for (int i = 0; i < w.length(); i++) exp[i] = new java.math.BigInteger(w.substring(0, i + 1)).mod(bm).signum() == 0 ? 1 : 0;
            same(exp, Layer1Problems.lc2575FindTheDivisibilityArrayOfAString(w, m), w, m);
        }
    }

    // 2579 Count Total Number of Colored Cells: grows the shape on a grid for small n, the square sum for large n
    static void p2579() {
        int sz = 81, mid = 40;
        boolean[][] g = new boolean[sz][sz];
        g[mid][mid] = true;
        for (int n = 1; n <= 40; n++) {
            int cnt = 0;
            for (boolean[] r : g) for (boolean v : r) if (v) cnt++;
            same((long) cnt, Layer1Problems.lc2579CountTotalNumberOfColoredCells(n), n);
            boolean[][] h = new boolean[sz][sz];
            for (int r = 1; r < sz - 1; r++) for (int c = 1; c < sz - 1; c++)
                h[r][c] = g[r][c] || g[r - 1][c] || g[r + 1][c] || g[r][c - 1] || g[r][c + 1];
            g = h;
        }
        for (int t = 0; t < 200; t++) {
            int n = t == 0 ? 100000 : ri(41, 100000);
            long exp = (long) n * n + (long) (n - 1) * (n - 1);
            same(exp, Layer1Problems.lc2579CountTotalNumberOfColoredCells(n), n);
        }
    }

    // 2661 First Completely Painted Row or Column: paints step by step and rescans every row and column
    static void p2661() {
        for (int t = 0; t < 300; t++) {
            int m = ri(1, 6), n = ri(1, 6);
            int[] vals = perm(m * n);
            int[][] mat = new int[m][n];
            for (int i = 0; i < m * n; i++) mat[i / n][i % n] = vals[i] + 1;
            int[] arr = perm(m * n);
            for (int i = 0; i < arr.length; i++) arr[i]++;
            boolean[][] painted = new boolean[m][n];
            int exp = -1;
            for (int i = 0; i < arr.length && exp < 0; i++) {
                for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (mat[r][c] == arr[i]) painted[r][c] = true;
                for (int r = 0; r < m; r++) { boolean all = true; for (int c = 0; c < n; c++) all &= painted[r][c]; if (all) exp = i; }
                for (int c = 0; c < n; c++) { boolean all = true; for (int r = 0; r < m; r++) all &= painted[r][c]; if (all) exp = i; }
            }
            same(exp, Layer1Problems.lc2661FirstCompletelyPaintedRowOrColumn(copy(arr), copy(mat)), arr, mat);
        }
    }

    // 2790 Maximum Number of Groups With Increasing Length: searches every way to fill groups of sizes k, k-1, ..., 1
    static boolean fill2790(int[] cap, int size, int from, int left, Map<String, Boolean> memo) {
        if (size == 0) return true;
        if (left == 0) return fill2790(cap, size - 1, 0, size - 1, memo);
        String key = Arrays.toString(cap) + size + "," + from + "," + left;
        Boolean b = memo.get(key);
        if (b != null) return b;
        boolean ok = false;
        for (int i = from; i < cap.length && !ok; i++) if (cap[i] > 0) {
            cap[i]--;
            ok = fill2790(cap, size, i + 1, left - 1, memo);
            cap[i]++;
        }
        memo.put(key, ok);
        return ok;
    }
    static void p2790() {
        for (int t = 0; t < 300; t++) {
            int[] u = ia(1, 5, 1, t % 3 == 0 ? 2 : 6);
            if (t % 20 == 0) u = ia(ri(1, 5), 1_000_000_000, 1_000_000_000);
            int exp = 0;
            for (int k = 1; k <= u.length; k++) {
                int[] cap = new int[u.length];
                for (int i = 0; i < u.length; i++) cap[i] = Math.min(u[i], k);
                if (fill2790(cap, k, 0, k, new HashMap<>())) exp = k;
            }
            same(exp, Layer1Problems.lc2790MaximumNumberOfGroupsWithIncreasingLength(copy(u)), u);
        }
    }

    // 2894 Divisible and Non-divisible Sums Difference: one pass adding or taking away each number
    static void p2894() {
        for (int t = 0; t < 400; t++) {
            int n = t < 20 ? ri(1, 5) : ri(1, 1000), m = t % 10 == 0 ? 1 : ri(1, 1000);
            int exp = 0;
            for (int i = 1; i <= n; i++) exp += i % m == 0 ? -i : i;
            same(exp, Layer1Problems.lc2894DivisibleAndNonDivisibleSumsDifference(n, m), n, m);
        }
    }

    // 2917 Find the K-or of an Array: counts each bit across the numbers with shifts
    static void p2917() {
        for (int t = 0; t < 400; t++) {
            int[] a = ia(1, t < 200 ? 6 : 50, 0, 15);
            if (t % 2 == 1) for (int i = 0; i < a.length; i++) a[i] = (int) rl(0, Integer.MAX_VALUE);
            if (t % 25 == 0) Arrays.fill(a, Integer.MAX_VALUE);
            int k = ri(1, a.length);
            int exp = 0;
            for (int b = 0; b < 32; b++) { int c = 0; for (int x : a) if (((x >>> b) & 1) == 1) c++; if (c >= k) exp |= 1 << b; }
            same(exp, Layer1Problems.lc2917FindTheKOrOfAnArray(copy(a), k), a, k);
        }
    }

    // 2946 Matrix Similarity After Cyclic Shifts: performs all k shifts one step at a time and compares
    static void p2946() {
        for (int t = 0; t < 400; t++) {
            int m = ri(1, 5), n = ri(1, 6), k = ri(1, 50);
            int[][] g = grid(m, n, 1, t % 3 == 0 ? 2 : 25);
            if (t % 4 == 0) {                                  // rows with a period, so some answers are true
                int p = ri(1, n);
                for (int[] r : g) for (int j = p; j < n; j++) r[j] = r[j % p];
            }
            int[][] h = copy(g);
            for (int s = 0; s < k; s++)
                for (int r = 0; r < m; r++) {
                    int[] row = h[r], nr = new int[n];
                    for (int j = 0; j < n; j++) { if (r % 2 == 0) nr[j] = row[(j + 1) % n]; else nr[(j + 1) % n] = row[j]; }
                    h[r] = nr;
                }
            same(Arrays.deepEquals(g, h), Layer1Problems.lc2946MatrixSimilarityAfterCyclicShifts(copy(g), k), g, k);
        }
    }

    // 3001 Minimum Moves to Capture The Queen: searches all positions of the two white pieces breadth first
    static int bfs3001(int a, int b, int c, int d, int e, int f) {
        int[] dist = new int[64 * 64];
        Arrays.fill(dist, -1);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        int start = ((a - 1) * 8 + (b - 1)) * 64 + (c - 1) * 8 + (d - 1);
        dist[start] = 0;
        q.add(start);
        int[][] rookDirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}, bishopDirs = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        while (!q.isEmpty()) {
            int s = q.poll();
            int rr = s / 64 / 8, rc = s / 64 % 8, br = s % 64 / 8, bc = s % 64 % 8;
            for (int piece = 0; piece < 2; piece++) {
                int pr = piece == 0 ? rr : br, pc = piece == 0 ? rc : bc, or = piece == 0 ? br : rr, oc = piece == 0 ? bc : rc;
                for (int[] dir : piece == 0 ? rookDirs : bishopDirs) {
                    for (int x = pr + dir[0], y = pc + dir[1]; x >= 0 && x < 8 && y >= 0 && y < 8; x += dir[0], y += dir[1]) {
                        if (x == or && y == oc) break;
                        if (x == e - 1 && y == f - 1) return dist[s] + 1;
                        int ns = piece == 0 ? (x * 8 + y) * 64 + br * 8 + bc : (rr * 8 + rc) * 64 + x * 8 + y;
                        if (dist[ns] < 0) { dist[ns] = dist[s] + 1; q.add(ns); }
                    }
                }
            }
        }
        return -1;
    }
    static void p3001() {
        for (int t = 0; t < 300; t++) {
            int[] v = new int[6];
            do {
                for (int i = 0; i < 6; i++) v[i] = ri(1, 8);
                if (t % 3 == 0) { v[2] = v[0] + ri(-2, 2); v[4] = v[0]; v[3] = ri(1, 8); }          // often on one line
                if (t % 3 == 1) { int dd = ri(1, 3); v[0] = v[2] + dd; v[1] = v[3] + dd; v[4] = v[2] + 2 * dd; v[5] = v[3] + 2 * dd; }
                for (int i = 0; i < 6; i++) v[i] = Math.max(1, Math.min(8, v[i]));
            } while ((v[0] == v[2] && v[1] == v[3]) || (v[0] == v[4] && v[1] == v[5]) || (v[2] == v[4] && v[3] == v[5]));
            same(bfs3001(v[0], v[1], v[2], v[3], v[4], v[5]),
                 Layer1Problems.lc3001MinimumMovesToCaptureTheQueen(v[0], v[1], v[2], v[3], v[4], v[5]), v);
        }
    }

    // 3099 Harshad Number: the digit sum from the text of x
    static void p3099() {
        for (int x = 1; x <= 100; x++) {
            int s = 0;
            for (char ch : String.valueOf(x).toCharArray()) s += ch - '0';
            same(x % s == 0 ? s : -1, Layer1Problems.lc3099HarshadNumber(x), x);
        }
    }

    // 3108 Minimum Cost Walk in Weighted Graph: explores every (node, AND so far) state a walk can reach
    static void p3108() {
        for (int t = 0; t < 300; t++) {
            int n = ri(2, 7), m = ri(0, t < 200 ? 8 : 12);
            int[][] e = edges(n, m, false);
            int[][] edges = new int[m][];
            for (int i = 0; i < m; i++) edges[i] = new int[]{e[i][0], e[i][1], t % 4 == 0 ? ri(0, 100000) : ri(0, 15)};
            int qn = ri(1, 6);
            int[][] qs = new int[qn][];
            for (int i = 0; i < qn; i++) { int s = ri(0, n - 1), d = ri(0, n - 1); while (d == s) d = ri(0, n - 1); qs[i] = new int[]{s, d}; }
            int[] exp = new int[qn];
            for (int i = 0; i < qn; i++) {
                Set<Long> seen = new HashSet<>();
                ArrayDeque<long[]> dq = new ArrayDeque<>();
                for (int[] x : edges) {
                    if (x[0] == qs[i][0]) { long[] st = {x[1], x[2]}; if (seen.add(st[0] * 1_000_000L + st[1])) dq.add(st); }
                    if (x[1] == qs[i][0]) { long[] st = {x[0], x[2]}; if (seen.add(st[0] * 1_000_000L + st[1])) dq.add(st); }
                }
                long best = -1;
                while (!dq.isEmpty()) {
                    long[] st = dq.poll();
                    if (st[0] == qs[i][1] && (best < 0 || st[1] < best)) best = st[1];
                    for (int[] x : edges) {
                        long nx = x[0] == st[0] ? x[1] : x[1] == st[0] ? x[0] : -1;
                        if (nx < 0) continue;
                        long nv = st[1] & x[2];
                        if (seen.add(nx * 1_000_000L + nv)) dq.add(new long[]{nx, nv});
                    }
                }
                exp[i] = (int) best;
            }
            same(exp, Layer1Problems.lc3108MinimumCostWalkInWeightedGraph(n, copy(edges), copy(qs)), n, edges, qs);
        }
    }

    // 3121 Count the Number of Special Characters II: for each letter, compares every small copy with every capital copy
    static void p3121() {
        for (int t = 0; t < 400; t++) {
            String w = rs(1, t < 300 ? 10 : 60, t % 3 == 0 ? "aAbB" : t % 3 == 1 ? "abcABC" : "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
            int exp = 0;
            for (char lo = 'a'; lo <= 'z'; lo++) {
                char up = Character.toUpperCase(lo);
                boolean hasLo = false, hasUp = false, ok = true;
                for (int i = 0; i < w.length(); i++) {
                    if (w.charAt(i) == lo) hasLo = true;
                    if (w.charAt(i) == up) hasUp = true;
                    for (int j = 0; j < i; j++) if (w.charAt(j) == up && w.charAt(i) == lo) ok = false;
                }
                if (hasLo && hasUp && ok) exp++;
            }
            same(exp, Layer1Problems.lc3121CountTheNumberOfSpecialCharactersII(w), w);
        }
    }

    // 3151 Special Array I: compares the remainders mod 2 of each neighbouring pair
    static void p3151() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, t < 300 ? 6 : 100);
            int[] a = ia(n, 1, 100);
            if (t % 2 == 0) { int start = ri(0, 1); for (int i = 0; i < n; i++) a[i] = 2 * ri(0, 49) + 1 - ((i + start) % 2); }   // alternating parity
            if (t % 2 == 0 && rb()) a[ri(0, n - 1)] = ri(1, 100);
            boolean exp = true;
            for (int i = 0; i + 1 < n; i++) if (a[i] % 2 == a[i + 1] % 2) exp = false;
            same(exp, Layer1Problems.lc3151SpecialArrayI(copy(a)), a);
        }
    }

    // 3158 Find the XOR of Numbers Which Appear Twice: counts each value and xors those seen two times
    static void p3158() {
        for (int t = 0; t < 400; t++) {
            int kinds = ri(1, 25);
            int[] vals = distinct(kinds, 1, 50);
            List<Integer> l = new ArrayList<>();
            for (int v : vals) { l.add(v); if (t % 10 == 0 || rb()) l.add(v); }
            if (t % 10 == 5) { l.clear(); for (int v : vals) l.add(v); }
            Collections.shuffle(l, rnd);
            int[] a = arr(l);
            int[] cnt = new int[51];
            for (int v : a) cnt[v]++;
            int exp = 0;
            for (int v = 1; v <= 50; v++) if (cnt[v] == 2) exp ^= v;
            same(exp, Layer1Problems.lc3158FindTheXorOfNumbersWhichAppearTwice(copy(a)), a);
        }
    }

    // 3271 Hash Divided String: sums letter places of each piece with the char arithmetic
    static void p3271() {
        for (int t = 0; t < 300; t++) {
            int k = ri(1, t < 200 ? 5 : 100), pieces = ri(1, Math.max(1, Math.min(10, 1000 / k)));
            String s = rs(k * pieces, t % 5 == 0 ? "z" : "abcdefghijklmnopqrstuvwxyz");
            StringBuilder exp = new StringBuilder();
            for (int g = 0; g < pieces; g++) {
                int sum = 0;
                for (int j = 0; j < k; j++) sum += s.charAt(g * k + j) - 'a';
                exp.append((char) ('a' + sum % 26));
            }
            same(exp.toString(), Layer1Problems.lc3271HashDividedString(s, k), s, k);
        }
    }

    // 3345 Smallest Divisible Digit Product I: counts up from n multiplying digits from the text
    static void p3345() {
        for (int n = 1; n <= 100; n++) for (int tt = 1; tt <= 10; tt++) {
            int x = n;
            while (true) {
                long p = 1;
                for (char ch : String.valueOf(x).toCharArray()) p *= ch - '0';
                if (p % tt == 0) break;
                x++;
            }
            same(x, Layer1Problems.lc3345SmallestDivisibleDigitProductI(n, tt), n, tt);
        }
    }

    // 3378 Count Connected Components in LCM Graph: tests every pair's lcm and joins with its own union-find
    static int find3378(int[] p, int x) { while (p[x] != x) x = p[x] = p[p[x]]; return x; }
    static void p3378() {
        for (int t = 0; t < 300; t++) {
            int thr = t % 10 == 0 ? ri(1, 3) : ri(1, t < 292 ? 40 : 200000);
            int n = ri(1, t < 292 ? 12 : 40);
            int hi = t % 7 == 0 ? 1_000_000_000 : Math.min(1_000_000_000, 2 * thr + 5);
            int[] a = distinct(Math.min(n, hi), 1, hi);
            int[] p = new int[a.length];
            for (int i = 0; i < p.length; i++) p[i] = i;
            int groups = a.length;
            for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) {
                long g = java.math.BigInteger.valueOf(a[i]).gcd(java.math.BigInteger.valueOf(a[j])).longValue();
                long lcm = (long) a[i] / g * a[j];
                if (lcm <= thr) { int x = find3378(p, i), y = find3378(p, j); if (x != y) { p[x] = y; groups--; } }
            }
            same(groups, Layer1Problems.lc3378CountConnectedComponentsInLcmGraph(copy(a), thr), a, thr);
        }
    }

    // 3379 Transformed Array: walks step by step round the circle, forward or back
    static void p3379() {
        for (int t = 0; t < 400; t++) {
            int n = t < 10 ? 1 : ri(1, t < 300 ? 6 : 100);
            int[] a = ia(n, -100, 100);
            if (t % 9 == 0) Arrays.fill(a, 0);
            int[] exp = new int[n];
            for (int i = 0; i < n; i++) {
                int pos = i;
                for (int s = 0; s < Math.abs(a[i]); s++) pos = a[i] > 0 ? (pos + 1) % n : (pos - 1 + n) % n;
                exp[i] = a[pos];
            }
            same(exp, Layer1Problems.lc3379TransformedArray(copy(a)), a);
        }
    }

    // 3417 Zigzag Grid Traversal With Skip: builds the whole zigzag walk, then keeps places 0, 2, 4, ...
    static void p3417() {
        for (int t = 0; t < 300; t++) {
            int m = ri(2, t < 250 ? 5 : 50), n = ri(2, t < 250 ? 5 : 50);
            int[][] g = grid(m, n, 1, 2500);
            List<Integer> walk = new ArrayList<>();
            for (int r = 0; r < m; r++) {
                if (r % 2 == 0) for (int c = 0; c < n; c++) walk.add(g[r][c]);
                else for (int c = n - 1; c >= 0; c--) walk.add(g[r][c]);
            }
            List<Integer> exp = new ArrayList<>();
            for (int i = 0; i < walk.size(); i += 2) exp.add(walk.get(i));
            same(exp, Layer1Problems.lc3417ZigzagGridTraversalWithSkip(copy(g)), g);
        }
    }

    // 3550 Smallest Index With Digit Sum Equal to Index: the first index whose value's digits add up to it
    static void p3550() {
        for (int t = 0; t < 400; t++) {
            int n = t < 5 ? 1 : ri(1, t < 300 ? 12 : 100);
            int[] a = ia(n, 0, t % 3 == 0 ? 30 : 1000);
            int exp = -1;
            for (int i = 0; i < n && exp < 0; i++) { int s = 0; for (char ch : String.valueOf(a[i]).toCharArray()) s += ch - '0'; if (s == i) exp = i; }
            same(exp, Layer1Problems.lc3550SmallestIndexWithDigitSumEqualToIndex(copy(a)), a);
        }
    }

    // 3607 Power Grid Maintenance: answers each check by a fresh search of the station's grid
    static void p3607() {
        for (int t = 0; t < 300; t++) {
            int c = t < 5 ? 1 : ri(1, t < 250 ? 8 : 40);
            int maxE = c * (c - 1) / 2;
            int m = ri(0, Math.min(maxE, t < 250 ? 8 : 40));
            Set<Long> used = new HashSet<>();
            int[][] con = new int[m][];
            for (int i = 0; i < m; i++) {
                int u, v;
                do { u = ri(1, c); v = ri(1, c); } while (u == v || used.contains((long) Math.min(u, v) * 1000 + Math.max(u, v)));
                used.add((long) Math.min(u, v) * 1000 + Math.max(u, v));
                con[i] = rb() ? new int[]{u, v} : new int[]{v, u};
            }
            int qn = ri(1, 20);
            int[][] qs = new int[qn][];
            for (int i = 0; i < qn; i++) qs[i] = new int[]{ri(1, 2), ri(1, c)};
            boolean[] off = new boolean[c + 1];
            List<Integer> exp = new ArrayList<>();
            for (int[] q : qs) {
                if (q[0] == 2) { off[q[1]] = true; continue; }
                if (!off[q[1]]) { exp.add(q[1]); continue; }
                boolean[] vis = new boolean[c + 1];
                ArrayDeque<Integer> dq = new ArrayDeque<>();
                vis[q[1]] = true; dq.add(q[1]);
                int best = -1;
                while (!dq.isEmpty()) {
                    int x = dq.poll();
                    if (!off[x] && (best < 0 || x < best)) best = x;
                    for (int[] e : con) {
                        int y = e[0] == x ? e[1] : e[1] == x ? e[0] : -1;
                        if (y > 0 && !vis[y]) { vis[y] = true; dq.add(y); }
                    }
                }
                exp.add(best);
            }
            same(exp, Layer1Problems.lc3607PowerGridMaintenance(c, copy(con), copy(qs)), c, con, qs);
        }
    }

    // 3608 Minimum Time for K Connected Components: tries 0 and every edge time, counting groups after the removals
    static int groups3608(int n, int[][] edges, long t) {
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i;
        int g = n;
        for (int[] e : edges) if (e[2] > t) { int x = find3378(p, e[0]), y = find3378(p, e[1]); if (x != y) { p[x] = y; g--; } }
        return g;
    }
    static void p3608() {
        for (int t = 0; t < 300; t++) {
            int n = t < 5 ? 1 : ri(1, t < 250 ? 7 : 30);
            int maxE = n * (n - 1) / 2;
            int m = ri(0, Math.min(maxE, t < 250 ? 10 : 50));
            Set<Long> used = new HashSet<>();
            int[][] ed = new int[m][];
            for (int i = 0; i < m; i++) {
                int u, v;
                do { u = ri(0, n - 1); v = ri(0, n - 1); } while (u == v || used.contains((long) Math.min(u, v) * 1000 + Math.max(u, v)));
                used.add((long) Math.min(u, v) * 1000 + Math.max(u, v));
                ed[i] = new int[]{u, v, t % 3 == 0 ? ri(1, 4) : ri(1, 1_000_000_000)};
            }
            int k = ri(1, n);
            List<Long> cands = new ArrayList<>();
            cands.add(0L);
            for (int[] e : ed) cands.add((long) e[2]);
            Collections.sort(cands);
            long exp = -1;
            for (long c : cands) if (groups3608(n, ed, c) >= k) { exp = c; break; }
            same(exp, Layer1Problems.lc3608MinimumTimeForKConnectedComponents(n, copy(ed), k), n, ed, k);
        }
    }

    // 3622 Check Divisibility by Digit Sum and Product: digit sum and product from the text of n
    static void p3622() {
        for (int t = 0; t < 500; t++) {
            int n = t < 200 ? t + 1 : t == 499 ? 1_000_000 : ri(1, 1_000_000);
            long s = 0, p = 1;
            for (char ch : String.valueOf(n).toCharArray()) { s += ch - '0'; p *= ch - '0'; }
            same(n % (s + p) == 0, Layer1Problems.lc3622CheckDivisibilityByDigitSumAndProduct(n), n);
        }
    }

    
    // ==== END PROBLEMS
}
