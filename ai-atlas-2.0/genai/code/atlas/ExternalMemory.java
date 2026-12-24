// V1 · 2026-12-23 16:04 CST
package atlas;

import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** Write every step down outside the history, then search the notes when something is needed again. */
public class ExternalMemory {
    /** One note per call; a newer result of the same call replaces the older one. */
    public static void write(Map<String, String> notes, String history) {
        for (String step : ContextCompaction.steps(history)) {
            if (step.startsWith("call: ")) {
                notes.put(step.substring(0, step.indexOf('\n')), step.trim().replace('\n', ' '));
            }
        }
    }

    /** Save first, shrink second: what the summary drops can still be found. */
    public static String externalMemory(Map<String, String> notes, String history, int keep,
            Function<String, String> summarise, ToIntFunction<String> count, int limit, String[] must) {
        write(notes, history);
        return ContextCompaction.contextCompaction(history, keep, summarise, count, limit, must);
    }

    /** The k notes that share the rarest words with the query, numbered for the next input. */
    public static String recall(Map<String, String> notes, String query, int k) {
        String[] all = notes.values().toArray(new String[0]);
        int[] ids = HybridRetrieval.keywordRanking(all, query, k);
        return RetrievalAugmentedGeneration.numbered(all, ids);
    }
}
