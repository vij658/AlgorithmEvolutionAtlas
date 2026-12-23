// V1 · 2026-12-23 14:38 CST
package atlas;

import java.util.function.DoubleUnaryOperator;

public class OrderOnly {
    /** p[i][j] = chance that answer i beats answer j, when it depends only on score[i] - score[j]. */
    public static double[][] orderOnly(double[] score, DoubleUnaryOperator link) {
        double[][] p = new double[score.length][score.length];
        for (int i = 0; i < score.length; i++) {
            for (int j = 0; j < score.length; j++) {
                p[i][j] = link.applyAsDouble(score[i] - score[j]);
            }
        }
        return p;
    }
}
