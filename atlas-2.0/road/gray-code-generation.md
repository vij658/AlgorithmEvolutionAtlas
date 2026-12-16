---
stop: gray-code-generation
title: Gray code generation
class: GrayCodeGeneration
builds_on: 
ideas: I-A0573
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The test rig in the electronics lab has 16 switches, and the quality check must try every one of their 65,536 settings on each new circuit board. Each switch flip costs a second of settling time before the reading can be trusted, and a reading taken while two switches are still moving may catch a setting that was never meant. The lab tests forty boards a week, so every flip saved counts many times over across a week's testing.


## In hand

Only the bits of a whole number: a setting of 16 switches is a number from 0 to 65,535, each bit one switch, and the exclusive or of two settings shows which switches differ.


## First try

Step through the settings in counting order, 0, 1, 2 and so on to 65,535, flipping whatever switches differ between one number and the next, and take a reading after each step settles.


## The wall

Counting order flips 131,054 switches in all over the whole test, about two per step, and going from 32,767 to 32,768 flips all 16 switches at once, so a reading during that step could catch any setting at all.


## The turn

Build the order by mirroring. The order for one switch is off, on. For each new switch, take the order so far, then the same list read backwards with the new switch turned on. Inside each half only one switch changes per step, and at the seam the two settings differ only in the new switch. The i-th setting of this list is simply i exclusive-ored with i shifted right by one. It flips exactly one switch per step: 65,535 flips, and one more brings it back to the start.


## The tool

```java
import java.util.Arrays;

public class GrayCodeGeneration {
    // How many switches differ between two settings: the 1 bits of their exclusive or, counted one by one.
    public static int flipsBetween(int a, int b) {
        int d = a ^ b, count = 0;
        while (d != 0) { count += d & 1; d >>>= 1; }
        return count;
    }

    // The first try: step through the settings in counting order, 0, 1, 2, and so on.
    public static int[] countingOrder(int switches) {
        int[] out = new int[1 << switches];
        for (int i = 0; i < out.length; i++) out[i] = i;
        return out;
    }

    // Total flips to walk a list of settings from first to last.
    public static long totalFlips(int[] order) {
        long f = 0;
        for (int i = 1; i < order.length; i++) f += flipsBetween(order[i - 1], order[i]);
        return f;
    }

    // The turn, by mirroring: the order for k switches is the order for k - 1 switches, then the same list read
    // backwards with the new switch turned on. The seam and the mirror each change one switch only.
    public static int[] mirrored(int switches) {
        int[] out = new int[1 << switches];
        int len = 1;
        for (int k = 0; k < switches; k++) {
            for (int i = 0; i < len; i++) out[len + i] = out[len - 1 - i] | (1 << k);
            len *= 2;
        }
        return out;
    }

    // The same list in one line per setting: the i-th setting is i with i shifted right by one, exclusive-ored in.
    public static int[] grayCode(int switches) {
        int[] out = new int[1 << switches];
        for (int i = 0; i < out.length; i++) out[i] = i ^ (i >> 1);
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 89.
        assert Arrays.equals(grayCode(2), new int[] {0, 1, 3, 2});
        assert Arrays.equals(grayCode(1), new int[] {0, 1});
        for (int n = 1; n <= 12; n++) {
            int[] g = grayCode(n);
            assert Arrays.equals(g, mirrored(n));
            boolean[] seen = new boolean[g.length];
            for (int i = 0; i < g.length; i++) {
                assert !seen[g[i]];
                seen[g[i]] = true;
                assert flipsBetween(g[i], g[(i + 1) % g.length]) == 1;   // and back round to the start
            }
        }
        long slow = totalFlips(countingOrder(16)), fast = totalFlips(grayCode(16));
        assert slow == 131_054 && fast == 65_535 && flipsBetween(32_767, 32_768) == 16;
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
| Switches that differ | new | `GrayCodeGeneration.flipsBetween` |
| First try: counting order | new | `GrayCodeGeneration.countingOrder` |
| Flips along a list | new | `GrayCodeGeneration.totalFlips` |
| The order by mirroring | new | `GrayCodeGeneration.mirrored` |
| One line per setting | new | `GrayCodeGeneration.grayCode` |


## What it costs

One shift and one exclusive or per setting, so time in step with the number of settings, and nothing to keep but the list itself.


## Where it came from

The reflected binary code was patented by Frank Gray of Bell Labs for pulse code communication [label: documented] [src: Gray, Pulse code communication, US patent 2,632,058, 1953].


## Unlocked

- LC 89 Gray Code · anchor


## The hook

The van's route is a chain of 10,000 stop cards, each naming the next. A road closure means stops 3,001 to 7,000 must be driven in reverse order, while the rest of the route stays as it is. Reversing the whole chain is a stop the reader knows. How can only the middle stretch be turned round?
