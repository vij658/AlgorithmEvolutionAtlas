// V1 · 2026-12-23 15:26 CST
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
