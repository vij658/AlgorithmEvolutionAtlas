<!-- V2 · 2026-12-23 14:58 CST -->
# B-byte-tokens · Bytes as tokens

Layer 1 · level 1 · keep or derive: DERIVE

## The pressure

A list of characters is never complete: the next text may bring a script or a symbol that the sample did not hold, and it is lost.

## The block

**Picture.** Every file is already a row of bytes, and a byte has 256 values. Use the byte as the id. Nothing is unknown; some characters simply take several ids.

**Rule.** `ids = bytes of UTF-8(text)`, each id from 0 to 255; decoding joins the bytes and reads them as UTF-8.

**Cost.** A text of n characters gives between n and 4n ids, and the vocabulary stays at 256.

**Breaks when.** the input is not whole characters, such as half of a surrogate pair in a Java string; or a model writes bytes that are not valid UTF-8, which decoding replaces.

**Unlocks.** B-byte-pair-merges.

## Logic, Fact and Story

**Logic** A finite list of 256 pieces covers every byte string, so the condition of A-tokens-are-a-code holds for every well formed text without looking at any sample. The class shows it: each byte is handed to the greedy coder as a one-character piece, so no byte is ever unknown. The price is more ids per word, and more for scripts whose characters need several bytes.

**Fact** In UTF-8 a code point takes one to four bytes (F-S1-001, as of 2026-12-23).

**Story** [label: documented] The UTF-8 standard credits the design to Ken Thompson in September 1992 [src: src-yergeau-2003]. Much later, the ByT5 authors reported that a transformer reading raw bytes can compete with token-based ones, at the price of longer sequences [src: src-xue-2021].

## In numbers

The word `héllo` has 5 characters. Four of them take one byte and é takes two, so it becomes 4 + 2 = 6 ids: `[104, 195, 169, 108, 108, 111]` (drill DR-L1a-002). A euro sign takes 3 ids and a common emoji 4.

## In code

Uses: `TokensAreACode`

```java
package atlas;

import java.nio.charset.StandardCharsets;
import java.util.List;

/** One id per byte of the UTF-8 form of the text: 256 ids cover every string of whole characters. */
public class ByteTokens {
    /** Entry b is the one-char string with value b, so that a byte is a token of the code. */
    private static final String[] BYTES = new String[256];

    static {
        for (int b = 0; b < 256; b++) {
            BYTES[b] = String.valueOf((char) b);
        }
    }

    public static List<Integer> byteTokens(String text) {
        byte[] raw = text.getBytes(StandardCharsets.UTF_8);
        return TokensAreACode.encode(BYTES, new String(raw, StandardCharsets.ISO_8859_1));
    }

    public static String decode(List<Integer> ids) {
        byte[] raw = TokensAreACode.decode(BYTES, ids).getBytes(StandardCharsets.ISO_8859_1);
        return new String(raw, StandardCharsets.UTF_8);
    }
}
```

## On the shelf

`str.encode` in Python. There is no NumPy or PyTorch name.

## Referee

`BkByteTokens`: every Unicode scalar value against UTF-8 written by hand; lone bytes and half pairs behave as the Rule says.
