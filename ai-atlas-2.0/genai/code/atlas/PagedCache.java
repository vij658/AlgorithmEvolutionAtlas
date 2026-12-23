// V1 · 2026-12-23 15:26 CST
package atlas;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Cache memory cut into pages of equal size; a request takes a page only when it needs one. */
public class PagedCache {
    private final int pageTokens;
    private final Deque<Integer> free = new ArrayDeque<>();
    private final List<List<Integer>> tables = new ArrayList<>();
    private final List<Integer> lengths = new ArrayList<>();

    public PagedCache(int pages, int pageTokens) {
        this.pageTokens = pageTokens;
        for (int p = 0; p < pages; p++) {
            free.add(p);
        }
    }

    public static PagedCache pagedCache(int pages, int pageTokens) {
        return new PagedCache(pages, pageTokens);
    }

    /** A new request with no pages; returns its number. */
    public int open() {
        tables.add(new ArrayList<>());
        lengths.add(0);
        return lengths.size() - 1;
    }

    /** Room for one more token; returns its slot, or -1 when no page is left. */
    public int append(int request) {
        int length = lengths.get(request);
        List<Integer> table = tables.get(request);
        if (length == table.size() * pageTokens) {
            if (free.isEmpty()) {
                return -1;
            }
            table.add(free.remove());
        }
        lengths.set(request, length + 1);
        return slot(request, length);
    }

    /** Where token i of a request lives: its page from the table, then the place inside the page. */
    public int slot(int request, int i) {
        return tables.get(request).get(i / pageTokens) * pageTokens + i % pageTokens;
    }

    public void release(int request) {
        free.addAll(tables.get(request));
        tables.get(request).clear();
        lengths.set(request, 0);
    }

    public int freePages() {
        return free.size();
    }

    public static long pagedSlots(long[] lengths, int pageTokens) {
        long slots = 0;
        for (long n : lengths) {
            slots += (n + pageTokens - 1) / pageTokens * pageTokens;
        }
        return slots;
    }

    /** Bytes of a number of token slots, each as large as one token's keys and values. */
    public static long bytes(long slots, int layers, int kvHeads, int headWidth, int bits) {
        return KvCacheSize.kvCacheSize(layers, kvHeads, headWidth, slots, bits);
    }
}
