---
stop: egg-drop
title: Egg drop
class: EggDrop
builds_on: fibonacci-with-memo
ideas: I-A0476
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The souvenir stall has a new mug and wants to print on the box the highest landing it survives a fall from. The fair's observation tower has 100 landings, and the stall has 2 mugs to spare. A mug that breaks is gone; one that survives can be used again, and every landing below a safe one is safe too. The stall wants the fewest drops that always finds the highest safe landing, whatever the answer is. The mug's maker, with 10 spare mugs and a test rig of 3,000 heights, wants the same plan.


## In hand

- **Fibonacci with memo** (`FibonacciWithMemo`): ask the questions exactly as they come, but write each answer in a box the first time it is found.
- **State**: only what is left decides what can still happen; here, the mugs left and the landings still in doubt.
- **Recursion** and **the running best**, through the stops before.


## First try

Choose the first landing to drop from, x. If the mug breaks, the answer is one of the x minus 1 landings below, with one mug fewer. If it survives, the answer is among the landings above, with the same mugs. Plan for the worse of the two, try every x, and keep the best. With one mug there is no choice but to go up one landing at a time. On 2 mugs and 15 landings this finds 5 drops after 65,535 calls.


## The wall

With 2 mugs, every extra landing doubles the calls: 20 landings took 2,097,151 calls and 25 landings 67,108,863, exactly 2 to the power of one more than the landings, less one. The tower's 100 landings would need about 2,535,301,200,456,458,802,993,406,410,751 calls. The same small questions are asked over and over: how many drops for 2 mugs and 7 landings in doubt comes up in almost every branch.


## The turn

The state is two numbers, the mugs left and the landings in doubt, so there are only 2 times 100 different questions for the tower. Keep a box for each, as the stairs did, and the 100 landings take 5,050 tries of a first landing: 14 drops. That still tries every first landing for every box, which for the maker's 10 mugs and 3,000 heights is 40,405,584 tries. So turn the question round. Instead of asking how many drops a number of landings needs, ask how many landings a number of drops can settle. The first drop settles its own landing; if the mug breaks, the drops left settle the landings below with one mug fewer; if not, the landings above with the same mugs. So the reach with m mugs grows each drop by the reach with m minus 1 mugs, plus one. Count drops until the reach covers the tower.


## The tool

```java
public class EggDrop {
    public static long work;                            // calls made or boxes filled, to count the work

    // First try: choose the first landing x. If the mug breaks, the answer is below x with one mug fewer;
    // if not, it is above x with the same mugs. Plan for the worse of the two, and pick the best x.
    public static int byTrying(int mugs, int landings) {
        work++;
        if (landings == 0) return 0;
        if (mugs == 1) return landings;                 // one mug: go up one landing at a time
        int best = Integer.MAX_VALUE;
        for (int x = 1; x <= landings; x++)
            best = Math.min(best, 1 + Math.max(byTrying(mugs - 1, x - 1), byTrying(mugs, landings - x)));
        return best;
    }

    // The turn: only the mugs left and the landings still in doubt matter, so keep a box for each pair.
    public static int memo(int mugs, int landings, int[][] box) {
        if (landings == 0) return 0;
        if (mugs == 1) return landings;
        if (box[mugs][landings] > 0) return box[mugs][landings];
        int best = Integer.MAX_VALUE;
        for (int x = 1; x <= landings; x++) {
            work++;                                       // one first landing tried for this box
            best = Math.min(best, 1 + Math.max(memo(mugs - 1, x - 1, box), memo(mugs, landings - x, box)));
        }
        return box[mugs][landings] = best;
    }

    public static int fewestDrops(int mugs, int landings) {
        return memo(mugs, landings, new int[mugs + 1][landings + 1]);
    }

    // The question turned round: with d drops and m mugs, how many landings can be settled?
    // The first drop settles its own landing, the landings below it with d - 1 drops and m - 1 mugs,
    // and the landings above it with d - 1 drops and m mugs. So reach[m] grows by reach[m - 1] + 1 each drop.
    public static int byReach(int mugs, int landings) {
        long[] reach = new long[mugs + 1];
        int drops = 0;
        while (reach[mugs] < landings) {
            drops++;
            for (int m = mugs; m >= 1; m--) { reach[m] = reach[m] + reach[m - 1] + 1; work++; }
        }
        return drops;
    }

    // The plan itself for two mugs: drop the first mug from landing d, then d + (d - 1), then
    // d + (d - 1) + (d - 2), and so on, and go up one at a time with the second mug after a break.
    public static int[] firstMugLandings(int landings) {
        int d = byReach(2, landings);
        int[] out = new int[d];
        int at = 0, k = 0;
        for (int step = d; step >= 1 && at < landings; step--) { at = Math.min(landings, at + step); out[k++] = at; }
        return java.util.Arrays.copyOf(out, k);
    }

    // How many drops the plan above needs when the highest safe landing is safe (0 to landings).
    public static int dropsWithPlan(int landings, int safe) {
        int[] plan = firstMugLandings(landings);
        int below = 0, drops = 0;
        for (int at : plan) {
            drops++;
            if (at > safe) {                             // the first mug breaks: walk up from below + 1
                for (int l = below + 1; l < at; l++) { drops++; if (l > safe) return drops; }
                return drops;
            }
            below = at;
        }
        for (int l = below + 1; l <= landings; l++) { drops++; if (l > safe) return drops; }
        return drops;
    }

    // Super Egg Drop.
    public static int superEggDrop(int k, int n) {
        return byReach(k, n);
    }

    // Egg Drop With 2 Eggs and N Floors.
    public static int twoEggDrop(int n) {
        return byReach(2, n);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert superEggDrop(1, 2) == 2 && superEggDrop(2, 6) == 3 && superEggDrop(3, 14) == 4;
        assert twoEggDrop(2) == 2 && twoEggDrop(100) == 14;
        for (int m = 1; m <= 3; m++)
            for (int n = 0; n <= 12; n++) {
                int a = byTrying(m, n), b = fewestDrops(m, n), c = byReach(m, n);
                assert a == b && b == c : m + " " + n;
            }
        for (int safe = 0; safe <= 100; safe++) assert dropsWithPlan(100, safe) <= 14;
        assert java.util.Arrays.equals(firstMugLandings(100), new int[] {14, 27, 39, 50, 60, 69, 77, 84, 90, 95, 99, 100});
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {15, 20, 25}) {
            work = 0; int a = byTrying(2, n);
            System.out.println("2 mugs, " + n + " landings: " + a + " drops; trying " + work + " calls");
        }
        work = 0; int b = fewestDrops(2, 100); long w1 = work;
        System.out.println("2 mugs, 100 landings: memo " + b + " drops after " + w1 + " tries; plan " + java.util.Arrays.toString(firstMugLandings(100)));
        work = 0; long t0 = System.nanoTime(); int c = fewestDrops(10, 3000); long w2 = work, ms = (System.nanoTime() - t0) / 1_000_000;
        work = 0; int d = byReach(10, 3000);
        System.out.println("10 mugs, 3,000 landings: memo " + c + " after " + w2 + " tries, " + ms + " ms; reach " + d + " after " + work + " steps");
        work = 0; int e = byReach(100, 1_000_000_000);
        System.out.println("100 mugs, 1,000,000,000 landings: " + e + " drops after " + work + " steps; 2 mugs: " + byReach(2, 1_000_000_000));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every first landing, every time | new | `EggDrop.byTrying` |
| A box for each number of mugs and landings | new | `EggDrop.memo` |
| The fewest drops, from the boxes | new | `EggDrop.fewestDrops` |
| How many landings d drops can settle | new | `EggDrop.byReach` |
| Where the first mug is dropped, for two mugs | new | `EggDrop.firstMugLandings` |
| Drops the plan needs for a given answer | new | `EggDrop.dropsWithPlan` |
| Super Egg Drop | new | `EggDrop.superEggDrop` |
| Egg Drop With 2 Eggs and N Floors | new | `EggDrop.twoEggDrop` |


## What it costs

Turned round, the work is the drops times the mugs, and the room is one number per mug. The tower needs 14 drops: the first mug goes from landings 14, 27, 39, 50, 60, 69, 77, 84, 90, 95, 99 and 100, each gap one smaller until the top is reached, so a break always leaves few enough landings for the second mug. The maker's 10 mugs and 3,000 heights need 12 drops, found in 120 steps against 40,405,584 tries by boxes. With 100 mugs, a billion landings need only 30 drops, found in 3,000 steps; with 2 mugs they would need 44,721.


## Where it came from

The puzzle of dropping eggs or jars from a building to find the breaking floor is a well-known interview and puzzle-book question, but where it first appeared is not clear [label: unknown].

Turning the question round, so that the floors settled by d drops and m eggs add up as described, is a standard observation in competitive programming with no known first author [label: folklore].


## Unlocked

- LC 887 Super Egg Drop · anchor
- LC 1884 Egg Drop With 2 Eggs and N Floors · constraint


## The hook

For closing night, 12 stewards must each take one of 12 stalls, and each steward has a different walk to each stall. The head steward wants every stall covered and the least walking in total. Trying every assignment means 479,001,600 of them. The prize van needed only its place and the set of fairs it had seen. What does a half-made assignment need to know about the stalls already taken?
