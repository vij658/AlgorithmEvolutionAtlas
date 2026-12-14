package blind75.p01_hashing_and_lookup_mastery;


import java.util.*;

/**
 * Problem: Top K Frequent Elements (LeetCode #347)
 *
 * Given an integer array nums and an integer k,
 * return the k most frequent elements.
 *
 * You may return the answer in any order.
 *
 * Example 1:
 * Input:
 * nums = [1,1,1,2,2,3]
 * k = 2
 *
 * Output:
 * [1,2]
 *
 * Explanation:
 * Frequency:
 *
 * 1 -> 3
 * 2 -> 2
 * 3 -> 1
 *
 * Top 2 frequent elements:
 *
 * [1,2]
 *
 * Example 2:
 * Input:
 * nums = [1]
 * k = 1
 *
 * Output:
 * [1]
 *
 * Constraints:
 *
 * 1 <= nums.length <= 10^5
 * -10^4 <= nums[i] <= 10^4
 * k is in the range [1, number of unique elements]
 *
 * ============================================================================
 * Core Idea Learned
 * ============================================================================
 *
 * Frequency Ranking.
 *
 * Previous problems asked:
 *
 * - Does it exist?
 * - How many times does it appear?
 *
 * This problem asks:
 *
 * Which values appear MOST often?
 *
 * ============================================================================
 * Learning Progression
 * ============================================================================
 *
 * Contains Duplicate
 * ↓
 * Membership Lookup
 *
 * Valid Anagram
 * ↓
 * Frequency Counting
 *
 * Two Sum
 * ↓
 * Complement Lookup
 *
 * Intersection Of Two Arrays
 * ↓
 * Membership Intersection
 *
 * Intersection Of Two Arrays II
 * ↓
 * Frequency Matching
 *
 * Top K Frequent Elements
 * ↓
 * Frequency Ranking
 *
 * ============================================================================
 * Intuition
 * ============================================================================
 *
 * Example:
 *
 * nums = [1,1,1,2,2,3]
 *
 * Frequency Map:
 *
 * 1 -> 3
 * 2 -> 2
 * 3 -> 1
 *
 * Now the question becomes:
 *
 * Which numbers have the largest frequencies?
 *
 * Top 2:
 *
 * 1 -> 3
 * 2 -> 2
 *
 * Answer:
 *
 * [1,2]
 *
 * ============================================================================
 * Key Observation
 * ============================================================================
 *
 * You already learned Frequency Counting in:
 *
 * - Valid Anagram
 * - Intersection Of Two Arrays II
 *
 * This problem starts exactly the same way:
 *
 * value -> count
 *
 * The new challenge is:
 *
 * extracting the largest frequencies.
 *
 * ============================================================================
 * Potential Approaches
 * ============================================================================
 *
 * Approach 1:
 * Frequency Map + Sort Entries
 *
 * Time:
 * O(n log n)
 *
 * ----------------------------------------------------------------
 *
 * Approach 2:
 * Frequency Map + Max Heap (Priority Queue)
 *
 * Time:
 * O(n log k)
 *
 * ----------------------------------------------------------------
 *
 * Approach 3:
 * Frequency Map + Bucket Sort
 *
 * Time:
 * O(n)
 *
 * This is the optimal interview solution.
 *
 * ============================================================================
 * Recognition Signals
 * ============================================================================
 *
 * If the problem says:
 *
 * - Top K
 * - Most Frequent
 * - Highest Frequency
 * - Largest Counts
 *
 * Think:
 *
 * Frequency Counting
 * +
 * Ranking
 *
 * ============================================================================
 * Interview Takeaway
 * ============================================================================
 *
 * First:
 *
 * Build frequency map.
 *
 * Then ask:
 *
 * How do I retrieve the largest frequencies efficiently?
 */
public class P05_TopKFrequentElementsLC347 {

    // TODO:
    // Return the k most frequent elements.
    public int[] topKFrequentPQ(int[] nums, int k) {
        PriorityQueue<List<Integer>> pq = new PriorityQueue<>((a, b) -> b.get(1) - a.get(1));
        HashMap<Integer, Integer> freq = new HashMap<>();

        for (int num : nums) {
            freq.putIfAbsent(num, 0);
            freq.computeIfPresent(num, (key, val) -> val + 1);
        }
        for (Map.Entry<Integer, Integer> entry : freq.entrySet()) {
            pq.offer(new ArrayList<Integer>(Arrays.asList(entry.getKey(), entry.getValue())));
        }
        ArrayList<Integer> res = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            res.add(pq.poll().get(0));
        }
        return res.stream().mapToInt(Integer::intValue).toArray();
    }
//if I have six slots, one slot for each frequency. if each element appears once, my slot 1 will get replaced.
// I am trying to understand the logic
    public int[] topKFrequent(int[] nums, int k) {
        List<Integer> buckets = new ArrayList<>(nums.length+1);
        int res[] = new int[k];
        HashMap<Integer, Integer> freq = new HashMap<>();

        for (int num : nums) {
            freq.putIfAbsent(num, 0);
            freq.computeIfPresent(num, (key, val) -> val + 1);
        }
        System.out.println("freq = " + freq);
        int nFrequencies = nums.length;
//        for (Map.Entry<Integer, Integer> entry : freq.entrySet()) {
//            Integer[] indexList = buckets.get(entry.getValue());
////            indexList.
//
//
//
//            if (buckets.get(nFrequencies)!=null){
//
//            }
//
//                buckets.(entry.getValue()) = entry.getKey();
//        }
//        for (int i = buckets.size() - 1; i > -1; i--) {
//            if (buckets[i] != 0 && k> 0) {
//                res[k - 1] = buckets[i];
//                k--;
//            }
//        }
        return res;
    }


    public static void main(String[] args) {
        P05_TopKFrequentElementsLC347 solution = new P05_TopKFrequentElementsLC347();

        System.out.println(Arrays.toString(solution.topKFrequentPQ(new int[]{1, 1, 1, 2, 2, 3}, 2))); // [1,2]
        System.out.println(Arrays.toString(solution.topKFrequentPQ(new int[]{1}, 1))); // [1]
        System.out.println(Arrays.toString(solution.topKFrequentPQ(new int[]{4, 4, 4, 4, 5, 5, 6}, 2))); // [4,5]
        System.out.println(Arrays.toString(solution.topKFrequentPQ(new int[]{7, 7, 8, 8, 8, 9}, 1))); // [8]
        System.out.println(Arrays.toString(solution.topKFrequentPQ(new int[]{1, 2, 3, 4, 5, 6}, 3))); // any 3 elements (all freq = 1)

        System.out.println(Arrays.toString(solution.topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2))); // [1,2]
        System.out.println(Arrays.toString(solution.topKFrequent(new int[]{1}, 1))); // [1]
        System.out.println(Arrays.toString(solution.topKFrequent(new int[]{4, 4, 4, 4, 5, 5, 6}, 2))); // [4,5]
        System.out.println(Arrays.toString(solution.topKFrequent(new int[]{7, 7, 8, 8, 8, 9}, 1))); // [8]
        System.out.println(Arrays.toString(solution.topKFrequent(new int[]{1, 2, 3, 4, 5, 6}, 3))); // any 3 elements (all freq = 1)
    }
}