---
stop: carry
title: Carry the one
class: Carry
builds_on:
ideas: I-A0711
borrows:
status: draft
date: 2026-12-15
---

## The scene

Someone hands you two numbers and asks for their sum. They are long ones, forty digits each, the kind you meet when you count atoms or the ways to shuffle a deck of cards. Your language has a type for whole numbers and it will add the first pair you try without complaint. Then you give it two big ones, and it quietly hands back nonsense.

You already know the way out, because you learned it with a pencil long before you touched a computer. Write the numbers one above the other. Add the right-hand column, write down the ones digit, carry the rest to the next column, and keep moving left. This chapter teaches a machine to do exactly that, and points at the one small thing that makes it work.

## In hand

Almost nothing, and that is the point: this is the first step on the Road. You have a variable that holds a number, a loop that repeats, and two operators: `%`, the remainder after dividing, and `/`, division that drops the fraction.

## First try

Let the machine's own addition do it. A Java `long` holds numbers up to 9,223,372,036,854,775,807, which is nineteen digits. Add one to that and you do not get a bigger number. You get a huge negative one, because the counter wraps round like a car's odometer. Run the code below and the first line of its output shows it happening.

A piece of text can be as long as you like, so keep each number as text and do on the screen what the pencil did on the paper.

## The wall

Adding by hand looks like one step repeated, which is exactly where a first attempt goes wrong. The columns are not independent. Add 478 and 395: the right column gives 8 + 5 = 13, so you write 3, and something has to remember the 1. If your loop forgets it, you get 763 instead of 873.

Two more things catch people out. The numbers may have different lengths, so one of them runs out of digits while the other still has some. And the last column can still spill: 999 + 1 is 1000, which is longer than either number you started with.

## The turn

The whole trick is one extra variable, `carry`, that lives outside the loop. Each round it holds whatever the previous column spilled over. The round adds it in, writes down one digit, and puts the new spill back. Nothing else survives from one round to the next.

That is the first idea on the Road, and it is bigger than it looks: a loop that carries one small piece of memory from round to round. A running total, the largest value seen so far and the best answer so far are the same trick in other clothes, and you will meet them all.

Loop for as long as there is a digit left in either number or a carry left over. That single condition covers numbers of different lengths and the final spill together.

## The tool

```java
public class Carry {
    public static long steps;                          // columns visited, so we can count the work

    // Add two non-negative numbers written as text, in any base from 2 to 10, of any length.
    public static String addInBase(String a, String b, int base) {
        StringBuilder out = new StringBuilder();
        int i = a.length() - 1, j = b.length() - 1, carry = 0;
        while (i >= 0 || j >= 0 || carry > 0) {        // a digit left in either number, or a spill left over
            steps++;
            int column = carry;                        // start with what the last column spilled over
            if (i >= 0) column += a.charAt(i--) - '0';
            if (j >= 0) column += b.charAt(j--) - '0';
            out.append((char) ('0' + column % base));  // the digit we write down
            carry = column / base;                     // the spill we carry to the next column
        }
        return out.length() == 0 ? "0" : out.reverse().toString();
    }

    public static String addStrings(String a, String b) {
        return addInBase(a, b, 10);
    }

    // Plus One: add 1 to a number held as an array of digits, most significant first.
    public static int[] plusOne(int[] digits) {
        int carry = 1;
        for (int i = digits.length - 1; i >= 0 && carry > 0; i--) {
            steps++;
            int column = digits[i] + carry;
            digits[i] = column % 10;
            carry = column / 10;
        }
        if (carry == 0) return digits;
        int[] longer = new int[digits.length + 1];     // 999 + 1: every digit spilled, so the answer is longer
        longer[0] = 1;
        return longer;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert addStrings("478", "395").equals("873");
        assert addStrings("999", "1").equals("1000");
        assert addStrings("0", "0").equals("0");
        assert addInBase("1011", "11", 2).equals("1110");
        assert java.util.Arrays.equals(plusOne(new int[]{1, 2, 9}), new int[]{1, 3, 0});
        assert java.util.Arrays.equals(plusOne(new int[]{9, 9}), new int[]{1, 0, 0});
        String nines = "9".repeat(40);
        assert addStrings(nines, "1").equals("1" + "0".repeat(40));
        assert addStrings(nines, nines).equals(new java.math.BigInteger(nines).shiftLeft(1).toString());
        steps = 0;
        addStrings("1".repeat(1000), "2".repeat(1000));
        assert steps == 1000;                          // one round per column
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("The machine's own addition: " + Long.MAX_VALUE + " + 1 = " + (Long.MAX_VALUE + 1));
        steps = 0;
        System.out.println("478 + 395 = " + addStrings("478", "395") + "   (" + steps + " rounds)");
        steps = 0;
        System.out.println("999 + 1 = " + addStrings("999", "1") + "   (" + steps + " rounds)");
        System.out.println("1011 + 11 in binary = " + addInBase("1011", "11", 2));
        steps = 0;
        String forty = "9".repeat(40);
        System.out.println(forty + " + 1 = " + addStrings(forty, "1") + "   (" + steps + " rounds)");
        steps = 0;
        addStrings("1".repeat(1000), "2".repeat(1000));
        System.out.println("two 1000-digit numbers: " + steps + " rounds");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Walk both numbers from the right, one column per round | new | `Carry.addInBase` |
| Keep the spill from one column to the next | new | `Carry.addInBase` |
| Base ten is only a number: binary is the same loop with 2 | new | `Carry.addStrings` |
| Add one to a number held as an array of digits | new | `Carry.plusOne` |

## What it costs

One round per column, so two numbers of n digits take about n rounds. Double the digits and you double the work. The run above shows it: two 1,000-digit numbers take exactly 1,000 rounds, and the forty nines plus one take 41, the extra round being the final spill. Memory is the answer itself, one digit per round. For long numbers this is as good as addition can be, because every digit has to be read at least once.

## Where it came from

Carrying only makes sense once a digit's position decides its worth, and that idea came to the Arabic-speaking world from India. Al-Khwarizmi wrote a book on calculating with the Indian numerals in the early ninth century. The Arabic text is lost, and its twelfth-century Latin translation, *Algoritmi de numero Indorum*, is how the method reached Europe. The word algorithm is a Latin mangling of his name [label: documented] [src: Algoritmi de numero Indorum, the Latin translation of al-Khwarizmi's lost book]. Who first carried the spill, and when, is not recorded [label: unknown].

## Unlocked

- LC 415 Add Strings · anchor
- LC 67 Add Binary · constraint
- LC 66 Plus One · constraint
- LC 989 Add to Array-Form of Integer · structure
- later: LC 2 Add Two Numbers · needs linked lists, in Act 2

## The hook

Adding is one loop. Its cousin is the operation everyone dreaded at school: multiplication. The pencil method for it is built from carries too, but now there is a whole row of them for every digit of the second number, and the rows have to be added up at the end. That is plainly more work than adding. How much more?
