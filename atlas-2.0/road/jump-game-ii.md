---
stop: jump-game-ii
title: Jump game II
class: JumpGameIi
builds_on: jump-game-greedy accumulator
ideas: I-A0388
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The pallets across the flooded yard have been repaired, so the shed can always be reached, and the same crew now lays a causeway of 2,000 pallets out to the river barge. Each pallet is painted with how many pallets ahead a worker can jump from it, between 1 and 5. Every jump with a crate in hand is tiring and a little risky, so the foreman wants the fewest jumps from the bank to the barge, and wants the count before the first crate goes out.


## In hand

From stop 296 (jump game greedy) one walk that carries the farthest pallet reachable so far and says whether the end can be reached. From stop 61 (tabulation) a table filled in order, each entry from entries before it.


## First try

Fill a table: the fewest jumps to the first pallet is 0, and the fewest to each later pallet is one more than the best among the earlier pallets that can reach it.


## The wall

Each pallet looks back at every pallet before it, so the 2,000 pallets take 1,999,000 steps to find 583 jumps, and a causeway twice as long takes four times as many. The farthest so far from stop 296 was one walk, but it only said yes or no.


## The turn

Group the pallets by how many jumps it takes to reach them. The pallets reachable in one jump form a stretch from the bank, and the pallets reachable in two form the next stretch, which ends at the farthest point any pallet of the first stretch reaches. So walk once, carrying the farthest so far; each time the walk reaches the end of the current stretch, count a jump and let the farthest become the next stretch's end. That finds 583 jumps in 1,996 steps. Clips of film, garden taps and word pieces become the same row of reaches.


## The tool

```java
import java.util.Arrays;

public class JumpGameIi {

    public static long steps = 0;

    // First try: for every pallet, the fewest jumps over every earlier pallet that reaches it.
    public static int fewestByTable(int[] jumps) {
        int n = jumps.length;
        int[] best = new int[n];
        Arrays.fill(best, Integer.MAX_VALUE);
        best[0] = 0;
        for (int to = 1; to < n; to++) {
            for (int from = 0; from < to; from++) {
                steps++;
                if (best[from] != Integer.MAX_VALUE && from + jumps[from] >= to) {
                    best[to] = Math.min(best[to], best[from] + 1);
                }
            }
        }
        return best[n - 1] == Integer.MAX_VALUE ? -1 : best[n - 1];
    }

    // The turn: reach[i] is the farthest point a jump from i lands on. Each jump is a layer:
    // the next layer ends at the farthest point any place in this layer reaches.
    public static int fewestJumps(int[] reach, int goal) {
        int jumps = 0, end = 0, far = 0;
        for (int i = 0; i < goal; i++) {
            steps++;
            far = Math.max(far, reach[i]);
            if (i == end) {
                if (far <= i) return -1;
                jumps++;
                end = far;
                if (end >= goal) break;
            }
        }
        return jumps;
    }

    public static int jump(int[] nums) {
        int[] reach = new int[nums.length];
        for (int i = 0; i < nums.length; i++) reach[i] = i + nums[i];
        return fewestJumps(reach, nums.length - 1);
    }

    public static int videoStitching(int[][] clips, int time) {
        int[] reach = new int[time + 1];
        for (int i = 0; i <= time; i++) reach[i] = i;
        for (int[] c : clips) if (c[0] < time) reach[c[0]] = Math.max(reach[c[0]], c[1]);
        return fewestJumps(reach, time);
    }

    public static int minTaps(int n, int[] ranges) {
        int[] reach = new int[n + 1];
        for (int i = 0; i <= n; i++) reach[i] = i;
        for (int i = 0; i <= n; i++) {
            int lo = Math.max(0, i - ranges[i]);
            reach[lo] = Math.max(reach[lo], Math.min(n, i + ranges[i]));
        }
        return fewestJumps(reach, n);
    }

    // For each place in target, the longest start of any word that matches there, by a Z table.
    public static int minValidStrings(String[] words, String target) {
        int m = target.length();
        int[] reach = new int[m + 1];
        for (int i = 0; i <= m; i++) reach[i] = i;
        for (String w : words) {
            String joined = w + "\u0000" + target;
            int[] z = zTable(joined);
            for (int i = 0; i < m; i++) {
                reach[i] = Math.max(reach[i], i + z[w.length() + 1 + i]);
            }
        }
        return fewestJumps(reach, m);
    }

    private static int[] zTable(String s) {
        int n = s.length();
        int[] z = new int[n];
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
        }
        return z;
    }

    // ---- the checks (not part of the tool)

    private static long seed = 21;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static int validByTable(String[] words, String target) {
        int m = target.length();
        int[] best = new int[m + 1];
        Arrays.fill(best, Integer.MAX_VALUE);
        best[0] = 0;
        for (int i = 0; i < m; i++) {
            if (best[i] == Integer.MAX_VALUE) continue;
            for (String w : words) {
                for (int k = 1; k <= w.length() && i + k <= m; k++) {
                    if (w.charAt(k - 1) != target.charAt(i + k - 1)) break;
                    best[i + k] = Math.min(best[i + k], best[i] + 1);
                }
            }
        }
        return best[m] == Integer.MAX_VALUE ? -1 : best[m];
    }

    public static void selfCheck() {
        assert jump(new int[] {2, 3, 1, 1, 4}) == 2;
        assert jump(new int[] {2, 3, 0, 1, 4}) == 2;
        assert jump(new int[] {0}) == 0;
        assert videoStitching(new int[][] {{0, 2}, {4, 6}, {8, 10}, {1, 9}, {1, 5}, {5, 9}}, 10) == 3;
        assert videoStitching(new int[][] {{0, 1}, {1, 2}}, 5) == -1;
        assert videoStitching(new int[][] {{0, 4}, {2, 8}}, 5) == 2;
        assert minTaps(5, new int[] {3, 4, 1, 1, 0, 0}) == 1;
        assert minTaps(3, new int[] {0, 0, 0, 0}) == -1;
        assert minValidStrings(new String[] {"abc", "aaaaa", "bcdef"}, "aabcdabc") == 3;
        assert minValidStrings(new String[] {"abababab", "ab"}, "ababaababa") == 2;
        assert minValidStrings(new String[] {"abcdef"}, "xyz") == -1;

        for (int round = 0; round < 300; round++) {
            int n = 1 + round % 15;
            int[] j = new int[n];
            for (int i = 0; i < n; i++) j[i] = roll(4);
            int slow = fewestByTable(j);
            int[] reach = new int[n];
            for (int i = 0; i < n; i++) reach[i] = i + j[i];
            assert slow == fewestJumps(reach, n - 1);

            String[] words = new String[1 + roll(3)];
            for (int w = 0; w < words.length; w++) {
                StringBuilder b = new StringBuilder();
                for (int k = 0, len = 1 + roll(4); k < len; k++) b.append((char) ('a' + roll(2)));
                words[w] = b.toString();
            }
            StringBuilder t = new StringBuilder();
            for (int k = 0, len = 1 + roll(9); k < len; k++) t.append((char) ('a' + roll(2)));
            assert minValidStrings(words, t.toString()) == validByTable(words, t.toString());
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] pallets = new int[2000];
        for (int i = 0; i < pallets.length; i++) pallets[i] = 1 + roll(5);
        steps = 0;
        int slow = fewestByTable(pallets);
        System.out.println("2,000 pallets, table: " + slow + " jumps in " + String.format("%,d", steps) + " steps");
        steps = 0;
        int fast = jump(pallets);
        System.out.println("2,000 pallets, layers: " + fast + " jumps in " + String.format("%,d", steps) + " steps");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: a table over every earlier pallet | new | `JumpGameIi.fewestByTable` |
| Stretches of one more jump, by the farthest so far | new | `JumpGameIi.fewestJumps` |
| Jump Game II | new | `JumpGameIi.jump` |
| Video Stitching | new | `JumpGameIi.videoStitching` |
| Minimum Number of Taps to Open to Water a Garden | new | `JumpGameIi.minTaps` |
| Minimum Number of Valid Strings to Form Target II | new | `JumpGameIi.minValidStrings` |


## What it costs

One walk over the n pallets with two numbers carried along, after building the row of reaches, which for clips, taps or word pieces costs one pass over them.


## Where it came from

Counting jumps by stretches of equal distance is breadth first search done in one pass over a row, a standard greedy exercise with no single source [label: folklore].


## Unlocked

- LC 45 Jump Game II · anchor
- LC 1024 Video Stitching · structure
- LC 1326 Minimum Number of Taps to Open to Water a Garden · structure
- LC 3292 Minimum Number of Valid Strings to Form Target II · combo


## The hook

The depot's radio log has a 40,000 letter recording of call signs run together, and the clerk wants the longest stretch that reads the same both ways, around every letter. Checking each centre by stepping outward reads some letters thousands of times. Stretches inside a long palindrome mirror each other. Can the centres borrow answers from their mirrors?
