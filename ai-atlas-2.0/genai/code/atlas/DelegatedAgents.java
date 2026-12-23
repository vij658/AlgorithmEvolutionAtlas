// V1 · 2026-12-23 16:04 CST
package atlas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** A tool whose work is another loop: it starts with an empty history and hands back one short answer. */
public class DelegatedAgents {
    /** childTools are copied here, so a delegate added to the caller's map later is not passed down. */
    public static ToolCall.Tool delegatedAgents(Function<String, String> model,
            Map<String, ToolCall.Tool> childTools, int maxPlans, int maxSteps, int keep,
            Function<String, String> summarise, ToIntFunction<String> count, int limit, int maxAnswer) {
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>(childTools);
        return new ToolCall.Tool(new String[][] {{"task", "text"}}, args -> {
            String answer = PlanThenAct.planThenAct(model, (String) args.get("task"), tools, maxPlans, maxSteps,
                    h -> ContextCompaction.contextCompaction(h, keep, summarise, count, limit, new String[0]));
            if (answer.startsWith("stopped: ")) {
                return "error: the part " + answer;
            }
            if (count.applyAsInt(answer) > maxAnswer) {
                return "error: the answer of the part is too long";
            }
            return answer;
        });
    }
}
