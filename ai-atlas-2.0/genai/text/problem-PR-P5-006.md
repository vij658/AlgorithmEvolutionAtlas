<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-006 · Four slots, eight answers, and a cache that must not run out

## The ask

Eight requests arrive in order with answers of 300, 20, 40, 60, 30, 50, 10 and 290 tokens. The machine has four slots. How many steps do fixed batches of four take, against refilling a slot as soon as it frees? Then: four requests will end at 1300, 1020, 1040 and 1060 tokens. How many slots does a cache of pages of 16 tokens use, against reserving the longest length, 4096, for each? Last: with 32 layers, 8 key-value heads of width 128, two bytes a number and a cache budget of a billion bytes, how many requests of 1000 prompt and up to 1000 answer tokens can enter safely?

## The walk

B-static-batching runs a group together until its longest answer ends. B-continuous-batching lets a finished request leave after any step and a waiting one take its slot. B-paged-cache hands out the cache in small pages as tokens arrive. B-serving-admission lets a request in only when the most cache it could ever need is free.

## The answer

```java
import atlas.*;
import java.util.Arrays;

public class BatchesAndPages {
    public static void main(String[] args) {
        int[] lengths = {300, 20, 40, 60, 30, 50, 10, 290};
        System.out.println(StaticBatching.steps(lengths, 4) + " " + StaticBatching.usefulShare(lengths, 4));
        System.out.println(ContinuousBatching.steps(lengths, 4) + " " + ContinuousBatching.usefulShare(lengths, 4));
        System.out.println(Arrays.toString(ContinuousBatching.continuousBatching(lengths, 4)));
        long[] tokens = {1300, 1020, 1040, 1060};
        System.out.println(PagedCache.pagedSlots(tokens, 16) + " " + 4L * 4096);
        PagedCache pages = PagedCache.pagedCache(4, 16);
        int a = pages.open(), b = pages.open();
        for (int i = 0; i < 40; i++) pages.append(a);
        for (int i = 0; i < 16; i++) pages.append(b);
        System.out.println(pages.freePages() + " " + pages.append(b) + " " + pages.slot(a, 33));
        pages.release(a);
        System.out.println(pages.freePages());
        ServingAdmission door = new ServingAdmission(1_000_000_000L, 32, 8, 128, 16);
        System.out.println(door.worstBytes(1000, 1000));
        for (int i = 0; i < 10; i++) door.offer(1000, 1000);
        System.out.println(door.offer(10000, 10000) + " " + door.servingAdmission() + " " + door.queued() + " " + door.reserved());
        door.release(0);
        System.out.println(door.servingAdmission() + " " + door.queued());
    }
}
```

Fixed batches take 590 steps, the longest of each group (drill DR-P5-030), and only about 0.339 of the paid slot-steps write a wanted token (drill DR-P5-031). With refill, the program finishes in 350 steps and the share rises to about 0.571 (drill DR-P5-032). The short answers no longer wait for the 300-token one.

Pages of 16 use 4448 slots for the four requests (drill DR-P5-033), against 16384 reserved at the longest length (drill DR-P5-034). The program's tiny cache of four pages shows the danger too: once the first request holds three pages and the second one, the second's next token finds no page, and append returns -1 in the middle of an answer. Releasing the first request gives three pages back.

That failure is what admission prevents. One token's keys and values take 131072 bytes (drill DR-P5-035), so a request that may reach 2000 tokens may need 262144000 bytes (drill DR-P5-036), and the budget holds 3 of them (drill DR-P5-037). The program admits 3, queues 7, refuses outright a request that could never fit, and lets one more in when one finishes. Reserving for the worst case is safe but wasteful when most answers end early; paging plus a smaller reservation trades that waste against the risk of pausing a request.
