---
stop: long-multiplication
title: A row for every digit
class: LongMultiplication
builds_on: carry
ideas: I-A0712
borrows:
status: draft
date: 2026-12-15
---

## The scene

You can add numbers of any length now. Next someone asks for a product: 123 times 456 to start with, then two fifty-digit numbers. The machine's own multiplication fails here exactly as its addition did, silently, once the answer passes nineteen digits. And again you remember what the pencil did.

You wrote 123 on top and 456 underneath, then did three small jobs: 123 times 6, 123 times 5 shifted one place to the left, and 123 times 4 shifted two places. Then you added the three rows. Look at what became of the idea from the last stop. The carry did not go away, it moved inside. Every row is a little multiplication with a carry of its own, and the rows are added together at the end.

## In hand

`Carry.addStrings` from the first stop: the sum of two numbers of any length. You will not write that loop again. This is the first time the Road asks you to reuse something instead of rebuilding it, which is the whole reason functions exist.

## First try

Do what the pencil did, in three parts. Multiply the top number by one digit of the bottom number, carrying as you go: that is the carry loop with a multiplication where the addition was. Shift the row left by writing zeros at its end. Then add the rows, and for that you only call `Carry.addStrings`.

## The wall

It works, and a quick count shows what it costs. Every digit of the top number meets every digit of the bottom number once, so two numbers of n digits need n times n digit products. That is not twice the work of adding, it is n times as much. Ten digits by ten digits is 100 products, a hundred by a hundred is 10,000, and a thousand by a thousand is a million. Make the numbers ten times longer and the work grows a hundredfold, with the addition of the rows piling more on top.

This is the first time on the Road that the work grows faster than the size of the input. It will not be the last.

## The turn

There is nothing clever here yet, only a way of seeing. A product is a sum of shifted rows, and a row is a carry loop. Neither part is new: one is the previous stop, the other is the previous stop with a `*` where it had a `+`. What is new is the shape, a loop inside a loop, and the habit of asking how many times the inner body runs. Here it runs n times m.

## The tool

```java
public class LongMultiplication {
    public static long steps;                          // digit-by-digit products made

    // One digit times a long number written as text. The carry from stop 1, now inside a multiply.
    public static String timesDigit(String a, int d) {
        StringBuilder out = new StringBuilder();
        int carry = 0;
        for (int i = a.length() - 1; i >= 0; i--) {
            steps++;
            int column = (a.charAt(i) - '0') * d + carry;
            out.append((char) ('0' + column % 10));
            carry = column / 10;
        }
        if (carry > 0) out.append((char) ('0' + carry));
        return out.reverse().toString();
    }

    // Multiply two non-negative numbers written as text, of any length (Multiply Strings).
    public static String multiply(String a, String b) {
        if (a.equals("0") || b.equals("0")) return "0";
        String total = "0";
        for (int k = 0; k < b.length(); k++) {         // one row for each digit of b, from the right
            int d = b.charAt(b.length() - 1 - k) - '0';
            if (d == 0) continue;                      // a row of zeros adds nothing
            String row = timesDigit(a, d) + "0".repeat(k);   // shift the row k places to the left
            total = Carry.addStrings(total, row);      // adding the rows is stop 1 again
        }
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert multiply("123", "456").equals("56088");
        assert multiply("999", "999").equals("998001");
        assert multiply("0", "12345").equals("0");
        assert multiply("100", "100").equals("10000");
        String x = "9".repeat(60), y = "8".repeat(45);
        assert multiply(x, y).equals(new java.math.BigInteger(x).multiply(new java.math.BigInteger(y)).toString());
        steps = 0;
        multiply("7".repeat(100), "3".repeat(100));
        assert steps == 10000;                         // n digits times m digits: n times m products
    }

    public static void main(String[] args) {
        selfCheck();
        steps = 0;
        Carry.steps = 0;
        System.out.println("123 x 456 = " + multiply("123", "456") + "   (" + steps + " digit products, " + Carry.steps + " columns added)");
        for (int n : new int[]{10, 100, 1000}) {
            steps = 0;
            Carry.steps = 0;
            multiply("7".repeat(n), "3".repeat(n));
            System.out.println(n + " digits x " + n + " digits: " + steps + " digit products + " + Carry.steps + " columns added = " + (steps + Carry.steps));
        }
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Add the shifted rows together | carry | `Carry.addStrings` |
| The carry inside each row: the same idea as stop 1, now with a multiply | new | `LongMultiplication.timesDigit` |
| A loop inside a loop, each row shifted by appending zeros | new | `LongMultiplication.multiply` |

## What it costs

The digit products number exactly n times m: the check at the end of the code asserts 10,000 for two 100-digit numbers. The additions come on top. The run above gives the totals: 255 small steps for 10 digits, 25,050 for 100 digits and 2,500,500 for 1,000 digits. Ten times the length costs about a hundred times the work. Memory is one row at a time plus the running total.

## Where it came from

The school method is a descendant of the positional arithmetic in the last stop, but who first wrote multiplication as shifted rows is not recorded [label: unknown]. In 1960 a student, Anatoly Karatsuba, found that the n-times-n count can be beaten. The Road comes back to him when it reaches divide and conquer [label: documented] [src: Karatsuba and Ofman, Doklady Akademii Nauk SSSR 145 (1962)].

## Unlocked

- LC 43 Multiply Strings · anchor

## The hook

Multiplying is slow, but at least it is honest work: every digit meets every digit. Now suppose one of the numbers is not fifty digits long but simply large, a million or a billion, and you decide to multiply by adding the other number that many times. Nobody will wait for that. Three and a half thousand years ago, scribes in Egypt had a way to do it in about twenty steps, and they did not even have a multiplication table.
