---
stop: remove-k-digits
title: Remove K digits
class: RemoveKDigits
builds_on: next-smaller-element
ideas: I-A0155
borrows:
status: draft
date: 2026-12-15
---

## The scene

At the end of the evening the children's table gets a card with the night's total printed on it, 8,720,461, and a rule: cross out exactly three digits, keep the rest in order, and make the smallest number you can. Leading zeros don't count. One child crosses out the 8; another crosses out the 1 at the end. The teacher who set the puzzle wants to print a harder one for the bus home, a strip of 100,000 digits from the printer's test page with half of them to cross out, and needs to know the answer before handing it out.


## In hand

From Stack we have a pile with `StopStack.push`, `StopStack.pop` and `StopStack.peek`, and the habit of letting a new item knock off the items it beats. From Next smaller element we know that walking a row once with such a stack finds, for every item, the next item smaller than it, in one push and at most one pop each. From Assemble from digits we read a row of digits as one number, the leftmost worth most.


## First try

Try every way of choosing which digits stay, in order, and keep the smallest result. For the card, that means every choice of four digits to keep from the seven printed on it.


## The wall

The card needs 35 tries and gives 461. A 20-digit strip with ten to cross out needs 184,756, and the bus puzzle's choices outnumber the atoms in the world. A better rule comes from looking at the leftmost place that matters: cross out the first digit that is bigger than the one after it, then start again from the left. That finds the same answers, but on the strip it reads and shifts digits 3,749,975,000 times.


## The turn

The number is smallest when its leftmost digit is as small as possible, then the next, and so on. A digit followed by a smaller one should go, because removing it pulls the smaller digit one place to the left. So go left to right once with a stack, as in Next smaller element. Before a new digit goes on, take off every digit on top that is bigger than it, as long as crossings-out remain. If any crossings-out are left at the end, the stack only rises, so take them from the top.

The card goes 8, then 7 knocks off 8, 2 knocks off 7, 0 knocks off 2, and the three crossings-out are spent: 0, 4, 6, 1, which reads 461. The 20-digit strip takes 30 steps instead of 184,756 tries. The bus puzzle takes 150,000 steps: each digit pushed once and popped at most once. Its answer starts with 5,612 zeros, leaving a number 44,388 digits long. Turn the comparison round, knocking off smaller digits, and the same pass keeps the largest number instead: the strip's starts with a long run of nines.


## The tool

```java
public class RemoveKDigits {
    public static long steps;                            // digits read, compared or moved

    // The first try: every way to keep n - k of the digits, in order; keep the smallest.
    public static String removeByTryingAll(String num, int k) {
        best = null;
        tryFrom(num, 0, num.length() - k, new StringBuilder());
        return withoutLeadingZeros(best);
    }

    public static String best;

    public static void tryFrom(String num, int at, int left, StringBuilder kept) {
        if (left == 0) {
            steps++;
            String s = kept.toString();
            if (best == null || s.compareTo(best) < 0) best = s;   // same length, so text order is number order
            return;
        }
        if (num.length() - at < left) return;
        kept.append(num.charAt(at));
        tryFrom(num, at + 1, left - 1, kept);
        kept.setLength(kept.length() - 1);
        tryFrom(num, at + 1, left, kept);
    }

    public static String withoutLeadingZeros(String s) {
        int i = 0;
        while (i < s.length() - 1 && s.charAt(i) == '0') i++;
        return s.length() == 0 ? "0" : s.substring(i);
    }

    // The second try: k times, read from the left to the first digit that is bigger than the one after it,
    // and cross it out (the last digit if none is).
    public static String removeByRescanning(String num, int k) {
        char[] d = num.toCharArray();
        int n = d.length;
        for (int round = 0; round < k; round++) {
            int i = 0;
            while (i < n - 1 && d[i] <= d[i + 1]) { steps++; i++; }
            for (int j = i; j < n - 1; j++) { steps++; d[j] = d[j + 1]; }
            n--;
        }
        return withoutLeadingZeros(new String(d, 0, n));
    }

    // The turn: one pass with a stack. Before a digit goes on, take off every digit above it that is bigger,
    // while crossings-out remain. Each digit goes on once and comes off at most once.
    public static String keepSmallest(String num, int keep) {
        int k = num.length() - keep;
        int[] s = StopStack.newStack(num.length());
        for (int i = 0; i < num.length(); i++) {
            int digit = num.charAt(i) - '0';
            while (k > 0 && !StopStack.isEmpty(s) && StopStack.peek(s) > digit) { steps++; StopStack.pop(s); k--; }
            steps++;
            StopStack.push(s, digit);
        }
        while (k > 0) { StopStack.pop(s); k--; }        // no crossings-out used up: drop from the end
        return digitsOf(s);
    }

    public static String removeK(String num, int k) {
        return withoutLeadingZeros(keepSmallest(num, num.length() - k));
    }

    // The same pass with the comparison turned round keeps the largest number.
    public static String keepLargest(String num, int keep) {
        int k = num.length() - keep;
        int[] s = StopStack.newStack(num.length());
        for (int i = 0; i < num.length(); i++) {
            int digit = num.charAt(i) - '0';
            while (k > 0 && !StopStack.isEmpty(s) && StopStack.peek(s) < digit) { steps++; StopStack.pop(s); k--; }
            steps++;
            StopStack.push(s, digit);
        }
        while (k > 0) { StopStack.pop(s); k--; }
        return digitsOf(s);
    }

    // The stack read from the bottom up: the kept digits in their order.
    public static String digitsOf(int[] s) {
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= StopStack.size(s); i++) out.append((char) ('0' + s[i]));
        return out.toString();
    }

    public static String strip(int length, long seed) {
        StringBuilder b = new StringBuilder();
        long x = seed;
        for (int i = 0; i < length; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            b.append((char) ('0' + (int) ((x >>> 33) % 10)));
        }
        return b.toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        steps = 0; String card = removeByTryingAll("8720461", 3); long cardTries = steps;
        String cardStack = removeK("8720461", 3);

        String twenty = strip(20, 402_2026L);
        steps = 0; String t1 = removeByTryingAll(twenty, 10); long tries20 = steps;
        steps = 0; String t2 = removeByRescanning(twenty, 10); long rescan20 = steps;
        steps = 0; String t3 = removeK(twenty, 10); long stack20 = steps;

        String big = strip(100_000, 1673_2026L);
        steps = 0; String r1 = removeByRescanning(big, 50_000); long rescanBig = steps;
        steps = 0; String r2 = removeK(big, 50_000); long stackBig = steps;
        int zeros = 0;
        while (zeros < r2.length() && r2.charAt(zeros) == '0') zeros++;
        String largest = keepLargest(big, 50_000);

        assert card.equals("461") && cardTries == 35 && cardStack.equals("461");
        assert twenty.equals("53127301538226953725") && t1.equals("122653725") && t2.equals(t1) && t3.equals(t1);
        assert tries20 == 184_756 && rescan20 == 145 && stack20 == 30;
        assert r1.equals(r2) && r2.length() == 44_388 && keepSmallest(big, 50_000).startsWith("000000000000");
        assert rescanBig == 3_749_975_000L && stackBig == 150_000;
        assert largest.startsWith("999999999999");
        assert removeK("10200", 1).equals("200") && removeK("10", 2).equals("0");
        assert keepSmallest("3526", 2).equals("26") && keepLargest("9583", 2).equals("98");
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
| The first try: every choice of digits to keep | new | `RemoveKDigits.removeByTryingAll`, `RemoveKDigits.tryFrom` |
| Drop the leading zeros | new | `RemoveKDigits.withoutLeadingZeros` |
| The second try: cross out the first digit bigger than the next | new | `RemoveKDigits.removeByRescanning` |
| A pile of digits | stack | `StopStack.newStack`, `StopStack.push`, `StopStack.pop`, `StopStack.peek`, `StopStack.isEmpty`, `StopStack.size` |
| Knock off bigger digits while crossings-out remain | new | `RemoveKDigits.keepSmallest`, `RemoveKDigits.removeK` |
| The same pass keeping the largest | new | `RemoveKDigits.keepLargest` |
| The stack read from the bottom up | new | `RemoveKDigits.digitsOf` |
| The bus puzzle's strip | new | `RemoveKDigits.strip` |


## What it costs

Every digit is pushed once and popped at most once, so the pass costs about twice the number of digits, whatever number are crossed out. The stack holds at most every digit. Trying every choice costs the number of ways to choose, and crossing out one digit at a time from the left costs up to the length times the number crossed out.


## Where it came from

Keeping the smallest subsequence of a given length with a stack that pops larger digits is programming folklore, made widely known by interview collections. [label: folklore]


## Unlocked

- LC 402 Remove K Digits · anchor
- LC 1673 Find the Most Competitive Subsequence · structure
- LC 2030 Smallest K-Length Subsequence With Occurrences of a Letter · constraint
- LC 321 Create Maximum Number · combo


## The hook

The producer still has the night's minute totals from Next smaller element and wants a family tree of them: the busiest minute at the top, the busiest minute before it as its left child, the busiest after it as its right child, and so on down each side. Finding the busiest of each stretch again and again is slow on a long night. Can the stack build the whole tree in one pass?
