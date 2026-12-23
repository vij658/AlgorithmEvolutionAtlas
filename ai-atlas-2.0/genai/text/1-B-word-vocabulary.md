<!-- V2 · 2026-12-23 14:58 CST -->
# B-word-vocabulary · Words as tokens and the unknown word

Layer 1 · level 2 · keep or derive: DERIVE

## The pressure

One id per character makes a sentence long: the model spends a step on every letter.

## The block

**Picture.** Cut the text at spaces and give each word one id. The sentence becomes short. A word that was not on the list falls into one shared box marked unknown.

**Rule.** `ids[i] = position of word i in V`, or `|V|` when word i is not in V.

**Cost.** A text of w words gives w ids. The vocabulary grows with the number of distinct words in the sample. This class searches the list for each word, so it costs up to w times the vocabulary size in comparisons.

**Breaks when.** a word of the text is not in V, or the spacing matters: this code drops the spaces, so it cannot give the text back exactly.

**Unlocks.** B-keyword-scoring.

## Logic, Fact and Story

**Logic** Fewer ids per text is bought with a larger vocabulary that can never be finished, because new words, names and typing errors keep arriving. All of them map to the same id, so the model cannot tell them apart. That is a breach of A-tokens-are-a-code, and it is why neither characters nor whole words are the final answer.

**Fact** none.

**Story** [label: unknown] Treating a word as the unit of text is the habit of dictionaries and of early language software. We have not read a source for the first use of an unknown-word id.

## In numbers

From the sample `the cat sat on the mat` the vocabulary has 5 words. The new text `the dog sat on the rug` has 6 words and encodes as `[4, 5, 3, 2, 4, 5]`. Both dog and rug became the unknown id 5, so 2 of 6 words, one third, are lost (drill DR-L1a-003).

## In code

Uses: `CharacterTokens`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** One id per word; every word outside the vocabulary shares the single unknown id. */
public class WordVocabulary {
    /** Words are the runs of characters between spaces. */
    public static List<String> words(String text) {
        List<String> out = new ArrayList<>();
        StringBuilder word = new StringBuilder();
        for (String c : CharacterTokens.characters(text)) {
            if (!c.equals(" ")) {
                word.append(c);
            } else if (word.length() > 0) {
                out.add(word.toString());
                word.setLength(0);
            }
        }
        if (word.length() > 0) {
            out.add(word.toString());
        }
        return out;
    }

    public static String[] vocabulary(String sample) {
        return new TreeSet<>(words(sample)).toArray(new String[0]);
    }

    /** The id vocab.length is the unknown word. */
    public static List<Integer> wordVocabulary(String[] vocab, String text) {
        List<String> known = List.of(vocab);
        List<Integer> ids = new ArrayList<>();
        for (String w : words(text)) {
            int id = known.indexOf(w);
            ids.add(id < 0 ? vocab.length : id);
        }
        return ids;
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkWordVocabulary`: 4000 seeded texts against a split and map model, plus the page numbers.
