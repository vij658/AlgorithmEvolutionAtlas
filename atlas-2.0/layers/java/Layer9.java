import java.util.*;
import java.util.function.*;

// Layer 9: the last turn of each rule. A path priced by its worst step, a pattern that repeats, palindromes counted.
public class Layer9 {

    // The price of one step on a grid, from one cell number to the next.
    public interface StepCost { long cost(int from, int to); }

    // @block I-A0293 Path with minimum effort
    // The heap search with the sum replaced by the largest step: a path's price is its worst step, and the heap
    // still settles the cheapest state first. Returns the price from the top left to the bottom right.
    public static long bottleneckGrid(int rows, int cols, StepCost step) {
        long inf = Long.MAX_VALUE / 4;
        long[] best = new long[rows * cols];
        Arrays.fill(best, inf);
        best[0] = 0;
        PriorityQueue<long[]> heap = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        heap.add(new long[]{0, 0});
        while (!heap.isEmpty()) {
            long[] top = heap.poll();
            int v = (int) top[1];
            if (top[0] > best[v]) continue;
            if (v == rows * cols - 1) return top[0];
            int i = Layer1.rowOf(v, cols), j = Layer1.colOf(v, cols);
            for (int[] d : Layer1.steps4()) {
                int ni = i + d[0], nj = j + d[1];
                if (!Layer1.inside(ni, nj, rows, cols)) continue;
                int u = Layer1.cell(ni, nj, cols);
                long price = Math.max(top[0], step.cost(v, u));
                if (price < best[u]) { best[u] = price; heap.add(new long[]{price, u}); }
            }
        }
        return best[rows * cols - 1];
    }
    public static long minimumEffort(int[][] h) {
        int c = h[0].length;
        return Layer9.bottleneckGrid(h.length, c, (a, b) -> Math.abs(h[a / c][a % c] - h[b / c][b % c]));
    }
    // The other road: guess the limit, and check with a plain search over the steps that stay inside it.
    public static long effortBySearch(int[][] h) {
        int r = h.length, c = h[0].length;
        return Layer4.smallestEnough(0, 1_000_000, limit -> {
            List<List<Integer>> adj = new ArrayList<>();
            for (int v = 0; v < r * c; v++) {
                adj.add(new ArrayList<>());
                for (int[] d : Layer1.steps4()) {
                    int ni = v / c + d[0], nj = v % c + d[1];
                    if (Layer1.inside(ni, nj, r, c) && Math.abs(h[v / c][v % c] - h[ni][nj]) <= limit) adj.get(v).add(Layer1.cell(ni, nj, c));
                }
            }
            return Layer6.unweightedDistances(adj, 0)[r * c - 1] >= 0;
        });
    }
    // On a grid of cell prices, the worst cell on the best route never tops the cheapest total route.
    public static boolean bottleneckAtMostSum(int[][] g) {
        int c = g[0].length;
        return Layer9.bottleneckGrid(g.length, c, (a, b) -> g[b / c][b % c]) <= Layer8.gridCheapest(g) - g[0][0];
    }

    // @block I-A0430 Minimum falling path
    // The falling table on a square grid, and the columns of one cheapest fall read back from the table.
    public static long minFallingPath(int[][] square) {
        if (square.length != square[0].length) throw new IllegalArgumentException("the grid must be square");
        return Layer8.fallingPathSum(square);
    }
    public static int[] fallingRoute(int[][] g) {
        int n = g.length, m = g[0].length;
        long[][] best = new long[n][m];
        for (int j = 0; j < m; j++) best[n - 1][j] = g[n - 1][j];
        for (int i = n - 2; i >= 0; i--) for (int j = 0; j < m; j++) {
            long b = best[i + 1][j];
            if (j > 0) b = Math.min(b, best[i + 1][j - 1]);
            if (j + 1 < m) b = Math.min(b, best[i + 1][j + 1]);
            best[i][j] = g[i][j] + b;
        }
        int[] cols = new int[n];
        for (int j = 1; j < m; j++) if (best[0][j] < best[0][cols[0]]) cols[0] = j;
        for (int i = 1; i < n; i++) {
            int p = cols[i - 1], pick = p;
            for (int j = Math.max(0, p - 1); j <= Math.min(m - 1, p + 1); j++) if (best[i][j] < best[i][pick]) pick = j;
            cols[i] = pick;
        }
        return cols;
    }
    public static boolean routeCostsTheMinimum(int[][] g) {
        int[] cols = Layer9.fallingRoute(g);
        long s = 0;
        for (int i = 0; i < g.length; i++) { s += g[i][cols[i]]; if (i > 0 && Math.abs(cols[i] - cols[i - 1]) > 1) return false; }
        return s == Layer8.fallingPathSum(g);
    }

    // @block I-A0447 Regex matching
    // ok[i][j]: the first i text letters match the first j pattern marks. A dot is any letter; a star repeats the
    // mark before it, so it either drops that pair (two to the left) or eats one more equal letter (above).
    public static boolean regexMatch(String text, String pattern) {
        int n = text.length(), m = pattern.length();
        boolean[][] ok = new boolean[n + 1][m + 1];
        ok[0][0] = true;
        for (int j = 2; j <= m; j++) ok[0][j] = pattern.charAt(j - 1) == '*' && ok[0][j - 2];
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) {
            char p = pattern.charAt(j - 1);
            if (p == '*') {
                char q = pattern.charAt(j - 2);
                ok[i][j] = ok[i][j - 2] || (ok[i - 1][j] && (q == '.' || q == text.charAt(i - 1)));
            } else ok[i][j] = ok[i - 1][j - 1] && (p == '.' || p == text.charAt(i - 1));
        }
        return ok[n][m];
    }
    // Every wildcard pattern is a regular pattern: ? becomes a dot and * becomes dot-star.
    public static boolean regexCoversWildcard(String text, String wild) {
        String re = wild.replace("?", ".").replace("*", ".*");
        return Layer9.regexMatch(text, re) == Layer8.wildcardMatch(text, wild);
    }

    // @block I-A0456 Count distinct palindromic subsequences
    // Over stretches: different ends add the two shorter stretches and take away their overlap. Equal ends double
    // the inside, as each inner palindrome can be wrapped or not, then fix the count by where that letter appears
    // again inside: nowhere adds two (the letter alone and doubled), once adds one, twice or more takes away the
    // palindromes already wrapped by the inner pair. Counted modulo a large prime.
    public static long countDistinctPalindromes(String s) {
        int n = s.length();
        long mod = 1_000_000_007L;
        long[][] t = new long[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--) {
            t[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                long inner = i + 1 <= j - 1 ? t[i + 1][j - 1] : 0;
                if (s.charAt(i) != s.charAt(j)) { t[i][j] = (t[i + 1][j] + t[i][j - 1] - inner + mod) % mod; continue; }
                int lo = i + 1, hi = j - 1;
                while (lo <= hi && s.charAt(lo) != s.charAt(i)) lo++;
                while (lo <= hi && s.charAt(hi) != s.charAt(i)) hi--;
                if (lo > hi) t[i][j] = (2 * inner + 2) % mod;
                else if (lo == hi) t[i][j] = (2 * inner + 1) % mod;
                else t[i][j] = (2 * inner - (lo + 1 <= hi - 1 ? t[lo + 1][hi - 1] : 0) + mod) % mod;
            }
        }
        return n == 0 ? 0 : t[0][n - 1];
    }
    // A palindrome of length L holds one of every shorter length inside it, so there are at least L of them.
    public static boolean distinctAtLeastLongest(String s) { return Layer9.countDistinctPalindromes(s) >= Layer8.longestPalindromicSubsequence(s); }

    // @block I-A0457 Make palindrome by insertions
    // Keep the longest palindromic subsequence and add a mirror letter for every other letter.
    public static int minInsertionsPalindrome(String s) { return s.length() - Layer8.longestPalindromicSubsequence(s); }
    // The direct table over stretches: equal ends cost nothing, otherwise insert a mirror for one end.
    public static int insertionsByStretchTable(String s) {
        int n = s.length();
        int[][] t = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--) for (int j = i + 1; j < n; j++)
            t[i][j] = s.charAt(i) == s.charAt(j) ? t[i + 1][j - 1] : 1 + Math.min(t[i + 1][j], t[i][j - 1]);
        return n == 0 ? 0 : t[0][n - 1];
    }
    public static boolean insertionsAgree(String s) { return Layer9.minInsertionsPalindrome(s) == Layer9.insertionsByStretchTable(s); }
    // ---- the checks
    public static void selfCheck() {
        int[][] h1 = {{1, 2, 2}, {3, 8, 2}, {5, 3, 5}}, h2 = {{1, 2, 3}, {3, 8, 4}, {5, 3, 5}};
        int[][] h3 = {{1, 2, 1, 1, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 1, 1, 2, 1}};
        assert Layer9.bottleneckGrid(1, 1, (a, b) -> 9) == 0 && Layer9.bottleneckGrid(1, 3, (a, b) -> b) == 2;
        assert Layer9.minimumEffort(h1) == 2 && Layer9.minimumEffort(h2) == 1 && Layer9.minimumEffort(h3) == 0;
        assert Layer9.effortBySearch(h1) == 2 && Layer9.effortBySearch(h2) == 1 && Layer9.effortBySearch(new int[][]{{5}}) == 0;
        assert Layer9.bottleneckAtMostSum(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}});
        assert Layer9.minFallingPath(new int[][]{{2, 1, 3}, {6, 5, 4}, {7, 8, 9}}) == 13 && Layer9.minFallingPath(new int[][]{{-19, 57}, {-40, -5}}) == -59;
        assert Layer9.fallingRoute(new int[][]{{-19, 57}, {-40, -5}})[1] == 0;
        assert Layer9.routeCostsTheMinimum(new int[][]{{2, 1, 3}, {6, 5, 4}, {7, 8, 9}}) && Layer9.routeCostsTheMinimum(new int[][]{{9, 1, 9, 9}, {9, 9, 9, 1}, {1, 9, 9, 9}});
        assert !Layer9.regexMatch("aa", "a") && Layer9.regexMatch("aa", "a*") && Layer9.regexMatch("ab", ".*");
        assert Layer9.regexMatch("aab", "c*a*b") && !Layer9.regexMatch("mississippi", "mis*is*p*.") && Layer9.regexMatch("", "a*b*");
        assert Layer9.regexCoversWildcard("adceb", "*a*b") && Layer9.regexCoversWildcard("cb", "?a") && Layer9.regexCoversWildcard("abc", "a?c");
        assert Layer9.countDistinctPalindromes("bccb") == 6 && Layer9.countDistinctPalindromes("abcd") == 4 && Layer9.countDistinctPalindromes("aaa") == 3;
        assert Layer9.countDistinctPalindromes("aba") == 4 && Layer9.countDistinctPalindromes("") == 0;
        assert Layer9.distinctAtLeastLongest("bccb") && Layer9.distinctAtLeastLongest("abacdcaba");
        assert Layer9.minInsertionsPalindrome("zzazz") == 0 && Layer9.minInsertionsPalindrome("mbadm") == 2 && Layer9.minInsertionsPalindrome("leetcode") == 5;
        assert Layer9.insertionsByStretchTable("mbadm") == 2 && Layer9.insertionsByStretchTable("leetcode") == 5;
        assert Layer9.insertionsAgree("abcba") && Layer9.insertionsAgree("algorithm");
    }
}
