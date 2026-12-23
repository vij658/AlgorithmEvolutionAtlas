<!-- V2 · 2026-12-23 15:51 CST -->
# B-continuous-batching · Joining and leaving at every step

Layer 5 · level 13 · keep or derive: KEEP

## The pressure

In the fixed batch, eight answers took 240 steps and used under four slot-steps in ten. Finished requests held their places while one long answer ran, and new requests waited outside.

## The block

**Picture.** A ride with b seats that never stops. After every turn of the wheel, whoever is done steps off and the next in line sits down.

**Rule.** `after every step: remove requests that finished; while a slot is free and the queue is not empty, admit the next`. With first come, first served, request i starts in the slot that frees first, and `finish_i = that time + m_i` steps.

**Cost.** one scheduling decision per step; O(b) per admission in the class below. The memory of b caches stays occupied.

**Breaks when.** the step cannot mix requests at different positions, or admitting a long prompt makes the others wait for its prefill. The second is visible as a jump in the time between tokens.

**Unlocks.** B-serving-admission, B-token-latency, B-cache-aware-routing, B-split-prefill-serving.

## Logic, Fact and Story

**Logic** Each request has its own cache and its own position, so nothing forces two requests in one pass to have started together. The loop over tokens can therefore be the unit of scheduling instead of the whole request. A slot is idle only when nothing is waiting. The class counts answer tokens only and leaves prefill out.

**Fact** F-S1-053: the Orca paper scheduled one model iteration at a time, so finished requests leave and new ones join, as of 2026-12-23.

**Story** [label: documented] The authors of Orca made the single model step, not the whole request, the unit the server schedules [src: src-yu-2022].

## In numbers

The same eight answers with four slots finish in 200 steps (drill DR-L5b-003), against 240. The useful share rises from 0.390625 to 375/800 = 0.46875 (drill DR-L5b-004). The long answer of 200 now sets the total alone: with more waiting work its three neighbour slots would not sit empty.

## In code

Uses: none

```java
package atlas;

import java.util.Arrays;

/** After every model step, finished requests leave and waiting ones take their slots. */
public class ContinuousBatching {
    /** Step at which each request writes its last token; b slots, first come first served. */
    public static long[] continuousBatching(int[] lengths, int b) {
        long[] finish = new long[lengths.length];
        long[] slotFree = new long[b];
        for (int i = 0; i < lengths.length; i++) {
            int first = 0;
            for (int s = 1; s < b; s++) {
                if (slotFree[s] < slotFree[first]) {
                    first = s;
                }
            }
            slotFree[first] += lengths[i];
            finish[i] = slotFree[first];
        }
        return finish;
    }

    /** Steps until the last request is done. */
    public static long steps(int[] lengths, int b) {
        return Arrays.stream(continuousBatching(lengths, b)).max().orElse(0);
    }

    /** Share of slot-steps that wrote a wanted token. */
    public static double usefulShare(int[] lengths, int b) {
        return (double) Arrays.stream(lengths).asLongStream().sum() / (steps(lengths, b) * b);
    }
}
```

## On the shelf

No NumPy or PyTorch name. Serving engines call it continuous or in-flight batching. On AWS: model serving containers on SageMaker or EC2.

## Referee

`BkContinuousBatching`: a clock that ticks one step at a time and refills free slots in arrival order, over every small list of answers; never slower than a fixed batch nor faster than the longest answer or the tokens over b; the page numbers 200 and 0.46875. Prefill stalls are not modelled.
