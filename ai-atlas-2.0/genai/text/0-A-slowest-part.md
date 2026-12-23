<!-- V1 · 2026-12-23 14:39 CST -->
# A-slowest-part · The part not split sets the limit

Axiom · family accounting · keep or derive: KEEP

## The statement

A fraction s of the work (measured as time on one worker) cannot be split, and while it runs the other workers wait. The rest splits freely. With p workers

```
speed-up <= 1 / ( s + (1 - s) / p )  <=  1 / s        (the last part when s > 0)
```

## Why it needs nothing earlier

It only adds two times. Speed-up means the time on one worker divided by the time on p, for the same work.

## The proof or the check

Call the one-worker time 1. The unsplit part still takes s. The rest takes at least (1 - s) / p. They do not overlap, so the total is at least their sum. Divide 1 by it. Since the sum is never below s, the speed-up never passes 1/s.

With s = 0.1: 9 workers give at most 5, 99 workers about 9.17, and no number of workers reaches 10.

The words "the others wait" matter. If the unsplit half runs on one worker while a second does the other half, two workers give a speed-up of 2, above the formula's 1.33. The limit 1/s still holds. The formula also assumes the same work: a larger job may have a smaller s.

## Story

[label: folklore] Gene Amdahl argued in 1967 that the ordered part of a job caps what more processors can give.

## The code

```java
package atlas;

public class SlowestPart {
    /** Best speed-up with p workers when a fraction s must run while the others wait. */
    public static double slowestPart(double s, long p) {
        if (!(s >= 0 && s <= 1) || p < 1) throw new IllegalArgumentException("need 0 <= s <= 1 and p >= 1");
        return 1 / (s + (1 - s) / p);
    }
}
```

## Referee

`AxSlowestPart`: schedules unit tasks on 1 to 12 workers and finds no run that beats the bound, then shows an overlapping schedule that does.
