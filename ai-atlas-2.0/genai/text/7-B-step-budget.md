<!-- V1 · 2026-12-23 15:45 CST -->
# B-step-budget · Limits that stop a loop

Layer 7 · level 17 · keep or derive: KEEP

## The pressure

A tool returns the same error, the model asks again, and again. B-agent-loop has no exit but "final", and each round reads a longer history than the one before.

## The block

**Picture.** A taxi meter with a ceiling, a clock and a count of turns. Before each new leg the driver checks all three, and stops when any one is used up.

**Rule.** `before call i: stop if i = maxSteps, or used + input_i + reply > maxTokens, or now − start ≥ maxMillis`. reply is the room kept for the answer; money becomes tokens as `money / cost per token`.

**Cost.** One count of the history per step. The limits bound the model calls; they add none.

**Breaks when.** one call or one tool hangs, because limits tested between calls cannot interrupt it (it needs its own timeout); or an answer is longer than the room kept for it.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Each limit catches what the others miss. A step count stops a tight loop of cheap calls. A token cap stops a short run with a huge history. A clock stops slow tools. Testing before the call, with room for the reply, keeps the token total under the cap if the reply limit is also enforced by the model server. B-cost-per-token prices one kind of token; input and output tokens take different machine time, so price them apart where it matters. A stop is a result to report, not to hide.

**Fact** F-S2-063: Anthropic describes agents as models using tools in a loop and says a stopping condition such as a maximum number of iterations is common, as of 2026-12-23.

**Story** [label: documented] The article that says so is Building effective agents, from 2024 [src: src-anthropic-agents-2024].

## In numbers

With 2000 starting tokens and 500 more per step, 20 steps read 135000 input tokens (drill DR-L7a-004) against 42500 for 10 steps (drill DR-L7a-003): twice the steps, over three times the reading.

## In code

Uses: `AgentLoop`, `ToolCall`, `CostPerToken`

```java
package atlas;

import java.util.Map;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.ToIntFunction;

/** The agent loop with three limits, each tested before the next call to the model. */
public class StepBudget {
    /** How many tokens a sum of money buys, at the price of one token on this machine. */
    public static long affordableTokens(double money, double pricePerSecond, int b, double f, double c, double busy) {
        return (long) (money / CostPerToken.costPerToken(pricePerSecond, b, f, c, busy));
    }

    /** reply is the longest answer allowed per call; clock gives milliseconds. */
    public static String stepBudget(Function<String, String> model, String task, Map<String, ToolCall.Tool> tools,
            ToIntFunction<String> count, int reply, int maxSteps, long maxTokens, long maxMillis, LongSupplier clock) {
        String history = "";
        long used = 0;
        long start = clock.getAsLong();
        for (int step = 0; step < maxSteps; step++) {
            long input = count.applyAsInt(AgentLoop.decide(x -> x, task, history));
            if (used + input + reply > maxTokens) {
                return "stopped: tokens";
            }
            if (clock.getAsLong() - start >= maxMillis) {
                return "stopped: time";
            }
            String answer = AgentLoop.decide(model, task, history);
            used += input + count.applyAsInt(answer);
            if (answer.startsWith("final: ")) {
                return answer.substring(7);
            }
            history = AgentLoop.observe(history, answer, tools);
        }
        return "stopped: steps";
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: AWS Budgets watches spend; a limit inside one run is still your code.

## Referee

none: cited
