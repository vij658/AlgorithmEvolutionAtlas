// V1 · 2026-12-23 15:43 CST
package atlas;

/** Maximise expected reward minus beta times the KL distance from the starting model. */
public class ReferencePenalty {
    /** KL(p || q) in nats; infinite if p puts weight where q has none. */
    public static double kl(double[] p, double[] q) {
        double sum = 0;
        for (int a = 0; a < p.length; a++) {
            if (p[a] > 0) {
                sum += p[a] * Math.log(p[a] / q[a]);
            }
        }
        return sum;
    }

    /** reward[a] - beta ln(p[a] / start[a]): its mean under p is expected reward minus beta KL. */
    public static double[] referencePenalty(double[] reward, double[] p, double[] start, double beta) {
        double[] out = new double[p.length];
        for (int a = 0; a < p.length; a++) {
            out[a] = reward[a] - beta * Math.log(p[a] / start[a]);
        }
        return out;
    }

    public static double objective(double[] p, double[] start, double[] reward, double beta) {
        return AnswerReinforcement.expected(p, reward) - beta * kl(p, start);
    }

    /** The best distribution in closed form: start[a] exp(reward[a] / beta), normalised. */
    public static double[] best(double[] start, double[] reward, double beta) {
        double[] score = new double[start.length];
        for (int a = 0; a < start.length; a++) {
            score[a] = Math.log(start[a]) + reward[a] / beta;
        }
        return AnswerReinforcement.policy(score);
    }

    /** Exact gradient ascent on the penalised objective, starting at the starting model. */
    public static double[] train(double[] start, double[] reward, double beta, int steps, double rate) {
        double[] theta = new double[start.length];
        for (int a = 0; a < start.length; a++) {
            theta[a] = Math.log(start[a]);
        }
        for (int s = 0; s < steps; s++) {
            double[] adjusted = referencePenalty(reward, AnswerReinforcement.policy(theta), start, beta);
            double[] g = AnswerReinforcement.exactGradient(theta, adjusted);
            for (int a = 0; a < theta.length; a++) {
                theta[a] += rate * g[a];
            }
        }
        return AnswerReinforcement.policy(theta);
    }
}
