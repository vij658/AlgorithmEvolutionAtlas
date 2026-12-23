<!-- V1 · 2026-12-23 14:39 CST -->
# A-unit-cost · Cost of one unit

Axiom · family accounting · keep or derive: KEEP

## The statement

A resource costs c for every second it is held and finishes r units per second on average, idle seconds counted. Then

```
cost per unit = c / r
```

c is in money (or any other budget) per second; r is above 0. A unit is whatever you count: a token, a request, a training step.

## Why it needs nothing earlier

It is one division of what was paid by what was got. It assumes only that c is paid whether or not work is being done.

## The proof or the check

Over T seconds the bill is c · T and the units are r · T. The ratio is c / r. If the resource is busy only a fraction u of the time and finishes k units per busy second, then r = u · k and each unit costs c / (u · k): idle time divides the units, not the bill.

At c = 6 per second and 3 units a second, a unit costs 2. Busy half the time at the same speed, r is 1.5 and a unit costs 4.

It breaks if idle time is not paid for, as with a charge per use, or if c changes with the load.

## Story

[label: unknown] No origin is traced here. Picture a hired taxi with the meter running while it waits at the kerb: the wait is on every trip's bill.

## The code

```java
package atlas;

public class UnitCost {
    /** Cost of one unit: cost per second over units finished per second, idle time included. */
    public static double unitCost(double costPerSecond, double unitsPerSecond) {
        if (costPerSecond < 0 || !(unitsPerSecond > 0)) throw new IllegalArgumentException("need c >= 0 and r > 0");
        return costPerSecond / unitsPerSecond;
    }
}
```

## Referee

`AxUnitCost`: bills a resource second by second with busy and idle seconds, and checks bill over units. A variant that bills only busy seconds disagrees whenever there is idle time.
