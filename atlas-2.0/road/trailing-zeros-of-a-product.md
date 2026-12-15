---
stop: trailing-zeros-of-a-product
title: Trailing zeros of a product
class: TrailingZerosOfAProduct
builds_on: sieve
ideas: I-W0032
borrows:
status: draft
date: 2026-12-15
---

## The scene

Head office has a statistician, and the statistician has a habit. Every year she takes the size of every order the warehouse shipped, 1,000 orders this year, from a single pallet to a few hundred, and multiplies them all together. Nobody downstairs knows what the number is for. This year she has asked the accountant for only one thing about it: how many zeros it ends in.

The accountant has a feeling the answer should not need the whole number. The product of a thousand order sizes runs to thousands of digits, and the question is about the last few of them.

## In hand

From A row for every digit you have long multiplication on numbers written as text, `LongMultiplication.multiply`, which can multiply numbers of any length, one row of digit products for every digit. From Cross off the multiples you have the primes, `Sieve.primesUpTo`, and the idea that every whole number is built from primes multiplied together. From Carry the one you have positional notation: a zero at the end of a number means the number is a multiple of ten.

## First try

Multiply it out. Start with "1", multiply in each order size with long multiplication, and when the product is done, count the zeros at its right-hand end. Every step is something you already know how to do, and for the first few dozen orders the product is short and the multiplication quick.

## The wall

The product does not stay short. After all 1,000 orders it is 2,173 digits long, and building it took 2,770,604 digit products, to find that it ends in 247 zeros, most of them spent on digits far to the left of the ones the question is about. Head office also keeps a bigger version, the product of every whole number from 1 to 10,000, which has 35,660 digits, and the multiplying grows with the square of the length: each new factor is multiplied into a longer and longer number.

Throwing away the left-hand digits to save work does not help either. The zeros at the end depend on every factor, and a product cut short at the left no longer has the right ending once the next factor's carries come through.

## The turn

Ask what a zero at the end is. A number ends in a zero exactly when it is a multiple of ten, and in k zeros when it is a multiple of ten to the power k. Ten is 2 × 5, and by the sieve's picture of numbers, a number's factors are a bag of primes. So the product has a factor of ten for every pair of a 2 and a 5 in the bags of all its pieces together, and no more: a 3 or a 7 can never make a zero.

So do not multiply anything. For each order size, count how many times 2 divides it and how many times 5 divides it, and add those counts up across the year. The zeros at the end of the product are the smaller of the two totals, because every zero needs one of each. Fives are usually the rarer, which is why for a long product of ordinary numbers it is mostly the fives that you are counting.

The product of every number from 1 to n, the number of ways to put n pallets in a row from Permutations, has an even quicker count. Every fifth number brings a 5, every twenty-fifth brings a second one, every 125th a third, and so on, and the 2s are always more plentiful. So the zeros at the end of the product of 1 to 1,000 are 200 + 40 + 8 + 1 = 249, found in four divisions.

On a grid of numbers the same counting works along paths: keep, for each row and each column, running totals of the 2s and the 5s, and any straight stretch's 2s and 5s are two subtractions away.

## The tool

```java
public class TrailingZerosOfAProduct {
    public static long steps;                          // divisions made, so we can count the work

    // The first try: multiply everything out with long multiplication, then count the zeros at the end.
    public static int zerosByMultiplying(int[] sizes) {
        String product = "1";
        for (int s : sizes) product = LongMultiplication.multiply(product, String.valueOf(s));
        int z = 0;
        while (z < product.length() - 1 && product.charAt(product.length() - 1 - z) == '0') z++;
        return z;
    }

    // Which primes divide ten? Only two of them, from the sieve's list.
    public static int[] primesOfTen() {
        int[] small = Sieve.primesUpTo(10);
        int n = 0;
        for (int p : small) if (10 % p == 0) n++;
        int[] out = new int[n];
        int k = 0;
        for (int p : small) if (10 % p == 0) out[k++] = p;
        return out;
    }

    // How many times p divides x.
    public static int timesDivides(int x, int p) {
        int k = 0;
        while (x != 0 && x % p == 0) {
            steps++;
            x /= p;
            k++;
        }
        return k;
    }

    // The turn: count the 2s and the 5s of every piece; the zeros are the fewer of the two.
    public static int zeros(int[] sizes) {
        int twos = 0, fives = 0;
        for (int s : sizes) {
            twos += timesDivides(s, 2);
            fives += timesDivides(s, 5);
        }
        return Math.min(twos, fives);
    }

    // The product of 1 to n: every fifth number gives a 5, every 25th another, and so on; 2s are always more.
    public static long factorialZeros(long n) {
        long z = 0;
        for (long p = 5; p <= n; p *= 5) {
            steps++;
            z += n / p;
        }
        return z;
    }

    // Maximum Trailing Zeros in a Cornered Path: a path goes straight, then turns once (or not at all).
    // Running totals of 2s and 5s along every row and column give any straight stretch in two subtractions.
    public static int mostZerosOnCorneredPath(int[][] g) {
        int h = g.length, w = g[0].length;
        int[][] row2 = new int[h][w + 1], row5 = new int[h][w + 1], col2 = new int[h + 1][w], col5 = new int[h + 1][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                int t = timesDivides(g[r][c], 2), f = timesDivides(g[r][c], 5);
                row2[r][c + 1] = row2[r][c] + t;
                row5[r][c + 1] = row5[r][c] + f;
                col2[r + 1][c] = col2[r][c] + t;
                col5[r + 1][c] = col5[r][c] + f;
            }
        }
        int best = 0;
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                // the corner (r, c) belongs to the column part; the row part leaves it out
                int up2 = col2[r + 1][c], up5 = col5[r + 1][c];
                int down2 = col2[h][c] - col2[r][c], down5 = col5[h][c] - col5[r][c];
                int left2 = row2[r][c], left5 = row5[r][c];
                int right2 = row2[r][w] - row2[r][c + 1], right5 = row5[r][w] - row5[r][c + 1];
                best = Math.max(best, Math.min(up2 + left2, up5 + left5));
                best = Math.max(best, Math.min(up2 + right2, up5 + right5));
                best = Math.max(best, Math.min(down2 + left2, down5 + left5));
                best = Math.max(best, Math.min(down2 + right2, down5 + right5));
            }
        }
        return best;
    }

    // This year's 1,000 order sizes, made up: from 1 to 400 pallets.
    public static int[] year() {
        int[] sizes = new int[1_000];
        for (int i = 0; i < sizes.length; i++) sizes[i] = 1 + (int) ((i * 7_919L + 13) % 400);
        return sizes;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] y = year();
        LongMultiplication.steps = 0;
        int slow = zerosByMultiplying(y);
        assert LongMultiplication.steps == PRODUCTS;
        steps = 0;
        int fast = zeros(y);
        assert fast == slow && fast == ZEROS && steps == DIVS;
        assert java.util.Arrays.equals(primesOfTen(), new int[]{2, 5});
        assert zeros(new int[]{25, 4, 3}) == 2 && zeros(new int[]{8, 125, 7}) == 3 && zeros(new int[]{625, 2}) == 1;
        steps = 0;
        assert factorialZeros(1_000) == 249 && steps == 4;
        assert factorialZeros(5) == 1 && factorialZeros(25) == 6 && factorialZeros(10_000) == 2_499;
        int[] upTo30 = new int[30];
        for (int i = 0; i < 30; i++) upTo30[i] = i + 1;
        assert zerosByMultiplying(upTo30) == factorialZeros(30);
        assert mostZerosOnCorneredPath(new int[][]{{23, 17, 15, 3, 20}, {8, 1, 20, 27, 11}, {9, 4, 6, 2, 21}, {40, 9, 1, 10, 6}, {22, 7, 4, 5, 3}}) == 3;
        assert mostZerosOnCorneredPath(new int[][]{{4, 3, 2}, {7, 6, 1}, {8, 8, 8}}) == 0;
    }
    static final long PRODUCTS = 2_770_604L;
    static final int ZEROS = 247;
    static final long DIVS = 1_238;

    public static void main(String[] args) {
        int[] y = year();
        String product = "1";
        LongMultiplication.steps = 0;
        for (int s : y) product = LongMultiplication.multiply(product, String.valueOf(s));
        System.out.println("the product has " + product.length() + " digits, built with " + LongMultiplication.steps + " digit products");
        System.out.println("zeros by multiplying: " + zerosByMultiplying(y) + "; by counting 2s and 5s: " + zeros(y));
        steps = 0; zeros(y); System.out.println("divisions: " + steps);
        System.out.println("product of 1 to 1,000 ends in " + factorialZeros(1_000) + " zeros");
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: multiply it all out | long-multiplication | `LongMultiplication.multiply` |
| The primes that divide ten | sieve | `Sieve.primesUpTo` |
| Count the zeros by multiplying | new | `TrailingZerosOfAProduct.zerosByMultiplying` |
| How many times a prime divides a number | new | `TrailingZerosOfAProduct.timesDivides` |
| The fewer of the 2s and the 5s | new | `TrailingZerosOfAProduct.zeros` |
| Every fifth, every 25th, every 125th | new | `TrailingZerosOfAProduct.factorialZeros` |
| Running 2s and 5s along rows and columns, one turn | new | `TrailingZerosOfAProduct.mostZerosOnCorneredPath` |

## What it costs

A few divisions per order size: the 2s and 5s of all 1,000 orders take 1,238 divisions, against 2,770,604 digit products to build the product, and both give the same count. The product of 1 to n takes one division for each power of 5 up to n, four for a thousand and five for ten thousand. Memory is two counters. On a grid, one pass builds the four tables of running totals and one more tries every corner, so each cell is visited twice.

## Where it came from

The count of the factors of a prime p in the product of 1 to n, adding up n divided by p, by p squared, and so on, is Legendre's formula [label: documented] [src: A.-M. Legendre, Essai sur la théorie des nombres, 2nd edition, 1808].

Using it with p = 5 to count the zeros at the end of a factorial is a long-standing puzzle and exercise whose first appearance is not known [label: unknown].

## Unlocked

- LC 2245 Maximum Trailing Zeros in a Cornered Path · anchor
- LC 793 Preimage Size of Factorial Zeroes Function · combo

## The hook

Counting 2s and 5s needed no table at all. The gate keeper's next question needs one. She wants to know, the moment a lorry pulls up, whether its plate has already been seen today, and to add it if not, and to strike it off when the lorry leaves for good. Linked list gave you a table that stores a value against a key. Here there is no value, only the question "is it in?", and the day may bring ten plates or a hundred thousand. How do you build a set that answers in one look and keeps answering as it fills up?
