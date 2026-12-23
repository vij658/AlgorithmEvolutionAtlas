<!-- V1 · 2026-12-23 16:33 CST -->
# PR-P8-006 · Ship it or hold it

## The ask

The current release passes 150 of 200 fixed cases. Two changes are tried against the same cases. The first gains 12 cases and loses 4. The second gains 3 and loses 9. Two of the cases are marked must pass, because a failure there would harm someone. The gate ships a change only if both must-pass cases pass and the pessimistic end of the gain, at z = 1.96, is no worse than minus two points. What does it decide for each change, and for the good change if it broke one must-pass case?

## The walk

B-paired-comparison-eval gives the gain on the same cases and its standard error from the per-case differences. B-release-gate subtracts z standard errors from the gain to get the low end, compares it with the margin, and refuses any change that fails a must-pass case, whatever its average.

## The answer

```java
import atlas.*;

public class ShipOrHold {
    public static void main(String[] args) {
        int n = 200;
        boolean[] base = new boolean[n];
        boolean[] good = new boolean[n];
        boolean[] bad = new boolean[n];
        for (int i = 0; i < n; i++) {
            base[i] = i < 150;
            good[i] = (i < 150 && i >= 4) || (i >= 150 && i < 162);
            bad[i] = (i < 150 && i >= 9) || (i >= 150 && i < 153);
        }
        int[] mustPass = {10, 20};
        System.out.printf("good change: gain %.3f, low end %.5f, ships %b%n",
            PairedComparisonEval.pairedComparisonEval(base, good), ReleaseGate.lowerBound(base, good, 1.96),
            ReleaseGate.releaseGate(base, good, mustPass, 1.96, 0.02));
        System.out.printf("bad change: gain %.3f, low end %.5f, ships %b%n",
            PairedComparisonEval.pairedComparisonEval(base, bad), ReleaseGate.lowerBound(base, bad, 1.96),
            ReleaseGate.releaseGate(base, bad, mustPass, 1.96, 0.02));
        boolean[] brokeOne = good.clone();
        brokeOne[20] = false;
        System.out.println("good change that fails a must-pass case ships "
            + ReleaseGate.releaseGate(base, brokeOne, mustPass, 1.96, 0.02));
    }
}
```

The first change gains 0.04, and its low end is 0.00110 (drill DR-L8a-014), above minus two points, so the program prints that it ships. Its standard error comes from the 16 cases that changed, as in drill DR-L8a-008.

The second change loses 0.03. Its standard error is 0.0172 (drill DR-P8-014), so its low end is −0.06378 (drill DR-L8a-015), well below the margin: held.

The third line prints false. The good change with one must-pass case broken is refused even though its average is almost as good, because no average buys back a case that must never fail.

The margin is a choice the team makes before seeing results. Set it after a run and it bends to fit the change that was hoped for. On a set this small the gate can only refuse clear losses; to tell a loss of one point from no loss, the set must grow.
