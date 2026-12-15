---
stop: balanced-parentheses
title: Balanced parentheses
class: BalancedParentheses
builds_on: stack running-best
ideas: I-A0141 I-A0142
borrows:
status: draft
date: 2026-12-15
---

## The scene

The accountant has the day's report open at last, all 20,000 rows of it, and the last column holds a formula for each order, typed by hand from the till's screen: things like ((price * 2) + tip) * tax, with square and curly brackets where the cashier wanted to make a group stand out. The spreadsheet refuses to load the column. It says that 3 rows have brackets that do not close properly, and it does not say which 3. Reading 20,000 formulas by eye would take the rest of the week, and she would still miss one.

## In hand

From Stack you have a row of boxes touched at one end only: `StopStack.push` puts an item on top, `StopStack.pop` takes the top one back, and `StopStack.isEmpty` says whether anything is left. The top is always the newest item still standing, which is why it made Undo cheap. From Running best you have one value carried along a row and replaced whenever an item beats it, and `RunningBest.largest` to find the largest. This chapter uses the stack to match brackets, and both of them together to build a stack that always knows its cheapest item.

## First try

Keep a running count for each kind of bracket, as The running total taught you: an opener adds one, a closer takes one away. If a count ever drops below zero, a closer came before its opener, and if a count is not zero at the end, something was left open. It catches row 9,001 at once, where the cashier typed ((price * 2) + tip * tax and never closed the first bracket.

## The wall

On the whole sheet the counters refuse 1 row, and the spreadsheet said 3. Row 4,312 reads (price * [2 + tip) * tax]. Count it: one round opener and one round closer, one square opener and one square closer, and no count ever goes below zero. Every counter is happy, and the row is still wrong, because the round bracket closes while the square one opened inside it is still waiting. Counting tells you how many brackets are open; it cannot tell you which one is open most recently, and that is the only one a closer is allowed to close.

## The turn

A closer must match the newest opener that is still waiting. Newest-still-waiting is exactly what the top of a stack holds. So push every opener as you meet it, and when a closer comes, pop the top and compare: same kind, and the pair cancels; a different kind, or an empty stack, and the row is spoiled. When the row ends, the stack must be empty, or something was left open. On row 4,312 the stack holds ( and then [, and the ) arrives to find [ on top: refused. Over the whole sheet the stack refuses exactly 3 rows, 4,312, 9,001 and 17,777, after reading each of the 506,646 characters once. To find the fewest round brackets to take out of a row, push the places of the openers instead of the openers themselves: a closer with nothing waiting is marked to go, and so is every opener still waiting at the end.

The same stack can carry a second piece of memory. The till runs a promotion, the cheapest item on the order free, and the screen must show the cheapest item still standing after every key, Undo included. Looking at every item each time cost 200,010,000 looks on the 20,000-item catering order. Instead, beside each item keep the running best from Running best, the cheapest from the bottom of the stack up to that item. A push compares the new price with the running best below it, once; a pop takes both off together, and the box underneath still holds the right answer for the items left. That is 20,000 comparisons for the whole order, and the cheapest is always one look away.

## The tool

```java
public class BalancedParentheses {
    public static long steps;                            // characters read or boxes touched

    // The first try: one counter per kind of bracket. A counter may never go below zero, and each must end at zero.
    public static boolean balancedByCounting(String row) {
        int round = 0, square = 0, curly = 0;
        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            steps++;
            if (c == '(') round++;
            else if (c == ')') round--;
            else if (c == '[') square++;
            else if (c == ']') square--;
            else if (c == '{') curly++;
            else if (c == '}') curly--;
            if (round < 0 || square < 0 || curly < 0) return false;
        }
        return round == 0 && square == 0 && curly == 0;
    }

    public static char openerOf(char closer) {
        return closer == ')' ? '(' : closer == ']' ? '[' : closer == '}' ? '{' : ' ';
    }

    // Every opener waits on the stack; a closer must cancel the newest one waiting, and it must be the same kind.
    public static boolean balanced(String row) {
        int[] waiting = StopStack.newStack(row.length());
        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            steps++;
            if (c == '(' || c == '[' || c == '{') StopStack.push(waiting, c);
            else if (c == ')' || c == ']' || c == '}') {
                if (StopStack.isEmpty(waiting) || StopStack.pop(waiting) != openerOf(c)) return false;
            }
        }
        return StopStack.isEmpty(waiting);
    }

    // How many rows of the sheet a check refuses.
    public static int refused(String[] rows, boolean withStack) {
        int bad = 0;
        for (String r : rows) if (!(withStack ? balanced(r) : balancedByCounting(r))) bad++;
        return bad;
    }

    // The fewest round brackets to take out so the row is well made: the stack holds the places of openers
    // still waiting, a closer with nothing waiting is marked to go, and openers left waiting at the end go too.
    public static String fewestRemoved(String row) {
        boolean[] drop = new boolean[row.length()];      // one box per place in the row
        int[] waiting = StopStack.newStack(row.length());
        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            if (c == '(') StopStack.push(waiting, i);
            else if (c == ')') {
                if (StopStack.isEmpty(waiting)) drop[i] = true;
                else StopStack.pop(waiting);
            }
        }
        while (!StopStack.isEmpty(waiting)) drop[StopStack.pop(waiting)] = true;
        StringBuilder kept = new StringBuilder();
        for (int i = 0; i < row.length(); i++) if (!drop[i]) kept.append(row.charAt(i));
        return kept.toString();
    }

    // The first try at the cheapest item still standing: look at every item on the stack. Running best finds
    // the largest; the cheapest is the largest of the prices with their signs turned round.
    public static int cheapestByChecking(int[] stack) {
        int[] turned = new int[StopStack.size(stack)];
        for (int i = 0; i < turned.length; i++) { steps++; turned[i] = -stack[i + 1]; }
        return -RunningBest.largest(turned);
    }

    // A stack that knows its cheapest item in one step: beside each item, a second stack keeps the running best
    // from the bottom up to that item. Pushing compares once; popping takes both tops off together.
    public static int[][] newMinStack(int capacity) {
        return new int[][]{StopStack.newStack(capacity), StopStack.newStack(capacity)};
    }

    public static void minPush(int[][] ms, int price) {
        steps++;
        int best = StopStack.isEmpty(ms[1]) || price < StopStack.peek(ms[1]) ? price : StopStack.peek(ms[1]);
        StopStack.push(ms[0], price);
        StopStack.push(ms[1], best);
    }

    public static int minPop(int[][] ms) {
        StopStack.pop(ms[1]);
        return StopStack.pop(ms[0]);
    }

    public static int minTop(int[][] ms) { return StopStack.peek(ms[0]); }

    public static int cheapest(int[][] ms) { return StopStack.peek(ms[1]); }

    // The price of the n-th item keyed on the catering order: prices from 100 to 2,099 cents, in a scrambled order.
    public static int price(int n) {
        return 100 + (int) ((n * 7_919L) % 2_000);
    }

    // The till's sheet: 20,000 well-made formula rows, with three spoiled ones at rows 4,312, 9,001 and 17,777.
    public static String[] sheet() {
        String[] rows = new String[20_000];
        for (int i = 0; i < rows.length; i++)
            rows[i] = i % 3 == 0 ? "((price * 2) + tip) * tax" : i % 3 == 1 ? "[price + {tip * 0.1}] * tax" : "price * (1 - {discount})";
        rows[4_312] = "(price * [2 + tip) * tax]";
        rows[9_001] = "((price * 2) + tip * tax";
        rows[17_777] = "{price + (tip}) * tax";
        return rows;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert balancedByCounting("(price * [2 + tip) * tax]") && !balanced("(price * [2 + tip) * tax]");
        assert balanced("((price * 2) + tip) * tax") && balanced("[price + {tip * 0.1}] * tax");
        assert !balanced("((price * 2) + tip * tax") && !balanced(")(") && balanced("") && !balanced("(]");
        String[] rows = sheet();
        assert refused(rows, false) == 1 && refused(rows, true) == 3;
        assert fewestRemoved("tip)(x(y)").equals("tipx(y)") && fewestRemoved("))((").equals("");
        assert fewestRemoved("a)b(c)d").equals("ab(c)d") && fewestRemoved("(a(b(c)d)").equals("a(b(c)d)");
        int[][] ms = newMinStack(8);
        minPush(ms, 450); minPush(ms, 320); minPush(ms, 610);
        assert cheapest(ms) == 320 && minTop(ms) == 610;
        minPop(ms); minPop(ms);
        assert cheapest(ms) == 450 && minTop(ms) == 450;
        int[] s = StopStack.newStack(3);
        StopStack.push(s, 450); StopStack.push(s, 320); StopStack.push(s, 610);
        assert cheapestByChecking(s) == 320;
        steps = 0;
        int[] plain = StopStack.newStack(20_000);
        for (int n = 1; n <= 20_000; n++) { StopStack.push(plain, price(n)); cheapestByChecking(plain); }
        assert steps == 200_010_000L;
        steps = 0;
        int[][] fast = newMinStack(20_000);
        for (int n = 1; n <= 20_000; n++) minPush(fast, price(n));
        assert steps == 20_000 && cheapest(fast) == 100;
    }

    public static void main(String[] args) {
        selfCheck();
        String[] rows = sheet();
        System.out.println("counters refuse " + refused(rows, false) + " of " + rows.length + " rows; the stack refuses " + refused(rows, true));
        steps = 0;
        refused(rows, true);
        System.out.println("the stack read " + steps + " characters for the whole sheet");
        steps = 0;
        int[] plain = StopStack.newStack(20_000);
        for (int n = 1; n <= 20_000; n++) { StopStack.push(plain, price(n)); cheapestByChecking(plain); }
        System.out.println("cheapest after every key by looking at every item: " + steps + " items looked at");
        steps = 0;
        int[][] fast = newMinStack(20_000);
        for (int n = 1; n <= 20_000; n++) minPush(fast, price(n));
        System.out.println("with a running best beside each item: " + steps + " comparisons; cheapest now " + cheapest(fast));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: a counter for each kind | new | `BalancedParentheses.balancedByCounting` |
| Which opener a closer needs | new | `BalancedParentheses.openerOf` |
| A row of boxes for the waiting openers | stack | `StopStack.newStack` |
| An opener goes on top | stack | `StopStack.push` |
| A closer takes the newest waiting opener | stack | `StopStack.pop` |
| Nothing left waiting | stack | `StopStack.isEmpty` |
| Match every closer with the newest opener | new | `BalancedParentheses.balanced` |
| Count the refused rows of a sheet | new | `BalancedParentheses.refused` |
| Mark the brackets that must go | new | `BalancedParentheses.fewestRemoved` |
| The first try at the cheapest: look at every item | running-best | `RunningBest.largest` |
| Turn the signs round and ask for the largest | new | `BalancedParentheses.cheapestByChecking` |
| Two stacks side by side | new | `BalancedParentheses.newMinStack` |
| Push a price and the running best below it | new | `BalancedParentheses.minPush` |
| Look at the running best on top | stack | `StopStack.peek` |
| Pop both tops together | new | `BalancedParentheses.minPop` |
| The item on top | new | `BalancedParentheses.minTop` |
| The cheapest item still standing | new | `BalancedParentheses.cheapest` |
| The catering order's prices | new | `BalancedParentheses.price` |
| The till's sheet with three spoiled rows | new | `BalancedParentheses.sheet` |

## What it costs

Checking a row reads each character once and does at most one push or one pop for it, so the whole sheet cost 506,646 steps, and the stack never holds more brackets than the row is deep. The stack with its running best uses twice the boxes of a plain stack and one comparison per push: 20,000 comparisons for the catering order instead of 200,010,000 looks.

## Where it came from

Friedrich L. Bauer and Klaus Samelson described a stack, which they called a cellar, for translating formulas with nested brackets into machine steps in the late 1950s, and patented the idea [label: documented] [src: Wikipedia, Stack (abstract data type)].

Keeping the running smallest beside each item, so a stack can report its minimum in one step, is a well-known programming exercise with no known first author [label: folklore].

## Unlocked

- LC 20 Valid Parentheses · anchor
- LC 155 Min Stack · anchor
- LC 1249 Minimum Remove to Make Valid Parentheses · constraint

## The hook

The next sheet from the café uses only round brackets, nothing else. Then every opener on the stack is the same (, and a stack of a thousand identical brackets says nothing that the number 1,000 does not. The accountant also wants to know how deeply the worst formula is nested. With only one kind of bracket, can a single running count take the place of the whole stack, and give you the deepest nesting along the way?
