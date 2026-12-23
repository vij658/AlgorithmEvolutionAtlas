<!-- V2 · 2026-12-23 15:34 CST -->
# B-keyword-scoring · Ranking by rare shared words

Layer 6 · level 3 · keep or derive: DERIVE

## The pressure

Turning text into meaning vectors loses exact strings. A user asks about error code e42, and a search by likeness returns passages about errors in general, because one rare code barely moves a vector that averages many words.

## The block

**Picture.** Count the words a passage shares with the query. A word found in every passage says nothing about which one is wanted. A word found in one passage says a great deal.

**Rule.** `score(d, q) = Σ over distinct words w of q that d holds: ln(N / df(w))` where N is the number of passages and df(w) the number that hold w.

**Cost.** one set of words per passage, then one look-up per query word per passage: N × (query words). An inverted index, a list of passages per word, visits only the lists of the query words.

**Breaks when.** the query and the passage say the same thing in different words: no word is shared and the score is 0.

**Unlocks.** B-hybrid-retrieval.

## Logic, Fact and Story

**Logic** Pick a passage at random. It holds w with probability P(w) = df(w) / N. The surprise of seeing w is −ln P(w) = ln(N / df(w)). If words appeared independently of each other, the chance that a random passage held several given words would be the product of their chances (ai/A-probability-rules), so their surprises add. Real words are not independent, so this is a ranking score and not a probability. Ranking functions used in practice, BM25 among them, also count repeats and correct for passage length; this class does neither.

**Fact** none.

**Story** [label: documented] Robertson and Zaragoza describe BM25 as a member of the probabilistic relevance family, joining a rarity weight with a term count that levels off and a length correction [src: src-robertson-2009].

## In numbers

Three passages: "the pump error code e42", "the pump manual", "the valve manual". For the query "the pump e42", the word the is in all three and adds ln 1 = 0; e42 is in one and adds ln 3; pump is in two and adds ln 1.5. The first passage scores 1.504 (drill DR-L6a-001), the second 0.405, the third 0.

## In code

Uses: `WordVocabulary`

```java
package atlas;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Each query word a passage holds adds ln(N / df): the rarer the word, the more it adds. */
public class KeywordScoring {
    public static double[] keywordScoring(String[] passages, String query) {
        List<Set<String>> held = new java.util.ArrayList<>();
        for (String p : passages) {
            held.add(new HashSet<>(WordVocabulary.words(p)));
        }
        double[] score = new double[passages.length];
        for (String word : new LinkedHashSet<>(WordVocabulary.words(query))) {
            int df = 0;
            for (Set<String> h : held) {
                df += h.contains(word) ? 1 : 0;
            }
            for (int i = 0; i < passages.length; i++) {
                if (held.get(i).contains(word)) {
                    score[i] += weight(passages.length, df);
                }
            }
        }
        return score;
    }

    /** Minus the log of the share of passages that hold the word. */
    public static double weight(int passages, int df) {
        if (df < 1 || df > passages) {
            throw new IllegalArgumentException("need 1 <= df <= passages");
        }
        return Math.log((double) passages / df);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: see aws/B-inverted-index and aws/B-ranked-index for the data structure and the ranking service.

## Referee

`referee/BkKeywordScoring.java` scores 500 random small libraries again through a map from word to passages, checks that repeats and words in every passage change nothing, that surprises add for independent words on eight built passages, that a repeat-counting variant differs, and the numbers 1.504, 0.405 and 0.
