package blind75.p01_hashing_and_lookup_mastery;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Problem: Longest Consecutive Sequence (LeetCode #128)
 * 
 * Given an unsorted array of integers nums, return the length
 * of the longest consecutive elements sequence.
 * 
 * You must write an algorithm that runs in O(n) time.
 * 
 * Example 1:
 * Input: nums = [100, 4, 200, 1, 3, 2]
 * Output: 4
 * Explanation: [1, 2, 3, 4] is the longest consecutive sequence
 * 
 * Example 2:
 * Input: nums = [0, 3, 7, 2, 5, 8, 4, 6, 0, 1]
 * Output: 9
 * Explanation: [0, 1, 2, 3, 4, 5, 6, 7, 8]
 * 
 * Constraints:
 * - 0 <= nums.length <= 10^5
 * - -10^9 <= nums[i] <= 10^9
 */
public class P07_LongestConsecutiveSequenceLC128 {

    /**
     * Solution 1: HashMap Boundary Tracking Approach
     * Time Complexity: O(n) - Single pass through the array.
     * Space Complexity: O(n) - Storage for map entries.
     */
    public int longestConsecutive(int[] nums) {
        HashMap<Integer, Integer> offsetMap = new HashMap<>();
        int maxCount = 0;

        for (int num : nums) {
            if (offsetMap.containsKey(num)) continue; // skip duplicates

            // Optional Debugging (Keep commented out on LeetCode submission to avoid TLE)
            // System.out.println("num = " + num + " nums = " + Arrays.toString(nums));

            int leftcount = 0;
            int rightcount = 0;

            if (offsetMap.containsKey(num - 1)) {
                leftcount = offsetMap.get(num - 1);
            }
            if (offsetMap.containsKey(num + 1)) {
                rightcount = offsetMap.get(num + 1);
            }

            int finalCount = leftcount + rightcount + 1;
            maxCount = Math.max(finalCount, maxCount);

            // Establish the correct boundaries
            offsetMap.put(num, finalCount);
            offsetMap.put(num - leftcount, finalCount);
            offsetMap.put(num + rightcount, finalCount);

            // Optional Debugging
            // System.out.println("offsetMap = " + offsetMap + " leftcount=" + leftcount + " rightcount=" + rightcount + " maxCount = " + maxCount);
        }
        return maxCount;
    }

    /**
     * Solution 2: HashSet Sequence Root Expansion Approach
     * Time Complexity: O(n) - Every element is processed at most twice.
     * Space Complexity: O(n) - Storage for the set values.
     * 
     * Why this works:
     * 1. Dump everything into a HashSet for O(1) average lookups.
     * 2. Loop through elements and find the "root" of sequences (where num - 1 doesn't exist).
     * 3. Once a root is found, increment forward using a while loop to find total length.
     * 4. This avoids tracking boundaries dynamically inside a map, making code cleaner.
     */
    public int longestConsecutiveHashSet(int[] nums) {
        HashSet<Integer> set = new HashSet<>();
        for (int num : nums) {
            set.add(num);
        }

        int maxCount = 0;

        for (int num : nums) {
            // Only start counting if 'num' is the absolute START of a sequence
            if (!set.contains(num - 1)) {
                int currentNum = num;
                int currentCount = 1;

                // Move forward through the consecutive chain
                while (set.contains(currentNum + 1)) {
                    currentNum += 1;
                    currentCount += 1;
                }

                maxCount = Math.max(maxCount, currentCount);
            }
        }
        return maxCount;
    }

    public static void main(String[] args) {
        P07_LongestConsecutiveSequenceLC128 solution = new P07_LongestConsecutiveSequenceLC128();
        
        System.out.println("--- Testing Solution 1 (HashMap) ---");
        System.out.println(solution.longestConsecutive(new int[]{100, 4, 200, 1, 3, 2})); // 4
        System.out.println(solution.longestConsecutive(new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1})); // 9
        System.out.println(solution.longestConsecutive(new int[]{})); // 0
        System.out.println(solution.longestConsecutive(new int[]{1})); // 1

        System.out.println("\n--- Testing Solution 2 (HashSet) ---");
        System.out.println(solution.longestConsecutiveHashSet(new int[]{100, 4, 200, 1, 3, 2})); // 4
        System.out.println(solution.longestConsecutiveHashSet(new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1})); // 9
        System.out.println(solution.longestConsecutiveHashSet(new int[]{})); // 0
        System.out.println(solution.longestConsecutiveHashSet(new int[]{1})); // 1
    }
}
