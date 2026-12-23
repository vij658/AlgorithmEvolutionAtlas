<!-- V2 · 2026-12-23 15:53 CST -->
# B-response-streaming · Sending tokens as they are made

Layer 5 · level 15 · keep or derive: DERIVE

## The pressure

An answer of 501 tokens at 0.02 s each takes over ten seconds. A user who sees an empty box for that long assumes the page is broken.

## The block

**Picture.** A translator who speaks each phrase as it is ready instead of handing over the finished page. She waits only when she has half a word.

**Rule.** `send after every token: the longest leading part of the pending bytes that ends on a character boundary`; keep the rest. First sight falls from `TTFT + (m − 1)·TPOT` to `TTFT`.

**Cost.** one small message per token; at most three bytes held back in UTF-8.

**Breaks when.** a check needs the whole answer before anyone may see it (a format check, a safety filter), or the connection is buffered somewhere on the way. The second shows as all pieces arriving together.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** By B-token-latency the total time is TTFT + (m − 1)·TPOT. Sending early changes none of the three; it changes only when the reader can start. A token is a piece of bytes, and one character may be split across two tokens, so turning each token into text by itself can show broken characters. In UTF-8 the first byte of a character says how many bytes it has, which tells the sender whether the last one is complete.

**Fact** F-S1-069: the OpenAI guide says streaming lets a program show the start of an answer while the rest is still being made, over server-sent events, as of 2026-12-23.

**Story** [label: documented] The OpenAI guide on streaming describes showing the beginning of a reply before the end exists [src: src-openai-streaming].

## In numbers

With a first-token wait of 0.5 s and 0.02 s per token, a 501-token answer is complete at 10.5 s (drill DR-L5b-016). Streamed, the user starts reading at 0.5 s. The letter é is the two bytes C3 A9: after the first byte the class sends nothing, after the second it sends the letter.

## In code

Uses: `TokenLatency`

```java
package atlas;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Send each piece of text as soon as it is whole: a token may end in the middle of a character. */
public class ResponseStreaming {
    private final ByteArrayOutputStream held = new ByteArrayOutputStream();

    /** Bytes of one new token in; the text that can be sent now out, possibly empty. */
    public String responseStreaming(byte[] token) {
        held.write(token, 0, token.length);
        byte[] all = held.toByteArray();
        int whole = wholeBytes(all);
        held.reset();
        held.write(all, whole, all.length - whole);
        return new String(all, 0, whole, StandardCharsets.UTF_8);
    }

    /** Length of the leading part of valid UTF-8 that ends on a character boundary. */
    public static int wholeBytes(byte[] b) {
        for (int i = b.length - 1; i >= 0 && i >= b.length - 4; i--) {
            int x = b[i] & 0xff;
            if (x < 0x80) {
                return b.length;
            }
            if (x >= 0xc0) {
                int need = x >= 0xf0 ? 4 : x >= 0xe0 ? 3 : 2;
                return b.length - i >= need ? b.length : i;
            }
        }
        return b.length;
    }

    /** Seconds until the user first sees something: {streamed, sent whole}. */
    public static double[] firstSight(double firstWait, double perToken, int m) {
        return new double[] {firstWait, TokenLatency.total(firstWait, perToken, m)};
    }
}
```

## On the shelf

A Python generator that yields each piece. On AWS: Amazon SageMaker endpoints, AWS Lambda.

## Referee

`BkResponseStreaming`: texts of 1 to 4 byte characters cut into seeded tokens; after each token exactly the bytes up to the last character end are sent, at most three held, and the pieces join; decoding each token alone breaks the page's letter; first sight 0.5 s against 10.5 s.
