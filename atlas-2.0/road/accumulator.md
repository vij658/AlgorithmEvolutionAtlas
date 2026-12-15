---
stop: accumulator
title: The running total
class: Accumulator
builds_on:
ideas: I-L0025 I-L0027 I-L0026 I-L0028
borrows:
status: draft
date: 2026-12-15
---

## The scene

The shop on the corner closes at six, and the owner wants one number before she goes home: how much came in today. There are three thousand receipts on the spike. Nobody can hold three thousand amounts in their head, so she does what everyone does. She keys the receipts into a calculator one after another and reads the display at the end.

Look at what the calculator is doing. After every key-press it holds exactly one number, the total so far, and it needs nothing else. It never asks to see the first receipt again. That small memory, kept from one step to the next, is the subject of this chapter, and your program has the same thing. We will put it to work on three jobs that look unrelated: the sum of the digits of a code number, the product of those digits, and counting the steps of a machine that follows a rule until the rule says stop.

## In hand

The first stop on the Road gave you this idea in its first form. In Carry the one, a variable called `carry` lived outside the loop, and each round used it and updated it. You also have `%`, the remainder after dividing, and `/`, division that drops the fraction. This chapter calls no code from earlier stops; it takes that one variable outside the loop and gives it a name, a starting value and a job.

## First try

Take a code number, 4421, and ask for the sum of its digits. You can see the answer, 4 + 4 + 2 + 1 = 11, but the number is a single value and the machine does not hand you its digits one by one. The first thing that comes to mind is to write down what you see: `4 + 4 + 2 + 1`. That is correct for one number and for no other, and it is the right place to start, because it shows exactly what has to change when the next code number has five digits, or nine.

## The wall

The machine can get at the last digit. `4421 % 10` is 1, and `4421 / 10` is 442, the number with that digit gone. Do it again on 442 and you get 2 and 44, and so on until nothing is left. But look at what happens to each digit as it is peeled off: it arrives, and the next round brings a different one. A loop that does the same thing every round and keeps nothing can only ever know about the digit in front of it. It cannot total anything.

Behind that sits a second trap. Once something does keep the answer so far, it has to hold a value before the first digit arrives, and a wrong start ruins everything without any warning. Start the product of 4, 4, 2 and 1 at zero and every round multiplies zero by something, so the answer is 0 instead of 32, whatever the digits are. Start a sum at 1 and the answer is one too large, every time.

## The turn

The fix is the one you met in Carry the one: a variable that lives outside the loop and is updated once per round. Give it a name that says what it holds, `total`, `product` or `steps`, and make three decisions about it. What does it hold before the first round? Pick the value that changes nothing: 0 for adding, 1 for multiplying. How does each round change it? Whatever the rule says: add the digit, multiply by the digit, add one to the count. When does the loop stop? When there is nothing left to feed it.

That is the accumulator, and it travels with three small companions. The first is peeling digits off the right end with `% 10` and `/ 10`, which is the opposite of the carry: carrying built digits up, this takes them apart. The second is parity, since `n % 2` tells you at once whether a number is even or odd. The third is simulation: when the rules say what happens next, do exactly that, one step at a time, with an accumulator counting the steps, and stop when the rules say stop. Each of these is tiny. Together they unlock a surprising number of problems, and later chapters will lean on every one of them.

## The tool

```java
public class Accumulator {
    public static long rounds;                          // times a loop body ran, so we can count the work

    // The sum of the digits of n (n >= 0), peeled off from the right.
    public static int digitSum(int n) {
        int total = 0;                                  // the do-nothing start for adding
        while (n > 0) {
            rounds++;
            total += n % 10;                            // the last digit
            n /= 10;                                    // everything but the last digit
        }
        return total;
    }

    // The product of the digits of n (n >= 1).
    public static int digitProduct(int n) {
        int product = 1;                                // the do-nothing start for multiplying
        while (n > 0) {
            rounds++;
            product *= n % 10;
            n /= 10;
        }
        return product;
    }

    public static int productMinusSum(int n) {
        return digitProduct(n) - digitSum(n);
    }

    // Even or odd: the remainder after dividing by two is 0 or 1.
    public static boolean isEven(int n) {
        return n % 2 == 0;
    }

    // The smallest positive number that both 2 and n divide into.
    public static int smallestEvenMultiple(int n) {
        return isEven(n) ? n : 2 * n;
    }

    // Follow the rule one step at a time and count: halve an even number, take one off an odd one, stop at zero.
    public static int stepsToZero(int n) {
        int steps = 0;
        while (n > 0) {
            rounds++;
            n = isEven(n) ? n / 2 : n - 1;
            steps++;
        }
        return steps;
    }

    // n >= 2 people stand in a row and the pillow starts with person 1. Every second it moves one place and turns round at either end.
    public static int pillowHolder(int n, int seconds) {
        int holder = 1, step = 1;
        for (int second = 0; second < seconds; second++) {
            rounds++;
            if (holder + step < 1 || holder + step > n) step = -step;     // at an end: turn round
            holder += step;
        }
        return holder;
    }

    // How many digits n has (0 has one).
    public static int digitCount(int n) {
        int count = 0;
        do {
            count++;
            n /= 10;
        } while (n > 0);
        return count;
    }

    // Write every number as its digits, in order. Digits come off the right end, so the answer is filled from its right end too.
    public static int[] separateDigits(int[] nums) {
        int total = 0;
        for (int x : nums) total += digitCount(x);
        int[] out = new int[total];
        int at = total - 1;
        for (int i = nums.length - 1; i >= 0; i--) {
            int x = nums[i];
            do {
                rounds++;
                out[at--] = x % 10;
                x /= 10;
            } while (x > 0);
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert digitSum(4421) == 11 && digitProduct(4421) == 32 && productMinusSum(4421) == 21;
        assert digitProduct(4021) == 0;                                   // one zero digit makes the whole product zero
        assert digitSum(0) == 0;
        rounds = 0;
        assert digitSum(987654321) == 45 && rounds == 9;                  // one round per digit
        assert smallestEvenMultiple(5) == 10 && smallestEvenMultiple(6) == 6;
        assert stepsToZero(14) == 6 && stepsToZero(8) == 4 && stepsToZero(0) == 0;
        rounds = 0;
        assert stepsToZero(1_000_000_000) == 42 && rounds == 42;
        assert pillowHolder(4, 5) == 2 && pillowHolder(4, 3) == 4 && pillowHolder(4, 0) == 1;
        rounds = 0;
        assert pillowHolder(1000, 5_000_000) == 995;
        assert rounds == 5_000_000;
        assert java.util.Arrays.equals(separateDigits(new int[]{13, 25, 83, 77}), new int[]{1, 3, 2, 5, 8, 3, 7, 7});
        assert java.util.Arrays.equals(separateDigits(new int[]{7, 0, 100}), new int[]{7, 0, 1, 0, 0});
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("4421: sum " + digitSum(4421) + ", product " + digitProduct(4421) + ", difference " + productMinusSum(4421));
        System.out.println("4021: product " + digitProduct(4021));
        rounds = 0;
        System.out.println("987654321: sum " + digitSum(987654321) + " in " + rounds + " rounds");
        System.out.println("steps to zero: 14 takes " + stepsToZero(14) + ", 1,000,000,000 takes " + stepsToZero(1_000_000_000));
        System.out.println("pillow, 4 people: after 3 s person " + pillowHolder(4, 3) + ", after 5 s person " + pillowHolder(4, 5));
        rounds = 0;
        int p = pillowHolder(1000, 5_000_000);
        System.out.println("pillow, 1000 people, 5,000,000 s: person " + p + " after " + rounds + " rounds");
        System.out.println("digits of 13 25 83 77: " + java.util.Arrays.toString(separateDigits(new int[]{13, 25, 83, 77})));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Peel the digits off from the right and keep a running total | new | `Accumulator.digitSum` |
| A running product has to start at one, not zero | new | `Accumulator.digitProduct` |
| Two accumulators in one pass: the product and the sum together | new | `Accumulator.productMinusSum` |
| Even or odd from the remainder after dividing by two | new | `Accumulator.isEven` |
| Let the parity decide what the answer is | new | `Accumulator.smallestEvenMultiple` |
| Follow the rule step by step and count the steps | new | `Accumulator.stepsToZero` |
| A simulation whose state is a place and a direction | new | `Accumulator.pillowHolder` |
| Count the digits, then fill the answer from its right end | new | `Accumulator.separateDigits` |

## What it costs

Each loop here does one round for every piece of input it consumes. The digit loops run once per digit: 4421 takes four rounds and the nine-digit 987654321 takes nine, so a number a thousand times larger costs only three more rounds. Counting steps down to zero is just as cheap: from a billion, halving and taking one off reach zero in 42 steps, as the run shows. The pillow loop is different, because its rounds are the seconds: five million seconds is five million rounds, and a billion would be a billion. Every method keeps a handful of variables and nothing grows with the input, so the memory is a few numbers.

## Where it came from

The word is older than programs. The first large electronic computers, ENIAC among them, were built from units called accumulators: ENIAC had twenty, and each could hold a ten-digit number and add to it or subtract from it [label: documented] [src: Wikipedia, ENIAC; the ENIAC page at ed-thelen.org].

Who first kept a running total in a loop, or first took a number apart with a remainder, is not recorded [label: unknown].

## Unlocked

- LC 1281 Subtract the Product and Sum of Digits of an Integer · anchor
- LC 1342 Number of Steps to Reduce a Number to Zero · anchor
- LC 2413 Smallest Even Multiple · anchor
- LC 2481 Minimum Cuts to Divide a Circle · anchor
- LC 2553 Separate the Digits in an Array · anchor
- LC 2582 Pass the Pillow · anchor
- LC 2739 Total Distance Traveled · anchor
- LC 3069 Distribute Elements Into Two Arrays I · anchor
- LC 3178 Find the Child Who Has the Ball After K Seconds · anchor
- LC 3274 Check if Two Chessboard Squares Have the Same Color · anchor
- LC 3360 Stone Removal Game · anchor
- LC 3697 Compute Decimal Representation · anchor
- LC 3798 Largest Even Number · anchor
- LC 3996 Even Number of Knight Moves · anchor
- LC 3596 Minimum Cost Path with Alternating Directions I · anchor
- LC 3853 Merge Close Characters · anchor
- LC 3908 Valid Digit Number · anchor
- LC 3959 Check Good Integer · anchor
- LC 390 Elimination Game · constraint
- LC 504 Base 7 · constraint
- LC 788 Rotated Digits · constraint
- LC 1103 Distribute Candies to People · constraint
- LC 1694 Reformat Phone Number · constraint
- LC 2243 Calculate Digit Sum of a String · constraint
- LC 2396 Strictly Palindromic Number · constraint

## The hook

The till roll gives the owner more than one total. After every receipt there is a total so far, and by closing time she has three thousand of them. Then she asks something new: how much came in between receipt 1,000 and receipt 2,000? Adding a thousand numbers answers it. Then she asks about another stretch, and another, a few hundred times, and a thousand additions each time starts to hurt. The totals you have already written down seem to hold the answer, if only you could see how. What do two of them say about the stretch between?
