<!-- V1 · 2026-12-23 15:45 CST -->
# B-reranking · A second, closer look at the top few

Layer 6 · level 11 · keep or derive: KEEP

## The pressure

One vector per passage is made before any question exists, so it cannot know which of the passage's details will matter. The merged list is often right about the best fifty and wrong about their order.

## The block

**Picture.** A quick sieve picks a handful from the whole library. A slow reader then takes the question and one passage together, gives the pair a mark, and repeats for the handful only.

**Rule.** `s(q, d) = w · h_last + b` where h = transformer block of the rows of q followed by the rows of d, h_last is its last row (width m), w has length m and b is a number. Sort the n shortlisted passages by s and keep k.

**Cost.** n runs of the block, each on len(q) + len(d) tokens, so about n·(len(q) + len(d))² attention scores. None of it can be prepared before the question arrives.

**Breaks when.** the right passage is not among the n from the first search: the second stage only reorders.

**Unlocks.** B-retrieval-augmented-generation.

## Logic, Fact and Story

**Logic** A score from two separate vectors can use only what each vector kept. Reading the pair lets every passage token compare itself with the question. The block here hides later tokens from earlier ones, so only rows after the question have seen it, and the last row has seen all of both. The weights w, b and the block have to be trained on pairs marked relevant or not; untrained, the score means nothing.

**Fact** F-S2-005, as of 2026-12-23: a reranker built on a pretrained BERT model led the MS MARCO passage leaderboard, 27 percent ahead in MRR@10.

**Story** [label: documented] In 2019 Nogueira and Cho took a general pretrained language model and asked it to judge question and passage as a pair, which moved the passage ranking board sharply [src: src-nogueira-2019].

## In numbers

A library has 1,000,000 passages. Reading every pair needs 1,000,000 runs of the block; reading a shortlist of 50 needs 20,000 times fewer (drill DR-L6b-002).

## In code

Uses: `HybridRetrieval`, `TokenEmbedding`, `TransformerBlock`, `PassageEmbedding`

```java
package atlas;

import java.util.Arrays;
import java.util.List;
import java.util.function.IntToDoubleFunction;

/** Read query and passage as one sequence, give the pair one number, and sort a short list by it. */
public class Reranking {
    /** The block's mask lets a row see earlier rows only, so the score is read from the last row. */
    public static double score(double[][] table, List<int[]> merges, String query, String passage,
            TransformerBlock.Weights w, double[] head, double bias) {
        double[][] q = TokenEmbedding.tokenEmbedding(table, merges, query);
        double[][] p = TokenEmbedding.tokenEmbedding(table, merges, passage);
        if (p.length == 0) {
            throw new IllegalArgumentException("an empty passage cannot be scored");
        }
        double[][] joint = Arrays.copyOf(q, q.length + p.length);
        System.arraycopy(p, 0, joint, q.length, p.length);
        double[][] out = TransformerBlock.transformerBlock(joint, w);
        return PassageEmbedding.dot(head, out[out.length - 1]) + bias;
    }

    /** The k best of the short list; a tie keeps the order the first search gave. */
    public static int[] reranking(int[] shortlist, IntToDoubleFunction score, int k) {
        double[] s = new double[shortlist.length];
        Integer[] place = new Integer[shortlist.length];
        for (int i = 0; i < shortlist.length; i++) {
            s[i] = score.applyAsDouble(shortlist[i]);
            place[i] = i;
        }
        Arrays.sort(place, (a, b) -> Double.compare(s[b], s[a]));
        int[] ids = new int[Math.min(k, place.length)];
        for (int r = 0; r < ids.length; r++) {
            ids[r] = shortlist[place[r]];
        }
        return ids;
    }

    /** First stage: merged search for n ids. Second stage: the closer score on those n only. */
    public static int[] search(String[] passages, double[][] vectors, String query, double[] queryVector, int n,
            IntToDoubleFunction score, int k) {
        int[] shortlist = HybridRetrieval.hybridRetrieval(passages, vectors, query, queryVector, n, 60, n);
        return reranking(shortlist, score, k);
    }
}
```

## On the shelf

`torch.nn.Linear` is the last map from the joint encoding to one number. On AWS: Amazon Bedrock Knowledge Bases, as a pointer for reranking.

## Referee

none: cited
