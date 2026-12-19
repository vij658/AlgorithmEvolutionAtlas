---
stop: polygon-area-shoelace
title: Polygon area (shoelace)
class: PolygonAreaShoelace
builds_on: 
ideas: I-A0796
borrows:
status: draft
date: 2026-12-16
---

## The scene

A surveyor walks round the edge of a field and writes down its 40 corners in order as map coordinates in whole metres. The field bends in and out, a long way from a rectangle, and fits inside a square 600 metres on a side. The owner wants the field's area for the deed, exact to the square metre, because the land is sold by the square metre and the buyer's surveyor will check it. The deed is signed on Friday, and the surveyor has a second field to measure after this one.


## In hand

Only adding, subtracting and multiplying whole numbers, and the habit of walking a row once from start to end. Corners come as pairs of coordinates, walked in order round the edge.


## First try

Lay a grid of one-metre squares over the 600 by 600 metre square and count the squares whose centre lies inside the field, testing each centre against every edge of the field with a ray going right.


## The wall

That is 360,000 squares, each tested against 40 edges: 14,400,000 edge checks. Worse, it gives 100,913 squares, which is not the area: squares cut by a slanted edge are counted whole or not at all, and the deed needs the exact figure.


## The turn

Take the edges one at a time. For an edge from one corner to the next, multiply the first corner's east coordinate by the second's north coordinate, and subtract the product the other way round. That is twice the signed area of the triangle from the map's origin to the edge. Walking round the field, triangles outside the field cancel, because the edges going back subtract what the edges going out added. Half the size of the total is the area: 100,903 square metres from 40 products.


## The tool

```java
public class PolygonAreaShoelace {
    public static long steps;                            // edges checked or crosswise products, to count the work

    // The field: n corners walked in order around a centre, each at its own distance, so the edge bends in
    // and out. Corners sit on whole metres.
    public static int[][] field(int n, int centre, int near, int far, long seed) {
        int[][] c = new int[n][];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            double r = near + (x >>> 33) % (far - near + 1), a = 2 * Math.PI * i / n;
            c[i] = new int[] {centre + (int) Math.round(r * Math.cos(a)), centre + (int) Math.round(r * Math.sin(a))};
        }
        return c;
    }

    // Is the point inside the polygon? Count the edges that a ray going right from it crosses.
    public static boolean inside(int[][] c, double px, double py) {
        boolean in = false;
        for (int i = 0, j = c.length - 1; i < c.length; j = i++) {
            steps++;
            if ((c[i][1] > py) != (c[j][1] > py)
                && px < c[j][0] + (py - c[j][1]) * (c[i][0] - c[j][0]) / (c[i][1] - c[j][1])) in = !in;
        }
        return in;
    }

    // The first try: lay a grid of one-metre squares over the field and count the squares whose centre is inside.
    public static long areaBySquares(int[][] c, int size) {
        long count = 0;
        for (int gx = 0; gx < size; gx++)
            for (int gy = 0; gy < size; gy++)
                if (inside(c, gx + 0.5, gy + 0.5)) count++;
        return count;
    }

    // The turn: for each edge, multiply its ends' coordinates crosswise and subtract. Added round the field,
    // these give twice the area, with a sign that says which way round the corners were walked.
    public static long twiceArea(int[][] c) {
        long sum = 0;
        for (int i = 0, j = c.length - 1; i < c.length; j = i++) {
            steps++;
            sum += (long) c[j][0] * c[i][1] - (long) c[i][0] * c[j][1];
        }
        return Math.abs(sum);
    }

    public static double area(int[][] c) { return twiceArea(c) / 2.0; }

    // The largest triangle with corners among the given points: every three points once, each by the formula.
    public static double largestTriangle(int[][] p) {
        long best = 0;
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++)
                for (int k = j + 1; k < p.length; k++)
                    best = Math.max(best, twiceArea(new int[][] {p[i], p[j], p[k]}));
        return best / 2.0;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert twiceArea(new int[][] {{0, 0}, {4, 0}, {4, 4}, {0, 4}}) == 32;
        assert twiceArea(new int[][] {{0, 4}, {4, 4}, {4, 0}, {0, 0}}) == 32;      // walked the other way round
        assert area(new int[][] {{0, 0}, {4, 0}, {4, 3}, {2, 1}, {0, 3}}) == 8.0;  // a notch cut into the top
        // LC 812.
        assert largestTriangle(new int[][] {{0, 0}, {0, 1}, {1, 0}, {0, 2}, {2, 0}}) == 2.0;
        assert largestTriangle(new int[][] {{1, 0}, {0, 0}, {0, 1}}) == 0.5;
        assert areaBySquares(new int[][] {{0, 0}, {4, 0}, {4, 3}, {2, 1}, {0, 3}}, 5) == 8;
        int[][] f = field(40, 300, 100, 290, 2026L);
        steps = 0; long squares = areaBySquares(f, 600); long slow = steps;
        steps = 0; long twice = twiceArea(f); long fast = steps;
        double perimeter = 0;
        for (int i = 0, j = f.length - 1; i < f.length; j = i++) perimeter += Math.hypot(f[i][0] - f[j][0], f[i][1] - f[j][1]);
        assert Math.abs(squares - twice / 2.0) < perimeter;
        assert squares == 100_913 && twice == 201_806 && slow == 14_400_000 && fast == 40;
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
| Build the field | new | `PolygonAreaShoelace.field` |
| Is a point inside the field? | new | `PolygonAreaShoelace.inside` |
| First try: count the squares | new | `PolygonAreaShoelace.areaBySquares` |
| Crosswise products round the edge | new | `PolygonAreaShoelace.twiceArea` |
| The area itself | new | `PolygonAreaShoelace.area` |
| Largest triangle among points | new | `PolygonAreaShoelace.largestTriangle` |


## What it costs

Two multiplications and a subtraction per corner, so time in step with the number of corners, and whole numbers throughout, so the answer is exact until the final halving.


## Where it came from

The shoelace formula is usually credited to Gauss and to Meister, and is named for the criss-cross pattern of its products [label: documented] [src: Braden, The Surveyor's Area Formula, College Mathematics Journal 17(4), 1986].


## Unlocked

- LC 812 Largest Triangle Area · anchor


## The hook

The lock-maker files key codes in a tree: each step down a branch adds one more digit to the code, and every branch ends in a finished code. For the yearly audit, the lock-maker needs the sum of all the finished codes. Writing out each code in full and adding them all up repeats the same leading digits many times. Is there a shorter way?
