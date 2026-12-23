<!-- V1 · 2026-12-23 14:37 CST -->
# A-traffic-floor · Work and traffic each set a floor

Axiom · family accounting · keep or derive: KEEP

## The statement

A step does W operations and must read Q bytes from memory. The machine does at most R operations per second and reads at most B bytes per second. Then

```
time >= max( W / R , Q / B )
```

If Q / B is the larger, memory limits the step. If W / R is the larger, arithmetic does.

## Why it needs nothing earlier

It rests only on the meaning of a top rate: in t seconds at most R · t operations and B · t bytes get done.

## The proof or the check

All W operations must happen, so R · t >= W. All Q bytes must arrive, so B · t >= Q. Both hold at once, so t is at least the larger ratio. The times are not added, because reading and computing may overlap. A machine that reads everything first and then computes takes the sum, which is at most twice the floor.

Take 2000 operations and 8000 bytes, at 100 operations and 200 bytes per tick. The floors are 20 and 40 ticks: memory limits. Doubling the arithmetic rate leaves 40. Doubling the bandwidth gives 20.

The floor is not a promise: waiting, small pieces of work or a lower real rate make a step slower. Data already sitting next to the arithmetic unit is not part of Q.

## Story

[label: folklore] Performance engineers draw these two limits as a sloped line meeting a flat one and call the picture a roofline.

## The code

```java
package atlas;

public class TrafficFloor {
    /** Least seconds for a step of w operations that must read q bytes. */
    public static double trafficFloor(double w, double q, double arithmeticRate, double bandwidth) {
        if (w < 0 || q < 0 || arithmeticRate <= 0 || bandwidth <= 0) throw new IllegalArgumentException("bad input");
        return Math.max(w / arithmeticRate, q / bandwidth);
    }

    /** Which floor is higher: "memory", "arithmetic" or "both". */
    public static String limit(double w, double q, double arithmeticRate, double bandwidth) {
        int c = Double.compare(q / bandwidth, w / arithmeticRate);
        return c > 0 ? "memory" : c < 0 ? "arithmetic" : "both";
    }
}
```

## Referee

`AxTrafficFloor`: runs a tick-by-tick machine with both limits. No schedule beats the floor, the greedy one comes within a tick of it, and the rule that adds the two times is beaten.
