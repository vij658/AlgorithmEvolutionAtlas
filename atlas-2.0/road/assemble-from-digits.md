---
stop: assemble-from-digits
title: Assemble from digits
class: AssembleFromDigits
builds_on: accumulator
ideas: I-L0034 I-L0035
borrows:
status: draft
date: 2026-12-15
---

## The scene

A door lock in an office corridor has a keypad and a tiny chip behind it. Someone presses 7, then 8, then 9, then 6. The chip does not receive "7,896". It receives four separate key presses, one after another, with a pause between them, and it has no idea how many more are coming until the person presses Enter. When Enter comes, the chip has to compare what was typed with the stored number 7,896 and decide whether to open the door.

People do this in their heads without thinking: they hear "seven, eight, nine, six" and know the number. The chip has to be told how, and it has very little room to remember anything while the keys arrive.

## In hand

You have The running total and One pass over the row: one value carried from step to step and updated from each item as it arrives. From The running total you also have peeling digits off the right end with `% 10` and `/ 10`, and `Accumulator.digitSum`, which this chapter calls once. You know from Carry the one that a long has nineteen digits of room and an int has ten.

## First try

You learned place value at school: in 7,896 the 7 is worth seven thousand, the 8 eight hundred, the 9 ninety and the 6 six. So give every digit its place value and add them up. Work out each power of ten by multiplying ten by itself the right number of times, multiply by the digit, add it to a total. For the four keys it takes six multiplications to make the powers, and the answer comes out as 7,896.

## The wall

Look at what the first try needs before it can start: the place value of the first digit depends on how many digits follow it. The chip does not know that until Enter. It would have to store every key, wait, count them, and only then begin.

And the powers are worked out from scratch each time. A digit with k digits after it needs k multiplications to make its place value, so n digits cost 0 + 1 + 2 + and so on up to n - 1, which is n times n - 1 over two. Four digits cost 6; a row of 18 digits costs 153; a string of 1,000 digits, far too long for any box but fine to read for its remainder, costs 499,500 multiplications just for the place values.

## The turn

Watch what happens to the number on the screen of a pocket calculator as you type 7, 8, 9, 6. It shows 7. Then 78: the 7 has moved one place to the left and the 8 has dropped in at the end. Then 789, then 7,896. Moving everything one place left is multiplying by ten. So each new digit does exactly one thing to what you already have: times ten, plus the new digit.

That is the whole idea, and it is the running value of One pass over the row with a new update rule. Start at 0, which changes nothing. For each digit, multiply by the base and add. Stop when the digits stop. You never need to know how many digits are coming, and each digit costs one multiplication. In base 2, "times two plus the bit" reads binary the same way, and in the remainder world of Modular arithmetic you met the same rule keeping only the remainder.

Put it next to the oldest thing in your hands and something neat falls out. Peeling digits off the right end of a number gives them last digit first. Feed them, as they come, into "times ten plus the digit", and the number comes out backwards. Peel from the right, build from the left, and the order flips: that is how you reverse a number, and with it test whether a number reads the same both ways.

Reversing has one trap. A number that fits in an int need not fit when it is reversed: 1,534,236,469 reverses to 9,646,324,351, which is far over the int limit of 2,147,483,647. Build the reversed number in a long and check it before you hand it back.

## The tool

```java
public class AssembleFromDigits {
    public static long rounds;                           // multiplications done, so we can count the work

    // The first try: give every digit its place value, a power of ten worked out from scratch.
    public static long fromDigitsByPlaces(int[] digits) {
        long value = 0;
        for (int i = 0; i < digits.length; i++) {
            long place = 1;
            for (int j = 0; j < digits.length - 1 - i; j++) {   // needs the length before the first digit
                rounds++;
                place *= 10;
            }
            value += digits[i] * place;
        }
        return value;
    }

    // Left to right: what you have moves one place left, and the new digit drops in at the end.
    public static long fromDigits(int[] digits) {
        long value = 0;
        for (int d : digits) {
            rounds++;
            value = value * 10 + d;
        }
        return value;
    }

    // The same sweep over text, in any base from 2 to 10.
    public static long fromText(String text, int base) {
        long value = 0;
        for (int i = 0; i < text.length(); i++) {
            rounds++;
            value = value * base + (text.charAt(i) - '0');
        }
        return value;
    }

    // Peel digits off the right of n and assemble them from the left: the order flips.
    public static long reverseDigits(long n) {
        long reversed = 0;
        while (n > 0) {
            rounds++;
            reversed = reversed * 10 + n % 10;
            n /= 10;
        }
        return reversed;
    }

    // Reverse an int, keeping its sign; 0 if the answer does not fit in an int.
    public static int reverseInt(int x) {
        long r = reverseDigits(Math.abs((long) x));
        if (x < 0) r = -r;
        if (r > Integer.MAX_VALUE || r < Integer.MIN_VALUE) return 0;
        return (int) r;
    }

    public static boolean isPalindrome(int x) {
        return x >= 0 && reverseDigits(x) == x;
    }

    public static long mirrorDistance(int n) {
        return Math.abs(n - reverseDigits(n));
    }

    // Reversing twice gets n back unless n ends in zeros, which the first reversal drops.
    public static boolean survivesDoubleReversal(int n) {
        return reverseDigits(reverseDigits(n)) == n;
    }

    // Is there some k with k + reverse(k) = num? Try every k up to num.
    public static boolean isSumWithReverse(int num) {
        for (int k = 0; k <= num; k++) {
            if (k + reverseDigits(k) == num) return true;
        }
        return false;
    }

    // "07:45:30" as seconds since midnight: each piece is assembled from its digits.
    public static long secondsOf(String clock) {
        long h = fromText(clock.substring(0, 2), 10);
        long m = fromText(clock.substring(3, 5), 10);
        long s = fromText(clock.substring(6, 8), 10);
        return (h * 60 + m) * 60 + s;
    }

    // After each digit, is the number read so far divisible by m? Keep only its remainder.
    public static boolean[] divisibleSoFar(String digits, int m) {
        boolean[] out = new boolean[digits.length()];
        long r = 0;
        for (int i = 0; i < digits.length(); i++) {
            rounds++;
            r = (r * 10 + (digits.charAt(i) - '0')) % m;
            out[i] = r == 0;
        }
        return out;
    }

    // Drop the zero digits of n and close up the gaps, assembling from the right this time.
    public static long withoutZeros(long n) {
        long value = 0, place = 1;
        while (n > 0) {
            rounds++;
            long d = n % 10;
            if (d != 0) {
                value += d * place;
                place *= 10;
            }
            n /= 10;
        }
        return value;
    }

    // The non-zero digits joined into one number, times the sum of all the digits.
    public static long nonZeroTimesDigitSum(int n) {
        return withoutZeros(n) * Accumulator.digitSum(n);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] code = {7, 8, 9, 6};
        rounds = 0;
        assert fromDigitsByPlaces(code) == 7896 && rounds == 6;
        rounds = 0;
        assert fromDigits(code) == 7896 && rounds == 4;
        int[] long18 = new int[18];
        for (int i = 0; i < 18; i++) long18[i] = (i * 7) % 10;
        rounds = 0;
        long slow = fromDigitsByPlaces(long18);
        assert rounds == 153;
        rounds = 0;
        assert fromDigits(long18) == slow && rounds == 18;
        assert fromText("11011", 2) == 27 && fromText("0042", 10) == 42;
        assert reverseInt(123) == 321 && reverseInt(-120) == -21;
        assert reverseInt(1_534_236_469) == 0;                                 // 9,646,324,351 does not fit
        assert reverseDigits(1_534_236_469L) == 9_646_324_351L;
        assert isPalindrome(12321) && !isPalindrome(-121) && !isPalindrome(10);
        assert mirrorDistance(25) == 27 && mirrorDistance(10) == 9;
        assert survivesDoubleReversal(526) && !survivesDoubleReversal(1800) && survivesDoubleReversal(0);
        assert isSumWithReverse(443) && !isSumWithReverse(63);
        assert secondsOf("07:45:30") == 27_930 && secondsOf("13:05:00") - secondsOf("07:45:30") == 19_170;
        boolean[] d = divisibleSoFar("998244", 3);
        assert d[0] && d[1] && !d[2] && !d[3] && !d[4] && d[5];          // 9, 99 and 998244 are multiples of 3
        assert withoutZeros(1020030) == 123 && nonZeroTimesDigitSum(1020030) == 738;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("7, 8, 9, 6 read as one number: " + fromDigits(new int[]{7, 8, 9, 6}));
        int[] long18 = new int[18];
        for (int i = 0; i < 18; i++) long18[i] = (i * 7) % 10;
        rounds = 0;
        long v = fromDigitsByPlaces(long18);
        long slowRounds = rounds;
        rounds = 0;
        fromDigits(long18);
        System.out.println("18 digits " + v + ": " + slowRounds + " multiplications by places, " + rounds + " left to right");
        System.out.println("reverse 1,534,236,469 = " + reverseDigits(1_534_236_469L) + ", too big for an int, so " + reverseInt(1_534_236_469));
        System.out.println("07:45:30 to 13:05:00 is " + (secondsOf("13:05:00") - secondsOf("07:45:30")) + " seconds");
        System.out.println("1020030 without zeros: " + withoutZeros(1020030));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: a place value for every digit, powers from scratch | new | `AssembleFromDigits.fromDigitsByPlaces` |
| Times ten plus the next digit, left to right | new | `AssembleFromDigits.fromDigits` |
| The same sweep over text, in any base | new | `AssembleFromDigits.fromText` |
| Peel from the right, build from the left: the order flips | new | `AssembleFromDigits.reverseDigits` |
| Reverse inside an int, and refuse what does not fit | new | `AssembleFromDigits.reverseInt` |
| Reads the same both ways | new | `AssembleFromDigits.isPalindrome` |
| How far a number is from its mirror | new | `AssembleFromDigits.mirrorDistance` |
| Reversing twice loses trailing zeros | new | `AssembleFromDigits.survivesDoubleReversal` |
| Try every k against its reverse | new | `AssembleFromDigits.isSumWithReverse` |
| Pieces of a clock read as numbers | new | `AssembleFromDigits.secondsOf` |
| Keep only the remainder while reading | new | `AssembleFromDigits.divisibleSoFar` |
| Assemble from the right, skipping zeros | new | `AssembleFromDigits.withoutZeros` |
| The sum of the digits | accumulator | `Accumulator.digitSum` |
| Joined non-zero digits times the digit sum | new | `AssembleFromDigits.nonZeroTimesDigitSum` |

## What it costs

Reading left to right costs one multiplication and one addition per digit, and holds one number: the 18-digit row in the run took 18 multiplications against 153 by place values, and a 1,000-digit string read for its remainder by `divisibleSoFar` takes 1,000 rounds against 499,500 for place values. Reversing costs one round per digit of the number, so at most ten rounds for anything that fits in an int. The one slow method here is `isSumWithReverse`, which tries every k up to the number, about 100,000 reversals of five or six digits each for a number near 100,000.

## Where it came from

Rewriting a sum of powers as "multiply what you have, then add the next one" is the nested form of a polynomial. It is known in English as Horner's method, after William George Horner, who published a method for solving equations built on it in 1819; the same nested scheme appears centuries earlier in Chinese mathematics, in the work of Qin Jiushao in the thirteenth century [label: documented] [src: Wikipedia, Horner's method].

Reading digits into a number this way inside a machine is so plain that nobody is credited with it [label: unknown].

## Unlocked

- LC 9 Palindrome Number · anchor
- LC 3783 Mirror Distance of an Integer · anchor
- LC 7 Reverse Integer · constraint
- LC 2119 A Number After a Double Reversal · constraint
- LC 2443 Sum of Number and Its Reverse · constraint
- LC 2217 Find Palindrome With Fixed Length · combo
- LC 3986 Number of Elapsed Seconds Between Two Times · combo
- LC 2575 Find the Divisibility Array of a String · combo
- LC 2678 Number of Senior Citizens · constraint
- LC 3754 Concatenate Non-Zero Digits and Multiply by Sum I · combo
- LC 3726 Remove Zeros in Decimal Representation · combo
- LC 3790 Smallest All-Ones Multiple · combo

## The hook

The lock keeps a log. At the end of the week the building manager scrolls through 12,000 typed codes, each now a number thanks to this chapter, and wants one fact: which was the largest number anyone typed, and when? A running total would add them up, which is no use. The value to carry is different: the biggest seen so far. Each new number either beats it or does not. But what should that value hold before the first number arrives, when nothing has been seen at all?
