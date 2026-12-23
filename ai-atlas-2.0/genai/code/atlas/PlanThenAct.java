// V1 · 2026-12-23 16:04 CST
package atlas;

import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/** Ask for all the requests at once, run them in order, and ask again only when one fails. */
public class PlanThenAct {
    /**
     * A reply is either "Answer: ..." or a plan with one request per line. shrink is applied to the history
     * after each step (x -> x keeps everything). Ends with "stopped: ..." when a limit is reached.
     */
    public static String planThenAct(Function<String, String> model, String task,
            Map<String, ToolCall.Tool> tools, int maxPlans, int maxSteps, UnaryOperator<String> shrink) {
        String history = "";
        int steps = 0;
        for (int plan = 0; plan < maxPlans; plan++) {
            String reply = AgentLoop.decide(model, task, history);
            if (reply.startsWith(WorkedSteps.MARK)) {
                return WorkedSteps.result(reply);
            }
            for (String request : reply.split("\n")) {
                if (steps++ >= maxSteps) {
                    return "stopped: steps";
                }
                history = AgentLoop.observe(history, request, tools);
                boolean failed = history.startsWith("result: error: ",
                        history.lastIndexOf("\nresult: ") + 1);
                history = shrink.apply(history);
                if (failed) {
                    break;
                }
            }
        }
        return "stopped: plans";
    }
}
