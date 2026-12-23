<!-- V1 · 2026-12-23 15:45 CST -->
# B-repeat-safe-action · Actions that may be retried

Layer 7 · level 14 · keep or derive: DERIVE

## The pressure

The loop asks to send a payment, the payment is made, and the reply is lost. The history shows no result, so the loop asks again and the customer pays twice.

## The block

**Picture.** A numbered ticket at a counter. Hand in ticket 17 twice and the clerk, who keeps the stubs, gives you the first receipt again and does no second job.

**Rule.** `run(key, request): if done[key] exists: return its answer when its request equals this one, else refuse; else answer = act(request); done[key] = (request, answer)`.

**Cost.** One lookup and one stored row per action, kept for as long as a retry can arrive.

**Breaks when.** the process dies after act and before the row is written; or the caller makes a new key for the retry; or the rows are dropped while retries can still come.

**Unlocks.** none yet. See also aws/B-idempotent-consumer.

## Logic, Fact and Story

**Logic** Derive it from B-agent-loop. The loop knows only its history. A lost request and a lost reply leave the same history, so it cannot tell whether the action happened. It must give up or repeat. Repeating is safe only if a second call changes nothing, so the receiver must recognise the call. Equal arguments are not enough, since two equal payments can both be intended: the caller needs a name for the intent, the key, chosen once and sent with every retry. The receiver must remember it. Hence a stored row per key. In production the key should come from the program, one per intended action, since a model may invent a new one.

**Fact** F-S2-065: an IETF draft has a client send a unique key with a POST so that the server can tell a retry from a new request and refuse one still in progress, as of 2026-12-23.

**Story** [label: documented] The Idempotency-Key header was still a work in progress in its version 09 of 2026 [src: src-ietf-idempotency-2026].

## In numbers

Two identical requests with key k1 give the same answer and send once; the same key with another payee is refused. If 1 reply in 100 is lost, 10000 actions retried blindly make about 100 second effects (drill DR-L7a-005).

## In code

Uses: `ToolCall`, `StructuredOutput`

```java
package atlas;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/** One key, one effect: a repeat gets the first answer back and nothing happens again. */
public class RepeatSafeAction {
    /** done maps a key to {request, answer}. It must live where the effect lives, and outlive the loop. */
    public static ToolCall.Tool repeatSafeAction(ToolCall.Tool tool, Map<String, String[]> done) {
        String[][] fields = Arrays.copyOf(tool.fields, tool.fields.length + 1);
        fields[tool.fields.length] = new String[] {"key", "text"};
        return new ToolCall.Tool(fields, args -> {
            Map<String, Object> rest = new LinkedHashMap<>(args);
            String key = (String) rest.remove("key");
            String request = StructuredOutput.write(rest);
            synchronized (done) {
                String[] before = done.get(key);
                if (before != null) {
                    return before[0].equals(request) ? before[1] : "error: key used for another request";
                }
                String answer = tool.run.apply(rest);
                done.put(key, new String[] {request, answer});
                return answer;
            }
        });
    }
}
```

## On the shelf

No NumPy or PyTorch name. See aws/B-idempotent-consumer. On AWS: the idempotency utility of Powertools for AWS Lambda, conditional writes in Amazon DynamoDB.

## Referee

none: cited
