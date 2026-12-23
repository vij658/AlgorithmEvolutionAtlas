// V1 · 2026-12-23 15:37 CST
package atlas;

/** A chain on states 0..k-1: t[i][j] is the chance of moving from i to j, and each row is a distribution. */
public class MarkovChain {
    /** The distribution one step later: q[j] = Σ_i p[i] · t[i][j], which is the transpose of t applied to p. */
    public static double[] step(double[] p, double[][] t) {
        int k = t.length;
        double[][] tt = new double[k][k];
        for (int i = 0; i < k; i++) {
            if (!ProbabilityRules.isDistribution(t[i])) {
                throw new IllegalArgumentException("row " + i + " is not a distribution");
            }
            for (int j = 0; j < k; j++) tt[j][i] = t[i][j];
        }
        return MatrixAsMap.matrixAsMap(tt, p);
    }

    /** The distribution after n steps from p: only the present state decides the next one. */
    public static double[] markovChain(double[] p, double[][] t, int n) {
        double[] q = p.clone();
        for (int s = 0; s < n; s++) q = step(q, t);
        return q;
    }

    /** The long run: step from the uniform start until no entry moves by more than tol (at most maxSteps). */
    public static double[] stationary(double[][] t, double tol, int maxSteps) {
        double[] q = new double[t.length];
        java.util.Arrays.fill(q, 1.0 / t.length);
        for (int s = 0; s < maxSteps; s++) {
            double[] r = step(q, t);
            double gap = 0;
            for (int i = 0; i < q.length; i++) gap = Math.max(gap, Math.abs(r[i] - q[i]));
            q = r;
            if (gap <= tol) return q;
        }
        throw new IllegalStateException("did not settle in " + maxSteps + " steps");
    }
}
