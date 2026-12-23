<!-- V3 · 2026-12-23 15:53 CST -->
# B-training-stream · Shuffled streams of training data

Layer 3 · level 12 · keep or derive: DERIVE

## The pressure

The corpus is far larger than memory. Read in file order, a batch comes from one source, and each step chases that source and forgets the last.

## The block

**Picture.** Many boxes of cards. Shuffle the order of the boxes, tip a few onto the table at once, mix them, deal, then take the next few. Write down where you stopped. In the Rule, a shard is one box of windows, an epoch one pass over all the data, and a worker one of R readers.

**Rule.** order(seed, epoch) = for each group of `open` shards of the shuffled shard list, the group's windows shuffled together. Worker r of R takes items r, r+R, …; a resume needs only (seed, epoch, position).

**Cost.** memory for the open shards alone in a streaming build; this class holds all windows in lists to show the order, so it is a model of the order, not a loader.

**Breaks when.** the shard list, open, seed or number of workers changes between save and resume; or each worker shuffles with its own seed, so windows repeat or go missing.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** ai/B-minibatch-sgd assumes batch members drawn at random, and ai/A-large-numbers then makes the batch mean settle on the corpus mean with error like one over the root of the batch size. Two windows from one source are not independent, so the real error is larger. Mixing several shards is a compromise between random reading and memory, not a uniform shuffle of the corpus. Since the order is a pure function, a position stands for everything already seen.

**Fact** F-S1-025: Goyal and others advised one shuffle of the data per epoch cut into one part per worker, since workers shuffling on their own gave different results, as of 2026-12-23.

**Story** [label: documented] Goyal and others set this out for large-batch training in 2017 [src: src-goyal-2017].

## In numbers

If half the corpus is code, a batch of 64 independent windows has a code share whose standard error is √(0.5·0.5/64) = 0.0625 (drill DR-L3a-004). In a run with 8 one-source shards of 100 windows, the first batch of 32 holds 1 source with one open shard and 4 sources with four.

## In code

Uses: `DocumentPacking`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A repeatable order of the training windows: shuffle the shards, then mix a few open shards at a time. */
public class TrainingStream {
    /** The order of one epoch. It depends on the shards, open, seed and epoch only, so it can be rebuilt. */
    public static List<DocumentPacking.Window> trainingStream(List<List<DocumentPacking.Window>> shards,
            int open, long seed, int epoch) {
        if (open < 1) {
            throw new IllegalArgumentException("need open >= 1");
        }
        Random random = new Random(seed * 1_000_003L + epoch);
        List<List<DocumentPacking.Window>> order = new ArrayList<>(shards);
        shuffle(order, random);
        List<DocumentPacking.Window> out = new ArrayList<>();
        for (int from = 0; from < order.size(); from += open) {
            List<DocumentPacking.Window> pool = new ArrayList<>();
            for (List<DocumentPacking.Window> shard : order.subList(from, Math.min(order.size(), from + open))) {
                pool.addAll(shard);
            }
            shuffle(pool, random);
            out.addAll(pool);
        }
        return out;
    }

    /** Fisher and Yates: every order equally likely, given fair draws. */
    public static <T> void shuffle(List<T> items, Random random) {
        for (int i = items.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            T keep = items.get(i);
            items.set(i, items.get(j));
            items.set(j, keep);
        }
    }

    /** The part of one worker: every workers-th item of the shared order. */
    public static <T> List<T> part(List<T> order, int worker, int workers) {
        List<T> out = new ArrayList<>();
        for (int i = worker; i < order.size(); i += workers) {
            out.add(order.get(i));
        }
        return out;
    }

    /** The next batch from a saved position. */
    public static <T> List<T> batch(List<T> order, int position, int size) {
        return order.subList(Math.min(position, order.size()), Math.min(position + size, order.size()));
    }
}
```

## On the shelf

`torch.utils.data.IterableDataset`.

## Referee

`BkTrainingStream` (simulation): whole shards grouped a few at a time, the same order from seed and epoch, workers and resume covering each window once, equal odds for each shuffle, 0.0625, and one source against four.
