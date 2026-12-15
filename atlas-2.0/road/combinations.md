---
stop: combinations
title: Combinations
class: Combinations
builds_on: backtracking
ideas: I-A0565
borrows: Arrays ArrayList List Set HashSet
status: draft
date: 2026-12-15
---

## The scene

Ten items are still unclaimed when the lost-property tent closes: an umbrella, a scarf, a torch, a thermos, a cap and five more, numbered 1 to 10 on their tags. The tent will give them away tomorrow as prize bundles of three, drawn by raffle, and to make the raffle fair it wants a printed list of every possible bundle, each exactly once. An umbrella, a scarf and a torch is one bundle however the three are picked up. The clerk has a pencil, a long sheet of paper and a strong wish not to write the same bundle twice.

## In hand

Backtracking builds an answer one choice at a time on a shared state, and takes each choice back to try the next. Generate parentheses showed that a rule checked while building, rather than a test at the end, means nothing is written that has to be thrown away. Stack holds the choices made so far, newest on top, so the latest one is the one taken back.

## First try

Treat it like the guards: pick a first item, then a second that is not the first, then a third that is neither, in every possible way. That makes 10 × 9 × 8 = 720 picks. Each bundle turns up six times, once for each order of its three items, so sort each pick and keep it only the first time it appears. The list comes out right, 120 bundles, after trying 1,010 items in a place and building 720 picks.

## The wall

Five picks in every six are thrown away, and the throwing away needs a list of every bundle already seen, so that each new one can be checked against it. The waste grows quickly with the bundle size: a bundle of five is built 120 times over, a bundle of ten 3,628,800 times. The first try treats order as if it mattered and then spends its effort undoing that.

## The turn

Decide on one order for each bundle and build only that one: its items from smallest to largest. After choosing an item, choose the next only from the items after it. Umbrella 1, scarf 2, torch 3 is built as 1, 2, 3 and never as 2, 1, 3, because after choosing 2 nothing smaller can follow. Every bundle is built exactly once, already sorted, and nothing needs checking against a list. The chosen items stand on a stack: push an item, go on to choose the next, pop it and try the one after. For three from ten that is 175 items tried and 120 bundles printed.

One more saving is a matter of leaving room. If two more items are still needed, there is no point starting with item 10, since nothing comes after it. So the choice at each place stops early enough to leave room for the rest: with r items still to choose, the last item worth trying is n − r + 1. For three from ten this saves little, 164 items tried instead of 175. For bundles of 15 from 20 it matters: 54,263 items tried instead of 1,042,379, for 15,504 bundles.

The printed list has an order, from 1, 2, 3 to 8, 9, 10, and the raffle desk can step through it without keeping the list at all. To get the bundle after this one, find the rightmost item that can still move up, move it up by one, and set every item after it as low as it can go: after 2, 9, 10 comes 3, 4, 5.

## The tool

```java
public class Combinations {
    public static long tried;                            // items tried in a place

    // The first try: every ordered way to pick k different items, each bundle then sorted and kept only
    // the first time it is seen.
    public static java.util.List<String> byArranging(int n, int k) {
        java.util.List<String> seen = new java.util.ArrayList<>();
        java.util.Set<String> kept = new java.util.HashSet<>();
        arrange(new int[k], 0, new boolean[n + 1], n, k, seen, kept);
        return seen;
    }

    public static void arrange(int[] pick, int at, boolean[] used, int n, int k, java.util.List<String> seen, java.util.Set<String> kept) {
        if (at == k) {
            int[] sorted = pick.clone();
            java.util.Arrays.sort(sorted);
            String bundle = java.util.Arrays.toString(sorted);
            if (kept.add(bundle)) seen.add(bundle);
            return;
        }
        for (int item = 1; item <= n; item++) {
            tried++;
            if (used[item]) continue;
            used[item] = true; pick[at] = item;
            arrange(pick, at + 1, used, n, k, seen, kept);
            used[item] = false;
        }
    }

    // Backtracking in increasing order: after an item, choose the next only from the items after it, so each
    // bundle is built once, already sorted. The chosen items stand on a stack.
    public static java.util.List<String> choose(int n, int k, boolean stopEarly) {
        java.util.List<String> out = new java.util.ArrayList<>();
        grow(StopStack.newStack(k), 1, n, k, stopEarly, out);
        return out;
    }

    public static void grow(int[] chosen, int from, int n, int k, boolean stopEarly, java.util.List<String> out) {
        int have = StopStack.size(chosen);
        if (have == k) {
            int[] bundle = new int[k];
            System.arraycopy(chosen, 1, bundle, 0, k);   // box 0 of the stack holds the count
            out.add(java.util.Arrays.toString(bundle));
            return;
        }
        // with stopEarly, leave room: the last item that can start the rest is n - (k - have) + 1
        int last = stopEarly ? n - (k - have) + 1 : n;
        for (int item = from; item <= last; item++) {
            tried++;
            StopStack.push(chosen, item);
            grow(chosen, item + 1, n, k, stopEarly, out);
            StopStack.pop(chosen);
        }
    }

    // The bundle after this one, in the printed order, without listing the rest: find the rightmost item that
    // can still move up, move it up by one, and set everything after it as low as it can go.
    public static boolean next(int[] c, int n) {
        int k = c.length, i = k - 1;
        while (i >= 0 && c[i] == n - k + 1 + i) i--;
        if (i < 0) return false;
        c[i]++;
        for (int j = i + 1; j < k; j++) c[j] = c[j - 1] + 1;
        return true;
    }

    public static long count(int n, int k) {
        long c = 1;
        for (int i = 1; i <= k; i++) c = c * (n - k + i) / i;
        return c;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        tried = 0;
        java.util.List<String> slow = byArranging(10, 3);
        assert slow.size() == 120 && tried == ARRANGE;
        tried = 0;
        java.util.List<String> plain = choose(10, 3, false);
        long plainTried = tried;
        tried = 0;
        java.util.List<String> fast = choose(10, 3, true);
        assert plain.equals(fast) && fast.size() == 120 && plainTried == PLAIN && tried == EARLY;
        assert new java.util.HashSet<>(slow).equals(new java.util.HashSet<>(fast));
        assert fast.get(0).equals("[1, 2, 3]") && fast.get(119).equals("[8, 9, 10]");
        int[] c = {1, 2, 3};
        int walked = 1;
        while (next(c, 10)) walked++;
        assert walked == 120 && java.util.Arrays.equals(c, new int[]{8, 9, 10});
        int[] d = {2, 9, 10};
        assert next(d, 10) && java.util.Arrays.equals(d, new int[]{3, 4, 5});
        tried = 0;
        assert choose(20, 15, false).size() == 15_504 && tried == 1_042_379;
        tried = 0;
        assert choose(20, 15, true).size() == 15_504 && tried == 54_263;
        assert count(10, 3) == 120 && count(52, 5) == 2_598_960 && choose(4, 2, true).size() == 6;
    }
    static final long ARRANGE = 1_010, PLAIN = 175, EARLY = 164;

    public static void main(String[] args) {
        tried = 0; System.out.println("arranging: " + byArranging(10, 3).size() + " bundles, " + tried + " items tried");
        tried = 0; System.out.println("increasing: " + choose(10, 3, false).size() + " bundles, " + tried + " items tried");
        tried = 0; System.out.println("leaving room: " + choose(10, 3, true).size() + " bundles, " + tried + " items tried");
        tried = 0; choose(20, 15, false); long a = tried; tried = 0; choose(20, 15, true); System.out.println("20 choose 15: " + a + " vs " + tried);
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: every ordered pick, sorted and kept once | new | `Combinations.byArranging` |
| One place of the ordered pick | new | `Combinations.arrange` |
| Every bundle, built in increasing order | new | `Combinations.choose` |
| One place: only items after the last one, leaving room | new | `Combinations.grow` |
| A chosen item goes on the stack | stack | `StopStack.push` |
| Take the newest choice back | stack | `StopStack.pop` |
| How many are chosen so far | stack | `StopStack.size` |
| The bundle after this one | new | `Combinations.next` |
| How many bundles there are | new | `Combinations.count` |

## What it costs

There are n! / (k! (n − k)!) bundles of k from n: 120 for three from ten, 15,504 for fifteen from twenty. Building in increasing order and leaving room costs about one item tried per item written, so roughly k times the number of bundles, and a stack of k items. The first try builds every ordered pick, n! / (n − k)! of them, which is k! times as many, and keeps a list of every bundle seen. Stepping to the next bundle costs at most k steps and no memory beyond the bundle itself.

## Where it came from

The number of ways to choose k things from n, and the triangle that tabulates them, were set out by Blaise Pascal, though both were known centuries earlier in India, Persia and China. [label: documented] [src: B. Pascal, Traite du triangle arithmetique, 1665]

Generating the bundles in increasing order, and stepping from one to the next by moving the rightmost item that can move, are standard methods surveyed by Knuth. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 4A: Combinatorial Algorithms, section 7.2.1.3, 2011]

## Unlocked

- LC 77 Combinations · anchor
- LC 1286 Iterator for Combination · constraint
- LC 1152 Analyze User Website Visit Pattern · combo

## The hook

Before the tent packs up, two clerks compare notes. Each built a search tree from the evening's tickets, one at the front desk and one at the back, and the back clerk missed a few tickets in the rush. Are the two trees exactly the same, card for card and arrow for arrow? Listing both in order would show whether they hold the same tickets, but not whether they have the same shape, and the shape decides how fast each clerk can search.
