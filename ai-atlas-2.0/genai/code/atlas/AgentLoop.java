// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Map;
import java.util.function.Function;

/** Ask, run what was asked, append what happened, ask again. */
public class AgentLoop {
    /** The model reads the task and everything so far as one sequence. */
    public static String decide(Function<String, String> model, String task, String history) {
        return FlatInput.flatInput(model, "task: " + oneLine(task) + "\n", history);
    }

    /** Runs the request and adds both lines. A result cannot start a line of its own. */
    public static String observe(String history, String request, Map<String, ToolCall.Tool> tools) {
        String result = ToolCall.toolCall(request, tools);
        return history + "call: " + oneLine(request) + "\nresult: " + oneLine(result) + "\n";
    }

    private static String oneLine(String s) {
        return s.replace("\r", "\\r").replace("\n", "\\n");
    }

    /** Ends only when the model writes "final: ..."; B-step-budget is what makes it end regardless. */
    public static String agentLoop(Function<String, String> model, String task, Map<String, ToolCall.Tool> tools) {
        String history = "";
        while (true) {
            String reply = decide(model, task, history);
            if (reply.startsWith("final: ")) {
                return reply.substring(7);
            }
            history = observe(history, reply, tools);
        }
    }
}
