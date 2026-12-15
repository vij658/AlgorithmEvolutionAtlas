---
stop: bracket-depth-counter
title: Bracket depth counter
class: BracketDepthCounter
builds_on: accumulator
ideas: I-W0022
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café's second shop sends its own sheet, and its formulas use round brackets only. The old till there prints them faintly, and where the cashier could not tell an opener from a closer, or could not tell whether there was a bracket at all, they typed a star. Stripped down to its brackets, row 12,045 reads (*(*)*(**)*)(*(*(*)*)*)((**)*(*)*)*(*)**: forty marks, twenty of them stars. The accountant wants two answers for every row: how deeply its brackets nest at the worst place, and, for the starred rows, whether there is any way to read the stars that makes the row well made.

## In hand

From The running total you have one variable that lives outside the loop and is updated once per round, and `Accumulator.isEven` to ask whether a number is even. From Running best you know how to keep the largest value seen so far beside it. From Balanced parentheses you have the stack that matches every closer with the newest opener still waiting. This chapter uses only the running total, the running best inside it, and the evenness test.

## First try

Use the stack from Balanced parentheses, written out for one kind: push every opener, pop one for every closer, and keep the most boxes the stack ever held, which is the deepest nesting. For the stars, read each one in all three ways, as an opener, as a closer, or as nothing, and run the stack over every reading until one matches.

## The wall

The stars are where it breaks. Twenty stars with three readings each make 3 to the power 20 readings: 3,486,784,401 of them, each a full pass over the row's forty marks, about 139 billion marks read for one row of the sheet. Even without stars the stack is doing more than it needs to: on a row nested 1,200 deep it fills 1,200 boxes, and every one of them holds the same thing, a round opener.

## The turn

Look at what that stack holds. With one kind of bracket every box holds the same opener, so the stack knows exactly one thing: how many boxes are full. Replace it by that number. An opener adds one and a closer takes one away, so the count is the depth at every place; the row matches if the count never drops below zero and ends at zero. That is a running total, and the deepest nesting is the running best of it, kept alongside.

A star leaves the depth not as one number but as a range. Keep two counts: the lowest the depth could be here and the highest. An opener raises both, a closer lowers both, a star lowers the lowest and raises the highest, because it could be either. If even the highest drops below zero, no reading can save the row. If the lowest drops below zero, those readings were never possible, so lift it back to zero. At the end the row can be read as well made exactly when the lowest is zero. Row 12,045 is settled in 40 steps, not 3,486,784,401 readings. The same count runs the café's waiting room, where E is a guest coming in and L a guest leaving: the deepest count is the number of chairs it needs.

## The tool

```java
public class BracketDepthCounter {
    public static long steps;                            // characters read

    // The first try for one kind: the stack from Balanced parentheses, written out again in a row of boxes.
    // Returns the most boxes it ever held, or -1 if the row does not match.
    public static int deepestWithRow(String row) {
        char[] waiting = new char[row.length()];
        int top = 0, most = 0;
        for (int i = 0; i < row.length(); i++) {
            steps++;
            char c = row.charAt(i);
            if (c == '(') { waiting[top++] = c; if (top > most) most = top; }
            else if (c == ')') { if (top == 0) return -1; top--; }
        }
        return top == 0 ? most : -1;
    }

    // The first try with stars: read each star as '(', ')' or nothing in every possible way, and check each reading.
    // Returns how many readings it had to make; found[0] says whether one of them matched.
    public static long readingsTried(String row, boolean[] found) {
        int stars = 0;
        for (int i = 0; i < row.length(); i++) if (row.charAt(i) == '*') stars++;
        long ways = 1;
        for (int k = 0; k < stars; k++) ways *= 3;
        found[0] = false;
        for (long w = 0; w < ways; w++) {
            StringBuilder reading = new StringBuilder();
            long code = w;
            for (int i = 0; i < row.length(); i++) {
                char c = row.charAt(i);
                if (c != '*') { reading.append(c); continue; }
                int digit = (int) (code % 3);
                code /= 3;
                if (digit == 0) reading.append('(');
                else if (digit == 1) reading.append(')');
            }
            if (deepestWithRow(reading.toString()) >= 0) { found[0] = true; return w + 1; }
        }
        return ways;
    }

    // One kind of bracket: the count is the depth. An opener adds one, a closer takes one away;
    // it must never drop below zero and must end at zero. The deepest place is the running best of the count.
    public static int deepest(String row) {
        int depth = 0, most = 0;
        for (int i = 0; i < row.length(); i++) {
            steps++;
            char c = row.charAt(i);
            if (c == '(') { depth++; if (depth > most) most = depth; }
            else if (c == ')') { depth--; if (depth < 0) return -1; }
        }
        return depth == 0 ? most : -1;
    }

    // A waiting room is the same count: E is someone coming in, L someone leaving. Chairs needed = the deepest count.
    public static int chairsNeeded(String doorLog) {
        int inside = 0, most = 0;
        for (int i = 0; i < doorLog.length(); i++) {
            inside += doorLog.charAt(i) == 'E' ? 1 : -1;
            if (inside > most) most = inside;
        }
        return most;
    }

    // With stars the depth is not one number but a range: the lowest and highest it could be at this place.
    // '(' raises both, ')' lowers both, '*' lowers the lowest and raises the highest. The lowest never goes below zero.
    public static boolean couldMatch(String row) {
        int low = 0, high = 0;
        for (int i = 0; i < row.length(); i++) {
            steps++;
            char c = row.charAt(i);
            if (c == '(') { low++; high++; }
            else if (c == ')') { low--; high--; }
            else if (c == '*') { low--; high++; }
            if (high < 0) return false;                   // even reading every star as '(' cannot save it
            if (low < 0) low = 0;                         // a reading that went below zero is not a reading
        }
        return low == 0;
    }

    // The fewest brackets to add: a closer when the count is already zero needs an opener added in front;
    // whatever is still open at the end needs a closer added.
    public static int bracketsToAdd(String row) {
        int depth = 0, added = 0;
        for (int i = 0; i < row.length(); i++) {
            if (row.charAt(i) == '(') depth++;
            else if (depth > 0) depth--;
            else added++;
        }
        return added + depth;
    }

    // A well-made row is a string of outer groups; drop the bracket that opens each group and the one that closes it.
    public static String withoutOutermost(String row) {
        StringBuilder kept = new StringBuilder();
        int depth = 0;
        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            if (c == '(' && depth++ > 0) kept.append(c);
            if (c == ')' && --depth > 0) kept.append(c);
        }
        return kept.toString();
    }

    // Score: "()" is worth 1, side by side add, and a pair around something doubles it.
    // So every "()" is worth 2 raised to the depth it sits at.
    public static int score(String row) {
        int depth = 0, total = 0;
        for (int i = 0; i < row.length(); i++) {
            if (row.charAt(i) == '(') depth++;
            else {
                depth--;
                if (row.charAt(i - 1) == '(') total += 1 << depth;
            }
        }
        return total;
    }

    // Split a well-made row into two halves, each as shallow as possible: deal the brackets out by whether
    // their depth is even or odd, so two neighbouring levels never go to the same half.
    public static int[] twoColours(String row) {
        int[] colour = new int[row.length()];
        int depth = 0;
        for (int i = 0; i < row.length(); i++) {
            if (row.charAt(i) == '(') { depth++; colour[i] = Accumulator.isEven(depth) ? 1 : 0; }
            else { colour[i] = Accumulator.isEven(depth) ? 1 : 0; depth--; }
        }
        return colour;
    }

    // Square brackets, as many '[' as ']': count the closers that find nothing open. One swap mends two of them.
    public static int swapsNeeded(String row) {
        int open = 0, unmatched = 0;
        for (int i = 0; i < row.length(); i++) {
            if (row.charAt(i) == '[') open++;
            else if (open > 0) open--;
            else unmatched++;
        }
        return (unmatched + 1) / 2;
    }

    // Some places are locked ('1'), the rest may be changed. An odd length can never match. Going left to right,
    // every free place may be an opener; going right to left, every free place may be a closer.
    // If neither count ever drops below zero, a matching reading exists.
    public static boolean canMatchWithLocks(String row, String locked) {
        if (!Accumulator.isEven(row.length())) return false;
        int count = 0;
        for (int i = 0; i < row.length(); i++) {
            count += locked.charAt(i) == '0' || row.charAt(i) == '(' ? 1 : -1;
            if (count < 0) return false;
        }
        count = 0;
        for (int i = row.length() - 1; i >= 0; i--) {
            count += locked.charAt(i) == '0' || row.charAt(i) == ')' ? 1 : -1;
            if (count < 0) return false;
        }
        return true;
    }

    // ---- the checks (not part of the tool)
    public static final String STARRED = "(*(*)*(**)*)(*(*(*)*)*)((**)*(*)*)*(*)**";

    public static void selfCheck() {
        assert deepest("(((price * 2) + tip) * (tax))") == 3 && deepestWithRow("(((price * 2) + tip) * (tax))") == 3;
        assert deepest("(price))(") == -1 && deepest("") == 0;
        assert chairsNeeded("EEEEEEE") == 7 && chairsNeeded("ELELEEL") == 2 && chairsNeeded("ELEELEELLL") == 3;
        int stars = 0;
        for (int i = 0; i < STARRED.length(); i++) if (STARRED.charAt(i) == '*') stars++;
        assert stars == 20 && couldMatch(STARRED);
        boolean[] found = new boolean[1];
        assert readingsTried("(*)*(", found) == 9 && !found[0] && !couldMatch("(*)*(");
        assert couldMatch("(*))") && couldMatch("(*)") && !couldMatch("((*") && !couldMatch(")*(");
        assert bracketsToAdd("())") == 1 && bracketsToAdd("(((") == 3 && bracketsToAdd("()))((") == 4;
        assert withoutOutermost("(()())(())").equals("()()()") && withoutOutermost("()()").equals("");
        assert score("()") == 1 && score("(())") == 2 && score("()()") == 2 && score("(()(()))") == 6;
        int[] colour = twoColours("(()())");
        assert java.util.Arrays.equals(colour, new int[]{0, 1, 1, 1, 1, 0});
        assert swapsNeeded("][][") == 1 && swapsNeeded("]]][[[") == 2 && swapsNeeded("[]") == 0;
        assert canMatchWithLocks("))()))", "010100") && canMatchWithLocks("()()", "0000") && !canMatchWithLocks(")", "0");
        assert !canMatchWithLocks("))", "11");
    }

    public static void main(String[] args) {
        selfCheck();
        long ways = 1;
        for (int k = 0; k < 20; k++) ways *= 3;
        System.out.println("a row with 20 stars has " + ways + " readings to try");
        steps = 0;
        boolean ok = couldMatch(STARRED);
        System.out.println("the lowest and highest depth decide it in " + steps + " steps: " + ok);
        String nested = "";
        for (int k = 0; k < 1_200; k++) nested = "(" + nested + ")";
        System.out.println("a row nested 1,200 deep: the stack held " + deepestWithRow(nested) + " boxes, the count one number: " + deepest(nested));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: the stack in a row of boxes | new | `BracketDepthCounter.deepestWithRow` |
| The first try with stars: every reading | new | `BracketDepthCounter.readingsTried` |
| The count is the depth, its running best the deepest | new | `BracketDepthCounter.deepest` |
| Chairs for the waiting room | new | `BracketDepthCounter.chairsNeeded` |
| The lowest and highest depth with stars | new | `BracketDepthCounter.couldMatch` |
| Brackets to add to make a row match | new | `BracketDepthCounter.bracketsToAdd` |
| Drop the outer pair of every group | new | `BracketDepthCounter.withoutOutermost` |
| Each innermost pair worth 2 to its depth | new | `BracketDepthCounter.score` |
| Even or odd depth | accumulator | `Accumulator.isEven` |
| Split into two shallow halves | new | `BracketDepthCounter.twoColours` |
| Swaps to mend square brackets | new | `BracketDepthCounter.swapsNeeded` |
| A locked row, counted from both ends | new | `BracketDepthCounter.canMatchWithLocks` |

## What it costs

One pass and one or two numbers. The starred row took 40 steps with two counts instead of 3,486,784,401 readings, and the row nested 1,200 deep gave its depth with a single number instead of 1,200 boxes. The locked rows take two passes, one from each end. The price of the count is that it only works for one kind of bracket: with two kinds you are back to the stack.

## Where it came from

Counting brackets up and down to check that they match is an old programmer's habit, used by hand on long nested formulas, and no first author is known [label: folklore].

Keeping the lowest and highest possible depth to handle a bracket that may be either kind is a known exercise; who first wrote it down is not known [label: unknown].

## Unlocked

- LC 1614 Maximum Nesting Depth of the Parentheses · anchor
- LC 3168 Minimum Number of Chairs in a Waiting Room · structure
- LC 678 Valid Parenthesis String · constraint
- LC 856 Score of Parentheses · constraint
- LC 921 Minimum Add to Make Parentheses Valid · constraint
- LC 1021 Remove Outermost Parentheses · constraint
- LC 1111 Maximum Nesting Depth of Two Valid Parentheses Strings · constraint
- LC 1963 Minimum Number of Swaps to Make the String Balanced · constraint
- LC 2116 Check if a Parentheses String Can Be Valid · constraint

## The hook

The tablet at the second shop has a sticky key. When it doubles a letter, the cashier was told that the two copies cancel, and when they go, the letters on either side meet and may cancel too: typing abbaca leaves ca. A count cannot do this, because whether a letter cancels depends on which letter came just before it, after all the cancelling so far. Can the stack from Stack, comparing each new letter with its top, take the pairs out as they appear, in one pass?
