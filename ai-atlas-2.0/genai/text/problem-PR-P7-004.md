<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-004 · Refund once, and ask before a big one

## The ask

An assistant may refund an order. Two things must never happen: a refund paid twice because a reply was lost and the loop asked again, and a large refund paid without a person seeing it. Wrap one refund tool so that both hold, and show four requests: a refund of 30, the same request again, the same key with another amount, and a refund of 200 that a person declines.

## The walk

B-approval-gate wraps the tool: code, not the model, decides which calls need a person (here any amount over 50), and the person sees the very arguments that will be acted on. B-repeat-safe-action wraps the gated tool: every request carries a key, the first answer is stored under it, and a repeat gets that answer back with no second effect. The order matters: with the gate inside, an approved refund that is repeated is not asked about again.

## The answer

```java
import atlas.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class RefundOnce {
    public static void main(String[] args) {
        long[] paid = {0, 0}; // total refunded, number of refunds made
        ToolCall.Tool refund = new ToolCall.Tool(new String[][] {{"order", "text"}, {"amount", "integer"}}, a -> {
            paid[0] += (Long) a.get("amount");
            paid[1]++;
            return "refunded " + a.get("amount") + " on " + a.get("order");
        });
        ToolCall.Tool gated = ApprovalGate.approvalGate("refund", refund,
                a -> (Long) a.get("amount") > 50,
                shown -> {
                    System.out.println("asked: " + shown);
                    return false; // the person says no
                });
        Map<String, String[]> done = new HashMap<>();
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        tools.put("refund", RepeatSafeAction.repeatSafeAction(gated, done));
        String[] requests = {
            "{\"tool\":\"refund\",\"order\":\"A-17\",\"amount\":30,\"key\":\"k1\"}",
            "{\"tool\":\"refund\",\"order\":\"A-17\",\"amount\":30,\"key\":\"k1\"}",
            "{\"tool\":\"refund\",\"order\":\"A-17\",\"amount\":40,\"key\":\"k1\"}",
            "{\"tool\":\"refund\",\"order\":\"B-02\",\"amount\":200,\"key\":\"k2\"}",
        };
        for (String r : requests) {
            System.out.println(ToolCall.toolCall(r, tools));
        }
        System.out.println(paid[0] + " refunded in " + paid[1] + " refund");
    }
}
```

The first request prints refunded 30 on A-17. The repeat prints the same line, and the counter shows nothing happened twice. The same key with 40 prints error: key used for another request, which catches a loop that reuses keys by mistake. The refund of 200 is shown to the person as refund {"amount":200,"order":"B-02"}, the person says no, and the tool returns error: not approved with the same record. The last line is 30 refunded in 1 refund.

Why both are worth their cost. If 10000 actions are retried blindly and 0.01 of replies are lost, about 100 actions take effect twice (drill DR-L7a-005); a shop with 2000 refunds a day and 0.005 lost replies would pay about 10 refunds twice a day (drill DR-P7-014). With keys, none.

The gate costs a person's time. If 0.04 of 500 actions a day need approval, that is 20 questions (drill DR-L7a-006), and at 1.5 minutes each, 30 minutes a day (drill DR-P7-015). The limit of 50 is the dial: raise it and fewer questions are asked, but more money moves without a look.

The key store must live where the refunds live and outlast the loop. A store inside the loop is lost with the loop, and then a restarted task pays again.
