// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

/** A tool that asks a person before it acts, showing the very arguments it will act on. */
public class ApprovalGate {
    /** harmful decides in code which calls need a person; ask returns true only for a clear yes. */
    public static ToolCall.Tool approvalGate(String name, ToolCall.Tool tool,
            Predicate<Map<String, Object>> harmful, Predicate<String> ask) {
        return new ToolCall.Tool(tool.fields, args -> {
            Map<String, Object> frozen = Collections.unmodifiableMap(new LinkedHashMap<>(args));
            if (harmful.test(frozen)) {
                String shown = name + " " + StructuredOutput.write(frozen);
                if (!ask.test(shown)) {
                    return "error: not approved: " + shown;
                }
            }
            return tool.run.apply(frozen);
        });
    }
}
