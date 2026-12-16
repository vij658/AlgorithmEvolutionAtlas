---
stop: jump-game-greedy
title: Jump game greedy
class: JumpGameGreedy
builds_on: running-best one-pass-over-the-row frequency-counting accumulator
ideas: I-A0608 I-A0618
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The yard floods after the storm, and a row of 25 pallets crosses the water from the gate to the shed. Each pallet is painted with how many pallets ahead a worker can jump from it. Most say 3, but the storm knocked the last six near the shed flat, and those now say 0. Before anyone steps out, the foreman wants to know whether the shed can be reached at all. Later the crates must go back on a shelf with no two of one kind side by side.


## In hand

From stop 12 (running best) one value carried along a row and replaced whenever something beats it. From stop 10 (one pass over the row) a single walk that settles a question about the whole row. From stop 25 (frequency counting) a tally of each kind.


## First try

Stand on the first pallet and try every jump it allows, then from each landing every jump again, until some chain reaches the shed door or every possible chain has failed.


## The wall

On these 25 pallets the chains fail, but only after 235,957 tries, because the same pallets are reached by many different chains and each is explored again from scratch. With more pallets and longer jumps the count grows without limit, and the answer is a single yes or no.


## The turn

Walk the pallets left to right, carrying one number: the farthest pallet reachable so far. At each pallet that is within reach, the farthest becomes the larger of itself and this pallet plus its jump. If the walk ever stands on a pallet beyond the farthest, it is stuck; if the farthest reaches the shed, it is done. Here the walk stops after 22 steps. One count settles the crates too: if no kind fills more than half the places, rounded up, put the commonest on every other place, then the rest.


## The tool

```java
import java.util.Arrays;

public class JumpGameGreedy {

    public static long tries = 0;

    // First try: from each pallet, try every jump it allows, and every chain after that.
    public static boolean canReachByTrying(int[] jumps) {
        tries = 0;
        return tryFrom(jumps, 0);
    }

    private static boolean tryFrom(int[] jumps, int at) {
        tries++;
        if (at >= jumps.length - 1) return true;
        for (int step = jumps[at]; step >= 1; step--) {
            if (tryFrom(jumps, at + step)) return true;
        }
        return false;
    }

    public static long steps = 0;

    // The turn: walk left to right, keeping the farthest pallet reachable so far.
    public static int farthest(int[] jumps) {
        int far = 0;
        for (int i = 0; i < jumps.length && i <= far; i++) {
            steps++;
            far = Math.max(far, i + jumps[i]);
        }
        return Math.min(far, jumps.length - 1);
    }

    public static boolean canJump(int[] nums) {
        return farthest(nums) == nums.length - 1;
    }

    // No two of a kind side by side: the commonest kind goes on every other place first.
    public static int[] spreadOut(int[] kinds, int[] count) {
        int n = 0;
        for (int c : count) n += c;
        int top = 0;
        for (int k = 1; k < count.length; k++) if (count[k] > count[top]) top = k;
        if (count[top] > (n + 1) / 2) return null;
        int[] out = new int[n];
        int place = 0;
        int[] left = count.clone();
        int[] order = new int[count.length];
        order[0] = top;
        for (int k = 0, at = 1; k < count.length; k++) if (k != top) order[at++] = k;
        for (int k : order) {
            while (left[k] > 0) {
                if (place >= n) place = 1;
                out[place] = kinds[k];
                place += 2;
                left[k]--;
            }
        }
        return out;
    }

    public static String reorganizeString(String s) {
        int[] count = FrequencyCounting.letterTally(s);
        int[] letters = new int[26];
        for (int k = 0; k < 26; k++) letters[k] = 'a' + k;
        int[] out = spreadOut(letters, count);
        if (out == null) return "";
        StringBuilder b = new StringBuilder();
        for (int c : out) b.append((char) c);
        return b.toString();
    }

    public static int[] rearrangeBarcodes(int[] barcodes) {
        int[] count = FrequencyCounting.tally(barcodes, 1, 10_001);
        int[] codes = new int[count.length];
        for (int k = 0; k < codes.length; k++) codes[k] = k + 1;
        return spreadOut(codes, count);
    }

    // ---- the checks (not part of the tool)

    private static long seed = 3;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static boolean noTwoAlike(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[i] == a[i - 1]) return false;
        return true;
    }

    public static void selfCheck() {
        assert canJump(new int[] {2, 3, 1, 1, 4});
        assert !canJump(new int[] {3, 2, 1, 0, 4});
        assert canJump(new int[] {0});
        assert canJump(new int[] {2, 0, 0});
        assert reorganizeString("aab").equals("aba");
        assert reorganizeString("aaab").equals("");
        assert reorganizeString("vvvlo").equals("vlvov");

        for (int round = 0; round < 300; round++) {
            int n = 1 + round % 12;
            int[] j = new int[n];
            for (int i = 0; i < n; i++) j[i] = roll(4);
            assert canJump(j) == canReachByTrying(j);

            int len = 1 + round % 9;
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < len; i++) s.append((char) ('a' + roll(3)));
            String out = reorganizeString(s.toString());
            int[] c = FrequencyCounting.letterTally(s.toString());
            int most = Arrays.stream(c).max().getAsInt();
            if (most > (len + 1) / 2) {
                assert out.isEmpty();
            } else {
                assert Arrays.equals(FrequencyCounting.letterTally(out), c);
                int[] chars = out.chars().toArray();
                assert noTwoAlike(chars);
            }

            int[] codes = new int[2 * len];
            for (int i = 0; i < codes.length; i++) codes[i] = 1 + roll(3) * (1 + roll(2));
            int[] counts = FrequencyCounting.tally(codes, 1, 10_001);
            if (Arrays.stream(counts).max().getAsInt() <= (codes.length + 1) / 2) {
                int[] r = rearrangeBarcodes(codes);
                assert noTwoAlike(r);
                int[] x = r.clone(), y = codes.clone();
                Arrays.sort(x);
                Arrays.sort(y);
                assert Arrays.equals(x, y);
            }
        }
        int[] r = rearrangeBarcodes(new int[] {1, 1, 1, 2, 2, 2});
        assert noTwoAlike(r);
    }

    public static void main(String[] args) {
        selfCheck();
        int[] pallets = new int[25];
        Arrays.fill(pallets, 3);
        pallets[24] = 0;
        pallets[21] = 0;
        pallets[22] = 0;
        pallets[23] = 0;
        pallets[20] = 0;
        pallets[19] = 0;
        boolean slow = canReachByTrying(pallets);
        long slowTries = tries;
        steps = 0;
        boolean fast = canJump(pallets);
        System.out.println("25 pallets, every chain: " + slow + " after " + String.format("%,d", slowTries) + " tries");
        System.out.println("25 pallets, farthest so far: " + fast + " in " + steps + " steps");
        System.out.println("crates in a row: " + reorganizeString("aaaabbbcc"));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A tally of each letter | frequency-counting | `FrequencyCounting.letterTally` |
| A tally of each number | frequency-counting | `FrequencyCounting.tally` |
| First try: every chain of jumps | new | `JumpGameGreedy.canReachByTrying` |
| The farthest pallet reachable so far | new | `JumpGameGreedy.farthest` |
| Jump Game | new | `JumpGameGreedy.canJump` |
| The commonest kind on every other place | new | `JumpGameGreedy.spreadOut` |
| Reorganize String | new | `JumpGameGreedy.reorganizeString` |
| Distant Barcodes | new | `JumpGameGreedy.rearrangeBarcodes` |


## What it costs

One walk over the n pallets, a step each, and one number carried along. Spreading the crates takes one tally and one pass over the places.


## Where it came from

Keeping the farthest reachable place in one left to right walk is a standard greedy exercise passed around in programming practice, with no single source [label: folklore].


## Unlocked

- LC 55 Jump Game · anchor
- LC 767 Reorganize String · anchor
- LC 1054 Distant Barcodes · structure
- LC 4086 Minimum Interval Selection to Cover Target Intervals · combo


## The hook

The depot's 40 vans each stand in the yard for a stretch of the day, from arrival to departure, and the safety inspector must see every van while it is there. Each visit to the yard checks every van present at that moment. Visiting once per van wastes the inspector's day. What is the fewest visits that sees every van?
