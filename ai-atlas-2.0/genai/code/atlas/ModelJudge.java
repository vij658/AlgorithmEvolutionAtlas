// V1 · 2026-12-23 15:54 CST
package atlas;

import java.util.List;
import java.util.function.Function;

/** A model reads a rubric, graded examples and an answer, and writes a verdict. */
public class ModelJudge {
    /**
     * examples are {answer, verdict} pairs; next gives the judge model's distribution after some ids;
     * the verdict is pass only if the first id it writes is passId. Temperature 0 makes it repeatable.
     */
    public static boolean modelJudge(List<int[]> merges, String rubric, String[][] examples, String answer,
            int max, Function<List<Integer>, double[]> next, int passId) {
        List<Integer> prompt = Prompting.prompt(merges, rubric, examples, answer, max);
        List<Integer> written = Prompting.prompting(merges, prompt, next, 0, () -> 0, 1);
        return written.size() == 1 && written.get(0) == passId;
    }

    /** May the judge be used? Its kappa with people, on cases kept out of the rubric, against a floor. */
    public static boolean trusted(int[] people, int[] judge, double floor) {
        return RaterAgreement.raterAgreement(people, judge, 2) >= floor;
    }

    /**
     * The true pass rate behind a judged one. sensitivity: share of good answers it passes;
     * specificity: share of bad answers it fails.
     */
    public static double corrected(double judged, double sensitivity, double specificity) {
        double slope = sensitivity + specificity - 1;
        if (slope <= 0) {
            throw new IllegalArgumentException("a judge no better than chance");
        }
        return (judged + specificity - 1) / slope;
    }

    /** New minus old judged score on the same cases. */
    public static double compare(boolean[] oldVerdicts, boolean[] newVerdicts) {
        return PairedComparisonEval.pairedComparisonEval(oldVerdicts, newVerdicts);
    }
}
