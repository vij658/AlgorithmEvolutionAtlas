---
stop: trie-with-counts
title: Trie with counts
class: TrieWithCounts
builds_on: trie-insert-and-search recursion running-best accumulator sort-the-row
ideas: I-A0723 I-A0725 I-A0722 I-A0724
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The registration desk for the city race keeps every entrant's name in the letter tree from the club's website. As a volunteer types, the screen should show how many entrants begin with those letters, how many share the name exactly, and the first few different names in alphabetical order. Entrants also withdraw, about one in ten before race day, and each withdrawal must show up at once. The fun run had 2,000 entrants; the city race has 100,000, and many of them share names such as marsan.


## In hand

- **Trie insert and search** (`TrieInsertAndSearch`): names stored as paths in a tree of letters, each node with a box per letter and a count of the names passing through it; `nodeOf` walks a prefix, and `countWithPrefix` reads the count at its end.
- **Recursion** (`Recursion`): solve the problem by the same method on a smaller part, here one level further down the tree.
- **Running best** (`RunningBest`): carry the best value seen so far along a row.
- **Accumulator** and **sort the row**: counts raised and lowered one step at a time, and lists in alphabetical order.


## First try

The last stop's tree marks a node with yes or no for a name ending there, so it cannot say how many people share a name, and it cannot take one away. When someone withdraws, build the tree again from the names still entered, and answer the next question from the new tree.


## The wall

Building the tree again costs a step for every letter of every name still entered. For 200 withdrawals from the fun run that is 2,672,030 steps, though each withdrawal changes one path of a few letters. The city race has 704,884 letters in its names, so 10,000 withdrawals would cost around seven billion steps, and the desk would freeze after every one.


## The turn

Give every node a second count: how many entries end exactly there. Adding a name walks its path and raises both counts; erasing one walks the same path once and lowers them, so a withdrawal costs as many steps as the name has letters. A count that falls to 0 leaves an empty node that no answer counts. The same tree answers more: a dot that stands for any letter is matched by trying every child, the same search one level down; suggestions come from reading the names below a node with children taken from a to z, already in alphabetical order; and a tree of bits, highest first, finds the largest xor by taking the opposite bit wherever it can.


## The tool

```java
public class TrieWithCounts {
    // A letter trie from the last stop, plus one more count per node: how many entries end exactly there.
    // The trie's own `passing` count already says how many entries go through a node.
    public static class Register {
        public TrieInsertAndSearch.Trie t;
        public int[] ends;
        public Register(int capacity) { t = new TrieInsertAndSearch.Trie(capacity); ends = new int[capacity]; }
    }

    public static void add(Register r, String name) {
        TrieInsertAndSearch.insert(r.t, name);
        r.ends[TrieInsertAndSearch.nodeOf(r.t, name)]++;
    }

    public static int countEqual(Register r, String name) {
        int at = TrieInsertAndSearch.nodeOf(r.t, name);
        return at < 0 ? 0 : r.ends[at];
    }

    public static int countStartingWith(Register r, String prefix) {
        return TrieInsertAndSearch.countWithPrefix(r.t, prefix);
    }

    // Erase one entry: walk its path once, lowering every passing count by one and the end count at the last node.
    // Nodes whose count falls to 0 stay in the table but are empty, so every count stays right.
    public static boolean erase(Register r, String name) {
        if (countEqual(r, name) == 0) return false;
        int at = 0;
        r.t.passing[0]--;
        for (int k = 0; k < name.length(); k++) {
            TrieInsertAndSearch.steps++;
            at = r.t.next[at][name.charAt(k) - 'a'];
            r.t.passing[at]--;
        }
        if (--r.ends[at] == 0) r.t.wordEnds[at] = false;
        return true;
    }

    // The first try, with only the last stop's trie: it marks a name as present but cannot count copies or take one
    // away, so after a withdrawal the desk builds the trie again from the names still entered.
    public static TrieInsertAndSearch.Trie rebuild(String[] names, boolean[] withdrawn, int capacity) {
        TrieInsertAndSearch.Trie t = new TrieInsertAndSearch.Trie(capacity);
        for (int i = 0; i < names.length; i++) if (!withdrawn[i]) TrieInsertAndSearch.insert(t, names[i]);
        return t;
    }

    // Search with a wildcard: a dot may stand for any letter, so at a dot try every child that still has entries.
    public static boolean matches(Register r, String pattern) {
        return matchFrom(r, 0, pattern, 0);
    }

    public static boolean matchFrom(Register r, int at, String pattern, int k) {
        if (k == pattern.length()) return r.ends[at] > 0;
        char ch = pattern.charAt(k);
        for (int c = 0; c < 26; c++) {
            if (ch != '.' && c != ch - 'a') continue;
            int nx = r.t.next[at][c];
            TrieInsertAndSearch.steps++;
            if (nx != 0 && r.t.passing[nx] > 0 && matchFrom(r, nx, pattern, k + 1)) return true;
        }
        return false;
    }

    // Suggestions: walk the typed letters, then read the different names below that node in letter order, up to `few`.
    // Children are tried from a to z, so the names come out already in alphabetical order.
    public static String[] suggest(Register r, String typed, int few) {
        int at = TrieInsertAndSearch.nodeOf(r.t, typed);
        String[] out = new String[few];
        int got = at < 0 || r.t.passing[at] == 0 ? 0 : collect(r, at, new StringBuilder(typed), out, 0);
        return java.util.Arrays.copyOf(out, got);
    }

    public static int collect(Register r, int at, StringBuilder word, String[] out, int got) {
        if (r.ends[at] > 0 && got < out.length) out[got++] = word.toString();     // each name once, however many share it
        for (int c = 0; c < 26 && got < out.length; c++) {
            int nx = r.t.next[at][c];
            if (nx == 0 || r.t.passing[nx] == 0) continue;
            word.append((char) ('a' + c));
            got = collect(r, nx, word, out, got);
            word.setLength(word.length() - 1);
        }
        return got;
    }

    // The same tree with two children per node, one for each bit, highest bit first. For each number, walk down
    // taking the opposite bit wherever the tree has it: that gives the partner with the largest xor. Keep the best.
    public static int largestXor(int[] nums) {
        int[][] next = new int[nums.length * 31 + 1][2];
        int used = 1;
        int[] bestFor = new int[nums.length];
        for (int i = 0; i < nums.length; i++) {
            int at = 0;
            for (int b = 30; b >= 0; b--) {
                int bit = (nums[i] >>> b) & 1;
                if (next[at][bit] == 0) next[at][bit] = used++;
                at = next[at][bit];
            }
            int x = 0;
            at = 0;
            for (int b = 30; b >= 0; b--) {
                int want = 1 - ((nums[i] >>> b) & 1);
                if (next[at][want] != 0) { x |= 1 << b; at = next[at][want]; } else at = next[at][1 - want];
            }
            bestFor[i] = x;
        }
        return RunningBest.largest(bestFor);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        Register d = new Register(100);
        for (String w : new String[] {"bad", "dad", "mad"}) add(d, w);
        assert !matches(d, "pad") && matches(d, "bad") && matches(d, ".ad") && matches(d, "b..");
        Register p = new Register(100);
        for (String w : new String[] {"mobile", "mouse", "moneypot", "monitor", "mousepad"}) add(p, w);
        assert String.join(",", suggest(p, "m", 3)).equals("mobile,moneypot,monitor");
        assert String.join(",", suggest(p, "mou", 3)).equals("mouse,mousepad");
        assert suggest(p, "x", 3).length == 0;
        assert largestXor(new int[] {3, 10, 5, 25, 2, 8}) == 28;
        assert largestXor(new int[] {14, 70, 53, 83, 49, 91, 36, 80, 92, 51, 66, 70}) == 127;
        Register a = new Register(100);
        add(a, "apple"); add(a, "apple");
        assert countEqual(a, "apple") == 2 && countStartingWith(a, "app") == 2;
        erase(a, "apple");
        assert countEqual(a, "apple") == 1 && countStartingWith(a, "app") == 1;
        erase(a, "apple");
        assert countStartingWith(a, "app") == 0 && !matches(a, "apple") && !erase(a, "apple");

        String[] names = TrieInsertAndSearch.names(2_000, 2026L);
        assert withdrawals(names, 200, 7, true) == 2_672_030 && withdrawals(names, 200, 7, false) == 2_806;
        String[] city = TrieInsertAndSearch.names(100_000, 2027L);
        assert withdrawals(city, 10_000, 9, false) == 140_462 && letters(city) == 704_884;
        Register reg = new Register((int) letters(city) + 1);
        for (String s : city) add(reg, s);
        assert countStartingWith(reg, "mar") == 18_053 && countEqual(reg, "marsan") == 1_014;
        assert String.join(",", suggest(reg, "mar", 3)).equals("maran,maranan,marananha");
    }

    public static long letters(String[] names) { long n = 0; for (String s : names) n += s.length(); return n; }

    // Register every name, then withdraw `count` of them (every `gap`-th), either by erasing from the counting trie
    // or by building the plain trie again after each one. Returns the steps spent on the withdrawals, and checks
    // that both ways give the same prefix counts.
    public static long withdrawals(String[] names, int count, int gap, boolean rebuildEachTime) {
        int capacity = (int) letters(names) + 1;
        Register reg = new Register(capacity);
        for (String s : names) add(reg, s);
        boolean[] gone = new boolean[names.length];
        long spent = 0;
        for (int w = 0; w < count; w++) {
            gone[w * gap] = true;
            TrieInsertAndSearch.steps = 0;
            if (rebuildEachTime) {
                TrieInsertAndSearch.Trie fresh = rebuild(names, gone, capacity);
                spent += TrieInsertAndSearch.steps;
                erase(reg, names[w * gap]);
                assert TrieInsertAndSearch.countWithPrefix(fresh, "ma") == countStartingWith(reg, "ma");
            } else {
                erase(reg, names[w * gap]);
                spent += TrieInsertAndSearch.steps;
            }
        }
        return spent;
    }

    public static void main(String[] args) {
        String[] names = TrieInsertAndSearch.names(2_000, 2026L);
        System.out.println("fun run, 200 withdrawals by building the trie again: " + withdrawals(names, 200, 7, true) + " steps");
        System.out.println("fun run, 200 withdrawals by erasing with counts: " + withdrawals(names, 200, 7, false) + " steps");
        String[] city = TrieInsertAndSearch.names(100_000, 2027L);
        Register reg = new Register((int) letters(city) + 1);
        for (String s : city) add(reg, s);
        System.out.println("city race: " + countStartingWith(reg, "mar") + " entrants begin with mar, " + countEqual(reg, "marsan")
            + " are called marsan; first suggestions " + String.join(", ", suggest(reg, "mar", 3)));
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Adding a name to the letter tree | trie-insert-and-search | `TrieInsertAndSearch.insert` |
| Walking the letters of a name or prefix | trie-insert-and-search | `TrieInsertAndSearch.nodeOf` |
| Names passing through a node | trie-insert-and-search | `TrieInsertAndSearch.countWithPrefix` |
| The entrants' names | trie-insert-and-search | `TrieInsertAndSearch.names` |
| The best xor over all numbers | running-best | `RunningBest.largest` |
| A name added with its end count | new | `TrieWithCounts.add` |
| Entrants with exactly this name | new | `TrieWithCounts.countEqual` |
| Entrants beginning with these letters | new | `TrieWithCounts.countStartingWith` |
| One withdrawal, along one path | new | `TrieWithCounts.erase` |
| Building the tree again, for comparison | new | `TrieWithCounts.rebuild` |
| A pattern with dots for any letter | new | `TrieWithCounts.matches` |
| The search one letter further down | new | `TrieWithCounts.matchFrom` |
| The first few names below what is typed | new | `TrieWithCounts.suggest` |
| Reading names in letter order | new | `TrieWithCounts.collect` |
| The largest xor of two numbers, by a tree of bits | new | `TrieWithCounts.largestXor` |
| Letters in a list of names | new | `TrieWithCounts.letters` |
| Withdrawals done both ways | new | `TrieWithCounts.withdrawals` |


## What it costs

Adding, erasing and counting each cost one step per letter of the name or prefix, whatever the number of entrants. The fun run's 200 withdrawals took 2,806 steps instead of 2,672,030; the city race's 10,000 took 140,462. Its desk now shows 18,053 entrants beginning with mar and 1,014 called marsan. The cost is one more count per node, and nodes emptied by withdrawals stay in the table until the tree is next rebuilt.


## Where it came from

Storing words as paths in a tree of letters goes back to de la Briandais and to Fredkin, who named the trie; keeping counts in its nodes adds one field to their design. [label: documented] [src: E. Fredkin, Trie memory, Communications of the ACM 3(9), 1960]

Counting the words that pass through and end at each node, so that prefixes can be counted and words erased, is common practice in programming contests, without a known first source. [label: folklore]

Finding the largest xor of two numbers by walking a tree of bits and taking the opposite bit is a well-known contest technique; I do not know who first published it. [label: unknown]


## Unlocked

- LC 211 Design Add and Search Words Data Structure · anchor
- LC 421 Maximum XOR of Two Numbers in an Array · anchor
- LC 1268 Search Suggestions System · anchor
- LC 642 Design Search Autocomplete System · anchor
- LC 1804 Implement Trie II (Prefix Tree) · anchor
- LC 677 Map Sum Pairs · structure
- LC 3045 Count Prefix and Suffix Pairs II · structure
- LC 1707 Maximum XOR With an Element From Array · constraint
- LC 2416 Sum of Prefix Scores of Strings · constraint
- LC 1803 Count Pairs With XOR in a Range · combo
- LC 1938 Maximum Genetic Difference Query · combo
- LC 2935 Maximum Strong Pair XOR II · combo
- LC 527 Word Abbreviation · combo
- LC 2479 Maximum XOR of Two Non-Overlapping Subtrees · combo
- LC 3632 Subarrays with XOR at Least K · combo
- LC 3845 Maximum Subarray XOR with Bounded Range · combo
- LC 4077 Minimize Inversions in a Prefix Tree · combo
- LC 425 Word Squares · combo


## The hook

On race morning, each club has booked a changing tent for a stretch of time, and many of the stretches overlap. The organisers want to put up as few tents as possible so that no two clubs share one at the same moment. Checking every pair of bookings for overlaps does not say how many tents are needed. Can the bookings, sorted by start, with the end times of busy tents kept in a priority queue, give the smallest number?
