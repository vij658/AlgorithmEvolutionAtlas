// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/** One key, one effect: a repeat gets the first answer back and nothing happens again. */
public class RepeatSafeAction {
    /** done maps a key to {request, answer}. It must live where the effect lives, and outlive the loop. */
    public static ToolCall.Tool repeatSafeAction(ToolCall.Tool tool, Map<String, String[]> done) {
        String[][] fields = Arrays.copyOf(tool.fields, tool.fields.length + 1);
        fields[tool.fields.length] = new String[] {"key", "text"};
        return new ToolCall.Tool(fields, args -> {
            Map<String, Object> rest = new LinkedHashMap<>(args);
            String key = (String) rest.remove("key");
            String request = StructuredOutput.write(rest);
            synchronized (done) {
                String[] before = done.get(key);
                if (before != null) {
                    return before[0].equals(request) ? before[1] : "error: key used for another request";
                }
                String answer = tool.run.apply(rest);
                done.put(key, new String[] {request, answer});
                return answer;
            }
        });
    }
}
