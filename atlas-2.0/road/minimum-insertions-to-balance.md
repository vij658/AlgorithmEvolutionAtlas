---
stop: minimum-insertions-to-balance
title: Minimum insertions to balance
class: MinimumInsertionsToBalance
builds_on: balanced-parentheses
ideas: I-A0480
borrows:
status: draft
date: 2026-12-16
---

## The scene

A code editor opens a file of 200,000 round brackets that do not match up, left behind by a broken export tool last night. The editor may only add brackets, never take any away, because the file's other tools count on every bracket already there. It wants to add as few as it can so that every opener has its own closer after it, and it wants to tell the user that number of added brackets before it changes anything at all.


## In hand

From stop 45 (balanced parentheses) the stack where every opener waits until a closer cancels it, the check that a row is balanced, and the fewest brackets to take out so a row is well made.


## First try

Wipe out every neighbouring pair of an opener and a closer, again and again, reading the whole row each time, until none is left. What remains looks like closers then openers, and each needs one bracket added.


## The wall

Each sweep only removes the innermost pairs, so a deeply nested file needs many sweeps over a long row. Finding that 214 brackets must be added takes 19,280,754 characters read, almost a hundred full readings of the whole file.


## The turn

With one kind of bracket, the stack of stop 45 only ever holds openers, so only its height matters and a counter will do. Read the file once. An opener adds one to the count; a closer takes one off, or, if nothing is open, needs an opener added before it. Whatever is still open at the end needs a closer after it. One reading, 200,000 characters, the same 214.


## The tool

```java
public class MinimumInsertionsToBalance {
    public static long work;                             // characters read

    // The editor's file: n round brackets, a little more likely to open than to close near the start.
    public static String brackets(int n, long seed) {
        StringBuilder b = new StringBuilder();
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 0x5851F42D4C957F2DL + 1442695040888963407L;
            b.append((x >>> 33) % 100 < (i < n / 2 ? 52 : 48) ? '(' : ')');
        }
        return b.toString();
    }

    // The first try: wipe out every neighbouring pair () again and again, reading the whole row each time,
    // until none is left. What is left looks like ))((, and each of those needs one bracket added.
    public static int addedByWiping(String row) {
        String s = row;
        while (true) {
            work += s.length();
            String t = s.replace("()", "");
            if (t.length() == s.length()) return s.length();
            s = t;
        }
    }

    // The turn: the stack of stop 45 only ever holds the same opener, so only its height matters, and a
    // counter will do. A closer with nothing open needs an opener added before it; whatever is still open
    // at the end needs a closer added after it. One pass.
    public static int added(String row) {
        int open = 0, add = 0;
        for (int i = 0; i < row.length(); i++) {
            work++;
            if (row.charAt(i) == '(') open++;
            else if (open > 0) open--;
            else add++;
        }
        return add + open;
    }

    // The mended row itself: an opener in front of each closer that had nothing open, closers at the end.
    public static String mended(String row) {
        StringBuilder out = new StringBuilder();
        int open = 0;
        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            if (c == '(') open++;
            else if (open > 0) open--;
            else out.append('(');
            out.append(c);
        }
        for (; open > 0; open--) out.append(')');
        return out.toString();
    }

    // Minimum Insertions to Balance a Parentheses String: each opener needs two closers in a row. Count the
    // closers still owed; a lone closer needs its partner added, and a pair with nothing open needs an opener.
    public static int addedForDoubleClosers(String s) {
        int owed = 0, add = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') {
                if (owed % 2 == 1) { add++; owed--; }   // the opener before was left with half a pair: close it
                owed += 2;
            } else {
                owed--;
                if (owed < 0) { add++; owed += 2; }      // nothing open: add an opener for this closer
            }
        }
        return add + owed;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1541: (())) gives 1, ()) gives 0, ))())( gives 3, (((((( gives 12, ))))))) gives 5.
        assert addedForDoubleClosers("(()))") == 1 && addedForDoubleClosers("())") == 0;
        assert addedForDoubleClosers("))())(") == 3 && addedForDoubleClosers("((((((") == 12;
        assert addedForDoubleClosers(")))))))") == 5;
        assert added("())") == 1 && added("(((") == 3 && added("()))((") == 4;
        for (long seed = 1; seed <= 30; seed++) {
            String r = brackets(5 + (int) (seed * 7), seed);
            int a = added(r);
            assert a == addedByWiping(r) && BalancedParentheses.balanced(mended(r)) && mended(r).length() == r.length() + a;
            assert a == r.length() - BalancedParentheses.fewestRemoved(r).length();
        }
        String file = brackets(200_000, 2026L);
        work = 0; int slow = addedByWiping(file); long wiped = work;
        work = 0; int fast = added(file); long read = work;
        assert slow == fast && fast == 214 && wiped == 19_280_754 && read == 200_000;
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
| Is a row balanced? | balanced-parentheses | `BalancedParentheses.balanced` |
| The fewest brackets to take out | balanced-parentheses | `BalancedParentheses.fewestRemoved` |
| The broken file | new | `MinimumInsertionsToBalance.brackets` |
| First try: wipe out pairs until none are left | new | `MinimumInsertionsToBalance.addedByWiping` |
| One pass with a counter | new | `MinimumInsertionsToBalance.added` |
| The mended row itself | new | `MinimumInsertionsToBalance.mended` |
| Each opener needs two closers | new | `MinimumInsertionsToBalance.addedForDoubleClosers` |


## What it costs

One reading of the file and one counter, so time in step with its length and no room beyond two numbers. The mended row needs room for the file and the added brackets.


## Where it came from

Counting unmatched openers and closers in one pass to find the fewest additions is a standard bracket exercise [label: folklore].


## Unlocked

- LC 1541 Minimum Insertions to Balance a Parentheses String · anchor


## The hook

A shop's ledger lists 20,000 days of net takings, some days a gain and some a loss. The accountant wants the number of stretches of days that add up to exactly 100. Adding up every stretch is slow, and losses rule out a sliding window. Is there a single pass?
