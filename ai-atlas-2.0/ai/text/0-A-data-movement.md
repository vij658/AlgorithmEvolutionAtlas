<!-- V1 · 2026-12-23 14:15 CST -->
# A-data-movement · Moving data costs time

Axiom · family machine · keep or derive: KEEP

## The statement

A computation does two kinds of work: arithmetic and moving bytes between memory and the processor. A machine can do at most F operations a second and move at most B bytes a second. So a computation of W operations that moves Q bytes cannot finish faster than either limit allows.

```
time ≥ W / F          (the arithmetic floor)
time ≥ Q / B          (the memory floor)
time ≥ max(W / F, Q / B)
intensity I = W / Q   operations per byte;   ridge = F / B
I < ridge  →  memory-bound: waiting for bytes, not for arithmetic
```

The real F and B of a machine are dated Facts; the law holds for any values.

## Why it needs nothing earlier

It is counting. In a time T the machine runs at most T·F operations and moves at most T·B bytes, so finishing W operations and Q bytes needs T·F ≥ W and T·B ≥ Q. No other idea of this book is used.

## The proof or the check

The counting above is the proof of the floor. The referee also shows the floor is reached when moving and computing overlap. Its model is a tiny machine that each tick moves up to B bytes and runs up to F operations, each operation needing its own bytes to have arrived. For every F, B and bytes per operation from 1 to 6 and every W from 1 to 40, the greedy machine finishes in exactly max(⌈W/F⌉, ⌈Q/B⌉) ticks, no random schedule finishes sooner, and loading everything first and computing after is always slower. The model that ignores memory is wrong in 6839 of those cases, so the check can fail.

Two kernels on a hypothetical machine of 8 operations and 16 bytes a tick (ridge 0.5 operations per byte), each double being 8 bytes:

- A dot product of two vectors of 1000 doubles: W = 2000, Q = 16000, intensity 0.125. Arithmetic needs 250 ticks, memory 1000. It is memory-bound: the floor is 1000 ticks, and a faster arithmetic unit would not help.
- A product of two 100 × 100 matrices: W = 2000000, Q = 240000 (read two matrices, write one), intensity about 8.33. Arithmetic needs 250000 ticks, memory 15000. It is compute-bound.

This is why later pages care about reusing data: matrix products do many operations per byte, vector operations do few.

## Story

[label: folklore] Engineers call this gap the memory wall: processors got faster more quickly than memory did, so more and more programs wait on bytes rather than on arithmetic. A plot of this page's law, a slope rising to a flat roof, is known as the roofline model.

## The code

```java
package atlas;

/** A-data-movement: time is at least the work over the arithmetic rate and at least the bytes over the bandwidth. */
public class DataMovement {

    /** The floor in ticks: work W at F operations a tick, Q bytes at B bytes a tick. */
    public static long dataMovement(long work, long bytes, long rate, long bandwidth) {
        return Math.max(ceilDiv(work, rate), ceilDiv(bytes, bandwidth));
    }

    /** Operations per byte moved: the arithmetic intensity of a computation. */
    public static double intensity(long work, long bytes) {
        return (double) work / bytes;
    }

    /** The intensity at which a machine stops waiting for memory: rate over bandwidth. */
    public static double ridge(long rate, long bandwidth) {
        return (double) rate / bandwidth;
    }

    /** true when memory, not arithmetic, sets the floor. */
    public static boolean memoryBound(long work, long bytes, long rate, long bandwidth) {
        return ceilDiv(bytes, bandwidth) > ceilDiv(work, rate);
    }

    static long ceilDiv(long a, long b) {
        return (a + b - 1) / b;
    }
}
```

## Referee

`AxDataMovement`: a tiny machine with integer limits on operations and bytes a tick. It checks that overlapped work finishes exactly at the floor, that 200 random schedules per case never beat it, that load-then-compute is slower, that ignoring memory is wrong for memory-bound kernels, and the two kernels above.
