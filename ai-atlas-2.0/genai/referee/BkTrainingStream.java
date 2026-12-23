// V1 · 2026-12-23 15:36 CST
import atlas.DocumentPacking;
import atlas.TrainingStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

// Model: an epoch must split into runs, each the whole windows of the next few shards; a shard is in
// one run only. Shuffle odds are binomial; the batch code share is summed exactly over its binomial.
// 1. Structure, order rebuilt from (seed, epoch).  2. Workers and resume.  3. All orders equally often (six sd).
// 4. Page: 0.0625, and 1 source against 4 in the first batch.  Left out: streaming memory (lists here).
public class BkTrainingStream {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-training-stream " + what);
            System.exit(1);
        }
        checks++;
    }

    static final Map<DocumentPacking.Window, Integer> SHARD = new HashMap<>();

    static List<List<DocumentPacking.Window>> shards(int[] sizes) {
        SHARD.clear();
        List<List<DocumentPacking.Window>> out = new ArrayList<>();
        for (int s = 0; s < sizes.length; s++) {
            List<List<Integer>> docs = new ArrayList<>();
            for (int i = 0; i < sizes[s]; i++) {
                docs.add(List.of(i));
            }
            List<DocumentPacking.Window> shard = DocumentPacking.pack(docs, 1, 0);
            for (DocumentPacking.Window w : shard) {
                SHARD.put(w, s);
            }
            out.add(shard);
        }
        return out;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 600; t++) {
            int[] sizes = new int[1 + r.nextInt(7)];
            int total = 0;
            for (int s = 0; s < sizes.length; s++) {
                sizes[s] = 1 + r.nextInt(6);
                total += sizes[s];
            }
            List<List<DocumentPacking.Window>> shards = shards(sizes);
            int open = 1 + r.nextInt(4), epoch = r.nextInt(5);
            long seed = r.nextInt(1000);
            List<DocumentPacking.Window> order = TrainingStream.trainingStream(shards, open, seed, epoch);
            check(order.size() == total && new HashSet<>(order).size() == total, "every window once");
            int from = 0, left = sizes.length;
            Set<Integer> done = new HashSet<>();
            while (from < total) {
                Set<Integer> run = new HashSet<>();
                int to = from, size = 0, want = Math.min(open, left);
                while (to < total && (run.contains(SHARD.get(order.get(to))) || run.size() < want)) {
                    if (run.add(SHARD.get(order.get(to)))) {
                        size += sizes[SHARD.get(order.get(to))];
                    }
                    to++;
                }
                check(run.size() == want && to - from == size, "a run holds its open shards whole");
                for (int s : run) {
                    check(done.add(s), "a shard in one run");
                }
                left -= want;
                from = to;
            }
            check(order.equals(TrainingStream.trainingStream(shards, open, seed, epoch)), "same key, same order");
            int workers = 1 + r.nextInt(5);
            Set<DocumentPacking.Window> all = new HashSet<>();
            int count = 0;
            for (int w = 0; w < workers; w++) {
                List<DocumentPacking.Window> part = TrainingStream.part(order, w, workers);
                for (int i = 0; i < part.size(); i++) {
                    check(part.get(i) == order.get(w + i * workers), "worker items");
                }
                count += part.size();
                all.addAll(part);
                int size = 1 + r.nextInt(4), position = r.nextInt(part.size() + 1);
                List<DocumentPacking.Window> resumed = new ArrayList<>();
                for (int at = position; at < part.size(); at += size) {
                    resumed.addAll(TrainingStream.batch(part, at, size));
                }
                check(resumed.equals(part.subList(position, part.size())), "resume from a position");
            }
            check(count == total && all.size() == total, "workers cover the epoch once");
        }
        List<List<DocumentPacking.Window>> big = shards(new int[] {20, 20, 20, 20});
        check(!TrainingStream.trainingStream(big, 2, 1, 0).equals(TrainingStream.trainingStream(big, 2, 1, 1)), "epochs differ");
        check(!TrainingStream.trainingStream(big, 2, 1, 0).equals(TrainingStream.trainingStream(big, 2, 2, 0)), "seeds differ");
        // different seeds per worker: some window is read twice, so another is missed
        Set<DocumentPacking.Window> mixed = new HashSet<>(TrainingStream.part(TrainingStream.trainingStream(big, 2, 1, 0), 0, 2));
        mixed.addAll(TrainingStream.part(TrainingStream.trainingStream(big, 2, 2, 0), 1, 2));
        check(mixed.size() < 80, "own seeds lose windows");
        int trials = 240000;
        Map<String, Integer> seen = new HashMap<>();
        Random draws = new Random(12345L);
        for (int t = 0; t < trials; t++) {
            List<Integer> items = new ArrayList<>(List.of(0, 1, 2, 3));
            TrainingStream.shuffle(items, draws);
            seen.merge(items.toString(), 1, Integer::sum);
        }
        check(seen.size() == 24, "24 orders");
        double p = 1.0 / 24, bound = 6 * Math.sqrt(trials * p * (1 - p));
        for (int c : seen.values()) {
            check(Math.abs(c - trials * p) <= bound, "each order one time in 24");
        }
        double chance = Math.pow(0.5, 64), mean = 0, square = 0;
        for (int k = 0; k <= 64; k++) {
            mean += chance * k / 64;
            square += chance * (k / 64.0) * (k / 64.0);
            chance = chance * (64 - k) / (k + 1);
        }
        check(Math.abs(Math.sqrt(square - mean * mean) - 0.0625) <= 1e-12, "page 0.0625");
        int[] eight = {100, 100, 100, 100, 100, 100, 100, 100};
        List<List<DocumentPacking.Window>> sources = shards(eight);
        for (int open : new int[] {1, 4}) {
            // a missed source among 4: at most 4 (3/4)^32 = 4e-4 for one seed
            int short4 = 0;
            for (int seed = 0; seed < 200; seed++) {
                Set<Integer> held = new HashSet<>();
                for (DocumentPacking.Window w : TrainingStream.batch(TrainingStream.trainingStream(sources, open, seed, 0), 0, 32)) {
                    held.add(SHARD.get(w));
                }
                if (open == 1) {
                    check(held.size() == 1, "page: one open shard, one source");
                } else if (held.size() != 4) {
                    short4++;
                }
            }
            check(short4 <= 2, "page: four open shards, four sources");
        }
        System.out.println("OK B-training-stream checks=" + checks);
    }
}
