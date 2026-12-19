---
stop: assign-cookies
title: Assign cookies
class: AssignCookies
builds_on: sort-the-row swap-two-boxes
ideas: I-A0610
borrows:
status: draft
date: 2026-12-16
---

## The scene

A climbing club has 10 ropes rated from 180 to 520 kilograms and 10 climbers who each need a rope rated at least their own weight with gear, from 170 to 530 kilograms. Each climber takes one rope and no rope is shared. Before the trip the leader wants to know whether every climber can be given a strong enough rope, and if not, how many climbers can safely go, so that the plan for the day can be changed in time.


## In hand

From stop 38 (sort the row) a sorted copy of a row, and the cookies handed out by sorting the children and the cookies and giving each child the smallest cookie big enough. From stop 17 (swap two boxes) swapping two boxes in place.


## First try

Try every way to hand the ropes to the climbers, one rope each, by swapping ropes into place one position at a time, and check each way for a climber whose rope is too weak.


## The wall

Ten ropes can be handed out in 3,628,800 ways, and when no way works every one of them is tried before the answer comes back no. Eleven ropes and climbers would mean eleven times as many ways to try again.


## The turn

Sort the ropes and the climbers and pair them in order: weakest rope with lightest climber, and so on up. If that pairing fails at some place, every pairing fails, because the climbers from that place up need more ropes that strong than there are. So 10 comparisons settle it: the strongest rope, 520, is short of the heaviest climber, 530. The cookie rule of stop 38 then says how many can still go.


## The tool

```java
public class AssignCookies {
    public static long work;                             // pairings tried or places compared

    // The first try: try every way to hand the ropes to the climbers, one rope each, by swapping ropes
    // into place, and see whether some way gives every climber a rope at least as strong as needed.
    public static boolean coversByTrying(int[] strength, int[] need) {
        return tryFrom(strength.clone(), need, 0);
    }

    private static boolean tryFrom(int[] s, int[] need, int k) {
        if (k == s.length) {
            work++;
            for (int i = 0; i < s.length; i++) if (s[i] < need[i]) return false;
            return true;
        }
        for (int i = k; i < s.length; i++) {
            SwapTwoBoxes.swap(s, k, i);
            boolean ok = tryFrom(s, need, k + 1);
            SwapTwoBoxes.swap(s, k, i);
            if (ok) return true;
        }
        return false;
    }

    // The turn: sort both rows and pair them in order, weakest rope with lightest climber. If that pairing
    // fails at some place, every pairing fails: the climbers from there up need more strong ropes than
    // there are.
    public static boolean covers(int[] strength, int[] need) {
        int[] s = SortTheRow.sorted(strength), n = SortTheRow.sorted(need);
        for (int i = 0; i < s.length; i++) {
            work++;
            if (s[i] < n[i]) return false;
        }
        return true;
    }

    // Check If a String Can Break Another String: one string's letters, sorted, are each at least the other's.
    public static boolean canBreak(String a, String b) {
        int[] x = new int[a.length()], y = new int[b.length()];
        for (int i = 0; i < x.length; i++) { x[i] = a.charAt(i); y[i] = b.charAt(i); }
        return covers(x, y) || covers(y, x);
    }

    // The most climbers that can go when there are not enough strong ropes: the cookies of stop 38.
    public static int mostCovered(int[] need, int[] strength) {
        return SortTheRow.contentChildren(need, strength);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1433: abc and xya gives true, abe and acd gives false, leetcodee and interview gives true.
        assert canBreak("abc", "xya") && !canBreak("abe", "acd") && canBreak("leetcodee", "interview");
        assert covers(new int[] {5, 3, 8}, new int[] {8, 2, 4}) && !covers(new int[] {5, 3, 7}, new int[] {8, 2, 4});
        assert mostCovered(new int[] {8, 2, 4}, new int[] {5, 3, 7}) == 2;
        long x = 7;
        for (int t = 0; t < 200; t++) {
            int n = 1 + t % 6;
            int[] s = new int[n], d = new int[n];
            for (int i = 0; i < n; i++) {
                x = x * 6364136223846793005L + 1442695040888963407L; s[i] = (int) ((x >>> 33) % 20);
                x = x * 6364136223846793005L + 1442695040888963407L; d[i] = (int) ((x >>> 33) % 20);
            }
            assert covers(s, d) == coversByTrying(s, d);
        }
        int[] ropes = {310, 240, 520, 180, 400, 275, 455, 330, 205, 390};
        int[] climbers = {300, 260, 170, 395, 320, 230, 530, 380, 200, 450};
        work = 0; boolean slow = coversByTrying(ropes, climbers); long tried = work;
        work = 0; boolean fast = covers(ropes, climbers); long compared = work;
        assert !slow && !fast && tried == 3_628_800 && compared == 10;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A sorted copy of a row | sort-the-row | `SortTheRow.sorted` |
| The most children given a big enough cookie | sort-the-row | `SortTheRow.contentChildren` |
| Swap two boxes in place | swap-two-boxes | `SwapTwoBoxes.swap` |
| First try: every way to hand out the ropes | new | `AssignCookies.coversByTrying` |
| Sort both and pair them in order | new | `AssignCookies.covers` |
| Whether one string can break the other | new | `AssignCookies.canBreak` |
| How many climbers can go | new | `AssignCookies.mostCovered` |


## What it costs

Two sorts and one walk along the sorted rows, so time in step with the number of ropes times its logarithm, and room for the two sorted copies.


## Where it came from

Testing whether one multiset dominates another by sorting both and comparing in order is a standard matching argument [label: folklore].


## Unlocked

- LC 1433 Check If a String Can Break Another String · anchor


## The hook

A row of 5,000 numbers is to be put in order by a robot arm that can only swap two neighbours. The plan is to pass along the row again and again, swapping any neighbours in the wrong order. How many passes and swaps will that take, and when can the robot stop?
