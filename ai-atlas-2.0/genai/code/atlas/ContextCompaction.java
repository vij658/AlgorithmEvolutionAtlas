// V1 · 2026-12-23 16:04 CST
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** Keep the newest steps word for word, replace the older ones by a summary that may not lose the facts. */
public class ContextCompaction {
    /** A history cut before every "call: " line; an earlier summary is its own first part. */
    public static List<String> steps(String history) {
        List<String> out = new ArrayList<>();
        for (String part : history.split("(?m)^(?=call: )")) {
            if (!part.isEmpty()) {
                out.add(part);
            }
        }
        return out;
    }

    /** must holds texts the program knows are still needed; one that the summary drops is appended. */
    public static String contextCompaction(String history, int keep, Function<String, String> summarise,
            ToIntFunction<String> count, int limit, String[] must) {
        if (count.applyAsInt(history) <= limit) {
            return history;
        }
        List<String> parts = steps(history);
        int cut = Math.max(0, parts.size() - keep);
        String old = String.join("", parts.subList(0, cut));
        String summary = summarise.apply(old).replace("\r", "\\r").replace("\n", "\\n");
        for (String fact : must) {
            if (old.contains(fact) && !summary.contains(fact)) {
                summary += " | " + fact;
            }
        }
        String out = "summary: " + summary + "\n" + String.join("", parts.subList(cut, parts.size()));
        if (count.applyAsInt(out) > limit) {
            throw new IllegalStateException("still too long after compaction");
        }
        return out;
    }

    /** Input tokens saved over the calls that remain: carry it all, or read it once and carry less. */
    public static double saved(double calls, double history, double after, double rest) {
        double carry = ContextOrRetrieval.longInput(calls, history, rest, 1);
        double compact = ContextOrRetrieval.longInput(1, history, rest, 1)
                + ContextOrRetrieval.longInput(calls, after, rest, 1);
        return carry - compact;
    }
}
