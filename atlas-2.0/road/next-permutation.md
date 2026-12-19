---
stop: next-permutation
title: Next permutation
class: NextPermutation
builds_on: swap-two-boxes
ideas: I-A0045
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The depot's tool cabinet has a lock with digit wheels, and the rule from the office is that every Monday the code moves to the next arrangement of the same digits in dictionary order. After 1 2 3 comes 1 3 2, then 2 1 3. The clerk who resets it has the current code on a card and needs next week's. The old lock had 6 wheels, 720 arrangements. The new one has 9 wheels and this week reads 4 7 1 9 8 6 5 3 2.


## In hand

From stop 17 (swap two boxes) exchanging two places with a spare variable, and turning a stretch of a row back to front by swapping its two ends and moving inward. From stop 25 (frequency counting) a count of each letter.


## First try

List every arrangement of the digits in dictionary order, smallest digit first in each place, find this week's code in the list, and read off the one just after it as next week's code.


## The wall

For 9 wheels the list holds 362,880 arrangements, all written out to find one, and a tenth wheel makes it ten times longer. Yet next week's code differs from this week's only near its right end. The list does all its work on the part of the code that does not change.


## The turn

Read the code from the right while the digits rise: 2, 3, 5, 6, 8, 9. That tail is already its own largest arrangement, so no change inside it can make a larger code. The first digit that breaks the rise, here the 1, is the place that must grow. Swap it with the smallest digit in the tail that beats it, the 2. The tail still falls from left to right, so turn it back to front to make it its smallest: 4 7 2 1 3 5 6 8 9, in 12 steps. If the whole code falls, it is the last one.


## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NextPermutation {

    public static long listed = 0;

    // First try: list every arrangement in dictionary order, find this one, take the one after it.
    public static int[] nextByListing(int[] code) {
        int[] sorted = code.clone();
        Arrays.sort(sorted);
        List<int[]> all = new ArrayList<>();
        listAll(sorted, new boolean[sorted.length], new int[sorted.length], 0, all);
        for (int k = 0; k < all.size(); k++) {
            if (Arrays.equals(all.get(k), code)) {
                return k + 1 < all.size() ? all.get(k + 1) : null;
            }
        }
        return null;
    }

    private static void listAll(int[] sorted, boolean[] used, int[] now, int at, List<int[]> all) {
        if (at == sorted.length) {
            listed++;
            all.add(now.clone());
            return;
        }
        for (int i = 0; i < sorted.length; i++) {
            if (used[i] || (i > 0 && sorted[i] == sorted[i - 1] && !used[i - 1])) continue;
            used[i] = true;
            now[at] = sorted[i];
            listAll(sorted, used, now, at + 1, all);
            used[i] = false;
        }
    }

    public static long steps = 0;

    // The turn: change only the tail. Returns false when a is already the last arrangement.
    public static boolean next(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) { steps++; i--; }
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) { steps++; j--; }
        SwapTwoBoxes.swap(a, i, j);
        SwapTwoBoxes.reverse(a, i + 1, a.length - 1);
        steps += a.length - i;
        return true;
    }

    public static void nextPermutation(int[] nums) {
        if (!next(nums)) SwapTwoBoxes.reverse(nums, 0, nums.length - 1);
    }

    public static int nextGreaterElement(int n) {
        char[] s = Integer.toString(n).toCharArray();
        int[] d = new int[s.length];
        for (int i = 0; i < s.length; i++) d[i] = s[i] - '0';
        if (!next(d)) return -1;
        long v = 0;
        for (int x : d) v = v * 10 + x;
        return v > Integer.MAX_VALUE ? -1 : (int) v;
    }

    // The largest arrangement below this one that one swap can reach.
    public static int[] prevPermOpt1(int[] arr) {
        int[] a = arr.clone();
        int i = a.length - 2;
        while (i >= 0 && a[i] <= a[i + 1]) i--;
        if (i < 0) return a;
        int j = a.length - 1;
        while (a[j] >= a[i]) j--;
        while (j - 1 > i && a[j - 1] == a[j]) j--;
        SwapTwoBoxes.swap(a, i, j);
        return a;
    }

    public static int getMinSwaps(String num, int k) {
        int[] want = new int[num.length()];
        for (int i = 0; i < want.length; i++) want[i] = num.charAt(i) - '0';
        for (int r = 0; r < k; r++) next(want);
        char[] have = num.toCharArray();
        int moves = 0;
        for (int i = 0; i < have.length; i++) {
            int j = i;
            while (have[j] - '0' != want[i]) j++;
            for (; j > i; j--) {
                SwapTwoBoxes.swap(have, j, j - 1);
                moves++;
            }
        }
        return moves;
    }

    // The smallest arrangement of s that is above target (same length), or "" if none.
    public static String smallestAbove(String s, String target) {
        int n = s.length();
        int[] count = new int[26];
        for (char c : s.toCharArray()) count[c - 'a']++;
        int[] left = count.clone();
        int keep = 0;
        while (keep < n && left[target.charAt(keep) - 'a'] > 0) {
            left[target.charAt(keep) - 'a']--;
            keep++;
        }
        for (int i = Math.min(keep, n - 1); i >= 0; i--) {
            if (i < keep) left[target.charAt(i) - 'a']++;
            int t = target.charAt(i) - 'a';
            for (int c = t + 1; c < 26; c++) {
                if (left[c] == 0) continue;
                StringBuilder out = new StringBuilder(target.substring(0, i));
                out.append((char) ('a' + c));
                left[c]--;
                for (int r = 0; r < 26; r++) {
                    for (int q = 0; q < left[r]; q++) out.append((char) ('a' + r));
                }
                return out.toString();
            }
        }
        return "";
    }

    public static String lexPalindromicPermutation(String s, String target) {
        int n = s.length();
        int[] count = new int[26];
        for (char c : s.toCharArray()) count[c - 'a']++;
        String mid = "";
        for (int c = 0; c < 26; c++) {
            if (count[c] % 2 == 1) {
                if (!mid.isEmpty() || n % 2 == 0) return "";
                mid = String.valueOf((char) ('a' + c));
            }
        }
        StringBuilder half = new StringBuilder();
        for (int c = 0; c < 26; c++) {
            for (int q = 0; q < count[c] / 2; q++) half.append((char) ('a' + c));
        }
        String h = half.toString();
        String front = target.substring(0, n / 2);
        char[] sortedFront = front.toCharArray();
        Arrays.sort(sortedFront);
        if (new String(sortedFront).equals(h)) {
            String same = whole(front, mid);
            if (same.compareTo(target) > 0) return same;
        }
        String above = smallestAbove(h, front);
        return above.isEmpty() ? "" : whole(above, mid);
    }

    private static String whole(String half, String mid) {
        return half + mid + new StringBuilder(half).reverse();
    }

    // ---- the checks (not part of the tool)

    private static int[] copyNext(int[] a) {
        int[] b = a.clone();
        return next(b) ? b : null;
    }

    private static String bySearch(String s, String target, boolean palindrome) {
        int[] d = new int[s.length()];
        for (int i = 0; i < d.length; i++) d[i] = s.charAt(i);
        Arrays.sort(d);
        do {
            StringBuilder b = new StringBuilder();
            for (int x : d) b.append((char) x);
            String w = b.toString();
            boolean pal = w.equals(new StringBuilder(w).reverse().toString());
            if (w.compareTo(target) > 0 && (!palindrome || pal)) return w;
        } while (next(d));
        return "";
    }

    public static void selfCheck() {
        int[] a = {1, 2, 3};
        nextPermutation(a);
        assert Arrays.equals(a, new int[] {1, 3, 2});
        int[] b = {3, 2, 1};
        nextPermutation(b);
        assert Arrays.equals(b, new int[] {1, 2, 3});
        int[] c = {1, 1, 5};
        nextPermutation(c);
        assert Arrays.equals(c, new int[] {1, 5, 1});

        long seed = 7;
        for (int round = 0; round < 300; round++) {
            int len = 1 + round % 6;
            int[] x = new int[len];
            for (int i = 0; i < len; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                x[i] = (int) ((seed >>> 16) % 4);
            }
            int[] fast = copyNext(x);
            int[] slow = nextByListing(x);
            assert (fast == null && slow == null) || Arrays.equals(fast, slow);
        }

        assert nextGreaterElement(12) == 21;
        assert nextGreaterElement(21) == -1;
        assert nextGreaterElement(2147483486) == -1;
        assert nextGreaterElement(230241) == 230412;

        assert Arrays.equals(prevPermOpt1(new int[] {3, 2, 1}), new int[] {3, 1, 2});
        assert Arrays.equals(prevPermOpt1(new int[] {1, 1, 5}), new int[] {1, 1, 5});
        assert Arrays.equals(prevPermOpt1(new int[] {1, 9, 4, 6, 7}), new int[] {1, 7, 4, 6, 9});
        assert Arrays.equals(prevPermOpt1(new int[] {3, 1, 1, 3}), new int[] {1, 3, 1, 3});

        assert getMinSwaps("5489355142", 4) == 2;
        assert getMinSwaps("11112", 4) == 4;
        assert getMinSwaps("00123", 1) == 1;

        assert smallestAbove("abc", "bba").equals("bca");
        assert smallestAbove("leet", "code").equals("eelt");
        assert smallestAbove("baba", "bbaa").equals("");
        assert lexPalindromicPermutation("baba", "abba").equals("baab");
        assert lexPalindromicPermutation("baba", "bbaa").equals("");
        assert lexPalindromicPermutation("abc", "abb").equals("");
        assert lexPalindromicPermutation("aac", "abb").equals("aca");

        for (int round = 0; round < 400; round++) {
            int len = 1 + round % 6;
            StringBuilder s = new StringBuilder(), t = new StringBuilder();
            for (int i = 0; i < len; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                s.append((char) ('a' + (seed >>> 16) % 3));
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                t.append((char) ('a' + (seed >>> 16) % 3));
            }
            assert smallestAbove(s.toString(), t.toString()).equals(bySearch(s.toString(), t.toString(), false));
            assert lexPalindromicPermutation(s.toString(), t.toString())
                .equals(bySearch(s.toString(), t.toString(), true));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] code = {4, 7, 1, 9, 8, 6, 5, 3, 2};
        listed = 0;
        int[] slow = nextByListing(code);
        steps = 0;
        int[] fast = code.clone();
        next(fast);
        System.out.println("9 wheels, listing: " + String.format("%,d", listed) + " arrangements");
        System.out.println("9 wheels, the turn: " + steps + " steps to " + Arrays.toString(fast));
        System.out.println("same answer: " + Arrays.equals(slow, fast));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Exchange two places | swap-two-boxes | `SwapTwoBoxes.swap` |
| Turn the tail back to front | swap-two-boxes | `SwapTwoBoxes.reverse` |
| First try: list them all | new | `NextPermutation.nextByListing` |
| Grow the last place that can grow | new | `NextPermutation.next` |
| Next Permutation | new | `NextPermutation.nextPermutation` |
| Next Greater Element III | new | `NextPermutation.nextGreaterElement` |
| Previous Permutation With One Swap | new | `NextPermutation.prevPermOpt1` |
| Minimum Adjacent Swaps to Reach the Kth Smallest Number | new | `NextPermutation.getMinSwaps` |
| Lexicographically Smallest Permutation Greater Than Target | new | `NextPermutation.smallestAbove` |
| Lexicographically Smallest Palindromic Permutation Greater Than Target | new | `NextPermutation.lexPalindromicPermutation` |


## What it costs

One walk in from the right, one more to find the digit to swap, and one reversal of the tail: at most about three passes over the n wheels, and no extra room beyond the code itself.


## Where it came from

This way of stepping to the next arrangement goes back to the Indian mathematician Narayana Pandita in the fourteenth century, and Knuth gives it as Algorithm L [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 4A, Addison-Wesley, 2011, section 7.2.1.2].


## Unlocked

- LC 31 Next Permutation · anchor
- LC 556 Next Greater Element III · structure
- LC 1053 Previous Permutation With One Swap · constraint
- LC 1850 Minimum Adjacent Swaps to Reach the Kth Smallest Number · combo
- LC 1842 Next Palindrome Using Same Digits · combo
- LC 3734 Lexicographically Smallest Palindromic Permutation Greater Than Target · combo
- LC 3720 Lexicographically Smallest Permutation Greater Than Target · combo


## The hook

The depot runs its vans in pairs on the long route, two drivers to a van, and a van moves only as fast as its slower driver. There are 8 drivers with known speeds, so 4 vans, and the manager wants the four van speeds to add up to as much as possible. There are 105 ways to pair 8 drivers, and the summer crew will have 40. Who should ride with the fastest driver?
