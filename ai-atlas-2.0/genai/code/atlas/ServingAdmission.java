// V1 · 2026-12-23 15:34 CST
package atlas;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/** A request enters only when the cache it may come to need is free. */
public class ServingAdmission {
    private final long budget;
    private final long bytesPerToken;
    private long reserved = 0;
    private int next = 0;
    private final ArrayDeque<int[]> waiting = new ArrayDeque<>();
    private final Map<Integer, Long> running = new HashMap<>();

    public ServingAdmission(long budget, int layers, int kvHeads, int headWidth, int bits) {
        this.budget = budget;
        this.bytesPerToken = KvCacheSize.kvCacheSize(layers, kvHeads, headWidth, 1, bits);
    }

    /** The most cache a request can ever hold: its prompt and the longest answer allowed. */
    public long worstBytes(int prompt, int maxNew) {
        return (long) (prompt + maxNew) * bytesPerToken;
    }

    /** Queue a request and return its number, or -1 if it could never fit. */
    public int offer(int prompt, int maxNew) {
        if (worstBytes(prompt, maxNew) > budget) {
            return -1;
        }
        waiting.add(new int[] {next, prompt, maxNew});
        return next++;
    }

    /** Admit from the head of the queue while the worst case still fits; returns how many entered. */
    public int servingAdmission() {
        int entered = 0;
        while (!waiting.isEmpty() && reserved + worstBytes(waiting.peek()[1], waiting.peek()[2]) <= budget) {
            int[] r = waiting.remove();
            running.put(r[0], worstBytes(r[1], r[2]));
            reserved += worstBytes(r[1], r[2]);
            entered++;
        }
        return entered;
    }

    public void release(int request) {
        Long bytes = running.remove(request);
        if (bytes != null) {
            reserved -= bytes;
        }
    }

    public long reserved() {
        return reserved;
    }

    public int queued() {
        return waiting.size();
    }
}
