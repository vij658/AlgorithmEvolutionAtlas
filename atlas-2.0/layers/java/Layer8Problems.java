import java.util.*;
import java.util.function.*;

// The problems of layer 8: each calls the block it stands on and the blocks it also needs, by name.
public class Layer8Problems {

    // ==== anchor

    // @problem 44 Wildcard Matching
    // asks: whether a pattern with ? (one letter) and * (any run) matches the whole text.
    public static boolean lc44WildcardMatching(String s, String p) { return Layer8.wildcardMatch(s, p); }

    // @problem 72 Edit Distance
    // asks: the fewest single-letter inserts, deletes and replaces that turn one word into another.
    public static int lc72EditDistance(String word1, String word2) { return Layer8.editDistance(word1, word2); }

    // @problem 97 Interleaving String
    // asks: whether a third string is a merge of two others that keeps each one's letter order.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static boolean lc97InterleavingString(String s1, String s2, String s3) { return Layer8.isInterleave(s1, s2, s3); }

    // @problem 115 Distinct Subsequences
    // asks: in how many ways a target appears as a subsequence of a source string.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc115DistinctSubsequences(String s, String t) { return (int) Layer8.distinctSubsequences(s, t); }

    // @problem 120 Triangle
    // asks: the smallest sum on a path from the top of a number triangle to its base, stepping to an adjacent number below.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc120Triangle(List<List<Integer>> triangle) {
        int[][] rows = new int[triangle.size()][];
        for (int i = 0; i < rows.length; i++) rows[i] = triangle.get(i).stream().mapToInt(Integer::intValue).toArray();
        return (int) Layer8.triangleMin(rows);
    }

    // @problem 174 Dungeon Game
    // asks: the least starting health a knight needs to cross a grid of gains and losses down and right without falling to zero.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc174DungeonGame(int[][] dungeon) { return (int) Layer8.dungeonHealth(dungeon); }

    // @problem 377 Combination Sum IV
    // asks: how many ordered sequences of the given numbers add up to the target.
    public static int lc377CombinationSumIV(int[] nums, int target) { return (int) Layer8.orderedWays(nums, target); }

    // @problem 516 Longest Palindromic Subsequence
    // asks: the length of the longest palindromic subsequence of a string.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc516LongestPalindromicSubsequence(String s) { return Layer8.longestPalindromicSubsequence(s); }

    // @problem 518 Coin Change II
    // asks: how many sets of coins (any number of each) make up the amount.
    public static int lc518CoinChangeII(int amount, int[] coins) { return (int) Layer8.coinChangeWays(amount, coins); }

    // @problem 688 Knight Probability in Chessboard
    // asks: the chance a knight making k random moves stays on an n by n board.
    // doubt: the block's own table does the spreading, so Layer3.tabulate is not called directly.
    public static double lc688KnightProbabilityInChessboard(int n, int k, int row, int column) { return Layer8.knightStays(n, k, row, column); }

    // @problem 712 Minimum ASCII Delete Sum for Two Strings
    // asks: the smallest total of letter codes deleted from two strings to make them equal.
    // doubt: the letter codes are summed inside the block, so Layer0.code is not called here.
    public static int lc712MinimumAsciiDeleteSumForTwoStrings(String s1, String s2) { return (int) Layer8.asciiDeleteSum(s1, s2); }

    // @problem 718 Maximum Length of Repeated Subarray
    // asks: the length of the longest stretch that appears in both arrays.
    public static int lc718MaximumLengthOfRepeatedSubarray(int[] nums1, int[] nums2) {
        return Layer8.longestCommonSubstring(lc718AsText(nums1), lc718AsText(nums2));
    }
    // values are small, so each becomes one character
    private static String lc718AsText(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int v : a) sb.append((char) (v + 1));
        return sb.toString();
    }

    // @problem 743 Network Delay Time
    // asks: how long until a signal sent from node k reaches every node, or -1 if some never hear it.
    public static int lc743NetworkDelayTime(int[][] times, int n, int k) { return (int) Layer8.networkDelay(times, n, k); }

    // @problem 864 Shortest Path to Get All Keys
    // asks: the fewest steps on a grid to collect every key, where each lock needs its key first.
    // doubt: the block keeps the keys held as a bit mask itself, so Layer1.has is not called here.
    public static int lc864ShortestPathToGetAllKeys(String[] grid) { return Layer8.shortestPathAllKeys(grid); }

    // @problem 968 Binary Tree Cameras
    // asks: the fewest cameras on tree nodes so every node is watched by itself, its parent or a child.
    public static int lc968BinaryTreeCameras(Layer2.TreeNode root) { return Layer8.treeCameras(root); }

    // @problem 1092 Shortest Common Supersequence
    // asks: a shortest string that holds both given strings as subsequences.
    public static String lc1092ShortestCommonSupersequence(String str1, String str2) { return Layer8.shortestSupersequence(str1, str2); }
    private static boolean lc1092Holds(String big, String small) {
        int j = 0;
        for (int i = 0; i < big.length() && j < small.length(); i++) if (big.charAt(i) == small.charAt(j)) j++;
        return j == small.length();
    }

    // @problem 1277 Count Square Submatrices with All Ones
    // asks: how many square blocks made only of ones a 0/1 grid holds.
    // doubt: the block's own table does the filling, so Layer3.tabulate is not called directly.
    public static int lc1277CountSquareSubmatricesWithAllOnes(int[][] matrix) { return (int) Layer8.countSquares(matrix); }

    // @problem 2050 Parallel Courses III
    // asks: the least time to finish every course when courses run in parallel once their prerequisites are done.
    public static int lc2050ParallelCoursesIII(int n, int[][] relations, int[] time) {
        int[][] before = new int[relations.length][];
        for (int i = 0; i < relations.length; i++) before[i] = new int[]{relations[i][0] - 1, relations[i][1] - 1};
        return (int) Layer8.finishTime(time, before);
    }

    // @problem 2093 Minimum Cost to Reach City With Discounts (premium: number and title only)

    // ==== constraint

    // @problem 161 One Edit Distance (premium: number and title only)

    // @problem 1102 Path With Maximum Minimum Value (premium: number and title only)

    // @problem 1216 Valid Palindrome III (premium: number and title only)

    // @problem 1463 Cherry Pickup II
    // asks: the most cherries two robots collect walking down a grid from the two top corners, one row per step, a shared cell counted once.
    // doubt: two walkers move one row per step and may each shift a column, unlike the square round trip of Layer8.cherryPickup, so the table is written out.
    public static int lc1463CherryPickupII(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        LongUnaryOperator best = Layer2.memo((state, self) -> {
            int r = (int) (state / (cols * cols)), a = (int) (state / cols % cols), b = (int) (state % cols);
            long here = grid[r][a] + (a == b ? 0 : grid[r][b]);
            if (r == rows - 1) return here;
            long next = 0;
            for (int da = -1; da <= 1; da++) for (int db = -1; db <= 1; db++) {
                int na = a + da, nb = b + db;
                if (na >= 0 && na < cols && nb >= 0 && nb < cols) next = Math.max(next, self.applyAsLong((long) (r + 1) * cols * cols + (long) na * cols + nb));
            }
            return here + next;
        });
        return (int) best.applyAsLong(cols - 1);
    }

    // @problem 1659 Maximize Grid Happiness
    // asks: the most happiness from placing up to the given introverts and extroverts on an m by n grid, where neighbours change each one's happiness.
    // doubt: the broken-profile walk of the tiling block, but each cell holds one of three kinds and the state also counts people left, so Layer8.profileTilings is not called.
    public static int lc1659MaximizeGridHappiness(int m, int n, int introvertsCount, int extrovertsCount) {
        int top = 1;
        for (int i = 0; i < n; i++) top *= 3;
        int[][][][] memo = new int[m * n][top][introvertsCount + 1][extrovertsCount + 1];
        for (int[][][] a : memo) for (int[][] b : a) for (int[] c : b) Arrays.fill(c, -1);
        return lc1659Walk(0, 0, introvertsCount, extrovertsCount, m, n, top / 3, memo);
    }
    private static int lc1659Walk(int cell, int profile, int in, int ex, int m, int n, int high, int[][][][] memo) {
        if (cell == m * n || (in == 0 && ex == 0)) return 0;
        if (memo[cell][profile][in][ex] >= 0) return memo[cell][profile][in][ex];
        int up = profile / high, left = cell % n > 0 ? profile % 3 : 0;
        int best = lc1659Walk(cell + 1, profile % high * 3, in, ex, m, n, high, memo);
        for (int kind = 1; kind <= 2; kind++) {
            if ((kind == 1 ? in : ex) == 0) continue;
            int gain = kind == 1 ? 120 : 40;
            for (int nb : new int[]{up, left}) if (nb != 0) gain += (kind == 1 ? -30 : 20) + (nb == 1 ? -30 : 20);
            best = Math.max(best, gain + lc1659Walk(cell + 1, profile % high * 3 + kind, in - (kind == 1 ? 1 : 0), ex - (kind == 2 ? 1 : 0), m, n, high, memo));
        }
        return memo[cell][profile][in][ex] = best;
    }

    // @problem 1682 Longest Palindromic Subsequence II (premium: number and title only)

    // @problem 1771 Maximize Palindrome Length From Subsequences
    // asks: the longest palindrome made from a nonempty subsequence of one word followed by a nonempty subsequence of another.
    // doubt: the palindrome table is read only where its outer pair spans the two words, so the whole table is needed and Layer8.longestPalindromicSubsequence, which returns one length, is not called.
    public static int lc1771MaximizePalindromeLengthFromSubsequences(String word1, String word2) {
        String s = word1 + word2;
        int n = s.length(), split = word1.length(), best = 0;
        int[][] len = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--) {
            len[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                if (s.charAt(i) == s.charAt(j)) {
                    len[i][j] = len[i + 1][j - 1] + 2;
                    if (i < split && j >= split) best = Math.max(best, len[i][j]);
                } else len[i][j] = Math.max(len[i + 1][j], len[i][j - 1]);
            }
        }
        return best;
    }

    // @problem 2573 Find the String with LCP
    // asks: the smallest string in dictionary order whose table of common prefixes between suffixes equals the given one, or empty.
    // doubt: places that must share a letter are joined with union-find, then the table is rebuilt from the string to check it, so Layer8.longestCommonSubstring is not called.
    public static String lc2573FindTheStringWithLcp(int[][] lcp) {
        int n = lcp.length;
        Layer1.UnionFind same = new Layer1.UnionFind(n);
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (lcp[i][j] > 0) same.union(i, j);
        char[] word = new char[n];
        Map<Integer, Character> letter = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = same.find(i);
            if (!letter.containsKey(root)) { if (letter.size() == 26) return ""; letter.put(root, (char) ('a' + letter.size())); }
            word[i] = letter.get(root);
        }
        for (int i = n - 1; i >= 0; i--) for (int j = n - 1; j >= 0; j--) {
            int want = word[i] == word[j] ? (i + 1 < n && j + 1 < n ? lcp[i + 1][j + 1] : 0) + 1 : 0;
            if (lcp[i][j] != want) return "";
        }
        return new String(word);
    }

    // @problem 2714 Find Shortest Path with K Hops (premium: number and title only)

    // @problem 3183 The Number of Ways to Make the Sum (premium: number and title only)

    // @problem 3472 Longest Palindromic Subsequence After at Most K Operations
    // asks: the longest palindromic subsequence after at most k single steps that move a letter to its neighbour in a circular alphabet.
    // doubt: the palindrome table gains an axis for steps spent, so Layer8.longestPalindromicSubsequence is not called.
    public static int lc3472LongestPalindromicSubsequenceAfterAtMostKOperations(String s, int k) {
        int n = s.length();
        int[][][] best = new int[n][n][k + 1];
        for (int i = n - 1; i >= 0; i--) {
            Arrays.fill(best[i][i], 1);
            for (int j = i + 1; j < n; j++) {
                int d = Math.abs(Layer0.letterIndex(s.charAt(i)) - Layer0.letterIndex(s.charAt(j))), cost = Math.min(d, 26 - d);
                for (int c = 0; c <= k; c++) {
                    int v = Math.max(best[i + 1][j][c], best[i][j - 1][c]);
                    if (cost <= c) v = Math.max(v, (i + 1 <= j - 1 ? best[i + 1][j - 1][c - cost] : 0) + 2);
                    best[i][j][c] = v;
                }
            }
        }
        return best[0][n - 1][k];
    }

    // ==== structure

    // @problem 1638 Count Substrings That Differ by One Character
    // asks: how many pairs of equal-length substrings, one from each string, differ in exactly one place.
    // doubt: each mismatch counts the equal runs on its two sides, which the common-substring diagonal gives in pieces, so the tables are written out; Layer8.longestCommonSubstring and Layer3.tabulate are not called.
    public static int lc1638CountSubstringsThatDifferByOneCharacter(String s, String t) {
        int n = s.length(), m = t.length();
        int[][] before = new int[n + 1][m + 1], after = new int[n + 2][m + 2];
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) before[i][j] = s.charAt(i - 1) == t.charAt(j - 1) ? before[i - 1][j - 1] + 1 : 0;
        for (int i = n - 1; i >= 0; i--) for (int j = m - 1; j >= 0; j--) after[i][j] = s.charAt(i) == t.charAt(j) ? after[i + 1][j + 1] + 1 : 0;
        int count = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) if (s.charAt(i) != t.charAt(j)) count += (before[i][j] + 1) * (after[i + 1][j + 1] + 1);
        return count;
    }

    // @problem 3135 Equalize Strings by Adding or Removing Characters at Ends (premium: number and title only)

    // @problem 3592 Inverse Coin Change
    // asks: the sorted coin sizes whose counts of ways to make each amount 1..n match a given list, or an empty list.
    public static List<Integer> lc3592InverseCoinChange(int[] numWays) {
        int n = numWays.length;
        long[] ways = new long[n + 1];
        ways[0] = 1;
        List<Integer> coins = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            if (ways[i] == numWays[i - 1]) continue;
            if (ways[i] + 1 != numWays[i - 1]) return new ArrayList<>();
            coins.add(i);
            for (int s = i; s <= n; s++) ways[s] += ways[s - i];
        }
        int[] chosen = coins.stream().mapToInt(Integer::intValue).toArray();
        for (int a = 1; a <= n; a++) if (Layer8.coinChangeWays(a, chosen) != numWays[a - 1]) return new ArrayList<>();
        return coins;
    }

    // @problem 3778 Minimum Distance Excluding One Maximum Weighted Edge (premium: number and title only)

    // ==== combo

    // @problem 1639 Number of Ways to Form a Target String Given a Dictionary
    // asks: in how many ways a target can be spelled by taking its letters from strictly later columns of equal-length words, modulo a large prime.
    // doubt: the distinct-subsequence table with a letter count per column in place of one letter, so Layer8.distinctSubsequences and Layer3.tabulate are not called.
    public static int lc1639NumberOfWaysToFormATargetStringGivenADictionary(String[] words, String target) {
        int cols = words[0].length(), t = target.length();
        long m = Layer1.MOD;
        long[] ways = new long[t + 1];
        ways[0] = 1;
        for (int c = 0; c < cols; c++) {
            StringBuilder column = new StringBuilder();
            for (String w : words) column.append(w.charAt(c));
            int[] count = Layer3.letterFrequencies(column.toString());
            for (int j = Math.min(t, c + 1); j >= 1; j--) ways[j] = (ways[j] + ways[j - 1] * count[target.charAt(j - 1) - 'a']) % m;
        }
        return (int) ways[t];
    }

    // @problem 1937 Maximum Number of Points with Cost
    // asks: the most points from picking one cell per row, losing the column distance between picks in neighbouring rows.
    // doubt: the falling-path table, but any column of the row above may feed a cell at a cost of the distance, so it is swept left and right; Layer8.fallingPathSum and Layer3.bestPairScore are not called.
    public static long lc1937MaximumNumberOfPointsWithCost(int[][] points) {
        int m = points[0].length;
        long[] prev = new long[m];
        for (int j = 0; j < m; j++) prev[j] = points[0][j];
        for (int i = 1; i < points.length; i++) {
            long[] left = new long[m], right = new long[m], cur = new long[m];
            for (int j = 0; j < m; j++) left[j] = Math.max(j > 0 ? left[j - 1] - 1 : Long.MIN_VALUE / 4, prev[j]);
            for (int j = m - 1; j >= 0; j--) right[j] = Math.max(j + 1 < m ? right[j + 1] - 1 : Long.MIN_VALUE / 4, prev[j]);
            for (int j = 0; j < m; j++) cur[j] = points[i][j] + Math.max(left[j], right[j]);
            prev = cur;
        }
        long best = Long.MIN_VALUE;
        for (long v : prev) best = Math.max(best, v);
        return best;
    }

    // @problem 1977 Number of Ways to Separate Numbers
    // asks: in how many ways a digit string splits into a never-falling list of positive numbers without leading zeros, modulo a large prime.
    // doubt: two numbers of equal length are compared with a common-prefix table and the counts kept as running sums by last length, so Layer3.tabulate, Layer8.longestCommonSubstring and Layer3.prefix are not called.
    public static int lc1977NumberOfWaysToSeparateNumbers(String num) {
        int n = num.length();
        int mod = (int) Layer1.MOD;
        int[][] same = new int[n + 1][n + 1];                 // common prefix of the suffixes at i and j
        for (int i = n - 1; i >= 0; i--) for (int j = n - 1; j > i; j--) same[i][j] = num.charAt(i) == num.charAt(j) ? same[i + 1][j + 1] + 1 : 0;
        int[][] upTo = new int[n + 1][n + 1];                 // upTo[e][l]: ways for the first e digits whose last number has length at most l
        for (int e = 1; e <= n; e++) {
            for (int l = 1; l <= e; l++) {
                int start = e - l;
                long ways = 0;
                if (num.charAt(start) != '0') {
                    if (start == 0) ways = 1;
                    else {
                        ways = upTo[start][Math.min(l - 1, start)];
                        if (l <= start) {
                            int a = start - l, c = same[a][start];
                            if (c >= l || num.charAt(a + c) < num.charAt(start + c)) ways += upTo[start][l] - upTo[start][l - 1];
                        }
                    }
                }
                upTo[e][l] = (int) (((upTo[e][l - 1] + ways) % mod + mod) % mod);
            }
        }
        return upTo[n][n];
    }

    // @problem 2430 Maximum Deletions on a String
    // asks: the most steps to delete a string, where a step removes the first i letters when they equal the next i, or the whole rest.
    // doubt: equal halves are tested with a common-prefix table of the string against itself, which the one-number Layer8.longestCommonSubstring does not give.
    public static int lc2430MaximumDeletionsOnAString(String s) {
        int n = s.length();
        int[][] same = new int[n + 1][n + 1];
        for (int i = n - 1; i >= 0; i--) for (int j = n - 1; j > i; j--) same[i][j] = s.charAt(i) == s.charAt(j) ? same[i + 1][j + 1] + 1 : 0;
        // box[len]: most steps for the suffix of that length
        long[] box = Layer3.tabulate(n, (b, len) -> {
            if (len == 0) return 0L;
            int i = n - len;
            long best = 1;
            for (int l = 1; 2 * l <= len; l++) if (same[i][i + l] >= l) best = Math.max(best, 1 + b[len - l]);
            return best;
        });
        return (int) box[n];
    }

    // @problem 3504 Longest Palindrome After Substring Concatenation II
    // asks: the longest palindrome made by joining a substring of s with a substring of t.
    // doubt: the common-substring diagonal is run between s and t read backwards and kept as a table, then added to the longest palindrome next to it, so Layer8.longestCommonSubstring is not called.
    public static int lc3504LongestPalindromeAfterSubstringConcatenationII(String s, String t) {
        int n = s.length(), m = t.length();
        int[] startS = lc3504Starts(s);                                       // longest palindrome starting at each place of s
        int[] endT = lc3504Starts(new StringBuilder(t).reverse().toString());  // read backwards: longest ending at each place of t
        int best = 0;
        for (int v : startS) best = Math.max(best, v);
        for (int v : endT) best = Math.max(best, v);
        int[][] run = new int[n + 1][m + 1];      // run[i][j]: s ending at i-1 mirrors t starting at j, for this many letters
        for (int i = 1; i <= n; i++) for (int j = m - 1; j >= 0; j--) {
            if (s.charAt(i - 1) != t.charAt(j)) continue;
            run[i][j] = run[i - 1][j + 1] + 1;
            int middle = Math.max(i < n ? startS[i] : 0, j > 0 ? endT[m - j] : 0);
            best = Math.max(best, 2 * run[i][j] + middle);
        }
        return best;
    }
    private static int[] lc3504Starts(String s) {
        int n = s.length();
        int[] start = new int[n + 1];
        for (int i = 0; i < n; i++) {
            for (int l = Layer2.expand(s, i, i); l > 0; l -= 2) start[i - (l - 1) / 2] = Math.max(start[i - (l - 1) / 2], l);
            for (int l = Layer2.expand(s, i, i + 1); l > 0; l -= 2) start[i + 1 - l / 2] = Math.max(start[i + 1 - l / 2], l);
        }
        return start;
    }

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
    }

    private static void checksPart1() {
        assert !lc44WildcardMatching("aa", "a");
        assert lc44WildcardMatching("aa", "*");
        assert !lc44WildcardMatching("cb", "?a");
        assert lc44WildcardMatching("adceb", "*a*b");
        assert lc72EditDistance("horse", "ros") == 3;
        assert lc72EditDistance("intention", "execution") == 5;
        assert lc72EditDistance("", "abc") == 3;
        assert lc97InterleavingString("aabcc", "dbbca", "aadbbcbcac");
        assert !lc97InterleavingString("aabcc", "dbbca", "aadbbbaccc");
        assert lc97InterleavingString("", "", "");
        assert lc115DistinctSubsequences("rabbbit", "rabbit") == 3;
        assert lc115DistinctSubsequences("babgbag", "bag") == 5;
        assert lc120Triangle(Arrays.asList(Arrays.asList(2), Arrays.asList(3, 4), Arrays.asList(6, 5, 7), Arrays.asList(4, 1, 8, 3))) == 11;
        assert lc120Triangle(Arrays.asList(Arrays.asList(-10))) == -10;
        assert lc174DungeonGame(new int[][]{{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}) == 7;
        assert lc174DungeonGame(new int[][]{{0}}) == 1;
        assert lc377CombinationSumIV(new int[]{1, 2, 3}, 4) == 7;
        assert lc377CombinationSumIV(new int[]{9}, 3) == 0;
        assert lc516LongestPalindromicSubsequence("bbbab") == 4;
        assert lc516LongestPalindromicSubsequence("cbbd") == 2;
        assert lc518CoinChangeII(5, new int[]{1, 2, 5}) == 4;
        assert lc518CoinChangeII(3, new int[]{2}) == 0;
        assert lc518CoinChangeII(10, new int[]{10}) == 1;
        assert Math.abs(lc688KnightProbabilityInChessboard(3, 2, 0, 0) - 0.0625) < 1e-9;
        assert Math.abs(lc688KnightProbabilityInChessboard(1, 0, 0, 0) - 1.0) < 1e-9;
        assert lc712MinimumAsciiDeleteSumForTwoStrings("sea", "eat") == 231;
        assert lc712MinimumAsciiDeleteSumForTwoStrings("delete", "leet") == 403;
        assert lc718MaximumLengthOfRepeatedSubarray(new int[]{1, 2, 3, 2, 1}, new int[]{3, 2, 1, 4, 7}) == 3;
        assert lc718MaximumLengthOfRepeatedSubarray(new int[]{0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}) == 5;
        assert lc743NetworkDelayTime(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2) == 2;
        assert lc743NetworkDelayTime(new int[][]{{1, 2, 1}}, 2, 1) == 1;
        assert lc743NetworkDelayTime(new int[][]{{1, 2, 1}}, 2, 2) == -1;
        assert lc864ShortestPathToGetAllKeys(new String[]{"@.a..", "###.#", "b.A.B"}) == 8;
        assert lc864ShortestPathToGetAllKeys(new String[]{"@..aA", "..B#.", "....b"}) == 6;
        assert lc864ShortestPathToGetAllKeys(new String[]{"@Aa"}) == -1;
        assert lc968BinaryTreeCameras(Layer2.tree(0, 0, null, 0, 0)) == 1;
        assert lc968BinaryTreeCameras(Layer2.tree(0, 0, null, 0, null, 0, null, null, 0)) == 2;
        assert lc968BinaryTreeCameras(Layer2.tree(0)) == 1;
        assert lc1092ShortestCommonSupersequence("abac", "cab").length() == 5;
        assert lc1092Holds(lc1092ShortestCommonSupersequence("abac", "cab"), "abac") && lc1092Holds(lc1092ShortestCommonSupersequence("abac", "cab"), "cab");
        assert lc1092ShortestCommonSupersequence("aaaaaaaa", "aaaaaaaa").equals("aaaaaaaa");
        assert lc1277CountSquareSubmatricesWithAllOnes(new int[][]{{0, 1, 1, 1}, {1, 1, 1, 1}, {0, 1, 1, 1}}) == 15;
        assert lc1277CountSquareSubmatricesWithAllOnes(new int[][]{{1, 0, 1}, {1, 1, 0}, {1, 1, 0}}) == 7;
        assert lc1463CherryPickupII(new int[][]{{3, 1, 1}, {2, 5, 1}, {1, 5, 5}, {2, 1, 1}}) == 24;
        assert lc1463CherryPickupII(new int[][]{{1, 0, 0, 0, 0, 0, 1}, {2, 0, 0, 0, 0, 3, 0}, {2, 0, 9, 0, 0, 0, 0}, {0, 3, 0, 5, 4, 0, 0}, {1, 0, 2, 3, 0, 0, 6}}) == 28;
        assert lc1638CountSubstringsThatDifferByOneCharacter("aba", "baba") == 6;
        assert lc1638CountSubstringsThatDifferByOneCharacter("ab", "bb") == 3;
        assert lc1639NumberOfWaysToFormATargetStringGivenADictionary(new String[]{"acca", "bbbb", "caca"}, "aba") == 6;
        assert lc1639NumberOfWaysToFormATargetStringGivenADictionary(new String[]{"abba", "baab"}, "bab") == 4;
        assert lc1659MaximizeGridHappiness(2, 3, 1, 2) == 240;
        assert lc1659MaximizeGridHappiness(3, 1, 2, 1) == 260;
        assert lc1659MaximizeGridHappiness(2, 2, 4, 0) == 240;
        assert lc1771MaximizePalindromeLengthFromSubsequences("cacb", "cbba") == 5;
        assert lc1771MaximizePalindromeLengthFromSubsequences("ab", "ab") == 3;
        assert lc1771MaximizePalindromeLengthFromSubsequences("aa", "bb") == 0;
        assert lc1937MaximumNumberOfPointsWithCost(new int[][]{{1, 2, 3}, {1, 5, 1}, {3, 1, 1}}) == 9;
        assert lc1937MaximumNumberOfPointsWithCost(new int[][]{{1, 5}, {2, 3}, {4, 2}}) == 11;
        assert lc1977NumberOfWaysToSeparateNumbers("327") == 2;
        assert lc1977NumberOfWaysToSeparateNumbers("094") == 0;
        assert lc1977NumberOfWaysToSeparateNumbers("0") == 0;
        assert lc1977NumberOfWaysToSeparateNumbers("9999999999999") == 101;
        assert lc2050ParallelCoursesIII(3, new int[][]{{1, 3}, {2, 3}}, new int[]{3, 2, 5}) == 8;
        assert lc2050ParallelCoursesIII(5, new int[][]{{1, 5}, {2, 5}, {3, 5}, {3, 4}, {4, 5}}, new int[]{1, 2, 3, 4, 5}) == 12;
        assert lc2430MaximumDeletionsOnAString("abcabcdabc") == 2;
        assert lc2430MaximumDeletionsOnAString("aaabaab") == 4;
        assert lc2430MaximumDeletionsOnAString("aaaaa") == 5;
        assert lc2573FindTheStringWithLcp(new int[][]{{4, 0, 2, 0}, {0, 3, 0, 1}, {2, 0, 2, 0}, {0, 1, 0, 1}}).equals("abab");
        assert lc2573FindTheStringWithLcp(new int[][]{{4, 3, 2, 1}, {3, 3, 2, 1}, {2, 2, 2, 1}, {1, 1, 1, 1}}).equals("aaaa");
        assert lc2573FindTheStringWithLcp(new int[][]{{4, 3, 2, 1}, {3, 3, 2, 1}, {2, 2, 2, 1}, {1, 1, 1, 3}}).equals("");
        assert lc3472LongestPalindromicSubsequenceAfterAtMostKOperations("abced", 2) == 3;
        assert lc3472LongestPalindromicSubsequenceAfterAtMostKOperations("aaazzz", 4) == 6;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("a", "a") == 2;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("abc", "def") == 1;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("b", "aaaa") == 4;
        assert lc3504LongestPalindromeAfterSubstringConcatenationII("abcde", "ecdba") == 5;
        assert lc3592InverseCoinChange(new int[]{0, 1, 0, 2, 0, 3, 0, 4, 0, 5}).equals(Arrays.asList(2, 4, 6));
        assert lc3592InverseCoinChange(new int[]{1, 2, 2, 3, 4}).equals(Arrays.asList(1, 2, 5));
        assert lc3592InverseCoinChange(new int[]{1, 2, 3, 4, 15}).isEmpty();
    }
}

