// V1 · 2026-12-23 15:40 CST
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Write every small step down, then walk the list backwards. */
public class Autodiff {
    /** The list of steps: each new number keeps the numbers it
     *  came from and its local slope to each of them. */
    public static class Tape {
        private final List<Double> values = new ArrayList<>();
        private final List<int[]> from = new ArrayList<>();
        private final List<double[]> slope = new ArrayList<>();

        /** A number with no inputs: a knob or a constant. */
        public int input(double v) {
            return push(v, new int[0], new double[0]);
        }

        public int add(int a, int b) {
            return push(value(a) + value(b),
                    new int[] {a, b}, new double[] {1, 1});
        }

        public int mul(int a, int b) {
            return push(value(a) * value(b), new int[] {a, b},
                    new double[] {value(b), value(a)});
        }

        public int tanh(int a) {
            double t = Math.tanh(value(a));
            return push(t, new int[] {a}, new double[] {1 - t * t});
        }

        public double value(int i) {
            return values.get(i);
        }

        public int size() {
            return values.size();
        }

        private int push(double v, int[] in, double[] s) {
            values.add(v);
            from.add(in);
            slope.add(s);
            return values.size() - 1;
        }
    }

    /** Reverse mode: the slope of number `out` in every number
     *  on the tape, from one walk backwards. Each step passes
     *  its own slope times its local slope to its inputs. */
    public static double[] autodiff(Tape t, int out) {
        double[] g = new double[t.size()];
        g[out] = 1;
        for (int i = out; i >= 0; i--) {
            int[] in = t.from.get(i);
            double[] s = t.slope.get(i);
            for (int k = 0; k < in.length; k++) {
                g[in[k]] += g[i] * s[k];
            }
        }
        return g;
    }

    /** Forward mode for a chain of steps: the product of the
     *  steps' Jacobians, carried along with the values. */
    public static double[][] forward(
            ChainRule.Step[] steps, double[] x) {
        return ChainRule.chainRule(steps, x);
    }

    /** The worst gap between slopes from the tape and slopes
     *  measured by nudging the inputs. */
    public static double gap(ToDoubleFunction<double[]> f,
            double[] x, double[] slopes) {
        return FiniteDifferences.finiteDifferences(f, x, slopes);
    }
}
