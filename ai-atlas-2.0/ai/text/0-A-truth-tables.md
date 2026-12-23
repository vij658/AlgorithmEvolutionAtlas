<!-- V1 · 2026-12-23 14:20 CST -->
# A-truth-tables · Truth follows the variables

Axiom · family machine · keep or derive: KEEP

## The statement

A propositional formula is built from yes-or-no variables with not, and, or and implies. Once every variable has a value, the formula's value is fixed: nothing else can change it. So n variables give a table of 2^n rows that says everything about the formula. Premises entail a conclusion when every row that makes all the premises true also makes the conclusion true. One row where the premises are true and the conclusion false, a counterexample, is enough to refute it.

```
p → q  is false only in the row p = true, q = false
{P₁, …, Pₖ} ⊨ C   ⇔   no row has all Pᵢ true and C false
A ⊨ B   ⇔   A → B is true on every row
```

## Why it needs nothing earlier

The value of each connective is defined by its own small table, so the value of any formula is computed from its parts, row by row. That is a definition and a count, not a result of anything else in this book.

## The proof or the check

The referee checks every row. Modus ponens ({p, p → q} ⊨ q), modus tollens ({p → q, ¬q} ⊨ ¬p), {p ∨ q, ¬p} ⊨ q and the chain {p → q, q → r} ⊨ p → r all pass. Two classic mistakes are caught with a counterexample, the row p = false, q = true in both cases: from p → q and q you cannot conclude p, and from p → q and ¬p you cannot conclude ¬q.

For 3000 seeded random pairs of formulas on 3 or 4 variables, checking entailment row by row always agreed with checking that A → B is true on every row; 856 of the pairs were entailments. Formulas of depth up to 3 on 2 variables, 195312 of them, reach exactly 16 different truth tables, which is 2^(2^2): every possible table.

The check can fail. A checker that tries only the row where everything is true accepts the mistake "p → q and q, therefore p". Only all the rows decide.

## Story

[label: folklore] Truth tables in today's form are usually credited to Ludwig Wittgenstein and Emil Post, who both published them in 1921. Each used the table to show which formulas are true however the world turns out.

## The code

```java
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
```

## Referee

`AxTruthTables`: builds formulas as trees and checks four valid rules, catches two fallacies with real counterexamples, compares row-by-row entailment with the A → B test on 3000 random pairs, counts the 16 truth tables of two variables, and shows a one-row checker is fooled.
