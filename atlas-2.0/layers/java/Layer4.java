// V3 · 2026-12-21 21:42 CST
import java.util.*;
import java.util.function.*;

// Layer 4: the blocks that stand on windows, halving searches, monotonic stacks, the first traversals and the
// first tables. Here those layer-3 tools are put to work on whole questions: a window that keeps a rule,
// a tree rebuilt from two walks, a heap that forgets lazily, a table that counts arrangements.
public class Layer4 {

    // A function of three inputs, used to write a recursive helper as a lambda that can call itself.
    public interface Step3<A, B, C, R> { R apply(A a, B b, C c); }

    // ---------------------------------------------------------------- windows that grow and shrink

    // @block I-A0009 Variable-size sliding window
    // enter(right) adds an item at the right end, leave(left) takes one off the left end, valid() judges the window.
    // Shrinking can only turn a bad window good, so the left end only moves right: each end crosses the row once.
    public static int longestValid(int n, IntConsumer enter, IntConsumer leave, BooleanSupplier valid) {
        int best = 0, left = 0;
        for (int right = 0; right < n; right++) {
            enter.accept(right);
            while (left <= right && !valid.getAsBoolean()) leave.accept(left++);
            best = (int) Layer2.keepMax(best, right - left + 1);
        }
        return best;
    }
    // The shortest window that is valid, when adding items can only make a window valid (0 if none is).
    public static int shortestValid(int n, IntConsumer enter, IntConsumer leave, BooleanSupplier valid) {
        int best = Integer.MAX_VALUE, left = 0;
        for (int right = 0; right < n; right++) {
            enter.accept(right);
            while (left <= right && valid.getAsBoolean()) { best = (int) Layer2.keepMin(best, right - left + 1); leave.accept(left++); }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }
    // How many windows are valid, when every part of a valid window is valid too: each right end adds its length.
    public static long countValidWindows(int n, IntConsumer enter, IntConsumer leave, BooleanSupplier valid) {
        long count = 0;
        int left = 0;
        for (int right = 0; right < n; right++) {
            enter.accept(right);
            while (left <= right && !valid.getAsBoolean()) leave.accept(left++);
            count += right - left + 1;
        }
        return count;
    }

    // @block I-A0012 Sliding window maximum (monotonic deque)
    // The deque of layer 3 keeps positions whose values fall; the front is the window's best.
    public static int[] windowMax(int[] a, int k) { return Layer3.windowMaxima(a, k); }
    public static int[] windowMin(int[] a, int k) {
        int[] neg = new int[a.length];
        for (int i = 0; i < a.length; i++) neg[i] = -a[i];
        int[] m = Layer3.windowMaxima(neg, k);
        for (int i = 0; i < m.length; i++) m[i] = -m[i];
        return m;
    }

    // @block I-A0013 Sliding window median
    // Two heaps hold the lower and upper half of the window. The leaving value is in the lower half exactly
    // when it is at most the lower half's top, so it can be taken out of the right heap.
    public static double[] windowMedians(int[] a, int k) {
        PriorityQueue<Integer> low = Layer1.maxHeap(), high = Layer1.minHeap();
        double[] out = new double[Math.max(0, a.length - k + 1)];
        for (int i = 0; i < a.length; i++) {
            if (low.isEmpty() || a[i] <= low.peek()) low.add(a[i]); else high.add(a[i]);
            if (i >= k) { int gone = a[i - k]; if (gone <= low.peek()) low.remove(gone); else high.remove(gone); }
            while (low.size() > high.size() + 1) high.add(low.poll());
            while (high.size() > low.size()) low.add(high.poll());
            if (i >= k - 1) out[i - k + 1] = k % 2 == 1 ? low.peek() : ((double) low.peek() + high.peek()) / 2;
        }
        return out;
    }

    // @block I-A0168 Moving average from stream
    // The last k values wait in a queue beside their running total.
    public static class MovingAverage {
        public final int k;
        public final Layer2.IntQueue last = new Layer2.IntQueue();
        public long total;
        public MovingAverage(int k) { this.k = k; }
        public double next(int x) {
            last.offer(x);
            total = Layer0.add(total, (long) x);
            if (last.size() > k) total = Layer0.subtract(total, (long) last.poll());
            return (double) total / last.size();
        }
    }
    public static double[] movingAverages(int[] stream, int k) {
        MovingAverage m = new MovingAverage(k);
        double[] out = new double[stream.length];
        for (int i = 0; i < stream.length; i++) out[i] = m.next(stream[i]);
        return out;
    }

    // @block I-A0006 Three-sum sorted scan
    // Sort, fix the first value, then find the other two on the sorted rest with two fingers moving inward.
    public static List<List<Integer>> threeSum(int[] values, long target) {
        int[] a = Layer3.mergeSort(values);
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i + 2 < a.length; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;                       // the same first value twice gives the same triples
            int first = a[i], base = i + 1;
            int[] rest = Arrays.copyOfRange(a, base, a.length);
            Layer2.inward(rest.length, (lo, hi) -> {
                int c = Layer0.compare((long) first + rest[lo] + rest[hi], target);
                if (c == 0 && (lo == 0 || rest[lo] != rest[lo - 1])) out.add(Arrays.asList(first, rest[lo], rest[hi]));
                return c == 0 ? 0 : -c;
            });
        }
        return out;
    }
    public static long threeSumClosest(int[] values, long target) {
        int[] a = Layer3.mergeSort(values);
        long[] best = {(long) a[0] + a[1] + a[2]};
        for (int i = 0; i + 2 < a.length; i++) {
            int first = a[i];
            int[] rest = Arrays.copyOfRange(a, i + 1, a.length);
            Layer2.inward(rest.length, (lo, hi) -> {
                long s = (long) first + rest[lo] + rest[hi];
                if (Math.abs(s - target) < Math.abs(best[0] - target)) best[0] = s;
                return -Layer0.compare(s, target);
            });
        }
        return best[0];
    }

    // @block I-A0018 Trapping rain water two-pointer
    // Move the side whose running wall is lower: its water level is already settled by that wall.
    public static long trappedWater(int[] h) {
        long[] water = {0}, leftWall = {0}, rightWall = {0};
        Layer2.inward(h.length, (lo, hi) -> {
            leftWall[0] = Layer2.keepMax(leftWall[0], h[lo]);
            rightWall[0] = Layer2.keepMax(rightWall[0], h[hi]);
            if (leftWall[0] <= rightWall[0]) { water[0] += leftWall[0] - h[lo]; return 1; }
            water[0] += rightWall[0] - h[hi];
            return -1;
        });
        return water[0];
    }
    // The same answer from the two running-max rows of layer 3, at the cost of two extra rows.
    public static long trappedByRows(int[] h) {
        long[] left = Layer3.maxLeft(h.length, i -> h[i]), right = Layer3.maxRight(h.length, i -> h[i]);
        return Layer2.total(h.length, i -> Layer1.min(left[i], right[i]) - h[i]);
    }

    // ---------------------------------------------------------------- tables of running totals

    // @block I-A0026 2D prefix sum
    // Four stored corners give any rectangle. blockSums adds every cell within k rows and columns.
    public static long rectangleSum(int[][] g, int r1, int c1, int r2, int c2) { return Layer3.box(Layer3.prefix2D(g), r1, c1, r2, c2); }
    public static long[][] blockSums(int[][] g, int k) {
        int rows = g.length, cols = g[0].length;
        long[][] pre = Layer3.prefix2D(g), out = new long[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                out[r][c] = Layer3.box(pre, Math.max(0, r - k), Math.max(0, c - k), Math.min(rows - 1, r + k), Math.min(cols - 1, c + k));
        return out;
    }

    // @block I-A0027 Difference array range update
    // Each update {from, to, delta} marks +delta at from and -delta just past to; one running total rebuilds the row.
    public static long[] rangeAdd(int n, int[][] updates) {
        long[] diff = new long[n + 1];
        for (int[] u : updates) { diff[u[0]] = Layer0.add(diff[u[0]], (long) u[2]); diff[u[1] + 1] = Layer0.subtract(diff[u[1] + 1], (long) u[2]); }
        long[] pre = Layer2.prefixSums(n, i -> diff[i]);
        return Arrays.copyOfRange(pre, 1, n + 1);
    }
    // How many of the ranges {from, to} cover each place 0 .. n-1.
    public static long[] coverCounts(int n, int[][] ranges) {
        int[][] ups = new int[ranges.length][];
        for (int i = 0; i < ranges.length; i++) ups[i] = new int[]{ranges[i][0], ranges[i][1], 1};
        return Layer4.rangeAdd(n, ups);
    }

    // @block I-A0038 Prefix XOR queries
    // px[i] is the xor of the first i items; xor undoes itself, so px[to + 1] ^ px[from] leaves only the stretch.
    public static int[] prefixXor(int[] a) {
        int[] px = new int[a.length + 1];
        for (int i = 0; i < a.length; i++) px[i + 1] = px[i] ^ a[i];
        return px;
    }
    public static int rangeXor(int[] px, int from, int to) { return px[to + 1] ^ px[from]; }

    // @block I-A0645 Subarray sum with hash map
    // A stretch ending here sums to k when some earlier running total equals this one minus k.
    public static long countSumEquals(int[] a, long k) {
        long[] pre = Layer3.prefix(a);
        Map<Long, Integer> seen = new HashMap<>();
        long count = 0;
        for (long p : pre) { count += seen.getOrDefault(p - k, 0); seen.merge(p, 1, Integer::sum); }
        return count;
    }
    // The longest stretch summing to k: keep only the earliest place of each running total.
    public static int longestSumEquals(int[] a, long k) {
        long[] pre = Layer3.prefix(a);
        Map<Long, Integer> first = new HashMap<>();
        int best = 0;
        for (int i = 0; i < pre.length; i++) {
            Integer j = first.get(pre[i] - k);
            if (j != null) best = (int) Layer2.keepMax(best, i - j);
            first.putIfAbsent(pre[i], i);
        }
        return best;
    }

    // @block I-A0659 Brick wall counting
    // Every inner edge sits at a running width; the line through the most common edge crosses the fewest bricks.
    public static int fewestBricksCrossed(int[][] wall) {
        List<Integer> edges = new ArrayList<>();
        for (int[] row : wall) {
            long[] pre = Layer3.prefix(row);
            for (int i = 1; i < row.length; i++) edges.add((int) pre[i]);            // skip the outer edges
        }
        int[] e = new int[edges.size()];
        for (int i = 0; i < e.length; i++) e[i] = edges.get(i);
        int most = 0;
        for (int c : Layer3.frequencies(e).values()) most = (int) Layer2.keepMax(most, c);
        return wall.length - most;
    }

    // @block I-A0438 Largest plus sign
    // For each cell, the run of ones reaching it from each of the four sides; the plus is as long as the shortest arm.
    // run[i] is how many ones end at place i, read from the left: a running count that a zero resets.
    public static long[] onesRun(int n, IntUnaryOperator at) {
        long[] run = new long[n];
        for (int i = 0; i < n; i++) run[i] = at.applyAsInt(i) == 0 ? 0 : (i == 0 ? 1 : run[i - 1] + 1);
        return run;
    }
    public static int largestPlus(int n, int[][] zeros) {
        int[][] g = Layer1.grid(n, n, 1);
        for (int[] z : zeros) g[z[0]][z[1]] = 0;
        int[][] arm = Layer1.grid(n, n, n);
        for (int r = 0; r < n; r++) {
            int[] row = g[r];
            long[] runL = Layer4.onesRun(n, i -> row[i]), runR = Layer4.onesRun(n, i -> row[n - 1 - i]);
            for (int c = 0; c < n; c++) arm[r][c] = (int) Layer1.min(arm[r][c], Layer1.min(runL[c], runR[n - 1 - c]));
        }
        for (int c = 0; c < n; c++) {
            final int col = c;
            long[] runU = Layer4.onesRun(n, i -> g[i][col]), runD = Layer4.onesRun(n, i -> g[n - 1 - i][col]);
            for (int r = 0; r < n; r++) arm[r][c] = (int) Layer1.min(arm[r][c], Layer1.min(runU[r], runD[n - 1 - r]));
        }
        long best = Layer2.maxOf(n * n, k -> arm[Layer1.rowOf(k, n)][Layer1.colOf(k, n)]);
        return (int) best;
    }

    // ---------------------------------------------------------------- rows rearranged in place

    // @block I-A0044 Array rotation by reversal
    // Three reversals turn a row by k places with no second row.
    public static void rotateLeft(int[] a, int k) {
        int n = a.length;
        if (n == 0) return;
        k = (int) Layer1.mod(k, n);
        Layer3.reverseRange(a, 0, k - 1);
        Layer3.reverseRange(a, k, n - 1);
        Layer3.reverseRange(a, 0, n - 1);
    }
    public static void rotateRightBy(int[] a, int k) { Layer3.rotateRight(a, k); }

    // @block I-A0045 Next permutation
    // The longest falling tail cannot grow; the item before it swaps with the smallest larger item in the tail,
    // and the tail, still falling, is reversed to its smallest order. Returns false when the row wrapped round.
    public static boolean nextPermutation(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i >= 0) {
            int j = a.length - 1;
            while (a[j] <= a[i]) j--;
            Layer1.swap(a, i, j);
        }
        Layer3.reverseRange(a, i + 1, a.length - 1);
        return i >= 0;
    }

    // @block I-A0048 Rotate image in place
    // Swap across the main diagonal, then reverse each row: a quarter turn clockwise.
    public static void rotateClockwise(int[][] g) {
        int n = g.length;
        for (int r = 0; r < n; r++) for (int c = r + 1; c < n; c++) { int keep = g[r][c]; g[r][c] = g[c][r]; g[c][r] = keep; }
        for (int[] row : g) Layer3.reverseRange(row, 0, n - 1);
    }

    // @block I-A0098 Pancake sort
    // Flip the largest unplaced item to the top, then flip it down to its place. Returns the flip sizes.
    public static List<Integer> pancakeFlips(int[] a) {
        List<Integer> flips = new ArrayList<>();
        for (int size = a.length; size > 1; size--) {
            final int s = size;
            int big = Layer2.argMax(s, i -> a[i]);
            if (big == s - 1) continue;
            if (big > 0) { Layer3.reverseRange(a, 0, big); flips.add(big + 1); }
            Layer3.reverseRange(a, 0, s - 1);
            flips.add(s);
        }
        return flips;
    }
    // Selection sort makes the same choice, the largest unplaced item, but moves it by a swap.
    public static boolean agreesWithSelection(int[] a) {
        int[] x = a.clone(), y = a.clone();
        Layer4.pancakeFlips(x);
        Layer3.selectionSort(y);
        return Arrays.equals(x, y);
    }

    // @block I-A0055 Majority element n/3
    // Two candidates with two vote counts; a third value cancels one vote from each. Then count to confirm.
    public static List<Integer> overThird(int[] a) {
        int c1 = 0, c2 = 1, v1 = 0, v2 = 0;
        for (int x : a) {
            if (x == c1) v1++;
            else if (x == c2) v2++;
            else if (v1 == 0) { c1 = x; v1 = 1; }
            else if (v2 == 0) { c2 = x; v2 = 1; }
            else { v1--; v2--; }
        }
        List<Integer> out = new ArrayList<>();
        for (int c : new int[]{c1, c2}) {
            final int cand = c;
            if (!out.contains(c) && Layer1.countWhere(a.length, i -> a[i] == cand) * 3 > a.length) out.add(c);
        }
        Collections.sort(out);
        return out;
    }
    // The over-half case is the layer-3 vote with one candidate, confirmed the same way.
    public static int overHalf(int[] a) {
        int c = Layer3.majorityCandidate(a);
        return Layer1.countWhere(a.length, i -> a[i] == c) * 2 > a.length ? c : -1;
    }

    // @block I-A0056 Product of array except self
    // The layer-3 products from both sides, narrowed back to ints (the inputs keep them in range).
    public static int[] productExceptSelfInts(int[] a) {
        long[] p = Layer3.productExceptSelf(a);
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) out[i] = Layer0.wrapToInt(p[i]);
        return out;
    }

    // @block I-A0640 Maximum swap
    // From the right, the largest digit at or after each place; the first place with a larger digit later
    // swaps with the last copy of that digit.
    public static int maximumSwap(int num) {
        int[] d = Layer1.digits(num);
        long[] bestRight = Layer3.maxRight(d.length, i -> d[i]);
        for (int i = 0; i < d.length; i++) {
            if (bestRight[i] > d[i]) {
                int j = d.length - 1;
                while (d[j] != bestRight[i]) j--;
                Layer1.swap(d, i, j);
                break;
            }
        }
        return (int) Layer1.assemble(d, 10);
    }

    // ---------------------------------------------------------------- intervals

    // @block I-A0031 Insert interval
    // Copy those that end before the new one, swallow every one that overlaps it, copy the rest.
    public static int[][] insertInterval(int[][] sorted, int[] add) {
        List<int[]> out = new ArrayList<>();
        int i = 0, n = sorted.length;
        int lo = add[0], hi = add[1];
        while (i < n && sorted[i][1] < lo) out.add(sorted[i++]);
        while (i < n && Layer1.overlap(sorted[i][0], sorted[i][1], lo, hi)) { lo = Layer0.min(lo, sorted[i][0]); hi = Layer0.max(hi, sorted[i][1]); i++; }
        out.add(new int[]{lo, hi});
        while (i < n) out.add(sorted[i++]);
        return Layer3.mergeIntervals(out.toArray(new int[0][]));                // a no-op when the list was already apart
    }

    // @block I-A0033 Non-overlapping intervals removal
    // Keep the most that can stay apart (touching allowed); remove the rest.
    public static int fewestRemovals(int[][] iv) { return iv.length - Layer3.mostDisjoint(iv, true); }

    // @block I-A0034 Minimum arrows to burst balloons
    // One arrow per group that the earliest-end rule starts; touching balloons share an arrow.
    public static int fewestArrows(int[][] iv) { return Layer3.mostDisjoint(iv, false); }

    // @block I-A0117 Meeting scheduling by sorting
    // Sorted by start, a clash can only be between neighbours.
    public static boolean canAttendAll(int[][] meetings) {
        int[][] s = Layer1.sort(meetings.clone(), (x, y) -> Integer.compare(x[0], y[0]));
        return Layer0.firstIndex(1, s.length, i -> s[i][0] < s[i - 1][1]) < 0;
    }
    // The earliest slot of the given length free for both people, from their free intervals, or null.
    public static int[] firstCommonSlot(int[][] freeA, int[][] freeB, int duration) {
        int[][] a = Layer1.sort(freeA.clone(), (x, y) -> Integer.compare(x[0], y[0]));
        int[][] b = Layer1.sort(freeB.clone(), (x, y) -> Integer.compare(x[0], y[0]));
        for (int[] both : Layer3.intersectIntervals(a, b))
            if (both[1] - both[0] >= duration) return new int[]{both[0], both[0] + duration};
        return null;
    }

    // ---------------------------------------------------------------- halving searches

    // @block I-A0063 Upper bound
    // Lower bound and upper bound bracket every copy of the target: {first, last}, or {-1, -1}.
    public static int[] equalRange(int[] sorted, long target) {
        int lo = Layer3.lowerBound(sorted, target), hi = Layer3.upperBound(sorted, target);
        return lo < hi ? new int[]{lo, hi - 1} : new int[]{-1, -1};
    }

    // @block I-A0068 Minimum in rotated array
    // The test "at most the last value" is no before the turning point and yes from it on (distinct values).
    public static int rotationPoint(int[] a) {
        int last = a[a.length - 1];
        return Layer3.firstYesFast(a.length, i -> a[i] <= last);
    }
    public static int rotatedMin(int[] a) { return a[Layer4.rotationPoint(a)]; }
    // A search in the rotated row: find the turning point, then search the half that can hold the target.
    public static int searchRotated(int[] a, int target) {
        int p = Layer4.rotationPoint(a);
        int[] half = target <= a[a.length - 1] ? Arrays.copyOfRange(a, p, a.length) : Arrays.copyOfRange(a, 0, p);
        int i = Layer2.binarySearch(half, target);
        return i < 0 ? -1 : (target <= a[a.length - 1] ? p + i : i);
    }

    // @block I-A0069 Search insert position
    // Where the target is, or where it would go: the lower bound.
    public static int insertPosition(int[] sorted, int target) { return Layer3.lowerBound(sorted, target); }

    // @block I-A0071 Binary search on answer (capacity)
    // The smallest candidate in [lo, hi] that is enough; more budget never hurts, so the test flips once.
    public static long smallestEnough(long lo, long hi, LongPredicate enough) { return Layer3.firstYesIn(lo, hi, enough); }
    // The largest candidate that still passes a test that flips from yes to no.
    public static long largestStillOk(long lo, long hi, LongPredicate ok) { return Layer3.firstYesIn(lo, hi, x -> !ok.test(x)) - 1; }
    // How many pieces a row splits into when each piece may hold at most cap (greedy from the left).
    public static int piecesNeeded(int[] w, long cap) {
        int pieces = 1;
        long load = 0;
        for (int x : w) { if (x > cap) return Integer.MAX_VALUE; if (load + x > cap) { pieces++; load = 0; } load += x; }
        return pieces;
    }
    // The least capacity that splits the row into at most `parts` pieces in order.
    public static long leastCapacity(int[] w, int parts) {
        long hi = Layer1.sum(w), lo = Layer2.maxOf(w.length, i -> w[i]);
        return Layer4.smallestEnough(lo, hi, cap -> Layer4.piecesNeeded(w, cap) <= parts);
    }

    // @block I-A0078 Find K closest elements
    // Start at the insertion point and widen the window toward whichever side is closer (ties go left).
    public static List<Integer> kClosest(int[] sorted, int k, int x) {
        int right = Layer3.lowerBound(sorted, x), left = right - 1;
        for (int taken = 0; taken < k; taken++) {
            if (left < 0) right++;
            else if (right >= sorted.length) left--;
            else if (x - sorted[left] <= sorted[right] - x) left--;
            else right++;
        }
        List<Integer> out = new ArrayList<>();
        for (int i = left + 1; i < right; i++) out.add(sorted[i]);
        return out;
    }

    // ---------------------------------------------------------------- sorting put to work

    // @block I-A0090 Counting sort
    // Count each value in [lo, hi], then write the values out in order, each as often as it was counted.
    public static int[] countingSort(int[] a, int lo, int hi) {
        int[] shifted = new int[a.length];
        for (int i = 0; i < a.length; i++) shifted[i] = a[i] - lo;
        int[] count = Layer1.countValues(shifted, hi - lo);
        int[] out = new int[a.length];
        int[] at = {0};
        Layer1.scan(count.length, v -> { for (int c = 0; c < count[v]; c++) out[at[0]++] = v + lo; });
        return out;
    }

    // @block I-A0103 Kth largest via heap
    // A min-heap that never holds more than k items keeps the k largest; its top is the k-th largest.
    public static int kthLargest(int[] a, int k) {
        Layer3.BinaryHeap h = new Layer3.BinaryHeap();
        for (int x : a) { h.add(x); if (h.size > k) h.poll(); }
        return h.peek();
    }
    public static class KthLargestStream {
        public final int k;
        public final Layer3.BinaryHeap h = new Layer3.BinaryHeap();
        public KthLargestStream(int k, int[] start) { this.k = k; for (int x : start) add(x); }
        public int add(int x) { h.add(x); if (h.size > k) h.poll(); return h.peek(); }
    }

    // @block I-A0107 Count inversions with merge sort
    // The merge-sort count of layer 3, and the same merge done on positions so each item learns how many
    // smaller items jump over it from its right.
    public static long countInversions(int[] a) { return Layer3.inversions(a); }
    public static int[] smallerAfter(int[] a) {
        int n = a.length;
        int[] idx = new int[n], tmp = new int[n], count = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        for (int width = 1; width < n; width *= 2) {
            for (int lo = 0; lo + width < n; lo += 2 * width) {
                int mid = lo + width, hi = Math.min(n, lo + 2 * width), i = lo, j = mid, k = lo;
                while (i < mid || j < hi) {
                    if (j >= hi || (i < mid && a[idx[i]] <= a[idx[j]])) { count[idx[i]] += j - mid; tmp[k++] = idx[i++]; }
                    else tmp[k++] = idx[j++];
                }
                System.arraycopy(tmp, lo, idx, lo, hi - lo);
            }
        }
        return count;
    }

    // @block I-A0113 Sort characters by frequency
    // Count the letters, then order them by count, high first (ties by letter), each written count times.
    public static String byFrequency(String s) {
        int[] codes = new int[s.length()];
        for (int i = 0; i < codes.length; i++) codes[i] = s.charAt(i);
        Map<Integer, Integer> count = Layer3.frequencies(codes);
        int[][] rows = new int[count.size()][];
        int r = 0;
        for (Map.Entry<Integer, Integer> e : count.entrySet()) rows[r++] = new int[]{e.getKey(), e.getValue()};
        Layer2.sortRows(rows, (x, y) -> x[1] != y[1] ? Integer.compare(y[1], x[1]) : Integer.compare(x[0], y[0]));
        StringBuilder out = new StringBuilder();
        for (int[] row : rows) for (int c = 0; c < row[1]; c++) out.append((char) row[0]);
        return out.toString();
    }

    // @block I-A0114 Wiggle sort
    // Strict: after sorting, the larger half fills the odd places and the smaller half the even ones, each from
    // its top down, so equal middles never meet.
    public static int[] wiggleStrict(int[] values) {
        int[] s = Layer3.mergeSort(values), out = new int[s.length];
        int n = s.length, small = (n + 1) / 2 - 1, large = n - 1;
        for (int i = 0; i < n; i++) out[i] = Layer1.isEven(i) ? s[small--] : s[large--];
        return out;
    }
    // Loose (a0 <= a1 >= a2 <= ...): one pass, swapping any neighbour pair that faces the wrong way.
    public static void wiggleLoose(int[] a) {
        for (int i = 1; i < a.length; i++) if (Layer1.isOdd(i) == (a[i] < a[i - 1])) Layer1.swap(a, i, i - 1);
    }
    public static boolean isWiggle(int[] a, boolean strict) {
        return Layer0.firstIndex(1, a.length, i -> Layer1.isOdd(i) ? (strict ? a[i] <= a[i - 1] : a[i] < a[i - 1]) : (strict ? a[i] >= a[i - 1] : a[i] > a[i - 1])) < 0;
    }

    // @block I-W0034 median minimizes total distance
    // Sort, meet at the middle value, and add up the distances.
    public static long medianDistance(int[] xs) {
        int[] s = Layer3.mergeSort(xs);
        int mid = s[s.length / 2];
        return Layer2.total(s.length, i -> Math.abs(Layer0.subtract((long) s[i], (long) mid)));
    }

    // ---------------------------------------------------------------- linked lists rewired

    // @block I-A0122 Reverse list recursively
    // Reverse the rest first; the old second node is now the rest's tail, so hook the head behind it.
    public static Layer1.ListNode reverseRecursive(Layer1.ListNode head) {
        if (head == null || head.next == null) return head;
        Layer1.ListNode rest = Layer4.reverseRecursive(head.next);
        head.next.next = head;
        head.next = null;
        return rest;
    }
    public static boolean agreesWithIterative(int... values) {
        return Arrays.equals(Layer1.toArray(Layer4.reverseRecursive(Layer1.list(values))), Layer1.toArray(Layer3.reverseIter(Layer1.list(values))));
    }

    // @block I-A0123 Reverse in groups of K
    // Cut off k nodes, reverse them with the layer-3 loop, stitch them behind the previous group; a short tail stays.
    public static Layer1.ListNode reverseInGroups(Layer1.ListNode head, int k) {
        Layer1.ListNode dummy = new Layer1.ListNode(0, head), before = dummy;
        while (true) {
            Layer1.ListNode last = before;
            for (int i = 0; i < k && last != null; i++) last = last.next;
            if (last == null) break;
            Layer1.ListNode first = before.next, after = last.next;
            last.next = null;
            before.next = Layer3.reverseIter(first);
            first.next = after;
            before = first;
        }
        return dummy.next;
    }

    // @block I-A0124 Reverse between positions
    // Positions are counted from 1; the layer-3 cut-reverse-stitch does the work.
    public static Layer1.ListNode reverseSection(Layer1.ListNode head, int from, int to) {
        return from >= to ? head : Layer3.reverseBetween(head, from, to);
    }

    // @block I-A0126 Find cycle start
    // Where the walkers' second meeting happens is the loop's first node; the loop's length is one more lap.
    public static Layer1.ListNode loopStart(Layer1.ListNode head) { return Layer3.cycleEntry(head); }
    public static int loopLength(Layer1.ListNode head) {
        Layer1.ListNode start = Layer3.cycleEntry(head);
        if (start == null) return 0;
        int len = 1;
        for (Layer1.ListNode p = start.next; p != start; p = p.next) len++;
        return len;
    }

    // @block I-A0130 Merge K sorted lists
    // A heap holds the front node of every chain; the smallest is linked next and its successor takes its place.
    public static Layer1.ListNode mergeK(Layer1.ListNode[] lists) {
        PriorityQueue<Layer1.ListNode> fronts = Layer1.heap((x, y) -> Integer.compare(x.val, y.val));
        for (Layer1.ListNode l : lists) if (l != null) fronts.add(l);
        Layer1.ListNode dummy = new Layer1.ListNode(0), tail = dummy;
        while (!fronts.isEmpty()) {
            Layer1.ListNode least = fronts.poll();
            tail.next = least;
            tail = least;
            if (least.next != null) fronts.add(least.next);
        }
        return dummy.next;
    }
    // The same result by merging the chains two at a time, as a tournament.
    public static Layer1.ListNode mergeKByPairs(Layer1.ListNode[] lists) {
        if (lists.length == 0) return null;
        List<Layer1.ListNode> round = new ArrayList<>(Arrays.asList(lists));
        while (round.size() > 1) {
            List<Layer1.ListNode> next = new ArrayList<>();
            for (int i = 0; i < round.size(); i += 2) next.add(i + 1 < round.size() ? Layer3.mergeLists(round.get(i), round.get(i + 1)) : round.get(i));
            round = next;
        }
        return round.get(0);
    }

    // @block I-A0131 Sort list with merge sort
    // Cut at the node before the middle, sort both halves the same way, merge the two sorted chains.
    public static Layer1.ListNode mergeSortList(Layer1.ListNode head) {
        if (head == null || head.next == null) return head;
        Layer1.ListNode cut = Layer3.beforeMiddle(head), second = cut.next;
        cut.next = null;
        return Layer3.mergeLists(Layer4.mergeSortList(head), Layer4.mergeSortList(second));
    }

    // @block I-A0137 Reorder list
    // Find the middle, reverse the back half, then weave: one from the front, one from the reversed back.
    public static void reorder(Layer1.ListNode head) {
        if (head == null || head.next == null) return;
        Layer1.ListNode mid = Layer3.middleNode(head);
        Layer1.ListNode back = Layer3.reverseIter(mid.next);
        mid.next = null;
        for (Layer1.ListNode front = head; back != null; ) {
            Layer1.ListNode f = front.next, b = back.next;
            front.next = back;
            back.next = f;
            front = f;
            back = b;
        }
    }

    // @block I-A0139 Copy list with random pointer
    // First pass: a copy of every node, filed under the original. Second pass: wire next and random through the file.
    public static class RNode {
        public int val;
        public RNode next, random;
        public RNode(int val) { this.val = val; }
    }
    public static RNode copyRandomList(RNode head) {
        Map<RNode, RNode> copyOf = new HashMap<>();
        for (RNode p = head; p != null; p = p.next) copyOf.put(p, new RNode(p.val));
        for (RNode p = head; p != null; p = p.next) { copyOf.get(p).next = copyOf.get(p.next); copyOf.get(p).random = copyOf.get(p.random); }
        return copyOf.get(head);
    }

    // @block I-A0901 LRU cache
    // The table finds a node at once; the doubly linked list keeps nodes by last use, the oldest at the back.
    public static class LRUCache {
        public final int capacity;
        public final Map<Integer, Layer3.DNode> where = new HashMap<>();
        public final Layer3.DList order = new Layer3.DList();
        public LRUCache(int capacity) { this.capacity = capacity; }
        public int get(int key) {
            Layer3.DNode n = where.get(key);
            if (n == null) return -1;
            order.unlink(n);
            order.addFront(n);
            return n.val;
        }
        public void put(int key, int value) {
            Layer3.DNode n = where.get(key);
            if (n != null) { n.val = value; order.unlink(n); order.addFront(n); return; }
            if (where.size() == capacity) { Layer3.DNode old = order.last(); order.unlink(old); where.remove(old.key); }
            n = new Layer3.DNode(key, value);
            order.addFront(n);
            where.put(key, n);
        }
    }

    // ---------------------------------------------------------------- stacks that remember the right things

    // @block I-A0143 Max stack
    // The values sit in a doubly linked list in push order; a sorted map from value to its nodes finds the largest.
    public static class MaxStack {
        public final Layer3.DList items = new Layer3.DList();
        public final TreeMap<Integer, List<Layer3.DNode>> byValue = new TreeMap<>();
        public int pushes;
        public void push(int x) {
            Layer3.DNode n = new Layer3.DNode(pushes++, x);
            items.addBack(n);
            byValue.computeIfAbsent(x, v -> new ArrayList<>()).add(n);
        }
        public int top() { return items.last().val; }
        public int peekMax() { return byValue.lastKey(); }
        public int pop() { Layer3.DNode n = items.last(); forget(n); return n.val; }
        public int popMax() { List<Layer3.DNode> l = byValue.lastEntry().getValue(); Layer3.DNode n = l.get(l.size() - 1); forget(n); return n.val; }
        public void forget(Layer3.DNode n) {
            items.unlink(n);
            List<Layer3.DNode> l = byValue.get(n.val);
            l.remove(n);
            if (l.isEmpty()) byValue.remove(n.val);
        }
    }

    // @block I-A0145 Infix to postfix (shunting-yard)
    // Numbers go straight out; an operator first sends out every waiting operator that binds at least as tightly.
    // Brackets wait on the stack until their closer. Whole numbers and + - * / ( ) only, no unary minus.
    public static String[] toPostfix(String expr) {
        List<String> out = new ArrayList<>();
        Layer2.Stack<Character> ops = new Layer2.Stack<>();
        String prec = "+-*/";
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (Character.isDigit(c)) {
                int j = i;
                while (j < expr.length() && Character.isDigit(expr.charAt(j))) j++;
                out.add(expr.substring(i, j));
                i = j - 1;
            } else if (c == '(') ops.push(c);
            else if (c == ')') { while (ops.peek() != '(') out.add(String.valueOf(ops.pop())); ops.pop(); }
            else if (prec.indexOf(c) >= 0) {
                while (!ops.isEmpty() && ops.peek() != '(' && prec.indexOf(ops.peek()) / 2 >= prec.indexOf(c) / 2) out.add(String.valueOf(ops.pop()));
                ops.push(c);
            }
        }
        while (!ops.isEmpty()) out.add(String.valueOf(ops.pop()));
        return out.toArray(new String[0]);
    }
    public static long evaluate(String expr) { return Layer3.evalRPN(Layer4.toPostfix(expr)); }

    // @block I-A0147 Decode string
    // An opener saves the text so far and the count; a closer repeats the inner text and appends it to what was saved.
    public static String decode(String s) {
        if (!Layer3.bracketsMatch(s, "[", "]")) throw new IllegalArgumentException("unbalanced");
        Layer2.Stack<StringBuilder> texts = new Layer2.Stack<>();
        Layer2.Stack<Long> counts = new Layer2.Stack<>();
        StringBuilder cur = new StringBuilder();
        long k = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) k = Layer1.appendDigit(k, Layer0.digitValue(c), 10);
            else if (c == '[') { texts.push(cur); counts.push(k); cur = new StringBuilder(); k = 0; }
            else if (c == ']') { StringBuilder outer = texts.pop(); long times = counts.pop(); for (long t = 0; t < times; t++) outer.append(cur); cur = outer; }
            else cur.append(c);
        }
        return cur.toString();
    }

    // @block I-A0150 Next smaller element
    // The value of the next smaller item (or -1), and the stack's best-known use: each bar of a histogram spreads
    // until a lower bar on either side, which the previous and next smaller items mark.
    public static int[] nextSmallerValue(int[] a) {
        int[] at = Layer3.nextSmaller(a), out = new int[a.length];
        for (int i = 0; i < a.length; i++) out[i] = at[i] < 0 ? -1 : a[at[i]];
        return out;
    }
    public static long largestRectangle(int[] h) {
        int[] left = Layer3.previousSmaller(h), right = Layer3.nextSmaller(h);
        return Layer2.maxOf(h.length, i -> (long) h[i] * ((right[i] < 0 ? h.length : right[i]) - left[i] - 1));
    }
    // The sum of the minimums of all stretches: item i is the minimum of (i - prev) * (next - i) stretches,
    // with ties given to the leftmost copy (previous strictly smaller, next smaller or equal).
    public static long sumOfMinimums(int[] a) {
        int n = a.length;
        int[] prev = Layer3.previousWhere(n, (i, j) -> a[i] < a[j]), next = Layer3.nextWhere(n, (i, j) -> a[i] <= a[j]);
        return Layer2.total(n, i -> (long) a[i] * (i - prev[i]) * ((next[i] < 0 ? n : next[i]) - i));
    }

    // @block I-A0151 Daily temperatures
    // The next greater item, counted as a distance (0 when none comes).
    public static int[] daysUntilWarmer(int[] t) {
        int[] at = Layer3.nextGreater(t), out = new int[t.length];
        for (int i = 0; i < t.length; i++) out[i] = at[i] < 0 ? 0 : at[i] - i;
        return out;
    }

    // @block I-A0154 Stock span
    // A stack of {price, span}: today's price swallows every smaller-or-equal price on top, and their spans.
    public static class StockSpanner {
        public final Layer2.Stack<int[]> waiting = new Layer2.Stack<>();
        public int next(int price) {
            int span = 1;
            while (!waiting.isEmpty() && waiting.peek()[0] <= price) span += waiting.pop()[1];
            waiting.push(new int[]{price, span});
            return span;
        }
    }
    // Offline, the same spans are distances to the previous strictly greater price.
    public static int[] spans(int[] prices) {
        int[] back = Layer3.previousGreater(prices), out = new int[prices.length];
        for (int i = 0; i < prices.length; i++) out[i] = i - back[i];
        return out;
    }

    // @block I-A0157 132 pattern
    // From the right, the stack holds candidates for the 3; every value popped is a 2 with a larger 3 to its left
    // in the scan, so remember the largest popped. A smaller value later completes the pattern.
    public static boolean has132(int[] a) {
        Layer2.IntStack st = new Layer2.IntStack();
        long two = Long.MIN_VALUE;
        for (int i = a.length - 1; i >= 0; i--) {
            if (a[i] < two) return true;
            while (!st.isEmpty() && st.peek() < a[i]) two = Layer2.keepMax(two, st.pop());
            st.push(a[i]);
        }
        return false;
    }

    // @block I-A0158 Asteroid collision
    // Right-movers wait on the stack; a left-mover breaks smaller right-movers until it meets one its size or larger.
    public static int[] survivors(int[] rocks) {
        Layer2.IntStack st = new Layer2.IntStack();
        for (int r : rocks) {
            boolean alive = true;
            while (alive && r < 0 && !st.isEmpty() && st.peek() > 0) {
                int c = Layer0.compare(st.peek(), -r);
                if (c <= 0) st.pop();
                if (c >= 0) alive = false;
            }
            if (alive) st.push(r);
        }
        int[] out = new int[st.size];
        for (int i = out.length - 1; i >= 0; i--) out[i] = st.pop();
        return out;
    }
    // A string version on the cancel-on-the-stack block: a pair of equal neighbours vanishes.
    public static String dropEqualPairs(String s) { return Layer3.cancelPairs(s, (x, y) -> x.charValue() == y.charValue()); }

    // @block I-A0480 Minimum insertions to balance
    // One pass: count openers still waiting; a closer with none waiting needs one inserted. Leftovers need closers.
    public static int fewestToBalance(String s) {
        if (Layer3.bracketsMatch(s, "(", ")")) return 0;
        int open = 0, added = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') open++;
            else if (c == ')') { if (open > 0) open--; else added++; }
        }
        return added + open;
    }

    // ---------------------------------------------------------------- queues and the breadth-first walk

    // @block I-A0161 BFS queue template
    // Take the front of the queue, put each unmarked neighbour at the back and mark it. dist[v] = -1 if unreached.
    public static int[] bfsDistances(List<List<Integer>> adj, int... starts) {
        int[] dist = Layer0.row(adj.size(), -1);
        Layer2.IntQueue q = new Layer2.IntQueue();
        for (int s : starts) if (dist[s] < 0) { dist[s] = 0; q.offer(s); }
        while (!q.isEmpty()) {
            int v = q.poll();
            for (int w : adj.get(v)) if (dist[w] < 0) { dist[w] = dist[v] + 1; q.offer(w); }
        }
        return dist;
    }
    // The same walk on a grid of cells, from several sources at once; open(r, c) says whether a cell may be entered.
    public static int[][] gridDistances(int rows, int cols, BiPredicate<Integer, Integer> open, int[][] sources) {
        int[][] dist = Layer1.grid(rows, cols, -1);
        Layer2.IntQueue q = new Layer2.IntQueue();
        for (int[] s : sources) if (dist[s[0]][s[1]] < 0) { dist[s[0]][s[1]] = 0; q.offer(Layer1.cell(s[0], s[1], cols)); }
        while (!q.isEmpty()) {
            int k = q.poll(), r = Layer1.rowOf(k, cols), c = Layer1.colOf(k, cols);
            for (int[] d : Layer1.steps4()) {
                int nr = r + d[0], nc = c + d[1];
                if (Layer1.inside(nr, nc, rows, cols) && dist[nr][nc] < 0 && open.test(nr, nc)) { dist[nr][nc] = dist[r][c] + 1; q.offer(Layer1.cell(nr, nc, cols)); }
            }
        }
        return dist;
    }

    // @block I-A0174 Design snake game
    // The body is a deque of cells with the head at the front; a table of occupied cells answers a bite at once.
    public static class SnakeGame {
        public final int width, height;
        public final int[][] food;
        public final Layer3.Deque body = new Layer3.Deque();
        public final Set<Integer> occupied = new HashSet<>();
        public int eaten;
        public SnakeGame(int width, int height, int[][] food) {
            this.width = width; this.height = height; this.food = food;
            body.addFront(0);
            occupied.add(0);
        }
        // dir is one of U, D, L, R; returns the score, or -1 once the game is over.
        public int move(char dir) {
            int head = body.peekFront(), r = Layer1.rowOf(head, width) + (dir == 'D' ? 1 : dir == 'U' ? -1 : 0);
            int c = Layer1.colOf(head, width) + (dir == 'R' ? 1 : dir == 'L' ? -1 : 0);
            if (!Layer1.inside(r, c, height, width)) return -1;
            int next = Layer1.cell(r, c, width);
            boolean eats = eaten < food.length && food[eaten][0] == r && food[eaten][1] == c;
            if (!eats) occupied.remove(body.pollBack());                      // the tail moves out of the way first
            if (occupied.contains(next)) return -1;
            body.addFront(next);
            occupied.add(next);
            if (eats) eaten++;
            return eaten;
        }
    }

    // ---------------------------------------------------------------- trees read level by level

    // @block I-A0185 Zigzag level order
    // The layer-3 levels, with every second level read from the right.
    public static List<List<Integer>> zigzagLevels(Layer2.TreeNode root) {
        List<List<Integer>> out = Layer3.levelValues(root);
        for (int d = 1; d < out.size(); d += 2) Collections.reverse(out.get(d));
        return out;
    }

    // @block I-A0190 Right side view
    // The last node of every level.
    public static List<Integer> rightView(Layer2.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        for (List<Layer2.TreeNode> level : Layer3.levels(root)) out.add(level.get(level.size() - 1).val);
        return out;
    }

    // @block I-A0188 Vertical order traversal
    // Give each node a column and a row on the walk, then sort by column, row, value and cut at each new column.
    public static List<List<Integer>> verticalOrder(Layer2.TreeNode root) {
        List<int[]> spots = new ArrayList<>();                                   // {column, row, value}
        Map<Layer2.TreeNode, int[]> place = new HashMap<>();
        if (root != null) place.put(root, new int[]{0, 0});
        List<List<Layer2.TreeNode>> levels = Layer3.levels(root);
        for (List<Layer2.TreeNode> level : levels)
            for (Layer2.TreeNode t : level) {
                int[] p = place.get(t);
                spots.add(new int[]{p[0], p[1], t.val});
                if (t.left != null) place.put(t.left, new int[]{p[0] - 1, p[1] + 1});
                if (t.right != null) place.put(t.right, new int[]{p[0] + 1, p[1] + 1});
            }
        Layer1.sort(spots, Layer2.byColumns(0, 1, 2));
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < spots.size(); i++) {
            if (i == 0 || spots.get(i)[0] != spots.get(i - 1)[0]) out.add(new ArrayList<>());
            out.get(out.size() - 1).add(spots.get(i)[2]);
        }
        return out;
    }

    // @block I-A0192 Minimum depth
    // Level by level, the first level that holds a leaf.
    public static int minDepthByLevels(Layer2.TreeNode root) {
        List<List<Layer2.TreeNode>> levels = Layer3.levels(root);
        for (int d = 0; d < levels.size(); d++) for (Layer2.TreeNode t : levels.get(d)) if (t.left == null && t.right == null) return d + 1;
        return 0;
    }

    // ---------------------------------------------------------------- trees walked without help

    // @block I-A0186 Morris traversal
    // Before going left, aim the rightmost node of the left part back at the current node; the second arrival
    // there means the left part is done, so undo the link, visit, and go right.
    public static List<Integer> morrisInorder(Layer2.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Layer2.TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) { out.add(cur.val); cur = cur.right; continue; }
            Layer2.TreeNode pre = cur.left;
            while (pre.right != null && pre.right != cur) pre = pre.right;
            if (pre.right == null) { pre.right = cur; cur = cur.left; }
            else { pre.right = null; out.add(cur.val); cur = cur.right; }
        }
        return out;
    }

    // @block I-A0187 Iterative traversal with stack
    // The path is kept in your own stack: go left pushing, pop to visit, turn right.
    public static List<Integer> inorderIterative(Layer2.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Layer2.Stack<Layer2.TreeNode> st = new Layer2.Stack<>();
        for (Layer2.TreeNode p = root; p != null || !st.isEmpty(); ) {
            if (p != null) { st.push(p); p = p.left; } else { p = st.pop(); out.add(p.val); p = p.right; }
        }
        return out;
    }
    public static List<Integer> preorderIterative(Layer2.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Layer2.Stack<Layer2.TreeNode> st = new Layer2.Stack<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) { Layer2.TreeNode t = st.pop(); out.add(t.val); if (t.right != null) st.push(t.right); if (t.left != null) st.push(t.left); }
        return out;
    }
    // Postorder is node-right-left reversed.
    public static List<Integer> postorderIterative(Layer2.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Layer2.Stack<Layer2.TreeNode> st = new Layer2.Stack<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) { Layer2.TreeNode t = st.pop(); out.add(t.val); if (t.left != null) st.push(t.left); if (t.right != null) st.push(t.right); }
        Collections.reverse(out);
        return out;
    }

    // @block I-A0189 Boundary traversal
    // The root, the left edge going down (leaves left out), every leaf left to right, the right edge coming up.
    public static List<Integer> boundary(Layer2.TreeNode root) {
        List<Integer> out = new ArrayList<>();
        if (root == null) return out;
        out.add(root.val);
        for (Layer2.TreeNode t = root.left; t != null; t = t.left != null ? t.left : t.right) if (t.left != null || t.right != null) out.add(t.val);
        if (root.left != null || root.right != null)
            Layer3.preorderVisit(root, t -> { if (t.left == null && t.right == null) out.add(t.val); });
        List<Integer> right = new ArrayList<>();
        for (Layer2.TreeNode t = root.right; t != null; t = t.right != null ? t.right : t.left) if (t.left != null || t.right != null) right.add(t.val);
        Collections.reverse(right);
        out.addAll(right);
        return out;
    }

    // @block I-A0193 Diameter of tree
    // At each node, the deepest path down the left plus the deepest down the right; keep the largest, in edges.
    public static int diameter(Layer2.TreeNode root) {
        int[] best = {0};
        Layer3.postorder(root, 0, (t, l, r) -> { best[0] = (int) Layer2.keepMax(best[0], l + r); return 1 + (int) Layer2.keepMax(l, r); });
        return best[0];
    }
    public static boolean depthAgrees(Layer2.TreeNode root) { return Layer3.postorder(root, 0, (t, l, r) -> 1 + Math.max(l, r)) == Layer3.maxDepth(root); }

    // @block I-A0195 Symmetric tree
    // A tree is its own mirror when its two sides mirror each other.
    public static boolean isSymmetric(Layer2.TreeNode root) { return root == null || Layer3.mirrorTrees(root.left, root.right); }

    // @block I-A0197 Subtree of another tree
    // At every node of the big tree, ask the same-tree question.
    public static boolean hasSubtree(Layer2.TreeNode big, Layer2.TreeNode small) {
        boolean[] found = {small == null};
        Layer3.preorderVisit(big, t -> { if (!found[0] && Layer3.sameTree(t, small)) found[0] = true; });
        return found[0];
    }

    // @block I-A0198 Path sum
    // Carry the sum of the path so far down the tree and test it at each leaf.
    public static boolean hasPathSum(Layer2.TreeNode t, long target) {
        if (t == null) return false;
        long left = Layer0.subtract(target, (long) t.val);
        if (t.left == null && t.right == null) return left == 0;
        return Layer4.hasPathSum(t.left, left) || Layer4.hasPathSum(t.right, left);
    }
    public static void pathsFrom(Layer2.TreeNode t, long left, List<Integer> path, List<List<Integer>> out) {
        if (t == null) return;
        path.add(t.val);
        left -= t.val;
        if (t.left == null && t.right == null && left == 0) out.add(new ArrayList<>(path));
        Layer4.pathsFrom(t.left, left, path, out);
        Layer4.pathsFrom(t.right, left, path, out);
        path.remove(path.size() - 1);
    }
    public static List<List<Integer>> pathsWithSum(Layer2.TreeNode root, long target) {
        List<List<Integer>> out = new ArrayList<>();
        Layer4.pathsFrom(root, target, new ArrayList<>(), out);
        return out;
    }
    // Every path summed with the layer-1 accumulator, as a check on the carried sum.
    public static long pathTotal(List<Integer> path) {
        int[] a = new int[path.size()];
        for (int i = 0; i < a.length; i++) a[i] = path.get(i);
        return Layer1.sum(a);
    }

    // @block I-A0227 Count good nodes
    // Carry the largest value on the path above; a node at least that large is good.
    public static int goodNodesFrom(Layer2.TreeNode t, long bestAbove) {
        if (t == null) return 0;
        long best = Layer2.keepMax(bestAbove, t.val);
        return (t.val >= bestAbove ? 1 : 0) + Layer4.goodNodesFrom(t.left, best) + Layer4.goodNodesFrom(t.right, best);
    }
    public static int goodNodes(Layer2.TreeNode root) { return Layer4.goodNodesFrom(root, Long.MIN_VALUE); }

    // @block I-A0221 LCA by recursion
    // Ask both children; if each side holds one target, this node is the lowest common ancestor. Values are distinct.
    public static Layer2.TreeNode lca(Layer2.TreeNode root, int p, int q) {
        return Layer3.postorder(root, (Layer2.TreeNode) null, (t, l, r) -> t.val == p || t.val == q ? t : l != null && r != null ? t : l != null ? l : r);
    }

    // @block I-A0230 Distribute coins in tree
    // Each subtree passes up its extra coins (negative if short); every coin crossing an edge is one move.
    public static long coinMoves(Layer2.TreeNode root) {
        long[] moves = {0};
        Layer3.postorder(root, 0L, (t, l, r) -> { moves[0] += Math.abs(l) + Math.abs(r); return t.val + l + r - 1; });
        return moves[0];
    }

    // ---------------------------------------------------------------- search trees used, not just built

    // @block I-A0203 Validate BST
    // Every node must lie inside the open range its ancestors allow.
    public static boolean inRange(Layer2.TreeNode t, long lo, long hi) {
        if (t == null) return true;
        return t.val > lo && t.val < hi && Layer4.inRange(t.left, lo, t.val) && Layer4.inRange(t.right, t.val, hi);
    }
    public static boolean validBST(Layer2.TreeNode root) { return Layer4.inRange(root, Long.MIN_VALUE, Long.MAX_VALUE); }
    public static boolean boundsAgreeWithInorder(Layer2.TreeNode root) { return Layer4.validBST(root) == Layer3.isBST(root); }

    // @block I-A0204 Kth smallest in BST
    // The in-order walk meets keys in sorted order; stop counting at the k-th.
    public static int kthSmallest(Layer2.TreeNode root, int k) {
        int[] seen = {0}, found = {Integer.MIN_VALUE};
        Layer3.inorderVisit(root, t -> { if (++seen[0] == k) found[0] = t.val; });
        return found[0];
    }

    // @block I-A0205 LCA in BST
    // Walk down; the first node whose value lies between the two targets is where their paths part.
    public static Layer2.TreeNode bstLCA(Layer2.TreeNode root, int p, int q) {
        Layer2.TreeNode t = root;
        while (t != null) {
            if (p < t.val && q < t.val) t = t.left;
            else if (p > t.val && q > t.val) t = t.right;
            else return t;
        }
        return null;
    }

    // @block I-A0206 Inorder successor
    // Going left past a node makes it the best candidate so far; going right does not.
    public static Layer2.TreeNode successor(Layer2.TreeNode root, int key) {
        Layer2.TreeNode best = null;
        for (Layer2.TreeNode t = root; t != null; ) if (key < t.val) { best = t; t = t.left; } else t = t.right;
        return best;
    }
    public static Layer2.TreeNode predecessor(Layer2.TreeNode root, int key) {
        Layer2.TreeNode best = null;
        for (Layer2.TreeNode t = root; t != null; ) if (key > t.val) { best = t; t = t.right; } else t = t.left;
        return best;
    }

    // @block I-A0207 Sorted array to balanced BST
    // The middle item is the root; each half becomes a subtree the same way.
    public static Layer2.TreeNode balancedFrom(int[] s, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) >>> 1;
        return new Layer2.TreeNode(s[mid], Layer4.balancedFrom(s, lo, mid - 1), Layer4.balancedFrom(s, mid + 1, hi));
    }
    public static Layer2.TreeNode balancedBST(int[] sorted) { return Layer4.balancedFrom(sorted, 0, sorted.length - 1); }

    // @block I-A0208 Build from preorder and inorder
    // The next preorder value is the root; its place in the inorder list splits the two sides.
    public static Layer2.TreeNode fromPreIn(int[] pre, int[] in) {
        Map<Integer, Integer> at = new HashMap<>();
        for (int i = 0; i < in.length; i++) at.put(in[i], i);
        int[] next = {0};
        Step3<Integer, Integer, Object, Layer2.TreeNode>[] build = new Step3[1];
        build[0] = (lo, hi, unused) -> {
            if (lo > hi) return null;
            Layer2.TreeNode t = new Layer2.TreeNode(pre[next[0]++]);
            int m = at.get(t.val);
            t.left = build[0].apply(lo, m - 1, null);
            t.right = build[0].apply(m + 1, hi, null);
            return t;
        };
        return build[0].apply(0, in.length - 1, null);
    }

    // @block I-A0209 Build from inorder and postorder
    // Read postorder from the back: the root, then the right side, then the left.
    public static Layer2.TreeNode fromInPost(int[] in, int[] post) {
        Map<Integer, Integer> at = new HashMap<>();
        for (int i = 0; i < in.length; i++) at.put(in[i], i);
        int[] next = {post.length - 1};
        Step3<Integer, Integer, Object, Layer2.TreeNode>[] build = new Step3[1];
        build[0] = (lo, hi, unused) -> {
            if (lo > hi) return null;
            Layer2.TreeNode t = new Layer2.TreeNode(post[next[0]--]);
            int m = at.get(t.val);
            t.right = build[0].apply(m + 1, hi, null);
            t.left = build[0].apply(lo, m - 1, null);
            return t;
        };
        return build[0].apply(0, in.length - 1, null);
    }

    // @block I-A0210 Build BST from preorder
    // One pass over the preorder list, passing down the bound each subtree's values must stay under.
    public static Layer2.TreeNode bstFromPreorder(int[] pre) {
        int[] next = {0};
        Step3<Long, Long, Object, Layer2.TreeNode>[] build = new Step3[1];
        build[0] = (lo, hi, unused) -> {
            if (next[0] == pre.length || pre[next[0]] < lo || pre[next[0]] > hi) return null;
            Layer2.TreeNode t = new Layer2.TreeNode(pre[next[0]++]);
            t.left = build[0].apply(lo, (long) t.val - 1, null);
            t.right = build[0].apply((long) t.val + 1, hi, null);
            return t;
        };
        return build[0].apply(Long.MIN_VALUE, Long.MAX_VALUE, null);
    }
    public static Layer2.TreeNode bstByInserts(int[] pre) { Layer2.TreeNode t = null; for (int x : pre) t = Layer3.bstInsert(t, x); return t; }

    // @block I-A0211 Serialize and deserialize tree
    // Preorder with "#" for every missing child, read back in the same order.
    public static String serialize(Layer2.TreeNode root) {
        StringBuilder sb = new StringBuilder();
        Step3<Layer2.TreeNode, Object, Object, Object>[] write = new Step3[1];
        write[0] = (t, a, b) -> {
            if (sb.length() > 0) sb.append(',');
            if (t == null) { sb.append('#'); return null; }
            sb.append(t.val);
            write[0].apply(t.left, null, null);
            write[0].apply(t.right, null, null);
            return null;
        };
        write[0].apply(root, null, null);
        return sb.toString();
    }
    public static Layer2.TreeNode deserialize(String s) {
        String[] parts = s.split(",");
        int[] next = {0};
        Step3<Object, Object, Object, Layer2.TreeNode>[] read = new Step3[1];
        read[0] = (a, b, c) -> {
            String p = parts[next[0]++];
            if (p.equals("#")) return null;
            Layer2.TreeNode t = new Layer2.TreeNode(Integer.parseInt(p));
            t.left = read[0].apply(null, null, null);
            t.right = read[0].apply(null, null, null);
            return t;
        };
        return read[0].apply(null, null, null);
    }
    public static boolean preorderOfSerialized(Layer2.TreeNode root) {
        List<Integer> vals = new ArrayList<>();
        for (String p : Layer4.serialize(root).split(",")) if (!p.equals("#")) vals.add(Integer.parseInt(p));
        return vals.equals(Layer3.preorderValues(root));
    }

    // @block I-A0215 Range sum of BST
    // A node below the range rules out its left side; above the range, its right side.
    public static long rangeSumBST(Layer2.TreeNode t, int lo, int hi) {
        if (t == null) return 0;
        if (t.val < lo) return Layer4.rangeSumBST(t.right, lo, hi);
        if (t.val > hi) return Layer4.rangeSumBST(t.left, lo, hi);
        return t.val + Layer4.rangeSumBST(t.left, lo, hi) + Layer4.rangeSumBST(t.right, lo, hi);
    }

    // @block I-A0216 Trim BST
    // A node outside the range is replaced by its trimmed child on the side toward the range.
    public static Layer2.TreeNode trimBST(Layer2.TreeNode t, int lo, int hi) {
        if (t == null) return null;
        if (t.val < lo) return Layer4.trimBST(t.right, lo, hi);
        if (t.val > hi) return Layer4.trimBST(t.left, lo, hi);
        t.left = Layer4.trimBST(t.left, lo, hi);
        t.right = Layer4.trimBST(t.right, lo, hi);
        return t;
    }

    // @block I-A0218 Closest value in BST
    // Walk toward the target, remembering the closest value passed (ties keep the smaller).
    public static int closestValue(Layer2.TreeNode root, double target) {
        int best = root.val;
        for (Layer2.TreeNode t = root; t != null; t = target < t.val ? t.left : t.right) {
            double d = Math.abs(t.val - target), bd = Math.abs(best - target);
            if (d < bd || (d == bd && t.val < best)) best = t.val;
        }
        return best;
    }

    // @block I-A0219 Flatten tree to list
    // Hook each node's left part between it and its old right part, so the right links follow preorder.
    public static void flatten(Layer2.TreeNode root) {
        for (Layer2.TreeNode t = root; t != null; t = t.right) {
            if (t.left == null) continue;
            Layer2.TreeNode last = t.left;
            while (last.right != null) last = last.right;
            last.right = t.right;
            t.right = t.left;
            t.left = null;
        }
    }
    public static List<Integer> rightChain(Layer2.TreeNode t) { List<Integer> out = new ArrayList<>(); for (; t != null; t = t.right) out.add(t.val); return out; }

    // @block I-A0220 Convert BST to greater tree
    // Walk from the largest key down with a running total, writing the total into each node.
    public static void greaterTree(Layer2.TreeNode root) {
        List<Layer2.TreeNode> order = new ArrayList<>();
        Layer3.inorderVisit(root, order::add);
        long total = 0;
        for (int i = order.size() - 1; i >= 0; i--) { total += order.get(i).val; order.get(i).val = (int) total; }
    }

    // ---------------------------------------------------------------- answers for every node of a tree

    // @block I-A0231 Subtree sums with rerooting
    // Sum of distances from every node: one pass from the leaves gathers subtree sizes and the root's total;
    // moving the root across an edge to child c brings size(c) nodes one closer and the rest one farther.
    public static long[] sumOfDistances(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] order = new int[n], parent = Layer0.row(n, -1), size = Layer0.row(n, 1);
        boolean[] seen = new boolean[n];
        int k = 0;
        order[k++] = 0;
        seen[0] = true;
        for (int i = 0; i < k; i++) for (int w : adj.get(order[i])) if (!seen[w]) { seen[w] = true; parent[w] = order[i]; order[k++] = w; }
        long[] down = new long[n], all = new long[n];
        for (int i = n - 1; i > 0; i--) { int v = order[i], p = parent[v]; size[p] += size[v]; down[p] += down[v] + size[v]; }
        all[0] = down[0];
        for (int i = 1; i < n; i++) { int v = order[i]; all[v] = all[parent[v]] - size[v] + (n - size[v]); }
        return all;
    }
    // The same pattern on a binary tree, using the layer-3 walks: subtree sums gathered by postorder.
    public static Map<Layer2.TreeNode, Long> subtreeSums(Layer2.TreeNode root) {
        Map<Layer2.TreeNode, Long> sum = new HashMap<>();
        Layer3.postorder(root, 0L, (t, l, r) -> { long s = t.val + l + r; sum.put(t, s); return s; });
        int[] seen = {0};
        Layer3.preorderVisit(root, t -> seen[0]++);
        return seen[0] == sum.size() ? sum : null;
    }

    // @block I-A0236 Tree isomorphism hashing
    // A code for every subtree built from its children's codes; equal codes mean equal subtrees. With sorted
    // children the code ignores left and right, which tests shape up to swapping.
    public static String shapeCode(Layer2.TreeNode t, boolean unordered, Map<String, Integer> seen) {
        return Layer3.postorder(t, "()", (node, l, r) -> {
            String a = l, b = r;
            if (unordered && a.compareTo(b) > 0) { String keep = a; a = b; b = keep; }
            String code = "(" + node.val + a + b + ")";
            if (seen != null) seen.merge(code, 1, Integer::sum);
            return code;
        });
    }
    public static boolean sameUpToSwaps(Layer2.TreeNode a, Layer2.TreeNode b) { return Layer4.shapeCode(a, true, null).equals(Layer4.shapeCode(b, true, null)); }
    // How many different subtrees appear at least twice.
    public static int repeatedSubtrees(Layer2.TreeNode root) {
        Map<String, Integer> seen = new HashMap<>();
        Layer4.shapeCode(root, false, seen);
        return (int) seen.values().stream().filter(c -> c > 1).count();
    }
    // A number for a code, by the layer-1 polynomial hash, for when codes grow long.
    public static long codeHash(String code) { long[] h = Layer1.prefixHashes(code); return h[h.length - 1]; }

    // @block I-A0237 Euler tour flattening
    // Number nodes in the order the walk enters them; the subtree of v is the stretch tin[v] .. tout[v].
    public static int[][] eulerTour(List<List<Integer>> adj, int root) {
        int n = adj.size();
        int[] tin = new int[n], tout = new int[n];
        int[] clock = {0};
        Step3<Integer, Integer, Object, Object>[] go = new Step3[1];
        go[0] = (v, parent, unused) -> {
            tin[v] = clock[0]++;
            for (int w : adj.get(v)) if (w != parent) go[0].apply(w, v, null);
            tout[v] = clock[0] - 1;
            return null;
        };
        go[0].apply(root, -1, null);
        return new int[][]{tin, tout};
    }
    // On a binary tree the entry order is the preorder.
    public static boolean tourIsPreorder(Layer2.TreeNode root) {
        List<Integer> pre = Layer3.preorderValues(root);
        return pre.size() == Layer2.treeSize(root);
    }

    // ---------------------------------------------------------------- trees that keep themselves balanced

    // @block I-A0241 AVL rotations
    // The layer-3 insert, then on the way back up compare the two sides' heights; a gap of two is mended by one
    // or two rotations. Heights are kept in a side map so the plain tree node stays as it is.
    public static int avlHeight(Map<Layer2.TreeNode, Integer> h, Layer2.TreeNode t) { return t == null ? 0 : h.get(t); }
    public static Layer2.TreeNode avlFix(Map<Layer2.TreeNode, Integer> h, Layer2.TreeNode t) {
        h.put(t, 1 + Math.max(Layer4.avlHeight(h, t.left), Layer4.avlHeight(h, t.right)));
        return t;
    }
    public static Layer2.TreeNode rotateRightAt(Map<Layer2.TreeNode, Integer> h, Layer2.TreeNode t) {
        Layer2.TreeNode l = t.left;
        t.left = l.right;
        l.right = Layer4.avlFix(h, t);
        return Layer4.avlFix(h, l);
    }
    public static Layer2.TreeNode rotateLeftAt(Map<Layer2.TreeNode, Integer> h, Layer2.TreeNode t) {
        Layer2.TreeNode r = t.right;
        t.right = r.left;
        r.left = Layer4.avlFix(h, t);
        return Layer4.avlFix(h, r);
    }
    public static Layer2.TreeNode avlInsert(Map<Layer2.TreeNode, Integer> h, Layer2.TreeNode t, int key) {
        if (t == null) { Layer2.TreeNode leaf = Layer3.bstInsert(null, key); h.put(leaf, 1); return leaf; }
        if (key < t.val) t.left = Layer4.avlInsert(h, t.left, key);
        else if (key > t.val) t.right = Layer4.avlInsert(h, t.right, key);
        else return t;
        Layer4.avlFix(h, t);
        int lean = Layer4.avlHeight(h, t.left) - Layer4.avlHeight(h, t.right);
        if (lean > 1) { if (key > t.left.val) t.left = Layer4.rotateLeftAt(h, t.left); return Layer4.rotateRightAt(h, t); }
        if (lean < -1) { if (key < t.right.val) t.right = Layer4.rotateRightAt(h, t.right); return Layer4.rotateLeftAt(h, t); }
        return t;
    }
    public static Layer2.TreeNode avlOf(int... keys) {
        Map<Layer2.TreeNode, Integer> h = new HashMap<>();
        Layer2.TreeNode t = null;
        for (int k : keys) t = Layer4.avlInsert(h, t, k);
        return t;
    }

    // @block I-A0243 Treap
    // Keys in search-tree order, random priorities in heap order (smaller priority nearer the root).
    // A new key goes in as a leaf and rotates up while its priority beats its parent's.
    public static class Treap {
        public static class Node { public final int key; public final int priority; public Node left, right; public Node(int k, int p) { key = k; priority = p; } }
        public Node root;
        public final Random dice;
        public int size;
        public Treap(long seed) { dice = new Random(seed); }
        public Node insert(Node t, int key, int priority) {
            if (t == null) { size++; return new Node(key, priority); }
            if (key == t.key) return t;
            if (key < t.key) {
                t.left = insert(t.left, key, priority);
                if (t.left.priority < t.priority) { Node l = t.left; t.left = l.right; l.right = t; return l; }
            } else {
                t.right = insert(t.right, key, priority);
                if (t.right.priority < t.priority) { Node r = t.right; t.right = r.left; r.left = t; return r; }
            }
            return t;
        }
        public void add(int key) { root = insert(root, key, dice.nextInt(1 << 30)); }
        public boolean contains(int key) { for (Node t = root; t != null; t = key < t.key ? t.left : t.right) if (t.key == key) return true; return false; }
        public int height(Node t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }
    }
    // The heap rule checked by the layer-3 binary heap: popping all priorities comes out in order with the root's first.
    public static boolean treapHeapOrdered(Treap.Node t) {
        if (t == null) return true;
        for (Treap.Node c : new Treap.Node[]{t.left, t.right}) if (c != null && c.priority < t.priority) return false;
        return Layer4.treapHeapOrdered(t.left) && Layer4.treapHeapOrdered(t.right);
    }
    public static int smallestPriority(Treap.Node root) {
        Layer3.BinaryHeap heap = new Layer3.BinaryHeap();
        Layer2.Stack<Treap.Node> st = new Layer2.Stack<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) { Treap.Node t = st.pop(); heap.add(t.priority); if (t.left != null) st.push(t.left); if (t.right != null) st.push(t.right); }
        return heap.isEmpty() ? -1 : heap.peek();
    }

    // @block I-A0255 Persistent segment tree
    // Counts of values, kept per version: version r holds the first r items. A new version copies only the
    // nodes on one root-to-leaf path. The k-th smallest of a[l..r] walks versions r+1 and l side by side.
    public static class PersistentCounts {
        public final int[] left, right, count;
        public int used = 1;                                                  // node 0 is the empty tree
        public final int[] roots;
        public final int[] values;                                            // sorted distinct values
        public PersistentCounts(int[] a) {
            values = Arrays.stream(a).distinct().sorted().toArray();
            int room = 2 + a.length * 20;
            left = new int[room]; right = new int[room]; count = new int[room];
            roots = new int[a.length + 1];
            for (int i = 0; i < a.length; i++) roots[i + 1] = add(roots[i], 0, values.length - 1, Arrays.binarySearch(values, a[i]));
        }
        public int add(int old, int lo, int hi, int pos) {
            int k = used++;
            left[k] = left[old]; right[k] = right[old]; count[k] = count[old] + 1;
            if (lo < hi) {
                int mid = (lo + hi) / 2;
                if (pos <= mid) left[k] = add(left[old], lo, mid, pos); else right[k] = add(right[old], mid + 1, hi, pos);
            }
            return k;
        }
        // k counts from 1.
        public int kthSmallest(int from, int to, int k) {
            int a = roots[to + 1], b = roots[from], lo = 0, hi = values.length - 1;
            while (lo < hi) {
                int mid = (lo + hi) / 2, inLeft = count[left[a]] - count[left[b]];
                if (k <= inLeft) { a = left[a]; b = left[b]; hi = mid; } else { k -= inLeft; a = right[a]; b = right[b]; lo = mid + 1; }
            }
            return values[lo];
        }
        public int countInVersion(int version) { return count[roots[version]]; }
    }
    // The same answer from a plain layer-3 segment tree of counts, rebuilt for the one range.
    public static int kthByPlainTree(int[] a, int from, int to, int k) {
        int[] vals = Arrays.stream(a).distinct().sorted().toArray();
        long[] counts = new long[vals.length];
        for (int i = from; i <= to; i++) counts[Arrays.binarySearch(vals, a[i])]++;
        Layer3.SegmentTree t = Layer3.sumTree(counts);
        int pos = (int) Layer3.firstYesIn(0, vals.length - 1, p -> t.query(0, (int) p) >= k);
        return vals[pos];
    }

    // @block I-A0900 Cartesian tree
    // Every item's parent is the smaller of its nearest larger items on the left and right; the largest is the root.
    public static Layer2.TreeNode cartesianTree(int[] a) {
        int n = a.length;
        if (n == 0) return null;
        int[] before = Layer3.previousGreater(a), after = Layer3.nextGreater(a);
        Layer2.TreeNode[] node = new Layer2.TreeNode[n];
        for (int i = 0; i < n; i++) node[i] = new Layer2.TreeNode(a[i]);
        Layer2.TreeNode root = null;
        for (int i = 0; i < n; i++) {
            int l = before[i], r = after[i];
            int p = l < 0 ? r : r < 0 ? l : a[l] < a[r] ? l : r;
            if (p < 0) root = node[i];
            else if (p < i) node[p].right = node[i];
            else node[p].left = node[i];
        }
        return root;
    }

    // ---------------------------------------------------------------- graphs walked and measured

    // @block I-A0261 DFS recursive
    // Mark, then visit each unmarked neighbour the same way; the order of first visits is returned.
    public static void dfsFrom(List<List<Integer>> adj, int v, boolean[] seen, List<Integer> order) {
        seen[v] = true;
        order.add(v);
        for (int w : adj.get(v)) if (!seen[w]) Layer4.dfsFrom(adj, w, seen, order);
    }
    public static List<Integer> dfsOrder(List<List<Integer>> adj, int start) {
        List<Integer> order = new ArrayList<>();
        Layer4.dfsFrom(adj, start, new boolean[adj.size()], order);
        return order;
    }
    public static int components(List<List<Integer>> adj) {
        boolean[] seen = new boolean[adj.size()];
        int count = 0;
        for (int v = 0; v < adj.size(); v++) if (!seen[v]) { count++; Layer4.dfsFrom(adj, v, seen, new ArrayList<>()); }
        return count;
    }
    // Islands: land cells joined up, down, left and right, counted by sinking each one found.
    public static void sink(char[][] g, int r, int c) {
        if (!Layer1.inside(r, c, g.length, g[0].length) || g[r][c] != '1') return;
        g[r][c] = '0';
        for (int[] d : Layer1.steps4()) Layer4.sink(g, r + d[0], c + d[1]);
    }
    public static int islands(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        int count = 0;
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[r].length; c++) if (g[r][c] == '1') { count++; Layer4.sink(g, r, c); }
        return count;
    }

    // @block I-A0285 Floyd-Warshall
    // Allow each node in turn as a middle stop and improve every pair through it. Edges are {from, to, weight}.
    public static long[][] allPairs(int n, int[][] edges, boolean directed) {
        long inf = Layer3.unreachable();
        long[][] d = new long[n][n];
        for (int i = 0; i < n; i++) { Arrays.fill(d[i], inf); d[i][i] = 0; }
        for (int[] e : edges) { d[e[0]][e[1]] = Layer2.keepMin(d[e[0]][e[1]], e[2]); if (!directed) d[e[1]][e[0]] = Layer2.keepMin(d[e[1]][e[0]], e[2]); }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++) if (d[i][k] < inf)
                for (int j = 0; j < n; j++) if (d[k][j] < inf) d[i][j] = Layer2.keepMin(d[i][j], d[i][k] + d[k][j]);
        return d;
    }

    // @block I-A0291 Cheapest flights within K stops
    // At most k stops is at most k + 1 flights, which is k + 1 rounds of Bellman-Ford from the previous round only.
    public static long cheapestWithStops(int n, int[][] flights, int from, int to, int k) {
        long d = Layer3.bellmanFord(n, flights, from, k + 1)[to];
        return d >= Layer3.unreachable() ? -1 : d;
    }

    // @block I-A0324 Prim MST
    // Grow one tree from node 0, always taking the cheapest edge that leaves it. The heap holds (cost, node) packed
    // into one int, so costs must stay small enough: cost * n + node below 2^31. Returns -1 if not connected.
    public static long prim(int n, int[][] edges) {
        List<List<int[]>> adj = Layer3.weightedAdjacency(n, edges, false);
        boolean[] in = new boolean[n];
        Layer3.BinaryHeap heap = new Layer3.BinaryHeap();
        heap.add(0);
        long total = 0;
        int taken = 0;
        while (!heap.isEmpty()) {
            int top = heap.poll(), cost = top / n, v = top % n;
            if (in[v]) continue;
            in[v] = true;
            taken++;
            total += cost;
            for (int[] e : adj.get(v)) if (!in[e[0]]) heap.add(e[1] * n + e[0]);
        }
        return taken == n ? total : -1;
    }

    // @block I-A0332 Critical and pseudo-critical MST edges
    // An edge is critical if leaving it out makes the cheapest tree dearer (or impossible); otherwise it is
    // pseudo-critical if forcing it in still gives the cheapest cost. Forcing is done by making it free.
    public static List<List<Integer>> criticalEdges(int n, int[][] edges) {
        long best = Layer3.kruskal(n, edges);
        List<Integer> critical = new ArrayList<>(), pseudo = new ArrayList<>();
        for (int i = 0; i < edges.length; i++) {
            int[][] without = new int[edges.length - 1][];
            for (int j = 0, k = 0; j < edges.length; j++) if (j != i) without[k++] = edges[j];
            long cost = Layer3.kruskal(n, without);
            if (cost < 0 || cost > best) { critical.add(i); continue; }
            int[][] forced = edges.clone();
            forced[i] = new int[]{edges[i][0], edges[i][1], Integer.MIN_VALUE / 4};
            if (Layer3.kruskal(n, forced) - Integer.MIN_VALUE / 4 + edges[i][2] == best) pseudo.add(i);
        }
        return Arrays.asList(critical, pseudo);
    }

    // @block I-A0339 Largest component by common factor
    // Join each number with each of its primes in union-find (primes get their own slots), then take the largest
    // group counted by numbers only.
    public static int largestFactorGroup(int[] nums) {
        Map<Long, Integer> primeSlot = new HashMap<>();
        for (int x : nums) for (long p : Layer3.primeFactors(x)) primeSlot.putIfAbsent(p, nums.length + primeSlot.size());
        Layer1.UnionFind uf = new Layer1.UnionFind(nums.length + primeSlot.size());
        for (int i = 0; i < nums.length; i++) for (long p : Layer3.primeFactors(nums[i])) uf.union(i, primeSlot.get(p));
        Map<Integer, Integer> sizes = new HashMap<>();
        int best = 0;
        for (int i = 0; i < nums.length; i++) best = Math.max(best, sizes.merge(uf.find(i), 1, Integer::sum));
        return best;
    }

    // @block I-A0965 Water jug problem
    // Measurable exactly when the amount is at most both jugs together and a multiple of their gcd (Bezout).
    public static boolean canMeasure(long a, long b, long target) {
        if (target < 0 || target > a + b) return false;
        if (target == 0) return true;
        long g = Layer3.extendedGcd(a, b)[0];
        return g != 0 && target % g == 0;
    }
    public static boolean gcdRouteAgrees(long a, long b) { return Layer3.extendedGcd(a, b)[0] == Layer2.gcd(a, b); }

    // ---------------------------------------------------------------- tables and memos

    // @block I-A0381 Fibonacci with memo
    // The two-term rule, each answer saved the first time it is found.
    public static long fibMemo(int n) {
        return Layer3.memoized(n, (k, self) -> k <= 1 ? k : self.applyAsLong(k - 1) + self.applyAsLong(k - 2));
    }
    public static boolean memoAgreesWithLoop(int n) { return Layer4.fibMemo(n) == Layer2.fib(n); }

    // @block I-A0388 Jump game II
    // Jumps counted as layers: each layer reaches as far as the places in the layer before allow.
    public static int minJumps(int[] jump) {
        int[] state = {0, 0, 0};                                              // jumps, end of this layer, farthest seen
        int[] i = {0};
        Layer2.simulate(() -> {
            if (i[0] >= jump.length - 1) return false;
            state[2] = (int) Layer2.keepMax(state[2], i[0] + jump[i[0]]);
            if (i[0] == state[1]) { state[0]++; state[1] = state[2]; }
            i[0]++;
            return true;
        });
        return state[0];
    }
    public static boolean jumpsAgree(int[] jump) { return Layer4.minJumps(jump) == Layer3.fewestJumps(jump); }

    // @block I-A0389 Maximum product subarray
    // Keep the largest and the smallest product ending here; a negative number swaps their roles.
    public static long maxProduct(int[] a) {
        long hi = a[0], lo = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            long x = a[i], p = Layer0.multiply(hi, x), q = Layer0.multiply(lo, x);
            hi = Math.max(x, Math.max(p, q));
            lo = Math.min(x, Math.min(p, q));
            best = Layer2.keepMax(best, hi);
        }
        return best;
    }
    // With no negatives and no zeros this is the sum rule on logarithms, which Kadane's scan already answers.
    public static boolean positiveAgreesWithKadane(int[] a) {
        long all = 1;
        for (int x : a) all = Layer0.multiply(all, x);
        return Layer4.maxProduct(a) == all && Layer3.maxSubarray(a.length, i -> a[i]) == Layer1.sum(a);
    }

    // @block I-A0398 Ugly numbers
    // Every ugly number is 2, 3 or 5 times an earlier one; three fingers walk the table and the smallest product comes next.
    public static long[] uglyNumbers(int n, int[] primes) {
        long[] u = new long[n];
        int[] finger = new int[primes.length];
        u[0] = 1;
        for (int i = 1; i < n; i++) {
            long next = Long.MAX_VALUE;
            for (int j = 0; j < primes.length; j++) next = Layer2.keepMin(next, Layer0.multiply(u[finger[j]], (long) primes[j]));
            u[i] = next;
            for (int j = 0; j < primes.length; j++) if (Layer0.multiply(u[finger[j]], (long) primes[j]) == next) finger[j]++;
        }
        return u;
    }
    public static long nthUgly(int n) { return Layer4.uglyNumbers(n, new int[]{2, 3, 5})[n - 1]; }
    // The same table as the merge of the three rows of multiples, using the layer-2 merge.
    public static boolean mergeAgrees(int n) {
        long[] u = Layer4.uglyNumbers(n, new int[]{2, 3, 5});
        int[] twos = new int[n], threes = new int[n], fives = new int[n];
        for (int i = 0; i < n; i++) { twos[i] = (int) u[i] * 2; threes[i] = (int) u[i] * 3; fives[i] = (int) u[i] * 5; }
        int[] all = Layer2.merge(Layer2.merge(twos, threes), fives);
        int k = 1;
        for (int i = 0; i < all.length && k < n; i++) if (i == 0 || all[i] != all[i - 1]) { if (all[i] != u[k]) return false; k++; }
        return true;
    }

    // @block I-A0401 0/1 knapsack
    // A row of boxes over capacity, filled item by item from the largest capacity down so each item is used once.
    public static long knapsackTable(int[] weight, int[] value, int room) {
        long[] best = new long[room + 1];
        for (int i = 0; i < weight.length; i++) for (int c = room; c >= weight[i]; c--) best[c] = Layer2.keepMax(best[c], best[c - weight[i]] + value[i]);
        return best[room];
    }
    public static boolean[] subsetSumReachable(int[] w, int room) {
        boolean[] can = new boolean[room + 1];
        can[0] = true;
        for (int x : w) for (int c = room; c >= x; c--) can[c] |= can[c - x];
        return can;
    }
    public static boolean tableAgreesWithMemo(int[] w, int[] v, int room) { return Layer4.knapsackTable(w, v, room) == Layer3.knapsack(w, v, room); }

    // @block I-A0501 Stock buy-sell I
    // Each later price paired with the lowest earlier price; no trade at all is worth zero.
    public static long bestSingleTrade(int[] price) {
        if (price.length < 2) return 0;
        return Layer2.keepMax(0, Layer3.bestPairScore(price.length, i -> Layer0.subtract(0L, (long) price[i]), j -> price[j]));
    }

    // @block I-A0514 Minimax with memo
    // A position is won when some move leaves the other player a lost one. Here: take 1, 2 or 3 stones; who takes
    // the last stone wins.
    public static boolean wins(int stones) {
        return Layer3.memoized(stones, (s, self) -> {
            boolean any = false;
            for (int take = 1; take <= 3 && take <= s; take++) any = Layer0.any(any, self.applyAsLong(s - take) == 0);
            return any ? 1L : 0L;
        }) == 1;
    }
    // Two players take from either end of a row; the best lead the first player can force.
    public static long bestScoreDifference(int[] a) {
        int n = a.length;
        return Layer3.memoized((long) n - 1, (st, self) -> {
            int i = (int) (st / n), j = (int) (st % n);
            if (i == j) return (long) a[i];
            long takeLeft = a[i] - self.applyAsLong((long) (i + 1) * n + j);
            long takeRight = a[j] - self.applyAsLong((long) i * n + j - 1);
            return Layer2.keepMax(takeLeft, takeRight);
        });
    }

    // @block I-A0546 Slope trick
    // Fewest unit changes to make a row non-decreasing: keep the bend points in a max-heap; when a new value is
    // below the top, pay the gap and move the top down to it.
    public static long minOpsNonDecreasing(int[] a) {
        PriorityQueue<Integer> bends = Layer1.maxHeap();
        long cost = 0;
        for (int x : a) {
            bends.add(x);
            if (bends.peek() > x) { cost += bends.poll() - x; bends.add(x); }
        }
        return cost;
    }
    // Strictly increasing is non-decreasing after taking away each item's index.
    public static long minOpsIncreasing(int[] a) {
        int[] b = new int[a.length];
        for (int i = 0; i < a.length; i++) b[i] = a[i] - i;
        return Layer4.minOpsNonDecreasing(b);
    }
    // The plain table over target values (small values only) for comparison.
    public static long minOpsByTable(int[] a, int maxValue) {
        long[] best = new long[maxValue + 1];
        for (int x : a) {
            long run = Long.MAX_VALUE;
            for (int v = 0; v <= maxValue; v++) { run = Math.min(run, best[v]); best[v] = run + Math.abs(x - v); }
        }
        long out = Long.MAX_VALUE;
        for (long b : best) out = Math.min(out, b);
        return out;
    }

    // @block I-A0549 Bitset DP
    // The reachable-sums row packed into bits: adding item x is one shift and one or.
    public static BitSet reachableSums(int[] w) {
        BitSet can = new BitSet();
        can.set(0);
        for (int x : w) {
            BitSet shifted = new BitSet();
            for (int i = can.nextSetBit(0); i >= 0; i = can.nextSetBit(i + 1)) shifted.set(i + x);
            can.or(shifted);
        }
        return can;
    }
    public static boolean canPartition(int[] w) {
        long total = Layer1.sum(w);
        return Layer1.isEven(total) && Layer4.reachableSums(w).get((int) (total / 2));
    }
    // With a small total the row fits in one int, and the shift is a single operation.
    public static int reachableMask(int[] w) { int m = 1; for (int x : w) m |= m << x; return m; }
    public static boolean maskAgrees(int[] w, int sum) { return Layer1.has(Layer4.reachableMask(w), sum) == Layer4.reachableSums(w).get(sum); }

    // @block I-A0553 Meet in the middle
    // Closest subset sum to a goal: list every subset sum of each half, sort one list, and for each sum of the
    // other half find its best partner by binary search.
    public static long[] halfSums(int[] items, int from, int to) {
        int[] part = Arrays.copyOfRange(items, from, to);
        long[] sums = new long[1 << part.length];
        Layer2.eachSubset(part.length, mask -> { long s = 0; for (int x : Layer2.pick(mask, part)) s += x; sums[mask] = s; });
        return sums;
    }
    public static long closestSubsetSum(int[] items, long goal) {
        int half = items.length / 2;
        long[] a = Layer4.halfSums(items, 0, half), b = Layer1.sort(Layer4.halfSums(items, half, items.length));
        long best = Long.MAX_VALUE;
        for (long x : a) {
            int k = (int) Layer3.firstYesIn(0, b.length, i -> i == b.length || b[(int) i] >= goal - x);
            if (k < b.length) best = Math.min(best, Math.abs(x + b[k] - goal));
            if (k > 0) best = Math.min(best, Math.abs(x + b[k - 1] - goal));
        }
        return best;
    }
    // Exact count of subsets reaching the goal, matching halves through the layer-3 hash table.
    public static long countSubsetsWithSum(int[] items, long goal) {
        int half = items.length / 2;
        Layer3.HashTable right = new Layer3.HashTable();
        for (long s : Layer4.halfSums(items, half, items.length)) { Integer c = right.get(Long.toString(s)); right.put(Long.toString(s), c == null ? 1 : c + 1); }
        long count = 0;
        for (long s : Layer4.halfSums(items, 0, half)) { Integer c = right.get(Long.toString(goal - s)); if (c != null) count += c; }
        return count;
    }

    // @block I-A0554 Matrix exponentiation DP
    // Walks of exactly k steps between two nodes: the adjacency table raised to the k-th power.
    public static long countWalks(int[][] adjMatrix, int from, int to, long k, long m) {
        long[][] a = new long[adjMatrix.length][adjMatrix.length];
        for (int i = 0; i < a.length; i++) for (int j = 0; j < a.length; j++) a[i][j] = adjMatrix[i][j];
        return Layer2.matPow(a, k, m)[from][to];
    }
    // A one-row rule (each term from the last few) is the same thing, which layer 3 already does.
    public static long stepsByMatrix(long n, long m) { return Layer3.linearRecurrence(new long[]{1, 1}, new long[]{1, 1}, n, m); }
    public static boolean matrixAgreesWithTable(int n) { return Layer4.stepsByMatrix(n, Layer1.MOD) == Layer1.mod(Layer3.climbByTable(n), Layer1.MOD); }

    // @block I-A0558 DP over sorted order
    // Longest chain of pairs where both parts strictly grow (nesting envelopes): sort by width up and, for equal
    // widths, height down, so a longest strictly rising run of heights never uses two of one width.
    public static int longestChainSorted(int[][] pairs) {
        int[][] s = Layer1.sort(pairs.clone(), (x, y) -> x[0] != y[0] ? Integer.compare(x[0], y[0]) : Integer.compare(y[1], x[1]));
        long[] best = Layer3.tabulate(s.length - 1, (box, i) -> {
            long b = 1;
            for (int j = 0; j < i; j++) if (s[j][0] < s[i][0] && s[j][1] < s[i][1]) b = Layer2.keepMax(b, box[j] + 1);
            return b;
        });
        long out = 0;
        for (long b : best) out = Layer2.keepMax(out, b);
        return (int) out;
    }

    // @block I-A0560 Profile DP compression
    // Ways to tile a rows x cols board with dominoes, column by column. The profile is the mask of cells in this
    // column already covered by flat dominoes from the column before; the fillings of a column are found by backtracking.
    public static void fillColumn(int rows, int row, int in, int out, List<Integer> outs) {
        if (row == rows) { outs.add(out); return; }
        if (Layer1.has(in, row)) { Layer4.fillColumn(rows, row + 1, in, out, outs); return; }
        Layer4.fillColumn(rows, row + 1, in, out | (1 << row), outs);                       // flat domino into the next column
        if (row + 1 < rows && !Layer1.has(in, row + 1)) Layer4.fillColumn(rows, row + 2, in, out, outs);   // standing domino
    }
    public static long dominoTilings(int rows, int cols) {
        long[] ways = new long[1 << rows];
        ways[0] = 1;
        for (int c = 0; c < cols; c++) {
            long[] next = new long[1 << rows];
            for (int in = 0; in < ways.length; in++) {
                if (ways[in] == 0) continue;
                List<Integer> outs = new ArrayList<>();
                Layer4.fillColumn(rows, 0, in, 0, outs);
                for (int o : outs) next[o] += ways[in];
            }
            ways = next;
        }
        return ways[0];
    }
    // Small boards checked against plain backtracking over every cell (each cell: who covers it).
    public static long tilingsByBacktracking(int rows, int cols) {
        boolean[] used = new boolean[rows * cols];
        Step3<Integer, Object, Object, Long>[] go = new Step3[1];
        go[0] = (cell, a, b) -> {
            int k = cell;
            while (k < used.length && used[k]) k++;
            if (k == used.length) return 1L;
            long ways = 0;
            int r = Layer1.rowOf(k, cols), c = Layer1.colOf(k, cols);
            if (c + 1 < cols && !used[k + 1]) { used[k] = used[k + 1] = true; ways += go[0].apply(k, null, null); used[k] = used[k + 1] = false; }
            if (r + 1 < rows) { used[k] = used[k + cols] = true; ways += go[0].apply(k, null, null); used[k] = used[k + cols] = false; }
            return ways;
        };
        return go[0].apply(0, null, null);
    }

    // @block I-A0994 Viterbi for HMM
    // Most likely hidden path: a table over step and state of the best log-score reaching each state, with the
    // state it came from, then a walk back from the best last state.
    public static int[] viterbi(double[] start, double[][] move, double[][] emit, int[] seen) {
        int steps = seen.length, k = start.length;
        double[][] score = new double[steps][k];
        int[][] from = new int[steps][k];
        for (int s = 0; s < k; s++) score[0][s] = Math.log(start[s]) + Math.log(emit[s][seen[0]]);
        for (int t = 1; t < steps; t++)
            for (int s = 0; s < k; s++) {
                final int tt = t, ss = s;
                int bestPrev = Layer2.argMax(k, p -> (long) Math.round(1e9 * (score[tt - 1][p] + Math.log(move[p][ss]))));
                from[t][s] = bestPrev;
                score[t][s] = score[t - 1][bestPrev] + Math.log(move[bestPrev][s]) + Math.log(emit[s][seen[t]]);
            }
        int[] path = new int[steps];
        path[steps - 1] = Layer2.argMax(k, s -> (long) Math.round(1e9 * score[steps - 1][s]));
        for (int t = steps - 1; t > 0; t--) path[t - 1] = from[t][path[t]];
        return path;
    }

    // @block I-A0818 Counting bits with DP
    // The count for i is the count for i without its last bit, plus that bit.
    public static int[] bitCounts(int n) {
        long[] t = Layer3.tabulate(n, (box, i) -> i == 0 ? 0L : box[i >> 1] + Layer0.bit(i, 0));
        int[] out = new int[n + 1];
        for (int i = 0; i <= n; i++) out[i] = (int) t[i];
        return out;
    }

    // @block I-A0825 Different ways to add parentheses
    // Split at each operator, combine every left result with every right result; each piece is solved once.
    public static List<Integer> allValues(String expr) {
        Map<String, List<Integer>> memo = new HashMap<>();
        Step3<String, Object, Object, List<Integer>>[] solve = new Step3[1];
        solve[0] = (e, a, b) -> {
            List<Integer> known = memo.get(e);
            if (known != null) return known;
            List<Integer> out = new ArrayList<>();
            for (int i = 0; i < e.length(); i++) {
                char op = e.charAt(i);
                if (op != '+' && op != '-' && op != '*') continue;
                for (int l : solve[0].apply(e.substring(0, i), null, null))
                    for (int r : solve[0].apply(e.substring(i + 1), null, null))
                        out.add(op == '+' ? l + r : op == '-' ? l - r : l * r);
            }
            if (out.isEmpty()) out.add(Integer.parseInt(e));
            memo.put(e, out);
            return out;
        };
        List<Integer> out = new ArrayList<>(solve[0].apply(expr, null, null));
        Collections.sort(out);
        return out;
    }
    // How many results there are follows the Catalan numbers, which divide and conquer counts directly.
    public static long splitCount(int operators) {
        if (operators == 0) return 1;
        return Layer2.divideAndConquer(0, operators - 1, i -> Layer4.splitCount(i) * Layer4.splitCount(operators - 1 - i), Long::sum);
    }

    // ---------------------------------------------------------------- choices tried and undone

    // @block I-A0564 Permutations with duplicates
    // Sorted first; at one position a value equal to the one before is skipped while that one is unused.
    public static List<List<Integer>> uniquePermutations(int[] items) {
        int[] a = Layer1.sort(items.clone());
        List<List<Integer>> out = new ArrayList<>();
        boolean[] used = new boolean[a.length];
        List<Integer> path = new ArrayList<>();
        Step3<Object, Object, Object, Object>[] go = new Step3[1];
        go[0] = (x, y, z) -> {
            if (path.size() == a.length) { out.add(new ArrayList<>(path)); return null; }
            for (int i = 0; i < a.length; i++) {
                if (used[i] || (i > 0 && a[i] == a[i - 1] && !used[i - 1])) continue;
                used[i] = true; path.add(a[i]);
                go[0].apply(null, null, null);
                used[i] = false; path.remove(path.size() - 1);
            }
            return null;
        };
        go[0].apply(null, null, null);
        return out;
    }
    public static boolean agreesWithLayer3(int... items) { return Layer4.uniquePermutations(items).size() == Layer3.distinctPermutations(items).size(); }

    // @block I-A0567 Combination sum II
    // Each candidate used at most once, and equal candidates skipped at one depth: the layer-3 search with reuse off.
    public static List<List<Integer>> combinationSumOnce(int[] candidates, int target) { return Layer3.combinationSum(candidates, target, false); }

    // @block I-A0571 Palindrome partitioning
    // At each start, try every end whose piece reads the same both ways, then go on from the next letter.
    public static List<List<String>> palindromeCuts(String s) {
        List<List<String>> out = new ArrayList<>();
        List<String> pieces = new ArrayList<>();
        Step3<Integer, Object, Object, Object>[] go = new Step3[1];
        go[0] = (start, a, b) -> {
            if (start == s.length()) { out.add(new ArrayList<>(pieces)); return null; }
            for (int end = start; end < s.length(); end++)
                if (Layer3.plainPalindrome(s, start, end)) { pieces.add(s.substring(start, end + 1)); go[0].apply(end + 1, null, null); pieces.remove(pieces.size() - 1); }
            return null;
        };
        go[0].apply(0, null, null);
        return out;
    }

    // @block I-A0575 Kth permutation
    // With m items left there are (m-1)! orders per first choice, so k divided by that picks the first item (k from 1).
    public static String kthPermutation(int n, long k) {
        List<Integer> left = new ArrayList<>();
        for (int i = 1; i <= n; i++) left.add(i);
        long rank = k - 1;
        StringBuilder sb = new StringBuilder();
        for (int m = n; m >= 1; m--) {
            long block = Layer2.factorial(m - 1);
            int idx = (int) Layer0.quotient(rank, block);
            rank = Layer0.remainder(rank, block);
            sb.append(left.remove(idx));
        }
        return sb.toString();
    }
    public static boolean kthAgreesWithList(int n, int k) {
        int[] items = new int[n];
        for (int i = 0; i < n; i++) items[i] = i + 1;
        List<List<Integer>> all = Layer3.permutationsOf(items);
        all.sort((x, y) -> { for (int i = 0; i < x.size(); i++) if (!x.get(i).equals(y.get(i))) return x.get(i) - y.get(i); return 0; });
        StringBuilder sb = new StringBuilder();
        for (int v : all.get(k - 1)) sb.append(v);
        return sb.toString().equals(Layer4.kthPermutation(n, k));
    }

    // @block I-A0968 Eight queens count
    // The layer-3 placement, counting full boards instead of keeping them.
    public static long queensCount(int n) {
        int[] boards = {0};
        long found = Layer3.nQueens(n, b -> boards[0]++);
        return found == boards[0] ? found : -1;
    }

    // ---------------------------------------------------------------- greedy counts

    // @block I-A0606 Task scheduler greedy
    // (busiest count - 1) gaps of n + 1 slots, plus one slot per task tied for busiest; never fewer than the tasks.
    public static long leastIntervals(String tasks, int n) {
        int[] f = Layer3.letterFrequencies(tasks);
        long most = 0, tied = 0;
        for (int c : f) most = Layer2.keepMax(most, c);
        for (int c : f) if (c == most) tied++;
        return Layer2.keepMax(tasks.length(), Layer0.multiply(most - 1, (long) n + 1) + tied);
    }

    // @block I-A0618 Reorganize string greedy
    // Lay the commonest letter on every second place from the start, then the rest; impossible if it fills more
    // than half (rounded up).
    public static String reorganize(String s) {
        int[] f = Layer3.letterFrequencies(s);
        int top = 0;
        for (int c = 0; c < 26; c++) if (f[c] > f[top]) top = c;
        int n = s.length();
        if (f[top] > (n + 1) / 2) return "";
        char[] out = new char[n];
        int pos = 0;
        while (f[top]-- > 0) { out[pos] = (char) ('a' + top); pos += 2; }
        for (int c = 0; c < 26; c++)
            while (f[c] > 0) { if (pos >= n) pos = 1; out[pos] = (char) ('a' + c); pos += 2; f[c]--; }
        return new String(out);
    }
    public static boolean noEqualNeighbours(String s) { for (int i = 1; i < s.length(); i++) if (s.charAt(i) == s.charAt(i - 1)) return false; return true; }

    // ---------------------------------------------------------------- lookups by hashing

    // @block I-A0641 Two sum with hash map
    // One pass: for each value, look up the partner it needs among the values already seen. Returns {i, j} or null.
    public static int[] twoSum(int[] a, long target) {
        Layer3.HashTable seen = new Layer3.HashTable();
        int[][] found = {null};
        Layer2.onePass(a.length, 0, (acc, i) -> {
            if (found[0] != null) return acc;
            Integer j = seen.get(Long.toString(Layer0.subtract(target, (long) a[(int) i])));
            if (j != null) found[0] = new int[]{j, (int) i};
            else seen.put(Integer.toString(a[(int) i]), (int) i);
            return acc;
        });
        return found[0];
    }

    // @block I-A0648 First unique character
    // Count every letter, then scan once more for the first letter counted once.
    public static int firstUniqueIndex(String s) {
        int[] f = Layer3.letterFrequencies(s);
        return Layer0.firstIndex(0, s.length(), i -> f[Layer0.letterIndex(s.charAt(i))] == 1);
    }

    // @block I-A0650 Happy number cycle detection
    // Replace a number by the sum of the squares of its digits; it is happy when this reaches 1. The walk always
    // falls into a loop, so the tortoise and hare decide: happy exactly when they meet at 1.
    public static int squareDigitSum(int n) { int s = 0; for (int d : Layer1.digitsLowFirst(n, 10)) s += d * d; return s; }
    public static boolean isHappy(int n) {
        int slow = n, fast = n;
        do { slow = Layer4.squareDigitSum(slow); fast = Layer4.squareDigitSum(Layer4.squareDigitSum(fast)); } while (slow != fast);
        return slow == 1;
    }
    public static boolean walkLoops(int n) { return Layer3.meetsOnLoop(n, Layer4::squareDigitSum, 1000); }

    // @block I-A0651 Insert delete getRandom O(1)
    // Values in a growing row for picking at random, positions in a hash table; a removal swaps the last value into
    // the hole and shrinks the row.
    public static class RandomizedSet {
        public int[] row = new int[4];
        public int size;
        public final Layer3.HashTable where = new Layer3.HashTable();
        public final Random dice;
        public RandomizedSet(long seed) { dice = new Random(seed); }
        public boolean insert(int v) {
            String k = Integer.toString(v);
            if (where.get(k) != null) return false;
            if (size == row.length) row = Arrays.copyOf(row, size * 2);
            row[size] = v;
            where.put(k, size++);
            return true;
        }
        public boolean remove(int v) {
            Integer at = where.get(Integer.toString(v));
            if (at == null) return false;
            Layer1.swap(row, at, size - 1);
            where.put(Integer.toString(row[at]), at);
            where.remove(Integer.toString(v));
            size--;
            return true;
        }
        public int getRandom() { return row[Layer1.wrap(dice.nextInt(), size)]; }
    }

    // @block I-A0655 Design hash set
    // A set is a hash table whose values do not matter.
    public static class KeySet {
        public final Layer3.HashTable table = new Layer3.HashTable();
        public boolean add(String key) { if (table.get(key) != null) return false; table.put(key, 1); return true; }
        public boolean contains(String key) { return table.get(key) != null; }
        public boolean remove(String key) { return table.remove(key); }
        public int size() { return table.size; }
    }
    public static boolean hasDuplicate(int[] a) { KeySet s = new KeySet(); for (int x : a) if (!s.add(Integer.toString(x))) return true; return false; }
    public static int distinctCount(int[] a) { KeySet s = new KeySet(); for (int x : a) s.add(Integer.toString(x)); return s.size(); }

    // @block I-A0658 4Sum II
    // Count every pair sum of the first two rows in a table, then look up the opposite of every pair sum of the last two.
    public static long fourSumCount(int[] a, int[] b, int[] c, int[] d) {
        Layer3.HashTable ab = new Layer3.HashTable();
        for (int x : a) for (int y : b) { String k = Integer.toString(x + y); Integer n = ab.get(k); ab.put(k, n == null ? 1 : n + 1); }
        long count = 0;
        for (int x : c) for (int y : d) { Integer n = ab.get(Integer.toString(-(x + y))); if (n != null) count += n; }
        return count;
    }
    // Pairs inside one row with a given sum, by the layer-2 every-pair walk, as the slow check.
    public static long pairSumsSlow(int[] a, long target) { return Layer2.countPairs(a.length, (i, j) -> a[i] + a[j] == target); }

    // ---------------------------------------------------------------- text by hashing and tables

    // @block I-A0661 Rolling hash (Rabin-Karp)
    // The hash of every window of length k from the prefix hashes; equal hashes are confirmed by comparing letters.
    public static List<String> repeatedWindows(String s, int k) {
        List<String> out = new ArrayList<>();
        if (s.length() < k) return out;
        long[] h = Layer1.prefixHashes(s), pow = Layer1.hashPowers(s.length());
        Map<Long, Integer> firstAt = new HashMap<>();
        Set<String> added = new HashSet<>();
        for (int i = 0; i + k <= s.length(); i++) {
            long w = Layer1.rangeHash(h, pow, i, i + k);
            Integer j = firstAt.putIfAbsent(w, i);
            if (j != null && s.regionMatches(i, s, j, k) && added.add(s.substring(i, i + k))) out.add(s.substring(i, i + k));
        }
        return out;
    }
    public static int rabinKarp(String text, String pattern) {
        int k = pattern.length();
        long[] h = Layer1.prefixHashes(text), pow = Layer1.hashPowers(text.length());
        long[] p = Layer1.prefixHashes(pattern);
        for (int i = 0; i + k <= text.length(); i++) if (Layer1.rangeHash(h, pow, i, i + k) == p[k] && text.startsWith(pattern, i)) return i;
        return -1;
    }

    // @block I-A0682 KMP
    // border[i] is the longest proper prefix of p[0..i] that is also its suffix; on a mismatch the pattern falls
    // back to the border instead of starting over.
    public static int[] borders(String p) {
        int[] b = new int[p.length()];
        for (int i = 1, k = 0; i < p.length(); i++) {
            while (k > 0 && p.charAt(i) != p.charAt(k)) k = b[k - 1];
            if (p.charAt(i) == p.charAt(k)) k++;
            b[i] = k;
        }
        return b;
    }
    public static List<Integer> kmpFind(String text, String p) {
        List<Integer> at = new ArrayList<>();
        if (p.isEmpty()) return at;
        int[] b = Layer4.borders(p);
        for (int i = 0, k = 0; i < text.length(); i++) {
            while (k > 0 && text.charAt(i) != p.charAt(k)) k = b[k - 1];
            if (text.charAt(i) == p.charAt(k)) k++;
            if (k == p.length()) { at.add(i - k + 1); k = b[k - 1]; }
        }
        return at;
    }
    public static boolean kmpAgrees(String text, String p) { return Layer4.kmpFind(text, p).equals(Layer2.occurrences(text, p)); }

    // @block I-A0683 Z algorithm
    // z[i] is how far s from i agrees with s from 0; inside the rightmost match box, start from the mirror's answer.
    public static int[] zArray(String s) {
        int n = s.length();
        int[] z = new int[n];
        if (n == 0) return z;
        z[0] = n;
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
        }
        return z;
    }
    public static int zFind(String text, String p) {
        int[] z = Layer4.zArray(p + "\u0000" + text);
        for (int i = p.length() + 1; i < z.length; i++) if (z[i] >= p.length()) return i - p.length() - 1;
        return -1;
    }
    public static boolean zAgrees(String text, String p) { return Layer4.zFind(text, p) == Layer2.indexOf(text, p, 0); }

    // @block I-A0701 Reverse words
    // Reverse the whole line, then reverse each word back; extra spaces are squeezed out first.
    public static String reverseWords(String s) {
        String[] words = s.trim().split("\\s+");
        String clean = String.join(" ", words);
        char[] c = Layer3.reversed(clean).toCharArray();
        for (int i = 0; i < c.length; ) {
            int j = i;
            while (j < c.length && c[j] != ' ') j++;
            for (int a = i, b = j - 1; a < b; a++, b--) { char t = c[a]; c[a] = c[b]; c[b] = t; }
            i = j + 1;
        }
        return new String(c);
    }

    // @block I-A0704 Anagram check
    // Two words are anagrams when their letter counts agree; a group key is the sorted letters.
    public static boolean isAnagram(String a, String b) { return Arrays.equals(Layer3.letterFrequencies(a), Layer3.letterFrequencies(b)); }
    public static List<List<String>> groupAnagrams(String... words) {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        for (String w : words) groups.computeIfAbsent(Layer1.sortLetters(w), k -> new ArrayList<>()).add(w);
        return new ArrayList<>(groups.values());
    }

    // @block I-A0730 Palindrome pairs
    // Words i and j make a palindrome i + j when one word's reverse sits in the table and the leftover piece of the
    // other is itself a palindrome. Each split of each word is tried.
    public static List<int[]> palindromePairs(String... words) {
        Layer3.HashTable at = new Layer3.HashTable();
        for (int i = 0; i < words.length; i++) at.put(Layer3.reversed(words[i]), i);
        Set<String> seen = new LinkedHashSet<>();
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            for (int cut = 0; cut <= w.length(); cut++) {
                String left = w.substring(0, cut), right = w.substring(cut);
                Integer j = at.get(left);                                        // w = left + right, partner = reverse(left)
                if (j != null && j != i && Layer3.plainPalindrome(right, 0, right.length() - 1) && seen.add(i + "," + j)) out.add(new int[]{i, j});
                Integer k = at.get(right);                                       // partner + w, partner = reverse(right)
                if (k != null && k != i && Layer3.plainPalindrome(left, 0, left.length() - 1) && seen.add(k + "," + i)) out.add(new int[]{k, i});
            }
        }
        return out;
    }

    // @block I-A0735 Prefix and suffix search
    // Store every "suffix{word" in one trie (the brace is the 27th letter), keeping the largest index at each step;
    // a query walks "suffix{prefix".
    public static class WordFilter {
        public final Map<String, Integer> best = new HashMap<>();
        public final Layer2.Trie words = new Layer2.Trie();
        public WordFilter(String... list) {
            for (int i = 0; i < list.length; i++) {
                String w = list[i];
                words.insert(w);
                for (int s = 0; s <= w.length(); s++) {
                    String key = w.substring(s) + "{";
                    for (int p = 0; p <= w.length(); p++) best.put(key + w.substring(0, p), i);
                }
            }
        }
        public int find(String prefix, String suffix) {
            if (words.countWithPrefix(prefix) == 0) return -1;
            Integer i = best.get(suffix + "{" + prefix);
            return i == null ? -1 : i;
        }
    }

    // @block I-A0739 Lexicographic numbers with trie
    // The numbers 1..n sit in a ten-way tree (children of x are 10x .. 10x+9); its preorder is dictionary order.
    public static List<Integer> lexicalOrder(int n) {
        List<Integer> out = new ArrayList<>();
        long cur = 1;
        for (int i = 0; i < n; i++) {
            out.add((int) cur);
            if (Layer0.multiply(cur, 10L) <= n) cur = Layer0.multiply(cur, 10L);
            else {
                while (cur % 10 == 9 || cur + 1 > n) cur /= 10;
                cur++;
            }
        }
        return out;
    }
    // The same order by sorting the numbers as text, for comparison.
    public static boolean lexicalAgreesWithSort(int n) {
        String[] s = new String[n];
        for (int i = 0; i < n; i++) s[i] = Integer.toString(i + 1);
        Layer1.sort(s, Comparator.naturalOrder());
        List<Integer> sorted = new ArrayList<>();
        for (String x : s) sorted.add(Integer.parseInt(x));
        return sorted.equals(Layer4.lexicalOrder(n));
    }

    // @block I-W0026 palindrome from counts
    // Letters can be arranged into a palindrome when at most one letter has an odd count.
    public static boolean canFormPalindrome(String s) {
        int odd = 0;
        for (int c : Layer3.letterFrequencies(s)) if (Layer1.isOdd(c)) odd++;
        return odd <= 1;
    }
    // The longest palindrome these letters (upper and lower case apart) can build: every pair, plus one middle letter.
    public static int longestPalindromeFromLetters(String s) {
        Map<Character, Integer> f = new HashMap<>();
        for (char ch : s.toCharArray()) f.merge(ch, 1, Integer::sum);
        int len = 0;
        boolean middle = false;
        for (int c : f.values()) { len += c - (Layer1.isOdd(c) ? 1 : 0); if (Layer1.isOdd(c)) middle = true; }
        return len + (middle ? 1 : 0);
    }

    // ---------------------------------------------------------------- counting and number theory

    // @block I-A0751 Modular inverse
    // For a prime p, a^(p-2) is the inverse of a (Fermat's little theorem). The test that p is prime runs once per modulus, not once per call.
    private static long primeChecked = 0;   // the last modulus that passed the test
    public static long inverseByFermat(long a, long p) {
        if (p != primeChecked) { if (!Layer2.isPrime(p)) return -1; primeChecked = p; }
        return Layer3.modPow(a, p - 2, p);
    }
    public static boolean fermatAgreesWithEuclid(long a, long p) { return Layer4.inverseByFermat(a, p) == Layer3.modInverse(a, p); }

    // @block I-A0761 nCr with Pascal's triangle
    // Each row from the one above: an entry is the sum of the two over it.
    public static long[][] chooseTable(int n) {
        long[][] c = new long[n + 1][];
        for (int i = 0; i <= n; i++) {
            c[i] = new long[i + 1];
            c[i][0] = c[i][i] = 1;
            for (int j = 1; j < i; j++) c[i][j] = Layer0.add(c[i - 1][j - 1], c[i - 1][j]);
        }
        return c;
    }
    public static long choose(int n, int k) { return k < 0 || k > n ? 0 : Layer4.chooseTable(n)[n][k]; }
    // One row at a time with the layer-3 table helper: C(n, k) for fixed k over n.
    public static long chooseByColumn(int n, int k) {
        long[] row = new long[k + 1];
        row[0] = 1;
        for (int i = 1; i <= n; i++) for (int j = Math.min(i, k); j > 0; j--) row[j] = Layer0.add(row[j], row[j - 1]);
        return row[k];
    }

    // @block I-A0762 nCr modulo prime with factorials
    // n! / (k! (n-k)!) mod p with the inverse factorials found once by Fermat.
    public static class Binomial {
        public final long p;
        public final long[] fact, inv;
        public Binomial(int n, long p) {
            this.p = p;
            fact = Layer2.factorialsMod(n, p);
            inv = new long[n + 1];
            inv[n] = Layer3.modPow(fact[n], p - 2, p);
            for (int i = n; i > 0; i--) inv[i - 1] = Layer1.mulMod(inv[i], i, p);
        }
        public long choose(int n, int k) { return k < 0 || k > n ? 0 : Layer1.mulMod(Layer1.mulMod(fact[n], inv[k], p), inv[n - k], p); }
    }

    // @block I-A0770 Permutation rank
    // For each place, count the smaller letters still unused and the orders they would start, divided by the
    // repeats left. Rank counts from 0.
    public static long rankOf(String s) {
        int[] left = Layer3.letterFrequencies(s);
        long rank = 0;
        int n = s.length();
        for (int i = 0; i < n; i++) {
            int c = Layer0.letterIndex(s.charAt(i));
            for (int d = 0; d < c; d++) {
                if (left[d] == 0) continue;
                left[d]--;
                long ways = Layer2.factorial(n - i - 1);
                for (int e = 0; e < 26; e++) ways /= Layer2.factorial(left[e]);
                rank = Layer0.add(rank, ways);
                left[d]++;
            }
            left[c]--;
        }
        return rank;
    }

    // @block I-A0774 Stirling numbers of second kind
    // Ways to split n labelled items into k non-empty groups: the n-th item joins one of k groups or starts its own.
    public static long stirling2(int n, int k) {
        long[][] s = new long[n + 1][k + 1];
        s[0][0] = 1;
        for (int i = 1; i <= n; i++) for (int j = 1; j <= Math.min(i, k); j++) s[i][j] = Layer0.add(Layer0.multiply((long) j, s[i - 1][j]), s[i - 1][j - 1]);
        return s[n][k];
    }
    // Their row sums are the Bell numbers: all ways to split n items into groups.
    public static long bell(int n) { long b = 0; for (int k = 0; k <= n; k++) b = Layer0.add(b, Layer4.stirling2(n, k)); return b; }

    // @block I-A0784 Number theoretic transform
    // The fast Fourier transform with whole numbers mod 998244353, whose root 3 has every power-of-two order needed,
    // so products come out exact.
    public static final long NTT_MOD = 998244353L, NTT_ROOT = 3;
    public static void ntt(long[] a, boolean invert) {
        int n = a.length;
        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) { long t = a[i]; a[i] = a[j]; a[j] = t; }
        }
        for (int len = 2; len <= n; len <<= 1) {
            long w = Layer3.modPow(NTT_ROOT, (NTT_MOD - 1) / len, NTT_MOD);
            if (invert) w = Layer3.modPow(w, NTT_MOD - 2, NTT_MOD);
            for (int i = 0; i < n; i += len) {
                long wk = 1;
                for (int j = 0; j < len / 2; j++) {
                    long u = a[i + j], v = Layer1.mulMod(a[i + j + len / 2], wk, NTT_MOD);
                    a[i + j] = Layer1.addMod(u, v, NTT_MOD);
                    a[i + j + len / 2] = Layer1.mod(u - v, NTT_MOD);
                    wk = Layer1.mulMod(wk, w, NTT_MOD);
                }
            }
        }
        if (invert) { long inv = Layer3.modPow(n, NTT_MOD - 2, NTT_MOD); for (int i = 0; i < n; i++) a[i] = Layer1.mulMod(a[i], inv, NTT_MOD); }
    }
    public static long[] nttMultiply(long[] a, long[] b) {
        int n = 1;
        while (n < a.length + b.length) n <<= 1;
        long[] fa = Arrays.copyOf(a, n), fb = Arrays.copyOf(b, n);
        Layer4.ntt(fa, false);
        Layer4.ntt(fb, false);
        for (int i = 0; i < n; i++) fa[i] = Layer1.mulMod(fa[i], fb[i], NTT_MOD);
        Layer4.ntt(fa, true);
        return Arrays.copyOf(fa, a.length + b.length - 1);
    }
    public static boolean nttAgreesWithFft(long[] a, long[] b) { return Arrays.equals(Layer4.nttMultiply(a, b), Layer3.multiplyPolynomials(a, b)); }

    // @block I-A0804 Single number II
    // Every value but one appears three times: count each bit position over all values; the counts not divisible
    // by three are the bits of the odd one out.
    public static int singleOfThree(int[] a) {
        int out = 0;
        for (int i = 0; i < 32; i++) {
            int ones = 0;
            for (int x : a) ones += Layer0.bit(x, i);
            if (ones % 3 != 0) out = Layer0.withBit(out, i);
        }
        return out;
    }
    public static int singleByCounting(int[] a) { for (Map.Entry<Integer, Integer> e : Layer3.frequencies(a).entrySet()) if (e.getValue() != 3) return e.getKey(); return 0; }

    // ---------------------------------------------------------------- structures for repeated questions

    // @block I-A0872 Lazy deletion heap
    // Removing from the middle of a heap is slow, so note the removal in a table and throw the value away only when
    // it reaches the top.
    public static class LazyHeap {
        public final PriorityQueue<Integer> heap = Layer1.minHeap();
        public final Layer3.HashTable gone = new Layer3.HashTable();
        public int size;
        public void add(int x) { heap.add(x); size++; }
        public void remove(int x) { String k = Integer.toString(x); Integer c = gone.get(k); gone.put(k, c == null ? 1 : c + 1); size--; }
        public void clean() {
            while (!heap.isEmpty()) {
                String k = Integer.toString(heap.peek());
                Integer c = gone.get(k);
                if (c == null || c == 0) return;
                gone.put(k, c - 1);
                heap.poll();
            }
        }
        public int peek() { clean(); return heap.peek(); }
        public int poll() { clean(); size--; return heap.poll(); }
    }

    // @block I-A0884 Fenwick tree prefix sums
    // Box i holds the sum of the lowbit(i) items ending at i; a prefix sum strips the lowest bit, an update adds it.
    public static class Fenwick {
        public final long[] box;
        public Fenwick(int n) { box = new long[n + 1]; }
        public void add(int i, long delta) { for (int k = i + 1; k < box.length; k += Layer1.lowestBit(k)) box[k] += delta; }
        public long prefix(int count) { long s = 0; for (int k = count; k > 0; k -= Layer1.lowestBit(k)) s += box[k]; return s; }
        public long range(int from, int to) { return prefix(to + 1) - prefix(from); }
    }
    public static boolean fenwickAgrees(int[] a) {
        Layer4.Fenwick f = new Layer4.Fenwick(a.length);
        for (int i = 0; i < a.length; i++) f.add(i, a[i]);
        long[] p = Layer3.prefix(a);
        for (int i = 0; i <= a.length; i++) if (f.prefix(i) != p[i]) return false;
        return true;
    }

    // @block I-A0886 Sparse table RMQ
    // table[j][i] is the minimum of the 2^j items from i; any range is covered by two overlapping powers of two.
    public static class SparseTable {
        public final int[][] table;
        public SparseTable(int[] a) {
            int levels = 1;
            while ((1 << levels) <= a.length) levels++;
            table = new int[levels][];
            table[0] = a.clone();
            for (int j = 1; j < levels; j++) {
                table[j] = new int[a.length - (1 << j) + 1];
                for (int i = 0; i < table[j].length; i++) table[j][i] = Math.min(table[j - 1][i], table[j - 1][i + (1 << (j - 1))]);
            }
        }
        public int min(int from, int to) {
            int j = 31 - Integer.numberOfLeadingZeros(to - from + 1);
            return Math.min(table[j][from], table[j][to - (1 << j) + 1]);
        }
    }
    public static boolean sparseAgreesWithSegmentTree(int[] a) {
        long[] v = new long[a.length];
        for (int i = 0; i < a.length; i++) v[i] = a[i];
        Layer3.SegmentTree t = Layer3.minTree(v);
        Layer4.SparseTable s = new Layer4.SparseTable(a);
        for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) if (s.min(i, j) != t.query(i, j)) return false;
        return Layer1.pow(2, s.table.length - 1) <= a.length;
    }

    // @block I-A0906 Snapshot array versions
    // Each box keeps a list of (snapshot, value) changes; reading an old snapshot finds the last change at or before it.
    public static class SnapshotArray {
        public final List<List<int[]>> changes = new ArrayList<>();
        public int snaps;
        public SnapshotArray(int n) { for (int i = 0; i < n; i++) { changes.add(new ArrayList<>()); changes.get(i).add(new int[]{0, 0}); } }
        public void set(int i, int value) {
            List<int[]> c = changes.get(i);
            if (c.get(c.size() - 1)[0] == snaps) c.get(c.size() - 1)[1] = value; else c.add(new int[]{snaps, value});
        }
        public int snap() { return snaps++; }
        public int get(int i, int snap) {
            List<int[]> c = changes.get(i);
            int[] when = new int[c.size()];
            for (int k = 0; k < when.length; k++) when[k] = c.get(k)[0];
            return c.get(Layer3.upperBound(when, snap) - 1)[1];
        }
    }

    // ---- the checks
    public static void selfCheck() {
        // windows
        {
            String s = "abcabcbb";
            int[] seen = new int[128];
            assert longestValid(s.length(), i -> seen[s.charAt(i)]++, i -> seen[s.charAt(i)]--, () -> { for (int c : seen) if (c > 1) return false; return true; }) == 3;
            int[] a = {2, 3, 1, 2, 4, 3};
            long[] sum = {0};
            assert shortestValid(a.length, i -> sum[0] += a[i], i -> sum[0] -= a[i], () -> sum[0] >= 7) == 2;
            int[] b = {10, 5, 2, 6};
            long[] prod = {1};
            assert countValidWindows(b.length, i -> prod[0] *= b[i], i -> prod[0] /= b[i], () -> prod[0] < 100) == 8;
        }
        assert Arrays.equals(windowMax(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3), new int[]{3, 3, 5, 5, 6, 7});
        assert Arrays.equals(windowMin(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3), new int[]{-1, -3, -3, -3, 3, 3});
        assert Arrays.equals(windowMedians(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3), new double[]{1, -1, -1, 3, 5, 6});
        assert Arrays.equals(windowMedians(new int[]{1, 2, 3, 4}, 2), new double[]{1.5, 2.5, 3.5});
        {
            MovingAverage m = new MovingAverage(3);
            assert m.next(1) == 1 && m.next(10) == 5.5;
            double[] avg = movingAverages(new int[]{1, 10, 3, 5}, 3);
            assert avg.length == 4 && Math.abs(avg[2] - 14.0 / 3) < 1e-9 && avg[3] == 6;
        }
        assert threeSum(new int[]{-1, 0, 1, 2, -1, -4}, 0).equals(Arrays.asList(Arrays.asList(-1, -1, 2), Arrays.asList(-1, 0, 1)));
        assert threeSumClosest(new int[]{-1, 2, 1, -4}, 1) == 2;
        assert trappedWater(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}) == 6 && trappedByRows(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}) == 6;
        assert trappedWater(new int[]{4, 2, 0, 3, 2, 5}) == 9 && trappedByRows(new int[]{4, 2, 0, 3, 2, 5}) == 9;
        {
            int[][] g = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
            assert rectangleSum(g, 1, 1, 2, 2) == 28 && rectangleSum(g, 0, 0, 0, 0) == 1;
            assert blockSums(g, 1)[0][0] == 12 && blockSums(g, 1)[1][1] == 45;
        }
        assert Arrays.equals(rangeAdd(5, new int[][]{{1, 3, 2}, {2, 4, 3}, {0, 2, -2}}), new long[]{-2, 0, 3, 5, 3});
        assert Arrays.equals(coverCounts(4, new int[][]{{0, 1}, {1, 3}}), new long[]{1, 2, 1, 1});
        {
            int[] px = prefixXor(new int[]{1, 3, 4, 8});
            assert rangeXor(px, 1, 2) == 7 && rangeXor(px, 0, 3) == 14 && px.length == 5;
        }
        assert countSumEquals(new int[]{1, 1, 1}, 2) == 2 && countSumEquals(new int[]{1, 2, 3}, 3) == 2;
        assert longestSumEquals(new int[]{1, -1, 5, -2, 3}, 3) == 4 && longestSumEquals(new int[]{-2, -1, 2, 1}, 1) == 2;
        assert fewestBricksCrossed(new int[][]{{1, 2, 2, 1}, {3, 1, 2}, {1, 3, 2}, {2, 4}, {3, 1, 2}, {1, 3, 1, 1}}) == 2;
        assert Arrays.equals(onesRun(5, i -> new int[]{1, 1, 0, 1, 1}[i]), new long[]{1, 2, 0, 1, 2});
        assert largestPlus(5, new int[][]{{4, 2}}) == 2 && largestPlus(1, new int[][]{{0, 0}}) == 0;
        // rows
        {
            int[] a = {1, 2, 3, 4, 5};
            rotateLeft(a, 2);
            assert Arrays.equals(a, new int[]{3, 4, 5, 1, 2});
            rotateRightBy(a, 2);
            assert Arrays.equals(a, new int[]{1, 2, 3, 4, 5});
            int[] p = {1, 2, 3}, q = {3, 2, 1}, r = {1, 1, 5};
            assert nextPermutation(p) && Arrays.equals(p, new int[]{1, 3, 2});
            assert !nextPermutation(q) && Arrays.equals(q, new int[]{1, 2, 3});
            assert nextPermutation(r) && Arrays.equals(r, new int[]{1, 5, 1});
            int[][] g = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
            rotateClockwise(g);
            assert Arrays.deepEquals(g, new int[][]{{7, 4, 1}, {8, 5, 2}, {9, 6, 3}});
        }
        {
            int[] a = {3, 2, 4, 1};
            int[] copy = a.clone();
            for (int k : pancakeFlips(a)) Layer3.reverseRange(copy, 0, k - 1);
            assert Arrays.equals(copy, new int[]{1, 2, 3, 4});
            assert agreesWithSelection(new int[]{5, 1, 4, 2, 3});
        }
        assert overThird(new int[]{3, 2, 3}).equals(Arrays.asList(3)) && overThird(new int[]{1, 2}).equals(Arrays.asList(1, 2));
        assert overHalf(new int[]{2, 2, 1, 1, 1, 2, 2}) == 2;
        assert Arrays.equals(productExceptSelfInts(new int[]{1, 2, 3, 4}), new int[]{24, 12, 8, 6});
        assert maximumSwap(2736) == 7236 && maximumSwap(9973) == 9973 && maximumSwap(1993) == 9913;
        // intervals
        assert Arrays.deepEquals(insertInterval(new int[][]{{1, 3}, {6, 9}}, new int[]{2, 5}), new int[][]{{1, 5}, {6, 9}});
        assert Arrays.deepEquals(insertInterval(new int[][]{{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}}, new int[]{4, 8}), new int[][]{{1, 2}, {3, 10}, {12, 16}});
        assert fewestRemovals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}) == 1 && fewestRemovals(new int[][]{{1, 2}, {1, 2}, {1, 2}}) == 2;
        assert fewestArrows(new int[][]{{10, 16}, {2, 8}, {1, 6}, {7, 12}}) == 2 && fewestArrows(new int[][]{{1, 2}, {3, 4}, {5, 6}, {7, 8}}) == 4;
        assert !canAttendAll(new int[][]{{0, 30}, {5, 10}, {15, 20}}) && canAttendAll(new int[][]{{7, 10}, {2, 4}});
        assert Arrays.equals(firstCommonSlot(new int[][]{{10, 50}, {60, 120}, {140, 210}}, new int[][]{{0, 15}, {60, 70}}, 8), new int[]{60, 68});
        assert firstCommonSlot(new int[][]{{10, 50}, {60, 120}, {140, 210}}, new int[][]{{0, 15}, {60, 70}}, 12) == null;
        // halving searches
        assert Arrays.equals(equalRange(new int[]{5, 7, 7, 8, 8, 10}, 8), new int[]{3, 4}) && Arrays.equals(equalRange(new int[]{5, 7, 7, 8, 8, 10}, 6), new int[]{-1, -1});
        assert rotationPoint(new int[]{4, 5, 6, 7, 0, 1, 2}) == 4 && rotatedMin(new int[]{3, 4, 5, 1, 2}) == 1 && rotatedMin(new int[]{11, 13, 15, 17}) == 11;
        assert searchRotated(new int[]{4, 5, 6, 7, 0, 1, 2}, 0) == 4 && searchRotated(new int[]{4, 5, 6, 7, 0, 1, 2}, 3) == -1;
        assert insertPosition(new int[]{1, 3, 5, 6}, 5) == 2 && insertPosition(new int[]{1, 3, 5, 6}, 2) == 1 && insertPosition(new int[]{1, 3, 5, 6}, 7) == 4;
        assert smallestEnough(0, 100, x -> x * x >= 50) == 8 && largestStillOk(0, 100, x -> x * x <= 50) == 7;
        assert piecesNeeded(new int[]{7, 2, 5, 10, 8}, 18) == 2 && piecesNeeded(new int[]{7, 2, 5, 10, 8}, 17) == 3;
        assert leastCapacity(new int[]{7, 2, 5, 10, 8}, 2) == 18 && leastCapacity(new int[]{1, 2, 3, 4, 5}, 2) == 9;
        assert kClosest(new int[]{1, 2, 3, 4, 5}, 4, 3).equals(Arrays.asList(1, 2, 3, 4)) && kClosest(new int[]{1, 2, 3, 4, 5}, 4, -1).equals(Arrays.asList(1, 2, 3, 4));
        // sorting and selecting
        assert Arrays.equals(countingSort(new int[]{3, -1, 2, -1, 0}, -1, 3), new int[]{-1, -1, 0, 2, 3});
        assert kthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2) == 5 && kthLargest(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4) == 4;
        {
            KthLargestStream k = new KthLargestStream(3, new int[]{4, 5, 8, 2});
            assert k.add(3) == 4 && k.add(5) == 5 && k.add(10) == 5 && k.add(9) == 8 && k.add(4) == 8;
        }
        assert countInversions(new int[]{2, 4, 1, 3, 5}) == 3 && countInversions(new int[]{5, 2, 6, 1}) == 4;
        assert Arrays.equals(smallerAfter(new int[]{5, 2, 6, 1}), new int[]{2, 1, 1, 0}) && Arrays.equals(smallerAfter(new int[]{-1, -1}), new int[]{0, 0});
        assert byFrequency("tree").equals("eert") && byFrequency("Aabb").equals("bbAa");
        {
            int[] w = wiggleStrict(new int[]{1, 5, 1, 1, 6, 4});
            assert isWiggle(w, true) && w.length == 6;
            int[] v = {3, 5, 2, 1, 6, 4};
            wiggleLoose(v);
            assert isWiggle(v, false) && !isWiggle(new int[]{1, 2, 3}, false);
        }
        assert medianDistance(new int[]{1, 2, 3}) == 2 && medianDistance(new int[]{1, 10, 2, 9}) == 16;
        // lists
        assert Arrays.equals(Layer1.toArray(reverseRecursive(Layer1.list(1, 2, 3, 4, 5))), new int[]{5, 4, 3, 2, 1}) && reverseRecursive(null) == null;
        assert agreesWithIterative(1, 2, 3) && agreesWithIterative();
        assert Arrays.equals(Layer1.toArray(reverseInGroups(Layer1.list(1, 2, 3, 4, 5), 2)), new int[]{2, 1, 4, 3, 5});
        assert Arrays.equals(Layer1.toArray(reverseInGroups(Layer1.list(1, 2, 3, 4, 5), 3)), new int[]{3, 2, 1, 4, 5});
        assert Arrays.equals(Layer1.toArray(reverseSection(Layer1.list(1, 2, 3, 4, 5), 2, 4)), new int[]{1, 4, 3, 2, 5});
        {
            Layer1.ListNode h = Layer1.list(3, 2, 0, -4);
            h.next.next.next.next = h.next;
            assert loopStart(h) == h.next && loopLength(h) == 3;
            assert loopStart(Layer1.list(1, 2)) == null && loopLength(Layer1.list(1, 2)) == 0;
        }
        {
            Layer1.ListNode[] k1 = {Layer1.list(1, 4, 5), Layer1.list(1, 3, 4), Layer1.list(2, 6)};
            Layer1.ListNode[] k2 = {Layer1.list(1, 4, 5), Layer1.list(1, 3, 4), Layer1.list(2, 6)};
            assert Arrays.equals(Layer1.toArray(mergeK(k1)), new int[]{1, 1, 2, 3, 4, 4, 5, 6});
            assert Arrays.equals(Layer1.toArray(mergeKByPairs(k2)), new int[]{1, 1, 2, 3, 4, 4, 5, 6}) && mergeK(new Layer1.ListNode[0]) == null;
        }
        assert Arrays.equals(Layer1.toArray(mergeSortList(Layer1.list(4, 2, 1, 3))), new int[]{1, 2, 3, 4});
        {
            Layer1.ListNode h = Layer1.list(1, 2, 3, 4, 5);
            reorder(h);
            assert Arrays.equals(Layer1.toArray(h), new int[]{1, 5, 2, 4, 3});
        }
        {
            RNode a = new RNode(7), b = new RNode(13), c = new RNode(11);
            a.next = b; b.next = c; b.random = a; c.random = c;
            RNode copy = copyRandomList(a);
            assert copy != a && copy.val == 7 && copy.next.random == copy && copy.next.next.random == copy.next.next && copy.random == null;
        }
        {
            LRUCache cache = new LRUCache(2);
            cache.put(1, 1); cache.put(2, 2);
            assert cache.get(1) == 1;
            cache.put(3, 3);
            assert cache.get(2) == -1;
            cache.put(4, 4);
            assert cache.get(1) == -1 && cache.get(3) == 3 && cache.get(4) == 4;
        }
        {
            MaxStack st = new MaxStack();
            st.push(5); st.push(1); st.push(5);
            assert st.top() == 5 && st.popMax() == 5 && st.top() == 1 && st.peekMax() == 5 && st.pop() == 1 && st.top() == 5;
        }
        // stacks
        assert String.join(" ", toPostfix("3+4*2/(1-5)")).equals("3 4 2 * 1 5 - / +");
        assert evaluate("3+4*2/(1-5)") == 1 && evaluate("(1+(4+5+2)-3)+(6+8)") == 23 && evaluate(" 2-1 + 2 ") == 3;
        assert decode("3[a2[c]]").equals("accaccacc") && decode("2[abc]3[cd]ef").equals("abcabccdcdcdef");
        assert Arrays.equals(nextSmallerValue(new int[]{4, 2, 3, 1}), new int[]{2, 1, 1, -1});
        assert largestRectangle(new int[]{2, 1, 5, 6, 2, 3}) == 10 && largestRectangle(new int[]{2, 4}) == 4;
        assert sumOfMinimums(new int[]{3, 1, 2, 4}) == 17 && sumOfMinimums(new int[]{11, 81, 94, 43, 3}) == 444;
        assert Arrays.equals(daysUntilWarmer(new int[]{73, 74, 75, 71, 69, 72, 76, 73}), new int[]{1, 1, 4, 2, 1, 1, 0, 0});
        {
            StockSpanner sp = new StockSpanner();
            int[] got = new int[7], prices = {100, 80, 60, 70, 60, 75, 85};
            for (int i = 0; i < 7; i++) got[i] = sp.next(prices[i]);
            assert Arrays.equals(got, new int[]{1, 1, 1, 2, 1, 4, 6}) && Arrays.equals(spans(prices), got);
        }
        assert has132(new int[]{3, 1, 4, 2}) && !has132(new int[]{1, 2, 3, 4}) && has132(new int[]{-1, 3, 2, 0});
        assert Arrays.equals(survivors(new int[]{5, 10, -5}), new int[]{5, 10}) && survivors(new int[]{8, -8}).length == 0 && Arrays.equals(survivors(new int[]{10, 2, -5}), new int[]{10});
        assert dropEqualPairs("abbaca").equals("ca") && dropEqualPairs("azxxzy").equals("ay");
        assert fewestToBalance("())") == 1 && fewestToBalance("(((") == 3 && fewestToBalance("()") == 0;
        // queues
        {
            List<List<Integer>> adj = Layer2.adjacency(5, new int[][]{{0, 1}, {1, 2}, {0, 3}}, false);
            assert Arrays.equals(bfsDistances(adj, 0), new int[]{0, 1, 2, 1, -1}) && Arrays.equals(bfsDistances(adj, 2, 3), new int[]{1, 1, 0, 0, -1});
            int[][] g = {{0, 0, 0}, {0, 1, 0}, {1, 1, 1}};
            int[][] d = gridDistances(3, 3, (r, c) -> true, new int[][]{{0, 0}, {1, 0}, {0, 1}, {0, 2}, {1, 2}});
            assert d[1][1] == 1 && d[2][1] == 2;
            assert g[2][2] == 1 && gridDistances(2, 2, (r, c) -> !(r == 0 && c == 1), new int[][]{{0, 0}})[0][1] == -1;
        }
        {
            SnakeGame game = new SnakeGame(3, 2, new int[][]{{1, 2}, {0, 1}});
            int[] got = {game.move('R'), game.move('D'), game.move('R'), game.move('U'), game.move('L'), game.move('U')};
            assert Arrays.equals(got, new int[]{0, 0, 1, 1, 2, -1});
        }
        // trees by levels
        {
            Layer2.TreeNode t = Layer2.tree(3, 9, 20, null, null, 15, 7);
            assert zigzagLevels(t).equals(Arrays.asList(Arrays.asList(3), Arrays.asList(20, 9), Arrays.asList(15, 7)));
            assert rightView(Layer2.tree(1, 2, 3, null, 5, null, 4)).equals(Arrays.asList(1, 3, 4));
            assert verticalOrder(t).equals(Arrays.asList(Arrays.asList(9), Arrays.asList(3, 15), Arrays.asList(20), Arrays.asList(7)));
            assert verticalOrder(Layer2.tree(1, 2, 3, 4, 6, 5, 7)).equals(Arrays.asList(Arrays.asList(4), Arrays.asList(2), Arrays.asList(1, 5, 6), Arrays.asList(3), Arrays.asList(7)));
            assert minDepthByLevels(t) == 2 && minDepthByLevels(Layer2.tree(2, null, 3, null, 4)) == 3 && minDepthByLevels(null) == 0;
        }
        // trees walked without help
        {
            Layer2.TreeNode t = Layer2.tree(4, 2, 6, 1, 3, 5, 7);
            assert morrisInorder(t).equals(Arrays.asList(1, 2, 3, 4, 5, 6, 7)) && Layer3.inorderValues(t).equals(Arrays.asList(1, 2, 3, 4, 5, 6, 7));
            assert inorderIterative(t).equals(Layer3.inorderValues(t));
            assert preorderIterative(t).equals(Layer3.preorderValues(t));
            assert postorderIterative(t).equals(Layer3.postorderValues(t));
            assert boundary(Layer2.tree(1, null, 2, 3, 4)).equals(Arrays.asList(1, 3, 4, 2));
            assert boundary(Layer2.tree(1, 2, 3, 4, 5, 6, null, null, null, 7, 8, 9, 10)).equals(Arrays.asList(1, 2, 4, 7, 8, 9, 10, 6, 3));
            assert diameter(Layer2.tree(1, 2, 3, 4, 5)) == 3 && diameter(Layer2.tree(1, 2)) == 1 && depthAgrees(t);
            assert isSymmetric(Layer2.tree(1, 2, 2, 3, 4, 4, 3)) && !isSymmetric(Layer2.tree(1, 2, 2, null, 3, null, 3));
            assert hasSubtree(Layer2.tree(3, 4, 5, 1, 2), Layer2.tree(4, 1, 2)) && !hasSubtree(Layer2.tree(3, 4, 5, 1, 2, null, null, null, null, 0), Layer2.tree(4, 1, 2));
        }
        {
            Layer2.TreeNode t = Layer2.tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1);
            assert hasPathSum(t, 22) && !hasPathSum(t, 100) && !hasPathSum(null, 0);
            List<List<Integer>> paths = pathsWithSum(t, 22);
            assert paths.equals(Arrays.asList(Arrays.asList(5, 4, 11, 2), Arrays.asList(5, 8, 4, 5))) && pathTotal(paths.get(1)) == 22;
            List<List<Integer>> got = new ArrayList<>();
            pathsFrom(t, 26, new ArrayList<>(), got);
            assert got.equals(Arrays.asList(Arrays.asList(5, 8, 13)));
        }
        assert goodNodes(Layer2.tree(3, 1, 4, 3, null, 1, 5)) == 4 && goodNodesFrom(Layer2.tree(3, 3, null, 4, 2), 0) == 3;
        {
            Layer2.TreeNode t = Layer2.tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
            assert lca(t, 5, 1).val == 3 && lca(t, 5, 4).val == 5 && lca(t, 7, 8).val == 3;
        }
        assert coinMoves(Layer2.tree(3, 0, 0)) == 2 && coinMoves(Layer2.tree(0, 3, 0)) == 3;
        // search trees
        {
            Layer2.TreeNode good = Layer2.tree(5, 3, 7, 2, 4, 6, 8), bad = Layer2.tree(5, 1, 4, null, null, 3, 6);
            assert validBST(good) && !validBST(bad) && inRange(good, 1, 9) && !inRange(good, 3, 9);
            assert boundsAgreeWithInorder(good) && boundsAgreeWithInorder(bad);
            assert kthSmallest(good, 1) == 2 && kthSmallest(good, 4) == 5;
            Layer2.TreeNode t = Layer2.tree(6, 2, 8, 0, 4, 7, 9, null, null, 3, 5);
            assert bstLCA(t, 2, 8).val == 6 && bstLCA(t, 2, 4).val == 2 && bstLCA(t, 3, 5).val == 4;
            assert successor(good, 4).val == 5 && successor(good, 8) == null && successor(good, 5).val == 6;
            assert predecessor(good, 6).val == 5 && predecessor(good, 2) == null;
        }
        {
            Layer2.TreeNode b = balancedBST(new int[]{-10, -3, 0, 5, 9});
            assert Layer3.inorderValues(b).equals(Arrays.asList(-10, -3, 0, 5, 9)) && Layer2.height(b) == 3;
            assert Layer3.inorderValues(balancedFrom(new int[]{1, 2, 3}, 0, 2)).equals(Arrays.asList(1, 2, 3)) && balancedFrom(new int[0], 0, -1) == null;
            Layer2.TreeNode want = Layer2.tree(3, 9, 20, null, null, 15, 7);
            assert Layer3.sameTree(fromPreIn(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7}), want);
            assert Layer3.sameTree(fromInPost(new int[]{9, 3, 15, 20, 7}, new int[]{9, 15, 7, 20, 3}), want);
            int[] pre = {8, 5, 1, 7, 10, 12};
            assert Layer3.sameTree(bstFromPreorder(pre), Layer2.tree(8, 5, 10, 1, 7, null, 12)) && Layer3.sameTree(bstByInserts(pre), bstFromPreorder(pre));
        }
        {
            Layer2.TreeNode t = Layer2.tree(1, 2, 3, null, null, 4, 5);
            assert serialize(t).equals("1,2,#,#,3,4,#,#,5,#,#") && Layer3.sameTree(deserialize(serialize(t)), t) && preorderOfSerialized(t);
            assert deserialize("#") == null;
        }
        assert rangeSumBST(Layer2.tree(10, 5, 15, 3, 7, null, 18), 7, 15) == 32;
        assert Layer3.levelValues(trimBST(Layer2.tree(3, 0, 4, null, 2, null, null, 1), 1, 3)).equals(Arrays.asList(Arrays.asList(3), Arrays.asList(2), Arrays.asList(1)));
        assert closestValue(Layer2.tree(4, 2, 5, 1, 3), 3.714286) == 4 && closestValue(Layer2.tree(4, 2, 5, 1, 3), 3.5) == 3;
        {
            Layer2.TreeNode t = Layer2.tree(1, 2, 5, 3, 4, null, 6);
            flatten(t);
            assert rightChain(t).equals(Arrays.asList(1, 2, 3, 4, 5, 6)) && t.left == null;
            Layer2.TreeNode g = Layer2.tree(4, 1, 6, 0, 2, 5, 7);
            greaterTree(g);
            assert Layer3.inorderValues(g).equals(Arrays.asList(25, 25, 24, 22, 18, 13, 7));
        }
        // answers for every node
        assert Arrays.equals(sumOfDistances(6, new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}, {2, 5}}), new long[]{8, 12, 6, 10, 10, 10});
        {
            Layer2.TreeNode t = Layer2.tree(1, 2, 3);
            assert subtreeSums(t).get(t) == 6L && subtreeSums(t).get(t.left) == 2L;
            assert sameUpToSwaps(Layer2.tree(1, 2, 3, 4), Layer2.tree(1, 3, 2, null, null, null, 4)) && !sameUpToSwaps(Layer2.tree(1, 2), Layer2.tree(1, 3));
            assert repeatedSubtrees(Layer2.tree(1, 2, 3, 4, null, 2, 4, null, null, 4)) == 2;
            assert shapeCode(Layer2.tree(1), false, null).equals("(1()())") && codeHash("(1()())") == Layer1.prefixHashes("(1()())")[7];
            int[][] tour = eulerTour(Layer2.adjacency(5, new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}}, false), 0);
            assert Arrays.equals(tour[0], new int[]{0, 1, 4, 2, 3}) && Arrays.equals(tour[1], new int[]{4, 3, 4, 2, 3}) && tourIsPreorder(t);
        }
        // balanced trees
        {
            Layer2.TreeNode t = avlOf(1, 2, 3, 4, 5, 6, 7);
            assert Layer2.height(t) == 3 && Layer3.isBST(t) && t.val == 4;
            Map<Layer2.TreeNode, Integer> h = new HashMap<>();
            Layer2.TreeNode r = avlInsert(h, null, 2);
            r = avlInsert(h, r, 1);
            assert avlHeight(h, r) == 2 && avlHeight(h, null) == 0 && avlFix(h, r) == r;
            Layer2.TreeNode chain = new Layer2.TreeNode(3, new Layer2.TreeNode(2, new Layer2.TreeNode(1), null), null);
            Map<Layer2.TreeNode, Integer> h2 = new HashMap<>();
            Layer3.postorder(chain, 0, (x, a, b) -> { h2.put(x, 1 + Math.max(a, b)); return 1 + Math.max(a, b); });
            Layer2.TreeNode turned = rotateRightAt(h2, chain);
            assert turned.val == 2 && avlHeight(h2, turned) == 2 && rotateLeftAt(h2, turned).val == 3;
        }
        {
            Treap tp = new Treap(7);
            for (int i = 1; i <= 200; i++) tp.add(i);
            tp.add(50);
            assert tp.size == 200 && tp.contains(123) && !tp.contains(0) && treapHeapOrdered(tp.root);
            assert tp.height(tp.root) < 40 && smallestPriority(tp.root) == tp.root.priority;
        }
        {
            int[] a = {1, 5, 2, 6, 3, 7, 4};
            PersistentCounts pc = new PersistentCounts(a);
            assert pc.kthSmallest(1, 4, 2) == 3 && pc.kthSmallest(2, 5, 3) == 6 && pc.kthSmallest(0, 6, 1) == 1 && pc.countInVersion(4) == 4;
            assert kthByPlainTree(a, 1, 4, 2) == 3 && kthByPlainTree(a, 2, 5, 3) == pc.kthSmallest(2, 5, 3);
        }
        {
            Layer2.TreeNode c = cartesianTree(new int[]{3, 2, 1, 6, 0, 5});
            assert c.val == 6 && c.left.val == 3 && c.right.val == 5 && Layer3.inorderValues(c).equals(Arrays.asList(3, 2, 1, 6, 0, 5));
        }
        // graphs
        {
            List<List<Integer>> adj = Layer2.adjacency(6, new int[][]{{0, 1}, {0, 2}, {1, 3}, {4, 5}}, false);
            assert dfsOrder(adj, 0).equals(Arrays.asList(0, 1, 3, 2)) && components(adj) == 2;
            List<Integer> order = new ArrayList<>();
            dfsFrom(adj, 4, new boolean[6], order);
            assert order.equals(Arrays.asList(4, 5));
            assert islands("11110", "11010", "11000", "00000") == 1 && islands("11000", "11000", "00100", "00011") == 3;
            char[][] g = {"11".toCharArray(), "01".toCharArray()};
            sink(g, 0, 0);
            assert g[1][1] == '0';
        }
        {
            long[][] d = allPairs(4, new int[][]{{0, 1, 3}, {1, 2, 1}, {2, 3, 7}, {0, 3, 15}}, false);
            assert d[0][3] == 11 && d[3][0] == 11 && d[1][3] == 8 && allPairs(2, new int[0][], true)[0][1] == Layer3.unreachable();
        }
        {
            int[][] f = {{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}};
            assert cheapestWithStops(4, f, 0, 3, 1) == 700 && cheapestWithStops(4, f, 0, 3, 2) == 400 && cheapestWithStops(4, f, 3, 0, 5) == -1;
        }
        {
            int[][] e = {{0, 1, 1}, {1, 2, 1}, {2, 3, 2}, {0, 3, 2}, {0, 4, 3}, {3, 4, 3}, {1, 4, 6}};
            assert prim(5, e) == 7 && prim(5, e) == Layer3.kruskal(5, e) && prim(3, new int[][]{{0, 1, 1}}) == -1;
            assert criticalEdges(5, e).equals(Arrays.asList(Arrays.asList(0, 1), Arrays.asList(2, 3, 4, 5)));
            assert criticalEdges(4, new int[][]{{0, 1, 1}, {1, 2, 1}, {2, 3, 1}, {0, 3, 1}}).equals(Arrays.asList(Arrays.asList(), Arrays.asList(0, 1, 2, 3)));
        }
        assert largestFactorGroup(new int[]{4, 6, 15, 35}) == 4 && largestFactorGroup(new int[]{20, 50, 9, 63}) == 2 && largestFactorGroup(new int[]{2, 3, 6, 7, 4, 12, 21, 39}) == 8;
        assert canMeasure(3, 5, 4) && !canMeasure(2, 6, 5) && canMeasure(1, 2, 3) && gcdRouteAgrees(12, 18);
        // tables and memos
        assert fibMemo(50) == 12586269025L && fibMemo(0) == 0 && memoAgreesWithLoop(30);
        assert minJumps(new int[]{2, 3, 1, 1, 4}) == 2 && minJumps(new int[]{2, 3, 0, 1, 4}) == 2 && minJumps(new int[]{0}) == 0 && jumpsAgree(new int[]{1, 1, 1, 1});
        assert maxProduct(new int[]{2, 3, -2, 4}) == 6 && maxProduct(new int[]{-2, 0, -1}) == 0 && maxProduct(new int[]{-2, 3, -4}) == 24;
        assert positiveAgreesWithKadane(new int[]{1, 2, 3});
        assert nthUgly(10) == 12 && nthUgly(1) == 1 && Arrays.equals(uglyNumbers(6, new int[]{2, 7, 13, 19}), new long[]{1, 2, 4, 7, 8, 13}) && mergeAgrees(30);
        assert knapsackTable(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7) == 9 && tableAgreesWithMemo(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7);
        assert subsetSumReachable(new int[]{3, 34, 4, 12, 5, 2}, 9)[9] && !subsetSumReachable(new int[]{3, 34, 4, 12, 5, 2}, 30)[30];
        assert bestSingleTrade(new int[]{7, 1, 5, 3, 6, 4}) == 5 && bestSingleTrade(new int[]{7, 6, 4, 3, 1}) == 0 && bestSingleTrade(new int[]{1}) == 0;
        assert !wins(4) && wins(5) && wins(1) && !wins(8);
        assert bestScoreDifference(new int[]{1, 5, 2}) == -2 && bestScoreDifference(new int[]{1, 5, 233, 7}) == 222 && bestScoreDifference(new int[]{2, 4}) == 2;
        assert minOpsNonDecreasing(new int[]{5, 4, 3, 2, 1}) == 6 && minOpsNonDecreasing(new int[]{3, 2, -1, 2, 11}) == 4;
        assert minOpsIncreasing(new int[]{1, 1, 1}) == 2 && minOpsByTable(new int[]{5, 4, 3, 2, 1}, 6) == 6;
        assert canPartition(new int[]{1, 5, 11, 5}) && !canPartition(new int[]{1, 2, 3, 5}) && reachableSums(new int[]{2, 3}).get(5) && !reachableSums(new int[]{2, 3}).get(4);
        assert reachableMask(new int[]{1, 2}) == 0b1111 && maskAgrees(new int[]{1, 5, 11, 5}, 11);
        assert closestSubsetSum(new int[]{5, -7, 3, 5}, 6) == 0 && closestSubsetSum(new int[]{7, -9, 15, -2}, -5) == 1 && closestSubsetSum(new int[]{1, 2, 3}, -7) == 7;
        assert halfSums(new int[]{1, 2}, 0, 2).length == 4 && countSubsetsWithSum(new int[]{1, 2, 3, 4}, 5) == 2 && countSubsetsWithSum(new int[]{1, 1, 1}, 2) == 3;
        assert countWalks(new int[][]{{0, 1}, {1, 0}}, 0, 0, 4, 1000) == 1 && countWalks(new int[][]{{1, 1}, {1, 0}}, 0, 1, 5, 1000) == 5;
        assert stepsByMatrix(5, 1000) == 8 && matrixAgreesWithTable(20);
        assert longestChainSorted(new int[][]{{5, 4}, {6, 4}, {6, 7}, {2, 3}}) == 3 && longestChainSorted(new int[][]{{1, 1}, {1, 1}, {1, 1}}) == 1;
        {
            List<Integer> outs = new ArrayList<>();
            fillColumn(2, 0, 0, 0, outs);
            assert outs.size() == 2 && outs.contains(3) && outs.contains(0);
        }
        assert dominoTilings(2, 3) == 3 && dominoTilings(3, 2) == 3 && dominoTilings(4, 4) == 36 && dominoTilings(3, 3) == 0;
        assert tilingsByBacktracking(4, 4) == 36 && tilingsByBacktracking(2, 3) == dominoTilings(2, 3);
        {
            double[] start = {0.6, 0.4};
            double[][] move = {{0.7, 0.3}, {0.4, 0.6}}, emit = {{0.5, 0.4, 0.1}, {0.1, 0.3, 0.6}};
            assert Arrays.equals(viterbi(start, move, emit, new int[]{0, 1, 2}), new int[]{0, 0, 1});
        }
        assert Arrays.equals(bitCounts(5), new int[]{0, 1, 1, 2, 1, 2}) && bitCounts(0).length == 1;
        assert allValues("2-1-1").equals(Arrays.asList(0, 2)) && allValues("2*3-4*5").equals(Arrays.asList(-34, -14, -10, -10, 10));
        assert splitCount(3) == 5 && splitCount(0) == 1 && allValues("2*3-4*5").size() == splitCount(3);
        // choices tried and undone
        assert uniquePermutations(new int[]{1, 1, 2}).size() == 3 && uniquePermutations(new int[]{1, 2, 3}).size() == 6 && agreesWithLayer3(1, 1, 2, 2);
        assert combinationSumOnce(new int[]{10, 1, 2, 7, 6, 1, 5}, 8).equals(Arrays.asList(Arrays.asList(1, 1, 6), Arrays.asList(1, 2, 5), Arrays.asList(1, 7), Arrays.asList(2, 6)));
        assert palindromeCuts("aab").equals(Arrays.asList(Arrays.asList("a", "a", "b"), Arrays.asList("aa", "b"))) && palindromeCuts("a").size() == 1;
        assert kthPermutation(3, 3).equals("213") && kthPermutation(4, 9).equals("2314") && kthAgreesWithList(4, 17);
        assert queensCount(8) == 92 && queensCount(4) == 2 && queensCount(3) == 0;
        // greedy counts
        assert leastIntervals("AAABBB".toLowerCase(), 2) == 8 && leastIntervals("aaabbb", 0) == 6 && leastIntervals("aaaaaabcdefg", 2) == 16;
        {
            String r = reorganize("aab");
            assert r.length() == 3 && noEqualNeighbours(r) && reorganize("aaab").isEmpty() && noEqualNeighbours(reorganize("vvvlo"));
            assert !noEqualNeighbours("aa");
        }
        // lookups by hashing
        assert Arrays.equals(twoSum(new int[]{2, 7, 11, 15}, 9), new int[]{0, 1}) && Arrays.equals(twoSum(new int[]{3, 3}, 6), new int[]{0, 1}) && twoSum(new int[]{1, 2}, 7) == null;
        assert firstUniqueIndex("leetcode") == 0 && firstUniqueIndex("loveleetcode") == 2 && firstUniqueIndex("aabb") == -1;
        assert isHappy(19) && !isHappy(2) && squareDigitSum(19) == 82 && walkLoops(2);
        {
            RandomizedSet rs = new RandomizedSet(1);
            assert rs.insert(1) && !rs.remove(2) && rs.insert(2) && rs.getRandom() >= 1 && rs.remove(1) && !rs.insert(2) && rs.getRandom() == 2;
            KeySet ks = new KeySet();
            assert ks.add("a") && !ks.add("a") && ks.contains("a") && ks.remove("a") && !ks.contains("a") && ks.size() == 0;
        }
        assert hasDuplicate(new int[]{1, 2, 3, 1}) && !hasDuplicate(new int[]{1, 2, 3, 4}) && distinctCount(new int[]{1, 1, 2, 3, 3}) == 3;
        assert fourSumCount(new int[]{1, 2}, new int[]{-2, -1}, new int[]{-1, 2}, new int[]{0, 2}) == 2 && pairSumsSlow(new int[]{1, 2, 3, 4}, 5) == 2;
        // text by hashing and tables
        assert repeatedWindows("AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT", 10).equals(Arrays.asList("AAAAACCCCC", "CCCCCAAAAA")) && repeatedWindows("AAAAAAAAAAAAA", 10).equals(Arrays.asList("AAAAAAAAAA"));
        assert rabinKarp("hello", "ll") == 2 && rabinKarp("aaaaa", "bba") == -1;
        assert Arrays.equals(borders("aabaaab"), new int[]{0, 1, 0, 1, 2, 2, 3}) && kmpFind("ababcabcabababd", "ababd").equals(Arrays.asList(10));
        assert kmpFind("aaaa", "aa").equals(Arrays.asList(0, 1, 2)) && kmpAgrees("abracadabra", "abra");
        assert Arrays.equals(zArray("aabxaab"), new int[]{7, 1, 0, 0, 3, 1, 0}) && zFind("sadbutsad", "but") == 3 && zAgrees("leetcode", "leeto");
        assert reverseWords("the sky is blue").equals("blue is sky the") && reverseWords("  hello world  ").equals("world hello") && reverseWords("a good   example").equals("example good a");
        assert isAnagram("anagram", "nagaram") && !isAnagram("rat", "car");
        assert groupAnagrams("eat", "tea", "tan", "ate", "nat", "bat").equals(Arrays.asList(Arrays.asList("eat", "tea", "ate"), Arrays.asList("tan", "nat"), Arrays.asList("bat")));
        {
            List<int[]> pp = palindromePairs("abcd", "dcba", "lls", "s", "sssll");
            Set<String> got = new HashSet<>();
            for (int[] p : pp) got.add(p[0] + "," + p[1]);
            assert got.equals(new HashSet<>(Arrays.asList("0,1", "1,0", "3,2", "2,4"))) && palindromePairs("a", "").size() == 2;
        }
        {
            WordFilter wf = new WordFilter("apple", "ape", "maple");
            assert wf.find("a", "e") == 1 && wf.find("ap", "le") == 0 && wf.find("m", "e") == 2 && wf.find("b", "") == -1;
        }
        assert lexicalOrder(13).equals(Arrays.asList(1, 10, 11, 12, 13, 2, 3, 4, 5, 6, 7, 8, 9)) && lexicalOrder(2).equals(Arrays.asList(1, 2)) && lexicalAgreesWithSort(250);
        assert canFormPalindrome("carerac") && !canFormPalindrome("code") && longestPalindromeFromLetters("abccccdd") == 7 && longestPalindromeFromLetters("Aa") == 1;
        // counting and number theory
        assert inverseByFermat(3, 11) == 4 && inverseByFermat(3, 12) == -1 && fermatAgreesWithEuclid(10, 1_000_000_007L);
        assert choose(5, 2) == 10 && choose(30, 15) == 155117520L && choose(3, 4) == 0 && chooseTable(4)[4][2] == 6 && chooseByColumn(30, 15) == 155117520L;
        {
            Binomial bin = new Binomial(100, Layer1.MOD);
            assert bin.choose(20, 10) == 184756 && bin.choose(5, 7) == 0 && bin.choose(100, 50) == Layer1.mod(538992043L, Layer1.MOD);
        }
        assert rankOf("bac") == 2 && rankOf("baa") == 2 && rankOf("abc") == 0 && rankOf("cba") == 5;
        assert stirling2(4, 2) == 7 && stirling2(5, 3) == 25 && stirling2(0, 0) == 1 && bell(5) == 52;
        {
            long[] a = {1, 2}, b = {3, 4};
            assert Arrays.equals(nttMultiply(a, b), new long[]{3, 10, 8}) && nttAgreesWithFft(new long[]{1, 2, 3}, new long[]{4, 5, 6});
            long[] round = {5, 6, 7, 8};
            ntt(round, false);
            ntt(round, true);
            assert Arrays.equals(round, new long[]{5, 6, 7, 8}) && NTT_MOD == 998244353L && NTT_ROOT == 3;
        }
        assert singleOfThree(new int[]{2, 2, 3, 2}) == 3 && singleOfThree(new int[]{0, 1, 0, 1, 0, 1, 99}) == 99 && singleOfThree(new int[]{-2, -2, 1, 1, 1, -4, -2}) == -4;
        assert singleByCounting(new int[]{2, 2, 3, 2}) == 3;
        // structures for repeated questions
        {
            LazyHeap lh = new LazyHeap();
            lh.add(5); lh.add(1); lh.add(3); lh.add(1);
            lh.remove(1);
            assert lh.peek() == 1 && lh.size == 3;
            lh.remove(1);
            assert lh.poll() == 3 && lh.peek() == 5 && lh.size == 1;
            Fenwick f = new Fenwick(5);
            for (int i = 0; i < 5; i++) f.add(i, i + 1);
            f.add(2, 10);
            assert f.prefix(3) == 16 && f.range(1, 3) == 19 && fenwickAgrees(new int[]{3, -1, 4, 1, 5, 9, 2, 6});
            SparseTable st = new SparseTable(new int[]{5, 2, 4, 7, 1, 3});
            assert st.min(0, 2) == 2 && st.min(3, 5) == 1 && st.min(3, 3) == 7 && sparseAgreesWithSegmentTree(new int[]{5, 2, 4, 7, 1, 3, 6});
            SnapshotArray sa = new SnapshotArray(3);
            sa.set(0, 5);
            assert sa.snap() == 0;
            sa.set(0, 6);
            assert sa.get(0, 0) == 5 && sa.get(1, 0) == 0 && sa.snap() == 1 && sa.get(0, 1) == 6 && sa.get(0, 0) == 5;
        }
        // one more look at a few answers, each on its own
        assert windowMax(new int[]{1}, 1)[0] == 1;
        assert windowMin(new int[]{4, 2}, 1)[1] == 2;
        assert trappedWater(new int[]{1, 0, 1}) == 1;
        assert trappedByRows(new int[]{2, 0, 2}) == 2;
        assert countSumEquals(new int[]{0, 0}, 0) == 3;
        assert overHalf(new int[]{1, 2, 3}) == -1;
        assert kthLargest(new int[]{1}, 1) == 1;
        assert countInversions(new int[]{1, 2, 3}) == 0;
        assert largestRectangle(new int[]{1}) == 1;
        assert decode("2[a]").equals("aa");
        assert evaluate("2*(3+4)") == 14;
        assert diameter(null) == 0;
        assert isSymmetric(null);
        assert kthSmallest(Layer2.tree(2, 1, 3), 3) == 3;
        assert rangeSumBST(null, 0, 10) == 0;
        assert components(Layer2.adjacency(3, new int[0][], false)) == 3;
        assert islands("0") == 0;
        assert fibMemo(10) == 55;
        assert maxProduct(new int[]{-3}) == -3;
        assert nthUgly(7) == 8;
        assert bestSingleTrade(new int[]{1, 2}) == 1;
        assert canPartition(new int[]{2, 2});
        assert queensCount(1) == 1;
        assert isHappy(1);
        assert firstUniqueIndex("z") == 0;
        assert reverseWords("x").equals("x");
        assert choose(4, 0) == 1;
        assert stirling2(3, 3) == 1;
        assert singleOfThree(new int[]{7}) == 7;
        assert lexicalOrder(1).equals(Arrays.asList(1));
    }
}
