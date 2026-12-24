// V1 · 2026-12-23 16:05 CST
package atlas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/** The model gets only the tools of this task, and nothing leaves for an address outside the list. */
public class NarrowPermissions {
    /** An argument named "to" marks a tool that sends: its address is checked, then a person is asked. */
    public static Map<String, ToolCall.Tool> narrowPermissions(Map<String, ToolCall.Tool> all,
            Set<String> granted, Set<String> destinations, Predicate<String> ask) {
        Map<String, ToolCall.Tool> out = new LinkedHashMap<>();
        for (String name : granted) {
            ToolCall.Tool tool = all.get(name);
            ToolCall.Tool gated = ApprovalGate.approvalGate(name, tool, args -> args.containsKey("to"), ask);
            out.put(name, new ToolCall.Tool(tool.fields, args -> {
                if (args.containsKey("to") && !destinations.contains(String.valueOf(args.get("to")))) {
                    return "error: address not allowed";
                }
                return gated.run.apply(args);
            }));
        }
        return out;
    }

    /** Ways for something read to leave: each reading tool with each address. */
    public static long leakPaths(int readingTools, int addresses) {
        return (long) readingTools * addresses;
    }
}
