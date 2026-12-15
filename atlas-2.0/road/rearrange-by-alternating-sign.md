---
stop: rearrange-by-alternating-sign
title: Rearrange by alternating sign
class: RearrangeByAlternatingSign
builds_on: one-pass-over-the-row index-arithmetic
ideas: I-A0060
borrows:
status: draft
date: 2026-12-15
---

## The scene

The raffle ledger lists money in and money out in the order it happened: 20,000 gifts, written as positive amounts, and 20,000 refunds, written as negative ones, all mixed together. The gifts add up to £5,062,310 and the refunds to £1,049,495. The auditor wants the ledger laid out alternately, a gift and then a refund, starting with a gift, so each refund sits beside a gift for checking. Within each kind the entries must stay in the order they happened, because the auditor reads them as a story.


## In hand

From One pass over the row we have the habit of asking what a single walk can carry forward, so that nothing has to be looked at twice. From Index arithmetic we have position arithmetic: the even places of a row are 0, 2, 4 and so on, the odd places 1, 3, 5, and `IndexArithmetic.interleaveHalves` deals the two halves of a row in turn, place 2i for the first half and 2i + 1 for the second.


## First try

Walk the ledger. At an even place we want a gift, at an odd place a refund. If the entry there has the wrong sign, look further along for the next entry of the right sign, lift it out, shift everything in between up one place, and drop it in. Both kinds keep their order, because nothing ever jumps over an entry of its own kind.


## The wall

On this ledger it takes 1,476,947 moves, because the signs are already fairly mixed: the longest run of one kind is 16 entries. On a telethon night the ledger is 20,000 gifts followed by 20,000 refunds, and every refund has to be shifted past half the gifts. That night costs 200,009,999 moves for 40,000 entries.


## The turn

We know where every entry goes before we move anything. The first gift goes to place 0, the second to place 2, the k-th to place 2k. The first refund goes to place 1, the k-th to place 2k + 1. So keep two write fingers, one stepping through the even places and one through the odd places. Read the ledger once, and send each entry to the finger of its kind, which then steps on by two.

One pass, 40,000 moves, gives the same alternating ledger, every gift on an even place and every refund on an odd one, each kind in its original order. On a small ledger, 3, 1, -2, -5, 2, -4 becomes 3, -2, 1, -5, 2, -4.

Index arithmetic offers a second route with the same result: copy the gifts into the first half of a new row and the refunds into the second half, then let `interleaveHalves` deal them. It works, and costs 80,000 moves, because every entry is written twice. The two write fingers do the dealing as they go.


## The tool

```java
public class RearrangeByAlternatingSign {

    public static long moves;                            // entries written or shifted

    // The first try: walk the ledger; where an entry has the wrong sign for its place,
    // find the next entry of the right sign and shift everything between up one place.
    public static void alternateByShifting(int[] a) {
        for (int i = 0; i < a.length; i++) {
            boolean wantGift = i % 2 == 0;
            if ((a[i] > 0) == wantGift) continue;
            int j = i + 1;
            while ((a[j] > 0) != wantGift) j++;
            int keep = a[j];
            for (int k = j; k > i; k--) {
                a[k] = a[k - 1];
                moves++;
            }
            a[i] = keep;
            moves++;
        }
    }

    // Two passes and the interleave from Index arithmetic: gifts into the first half,
    // refunds into the second, then deal the halves in turn.
    public static int[] alternateBySplitting(int[] a) {
        int[] halves = new int[a.length];
        int g = 0, r = a.length / 2;
        for (int x : a) {
            if (x > 0) halves[g++] = x;
            else halves[r++] = x;
            moves++;
        }
        moves += a.length;
        return IndexArithmetic.interleaveHalves(halves);
    }

    // The turn: one pass with two write fingers. Gifts go to the next even place,
    // refunds to the next odd place, each kind keeping its order.
    public static int[] alternate(int[] a) {
        int[] out = new int[a.length];
        int even = 0, odd = 1;
        for (int x : a) {
            if (x > 0) {
                out[even] = x;
                even += 2;
            } else {
                out[odd] = x;
                odd += 2;
            }
            moves++;
        }
        return out;
    }

    // ---- the checks (not part of the tool)

    static long seed = 2149_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int each = 20_000;
        int[] ledger = new int[2 * each];
        int gifts = each, refunds = each;
        long giftSum = 0, refundSum = 0;
        for (int i = 0; i < ledger.length; i++) {
            if (next(gifts + refunds) < gifts) {
                ledger[i] = 5 * (1 + next(100));
                giftSum += ledger[i];
                gifts--;
            } else {
                ledger[i] = -5 * (1 + next(20));
                refundSum += ledger[i];
                refunds--;
            }
        }
        int longestRun = 0, run = 0;
        for (int i = 0; i < ledger.length; i++) {
            run = i > 0 && (ledger[i] > 0) == (ledger[i - 1] > 0) ? run + 1 : 1;
            longestRun = Math.max(longestRun, run);
        }
        moves = 0;
        int[] fast = alternate(ledger);
        long fastMoves = moves;
        moves = 0;
        int[] split = alternateBySplitting(ledger);
        long splitMoves = moves;
        int[] slow = new int[ledger.length];
        for (int i = 0; i < ledger.length; i++) slow[i] = ledger[i];
        moves = 0;
        alternateByShifting(slow);
        long slowMoves = moves;
        boolean same = true, alternates = true;
        for (int i = 0; i < ledger.length; i++) {
            same &= fast[i] == slow[i] && fast[i] == split[i];
            alternates &= (fast[i] > 0) == (i % 2 == 0);
        }
        int[] night = new int[2 * each];
        for (int i = 0; i < night.length; i++) night[i] = i < each ? 10 : -10;
        moves = 0;
        alternateByShifting(night);
        long nightMoves = moves;
        int[] small = alternate(new int[]{3, 1, -2, -5, 2, -4});
        assert giftSum == 5_062_310 && refundSum == -1_049_495 && longestRun == 16;
        assert fastMoves == 40_000 && splitMoves == 80_000 && slowMoves == 1_476_947 && same && alternates;
        assert nightMoves == 200_009_999L;
        assert small[0] == 3 && small[1] == -2 && small[2] == 1 && small[3] == -5 && small[4] == 2 && small[5] == -4;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: shift the next right entry into place | new | `RearrangeByAlternatingSign.alternateByShifting` |
| Split into halves, then deal them | new | `RearrangeByAlternatingSign.alternateBySplitting` |
| Deal two halves in turn | index-arithmetic | `IndexArithmetic.interleaveHalves` |
| One pass, a write finger for even places and one for odd | new | `RearrangeByAlternatingSign.alternate` |


## What it costs

One read and one write per entry, and a second row of the same length to write into. The shifting first try needs no second row, but costs up to about n squared over eight moves when one kind comes in a block. Keeping each kind's order is what forces either the extra row or the shifting.


## Where it came from

Placing items by computing their final index from a counter, with one write position per class, is a common programming idiom with no known source. It is the same move a stable counting sort makes when it writes each item to the next free place for its key. [label: folklore]


## Unlocked

- LC 2149 Rearrange Array Elements by Sign · anchor


## The hook

The raffle drum holds balls of 60 colours, and last night it was spun 100,000 times, each colour going back in after it was called. The sponsor wants to give a prize for the longest run of consecutive draws in which no colour came up twice. Checking every run from every starting draw means looking back over the whole run each time. Is there a way to slide along the draws once and always know the longest run so far?
