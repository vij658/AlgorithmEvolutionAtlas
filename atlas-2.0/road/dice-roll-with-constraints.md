---
stop: dice-roll-with-constraints
title: Dice roll with constraints
class: DiceRollWithConstraints
builds_on: fibonacci-with-memo
ideas: I-A0509
borrows:
status: draft
date: 2026-12-16
---

## The scene

A board game designer is pricing a prize: roll 10 ordinary six-sided dice, and win if the faces add up to exactly 35. To set a fair price the designer needs the number of ways the ten faces can come up and add to 35, out of the 60,466,176 ways ten dice can land in all. A later version of the game adds a rule that no face may come up too many times in a row, and that count is wanted too.


## In hand

From stop 76 (Fibonacci with memo) the staircase climbed one or two steps at a time, where the ways to reach a step are the ways to reach the step before plus the ways to reach the one two below, each answer written in a box the first time it is found.


## First try

Roll the dice one at a time in the mind, trying every face for each die, and count the sequences whose faces add up to exactly 35 when the tenth and last die lands.


## The wall

The tries branch six ways at every die, and only stop early when the target is already passed. Counting the 4,395,456 good sequences takes 42,198,816 tries, and each extra die multiplies the work by about six again.


## The turn

The rest of the count depends only on how many dice are left and how much of the target is left, not on which faces came before. So keep a row of boxes, one for each running sum, and fill it once for each die: the ways to reach a sum with one more die are the ways to reach that sum less each face. The ten dice fill 1,950 boxes for the same 4,395,456. With two faces and any number of dice it is the staircase of stop 76 again.


## The tool

```java
public class DiceRollWithConstraints {
    public static long work;                             // rolls tried or boxes filled
    static final int MOD = 1_000_000_007;

    // The first try: roll the dice one at a time, trying every face, and count the sequences that end
    // exactly on the target.
    public static long rollsByTrying(int dice, int faces, int target) {
        work++;
        if (dice == 0) return target == 0 ? 1 : 0;
        long ways = 0;
        for (int f = 1; f <= faces && f <= target; f++) ways += rollsByTrying(dice - 1, faces, target - f);
        return ways;
    }

    // The turn: what matters is how many dice are left and how much of the target is left, nothing else.
    // Fill a row of boxes, one per running sum, once for each die, adding the ways for each face.
    public static long rolls(int dice, int faces, int target) {
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int d = 1; d <= dice; d++) {
            long[] next = new long[target + 1];
            for (int sum = 1; sum <= target; sum++)
                for (int f = 1; f <= faces && f <= sum; f++) {
                    work++;
                    next[sum] = (next[sum] + ways[sum - f]) % MOD;
                }
            ways = next;
        }
        return ways[target];
    }

    // Any number of dice, each with the given faces, reaching the target: the sum of the table over the
    // number of dice. With two faces it is the staircase of stop 76, one or two steps at a time.
    public static long anyNumberOfDice(int faces, int target) {
        long all = 0;
        for (int d = 1; d <= target; d++) all = (all + rolls(d, faces, target)) % MOD;
        return all;
    }

    public static long stairs(int n) {
        return FibonacciWithMemo.ways(n);
    }

    // Dice Roll Simulation: face i may not come up more than limit[i] times in a row. The state is the
    // last face and how long its run is; each roll either extends the run or starts a new one.
    public static long sequencesWithRuns(int n, int[] limit) {
        int k = limit.length, longest = 0;
        for (int m : limit) longest = Math.max(longest, m);
        long[][] box = new long[k][longest + 1];         // box[f][r]: sequences ending in a run of r copies of f
        for (int f = 0; f < k; f++) box[f][1] = 1;
        for (int roll = 2; roll <= n; roll++) {
            long[][] next = new long[k][longest + 1];
            long all = 0;
            for (int f = 0; f < k; f++) for (int r = 1; r <= limit[f]; r++) all = (all + box[f][r]) % MOD;
            for (int f = 0; f < k; f++) {
                long endingInF = 0;
                for (int r = 1; r <= limit[f]; r++) endingInF = (endingInF + box[f][r]) % MOD;
                next[f][1] = (all - endingInF + MOD) % MOD;
                for (int r = 2; r <= limit[f]; r++) next[f][r] = box[f][r - 1];
            }
            box = next;
        }
        long total = 0;
        for (int f = 0; f < k; f++) for (int r = 1; r <= limit[f]; r++) total = (total + box[f][r]) % MOD;
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1155: (1, 6, 3) gives 1, (2, 6, 7) gives 6, (30, 30, 500) gives 222616187.
        assert rolls(1, 6, 3) == 1 && rolls(2, 6, 7) == 6 && rolls(30, 30, 500) == 222_616_187;
        // LC 1223: n 2 with limits [1,1,2,2,2,3] gives 34, [1,1,1,1,1,1] gives 30; n 3 with [1,1,1,2,2,3] gives 181.
        assert sequencesWithRuns(2, new int[] {1, 1, 2, 2, 2, 3}) == 34;
        assert sequencesWithRuns(2, new int[] {1, 1, 1, 1, 1, 1}) == 30;
        assert sequencesWithRuns(3, new int[] {1, 1, 1, 2, 2, 3}) == 181;
        for (int n = 1; n <= 20; n++) assert anyNumberOfDice(2, n) == stairs(n);
        for (int t = 1; t <= 20; t++) assert rolls(4, 6, t) == rollsByTrying(4, 6, t);
        work = 0; long slow = rollsByTrying(10, 6, 35); long tried = work;
        work = 0; long fast = rolls(10, 6, 35); long filled = work;
        assert slow == fast && fast == 4_395_456 && tried == 42_198_816 && filled == 1_950;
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
| The staircase, one or two steps | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| First try: every face of every die | new | `DiceRollWithConstraints.rollsByTrying` |
| A row of running sums, filled die by die | new | `DiceRollWithConstraints.rolls` |
| Any number of dice | new | `DiceRollWithConstraints.anyNumberOfDice` |
| The staircase as dice with two faces | new | `DiceRollWithConstraints.stairs` |
| No face too many times in a row | new | `DiceRollWithConstraints.sequencesWithRuns` |


## What it costs

Each die runs once over the running sums and tries every face, so time in step with the dice times the target times the faces, and two rows of boxes as long as the target.


## Where it came from

Counting dice outcomes by a table over dice rolled and running sum goes back to the early study of chance and is now a standard exercise [label: folklore].


## Unlocked

- LC 1223 Dice Roll Simulation · anchor
- LC 1155 Number of Dice Rolls With Target Sum · constraint


## The hook

A packing line has a belt with room for 1,000 parcels. Loaders put parcels on one end and packers take them off the other, in the same order. When the belt is full a loader must wait, and when it is empty a packer must wait. How can the belt move 200,000 parcels without shifting them all?
