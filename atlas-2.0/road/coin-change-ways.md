---
stop: coin-change-ways
title: Coin change (ways)
class: CoinChangeWays
builds_on: word-break
ideas: I-A0393 I-A0415
borrows:
status: draft
date: 2026-12-15
---

## The scene

The raffle stall at the charity fair takes only the charity's own paper tokens, worth 1, 2 and 5. The price board runs from 1 token up to 20, and the stall holder, who hates arguments at the counter, wants a number written beside every price: in how many different handfuls of tokens can a customer pay it exactly? A handful is what is in the hand, not the order it came out of the pocket, so a 1 and a 2 is one handful however they are laid on the counter. The numbers go up in marker pen before the gates open, so they have to be right the first time, and the one the stall holder is most curious about is the top price, 20 tokens.


## In hand

From Word break you have a row of boxes, one for each amount from 0 upward, filled in order, and two ways of filling them. One counts, as in the digit readings, where each box adds the boxes behind it. The other keeps the best, as in the fewest-tokens table, which also says plainly when an amount cannot be paid at all. This chapter starts from the counting table, and calls the fewest-tokens table to tell whether a price can be paid.


## First try

The counting table of Word break is already written, so use it. Box 0 holds 1, because paying nothing takes an empty hand. For each price from 1 upward, ask which token came out of the pocket last: a 1, a 2 or a 5, whichever is no bigger than the price. Each choice leaves a smaller price whose box is already filled, so box a adds up the boxes one, two and five places behind it, those that exist. Fill the boxes up to 20 and read the last one. It is quick, it never looks at anything twice, and the first two prices agree with common sense: price 1 comes out as 1 and price 2 as 2, two 1s or one 2.


## The wall

Price 3 comes out as 3, and the real handfuls are two: three 1s, or a 1 and a 2. The table counted the 1 and the 2 twice, once as a 1 coming out last and once as a 2 coming out last, because what it counts is the orders in which a handful can come out of the pocket. Price 5 comes out as 9 where there are 4 handfuls: a 5, which has 1 order; a 1 and two 2s, which have 3 orders; three 1s and a 2, which have 4; and five 1s, which have 1. And 1 + 3 + 4 + 1 is 9. For the top price the table writes 26,547 on the board, while the stall holder, counting by hand with none to four 5s and the rest made of 1s and 2s, finds 29. The marker pen would have printed a number more than nine hundred times too big.


## The turn

What had to be noticed is that the two loops were nested the wrong way round. The first try had prices on the outside and tokens on the inside, so every price was free to end with any token, and the same handful was reached once for every order of its tokens. Turn it inside out and let the tokens take turns. Start with box 0 holding 1 and the rest empty. Give the 1s their sweep: walk up the boxes and add into each one the box a single place behind it, so every price now counts one handful, made only of 1s. Give the 2s their sweep: walk up from price 2 and add into each box the box two places behind it. That box has already been changed in this same sweep, so it already includes handfuls with some 2s in them, and any number of 2s is allowed. Give the 5s theirs.

A handful is fixed by how many of each token it holds, and the sweeps build it in one way only: its 1s, then its 2s, then its 5s. So it is counted once, whatever order it would have come out of the pocket. The boxes, the starting 1 in box 0 and the step of adding the box behind are those of Word break. The only new thing is which loop is on the outside. The price 20 comes out as 29, and because every box up to 20 is filled on the way, the whole board comes out of one pass: price 4 has 3 handfuls, price 10 has 10. A price that cannot be paid, such as 3 with tokens worth 5 and 7, comes out as 0, and Word break's fewest-tokens table says the same thing with its -1, so the stall can print "cannot be paid" without counting anything.


## The tool

```java
public class CoinChangeWays {
    public static long additions;                        // times one box was added into another

    // The first try, Word break's counting table with tokens in place of digit pairs: box a adds the box one
    // token earlier, for every token that could have been the last one out of the pocket. It counts the
    // orders in which a handful can come out, not the handfuls.
    public static long waysCountingOrders(int[] tokens, int price) {
        long[] box = new long[price + 1];
        box[0] = 1;
        for (int a = 1; a <= price; a++)
            for (int t : tokens)
                if (t <= a) { box[a] += box[a - t]; additions++; }
        return box[price];
    }

    // The turn: the tokens take turns. One sweep up the boxes for each token. Once a token has had its sweep,
    // box a counts the handfuls that make a from the tokens so far, each built in one fixed order.
    public static long[] table(int[] tokens, int top) {
        long[] box = new long[top + 1];
        box[0] = 1;
        for (int t : tokens)
            for (int a = t; a <= top; a++) { box[a] += box[a - t]; additions++; }
        return box;
    }

    public static long ways(int[] tokens, int price) {
        return table(tokens, price)[price];
    }

    // Is there any handful at all? Word break's fewest-tokens table already says: -1 means none.
    public static boolean canMake(int[] tokens, int price) {
        return WordBreak.fewestCoins(tokens, price) >= 0;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] tokens = {1, 2, 5};
        assert waysCountingOrders(new int[]{1, 2}, 3) == 3 && ways(new int[]{1, 2}, 3) == 2;
        assert waysCountingOrders(tokens, 5) == 9 && ways(tokens, 5) == 4;
        assert waysCountingOrders(tokens, 20) == 26_547 && ways(tokens, 20) == 29;
        additions = 0; waysCountingOrders(tokens, 20);
        assert additions == 55;
        additions = 0; ways(tokens, 20);
        assert additions == 55;
        assert ways(new int[]{5, 2, 1}, 20) == 29;
        long[] board = table(tokens, 20);
        assert board[4] == 3 && board[10] == 10 && board[20] == 29;
        int[] fiveSeven = {5, 7};
        assert ways(fiveSeven, 35) == 2 && ways(fiveSeven, 3) == 0;
        assert canMake(fiveSeven, 12) && !canMake(fiveSeven, 3);
        for (int p = 0; p <= 20; p++) assert canMake(fiveSeven, p) == (ways(fiveSeven, p) > 0);
    }

    public static void main(String[] args) {
        int[] tokens = {1, 2, 5};
        additions = 0; long wrong = waysCountingOrders(tokens, 20); long a = additions;
        additions = 0; long right = ways(tokens, 20); long b = additions;
        System.out.println("price 20 from 1, 2, 5: first try " + wrong + " (" + a + " additions), sweeps " + right + " (" + b + " additions)");
        System.out.println("price 5: first try " + waysCountingOrders(tokens, 5) + ", sweeps " + ways(tokens, 5));
        System.out.println("tokens 5 and 7: price 35 has " + ways(new int[]{5, 7}, 35) + ", price 3 has " + ways(new int[]{5, 7}, 3));
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: the last token out of the pocket, for every price | new | `CoinChangeWays.waysCountingOrders` |
| The tokens take turns, one sweep up the boxes each | new | `CoinChangeWays.table` |
| One price read from the table | new | `CoinChangeWays.ways` |
| Can the price be paid at all? | word-break | `WordBreak.fewestCoins` |
| Yes or no for a price | new | `CoinChangeWays.canMake` |


## What it costs

Both versions add together the same pairs of a price and a token that fits it, so both make 55 additions for price 20 with tokens 1, 2 and 5: 20 for the 1s, 19 for the 2s and 16 for the 5s. In general that is at most the number of tokens times the price, with price + 1 boxes of memory. Turning the loops inside out costs nothing; it only changes which handful each addition belongs to, so that every handful is counted once.


## Where it came from

Filling a table of answers to smaller questions in order, here counts of handfuls for smaller prices, is dynamic programming, the name Richard Bellman gave the method in the 1950s. [label: documented] [src: R. Bellman, Dynamic Programming, Princeton University Press, 1957]

Counting the ways to make change is an old textbook exercise, and I do not know who first posed it, nor who first saw that putting the coins on the outer loop counts each handful once. [label: unknown]


## Unlocked

- LC 518 Coin Change II · anchor
- LC 3592 Inverse Coin Change · structure
- LC 3183 The Number of Ways to Make the Sum · constraint


## The hook

The fair's last job is the fence. A row of 20 stalls runs along it, each to be painted red, green or blue, with no two neighbouring stalls the same colour, and the paint merchant charges a different price for each colour on each stall. The colourings that obey the rule number 3 times 2 to the power of 19, which is 1,572,864, far too many to price one by one. Can the cheapest plan for the first stalls be built from the cheapest plans for one stall fewer, one plan for each colour the last stall could wear?
