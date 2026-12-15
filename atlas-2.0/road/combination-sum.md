---
stop: combination-sum
title: Combination sum
class: CombinationSum
builds_on: backtracking accumulator sort-the-row permutations valid-palindrome
ideas: I-A0566 I-A0567 I-A0562 I-A0571
borrows: ArrayList, HashSet, List, Set, Collections
status: draft
date: 2026-12-15
---

## The scene

The prize stall pays out in tokens worth 2, 3, 6 and 7, and a child holding a voucher for exactly 7 wants to see every way to spend it. The stall keeper wants the list without the same handful written twice: 2, 2 and 3 is the same as 3, 2 and 2. Bigger vouchers come in at the end of the night, 40 and even 150, with tokens of 2, 3, 5, 7 and 11. The keeper also has a bag of loose tokens, some of equal value, each usable once, and a banner, racecarannakayak, to cut into pieces that read the same both ways.


## In hand

- **Backtracking** (`Backtracking`): make a choice, solve the rest the same way, and when a choice cannot work, take it back and try the next one.
- **The running total** (`Accumulator`): one variable outside the loop, updated once per round; here it is what is left of the voucher.
- **Sort the row** (`SortTheRow`): `sorted` puts a row in rising order with the language's own sort.
- **Permutations** (`Permutations`): `subsets` lists every handful by leaving each item out or putting it in.
- **Valid palindrome** (`ValidPalindrome`): `isPalindrome` compares letters from both ends of a stretch inward.


## First try

Backtrack over the voucher: at each step, try every token that still fits, take it off what is left, and go on until exactly nothing is left. Every way to spend the voucher is found. But 2 then 2 then 3 and 3 then 2 then 2 are different paths, so each handful is found once for every order of its tokens. Sort each handful and keep it only if it has not been seen; for the voucher of 7 this leaves 2, 2, 3 and 7.


## The wall

The paths count orders, not handfuls. For a voucher of 40 with tokens 2, 3, 5, 7 and 11, the search made 5,103,365 tries to find 148 handfuls, and almost all of the work went into orders that were thrown away. A voucher of 150 has far more orders than any machine could walk, though it has only 12,998 handfuls.


## The turn

Fix an order on the tokens and only ever choose in that order. After choosing token i, the next choice may be token i again or a later one, never an earlier one. Every handful then has exactly one path to it: its tokens in rising order. Sort the tokens first, and the moment one is dearer than what is left, every later one is too, so stop there. For a bag where each token is used once, move past it after choosing, and at one place skip a token equal to the one just tried.


## The tool

```java
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CombinationSum {
    public static long tries;                          // choices tried, to count the work

    // First try: at every step pick any token, in any order, until the voucher is spent;
    // then sort each handful and throw away the handfuls already seen.
    public static List<List<Integer>> byAnyOrder(int[] tokens, int target) {
        Set<List<Integer>> seen = new HashSet<>();
        List<List<Integer>> out = new ArrayList<>();
        anyOrder(tokens, target, new ArrayList<>(), seen, out);
        return out;
    }

    static void anyOrder(int[] tokens, int left, List<Integer> hand, Set<List<Integer>> seen, List<List<Integer>> out) {
        tries++;
        if (left == 0) {
            List<Integer> h = new ArrayList<>(hand);
            java.util.Collections.sort(h);
            if (seen.add(h)) out.add(h);
            return;
        }
        for (int t : tokens) {
            if (t > left) continue;
            hand.add(t);
            anyOrder(tokens, left - t, hand, seen, out);
            hand.remove(hand.size() - 1);
        }
    }

    // The turn: choose tokens in a fixed order. After choosing token i, only token i or later may follow,
    // so each handful can be built in one way only. With the tokens sorted, stop at the first one too dear.
    public static List<List<Integer>> combinationSum(int[] candidates, int target) {
        int[] c = SortTheRow.sorted(candidates);
        List<List<Integer>> out = new ArrayList<>();
        choose(c, 0, target, new ArrayList<>(), out, true);
        return out;
    }

    static void choose(int[] c, int from, int left, List<Integer> hand, List<List<Integer>> out, boolean reuse) {
        tries++;
        if (left == 0) { out.add(new ArrayList<>(hand)); return; }
        for (int i = from; i < c.length; i++) {
            if (c[i] > left) break;                              // sorted: everything after is dearer still
            if (!reuse && i > from && c[i] == c[i - 1]) continue; // an equal token already tried at this place
            hand.add(c[i]);
            choose(c, reuse ? i : i + 1, left - c[i], hand, out, reuse);
            hand.remove(hand.size() - 1);
        }
    }

    // Combination Sum II: each token in the bag is used at most once, and the bag has repeats.
    public static List<List<Integer>> combinationSum2(int[] candidates, int target) {
        int[] c = SortTheRow.sorted(candidates);
        List<List<Integer>> out = new ArrayList<>();
        choose(c, 0, target, new ArrayList<>(), out, false);
        return out;
    }

    // Combination Sum III: k different numbers from 1 to 9 that add up to n.
    public static List<List<Integer>> combinationSum3(int k, int n) {
        List<List<Integer>> out = new ArrayList<>();
        for (List<Integer> h : combinationSum2(new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9}, n)) if (h.size() == k) out.add(h);
        return out;
    }

    // Subsets II: every different handful from a bag with repeats, including the empty one.
    // At each place, an equal token is tried only once.
    public static List<List<Integer>> subsetsWithDup(int[] nums) {
        int[] c = SortTheRow.sorted(nums);
        List<List<Integer>> out = new ArrayList<>();
        grow(c, 0, new ArrayList<>(), out);
        return out;
    }

    static void grow(int[] c, int from, List<Integer> hand, List<List<Integer>> out) {
        tries++;
        out.add(new ArrayList<>(hand));
        for (int i = from; i < c.length; i++) {
            if (i > from && c[i] == c[i - 1]) continue;
            hand.add(c[i]);
            grow(c, i + 1, hand, out);
            hand.remove(hand.size() - 1);
        }
    }

    // Palindrome Partitioning: cut a palindrome off the front, then cut the rest the same way.
    public static List<List<String>> partition(String s) {
        List<List<String>> out = new ArrayList<>();
        cut(s, 0, new ArrayList<>(), out);
        return out;
    }

    static void cut(String s, int from, List<String> pieces, List<List<String>> out) {
        tries++;
        if (from == s.length()) { out.add(new ArrayList<>(pieces)); return; }
        for (int end = from; end < s.length(); end++) {
            if (!ValidPalindrome.isPalindrome(s, from, end)) continue;
            pieces.add(s.substring(from, end + 1));
            cut(s, end + 1, pieces, out);
            pieces.remove(pieces.size() - 1);
        }
    }

    // ---- the checks (not part of the tool)
    static Set<List<Integer>> asSet(List<List<Integer>> l) {
        Set<List<Integer>> s = new HashSet<>();
        for (List<Integer> h : l) { List<Integer> c = new ArrayList<>(h); java.util.Collections.sort(c); s.add(c); }
        return s;
    }

    public static void selfCheck() {
        assert asSet(combinationSum(new int[] {2, 3, 6, 7}, 7)).equals(asSet(List.of(List.of(2, 2, 3), List.of(7))));
        assert combinationSum(new int[] {2, 3, 5}, 8).size() == 3;
        assert combinationSum(new int[] {2}, 1).isEmpty();
        assert asSet(combinationSum2(new int[] {10, 1, 2, 7, 6, 1, 5}, 8)).equals(
            asSet(List.of(List.of(1, 1, 6), List.of(1, 2, 5), List.of(1, 7), List.of(2, 6))));
        assert combinationSum2(new int[] {2, 5, 2, 1, 2}, 5).size() == 2;
        assert combinationSum3(3, 7).equals(List.of(List.of(1, 2, 4)));
        assert combinationSum3(3, 9).size() == 3 && combinationSum3(4, 1).isEmpty();
        assert subsetsWithDup(new int[] {1, 2, 2}).size() == 6 && subsetsWithDup(new int[] {0}).size() == 2;
        assert partition("aab").equals(List.of(List.of("a", "a", "b"), List.of("aa", "b")));
        assert partition("a").size() == 1;
        for (int t = 1; t <= 25; t++) {
            int[] tokens = {7, 3, 5, 2};
            assert asSet(byAnyOrder(tokens, t)).equals(asSet(combinationSum(tokens, t)));
            assert combinationSum(tokens, t).size() == asSet(combinationSum(tokens, t)).size();
        }
        String bag = "aabbbc";
        Set<String> distinct = new HashSet<>(Permutations.subsets(bag));
        assert subsetsWithDup(new int[] {1, 1, 2, 2, 2, 3}).size() == distinct.size();
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[] tokens = {2, 3, 6, 7};
        System.out.println("voucher 7: " + combinationSum(tokens, 7));
        int[] more = {2, 3, 5, 7, 11};
        tries = 0;
        int a = byAnyOrder(more, 40).size();
        System.out.println("voucher 40, tokens 2 3 5 7 11, any order: " + a + " handfuls after " + tries + " tries");
        tries = 0;
        int b = combinationSum(more, 40).size();
        System.out.println("in a fixed order: " + b + " handfuls after " + tries + " tries");
        tries = 0;
        int c = combinationSum(more, 150).size();
        System.out.println("voucher 150: " + c + " handfuls after " + tries + " tries");
        tries = 0;
        int d = partition("racecarannakayak").size();
        System.out.println("banner racecarannakayak: " + d + " ways to cut into palindromes after " + tries + " tries");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Sort the tokens | sort-the-row | `SortTheRow.sorted` |
| Every handful, leaving out or putting in | permutations | `Permutations.subsets` |
| Is a stretch of the banner a palindrome | valid-palindrome | `ValidPalindrome.isPalindrome` |
| First try: tokens in any order, repeats thrown away | new | `CombinationSum.byAnyOrder` |
| Tokens chosen in order, reused | new | `CombinationSum.combinationSum` |
| Combination Sum II | new | `CombinationSum.combinationSum2` |
| Combination Sum III | new | `CombinationSum.combinationSum3` |
| Subsets II | new | `CombinationSum.subsetsWithDup` |
| Palindrome Partitioning | new | `CombinationSum.partition` |


## What it costs

Each try now either ends in a handful or leads toward one, except the ones that overshoot. The voucher of 40 took 1,634 tries for the same 148 handfuls, against 5,103,365. The voucher of 150 took 431,753 tries for its 12,998 handfuls. The banner racecarannakayak has 60 ways to be cut into palindromes, found in 230 tries. The work still grows with the number of answers, which can itself be huge; the turn only stops it paying for orders that nobody wanted.


## Where it came from

Choosing items in a fixed order so that each combination is generated once is the standard way to list combinations, and Knuth's survey of generating all combinations traces it back through many authors [label: documented] [src: D. E. Knuth, The Art of Computer Programming, volume 4A, Combinatorial Algorithms, section 7.2.1.3].

Skipping an equal item at the same depth, so a bag with repeats gives each handful once, has no single recorded source [label: folklore].


## Unlocked

- LC 39 Combination Sum · anchor
- LC 40 Combination Sum II · anchor
- LC 90 Subsets II · anchor
- LC 131 Palindrome Partitioning · anchor
- LC 216 Combination Sum III · constraint


## The hook

The stall's lockers close with a keypad of nine keys in a 3 by 3 grid. A code is a path through 4 to 9 different keys, and a path may not jump over a key it has not used yet: going from 1 to 3 needs 2 already pressed. The lock maker wants to know how many codes there are. Backtracking can walk them all, but the keys at the corners behave alike, as do the keys at the edges. Can the count use that, instead of walking every path?
