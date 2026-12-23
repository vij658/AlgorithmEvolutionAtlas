// V1 · 2026-12-23 16:04 CST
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
