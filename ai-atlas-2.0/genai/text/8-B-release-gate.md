<!-- V1 · 2026-12-23 15:56 CST -->
# B-release-gate · No release that scores worse

Layer 8 · level 16 · keep or derive: KEEP

## The pressure

A one-line prompt edit fixes the complaint of the day and breaks a case that worked for months. Nobody ran the old cases, so users find it.

## The block

**Picture.** A gate with a list. A change passes only after the old cases have been run again, and some cases may never fail.

**Rule.** Ship only if every must-pass case passes and `diff − z·se ≥ −margin`, with diff and se from the paired comparison of the new version against a fixed baseline on the same cases. Margin, z and the must-pass list are set before the run.

**Cost.** one run of the whole set per candidate.

**Breaks when.** the set no longer resembles real use; flips are very few, so se says little (no flips gives se = 0); or each release is compared with the one before, so small losses within the margin add up.

**Unlocks.** none yet. See also aws/B-safe-deploy.

## Logic, Fact and Story

**Logic** Requiring the low end of the interval, not the score itself, asks for evidence that nothing was lost, not merely no evidence of loss. With few cases the interval is wide and the gate blocks good changes too: that is the price of a small set. An average can rise while one important case breaks, which is why the must-pass list is checked first. After the gate, release to a small share of traffic and watch.

**Fact** F-S2-066: the ML Test Score rubric asks that a model be checked against the previous version and tried as a canary before serving, as of 2026-12-23.

**Story** [label: documented] Breck and others published that rubric of 28 tests in 2017 to make production readiness something a team could count [src: src-breck-2017].

## In numbers

At z = 1.96, 12 gained and 4 lost of 200 gives a low end of +0.001, so it ships at margin 0 (drill DR-L8a-014). 3 gained and 9 lost gives −0.064, blocked even at margin 0.02 (drill DR-L8a-015).

## In code

Uses: `PairedComparisonEval`

```java
package atlas;

/** Blocks a change unless the evidence says it is not worse by more than the margin. */
public class ReleaseGate {
    /** The pessimistic end of (new score - baseline score). */
    public static double lowerBound(boolean[] baseline, boolean[] fresh, double z) {
        return PairedComparisonEval.pairedComparisonEval(baseline, fresh)
                - z * PairedComparisonEval.error(baseline, fresh);
    }

    /** Ship only if every mustPass case passes and the lower bound reaches -margin. */
    public static boolean releaseGate(boolean[] baseline, boolean[] fresh, int[] mustPass, double z,
            double margin) {
        for (int i : mustPass) {
            if (!fresh[i]) {
                return false;
            }
        }
        return lowerBound(baseline, fresh, z) >= -margin;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: a step in AWS CodePipeline or AWS CodeBuild can run the gate and stop the release (see aws/B-safe-deploy).

## Referee

none: cited
