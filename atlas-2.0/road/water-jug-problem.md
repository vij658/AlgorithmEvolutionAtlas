---
stop: water-jug-problem
title: Water jug problem
class: WaterJugProblem
builds_on: bezout-s-identity euclid
ideas: I-A0965
borrows: ArrayDeque HashSet Set
status: draft
date: 2026-12-16
---

## The scene

The dairy has two large churns, one of 30,000 litres and one of 29,988, with no marks on their sides. A tanker driver has asked for exactly 20,000 litres of milk, to be measured out in the churns and pumped across in one go. The only moves are to fill a churn from the tank, empty a churn back into the tank, or pour one churn into the other until one is empty or the other is full. The driver leaves at noon and wants a yes or no.

## In hand

From stop 6 (Euclid) the greatest common divisor found by taking remainders, in a few rounds even for large numbers. From stop 40 (Bezout's identity) the fact that the sums of multiples of two numbers, added or taken away, are exactly the multiples of their greatest common divisor.

## First try

Pour. From two empty churns, try all six moves, keep every pair of levels not seen before, and go on from each new pair, until one churn or both together hold 20,000 litres or no new pair turns up.

## The wall

The pouring reaches 9,998 pairs of levels before it runs out of new ones, and every pair must be remembered so it is not poured again. Larger churns mean more pairs, in step with their sizes, and the answer is only a no.

## The turn

Every move adds or takes away a whole churn, so what the churns hold together is always so many of one churn minus so many of the other. By Bezout, those amounts are exactly the multiples of the greatest common divisor, and every such multiple up to both churns together can be reached. The gcd of 30,000 and 29,988 is 12, found in 2 rounds, and 20,000 is not a multiple of 12. So the answer is no.

## The tool

```java
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public class WaterJugProblem {
    public static long states;                           // pairs of levels reached by pouring

    // The first try: pour. From each pair of levels, try all six moves (fill either churn, empty either,
    // pour either into the other) and keep every new pair, until the amount shows up or nothing is new.
    public static boolean canMeasureByPouring(int x, int y, int target) {
        states = 0;
        Set<Long> seen = new HashSet<>();
        ArrayDeque<long[]> queue = new ArrayDeque<>();
        queue.add(new long[] {0, 0});
        seen.add(0L);
        while (!queue.isEmpty()) {
            long[] s = queue.poll();
            long a = s[0], b = s[1];
            states++;
            if (a == target || b == target || a + b == target) return true;
            long toB = Math.min(a, y - b), toA = Math.min(b, x - a);
            long[][] next = {{x, b}, {a, y}, {0, b}, {a, 0}, {a - toB, b + toB}, {a + toA, b - toA}};
            for (long[] t : next) {
                long key = t[0] * (y + 1) + t[1];
                if (seen.add(key)) queue.add(t);
            }
        }
        return false;
    }

    // The turn: every pour leaves an amount of the form (so many of one churn) minus (so many of the other),
    // and Bezout says those are exactly the multiples of the gcd. So the answer needs only the gcd.
    public static boolean canMeasure(int x, int y, int target) {
        Euclid.steps = 0;
        if (target > (long) x + y) return false;
        if (target == 0) return true;
        return BezoutSIdentity.canMake(x, y, target);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 365: jugs of 3 and 5 can measure 4; jugs of 2 and 6 cannot measure 5; 1 and 2 can measure 3.
        assert canMeasure(3, 5, 4) && !canMeasure(2, 6, 5) && canMeasure(1, 2, 3);
        assert canMeasureByPouring(3, 5, 4) && !canMeasureByPouring(2, 6, 5) && canMeasureByPouring(1, 2, 3);
        assert !canMeasure(3, 5, 9) && !canMeasureByPouring(3, 5, 9);
        for (int x = 1; x <= 12; x++)
            for (int y = 1; y <= 12; y++)
                for (int t = 0; t <= 26; t++) assert canMeasure(x, y, t) == canMeasureByPouring(x, y, t);
        boolean slow = canMeasureByPouring(30_000, 29_988, 20_000); long poured = states;
        boolean fast = canMeasure(30_000, 29_988, 20_000); long rounds = Euclid.steps;
        assert !slow && !fast;
        assert poured == 9_998 && rounds == 2 && Euclid.gcd(30_000, 29_988) == 12;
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
| Can the multiples of two numbers make this? | bezout-s-identity | `BezoutSIdentity.canMake` |
| First try: pour every way | new | `WaterJugProblem.canMeasureByPouring` |
| At most both churns, and a multiple of the gcd | new | `WaterJugProblem.canMeasure` |

## What it costs

The rounds of Euclid's remainders, which grow only with the number of digits in the churn sizes, and nothing to remember but the two churn sizes.

## Where it came from

Measuring puzzles with unmarked jugs go back at least to Tartaglia in the sixteenth century [label: documented] [src: Tartaglia, General trattato di numeri et misure, 1556].

## Unlocked

- LC 365 Water and Jug Problem · anchor

## The hook

The freight company's rate card has 2,000 weights down the side and 2,000 distances across the top, and every price grows to the right and downward. The board wants the middle price of all four million. Copying them all into one row and sorting it is the obvious way. Is there one that reads far fewer prices?
