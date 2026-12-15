---
stop: string-compression
title: String compression
class: StringCompression
builds_on: current-run carry
ideas: I-A0706
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café's till prints every item on its paper roll as one letter, and it prints repeats in full: six coffees come out as cccccc. On busy days the roll runs out by noon. The manager wants each run of the same letter written once, followed by how many times it repeats, so cccccc becomes c6 and a single bun stays b. The catch is the till itself. It has room for one roll of 20,000 characters and no more, so the shortening has to happen on the same roll, in place.

## In hand

Current run: one pass along a row, carrying the length of the run that ends here, which starts again at 1 whenever the item changes. Its CurrentRun.sayIt already reads a string run by run and writes each run as its count and its letter, into a new string. Carry the one: digits written one place at a time, as a number grows past 9 into two digits and then three.

## First try

If a second roll were allowed, Current run would finish the job in one pass: 20,000 characters read, 6,871 written, count first and letter second. On one roll, the obvious way is to work along it and, at each run, write the count just after the run's first letter, then slide everything after the run to the left to close the gap. The result is right, 6,643 characters with the letter first and no count for a run of one, but every slide moves the whole rest of the roll. Shortening 20,000 characters this way moves 30,506,073 characters.

## The wall

Each slide closes one gap, and then the next run's slide moves almost the same characters again. The rest of the roll is copied once for every run in front of it, so the work grows with the length of the roll times the number of runs. Current run's second roll avoided all that by writing somewhere else, and the till has nowhere else.

## The turn

Notice what the shortened form of a run costs: the letter, plus the digits of its length if it is longer than one. A run of 1 takes 1 character, a run of 2 takes 2, a run of 12 takes 3. That is never more characters than the run itself used. So the shortened roll, written from the start, can never catch up with the part not yet read.

Put two fingers on the roll. The reading finger walks ahead and finds each run, the way Current run does. The writing finger stays behind and writes the run's letter, then its length digit by digit if it is longer than one. Since every run's shortened form fits inside the space the run itself occupied, the writing finger is always at or behind the reading finger, and nothing it writes covers a character that is still to be read. When the reading finger reaches the end, everything before the writing finger is the shortened roll. Each character of the result is written once: 6,643 writes for the whole roll, against 30,506,073 moves.

Expanding the result back gives the original 20,000 characters, which is how the check knows nothing was lost. Other forms of the same idea change one rule: writing the count first, with runs capped at nine, turns a run of 12 into 9a3a. And deleting up to k characters to make the coding as short as possible is a question of states: at each place and with each number of deletions left, either delete this character, or make it the letter of a run and keep every later copy of it, deleting what lies between, as long as the deletions last.

## The tool

```java
public class StringCompression {
    public static long moves;                            // characters written or moved

    // The till's roll: runs of one item letter, each 1 to 12 long, by a fixed scrambling rule,
    // until the roll holds 20,000 characters. Neighbouring runs have different letters.
    public static char[] roll() {
        char[] r = new char[20_000];
        long x = 21;
        int n = 0;
        char last = ' ';
        while (n < r.length) {
            x = (x * 1_103_515_245L + 12_345) % 2_147_483_648L;
            char c = (char) ('a' + x / 65_536 % 5);
            if (c == last) continue;
            int len = (int) (x / 4_096 % 12) + 1;
            for (int i = 0; i < len && n < r.length; i++) r[n++] = c;
            last = c;
        }
        return r;
    }

    // With a second roll, Current run already does it: say each run as its count and its letter.
    public static String onASecondRoll(String receipt) {
        return CurrentRun.sayIt(receipt);
    }

    // The first try on the same roll: whenever a run is longer than its letter and count, write the count
    // after the first letter and slide the whole rest of the roll left to close the gap.
    public static int compressBySliding(char[] r) {
        int n = r.length, i = 0;
        while (i < n) {
            int j = i;
            while (j < n && r[j] == r[i]) j++;
            String count = j - i > 1 ? Integer.toString(j - i) : "";
            for (int k = 0; k < count.length(); k++) { r[i + 1 + k] = count.charAt(k); moves++; }
            int end = i + 1 + count.length(), gap = j - end;
            for (int k = j; k < n; k++) { r[k - gap] = r[k]; moves++; }
            n -= gap;
            i = end;
        }
        return n;
    }

    // Two fingers on one roll: the reading finger finds each run, the writing finger writes the letter and,
    // if the run is longer than one, its count. A run of length L is written in at most 1 + digits of L
    // characters, never more than L, so the writing finger never passes the reading finger.
    public static int compress(char[] r) {
        int write = 0, read = 0;
        while (read < r.length) {
            char c = r[read];
            int start = read;
            while (read < r.length && r[read] == c) read++;
            r[write++] = c;
            moves++;
            if (read - start > 1)
                for (char d : Integer.toString(read - start).toCharArray()) { r[write++] = d; moves++; }
        }
        return write;
    }

    // Undo it, to check nothing was lost.
    public static String expand(char[] r, int length) {
        StringBuilder s = new StringBuilder();
        int i = 0;
        while (i < length) {
            char c = r[i++];
            int count = 0;
            while (i < length && Character.isDigit(r[i])) count = count * 10 + (r[i++] - '0');
            for (int k = 0; k < Math.max(count, 1); k++) s.append(c);
        }
        return s.toString();
    }

    // Count first, letter second, and no run longer than 9: a run of 12 becomes 9a3a.
    public static String countFirstUpToNine(String s) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            int run = 0;
            while (i < s.length() && s.charAt(i) == c && run < 9) { run++; i++; }
            out.append(run).append(c);
        }
        return out.toString();
    }

    // How long the letter-then-count form of a run of n is.
    public static int codedLength(int n) {
        return n == 1 ? 1 : n < 10 ? 2 : n < 100 ? 3 : 4;
    }

    // The shortest coded receipt after deleting at most k characters. Box [i][d] is the shortest coding
    // of s[i..] with d deletions left; from i either delete s[i], or make s[i] the letter of a run and
    // walk on, keeping every same letter and deleting the others, as long as the deletions last.
    public static int shortestAfterDeleting(String s, int k) {
        int n = s.length();
        int[][] best = new int[n + 1][k + 1];
        for (int i = n - 1; i >= 0; i--)
            for (int d = 0; d <= k; d++) {
                int b = d > 0 ? best[i + 1][d - 1] : Integer.MAX_VALUE;
                int same = 0, deleted = 0;
                for (int j = i; j < n; j++) {
                    if (s.charAt(j) == s.charAt(i)) same++; else deleted++;
                    if (deleted > d) break;
                    b = Math.min(b, codedLength(same) + best[j + 1][d - deleted]);
                }
                best[i][d] = b;
            }
        return best[0][k];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        char[] a = roll(), b = roll();
        String original = new String(a);
        moves = 0;
        int slid = compressBySliding(a);
        long sliding = moves;
        moves = 0;
        int two = compress(b);
        assert slid == two && new String(a, 0, slid).equals(new String(b, 0, two));
        assert expand(b, two).equals(original);
        assert two == 6_643 && sliding == 30_506_073 && moves == two;
        assert onASecondRoll(original).length() == 6_871;
        char[] c = "aabbbbbbbbbbbbc".toCharArray();
        int len = compress(c);
        assert new String(c, 0, len).equals("a2b12c");
        assert onASecondRoll("aabccc").equals("2a1b3c");
        assert countFirstUpToNine("aaaaaaaaaaaab").equals("9a3a1b");
        assert shortestAfterDeleting("bbbxyyyz", 2) == 4 && shortestAfterDeleting("ccdcc", 1) == 2 && shortestAfterDeleting("abc", 0) == 3;
    }

    public static void main(String[] args) {
        selfCheck();
        char[] a = roll(), b = roll();
        String original = new String(a);
        moves = 0;
        int slid = compressBySliding(a);
        long sliding = moves;
        moves = 0;
        int two = compress(b);
        System.out.println("20,000 characters down to " + two + "; sliding the rest moved " + sliding + " characters, two fingers wrote " + moves);
        System.out.println("on a second roll, count first: " + onASecondRoll(original).length() + " characters");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The till's roll of runs | new | `StringCompression.roll` |
| Say each run, count first, on a second roll | current-run | `CurrentRun.sayIt` |
| The second roll | new | `StringCompression.onASecondRoll` |
| The first try: write the count and slide the rest left | new | `StringCompression.compressBySliding` |
| Two fingers on one roll, the writer never past the reader | new | `StringCompression.compress` |
| Undo it to check | new | `StringCompression.expand` |
| Count first, at most nine to a run | new | `StringCompression.countFirstUpToNine` |
| Coded length of one run | new | `StringCompression.codedLength` |
| Shortest coding after deleting up to k | new | `StringCompression.shortestAfterDeleting` |

## What it costs

Sliding costs up to the length of the roll for every run, about n × runs moves: 30,506,073 for this roll. Two fingers cost one read of every character and one write of every character of the result, under 2n in all, and no extra roll. Writing to a second roll costs the same time but n more characters of memory. The best coding after deleting costs a box for every place and every number of deletions left, n × (k + 1) boxes, and up to n steps to fill each one.

## Where it came from

Writing a run of repeats as a count and a symbol is run-length encoding, used in fax machines since the international fax standards of 1980. [label: documented] [src: ITU-T Recommendation T.4, standardisation of Group 3 facsimile apparatus, 1980]

Rewriting a row in place with a writing finger that never passes a reading finger is a common programming habit, the same one that removes duplicates from a sorted row; I do not know its first author. [label: folklore]

## Unlocked

- LC 3163 String Compression III · anchor
- LC 1531 String Compression II · combo

## The hook

One roll, one pass, no second roll: the same discipline is needed for the stall map. The fair's stalls are a grid, and a 0 marks a stall that failed inspection. The rule is that a failed stall closes its whole row and its whole column. But marking the closures as they are found turns new boxes to 0, and those new zeros would close rows and columns of their own. The map has to remember which rows and columns were closed by the original zeros, without a second map.
