// V1 · 2026-12-23 15:43 CST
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
