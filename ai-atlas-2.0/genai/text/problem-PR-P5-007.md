<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-007 · What a user feels, and what a token costs

## The ask

Model one decoding step as 0.03 seconds plus 0.0004 seconds for each request in the batch, as an assumption and not a measurement. Users should wait at most 50 milliseconds between tokens. What is the largest batch, how many tokens a second does it serve, and what batch carries 2 new requests a second of 400 tokens each? With a made-up price of 0.002 units per machine-second, what does a million tokens cost when the machine is always full, and when it is full 40 percent of the time? Last: one request arrives at second 10 and its tokens appear at 10.6, 10.65, 10.7, 10.75 and 10.8. Ten users waited 0.4, 0.5, 0.5, 0.6, 0.6, 0.7, 0.7, 0.8, 0.9 and 4.0 seconds for their first token. What should be reported, and what does streaming change for a 400-token answer?

## The walk

B-throughput-latency trades batch size against the gap between tokens. B-cost-per-token divides the price of the machine by the tokens it really serves. B-token-latency gives the two numbers a user feels, the first wait and the pace after it. B-response-streaming sends each piece as soon as it is a whole character.

## The answer

```java
import atlas.*;
import java.util.Arrays;

public class WhatAUserFeels {
    public static void main(String[] args) {
        double f = 0.03, c = 0.0004;
        int b = ThroughputLatency.largestBatch(0.05, f, c);
        System.out.println(b + " " + Arrays.toString(ThroughputLatency.throughputLatency(b, f, c)));
        System.out.println(ThroughputLatency.batchFor(2, 400, f, c));
        System.out.println(CostPerToken.costPerToken(0.002, b, f, c, 1.0) * 1e6 + " " + CostPerToken.costPerToken(0.002, b, f, c, 0.4) * 1e6);
        System.out.println(Arrays.toString(TokenLatency.tokenLatency(10.0, new double[] {10.6, 10.65, 10.7, 10.75, 10.8})));
        double[] waits = {0.4, 0.5, 0.5, 0.6, 0.6, 0.7, 0.7, 0.8, 0.9, 4.0};
        System.out.println(TokenLatency.percentile(waits, 50) + " " + TokenLatency.percentile(waits, 90) + " " + TokenLatency.percentile(waits, 99));
        System.out.println(Arrays.toString(ResponseStreaming.firstSight(0.6, 0.05, 400)));
        ResponseStreaming stream = new ResponseStreaming();
        byte[] e = "é".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        System.out.println(stream.responseStreaming(new byte[] {'c', 'a', 'f', e[0]}).length() + " " + stream.responseStreaming(new byte[] {e[1]}).equals("\u00e9"));
    }
}
```

The largest batch inside 50 milliseconds is 50 (drill DR-P5-038), serving 1000 tokens a second (drill DR-P5-039). Two requests a second of 400 tokens need a batch of about 35.3 (drill DR-P5-040), so the limit is met with room to spare.

At full load a million tokens cost 2 units (drill DR-P5-041). Busy only 40 percent of the time, the same machine charges 5 units for the same million (drill DR-P5-042): idle time is paid for, so filling the machine matters as much as its speed.

The request waited 0.6 seconds for its first token (drill DR-P5-043) and then 0.05 seconds a token (drill DR-P5-044). For the ten users the program's middle value is 0.6 and its 90th percentile 0.9, but its 99th percentile is the 4.0 of the one slow user: report percentiles, because a mean hides that user.

Without streaming, a 400-token answer appears after 20.55 seconds (drill DR-P5-045); with it, the first words appear after 0.6. The program also shows why streaming sends pieces and not raw tokens: a token can end in the middle of a character, so after "caf" plus half of an accented letter it sends 3 characters and holds the half until the next token completes it.
