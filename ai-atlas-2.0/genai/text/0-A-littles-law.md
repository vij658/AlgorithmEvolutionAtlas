<!-- V1 · 2026-12-23 14:38 CST -->
# A-littles-law · Items in flight equal rate times stay

Axiom · family accounting · keep or derive: KEEP

## The statement

Take a system that does not grow without bound, where every item leaves and the long-run averages exist. Then

```
L = λ · W
```

L is the average number of items inside, λ the average number arriving per unit of time, and W the average time one item stays. W uses the same unit of time as λ.

## Why it needs nothing earlier

It counts the same total in two ways. Nothing is assumed about how items arrive, who is served first or how many servers there are.

## The proof or the check

Watch for a time T that starts and ends with the system empty, and let N items pass through. Add, over every moment, the number inside: that is L · T. Add instead each item's stay: that is N · W. Both are the total item-time, so L = (N / T) · W = λ · W.

At 5 arrivals a second, each staying 2 seconds, 10 are inside on average. If the stay doubles to 4 seconds, 20 are.

Over a window that cuts some stays short, the two totals differ by the cut part, which fades as T grows if the system settles. If 2 arrive each tick and only 1 can leave, the average inside grows with T and there is no L.

## Story

[label: folklore] John Little is remembered for publishing a general proof in 1961 of a rule that queue analysts were already using.

## The code

```java
package atlas;

public class LittlesLaw {
    /** Long-run average number inside, from the arrival rate and the average stay. */
    public static double littlesLaw(double arrivalRate, double meanStay) {
        if (arrivalRate < 0 || meanStay < 0) throw new IllegalArgumentException("need rate, stay >= 0");
        return arrivalRate * meanStay;
    }
}
```

## Referee

`AxLittlesLaw`: tries every short arrival schedule and sums the item-time both ways, in whole numbers. It also shows that a cut window differs and that an overloaded queue has no average.
