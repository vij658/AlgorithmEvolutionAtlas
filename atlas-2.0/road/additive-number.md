---
stop: additive-number
title: Additive number
class: AdditiveNumber
builds_on: backtracking carry
ideas: I-A0578
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The auditor has a ledger tape on which a run of figures was printed, each figure the sum of the two before it. The printer dropped every space, and one digit was smudged in the copy, so the tape now reads 1123581321345589144234. The auditor must say whether this string can be cut back into a run where each figure after the second is the sum of the two before. The report goes to the board on Thursday, and the answer decides whether the copy is accepted.

## In hand

From stop 1 (carry) the column addition of two numbers written as digit strings, however long they are. From stop 67 (backtracking) the search that makes one choice, goes deeper, and takes the choice back to try the next one when the path fails.

## First try

Cut the tape in every possible way, between any two digits or not, and for each complete cutting check that every figure after the second is the sum of the two before it.

## The wall

A tape of 22 digits has 21 gaps, and each gap is cut or not: 2,097,152 cuttings, all of them checked because none works. Every extra digit doubles the count, so a tape of 40 digits would take more than half a trillion.

## The turn

Only the first two figures are a real choice. Once they are cut, their sum says exactly what must come next on the tape, and then the next sum, and so on. So try each length for the first figure and each for the second, and walk the rest of the tape, adding with carry and checking that the sum is printed there. Here that is 83 sums worked out to show the tape cannot be a true run.

## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class AdditiveNumber {
    public static long tries;                            // whole cuttings tried, or sums worked out

    // The first try: cut the tape in every possible way, and for each way check that every number after
    // the second is the sum of the two before it.
    public static boolean additiveByCutting(String tape) {
        tries = 0;
        return cutAll(tape, 0, new ArrayList<>());
    }

    private static boolean cutAll(String tape, int at, List<String> parts) {
        if (at == tape.length()) { tries++; return parts.size() >= 3 && follows(parts); }
        for (int end = at + 1; end <= tape.length(); end++) {
            parts.add(tape.substring(at, end));
            boolean ok = cutAll(tape, end, parts);
            parts.remove(parts.size() - 1);
            if (ok) return true;
        }
        return false;
    }

    private static boolean follows(List<String> parts) {
        for (String p : parts) if (p.length() > 1 && p.charAt(0) == '0') return false;
        for (int i = 2; i < parts.size(); i++) {
            if (!Carry.addStrings(parts.get(i - 2), parts.get(i - 1)).equals(parts.get(i))) return false;
        }
        return true;
    }

    // The turn: only the first two numbers are a choice. Once they are cut, the sum says what must come next,
    // so the rest of the tape is either that sum written out, or the choice was wrong.
    public static boolean additive(String tape) {
        tries = 0;
        int n = tape.length();
        for (int i = 1; i <= n / 2; i++) {
            if (i > 1 && tape.charAt(0) == '0') break;
            for (int j = 1; Math.max(i, j) <= n - i - j; j++) {
                if (j > 1 && tape.charAt(i) == '0') break;
                if (forced(tape, tape.substring(0, i), tape.substring(i, i + j), i + j)) return true;
            }
        }
        return false;
    }

    private static boolean forced(String tape, String a, String b, int at) {
        while (at < tape.length()) {
            String c = Carry.addStrings(a, b);
            tries++;
            if (!tape.startsWith(c, at)) return false;
            at += c.length();
            a = b; b = c;
        }
        return true;
    }

    // Split the tape into numbers that each fit in an int, each the sum of the two before; empty if none.
    public static List<Integer> split(String tape) {
        List<Integer> seq = new ArrayList<>();
        return splitFrom(tape, 0, seq) ? seq : new ArrayList<>();
    }

    private static boolean splitFrom(String tape, int at, List<Integer> seq) {
        if (at == tape.length()) return seq.size() >= 3;
        long value = 0;
        for (int end = at; end < tape.length(); end++) {
            if (end > at && tape.charAt(at) == '0') break;
            value = value * 10 + (tape.charAt(end) - '0');
            if (value > Integer.MAX_VALUE) break;
            int k = seq.size();
            if (k >= 2) {
                long want = (long) seq.get(k - 1) + seq.get(k - 2);
                if (value < want) continue;
                if (value > want) break;
            }
            seq.add((int) value);
            if (splitFrom(tape, end + 1, seq)) return true;
            seq.remove(seq.size() - 1);
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 306: "112358" and "199100199" are additive; "1023" is not (no number may start with 0).
        assert additive("112358") && additive("199100199") && !additive("1023") && additive("101");
        assert additiveByCutting("112358") && additiveByCutting("199100199") && !additiveByCutting("1023");
        assert additive("11235813213455891442333776109871597258441816765");
        // LC 842: "1101111" splits as 11, 0, 11, 11; "112358130" cannot be split.
        List<Integer> s = split("1101111");
        assert s.size() == 4 && s.get(0) == 11 && s.get(1) == 0 && s.get(3) == 11;
        assert split("112358130").isEmpty() && split("0123").isEmpty();
        String smudged = "1123581321345589144234";
        boolean a = additiveByCutting(smudged); long slow = tries;
        boolean b = additive(smudged); long fast = tries;
        assert !a && !b && additive("1123581321345589144233");
        assert slow == 2_097_152 && fast == 83;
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
| Add two numbers written as digits | carry | `Carry.addStrings` |
| First try: every cutting | new | `AdditiveNumber.additiveByCutting` |
| Choose the first two, the rest is forced | new | `AdditiveNumber.additive` |
| Split into figures that fit in an int | new | `AdditiveNumber.split` |

## What it costs

At most the square of the tape's length in choices for the first two figures, each followed by a walk along the rest, and only the two latest figures kept.

## Where it came from

Checking whether a digit string splits into an additive run is a common puzzle exercise with no single known source [label: folklore].

## Unlocked

- LC 306 Addictive Number · anchor
- LC 842 Split Array into Fibonacci Sequence · structure

## The hook

The dairy has two churns, one of 30,000 litres and one of 29,988, and a tanker driver asks for exactly 20,000 litres. The churns have no marks, so the only moves are to fill one, empty one, or pour one into the other. Pouring every way until the amount shows up could take a long time. Can it be settled sooner?
