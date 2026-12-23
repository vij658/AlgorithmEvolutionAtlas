// V1 · 2026-12-23 15:34 CST
package atlas;

/** Keep only the input of every k-th layer; rebuild one segment at a time on the way back. */
public class ActivationRecomputation {
    public interface Layer {
        double[] forward(double[] x);

        /** The gradient at the input, from the input and the gradient at the output. */
        double[] backward(double[] x, double[] outputGradient);
    }

    public static class Result {
        public double[] inputGradient;
        public int peakStored;
        public long forwards;
    }

    public static Result activationRecomputation(Layer[] layers, double[] x, double[] outputGradient, int segment) {
        if (segment < 1) {
            throw new IllegalArgumentException("need segment >= 1");
        }
        Result r = new Result();
        java.util.List<double[]> kept = new java.util.ArrayList<>();
        double[] value = x;
        for (int i = 0; i < layers.length; i++) {
            if (i % segment == 0) {
                kept.add(value);
            }
            value = layers[i].forward(value);
            r.forwards++;
        }
        double[] gradient = outputGradient;
        for (int s = kept.size() - 1; s >= 0; s--) {
            int from = s * segment;
            double[][] inputs = new double[Math.min(segment, layers.length - from)][];
            inputs[0] = kept.get(s);
            for (int i = 1; i < inputs.length; i++) {
                inputs[i] = layers[from + i - 1].forward(inputs[i - 1]);
                r.forwards++;
            }
            r.peakStored = Math.max(r.peakStored, s + inputs.length);
            for (int i = inputs.length - 1; i >= 0; i--) {
                gradient = layers[from + i].backward(inputs[i], gradient);
            }
        }
        r.inputGradient = gradient;
        return r;
    }

    /** Peak activation bytes of the decoder: all segment inputs plus everything inside one segment. */
    public static long peakBytes(long n, long d, long heads, long layers, long dff, int bits, long segment) {
        long kept = (layers + segment - 1) / segment * n * d;
        long inside = TrainingMemory.activationNumbers(n, d, heads, Math.min(segment, layers), dff);
        return TrainingMemory.trainingMemory(0, kept + inside, bits, bits);
    }
}
