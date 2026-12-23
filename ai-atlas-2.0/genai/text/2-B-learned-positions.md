<!-- V2 · 2026-12-23 15:19 CST -->
# B-learned-positions · Learned position vectors

Layer 2 · level 7 · keep or derive: DERIVE

## The pressure

Fixed waves are one guess about what a model needs to know of a place. The data may prefer another mark, and a fixed formula cannot adapt.

## The block

**Picture.** A second table beside the token table: one row for place 0, one for place 1, and so on. Each row is added to the token that sits there.

**Rule.** `X'[p] = X[p] + T[p]` where T: (L × d) is trained with the model and L is the longest input.

**Cost.** L·d weights and n·d additions.

**Breaks when.** the input is longer than L: there is no row, and the class refuses.

**Unlocks.** nothing in this book yet.

## Logic, Fact and Story

**Logic** Derive it from B-positional-encoding: keep the addition and replace the computed table by weights. Looking up row p is ai/B-embedding-lookup, so the rows get gradients like token rows. What is gained is freedom in the marks; what is lost is any answer for place L and beyond, and rows rarely reached in training get few updates.

**Fact** none.

**Story** [label: documented] A 2017 convolutional translation model added a learned vector for each absolute position, and removing them lowered its score only slightly [src: src-gehring-2017].

## In numbers

A table for L = 1024 places at d = 768 holds 786432 weights (drill DR-L2a-008), and place 1024, counted from 0, has no row.

## In code

Uses: `PositionalEncoding`

```java
package atlas;

/** A table with one trained vector per position, added to the token vectors. */
public class LearnedPositions {
    /** table is (maxLength x d); a longer input has no row and is refused. */
    public static double[][] learnedPositions(double[][] x, double[][] table) {
        return PositionalEncoding.add(x, table);
    }
}
```

## On the shelf

`torch.nn.Embedding` indexed by position.

## Referee

`BkLearnedPositions`: each row is token plus table row, exactly; exact gradients reach used rows only; longer inputs are refused, place 1024 included; the page weight count.
