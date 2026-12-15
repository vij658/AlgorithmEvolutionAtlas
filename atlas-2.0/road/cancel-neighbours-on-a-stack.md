---
stop: cancel-neighbours-on-a-stack
title: Cancel neighbours on a stack
class: CancelNeighboursOnAStack
builds_on: stack carry
ideas: I-W0023
borrows:
status: draft
date: 2026-12-15
---

## The scene

The second shop's tablet has a sticky key, and the shop's rule is simple: when a letter comes out doubled, the two copies cancel each other. When they go, the letters on either side become neighbours, and if those two are alike they cancel as well. Typing abbaca leaves ca: the bb goes, then the aa it uncovered, and the c and a are left. Today's log is 20,000 keystrokes long, and the manager wants to see what the cashiers actually meant to type before the order lines are counted.

## In hand

From Stack you have `StopStack.push`, `StopStack.pop`, `StopStack.peek` and `StopStack.isEmpty`: a row touched at one end, whose top is always the newest item still standing. From Carry the one you have `Carry.addStrings`, which adds two numbers written as digit strings, however long. From Balanced parentheses you saw a closer cancel the newest opener still waiting. This chapter uses the stack for every kind of cancelling, and the carry once, where a sum grows too big for a whole number.

## First try

Do what the rule says, literally. Look along the row from the front for the first two equal neighbours, cut them out, and since the cut may have made a new pair, go back to the front and look again. Stop when a whole look finds nothing. On abbaca it takes three looks and leaves ca, the right answer.

## The wall

Today's log is cruel to that plan. Its first 10,000 letters have no two alike side by side, and its last 10,000 are the same letters backwards, so the only pair sits in the middle, and each cut uncovers the next pair right there. Every look has to walk all the way from the front to the middle: 10,000 comparisons, then 9,999, then 9,998, down to one. That is 50,005,000 comparisons, and 10,000 cuts that each slide half the row along, for 20,000 keystrokes.

## The turn

Notice where a new pair can appear: only where a cut has just happened, between the letter just before the cut and the letter just after it. So never go back to the front. Walk the row once, and keep the letters still standing on a stack. Each new letter is compared with the top: if they cancel, pop the top, and the letter under it is the top again, ready to meet the next letter; if not, push the new letter. That pop is the cut, and it brings back exactly the neighbour that the rescanning walked 10,000 letters to find. The whole log takes 20,000 steps and comes out empty.

What counts as cancelling is yours to choose, and the stack does not care: the same letter in the other case, two letters next to each other in the alphabet, the pairs AB and CD, a star or a digit that rubs out the nearest letter to its left, numbers that share a factor and merge into their least common multiple. When equal amounts merge into their sum, the sum may meet an equal amount in turn, and it can grow past what a whole number holds, so the sums go through Carry the one. Even runs can cancel: keep on the stack each run of brackets and its length, so k closers in a row can meet k openers below them.

## The tool

```java
public class CancelNeighboursOnAStack {
    public static long steps;                            // letters read or compared

    // The first try: look along the row for the first two equal neighbours, cut them out, and start again from the front.
    public static String cancelByRescanning(String typed) {
        StringBuilder row = new StringBuilder(typed);
        boolean cut = true;
        while (cut) {
            cut = false;
            for (int i = 0; i + 1 < row.length(); i++) {
                steps++;
                if (row.charAt(i) == row.charAt(i + 1)) { row.delete(i, i + 2); cut = true; break; }
            }
        }
        return row.toString();
    }

    // The letters still standing, bottom to top.
    public static String spelled(int[] s) {
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= StopStack.size(s); i++) out.append((char) s[i]);
        return out.toString();
    }

    // One pass: a new letter that equals the top cancels it, and the letter under it becomes the top again.
    public static String cancelDoubles(String typed) {
        int[] s = StopStack.newStack(typed.length());
        for (int i = 0; i < typed.length(); i++) {
            steps++;
            char c = typed.charAt(i);
            if (!StopStack.isEmpty(s) && StopStack.peek(s) == c) StopStack.pop(s);
            else StopStack.push(s, c);
        }
        return spelled(s);
    }

    // The same pass with another rule for which two neighbours cancel.
    public static String cancelWhen(String typed, char rule) {
        int[] s = StopStack.newStack(typed.length());
        for (int i = 0; i < typed.length(); i++) {
            char c = typed.charAt(i);
            if (!StopStack.isEmpty(s) && cancels(StopStack.peek(s), c, rule)) StopStack.pop(s);
            else StopStack.push(s, c);
        }
        return spelled(s);
    }

    // 'C': the same letter in the other case.  'N': neighbours in the alphabet, z and a counted as neighbours too.
    // 'P': the pairs AB or CD.
    public static boolean cancels(int top, int c, char rule) {
        if (rule == 'C') return top != c && (top - c == 32 || c - top == 32);
        if (rule == 'N') return (top - 'a' + 1) % 26 == c - 'a' || (c - 'a' + 1) % 26 == top - 'a';
        return (top == 'A' && c == 'B') || (top == 'C' && c == 'D');
    }

    // A star, or a digit, takes away the nearest letter still standing to its left, and goes itself.
    public static String eraseLeft(String typed) {
        int[] s = StopStack.newStack(typed.length());
        for (int i = 0; i < typed.length(); i++) {
            char c = typed.charAt(i);
            if (c == '*' || (c >= '0' && c <= '9')) { if (!StopStack.isEmpty(s)) StopStack.pop(s); }
            else StopStack.push(s, c);
        }
        return spelled(s);
    }

    // Built by putting "abc" inside itself again and again? Then cutting out every "abc" as it is completed empties it.
    public static boolean builtFromAbc(String word) {
        int[] s = StopStack.newStack(word.length());
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (c == 'c' && StopStack.size(s) >= 2 && StopStack.peek(s) == 'b') {
                StopStack.pop(s);
                if (StopStack.peek(s) != 'a') return false;
                StopStack.pop(s);
            } else StopStack.push(s, c);
        }
        return StopStack.isEmpty(s);
    }

    // Take out every "first second" pair as it appears, scoring points each; return the points and what is left.
    public static int takePairs(StringBuilder row, char first, char second, int points) {
        int[] s = StopStack.newStack(row.length());
        int score = 0;
        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            if (c == second && !StopStack.isEmpty(s) && StopStack.peek(s) == first) { StopStack.pop(s); score += points; }
            else StopStack.push(s, c);
        }
        row.setLength(0);
        row.append(spelled(s));
        return score;
    }

    // "ab" earns x and "ba" earns y: take the dearer pair everywhere first, then the other from what is left.
    public static int bestScore(String typed, int x, int y) {
        StringBuilder row = new StringBuilder(typed);
        if (x >= y) return takePairs(row, 'a', 'b', x) + takePairs(row, 'b', 'a', y);
        return takePairs(row, 'b', 'a', y) + takePairs(row, 'a', 'b', x);
    }

    // Neighbours that share a factor are replaced by their least common multiple, again and again.
    // The greatest common divisor is the oldest loop still running, written out again here.
    public static int gcd(int a, int b) {
        while (b != 0) { int r = a % b; a = b; b = r; }
        return a;
    }

    public static int[] joinSharingFactors(int[] nums) {
        int[] s = StopStack.newStack(nums.length);
        for (int x : nums) {
            int cur = x;
            while (!StopStack.isEmpty(s) && gcd(StopStack.peek(s), cur) > 1) {
                int top = StopStack.pop(s);
                cur = top / gcd(top, cur) * cur;
            }
            StopStack.push(s, cur);
        }
        int[] out = new int[StopStack.size(s)];
        for (int i = 0; i < out.length; i++) out[i] = s[i + 1];
        return out;
    }

    // Equal neighbouring amounts merge into their sum, and the sum may meet an equal neighbour in turn.
    // Sums can outgrow a whole number, so amounts are kept as digit strings and added with Carry the one;
    // the stack holds the places of the amounts still standing.
    public static String[] mergeEqual(String[] amounts) {
        String[] value = new String[amounts.length];
        int[] s = StopStack.newStack(amounts.length);
        for (int i = 0; i < amounts.length; i++) {
            String cur = amounts[i];
            while (!StopStack.isEmpty(s) && value[StopStack.peek(s)].equals(cur)) cur = Carry.addStrings(value[StopStack.pop(s)], cur);
            value[i] = cur;
            StopStack.push(s, i);
        }
        String[] out = new String[StopStack.size(s)];
        for (int i = 0; i < out.length; i++) out[i] = value[s[i + 1]];
        return out;
    }

    // Round brackets where k openers followed straight by k closers cancel. The stack holds runs:
    // the kind of bracket and how many in a row, so a run of closers can meet the run of openers below it.
    public static String withoutKBalanced(String row, int k) {
        int[] kind = StopStack.newStack(row.length()), count = StopStack.newStack(row.length());
        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            if (!StopStack.isEmpty(kind) && StopStack.peek(kind) == c) StopStack.push(count, StopStack.pop(count) + 1);
            else { StopStack.push(kind, c); StopStack.push(count, 1); }
            if (c == ')' && StopStack.peek(count) == k && StopStack.size(kind) >= 2 && kind[kind[0] - 1] == '(' && count[count[0] - 1] >= k) {
                StopStack.pop(kind); StopStack.pop(count);
                int left = StopStack.pop(count) - k;
                if (left > 0) StopStack.push(count, left); else StopStack.pop(kind);
            }
        }
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= StopStack.size(kind); i++) for (int j = 0; j < count[i]; j++) out.append((char) kind[i]);
        return out.toString();
    }

    // The sticky-key log: 10,000 letters with no two neighbours alike, then the same letters backwards.
    public static String stickyLog(int half) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < half; i++) out.append((char) ('a' + (i * 7) % 26));
        String first = out.toString();
        return first + out.reverse().toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert cancelDoubles("abbaca").equals("ca") && cancelByRescanning("abbaca").equals("ca") && cancelDoubles("azxxzy").equals("ay");
        steps = 0;
        assert cancelDoubles(stickyLog(10_000)).equals("") && steps == 20_000;
        steps = 0;
        assert cancelByRescanning(stickyLog(10_000)).equals("") && steps == 50_005_000L;
        assert cancelWhen("leEeetcode", 'C').equals("leetcode") && cancelWhen("abBAcC", 'C').equals("");
        assert cancelWhen("abc", 'N').equals("c") && cancelWhen("adcb", 'N').equals("") && cancelWhen("zadb", 'N').equals("db");
        assert cancelWhen("ABFCACDB", 'P').equals("FC") && cancelWhen("ACBBD", 'P').equals("ACBBD");
        assert eraseLeft("leet**cod*e").equals("lecoe") && eraseLeft("cb34").equals("") && eraseLeft("abc").equals("abc");
        assert builtFromAbc("aabcbc") && builtFromAbc("abcabcababcc") && !builtFromAbc("abccba");
        assert bestScore("cdbcbbaaabab", 4, 5) == 19 && bestScore("aabbaaxybbaabb", 5, 4) == 20;
        assert java.util.Arrays.equals(joinSharingFactors(new int[]{6, 4, 3, 2, 7, 6, 2}), new int[]{12, 7, 6});
        assert java.util.Arrays.equals(joinSharingFactors(new int[]{2, 2, 1, 1, 3, 3, 3}), new int[]{2, 1, 1, 3});
        assert java.util.Arrays.equals(mergeEqual(new String[]{"3", "1", "1", "2"}), new String[]{"3", "4"});
        assert java.util.Arrays.equals(mergeEqual(new String[]{"2000000000", "2000000000"}), new String[]{"4000000000"});
        assert withoutKBalanced("(())", 1).equals("") && withoutKBalanced("(()(", 1).equals("((") && withoutKBalanced("((()))()()()", 3).equals("()()()");
    }

    public static void main(String[] args) {
        selfCheck();
        String log = stickyLog(10_000);
        steps = 0;
        cancelByRescanning(log);
        System.out.println("rescanning from the front: " + steps + " letters compared for " + log.length() + " keystrokes");
        steps = 0;
        cancelDoubles(log);
        System.out.println("one pass with a stack: " + steps + " letters read; letters left over: " + cancelDoubles(log).length());
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: cut the first pair, look again from the front | new | `CancelNeighboursOnAStack.cancelByRescanning` |
| A row of boxes for the letters standing | stack | `StopStack.newStack` |
| Compare the new letter with the top | stack | `StopStack.peek` |
| A pair cancels: take the top away | stack | `StopStack.pop` |
| No pair: the new letter goes on top | stack | `StopStack.push` |
| Anything left to compare with | stack | `StopStack.isEmpty` |
| Read the letters standing | new | `CancelNeighboursOnAStack.spelled` |
| Doubled letters cancel in one pass | new | `CancelNeighboursOnAStack.cancelDoubles` |
| The same pass with another rule | new | `CancelNeighboursOnAStack.cancelWhen` |
| Which neighbours cancel | new | `CancelNeighboursOnAStack.cancels` |
| A star or a digit rubs out the letter to its left | new | `CancelNeighboursOnAStack.eraseLeft` |
| Cut out every abc as it is completed | new | `CancelNeighboursOnAStack.builtFromAbc` |
| Take out one kind of pair and score it | new | `CancelNeighboursOnAStack.takePairs` |
| The dearer pair first | new | `CancelNeighboursOnAStack.bestScore` |
| Greatest common divisor, written out again | new | `CancelNeighboursOnAStack.gcd` |
| Neighbours sharing a factor merge | new | `CancelNeighboursOnAStack.joinSharingFactors` |
| Add two merged amounts of any length | carry | `Carry.addStrings` |
| Equal neighbours merge into their sum | new | `CancelNeighboursOnAStack.mergeEqual` |
| Runs of k openers and k closers cancel | new | `CancelNeighboursOnAStack.withoutKBalanced` |
| The sticky-key log | new | `CancelNeighboursOnAStack.stickyLog` |

## What it costs

Each letter is pushed once and popped at most once, so the log took 20,000 steps where rescanning took 50,005,000 comparisons, and the stack never holds more letters than were typed. When a merge can repeat, as with shared factors or equal sums, one new item may pop many, but every item is popped at most once over the whole row, so the total stays about twice the length of the row.

## Where it came from

Removing cancelling neighbours with a stack in one pass is a common programming exercise, the same move that matches brackets, and no first author is known [label: folklore].

The rule that a doubled letter cancels is the café's own, made up for this chapter [label: unknown].

## Unlocked

- LC 1047 Remove All Adjacent Duplicates In String · anchor
- LC 1003 Check If Word Is Valid After Substitutions · structure
- LC 2197 Replace Non-Coprime Numbers in Array · structure
- LC 3834 Merge Adjacent Equal Elements · structure
- LC 1544 Make The String Great · constraint
- LC 1717 Maximum Score From Removing Substrings · constraint
- LC 2390 Removing Stars From a String · constraint
- LC 2696 Minimum String Length After Removing Substrings · constraint
- LC 3174 Clear Digits · constraint
- LC 3561 Resulting String After Adjacent Removals · constraint
- LC 3703 Remove K-Balanced Substrings · constraint

## The hook

With the log cleaned, the manager looks up orders by number. The 20,000 order numbers are kept sorted, and she wants to know whether order 13,457 is among them. Reading from the front could take 20,000 looks, and Direct-address table would need a box for every possible number. Since the row is sorted, one look in the middle tells you which half the number must be in. How few looks does it take if you keep halving?
