// V1 · 2026-12-23 15:54 CST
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
