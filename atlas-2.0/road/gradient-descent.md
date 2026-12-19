---
stop: gradient-descent
title: Gradient descent
class: GradientDescent
builds_on: tabulation linked-node running-best
ideas: I-A0981 I-A0994
borrows:
status: draft
date: 2026-12-16
---

## The scene

A company wants one service centre for its 50 customers, who sit at whole-number points on a map that runs from 0 to 100 each way. The centre may go anywhere, not only on a whole-number point, and the company wants the total of the straight-line distances from the centre to every customer as small as possible, correct to five places after the point. The best total here is 1,707.53456, but nothing says where it is or how to reach it.


## In hand

From stop 12 (running best) the best total seen so far, kept while a search goes on. From stop 61 (tabulation) and stop 26 (linked node) the habit of moving from one state to the next by a fixed rule, one step at a time.


## First try

Lay a grid over the map with one point at every whole number, 10,201 points, and work out the total distance at each. Keep the best total seen. It gives 1,707.59616.


## The wall

That is off by about 0.06, far from five places. A grid ten times finer, 1,002,001 points, is still off by 0.001. Each tenfold finer grid costs a hundred times more totals, and five places would need about a hundred trillion of them.


## The turn

The total is a smooth bowl with one low point, so walk downhill. Start at the average of the customers. Each customer pulls the guess towards itself along a unit arrow; the sum of the pulls is the downhill way. Take a step that way. If the total drops, keep it; if not, halve the step. Stop once the step is tiny. The walk works out the total only 44 times.


## The tool

```java
public class GradientDescent {
    public static long looks;                            // total distances worked out
    public static double atX, atY;                       // where the last downhill walk stopped

    // The sum of straight-line distances from (x, y) to every customer.
    public static double totalDistance(int[][] pos, double x, double y) {
        looks++;
        double sum = 0;
        for (int[] p : pos) sum += Math.hypot(x - p[0], y - p[1]);
        return sum;
    }

    // The first try: try every point of a square grid with the given spacing over the map from 0 to 100,
    // keeping the best total seen.
    public static double byGrid(int[][] pos, double spacing) {
        double best = Double.MAX_VALUE;
        int steps = (int) Math.round(100 / spacing);
        for (int i = 0; i <= steps; i++)
            for (int j = 0; j <= steps; j++) best = Math.min(best, totalDistance(pos, i * spacing, j * spacing));
        return best;
    }

    // The turn: start at the average of the customers and step downhill. The downhill way is the sum of the
    // unit arrows from each customer towards the guess, reversed. Take a step of the current length that way;
    // keep it when the total drops, otherwise halve the step. Stop when the step is shorter than tiny.
    public static double getMinDistSum(int[][] pos, double tiny) {
        double x = 0, y = 0;
        for (int[] p : pos) { x += p[0]; y += p[1]; }
        x /= pos.length;
        y /= pos.length;
        double here = totalDistance(pos, x, y), step = 50;
        while (step > tiny) {
            double gx = 0, gy = 0;
            for (int[] p : pos) {
                double d = Math.hypot(x - p[0], y - p[1]);
                if (d > 1e-12) { gx += (x - p[0]) / d; gy += (y - p[1]) / d; }
            }
            double len = Math.hypot(gx, gy);
            if (len < 1e-12) break;
            double nx = x - step * gx / len, ny = y - step * gy / len;
            double there = totalDistance(pos, nx, ny);
            if (there < here) { x = nx; y = ny; here = there; }
            else step /= 2;
        }
        atX = x;
        atY = y;
        return here;
    }

    public static double getMinDistSum(int[][] pos) {
        return getMinDistSum(pos, 1e-7);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1515: 4.00000 and 2.82843.
        int[][] a = {{0, 1}, {1, 0}, {1, 2}, {2, 1}};
        int[][] b = {{1, 1}, {3, 3}};
        assert Math.abs(getMinDistSum(a) - 4.0) < 1e-5 && Math.abs(getMinDistSum(b) - 2.82843) < 1e-5;
        // One customer: the centre goes on top of it.
        assert getMinDistSum(new int[][] {{7, 9}}) < 1e-5;
        // The scene: 50 customers on a map from 0 to 100.
        long seed = 1515;
        int[][] pos = new int[50][2];
        for (int[] p : pos)
            for (int k = 0; k < 2; k++) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                p[k] = (int) ((seed >>> 33) % 101);
            }
        looks = 0;
        double grid = byGrid(pos, 1);
        long gridLooks = looks;
        looks = 0;
        double best = getMinDistSum(pos);
        long downhillLooks = looks;
        double x = atX, y = atY;
        looks = 0;
        double fine = byGrid(pos, 0.1);
        long fineLooks = looks;
        assert gridLooks == 10201 && fineLooks == 1002001 && downhillLooks == 44 : downhillLooks;
        assert Math.abs(grid - 1707.59616) < 1e-5 && Math.abs(fine - 1707.53564) < 1e-5;
        assert Math.abs(best - 1707.53456) < 1e-5;
        // Nothing a little way off the stopping place in any of 16 directions does better.
        for (int k = 0; k < 16; k++) {
            double ang = k * Math.PI / 8;
            assert totalDistance(pos, x + 1e-3 * Math.cos(ang), y + 1e-3 * Math.sin(ang)) >= best;
        }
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
| Total distance to every customer | new | `GradientDescent.totalDistance` |
| First try: every point of a grid, best kept | new | `GradientDescent.byGrid` |
| Downhill walk with a halving step | new | `GradientDescent.getMinDistSum` |


## What it costs

Each step works out the pulls and one total, about 2 times n distances for n customers. The step halves at most about 30 times from 50 down to the stopping size, with the rest spent moving.


## Where it came from

Stepping against the gradient goes back to Cauchy in 1847; for the point with least total distance, Weiszfeld gave a related method in 1937 [label: documented] [src: Cauchy, Comptes rendus 25 (1847); Weiszfeld, Tohoku Mathematical Journal 43 (1937)].


## Unlocked

- LC 1548 The Most Similar Path in a Graph · anchor
- LC 1515 Best Position for a Service Centre · structure


## The hook

A printer lays down each colour once, as one solid rectangle, and later colours cover earlier ones. Given a finished 60 by 60 picture in 40 colours, could it have been printed? Each colour must come before every colour that covers part of its rectangle. Can all those rules hold at once?
