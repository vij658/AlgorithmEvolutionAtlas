---
stop: power-of-two-check
title: Power of two check
class: PowerOfTwoCheck
builds_on: carry
ideas: I-A0807 I-A0802 I-A0815
borrows:
status: draft
date: 2026-12-15
---

## The scene

The rain has stopped, and the term ends with a knockout tournament on the dried field. A bracket with no byes needs the number of teams to be 1, 2, 4, 8 or some other power of two, so that every round halves the field evenly to one winner. One year the sign-up sheet holds 1,048,576 names, the next year 1,000,000, and the scoreboard's little controller is asked to say at once whether a bracket fits. The controller is a cheap chip. It holds every number as 32 bits and can do and, or, xor, shifts and subtract one in a single step each, but loops cost time it does not have. Two more jobs wait for the same chip: showing a team code with its bits read backwards, and adding two scores even though its plus key is broken.


## In hand

From stop 1 (carry the one) adding two numbers column by column, passing a carry to the next column, in any base, including base 2. The places of a number in base 2 are its bits, from the lowest place upwards, and a shift moves every bit one place.


## First try

A power of two written in base 2 is a single 1 followed by zeros. So look at each of the 32 places in turn, count the ones, and call the number a power of two when it is positive and the count is exactly one.


## The wall

Every number costs 32 looks, however small. Checking every number from 1 to 10,000,000 finds the 24 powers of two after 320,000,000 places looked at. Adding by columns has the same shape: a million sums cost 32,000,000 columns, one at a time, each waiting for the carry from the column before. The chip wants a test of a fixed few steps, not a walk along the bits.


## The turn

Look at what subtracting one does to a number in base 2. The lowest 1 bit turns into 0, and every 0 below it turns into 1; the bits above it do not change. If that lowest 1 was the only 1, nothing above it is left, so the number and the number less one have no bit in common, and n and (n minus 1) is zero. If any other 1 sits higher up, it survives in both. So one and, one subtraction and one comparison decide it. A power of four is a power of two whose single bit sits at an even place, which one more and with the mask of even places shows. For adding, xor adds every column at once and ignores carries, while the and of the two numbers, moved one place left, is exactly the carries. Add those two the same way, and repeat until no carry is left.


## The tool

```java
public class PowerOfTwoCheck {
    public static long looks;                            // bit places looked at or rounds made, to count the work

    // First try: count the one bits by looking at each of the 32 places in turn.
    public static int onesByLooking(int n) {
        int ones = 0;
        for (int place = 0; place < 32; place++) {
            looks++;
            if ((n >>> place & 1) == 1) ones++;
        }
        return ones;
    }

    public static boolean isPowerByCounting(int n) {
        return n > 0 && onesByLooking(n) == 1;
    }

    // The turn: subtracting one flips the lowest one bit to zero and every zero below it to one. If that
    // one bit was the only one, the number and the number less one share no bit at all.
    public static boolean isPowerOfTwo(int n) {
        looks++;
        return n > 0 && (n & (n - 1)) == 0;
    }

    // Power of Four: a power of two whose one bit sits at an even place, 0, 2, 4 and so on.
    public static boolean isPowerOfFour(int n) {
        return isPowerOfTwo(n) && (n & 0x55555555) != 0;
    }

    // Reverse Bits: move the lowest bit of the input onto the answer from the right, once for each place.
    public static int reverseBits(int n) {
        int out = 0;
        for (int place = 0; place < 32; place++) {
            out = out << 1 | (n & 1);
            n >>>= 1;
        }
        return out;
    }

    // Adding column by column, as at stop 1, with a carry bit passed along all 32 places.
    public static int addByColumns(int a, int b) {
        int sum = 0, carry = 0;
        for (int place = 0; place < 32; place++) {
            looks++;
            int x = a >>> place & 1, y = b >>> place & 1;
            sum |= (x ^ y ^ carry) << place;
            carry = (x & y) | (x & carry) | (y & carry);
        }
        return sum;
    }

    // Sum of Two Integers: xor adds every column at once without carries; the and, moved one place left, is
    // the carries. Add those two the same way until no carry is left.
    public static int getSum(int a, int b) {
        while (b != 0) {
            looks++;
            int carry = (a & b) << 1;
            a ^= b;
            b = carry;
        }
        return a;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert reverseBits(43261596) == 964176192;
        assert reverseBits(0xFFFFFFFD) == 0xBFFFFFFF;
        assert isPowerOfTwo(1) && isPowerOfTwo(16) && !isPowerOfTwo(3) && !isPowerOfTwo(0);
        assert !isPowerOfTwo(-16) && !isPowerOfTwo(Integer.MIN_VALUE) && isPowerOfTwo(1 << 30);
        assert isPowerOfFour(16) && !isPowerOfFour(5) && isPowerOfFour(1) && !isPowerOfFour(8);
        assert getSum(1, 2) == 3 && getSum(2, 3) == 5 && getSum(-2, 3) == 1 && getSum(-7, -9) == -16;
        long seed = 250;
        for (int k = 0; k < 2000; k++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int a = (int) (seed >>> 1);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int b = (int) (seed >>> 1);
            assert isPowerOfTwo(a) == isPowerByCounting(a);
            assert getSum(a, b) == a + b && addByColumns(a, b) == a + b;
            assert reverseBits(reverseBits(a)) == a;
            String s = Carry.addInBase(Integer.toBinaryString(a), Integer.toBinaryString(b), 2);
            assert Long.parseLong(s, 2) == (long) a + b;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 10_000_000, found = 0;
        looks = 0;
        for (int i = 1; i <= n; i++) if (isPowerByCounting(i)) found++;
        System.out.println("1 to " + n + ": " + found + " powers of two by counting bits, " + looks + " places looked at");
        looks = 0; found = 0;
        for (int i = 1; i <= n; i++) if (isPowerOfTwo(i)) found++;
        System.out.println("the same by n and n less one: " + found + " powers, " + looks + " tests");
        System.out.println("sign-up sheets: 1048576 is " + isPowerOfTwo(1_048_576) + ", 1000000 is " + isPowerOfTwo(1_000_000));
        long seed = 250, columns = 0, rounds = 0;
        int worst = 0;
        for (int k = 0; k < 1_000_000; k++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int a = (int) (seed >>> 1);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int b = (int) (seed >>> 1);
            looks = 0; addByColumns(a, b); columns += looks;
            looks = 0; getSum(a, b); rounds += looks; worst = Math.max(worst, (int) looks);
        }
        System.out.println("a million sums: " + columns + " columns one by one, " + rounds + " rounds of xor and carry, worst " + worst);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: the ones counted place by place | new | `PowerOfTwoCheck.onesByLooking` |
| A power of two by counting | new | `PowerOfTwoCheck.isPowerByCounting` |
| Power of Two, by n and n less one | new | `PowerOfTwoCheck.isPowerOfTwo` |
| Power of Four | new | `PowerOfTwoCheck.isPowerOfFour` |
| Reverse Bits | new | `PowerOfTwoCheck.reverseBits` |
| Adding column by column in base 2 | carry | `Carry.addInBase` |
| The same columns on the chip's 32 bits | new | `PowerOfTwoCheck.addByColumns` |
| Sum of Two Integers, xor and carry | new | `PowerOfTwoCheck.getSum` |


## What it costs

The power test is one step whatever the number: 10,000,000 tests for the 10,000,000 numbers. Reversing bits takes one step per place, 32. The xor and carry rounds last as long as the longest run of carries: a million random sums took 5,091,438 rounds, about 5 each and 22 at worst, against 32 columns each.


## Where it came from

The trick of n and (n minus 1) for clearing the lowest one bit is credited to Peter Wegner, who used it to count bits in 1960 [label: documented] [src: P. Wegner, A technique for counting ones in a binary computer, Communications of the ACM 3(5), 1960]. Adding with xor for the sum and and for the carries is how a half adder is wired, and the loop is common folklore [label: folklore].


## Unlocked

- LC 190 Reverse Bits · anchor
- LC 231 Power of Two · anchor
- LC 371 Sum of Two Integers · anchor
- LC 342 Power of Four · constraint


## The hook

The bracket is drawn and the team names go up on the board, but two clerks copied the sign-up sheet by hand, and their spellings of some names differ. To agree, each clerk may cross out letters from their own copy until the two match, and the scoreboard charges each crossed-out letter its character code, so crossing out a z costs more than an a. What is the cheapest way to make two spellings equal? The longest shared run of letters from stop 231 counted letters kept. Can the same table count cost instead?
