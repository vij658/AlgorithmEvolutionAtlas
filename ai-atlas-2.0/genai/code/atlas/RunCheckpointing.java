// V1 · 2026-12-23 15:34 CST
package atlas;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Everything the next step depends on: weights, optimiser averages and count, data position, seed. */
public class RunCheckpointing {
    public static class Run {
        public double[] weights;
        public TrainingStep.State state;
        public int epoch;
        public int position;
        public long seed;
    }

    public static byte[] runCheckpointing(Run run) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeInt(run.weights.length);
            for (double[] array : new double[][] {run.weights, run.state.m, run.state.v}) {
                for (double value : array) {
                    out.writeDouble(value);
                }
            }
            out.writeInt(run.state.steps);
            out.writeInt(run.epoch);
            out.writeInt(run.position);
            out.writeLong(run.seed);
            out.flush();
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Run restore(byte[] saved) {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(saved));
            int size = in.readInt();
            Run run = new Run();
            run.weights = new double[size];
            run.state = new TrainingStep.State(size);
            for (double[] array : new double[][] {run.weights, run.state.m, run.state.v}) {
                for (int i = 0; i < size; i++) {
                    array[i] = in.readDouble();
                }
            }
            run.state.steps = in.readInt();
            run.epoch = in.readInt();
            run.position = in.readInt();
            run.seed = in.readLong();
            return run;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The first-order best time between saves: save cost c, mean time between failures m. */
    public static double interval(double c, double m) {
        return Math.sqrt(2 * c * m);
    }
}
