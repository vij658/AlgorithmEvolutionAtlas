<!-- V1 · 2026-12-23 14:38 CST -->
# A-shared-fixed-cost · A fixed cost is shared by a batch

Axiom · family accounting · keep or derive: KEEP

## The statement

One pass costs F once, plus c for each of the b requests in it. Split evenly, each request pays

```
cost per request = F / b + c
```

F and c are in the same unit (seconds, bytes read, money) and neither is negative; b is at least 1. As b grows the share falls toward c and never goes below it.

## Why it needs nothing earlier

It is one addition and one division. It assumes only that F is paid once per pass, whatever b is, and that c is the same for every request.

## The proof or the check

The pass costs F + c · b. Divide by b: F / b + c. The first part shrinks toward 0 as b grows and is never negative, so the sum tends to c from above.

With F = 120 and c = 3: a batch of 1 pays 123 each, of 4 pays 33, of 40 pays 6, of 120 pays 4.

It breaks if a larger batch changes F or c, for example when a batch no longer fits in fast memory. It also counts no waiting: a request may wait for its batch to fill.

## Story

[label: unknown] The origin is not traced here. Picture one bus and one driver: the trip is paid once, and each extra rider splits it further.

## The code

```java
package atlas;

public class SharedFixedCost {
    /** What each of b requests pays when one pass costs f once plus c per request. */
    public static double sharedFixedCost(double f, double c, long b) {
        if (f < 0 || c < 0 || b < 1) throw new IllegalArgumentException("need f, c >= 0 and b >= 1");
        return f / b + c;
    }
}
```

## Referee

`AxSharedFixedCost`: bills passes in whole numbers for many F, c and b, and checks the share, its fall and its floor at c. A variant that also divides c drops below the floor.
