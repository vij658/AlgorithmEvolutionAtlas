// V1 · 2026-12-23 14:20 CST
package atlas;

import java.util.List;
import java.util.function.Predicate;

/** A-truth-tables: a formula's truth is fixed by its variables; entailment is checked on every assignment. */
public class TruthTables {

    /** Assignment number k of n variables: variable i is true when bit i of k is 1. */
    public static boolean[] assignment(int n, int k) {
        boolean[] a = new boolean[n];
        for (int i = 0; i < n; i++) {
            a[i] = ((k >>> i) & 1) == 1;
        }
        return a;
    }

    /** The truth table: the formula's value under each of the 2^n assignments, in order. */
    public static boolean[] truthTables(int n, Predicate<boolean[]> formula) {
        boolean[] t = new boolean[1 << n];
        for (int k = 0; k < t.length; k++) {
            t[k] = formula.test(assignment(n, k));
        }
        return t;
    }

    /**
     * The premises entail the conclusion when every assignment that makes all premises true makes the
     * conclusion true. Returns -1 if so, or the number of the first assignment that shows it is not.
     */
    public static int counterexample(int n, List<Predicate<boolean[]>> premises, Predicate<boolean[]> conclusion) {
        for (int k = 0; k < (1 << n); k++) {
            boolean[] a = assignment(n, k);
            boolean all = true;
            for (Predicate<boolean[]> p : premises) {
                all &= p.test(a);
            }
            if (all && !conclusion.test(a)) {
                return k;
            }
        }
        return -1;
    }

    public static boolean entails(int n, List<Predicate<boolean[]>> premises, Predicate<boolean[]> conclusion) {
        return counterexample(n, premises, conclusion) < 0;
    }
}
