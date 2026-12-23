<!-- V1 · 2026-12-23 15:45 CST -->
# B-context-or-retrieval · Long input against search

Layer 6 · level 17 · keep or derive: KEEP

## The pressure

A window that holds a whole manual invites skipping the search: put everything in. Then every question pays to read every page again.

## The block

**Picture.** Carry the whole library to each question, or keep it on the shelf and fetch five pages. Carrying is simple and dear; fetching needs a catalogue that must be kept up to date.

**Rule.** `long = calls·(D + q)·t`; `search = calls·((k·p + q)·t + s) + changed·i` with D corpus tokens, q question tokens, k passages of p tokens, t the price of an input token, s of a search, i of indexing a changed token. Retrieve if D + q exceeds the window or long > search. Break-even: `D* = k·p + (calls·s + changed·i) / (calls·t)`.

**Cost.** the sum itself is free; the two bills are what is compared, over the same period.

**Breaks when.** the answer needs the whole corpus at once, such as counting every mention: no k passages will do. Cached input prices also change t.

**Unlocks.** B-context-compaction.

## Logic, Fact and Story

**Logic** Long input grows with D times the number of calls. Search grows with k·p, which does not depend on D, plus upkeep that grows with how much changes. So a small, rarely asked corpus favours the long input, and a large or busy one favours search. Price per token comes from B-cost-per-token. Price is not the only test: quality over a very long input has to be measured too.

**Fact** F-S2-007, as of 2026-12-23: Liu and others found that models use relevant text best at the start or end of a long input and worst in the middle.

**Story** [label: documented] In 2023 Liu and others moved the one useful document around inside a long input and saw accuracy sag when it sat in the middle [src: src-liu-2023].

## In numbers

Take calls = 1,000, k = 5, p = 400, t = 1, s = 200, changed = 50,000 and i = 0.1, in the same price unit. Then D* = 2,000 + 205 = 2,205 tokens (drill DR-L6b-006). A corpus of 2,204 tokens is cheaper to send whole; 2,206 is cheaper to search.

## In code

Uses: `CostPerToken`

```java
package atlas;

/** Send all of it on every call, or search and send a few passages: compare the bill of a period. */
public class ContextOrRetrieval {
    /** calls x (corpus + question) tokens. */
    public static double longInput(double calls, double corpus, double question, double tokenPrice) {
        return calls * (corpus + question) * tokenPrice;
    }

    /** calls x (k passages of p tokens + question), plus each search, plus re-indexing what changed. */
    public static double retrieval(double calls, int k, double p, double question, double tokenPrice,
            double searchPrice, double changed, double indexPrice) {
        return calls * ((k * p + question) * tokenPrice + searchPrice) + changed * indexPrice;
    }

    /** The corpus size at which the two bills are equal. */
    public static double breakEven(double calls, int k, double p, double tokenPrice, double searchPrice,
            double changed, double indexPrice) {
        return k * p + (calls * searchPrice + changed * indexPrice) / (calls * tokenPrice);
    }

    /** True means retrieve: the corpus does not fit the window, or the long input costs more. */
    public static boolean contextOrRetrieval(double window, double calls, double corpus, int k, double p,
            double question, double tokenPrice, double searchPrice, double changed, double indexPrice) {
        return corpus + question > window
                || longInput(calls, corpus, question, tokenPrice)
                > retrieval(calls, k, p, question, tokenPrice, searchPrice, changed, indexPrice);
    }

    /** The price of one input token, from the machine that serves it. */
    public static double tokenPrice(double pricePerSecond, int b, double f, double c, double busy) {
        return CostPerToken.costPerToken(pricePerSecond, b, f, c, busy);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: see aws/B-cost-levers.

## Referee

none: cited
