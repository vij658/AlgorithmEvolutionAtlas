---
stop: long-division-to-decimal-digits
title: Long division to decimal digits
class: LongDivisionToDecimalDigits
builds_on: 
ideas: I-W0040
borrows: HashMap Map
status: draft
date: 2026-12-16
---

## The scene

The bookkeeper of a large partnership must write each partner's share as a decimal on the year-end statement, and one share is one part in 30,011 of the profit. The digits go on and on, and the rules of the statement say the repeating block must be written once, in brackets, so the auditor can check the figure exactly. The block could be thousands of digits long. The statement goes to the auditors on Friday, together with every other partner's share.


## In hand

Long division from school: divide, write the digit, multiply the remainder by ten, and divide again. A table indexed by the value itself, from direct addressing, and the habit of reading a list from the start to see whether something came before.


## First try

Do the long division, keeping every remainder in a list, and after each new remainder read the list from the start to see whether that remainder came up before. When it has, the digits since then repeat.


## The wall

One part in 30,011 repeats only after 30,010 digits, and every new remainder reads all the remainders before it: 450,285,046 compares to find the block. A share with a longer block would grow with the square of its length.


## The turn

The next digit depends only on the remainder, so the same remainder means the same digits from then on. A remainder is always smaller than 30,011, so keep a table indexed by the remainder itself, holding the digit place where it first came up. Each step looks up one box. When a remainder is found in the table, the block runs from its first place to here: 30,010 digits, found in 30,011 looks. For fractions of any size, a hash map plays the table.


## The tool

```java
import java.util.HashMap;
import java.util.Map;

public class LongDivisionToDecimalDigits {
    public static long looks;                            // remainders compared or looked up

    // The first try: do the long division, keeping every remainder in a list, and after each new remainder read
    // the list from the start to see whether it came up before. Returns the length of the repeating block.
    public static int periodByScanning(int num, int den) {
        int[] seen = new int[den + 1];
        int count = 0, r = num % den;
        while (r != 0) {
            for (int i = 0; i < count; i++) { looks++; if (seen[i] == r) return count - i; }
            seen[count++] = r;
            r = r * 10 % den;
        }
        return 0;
    }

    // The turn: a table indexed by the remainder itself, holding the digit place where it first came up. A
    // remainder seen again means the digits since then repeat for ever.
    public static int period(int num, int den) {
        int[] firstAt = new int[den];
        int place = 1, r = num % den;
        while (r != 0) {
            looks++;
            if (firstAt[r] != 0) return place - firstAt[r];
            firstAt[r] = place++;
            r = r * 10 % den;
        }
        return 0;
    }

    // The fraction written out, with the repeating block in brackets: each step multiplies the remainder by ten,
    // divides for the next digit, and checks the table of remainders.
    public static String toDecimal(int numerator, int denominator) {
        if (numerator == 0) return "0";
        StringBuilder b = new StringBuilder();
        if ((numerator < 0) != (denominator < 0)) b.append('-');
        long n = Math.abs((long) numerator), d = Math.abs((long) denominator);
        b.append(n / d);
        long r = n % d;
        if (r == 0) return b.toString();
        b.append('.');
        Map<Long, Integer> firstAt = new HashMap<>();
        while (r != 0) {
            if (firstAt.containsKey(r)) {
                b.insert((int) firstAt.get(r), '(').append(')');
                break;
            }
            firstAt.put(r, b.length());
            r *= 10;
            b.append(r / d);
            r %= d;
        }
        return b.toString();
    }

    private static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }

    // A written number such as 0.1(6) as an exact fraction, top and bottom with no common factor.
    public static long[] asFraction(String s) {
        int dot = s.indexOf('.'), open = s.indexOf('(');
        String whole = dot < 0 ? s : s.substring(0, dot);
        String fixed = dot < 0 ? "" : s.substring(dot + 1, open < 0 ? s.length() : open);
        String rep = open < 0 ? "" : s.substring(open + 1, s.length() - 1);
        long shift = 1, block = 1;
        for (int i = 0; i < fixed.length(); i++) shift *= 10;
        for (int i = 0; i < rep.length(); i++) block *= 10;
        long top, bottom;
        if (rep.isEmpty()) {
            bottom = shift;
            top = Long.parseLong(whole) * shift + (fixed.isEmpty() ? 0 : Long.parseLong(fixed));
        } else {
            bottom = shift * (block - 1);
            long head = Long.parseLong(whole) * shift + (fixed.isEmpty() ? 0 : Long.parseLong(fixed));
            top = head * (block - 1) + Long.parseLong(rep);
        }
        long g = gcd(top, bottom);
        return new long[] {top / g, bottom / g};
    }

    public static boolean sameNumber(String s, String t) {
        long[] a = asFraction(s), b = asFraction(t);
        return a[0] == b[0] && a[1] == b[1];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 166 and LC 972.
        assert toDecimal(1, 2).equals("0.5") && toDecimal(2, 1).equals("2") && toDecimal(4, 333).equals("0.(012)");
        assert toDecimal(1, 6).equals("0.1(6)") && toDecimal(-50, 8).equals("-6.25") && toDecimal(-1, -2147483648).equals("0.0000000004656612873077392578125");
        assert sameNumber("0.(52)", "0.5(25)") && sameNumber("0.1666(6)", "0.166(66)") && sameNumber("0.9(9)", "1.");
        assert !sameNumber("0.(5)", "0.5");
        for (int d = 2; d <= 300; d++) {
            int p = period(1, d);
            assert p == periodByScanning(1, d);
            String s = toDecimal(1, d);
            int open = s.indexOf('(');
            assert open < 0 ? p == 0 : s.length() - open - 2 == p;
        }
        assert period(1, 7) == 6 && period(1, 97) == 96;
        looks = 0; int a = periodByScanning(1, 30_011); long slow = looks;
        looks = 0; int b = period(1, 30_011); long fast = looks;
        assert a == 30_010 && b == 30_010 && slow == 450_285_046 && fast == 30_011;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: read the list of remainders | new | `LongDivisionToDecimalDigits.periodByScanning` |
| A table indexed by remainder | new | `LongDivisionToDecimalDigits.period` |
| The fraction written out with brackets | new | `LongDivisionToDecimalDigits.toDecimal` |
| A written decimal as an exact fraction | new | `LongDivisionToDecimalDigits.asFraction` |
| Do two written decimals agree? | new | `LongDivisionToDecimalDigits.sameNumber` |


## What it costs

One division and one table look per digit, so time in step with the number of digits before the repeat closes, and a table as large as the divisor.


## Where it came from

That a fraction's decimal repeats once a remainder repeats, with a block shorter than the divisor, was worked out by Gauss [label: documented] [src: Gauss, Disquisitiones Arithmeticae, 1801, articles 312 to 318].


## Unlocked

- LC 166 Fraction to Recurring Decimal · anchor
- LC 972 Equal Rational Numbers · combo


## The hook

The badge office issued badges numbered from 600,000,000 to 640,000,000, and the door controller can only be given the bits that every one of those badge numbers has switched on. Combining forty million badge numbers one at a time would take a while. Is there a way to see the shared bits from the two ends alone?
