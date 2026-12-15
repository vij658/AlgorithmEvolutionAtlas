---
stop: permutations
title: Permutations
class: Permutations
builds_on: backtracking direct-address-table recursion doubling
ideas: I-A0569 I-A0563 I-A0561
borrows: ArrayList List
status: draft
date: 2026-12-15
---

## The scene

The programme has its slots, and now the stage manager wants to choose the running order of the four headline acts: the juggler J, the choir C, the magician M and the stilt walker S. Before deciding, she wants to see every possible order written out on a card, each exactly once, so the producers can argue over them. Meanwhile the sound desk wants every possible mix of three effects, lights L, fog F and sparks S, from none at all to all three. And the box office has a phone line whose number, typed on a keypad, is meant to spell something memorable, and nobody can agree what it spells.

## In hand

Backtracking fills one place at a time on a shared state and takes each choice back to try the next. Combinations chose items only after the last one chosen, so that each set was built once. Direct-address table keeps one box per item, found by the item's number. Recursion answers a question by asking the same question of something smaller, and Double and halve worked out powers of two by doubling.

## First try

An order is four places, each holding one of the four acts. So count through every way of filling four places from four acts, which is every number from 0 to 255 written in base 4, one digit per place. Keep the fillings where no act appears twice. It works: 256 fillings, 1,024 places filled, 24 orders kept.

## The wall

Most of the fillings repeat an act and are thrown away, and the waste grows fast. With eight acts there are 8^8 = 16,777,216 fillings and 134,217,728 places filled, to keep 40,320 orders. Combinations will not help on its own: it builds each set once in increasing order, but here the order is the whole point, and J C M S and S M C J are both wanted.

## The turn

Fill the places one at a time, and at each place try only the acts not already used. Keep a table of used marks, one box per act, as Direct-address table keeps one box per key. Mark an act when it goes into a place, fill the next place the same way, and clear the mark on the way back so the next choice sees the act as free again, which is exactly Backtracking's rule of undoing on return. Every filling that reaches the last place is a new order, and none is ever thrown away: 164 acts tried for the 24 orders of four, and 554,248 for the 40,320 orders of eight.

The sound desk's question is the simplest of all. For each effect in turn there are two branches: leave it out or put it in. Ask the same question of the remaining effects down each branch, which is Recursion, and every path to the end is one mix: 2 × 2 × 2 = 8 mixes for three effects, from none to all three, and 1,024 for ten, a power of two as doubling gives it.

The phone line works the same way, with a table instead of a list. The keypad is a direct-address table: box 2 holds a, b and c, box 3 holds d, e and f, and so on. For each digit in turn, try each letter in its box, then go on to the next digit, and take the letter off on the way back. The number 2665 can spell 81 words, among them book and cool. And the clock board by the stage, which has four digit tiles that can be placed in any order, shows its latest possible time by trying each of the 24 orders and keeping the best valid one: the tiles 1, 2, 3, 4 make 23:41.

## The tool

```java
public class Permutations {
    public static long tried;                            // items tried in a place

    // The first try: count through every way of filling n places with any of the n acts (n^n of them, the
    // number written in base n), and keep the ones where no act appears twice.
    public static java.util.List<String> byCounting(String acts) {
        int n = acts.length();
        java.util.List<String> out = new java.util.ArrayList<>();
        long all = (long) Doubling.pow(n, n);
        char[] order = new char[n];
        for (long w = 0; w < all; w++) {
            long x = w;
            boolean[] used = new boolean[n];
            boolean ok = true;
            for (int p = n - 1; p >= 0; p--) {
                int a = (int) (x % n); x /= n;
                tried++;
                if (used[a]) ok = false;
                used[a] = true;
                order[p] = acts.charAt(a);
            }
            if (ok) out.add(new String(order));
        }
        return out;
    }

    // Backtracking with a table of used marks, one box per act: at each place try every act not used yet,
    // mark it, fill the next place, then clear the mark.
    public static java.util.List<String> orders(String acts) {
        java.util.List<String> out = new java.util.ArrayList<>();
        fill(acts, new char[acts.length()], 0, new boolean[acts.length()], out);
        return out;
    }

    public static void fill(String acts, char[] order, int place, boolean[] used, java.util.List<String> out) {
        if (place == order.length) { out.add(new String(order)); return; }
        for (int a = 0; a < acts.length(); a++) {
            tried++;
            if (used[a]) continue;
            used[a] = true;
            order[place] = acts.charAt(a);
            fill(acts, order, place + 1, used, out);
            used[a] = false;
        }
    }

    // Subsets: for each item in turn, branch into leaving it out and putting it in. 2^n choices.
    public static java.util.List<String> subsets(String items) {
        java.util.List<String> out = new java.util.ArrayList<>();
        branch(items, 0, new StringBuilder(), out);
        return out;
    }

    public static void branch(String items, int i, StringBuilder chosen, java.util.List<String> out) {
        if (i == items.length()) { out.add(chosen.toString()); return; }
        branch(items, i + 1, chosen, out);                // leave it out
        chosen.append(items.charAt(i));
        branch(items, i + 1, chosen, out);                // put it in
        chosen.setLength(chosen.length() - 1);
    }

    public static long howManySubsets(int n) { return (long) Doubling.pow(2, n); }

    // The phone keypad as a direct-address table: box d holds the letters on key d.
    public static final String[] KEYS = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};

    // Every word a string of digits can spell: one letter per digit, chosen from that digit's box.
    public static java.util.List<String> spellings(String digits) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (!digits.isEmpty()) spell(digits, 0, new StringBuilder(), out);
        return out;
    }

    public static void spell(String digits, int i, StringBuilder word, java.util.List<String> out) {
        if (i == digits.length()) { out.add(word.toString()); return; }
        for (char c : KEYS[digits.charAt(i) - '0'].toCharArray()) {
            word.append(c);
            spell(digits, i + 1, word, out);
            word.setLength(word.length() - 1);
        }
    }

    // The clock board: four digit tiles; the latest time of day they can show, or "" if none.
    public static String latestTime(String tiles) {
        String best = "";
        for (String o : orders(tiles)) {
            int h = (o.charAt(0) - '0') * 10 + (o.charAt(1) - '0'), m = (o.charAt(2) - '0') * 10 + (o.charAt(3) - '0');
            String t = o.substring(0, 2) + ":" + o.substring(2);
            if (h < 24 && m < 60 && t.compareTo(best) > 0) best = t;
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        tried = 0;
        java.util.List<String> slow = byCounting("JCMS");
        assert slow.size() == 24 && tried == 1_024;
        tried = 0;
        java.util.List<String> fast = orders("JCMS");
        assert fast.size() == 24 && tried == 164 && new java.util.HashSet<>(fast).equals(new java.util.HashSet<>(slow));
        assert fast.get(0).equals("JCMS") && fast.get(23).equals("SMCJ");
        tried = 0;
        assert byCounting("ABCDEFGH").size() == 40_320 && tried == 134_217_728L;
        tried = 0;
        assert orders("ABCDEFGH").size() == 40_320 && tried == EIGHT;
        java.util.List<String> s = subsets("LFS");
        assert s.size() == 8 && s.get(0).equals("") && s.get(7).equals("LFS") && howManySubsets(10) == 1_024 && subsets("ABCDEFGHIJ").size() == 1_024;
        assert spellings("23").equals(java.util.Arrays.asList("ad", "ae", "af", "bd", "be", "bf", "cd", "ce", "cf"));
        assert spellings("2665").contains("book") && spellings("2665").contains("cool") && spellings("2665").size() == 81;
        assert spellings("").isEmpty();
        assert latestTime("1234").equals("23:41") && latestTime("5555").equals("") && latestTime("0000").equals("00:00");
    }
    static final long EIGHT = 554_248;

    public static void main(String[] args) {
        tried = 0; System.out.println("counting: " + byCounting("JCMS").size() + " orders, " + tried + " places filled");
        tried = 0; System.out.println("backtracking: " + orders("JCMS").size() + " orders, " + tried + " acts tried");
        tried = 0; orders("ABCDEFGH"); System.out.println("eight acts: " + tried);
        System.out.println(subsets("LFS") + " " + latestTime("1234"));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: count through every filling in base n | new | `Permutations.byCounting` |
| How many fillings, n to the power n | doubling | `Doubling.pow` |
| Every order, with a table of used marks | new | `Permutations.orders` |
| One place: each free act, marked, then cleared | new | `Permutations.fill` |
| Every mix: leave it out or put it in | new | `Permutations.subsets` |
| One effect, two branches | new | `Permutations.branch` |
| How many mixes, 2 to the power n | new | `Permutations.howManySubsets` |
| Every word the digits spell | new | `Permutations.spellings` |
| One digit: each letter in its box | new | `Permutations.spell` |
| The latest time four tiles can show | new | `Permutations.latestTime` |

## What it costs

There are n! orders of n acts, 2^n mixes of n effects, and for digits the product of the letters on each key. Backtracking builds each one once, trying at most n acts at each place on the way, so the orders cost a small multiple of n!: 554,248 tries for the 40,320 orders of eight acts, under 14 per order, plus n steps to write each order out. Counting through every filling costs n^n × n, 134,217,728 for eight. The memory is one row of n places, a table of n marks and a call depth of n, plus the list of answers, which for n! orders soon dwarfs everything else.

## Where it came from

Generating every ordering of n items, and the many ways of doing it, are surveyed by Knuth. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 4A: Combinatorial Algorithms, section 7.2.1.2, 2011]

The letters on telephone keys, two through nine, follow an international standard for keypad layouts. [label: documented] [src: ITU-T Recommendation E.161, Arrangement of digits, letters and symbols on telephones]

## Unlocked

- LC 17 Letter Combinations of a Phone Number · anchor
- LC 46 Permutations · anchor
- LC 78 Subsets · anchor
- LC 949 Largest Time for Given Digits · anchor
- LC 784 Letter Case Permutation · structure
- LC 2850 Minimum Moves to Spread Stones Over Grid · structure
- LC 320 Generalized Abbreviation · structure
- LC 2044 Count Number of Maximum Bitwise-OR Subsets · constraint
- LC 1087 Brace Expansion · constraint
- LC 3437 Permutations III · constraint
- LC 1863 Sum of All Subset XOR Totals · combo

## The hook

The sound desk's eight mixes have a neater description. Number the effects 0, 1 and 2, and a mix is a three-digit binary number whose 1s say which effects are on: 101 is lights and sparks. So the 1,024 mixes of ten effects are just the numbers 0 to 1,023. The desk now wants to know, for each of them, how many effects are on, which means counting the 1s in a number. Reading every binary digit works, but most of the digits are 0, and the desk wonders whether there is a way to jump straight from one 1 to the next.
