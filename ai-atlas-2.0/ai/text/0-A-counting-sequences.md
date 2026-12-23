<!-- V1 · 2026-12-23 14:18 CST -->
# A-counting-sequences · Choices multiply

Axiom · family machine · keep or derive: KEEP

## The statement

If each of d steps offers b choices, the number of different ways through is b multiplied by itself d times. In particular n yes-or-no variables can be set in 2^n ways. Each added step multiplies the count; it does not add to it.

```
sequences(b, d) = b^d          sequences(b, d + 1) = b · sequences(b, d)
settings of n yes-or-no variables = 2^n
```

So trying every case works for small problems and fails soon after. Search, planning, logic and learning all start from this wall.

## Why it needs nothing earlier

It is the counting rule for independent choices: every sequence of length d is one sequence of length d − 1 followed by one of b choices, and different pairs give different sequences.

## The proof or the check

The rule above, applied d times, is the proof. The referee builds every sequence explicitly and counts them: for b from 1 to 5 and d from 0 to 7 the lists hold exactly b^d sequences, with no repeats; for n from 0 to 16 two separate ways of listing yes-or-no settings both give 2^n. The additive guess b · d is wrong in 34 of those 40 cases, so the comparison can fail.

How fast the wall comes, at a hypothetical one billion tries a second:

| cases | count | time to try all |
|---|---|---|
| 2^20 | 1048576 | about a thousandth of a second |
| 2^40 | 1099511627776 | about 1100 seconds, some 18 minutes |
| 4^30 | 1152921504606846976 | about 36.5 years |
| 2^64 | 18446744073709551616 | about 584.5 years |
| 10^20 | 100000000000000000000 | about 3169 years |

Twenty more yes-or-no variables turn a thousandth of a second into about eighteen minutes; twenty-four more turn those minutes into centuries.

## Story

[label: folklore] An old tale tells of a ruler who offered a reward for the game of chess, and the inventor asked for one grain of wheat on the first square, two on the second, four on the third, doubling to the last of the 64. The last square alone needs 2^63 grains, and no granary on earth could pay.

## The code

```java
package atlas;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/** A-counting-sequences: b choices at each of d steps make b^d sequences; n yes-or-no variables make 2^n settings. */
public class CountingSequences {

    /** b^d, exactly, however large. */
    public static BigInteger countingSequences(int b, int d) {
        return BigInteger.valueOf(b).pow(d);
    }

    /** Every sequence of d choices from 0..b-1, built one step at a time. */
    public static List<int[]> enumerate(int b, int d) {
        List<int[]> out = new ArrayList<>();
        extend(new int[d], 0, b, out);
        return out;
    }

    private static void extend(int[] seq, int step, int b, List<int[]> out) {
        if (step == seq.length) {
            out.add(seq.clone());
            return;
        }
        for (int c = 0; c < b; c++) {
            seq[step] = c;
            extend(seq, step + 1, b, out);
        }
    }

    /** Seconds to try every one of count cases at a given number of tries a second. */
    public static double secondsToTryAll(BigInteger count, double triesPerSecond) {
        return count.doubleValue() / triesPerSecond;
    }
}
```

## Referee

`AxCountingSequences`: enumerates every sequence for small b and d and every yes-or-no setting for n up to 16, compares the counts with b^d and 2^n exactly, checks the step rule up to d = 31, and shows the additive guess fails.
