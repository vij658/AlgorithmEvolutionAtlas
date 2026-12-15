---
stop: count-set-bits-kernighan
title: Count set bits (Kernighan)
class: CountSetBitsKernighan
builds_on: accumulator
ideas: I-A0801
borrows:
status: draft
date: 2026-12-15
---

## The scene

A warehouse on the edge of town has 32 loading doors, numbered 0 to 31, and one small controller that watches them all. Once a second it sends the office a single number, a 32-bit word: bit 0 is door 0, bit 1 is door 1, and so on up to door 31, with a 1 for an open door and a 0 for a shut one. The night manager does not care which doors are open. She wants one figure on her screen, how many, because the heating bill depends on it and the insurer asks about it.

At ten past two the word that comes in is 1,073,741,953. Somewhere in those digits is the answer, and it is a small one. Over a whole night the controller sends 86,400 of these words, one a second, and every one of them needs its count. The machine has to read a number as a row of lamps and say how many are lit.

## In hand

From The running total you have the variable that lives outside the loop and is updated once a round: here it will be `count`, starting at 0 and going up by one for every lamp that is lit. From Double and halve you have the two tools for looking at bits one at a time: `n & 1` reads the lowest bit, and `n >>= 1` halves the number, sliding every bit one place to the right. From Xor cancels itself you have `^`, which marks with a 1 every place where two words disagree. This chapter also calls `Accumulator.isEven` from The running total, to ask whether the number of open doors is even.

## First try

Read the lamps one at a time. Look at the lowest bit with `n & 1` and add it to the count, then halve the number to bring the next door down into the lowest place, and repeat until nothing is left. Every bit gets one look, so the count is right, and for a quiet word with only the lowest few doors in play the loop is over in a handful of rounds.

## The wall

Two things go wrong, one of them quietly and one of them loudly.

The quiet one is waste. The word 1,073,741,953 is doors 0, 7 and 30: three open doors. But the loop cannot stop until the number is zero, and door 30 keeps it alive for 31 rounds, 28 of them spent reading shut doors. A night of words like that is 86,400 × 31 = 2,678,400 rounds to report numbers that are mostly 2 or 3.

The loud one is door 31. In a Java `int` the top bit is the sign, so a word with door 31 open is a negative number. The loop `while (n > 0)` sees a negative word and stops at once, reporting 0 open doors with the big door standing wide. Change it to `while (n != 0)` and it is worse: `>>` copies the sign bit in from the left as it halves, so -2,147,483,648 halves to -1,073,741,824 and on down to -1, and -1 halves to -1 for ever. There is a second shift, `>>>`, that brings in a 0 from the left instead, and with it the loop does end, but only after all 32 rounds, every time door 31 is open.

## The turn

What you want is a loop that visits only the lit lamps. The trick is in what subtracting 1 does to a binary number. Take 12, which is 1100. Subtract 1 and you get 11, which is 1011: the lowest 1 turned into a 0, and every 0 below it turned into a 1, while everything above it stayed as it was. That is borrowing, the mirror image of the carry from Carry the one.

Now put the two side by side with `&`, which keeps a 1 only where both numbers have one. Above the lowest 1 the two numbers agree, so those bits survive. At the lowest 1 and below it they disagree everywhere, so all of those vanish. 1100 & 1011 is 1000. In one step, `x & (x - 1)` has switched off exactly the lowest lit lamp and touched nothing else.

So keep doing it and count. Each round puts out one lamp, the running total goes up by one, and when the number reaches zero the count is the number of lamps that were lit. The word with doors 0, 7 and 30 takes three rounds instead of 31. It also cures door 31, because the trick never looks at signs. The word with only door 31 open is -2,147,483,648; subtract 1 and it wraps round to 2,147,483,647, which shares no bit with it, so one round leaves 0 and the count is 1.

The new idea is small: subtracting one flips the lowest 1 and everything under it, and `&` keeps only what did not flip. It joins the running total, which does the counting, to the bit tools from Double and halve. And once you can count lit lamps cheaply, a lot of questions turn into counting. How many doors changed between two readings? Xor them, so that every changed door is a 1, and count. Is the number of open doors even? Count, and ask.

## The tool

```java
public class CountSetBitsKernighan {
    public static long rounds;                         // loop rounds, so we can count the work

    // The first try: look at the lowest bit, then slide the word right. >>> brings in a 0 from the left,
    // so a word with door 31 open (a negative int) still reaches zero, after 32 rounds.
    public static int countByShifting(int n) {
        int count = 0;
        while (n != 0) {
            rounds++;
            count += n & 1;
            n >>>= 1;
        }
        return count;
    }

    // The turn: n & (n - 1) switches off exactly the lowest 1 bit, so the loop runs once per lit lamp.
    public static int count(int n) {
        int count = 0;
        while (n != 0) {
            rounds++;
            n &= n - 1;
            count++;
        }
        return count;
    }

    // How many doors changed between two readings (Minimum Bit Flips): xor marks the changes, then count.
    public static int doorsChanged(int before, int after) {
        return count(before ^ after);
    }

    // Is the number of open doors even?
    public static boolean evenlyManyOpen(int n) {
        return Accumulator.isEven(count(n));
    }

    // Shutting doors only: how many doors must close to go from 'now' to 'wanted'? -1 if 'wanted' needs
    // a door open that is shut now (Number of Bit Changes to Make Two Integers Equal).
    public static int closingsOnly(int now, int wanted) {
        if ((now & wanted) != wanted) return -1;
        return count(now ^ wanted);
    }

    // Add up the values whose place, written in binary, has exactly k ones (Sum of Values at Indices With K Set Bits).
    public static int sumAtPlacesWithKBits(int[] values, int k) {
        int total = 0;
        for (int i = 0; i < values.length; i++) {
            if (count(i) == k) total += values[i];
        }
        return total;
    }

    // How many numbers from lo to hi have a prime number of 1 bits.
    public static int primeBitCounts(int lo, int hi) {
        boolean[] prime = new boolean[33];
        int[] primes = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31};
        for (int p : primes) prime[p] = true;
        int found = 0;
        for (int x = lo; x <= hi; x++) {
            if (prime[count(x)]) found++;
        }
        return found;
    }

    // Build every value from zeros with two moves, "add 1 to one entry" and "double every entry":
    // each 1 bit costs one add, and the doublings are shared, as many as the longest value has bits after
    // its first (Minimum Numbers of Function Calls to Make Target Array).
    public static int fewestCalls(int[] target) {
        int adds = 0, highest = 0;
        for (int v : target) {
            adds += count(v);
            int bits = 0;
            for (int x = v; x > 1; x >>= 1) bits++;    // the doublings this value needs on its own
            if (bits > highest) highest = bits;
        }
        return adds + highest;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int twoTen = 1 | (1 << 7) | (1 << 30);         // doors 0, 7 and 30
        assert twoTen == 1_073_741_953;
        rounds = 0;
        assert countByShifting(twoTen) == 3 && rounds == 31;
        rounds = 0;
        assert count(twoTen) == 3 && rounds == 3;
        assert 86_400L * 31 == 2_678_400L && 86_400L * 3 == 259_200L;
        assert (12 & 11) == 8;                         // 1100 & 1011 = 1000
        rounds = 0;
        assert count(Integer.MIN_VALUE) == 1 && rounds == 1;   // only door 31 open
        rounds = 0;
        assert countByShifting(Integer.MIN_VALUE) == 1 && rounds == 32;
        assert count(-1) == 32 && count(0) == 0;
        assert doorsChanged(10, 7) == 3;               // 1010 against 0111
        assert !evenlyManyOpen(twoTen) && evenlyManyOpen(-1);
        assert closingsOnly(13, 4) == 2 && closingsOnly(21, 21) == 0 && closingsOnly(14, 13) == -1;
        assert sumAtPlacesWithKBits(new int[]{5, 10, 1, 5, 2}, 1) == 13;
        assert primeBitCounts(6, 10) == 4 && primeBitCounts(10, 15) == 5;
        assert fewestCalls(new int[]{1, 5}) == 5 && fewestCalls(new int[]{2, 2}) == 3 && fewestCalls(new int[]{4, 2, 5}) == 6;
    }

    public static void main(String[] args) {
        selfCheck();
        int twoTen = 1_073_741_953;
        rounds = 0;
        int a = countByShifting(twoTen);
        long slow = rounds;
        rounds = 0;
        int b = count(twoTen);
        System.out.println("doors 0, 7, 30: shifting says " + a + " in " + slow + " rounds; clearing says " + b + " in " + rounds);
        rounds = 0;
        System.out.println("door 31 alone: " + count(Integer.MIN_VALUE) + " open, " + rounds + " round");
        System.out.println("a night of such words, shifting: " + 86_400L * 31 + " rounds; clearing: " + 86_400L * 3);
        System.out.println("doors changed between 10 and 7: " + doorsChanged(10, 7));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: read the lowest bit, slide right | new | `CountSetBitsKernighan.countByShifting` |
| Switch off the lowest lit lamp and count, until none is left | new | `CountSetBitsKernighan.count` |
| Doors that changed: xor, then count | new | `CountSetBitsKernighan.doorsChanged` |
| Is the count even? | accumulator | `Accumulator.isEven` |
| Close doors only, or say it cannot be done | new | `CountSetBitsKernighan.closingsOnly` |
| Add up the values at places with k ones | new | `CountSetBitsKernighan.sumAtPlacesWithKBits` |
| Count the numbers whose ones make a prime | new | `CountSetBitsKernighan.primeBitCounts` |
| One add per 1 bit, doublings shared | new | `CountSetBitsKernighan.fewestCalls` |

## What it costs

One round per lit lamp, and nothing else. The word for doors 0, 7 and 30 takes 3 rounds where shifting took 31, and the word with only door 31 open takes 1 round where shifting took 32. The worst case is every lamp lit, -1, which takes 32 rounds, no more than shifting. A night of three-door words costs 86,400 × 3 = 259,200 rounds against 2,678,400. Memory is the word and the count.

## Where it came from

The trick of clearing the lowest 1 bit to count the ones was published by Peter Wegner in a short note in 1960 [label: documented] [src: P. Wegner, "A technique for counting ones in a binary computer", Communications of the ACM 3(5), 1960, p. 322].

It carries Kernighan's name because The C Programming Language uses it in an exercise on bitwise operators, and many programmers met it there first [label: documented] [src: B. W. Kernighan and D. M. Ritchie, The C Programming Language, 2nd edition, 1988, exercise 2-9].

## Unlocked

- LC 191 Number of 1 Bits · anchor
- LC 1558 Minimum Numbers of Function Calls to Make Target Array · structure
- LC 762 Prime Number of Set Bits in Binary Representation · constraint
- LC 2859 Sum of Values at Indices With K Set Bits · constraint
- LC 3226 Number of Bit Changes to Make Two Integers Equal · constraint
- LC 2220 Minimum Bit Flips to Convert Number · combo
- LC 2354 Number of Excellent Pairs · combo
- LC 2749 Minimum Operations to Make the Integer Zero · combo
- LC 2997 Minimum Number of Operations to Make Array XOR Equal to K · combo
- LC 3199 Count Triplets with Even XOR Set Bits I · combo
- LC 3750 Minimum Number of Flips to Reverse Binary String · combo
- LC 3950 Exactly One Consecutive Set Bits Pair · combo
- LC 1356 Sort Integers by The Number of 1 Bits · combo
- LC 3011 Find if Array Can Be Sorted · combo

## The hook

Counting lit lamps was a question about one number. The next one is about a whole row of them. The night manager's log holds a week of readings, and one reading comes up in more than half of them: the warehouse's usual state. You could keep a tally for every reading you meet, but there is a way to find the one that holds the majority while carrying just two numbers along the row. What are the two numbers, and why can the row never fool them?
