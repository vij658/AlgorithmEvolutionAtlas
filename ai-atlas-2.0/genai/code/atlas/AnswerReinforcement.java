// V1 · 2026-12-23 15:43 CST
package atlas;

/** The model as one score per whole answer: draw answers, score them, raise what scored well. */
public class AnswerReinforcement {
    public static double[] policy(double[] theta) {
        double[] p = theta.clone();
        OutputHead.softmax(p);
        return p;
    }

    public static double expected(double[] p, double[] reward) {
        double sum = 0;
        for (int a = 0; a < p.length; a++) {
            sum += p[a] * reward[a];
        }
        return sum;
    }

    /** The exact gradient of the expected reward in theta: p[a] (reward[a] - expected). */
    public static double[] exactGradient(double[] theta, double[] reward) {
        double[] p = policy(theta);
        double mean = expected(p, reward);
        double[] g = new double[p.length];
        for (int a = 0; a < p.length; a++) {
            g[a] = p[a] * (reward[a] - mean);
        }
        return g;
    }

    /** The estimate from samples alone: the mean of reward(drawn) (1 at drawn - p). One u per sample. */
    public static double[] sampledGradient(double[] theta, double[] reward, double[] u) {
        double[] p = policy(theta);
        double[] g = new double[p.length];
        for (double one : u) {
            int drawn = TemperatureSampling.temperatureSampling(p, 1, one);
            for (int a = 0; a < p.length; a++) {
                g[a] += reward[drawn] * ((a == drawn ? 1 : 0) - p[a]) / u.length;
            }
        }
        return g;
    }

    /** One step uphill per row of u; theta is left unchanged and the new scores are returned. */
    public static double[] answerReinforcement(double[] theta, double[] reward, double[][] u, double rate) {
        double[] now = theta.clone();
        for (double[] batch : u) {
            double[] g = sampledGradient(now, reward, batch);
            for (int a = 0; a < now.length; a++) {
                now[a] += rate * g[a];
            }
        }
        return now;
    }
}
