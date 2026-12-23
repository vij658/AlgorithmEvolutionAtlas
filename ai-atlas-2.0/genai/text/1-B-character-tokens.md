<!-- V3 · 2026-12-23 15:16 CST -->
# B-character-tokens · Characters as tokens

Layer 1 · level 1 · keep or derive: DERIVE

## The pressure

A model computes with numbers, and a text is not numbers. The first code that comes to mind gives each character its own id.

## The block

**Picture.** A shelf holds one card per character seen. A text becomes the list of card numbers, read left to right. A character with no card gets one spare number.

**Rule.** `ids[i] = position of character i in V` where V is the sorted list of distinct characters of a sample, and `|V|` is the spare id for any other character.

**Cost.** A text of n characters gives n ids. Building V reads the sample once and sorts its distinct characters.

**Breaks when.** the text holds a character that is not in V: decode(encode(s)) then differs from s.

**Unlocks.** B-word-vocabulary, B-bigram-model.

## Logic, Fact and Story

**Logic** From A-tokens-are-a-code: the code loses nothing on all strings over an alphabet only if every character of that alphabet is a piece. Here every piece is one character, so there is no choice to make and no greedy trap. The price is length: the model must take one step for every character, and it learns the spelling of each word again and again. "Sorted" in the class means Java string order, which is not code point order for some characters above U+DFFF.

**Fact** none.

**Story** [label: unknown] Writing a text as one number per letter is much older than any language model. We have not read a source that says who did it first for this purpose.

## In numbers

Take the text `the cat sat on the mat`. It has 17 letters and 5 spaces, so it becomes 17 + 5 = 22 ids (drill DR-L1a-001). Its sample vocabulary has 10 characters. The word `dog` then encodes as `[10, 7, 10]`: o is known, while d and g both get the spare id 10 and cannot be told apart.

## In code

Uses: `TokensAreACode`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** One id per character. A character here is a Unicode code point. */
public class CharacterTokens {
    /** The text cut into its characters, in order. */
    public static List<String> characters(String text) {
        List<String> out = new ArrayList<>();
        text.codePoints().forEach(c -> out.add(new String(Character.toChars(c))));
        return out;
    }

    /** The vocabulary: every character of the sample, once, sorted. */
    public static String[] vocabulary(String sample) {
        return new TreeSet<>(characters(sample)).toArray(new String[0]);
    }

    /** One id per character; the id vocab.length stands for a character the sample never held. */
    public static List<Integer> characterTokens(String[] vocab, String text) {
        List<Integer> ids = new ArrayList<>();
        for (String c : characters(text)) {
            ids.add(TokensAreACode.encode(vocab, c).get(0));
        }
        return ids;
    }

    public static String decode(String[] vocab, List<Integer> ids) {
        return TokensAreACode.decode(vocab, ids);
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkCharacterTokens`: all short strings over five characters against every sample subset; ids and round trip match a code point model, and the page numbers come out.
