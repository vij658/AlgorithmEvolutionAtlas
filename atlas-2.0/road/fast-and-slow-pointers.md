---
stop: fast-and-slow-pointers
title: Fast and slow pointers
class: FastAndSlowPointers
builds_on: carry index-arithmetic
ideas: I-A0002 I-A0004
borrows:
status: draft
date: 2026-12-15
---

## The scene

The till's order list for the day holds 20,000 orders, and a quarter of them were cancelled and are marked 0. The manager wants the cancelled ones squeezed out in place: the real orders at the front in the order they came, the zeros pushed to the back, and no second list. The same job turns up again later in the day, when the checker asks whether the letters of a short code can be found, in order, inside a long receipt number.

## In hand

You can walk a row once and keep a little state in your hand. From Index arithmetic you have `reversed`, which turns a row back to front, and the habit of treating a place number as an ordinary number you can count with. From Carry the one you know that a single variable living outside the loop can carry the whole story from one step to the next.

## First try

Walk the list, and each time you meet a 0, shift every order after it one place to the left and put the 0 at the end. It works, and the five orders 0 1 0 3 12 come out as 1 3 12 0 0.

## The wall

Every cancelled order shifts everything behind it. With 5,000 zeros in 20,000 orders, the shifting moved items 62,507,500 times. Making a second list would be quick, but the manager said no second list, and the trouble with writing in place is plain: if you write a kept order to an earlier place, it seems you might overwrite one you have not read yet.

## The turn

Use two fingers moving the same way at different paces. The fast finger reads every place in turn. The slow finger marks where the next kept order will be written, and it moves only when the fast one finds an order to keep. The slow finger is never ahead of the fast one, so it only ever writes over a place that has already been read. When the fast finger reaches the end, the kept orders sit at the front in their old order, and the slow finger says how many there are; fill the rest with zeros. That is one reading of 20,000 places and 15,000 writes.

The same pair of fingers checks a code inside a receipt number. The fast finger walks the receipt, the slow one walks the code and moves only on a matching letter. If the slow finger reaches the end of the code, the code is there in order; if not, what it has not reached is what is missing. Run the slow finger from the right instead, as stones do when a box tips, and the kept items pile up at the other end.

## The tool

```java
public class FastAndSlowPointers {
    public static long moves;                            // items written or shifted

    // The first try: each time a cancelled order (0) turns up, shift everything after it one place left
    // and put the 0 at the end.
    public static void moveZeroesByShifting(int[] orders) {
        int n = orders.length, i = 0, checked = 0;
        while (checked < n) {
            checked++;
            if (orders[i] != 0) { i++; continue; }
            for (int j = i; j + 1 < n; j++) { orders[j] = orders[j + 1]; moves++; }
            orders[n - 1] = 0;
            moves++;
        }
    }

    // Two fingers going the same way: the fast one reads every place, the slow one marks where the next kept
    // item is written. Returns how many were kept; the kept items sit in order at the front.
    public static int keepAllBut(int[] row, int unwanted) {
        int slow = 0;
        for (int fast = 0; fast < row.length; fast++)
            if (row[fast] != unwanted) { row[slow++] = row[fast]; moves++; }
        return slow;
    }

    // Move every 0 to the end, keeping the order of the rest.
    public static void moveZeroes(int[] row) {
        int kept = keepAllBut(row, 0);
        for (int i = kept; i < row.length; i++) row[i] = 0;
    }

    // The same with the zeros at the front: reverse, push the zeros back, reverse again.
    public static int[] zeroesToFront(int[] row) {
        int[] r = IndexArithmetic.reversed(row);
        moveZeroes(r);
        return IndexArithmetic.reversed(r);
    }

    // Remove every copy of one value in place; the answer is how many remain.
    public static int removeElement(int[] nums, int val) {
        return keepAllBut(nums, val);
    }

    // Swaps of any two items needed to put the zeros at the end (a guess at the problem from its title):
    // every zero not already in the last block of zero places needs one swap.
    public static int swapsToMoveZeros(int[] nums) {
        int zeros = 0;
        for (int x : nums) if (x == 0) zeros++;
        int misplaced = 0;
        for (int i = 0; i < nums.length - zeros; i++) if (nums[i] == 0) misplaced++;
        return misplaced;
    }

    // Double a value that equals its neighbour and zero the neighbour, left to right; then push the zeros back.
    public static int[] applyOperations(int[] nums) {
        int[] a = new int[nums.length];
        for (int i = 0; i < nums.length; i++) a[i] = nums[i];
        for (int i = 0; i + 1 < a.length; i++)
            if (a[i] == a[i + 1]) { a[i] *= 2; a[i + 1] = 0; }
        moveZeroes(a);
        return a;
    }

    // How much of t can be matched, in order, by letters of s: the fast finger walks s, the slow one walks t and
    // moves only on a match. `cyclic` also lets a letter of s match the letter after it (z matches a).
    public static int matched(String s, String t, boolean cyclic) {
        int slow = 0;
        for (int fast = 0; fast < s.length() && slow < t.length(); fast++) {
            char c = s.charAt(fast), want = t.charAt(slow);
            char next = (char) ('a' + (c - 'a' + 1) % 26);
            if (c == want || (cyclic && next == want)) slow++;
        }
        return slow;
    }

    public static boolean isSubsequence(String s, String t) {
        return matched(t, s, false) == s.length();
    }

    // Letters to append to s so that t becomes a subsequence of it: whatever of t is left unmatched.
    public static int lettersToAppend(String s, String t) {
        return t.length() - matched(s, t, false);
    }

    public static boolean subsequenceAfterIncrements(String s, String t) {
        return matched(s, t, true) == t.length();
    }

    // Drop one block t[l..r] from t so the rest is a subsequence of s, making r - l + 1 as small as possible.
    // From the right: suf[j] is the latest place in s where t[j..] can start being matched. From the left the slow
    // finger matches t[0..i]; the right end of the dropped block only ever moves right.
    public static int smallestBlockToDrop(String s, String t) {
        int n = s.length(), m = t.length();
        int[] suf = new int[m + 1];
        suf[m] = n;
        int j = m - 1;
        for (int i = n - 1; i >= 0 && j >= 0; i--) if (s.charAt(i) == t.charAt(j)) suf[j--] = i;
        int r = j + 1;                                   // t[r..] matches from the right; t[0..r-1] must go
        int best = r;
        int p = 0;
        for (int i = 0; i < m && best > 0; i++) {
            while (p < n && s.charAt(p) != t.charAt(i)) p++;
            if (p == n) break;
            p++;                                         // t[0..i] matched, s used up to p - 1
            if (r <= i) r = i + 1;
            while (r < m && suf[r] < p) r++;
            best = Math.min(best, r - i - 1);
        }
        return best;
    }

    // Stones (#) slide right along each row until they meet an obstacle (*) or the wall; then the box is turned
    // a quarter to the right, so row i becomes column (rows - 1 - i).
    public static char[][] rotateTheBox(char[][] box) {
        int rows = box.length, cols = box[0].length;
        char[][] fallen = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            int slot = cols - 1;                         // the slow finger: where the next stone comes to rest
            for (int c = cols - 1; c >= 0; c--) {
                fallen[i][c] = box[i][c] == '*' ? '*' : '.';
                if (box[i][c] == '*') slot = c - 1;
                else if (box[i][c] == '#') { fallen[i][c] = '.'; fallen[i][slot--] = '#'; }
            }
        }
        char[][] out = new char[cols][rows];
        for (int i = 0; i < rows; i++)
            for (int c = 0; c < cols; c++) out[c][rows - 1 - i] = fallen[i][c];
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] a = {0, 1, 0, 3, 12};
        moveZeroes(a);
        assert java.util.Arrays.equals(a, new int[]{1, 3, 12, 0, 0});
        int[] b = {0, 1, 0, 3, 12};
        moveZeroesByShifting(b);
        assert java.util.Arrays.equals(b, new int[]{1, 3, 12, 0, 0});
        assert java.util.Arrays.equals(zeroesToFront(new int[]{1, 0, 2, 0, 3}), new int[]{0, 0, 1, 2, 3});
        int[] c = {0, 1, 2, 2, 3, 0, 4, 2};
        assert removeElement(c, 2) == 5 && c[0] == 0 && c[1] == 1 && c[2] == 3 && c[3] == 0 && c[4] == 4;
        assert swapsToMoveZeros(new int[]{0, 1, 0, 3}) == 1 && swapsToMoveZeros(new int[]{1, 2, 0, 0}) == 0;
        assert java.util.Arrays.equals(applyOperations(new int[]{1, 2, 2, 1, 1, 0}), new int[]{1, 4, 2, 0, 0, 0});
        assert isSubsequence("abc", "ahbgdc") && !isSubsequence("axc", "ahbgdc") && isSubsequence("", "x");
        assert lettersToAppend("coaching", "coding") == 4 && lettersToAppend("abcde", "a") == 0 && lettersToAppend("z", "abcde") == 5;
        assert subsequenceAfterIncrements("abc", "ad") && subsequenceAfterIncrements("zc", "ad") && !subsequenceAfterIncrements("ab", "d");
        assert smallestBlockToDrop("abacaba", "bzaa") == 1 && smallestBlockToDrop("cde", "xyz") == 3 && smallestBlockToDrop("abc", "ac") == 0;
        char[][] turned = rotateTheBox(new char[][]{{'#', '.', '*', '.'}, {'#', '#', '*', '.'}});
        assert turned.length == 4 && new String(turned[0]).equals("#.") && new String(turned[1]).equals("##")
            && new String(turned[2]).equals("**") && new String(turned[3]).equals("..");
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 20_000;
        int[] day = new int[n], copy = new int[n];
        for (int i = 0; i < n; i++) day[i] = copy[i] = i % 4 == 0 ? 0 : 100 + i;   // a quarter of the orders cancelled
        moves = 0;
        moveZeroesByShifting(day);
        long shifting = moves;
        moves = 0;
        moveZeroes(copy);
        System.out.println(n + " orders, " + n / 4 + " cancelled: shifting moved items " + shifting + " times, two fingers wrote " + moves + " in one reading of " + n);
        System.out.println("same result: " + java.util.Arrays.equals(day, copy));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: shift the rest left for each zero | new | `FastAndSlowPointers.moveZeroesByShifting` |
| Fast finger reads, slow finger writes | new | `FastAndSlowPointers.keepAllBut` |
| Zeros to the end | new | `FastAndSlowPointers.moveZeroes` |
| Turn a row back to front | index-arithmetic | `IndexArithmetic.reversed` |
| Zeros to the front | new | `FastAndSlowPointers.zeroesToFront` |
| Remove every copy of a value | new | `FastAndSlowPointers.removeElement` |
| Swaps to put the zeros last | new | `FastAndSlowPointers.swapsToMoveZeros` |
| Double equal neighbours, then push zeros back | new | `FastAndSlowPointers.applyOperations` |
| How much of one string another holds in order | new | `FastAndSlowPointers.matched` |
| Is one string inside another, in order | new | `FastAndSlowPointers.isSubsequence` |
| Letters still to add | new | `FastAndSlowPointers.lettersToAppend` |
| Inside after stepping some letters on | new | `FastAndSlowPointers.subsequenceAfterIncrements` |
| The smallest block to drop | new | `FastAndSlowPointers.smallestBlockToDrop` |
| Stones slide right, then the box turns | new | `FastAndSlowPointers.rotateTheBox` |

## What it costs

One reading of the row and at most one write per kept item: 20,000 reads and 15,000 writes for the day's orders, against 62,507,500 moves for shifting. No second list, only two numbers. Checking a code inside a receipt is one step per letter of the receipt.

## Where it came from

Keeping a read position and a separate write position in one array is the standard in-place way to filter, and it is how library routines that remove items from an array, such as the C++ remove algorithm, are described [label: documented] [src: Wikipedia, Erase-remove idiom]. Testing whether one sequence is a subsequence of another by a single greedy scan is a basic step in work on the longest common subsequence [label: documented] [src: Wikipedia, Subsequence]. The name "fast and slow pointers" for this pattern comes from interview and teaching material and has no known author [label: folklore].

## Unlocked

- LC 283 Move Zeroes · anchor
- LC 392 Is Subsequence · structure
- LC 2486 Append Characters to String to Make Subsequence · structure
- LC 2825 Make String a Subsequence Using Cyclic Increments · structure
- LC 27 Remove Element · constraint
- LC 2565 Subsequence With the Minimum Score · constraint
- LC 3936 Minimum Swaps to Move Zeros to End · constraint
- LC 1861 Rotating the Box · combo
- LC 2460 Apply Operations to an Array · combo

## The hook

With the cancelled orders gone, the treasurer wants the day's orders sorted by amount. Someone points out that two halves which are each already sorted can be merged into one sorted list with two fingers, one in each half. That is true, but it only moves the problem: how do you sort each half? And what if the answer is to treat each half exactly the way you are treating the whole?
