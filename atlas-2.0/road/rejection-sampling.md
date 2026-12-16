---
stop: rejection-sampling
title: Rejection sampling
class: RejectionSampling
builds_on: 
ideas: I-A0953
borrows: Arrays Random
status: draft
date: 2026-12-16
---

## The scene

The depot's lottery machine for parking spots has one die with 7 faces, each equally likely, and nothing else. Each morning the clerk must pick one of 10 parking spots near the door for a driver, every spot equally likely, because the union checks the counts at the end of the year. The clerk also has to place a delivery drone's landing mark at a random point on a round pad, evenly spread over the whole pad, using a machine that only picks evenly along a straight line.


## In hand

A fair die with any number of sides, from the language, used at stop 284 (Fisher-Yates shuffle array) and stop 301 (reservoir sampling). And from school, that two independent fair rolls make every pair equally likely.


## First try

Roll the 7 faced die twice, add the two faces, and fold the total into a spot number from 1 to 10 by taking the remainder after dividing by 10, so that every spot can come up.


## The wall

Every spot can come up, but not evenly. Over 100,000 mornings the totals near the middle come up far more often: spot 7 gets 14,387 picks and spot 3 gets 8,052. No folding of 49 equally likely pairs into 10 spots can be fair, since 49 is not a multiple of 10.


## The turn

Make a bigger set that is easy to draw from evenly, then throw away the part that does not fit. Two rolls give 49 pairs, numbered 1 to 49, all equally likely. Keep the first 40 and number them 1 to 10 four times over; on the other 9, roll both again. Every kept pair is equally likely, so every spot is too, and a pick takes 2.45 rolls on average. For the pad, draw a point evenly from the square around it and draw again whenever it falls outside the circle.


## The tool

```java
import java.util.Arrays;
import java.util.Random;

public class RejectionSampling {

    public static long rolls = 0;

    public static int rand7(Random rng) {
        rolls++;
        return 1 + rng.nextInt(7);
    }

    // First try: add two rolls and fold the total into 1 to 10.
    public static int rand10ByAdding(Random rng) {
        return (rand7(rng) + rand7(rng) - 2) % 10 + 1;
    }

    // The turn: two rolls make 49 even pairs; keep the first 40 and roll again on the other 9.
    public static int rand10(Random rng) {
        while (true) {
            int pair = (rand7(rng) - 1) * 7 + rand7(rng);
            if (pair <= 40) return (pair - 1) % 10 + 1;
        }
    }

    // A point evenly spread over a disc: draw from the square around it, keep it if inside.
    public static double[] randPoint(double radius, double xCenter, double yCenter, Random rng) {
        while (true) {
            double x = (2 * rng.nextDouble() - 1) * radius, y = (2 * rng.nextDouble() - 1) * radius;
            if (x * x + y * y <= radius * radius) return new double[] {xCenter + x, yCenter + y};
        }
    }

    // ---- the checks (not part of the tool)

    private static double spread(int[] counts, int expected) {
        double worst = 0;
        for (int c : counts) worst = Math.max(worst, Math.abs(c - expected) / (double) expected);
        return worst;
    }

    public static void selfCheck() {
        Random rng = new Random(470);
        int[] even = new int[10], added = new int[10];
        for (int t = 0; t < 200_000; t++) {
            int a = rand10(rng), b = rand10ByAdding(rng);
            assert a >= 1 && a <= 10 && b >= 1 && b <= 10;
            even[a - 1]++;
            added[b - 1]++;
        }
        assert spread(even, 20_000) < 0.03;
        assert spread(added, 20_000) > 0.2;

        int inner = 0;
        for (int t = 0; t < 100_000; t++) {
            double[] p = randPoint(2.0, 1.0, -1.0, rng);
            double dx = p[0] - 1.0, dy = p[1] + 1.0;
            assert dx * dx + dy * dy <= 4.0 + 1e-9;
            if (dx * dx + dy * dy <= 1.0) inner++;
        }
        assert Math.abs(inner / 100_000.0 - 0.25) < 0.01;
    }

    public static void main(String[] args) {
        selfCheck();
        Random rng = new Random(7);
        int[] added = new int[10], even = new int[10];
        for (int t = 0; t < 100_000; t++) added[rand10ByAdding(rng) - 1]++;
        rolls = 0;
        for (int t = 0; t < 100_000; t++) even[rand10(rng) - 1]++;
        System.out.println("adding two rolls, spot counts: " + Arrays.toString(added));
        System.out.println("keep 40 of 49 pairs: " + Arrays.toString(even));
        System.out.println("rolls per pick: " + String.format("%.3f", rolls / 100_000.0));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The 7 faced die | new | `RejectionSampling.rand7` |
| First try: add and fold | new | `RejectionSampling.rand10ByAdding` |
| Implement Rand10() Using Rand7() | new | `RejectionSampling.rand10` |
| Generate Random Point in a Circle | new | `RejectionSampling.randPoint` |


## What it costs

Each try is kept with chance 40 in 49, so a pick takes 49 over 40 tries on average, 2.45 rolls, and no extra room. For the disc a try is kept with chance pi over 4.


## Where it came from

Drawing from an easy set and rejecting what falls outside goes back to von Neumann [label: documented] [src: J. von Neumann, Various techniques used in connection with random digits, National Bureau of Standards Applied Mathematics Series 12, 1951, 36-38].


## Unlocked

- LC 470 Implement Rand10() Using Rand7() · anchor
- LC 478 Generate Random Point in a Circle · constraint


## The hook

At the depot's family day, 12 children stand in a row and each has a rating from the treasure hunt. Every child gets at least one sweet, and a child rated higher than a neighbour must get more sweets than that neighbour. The organiser wants to buy as few sweets as possible. One pass from the left fixes some children and breaks others. How few sweets will do?
