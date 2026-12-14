package blind75.p00_foundation_layer_array_thinking_and_basic_flow_control;

import java.util.Arrays;

/**
 * Problem: Sort Array By Parity (LeetCode #905)
 *
 * Given an integer array nums, move all even integers to the beginning
 * of the array followed by all odd integers.
 *
 * Return any valid answer.
 *
 * Example 1:
 * Input:  [3,1,2,4]
 * Output: [2,4,3,1]
 *
 * Explanation:
 * [4,2,3,1] is also valid.
 * Any arrangement where all even numbers appear before all odd numbers
 * is accepted.
 *
 * Example 2:
 * Input:  [0]
 * Output: [0]
 *
 * Constraints:
 * 1 <= nums.length <= 5000
 * 0 <= nums[i] <= 5000
 *
 * ============================================================================
 * Core Idea Learned
 * ============================================================================
 *
 * Partitioning.
 *
 * Instead of fully sorting an array, divide elements into groups
 * according to a condition.
 *
 * In this problem:
 *
 * Even Numbers
 * ↓
 * Left Side
 *
 * Odd Numbers
 * ↓
 * Right Side
 *
 * ============================================================================
 * Learning Progression
 * ============================================================================
 *
 * Previous Problem:
 * P08_MoveZeroesLC283
 *
 * MoveZeroes
 * ↓
 * SortArrayByParity
 *
 * Stable Rearrangement
 * ↓
 * Partitioning
 *
 * Two Pointers
 * ↓
 * Two Pointers
 *
 * Preserve Relative Order
 * ↓
 * Relative Order Not Required
 *
 * ============================================================================
 * Intuition
 * ============================================================================
 *
 * Example:
 *
 * [3,1,2,4]
 *
 * Desired:
 *
 * [2,4,3,1]
 *
 * Notice:
 *
 * We do NOT care about:
 *
 * - Ascending order
 * - Descending order
 * - Original order
 *
 * We ONLY care about:
 *
 * Even values first.
 * Odd values later.
 *
 * This is much easier than sorting.
 *
 * We simply need to place every element into the correct partition.
 *
 * ============================================================================
 * Algorithm Used
 * ============================================================================
 *
 * Two Pointer Partitioning
 *
 * Left Pointer
 * ↓
 * Looking for an odd number
 *
 * Right Pointer
 * ↓
 * Looking for an even number
 *
 * When both are found:
 *
 * Swap
 *
 * Continue until pointers cross.
 *
 * This is the same partitioning idea used in:
 *
 * - QuickSort Partition
 * - Dutch National Flag Variations
 * - Many Two Pointer Problems
 *
 * ============================================================================
 * Time & Space Complexity
 * ============================================================================
 *
 * Expected:
 *
 * Time:  O(n)
 * Space: O(1)
 *
 * ============================================================================
 * Related Concepts
 * ============================================================================
 *
 * - Two Pointers
 * - Partitioning
 * - Array Rearrangement
 * - QuickSort Partitioning
 *
 * ============================================================================
 * Expected Follow-up
 * ============================================================================
 *
 * Can you solve it in-place?
 *
 * Can you do it using only O(1) extra space?
 */
public class P09_SortArrayByParityLC905 {
//3, 1, 2, 4
    public int[] sortArrayByParity(int[] nums) {
        int L=0,R=nums.length-1;
        while (L < R) {
            if(nums[L]%2==0)L++;
            else {
                int temp = nums[L];
                nums[L]=nums[R];
                nums[R]=temp;R--;
            }
        }
        return nums;
    }

    public static void main(String[] args) {
        P09_SortArrayByParityLC905 solution = new P09_SortArrayByParityLC905();

        System.out.println(Arrays.toString(
                solution.sortArrayByParity(new int[]{3, 1, 2, 4})
        )); // [2, 4, 3, 1] (one valid answer)

        System.out.println(Arrays.toString(
                solution.sortArrayByParity(new int[]{0})
        )); // [0]

        System.out.println(Arrays.toString(
                solution.sortArrayByParity(new int[]{2, 4, 6, 8})
        )); // [2, 4, 6, 8]

        System.out.println(Arrays.toString(
                solution.sortArrayByParity(new int[]{1, 3, 5, 7})
        )); // [1, 3, 5, 7]

        System.out.println(Arrays.toString(
                solution.sortArrayByParity(new int[]{3, 1, 2, 4, 7, 6})
        )); // Any valid parity partition
    }
}