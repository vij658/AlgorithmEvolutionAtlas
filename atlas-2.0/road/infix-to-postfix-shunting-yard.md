---
stop: infix-to-postfix-shunting-yard
title: Infix to postfix (shunting-yard)
class: InfixToPostfixShuntingYard
builds_on: next-greater-element
ideas: I-A0145 I-A0146
borrows: ArrayDeque ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The yard's new pricing sheet is full of formulas the clerks typed by hand, like 3 + 4 * 2 or (5 - (2 + 1)) * 6, and the old office calculator reads every line strictly from left to right. It gets 3 + 4 * 2 wrong, giving 14, because it adds before it multiplies, and it cannot read brackets at all. People know the rules without thinking: brackets first, then times and divide, then plus and minus, each from the left. The office wants the calculator taught those rules. Some of the formulas from the auditors are monsters, bracket inside bracket inside bracket, sixteen thousand deep, because each audit wraps the last one's formula in one more adjustment.


## In hand

From stop 71 (next greater element) the stack and its use for postfix: in postfix every operator comes right after the two things it works on, as in 3 4 2 * +, and a stack works the whole line out in one pass, pushing numbers and letting each operator pop two and push one. A stack also matched brackets, each closing one with the last opening one still open.


## First try

Do it the way it is done on paper. Find an innermost bracket, one with no bracket inside it, work out the plain stretch inside, times and divide first, then plus and minus, write its value in its place, and start again on the shorter formula.


## The wall

Each rewrite copies the rest of the formula, so a formula 1,000 brackets deep, of 4,001 characters, costs 2,001,974 characters copied. At 4,000 deep it is 32,008,020, and at 16,000 deep, a formula of 64,001 characters, it is 512,035,165. The work grows with the square of the depth. The calculator also keeps re-reading the same characters, when the rules ought to let it read each one once.


## The turn

Rewrite the formula into postfix once, reading left to right, with a stack of operators that are waiting, a shunting yard. A number goes straight out. An operator cannot go out yet, because what it works on on its right has not been read; so it waits on the stack, but first it sends out every waiting operator that binds at least as tightly, since those have everything they need. An opening bracket waits on the stack as a wall that nothing passes; a closing bracket sends out everything down to its wall and removes the wall. At the end, the rest goes out. A minus with nothing before it, at the start or after a bracket, gets a 0 in front. The postfix line then goes to the stack of stop 71. Each character is read once and each operator pushed and popped once.


## The tool

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class InfixToPostfixShuntingYard {
    public static long work;                             // characters copied or tokens handled, to count the work

    // A formula nested `depth` brackets deep, from a seed: digits 1 to 9 joined by + and -.
    public static String formula(int depth, long seed) {
        StringBuilder sb = new StringBuilder();
        sb.append(1 + seed % 9);
        for (int d = 0; d < depth; d++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            char op = "+-".charAt((int) (seed >>> 63));
            int digit = 1 + (int) ((seed >>> 40) % 9);
            if ((seed >>> 50 & 1) == 0) { sb.insert(0, digit + "" + op + "("); sb.append(')'); }
            else { sb.insert(0, '('); sb.append(op).append(digit).append(')'); }
        }
        return sb.toString();
    }

    // Working out a stretch with no brackets: times and divide first, then plus and minus, left to right.
    // A minus straight after an operator or at the start belongs to the number.
    static int flat(String s) {
        List<Integer> nums = new ArrayList<>();
        List<Character> ops = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            int sign = 1;
            if (s.charAt(i) == '-') { sign = -1; i++; }
            int v = 0;
            while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
            nums.add(sign * v);
            if (i < s.length()) ops.add(s.charAt(i++));
        }
        List<Integer> terms = new ArrayList<>();
        List<Character> plus = new ArrayList<>();
        int cur = nums.get(0);
        for (int k = 0; k < ops.size(); k++) {
            char op = ops.get(k);
            if (op == '*') cur *= nums.get(k + 1);
            else if (op == '/') cur /= nums.get(k + 1);
            else { terms.add(cur); plus.add(op); cur = nums.get(k + 1); }
        }
        terms.add(cur);
        int total = terms.get(0);
        for (int k = 0; k < plus.size(); k++) total = plus.get(k) == '+' ? total + terms.get(k + 1) : total - terms.get(k + 1);
        return total;
    }

    // First try, as by hand: find an innermost bracket, work it out, write its value in its place, and
    // start again on the shorter formula.
    public static int byRewriting(String s) {
        s = s.replace(" ", "");
        while (true) {
            int close = s.indexOf(')');
            if (close < 0) return flat(s);
            int open = s.lastIndexOf('(', close);
            int v = flat(s.substring(open + 1, close));
            s = s.substring(0, open) + v + s.substring(close + 1);
            work += s.length();
        }
    }

    static int rank(char op) {
        return op == '+' || op == '-' ? 1 : op == '*' || op == '/' ? 2 : 0;
    }

    // The turn, the shunting yard: numbers go straight out. An operator first sends out every operator
    // waiting on the stack that binds at least as tightly, then waits. An opening bracket waits as a wall;
    // a closing one sends out everything down to its wall. A minus with nothing before it gets a 0.
    public static String[] toPostfix(String s) {
        List<String> out = new ArrayList<>();
        ArrayDeque<Character> wait = new ArrayDeque<>();
        boolean expectNumber = true;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ' ') continue;
            work++;
            if (Character.isDigit(ch)) {
                int v = 0;
                while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
                i--;
                out.add(Integer.toString(v));
                expectNumber = false;
            } else if (ch == '(') {
                wait.push(ch);
                expectNumber = true;
            } else if (ch == ')') {
                while (wait.peek() != '(') out.add(String.valueOf(wait.pop()));
                wait.pop();
                expectNumber = false;
            } else {
                if (expectNumber) out.add("0");
                while (!wait.isEmpty() && rank(wait.peek()) >= rank(ch)) out.add(String.valueOf(wait.pop()));
                wait.push(ch);
                expectNumber = true;
            }
        }
        while (!wait.isEmpty()) out.add(String.valueOf(wait.pop()));
        return out.toArray(new String[0]);
    }

    public static int calculate(String s) {
        return NextGreaterElement.evaluate(toPostfix(s));
    }

    // Basic Calculator, in one pass with only plus, minus and brackets: keep the total and the sign; at an
    // opening bracket put both on a stack and start a fresh total, and at the closing one fold it back.
    public static int basicCalculator(String s) {
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        int total = 0, sign = 1;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isDigit(ch)) {
                int v = 0;
                while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
                i--;
                total += sign * v;
            } else if (ch == '+') sign = 1;
            else if (ch == '-') sign = -1;
            else if (ch == '(') { stack.push(total); stack.push(sign); total = 0; sign = 1; }
            else if (ch == ')') { int before = stack.pop(); total = stack.pop() + before * total; }
        }
        return total;
    }

    // Minimum Cost to Change the Final Value of Expression: read left to right with no precedence; each
    // finished part keeps its value and the fewest changes that would flip it.
    public static int minOperationsToFlip(String expression) {
        ArrayDeque<int[]> vals = new ArrayDeque<>();
        ArrayDeque<Character> ops = new ArrayDeque<>();
        for (char ch : expression.toCharArray()) {
            if (ch == '(' || ch == '&' || ch == '|') { ops.push(ch); continue; }
            int[] part;
            if (ch == ')') { ops.pop(); part = vals.pop(); }
            else part = new int[] {ch - '0', 1};
            if (!ops.isEmpty() && ops.peek() != '(') part = combine(vals.pop(), ops.pop(), part);
            vals.push(part);
        }
        return vals.pop()[1];
    }

    static int[] combine(int[] a, char op, int[] b) {
        if (op == '&') {
            if (a[0] == 1 && b[0] == 1) return new int[] {1, Math.min(a[1], b[1])};
            if (a[0] == 0 && b[0] == 0) return new int[] {0, Math.min(a[1] + b[1], 1 + Math.min(a[1], b[1]))};
            return new int[] {0, Math.min(1, a[0] == 0 ? a[1] : b[1])};
        }
        if (a[0] == 0 && b[0] == 0) return new int[] {0, Math.min(a[1], b[1])};
        if (a[0] == 1 && b[0] == 1) return new int[] {1, Math.min(a[1] + b[1], 1 + Math.min(a[1], b[1]))};
        return new int[] {1, Math.min(1, a[0] == 1 ? a[1] : b[1])};
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert basicCalculator("1 + 1") == 2 && basicCalculator(" 2-1 + 2 ") == 3;
        assert basicCalculator("(1+(4+5+2)-3)+(6+8)") == 23 && basicCalculator("-(2+3)") == -5;
        assert calculate("(1+(4+5+2)-3)+(6+8)") == 23 && calculate("-(2+3)") == -5 && calculate("1-(     -2)") == 3;
        assert calculate("3+2*2") == 7 && calculate(" 3/2 ") == 1 && calculate(" 3+5 / 2 ") == 5;
        assert calculate("1+1") == 2 && calculate("6-4/2") == 4 && calculate("2*(5+5*2)/3+(6/2+8)") == 21;
        assert String.join(" ", toPostfix("3+4*2")).equals("3 4 2 * +");
        assert String.join(" ", toPostfix("(3+4)*2")).equals("3 4 + 2 *");
        assert minOperationsToFlip("1&(0|1)") == 1;
        assert minOperationsToFlip("(0&0)&(0&0&0)") == 3;
        assert minOperationsToFlip("(0|(1|0&1))") == 1;
        for (long seed = 1; seed <= 100; seed++) {
            String f = formula((int) (seed % 30), seed);
            assert calculate(f) == byRewriting(f);
            assert basicCalculator(f) == calculate(f);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("3+4*2 read left to right gives " + ((3 + 4) * 2) + "; in postfix " + String.join(" ", toPostfix("3+4*2")) + " gives " + calculate("3+4*2"));
        for (int depth : new int[] {1_000, 4_000, 16_000}) {
            String f = formula(depth, 259);
            work = 0; int a = byRewriting(f); long wa = work;
            work = 0; int b = calculate(f);
            System.out.println(depth + " brackets deep, " + f.length() + " characters: " + a + " by rewriting (" + wa + " characters copied), " + b + " by the yard (" + work + " characters read)");
        }
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded formulas nested many brackets deep | new | `InfixToPostfixShuntingYard.formula` |
| First try: innermost bracket rewritten each time | new | `InfixToPostfixShuntingYard.byRewriting` |
| The shunting yard, infix to postfix | new | `InfixToPostfixShuntingYard.toPostfix` |
| Working out a postfix line with a stack | next-greater-element | `NextGreaterElement.evaluate` |
| Basic Calculator II and III, through postfix | new | `InfixToPostfixShuntingYard.calculate` |
| Basic Calculator, total and sign on a stack | new | `InfixToPostfixShuntingYard.basicCalculator` |
| Minimum Cost to Change the Final Value of Expression | new | `InfixToPostfixShuntingYard.minOperationsToFlip` |


## What it costs

The yard reads each character once: the formula 16,000 brackets deep, of 64,001 characters, is read in 64,001 steps against 512,035,165 characters copied, and both give 480. The stack holds at most the waiting operators and walls, so the depth of brackets.


## Where it came from

The shunting-yard method is Dijkstra's, named for a railway yard where wagons wait on a siding [label: documented] [src: E. W. Dijkstra, Algol 60 translation, Mathematisch Centrum report MR 35, 1961]. Postfix order itself goes back to Lukasiewicz's bracket-free notation of the 1920s, written in reverse [label: documented] [src: J. Lukasiewicz, Elements of Mathematical Logic, Pergamon, 1963].


## Unlocked

- LC 224 Basic Calculator · anchor
- LC 1896 Minimum Cost to Change the Final Value of Expression · structure
- LC 1597 Build Binary Expression Tree From Infix Expression · structure
- LC 227 Basic Calculator II · constraint
- LC 772 Basic Calculator III · constraint
- LC 770 Basic Calculator IV · combo


## The hook

With the calculator mended, the yard prices its grout. Grout comes in sacks of a few sizes, each with its own price, and a customer may buy as many sacks of each size as they like. For an order of exactly 1,000 kilograms, which sacks give the most grout value, or the cheapest bill? At stop 230 each prize could go into the van at most once, so the loop over capacities ran downwards. When a sack may be added again on top of itself, which way should the loop run?
