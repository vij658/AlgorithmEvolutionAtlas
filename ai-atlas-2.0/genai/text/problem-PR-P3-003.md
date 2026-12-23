<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-003 · Will the run start

## The ask

Vocabulary 32000, width 512, 8 blocks, 8 heads, hidden width 2048. A step takes 32 sequences of 1024 tokens at 32 bits. The device has 4500000000 bytes, an assumed figure. Does the step fit, and if not, what makes it fit?

## The walk

B-parameter-count gives the weights. B-training-memory adds weights, gradients, two averages and the saved activations. B-activation-recomputation keeps the input of every second block and rebuilds the rest. B-sharded-optimiser-state splits the four state arrays over eight workers.

## The answer

```java
import atlas.*;

public class WillItFit {
    public static void main(String[] args) {
        long n = 1024, d = 512, heads = 8, layers = 8, dff = 2048, batch = 32;
        long p = ParameterCount.parameterCount(32000, d, layers, dff);
        long acts = batch * TrainingMemory.activationNumbers(n, d, heads, layers, dff);
        System.out.println(p);
        System.out.println(TrainingMemory.trainingMemory(p, acts, 32, 32));
        long again = batch * ActivationRecomputation.peakBytes(n, d, heads, layers, dff, 32, 2);
        long state = TrainingMemory.trainingMemory(p, 0, 32, 32);
        System.out.println(again);
        System.out.println(state + again);
        long share = ShardedOptimiserState.bytesPerWorker(p, 8, 32);
        System.out.println(share);
        System.out.println(share + again);
    }
}
```

The model has 41587712 weights (drill DR-P2-017). The batch saves 3758096384 activation numbers (drill DR-P3-008) and the full step takes 15697788928 bytes (drill DR-P3-009). It does not fit.

Recomputing with segments of two blocks cuts the activations to 4026531840 bytes (drill DR-P3-010). With one full copy of the state, 665403392 bytes (drill DR-P3-011), the total is 4691935232 (drill DR-P3-012). Still too much.

Splitting the state over 8 workers leaves 83175424 bytes on each (drill DR-L3b-006) and a total of 4109707264 (drill DR-P3-013). That figure leaves out what is gathered while in use. The largest array is the token table; gathering it brings the total to 4175243264 (drill DR-P3-014), still inside the limit.

The count stores every attention table. Buffers of a real library are not in it, so measure the peak before trusting the headroom.
