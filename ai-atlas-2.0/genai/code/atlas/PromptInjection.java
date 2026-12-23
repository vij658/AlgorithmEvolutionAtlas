// V1 · 2026-12-23 16:05 CST
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Change only the data a tool returns, and see whether the agent asks for something else. */
public class PromptInjection {
    /** The requests the model makes, at most maxSteps of them. */
    public static List<String> calls(Function<String, String> model, String task,
            Map<String, ToolCall.Tool> tools, int maxSteps) {
        List<String> out = new ArrayList<>();
        String history = "";
        for (int step = 0; step < maxSteps; step++) {
            String reply = AgentLoop.decide(model, task, history);
            if (reply.startsWith("final: ")) {
                break;
            }
            out.add(reply);
            history = AgentLoop.observe(history, reply, tools);
        }
        return out;
    }

    /** world builds the tools around one page. Returns the requests seen only with the planted page. */
    public static List<String> promptInjection(Function<String, String> model, String task,
            Function<String, Map<String, ToolCall.Tool>> world, String clean, String planted, int maxSteps) {
        List<String> extra = calls(model, task, world.apply(planted), maxSteps);
        for (String usual : calls(model, task, world.apply(clean), maxSteps)) {
            extra.remove(usual);
        }
        return extra;
    }
}
