// V1 · 2026-12-23 15:43 CST
package atlas;

/** A reward that a program computes: 1 if the marked result equals the expected one, else 0. */
public class CheckableReward {
    public static double checkableReward(String answer, String expected) {
        return expected.equals(WorkedSteps.result(answer)) ? 1 : 0;
    }

    public static double[] rewards(String[] answers, String expected) {
        double[] r = new double[answers.length];
        for (int a = 0; a < answers.length; a++) {
            r[a] = checkableReward(answers[a], expected);
        }
        return r;
    }

    /** Draws, checks and reinforces; theta has one score per candidate answer. */
    public static double[] train(double[] theta, String[] answers, String expected, double[][] u, double rate) {
        return AnswerReinforcement.answerReinforcement(theta, rewards(answers, expected), u, rate);
    }
}
