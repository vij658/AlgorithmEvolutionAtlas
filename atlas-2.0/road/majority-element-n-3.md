---
stop: majority-element-n-3
title: Majority element n/3
class: MajorityElementN3
builds_on: boyer-moore-majority-vote
ideas: I-A0055
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The rowing club counted 300,000 ballots for its committee, each naming one of 300 candidates. Under the club's rules, any candidate named on more than a third of the ballots takes a seat. Two candidates ran strong campaigns, and the returning officer wants to know which of them, if either, crossed the line. The result is announced at the annual dinner tonight, and the ballots are on a single long roll that can only be read from one end to the other.

## In hand

From stop 81 (Boyer-Moore majority vote) the single candidate with a vote count, where each other ballot cancels one vote, and a second pass that counts the candidate to confirm the majority.

## First try

For each candidate not counted yet, read the whole roll and count their ballots, and seat the candidate if the count comes to more than a third of all the ballots.

## The wall

That reads the roll once for each of the 300 candidates: 90,000,000 ballots read. A ballot with more candidates means more passes over the roll, though at most two candidates can ever have more than a third of them.

## The turn

At most two candidates can each have more than a third, so keep two suspects with vote counts. A ballot for a suspect adds a vote. A ballot when a slot is empty fills it. Any other ballot takes one vote from each suspect, cancelling three different names at once. A name with more than a third cannot be cancelled away. Then read the roll once more to count the two suspects. Three passes over the roll: 900,000 reads, and only candidate 7 is seated.

## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class MajorityElementN3 {
    public static long looks;                            // ballots read, so we can count the work

    // The ballots: n votes for candidates 1 to names; candidate 7 gets a little over a third, candidate 42 a
    // little under a third, and the rest are spread.
    public static int[] ballots(int n, int names, long seed) {
        int[] b = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int roll = (int) ((x >>> 33) % 1_000);
            b[i] = roll < 345 ? 7 : roll < 665 ? 42 : 1 + (int) ((x >>> 12) % names);
        }
        return b;
    }

    // The first try: for each candidate not counted yet, count their votes across every ballot.
    public static List<Integer> overThirdByCounting(int[] row) {
        List<Integer> out = new ArrayList<>();
        List<Integer> done = new ArrayList<>();
        for (int x : row) {
            if (done.contains(x)) continue;
            done.add(x);
            long before = BoyerMooreMajorityVote.looks;
            int seen = BoyerMooreMajorityVote.countOf(row, x);
            looks += BoyerMooreMajorityVote.looks - before;
            if (3L * seen > row.length) out.add(x);
        }
        return out;
    }

    // The turn: at most two candidates can each have more than a third, so keep two suspects with vote counts.
    // A ballot for a suspect adds a vote; a ballot for an empty slot fills it; any other ballot takes one vote
    // from each suspect. Then count the two suspects again to confirm.
    public static List<Integer> overThird(int[] row) {
        int a = 0, b = 0, va = 0, vb = 0;
        for (int x : row) {
            looks++;
            if (va > 0 && x == a) va++;
            else if (vb > 0 && x == b) vb++;
            else if (va == 0) { a = x; va = 1; }
            else if (vb == 0) { b = x; vb = 1; }
            else { va--; vb--; }
        }
        List<Integer> out = new ArrayList<>();
        long before = BoyerMooreMajorityVote.looks;
        if (va > 0 && 3L * BoyerMooreMajorityVote.countOf(row, a) > row.length) out.add(a);
        if (vb > 0 && b != a && 3L * BoyerMooreMajorityVote.countOf(row, b) > row.length) out.add(b);
        looks += BoyerMooreMajorityVote.looks - before;
        return out;
    }

    // ---- the checks (not part of the tool)
    private static List<Integer> sortedOf(List<Integer> l) { List<Integer> c = new ArrayList<>(l); c.sort(null); return c; }

    public static void selfCheck() {
        // LC 229.
        assert sortedOf(overThird(new int[] {3, 2, 3})).toString().equals("[3]");
        assert overThird(new int[] {1}).toString().equals("[1]");
        assert sortedOf(overThird(new int[] {1, 2})).toString().equals("[1, 2]");
        assert overThird(new int[] {1, 2, 3, 4}).isEmpty();
        for (long seed = 1; seed <= 30; seed++) {
            int[] b = ballots(900, (int) (2 + seed % 9), seed);
            assert sortedOf(overThird(b)).equals(sortedOf(overThirdByCounting(b)));
        }
        int[] vote = ballots(300_000, 300, 2026L);
        looks = 0; List<Integer> slow = overThirdByCounting(vote); long sl = looks;
        looks = 0; List<Integer> fast = overThird(vote); long fl = looks;
        assert sortedOf(slow).equals(sortedOf(fast));
        assert fast.toString().equals("[7]") && BoyerMooreMajorityVote.countOf(vote, 7) == 103_617;
        assert BoyerMooreMajorityVote.countOf(vote, 42) == 96_845 && sl == 90_000_000 && fl == 900_000;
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
| Count one candidate's ballots | boyer-moore-majority-vote | `BoyerMooreMajorityVote.countOf` |
| The ballots | new | `MajorityElementN3.ballots` |
| First try: count every candidate | new | `MajorityElementN3.overThirdByCounting` |
| Two suspects, then confirm | new | `MajorityElementN3.overThird` |

## What it costs

One pass to find the suspects and two more to count them, so time in step with the number of ballots, and four numbers kept: two suspects and their votes.

## Where it came from

Keeping k minus one counters to find every value above one k-th of a stream was given by Misra and Gries [label: documented] [src: Misra and Gries, Finding repeated elements, Science of Computer Programming 2(2), 1982].

## Unlocked

- LC 229 Majority Element II · anchor

## The hook

The clerk has a search tree of part numbers written out in preorder: each entry, then everything to its left, then everything to its right. The clerk wants the tree itself back. Hanging each number into the tree from the top, one at a time, walks the same paths again and again. Can the list be read just once?
