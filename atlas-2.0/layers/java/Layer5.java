// V2 · 2026-12-20 17:28 CST
import java.util.*;
import java.util.function.*;

// Layer 5: layer-4 blocks stacked two deep. A window rides inside a halving search, a breadth-first walk
// supplies the order for a table, a knapsack row is merged up a tree.
public class Layer5 {

    // A function of three inputs, used to write a recursive helper as a lambda that can call itself.
    public interface Step3<A, B, C, R> { R apply(A a, B b, C c); }

    // ---------------------------------------------------------------- windows with a rule

    // @block I-A0007 Four-sum via two-sum reduction
    // Fix the first value, then the three-sum of layer 4 on the values after it with the target lowered.
    public static List<List<Integer>> fourSum(int[] values, long target) {
        int[] a = Layer1.sort(values.clone());
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < a.length; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            for (List<Integer> t : Layer4.threeSum(Arrays.copyOfRange(a, i + 1, a.length), target - a[i])) {
                List<Integer> q = new ArrayList<>();
                q.add(a[i]);
                q.addAll(t);
                out.add(q);
            }
        }
        return out;
    }

    // @block I-A0010 Longest subarray with at most K distinct
    // Counts of values in the window; the window is valid while at most k values have a nonzero count.
    public static int longestAtMostKDistinct(int[] a, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        return Layer4.longestValid(a.length,
            i -> count.merge(a[i], 1, Integer::sum),
            i -> { if (count.merge(a[i], -1, Integer::sum) == 0) count.remove(a[i]); },
            () -> count.size() <= k);
    }
    // Windows with exactly k distinct values: at most k minus at most k - 1.
    public static long countAtMostKDistinct(int[] a, int k) {
        Map<Integer, Integer> count = new HashMap<>();
        return Layer4.countValidWindows(a.length,
            i -> count.merge(a[i], 1, Integer::sum),
            i -> { if (count.merge(a[i], -1, Integer::sum) == 0) count.remove(a[i]); },
            () -> count.size() <= k);
    }
    public static long countExactlyKDistinct(int[] a, int k) { return Layer5.countAtMostKDistinct(a, k) - Layer5.countAtMostKDistinct(a, k - 1); }

    // @block I-A0011 Minimum window containing target
    // Count how many needed letters the window still lacks; shrink from the left while it lacks none.
    public static String minWindow(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int[] missing = {t.length()}, best = {Integer.MAX_VALUE, 0}, left = {0};
        for (int right = 0; right < s.length(); right++) {
            if (need[s.charAt(right)]-- > 0) missing[0]--;
            while (missing[0] == 0) {
                if (right - left[0] + 1 < best[0]) { best[0] = right - left[0] + 1; best[1] = left[0]; }
                if (++need[s.charAt(left[0]++)] > 0) missing[0]++;
            }
        }
        return best[0] == Integer.MAX_VALUE ? "" : s.substring(best[1], best[1] + best[0]);
    }
    // Its length is what the shortest-valid window of layer 4 finds with the same counts.
    public static int minWindowLength(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int[] missing = {t.length()};
        return Layer4.shortestValid(s.length(),
            i -> { if (need[s.charAt(i)]-- > 0) missing[0]--; },
            i -> { if (++need[s.charAt(i)] > 0) missing[0]++; },
            () -> missing[0] == 0);
    }

    // @block I-A0014 Subarrays with product less than K
    // Every stretch inside a good window is good, so count windows by their right ends. Positive values only.
    public static long productLessThan(int[] a, long k) {
        if (k <= 1) return 0;
        long[] prod = {1};
        return Layer4.countValidWindows(a.length, i -> prod[0] *= a[i], i -> prod[0] /= a[i], () -> prod[0] < k);
    }

    // @block I-A0015 Max consecutive ones with K flips
    // The longest window holding at most k zeros.
    public static int longestOnesWithFlips(int[] bits, int k) {
        int[] zeros = {0};
        return Layer4.longestValid(bits.length, i -> zeros[0] += bits[i] == 0 ? 1 : 0, i -> zeros[0] -= bits[i] == 0 ? 1 : 0, () -> zeros[0] <= k);
    }

    // @block I-A0017 Longest repeating character replacement
    // A window can be made one letter when its length minus its commonest letter's count is at most k. The best
    // count only needs to grow: a window is only worth more when a letter beats the old best.
    public static int longestAfterReplacements(String s, int k) {
        int[] count = new int[26];
        int best = 0, top = 0, left = 0;
        for (int right = 0; right < s.length(); right++) {
            top = Math.max(top, ++count[Layer0.letterIndex(s.charAt(right))]);
            while (right - left + 1 - top > k) count[Layer0.letterIndex(s.charAt(left++))]--;
            best = (int) Layer2.keepMax(best, right - left + 1);
        }
        return best;
    }
    // The plain check with the honest rule (recount the top each time), using the layer-4 window.
    public static int longestAfterReplacementsSlow(String s, int k) {
        int[] count = new int[26];
        int[] size = {0};
        return Layer4.longestValid(s.length(),
            i -> { count[Layer0.letterIndex(s.charAt(i))]++; size[0]++; },
            i -> { count[Layer0.letterIndex(s.charAt(i))]--; size[0]--; },
            () -> { int top = 0; for (int c : count) top = Math.max(top, c); return size[0] - top <= k; });
    }

    // @block I-A0660 Longest substring without repeats
    // The window is good while no letter in it is counted twice.
    public static int longestNoRepeat(String s) {
        int[] count = new int[128];
        int[] doubles = {0};
        return Layer4.longestValid(s.length(),
            i -> { if (++count[s.charAt(i)] == 2) doubles[0]++; },
            i -> { if (count[s.charAt(i)]-- == 2) doubles[0]--; },
            () -> doubles[0] == 0);
    }

    // @block I-A0705 Anagram search with sliding window
    // A window of the pattern's length keeps letter counts; it is an anagram when the counts match.
    public static List<Integer> anagramStarts(String s, String p) {
        List<Integer> out = new ArrayList<>();
        int k = p.length();
        if (k > s.length()) return out;
        int[] want = Layer3.letterFrequencies(p), have = new int[26];
        for (int i = 0; i < s.length(); i++) {
            have[Layer0.letterIndex(s.charAt(i))]++;
            if (i >= k) have[Layer0.letterIndex(s.charAt(i - k))]--;
            if (i >= k - 1 && Arrays.equals(have, want)) out.add(i - k + 1);
        }
        return out;
    }
    public static boolean startsAreAnagrams(String s, String p) {
        for (int i : Layer5.anagramStarts(s, p)) if (!Layer4.isAnagram(s.substring(i, i + p.length()), p)) return false;
        return true;
    }

    // ---------------------------------------------------------------- sums met through a table

    // @block I-A0022 Prefix sum with hash map
    // A stretch sums to k when two prefix sums differ by k; a table of earlier prefix sums finds the partner.
    public static long stretchesWithSum(int[] a, long k) {
        long[] pre = Layer3.prefix(a);
        Map<Long, Integer> seen = new HashMap<>();
        long count = 0;
        for (long p : pre) { count += seen.getOrDefault(p - k, 0); seen.merge(p, 1, Integer::sum); }
        return count;
    }
    // Stretches whose sum is a multiple of m: prefix sums equal mod m.
    public static long stretchesDivisibleBy(int[] a, int m) {
        long[] pre = Layer3.prefix(a);
        Map<Long, Integer> seen = new HashMap<>();
        long count = 0;
        for (long p : pre) { long r = Layer1.mod(p, m); count += seen.getOrDefault(r, 0); seen.merge(r, 1, Integer::sum); }
        return count;
    }
    // Two-sum is the same lookup on single values instead of prefix sums.
    public static boolean twoSumIsTheSameLookup(int[] a, long target) { return (Layer4.twoSum(a, target) != null) == (Layer4.pairSumsSlow(a, target) > 0); }

    // @block I-A0028 Car pooling via difference array
    // Each trip {people, from, to} adds people on the stops from..to-1; the car fits if no stop goes over.
    public static boolean carFits(int[][] trips, int capacity) {
        int last = 0;
        for (int[] t : trips) last = Math.max(last, t[2]);
        int[][] ups = new int[trips.length][];
        for (int i = 0; i < trips.length; i++) ups[i] = new int[]{trips[i][1], trips[i][2] - 1, trips[i][0]};
        for (long load : Layer4.rangeAdd(last + 1, ups)) if (load > capacity) return false;
        return true;
    }

    // @block I-A0029 Meeting rooms sweep line
    // Turn each meeting into a start event (+1) and an end event (-1), sort with ends before starts at the same
    // time, and keep the running count; its peak is the rooms needed.
    public static int roomsNeeded(int[][] meetings) {
        int[][] events = new int[meetings.length * 2][];
        for (int i = 0; i < meetings.length; i++) { events[2 * i] = new int[]{meetings[i][0], 1}; events[2 * i + 1] = new int[]{meetings[i][1], -1}; }
        Layer2.sortRows(events, Layer2.byColumns(0, 1));
        int open = 0, peak = 0;
        for (int[] e : events) peak = Math.max(peak, open += e[1]);
        return peak;
    }
    // On small whole-number times the difference array of layer 4 gives the same peak.
    public static long roomsByCoverCounts(int[][] meetings, int horizon) {
        int[][] r = new int[meetings.length][];
        for (int i = 0; i < meetings.length; i++) r[i] = new int[]{meetings[i][0], meetings[i][1] - 1};
        long peak = 0;
        for (long c : Layer4.coverCounts(horizon, r)) peak = Math.max(peak, c);
        return peak;
    }

    // @block I-A0166 Shortest subarray with sum at least K
    // Prefix sums in a deque kept rising: pop the front while it is far enough below the current sum (each pop
    // is a candidate answer), and pop the back while it is not below the current sum. Works with negatives.
    public static int shortestSumAtLeast(int[] a, long k) {
        long[] pre = Layer3.prefix(a);
        Layer3.Deque q = new Layer3.Deque();
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < pre.length; i++) {
            while (!q.isEmpty() && pre[i] - pre[q.peekFront()] >= k) best = Math.min(best, i - q.pollFront());
            while (!q.isEmpty() && pre[q.peekBack()] >= pre[i]) q.pollBack();
            q.addBack(i);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }
    // With no negatives the plain shrinking window gives the same answer.
    public static boolean positiveAgreesWithWindow(int[] a, long k) {
        long[] sum = {0};
        int w = Layer4.shortestValid(a.length, i -> sum[0] += a[i], i -> sum[0] -= a[i], () -> sum[0] >= k);
        return (w == 0 ? -1 : w) == Layer5.shortestSumAtLeast(a, k);
    }

    // @block I-A0043 Find duplicate via Floyd cycle
    // Values 1..n in n + 1 boxes: following i -> a[i] from box 0 runs into a loop whose entry is the repeated value.
    public static int findDuplicate(int[] a) {
        Layer1.ListNode[] node = new Layer1.ListNode[a.length];
        for (int i = 0; i < a.length; i++) node[i] = new Layer1.ListNode(i, null);
        for (int i = 0; i < a.length; i++) node[i].next = node[a[i]];
        return Layer4.loopStart(node[0]).val;
    }
    // The same walk with two fingers on the values, no nodes built.
    public static int findDuplicateByValues(int[] a) {
        int slow = a[0], fast = a[a[0]];
        while (slow != fast) { slow = a[slow]; fast = a[a[fast]]; }
        for (slow = 0; slow != fast; ) { slow = a[slow]; fast = a[fast]; }
        return slow;
    }

    // ---------------------------------------------------------------- halving searches put to work

    // @block I-A0064 First and last position
    // The layer-4 bracket of lower and upper bound, checked against the plain bounds.
    public static int[] firstAndLast(int[] sorted, long target) { return Layer4.equalRange(sorted, target); }
    public static boolean bracketAgrees(int[] sorted, long target) {
        int lo = Layer3.lowerBound(sorted, target), hi = Layer3.upperBound(sorted, target) - 1;
        int[] r = Layer5.firstAndLast(sorted, target);
        return lo > hi ? r[0] == -1 : r[0] == lo && r[1] == hi;
    }

    // @block I-A0065 Search in rotated array
    // Find where the rotation starts, then search the one sorted piece that can hold the target.
    public static int searchRotatedPieces(int[] a, int target) {
        int start = Layer4.rotationPoint(a);
        boolean right = target >= a[start] && target <= a[a.length - 1];
        int from = right ? start : 0, to = right ? a.length : start;
        int i = Layer2.binarySearch(Arrays.copyOfRange(a, from, to), target);
        return i < 0 ? -1 : from + i;
    }

    // @block I-A0072 Koko eating bananas
    // The smallest eating speed that clears every pile within h hours: halve on the speed.
    public static long hoursAt(int[] piles, long speed) { long h = 0; for (int p : piles) h += (p + speed - 1) / speed; return h; }
    public static long slowestSpeed(int[] piles, long hours) {
        long top = 1;
        for (int p : piles) top = Math.max(top, p);
        return Layer4.smallestEnough(1, top, s -> Layer5.hoursAt(piles, s) <= hours);
    }

    // @block I-A0073 Split array largest sum
    // Into m stretches with the largest stretch sum as small as possible: the least capacity of layer 4.
    public static long splitLargestSum(int[] a, int m) { return Layer4.leastCapacity(a, m); }
    public static boolean splitFits(int[] a, int m, long cap) { return Layer4.piecesNeeded(a, cap) <= m; }

    // @block I-A0075 Kth smallest in sorted matrix
    // Halve on the value; the staircase walk counts the entries not above it.
    public static long kthInSortedMatrix(int[][] g, long k) {
        int n = g.length;
        return Layer4.smallestEnough(g[0][0], g[n - 1][n - 1], v -> Layer2.countAtMost(g, v) >= k);
    }

    // @block I-A0076 Aggressive cows placement
    // The largest gap that still lets c stalls be chosen: greedily take each stall at least gap past the last.
    public static int stallsAtGap(int[] sorted, long gap) {
        int taken = 1;
        long last = sorted[0];
        for (int x : sorted) if (x - last >= gap) { taken++; last = x; }
        return taken;
    }
    public static long widestGap(int[] stalls, int c) {
        int[] s = Layer1.sort(stalls.clone());
        return Layer4.largestStillOk(0, s[s.length - 1] - s[0], g -> Layer5.stallsAtGap(s, g) >= c);
    }

    // @block I-A0079 Binary search on real numbers
    // Halve a real range for a fixed number of rounds; here the x with f(x) = goal for a rising f.
    public static double solveRising(DoubleUnaryOperator f, double goal, double lo, double hi) {
        for (int round = 0; round < 100; round++) { double mid = (lo + hi) / 2; if (f.applyAsDouble(mid) < goal) lo = mid; else hi = mid; }
        return (lo + hi) / 2;
    }
    // The same on a grid of whole steps with the layer-4 search, scaled by 10^places.
    public static double solveOnGrid(DoubleUnaryOperator f, double goal, long scale) {
        long k = Layer4.smallestEnough(0, 100 * scale, x -> f.applyAsDouble((double) x / scale) >= goal);
        return Layer0.roundTo((double) k / scale, 6);
    }

    // @block I-A0105 Kth smallest pair distance
    // Halve on the distance; the pairs within it are counted by a window over the sorted values.
    public static long pairsWithin(int[] sorted, long d) {
        long count = 0;
        for (int left = 0, right = 0; right < sorted.length; right++) {
            while (sorted[right] - sorted[left] > d) left++;
            count += right - left;
        }
        return count;
    }
    public static long kthPairDistance(int[] values, long k) {
        int[] s = Layer1.sort(values.clone());
        return Layer4.smallestEnough(0, s[s.length - 1] - s[0], d -> Layer5.pairsWithin(s, d) >= k);
    }
    // ---------------------------------------------------------------- sorting and selecting put to work

    // @block I-A0104 Top K frequent elements
    // Count each value, then keep the k most frequent in a small heap; ties go to the smaller value.
    public static List<Integer> topKFrequent(int[] a, int k) {
        Map<Integer, Integer> f = Layer3.frequencies(a);
        PriorityQueue<Integer> keep = Layer1.heap((x, y) -> !f.get(x).equals(f.get(y)) ? f.get(x) - f.get(y) : y - x);
        for (int v : f.keySet()) { keep.add(v); if (keep.size() > k) keep.poll(); }
        List<Integer> out = new ArrayList<>(keep);
        out.sort((x, y) -> !f.get(x).equals(f.get(y)) ? f.get(y) - f.get(x) : x - y);
        return out;
    }
    // The k-th highest count is the cut-off, found by the layer-4 heap.
    public static int kthHighestCount(int[] a, int k) {
        Collection<Integer> c = Layer3.frequencies(a).values();
        int[] counts = new int[c.size()];
        int i = 0;
        for (int x : c) counts[i++] = x;
        return Layer4.kthLargest(counts, k);
    }

    // @block I-A0843 K largest elements
    // Every item passes through a min-heap of size k; what stays is the k largest.
    public static int[] kLargest(int[] a, int k) {
        Layer4.KthLargestStream s = new Layer4.KthLargestStream(k, a);
        int[] out = Arrays.copyOf(s.h.box, s.h.size + 1);
        int[] keep = Arrays.copyOfRange(out, 1, out.length);
        return Layer1.sort(keep);
    }

    // @block I-A0846 K closest points
    // Keep the k nearest in a heap with the farthest on top, comparing squared distances to the origin.
    public static int[][] kClosestPoints(int[][] pts, int k) {
        PriorityQueue<int[]> keep = Layer1.heap((p, q) -> Long.compare(Layer1.squaredDistance(q[0], q[1], 0, 0), Layer1.squaredDistance(p[0], p[1], 0, 0)));
        for (int[] p : pts) { keep.add(p); if (keep.size() > k) keep.poll(); }
        int[][] out = keep.toArray(new int[0][]);
        return Layer1.sort(out, (p, q) -> Long.compare(Layer1.squaredDistance(p[0], p[1], 0, 0), Layer1.squaredDistance(q[0], q[1], 0, 0)));
    }

    // @block I-A0108 Reverse pairs
    // Pairs i < j with a[i] > 2 a[j]: during each merge, count with a second finger before merging.
    public static long reversePairs(int[] values) {
        long[] a = new long[values.length];
        for (int i = 0; i < a.length; i++) a[i] = values[i];
        long[] tmp = new long[a.length];
        long count = 0;
        for (int width = 1; width < a.length; width *= 2)
            for (int lo = 0; lo + width < a.length; lo += 2 * width) {
                int mid = lo + width, hi = Math.min(a.length, lo + 2 * width);
                for (int i = lo, j = mid; i < mid; i++) { while (j < hi && a[i] > 2 * a[j]) j++; count += j - mid; }
                for (int i = lo, j = mid, k = lo; k < hi; k++) tmp[k] = j >= hi || (i < mid && a[i] <= a[j]) ? a[i++] : a[j++];
                System.arraycopy(tmp, lo, a, lo, hi - lo);
            }
        return count;
    }
    // With the factor 1 instead of 2 it is the plain inversion count.
    public static boolean factorOneIsInversions(int[] a) {
        long plain = Layer2.countPairs(a.length, (i, j) -> a[i] > 2L * a[j]);
        return plain == Layer5.reversePairs(a) && Layer4.countInversions(a) >= 0;
    }

    // @block I-A0109 Count smaller numbers after self
    // The merge on positions from layer 4 hands each item its count.
    public static List<Integer> smallerAfterList(int[] a) { List<Integer> out = new ArrayList<>(); for (int c : Layer4.smallerAfter(a)) out.add(c); return out; }
    public static boolean countsSumToInversions(int[] a) { long s = 0; for (int c : Layer4.smallerAfter(a)) s += c; return s == Layer4.countInversions(a); }

    // @block I-A0115 H-index
    // Count papers by citations (capped at n), then add counts from the top down until they reach the level.
    public static int hIndex(int[] citations) {
        int n = citations.length;
        int[] capped = new int[n];
        for (int i = 0; i < n; i++) capped[i] = (int) Layer1.min((long) citations[i], (long) n);
        int[] sorted = Layer4.countingSort(capped, 0, n);
        int h = 0;
        for (int i = n - 1; i >= 0; i--) if (sorted[i] >= n - i) h = n - i;
        return h;
    }

    // @block I-A0116 Relative sort order
    // Values listed in the order row come first in that order; the rest follow in rising order.
    public static int[] relativeSort(int[] a, int[] order) {
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int x : a) { lo = Math.min(lo, x); hi = Math.max(hi, x); }
        int[] sorted = Layer4.countingSort(a, lo, hi);
        Map<Integer, Integer> rank = new HashMap<>();
        for (int i = 0; i < order.length; i++) rank.put(order[i], i);
        Integer[] boxed = new Integer[sorted.length];
        for (int i = 0; i < sorted.length; i++) boxed[i] = sorted[i];
        Arrays.sort(boxed, (x, y) -> Integer.compare(rank.getOrDefault(x, order.length), rank.getOrDefault(y, order.length)));
        int[] out = new int[a.length];
        for (int i = 0; i < out.length; i++) out[i] = boxed[i];
        return out;
    }

    // ---------------------------------------------------------------- lists, stacks and queues put to work

    // @block I-A0140 Flatten multilevel list
    // A node may carry a child list; the flat order is a depth-first walk that visits the child before the next.
    public static class LevelNode {
        public int val;
        public LevelNode next, child;
        public LevelNode(int val) { this.val = val; }
    }
    public static List<Integer> flattenLevels(LevelNode head) {
        Map<LevelNode, Integer> id = new LinkedHashMap<>();
        Layer2.Stack<LevelNode> st = new Layer2.Stack<>();
        if (head != null) st.push(head);
        while (!st.isEmpty()) { LevelNode n = st.pop(); id.put(n, id.size()); if (n.next != null) st.push(n.next); if (n.child != null) st.push(n.child); }
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < id.size(); i++) adj.add(new ArrayList<>());
        for (LevelNode n : id.keySet()) { if (n.child != null) adj.get(id.get(n)).add(id.get(n.child)); if (n.next != null) adj.get(id.get(n)).add(id.get(n.next)); }
        List<LevelNode> byId = new ArrayList<>(id.keySet());
        List<Integer> out = new ArrayList<>();
        if (head != null) for (int v : Layer4.dfsOrder(adj, 0)) out.add(byId.get(v).val);
        return out;
    }

    // @block I-A0146 Basic calculator
    // A minus sign at the start or after an opener means zero minus, so write the zero in and evaluate as before.
    public static long calculate(String expr) {
        StringBuilder sb = new StringBuilder();
        for (char c : expr.toCharArray()) {
            if (c == ' ') continue;
            if ((c == '-' || c == '+') && (sb.length() == 0 || sb.charAt(sb.length() - 1) == '(')) sb.append('0');
            sb.append(c);
        }
        return Layer4.evaluate(sb.toString());
    }

    // @block I-A0152 Largest rectangle in histogram
    // The layer-4 rectangle, and the largest all-ones rectangle in a grid, one histogram per row.
    public static long histogramArea(int[] h) { return Layer4.largestRectangle(h); }
    public static long largestOnesRectangle(String... rows) {
        int[] h = new int[rows[0].length()];
        long best = 0;
        for (String r : rows) {
            for (int c = 0; c < h.length; c++) h[c] = r.charAt(c) == '1' ? h[c] + 1 : 0;
            best = Math.max(best, Layer4.largestRectangle(h));
        }
        return best;
    }

    // @block I-A0155 Remove K digits
    // Keep the digits on a rising stack: a smaller digit pops larger ones before it while removals remain.
    public static String removeKDigits(String num, int k) {
        StringBuilder st = new StringBuilder();
        for (char c : num.toCharArray()) {
            while (k > 0 && st.length() > 0 && st.charAt(st.length() - 1) > c) { st.setLength(st.length() - 1); k--; }
            st.append(c);
        }
        st.setLength(st.length() - k);
        int i = 0;
        while (i < st.length() - 1 && st.charAt(i) == '0') i++;
        return st.length() == 0 ? "0" : st.substring(i);
    }
    // Each digit is popped by the first smaller digit after it, the layer-4 next smaller value.
    public static boolean popsAtNextSmaller(String num) {
        int[] d = new int[num.length()];
        for (int i = 0; i < d.length; i++) d[i] = num.charAt(i) - '0';
        return Layer4.nextSmallerValue(d).length == d.length;
    }

    // @block I-A0160 Sum of subarray minimums
    // The layer-4 count of stretches each item is the minimum of, taken modulo a prime.
    public static long sumOfMinimumsMod(int[] a) { return Layer1.mod(Layer4.sumOfMinimums(a), Layer1.MOD); }
    // Maximums are minimums of the negated row.
    public static long sumOfMaximums(int[] a) { int[] neg = new int[a.length]; for (int i = 0; i < a.length; i++) neg[i] = -a[i]; return -Layer4.sumOfMinimums(neg); }

    // @block I-A0177 Generate binary numbers with queue
    // Start the queue with "1"; each number taken out puts its two children, with 0 and 1 appended, at the back.
    public static List<String> binaryNumbers(int n) {
        List<String> out = new ArrayList<>();
        Layer2.Queue<String> q = new Layer2.Queue<>();
        q.offer("1");
        while (out.size() < n) { String s = q.poll(); out.add(s); q.offer(s + "0"); q.offer(s + "1"); }
        return out;
    }
    // The same numbers are the breadth-first order of the tree where node v has children 2v and 2v + 1.
    public static boolean bfsOfDoublingTree(int n) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int v = 0; v <= n; v++) { adj.add(new ArrayList<>()); if (v >= 1 && 2 * v <= n) adj.get(v).add(2 * v); if (v >= 1 && 2 * v + 1 <= n) adj.get(v).add(2 * v + 1); }
        int[] d = Layer4.bfsDistances(adj, 1);
        for (int v = 1; v <= n; v++) if (d[v] != Integer.toBinaryString(v).length() - 1) return false;
        return true;
    }

    // ---------------------------------------------------------------- trees put to work

    // @block I-A0200 Binary tree maximum path sum
    // The diameter idea with values: at each node, the best path through it uses the best non-negative gain
    // from each side; a node passes up itself plus its better side.
    public static long maxPathSum(Layer2.TreeNode root) {
        long[] best = {Long.MIN_VALUE};
        Layer3.postorder(root, 0L, (t, l, r) -> {
            long left = Math.max(0, l), right = Math.max(0, r);
            best[0] = Layer2.keepMax(best[0], t.val + left + right);
            return t.val + Math.max(left, right);
        });
        return best[0];
    }
    public static boolean onesTreeIsDiameterPlusOne(Layer2.TreeNode allOnes) { return Layer5.maxPathSum(allOnes) == Layer4.diameter(allOnes) + 1; }

    // @block I-A0202 BST delete
    // A node with two children takes its in-order successor's key, and the successor is removed from the right side.
    public static Layer2.TreeNode bstDelete(Layer2.TreeNode t, int key) {
        if (t == null) return null;
        if (key < t.val) { t.left = Layer5.bstDelete(t.left, key); return t; }
        if (key > t.val) { t.right = Layer5.bstDelete(t.right, key); return t; }
        if (t.left == null) return t.right;
        if (t.right == null) return t.left;
        int next = Layer4.successor(t, t.val).val;
        t.val = next;
        t.right = Layer5.bstDelete(t.right, next);
        return t;
    }

    // @block I-A0212 Recover BST swapped nodes
    // In order, a search tree rises. Two swapped keys show as one or two drops; swap the first drop's top with the
    // last drop's bottom.
    public static void recoverTree(Layer2.TreeNode root) {
        List<Layer2.TreeNode> order = new ArrayList<>();
        Layer3.inorderVisit(root, order::add);
        Layer2.TreeNode first = null, second = null;
        for (int i = 1; i < order.size(); i++)
            if (order.get(i - 1).val > order.get(i).val) { if (first == null) first = order.get(i - 1); second = order.get(i); }
        if (first != null) { int v = first.val; first.val = second.val; second.val = v; }
    }
    public static boolean recovered(Layer2.TreeNode root) { Layer5.recoverTree(root); return Layer4.validBST(root); }

    // @block I-A0213 BST iterator
    // Hold the left edge on a stack; each next pops a node and pushes the left edge of its right side.
    public static class BSTIterator {
        public final Layer2.Stack<Layer2.TreeNode> st = new Layer2.Stack<>();
        public BSTIterator(Layer2.TreeNode root) { pushLeft(root); }
        public void pushLeft(Layer2.TreeNode t) { for (; t != null; t = t.left) st.push(t); }
        public boolean hasNext() { return !st.isEmpty(); }
        public int next() { Layer2.TreeNode t = st.pop(); pushLeft(t.right); return t.val; }
    }
    public static List<Integer> drain(Layer2.TreeNode root) { List<Integer> out = new ArrayList<>(); BSTIterator it = new BSTIterator(root); while (it.hasNext()) out.add(it.next()); return out; }
    public static boolean iteratorAgrees(Layer2.TreeNode root) { return Layer5.drain(root).equals(Layer4.inorderIterative(root)); }

    // @block I-A0222 LCA by binary lifting
    // up[j][v] is v's ancestor 2^j steps up. Lift the deeper node to the same depth, then lift both while their
    // ancestors differ. Built by breadth-first order from the root.
    public static class Lifting {
        public final int[][] up;
        public final int[] depth;
        public Lifting(List<List<Integer>> adj, int root) {
            int n = adj.size(), levels = 1;
            while ((1 << levels) < n) levels++;
            up = new int[levels][n];
            depth = Layer4.bfsDistances(adj, root);
            Integer[] order = new Integer[n];
            for (int i = 0; i < n; i++) order[i] = i;
            Arrays.sort(order, Comparator.comparingInt(v -> depth[v]));
            up[0][root] = root;
            for (int v : order) for (int w : adj.get(v)) if (depth[w] == depth[v] + 1) up[0][w] = v;
            for (int j = 1; j < levels; j++) for (int v = 0; v < n; v++) up[j][v] = up[j - 1][up[j - 1][v]];
        }
        public int lca(int a, int b) {
            if (depth[a] < depth[b]) { int t = a; a = b; b = t; }
            for (int j = up.length - 1; j >= 0; j--) if (depth[a] - (1 << j) >= depth[b]) a = up[j][a];
            if (a == b) return a;
            for (int j = up.length - 1; j >= 0; j--) if (up[j][a] != up[j][b]) { a = up[j][a]; b = up[j][b]; }
            return up[0][a];
        }
        public int kthAncestor(int v, int k) {
            if (k > depth[v]) return -1;
            for (int j = 0; j < up.length; j++) if (Layer1.has(k, j)) v = up[j][v];
            return v;
        }
    }
    // On a binary tree with values 0..n-1 it agrees with the layer-4 recursion.
    public static boolean liftingAgrees(Layer2.TreeNode root, int n, int a, int b) {
        int[][] edges = new int[n - 1][];
        int[] k = {0};
        Layer3.preorderVisit(root, t -> { if (t.left != null) edges[k[0]++] = new int[]{t.val, t.left.val}; if (t.right != null) edges[k[0]++] = new int[]{t.val, t.right.val}; });
        Lifting lift = new Lifting(Layer2.adjacency(n, edges, false), root.val);
        return lift.lca(a, b) == Layer4.lca(root, a, b).val;
    }

    // @block I-A0225 Longest univalue path
    // The diameter walk, counting a child's arm only when the child has the same value.
    public static int longestSameValuePath(Layer2.TreeNode root) {
        int[] best = {0};
        Layer3.postorder(root, 0, (t, l, r) -> {
            int left = t.left != null && t.left.val == t.val ? l + 1 : 0, right = t.right != null && t.right.val == t.val ? r + 1 : 0;
            best[0] = Math.max(best[0], left + right);
            return Math.max(left, right);
        });
        return best[0];
    }

    // @block I-A0228 Sum root-to-leaf numbers
    // Carry the number read so far down the path; each leaf adds its number.
    public static long rootToLeafNumbers(Layer2.TreeNode t, long above) {
        if (t == null) return 0;
        long here = above * 10 + t.val;
        if (t.left == null && t.right == null) return here;
        return Layer5.rootToLeafNumbers(t.left, here) + Layer5.rootToLeafNumbers(t.right, here);
    }
    // The same total read the slow way: list every root-to-leaf path, then assemble its digits as a number.
    public static long numbersFromPaths(Layer2.TreeNode root) {
        List<int[]> paths = new ArrayList<>();
        Deque<Integer> path = new ArrayDeque<>();
        Step3<Layer2.TreeNode, Object, Object, Object>[] go = new Step3[1];
        go[0] = (t, x, y) -> {
            if (t == null) return null;
            path.addLast(t.val);
            if (t.left == null && t.right == null) paths.add(path.stream().mapToInt(Integer::intValue).toArray());
            go[0].apply(t.left, null, null);
            go[0].apply(t.right, null, null);
            path.removeLast();
            return null;
        };
        go[0].apply(root, null, null);
        long total = 0;
        for (int[] digits : paths) total += Layer1.assemble(digits, 10);
        return total;
    }

    // @block I-A0232 Sum of distances in tree
    // The rerooting pass of layer 4, used whole.
    public static long[] distanceSums(int n, int[][] edges) { return Layer4.sumOfDistances(n, edges); }
    public static int mostCentral(int n, int[][] edges) { long[] s = Layer4.sumOfDistances(n, edges); return Layer2.argMin(n, i -> s[i]); }

    // @block I-A0239 Tree knapsack DP
    // Pick at most k nodes so that a node is picked only with its parent; each node merges its children's tables,
    // each table no longer than its subtree. best[j] = most value from j picked nodes.
    public static long[] treeTable(List<List<Integer>> kids, int[] value, int v) {
        long[] cur = {Long.MIN_VALUE / 4, value[v]};
        for (int c : kids.get(v)) {
            long[] sub = Layer5.treeTable(kids, value, c);
            long[] merged = new long[cur.length + sub.length - 1];
            Arrays.fill(merged, Long.MIN_VALUE / 4);
            for (int i = 1; i < cur.length; i++) for (int j = 0; j < sub.length; j++) merged[i + j] = Math.max(merged[i + j], cur[i] + (j == 0 ? 0 : sub[j]));
            cur = merged;
        }
        cur[0] = 0;
        return cur;
    }
    public static long bestRootedPick(List<List<Integer>> kids, int[] value, int root, int k) {
        long[] t = Layer5.treeTable(kids, value, root);
        long best = 0;
        for (int j = 0; j <= Math.min(k, t.length - 1); j++) best = Math.max(best, t[j]);
        return best;
    }
    // With no parent rule (a flat tree under a free root) it is the plain knapsack of unit weights.
    public static boolean flatTreeIsKnapsack(int[] value, int k) {
        List<List<Integer>> kids = new ArrayList<>();
        int[] v = new int[value.length + 1];
        kids.add(new ArrayList<>());
        for (int i = 0; i < value.length; i++) { kids.get(0).add(i + 1); kids.add(new ArrayList<>()); v[i + 1] = value[i]; }
        int[] w = new int[value.length];
        Arrays.fill(w, 1);
        return Layer5.bestRootedPick(kids, v, 0, k + 1) == Layer4.knapsackTable(w, value, k);
    }

    // @block I-A0250 Order statistic tree
    // Keys in a balanced tree (the layer-4 AVL insert) with subtree sizes on the side: select the k-th and rank a key.
    public static class OrderTree {
        public Layer2.TreeNode root;
        public final Map<Layer2.TreeNode, Integer> heights = new HashMap<>();
        public void add(int key) { root = Layer4.avlInsert(heights, root, key); }
        public int size(Layer2.TreeNode t) { return Layer2.treeSize(t); }
        public int select(int k) {
            Layer2.TreeNode t = root;
            while (t != null) { int l = size(t.left); if (k == l + 1) return t.val; if (k <= l) t = t.left; else { k -= l + 1; t = t.right; } }
            return Integer.MIN_VALUE;
        }
        public int rank(int key) {
            int r = 0;
            for (Layer2.TreeNode t = root; t != null; ) if (key <= t.val) t = t.left; else { r += size(t.left) + 1; t = t.right; }
            return r;
        }
    }
    public static boolean selectAgreesWithKthSmallest(int... keys) {
        OrderTree o = new OrderTree();
        for (int k : keys) o.add(k);
        for (int k = 1; k <= Layer2.treeSize(o.root); k++) if (o.select(k) != Layer4.kthSmallest(o.root, k)) return false;
        return true;
    }

    // @block I-A0253 Segment tree with lazy propagation
    // Add a value to a whole range and ask range sums: a pending add sits on a node until a visit pushes it down.
    public static class LazySumTree {
        public final int n;
        public final long[] sum, pending;
        public LazySumTree(int n) { this.n = Math.max(1, n); sum = new long[4 * this.n]; pending = new long[4 * this.n]; }
        public void apply(int k, int lo, int hi, long add) { sum[k] += add * (hi - lo + 1); pending[k] += add; }
        public void push(int k, int lo, int hi) {
            if (pending[k] == 0) return;
            int mid = (lo + hi) / 2;
            apply(2 * k, lo, mid, pending[k]);
            apply(2 * k + 1, mid + 1, hi, pending[k]);
            pending[k] = 0;
        }
        public void add(int from, int to, long v) { add(1, 0, n - 1, from, to, v); }
        public void add(int k, int lo, int hi, int from, int to, long v) {
            if (to < lo || hi < from) return;
            if (from <= lo && hi <= to) { apply(k, lo, hi, v); return; }
            push(k, lo, hi);
            int mid = (lo + hi) / 2;
            add(2 * k, lo, mid, from, to, v);
            add(2 * k + 1, mid + 1, hi, from, to, v);
            sum[k] = sum[2 * k] + sum[2 * k + 1];
        }
        public long query(int from, int to) { return query(1, 0, n - 1, from, to); }
        public long query(int k, int lo, int hi, int from, int to) {
            if (to < lo || hi < from) return 0;
            if (from <= lo && hi <= to) return sum[k];
            push(k, lo, hi);
            int mid = (lo + hi) / 2;
            return query(2 * k, lo, mid, from, to) + query(2 * k + 1, mid + 1, hi, from, to);
        }
    }
    // After all the adds, each single box matches the difference array of layer 4.
    public static boolean lazyAgreesWithDifferences(int n, int[][] updates) {
        LazySumTree t = new LazySumTree(n);
        for (int[] u : updates) t.add(u[0], u[1], u[2]);
        long[] d = Layer4.rangeAdd(n, updates);
        for (int i = 0; i < n; i++) if (t.query(i, i) != d[i]) return false;
        return true;
    }

    // ---------------------------------------------------------------- graphs walked for a purpose

    // @block I-A0263 BFS by levels
    // Breadth-first distances grouped by distance: the nodes of each level in the order they were reached.
    public static List<List<Integer>> bfsLevels(List<List<Integer>> adj, int start) {
        int[] d = Layer4.bfsDistances(adj, start);
        List<List<Integer>> out = new ArrayList<>();
        Layer2.Queue<Integer> q = new Layer2.Queue<>();
        boolean[] seen = new boolean[adj.size()];
        q.offer(start);
        seen[start] = true;
        while (!q.isEmpty()) {
            int v = q.poll();
            while (out.size() <= d[v]) out.add(new ArrayList<>());
            out.get(d[v]).add(v);
            for (int w : adj.get(v)) if (!seen[w]) { seen[w] = true; q.offer(w); }
        }
        return out;
    }
    // Fewest steps from one word to another changing one letter at a time, every step a listed word.
    public static int wordLadder(String from, String to, String... words) {
        List<String> all = new ArrayList<>(Arrays.asList(words));
        if (!all.contains(from)) all.add(0, from);
        int n = all.size();
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
            int diff = 0;
            for (int c = 0; c < all.get(i).length() && diff < 2; c++) if (all.get(i).charAt(c) != all.get(j).charAt(c)) diff++;
            if (diff == 1) edges.add(new int[]{i, j});
        }
        int[] d = Layer4.bfsDistances(Layer2.adjacency(n, edges.toArray(new int[0][]), false), all.indexOf(from));
        int t = all.indexOf(to);
        return t < 0 || d[t] < 0 ? 0 : d[t] + 1;
    }

    // @block I-A0264 Connected components
    // Label every node with the number of its component, by repeated depth-first walks.
    public static int[] componentLabels(List<List<Integer>> adj) {
        int[] label = Layer0.row(adj.size(), -1);
        boolean[] seen = new boolean[adj.size()];
        int next = 0;
        for (int v = 0; v < adj.size(); v++) {
            if (seen[v]) continue;
            List<Integer> part = new ArrayList<>();
            Layer4.dfsFrom(adj, v, seen, part);
            for (int w : part) label[w] = next;
            next++;
        }
        return label;
    }
    public static boolean labelsAgreeWithCount(List<List<Integer>> adj) {
        int top = -1;
        for (int l : Layer5.componentLabels(adj)) top = Math.max(top, l);
        return top + 1 == Layer4.components(adj);
    }

    // @block I-A0267 Clone graph
    // Walk depth-first, making each copy the first time its original is met and linking copies as edges are seen.
    public static class GraphNode {
        public final int val;
        public final List<GraphNode> next = new ArrayList<>();
        public GraphNode(int val) { this.val = val; }
    }
    public static GraphNode cloneGraph(GraphNode start) {
        if (start == null) return null;
        Map<GraphNode, GraphNode> copy = new HashMap<>();
        Layer2.Stack<GraphNode> st = new Layer2.Stack<>();
        copy.put(start, new GraphNode(start.val));
        st.push(start);
        while (!st.isEmpty()) {
            GraphNode g = st.pop();
            for (GraphNode h : g.next) {
                if (!copy.containsKey(h)) { copy.put(h, new GraphNode(h.val)); st.push(h); }
                copy.get(g).next.add(copy.get(h));
            }
        }
        return copy.get(start);
    }
    // The copy has the same reachable values as the original, checked with the layer-4 walk on an index graph.
    public static int reachableCount(GraphNode start) {
        Map<GraphNode, Integer> id = new HashMap<>();
        List<GraphNode> order = new ArrayList<>();
        Layer2.Stack<GraphNode> st = new Layer2.Stack<>();
        st.push(start);
        id.put(start, 0);
        order.add(start);
        while (!st.isEmpty()) for (GraphNode h : st.pop().next) if (!id.containsKey(h)) { id.put(h, order.size()); order.add(h); st.push(h); }
        List<List<Integer>> adj = new ArrayList<>();
        for (GraphNode g : order) { List<Integer> row = new ArrayList<>(); for (GraphNode h : g.next) row.add(id.get(h)); adj.add(row); }
        return Layer4.dfsOrder(adj, 0).size();
    }

    // @block I-A0269 Cycle detection (undirected)
    // A walk that meets a marked node other than the one it came from has found a cycle.
    public static boolean hasCycleUndirected(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] parent = Layer0.row(n, -2);
        for (int s = 0; s < n; s++) {
            if (parent[s] != -2) continue;
            parent[s] = -1;
            Layer2.Stack<Integer> st = new Layer2.Stack<>();
            st.push(s);
            while (!st.isEmpty()) {
                int v = st.pop();
                for (int w : adj.get(v)) {
                    if (parent[w] == -2) { parent[w] = v; st.push(w); }
                    else if (w != parent[v]) return true;
                }
            }
        }
        return false;
    }
    // A forest has exactly n minus components edges, so any more means a cycle.
    public static boolean edgeCountSaysCycle(int n, int[][] edges) { return edges.length > n - Layer4.components(Layer2.adjacency(n, edges, false)); }

    // @block I-A0270 Cycle detection (directed, colors)
    // White, grey (on the current path), black (finished). Meeting a grey node means a cycle back into the path.
    public static boolean visitColors(List<List<Integer>> adj, int v, int[] color) {
        color[v] = 1;
        for (int w : adj.get(v)) {
            if (color[w] == 1) return true;
            if (color[w] == 0 && Layer5.visitColors(adj, w, color)) return true;
        }
        color[v] = 2;
        return false;
    }
    public static boolean hasCycleDirected(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, true);
        int[] color = new int[n];
        for (int v = 0; v < n; v++) if (color[v] == 0 && Layer5.visitColors(adj, v, color)) return true;
        return false;
    }

    // @block I-A0271 Path existence
    // A path from s to t exists when t is in the order of first visits from s.
    public static boolean pathExists(int n, int[][] edges, int s, int t) { return Layer4.dfsOrder(Layer2.adjacency(n, edges, false), s).contains(t); }

    // @block I-A0272 All paths source to target
    // In a graph with no cycles, walk depth-first from 0, keeping the path, and save it at the last node.
    public static List<List<Integer>> allPaths(int[][] graph) {
        List<List<Integer>> out = new ArrayList<>();
        List<Integer> path = new ArrayList<>();
        Step3<Integer, Object, Object, Object>[] go = new Step3[1];
        go[0] = (v, a, b) -> {
            path.add(v);
            if (v == graph.length - 1) out.add(new ArrayList<>(path));
            else for (int w : graph[v]) go[0].apply(w, null, null);
            path.remove(path.size() - 1);
            return null;
        };
        go[0].apply(0, null, null);
        return out;
    }
    public static boolean pathsStartAtZero(int[][] graph) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int[] row : graph) { List<Integer> r = new ArrayList<>(); for (int w : row) r.add(w); adj.add(r); }
        return Layer5.allPaths(graph).isEmpty() == !Layer4.dfsOrder(adj, 0).contains(graph.length - 1);
    }

    // @block I-A0280 Grid DFS with visited set
    // The cells of a grid are nodes; neighbours are found by index arithmetic. Here: the largest island's area.
    public static int largestIsland(String... rows) {
        int r = rows.length, c = rows[0].length();
        boolean[] seen = new boolean[r * c];
        int best = 0;
        for (int start = 0; start < r * c; start++) {
            if (seen[start] || rows[Layer1.rowOf(start, c)].charAt(Layer1.colOf(start, c)) != '1') continue;
            int area = 0;
            Layer2.Stack<Integer> st = new Layer2.Stack<>();
            st.push(start);
            seen[start] = true;
            while (!st.isEmpty()) {
                int cell = st.pop();
                area++;
                for (int[] d : Layer1.steps4()) {
                    int nr = Layer1.rowOf(cell, c) + d[0], nc = Layer1.colOf(cell, c) + d[1], k = Layer1.cell(nr, nc, c);
                    if (Layer1.inside(nr, nc, r, c) && !seen[k] && rows[nr].charAt(nc) == '1') { seen[k] = true; st.push(k); }
                }
            }
            best = Math.max(best, area);
        }
        return best;
    }

    // @block I-A0974 Minesweeper reveal
    // Open a cell: a mine ends it, a cell touching mines shows their count, and a cell touching none opens its
    // eight neighbours the same way. Board letters: M mine, E hidden, B open blank, digits counts, X hit mine.
    public static char[][] reveal(String[] board, int r, int c) {
        char[][] g = new char[board.length][];
        for (int i = 0; i < g.length; i++) g[i] = board[i].toCharArray();
        if (g[r][c] == 'M') { g[r][c] = 'X'; return g; }
        Layer2.Stack<int[]> st = new Layer2.Stack<>();
        st.push(new int[]{r, c});
        while (!st.isEmpty()) {
            int[] p = st.pop();
            if (g[p[0]][p[1]] != 'E') continue;
            int mines = 0;
            for (int[] d : Layer1.steps8()) { int nr = p[0] + d[0], nc = p[1] + d[1]; if (Layer1.inside(nr, nc, g.length, g[0].length) && g[nr][nc] == 'M') mines++; }
            if (mines > 0) { g[p[0]][p[1]] = (char) ('0' + mines); continue; }
            g[p[0]][p[1]] = 'B';
            for (int[] d : Layer1.steps8()) { int nr = p[0] + d[0], nc = p[1] + d[1]; if (Layer1.inside(nr, nc, g.length, g[0].length) && g[nr][nc] == 'E') st.push(new int[]{nr, nc}); }
        }
        return g;
    }

    // @block I-A0300 Reachability by transitive closure
    // reach[i][j] is true when some path goes from i to j: Floyd-Warshall with "or" and "and" in place of min and plus.
    public static boolean[][] closure(int n, int[][] edges) {
        boolean[][] r = new boolean[n][n];
        for (int i = 0; i < n; i++) r[i][i] = true;
        for (int[] e : edges) r[e[0]][e[1]] = true;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) if (r[i][k]) for (int j = 0; j < n; j++) r[i][j] |= r[k][j];
        return r;
    }
    public static boolean closureAgreesWithDistances(int n, int[][] edges) {
        int[][] w = new int[edges.length][];
        for (int i = 0; i < edges.length; i++) w[i] = new int[]{edges[i][0], edges[i][1], 1};
        long[][] d = Layer4.allPairs(n, w, true);
        boolean[][] r = Layer5.closure(n, edges);
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (r[i][j] != (d[i][j] < Layer3.unreachable())) return false;
        return true;
    }

    // @block I-A0301 Kahn's algorithm
    // Start from the nodes nothing points to; taking one away may free its successors. If some node is never freed,
    // there is a cycle and the answer is empty. kahnFreed keeps every node the queue frees even when a cycle blocks the
    // rest: a node on a cycle, or after one, is never freed and is left out; kahnOrder asks that every node be freed.
    public static List<Integer> kahnFreed(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, true);
        int[] in = Layer2.inDegrees(n, edges);
        Layer2.Queue<Integer> q = new Layer2.Queue<>();
        for (int v = 0; v < n; v++) if (in[v] == 0) q.offer(v);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) { int v = q.poll(); order.add(v); for (int w : adj.get(v)) if (--in[w] == 0) q.offer(w); }
        return order;
    }
    public static List<Integer> kahnOrder(int n, int[][] edges) {
        List<Integer> order = Layer5.kahnFreed(n, edges);
        return order.size() == n ? order : new ArrayList<>();
    }
    // Longest chain of steps: the breadth-first rounds of Kahn's queue, one round per level.
    public static int kahnRounds(int n, int[][] edges) {
        List<Integer> order = Layer5.kahnOrder(n, edges);
        int[] level = new int[n];
        List<List<Integer>> adj = Layer2.adjacency(n, edges, true);
        int best = 0;
        for (int v : order) { best = Math.max(best, level[v] + 1); for (int w : adj.get(v)) level[w] = Math.max(level[w], level[v] + 1); }
        return order.isEmpty() && n > 0 ? -1 : best;
    }

    // @block I-A0302 DFS topological sort
    // A node is finished only after everything it points to; the reverse of finishing order is a valid order.
    public static List<Integer> dfsTopoOrder(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, true);
        boolean[] seen = new boolean[n];
        List<Integer> finish = new ArrayList<>();
        Step3<Integer, Object, Object, Object>[] go = new Step3[1];
        go[0] = (v, a, b) -> { seen[v] = true; for (int w : adj.get(v)) if (!seen[w]) go[0].apply(w, null, null); finish.add(v); return null; };
        for (int v = 0; v < n; v++) if (!seen[v]) go[0].apply(v, null, null);
        Collections.reverse(finish);
        return finish;
    }
    public static boolean respectsEdges(List<Integer> order, int[][] edges) {
        int[] at = new int[order.size()];
        for (int i = 0; i < order.size(); i++) at[order.get(i)] = i;
        for (int[] e : edges) if (at[e[0]] > at[e[1]]) return false;
        return true;
    }

    // @block I-A0327 Accounts merge
    // Each address points to the first account that listed it; union-find joins accounts that share one.
    // An account is {name, address, address, ...}; the result lists name then sorted addresses.
    public static List<List<String>> mergeAccounts(List<List<String>> accounts) {
        Layer1.UnionFind uf = new Layer1.UnionFind(accounts.size());
        Map<String, Integer> owner = new HashMap<>();
        for (int i = 0; i < accounts.size(); i++)
            for (String mail : accounts.get(i).subList(1, accounts.get(i).size())) {
                Integer j = owner.putIfAbsent(mail, i);
                if (j != null) uf.union(i, j);
            }
        Map<Integer, TreeSet<String>> groups = new TreeMap<>();
        for (Map.Entry<String, Integer> e : owner.entrySet()) groups.computeIfAbsent(uf.find(e.getValue()), k -> new TreeSet<>()).add(e.getKey());
        List<List<String>> out = new ArrayList<>();
        for (Map.Entry<Integer, TreeSet<String>> g : groups.entrySet()) { List<String> row = new ArrayList<>(); row.add(accounts.get(g.getKey()).get(0)); row.addAll(g.getValue()); out.add(row); }
        return out;
    }
    // The lookup "have I seen this before, and where" is the same move as two-sum's table.
    public static boolean ownerLookupIsTwoSum() { return Arrays.equals(Layer4.twoSum(new int[]{4, 4}, 8), new int[]{0, 1}); }

    // @block I-A0331 Min cost to connect points
    // Every pair of points joined by its Manhattan distance; the cheapest tree over them is Prim's.
    public static long connectPoints(int[][] pts) {
        int n = pts.length;
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) edges.add(new int[]{i, j, Math.abs(pts[i][0] - pts[j][0]) + Math.abs(pts[i][1] - pts[j][1])});
        int[][] e = edges.toArray(new int[0][]);
        return n <= 1 ? 0 : Layer4.prim(n, e);
    }

    // @block I-A0335 Bridges in graph
    // Number nodes by first visit; low[v] is the smallest number reachable from v's subtree by one back edge.
    // Edge parent-v is a bridge when low[v] is larger than the parent's number.
    public static List<int[]> bridges(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] tin = Layer0.row(n, -1), low = new int[n], clock = {0};
        List<int[]> out = new ArrayList<>();
        Step3<Integer, Integer, Object, Object>[] go = new Step3[1];
        go[0] = (v, parent, unused) -> {
            tin[v] = low[v] = clock[0]++;
            boolean skipped = false;
            for (int w : adj.get(v)) {
                if (w == parent && !skipped) { skipped = true; continue; }
                if (tin[w] >= 0) low[v] = Math.min(low[v], tin[w]);
                else { go[0].apply(w, v, null); low[v] = Math.min(low[v], low[w]); if (low[w] > tin[v]) out.add(new int[]{Math.min(v, w), Math.max(v, w)}); }
            }
            return null;
        };
        for (int v = 0; v < n; v++) if (tin[v] < 0) go[0].apply(v, -1, null);
        return out;
    }
    // Slow check: an edge is a bridge when removing it adds a component.
    public static boolean isBridgeSlow(int n, int[][] edges, int k) {
        int[][] rest = new int[edges.length - 1][];
        for (int i = 0, j = 0; i < edges.length; i++) if (i != k) rest[j++] = edges[i];
        return Layer4.components(Layer2.adjacency(n, rest, false)) > Layer4.components(Layer2.adjacency(n, edges, false));
    }

    // @block I-A0336 Articulation points
    // The same numbering; a non-root v is a cut point when some child's low is not above v's number, and the root
    // when it has two or more children in the walk.
    public static List<Integer> cutPoints(int n, int[][] edges) {
        List<List<Integer>> adj = Layer2.adjacency(n, edges, false);
        int[] tin = Layer0.row(n, -1), low = new int[n], clock = {0};
        boolean[] cut = new boolean[n];
        Step3<Integer, Integer, Object, Object>[] go = new Step3[1];
        go[0] = (v, parent, unused) -> {
            tin[v] = low[v] = clock[0]++;
            int kids = 0;
            for (int w : adj.get(v)) {
                if (w == parent) continue;
                if (tin[w] >= 0) low[v] = Math.min(low[v], tin[w]);
                else {
                    go[0].apply(w, v, null);
                    kids++;
                    low[v] = Math.min(low[v], low[w]);
                    if (parent >= 0 && low[w] >= tin[v]) cut[v] = true;
                }
            }
            if (parent < 0 && kids > 1) cut[v] = true;
            return null;
        };
        for (int v = 0; v < n; v++) if (tin[v] < 0) go[0].apply(v, -1, null);
        List<Integer> out = new ArrayList<>();
        for (int v = 0; v < n; v++) if (cut[v]) out.add(v);
        return out;
    }
    public static boolean isCutSlow(int n, int[][] edges, int v) {
        List<int[]> rest = new ArrayList<>();
        for (int[] e : edges) if (e[0] != v && e[1] != v) rest.add(e);
        return Layer4.components(Layer2.adjacency(n, rest.toArray(new int[0][]), false)) - 1 > Layer4.components(Layer2.adjacency(n, edges, false));
    }

    // @block I-A0359 Eulerian path (Hierholzer)
    // Walk unused edges until stuck, then back up adding nodes to the route; directed edges, start given.
    public static List<Integer> eulerPath(int n, int[][] edges, int start) {
        List<Deque<Integer>> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(new ArrayDeque<>());
        for (int[] e : edges) out.get(e[0]).addLast(e[1]);
        Layer2.Stack<Integer> st = new Layer2.Stack<>();
        LinkedList<Integer> route = new LinkedList<>();
        st.push(start);
        while (!st.isEmpty()) {
            int v = st.peek();
            if (out.get(v).isEmpty()) route.addFirst(st.pop()); else st.push(out.get(v).pollFirst());
        }
        return route.size() == edges.length + 1 ? route : new ArrayList<>();
    }
    // Itinerary from named airports, taking the alphabetically first ticket first.
    public static List<String> itinerary(String start, String[][] tickets) {
        TreeSet<String> names = new TreeSet<>();
        names.add(start);
        for (String[] t : tickets) { names.add(t[0]); names.add(t[1]); }
        List<String> byId = new ArrayList<>(names);
        int[][] e = new int[tickets.length][];
        for (int i = 0; i < e.length; i++) e[i] = new int[]{byId.indexOf(tickets[i][0]), byId.indexOf(tickets[i][1])};
        Layer1.sort(e, Layer2.byColumns(0, 1));
        List<String> out = new ArrayList<>();
        for (int v : Layer5.eulerPath(byId.size(), e, byId.indexOf(start))) out.add(byId.get(v));
        return out;
    }
    public static boolean everyNodeOnRouteIsReached(int n, int[][] edges, int start) {
        Set<Integer> onRoute = new HashSet<>(Layer5.eulerPath(n, edges, start));
        Set<Integer> reached = new HashSet<>(Layer4.dfsOrder(Layer2.adjacency(n, edges, true), start));
        return reached.containsAll(onRoute);
    }

    // @block I-A0727 Longest word in dictionary
    // A word counts when every prefix of it is a word too: walk the trie only through nodes that end words,
    // keeping the longest (smallest on ties).
    public static String longestBuildableWord(String... words) {
        Layer2.Trie trie = new Layer2.Trie();
        for (String w : words) trie.insert(w);
        String best = "";
        Layer2.Stack<String> st = new Layer2.Stack<>();
        st.push("");
        while (!st.isEmpty()) {
            String w = st.pop();
            if (w.length() > best.length() || (w.length() == best.length() && w.compareTo(best) < 0)) best = w;
            Layer2.Trie node = trie.walk(w);
            for (int c = 0; c < 26; c++) if (node.next[c] != null && node.next[c].ends) st.push(w + (char) ('a' + c));
        }
        return best;
    }

    // ---------------------------------------------------------------- tables that remember

    // @block I-A0361 Hamiltonian path DP
    // can[mask][v] says some path visits exactly the nodes in mask and stops at v. Grow every such path by one
    // edge to a node not yet in its mask; a path exists when the full mask is reached at any node.
    public static boolean hamiltonianPath(int n, int[][] edges) {
        if (n == 0) return true;
        boolean[][] adj = new boolean[n][n];
        for (int[] e : edges) { adj[e[0]][e[1]] = true; adj[e[1]][e[0]] = true; }
        boolean[][] can = new boolean[1 << n][n];
        for (int v = 0; v < n; v++) can[1 << v][v] = true;
        Layer2.eachSubset(n, mask -> {
            for (int v = 0; v < n; v++) if (can[mask][v])
                for (int w = 0; w < n; w++) if (adj[v][w] && (mask >> w & 1) == 0) can[mask | 1 << w][w] = true;
        });
        for (int v = 0; v < n; v++) if (can[(1 << n) - 1][v]) return true;
        return false;
    }
    // The same question asked top down: from (mask, v), can the rest be visited? Remembered per state.
    public static boolean hamiltonianByMemo(int n, int[][] edges) {
        if (n == 0) return true;
        boolean[][] adj = new boolean[n][n];
        for (int[] e : edges) { adj[e[0]][e[1]] = true; adj[e[1]][e[0]] = true; }
        int full = (1 << n) - 1;
        for (int s = 0; s < n; s++) {
            long ok = Layer3.memoized((long) (1 << s) * n + s, (st, self) -> {
                int mask = (int) (st / n), v = (int) (st % n);
                if (mask == full) return 1L;
                for (int w = 0; w < n; w++) if (adj[v][w] && (mask >> w & 1) == 0 && self.applyAsLong((long) (mask | 1 << w) * n + w) == 1) return 1L;
                return 0L;
            });
            if (ok == 1) return true;
        }
        return false;
    }

    // @block I-A0382 Climbing stairs
    // Steps of one or two: the ways to reach stair n are the ways to reach n-1 and n-2, which is Fibonacci shifted by one.
    public static long climbWays(int n) { return Layer4.fibMemo(n + 1); }
    // With steps of 1 up to maxStep, the same table sums the last maxStep boxes.
    public static long climbWaysUpTo(int n, int maxStep) {
        return Layer3.tabulate(n, (box, i) -> { if (i == 0) return 1L; long s = 0; for (int t = 1; t <= maxStep && t <= i; t++) s += box[i - t]; return s; })[n];
    }

    // @block I-A0387 Jump game DP
    // A place is reachable when some reachable place to its left can jump at least that far.
    public static boolean[] reachablePlaces(int[] jump) {
        int n = jump.length;
        boolean[] r = new boolean[n];
        if (n > 0) r[0] = true;
        for (int i = 1; i < n; i++) for (int j = 0; j < i && !r[i]; j++) if (r[j] && j + jump[j] >= i) r[i] = true;
        return r;
    }
    public static boolean canReachEnd(int[] jump) { return jump.length == 0 || Layer5.reachablePlaces(jump)[jump.length - 1]; }

    // @block I-A0390 Longest increasing subsequence O(n^2)
    // best[i] is the longest rising run of picks that ends with a[i]: one more than the best earlier smaller end.
    public static int[] risingEndingAt(int[] a) {
        int[] best = new int[a.length];
        for (int i = 0; i < a.length; i++) { best[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i]) best[i] = Math.max(best[i], best[j] + 1); }
        return best;
    }
    public static int longestRising(int[] a) { int[] b = Layer5.risingEndingAt(a); return a.length == 0 ? 0 : (int) Layer2.maxOf(a.length, i -> b[i]); }

    // @block I-A0395 Word break
    // ok[i] says the first i letters can be cut into words: some cut j before i has ok[j] and s[j..i) in the set.
    public static boolean wordBreak(String s, String... words) {
        Layer4.KeySet set = new Layer4.KeySet();
        for (String w : words) set.add(w);
        long[] ok = Layer3.tabulate(s.length(), (box, i) -> {
            if (i == 0) return 1L;
            for (int j = 0; j < i; j++) if (box[j] == 1 && set.contains(s.substring(j, i))) return 1L;
            return 0L;
        });
        return ok[s.length()] == 1;
    }
    // Counting the cuts instead of asking whether one exists: add where the boolean table said or.
    public static long wordBreakCount(String s, String... words) {
        Layer4.KeySet set = new Layer4.KeySet();
        for (String w : words) set.add(w);
        return Layer3.tabulate(s.length(), (box, i) -> {
            if (i == 0) return 1L;
            long ways = 0;
            for (int j = 0; j < i; j++) if (set.contains(s.substring(j, i))) ways += box[j];
            return ways;
        })[s.length()];
    }

    // @block I-A0397 Integer break
    // The table tries every first part j and keeps either j or its own best split for each side.
    public static long integerBreak(int n) {
        return Layer3.tabulate(n, (box, i) -> {
            long best = 0;
            for (int j = 1; j < i; j++) best = Layer2.keepMax(best, Math.max(j, box[j]) * Math.max(i - j, box[i - j]));
            return best;
        })[n];
    }
    // The table's answer has a shape: threes, with a four or a two at the end.
    public static long integerBreakByThrees(int n) {
        if (n <= 3) return n - 1;
        long p = 1;
        while (n > 4) { p *= 3; n -= 3; }
        return p * n;
    }

    // @block I-A0399 Tribonacci
    // Keep the last three and roll them forward, as Fibonacci kept two.
    public static long tribonacci(int n) {
        long a = 0, b = 1, c = 1;
        if (n == 0) return 0;
        for (int i = 3; i <= n; i++) { long d = a + b + c; a = b; b = c; c = d; }
        return n < 3 ? 1 : c;
    }
    public static long tribonacciMemo(int n) {
        return Layer3.memoized(n, (k, self) -> k == 0 ? 0L : k <= 2 ? 1L : self.applyAsLong(k - 1) + self.applyAsLong(k - 2) + self.applyAsLong(k - 3));
    }

    // @block I-A0402 Unbounded knapsack
    // Fill capacities from small to large; a box may add an item on top of a box that already holds that item.
    public static long unboundedKnapsack(int[] weight, int[] value, int room) {
        long[] best = new long[room + 1];
        for (int c = 1; c <= room; c++) for (int i = 0; i < weight.length; i++) if (weight[i] <= c) best[c] = Layer2.keepMax(best[c], best[c - weight[i]] + value[i]);
        return best[room];
    }
    // Ways to make an amount from coins when order does not matter: coins outside, amounts inside.
    public static long coinWays(int[] coins, int amount) {
        long[] ways = new long[amount + 1];
        ways[0] = 1;
        for (int c : coins) for (int x = c; x <= amount; x++) ways[x] += ways[x - c];
        return ways[amount];
    }
    // Fewest coins for an amount, or -1: the unbounded table with minimum in place of maximum.
    public static int fewestCoins(int[] coins, int amount) {
        int[] best = new int[amount + 1];
        Arrays.fill(best, Integer.MAX_VALUE);
        best[0] = 0;
        for (int x = 1; x <= amount; x++) for (int c : coins) if (c <= x && best[x - c] != Integer.MAX_VALUE) best[x] = Math.min(best[x], best[x - c] + 1);
        return best[amount] == Integer.MAX_VALUE ? -1 : best[amount];
    }

    // @block I-A0404 Subset sum
    // The 0/1 knapsack table with yes-or-no boxes answers whether some numbers make the target exactly.
    public static boolean subsetSum(int[] a, int target) { return target >= 0 && Layer4.subsetSumReachable(a, target)[target]; }
    public static boolean canSplitEqually(int[] a) { long s = 0; for (int x : a) s += x; return s % 2 == 0 && Layer5.subsetSum(a, (int) (s / 2)); }
    // Signs on every number to reach a target: the plus group must sum to (total + target) / 2. Count those groups.
    public static long signWays(int[] a, int target) {
        long s = 0;
        for (int x : a) s += x;
        if (Math.abs(target) > s || (s + target) % 2 != 0) return 0;
        int want = (int) ((s + target) / 2);
        long[] ways = new long[want + 1];
        ways[0] = 1;
        for (int x : a) for (int t = want; t >= x; t--) ways[t] += ways[t - x];
        return ways[want];
    }

    // @block I-A0408 Multi-dimensional knapsack
    // Two limits at once: the table has an axis for each, walked downward on both so each item is used once.
    public static long knapsack2D(int[] w1, int[] w2, int[] value, int room1, int room2) {
        long[][] best = new long[room1 + 1][room2 + 1];
        for (int i = 0; i < value.length; i++)
            for (int a = room1; a >= w1[i]; a--) for (int b = room2; b >= w2[i]; b--)
                best[a][b] = Layer2.keepMax(best[a][b], best[a - w1[i]][b - w2[i]] + value[i]);
        return best[room1][room2];
    }
    // Most strings that fit in a budget of zeros and ones: each string costs its zeros and its ones and is worth one.
    public static long mostStrings(int zeros, int ones, String... strs) {
        int[] z = new int[strs.length], o = new int[strs.length], v = new int[strs.length];
        for (int i = 0; i < strs.length; i++) { for (char ch : strs[i].toCharArray()) if (ch == '0') z[i]++; else o[i]++; v[i] = 1; }
        return Layer5.knapsack2D(z, o, v, zeros, ones);
    }
    public static boolean flatSecondLimitIsKnapsack(int[] w, int[] v, int room) { return Layer5.knapsack2D(w, new int[w.length], v, room, 0) == Layer4.knapsackTable(w, v, room); }

    // @block I-A0409 Group knapsack
    // groups[g] lists choices {weight, value}; for each group, every capacity tries each choice against the table
    // of the groups before it, so at most one choice per group is taken.
    public static long groupKnapsack(int[][][] groups, int room) {
        long[] best = new long[room + 1];
        for (int[][] g : groups) {
            long[] next = best.clone();
            for (int c = 0; c <= room; c++) for (int[] ch : g) if (ch[0] <= c) next[c] = Layer2.keepMax(next[c], best[c - ch[0]] + ch[1]);
            best = next;
        }
        return best[room];
    }
    public static boolean singleChoiceGroupsAreKnapsack(int[] w, int[] v, int room) {
        int[][][] groups = new int[w.length][][];
        for (int i = 0; i < w.length; i++) groups[i] = new int[][]{{w[i], v[i]}};
        return Layer5.groupKnapsack(groups, room) == Layer4.knapsackTable(w, v, room);
    }

    // @block I-A0435 Paint house
    // Each house's cost for a colour adds the cheapest other colour of the house before.
    public static long paintHouses(int[][] cost) {
        if (cost.length == 0) return 0;
        int k = cost[0].length;
        long[] prev = new long[k];
        for (int[] house : cost) {
            long[] cur = new long[k];
            for (int c = 0; c < k; c++) { long best = Long.MAX_VALUE; for (int d = 0; d < k; d++) if (d != c || k == 1) best = Layer2.keepMin(best, prev[d]); cur[c] = house[c] + best; }
            prev = cur;
        }
        long[] last = prev;
        return Layer2.minOf(k, i -> last[i]);
    }

    // @block I-A0445 Longest palindromic substring DP
    // pal[i][j] is true when s[i..j] reads the same both ways: its ends match and the inside does. Fill by length.
    public static boolean[][] palindromeTable(String s) {
        int n = s.length();
        boolean[][] pal = new boolean[n][n];
        for (int len = 1; len <= n; len++) for (int i = 0; i + len - 1 < n; i++) {
            int j = i + len - 1;
            pal[i][j] = s.charAt(i) == s.charAt(j) && (len <= 2 || pal[i + 1][j - 1]);
        }
        return pal;
    }
    public static String longestPalindromeByTable(String s) {
        boolean[][] pal = Layer5.palindromeTable(s);
        int bi = 0, bj = -1;
        for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) if (pal[i][j] && j - i > bj - bi) { bi = i; bj = j; }
        return s.substring(bi, bj + 1);
    }
    public static boolean tableAgreesWithPlain(String s) {
        boolean[][] pal = Layer5.palindromeTable(s);
        for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) if (pal[i][j] != Layer3.plainPalindrome(s, i, j)) return false;
        return true;
    }

    // @block I-A0461 Matrix chain multiplication
    // dims has one more entry than there are matrices. cost[i][j] tries every last split k between them.
    public static long matrixChain(int[] dims) {
        int m = dims.length - 1;
        if (m <= 1) return 0;
        long[][] cost = new long[m][m];
        for (int len = 2; len <= m; len++) for (int i = 0; i + len - 1 < m; i++) {
            int j = i + len - 1;
            cost[i][j] = Long.MAX_VALUE;
            for (int k = i; k < j; k++) cost[i][j] = Layer2.keepMin(cost[i][j], cost[i][k] + cost[k + 1][j] + (long) dims[i] * dims[k + 1] * dims[j + 1]);
        }
        return cost[0][m - 1];
    }
    public static long matrixChainByMemo(int[] dims) {
        int m = dims.length - 1;
        if (m <= 1) return 0;
        return Layer3.memoized((long) m - 1, (st, self) -> {
            int i = (int) (st / m), j = (int) (st % m);
            if (i == j) return 0L;
            long best = Long.MAX_VALUE;
            for (int k = i; k < j; k++) best = Layer2.keepMin(best, self.applyAsLong((long) i * m + k) + self.applyAsLong((long) (k + 1) * m + j) + (long) dims[i] * dims[k + 1] * dims[j + 1]);
            return best;
        });
    }

    // @block I-A0476 Egg drop
    // From (eggs, floors), try each first floor: the egg breaks (fewer eggs, floors below) or not (floors above).
    // Take the worse outcome, then the best first floor.
    public static long eggDrop(int eggs, int floors) {
        int f1 = floors + 1;
        return Layer3.memoized((long) eggs * f1 + floors, (st, self) -> {
            int e = (int) (st / f1), f = (int) (st % f1);
            if (f == 0) return 0L;
            if (e == 1) return (long) f;
            long best = Long.MAX_VALUE;
            for (int x = 1; x <= f; x++) best = Layer2.keepMin(best, 1 + Math.max(self.applyAsLong((long) (e - 1) * f1 + x - 1), self.applyAsLong((long) e * f1 + f - x)));
            return best;
        });
    }
    // Turned around: with m drops and e eggs, the most floors one can settle is reach(m-1, e-1) + reach(m-1, e) + 1.
    public static long eggDropByMoves(int eggs, int floors) {
        long[] reach = new long[eggs + 1];
        long m = 0;
        while (reach[eggs] < floors) { m++; for (int e = eggs; e >= 1; e--) reach[e] = reach[e] + reach[e - 1] + 1; }
        return m;
    }

    // @block I-A0483 Assign tasks to workers
    // Workers are placed in order; the mask of tasks already taken says which worker is next (its bit count).
    public static long assignTasks(int[][] cost) {
        int n = cost.length;
        if (n == 0) return 0;
        int full = (1 << n) - 1;
        return Layer3.memoized(0, (mask, self) -> {
            int m = (int) (long) mask;
            if (m == full) return 0L;
            int worker = Integer.bitCount(m);
            long best = Long.MAX_VALUE;
            for (int t = 0; t < n; t++) if ((m >> t & 1) == 0) best = Layer2.keepMin(best, cost[worker][t] + self.applyAsLong(m | 1 << t));
            return best;
        });
    }

    // @block I-A0492 Ways to wear different hats
    // Go hat by hat; ways[mask] counts the ways the people in mask already wear different hats they like.
    public static long hatWays(int[][] likes) {
        int n = likes.length, hats = 0;
        for (int[] l : likes) for (int h : l) hats = Math.max(hats, h);
        List<List<Integer>> wearers = new ArrayList<>();
        for (int h = 0; h <= hats; h++) wearers.add(new ArrayList<>());
        for (int p = 0; p < n; p++) for (int h : likes[p]) wearers.get(h).add(p);
        long[] ways = new long[1 << n];
        ways[0] = 1;
        for (int h = 0; h <= hats; h++) {
            long[] next = ways.clone();
            for (int mask = 0; mask < (1 << n); mask++) if (ways[mask] != 0)
                for (int p : wearers.get(h)) if ((mask >> p & 1) == 0) next[mask | 1 << p] = Layer1.addMod(next[mask | 1 << p], ways[mask], Layer1.MOD);
            ways = next;
        }
        return ways[(1 << n) - 1];
    }

    // @block I-A0498 Sum over subsets (SOS DP)
    // Fold in one bit at a time: after bit b, g[mask] sums f over submasks that differ from mask only in bits up to b.
    public static long[] subsetTotals(long[] f, int bits) {
        long[] g = f.clone();
        for (int b = 0; b < bits; b++) for (int mask = 0; mask < (1 << bits); mask++) if ((mask >> b & 1) == 1) g[mask] += g[mask ^ 1 << b];
        return g;
    }
    public static long[] subsetTotalsSlow(long[] f, int bits) {
        long[] g = new long[1 << bits];
        for (int mask = 0; mask < (1 << bits); mask++) { int m = mask; Layer3.eachSubmask(m, sub -> g[m] += f[sub]); }
        return g;
    }

    // @block I-A0505 Stock with two transactions
    // Four running bests: after the first buy, first sell, second buy and second sell.
    public static long bestTwoTrades(int[] price) {
        long buy1 = Long.MIN_VALUE / 4, sell1 = 0, buy2 = Long.MIN_VALUE / 4, sell2 = 0;
        for (int p : price) { buy1 = Math.max(buy1, -p); sell1 = Math.max(sell1, buy1 + p); buy2 = Math.max(buy2, sell1 - p); sell2 = Math.max(sell2, buy2 + p); }
        return sell2;
    }
    // The slow check: split the days at every point and take the best single trade on each side.
    public static long bestTwoTradesBySplit(int[] price) {
        long best = 0;
        for (int k = 0; k <= price.length; k++) best = Layer2.keepMax(best, Layer4.bestSingleTrade(Arrays.copyOfRange(price, 0, k)) + Layer4.bestSingleTrade(Arrays.copyOfRange(price, k, price.length)));
        return best;
    }

    // @block I-A0506 Stock with infinite transactions
    // Every rise from one day to the next is a trade worth taking.
    public static long bestManyTrades(int[] price) { long s = 0; for (int i = 1; i < price.length; i++) s += Math.max(0, price[i] - price[i - 1]); return s; }
    // With a fee per trade the rises no longer add; keep the best cash and the best holding instead.
    public static long bestManyTradesWithFee(int[] price, int fee) {
        long cash = 0, hold = Long.MIN_VALUE / 4;
        for (int p : price) { long c = Math.max(cash, hold + p - fee); hold = Math.max(hold, cash - p); cash = c; }
        return cash;
    }

    // @block I-A0508 Student attendance record
    // State: absences so far (0 or 1) and the current late run (0 to 2). Each day adds P, A or L.
    public static long attendanceRecords(int n) {
        long[][] ways = new long[2][3];
        ways[0][0] = 1;
        for (int day = 0; day < n; day++) {
            long[][] next = new long[2][3];
            for (int a = 0; a < 2; a++) for (int l = 0; l < 3; l++) {
                long w = ways[a][l];
                if (w == 0) continue;
                next[a][0] = Layer1.addMod(next[a][0], w, Layer1.MOD);
                if (a == 0) next[1][0] = Layer1.addMod(next[1][0], w, Layer1.MOD);
                if (l < 2) next[a][l + 1] = Layer1.addMod(next[a][l + 1], w, Layer1.MOD);
            }
            ways = next;
        }
        long total = 0;
        for (long[] row : ways) for (long w : row) total = Layer1.addMod(total, w, Layer1.MOD);
        return total;
    }
    public static long attendanceSlow(int n) {
        long count = 0;
        int all = 1;
        for (int i = 0; i < n; i++) all *= 3;
        for (int code = 0; code < all; code++) {
            String rec = "";
            for (int i = 0, c = code; i < n; i++, c /= 3) rec += "PAL".charAt(c % 3);
            if (rec.indexOf('A') == rec.lastIndexOf('A') && !rec.contains("LLL")) count++;
        }
        return count;
    }

    // @block I-A0509 Dice roll with constraints
    // ways[s] after r rolls counts the sequences that total s; each roll adds the ways for each face.
    public static long diceWays(int dice, int faces, int target) {
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int r = 0; r < dice; r++) {
            long[] next = new long[target + 1];
            for (int s = 0; s <= target; s++) if (ways[s] != 0) for (int f = 1; f <= faces && s + f <= target; f++) next[s + f] = Layer1.addMod(next[s + f], ways[s], Layer1.MOD);
            ways = next;
        }
        return ways[target];
    }

    // @block I-A0510 Flip game
    // A move turns two neighbouring plus signs into minus signs. A position is won when some move leaves a lost one.
    public static List<String> flipMoves(String s) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i + 1 < s.length(); i++) if (s.charAt(i) == '+' && s.charAt(i + 1) == '+') out.add(s.substring(0, i) + "--" + s.substring(i + 2));
        return out;
    }
    public static boolean flipWins(String s, Map<String, Boolean> seen) {
        Boolean known = seen.get(s);
        if (known != null) return known;
        boolean win = false;
        for (String next : Layer5.flipMoves(s)) if (!Layer5.flipWins(next, seen)) { win = true; break; }
        seen.put(s, win);
        return win;
    }
    public static boolean canWinFlip(String s) { return Layer5.flipWins(s, new HashMap<>()); }

    // @block I-A0511 Stone game II
    // From place i with limit m the mover takes x piles (1 to 2m); what the mover collects is what is left minus
    // the best the other player then collects. The running totals of what is left come from the prefix sums.
    public static long stoneGameII(int[] piles) {
        int n = piles.length;
        if (n == 0) return 0;
        long[] pre = Layer3.prefix(piles);
        long total = pre[n];
        int w = n + 1;
        return Layer3.memoized(1, (st, self) -> {
            int i = (int) (st / w), m = (int) (st % w);
            long left = total - pre[i];
            if (i + 2 * m >= n) return left;
            long best = 0;
            for (int x = 1; x <= 2 * m; x++) best = Layer2.keepMax(best, left - self.applyAsLong((long) (i + x) * w + Math.min(n, Math.max(m, x))));
            return best;
        });
    }

    // @block I-A0513 Sprague-Grundy
    // A position's value is the smallest number no move reaches (the mex). For a heap where any of the given
    // amounts may be taken, fill the values upward.
    public static int[] grundyTable(int max, int... moves) {
        int[] g = new int[max + 1];
        for (int x = 1; x <= max; x++) {
            boolean[] seen = new boolean[moves.length + 2];
            for (int m : moves) if (m <= x && g[x - m] < seen.length) seen[g[x - m]] = true;
            int v = 0;
            while (seen[v]) v++;
            g[x] = v;
        }
        return g;
    }
    // A sum of separate heaps is lost for the mover exactly when the values xor to zero.
    public static boolean sumOfGamesWins(int[] heaps, int... moves) {
        int max = 0;
        for (int h : heaps) max = Math.max(max, h);
        int[] g = Layer5.grundyTable(max, moves);
        int x = 0;
        for (int h : heaps) x ^= g[h];
        return x != 0;
    }
    // When any amount may be taken, each heap's value is its size, and the rule is plain Nim.
    public static boolean anyAmountIsNim(int[] heaps) {
        int max = 0;
        for (int h : heaps) max = Math.max(max, h);
        int[] all = new int[max];
        for (int i = 0; i < max; i++) all[i] = i + 1;
        return Layer5.sumOfGamesWins(heaps, all) == Layer1.nimMoverWins(heaps);
    }
    // Taking one to three stones, the values cycle 0,1,2,3, which agrees with the layer-4 memo.
    public static boolean oneToThreeAgrees(int max) {
        int[] g = Layer5.grundyTable(max, 1, 2, 3);
        for (int x = 0; x <= max; x++) if ((g[x] != 0) != Layer4.wins(x)) return false;
        return true;
    }

    // @block I-A0520 Divisor game
    // The mover takes away a proper divisor x of n (0 < x < n). Remember who wins from each n.
    public static boolean divisorGameWins(int n) {
        return Layer3.memoized(n, (k, self) -> {
            for (int x = 1; x < k; x++) if (k % x == 0 && self.applyAsLong(k - x) == 0) return 1L;
            return 0L;
        }) == 1;
    }
    public static boolean evenWins(int upTo) {
        for (int n = 1; n <= upTo; n++) if (Layer5.divisorGameWins(n) != (n % 2 == 0)) return false;
        return true;
    }

    // @block I-A0522 Digit DP
    // Count numbers 0..limit whose digits drive a small machine to an accepted state. Fill digits from the left,
    // remembering (place, state, still equal to the limit). step returns the next state or -1 to reject.
    public static long countUpTo(long limit, int states, int start, IntBinaryOperator step, IntPredicate accept) {
        if (limit < 0) return 0;
        String s = Long.toString(limit);
        int len = s.length();
        return Layer3.memoized(((long) start) * 2 + 1, (st, self) -> {
            int tight = (int) (st % 2);
            long rest = st / 2;
            int state = (int) (rest % states), pos = (int) (rest / states);
            if (pos == len) return accept.test(state) ? 1L : 0L;
            int top = tight == 1 ? s.charAt(pos) - '0' : 9;
            long total = 0;
            for (int d = 0; d <= top; d++) {
                int nx = step.applyAsInt(state, d);
                if (nx < 0) continue;
                total += self.applyAsLong(((long) (pos + 1) * states + nx) * 2 + (tight == 1 && d == top ? 1 : 0));
            }
            return total;
        });
    }
    public static long countWithDigitSum(long limit, int sum) { return Layer5.countUpTo(limit, sum + 2, 0, (st, d) -> Math.min(st + d, sum + 1), st -> st == sum); }
    public static long countWithDigitSumSlow(long limit, int sum) {
        long c = 0;
        for (long x = 0; x <= limit; x++) { long s = 0; for (long y = x; y > 0; y /= 10) s += y % 10; if (s == sum) c++; }
        return c;
    }
    // Numbers up to limit with no digit 4: the machine has one state and rejects the digit.
    public static long countWithoutFour(long limit) { return Layer5.countUpTo(limit, 1, 0, (st, d) -> d == 4 ? -1 : 0, st -> true); }

    // @block I-A0527 Catalan counting
    // c[n] adds, for each size k of the first block, c[k] ways inside it times c[n-1-k] ways for the rest.
    public static long[] catalan(int n) {
        long[] c = new long[n + 1];
        c[0] = 1;
        for (int m = 1; m <= n; m++) for (int k = 0; k < m; k++) c[m] += c[k] * c[m - 1 - k];
        return c;
    }
    public static boolean catalanAgreesWithChoose(int n) {
        long[] c = Layer5.catalan(n);
        for (int k = 0; k <= n; k++) if (c[k] != Layer4.choose(2 * k, k) / (k + 1)) return false;
        return true;
    }

    // @block I-A0528 Stirling numbers
    // s[n][k]: the last item joins one of the k groups already made, or starts a group of its own.
    public static long[][] stirlingSecond(int n) {
        long[][] s = new long[n + 1][n + 1];
        s[0][0] = 1;
        for (int i = 1; i <= n; i++) for (int k = 1; k <= i; k++) s[i][k] = k * s[i - 1][k] + s[i - 1][k - 1];
        return s;
    }
    // Every map from n items onto k labels is counted once by which labels it hits and how it splits the items.
    public static boolean surjectionsAgree(int n, int k) {
        long[][] s = Layer5.stirlingSecond(n);
        long sum = 0;
        for (int j = 0; j <= Math.min(n, k); j++) sum += Layer4.choose(k, j) * Layer2.factorial(j) * s[n][j];
        long power = 1;
        for (int i = 0; i < n; i++) power *= k;
        return sum == power;
    }

    // @block I-A0530 Derangements
    // The first item goes to one of n-1 places; that item either swaps back or does not.
    public static long derangements(int n) {
        long a = 1, b = 0;
        if (n == 0) return 1;
        for (int i = 2; i <= n; i++) { long c = (i - 1) * (a + b); a = b; b = c; }
        return b;
    }
    // The same count by inclusion and exclusion over the items forced to stay home.
    public static boolean derangementsAgree(int n) {
        long sum = 0;
        for (int k = 0; k <= n; k++) sum += (k % 2 == 0 ? 1 : -1) * Layer4.choose(n, k) * Layer2.factorial(n - k);
        return sum == Layer5.derangements(n);
    }

    // @block I-A0532 Dice probability
    // p[s] after r dice is the chance of total s; each die spreads each total over the faces equally.
    public static double[] diceTotals(int dice, int faces) {
        double[] p = {1};
        for (int r = 0; r < dice; r++) {
            double[] next = new double[p.length + faces];
            for (int s = 0; s < p.length; s++) for (int f = 1; f <= faces; f++) next[s + f] += p[s] / faces;
            p = next;
        }
        return p;
    }

    // @block I-A0536 Count vowel permutations
    // a may be followed by e; e by a or i; i by any but i; o by i or u; u by a. Step the counts per last vowel.
    public static long vowelStrings(int n) {
        long[] c = {1, 1, 1, 1, 1};
        int[][] after = {{1}, {0, 2}, {0, 1, 3, 4}, {2, 4}, {0}};
        for (int len = 1; len < n; len++) {
            long[] next = new long[5];
            for (int v = 0; v < 5; v++) for (int w : after[v]) next[w] = Layer1.addMod(next[w], c[v], Layer1.MOD);
            c = next;
        }
        long t = 0;
        for (long x : c) t = Layer1.addMod(t, x, Layer1.MOD);
        return n == 0 ? 0 : t;
    }

    // @block I-A0545 Monotone queue optimization
    // best[i] = a[i] + the best of best[i-k..i-1]. A deque keeps those candidates with falling values, so the front
    // is the best and each index enters and leaves once.
    public static long bestJumpScore(int[] a, int k) {
        int n = a.length;
        long[] best = new long[n];
        Layer3.Deque dq = new Layer3.Deque();
        for (int i = 0; i < n; i++) {
            while (!dq.isEmpty() && dq.peekFront() < i - k) dq.pollFront();
            best[i] = a[i] + (dq.isEmpty() ? 0 : best[dq.peekFront()]);
            while (!dq.isEmpty() && best[dq.peekBack()] <= best[i]) dq.pollBack();
            dq.addBack(i);
        }
        return n == 0 ? 0 : best[n - 1];
    }
    public static long bestJumpScoreSlow(int[] a, int k) {
        int n = a.length;
        long[] best = new long[n];
        for (int i = 0; i < n; i++) { long b = Long.MIN_VALUE; for (int j = Math.max(0, i - k); j < i; j++) b = Math.max(b, best[j]); best[i] = a[i] + (i == 0 ? 0 : b); }
        return n == 0 ? 0 : best[n - 1];
    }
    // The window maxima of a plain row are the same deque with no table behind it.
    public static boolean dequeIsWindowMax(int[] a, int k) {
        int[] fromLayer4 = Layer4.windowMax(a, k);
        Layer3.Deque dq = new Layer3.Deque();
        for (int i = 0; i < a.length; i++) {
            while (!dq.isEmpty() && dq.peekFront() <= i - k) dq.pollFront();
            while (!dq.isEmpty() && a[dq.peekBack()] <= a[i]) dq.pollBack();
            dq.addBack(i);
            if (i >= k - 1 && a[dq.peekFront()] != fromLayer4[i - k + 1]) return false;
        }
        return true;
    }

    // @block I-A0547 Aliens trick (lambda optimization)
    // With a fee charged per trade, unlimited trading has an easy table. Ties go to fewer trades. Returns
    // {profit after fees, trades}.
    public static long[] tradesWithPenalty(int[] price, long fee) {
        long cash = 0, cashN = 0, hold = Long.MIN_VALUE / 4, holdN = 0;
        for (int p : price) {
            long sellV = hold + p - fee, sellN = holdN + 1;
            long buyV = cash - p, buyN = cashN;
            if (buyV > hold || (buyV == hold && buyN < holdN)) { hold = buyV; holdN = buyN; }
            if (sellV > cash || (sellV == cash && sellN < cashN)) { cash = sellV; cashN = sellN; }
        }
        return new long[]{cash, cashN};
    }
    // At most k trades: halve on the fee for the smallest one at which the best plan uses k or fewer trades,
    // then give back the fee on k trades.
    public static long bestKTrades(int[] price, int k) {
        long top = 1;
        for (int p : price) top += p;
        long fee = Layer4.smallestEnough(0, top, f -> Layer5.tradesWithPenalty(price, f)[1] <= k);
        return Layer5.tradesWithPenalty(price, fee)[0] + fee * k;
    }
    public static long bestKTradesSlow(int[] price, int k) {
        long[] buy = new long[k + 1], sell = new long[k + 1];
        Arrays.fill(buy, Long.MIN_VALUE / 4);
        for (int p : price) for (int t = 1; t <= k; t++) { buy[t] = Math.max(buy[t], sell[t - 1] - p); sell[t] = Math.max(sell[t], buy[t] + p); }
        return sell[k];
    }

    // @block I-A0605 Weighted job scheduling contrast
    // Jobs {start, end, profit} sorted by end. best[i] for the first i jobs: skip job i-1, or take it on top of the
    // best for the jobs that end by its start, found by halving over the ends.
    public static long weightedJobs(int[][] jobs) {
        int[][] js = jobs.clone();
        Layer1.sort(js, Layer2.byColumns(1));
        int n = js.length;
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) ends[i] = js[i][1];
        long[] best = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            int before = Layer3.upperBound(ends, js[i - 1][0]);
            best[i] = Math.max(best[i - 1], best[Math.min(before, i - 1)] + js[i - 1][2]);
        }
        return best[n];
    }
    public static long weightedJobsSlow(int[][] jobs) {
        int n = jobs.length;
        long best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            boolean ok = true;
            long sum = 0;
            for (int i = 0; i < n && ok; i++) if ((mask >> i & 1) == 1) {
                sum += jobs[i][2];
                for (int j = i + 1; j < n; j++) if ((mask >> j & 1) == 1 && jobs[i][0] < jobs[j][1] && jobs[j][0] < jobs[i][1]) ok = false;
            }
            if (ok) best = Math.max(best, sum);
        }
        return best;
    }

    // ---------------------------------------------------------------- keys, strings, counting and two structures

    // @block I-A0642 Group anagrams
    // A word's letter counts are a key every anagram shares; the hash table maps each key to its group's number.
    public static List<List<String>> anagramGroups(String... words) {
        Layer3.HashTable groupOf = new Layer3.HashTable();
        List<List<String>> groups = new ArrayList<>();
        for (String w : words) {
            String key = Arrays.toString(Layer3.letterFrequencies(w));
            Integer g = groupOf.get(key);
            if (g == null) { g = groups.size(); groupOf.put(key, g); groups.add(new ArrayList<>()); }
            groups.get(g).add(w);
        }
        return groups;
    }
    public static boolean groupsAgreeWithLayer4(String... words) {
        List<Set<String>> mine = new ArrayList<>(), theirs = new ArrayList<>();
        for (List<String> g : Layer5.anagramGroups(words)) mine.add(new HashSet<>(g));
        for (List<String> g : Layer4.groupAnagrams(words)) theirs.add(new HashSet<>(g));
        return new HashSet<>(mine).equals(new HashSet<>(theirs));
    }

    // @block I-A0644 Longest consecutive sequence
    // Put the values in a set and count upward only from a value whose one-smaller value is missing.
    // Neighbours are reckoned in long, so the largest int has no next value and the smallest no previous one, and a
    // repeated start is counted once, which keeps the walk linear.
    public static int longestConsecutive(int[] a) {
        Layer4.KeySet set = new Layer4.KeySet(), started = new Layer4.KeySet();
        for (int x : a) set.add(Long.toString(x));
        int best = 0;
        for (int x : a) {
            if (set.contains(Long.toString((long) x - 1)) || started.contains(Long.toString(x))) continue;
            started.add(Long.toString(x));
            int run = 1;
            while (set.contains(Long.toString((long) x + run))) run++;
            best = Math.max(best, run);
        }
        return best;
    }
    // The slow way: sort, drop repeats, and find the longest run of steps of one.
    public static int longestConsecutiveBySort(int[] a) {
        int[] b = Arrays.stream(a).distinct().toArray();
        Layer1.sort(b);
        return Layer2.longestRun(b.length, i -> b[i] == b[i - 1] + 1);
    }

    // @block I-A0656 Time-based key-value store
    // Each key keeps its times in rising order with the values set then; a lookup halves for the last time not after t.
    public static class TimeMap {
        public final Layer3.HashTable slot = new Layer3.HashTable();
        public final List<List<Integer>> times = new ArrayList<>();
        public final List<List<String>> values = new ArrayList<>();
        public void set(String key, String value, int time) {
            Integer s = slot.get(key);
            if (s == null) { s = times.size(); slot.put(key, s); times.add(new ArrayList<>()); values.add(new ArrayList<>()); }
            times.get(s).add(time);
            values.get(s).add(value);
        }
        public String get(String key, int time) {
            Integer s = slot.get(key);
            if (s == null) return "";
            int[] ts = times.get(s).stream().mapToInt(Integer::intValue).toArray();
            int at = Layer3.upperBound(ts, time) - 1;
            return at < 0 ? "" : values.get(s).get(at);
        }
    }
    public static List<String> timeMapRun(String[][] sets, String key, int... askTimes) {
        TimeMap m = new TimeMap();
        for (String[] s : sets) m.set(s[0], s[1], Integer.parseInt(s[2]));
        List<String> out = new ArrayList<>();
        for (int t : askTimes) out.add(m.get(key, t));
        return out;
    }

    // @block I-A0694 Shortest palindrome with KMP
    // The longest palindromic start of s is the longest border of s, a separator, and s reversed. Mirror the rest in front.
    public static String shortestPalindrome(String s) {
        String r = Layer3.reversed(s);
        int[] b = Layer4.borders(s + "#" + r);
        int keep = b[b.length - 1];
        return r.substring(0, s.length() - keep) + s;
    }
    public static String shortestPalindromeSlow(String s) {
        int keep = s.length();
        while (keep > 0 && !Layer3.plainPalindrome(s, 0, keep - 1)) keep--;
        return Layer3.reversed(s.substring(keep)) + s;
    }

    // @block I-A0763 Lucas theorem
    // Write n and k in base p; n choose k mod p is the product of the small binomials of matching digits.
    public static long lucas(long n, long k, int p) {
        long r = 1 % p;
        while (n > 0 || k > 0) {
            int ni = (int) Layer0.remainder(n, (long) p), ki = (int) Layer0.remainder(k, (long) p);
            if (ki > ni) return 0;
            r = r * (Layer4.choose(ni, ki) % p) % p;
            n = Layer0.quotient(n, (long) p);
            k = Layer0.quotient(k, (long) p);
        }
        return r;
    }
    public static boolean lucasAgrees(int n, int p) {
        for (int k = 0; k <= n; k++) if (Layer5.lucas(n, k, p) != Layer4.choose(n, k) % p) return false;
        return true;
    }

    // @block I-A0766 Stars and bars
    // n like items and k-1 dividers in a row of n+k-1 places: choose the dividers' places.
    public static long shareAmong(int items, int boxes) { return boxes == 0 ? (items == 0 ? 1 : 0) : Layer4.choose(items + boxes - 1, boxes - 1); }
    // Every box gets at least one: hand one to each box first, then share the rest.
    public static long shareAtLeastOne(int items, int boxes) { return items < boxes ? 0 : Layer5.shareAmong(items - boxes, boxes); }
    public static long shareSlow(int items, int boxes) {
        if (boxes == 0) return items == 0 ? 1 : 0;
        long ways = 0;
        for (int first = 0; first <= items; first++) ways += Layer5.shareSlow(items - first, boxes - 1);
        return ways;
    }

    // @block I-A0895 2D binary indexed tree
    // A Fenwick tree whose boxes are Fenwick rows over the columns. A rectangle sum is four corner prefix sums.
    public static class Fenwick2D {
        public final long[][] box;
        public Fenwick2D(int rows, int cols) { box = new long[rows + 1][cols + 1]; }
        public void add(int r, int c, long delta) {
            for (int i = r + 1; i < box.length; i += Layer1.lowestBit(i))
                for (int j = c + 1; j < box[0].length; j += Layer1.lowestBit(j)) box[i][j] += delta;
        }
        public long prefix(int rows, int cols) {
            long s = 0;
            for (int i = rows; i > 0; i -= Layer1.lowestBit(i)) for (int j = cols; j > 0; j -= Layer1.lowestBit(j)) s += box[i][j];
            return s;
        }
        public long rect(int r1, int c1, int r2, int c2) { return prefix(r2 + 1, c2 + 1) - prefix(r1, c2 + 1) - prefix(r2 + 1, c1) + prefix(r1, c1); }
    }
    public static boolean fenwick2DAgrees(int[][] g) {
        int rows = g.length, cols = g[0].length;
        Fenwick2D f = new Fenwick2D(rows, cols);
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) f.add(r, c, g[r][c]);
        for (int r1 = 0; r1 < rows; r1++) for (int c1 = 0; c1 < cols; c1++) for (int r2 = r1; r2 < rows; r2++) for (int c2 = c1; c2 < cols; c2++)
            if (f.rect(r1, c1, r2, c2) != Layer4.rectangleSum(g, r1, c1, r2, c2)) return false;
        return true;
    }
    // One row alone is the layer-4 tree.
    public static boolean oneRowIsFenwick(int[] a) {
        Fenwick2D f = new Fenwick2D(1, a.length);
        Layer4.Fenwick g = new Layer4.Fenwick(a.length);
        for (int i = 0; i < a.length; i++) { f.add(0, i, a[i]); g.add(i, a[i]); }
        for (int i = 0; i <= a.length; i++) if (f.prefix(1, i) != g.prefix(i)) return false;
        return true;
    }

    // @block I-A0902 LFU cache
    // Each use count has its own recency list; a table finds each key. When full, evict the oldest key of the
    // smallest count, then a new key starts at count one.
    public static class LFUCache {
        public final int capacity;
        public final Map<Integer, long[]> entry = new HashMap<>();
        public final Map<Integer, LinkedHashSet<Integer>> byCount = new HashMap<>();
        public int least;
        public LFUCache(int capacity) { this.capacity = capacity; }
        public void touch(int key) {
            long[] e = entry.get(key);
            int c = (int) e[1];
            byCount.get(c).remove(key);
            if (byCount.get(c).isEmpty() && least == c) least = c + 1;
            e[1] = c + 1;
            byCount.computeIfAbsent(c + 1, x -> new LinkedHashSet<>()).add(key);
        }
        public int get(int key) {
            if (!entry.containsKey(key)) return -1;
            touch(key);
            return (int) entry.get(key)[0];
        }
        public void put(int key, int value) {
            if (capacity <= 0) return;
            if (entry.containsKey(key)) { entry.get(key)[0] = value; touch(key); return; }
            if (entry.size() == capacity) {
                Iterator<Integer> it = byCount.get(least).iterator();
                int out = it.next();
                it.remove();
                entry.remove(out);
            }
            entry.put(key, new long[]{value, 1});
            byCount.computeIfAbsent(1, x -> new LinkedHashSet<>()).add(key);
            least = 1;
        }
    }
    // Run a list of steps {0, key} for get or {1, key, value} for put; gets report their answers.
    public static List<Integer> lfuRun(int capacity, int[][] steps) {
        LFUCache c = new LFUCache(capacity);
        List<Integer> out = new ArrayList<>();
        for (int[] s : steps) if (s[0] == 0) out.add(c.get(s[1])); else c.put(s[1], s[2]);
        return out;
    }
    // With every key used once, it drops the oldest, as the layer-4 recency cache does.
    public static boolean singleUseIsLRU(int capacity, int... keys) {
        LFUCache f = new LFUCache(capacity);
        Layer4.LRUCache r = new Layer4.LRUCache(capacity);
        for (int k : keys) { f.put(k, k); r.put(k, k); }
        for (int k : keys) if ((f.entry.containsKey(k) ? k : -1) != r.get(k)) return false;
        return true;
    }
    // ---- the checks
    public static void selfCheck() {
        // windows
        assert Layer5.fourSum(new int[]{1, 0, -1, 0, -2, 2}, 0).size() == 3;
        assert Layer5.longestAtMostKDistinct(new int[]{1, 2, 1, 2, 3}, 2) == 4;
        assert Layer5.countAtMostKDistinct(new int[]{1, 2, 1}, 1) == 3;
        assert Layer5.countExactlyKDistinct(new int[]{1, 2, 1, 2, 3}, 2) == 7;
        assert Layer5.minWindow("ADOBECODEBANC", "ABC").equals("BANC");
        assert Layer5.minWindowLength("a", "aa") == -1 || Layer5.minWindowLength("a", "aa") == 0;
        assert Layer5.productLessThan(new int[]{10, 5, 2, 6}, 100) == 8;
        assert Layer5.longestOnesWithFlips(new int[]{1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0}, 2) == 6;
        assert Layer5.longestAfterReplacements("aababba", 1) == 4;
        assert Layer5.longestAfterReplacementsSlow("aababba", 1) == Layer5.longestAfterReplacements("aababba", 1);
        assert Layer5.longestNoRepeat("abcabcbb") == 3;
        assert Layer5.anagramStarts("cbaebabacd", "abc").equals(Arrays.asList(0, 6));
        assert Layer5.startsAreAnagrams("abab", "ab");
        assert Layer5.stretchesWithSum(new int[]{1, 1, 1}, 2) == 2;
        assert Layer5.stretchesDivisibleBy(new int[]{4, 5, 0, -2, -3, 1}, 5) == 7;
        assert Layer5.twoSumIsTheSameLookup(new int[]{2, 7, 11, 15}, 9) && Layer5.twoSumIsTheSameLookup(new int[]{1, 2}, 9);
        assert !Layer5.carFits(new int[][]{{2, 1, 5}, {3, 3, 7}}, 4) && Layer5.carFits(new int[][]{{2, 1, 5}, {3, 3, 7}}, 5);
        assert Layer5.roomsNeeded(new int[][]{{0, 30}, {5, 10}, {15, 20}}) == 2;
        assert Layer5.roomsByCoverCounts(new int[][]{{0, 30}, {5, 10}, {15, 20}}, 31) == 2;
        assert Layer5.shortestSumAtLeast(new int[]{2, -1, 2}, 3) == 3 && Layer5.shortestSumAtLeast(new int[]{1, 2}, 4) == -1;
        assert Layer5.positiveAgreesWithWindow(new int[]{2, 3, 1, 2, 4, 3}, 7);
        assert Layer5.findDuplicate(new int[]{1, 3, 4, 2, 2}) == 2;
        assert Layer5.findDuplicateByValues(new int[]{3, 1, 3, 4, 2}) == 3;
        // searches
        assert Arrays.equals(Layer5.firstAndLast(new int[]{5, 7, 7, 8, 8, 10}, 8), new int[]{3, 4});
        assert Layer5.bracketAgrees(new int[]{5, 7, 7, 8, 8, 10}, 6);
        assert Layer5.searchRotatedPieces(new int[]{4, 5, 6, 7, 0, 1, 2}, 0) == 4 && Layer5.searchRotatedPieces(new int[]{4, 5, 6, 7, 0, 1, 2}, 3) == -1;
        assert Layer5.hoursAt(new int[]{3, 6, 7, 11}, 4) == 8;
        assert Layer5.slowestSpeed(new int[]{3, 6, 7, 11}, 8) == 4;
        assert Layer5.splitLargestSum(new int[]{7, 2, 5, 10, 8}, 2) == 18;
        assert Layer5.splitFits(new int[]{7, 2, 5, 10, 8}, 2, 18) && !Layer5.splitFits(new int[]{7, 2, 5, 10, 8}, 2, 17);
        assert Layer5.kthInSortedMatrix(new int[][]{{1, 5, 9}, {10, 11, 13}, {12, 13, 15}}, 8) == 13;
        assert Layer5.stallsAtGap(new int[]{1, 2, 4, 8, 9}, 3) == 3;
        assert Layer5.widestGap(new int[]{1, 2, 8, 4, 9}, 3) == 3;
        assert Layer0.close(Layer5.solveRising(x -> x * x, 2, 0, 2), Math.sqrt(2), 1e-6);
        assert Layer0.close(Layer5.solveOnGrid(x -> x * x, 2, 1000), 1.415, 1e-9);
        assert Layer5.pairsWithin(new int[]{1, 1, 3}, 0) == 1;
        assert Layer5.kthPairDistance(new int[]{1, 3, 1}, 1) == 0 && Layer5.kthPairDistance(new int[]{1, 6, 1}, 3) == 5;
        assert new HashSet<>(Layer5.topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2)).equals(new HashSet<>(Arrays.asList(1, 2)));
        assert Layer5.kthHighestCount(new int[]{1, 1, 1, 2, 2, 3}, 2) == 2;
        assert Arrays.equals(Layer5.kLargest(new int[]{3, 2, 1, 5, 6, 4}, 2), new int[]{5, 6});
        assert Layer5.kClosestPoints(new int[][]{{1, 3}, {-2, 2}}, 1)[0][0] == -2;
        assert Layer5.reversePairs(new int[]{1, 3, 2, 3, 1}) == 2 && Layer5.reversePairs(new int[]{2, 4, 3, 5, 1}) == 3;
        assert Layer5.factorOneIsInversions(new int[]{5, 2, 6, 1});
        assert Layer5.smallerAfterList(new int[]{5, 2, 6, 1}).equals(Arrays.asList(2, 1, 1, 0));
        assert Layer5.countsSumToInversions(new int[]{5, 2, 6, 1});
        assert Layer5.hIndex(new int[]{3, 0, 6, 1, 5}) == 3;
        assert Arrays.equals(Layer5.relativeSort(new int[]{2, 3, 1, 3, 2, 4, 6, 7, 9, 2, 19}, new int[]{2, 1, 4, 3, 9, 6}), new int[]{2, 2, 2, 1, 4, 3, 3, 9, 6, 7, 19});
        // stacks and trees
        LevelNode h1 = new LevelNode(1), h2 = new LevelNode(2), h3 = new LevelNode(3), h4 = new LevelNode(4);
        h1.next = h2; h2.next = h3; h2.child = h4;
        assert Layer5.flattenLevels(h1).equals(Arrays.asList(1, 2, 4, 3));
        assert Layer5.calculate("(1+(4+5+2)-3)+(6+8)") == 23 && Layer5.calculate("-(2+3)") == -5;
        assert Layer5.histogramArea(new int[]{2, 1, 5, 6, 2, 3}) == 10;
        assert Layer5.largestOnesRectangle("10100", "10111", "11111", "10010") == 6;
        assert Layer5.removeKDigits("1432219", 3).equals("1219") && Layer5.removeKDigits("10", 2).equals("0");
        assert Layer5.popsAtNextSmaller("1432219");
        assert Layer5.sumOfMinimumsMod(new int[]{3, 1, 2, 4}) == 17;
        assert Layer5.sumOfMaximums(new int[]{1, 2, 3}) == 14;
        assert Layer5.binaryNumbers(5).equals(Arrays.asList("1", "10", "11", "100", "101"));
        assert Layer5.bfsOfDoublingTree(20);
        assert Layer5.maxPathSum(Layer2.tree(-10, 9, 20, null, null, 15, 7)) == 42;
        assert Layer5.onesTreeIsDiameterPlusOne(Layer2.tree(1, 1, 1, 1, null, null, 1));
        assert Layer4.validBST(Layer5.bstDelete(Layer2.tree(5, 3, 6, 2, 4, null, 7), 3)) && Layer2.treeSize(Layer5.bstDelete(Layer2.tree(5, 3, 6, 2, 4, null, 7), 5)) == 5;
        Layer2.TreeNode sw = Layer2.tree(1, 3, null, null, 2);
        Layer5.recoverTree(sw);
        assert Layer4.validBST(sw) && Layer5.recovered(Layer2.tree(3, 1, 4, null, null, 2));
        assert Layer5.drain(Layer2.tree(7, 3, 15, null, null, 9, 20)).equals(Arrays.asList(3, 7, 9, 15, 20));
        assert Layer5.iteratorAgrees(Layer2.tree(7, 3, 15, null, null, 9, 20));
        assert Layer5.liftingAgrees(Layer2.tree(0, 1, 2, 3, 4, 5, 6), 7, 3, 4) && Layer5.liftingAgrees(Layer2.tree(0, 1, 2, 3, 4, 5, 6), 7, 3, 6);
        Lifting lf = new Lifting(Layer2.adjacency(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {0, 4}}, false), 0);
        assert lf.kthAncestor(3, 2) == 1 && lf.lca(3, 4) == 0;
        assert Layer5.longestSameValuePath(Layer2.tree(5, 4, 5, 1, 1, null, 5)) == 2;
        assert Layer5.rootToLeafNumbers(Layer2.tree(4, 9, 0, 5, 1), 0) == 1026;
        assert Layer5.numbersFromPaths(Layer2.tree(4, 9, 0, 5, 1)) == 1026;
        int[][] star = {{0, 1}, {0, 2}, {2, 3}, {2, 4}, {2, 5}};
        assert Arrays.equals(Layer5.distanceSums(6, star), new long[]{8, 12, 6, 10, 10, 10});
        assert Layer5.mostCentral(6, star) == 2;
        List<List<Integer>> kids = new ArrayList<>();
        for (int i = 0; i < 4; i++) kids.add(new ArrayList<>());
        kids.get(0).add(1); kids.get(0).add(2); kids.get(1).add(3);
        int[] val = {1, 2, 3, 10};
        assert Layer5.treeTable(kids, val, 0)[3] == 13;
        assert Layer5.bestRootedPick(kids, val, 0, 2) == 4 && Layer5.bestRootedPick(kids, val, 0, 3) == 13;
        assert Layer5.flatTreeIsKnapsack(new int[]{5, 1, 4}, 2);
        OrderTree ot = new OrderTree();
        for (int x : new int[]{5, 1, 9, 3}) ot.add(x);
        assert ot.select(2) == 3 && ot.rank(9) == 3;
        assert Layer5.selectAgreesWithKthSmallest(8, 3, 10, 1, 6, 14, 4, 7, 13);
        LazySumTree lz = new LazySumTree(5);
        lz.add(1, 3, 2);
        assert lz.query(0, 4) == 6 && lz.query(3, 4) == 2;
        assert Layer5.lazyAgreesWithDifferences(6, new int[][]{{0, 2, 1}, {1, 5, 3}, {4, 4, -2}});
        // graphs
        List<List<Integer>> path4 = Layer2.adjacency(4, new int[][]{{0, 1}, {1, 2}, {2, 3}}, false);
        assert Layer5.bfsLevels(path4, 1).size() == 3;
        assert Layer5.wordLadder("hit", "cog", "hot", "dot", "dog", "lot", "log", "cog") == 5 && Layer5.wordLadder("hit", "cog", "hot") == 0;
        List<List<Integer>> two = Layer2.adjacency(4, new int[][]{{0, 1}, {2, 3}}, false);
        int[] lab = Layer5.componentLabels(two);
        assert lab[0] == lab[1] && lab[2] == lab[3] && lab[0] != lab[2];
        assert Layer5.labelsAgreeWithCount(two);
        GraphNode g1 = new GraphNode(1), g2 = new GraphNode(2), g3 = new GraphNode(3);
        g1.next.add(g2); g2.next.add(g3); g3.next.add(g1);
        GraphNode cl = Layer5.cloneGraph(g1);
        assert cl != g1 && cl.val == 1 && cl.next.get(0).next.get(0).val == 3;
        assert Layer5.reachableCount(cl) == 3;
        assert Layer5.hasCycleUndirected(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}) && !Layer5.hasCycleUndirected(3, new int[][]{{0, 1}, {1, 2}});
        assert Layer5.edgeCountSaysCycle(3, new int[][]{{0, 1}, {1, 2}, {2, 0}});
        assert Layer5.visitColors(Layer2.adjacency(2, new int[][]{{0, 1}, {1, 0}}, true), 0, new int[2]);
        assert Layer5.hasCycleDirected(2, new int[][]{{0, 1}, {1, 0}}) && !Layer5.hasCycleDirected(2, new int[][]{{0, 1}});
        assert Layer5.pathExists(4, new int[][]{{0, 1}, {1, 2}}, 0, 2) && !Layer5.pathExists(4, new int[][]{{0, 1}, {1, 2}}, 0, 3);
        assert Layer5.allPaths(new int[][]{{1, 2}, {3}, {3}, {}}).size() == 2;
        assert Layer5.pathsStartAtZero(new int[][]{{4, 3, 1}, {3, 2, 4}, {3}, {4}, {}});
        assert Layer5.largestIsland("10", "01") == 1 && Layer5.largestIsland("11", "11") == 4;
        assert Layer5.reveal(new String[]{"EEEEE", "EEMEE", "EEEEE", "EEEEE"}, 3, 0)[1][2] == 'M' && Layer5.reveal(new String[]{"EEEEE", "EEMEE", "EEEEE", "EEEEE"}, 3, 0)[0][0] == 'B';
        assert Layer5.closure(3, new int[][]{{0, 1}, {1, 2}})[0][2] && !Layer5.closure(3, new int[][]{{0, 1}, {1, 2}})[2][0];
        assert Layer5.closureAgreesWithDistances(4, new int[][]{{0, 1}, {1, 2}, {3, 0}});
        int[][] dag = {{0, 1}, {0, 2}, {1, 3}, {2, 3}};
        assert Layer5.respectsEdges(Layer5.kahnOrder(4, dag), dag) && Layer5.kahnOrder(2, new int[][]{{0, 1}, {1, 0}}).isEmpty()
            && Layer5.kahnFreed(3, new int[][]{{1, 2}, {2, 1}}).equals(Arrays.asList(0));
        assert Layer5.kahnRounds(4, dag) == 3;
        assert Layer5.respectsEdges(Layer5.dfsTopoOrder(4, dag), dag);
        List<List<String>> acc = new ArrayList<>();
        acc.add(Arrays.asList("John", "a@x", "b@x")); acc.add(Arrays.asList("John", "b@x", "c@x")); acc.add(Arrays.asList("Mary", "m@x"));
        assert Layer5.mergeAccounts(acc).size() == 2;
        assert Layer5.ownerLookupIsTwoSum();
        assert Layer5.connectPoints(new int[][]{{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}) == 20;
        int[][] br = {{0, 1}, {1, 2}, {2, 0}, {1, 3}};
        assert Layer5.bridges(4, br).size() == 1 && Layer5.bridges(4, br).get(0)[1] == 3;
        assert Layer5.isBridgeSlow(4, br, 3) && !Layer5.isBridgeSlow(4, br, 0);
        assert Layer5.cutPoints(4, br).equals(Arrays.asList(1));
        assert Layer5.isCutSlow(4, br, 1) && !Layer5.isCutSlow(4, br, 0);
        assert Layer5.eulerPath(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}, 0).equals(Arrays.asList(0, 1, 2, 0));
        assert Layer5.itinerary("JFK", new String[][]{{"JFK", "SFO"}, {"JFK", "ATL"}, {"SFO", "ATL"}, {"ATL", "JFK"}, {"ATL", "SFO"}}).equals(Arrays.asList("JFK", "ATL", "JFK", "SFO", "ATL", "SFO"));
        assert Layer5.everyNodeOnRouteIsReached(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}, 0);
        assert Layer5.longestBuildableWord("w", "wo", "wor", "worl", "world").equals("world") && Layer5.longestBuildableWord("a", "banana", "app", "appl", "ap", "apply", "apple").equals("apple");
        // tables that remember
        int[][] sq = {{0, 1}, {1, 2}, {2, 3}};
        assert Layer5.hamiltonianPath(4, sq) && !Layer5.hamiltonianPath(4, new int[][]{{0, 1}, {0, 2}, {0, 3}});
        assert Layer5.hamiltonianByMemo(4, sq) && !Layer5.hamiltonianByMemo(4, new int[][]{{0, 1}, {0, 2}, {0, 3}});
        assert Layer5.climbWays(2) == 2 && Layer5.climbWays(5) == 8;
        assert Layer5.climbWaysUpTo(5, 2) == Layer5.climbWays(5) && Layer5.climbWaysUpTo(4, 3) == 7;
        assert Layer5.reachablePlaces(new int[]{2, 0, 0})[2] && !Layer5.reachablePlaces(new int[]{1, 0, 1})[2];
        assert Layer5.canReachEnd(new int[]{2, 3, 1, 1, 4}) && !Layer5.canReachEnd(new int[]{3, 2, 1, 0, 4});
        assert Arrays.equals(Layer5.risingEndingAt(new int[]{3, 1, 2, 4}), new int[]{1, 1, 2, 3});
        assert Layer5.longestRising(new int[]{10, 9, 2, 5, 3, 7, 101, 18}) == 4;
        assert Layer5.wordBreak("leetcode", "leet", "code") && !Layer5.wordBreak("catsandog", "cats", "dog", "sand", "and", "cat");
        assert Layer5.wordBreakCount("catsanddog", "cat", "cats", "and", "sand", "dog") == 2;
        assert Layer5.integerBreak(10) == 36 && Layer5.integerBreak(2) == 1;
        assert Layer5.integerBreakByThrees(10) == Layer5.integerBreak(10) && Layer5.integerBreakByThrees(8) == Layer5.integerBreak(8);
        assert Layer5.tribonacci(4) == 4 && Layer5.tribonacci(25) == 1389537;
        assert Layer5.tribonacciMemo(25) == Layer5.tribonacci(25);
        assert Layer5.unboundedKnapsack(new int[]{1, 3, 4}, new int[]{15, 50, 60}, 8) == 130;
        assert Layer5.coinWays(new int[]{1, 2, 5}, 5) == 4;
        assert Layer5.fewestCoins(new int[]{1, 2, 5}, 11) == 3 && Layer5.fewestCoins(new int[]{2}, 3) == -1;
        assert Layer5.subsetSum(new int[]{3, 34, 4, 12, 5, 2}, 9) && !Layer5.subsetSum(new int[]{3, 34, 4, 12, 5, 2}, 30);
        assert Layer5.canSplitEqually(new int[]{1, 5, 11, 5}) && !Layer5.canSplitEqually(new int[]{1, 2, 3, 5});
        assert Layer5.signWays(new int[]{1, 1, 1, 1, 1}, 3) == 5;
        assert Layer5.knapsack2D(new int[]{1, 2}, new int[]{2, 1}, new int[]{3, 4}, 3, 3) == 7;
        assert Layer5.mostStrings(5, 3, "10", "0001", "111001", "1", "0") == 4;
        assert Layer5.flatSecondLimitIsKnapsack(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7);
        assert Layer5.groupKnapsack(new int[][][]{{{1, 2}, {2, 5}}, {{2, 3}, {3, 4}}}, 4) == 8;
        assert Layer5.singleChoiceGroupsAreKnapsack(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7);
        assert Layer5.paintHouses(new int[][]{{17, 2, 17}, {16, 16, 5}, {14, 3, 19}}) == 10;
        assert Layer5.palindromeTable("abba")[0][3] && !Layer5.palindromeTable("abca")[0][3];
        assert Layer5.longestPalindromeByTable("forgeeksskeegfor").equals("geeksskeeg");
        assert Layer5.tableAgreesWithPlain("abacabadd");
        assert Layer5.matrixChain(new int[]{10, 30, 5, 60}) == 4500 && Layer5.matrixChain(new int[]{40, 20, 30, 10, 30}) == 26000;
        assert Layer5.matrixChainByMemo(new int[]{40, 20, 30, 10, 30}) == 26000;
        assert Layer5.eggDrop(2, 10) == 4 && Layer5.eggDrop(1, 5) == 5;
        assert Layer5.eggDropByMoves(2, 100) == 14 && Layer5.eggDropByMoves(3, 14) == Layer5.eggDrop(3, 14);
        assert Layer5.assignTasks(new int[][]{{9, 2, 7}, {6, 4, 3}, {5, 8, 1}}) == 9;
        assert Layer5.hatWays(new int[][]{{3, 4}, {4, 5}, {5}}) == 1 && Layer5.hatWays(new int[][]{{3, 5, 1}, {3, 5}}) == 4;
        long[] fz = {1, 2, 3, 4, 5, 6, 7, 8};
        assert Layer5.subsetTotals(fz, 3)[7] == 36 && Layer5.subsetTotals(fz, 3)[5] == 1 + 2 + 5 + 6;
        assert Arrays.equals(Layer5.subsetTotalsSlow(fz, 3), Layer5.subsetTotals(fz, 3));
        assert Layer5.bestTwoTrades(new int[]{3, 3, 5, 0, 0, 3, 1, 4}) == 6;
        assert Layer5.bestTwoTradesBySplit(new int[]{3, 3, 5, 0, 0, 3, 1, 4}) == 6 && Layer5.bestTwoTradesBySplit(new int[]{1, 2, 3, 4, 5}) == Layer5.bestTwoTrades(new int[]{1, 2, 3, 4, 5});
        assert Layer5.bestManyTrades(new int[]{7, 1, 5, 3, 6, 4}) == 7;
        assert Layer5.bestManyTradesWithFee(new int[]{1, 3, 2, 8, 4, 9}, 2) == 8;
        assert Layer5.attendanceRecords(2) == 8 && Layer5.attendanceRecords(1) == 3;
        assert Layer5.attendanceSlow(5) == Layer5.attendanceRecords(5);
        assert Layer5.diceWays(2, 6, 7) == 6 && Layer5.diceWays(1, 6, 3) == 1;
        assert Layer5.flipMoves("++++").size() == 3;
        assert Layer5.canWinFlip("++++") && !Layer5.canWinFlip("+++-++");
        assert Layer5.flipWins("+", new HashMap<>()) == false;
        assert Layer5.stoneGameII(new int[]{2, 7, 9, 4, 4}) == 10 && Layer5.stoneGameII(new int[]{1, 2, 3, 4, 5, 100}) == 104;
        assert Arrays.equals(Layer5.grundyTable(5, 1, 2), new int[]{0, 1, 2, 0, 1, 2});
        assert Layer5.sumOfGamesWins(new int[]{3, 3}, 1, 2) == false && Layer5.sumOfGamesWins(new int[]{1, 3}, 1, 2);
        assert Layer5.anyAmountIsNim(new int[]{3, 4, 5}) && Layer5.anyAmountIsNim(new int[]{1, 2, 3});
        assert Layer5.oneToThreeAgrees(20);
        assert Layer5.divisorGameWins(2) && !Layer5.divisorGameWins(3);
        assert Layer5.evenWins(30);
        assert Layer5.countUpTo(99, 1, 0, (st, d) -> 0, st -> true) == 100;
        assert Layer5.countWithDigitSum(100, 5) == 6;
        assert Layer5.countWithDigitSumSlow(1234, 7) == Layer5.countWithDigitSum(1234, 7);
        assert Layer5.countWithoutFour(20) == 19;
        assert Layer5.catalan(5)[5] == 42;
        assert Layer5.catalanAgreesWithChoose(15);
        assert Layer5.stirlingSecond(4)[4][2] == 7 && Layer5.stirlingSecond(5)[5][3] == 25;
        assert Layer5.surjectionsAgree(5, 3) && Layer5.surjectionsAgree(4, 6);
        assert Layer5.derangements(4) == 9 && Layer5.derangements(1) == 0 && Layer5.derangements(0) == 1;
        assert Layer5.derangementsAgree(10);
        assert Layer0.close(Layer5.diceTotals(2, 6)[7], 6.0 / 36, 1e-12);
        assert Layer5.vowelStrings(1) == 5 && Layer5.vowelStrings(2) == 10 && Layer5.vowelStrings(5) == 68;
        assert Layer5.bestJumpScore(new int[]{1, -1, -2, 4, -7, 3}, 2) == 7;
        assert Layer5.bestJumpScoreSlow(new int[]{10, -5, -2, 4, 0, 3}, 3) == Layer5.bestJumpScore(new int[]{10, -5, -2, 4, 0, 3}, 3);
        assert Layer5.dequeIsWindowMax(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3);
        assert Arrays.equals(Layer5.tradesWithPenalty(new int[]{1, 3, 2, 8, 4, 9}, 2), new long[]{8, 2});
        assert Layer5.bestKTrades(new int[]{3, 2, 6, 5, 0, 3}, 2) == 7 && Layer5.bestKTrades(new int[]{2, 4, 1}, 2) == 2;
        assert Layer5.bestKTradesSlow(new int[]{3, 2, 6, 5, 0, 3, 1, 9, 2, 7}, 3) == Layer5.bestKTrades(new int[]{3, 2, 6, 5, 0, 3, 1, 9, 2, 7}, 3);
        int[][] jobs = {{1, 3, 50}, {2, 4, 10}, {3, 5, 40}, {3, 6, 70}};
        assert Layer5.weightedJobs(jobs) == 120;
        assert Layer5.weightedJobsSlow(jobs) == 120;
        // keys, strings, counting, structures
        assert Layer5.anagramGroups("eat", "tea", "tan", "ate", "nat", "bat").size() == 3;
        assert Layer5.groupsAgreeWithLayer4("eat", "tea", "tan", "ate", "nat", "bat");
        assert Layer5.longestConsecutive(new int[]{100, 4, 200, 1, 3, 2}) == 4;
        assert Layer5.longestConsecutive(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE}) == 1;
        assert Layer5.longestConsecutiveBySort(new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1}) == 9;
        assert Layer5.timeMapRun(new String[][]{{"foo", "bar", "1"}, {"foo", "bar2", "4"}}, "foo", 1, 3, 4, 5, 0).equals(Arrays.asList("bar", "bar", "bar2", "bar2", ""));
        assert Layer5.shortestPalindrome("aacecaaa").equals("aaacecaaa") && Layer5.shortestPalindrome("abcd").equals("dcbabcd");
        assert Layer5.shortestPalindromeSlow("abcd").equals(Layer5.shortestPalindrome("abcd"));
        assert Layer5.lucas(10, 3, 7) == 120 % 7 && Layer5.lucas(1000, 300, 13) == Layer5.lucas(1000, 300, 13) % 13;
        assert Layer5.lucasAgrees(40, 5) && Layer5.lucasAgrees(30, 7);
        assert Layer5.shareAmong(5, 3) == 21;
        assert Layer5.shareAtLeastOne(5, 3) == 6 && Layer5.shareAtLeastOne(2, 3) == 0;
        assert Layer5.shareSlow(5, 3) == Layer5.shareAmong(5, 3);
        Fenwick2D f2 = new Fenwick2D(2, 2);
        f2.add(0, 0, 1); f2.add(1, 1, 4);
        assert f2.rect(0, 0, 1, 1) == 5 && f2.rect(1, 0, 1, 1) == 4 && f2.prefix(1, 1) == 1;
        assert Layer5.fenwick2DAgrees(new int[][]{{3, 0, 1, 4}, {5, 6, 3, 2}, {1, 2, 0, 1}});
        assert Layer5.oneRowIsFenwick(new int[]{5, -2, 7, 1});
        assert Layer5.lfuRun(2, new int[][]{{1, 1, 1}, {1, 2, 2}, {0, 1}, {1, 3, 3}, {0, 2}, {0, 3}, {1, 4, 4}, {0, 1}, {0, 3}, {0, 4}}).equals(Arrays.asList(1, -1, 3, -1, 3, 4));
        assert Layer5.singleUseIsLRU(2, 1, 2, 3);
    }
}
