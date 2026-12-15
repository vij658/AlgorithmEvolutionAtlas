---
stop: modular-arithmetic
title: Modular arithmetic
class: ModularArithmetic
builds_on:
ideas: I-L0030 I-L0031
borrows:
status: draft
date: 2026-12-15
---

## The scene

A bookkeeper in an office without machines has just multiplied 4,821 by 376 with a pencil, the way you did in A row for every digit, and written 1,812,696 at the bottom of the page. Doing it again to check would take as long as the first time. So she does something quicker. She adds the digits of 4,821 until one digit is left, and gets 6. She does the same with 376 and gets 7. Six times seven is 42, which shrinks to 6. Then she shrinks the answer: 1, 8, 1, 2, 6, 9, 6 add to 33, and 33 shrinks to 6. The two sixes agree, and she turns the page.

She has checked a seven-digit answer with a few one-digit sums. That works for a reason, and the reason lets a machine handle numbers far too long for any box it owns.

## In hand

You have the remainder operator `%` and division that drops the fraction, and from The running total you know how to peel digits off the right end of a number and keep a total as you go. From Range by two prefixes you saw a question about two big totals come down to whether one total was even: only its remainder after dividing by two mattered. This chapter calls no code from earlier stops. It takes that last observation and makes it a rule.

## First try

Build the number you are asked about, then take its remainder at the end. Suppose you want the shortest number written only with ones, 1, 11, 111 and so on, that 7 divides. Grow it one digit at a time, multiply by ten and add one, and test each with `% 7`. At six ones, 111,111, the remainder is zero. Small cases like this go through without a hitch.

## The wall

Ask the same question about 23 and the honest answer is 22 ones. A `long` holds at most nineteen digits, so by then the number has wrapped round, and the loop reports 23 ones, which is simply wrong, with no error. Ask about 99,989 and the answer is a number with 99,988 digits; no box in the machine comes close.

The same wall stands everywhere a number is built a piece at a time. Write 1, 2, 3 and so on up to 100,000 in binary, one after another, and read the result as a single number: it is about 1.57 million binary digits long, and the question wants its remainder after dividing by 1,000,000,007. Read a stream of bits and ask, after each bit, whether the number so far is divisible by 5: after a hundred bits the number is already larger than any `long`.

## The turn

The bookkeeper's check rests on something you can see by writing a number as a multiple of m plus what is left over. Take a = 9p + r and b = 9q + s. Add them and you get a multiple of 9 plus r + s. Multiply them and every term but r times s has a 9 in it. So the remainder of a sum or a product depends only on the remainders of the parts. The multiples of m simply drop out.

That means you may throw away the multiples whenever you like. When the number grows by "times ten plus one", grow only its remainder by "times ten plus one" and take the remainder again. The number can reach a hundred thousand digits; the remainder you carry never reaches 99,989. This is modular arithmetic: arithmetic on remainders, where m is the modulus. A wheel of 26 letters, a clock face of 12 hours and a robot that can face four ways are the same thing seen again: positions that wrap round to zero.

Casting out nines is the special case the bookkeeper used. Each place in a decimal number is worth a power of ten, and ten leaves remainder one after dividing by nine, so every place weighs one. A number and the sum of its digits therefore leave the same remainder, and the check compares remainders instead of whole numbers. It has a blind spot worth knowing: swap two digits of the answer and the digit sum does not change, so 1,821,696 passes the check just as the true answer does. One wrong digit, as in 1,812,686, is caught.

One warning about Java. Its `%` keeps the sign of the left side, so -3 % 26 is -3, not 23. When a position may go backwards, add the modulus and take the remainder again to land between 0 and m - 1.

## The tool

```java
public class ModularArithmetic {
    public static long rounds;                           // loop rounds, so we can count the work
    public static final int BIG = 1_000_000_007;         // a prime that many questions ask the answer modulo

    // Casting out nines, the long way: shrink n to one digit by summing its digits again and again.
    public static int addDigitsByLooping(int n) {
        while (n >= 10) {
            int sum = 0;
            while (n > 0) {
                rounds++;
                sum += n % 10;
                n /= 10;
            }
            n = sum;
        }
        return n;
    }

    // The same answer with no loop: n and its digit sum leave the same remainder after dividing by nine.
    public static int addDigits(int n) {
        if (n == 0) return 0;
        return 1 + (n - 1) % 9;                          // 9, 18, 27 ... give 9, not 0
    }

    // The bookkeeper's check: does a * b = product survive casting out nines?
    public static boolean passesNineCheck(long a, long b, long product) {
        return (a % 9) * (b % 9) % 9 == product % 9;
    }

    // The first try at 1, 11, 111, ...: build the whole number in a long, then divide. It wraps past 19 digits.
    public static int repunitLengthWhole(int k) {
        long n = 0;
        for (int length = 1; length <= k; length++) {
            n = n * 10 + 1;
            if (n % k == 0) return length;
        }
        return -1;
    }

    // The length of the shortest number made only of ones that k divides, keeping only the remainder.
    public static int repunitLength(int k) {
        if (k % 2 == 0 || k % 5 == 0) return -1;         // 1, 11, 111 ... never end in an even digit or a 5
        int r = 0;
        for (int length = 1; length <= k; length++) {    // only k remainders exist, so one must repeat by then
            rounds++;
            r = (r * 10 + 1) % k;
            if (r == 0) return length;
        }
        return -1;
    }

    // Read bits left to right; after each one, is the number so far divisible by 5?
    public static boolean[] prefixesDivisibleBy5(int[] bits) {
        boolean[] out = new boolean[bits.length];
        int r = 0;
        for (int i = 0; i < bits.length; i++) {
            rounds++;
            r = (r * 2 + bits[i]) % 5;                   // doubling and adding, on the remainder only
            out[i] = r == 0;
        }
        return out;
    }

    // Write 1, 2, ..., n in binary one after another and read the result as one number, modulo BIG.
    public static int concatenatedBinary(int n) {
        long r = 0, shift = 1;                           // shift = 2 to the number of bits of i
        int nextPower = 1;
        for (int i = 1; i <= n; i++) {
            rounds++;
            if (i == nextPower) {                        // i needs one bit more than i - 1 did
                shift *= 2;
                nextPower *= 2;
            }
            r = (r * shift + i) % BIG;
        }
        return (int) r;
    }

    // The smaller angle between the hands of a clock, in degrees. Hours wrap at 12.
    public static double clockAngle(int hour, int minutes) {
        double hourHand = (hour % 12) * 30 + minutes * 0.5;
        double minuteHand = minutes * 6;
        double d = Math.abs(hourHand - minuteHand);
        return Math.min(d, 360 - d);
    }

    // A pointer on a wheel of 26 letters starts at 'a'; each step moves one letter either way, each press types one.
    public static int typewriterSeconds(String word) {
        int seconds = 0, at = 0;
        for (int i = 0; i < word.length(); i++) {
            rounds++;
            int to = word.charAt(i) - 'a';
            int forward = ((to - at) % 26 + 26) % 26;    // Java's % keeps the sign, so lift it into 0..25
            seconds += Math.min(forward, 26 - forward) + 1;
            at = to;
        }
        return seconds;
    }

    // A robot faces north and obeys G (step), L and R (turn) forever; does it stay inside some circle?
    public static boolean robotBounded(String moves) {
        int[] dx = {0, 1, 0, -1}, dy = {1, 0, -1, 0};      // north, east, south, west
        int x = 0, y = 0, facing = 0;
        for (int i = 0; i < moves.length(); i++) {
            rounds++;
            char c = moves.charAt(i);
            if (c == 'G') { x += dx[facing]; y += dy[facing]; }
            else if (c == 'R') facing = (facing + 1) % 4;
            else facing = (facing + 3) % 4;               // a left turn is three right turns
        }
        return (x == 0 && y == 0) || facing != 0;        // back home, or turned: four rounds bring it home
    }

    // Was this row sorted once, then rotated? Going round the circle, it may step down at most once.
    public static boolean sortedAndRotated(int[] nums) {
        int drops = 0;
        for (int i = 0; i < nums.length; i++) {
            rounds++;
            if (nums[i] > nums[(i + 1) % nums.length]) drops++;   // the last item's neighbour is the first
        }
        return drops <= 1;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert 4821L * 376 == 1_812_696;
        assert passesNineCheck(4821, 376, 1_812_696);
        assert !passesNineCheck(4821, 376, 1_812_686);                 // one digit wrong: caught
        assert passesNineCheck(4821, 376, 1_821_696);                  // two digits swapped keep the digit sum: missed
        assert addDigits(1_812_696) == 6 && addDigitsByLooping(1_812_696) == 6;
        assert addDigits(0) == 0 && addDigits(18) == 9;
        assert repunitLength(7) == 6 && repunitLength(17) == 16;
        assert repunitLength(23) == 22 && repunitLengthWhole(23) == 23;  // 22 ones do not fit in a long: the wrap lies
        assert repunitLength(10) == -1;
        rounds = 0;
        assert repunitLength(99_989) == 99_988 && rounds == 99_988;
        boolean[] p = prefixesDivisibleBy5(new int[]{1, 0, 1, 0, 0, 0, 1, 1});
        assert !p[0] && !p[1] && p[2] && p[3] && p[4] && p[5] && !p[6] && !p[7];   // 5, 10, 20, 40
        assert concatenatedBinary(3) == 27;                            // 1 10 11 is 11011, which is 27
        assert concatenatedBinary(12) == 505_379_714;
        assert clockAngle(12, 30) == 165.0 && clockAngle(3, 15) == 7.5;
        assert typewriterSeconds("abc") == 5 && typewriterSeconds("bza") == 7;
        assert robotBounded("GGLLGG") && !robotBounded("GG") && robotBounded("GL");
        assert sortedAndRotated(new int[]{3, 4, 5, 1, 2}) && !sortedAndRotated(new int[]{2, 1, 3, 4});
        assert sortedAndRotated(new int[]{1, 1, 1});
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("4,821 x 376 = " + 4821L * 376 + "; nines: 4,821 -> " + addDigits(4821) + ", 376 -> " + addDigits(376)
            + ", product -> " + addDigits(1_812_696));
        System.out.println("shortest all-ones number divisible by 7: " + repunitLength(7) + " ones; by 23: "
            + repunitLength(23) + " ones (the whole-number try says " + repunitLengthWhole(23) + ")");
        rounds = 0;
        System.out.println("by 99,989: " + repunitLength(99_989) + " ones, in " + rounds + " rounds");
        System.out.println("1..12 in binary, joined, modulo 1,000,000,007: " + concatenatedBinary(12));
        rounds = 0;
        System.out.println("1..100,000 joined: " + concatenatedBinary(100_000) + " after " + rounds + " rounds");
        System.out.println("clock at 3:15: " + clockAngle(3, 15) + " degrees");
        System.out.println("typing bza: " + typewriterSeconds("bza") + " seconds");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Shrink a number to one digit by summing digits, the long way | new | `ModularArithmetic.addDigitsByLooping` |
| The same with no loop: a number and its digits agree modulo nine | new | `ModularArithmetic.addDigits` |
| The bookkeeper's check on a product | new | `ModularArithmetic.passesNineCheck` |
| The first try: build the whole number, then divide | new | `ModularArithmetic.repunitLengthWhole` |
| Grow only the remainder, "times ten plus one" | new | `ModularArithmetic.repunitLength` |
| Read bits and keep the remainder modulo five | new | `ModularArithmetic.prefixesDivisibleBy5` |
| Join binary numbers and keep the remainder modulo a large prime | new | `ModularArithmetic.concatenatedBinary` |
| Hours that wrap at twelve | new | `ModularArithmetic.clockAngle` |
| Letters on a wheel of 26, going either way | new | `ModularArithmetic.typewriterSeconds` |
| Four directions that wrap round | new | `ModularArithmetic.robotBounded` |
| The last item's neighbour is the first | new | `ModularArithmetic.sortedAndRotated` |

## What it costs

Every loop here does one round per digit, bit, letter or move it reads, and keeps one remainder that never grows past the modulus. Finding the all-ones multiple of 99,989 took 99,988 rounds and never held a number above 99,988, though the answer has 99,988 digits. Joining 1 to 100,000 in binary took 100,000 rounds for a number of about 1.57 million bits. Casting out nines on a number by formula is a single division.

## Where it came from

Casting out nines is old. It was taught in the arithmetic of India and the Islamic world, and Fibonacci's Liber Abaci of 1202 uses it to check calculations; it stayed in school arithmetic books for centuries [label: documented] [src: Wikipedia, Casting out nines].

The general idea got its name and its notation from Gauss, who wrote a ≡ b (mod m) for numbers that leave the same remainder and built a theory of numbers on it [label: documented] [src: C. F. Gauss, Disquisitiones Arithmeticae, 1801].

## Unlocked

- LC 258 Add Digits · anchor
- LC 1015 Smallest Integer Divisible by K · anchor
- LC 1018 Binary Prefix Divisible By 5 · anchor
- LC 1344 Angle Between Hands of a Clock · anchor
- LC 1560 Most Visited Sector in a Circular Track · anchor
- LC 1974 Minimum Time to Type Word Using Special Typewriter · anchor
- LC 2057 Smallest Index With Equal Value · anchor
- LC 2310 Sum of Numbers With Units Digit K · anchor
- LC 1680 Concatenation of Consecutive Binary Numbers · combo
- LC 2117 Abbreviating the Product of a Range · combo
- LC 681 Next Closest Time · anchor
- LC 1041 Robot Bounded In Circle · anchor
- LC 1752 Check if Array Is Sorted and Rotated · anchor
- LC 3776 Minimum Moves to Balance Circular Array · structure
- LC 3792 Sum of Increasing Product Blocks · constraint

## The hook

Look at what every method in this chapter did. It walked its input once, from one end to the other, and carried a single small value from step to step: a remainder, a position, a count of drops. That is the running total again, wearing different clothes, and it is starting to look like a habit worth naming. Rows of numbers ask this kind of question all day: how many items are even, is the row rising the whole way, where is the best one. How far can one walk over a row, carrying just one value, take you?
