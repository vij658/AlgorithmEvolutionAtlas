// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Map;
import java.util.function.Function;

/** The model only writes a request; the program checks it and does the work. */
public class ToolCall {
    /** fields are the schema of the arguments; run is the only code that acts. */
    public static final class Tool {
        public final String[][] fields;
        public final Function<Map<String, Object>, String> run;

        public Tool(String[][] fields, Function<Map<String, Object>, String> run) {
            this.fields = fields;
            this.run = run;
        }
    }

    /** request is a record such as {"tool":"add","a":2,"b":3}. A bad one runs nothing and returns why. */
    public static String toolCall(String request, Map<String, Tool> tools) {
        try {
            Map<String, Object> args = StructuredOutput.parse(request);
            Object name = args.remove("tool");
            Tool tool = tools.get(name);
            if (tool == null) {
                return "error: no tool named " + name;
            }
            StructuredOutput.check(args, tool.fields);
            return tool.run.apply(args);
        } catch (RuntimeException e) {
            return "error: " + e.getMessage();
        }
    }
}
