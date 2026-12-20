// V2 · 2026-12-20 17:28 CST
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;
import java.util.function.ToLongFunction;

// Layer 3: the blocks that stand on two layers of moves. Windows over sorted rows, the first real
// trees and lists, searches that halve, structures that answer a range at a time, and backtracking
// that knows how to prune.
public class Layer3 {

    // ---------------------------------------------------------------- two fingers on one row

    // @block I-A0003 Remove duplicates from sorted array
    // The fast finger reads, the slow finger writes only when the value differs from the last one kept.
    public static int dedupeSorted(int[] a) {
        int[] last = {Integer.MIN_VALUE};
        boolean[] first = {true};
        return Layer2.compact(a, x -> {
            boolean keep = first[0] || Layer0.compare(x, last[0]) != 0;
            first[0] = false;
            last[0] = x;
            return keep;
        });
    }

    // @block I-A0004 Move zeroes to end
    // Keep every non-zero in order at the slow finger, then fill what is left with zeros.
    public static void zeroesToEnd(int[] a) {
        int kept = Layer2.compact(a, x -> x != 0);
        Arrays.fill(a, kept, a.length, 0);
    }

    // @block I-A0005 Container with most water
    // The shorter wall caps the water, so only moving it inward can ever help.
    public static long mostWater(int[] h) {
        long[] best = {0};
        Layer2.inward(h.length, (lo, hi) -> {
            best[0] = Layer2.keepMax(best[0], Layer0.multiply((long) Math.min(h[lo], h[hi]), (long) (hi - lo)));
            return Layer0.compare(h[lo], h[hi]) < 0 ? 1 : -1;               // move the shorter wall
        });
        return best[0];
    }

    // @block I-A0008 Fixed-size sliding window
    // One running total: add the item that enters, subtract the one k places back. sums[i] covers i .. i+k-1.
    public static long[] windowSums(int n, int k, IntToLongFunction value) {
        if (k > n) return new long[0];
        long[] out = new long[n - k + 1];
        Layer2.onePass(n, 0, (sum, i) -> {
            long s = Layer0.add(sum, value.applyAsLong((int) i));
            if (i >= k) s = Layer0.subtract(s, value.applyAsLong((int) i - k));
            if (i >= k - 1) out[(int) i - k + 1] = s;
            return s;
        });
        return out;
    }

    // @block I-A0021 Prefix sum array
    // The running total stored at every place; pre[i + 1] is the sum of the first i + 1 items.
    public static long[] prefix(int[] a) { return Layer2.prefixSums(a); }
    public static long stretch(long[] pre, int from, int to) { return from > to ? 0 : Layer2.rangeSum(pre, from, to); }
    // A 2-D table of sums: pre[r][c] is the sum of the rectangle above and left of (r, c).
    public static long[][] prefix2D(int[][] g) {
        int rows = g.length, cols = rows == 0 ? 0 : g[0].length;
        long[][] pre = new long[rows + 1][cols + 1];
        for (int r = 0; r < rows; r++) {
            long[] rowPre = Layer2.prefixSums(g[r]);
            for (int c = 0; c < cols; c++) pre[r + 1][c + 1] = pre[r][c + 1] + Layer2.rangeSum(rowPre, 0, c);
        }
        return pre;
    }
    public static long box(long[][] pre, int r1, int c1, int r2, int c2) {
        return pre[r2 + 1][c2 + 1] - pre[r1][c2 + 1] - pre[r2 + 1][c1] + pre[r1][c1];
    }

    // @block I-A0030 Merge intervals
    // Sort by start, then stretch the last kept interval while the next overlaps it (touching counts).
    public static int[][] mergeIntervals(int[][] iv) {
        int[][] sorted = Layer1.sort(iv.clone(), (x, y) -> Integer.compare(x[0], y[0]));
        List<int[]> out = new ArrayList<>();
        Layer2.onePass(sorted.length, 0, (acc, i) -> {
            int[] cur = sorted[(int) i];
            int[] last = out.isEmpty() ? null : out.get(out.size() - 1);
            if (last != null && Layer1.overlap(last[0], last[1], cur[0], cur[1])) last[1] = Math.max(last[1], cur[1]);
            else out.add(new int[]{cur[0], cur[1]});
            return acc;
        });
        return out.toArray(new int[0][]);
    }

    // @block I-A0032 Interval list intersection
    // A finger in each sorted list, like a merge: record the overlap, advance the one that ends first.
    public static int[][] intersectIntervals(int[][] a, int[][] b) {
        List<int[]> out = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.length && j < b.length) {
            int lo = Math.max(a[i][0], b[j][0]), hi = Math.min(a[i][1], b[j][1]);
            if (lo <= hi) out.add(new int[]{lo, hi});
            if (Layer0.compare(a[i][1], b[j][1]) < 0) i++; else j++;        // like a merge: move the finger that ends first
        }
        return out.toArray(new int[0][]);
    }

    // @block I-A0037 Prefix product excluding self
    // Write the running product into each box before multiplying in that box's own item, once from each end.
    public static long[] productExceptSelf(int[] a) {
        int n = a.length;
        long[] out = new long[n];
        Layer2.onePass(n, 1, (prod, i) -> { out[(int) i] = prod; return Layer0.multiply(prod, (long) a[(int) i]); });
        Layer2.onePass(n, 1, (prod, k) -> { int i = n - 1 - (int) k; out[i] = Layer0.multiply(out[i], prod); return Layer0.multiply(prod, (long) a[i]); });
        return out;
    }

    // @block I-A0039 Running max/min arrays
    // best[i] is the largest (or smallest) item at or before i; the Right versions look at or after i.
    public static long[] maxLeft(int n, IntToLongFunction v) {
        long[] out = new long[n];
        long[] best = {Long.MIN_VALUE};
        Layer1.scan(n, i -> out[i] = best[0] = Layer2.keepMax(best[0], v.applyAsLong(i)));
        return out;
    }
    public static long[] maxRight(int n, IntToLongFunction v) {
        long[] out = new long[n];
        long[] best = {Long.MIN_VALUE};
        Layer1.scanBack(n, i -> out[i] = best[0] = Layer2.keepMax(best[0], v.applyAsLong(i)));
        return out;
    }
    public static long[] minLeft(int n, IntToLongFunction v) {
        long[] m = Layer3.maxLeft(n, i -> -v.applyAsLong(i));
        for (int i = 0; i < n; i++) m[i] = -m[i];
        return m;
    }
    public static long[] minRight(int n, IntToLongFunction v) {
        long[] m = Layer3.maxRight(n, i -> -v.applyAsLong(i));
        for (int i = 0; i < n; i++) m[i] = -m[i];
        return m;
    }

    // @block I-A0040 Maximum subarray (Kadane)
    // The best sum ending here is the item alone or the item added to the best ending just before.
    public static long maxSubarray(int n, IntToLongFunction v) {
        long[] endingHere = {Long.MIN_VALUE / 4};
        return Layer2.onePass(n, Long.MIN_VALUE, (best, i) -> {
            long x = v.applyAsLong((int) i);
            endingHere[0] = Layer1.max(x, endingHere[0] + x);
            return Layer2.keepMax(best, endingHere[0]);
        });
    }
    public static long minSubarray(int n, IntToLongFunction v) { return -Layer3.maxSubarray(n, i -> -v.applyAsLong(i)); }

    // @block I-A0042 Find missing number by index marking
    // Put each value 1..n in its own box by swaps; a box holding the wrong value names a missing number.
    public static void placeByValue(int[] a) {
        for (int i = 0; i < a.length; i++)
            while (a[i] >= 1 && a[i] <= a.length && Layer1.at(a, a[i] - 1) != a[i]) Layer1.swap(a, i, a[i] - 1);
    }
    public static List<Integer> missingValues(int[] values) {
        int[] a = values.clone();
        Layer3.placeByValue(a);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < a.length; i++) if (a[i] != i + 1) out.add(i + 1);
        return out;
    }
    public static List<Integer> repeatedValues(int[] values) {
        int[] a = values.clone();
        Layer3.placeByValue(a);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < a.length; i++) if (a[i] != i + 1) out.add(a[i]);
        return out;
    }

    // @block I-A0046 Reverse in place
    // Swap the two ends and move both fingers inward until they meet.
    public static void reverseRange(int[] a, int from, int to) {
        Layer2.inward(to - from + 1, (x, y) -> { Layer1.swap(a, from + x, from + y); return 0; });
    }
    public static String reversed(String s) {
        char[] c = s.toCharArray();
        Layer2.inward(c.length, (x, y) -> { Layer1.swap(c, x, y); return 0; });
        return new String(c);
    }
    // Rotate right by k with three reversals.
    public static void rotateRight(int[] a, int k) {
        int n = a.length;
        if (n == 0) return;
        k = (int) Layer1.mod(k, n);
        Layer3.reverseRange(a, 0, n - 1);
        Layer3.reverseRange(a, 0, k - 1);
        Layer3.reverseRange(a, k, n - 1);
    }

    // ---------------------------------------------------------------- grids

    // @block I-A0047 Spiral matrix traversal
    // Walk the four borders, then step each border inward, until the borders cross.
    public static List<Integer> spiralOrder(int rows, int cols, IntBinaryOperator at) {
        List<Integer> out = new ArrayList<>();
        int[] b = {0, rows - 1, 0, cols - 1};                              // top, bottom, left, right
        Layer2.simulate(() -> {
            if (b[0] > b[1] || b[2] > b[3]) return false;
            for (int c = b[2]; c <= b[3]; c++) out.add(at.applyAsInt(b[0], c));
            for (int r = b[0] + 1; r <= b[1]; r++) out.add(at.applyAsInt(r, b[3]));
            if (b[0] < b[1]) for (int c = b[3] - 1; c >= b[2]; c--) out.add(at.applyAsInt(b[1], c));
            if (b[2] < b[3]) for (int r = b[1] - 1; r > b[0]; r--) out.add(at.applyAsInt(r, b[2]));
            b[0]++; b[1]--; b[2]++; b[3]--;
            return true;
        });
        return out;
    }
    public static int[][] spiralFill(int rows, int cols, IntUnaryOperator valueAtStep) {
        int[][] g = Layer1.grid(rows, cols, 0);
        int[] k = {0};
        List<Integer> cells = Layer3.spiralOrder(rows, cols, (r, c) -> Layer1.cell(r, c, cols));
        for (int cell : cells) g[Layer1.rowOf(cell, cols)][Layer1.colOf(cell, cols)] = valueAtStep.applyAsInt(k[0]++);
        return g;
    }

    // @block I-A0052 Game of life in place
    // Count live neighbours from bit 0, write the next state into bit 1, then shift every cell down.
    public static void lifeStep(int[][] g, IntBinaryOperator rule) {
        int rows = g.length, cols = g[0].length;
        Layer2.simulate(1, () -> {
            for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
                int live = 0;
                for (int[] d : Layer1.steps8()) if (Layer1.inside(r + d[0], c + d[1], rows, cols)) live += Layer0.bit(g[r + d[0]][c + d[1]], 0);
                if (rule.applyAsInt(Layer0.bit(g[r][c], 0), live) == 1) g[r][c] = Layer0.withBit(g[r][c], 1);
            }
            for (int[] row : g) for (int c = 0; c < cols; c++) row[c] >>= 1;
            return true;
        });
    }
    public static int conway(int alive, int liveNeighbours) { return liveNeighbours == 3 || (alive == 1 && liveNeighbours == 2) ? 1 : 0; }

    // ---------------------------------------------------------------- one-pass tricks

    // @block I-A0054 Boyer-Moore majority vote
    // Each different item cancels one vote; a value in more than half the places outlasts every cancellation.
    public static int majorityCandidate(int[] a) {
        long[] cand = {0};
        Layer2.onePass(a.length, 0, (votes, i) -> {
            int x = a[(int) i];
            if (votes == 0) { cand[0] = x; return 1; }
            return Layer0.compare(x, cand[0]) == 0 ? votes + 1 : votes - 1;
        });
        return (int) cand[0];
    }

    // @block I-A0059 First missing positive
    // After placing every value 1..n in its own box, the first wrong box names the answer.
    public static int firstMissingPositive(int[] values) {
        List<Integer> missing = Layer3.missingValues(values);
        return missing.isEmpty() ? values.length + 1 : missing.get(0);
    }

    // @block I-A0060 Rearrange by alternating sign
    // Two write fingers: positives to the next even place, negatives to the next odd place.
    public static int[] alternateSigns(int[] a) {
        int[] out = new int[a.length];
        int[] at = {0, 1};
        Layer2.onePass(a.length, 0, (acc, i) -> {
            int x = a[(int) i], w = x > 0 ? 0 : 1;
            out[at[w]] = x;
            at[w] += 2;
            return acc;
        });
        return out;
    }

    // ---------------------------------------------------------------- halving

    // @block I-A0062 Lower bound
    // The first place whose value is at least the target, found by halving on a test that flips once.
    public static int lowerBound(int[] sorted, long target) { return (int) Layer2.firstTrue(0, sorted.length - 1, i -> sorted[(int) i] >= target); }
    public static int upperBound(int[] sorted, long target) { return (int) Layer2.firstTrue(0, sorted.length - 1, i -> sorted[(int) i] > target); }
    // The same first-yes search over any row whose test flips once from no to yes.
    public static int firstYesFast(int n, IntPredicate test) { return (int) Layer2.firstTrue(0, n - 1, i -> test.test((int) i)); }
    public static long countInRange(int[] sorted, long lo, long hi) { return Math.max(0, Layer3.upperBound(sorted, hi) - Layer3.lowerBound(sorted, lo)); }
    // The smallest value in [lo, hi] for which the test says yes (the test must flip once), or hi + 1.
    public static long firstYesIn(long lo, long hi, LongPredicate test) { return Layer2.firstTrue(lo, hi, test); }

    // @block I-A0067 Find peak element
    // If the middle is smaller than its right neighbour a peak lies right, else at or left of it.
    public static int findPeak(int n, IntToLongFunction v) {
        return Layer3.firstYesFast(n, i -> i == n - 1 || v.applyAsLong(i) > v.applyAsLong(i + 1));
    }

    // @block I-A0074 Median of two sorted arrays
    // Binary search the cut in the shorter row that leaves half of all items on the left.
    public static double medianOfTwo(int[] a, int[] b) {
        if (a.length > b.length) return Layer3.medianOfTwo(b, a);
        int m = a.length, n = b.length, half = (m + n + 1) / 2;
        int i = (int) Layer2.firstTrue(0, m, cut -> {
            int j = half - (int) cut;
            return cut >= m || j <= 0 || a[(int) cut] >= b[j - 1];        // too few taken from a until this holds
        });
        int j = half - i;
        long leftMax = Math.max(i > 0 ? a[i - 1] : Long.MIN_VALUE, j > 0 ? b[j - 1] : Long.MIN_VALUE);
        if (((m + n) & 1) == 1) return leftMax;
        long rightMin = Math.min(i < m ? a[i] : Long.MAX_VALUE, j < n ? b[j] : Long.MAX_VALUE);
        return (leftMax + rightMin) / 2.0;
    }

    // @block I-A0080 Exponential search
    // Double the reach until it passes the target, then halve inside the last doubling.
    public static int exponentialSearch(IntToLongFunction at, int size, long target) {
        long[] hi = {1};
        Layer2.simulate(() -> { if (hi[0] >= size || at.applyAsLong((int) hi[0]) >= target) return false; hi[0] = Layer0.multiply(hi[0], 2L); return true; });
        int lo = (int) (hi[0] / 2), top = (int) Math.min(hi[0], size - 1L);
        int p = (int) Layer2.firstTrue(lo, top, i -> at.applyAsLong((int) i) >= target);
        return p <= top && at.applyAsLong(p) == target ? p : -1;
    }

    // ---------------------------------------------------------------- sorting by moving items

    // @block I-A0083 Selection sort
    // Find the smallest of the unsorted part with a running best and swap it to the front of that part.
    public static void selectionSort(int[] a) {
        for (int i = 0; i < a.length; i++) {
            int from = i;
            int k = from + Layer2.argMin(a.length - from, j -> a[from + j]);
            Layer1.swap(a, i, k);
        }
    }

    // @block I-A0084 Merge sort
    // Sort each half by the same call, then merge the two sorted halves.
    public static int[] mergeSort(int[] a) {
        if (a.length < 2) return a.clone();
        int mid = a.length / 2;
        return Layer2.merge(Layer3.mergeSort(Arrays.copyOfRange(a, 0, mid)), Layer3.mergeSort(Arrays.copyOfRange(a, mid, a.length)));
    }
    public static long inversions(int[] a) { return Layer2.sortCountingInversions(a.clone(), 0, a.length - 1); }

    // @block I-A0112 Largest number by concatenation
    // a goes before b when a written before b gives the bigger result.
    public static String largestConcatenation(int[] nums) {
        String[] s = new String[nums.length];
        for (int i = 0; i < s.length; i++) s[i] = String.valueOf(nums[i]);
        int[] order = Layer2.orderOf(s.length, (x, y) -> (s[y] + s[x]).compareTo(s[x] + s[y]));
        StringBuilder out = new StringBuilder();
        for (int i : order) out.append(s[i]);
        return out.length() > 0 && out.charAt(0) == '0' ? "0" : out.toString();
    }

    // @block I-A0118 Interval scheduling sorted by end
    // Sorted by end, keeping one that starts after the last kept end never blocks a better choice.
    // touching says whether an interval may start exactly where the last one ended.
    public static int mostDisjoint(int[][] iv, boolean touching) {
        int[][] sorted = Layer1.sort(iv.clone(), (x, y) -> Integer.compare(x[1], y[1]));
        long[] end = {Long.MIN_VALUE};
        return (int) Layer2.onePass(sorted.length, 0, (count, i) -> {
            int[] cur = sorted[(int) i];
            boolean clash = end[0] != Long.MIN_VALUE && (touching ? cur[0] < end[0] : cur[0] <= end[0]);   // touching: may one start where the last ended
            if (clash) return count;
            end[0] = cur[1];
            return count + 1;
        });
    }

    // @block I-A0120 Minimum swaps to sort
    // Each cycle of length c in the "where must it go" map takes c minus 1 swaps.
    public static int minSwapsToSort(int[] a) { return Layer2.cycleSortSwaps(a.clone()); }
    // ---------------------------------------------------------------- linked lists

    // @block I-A0121 Reverse list iteratively
    // Keep the node before in a variable; aim each node back at it, then step forward.
    public static Layer1.ListNode reverseIter(Layer1.ListNode head) {
        Layer1.ListNode[] prev = {null}, cur = {head};
        Layer2.simulate(() -> {
            if (cur[0] == null) return false;
            Layer1.ListNode next = cur[0].next;
            cur[0].next = prev[0];
            prev[0] = cur[0];
            cur[0] = next;
            return true;
        });
        return prev[0];
    }
    // Reverse the nodes from position left to right (1-based), leaving the rest in place.
    public static Layer1.ListNode reverseBetween(Layer1.ListNode head, int left, int right) {
        Layer1.ListNode dummy = new Layer1.ListNode(0, head);
        Layer1.ListNode before = Layer2.nodeAt(dummy, left - 1), tail = Layer2.nodeAt(dummy, right), after = tail.next;
        tail.next = null;
        Layer1.ListNode first = before.next;
        before.next = Layer3.reverseIter(first);
        first.next = after;
        return dummy.next;
    }

    // @block I-A0125 Detect cycle (Floyd)
    // Two walkers at speeds one and two meet inside a loop; then a walker from the head and one from the meeting
    // point, both at speed one, meet at the loop's entry.
    public static Layer1.ListNode cycleEntry(Layer1.ListNode head) {
        if (!Layer2.hasCycle(head)) return null;
        Layer1.ListNode slow = head, fast = head;
        do { slow = slow.next; fast = fast.next.next; } while (slow != fast);
        for (slow = head; slow != fast; slow = slow.next, fast = fast.next) { }
        return slow;
    }

    // @block I-A0127 Middle node slow-fast
    // When the fast walker runs out, the slow one stands at the middle (the second middle for even length).
    public static Layer1.ListNode middleNode(Layer1.ListNode head) { return Layer2.middle(head); }
    // The node just before the middle, so a list can be cut into two halves.
    public static Layer1.ListNode beforeMiddle(Layer1.ListNode head) {
        Layer1.ListNode slow = head, fast = head.next;
        while (fast != null && fast.next != null && fast.next.next != null) { slow = slow.next; fast = fast.next.next; }
        return slow;
    }

    // @block I-A0128 Nth node from end
    // Send a front finger n ahead, then move both; when the front runs off, the back one is n from the end.
    public static Layer1.ListNode removeNthFromEnd(Layer1.ListNode head, int n) {
        Layer1.ListNode dummy = new Layer1.ListNode(0, head), front = dummy, back = dummy;
        for (int i = 0; i <= n; i++) front = front.next;
        while (front != null) { front = front.next; back = back.next; }
        Layer2.removeAfter(back);
        return dummy.next;
    }

    // @block I-A0129 Merge two sorted lists
    // Hook the smaller front onto the result and repeat; order is transitive, so the result stays sorted.
    public static Layer1.ListNode mergeLists(Layer1.ListNode a, Layer1.ListNode b) {
        Layer1.ListNode dummy = new Layer1.ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (Layer0.compare(a.val, b.val) <= 0) { tail.next = a; a = a.next; } else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;
        return dummy.next;
    }
    // Sort a list by cutting it at the middle and merging the sorted halves.
    public static Layer1.ListNode sortList(Layer1.ListNode head) {
        if (head == null || head.next == null) return head;
        Layer1.ListNode cut = Layer3.beforeMiddle(head), second = cut.next;
        cut.next = null;
        return Layer3.mergeLists(Layer3.sortList(head), Layer3.sortList(second));
    }

    // @block I-A0132 Remove duplicates from sorted list
    // Unlink each next node that equals the current one.
    public static Layer1.ListNode dedupeList(Layer1.ListNode head) {
        for (Layer1.ListNode cur = head; cur != null; ) {
            if (cur.next != null && Layer0.compare(cur.next.val, cur.val) == 0) Layer2.removeAfter(cur); else cur = cur.next;
        }
        return head;
    }

    // @block I-A0133 Delete node given only the node
    // Copy the next value in and skip the next node.
    public static void deleteInPlace(Layer1.ListNode node) {
        node.val = node.next.val;
        Layer2.removeAfter(node);
    }

    // @block I-A0136 Add two numbers as lists
    // Lowest digit first: add column by column with Layer2's column addition and build the result list.
    public static Layer1.ListNode addLists(Layer1.ListNode a, Layer1.ListNode b) {
        int[] da = Layer1.toArray(a), db = Layer1.toArray(b);
        Layer2.reverse(da, 0, da.length - 1);                               // column addition wants the high digit first
        Layer2.reverse(db, 0, db.length - 1);
        int[] sum = Layer2.addColumns(da, db, 10);
        Layer2.reverse(sum, 0, sum.length - 1);
        return Layer1.list(sum);
    }

    // @block I-A0138 Partition list around value
    // Send each node to one of two chains by its value, then join them.
    public static Layer1.ListNode partitionList(Layer1.ListNode head, IntPredicate goesFirst) {
        Layer1.ListNode low = new Layer1.ListNode(0), high = new Layer1.ListNode(0), lt = low, ht = high;
        for (Layer1.ListNode cur = head; cur != null; cur = cur.next) {
            if (Layer0.choose(goesFirst.test(cur.val), true, false)) { lt.next = cur; lt = cur; } else { ht.next = cur; ht = cur; }
        }
        ht.next = null;
        lt.next = high.next;
        return low.next;
    }

    // ---------------------------------------------------------------- stacks and queues

    // @block I-A0141 Balanced parentheses
    // Push each opener; a closer must match the newest waiting opener.
    public static boolean bracketsMatch(String s, String opens, String closes) {
        Layer2.IntStack st = new Layer2.IntStack();
        for (char ch : s.toCharArray()) {
            int o = opens.indexOf(ch), c = closes.indexOf(ch);
            if (o >= 0) st.push(o);
            else if (c >= 0 && (st.isEmpty() || Layer0.compare(st.pop(), c) != 0)) return false;
        }
        return st.isEmpty();
    }

    // @block I-A0142 Min stack
    // Each box also stores the smallest value at or below it.
    public static class MinStack {
        public final Layer2.IntStack values = new Layer2.IntStack(), mins = new Layer2.IntStack();
        public void push(int x) { values.push(x); mins.push(mins.isEmpty() ? x : (int) Layer2.keepMin(mins.peek(), x)); }
        public int pop() { mins.pop(); return values.pop(); }
        public int top() { return values.peek(); }
        public int min() { return mins.peek(); }
        public boolean isEmpty() { return values.isEmpty(); }
    }

    // @block I-A0144 Evaluate reverse Polish notation
    // Numbers wait on a stack; an operator pops two, the older first, and pushes the result.
    public static long evalRPN(String[] tokens) {
        Layer2.Stack<Long> st = new Layer2.Stack<>();
        Layer1.scan(tokens.length, i -> {
            String t = tokens[i];
            if (t.length() == 1 && "+-*/".indexOf(t.charAt(0)) >= 0) {
                long b = st.pop(), a = st.pop();
                char op = t.charAt(0);
                st.push(op == '+' ? Layer0.add(a, b) : op == '-' ? Layer0.subtract(a, b) : op == '*' ? Layer0.multiply(a, b) : a / b);
            } else st.push(Long.parseLong(t));
        });
        return st.pop();
    }

    // @block I-A0149 Next greater element
    // The stack holds places still waiting for something bigger; an arrival pops every waiting place it beats.
    // next[i] is the first place after i whose value beats v[i] by the test, or -1.
    public static int[] nextWhere(int n, BiPredicate<Integer, Integer> beats) {
        int[] next = new int[n];
        Arrays.fill(next, -1);
        Layer2.IntStack waiting = new Layer2.IntStack();
        Layer1.scan(n, i -> {
            while (!waiting.isEmpty() && beats.test(i, waiting.peek())) next[waiting.pop()] = i;
            waiting.push(i);
        });
        return next;
    }
    public static int[] nextGreater(int[] a) { return Layer3.nextWhere(a.length, (i, j) -> Layer0.compare(a[i], a[j]) > 0); }
    public static int[] nextSmaller(int[] a) { return Layer3.nextWhere(a.length, (i, j) -> Layer0.compare(a[i], a[j]) < 0); }
    // prev[i] is the last place before i whose value beats v[i] by the test, or -1.
    public static int[] previousWhere(int n, BiPredicate<Integer, Integer> beats) {
        int[] back = Layer3.nextWhere(n, (i, j) -> beats.test(n - 1 - i, n - 1 - j));
        int[] prev = new int[n];
        for (int i = 0; i < n; i++) prev[n - 1 - i] = back[i] < 0 ? -1 : n - 1 - back[i];
        return prev;
    }
    public static int[] previousGreater(int[] a) { return Layer3.previousWhere(a.length, (i, j) -> Layer0.compare(a[i], a[j]) > 0); }
    public static int[] previousSmaller(int[] a) { return Layer3.previousWhere(a.length, (i, j) -> Layer0.compare(a[i], a[j]) < 0); }

    // @block I-A0162 Queue using two stacks
    // New items go on the in-stack; the out-stack is refilled only when empty, so each item crosses once.
    public static class TwoStackQueue {
        public final Layer2.IntStack in = new Layer2.IntStack(), out = new Layer2.IntStack();
        public void offer(int x) { in.push(x); }
        public int poll() { shift(); return out.pop(); }
        public int peek() { shift(); return out.peek(); }
        public boolean isEmpty() { return in.isEmpty() && out.isEmpty(); }
        public void shift() { if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop()); }
    }

    // @block I-A0163 Stack using two queues
    // After adding, move every older item from the front to the back, so the newest leaves first.
    public static class QueueStack {
        public Layer2.IntQueue q = new Layer2.IntQueue();
        public void push(int x) {
            q.offer(x);
            for (int k = q.size() - 1; k > 0; k--) q.offer(q.poll());
        }
        public int pop() { return q.poll(); }
        public int top() { return q.peek(); }
        public boolean isEmpty() { return q.isEmpty(); }
    }

    // @block I-A0164 Circular queue
    // Front and back are taken modulo the row's length, so freed boxes are reused.
    public static class RingQueue {
        public final int[] boxes;
        public int front, size;
        public RingQueue(int capacity) { boxes = new int[capacity]; }
        public boolean offer(int x) { if (size == boxes.length) return false; boxes[(int) Layer1.mod(front + size, boxes.length)] = x; size++; return true; }
        public boolean offerFront(int x) { if (size == boxes.length) return false; front = (int) Layer1.mod(front - 1, boxes.length); boxes[front] = x; size++; return true; }
        public int poll() { int x = boxes[front]; front = (int) Layer1.mod(front + 1, boxes.length); size--; return x; }
        public int pollBack() { size--; return boxes[(int) Layer1.mod(front + size, boxes.length)]; }
        public int peek() { return boxes[front]; }
        public int peekBack() { return boxes[(int) Layer1.mod(front + size - 1, boxes.length)]; }
        public boolean isEmpty() { return size == 0; }
        public boolean isFull() { return size == boxes.length; }
    }

    // @block I-A0169 Hit counter
    // Times arrive in order, so old hits sit at the front and are dropped there before counting.
    public static class HitCounter {
        public final Layer2.IntQueue times = new Layer2.IntQueue();
        public final int window;
        public HitCounter(int window) { this.window = window; }
        public void hit(int t) { times.offer(t); }
        public int count(int now) {
            while (!times.isEmpty() && Layer0.compare(times.peek(), now - window) <= 0) times.poll();
            return times.size();
        }
    }

    // ---------------------------------------------------------------- trees

    // @block I-A0181 Inorder traversal
    // Left part, the node, then the right part; a search tree comes out sorted.
    public static void inorderVisit(Layer2.TreeNode t, Consumer<Layer2.TreeNode> visit) {
        if (t == null) return;
        Layer3.inorderVisit(t.left, visit);
        visit.accept(t);
        Layer3.inorderVisit(t.right, visit);
    }
    public static List<Integer> inorderValues(Layer2.TreeNode t) {
        List<Integer> out = new ArrayList<>();
        Layer3.inorderVisit(t, x -> out.add(x.val));
        return out;
    }

    // @block I-A0182 Preorder traversal
    // The node first, then its left part, then its right part.
    public static void preorderVisit(Layer2.TreeNode t, Consumer<Layer2.TreeNode> visit) {
        if (t == null) return;
        visit.accept(t);
        Layer3.preorderVisit(t.left, visit);
        Layer3.preorderVisit(t.right, visit);
    }
    public static List<Integer> preorderValues(Layer2.TreeNode t) {
        List<Integer> out = new ArrayList<>();
        Layer3.preorderVisit(t, x -> out.add(x.val));
        return out;
    }

    // @block I-A0183 Postorder traversal
    // Both children before the node, so the node can combine its children's answers.
    public static <R> R postorder(Layer2.TreeNode t, R empty, TriFunction<Layer2.TreeNode, R, R, R> combine) {
        if (t == null) return empty;
        R l = Layer3.postorder(t.left, empty, combine), r = Layer3.postorder(t.right, empty, combine);
        return combine.apply(t, l, r);
    }
    public interface TriFunction<A, B, C, R> { R apply(A a, B b, C c); }
    public static List<Integer> postorderValues(Layer2.TreeNode t) {
        List<Integer> out = new ArrayList<>();
        Layer3.postorder(t, 0, (node, l, r) -> { out.add(node.val); return 0; });
        return out;
    }

    // @block I-A0184 Level order traversal
    // The queue holds one level; its nodes' children form the next.
    public static List<List<Layer2.TreeNode>> levels(Layer2.TreeNode root) {
        List<List<Layer2.TreeNode>> out = new ArrayList<>();
        Layer2.Queue<Layer2.TreeNode> q = new Layer2.Queue<>();
        if (root != null) q.offer(root);
        while (!q.isEmpty()) {
            List<Layer2.TreeNode> level = new ArrayList<>();
            for (int k = q.size(); k > 0; k--) {
                Layer2.TreeNode t = q.poll();
                level.add(t);
                if (t.left != null) q.offer(t.left);
                if (t.right != null) q.offer(t.right);
            }
            out.add(level);
        }
        return out;
    }
    public static List<List<Integer>> levelValues(Layer2.TreeNode root) {
        List<List<Integer>> out = new ArrayList<>();
        for (List<Layer2.TreeNode> level : Layer3.levels(root)) { List<Integer> v = new ArrayList<>(); for (Layer2.TreeNode t : level) v.add(t.val); out.add(v); }
        return out;
    }

    // @block I-A0191 Maximum depth
    // One more than the deeper child.
    public static int maxDepth(Layer2.TreeNode t) { return Layer3.postorder(t, 0, (node, l, r) -> 1 + (int) Layer2.keepMax(l, r)); }
    public static int minDepth(Layer2.TreeNode t) {
        return Layer3.postorder(t, 0, (node, l, r) -> 1 + (node.left == null ? r : node.right == null ? l : (int) Layer2.keepMin(l, r)));
    }

    // @block I-A0196 Same tree
    // Two empty trees match; otherwise the roots and both pairs of children must match.
    public static boolean sameTree(Layer2.TreeNode a, Layer2.TreeNode b) {
        if (a == null || b == null) return a == b;
        return Layer0.compare(a.val, b.val) == 0 && Layer3.sameTree(a.left, b.left) && Layer3.sameTree(a.right, b.right);
    }
    public static boolean mirrorTrees(Layer2.TreeNode a, Layer2.TreeNode b) {
        if (a == null || b == null) return a == b;
        return Layer0.compare(a.val, b.val) == 0 && Layer3.mirrorTrees(a.left, b.right) && Layer3.mirrorTrees(a.right, b.left);
    }

    // @block I-A0201 BST insert
    // Smaller keys left, larger right, so one walk down discards a side at every step.
    public static Layer2.TreeNode bstInsert(Layer2.TreeNode t, int key) {
        if (t == null) return new Layer2.TreeNode(key);
        if (Layer0.compare(key, t.val) < 0) t.left = Layer3.bstInsert(t.left, key); else t.right = Layer3.bstInsert(t.right, key);
        return t;
    }
    public static Layer2.TreeNode bstFind(Layer2.TreeNode t, int key) {
        while (t != null && t.val != key) t = Layer0.compare(key, t.val) < 0 ? t.left : t.right;
        return t;
    }
    public static boolean isBST(Layer2.TreeNode t) {
        List<Integer> v = Layer3.inorderValues(t);
        int[] a = new int[v.size()];
        for (int i = 0; i < a.length; i++) a[i] = v.get(i);
        return Layer0.firstIndex(1, a.length, i -> a[i] <= a[i - 1]) < 0;   // strictly rising in order
    }
    // ---------------------------------------------------------------- structures for ranges and order

    // @block I-A0249 Skip list
    // A sorted list with express lanes; a search drops down a lane each time the next step would pass the key.
    public static class SkipList {
        public static final int LEVELS = 16;
        public final Node head = new Node(Integer.MIN_VALUE, LEVELS);
        public final Random coin = new Random(7);
        public static class Node { public final int key; public final Node[] next; public Node(int key, int levels) { this.key = key; next = new Node[levels]; } }
        public Node[] path(int key) {
            Node[] update = new Node[LEVELS];
            Node cur = head;
            for (int lv = LEVELS - 1; lv >= 0; lv--) {
                while (cur.next[lv] != null && Layer0.compare(cur.next[lv].key, key) < 0) cur = cur.next[lv];
                update[lv] = cur;
            }
            return update;
        }
        public boolean contains(int key) { Node n = path(key)[0].next[0]; return n != null && n.key == key; }
        public void add(int key) {
            Node[] update = path(key);
            int levels = 1;
            while (levels < LEVELS && coin.nextBoolean()) levels++;
            Node n = new Node(key, levels);
            for (int lv = 0; lv < levels; lv++) { n.next[lv] = update[lv].next[lv]; update[lv].next[lv] = n; }
        }
        public boolean erase(int key) {
            Node[] update = path(key);
            Node n = update[0].next[0];
            if (n == null || n.key != key) return false;
            for (int lv = 0; lv < n.next.length; lv++) if (update[lv].next[lv] == n) update[lv].next[lv] = n.next[lv];
            return true;
        }
    }
    // The halving search the express lanes imitate, kept for the record.
    public static boolean skipSearchAgrees(int[] sorted, int key) { return (Layer2.binarySearch(sorted, key) >= 0) == skipFrom(sorted).contains(key); }
    public static SkipList skipFrom(int[] values) { SkipList s = new SkipList(); for (int v : values) s.add(v); return s; }

    // @block I-A0252 Segment tree
    // Node k covers a range; its children 2k and 2k + 1 cover the halves, so a range is about log n nodes.
    public static class SegmentTree {
        public final int n;
        public final long[] node;
        public final LongBinaryOperator combine;
        public final long empty;
        public SegmentTree(long[] values, LongBinaryOperator combine, long empty) {
            n = Math.max(1, values.length);
            node = new long[4 * n];
            this.combine = combine;
            this.empty = empty;
            Arrays.fill(node, empty);
            if (values.length > 0) build(1, 0, n - 1, values);
        }
        public void build(int k, int lo, int hi, long[] v) {
            if (lo == hi) { node[k] = v[lo]; return; }
            int mid = (lo + hi) / 2;
            build((int) Layer2.leftChild(k), lo, mid, v);
            build((int) Layer2.leftChild(k) + 1, mid + 1, hi, v);
            node[k] = combine.applyAsLong(node[2 * k], node[2 * k + 1]);
        }
        public void set(int i, long value) { set(1, 0, n - 1, i, value); }
        public void set(int k, int lo, int hi, int i, long value) {
            if (lo == hi) { node[k] = value; return; }
            int mid = (lo + hi) / 2;
            if (i <= mid) set(2 * k, lo, mid, i, value); else set(2 * k + 1, mid + 1, hi, i, value);
            node[k] = combine.applyAsLong(node[2 * k], node[2 * k + 1]);
        }
        public long get(int i) { return query(i, i); }
        public long query(int from, int to) { return from > to ? empty : query(1, 0, n - 1, from, to); }
        public long query(int k, int lo, int hi, int from, int to) {
            if (to < lo || hi < from) return empty;
            if (from <= lo && hi <= to) return node[k];
            int mid = (lo + hi) / 2;
            return combine.applyAsLong(query(2 * k, lo, mid, from, to), query(2 * k + 1, mid + 1, hi, from, to));
        }
    }
    public static SegmentTree sumTree(long[] v) { return new SegmentTree(v, Long::sum, 0); }
    public static SegmentTree maxTree(long[] v) { return new SegmentTree(v, Math::max, Long.MIN_VALUE); }
    public static SegmentTree minTree(long[] v) { return new SegmentTree(v, Math::min, Long.MAX_VALUE); }
    // The same summary over a range, using the divide and conquer of layer 2 directly.
    public static long rangeByHalves(long[] v, int from, int to, LongBinaryOperator combine) {
        return Layer2.divideAndConquer(from, to, i -> v[i], combine);
    }

    // @block I-A0260 Quadtree
    // A square is a leaf when all its cells agree, otherwise four children for its quarters.
    public static class QuadNode {
        public final boolean leaf;
        public final int value;
        public final QuadNode[] kids;
        public QuadNode(int value) { leaf = true; this.value = value; kids = null; }
        public QuadNode(QuadNode[] kids) { leaf = false; value = -1; this.kids = kids; }
    }
    public static QuadNode quadtree(int[][] g, int r, int c, int size) {
        boolean same = true;
        for (int i = r; i < r + size && same; i++) for (int j = c; j < c + size; j++) if (g[i][j] != g[r][c]) { same = false; break; }
        if (same) return new QuadNode(g[r][c]);
        int h = size / 2;
        return new QuadNode(new QuadNode[]{quadtree(g, r, c, h), quadtree(g, r, c + h, h), quadtree(g, r + h, c, h), quadtree(g, r + h, c + h, h)});
    }
    public static int quadLeaves(QuadNode q) {
        if (q.leaf) return 1;
        return (int) Layer2.divideAndConquer(0, 3, i -> Layer3.quadLeaves(q.kids[i]), Long::sum);
    }

    // ---------------------------------------------------------------- graphs

    // @block I-A0283 Bellman-Ford
    // Repeat n - 1 times: lower each edge's end through its start. dist is null if a negative cycle is reachable.
    // Edges are {from, to, weight}; rounds limits how many edges a path may use (n - 1 for the plain version).
    public static long[] bellmanFord(int n, int[][] edges, int start, int rounds) {
        long INF = Long.MAX_VALUE / 4;
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        dist[start] = 0;
        for (int r = 0; r < rounds; r++) {
            long[] before = dist.clone();                                   // each round adds at most one edge to every path
            for (int[] e : edges) if (before[e[0]] < INF) dist[e[1]] = Layer2.keepMin(dist[e[1]], before[e[0]] + e[2]);
        }
        return dist;
    }
    public static boolean hasNegativeCycle(int n, int[][] edges) {
        long[] dist = new long[n];                                          // a zero start everywhere reaches every cycle
        for (int r = 0; r < n; r++) for (int[] e : edges) if (dist[e[0]] + e[2] < dist[e[1]]) { if (r == n - 1) return true; dist[e[1]] = dist[e[0]] + e[2]; }
        return false;
    }
    public static long unreachable() { return Long.MAX_VALUE / 4; }

    // @block I-A0323 Kruskal MST
    // Take edges from cheapest up and keep each one whose ends union-find shows apart. Returns the total cost,
    // or -1 when the graph is not connected. Edges are {a, b, weight}.
    public static long kruskal(int n, int[][] edges) {
        int[][] sorted = Layer2.sortRows(edges.clone(), (x, y) -> Integer.compare(x[2], y[2]));
        Layer1.UnionFind uf = new Layer1.UnionFind(n);
        long cost = 0;
        for (int[] e : sorted) if (uf.union(e[0], e[1])) cost += e[2];
        return uf.groups == 1 ? cost : -1;
    }

    // @block I-A0338 Union-find with rollback
    // Union by rank without compression; each union is recorded so the newest can be undone.
    public static class RollbackUnionFind {
        public final Layer2.RankUnionFind uf;
        public final Layer2.IntStack history = new Layer2.IntStack();
        public int groups;
        public RollbackUnionFind(int n) { uf = new Layer2.RankUnionFind(n); groups = n; }
        public int find(int x) { return uf.find(x); }
        public boolean union(int a, int b) {
            int ra = uf.find(a), rb = uf.find(b);
            if (ra == rb) { history.push(-1); return false; }
            if (uf.rank[ra] < uf.rank[rb]) { int t = ra; ra = rb; rb = t; }
            uf.parent[rb] = ra;
            boolean grew = uf.rank[ra] == uf.rank[rb];
            if (grew) uf.rank[ra]++;
            history.push(rb * 2 + (grew ? 1 : 0));
            groups--;
            return true;
        }
        public void undo() {
            int h = history.pop();
            if (h < 0) return;
            int rb = h / 2, ra = uf.parent[rb];
            if (h % 2 == 1) uf.rank[ra]--;
            uf.parent[rb] = rb;
            groups++;
        }
    }

    // @block I-A0364 Clique finding
    // For small groups: a triangle is an edge whose two ends share a neighbour.
    public static long countTriangles(int n, int[][] edges) {
        boolean[][] adj = new boolean[n][n];
        for (int[] e : edges) { adj[e[0]][e[1]] = true; adj[e[1]][e[0]] = true; }
        long count = 0;
        for (int[] e : edges) for (int w = 0; w < n; w++) if (adj[e[0]][w] && adj[e[1]][w]) count++;
        return count / 3;
    }
    // Whether the chosen nodes are all joined to each other.
    public static boolean isClique(boolean[][] adj, List<Integer> nodes) {
        for (int i = 0; i < nodes.size(); i++) for (int j = i + 1; j < nodes.size(); j++) if (!adj[nodes.get(i)][nodes.get(j)]) return false;
        return true;
    }
    public static int largestClique(boolean[][] adj) {
        int[] ids = new int[adj.length];
        for (int i = 0; i < ids.length; i++) ids[i] = i;
        int best = 0;
        for (List<Integer> s : Layer2.subsets(ids)) if (s.size() > best && Layer3.isClique(adj, s)) best = s.size();
        return best;
    }

    // @block I-A0482 Subset enumeration 3^n
    // Every submask of mask, by stepping sub to (sub - 1) AND mask; across all masks, 3^n steps.
    public static void eachSubmask(int mask, IntConsumer visit) {
        for (int sub = mask; ; sub = (sub - 1) & mask) { visit.accept(sub); if (sub == 0) break; }
    }
    public static long countSubmaskPairs(int n) {
        long[] count = {0};
        Layer2.eachSubset(n, mask -> Layer3.eachSubmask(mask, sub -> count[0]++));
        return count[0];
    }

    // ---------------------------------------------------------------- backtracking families

    // @block I-A0562 Subsets with duplicates
    // Sort, then at one depth skip an item equal to the one just tried.
    public static void distinctSubsetsFrom(int[] a, int start, List<Integer> chosen, List<List<Integer>> out) {
        out.add(new ArrayList<>(chosen));
        for (int i = start; i < a.length; i++) {
            if (i > start && a[i] == a[i - 1]) continue;                    // same value at the same depth
            chosen.add(a[i]);
            Layer3.distinctSubsetsFrom(a, i + 1, chosen, out);
            chosen.remove(chosen.size() - 1);
        }
    }
    public static List<List<Integer>> distinctSubsets(int[] items) {
        int[] a = Layer1.sort(items.clone());
        List<List<Integer>> out = new ArrayList<>();
        Layer3.distinctSubsetsFrom(a, 0, new ArrayList<>(), out);
        return out;
    }
    public static int subsetCountCheck(int[] distinct) { return Layer2.subsets(distinct).size(); }

    // @block I-A0563 Permutations
    // Used marks say which items are free; mark before going deeper, clear on return.
    public static List<List<Integer>> permutationsOf(int[] items) {
        List<List<Integer>> out = new ArrayList<>();
        for (int[] p : Layer2.permutations(items.length)) { List<Integer> v = new ArrayList<>(); for (int i : p) v.add(items[i]); out.add(v); }
        return out;
    }
    // Distinct orderings of a list with repeats: an equal value is used only after its twin to the left.
    public static List<List<Integer>> distinctPermutations(int[] items) {
        int[] a = Layer1.sort(items.clone());
        List<List<Integer>> out = new ArrayList<>();
        Layer2.backtrack(a.length, a.length, (path, depth, c) -> {
            for (int d = 0; d < depth; d++) if (path[d] == c) return false;
            if (c > 0 && a[c] == a[c - 1]) { boolean twinUsed = false; for (int d = 0; d < depth; d++) if (path[d] == c - 1) twinUsed = true; if (!twinUsed) return false; }
            return true;
        }, p -> { List<Integer> v = new ArrayList<>(); for (int i : p) v.add(a[i]); out.add(v); });
        return out;
    }

    // @block I-A0565 Combinations
    // Choose items in increasing order, so the same set is never built twice.
    public static List<List<Integer>> combinations(int n, int k) {
        List<List<Integer>> out = new ArrayList<>();
        Layer2.backtrack(k, n, (path, depth, c) -> depth == 0 || Layer0.compare(c, path[depth - 1]) > 0,
                p -> { List<Integer> v = new ArrayList<>(); for (int x : p) v.add(x + 1); out.add(v); });
        return out;
    }

    // @block I-A0566 Combination sum
    // Choose a candidate at or after the last one used and subtract it; back up when the target falls below zero.
    public static void combinationSumFrom(int[] c, int start, long left, boolean reuse, List<Integer> chosen, List<List<Integer>> out) {
        if (left == 0) { out.add(new ArrayList<>(chosen)); return; }
        for (int i = start; i < c.length && c[i] <= left; i++) {
            if (!reuse && i > start && c[i] == c[i - 1]) continue;
            chosen.add(c[i]);
            Layer3.combinationSumFrom(c, reuse ? i : i + 1, Layer0.subtract(left, (long) c[i]), reuse, chosen, out);
            chosen.remove(chosen.size() - 1);
        }
    }
    public static List<List<Integer>> combinationSum(int[] candidates, int target, boolean reuse) {
        int[] c = Layer1.sort(candidates.clone());
        List<List<Integer>> out = new ArrayList<>();
        Layer3.combinationSumFrom(c, 0, target, reuse, new ArrayList<>(), out);
        return out;
    }

    // @block I-A0569 Letter combinations of phone number
    // A table from digit to letters gives the choices at each level.
    public static final String[] KEYPAD = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};
    public static List<String> phoneWords(String digits) {
        List<String> out = new ArrayList<>();
        if (digits.isEmpty()) return out;
        int n = digits.length();
        Layer2.backtrack(n, 4, (path, depth, c) -> c < Layer1.at(KEYPAD, digits.charAt(depth) - '0').length(), p -> {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append(KEYPAD[digits.charAt(i) - '0'].charAt(p[i]));
            out.add(sb.toString());
        });
        return out;
    }

    // @block I-A0570 Generate parentheses
    // Add an opener while fewer than n are used, a closer while the depth is above zero.
    public static List<String> parentheses(int n) {
        List<String> out = new ArrayList<>();
        Layer2.backtrack(2 * n, 2, (path, depth, c) -> {
            int opens = 0;
            for (int d = 0; d < depth; d++) opens += path[d] == 0 ? 1 : 0;
            int closes = depth - opens;
            return c == 0 ? opens < n : closes < opens;
        }, p -> {
            StringBuilder sb = new StringBuilder();
            for (int x : p) sb.append(x == 0 ? '(' : ')');
            if (Layer2.balanced(sb.toString(), '(', ')')) out.add(sb.toString());
        });
        return out;
    }

    // @block I-A0578 Additive number
    // Try every split for the first two numbers; each next part must be the column sum of the two before.
    public static boolean isAdditive(String s) {
        for (int i = 1; i < s.length(); i++) for (int j = i + 1; j < s.length(); j++) {
            String a = s.substring(0, i), b = s.substring(i, j);
            if ((a.length() > 1 && a.charAt(0) == '0') || (b.length() > 1 && b.charAt(0) == '0')) continue;
            int at = j;
            boolean ok = true;
            while (at < s.length()) {
                String c = Layer2.addDecimal(a, b);
                if (!s.startsWith(c, at)) { ok = false; break; }
                at += c.length(); a = b; b = c;
            }
            if (ok && at == s.length() && j < s.length()) return true;
        }
        return false;
    }

    // @block I-A0579 Splitting a string into values
    // Try each length for the next number, read its value, and go on only when it meets the rule with the one before.
    public static boolean splitsByRule(String s, int start, long prev, int parts, BiPredicate<Long, Long> rule) {
        if (start == s.length()) return parts >= 2;
        long v = 0;
        for (int end = start; end < s.length(); end++) {
            v = Layer0.add(Layer0.multiply(v, 10L), (long) (s.charAt(end) - '0'));
            if (v > Long.MAX_VALUE / 20) break;
            if ((parts == 0 || rule.test(prev, v)) && Layer3.splitsByRule(s, end + 1, v, parts + 1, rule)) return true;
        }
        return false;
    }

    // @block I-A0581 N-Queens
    // One queen per row; tables of taken columns and both diagonals say at once which squares are safe.
    public static long queensFrom(int[] cols, int row, boolean[] col, boolean[] d1, boolean[] d2, Consumer<int[]> done) {
        int n = cols.length;
        if (row == n) { done.accept(cols.clone()); return 1; }
        long count = 0;
        for (int c = 0; c < n; c++) {
            if (col[c] || d1[row + c] || d2[row - c + n]) continue;
            col[c] = d1[row + c] = d2[row - c + n] = true;
            cols[row] = c;
            count += Layer3.queensFrom(cols, row + 1, col, d1, d2, done);
            col[c] = d1[row + c] = d2[row - c + n] = false;
        }
        return count;
    }
    public static long nQueens(int n, Consumer<int[]> done) {
        boolean[] col = new boolean[n], d1 = new boolean[2 * n], d2 = new boolean[2 * n];
        return Layer3.queensFrom(new int[n], 0, col, d1, d2, done);
    }
    public static boolean queensSafe(int[] cols) {
        return Layer2.countPairs(cols.length, (i, j) -> cols[i] == cols[j] || Math.abs(cols[i] - cols[j]) == j - i) == 0;
    }

    // @block I-A0582 Sudoku solver
    // Tables of used digits per row, column and box; a dead end undoes the last choice. '.' is an empty cell.
    public static boolean sudokuFrom(char[][] b, int cell, boolean[][] row, boolean[][] col, boolean[][] box) {
        if (cell == 81) return true;
        int r = Layer1.rowOf(cell, 9), c = Layer1.colOf(cell, 9), k = r / 3 * 3 + c / 3;
        if (b[r][c] != '.') return Layer3.sudokuFrom(b, cell + 1, row, col, box);
        for (int d = 1; d <= 9; d++) {
            if (row[r][d] || col[c][d] || box[k][d]) continue;
            row[r][d] = col[c][d] = box[k][d] = true;
            b[r][c] = (char) ('0' + d);
            if (Layer3.sudokuFrom(b, cell + 1, row, col, box)) return true;
            row[r][d] = col[c][d] = box[k][d] = false;
            b[r][c] = '.';
        }
        return false;
    }
    public static boolean solveSudoku(char[][] b) {
        boolean[][] row = new boolean[9][10], col = new boolean[9][10], box = new boolean[9][10];
        for (int r = 0; r < 9; r++) for (int c = 0; c < 9; c++) if (b[r][c] != '.') { int d = b[r][c] - '0'; row[r][d] = col[c][d] = box[r / 3 * 3 + c / 3][d] = true; }
        return Layer3.sudokuFrom(b, 0, row, col, box);
    }

    // @block I-A0585 Knight's tour
    // Number squares as you go; try the square with the fewest onward moves first (Warnsdorff), undo on a dead end.
    public static final int[][] KNIGHT = {{1, 2}, {2, 1}, {2, -1}, {1, -2}, {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}};
    public static int onward(int[][] b, int r, int c) {
        int n = b.length;
        if (!Layer1.inside(r, c, n, n) || b[r][c] != 0) return 99;
        int k = 0;
        for (int[] m : KNIGHT) if (Layer1.inside(r + m[0], c + m[1], n, n) && b[r + m[0]][c + m[1]] == 0) k++;
        return k;
    }
    public static boolean tourFrom(int[][] b, int r, int c, int step) {
        int n = b.length;
        if (step > n * n) return true;
        Integer[] order = new Integer[8];
        for (int i = 0; i < 8; i++) order[i] = i;
        Layer1.sort(order, (x, y) -> Integer.compare(Layer3.onward(b, r + KNIGHT[x][0], c + KNIGHT[x][1]), Layer3.onward(b, r + KNIGHT[y][0], c + KNIGHT[y][1])));
        for (int i : order) {
            int nr = r + KNIGHT[i][0], nc = c + KNIGHT[i][1];
            if (!Layer1.inside(nr, nc, n, n) || b[nr][nc] != 0) continue;
            b[nr][nc] = step;
            if (Layer3.tourFrom(b, nr, nc, step + 1)) return true;
            b[nr][nc] = 0;
        }
        return false;
    }
    public static int[][] knightsTour(int n) {
        int[][] board = Layer1.grid(n, n, 0);
        board[0][0] = 1;
        return Layer3.tourFrom(board, 0, 0, 2) ? board : null;
    }

    // @block I-A0587 Hamiltonian path backtracking
    // Extend the path to an unvisited neighbour, mark it, back up when stuck.
    public static boolean hamFrom(List<List<Integer>> adj, int[] path, boolean[] used, int depth) {
        if (depth == path.length) return true;
        for (int v : adj.get(path[depth - 1])) {
            if (used[v]) continue;
            used[v] = true; path[depth] = v;
            if (Layer3.hamFrom(adj, path, used, depth + 1)) return true;
            used[v] = false;
        }
        return false;
    }
    public static int[] hamiltonianPath(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] path = new int[n];
        boolean[] used = new boolean[n];
        for (int s = 0; s < n; s++) {
            path[0] = s; used[s] = true;
            if (Layer3.hamFrom(adj, path, used, 1)) return path;
            used[s] = false;
        }
        return null;
    }

    // @block I-A0594 Android unlock patterns
    // A move may jump over a key only when that middle key is already used.
    public static long unlockPatterns(int m, int n) {
        int[][] mid = new int[10][10];
        mid[1][3] = mid[3][1] = 2; mid[4][6] = mid[6][4] = 5; mid[7][9] = mid[9][7] = 8;
        mid[1][7] = mid[7][1] = 4; mid[2][8] = mid[8][2] = 5; mid[3][9] = mid[9][3] = 6;
        mid[1][9] = mid[9][1] = mid[3][7] = mid[7][3] = 5;
        long total = 0;
        for (int len = m; len <= n; len++) {
            final int L = len;
            total += Layer2.backtrack(L, 9, (path, depth, c) -> {
                int key = c + 1;
                for (int d = 0; d < depth; d++) if (path[d] == c) return false;
                if (depth == 0) return true;
                int jump = Layer1.at(mid[path[depth - 1] + 1], key);
                if (jump == 0) return true;
                for (int d = 0; d < depth; d++) if (path[d] == jump - 1) return true;
                return false;
            }, p -> { });
        }
        return total;
    }
    // ---------------------------------------------------------------- greedy choices

    // @block I-A0608 Jump game greedy
    // The farthest place reachable so far; a place beyond it can never be stood on.
    public static boolean canReachEnd(int[] jump) {
        long reach = Layer2.onePass(jump.length, 0, (far, i) -> far < i ? far : Layer2.keepMax(far, i + jump[(int) i]));
        return reach >= jump.length - 1;
    }
    // Fewest jumps: each jump covers the window the previous one opened.
    public static int fewestJumps(int[] jump) {
        int jumps = 0;
        long end = 0, far = 0;
        for (int i = 0; i < jump.length - 1; i++) {
            far = Layer2.keepMax(far, i + jump[i]);
            if (i == end) { jumps++; end = far; }
        }
        return jumps;
    }

    // @block I-A0609 Candy distribution
    // One pass each way; each child keeps the larger of the two counts.
    public static long candies(int[] rating) {
        int n = rating.length;
        long[] left = new long[n], right = new long[n];
        Layer1.scan(n, i -> left[i] = i > 0 && Layer0.compare(rating[i], rating[i - 1]) > 0 ? left[i - 1] + 1 : 1);
        Layer1.scanBack(n, i -> right[i] = i < n - 1 && Layer0.compare(rating[i], rating[i + 1]) > 0 ? right[i + 1] + 1 : 1);
        return Layer2.total(n, i -> Layer1.max(left[i], right[i]));
    }

    // @block I-A0610 Assign cookies
    // Sort both; give the smallest cookie that is big enough to the least greedy child still waiting.
    public static int contentChildren(int[] greed, int[] size) {
        int[] g = Layer1.sort(greed.clone()), s = Layer1.sort(size.clone());
        int child = 0;
        for (int i = 0; i < s.length && child < g.length; i++) if (s[i] >= g[child]) child++;
        return child;
    }

    // @block I-A0617 Fractional knapsack
    // Best value per unit of weight first; the last item may be cut.
    public static double fractionalKnapsack(int[] value, int[] weight, double capacity) {
        Integer[] order = new Integer[value.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Layer1.sort(order, (a, b) -> Double.compare((double) value[b] / weight[b], (double) value[a] / weight[a]));
        double total = 0, left = capacity;
        for (int i : order) {
            if (left <= 0) break;
            double take = Math.min(left, weight[i]);
            total += take * value[i] / weight[i];
            left -= take;
        }
        return total;
    }

    // @block I-A0627 Greedy coin change
    // Largest coin first, as many as fit. Right for coin systems like 1, 5, 10, 25, wrong for some others.
    public static long greedyCoins(int[] coins, long amount) {
        int[] c = Layer1.sort(coins.clone());
        long count = 0, left = amount;
        for (int i = c.length - 1; i >= 0; i--) { count += Layer0.quotient(left, (long) c[i]); left = Layer0.remainder(left, (long) c[i]); }
        return left == 0 ? count : -1;
    }

    // @block I-A0636 Greedy graph coloring
    // Each node takes the smallest colour no coloured neighbour has.
    public static int[] greedyColours(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] colour = Layer0.row(n, -1);
        for (int v = 0; v < n; v++) {
            boolean[] taken = new boolean[n + 1];
            for (int w : adj.get(v)) if (colour[w] >= 0) Layer1.mark(taken, colour[w]);
            colour[v] = Layer0.firstIndex(0, n + 1, c -> !taken[c]);
        }
        return colour;
    }

    // @block I-A0637 Minimum refueling stops
    // Drive past stations remembering their fuel; when stuck, take the biggest one passed. stations are {place, fuel}.
    public static int minRefuels(long target, long fuel, int[][] stations) {
        PriorityQueue<Integer> passed = Layer1.maxHeap();
        int stops = 0, i = 0;
        long reach = fuel;
        while (reach < target) {
            while (i < stations.length && stations[i][0] <= reach) passed.add(stations[i++][1]);
            if (passed.isEmpty()) return -1;
            reach += passed.poll();
            stops++;
        }
        return stops;
    }

    // @block I-A0639 Patching array
    // Everything below miss can be made; a value at most miss pushes it up, otherwise patch with miss itself.
    public static int patchesNeeded(int[] sortedValues, long n) {
        long miss = 1;
        int patches = 0, i = 0;
        while (miss <= n) {
            if (i < sortedValues.length && sortedValues[i] <= miss) miss = Layer0.add(miss, (long) sortedValues[i++]);
            else { miss = Layer0.add(miss, miss); patches++; }
        }
        return patches;
    }

    // ---------------------------------------------------------------- counting and text

    // @block I-A0643 Frequency counting
    // One pass, one box per key.
    public static Map<Integer, Integer> frequencies(int[] a) {
        Map<Integer, Integer> count = new HashMap<>();
        Layer2.onePass(a.length, 0, (acc, i) -> { count.merge(a[(int) i], 1, Integer::sum); return acc; });
        return count;
    }
    public static int[] letterFrequencies(String s) { return Layer1.countLetters(s); }

    // @block I-A0646 Isomorphic strings
    // A map each way; a letter that would need a second partner fails.
    public static boolean isomorphic(String s, String t) {
        if (s.length() != t.length()) return false;
        int[] there = Layer0.row(256, -1), back = Layer0.row(256, -1);
        for (int i = 0; i < s.length(); i++) {
            int a = s.charAt(i), b = t.charAt(i);
            if (there[a] < 0 && back[b] < 0) { there[a] = b; back[b] = a; }
            else if (there[a] != b || back[b] != a) return false;
        }
        return true;
    }

    // @block I-A0654 hash table
    // The hash picks a box; keys that share a box sit in a short chain there.
    public static class HashTable {
        public static class Entry { public final String key; public int value; public Entry next; public Entry(String k, int v, Entry n) { key = k; value = v; next = n; } }
        public Entry[] boxes = new Entry[8];
        public int size;
        public Entry find(String key) {
            for (Entry e = boxes[Layer2.hashKey(key, boxes.length)]; e != null; e = e.next) if (e.key.equals(key)) return e;
            return null;
        }
        public void put(String key, int value) {
            Entry e = find(key);
            if (e != null) { e.value = value; return; }
            if (size + 1 > boxes.length) grow();
            int b = Layer2.hashKey(key, boxes.length);
            boxes[b] = new Entry(key, value, boxes[b]);
            size++;
        }
        public Integer get(String key) { Entry e = find(key); return e == null ? null : e.value; }
        public boolean remove(String key) {
            int b = Layer2.hashKey(key, boxes.length);
            for (Entry e = boxes[b], prev = null; e != null; prev = e, e = e.next)
                if (e.key.equals(key)) { if (prev == null) boxes[b] = e.next; else prev.next = e.next; size--; return true; }
            return false;
        }
        public void grow() {
            Entry[] old = boxes;
            boxes = new Entry[old.length * 2];
            for (Entry head : old) for (Entry e = head; e != null; e = e.next) { int b = Layer2.hashKey(e.key, boxes.length); boxes[b] = new Entry(e.key, e.value, boxes[b]); }
        }
    }

    // @block I-A0692 Manacher's algorithm
    // On the text with gaps marked, a centre inside the rightmost palindrome starts from its mirror's radius.
    // Returns {start, length} of a longest palindrome.
    public static int[] manacher(String s) {
        StringBuilder sb = new StringBuilder("^");
        for (int i = 0; i < s.length(); i++) sb.append('#').append(s.charAt(i));
        String t = sb.append("#$").toString();
        int[] radius = new int[t.length()];
        int centre = 0, right = 0, best = 0, bestAt = 0;
        for (int i = 1; i < t.length() - 1; i++) {
            if (i < right) radius[i] = Math.min(right - i, radius[2 * centre - i]);
            while (t.charAt(i + radius[i] + 1) == t.charAt(i - radius[i] - 1)) radius[i]++;
            if (i + radius[i] > right) { centre = i; right = i + radius[i]; }
            if (radius[i] > best) { best = radius[i]; bestAt = i; }
        }
        return new int[]{(bestAt - best) / 2, best};
    }
    public static boolean manacherAgrees(String s) { return Layer2.longestPalindrome(s)[1] == Layer3.manacher(s)[1]; }

    // @block I-A0702 Valid palindrome
    // Ends inward, skipping what is not a letter or digit, ignoring case.
    public static boolean isCleanPalindrome(String s) {
        int i = 0, j = s.length() - 1;
        while (i < j) {
            if (!Character.isLetterOrDigit(s.charAt(i))) i++;
            else if (!Character.isLetterOrDigit(s.charAt(j))) j--;
            else if (Character.toLowerCase(s.charAt(i++)) != Character.toLowerCase(s.charAt(j--))) return false;
        }
        return true;
    }
    public static boolean plainPalindrome(String s, int i, int j) { while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false; return true; }
    // One deletion allowed: at the first mismatch, try skipping either end.
    public static boolean palindromeAfterOneDelete(String s) {
        int i = 0, j = s.length() - 1;
        while (i < j && s.charAt(i) == s.charAt(j)) { i++; j--; }
        return i >= j || Layer3.plainPalindrome(s, i + 1, j) || Layer3.plainPalindrome(s, i, j - 1);
    }

    // @block I-A0706 String compression
    // Each run becomes its letter and, when longer than one, its length.
    public static String compress(String s) {
        StringBuilder out = new StringBuilder();
        for (int[] run : Layer2.runs(s.length(), i -> s.charAt(i) == s.charAt(i - 1))) {
            out.append(s.charAt(run[0]));
            int len = run[1] - run[0] + 1;
            if (len > 1) out.append(len);
        }
        return out.toString();
    }

    // @block I-A0709 Roman to integer
    // Add each symbol, but subtract it when a larger one follows.
    public static int romanValue(char c) { return Layer1.at(new int[]{1, 5, 10, 50, 100, 500, 1000}, "IVXLCDM".indexOf(c)); }
    public static long romanToInt(String s) {
        return Layer2.total(s.length(), i -> {
            int v = Layer3.romanValue(s.charAt(i));
            return i + 1 < s.length() && Layer0.compare(v, Layer3.romanValue(s.charAt(i + 1))) < 0 ? -v : v;
        });
    }
    public static String intToRoman(int n) {
        int[] v = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] sym = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < v.length; i++) while (n >= v[i]) { out.append(sym[i]); n -= v[i]; }
        return out.toString();
    }

    // @block I-A0711 Add binary strings
    public static String addBinary(String a, String b) { return Layer1.addInBase(a, b, 2); }

    // @block I-A0712 Multiply strings
    // One partial product per digit pair, placed by position, then a single carry pass.
    public static String multiplyStrings(String a, String b) {
        int[] place = new int[a.length() + b.length()];
        for (int i = a.length() - 1; i >= 0; i--)
            for (int j = b.length() - 1; j >= 0; j--) place[i + j + 1] += Layer0.multiply(Layer0.digitValue(a.charAt(i)), Layer0.digitValue(b.charAt(j)));
        for (int k = place.length - 1; k > 0; k--) { place[k - 1] += place[k] / 10; place[k] %= 10; }
        StringBuilder out = new StringBuilder();
        for (int d : place) if (out.length() > 0 || d != 0) out.append(d);
        return out.length() == 0 ? "0" : out.toString();
    }

    // @block I-A0718 Rotate string check
    // Every rotation of s sits inside s written twice.
    public static boolean isRotation(String s, String goal) { return s.length() == goal.length() && Layer2.indexOf(s + s, goal, 0) >= 0; }

    // ---------------------------------------------------------------- tries

    // @block I-A0722 Trie with counts
    // Counts of words through and ending at each node, raised on insert and lowered on erase.
    public static class CountingTrie {
        public final CountingTrie[] next = new CountingTrie[26];
        public int passing, ending;
        public void insert(String w) { CountingTrie t = this; for (char c : w.toCharArray()) { int k = Layer0.letterIndex(c); if (t.next[k] == null) t.next[k] = new CountingTrie(); t = t.next[k]; t.passing++; } t.ending++; }
        public CountingTrie walk(String p) { CountingTrie t = this; for (int i = 0; i < p.length() && t != null; i++) t = t.next[Layer0.letterIndex(p.charAt(i))]; return t; }
        public int countWord(String w) { CountingTrie t = walk(w); return t == null ? 0 : t.ending; }
        public int countPrefix(String p) { CountingTrie t = walk(p); return t == null ? 0 : (p.isEmpty() ? -1 : t.passing); }
        public void erase(String w) { if (countWord(w) == 0) return; CountingTrie t = this; for (char c : w.toCharArray()) { t = t.next[Layer0.letterIndex(c)]; t.passing--; } t.ending--; }
    }
    public static boolean countsAgreeWithTrie(String[] words, String prefix) {
        Layer2.Trie plain = new Layer2.Trie();
        CountingTrie counted = new CountingTrie();
        for (String w : words) { plain.insert(w); counted.insert(w); }
        return plain.countWithPrefix(prefix) == counted.countPrefix(prefix);
    }

    // @block I-A0723 Word dictionary with wildcard
    // A dot tries every child by recursion; a letter follows one edge.
    public static boolean matchesWithDots(Layer2.Trie t, String p, int i) {
        if (t == null) return false;
        if (i == p.length()) return t.ends;
        if (p.charAt(i) != '.') return Layer3.matchesWithDots(t.next[Layer0.letterIndex(p.charAt(i))], p, i + 1);
        for (Layer2.Trie kid : t.next) if (Layer3.matchesWithDots(kid, p, i + 1)) return true;
        return false;
    }

    // @block I-A0724 Autocomplete system
    // Walk to the prefix's node, gather the words below it, sort, keep the first few.
    public static void collectWords(Layer2.Trie t, StringBuilder sb, List<String> out) {
        if (t == null) return;
        if (t.ends) out.add(sb.toString());
        for (int c = 0; c < 26; c++) if (t.next[c] != null) { sb.append(Layer0.character('a' + c)); Layer3.collectWords(t.next[c], sb, out); sb.setLength(sb.length() - 1); }
    }
    public static List<String> suggestions(Layer2.Trie root, String prefix, int few) {
        List<String> found = new ArrayList<>();
        Layer3.collectWords(root.walk(prefix), new StringBuilder(prefix), found);
        Layer1.sort(found, Comparator.naturalOrder());
        return found.subList(0, Math.min(few, found.size()));
    }

    // @block I-A0725 Maximum XOR with trie
    // Each number a path of 31 bits, high first; for each number take the opposite bit where you can.
    public static class BitTrie {
        public final BitTrie[] next = new BitTrie[2];
        public void insert(int x) { BitTrie t = this; for (int b = 30; b >= 0; b--) { int k = Layer0.bit(x, b); if (t.next[k] == null) t.next[k] = new BitTrie(); t = t.next[k]; } }
        public int bestXor(int x) {
            BitTrie t = this;
            int out = 0;
            for (int b = 30; b >= 0; b--) { int want = 1 - Layer0.bit(x, b); if (t.next[want] != null) { out = Layer0.withBit(out, b); t = t.next[want]; } else t = t.next[1 - want]; }
            return out;
        }
    }
    public static long maxPairXor(int[] a) {
        BitTrie t = new BitTrie();
        for (int x : a) t.insert(x);
        return Layer2.maxOf(a.length, i -> t.bestXor(a[i]));
    }

    // ---------------------------------------------------------------- numbers

    // @block I-A0743 LCM
    public static long lcmOf(long a, long b) { return a == 0 || b == 0 ? 0 : Layer0.multiply(Layer0.quotient(a, Layer2.gcd(a, b)), b); }

    // @block I-A0744 Sieve of Eratosthenes
    // Cross out each prime's multiples from its square up.
    public static boolean[] sieve(int n) {
        boolean[] prime = new boolean[n + 1];
        for (int i = 2; i <= n; i++) prime[i] = true;
        for (long p = 2; p * p <= n; p++) if (prime[(int) p]) for (long m = p * p; m <= n; m += p) prime[(int) m] = false;
        return prime;
    }
    public static int countPrimesBelow(int n) { boolean[] p = Layer3.sieve(Math.max(1, n - 1)); return (int) Layer2.total(p.length, i -> p[i] ? 1 : 0); }

    // @block I-A0747 Prime factorization by trial
    // Try divisors up to the square root, dividing each out while it divides.
    public static List<Long> primeFactors(long n) {
        List<Long> out = new ArrayList<>();
        for (long d = 2; d * d <= n; d++) while (Layer0.remainder(n, d) == 0) { out.add(d); n = Layer0.quotient(n, d); }
        if (n > 1) out.add(n);
        return out;
    }

    // @block I-A0754 Modular exponentiation
    // Square and multiply by the exponent's bits, taking the remainder after every product.
    public static long modPow(long base, long exp, long m) {
        long result = 1 % m, sq = Layer1.mod(base, m);
        for (; exp > 0; exp >>= 1, sq = Layer1.mulMod(sq, sq, m)) if ((exp & 1) == 1) result = Layer1.mulMod(result, sq, m);
        return result;
    }
    public static long modPowByMatrix(long base, long exp, long m) { return Layer2.matPow(new long[][]{{Layer1.mod(base, m)}}, exp, m)[0][0]; }

    // @block I-A0783 Fast Fourier transform
    // Split even and odd coefficients, transform each half, join with the roots of unity. Length a power of two.
    public static void fft(double[] re, double[] im, boolean invert) {
        int n = re.length;
        if (n == 1) return;
        double[] er = new double[n / 2], ei = new double[n / 2], or = new double[n / 2], oi = new double[n / 2];
        for (int i = 0; i < n / 2; i++) { er[i] = re[2 * i]; ei[i] = im[2 * i]; or[i] = re[2 * i + 1]; oi[i] = im[2 * i + 1]; }
        Layer3.fft(er, ei, invert);
        Layer3.fft(or, oi, invert);
        double angle = 2 * Math.PI / n * (invert ? -1 : 1);
        for (int k = 0; k < n / 2; k++) {
            double wr = Math.cos(angle * k), wi = Math.sin(angle * k);
            double tr = wr * or[k] - wi * oi[k], ti = wr * oi[k] + wi * or[k];
            re[k] = er[k] + tr; im[k] = ei[k] + ti;
            re[k + n / 2] = er[k] - tr; im[k + n / 2] = ei[k] - ti;
            if (invert) { re[k] /= 2; im[k] /= 2; re[k + n / 2] /= 2; im[k + n / 2] /= 2; }
        }
    }
    public static long[] multiplyPolynomials(long[] a, long[] b) {
        int n = 1;
        while (n < a.length + b.length) n *= 2;
        double[] ar = new double[n], ai = new double[n], br = new double[n], bi = new double[n];
        for (int i = 0; i < a.length; i++) ar[i] = a[i];
        for (int i = 0; i < b.length; i++) br[i] = b[i];
        Layer3.fft(ar, ai, false);
        Layer3.fft(br, bi, false);
        for (int i = 0; i < n; i++) { double r = ar[i] * br[i] - ai[i] * bi[i]; ai[i] = ar[i] * bi[i] + ai[i] * br[i]; ar[i] = r; }
        Layer3.fft(ar, ai, true);
        long[] out = new long[a.length + b.length - 1];
        for (int i = 0; i < out.length; i++) out[i] = Math.round(ar[i]);
        return out;
    }

    // @block I-A0787 Matrix exponentiation
    // A linear step as a square table; the k-th term is the table to the power k applied to the start.
    public static long linearRecurrence(long[] coeff, long[] start, long k, long m) {
        int d = coeff.length;
        if (k < d) return Layer1.mod(start[(int) k], m);
        long[][] step = new long[d][d];
        for (int j = 0; j < d; j++) step[0][j] = Layer1.mod(coeff[j], m);
        for (int i = 1; i < d; i++) step[i][i - 1] = 1;
        long[][] p = Layer2.matPow(step, k - d + 1, m);
        long out = 0;
        for (int j = 0; j < d; j++) out = Layer1.addMod(out, Layer1.mulMod(p[0][j], start[d - 1 - j], m), m);
        return out;
    }

    // ---------------------------------------------------------------- geometry

    // @block I-A0791 Andrew monotone chain
    // Sort the points, then a lower and an upper sweep, popping while the turn is not to the left.
    public static long cross(int[] o, int[] a, int[] b) { return Layer0.subtract(Layer0.multiply((long) a[0] - o[0], (long) b[1] - o[1]), Layer0.multiply((long) a[1] - o[1], (long) b[0] - o[0])); }
    public static List<int[]> convexHull(int[][] points) {
        int[][] p = Layer2.sortRows(points.clone(), Layer2.byColumns(0, 1));
        int n = p.length;
        if (n < 3) return new ArrayList<>(Arrays.asList(p));
        int[] hull = new int[2 * n];
        int k = 0;
        for (int i = 0; i < n; i++) { while (k >= 2 && Layer3.cross(p[hull[k - 2]], p[hull[k - 1]], p[i]) <= 0) k--; hull[k++] = i; }
        for (int i = n - 2, low = k + 1; i >= 0; i--) { while (k >= low && Layer3.cross(p[hull[k - 2]], p[hull[k - 1]], p[i]) <= 0) k--; hull[k++] = i; }
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < k - 1; i++) out.add(p[hull[i]]);
        return out;
    }

    // @block I-A0794 Closest pair of points
    // Sort by x, solve the halves, then check the middle strip by y, each point against a few neighbours.
    public static long closestIn(int[][] p, int lo, int hi) {
        if (hi - lo < 3) {
            long best = Long.MAX_VALUE;
            for (int i = lo; i <= hi; i++) for (int j = i + 1; j <= hi; j++) best = Layer2.keepMin(best, Layer1.squaredDistance(p[i][0], p[i][1], p[j][0], p[j][1]));
            return best;
        }
        int mid = (lo + hi) / 2;
        long best = Math.min(Layer3.closestIn(p, lo, mid), Layer3.closestIn(p, mid + 1, hi));
        List<int[]> strip = new ArrayList<>();
        for (int i = lo; i <= hi; i++) { long dx = p[i][0] - p[mid][0]; if (dx * dx < best) strip.add(p[i]); }
        Layer1.sort(strip, (a, b) -> Integer.compare(a[1], b[1]));
        for (int i = 0; i < strip.size(); i++)
            for (int j = i + 1; j < strip.size(); j++) {
                long dy = strip.get(j)[1] - strip.get(i)[1];
                if (dy * dy >= best) break;
                best = Layer2.keepMin(best, Layer1.squaredDistance(strip.get(i)[0], strip.get(i)[1], strip.get(j)[0], strip.get(j)[1]));
            }
        return best;
    }
    public static long closestPairSquared(int[][] points) {
        int[][] p = Layer2.sortRows(points.clone(), Layer2.byColumns(0, 1));
        return Layer3.closestIn(p, 0, p.length - 1);
    }

    // ---------------------------------------------------------------- bits

    // @block I-A0803 Single number via XOR
    public static int singleNumber(int[] a) { return Layer1.xorAll(a); }

    // @block I-A0806 Missing number via XOR
    // Each present value cancels its own index; the missing one is what is left.
    public static int missingNumber(int[] a) {
        return (int) Layer2.onePass(a.length, a.length, (acc, i) -> acc ^ i ^ a[(int) i]);
    }

    // @block I-A0817 Parity of number
    public static boolean oddParity(long x) { return Layer1.isOdd(Layer2.popCount(x)); }

    // ---------------------------------------------------------------- heaps at work

    // @block I-A0858 Smallest range from K lists
    // One item from each list in a smallest-first queue, plus the largest of them; advance the smallest.
    public static int[] smallestRange(List<List<Integer>> lists) {
        PriorityQueue<int[]> q = Layer1.heap((a, b) -> Integer.compare(lists.get(a[0]).get(a[1]), lists.get(b[0]).get(b[1])));
        long high = Long.MIN_VALUE;
        for (int i = 0; i < lists.size(); i++) { q.add(new int[]{i, 0}); high = Layer2.keepMax(high, lists.get(i).get(0)); }
        int[] best = {0, Integer.MAX_VALUE};
        while (true) {
            int[] top = q.poll();
            int low = lists.get(top[0]).get(top[1]);
            if ((long) high - low < (long) best[1] - best[0]) best = new int[]{low, (int) high};
            if (top[1] + 1 == lists.get(top[0]).size()) return best;
            int next = lists.get(top[0]).get(top[1] + 1);
            high = Layer2.keepMax(high, next);
            q.add(new int[]{top[0], top[1] + 1});
        }
    }

    // @block I-A0859 Furthest building reachable
    // Ladders cover the largest climbs so far; when there are too many, pay the smallest with bricks.
    public static int furthestBuilding(int[] h, long bricks, int ladders) {
        PriorityQueue<Integer> laddered = Layer1.minHeap();
        for (int i = 0; i + 1 < h.length; i++) {
            int climb = h[i + 1] - h[i];
            if (climb <= 0) continue;
            laddered.add(climb);
            if (laddered.size() > ladders) bricks -= laddered.poll();
            if (bricks < 0) return i;
        }
        return h.length - 1;
    }

    // @block I-A0861 Binary heap
    // Kept in a row numbered level by level; after add or remove, swap along one path until order holds.
    public static class BinaryHeap {
        public int[] box = new int[2];
        public int size;
        public void add(int x) {
            if (size + 1 == box.length) box = Arrays.copyOf(box, box.length * 2);
            int k = ++size;
            box[k] = x;
            while (k > 1 && box[(int) Layer2.parentOf(k)] > box[k]) { Layer1.swap(box, k, (int) Layer2.parentOf(k)); k = (int) Layer2.parentOf(k); }
        }
        public int peek() { return box[1]; }
        public int poll() {
            int top = box[1];
            box[1] = box[size--];
            int k = 1;
            while (2 * k <= size) {
                int c = (int) Layer2.leftChild(k);
                if (c + 1 <= size && box[c + 1] < box[c]) c++;
                if (box[k] <= box[c]) break;
                Layer1.swap(box, k, c);
                k = c;
            }
            return top;
        }
        public boolean isEmpty() { return size == 0; }
    }

    // @block I-A0888 Mo's algorithm
    // Sort queries by the block of their left end, then right end; slide both ends with add and remove.
    // Here each query {l, r} asks how many distinct values lie in a[l..r].
    public static int[] distinctInRanges(int[] a, int[][] queries, int maxValue) {
        int block = (int) Layer1.max(1L, Layer1.isqrt(a.length));
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Layer1.sort(order, (x, y) -> queries[x][0] / block != queries[y][0] / block ? Integer.compare(queries[x][0] / block, queries[y][0] / block) : Integer.compare(queries[x][1], queries[y][1]));
        int[] count = new int[maxValue + 1], out = new int[queries.length];
        int lo = 0, hi = -1, distinct = 0;
        for (int q : order) {
            int l = queries[q][0], r = queries[q][1];
            while (hi < r) if (count[a[++hi]]++ == 0) distinct++;
            while (hi > r) if (--count[a[hi--]] == 0) distinct--;
            while (lo < l) if (--count[a[lo++]] == 0) distinct--;
            while (lo > l) if (count[a[--lo]]++ == 0) distinct++;
            out[q] = distinct;
        }
        return out;
    }

    // ---------------------------------------------------------------- editors and workers

    // @block I-A0912 Gap buffer editor
    // Text left of the cursor on one stack, right of it on another.
    public static class GapBuffer {
        public final Layer2.IntStack left = new Layer2.IntStack(), right = new Layer2.IntStack();
        public void type(String s) { for (char c : s.toCharArray()) left.push(c); }
        public int delete(int k) { int d = 0; while (d < k && !left.isEmpty()) { left.pop(); d++; } return d; }
        public void moveLeft(int k) { while (k-- > 0 && !left.isEmpty()) right.push(left.pop()); }
        public void moveRight(int k) { while (k-- > 0 && !right.isEmpty()) left.push(right.pop()); }
        public String beforeCursor(int k) { StringBuilder sb = new StringBuilder(); for (int i = Math.max(0, left.size - k); i < left.size; i++) sb.append((char) left.boxes[i]); return sb.toString(); }
        public String text() { StringBuilder sb = new StringBuilder(beforeCursor(left.size)); for (int i = right.size - 1; i >= 0; i--) sb.append((char) right.boxes[i]); return sb.toString(); }
    }

    // @block I-A0923 Dining philosophers
    // Each fork a one-slot lock; the last philosopher reaches for the forks in the other order, so no circle of waiting.
    public static int[] forkOrder(int philosopher, int n) {
        int left = philosopher, right = (int) Layer1.mod(philosopher + 1, n);
        return philosopher == n - 1 ? new int[]{right, left} : new int[]{left, right};
    }
    public static int dineAll(int n, int mealsEach) throws InterruptedException {
        Layer2.Slots[] fork = new Layer2.Slots[n];
        for (int i = 0; i < n; i++) fork[i] = new Layer2.Slots(1);
        int[] meals = new int[1];
        Thread[] t = new Thread[n];
        for (int p = 0; p < n; p++) {
            int[] order = Layer3.forkOrder(p, n);
            t[p] = new Thread(() -> {
                try {
                    for (int m = 0; m < mealsEach; m++) {
                        fork[order[0]].take(); fork[order[1]].take();
                        synchronized (meals) { meals[0]++; }
                        fork[order[1]].give(); fork[order[0]].give();
                    }
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            t[p].start();
        }
        for (Thread x : t) x.join();
        return meals[0];
    }

    // @block I-A0924 Bounded blocking queue
    // A fixed-size queue with two slot counts: free places for putters, filled places for takers.
    public static class BoundedQueue {
        public final Layer2.IntQueue items = new Layer2.IntQueue();
        public final Layer2.Slots free, filled = new Layer2.Slots(0);
        public BoundedQueue(int capacity) { free = new Layer2.Slots(capacity); }
        public void put(int x) throws InterruptedException { free.take(); synchronized (items) { items.offer(x); } filled.give(); }
        public int take() throws InterruptedException { filled.take(); int x; synchronized (items) { x = items.poll(); } free.give(); return x; }
        public int size() { synchronized (items) { return items.size(); } }
    }

    // ---------------------------------------------------------------- small engines

    // @block I-A0978 Collatz sequence
    public static long collatzSteps(long n) {
        long[] x = {n};
        return Layer2.simulate(() -> { if (x[0] == 1) return false; x[0] = Layer1.isEven(x[0]) ? x[0] / 2 : 3 * x[0] + 1; return true; });
    }

    // @block I-L0051 tortoise and hare
    // One walker steps once, the other twice; on a loop they meet. Here on any step function from a start value.
    public static boolean meetsOnLoop(int start, IntUnaryOperator step, int limit) {
        int slow = start, fast = start;
        for (int i = 0; i < limit; i++) {
            slow = step.applyAsInt(slow);
            fast = step.applyAsInt(step.applyAsInt(fast));
            if (slow == fast) return true;
        }
        return false;
    }
    public static boolean listHasLoop(Layer1.ListNode head) { return Layer2.hasCycle(head); }

    // @block I-L0053 memoization
    // A table keyed by the state; a second visit to a state reads the saved answer.
    public static long memoized(long state, BiFunction<Long, LongUnaryOperator, Long> body) { return Layer2.memo(body).applyAsLong(state); }
    public static long waysToClimb(int n) {
        return Layer3.memoized(n, (k, self) -> k <= 1 ? 1L : self.applyAsLong(k - 1) + self.applyAsLong(k - 2));
    }

    // @block I-L0056 tabulation
    // A box per state, filled in an order where each box's inputs are already filled.
    public static long[] tabulate(int n, BiFunction<long[], Integer, Long> fill) {
        long[] box = new long[n + 1];
        for (int i = 0; i <= n; i++) box[i] = fill.apply(box, i);
        return box;
    }
    public static long climbByTable(int n) { return Layer3.tabulate(n, (box, i) -> i <= 1 ? 1L : box[i - 1] + box[i - 2])[n]; }

    // @block I-L0060 deque
    // Open at both ends: a ring with a front and a size.
    public static class Deque {
        public int[] box = new int[4];
        public int front, size;
        public void grow() { int[] b = new int[box.length * 2]; for (int i = 0; i < size; i++) b[i] = box[(front + i) % box.length]; box = b; front = 0; }
        public void addFront(int x) { if (size == box.length) grow(); front = (int) Layer1.mod(front - 1, box.length); box[front] = x; size++; }
        public void addBack(int x) { if (size == box.length) grow(); box[(front + size) % box.length] = x; size++; }
        public int pollFront() { int x = box[front]; front = (front + 1) % box.length; size--; return x; }
        public int pollBack() { size--; return box[(front + size) % box.length]; }
        public int peekFront() { return box[front]; }
        public int peekBack() { return box[(front + size - 1) % box.length]; }
        public boolean isEmpty() { return size == 0; }
    }
    // The classic use: the maximum of every window of k, the deque holding indices of falling values.
    public static int[] windowMaxima(int[] a, int k) {
        Deque d = new Deque();
        int[] out = new int[Math.max(0, a.length - k + 1)];
        for (int i = 0; i < a.length; i++) {
            while (!d.isEmpty() && d.peekFront() <= i - k) d.pollFront();
            while (!d.isEmpty() && a[d.peekBack()] <= a[i]) d.pollBack();
            d.addBack(i);
            if (i >= k - 1) out[i - k + 1] = a[d.peekFront()];
        }
        return out;
    }

    // @block I-L0062 choose or skip
    // From item i with room left, the better of taking it and skipping it. Here: 0/1 knapsack on small room.
    public static long knapsack(int[] weight, int[] value, int room) {
        return Layer3.memoized((long) room, (st, self) -> {              // state = item * (room + 1) + room left
            int i = (int) (st / (room + 1)), left = (int) (st % (room + 1));
            if (i == weight.length) return 0L;
            long skip = self.applyAsLong(st + room + 1);
            long take = weight[i] <= left ? value[i] + self.applyAsLong((long) (i + 1) * (room + 1) + left - weight[i]) : Long.MIN_VALUE;
            return Layer2.keepMax(skip, take);
        });
    }

    // @block I-W0007 adjacency list
    // Box v holds the nodes joined to v; weighted edges keep {to, weight} pairs.
    public static List<List<int[]>> weightedAdjacency(int n, int[][] edges, boolean directed) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); if (!directed) adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        return adj;
    }
    public static int degree(List<List<Integer>> adj, int v) { return adj.get(v).size(); }

    // @block I-W0020 Bezout's identity
    // Euclid run backwards: returns {g, x, y} with a*x + b*y = g.
    public static long[] extendedGcd(long a, long b) {
        if (b == 0) return new long[]{a, 1, 0};
        long[] r = Layer3.extendedGcd(b, Layer0.remainder(a, b));
        return new long[]{r[0], r[2], Layer0.subtract(r[1], Layer0.multiply(Layer0.quotient(a, b), r[2]))};
    }
    public static long modInverse(long a, long m) { long[] r = Layer3.extendedGcd(Layer1.mod(a, m), m); return r[0] == 1 ? Layer1.mod(r[1], m) : -1; }
    public static boolean bezoutAgrees(long a, long b) { return Layer3.extendedGcd(a, b)[0] == Layer2.gcd(a, b); }

    // @block I-W0023 cancel neighbours on a stack
    // Each new item meets the top; a cancelling pair is popped, which brings the earlier neighbour back.
    public static String cancelPairs(String s, BiPredicate<Character, Character> cancels) {
        Layer2.Stack<Character> st = new Layer2.Stack<>();
        for (char c : s.toCharArray()) if (!st.isEmpty() && cancels.test(st.peek(), c)) st.pop(); else st.push(c);
        StringBuilder out = new StringBuilder();
        for (char c : st.boxes) out.append(c);
        return out.toString();
    }

    // @block I-W0028 doubly linked list
    // Each node also points back, so it can unlink itself. Sentinels at both ends keep the edges simple.
    public static class DNode { public int key, val; public DNode prev, next; public DNode(int k, int v) { key = k; val = v; } }
    public static class DList {
        public final DNode head = new DNode(0, 0), tail = new DNode(0, 0);
        public int size;
        public DList() { head.next = tail; tail.prev = head; }
        public void addFront(DNode n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; size++; }
        public void addBack(DNode n) { n.prev = tail.prev; n.next = tail; tail.prev.next = n; tail.prev = n; size++; }
        public void unlink(DNode n) { n.prev.next = n.next; n.next.prev = n.prev; size--; }
        public DNode last() { return tail.prev == head ? null : tail.prev; }
        public DNode first() { return head.next == tail ? null : head.next; }
    }

    // @block I-W0029 best earlier partner
    // Split the pair score into an earlier part and a later part; each later item meets the running best earlier part.
    public static long bestPairScore(int n, IntToLongFunction earlier, IntToLongFunction later) {
        long bestEarlier = Long.MIN_VALUE / 4, best = Long.MIN_VALUE;
        for (int j = 0; j < n; j++) {
            if (j > 0) best = Layer2.keepMax(best, bestEarlier + later.applyAsLong(j));
            bestEarlier = Layer2.keepMax(bestEarlier, earlier.applyAsLong(j));
        }
        return best;
    }

    // @block I-W0033 subsequence check
    // The finger on the short text moves only on a matching letter in the long one.
    public static boolean isSubsequence(String small, String big) {
        int[] at = {0};
        Layer1.scan(big.length(), i -> { if (at[0] < small.length() && Layer0.compare(small.charAt(at[0]), big.charAt(i)) == 0) at[0]++; });
        return at[0] == small.length();
    }

    // @block I-W0041 Smallest enclosing circle
    // Welzl, step by step: add points in random order; one outside forces a circle through it. Returns {x, y, r}.
    public static boolean insideCircle(double[] c, double[] q) { return c[2] >= 0 && Math.hypot(q[0] - c[0], q[1] - c[1]) <= c[2] + 1e-7; }
    public static double[] circleOf2(double[] a, double[] b) { return new double[]{(a[0] + b[0]) / 2, (a[1] + b[1]) / 2, Math.hypot(a[0] - b[0], a[1] - b[1]) / 2}; }
    public static double[] circleOf3(double[] a, double[] b, double[] c) {
        double bx = b[0] - a[0], by = b[1] - a[1], cx = c[0] - a[0], cy = c[1] - a[1];
        double d = 2 * (bx * cy - by * cx);
        if (Math.abs(d) < 1e-12) { double[] x = Layer3.circleOf2(a, b), y = Layer3.circleOf2(a, c), z = Layer3.circleOf2(b, c); return x[2] >= y[2] && x[2] >= z[2] ? x : y[2] >= z[2] ? y : z; }
        double ux = (cy * (bx * bx + by * by) - by * (cx * cx + cy * cy)) / d, uy = (bx * (cx * cx + cy * cy) - cx * (bx * bx + by * by)) / d;
        return new double[]{ux + a[0], uy + a[1], Math.hypot(ux, uy)};
    }
    public static double[] enclosingCircle(double[][] pts) {
        List<double[]> p = new ArrayList<>(Arrays.asList(pts));
        Collections.shuffle(p, new Random(1));
        double[] c = {0, 0, -1};
        for (int i = 0; i < p.size(); i++) {
            if (Layer3.insideCircle(c, p.get(i))) continue;
            c = new double[]{p.get(i)[0], p.get(i)[1], 0};
            for (int j = 0; j < i; j++) {
                if (Layer3.insideCircle(c, p.get(j))) continue;
                c = Layer3.circleOf2(p.get(i), p.get(j));
                for (int k = 0; k < j; k++) if (!Layer3.insideCircle(c, p.get(k))) c = Layer3.circleOf3(p.get(i), p.get(j), p.get(k));
            }
        }
        return c;
    }
    // ---- the checks
    public static void selfCheck() {
        int[] d = {1, 1, 2, 3, 3, 3, 4};
        assert dedupeSorted(d) == 4;
        assert d[3] == 4;
        int[] z = {0, 1, 0, 3, 12};
        zeroesToEnd(z);
        assert Arrays.equals(z, new int[]{1, 3, 12, 0, 0});
        assert mostWater(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}) == 49;
        assert Arrays.equals(windowSums(5, 2, i -> i + 1), new long[]{3, 5, 7, 9});
        long[] pre = prefix(new int[]{2, 4, 6});
        assert stretch(pre, 1, 2) == 10;
        long[][] p2 = prefix2D(new int[][]{{1, 2}, {3, 4}});
        assert box(p2, 0, 0, 1, 1) == 10;
        assert box(p2, 1, 0, 1, 1) == 7;
        assert mergeIntervals(new int[][]{{1, 3}, {2, 6}, {8, 10}}).length == 2;
        assert Arrays.deepEquals(intersectIntervals(new int[][]{{0, 2}, {5, 10}}, new int[][]{{1, 5}}), new int[][]{{1, 2}, {5, 5}});
        assert Arrays.equals(productExceptSelf(new int[]{1, 2, 3, 4}), new long[]{24, 12, 8, 6});
        int[] h = {3, 1, 4, 1, 5};
        assert maxLeft(5, i -> h[i])[2] == 4;
        assert maxRight(5, i -> h[i])[0] == 5;
        assert minLeft(5, i -> h[i])[4] == 1;
        assert minRight(5, i -> h[i])[4] == 5;
        int[] s = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        assert maxSubarray(s.length, i -> s[i]) == 6;
        assert minSubarray(s.length, i -> s[i]) == -5;
        int[] pv = {3, 1, 2};
        placeByValue(pv);
        assert Arrays.equals(pv, new int[]{1, 2, 3});
        assert missingValues(new int[]{4, 3, 2, 7, 8, 2, 3, 1}).equals(Arrays.asList(5, 6));
        assert new HashSet<>(repeatedValues(new int[]{4, 3, 2, 7, 8, 2, 3, 1})).equals(new HashSet<>(Arrays.asList(2, 3)));
        int[] r = {1, 2, 3, 4, 5};
        reverseRange(r, 1, 3);
        assert Arrays.equals(r, new int[]{1, 4, 3, 2, 5});
        assert reversed("abc").equals("cba");
        int[] rot = {1, 2, 3, 4, 5};
        rotateRight(rot, 2);
        assert Arrays.equals(rot, new int[]{4, 5, 1, 2, 3});
        assert spiralOrder(2, 3, (a, b) -> a * 3 + b).equals(Arrays.asList(0, 1, 2, 5, 4, 3));
        assert spiralFill(2, 2, k -> k + 1)[1][0] == 4;
        int[][] blink = {{0, 1, 0}, {0, 1, 0}, {0, 1, 0}};
        lifeStep(blink, Layer3::conway);
        assert Arrays.equals(blink[1], new int[]{1, 1, 1});
        assert blink[0][1] == 0;
        assert conway(1, 2) == 1;
        assert conway(0, 3) == 1;
        assert conway(1, 4) == 0;
        assert majorityCandidate(new int[]{2, 2, 1, 1, 1, 2, 2}) == 2;
        assert firstMissingPositive(new int[]{3, 4, -1, 1}) == 2;
        assert Arrays.equals(alternateSigns(new int[]{3, 1, -2, -5, 2, -4}), new int[]{3, -2, 1, -5, 2, -4});
        int[] so = {1, 2, 2, 2, 5};
        assert lowerBound(so, 2) == 1;
        assert upperBound(so, 2) == 4;
        assert countInRange(so, 2, 4) == 3;
        assert firstYesFast(100, i -> i * i >= 50) == 8;
        assert firstYesIn(0, 100, x -> x * x >= 50) == 8;
        assert findPeak(4, i -> new int[]{1, 3, 2, 1}[i]) == 1;
        assert medianOfTwo(new int[]{1, 3}, new int[]{2}) == 2.0;
        assert medianOfTwo(new int[]{1, 2}, new int[]{3, 4}) == 2.5;
        assert exponentialSearch(i -> so[i], so.length, 2) == lowerBound(so, 2);
        assert exponentialSearch(i -> so[i], so.length, 5) == 4;
        int[] ss = {3, 1, 2};
        selectionSort(ss);
        assert Arrays.equals(ss, new int[]{1, 2, 3});
        assert Arrays.equals(mergeSort(new int[]{5, 2, 4, 1}), new int[]{1, 2, 4, 5});
        assert inversions(new int[]{2, 4, 1, 3, 5}) == 3;
        assert largestConcatenation(new int[]{3, 30, 34, 5, 9}).equals("9534330");
        assert largestConcatenation(new int[]{0, 0}).equals("0");
        assert mostDisjoint(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}, true) == 3;
        assert mostDisjoint(new int[][]{{1, 2}, {2, 3}, {3, 4}}, false) == 2;
        assert minSwapsToSort(new int[]{4, 3, 2, 1}) == 2;
        assert Arrays.equals(Layer1.toArray(reverseIter(Layer1.list(1, 2, 3))), new int[]{3, 2, 1});
        assert Arrays.equals(Layer1.toArray(reverseBetween(Layer1.list(1, 2, 3, 4, 5), 2, 4)), new int[]{1, 4, 3, 2, 5});
        Layer1.ListNode loop = Layer1.list(3, 2, 0, -4);
        loop.next.next.next.next = loop.next;
        assert cycleEntry(loop) == loop.next;
        assert cycleEntry(Layer1.list(1, 2)) == null;
        assert middleNode(Layer1.list(1, 2, 3, 4)).val == 3;
        assert beforeMiddle(Layer1.list(1, 2, 3, 4)).val == 2;
        assert Arrays.equals(Layer1.toArray(removeNthFromEnd(Layer1.list(1, 2, 3, 4, 5), 2)), new int[]{1, 2, 3, 5});
        assert Arrays.equals(Layer1.toArray(mergeLists(Layer1.list(1, 3), Layer1.list(2, 4))), new int[]{1, 2, 3, 4});
        assert Arrays.equals(Layer1.toArray(sortList(Layer1.list(4, 2, 1, 3))), new int[]{1, 2, 3, 4});
        assert Arrays.equals(Layer1.toArray(dedupeList(Layer1.list(1, 1, 2, 3, 3))), new int[]{1, 2, 3});
        Layer1.ListNode del = Layer1.list(4, 5, 1, 9);
        deleteInPlace(del.next);
        assert Arrays.equals(Layer1.toArray(del), new int[]{4, 1, 9});
        assert Arrays.equals(Layer1.toArray(addLists(Layer1.list(2, 4, 3), Layer1.list(5, 6, 4))), new int[]{7, 0, 8});
        assert Arrays.equals(Layer1.toArray(partitionList(Layer1.list(1, 4, 3, 2, 5, 2), v -> v < 3)), new int[]{1, 2, 2, 4, 3, 5});
        assert bracketsMatch("([]{})", "([{", ")]}");
        assert !bracketsMatch("(]", "([{", ")]}");
        MinStack ms = new MinStack();
        ms.push(3); ms.push(1); ms.push(2);
        assert ms.min() == 1;
        assert ms.pop() == 2;
        assert ms.top() == 1;
        assert !ms.isEmpty();
        assert evalRPN(new String[]{"2", "1", "+", "3", "*"}) == 9;
        assert evalRPN(new String[]{"4", "13", "5", "/", "+"}) == 6;
        int[] ng = {2, 1, 2, 4, 3};
        assert Arrays.equals(nextGreater(ng), new int[]{3, 2, 3, -1, -1});
        assert nextWhere(5, (i, j) -> ng[i] > ng[j])[0] == 3;
        assert Arrays.equals(nextSmaller(ng), new int[]{1, -1, -1, 4, -1});
        assert Arrays.equals(previousGreater(ng), new int[]{-1, 0, -1, -1, 3});
        assert previousWhere(5, (i, j) -> ng[i] > ng[j])[1] == 0;
        assert Arrays.equals(previousSmaller(ng), new int[]{-1, -1, 1, 2, 2});
        TwoStackQueue tq = new TwoStackQueue();
        tq.offer(1); tq.offer(2);
        assert tq.peek() == 1;
        assert tq.poll() == 1;
        assert !tq.isEmpty();
        QueueStack qs = new QueueStack();
        qs.push(1); qs.push(2);
        assert qs.top() == 2;
        assert qs.pop() == 2;
        assert !qs.isEmpty();
        RingQueue rq = new RingQueue(2);
        assert rq.offer(1);
        assert rq.offerFront(0);
        assert rq.isFull();
        assert !rq.offer(9);
        assert rq.peek() == 0;
        assert rq.peekBack() == 1;
        assert rq.pollBack() == 1;
        assert rq.poll() == 0;
        assert rq.isEmpty();
        HitCounter hc = new HitCounter(300);
        hc.hit(1); hc.hit(2); hc.hit(300);
        assert hc.count(300) == 3;
        assert hc.count(301) == 2;
        Layer2.TreeNode t = Layer2.tree(4, 2, 6, 1, 3, 5, 7);
        List<Integer> seen = new ArrayList<>();
        inorderVisit(t, n -> seen.add(n.val));
        assert seen.equals(inorderValues(t));
        assert inorderValues(t).equals(Arrays.asList(1, 2, 3, 4, 5, 6, 7));
        List<Integer> seenPre = new ArrayList<>();
        preorderVisit(t, n -> seenPre.add(n.val));
        assert seenPre.equals(preorderValues(t));
        assert preorderValues(t).equals(Arrays.asList(4, 2, 1, 3, 6, 5, 7));
        assert postorderValues(t).equals(Arrays.asList(1, 3, 2, 5, 7, 6, 4));
        assert postorder(t, 0, (n, a, b) -> a + b + 1) == 7;
        assert levels(t).size() == 3;
        assert levelValues(t).get(1).equals(Arrays.asList(2, 6));
        assert maxDepth(t) == 3;
        assert minDepth(Layer2.tree(1, 2)) == 2;
        assert minDepth(t) == 3;
        assert sameTree(t, Layer2.tree(4, 2, 6, 1, 3, 5, 7));
        assert mirrorTrees(Layer2.tree(1, 2, 3), Layer2.tree(1, 3, 2));
        Layer2.TreeNode b = bstInsert(null, 5);
        bstInsert(b, 3); bstInsert(b, 8);
        assert bstFind(b, 8) != null;
        assert bstFind(b, 4) == null;
        assert isBST(b);
        assert !isBST(Layer2.tree(1, 2));

        SkipList sk = skipFrom(new int[]{5, 1, 9, 3});
        assert sk.contains(9);
        assert !sk.contains(4);
        assert sk.erase(9);
        assert !sk.contains(9);
        assert !sk.erase(9);
        sk.add(4);
        assert sk.contains(4);
        assert skipSearchAgrees(new int[]{1, 3, 5}, 3);
        assert skipSearchAgrees(new int[]{1, 3, 5}, 4);
        long[] v = {5, 3, 8, 1};
        SegmentTree st = sumTree(v);
        assert st.query(1, 3) == 12;
        assert st.get(2) == 8;
        st.set(2, 0);
        assert st.query(0, 3) == 9;
        assert maxTree(v).query(0, 3) == 8;
        assert minTree(v).query(0, 2) == 3;
        assert rangeByHalves(v, 1, 3, Math::max) == 8;
        QuadNode q = quadtree(new int[][]{{1, 1, 0, 0}, {1, 1, 0, 0}, {1, 1, 1, 0}, {1, 1, 0, 1}}, 0, 0, 4);
        assert !q.leaf;
        assert q.kids[0].leaf;
        assert quadLeaves(q) == 7;
        long[] bf = bellmanFord(3, new int[][]{{0, 1, 4}, {0, 2, 1}, {2, 1, 2}}, 0, 2);
        assert bf[1] == 3;
        assert bellmanFord(3, new int[][]{{0, 2, 1}, {2, 1, 2}}, 0, 1)[1] == unreachable();
        assert hasNegativeCycle(2, new int[][]{{0, 1, 1}, {1, 0, -2}});
        assert !hasNegativeCycle(2, new int[][]{{0, 1, 1}, {1, 0, 1}});
        assert kruskal(3, new int[][]{{0, 1, 1}, {1, 2, 2}, {0, 2, 3}}) == 3;
        assert kruskal(3, new int[][]{{0, 1, 1}}) == -1;
        RollbackUnionFind ru = new RollbackUnionFind(3);
        assert ru.union(0, 1);
        assert ru.groups == 2;
        assert ru.find(1) == ru.find(0);
        ru.undo();
        assert ru.groups == 3;
        assert ru.find(1) != ru.find(0);
        assert countTriangles(4, new int[][]{{0, 1}, {1, 2}, {0, 2}, {2, 3}}) == 1;
        boolean[][] adj = {{false, true, true}, {true, false, true}, {true, true, false}};
        assert isClique(adj, Arrays.asList(0, 1, 2));
        assert largestClique(adj) == 3;
        List<Integer> subs = new ArrayList<>();
        eachSubmask(5, subs::add);
        assert subs.equals(Arrays.asList(5, 4, 1, 0));
        assert countSubmaskPairs(3) == 27;
        assert distinctSubsets(new int[]{1, 2, 2}).size() == 6;
        assert subsetCountCheck(new int[]{1, 2, 3}) == 8;
        List<List<Integer>> ds = new ArrayList<>();
        distinctSubsetsFrom(new int[]{1, 1}, 0, new ArrayList<>(), ds);
        assert ds.size() == 3;
        assert permutationsOf(new int[]{1, 2, 3}).size() == 6;
        assert distinctPermutations(new int[]{1, 1, 2}).size() == 3;
        assert combinations(4, 2).size() == 6;
        assert combinations(4, 2).get(0).equals(Arrays.asList(1, 2));
        assert combinationSum(new int[]{2, 3, 6, 7}, 7, true).size() == 2;
        assert combinationSum(new int[]{10, 1, 2, 7, 6, 1, 5}, 8, false).size() == 4;
        List<List<Integer>> cs = new ArrayList<>();
        combinationSumFrom(new int[]{1, 2}, 0, 3, true, new ArrayList<>(), cs);
        assert cs.size() == 2;
        assert phoneWords("23").size() == 9;
        assert phoneWords("").isEmpty();
        assert parentheses(3).size() == 5;
        assert parentheses(1).equals(Arrays.asList("()"));
        assert isAdditive("112358");
        assert isAdditive("199100199");
        assert !isAdditive("1023");
        assert splitsByRule("050043", 0, 0, 0, (a, c) -> a - c == 1);
        assert !splitsByRule("1234", 0, 0, 0, (a, c) -> a - c == 1);
        assert nQueens(4, cols -> { }) == 2;
        assert nQueens(6, cols -> { assert queensSafe(cols); }) == 4;
        assert queensFrom(new int[1], 0, new boolean[1], new boolean[2], new boolean[2], c -> { }) == 1;
        assert !queensSafe(new int[]{0, 1});
        char[][] sud = new char[9][9];
        for (char[] row : sud) Arrays.fill(row, '.');
        sud[0][0] = '5';
        assert solveSudoku(sud);
        assert sud[0][0] == '5';
        assert sud[0][1] != '.';
        char[][] sud2 = new char[9][9];
        for (char[] row : sud2) Arrays.fill(row, '.');
        assert sudokuFrom(sud2, 0, new boolean[9][10], new boolean[9][10], new boolean[9][10]);
        int[][] tour = knightsTour(5);
        assert tour != null;
        assert tour[0][0] == 1;
        assert knightsTour(3) == null;
        int[][] blank = Layer1.grid(5, 5, 0);
        blank[0][0] = 1;
        assert onward(blank, 1, 2) == 5;
        assert tourFrom(blank, 0, 0, 2);
        assert hamiltonianPath(4, new int[][]{{0, 1}, {1, 2}, {2, 3}}) != null;
        assert hamiltonianPath(4, new int[][]{{0, 1}, {0, 2}, {0, 3}}) == null;
        int[] hp = {0, 0, 0};
        boolean[] used = {true, false, false};
        assert hamFrom(Layer2.adjacency(3, new int[][]{{0, 1}, {1, 2}}, false), hp, used, 1);
        assert hp[2] == 2;
        assert unlockPatterns(1, 1) == 9;
        assert unlockPatterns(1, 2) == 65;

        assert canReachEnd(new int[]{2, 3, 1, 1, 4});
        assert !canReachEnd(new int[]{3, 2, 1, 0, 4});
        assert fewestJumps(new int[]{2, 3, 1, 1, 4}) == 2;
        assert candies(new int[]{1, 0, 2}) == 5;
        assert candies(new int[]{1, 2, 2}) == 4;
        assert contentChildren(new int[]{1, 2, 3}, new int[]{1, 1}) == 1;
        assert Math.abs(fractionalKnapsack(new int[]{60, 100, 120}, new int[]{10, 20, 30}, 50) - 240) < 1e-9;
        assert greedyCoins(new int[]{1, 5, 10, 25}, 63) == 6;
        assert greedyCoins(new int[]{2}, 3) == -1;
        int[] col = greedyColours(3, new int[][]{{0, 1}, {1, 2}, {0, 2}});
        assert col[0] != col[1];
        assert col[1] != col[2];
        assert col[0] != col[2];
        assert minRefuels(100, 10, new int[][]{{10, 60}, {20, 30}, {30, 30}, {60, 40}}) == 2;
        assert minRefuels(100, 1, new int[][]{{10, 100}}) == -1;
        assert patchesNeeded(new int[]{1, 3}, 6) == 1;
        assert patchesNeeded(new int[]{1, 5, 10}, 20) == 2;
        assert frequencies(new int[]{1, 2, 1}).get(1) == 2;
        assert letterFrequencies("aab")[0] == 2;
        assert isomorphic("egg", "add");
        assert !isomorphic("foo", "bar");
        assert !isomorphic("badc", "baba");
        HashTable ht = new HashTable();
        for (int i = 0; i < 20; i++) ht.put("k" + i, i);
        ht.put("k3", 33);
        assert ht.get("k3") == 33;
        assert ht.size == 20;
        assert ht.remove("k4");
        assert ht.get("k4") == null;
        assert ht.find("k5") != null;
        assert Arrays.equals(manacher("babad"), new int[]{0, 3});
        assert manacher("cbbd")[1] == 2;
        assert manacherAgrees("forgeeksskeegfor");
        assert isCleanPalindrome("A man, a plan, a canal: Panama");
        assert !isCleanPalindrome("race a car");
        assert palindromeAfterOneDelete("abca");
        assert !palindromeAfterOneDelete("abc");
        assert plainPalindrome("aba", 0, 2);
        assert compress("aabcccccaaa").equals("a2bc5a3");
        assert romanValue('X') == 10;
        assert romanToInt("MCMXCIV") == 1994;
        assert intToRoman(1994).equals("MCMXCIV");
        assert addBinary("1010", "1011").equals("10101");
        assert multiplyStrings("123", "456").equals("56088");
        assert multiplyStrings("0", "52").equals("0");
        assert isRotation("abcde", "cdeab");
        assert !isRotation("abcde", "abced");
        CountingTrie ct = new CountingTrie();
        ct.insert("apple"); ct.insert("app"); ct.insert("apple");
        assert ct.countWord("apple") == 2;
        assert ct.countPrefix("app") == 3;
        ct.erase("apple");
        assert ct.countWord("apple") == 1;
        assert ct.walk("ap") != null;
        assert countsAgreeWithTrie(new String[]{"car", "cat", "dog"}, "ca");
        Layer2.Trie dict = new Layer2.Trie();
        dict.insert("bad"); dict.insert("dad"); dict.insert("mad");
        assert matchesWithDots(dict, ".ad", 0);
        assert matchesWithDots(dict, "b..", 0);
        assert !matchesWithDots(dict, "pad", 0);
        assert suggestions(dict, "", 2).equals(Arrays.asList("bad", "dad"));
        assert suggestions(dict, "m", 3).equals(Arrays.asList("mad"));
        List<String> words = new ArrayList<>();
        collectWords(dict.walk("d"), new StringBuilder("d"), words);
        assert words.equals(Arrays.asList("dad"));
        BitTrie bt = new BitTrie();
        bt.insert(3);
        assert bt.bestXor(10) == 9;
        assert maxPairXor(new int[]{3, 10, 5, 25, 2, 8}) == 28;
        assert lcmOf(4, 6) == 12;
        assert lcmOf(0, 5) == 0;
        boolean[] pr = sieve(10);
        assert pr[7];
        assert !pr[9];
        assert countPrimesBelow(10) == 4;
        assert primeFactors(360).equals(Arrays.asList(2L, 2L, 2L, 3L, 3L, 5L));
        assert primeFactors(97).equals(Arrays.asList(97L));
        assert modPow(2, 10, 1000) == 24;
        assert modPowByMatrix(3, 200, 1_000_000_007L) == modPow(3, 200, 1_000_000_007L);
        double[] fr = {1, 2, 3, 4}, fi = new double[4];
        fft(fr, fi, false);
        assert Math.abs(fr[0] - 10) < 1e-9;
        assert Arrays.equals(multiplyPolynomials(new long[]{1, 2}, new long[]{1, 3}), new long[]{1, 5, 6});
        assert linearRecurrence(new long[]{1, 1}, new long[]{0, 1}, 10, 1_000_000_007L) == 55;
        assert cross(new int[]{0, 0}, new int[]{1, 0}, new int[]{0, 1}) == 1;
        assert convexHull(new int[][]{{0, 0}, {1, 1}, {2, 2}, {2, 0}, {0, 2}, {1, 0}}).size() == 4;
        assert closestPairSquared(new int[][]{{0, 0}, {5, 5}, {1, 1}, {9, 9}, {6, 4}}) == 2;
        int[][] cp = Layer2.sortRows(new int[][]{{0, 0}, {3, 4}, {7, 7}}, Layer2.byColumns(0, 1));
        assert closestIn(cp, 0, 2) == 25;
        assert singleNumber(new int[]{4, 1, 2, 1, 2}) == 4;
        assert missingNumber(new int[]{3, 0, 1}) == 2;
        assert oddParity(7);
        assert !oddParity(3);
        List<List<Integer>> kl = Arrays.asList(Arrays.asList(4, 10, 15, 24, 26), Arrays.asList(0, 9, 12, 20), Arrays.asList(5, 18, 22, 30));
        assert Arrays.equals(smallestRange(kl), new int[]{20, 24});
        assert furthestBuilding(new int[]{4, 2, 7, 6, 9, 14, 12}, 5, 1) == 4;
        BinaryHeap bh = new BinaryHeap();
        for (int x : new int[]{5, 1, 4, 2, 3}) bh.add(x);
        assert bh.peek() == 1;
        assert bh.poll() == 1;
        assert bh.poll() == 2;
        assert !bh.isEmpty();
        assert Arrays.equals(distinctInRanges(new int[]{1, 1, 2, 1, 3}, new int[][]{{0, 4}, {1, 3}, {2, 4}, {0, 1}}, 3), new int[]{3, 2, 3, 1});
        GapBuffer gb = new GapBuffer();
        gb.type("leetcode");
        assert gb.delete(4) == 4;
        gb.type("practice");
        gb.moveLeft(8);
        gb.moveRight(3);
        assert gb.beforeCursor(3).equals("pra");
        assert gb.text().equals("leetpractice");
        assert Arrays.equals(forkOrder(0, 5), new int[]{0, 1});
        assert Arrays.equals(forkOrder(4, 5), new int[]{0, 4});
        try {
            assert dineAll(5, 20) == 100;
            BoundedQueue bq = new BoundedQueue(2);
            Thread producer = new Thread(() -> { try { for (int i = 1; i <= 5; i++) bq.put(i); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } });
            producer.start();
            int sum = 0;
            for (int i = 0; i < 5; i++) sum += bq.take();
            producer.join();
            assert sum == 15;
            assert bq.size() == 0;
        } catch (InterruptedException e) { throw new AssertionError(e); }
        assert collatzSteps(6) == 8;
        assert collatzSteps(1) == 0;
        assert meetsOnLoop(0, x -> (x + 1) % 5, 100);
        assert !meetsOnLoop(0, x -> x + 1, 100);
        Layer1.ListNode lp = Layer1.list(1, 2, 3);
        lp.next.next.next = lp;
        assert listHasLoop(lp);
        assert !listHasLoop(Layer1.list(1, 2));
        assert memoized(10, (k, self) -> k == 0 ? 0L : k + self.applyAsLong(k - 1)) == 55;
        assert waysToClimb(5) == 8;
        assert tabulate(3, (box, i) -> (long) i)[3] == 3;
        assert climbByTable(5) == waysToClimb(5);
        Deque dq = new Deque();
        for (int i = 0; i < 5; i++) dq.addBack(i);
        dq.addFront(-1);
        assert dq.peekFront() == -1;
        assert dq.peekBack() == 4;
        assert dq.pollBack() == 4;
        assert dq.pollFront() == -1;
        assert dq.size == 4;
        assert !dq.isEmpty();
        assert Arrays.equals(windowMaxima(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3), new int[]{3, 3, 5, 5, 6, 7});
        assert knapsack(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7) == 9;
        List<List<int[]>> wa = weightedAdjacency(3, new int[][]{{0, 1, 5}, {1, 2, 7}}, false);
        assert wa.get(1).size() == 2;
        assert wa.get(2).get(0)[1] == 7;
        assert degree(Layer2.adjacency(3, new int[][]{{0, 1}, {0, 2}}, false), 0) == 2;
        long[] eg = extendedGcd(240, 46);
        assert eg[0] == 2;
        assert 240 * eg[1] + 46 * eg[2] == 2;
        assert modInverse(3, 11) == 4;
        assert modInverse(2, 4) == -1;
        assert bezoutAgrees(84, 36);
        assert cancelPairs("abbaca", (x, y) -> x.equals(y)).equals("ca");
        DList dl = new DList();
        DNode n1 = new DNode(1, 10), n2 = new DNode(2, 20);
        dl.addBack(n1); dl.addFront(n2);
        assert dl.first() == n2;
        assert dl.last() == n1;
        dl.unlink(n2);
        assert dl.size == 1;
        assert dl.first() == n1;
        int[] sights = {8, 1, 5, 2, 6};
        assert bestPairScore(sights.length, i -> sights[i] + i, j -> sights[j] - j) == 11;
        assert isSubsequence("abc", "ahbgdc");
        assert !isSubsequence("axc", "ahbgdc");
        double[] circ = enclosingCircle(new double[][]{{0, 0}, {2, 0}, {1, 1}});
        assert Math.abs(circ[2] - 1) < 1e-9;
        assert insideCircle(circ, new double[]{1, 0.5});
        assert Math.abs(circleOf2(new double[]{0, 0}, new double[]{0, 4})[2] - 2) < 1e-9;
        assert Math.abs(circleOf3(new double[]{0, 0}, new double[]{2, 0}, new double[]{0, 2})[2] - Math.sqrt(2)) < 1e-9;
    }
}
