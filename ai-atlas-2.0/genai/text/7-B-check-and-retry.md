<!-- V2 · 2026-12-23 16:22 CST -->
# B-check-and-retry · Testing a result before moving on

Layer 7 · level 14 · keep or derive: DERIVE

## The pressure

A step that is right 9 times in 10 feeds every later step. When it is wrong, the loop builds on it and nothing in B-agent-loop notices.

## The block

**Picture.** A carpenter measures the cut piece before gluing it in. A bad piece is put aside with a note of what was wrong, and another is cut.

**Rule.** `repeat at most t times: r = run(model(task + history)); if test(r) passes: keep r and go on; else history += reason`. The test is run by the program, not judged by the model that wrote the step.

**Cost.** One model call, one tool run and one test per try. With try right with chance p and wrong results caught with chance c, a try is rejected with chance q = (1−p)·c and the expected number of tries is (1 − qᵗ)/(1 − q).

**Breaks when.** the test accepts wrong results (c below 1); the test refuses right ones, which the formula leaves out; all tries fail, and the caller treats that as success; a rejected call has already changed something outside.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** From B-agent-loop: the history is the loop's only memory, so writing the reason for a refusal into it is what lets the next try differ. For the odds, a try ends right with chance p, ends wrong and accepted with chance (1−p)(1−c), and is retried with chance q. Summing over at most t tries gives right = p(1−qᵗ)/(1−q), wrong = (1−p)(1−c)(1−qᵗ)/(1−q), none = qᵗ. With c = 0 the right share stays p: a test that catches nothing buys nothing. Tries from one model on one history are often alike, so the independence assumed here flatters the result. Retry only calls that read, or that are safe to repeat (B-repeat-safe-action).

**Fact** F-S2-016: Reflexion lets an agent turn the feedback on a failed try into a short written reflection that the next try can read, leaving the weights unchanged, as of 2026-12-23.

**Story** [label: documented] Shinn and others reported this in 2023 [src: src-shinn-2023].

## In numbers

With p = 0.9, c = 0.8 and three tries, a right result is accepted with chance 0.97776 (drill DR-L7b-001). About 0.0217 of the time a wrong one slips through, and 0.0005 of the time nothing passes.

## In code

Uses: `AgentLoop`, `ToolCall`

```java
package atlas;

import java.util.Map;
import java.util.function.Function;

/** One step of the loop that only counts when a test outside the model accepts its result. */
public class CheckAndRetry {
    /**
     * fault returns null for a good result, else why it is bad. Returns the history with the accepted
     * step added, or null when no try passed. A rejected call has still run.
     */
    public static String checkAndRetry(Function<String, String> model, String task, String history,
            Map<String, ToolCall.Tool> tools, Function<String, String> fault, int tries) {
        for (int i = 0; i < tries; i++) {
            String next = AgentLoop.observe(history, AgentLoop.decide(model, task, history), tools);
            String result = next.substring(next.lastIndexOf("\nresult: ") + 9, next.length() - 1);
            String why = result.startsWith("error: ") ? result : fault.apply(result);
            if (why == null) {
                return next;
            }
            history = next + "rejected: " + why.replace("\r", "\\r").replace("\n", "\\n") + "\n";
        }
        return null;
    }

    /**
     * Chances of {a right result accepted, a wrong one accepted, nothing accepted} after at most t tries:
     * each try is right with chance p, a wrong one is caught with chance c, a right one is never refused,
     * and tries are independent.
     */
    public static double[] odds(double p, double c, int t) {
        double again = (1 - p) * c;
        double none = Math.pow(again, t);
        double share = (1 - none) / (1 - again);
        return new double[] {p * share, (1 - p) * (1 - c) * share, none};
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: AWS Step Functions for retry rules around a task, AWS Lambda for the test.

## Referee

`referee/BkCheckAndRetry.java` sums every sequence of up to six tries and matches the three chances exactly, gets 0.97776, 0.0217 and 0.0005, shows c = 0 leaves p, simulates 100000 runs within six standard deviations, and checks that the reason reaches the next try, refused calls still run, and a model repeating itself stays near p.
