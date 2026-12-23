// V1 · 2026-12-23 14:20 CST
import atlas.TruthTables;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

/*
 * Referee for A-truth-tables (exhaustive). Formulas are trees of variables, NOT, AND, OR and IMPLIES built
 * here; atlas.TruthTables only sees them as predicates. Booleans only, so every comparison is exact.
 * Checked:
 *  1. Named laws: modus ponens {p, p -> q} entails q; modus tollens {p -> q, not q} entails not p;
 *     {p or q, not p} entails q; {p -> q, q -> r} entails p -> r.
 *  2. Named fallacies are caught with a counterexample: {p -> q, q} does not entail p; {p -> q, not p} does
 *     not entail not q; and the counterexample really makes the premises true and the conclusion false.
 *  3. Second model, the deduction theorem: for 3000 seeded random formula pairs on 3 or 4 variables,
 *     {A} entails B exactly when A -> B is true on every row of its truth table.
 *  4. The truth of a formula depends only on its variables: two evaluations of each random formula, one
 *     through the tree and one through the table, agree on every row.
 *  5. Counting: formulas of depth up to 3 on 2 variables reach all 2^(2^2) = 16 truth tables.
 *  6. Broken variant: a checker that only tries the all-true assignment wrongly accepts {p -> q, q} entails p
 *     (the check can fail).
 */
public class AxTruthTables {
    static int checks = 0;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-truth-tables " + what);
            System.exit(1);
        }
    }

    interface F { boolean v(boolean[] a); }

    static F var(int i) { return a -> a[i]; }
    static F not(F x) { return a -> !x.v(a); }
    static F and(F x, F y) { return a -> x.v(a) && y.v(a); }
    static F or(F x, F y) { return a -> x.v(a) || y.v(a); }
    static F imp(F x, F y) { return a -> !x.v(a) || y.v(a); }
    static Predicate<boolean[]> p(F f) { return f::v; }

    static F random(Random r, int n, int depth) {
        if (depth == 0 || r.nextInt(4) == 0) return var(r.nextInt(n));
        switch (r.nextInt(4)) {
            case 0: return not(random(r, n, depth - 1));
            case 1: return and(random(r, n, depth - 1), random(r, n, depth - 1));
            case 2: return or(random(r, n, depth - 1), random(r, n, depth - 1));
            default: return imp(random(r, n, depth - 1), random(r, n, depth - 1));
        }
    }

    static void all(F[] base, int depth, List<F> out) {
        if (depth == 0) { for (F b : base) out.add(b); return; }
        List<F> smaller = new ArrayList<>();
        all(base, depth - 1, smaller);
        out.addAll(smaller);
        for (F x : smaller) {
            out.add(not(x));
            for (F y : smaller) { out.add(and(x, y)); out.add(or(x, y)); }
        }
    }

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("show");
        F P = var(0), Q = var(1), R = var(2);
        ok(TruthTables.entails(2, List.of(p(P), p(imp(P, Q))), p(Q)), "modus ponens");
        ok(TruthTables.entails(2, List.of(p(imp(P, Q)), p(not(Q))), p(not(P))), "modus tollens");
        ok(TruthTables.entails(2, List.of(p(or(P, Q)), p(not(P))), p(Q)), "disjunctive syllogism");
        ok(TruthTables.entails(3, List.of(p(imp(P, Q)), p(imp(Q, R))), p(imp(P, R))), "chain");
        int ce1 = TruthTables.counterexample(2, List.of(p(imp(P, Q)), p(Q)), p(P));
        ok(ce1 >= 0, "affirming the consequent was accepted");
        boolean[] a1 = TruthTables.assignment(2, ce1);
        ok(imp(P, Q).v(a1) && Q.v(a1) && !P.v(a1), "the counterexample does not refute it");
        int ce2 = TruthTables.counterexample(2, List.of(p(imp(P, Q)), p(not(P))), p(not(Q)));
        ok(ce2 >= 0, "denying the antecedent was accepted");
        Random r = new Random(12345L);
        int entailed = 0;
        for (int i = 0; i < 3000; i++) {
            int n = 3 + r.nextInt(2);
            F A = random(r, n, 4), B = random(r, n, 4);
            boolean byDef = TruthTables.entails(n, List.of(p(A)), p(B));
            boolean[] t = TruthTables.truthTables(n, p(imp(A, B)));
            boolean taut = true;
            for (boolean x : t) taut &= x;
            ok(byDef == taut, "the deduction theorem failed on a random pair");
            if (byDef) entailed++;
            boolean[] ta = TruthTables.truthTables(n, p(A));
            for (int k = 0; k < ta.length; k++) ok(ta[k] == A.v(TruthTables.assignment(n, k)), "table and tree disagree");
        }
        List<F> forms = new ArrayList<>();
        all(new F[] { P, Q }, 3, forms);
        Set<String> tables = new HashSet<>();
        for (F f : forms) tables.add(java.util.Arrays.toString(TruthTables.truthTables(2, p(f))));
        ok(tables.size() == 16, "reached " + tables.size() + " truth tables, not 16");
        boolean[] allTrue = { true, true };
        boolean naive = !(imp(P, Q).v(allTrue) && Q.v(allTrue)) || P.v(allTrue);
        ok(naive, "the one-row checker did not accept the fallacy, so it is not a broken variant");
        System.out.println("OK A-truth-tables checks=" + checks);
        if (show) {
            System.out.println("affirming the consequent: counterexample row " + java.util.Arrays.toString(a1));
            System.out.println("denying the antecedent: counterexample row " + java.util.Arrays.toString(TruthTables.assignment(2, ce2)));
            System.out.println("random pairs where A entails B: " + entailed + " of 3000");
            System.out.println("formulas of depth up to 3 listed: " + forms.size() + ", distinct truth tables: " + tables.size());
        }
    }
}
