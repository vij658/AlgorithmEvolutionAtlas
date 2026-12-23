<!-- V2 · 2026-12-23 15:37 CST -->
# B-paged-cache · Cache in small pages

Layer 5 · level 13 · keep or derive: DERIVE

## The pressure

A server reserves room for 4096 tokens for each request. Four requests of 100, 900, 2000 and 50 tokens use under a fifth of what they hold, and a fifth request is turned away.

## The block

**Picture.** Cut the memory into equal small pages. Each request keeps a list of the pages it owns and takes a new one only when the last is full.

**Rule.** `slot(i) = table[i / s]·s + i mod s` with s tokens per page. A request of n tokens holds `ceil(n / s)` pages.

**Cost.** At most s − 1 empty slots per request, plus one table entry per page. Attention follows the table instead of one straight block.

**Breaks when.** no page is free while requests are still growing: one of them must be paused, dropped or recomputed. A program sees this as a failed append.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derive it from B-kv-cache-size. The bytes per token are fixed, but the final length is unknown when a request starts. Reserving the maximum wastes the difference; growing one contiguous block means copying. Fixed pages need neither: any free page fits any request, so no gap is too small to use. This is how operating systems page memory.

**Fact** F-S1-067: Kwon and others measured that in earlier serving systems only about 20 to 38 percent of reserved cache memory held real token states, as of 2026-12-23. F-A0-009: PagedAttention stores keys and values in pages that need not be contiguous, in the manner of virtual memory, as of 2026-12-23.

**Story** [label: documented] Kwon and others built this into the vLLM serving system in 2023 [src: src-kwon-2023].

## In numbers

The four requests fill 3050 of 16384 reserved slots, a share of 0.186 (drill DR-L5a-018). With pages of 16 tokens they hold 3088 slots and use 0.988 of them (drill DR-L5a-019): 404750336 bytes instead of 2147483648, at the 8-head shape of B-kv-cache-size.

## In code

Uses: `KvCacheSize`

```java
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
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkPagedCache`: random requests opened, grown and released against a record of who owns each slot; a failed append only when no page is free; waste under one page each; the page numbers.
