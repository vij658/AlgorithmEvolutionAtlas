// V1 · 2026-12-23 15:34 CST
package atlas;

/** A student learns the whole softened distribution of a teacher, not only its top choice. */
public class Distillation {
    /** Softmax of the scores divided by t. */
    public static double[] soften(double[] score, double t) {
        double[] p = new double[score.length];
        for (int i = 0; i < p.length; i++) {
            p[i] = score[i] / t;
        }
        OutputHead.softmax(p);
        return p;
    }

    /**
     * Returns t * t * KL(teacher || student), both at temperature t, and fills gradient with its
     * derivative by the student scores, t * (q - p).
     */
    public static double distillation(double[] teacher, double[] student, double t, double[] gradient) {
        double[] p = soften(teacher, t);
        double[] q = soften(student, t);
        double kl = 0;
        for (int i = 0; i < p.length; i++) {
            if (p[i] > 0) {
                kl += p[i] * Math.log(p[i] / q[i]);
            }
            gradient[i] = t * (q[i] - p[i]);
        }
        return t * t * kl;
    }

    /** Trains student scores toward one teacher row and returns them. */
    public static double[] train(double[] teacher, double[] start, double t, int steps, double rate) {
        TrainingStep.Objective objective = (s, gradient) -> distillation(teacher, s, t, gradient);
        return SupervisedTuning.supervisedTuning(start, objective, steps, rate);
    }
}
