import java.util.*;
import java.util.function.*;

// The problems of layer 9: each calls the block it stands on and the blocks it also needs, by name.
public class Layer9Problems {

    // ==== anchor

    // @problem 10 Regular Expression Matching
    // asks: whether a whole text matches a pattern where '.' is any letter and '*' repeats the letter before it any number of times.
    // doubt: the block fills its own table, so the layer-3 tabulate helper is not called.
    public static boolean lc10RegularExpressionMatching(String s, String p) { return Layer9.regexMatch(s, p); }

    // @problem 730 Count Different Palindromic Subsequences
    // asks: how many different non-empty palindromic subsequences a string over a to d has, modulo a large prime.
    // doubt: the block fills its own table over stretches, so the layer-3 tabulate helper is not called.
    public static int lc730CountDifferentPalindromicSubsequences(String s) { return (int) Layer9.countDistinctPalindromes(s); }

    // @problem 931 Minimum Falling Path Sum
    // asks: the smallest sum of a path falling from the top row to the bottom of a square grid, moving down, down-left or down-right.
    // doubt: the block reads its own table, so the layer-3 tabulate helper is not called.
    public static long lc931MinimumFallingPathSum(int[][] matrix) { return Layer9.minFallingPath(matrix); }

    // @problem 1312 Minimum Insertion Steps to Make a String Palindrome
    // asks: the fewest letters to insert so a string reads the same both ways.
    // doubt: the block works from the longest palindromic subsequence and its own stretch table, so the layer-3 tabulate helper is not called.
    public static int lc1312MinimumInsertionStepsToMakeAStringPalindrome(String s) { return Layer9.minInsertionsPalindrome(s); }

    // @problem 1631 Path With Minimum Effort
    // asks: the smallest possible largest height step on a walk from the top-left to the bottom-right cell.
    public static long lc1631PathWithMinimumEffort(int[][] heights) { return Layer9.minimumEffort(heights); }

    // ==== constraint

    // @problem 1289 Minimum Falling Path Sum II
    // asks: the smallest falling path sum when the cells picked in neighbouring rows must lie in different columns.
    // doubt: any other column may follow, so each row keeps the two smallest totals of the row above instead of three neighbours; Layer9.minFallingPath is not called.
    public static long lc1289MinimumFallingPathSumII(int[][] grid) {
        int n = grid.length;
        long[] best = new long[n];
        for (int j = 0; j < n; j++) best[j] = grid[0][j];
        for (int i = 1; i < n; i++) {
            int first = -1;
            long low = Long.MAX_VALUE, second = Long.MAX_VALUE;
            for (int j = 0; j < n; j++) {
                if (best[j] < low) { second = low; low = best[j]; first = j; }
                else second = Layer2.keepMin(second, best[j]);
            }
            long[] next = new long[n];
            for (int j = 0; j < n; j++) next[j] = grid[i][j] + (j == first ? second : low);
            best = next;
        }
        long top = Long.MAX_VALUE;
        for (long b : best) top = Layer2.keepMin(top, b);
        return top;
    }

    // ---- the checks
    public static void selfCheck() {
        checksPart1();
    }

    private static void checksPart1() {
        assert !lc10RegularExpressionMatching("aa", "a");
        assert lc10RegularExpressionMatching("aa", "a*");
        assert lc10RegularExpressionMatching("ab", ".*");
        assert lc10RegularExpressionMatching("aab", "c*a*b") && !lc10RegularExpressionMatching("mississippi", "mis*is*p*.");
        assert lc730CountDifferentPalindromicSubsequences("bccb") == 6;
        assert lc730CountDifferentPalindromicSubsequences("abcdabcdabcdabcdabcdabcdabcdabcddcbadcbadcbadcbadcbadcbadcbadcba") == 104860361;
        assert lc931MinimumFallingPathSum(new int[][]{{2, 1, 3}, {6, 5, 4}, {7, 8, 9}}) == 13;
        assert lc931MinimumFallingPathSum(new int[][]{{-19, 57}, {-40, -5}}) == -59;
        assert lc1289MinimumFallingPathSumII(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) == 13;
        assert lc1289MinimumFallingPathSumII(new int[][]{{7}}) == 7;
        assert lc1312MinimumInsertionStepsToMakeAStringPalindrome("zzazz") == 0;
        assert lc1312MinimumInsertionStepsToMakeAStringPalindrome("mbadm") == 2;
        assert lc1312MinimumInsertionStepsToMakeAStringPalindrome("leetcode") == 5;
        assert lc1631PathWithMinimumEffort(new int[][]{{1, 2, 2}, {3, 8, 2}, {5, 3, 5}}) == 2;
        assert lc1631PathWithMinimumEffort(new int[][]{{1, 2, 3}, {3, 8, 4}, {5, 3, 5}}) == 1;
        assert lc1631PathWithMinimumEffort(new int[][]{{1, 2, 1, 1, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 1, 1, 2, 1}}) == 0;
    }
}

