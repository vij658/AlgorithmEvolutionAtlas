<!-- V1 · 2026-12-23 14:38 CST -->
# A-tokens-are-a-code · Tokens are a reversible code

Axiom · family language · keep or derive: KEEP

## The statement

A tokeniser has a finite vocabulary V of pieces. encode turns a text s into ids, one id per piece; decode writes the pieces back in order. It loses nothing on a set S of strings only if

```
decode(encode(s)) = s   for every s in S
```

S is every string the tokeniser may meet, not only the ones it was tried on. For a greedy longest-match tokeniser, which always takes the longest piece that fits next, this holds for all strings over an alphabet exactly when every single character of that alphabet is a piece.

## Why it needs nothing earlier

It is a statement about two functions and equality of strings. No probability or arithmetic is needed.

## The proof or the check

If every character is a piece, the greedy step always finds at least a one-character match. Each step writes down exactly the characters it consumed, so decoding rebuilds s.

If some character c is not a piece, the one-character string c has no match. It gets the unknown id, which writes nothing back, so c is lost.

Greedy choice can also fail where another split would work. With pieces a, ab, bc and the text abc, greedy takes ab, then meets c, which is not a piece. It returns ab, although a then bc spells abc.

Cleaning the text first, such as lower-casing it, breaks the round trip even with a complete vocabulary.

## Story

[label: documented] Subword translation work adapted byte pair encoding, a compression algorithm, so that rare words split into smaller known pieces [src: src-sennrich-2015].

## The code

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** A greedy longest-match tokeniser over a finite vocabulary, and the test that it loses nothing. */
public class TokensAreACode {
    /** The id of a token is its index in vocab; the id vocab.length means "not in the vocabulary". */
    public static List<Integer> encode(String[] vocab, String text) {
        List<Integer> ids = new ArrayList<>();
        int at = 0;
        while (at < text.length()) {
            int best = vocab.length;
            int length = 0;
            for (int id = 0; id < vocab.length; id++) {
                if (vocab[id].length() > length && text.startsWith(vocab[id], at)) {
                    best = id;
                    length = vocab[id].length();
                }
            }
            ids.add(best);
            at += Math.max(length, 1);
        }
        return ids;
    }

    /** The unknown id writes nothing: what it stood for is gone. */
    public static String decode(String[] vocab, List<Integer> ids) {
        StringBuilder out = new StringBuilder();
        for (int id : ids) {
            if (id < vocab.length) {
                out.append(vocab[id]);
            }
        }
        return out.toString();
    }

    /** True when this text survives the round trip. */
    public static boolean tokensAreACode(String[] vocab, String text) {
        return decode(vocab, encode(vocab, text)).equals(text);
    }
}
```

## Referee

`AxTokensAreACode`: all 1365 strings up to length 5 over four characters, against all 512 vocabularies from nine candidate pieces. The broken variant lower-cases first and loses a capital.
