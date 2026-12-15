---
stop: subsequence-check
title: Subsequence check
class: SubsequenceCheck
builds_on: fast-and-slow-pointers
ideas: I-W0033
borrows:
status: draft
date: 2026-12-15
---

## The scene

The timing team has one long log of the race: 1,000,000 chip readings in the order they happened, each just the letter of the mat that was crossed, a to z. The relay leg was chaos, and 500 teams have sent in claims: the mats their baton chip crossed, in order, as they reconstructed them from their runners' watches, between 5,000 and 45,000 readings each. A claim holds up if its readings appear in the log in that order, with any other readings allowed in between. The results must be posted before the prize-giving.


## In hand

From Fast and slow pointers we have two fingers moving the same way at different paces, and `FastAndSlowPointers.matched`, which walks one text with a fast finger while a slow finger walks the other and moves only on a match. From Linked list we know how to keep short lines of items and move an item from one line to another in a step.


## First try

Check each claim on its own. The fast finger walks the log from the start, the slow finger sits on the claim's next reading and moves on whenever the log shows that mat. The claim holds if the slow finger reaches its end.


## The wall

One claim is cheap, but every claim walks the log again from the start, and a claim that fails walks all of it. The 500 claims took 280,006,744 steps. The log is the same every time; only the slow fingers differ. Reading a million mats five hundred times over to move fingers that could all have moved together is the waste.


## The turn

Walk the log once and move every claim's slow finger during that one walk. Keep 26 waiting lines, one for each mat letter, and put each claim in the line for the reading it needs next. When the log shows mat q, empty the q line: every claim in it moves its finger one reading on, and joins the line for whatever it needs next, or is finished if that was its last reading. A claim is touched only when the log shows exactly what it is waiting for.

The walk takes 13,501,639 steps: the million readings, plus one step for each of the 12,615,015 claimed readings when it is matched. It agrees with walking each claim separately. All 250 claims built honestly from the log hold, 213 of the made-up ones happen to fit too, and 37 do not, for 463 in all. When a claim needs more than one pass over a short text, as with a sign that may be read again from its start, count the passes: each pass moves the slow finger as far as it will go.


## The tool

```java
public class SubsequenceCheck {
    public static long steps;                            // log readings and claim letters looked at

    // The timing log: one checkpoint letter, a to z, per chip reading, in the order they happened.
    public static String log(int n, long seed) {
        char[] c = new char[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            c[i] = (char) ('a' + (int) ((x >>> 33) % 26));
        }
        return new String(c);
    }

    // The relay teams' claims, each 5,000 to 45,000 readings long: half are built by picking readings
    // from the log in order, half are made up.
    public static String[] claims(String log, int n, long seed) {
        String[] out = new String[n];
        long x = seed;
        for (int k = 0; k < n; k++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int len = 5_000 + (int) ((x >>> 33) % 40_001);
            StringBuilder b = new StringBuilder();
            if (k % 2 == 0) {
                int at = (int) ((x >>> 13) % (log.length() / 2));
                for (int i = 0; i < len; i++) {
                    x = x * 6364136223846793005L + 1442695040888963407L;
                    at += 1 + (int) ((x >>> 33) % 20);
                    b.append(log.charAt(at));
                }
            } else {
                for (int i = 0; i < len; i++) {
                    x = x * 6364136223846793005L + 1442695040888963407L;
                    b.append((char) ('a' + (int) ((x >>> 33) % 26)));
                }
            }
            out[k] = b.toString();
        }
        return out;
    }

    // One claim: the fast finger walks the log, the slow finger walks the claim and moves only on a match.
    public static boolean inOrder(String claim, String log) {
        return FastAndSlowPointers.matched(log, claim, false) == claim.length();
    }

    // The same walk, counting its steps.
    public static boolean inOrderCounting(String claim, String log) {
        int slow = 0;
        for (int fast = 0; fast < log.length() && slow < claim.length(); fast++) {
            steps++;
            if (log.charAt(fast) == claim.charAt(slow)) slow++;
        }
        return slow == claim.length();
    }

    // The first try at all the claims: one walk of the log per claim.
    public static int countByWalkingEach(String[] claims, String log) {
        int yes = 0;
        for (String c : claims) if (inOrderCounting(c, log)) yes++;
        return yes;
    }

    // The turn: one walk of the log for every claim at once. Each claim's slow finger waits in the line
    // for the letter it needs next. A reading of that letter moves every claim in its line one letter on,
    // into the line for its next letter.
    public static int countInOneWalk(String[] claims, String log) {
        int n = claims.length;
        int[] head = new int[26], next = new int[n], finger = new int[n];
        for (int i = 0; i < 26; i++) head[i] = -1;
        for (int k = 0; k < n; k++) {
            int c = claims[k].charAt(0) - 'a';
            next[k] = head[c];
            head[c] = k;
        }
        int done = 0;
        for (int i = 0; i < log.length(); i++) {
            steps++;
            int c = log.charAt(i) - 'a';
            int k = head[c];
            head[c] = -1;                                  // the line is emptied, then refilled as claims move on
            while (k != -1) {
                steps++;
                int after = next[k];
                finger[k]++;
                if (finger[k] == claims[k].length()) done++;
                else {
                    int want = claims[k].charAt(finger[k]) - 'a';
                    next[k] = head[want];
                    head[want] = k;
                }
                k = after;
            }
        }
        return done;
    }

    // How many walks of the log a claim needs if each walk may pick up where the claim stopped:
    // -1 if some letter never appears.
    public static int walksNeeded(String source, String target) {
        int walks = 0, at = 0;
        while (at < target.length()) {
            int before = at;
            for (int i = 0; i < source.length() && at < target.length(); i++)
                if (source.charAt(i) == target.charAt(at)) at++;
            if (at == before) return -1;
            walks++;
        }
        return walks;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String lg = log(1_000_000, 1023_2026L);
        String[] cl = claims(lg, 500, 792_2026L);
        steps = 0; int a = countByWalkingEach(cl, lg); long each = steps;
        steps = 0; int b = countInOneWalk(cl, lg); long once = steps;
        long letters = 0;
        for (String c : cl) letters += c.length();
        int truthful = 0;
        for (int k = 0; k < cl.length; k += 2) if (inOrder(cl[k], lg)) truthful++;

        assert a == 463 && b == a && truthful == 250;                       // every honest claim holds; 213 made-up ones hold too
        assert each == 280_006_744L && once == 13_501_639 && letters == 12_615_015;
        assert cl[0].length() == 24_856 && inOrder(cl[1], lg);
        assert inOrder("abc", "ahbgdc") && !inOrder("axc", "ahbgdc");
        assert countInOneWalk(new String[] {"a", "bb", "acd", "ace"}, "abcde") == 3;
        assert walksNeeded("abc", "abcbc") == 2 && walksNeeded("abc", "acdbc") == -1 && walksNeeded("xyz", "xzyxz") == 3;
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
| The timing log | new | `SubsequenceCheck.log` |
| The teams' claims | new | `SubsequenceCheck.claims` |
| The fast finger on the log, the slow finger on a claim | fast-and-slow-pointers | `FastAndSlowPointers.matched` |
| One claim in order | new | `SubsequenceCheck.inOrder`, `SubsequenceCheck.inOrderCounting` |
| The first try: one walk per claim | new | `SubsequenceCheck.countByWalkingEach` |
| Every claim in one walk, waiting by letter | new | `SubsequenceCheck.countInOneWalk` |
| Passes over a short text | new | `SubsequenceCheck.walksNeeded` |


## What it costs

One claim costs at most one walk of the log. Many claims in one walk cost the log's length plus the total length of the claims, since each claimed reading is matched at most once. The waiting lines need one link and one finger per claim, plus 26 line heads.


## Where it came from

Testing whether one string is a subsequence of another with two pointers is programming folklore, found in textbooks and interview collections; parking many words in buckets by their next letter is the usual way to test many words against one text at once. [label: folklore]


## Unlocked

- LC 1023 Camelcase Matching · anchor
- LC 792 Number of Matching Subsequences · combo
- LC 3302 Find the Lexicographically Smallest Valid Sequence · combo
- LC 727 Minimum Window Subsequence · combo
- LC 1055 Shortest Way to Form String · combo
- LC 1898 Maximum Number of Removable Characters · combo
- LC 2014 Longest Subsequence Repeated k Times · combo


## The hook

Once the results are up, the borrowed equipment goes back. A van takes the boxes in the order they are stacked, up to a fixed number and weight per trip, and each trip costs a drive out and back plus one stop for every change of street along the way. Choosing where each trip ends is a table where every entry looks back over a whole range of earlier entries. Can the deque from Sliding window maximum keep that look-back cheap?
