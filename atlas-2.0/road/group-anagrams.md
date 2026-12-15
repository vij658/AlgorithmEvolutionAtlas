---
stop: group-anagrams
title: Group anagrams
class: GroupAnagrams
builds_on: anagram-check linked-list
ideas: I-A0642
borrows: ArrayList List Function
status: draft
date: 2026-12-15
---

## The scene

The manager's list of the week's cake names has 20,000 entries, written down as they came in. Because of the cook's habit of mixing up letters, many of them are the same name with the letters in another order, and she wants them sorted into families: every name in a family uses exactly the same letters as every other, and no two families do. Then she can count how many different names were really ordered, and find the cakes that were iced wrong.

## In hand

Anagram check: two words use the same letters exactly when their letter tallies match, and AnagramCheck.sameLetters checks that in one pass over each word. Linked list: a hash table, where a key's hash picks one of a fixed number of boxes and each box holds a short chain of entries, so a key is found by looking only along its own box's chain. StopLinkedList.hashOf turns a string into a box number.

## First try

Keep a list of families, each remembered by its first member. For each name, compare it with the first member of every family so far using Anagram check; if one matches, the name joins that family, and if none does, it starts a new one. On the week's list this finds 1,994 families, and it makes 19,934,666 anagram checks to get there, each one a pass over two names.

## The wall

Each name is checked against families it obviously does not belong to, one by one, and the list of families keeps growing: the later names are compared with nearly two thousand families. The work grows with the number of names times the number of families. The anagram check answers whether two given words match. It does not answer the question the manager is really asking, which is: which family does this word belong to? To answer that in one look, each family needs a name that every member can work out for itself, without being compared with anyone.

## The turn

Give each family a label that every member computes on its own: its 26 letter counts, written out in order. The counts do not depend on the order of the letters, so every anagram of a word writes the same label, and two words write the same label exactly when Anagram check says they match. The label turns the question which family into a lookup.

Now the hash table from Linked list does the rest. The label picks a box with StopLinkedList.hashOf, and the box holds a chain of the families whose labels landed there. A name walks its own box's short chain, compares labels, and either joins the family it finds or starts a new one at the front of the chain. With 4,099 boxes for about two thousand families, most chains are empty or hold one family. On the week's list the whole grouping takes 24,378 looks at families, against 19,934,666 anagram checks, and finds the same 1,994 families.

Other kinds of sameness need only another label. When letters may swap only with letters two places away, the letters on even places and on odd places are two separate bags, and the label is the two bags' counts side by side.

## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class GroupAnagrams {
    public static long checks;                           // anagram checks or box looks

    // The week's 20,000 cake names: 2,000 six-letter words, each written ten times with its letters
    // in a scrambled order. A few of the 2,000 words are themselves anagrams of each other.
    public static String[] names() {
        String[] out = new String[20_000];
        long r = 77;
        for (int w = 0; w < 2_000; w++) {
            char[] word = AnagramCheck.scramble(6, 26, 1_000 + w).toCharArray();
            for (int copy = 0; copy < 10; copy++) {
                for (int i = word.length - 1; i > 0; i--) {     // shuffle the letters
                    r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
                    int j = (int) (r / 65_536 % (i + 1));
                    char t = word[i]; word[i] = word[j]; word[j] = t;
                }
                out[w * 10 + copy] = new String(word);
            }
        }
        for (int i = out.length - 1; i > 0; i--) {             // and the names in a scrambled order
            r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
            int j = (int) (r / 65_536 % (i + 1));
            String t = out[i]; out[i] = out[j]; out[j] = t;
        }
        return out;
    }

    // The first try: compare each name with the first member of every family so far, using Anagram
    // check, and start a new family when none matches. Returns the number of families.
    public static int familiesByComparing(String[] names) {
        List<String> firsts = new ArrayList<>();
        for (String name : names) {
            boolean placed = false;
            for (String f : firsts) { checks++; if (AnagramCheck.sameLetters(f, name)) { placed = true; break; } }
            if (!placed) firsts.add(name);
        }
        return firsts.size();
    }

    // A label all anagrams share: the word's 26 letter counts, written out. Two words get the same
    // label exactly when Anagram check says they match.
    public static String label(String word) {
        StringBuilder s = new StringBuilder();
        for (int c : FrequencyCounting.letterTally(word)) s.append(c).append(',');
        return s.toString();
    }

    // One family in a box of the table: its label, its members, and the next family in the same box.
    public static class Family {
        public final String label;
        public final List<String> members = new ArrayList<>();
        public Family next;
        Family(String label, Family next) { this.label = label; this.next = next; }
    }

    // Each name's label chooses a box (Linked list's hash of a string), and the box keeps a short chain
    // of families. A name looks only along its own box's chain.
    public static List<List<String>> group(String[] names, int boxes, java.util.function.Function<String, String> labeller) {
        Family[] table = new Family[boxes];
        List<List<String>> families = new ArrayList<>();
        for (String name : names) {
            String key = labeller.apply(name);
            int b = StopLinkedList.hashOf(key, boxes);
            Family f = table[b];
            while (f != null && !f.label.equals(key)) { checks++; f = f.next; }
            checks++;
            if (f == null) { f = new Family(key, table[b]); table[b] = f; families.add(f.members); }
            f.members.add(name);
        }
        return families;
    }

    public static List<List<String>> groupAnagrams(String[] names) {
        return group(names, 4_099, GroupAnagrams::label);
    }

    // Letters may only swap with letters two places away, so the even places and the odd places are
    // separate bags: the label is both bags' counts.
    public static String evenOddLabel(String word) {
        StringBuilder even = new StringBuilder(), odd = new StringBuilder();
        for (int i = 0; i < word.length(); i++) (Accumulator.isEven(i) ? even : odd).append(word.charAt(i));
        return label(even.toString()) + "|" + label(odd.toString());
    }

    public static int evenOddFamilies(String[] words) {
        return group(words, 101, GroupAnagrams::evenOddLabel).size();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[] week = names();
        checks = 0;
        int slow = familiesByComparing(week);
        long comparing = checks;
        checks = 0;
        List<List<String>> fams = groupAnagrams(week);
        assert slow == 1_994 && fams.size() == 1_994 && comparing == 19_934_666 && checks == 24_378;
        for (List<String> f : fams) {
            assert f.size() % 10 == 0;
            for (String w : f) assert AnagramCheck.sameLetters(w, f.get(0));
        }
        assert label("tea").equals(label("eat")) && !label("tea").equals(label("tee"));
        List<List<String>> g = groupAnagrams(new String[]{"tea", "bun", "eat", "nub", "jam", "ate"});
        assert g.size() == 3 && g.get(0).equals(List.of("tea", "eat", "ate")) && g.get(1).equals(List.of("bun", "nub"));
        assert evenOddFamilies(new String[]{"abcd", "cdab", "cbad", "xyzz", "zzxy", "zzyx"}) == 3;
    }

    public static void main(String[] args) {
        selfCheck();
        String[] week = names();
        checks = 0;
        int slow = familiesByComparing(week);
        long comparing = checks;
        checks = 0;
        int fast = groupAnagrams(week).size();
        System.out.println(slow + " families by comparing (" + comparing + " checks), " + fast + " by labels (" + checks + " looks)");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Letters by a fixed scrambling rule | anagram-check | `AnagramCheck.scramble` |
| The week's cake names | new | `GroupAnagrams.names` |
| Do two names use the same letters | anagram-check | `AnagramCheck.sameLetters` |
| The first try: compare with every family's first member | new | `GroupAnagrams.familiesByComparing` |
| Tally a word's letters | frequency-counting | `FrequencyCounting.letterTally` |
| The counts written out as a label | new | `GroupAnagrams.label` |
| A label chooses a box | linked-list | `StopLinkedList.hashOf` |
| Boxes with chains of families | new | `GroupAnagrams.group` |
| Group anagrams | new | `GroupAnagrams.groupAnagrams` |
| Even places and odd places | accumulator | `Accumulator.isEven` |
| A label from two bags | new | `GroupAnagrams.evenOddLabel` |
| Families under that label | new | `GroupAnagrams.evenOddFamilies` |

## What it costs

The first try costs one anagram check, about 2k + 26 steps for words of k letters, for each pair of a name and a family so far: up to n times the number of families. Labels cost one tally per name, k + 26 steps, plus a walk along one short chain. With as many boxes as families, the chains average about one family, so grouping n names costs about n × (k + 26) steps in all, and the table holds one entry per family. Sorting each word's letters is another label that works, costing k log k per word instead of k + 26.

## Where it came from

Giving every word a sorted or counted form so that anagrams share a key is a well known trick of word-game players and dictionary makers; anagram dictionaries arranged by sorted letters have long been printed for crossword solvers. [label: folklore]

The hash table with chained boxes that holds the families is described in Knuth's account of hashing. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 3, section 6.4]

## Unlocked

- LC 49 Group Anagrams · anchor
- LC 893 Groups of Special-Equivalent Strings · constraint
- LC 249 Group Shifted Strings · constraint

## The hook

The labels the families wear are long: 26 counts, most of them zero. The till has a habit that is the opposite of the cook's. It never mixes up letters, but it prints repeats in full, so a receipt for six coffees reads cccccc. The manager wants receipts shorter, by writing each run of the same letter once with its count, and she wants it done on the receipt itself, without a second roll of paper.
