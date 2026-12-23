<!-- V1 · 2026-12-23 16:08 CST -->
# PR-P3-001 · Three ways to the same slopes

## The ask

A network takes two inputs, bends them through three tanh units and gives one output; the loss is the squared miss against a target. Find the slope of the loss in every one of its knobs in three ways: by backprop, by recording every sum and product on a tape, and by nudging each knob a little each way. Show the three agree. Then count what each way would cost on a network of 784 inputs, 128 hidden units and 10 outputs.

## The walk

- B-mlp gives the network: a linear layer, a tanh on each unit, a linear layer. Its `parameters` and `multiplyAdds` count knobs and forward work.
- B-backprop walks back once from the loss and hands each layer its slopes; its `byTape` method finds the same slopes from a tape.
- B-autodiff supplies the tape and `gap`, which nudges every input of a function and reports the worst difference from slopes you hand it.

## The answer

The small network has 2 · 3 + 3 + 3 · 1 + 1 = 13 knobs (DR-P3-001). The class below lays them out in one list, row by row, each row's shift after its weights, which is the order `byTape` returns. It prints two gaps. Backprop and the tape agree to the last bit or so of a double, because they do the same multiplications in a different order. Backprop and nudging agree to about the size of the nudging error, far smaller than any slope. Three methods built three ways give one answer: that is the check.

The cost is where they part. On 784, 128 and 10, one forward pass for one input is 784 · 128 + 128 · 10 = 101,632 multiply-adds (DR-P3-002). The backward pass is 784 · 128 + 2 · 128 · 10 = 102,912 (DR-P3-003): one product per weight to get its slope, plus one to pass the signal down through the top layer. So backprop costs about 2.01 forward passes (DR-P3-006).

Nudging needs two forward passes per knob, one up and one down: 203,540 passes (DR-P3-004). Counted in multiply-adds that is about 101,000 times the work of backprop (DR-P3-005). The tape gives backprop's answer for any program, not only for layered networks, at a cost of memory: every intermediate number is kept until the walk back.

Keep in memory: one forward and one backward pass give every slope; nudging is the referee, not the method.

```java
import atlas.*;

/** PR-P3-001: the same slopes by backprop, by the tape and by nudging. */
public class ThreeWaysToTheSlopes {
    static double[][][] w = {
        {{0.5, -0.4}, {0.3, 0.8}, {-0.6, 0.2}},
        {{0.7, -0.5, 0.4}}};
    static double[][] b = {{0.1, -0.2, 0.05}, {0.3}};
    static double[] x = {1.0, 2.0};
    static double[] t = {0.5};

    /** The loss as a function of all knobs laid out row by row,
     *  each row's shift after its weights (the tape's order). */
    static double loss(double[] k) {
        double[][][] wk = new double[2][][];
        double[][] bk = new double[2][];
        int n = 0;
        for (int l = 0; l < 2; l++) {
            wk[l] = new double[w[l].length][w[l][0].length];
            bk[l] = new double[w[l].length];
            for (int i = 0; i < w[l].length; i++) {
                for (int j = 0; j < w[l][i].length; j++) {
                    wk[l][i][j] = k[n++];
                }
                bk[l][i] = k[n++];
            }
        }
        double y = Mlp.mlp("tanh", wk, bk, x)[0];
        return (y - t[0]) * (y - t[0]);
    }

    public static void main(String[] args) {
        Backprop.Slopes s = Backprop.backprop("tanh", w, b, x, t);
        double[] flat = new double[13];
        double[] knobs = new double[13];
        int n = 0;
        for (int l = 0; l < 2; l++) {
            for (int i = 0; i < w[l].length; i++) {
                for (int j = 0; j < w[l][i].length; j++) {
                    knobs[n] = w[l][i][j];
                    flat[n++] = s.w[l][i][j];
                }
                knobs[n] = b[l][i];
                flat[n++] = s.b[l][i];
            }
        }
        double[] tape = Backprop.byTape(w, b, x, t);
        double worst = 0;
        for (int i = 0; i < 13; i++) {
            worst = Math.max(worst, Math.abs(tape[i] - flat[i]));
        }
        System.out.println("knobs " + Mlp.parameters(new long[] {2, 3, 1}));
        System.out.println("backprop vs tape, worst gap " + worst);
        System.out.println("backprop vs nudging, worst gap "
                + Autodiff.gap(ThreeWaysToTheSlopes::loss, knobs, flat));
        long[] big = {784, 128, 10};
        System.out.println("784-128-10: forward " + Mlp.multiplyAdds(big)
                + ", backward " + Backprop.backwardMultiplyAdds(big)
                + ", nudging passes " + 2 * Mlp.parameters(big));
    }
}
```

Uses: `Mlp`, `Backprop`, `Autodiff`.
