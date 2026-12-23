// V1 · 2026-12-23 15:36 CST
import atlas.PagedCache;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: a plain record of which request owns each slot's page and where every live token was put.
// 1. Random opens, appends and releases: slot = page * s + i mod s, never two tokens in one slot, a token never
// moves, a request holds ceil(n / s) pages, at most s - 1 empty, and append fails only when a new page is needed
// and none is free. 2. pagedSlots by filling pages one at a time. 3. Page: 3050 of 16384, 3088, 0.186, 0.988,
// 404750336 and 2147483648 bytes. Left out: the cost of reading through the table.
public class BkPagedCache {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-paged-cache " + what);
            System.exit(1);
        }
        checks++;
    }


    public static void main(String[] args) {
        Random r = new Random(12345L);
        int failures = 0;
        for (int trial = 0; trial < 1500; trial++) {
            int pages = 1 + r.nextInt(8), s = 1 + r.nextInt(5);
            PagedCache cache = PagedCache.pagedCache(pages, s);
            List<List<Integer>> where = new ArrayList<>();
            int[] owner = new int[pages];
            java.util.Arrays.fill(owner, -1);
            for (int step = 0; step < 150; step++) {
                int op = r.nextInt(12);
                if (where.isEmpty() || op == 0) {
                    check(cache.open() == where.size(), "request number");
                    where.add(new ArrayList<>());
                    continue;
                }
                int q = r.nextInt(where.size());
                List<Integer> slots = where.get(q);
                if (op == 1) {
                    cache.release(q);
                    slots.clear();
                    for (int p = 0; p < pages; p++) {
                        owner[p] = owner[p] == q ? -1 : owner[p];
                    }
                } else {
                    int free = 0;
                    for (int p : owner) {
                        free += p < 0 ? 1 : 0;
                    }
                    boolean needs = slots.size() % s == 0;
                    int got = cache.append(q);
                    check((got < 0) == (needs && free == 0), "failed append");
                    if (got < 0) {
                        failures++;
                    } else {
                        if (needs) {
                            check(owner[got / s] < 0 && got % s == 0, "a new page was not free");
                            owner[got / s] = q;
                        } else {
                            check(got / s == slots.get(slots.size() - 1) / s, "same page");
                        }
                        check(got % s == slots.size() % s && got < pages * s, "place in page");
                        for (List<Integer> other : where) {
                            check(!other.contains(got), "slot used twice");
                        }
                        slots.add(got);
                    }
                }
                int held = 0;
                for (int k = 0; k < where.size(); k++) {
                    int mine = 0;
                    for (int p : owner) {
                        mine += p == k ? 1 : 0;
                    }
                    int n = where.get(k).size();
                    check(mine == (n + s - 1) / s && mine * s - n <= s - 1, "pages held");
                    held += mine;
                    for (int i = 0; i < n; i++) {
                        check(cache.slot(k, i) == where.get(k).get(i), "a token moved");
                    }
                }
                check(cache.freePages() == pages - held, "free pages");
            }
        }
        check(failures > 1000, "full cache reached " + failures);
        long[] page = {100, 900, 2000, 50};
        for (int s = 1; s <= 64; s++) {
            long slots = 0;
            for (long n : page) {
                long room = 0;
                while (room < n) {
                    room += s;
                }
                slots += room;
            }
            check(PagedCache.pagedSlots(page, s) == slots, "paged slots " + s);
        }
        long used = 100 + 900 + 2000 + 50, held = PagedCache.pagedSlots(page, 16), reserved = 4 * 4096;
        long paged = PagedCache.bytes(held, 32, 8, 128, 16), whole = PagedCache.bytes(reserved, 32, 8, 128, 16);
        check(used == 3050 && reserved == 16384 && held == 3088 && Math.round(1000.0 * used / reserved) == 186
                && Math.round(1000.0 * used / held) == 988 && paged == 404750336L && whole == 2147483648L
                && used * 5 < reserved, "page " + held + " " + paged + " " + whole);
        System.out.println("OK B-paged-cache checks=" + checks);
        if (args.length > 0) {
            System.out.println("failed appends " + failures);
        }
    }
}
