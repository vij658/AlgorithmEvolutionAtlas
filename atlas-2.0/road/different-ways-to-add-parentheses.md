---
stop: different-ways-to-add-parentheses
title: Different ways to add parentheses
class: DifferentWaysToAddParentheses
builds_on: recursion state
ideas: I-A0825
borrows:
status: draft
date: 2026-12-15
---

## The scene

For the closing quiz the presenter writes a sum on the board with no brackets, *2 × 3 − 4 × 5*, and asks viewers to text in every answer it can give, depending on where the brackets go. The producer needs the full list of answers, one for each way of bracketing, before the lines open, so the scoring screen can mark each text. Next week's sum is longer: twelve numbers and eleven operators, *7 − 3 × 2 + 8 × 5 − 6 × 4 + 9 − 2 × 3 + 1 × 5*. A second game scores texts for a sum of only plus and times: five points for the answer done the school way, times first, and two points for any answer some other bracketing gives.


## In hand

From Recursion we have the habit of solving a problem by solving smaller copies of it, as merge sort sorts two halves and merges them, and `Recursion.mergeSort` itself. From State we have the habit of asking what decides the rest of the work, and keeping the answer for each such state once it is known, so it is never worked out twice.


## First try

Every bracketing applies some operator last. If the last one is the operator after the k-th number, the sum splits into a left piece and a right piece, each bracketed in its own ways. So the answers of the whole are every answer of the left piece combined with every answer of the right piece, for every choice of the last operator. The pieces are smaller sums, answered the same way, down to a single number. For the quiz this gives five answers: −34, −10, −14, −10 and 10.


## The wall

It works, but the same pieces are answered over and over. The piece *8 × 5 − 6* sits inside many bigger pieces, and each of them recomputes it from scratch, along with every piece inside it. For next week's sum, with 58,786 bracketings, the recursion combines 320,144 pairs of answers, and the longer the sum, the more often each small piece is redone.


## The turn

The answers of a piece depend only on where it starts and where it ends, not on which bigger piece asked for it. That pair of places is the piece's state. So keep a table with one box per piece, numbers i to j, and fill a box the first time the piece is asked for; every later request reads the box. The recursion is unchanged; it only stops repeating itself.

Next week's sum now combines 116,103 pairs of answers instead of 320,144, and gives the same 58,786 answers, one per bracketing, of which 7,074 are different. Sorting them and counting where the value changes gives that number.

For the scoring game the answers are small, at most 1,000 points worth checking, so each piece keeps not a list but a set of the values it can make, one box for each value from 0 to 1,000. The pieces are filled from the shortest up, and the whole sum's set says which texts earn two points.


## The tool

```java
public class DifferentWaysToAddParentheses {
    public static long steps;                            // pairs of answers combined

    // The sum as two rows: the numbers, and the operators between them.
    public static int[] numbers(String e) {
        int[] out = new int[e.length()];
        int n = 0, v = 0;
        for (int i = 0; i < e.length(); i++) {
            char c = e.charAt(i);
            if (c >= '0' && c <= '9') v = v * 10 + (c - '0');
            else { out[n++] = v; v = 0; }
        }
        out[n++] = v;
        return trim(out, n);
    }

    public static char[] operators(String e) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < e.length(); i++) if (e.charAt(i) < '0' || e.charAt(i) > '9') b.append(e.charAt(i));
        return b.toString().toCharArray();
    }

    static int apply(int a, char op, int b) {
        return op == '+' ? a + b : op == '-' ? a - b : a * b;
    }

    // The first try, by recursion: every answer of numbers i..j. The last operator applied is one of the operators
    // between them; for each, combine every answer of the left piece with every answer of the right piece.
    public static int[] answers(int[] num, char[] op, int i, int j) {
        if (i == j) return new int[]{num[i]};
        int[] out = new int[0];
        for (int k = i; k < j; k++) {
            int[] left = answers(num, op, i, k), right = answers(num, op, k + 1, j);
            out = join(out, combine(left, op[k], right));
        }
        return out;
    }

    // The turn: the same piece i..j is asked for again and again, so keep its answers once found.
    public static int[] answersWithMemo(int[] num, char[] op, int i, int j, int[][][] memo) {
        if (memo[i][j] != null) return memo[i][j];
        int[] out;
        if (i == j) out = new int[]{num[i]};
        else {
            out = new int[0];
            for (int k = i; k < j; k++)
                out = join(out, combine(answersWithMemo(num, op, i, k, memo), op[k], answersWithMemo(num, op, k + 1, j, memo)));
        }
        memo[i][j] = out;
        return out;
    }

    public static int[] allAnswers(String e) {
        int[] num = numbers(e);
        return answersWithMemo(num, operators(e), 0, num.length - 1, new int[num.length][num.length][]);
    }

    static int[] combine(int[] left, char op, int[] right) {
        int[] out = new int[left.length * right.length];
        int w = 0;
        for (int a : left) for (int b : right) { steps++; out[w++] = apply(a, op, b); }
        return out;
    }

    static int[] join(int[] a, int[] b) {
        int[] out = new int[a.length + b.length];
        for (int i = 0; i < a.length; i++) out[i] = a[i];
        for (int i = 0; i < b.length; i++) out[a.length + i] = b[i];
        return out;
    }

    static int[] trim(int[] a, int n) {
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = a[i];
        return out;
    }

    // How many different answers: the list sorted, then counted where it changes.
    public static int different(int[] answers) {
        int[] s = Recursion.mergeSort(answers);
        int d = s.length == 0 ? 0 : 1;
        for (int i = 1; i < s.length; i++) if (s[i] != s[i - 1]) d++;
        return d;
    }

    // The Score of Students: with only + and *, and answers up to 1,000, keep for each piece the set of
    // values it can take (as boxes 0 to 1,000). 5 points for the right value, 2 for a value some bracketing gives.
    public static int score(String e, int[] texted) {
        int[] num = numbers(e);
        char[] op = operators(e);
        int n = num.length;
        boolean[][][] can = new boolean[n][n][];
        for (int len = 1; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                can[i][j] = new boolean[1_001];
                if (i == j) { can[i][j][num[i]] = true; continue; }
                for (int k = i; k < j; k++)
                    for (int a = 0; a <= 1_000; a++) if (can[i][k][a])
                        for (int b = 0; b <= 1_000; b++) if (can[k + 1][j][b]) {
                            int v = apply(a, op[k], b);
                            if (v <= 1_000) can[i][j][v] = true;
                        }
            }
        int right = rightAnswer(num, op), points = 0;
        for (int t : texted) points += t == right ? 5 : (t <= 1_000 && can[0][n - 1][t] ? 2 : 0);
        return points;
    }

    // The answer with times done before plus, read left to right.
    static int rightAnswer(int[] num, char[] op) {
        int total = 0, term = num[0];
        for (int k = 0; k < op.length; k++) {
            if (op[k] == '*') term *= num[k + 1];
            else { total += term; term = num[k + 1]; }
        }
        return total + term;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] quiz = allAnswers("2*3-4*5");
        assert quiz.length == 5 && different(quiz) == 4;
        assert allAnswers("2-1-1").length == 2 && different(allAnswers("2-1-1")) == 2;
        String week = "7-3*2+8*5-6*4+9-2*3+1*5";
        int[] num = numbers(week);
        char[] op = operators(week);
        steps = 0;
        int[] slow = answers(num, op, 0, num.length - 1);
        long plain = steps;
        steps = 0;
        int[] fast = answersWithMemo(num, op, 0, num.length - 1, new int[num.length][num.length][]);
        long memo = steps;
        assert quiz[0] == -34 && quiz[1] == -10 && quiz[2] == -14 && quiz[3] == -10 && quiz[4] == 10;
        assert slow.length == 58_786 && fast.length == 58_786 && plain == 320_144 && memo == 116_103;
        assert different(fast) == 7_074 && different(slow) == 7_074;
        assert score("7+3*1*2", new int[]{20, 13, 42}) == 7 && score("3+5*2", new int[]{13, 0, 10, 13, 13, 16, 16}) == 19;
        assert score("6+0*1", new int[]{12, 9, 6, 4, 8, 6}) == 10;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The numbers of the sum | new | `DifferentWaysToAddParentheses.numbers` |
| The operators of the sum | new | `DifferentWaysToAddParentheses.operators` |
| The first try: split at every operator, recurse | new | `DifferentWaysToAddParentheses.answers` |
| The same, keeping each piece's answers | new | `DifferentWaysToAddParentheses.answersWithMemo` |
| All answers of a sum | new | `DifferentWaysToAddParentheses.allAnswers` |
| Sort the answers to count the different ones | recursion | `Recursion.mergeSort` |
| How many different answers | new | `DifferentWaysToAddParentheses.different` |
| Score the texts: sets of values per piece | new | `DifferentWaysToAddParentheses.score` |


## What it costs

With the table, each of the n × (n + 1) ÷ 2 pieces is answered once, and each answer is combined with the answers of the pieces beside it. The lists themselves grow as fast as the number of bracketings, so the output is the limit: 58,786 answers for twelve numbers, and three times as many for thirteen. The table removes the repeats, 116,103 combinations against 320,144 here. The scoring game's sets cap each piece at 1,001 boxes, so its cost stays fixed however many bracketings there are.


## Where it came from

The number of ways to bracket a product of n + 1 terms is the Catalan number of n, a link Eugène Catalan studied in 1838. [label: documented] [src: R. P. Stanley, Catalan Numbers, Cambridge University Press, 2015, chapter 1]

Listing every value by splitting at the last operator and keeping each piece's answers is a common exercise in divide and conquer with memos; I do not know who first posed it. [label: unknown]


## Unlocked

- LC 241 Different Ways to Add Parentheses · anchor
- LC 2019 The Score of Students Solving Math Expression · constraint


## The hook

The scoring screen needs one more number for the website. Over the year of telethon minutes, 525,600 of them, the site wants a line showing, for every hour-long window, the best minute inside it. The best of each window is easy to find by looking at its 60 minutes, but neighbouring windows share 59 of them, and a year has more than half a million windows. Can one pass keep track of the best of a window as it slides?
