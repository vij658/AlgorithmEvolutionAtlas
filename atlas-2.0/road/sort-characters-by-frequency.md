---
stop: sort-characters-by-frequency
title: Sort characters by frequency
class: SortCharactersByFrequency
builds_on: frequency-counting sort-the-row
ideas: I-A0113
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

Every pallet is home, and the foreman wants a new layout for the next season: the grout colours that sell most should stand nearest the gate. The order slips of the season are one long string, a letter for each sack sold, a for ash, b for bone, and so on through twelve colours, two million letters in all. The foreman wants that string rewritten with the colours grouped and the best seller first, each colour written as often as it sold, so the new bay plan can be read straight off it. Some colours sold the same number of sacks, and the plan needs a rule for those too.


## In hand

From stop 25 (frequency counting) the tally, a box per letter that one pass over the string fills with counts. From stop 38 (sort the row) the library sort with a rule of our own, and sorting the places 0 to n minus 1 by a value, largest first, instead of sorting the values.


## First try

Sort the letters of the slip with a rule of our own: a letter goes first when it sold more, and to know how much a letter sold, count it in the slip. Ties go in alphabet order.


## The wall

The rule counts two letters across the whole slip at every comparison, and the sort makes many comparisons. A slip of 1,000 letters costs 13,800,000 letter reads, 2,000 letters cost 56,600,000, and 4,000 cost 228,616,000: double the slip and the reads grow fourfold. Two million letters would take longer than the season. The counts never change while the sort runs, yet the rule works them out again every time.


## The turn

Count once and sort the colours, not the letters. One pass over the slip fills twelve boxes with the counts. Then sort the twelve colours by their counts, largest first, and write each colour out as many times as its box says. The sort is on twelve things, whatever the length of the slip. For ties, the library sort is stable: colours with equal counts keep the order they started in, which is the alphabet, so the plan is the same every time it is made. The same rule handles numbers instead of letters, with the box for a number at the number minus the smallest one allowed.


## The tool

```java
import java.util.Arrays;

public class SortCharactersByFrequency {
    public static long reads;                            // letters of the slip read

    // The day's order slips: one letter per sack sold, from a colours, some far more popular than others.
    public static String slip(int n, int colours, long seed) {
        StringBuilder sb = new StringBuilder(n);
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int r = (int) ((x >>> 33) % (colours * (colours + 1) / 2)), c = 0;
            while (r >= colours - c) { r -= colours - c; c++; }          // colour c is chosen colours - c times as often
            sb.append((char) ('a' + (c * 7) % colours));
        }
        return sb.toString();
    }

    static int countIn(String s, char c) {
        int k = 0;
        for (int i = 0; i < s.length(); i++) { reads++; if (s.charAt(i) == c) k++; }
        return k;
    }

    // First try: sort the letters with a rule that counts both letters in the slip at every comparison.
    public static String byRecounting(String s) {
        Character[] a = new Character[s.length()];
        for (int i = 0; i < a.length; i++) a[i] = s.charAt(i);
        Arrays.sort(a, (p, q) -> {
            int cp = countIn(s, p), cq = countIn(s, q);
            return cp != cq ? Integer.compare(cq, cp) : Character.compare(p, q);
        });
        StringBuilder sb = new StringBuilder();
        for (char c : a) sb.append(c);
        return sb.toString();
    }

    // The turn: count once, sort the 26 letters by their counts (equal counts keep alphabet order, since the
    // sort is stable), and write each letter out as many times as it was counted.
    public static String frequencySort(String s) {
        int[] count = FrequencyCounting.letterTally(s);
        reads += s.length();
        StringBuilder sb = new StringBuilder(s.length());
        for (int c : SortTheRow.placesByValueDescending(count))
            for (int k = 0; k < count[c]; k++) sb.append((char) ('a' + c));
        return sb.toString();
    }

    // Sort Array by Increasing Frequency: the rarest values first, and among equally rare values the larger first.
    public static int[] frequencySort(int[] nums) {
        int[] count = FrequencyCounting.tally(nums, -100, 201);
        Integer[] a = new Integer[nums.length];
        for (int i = 0; i < a.length; i++) a[i] = nums[i];
        Arrays.sort(a, (p, q) -> count[p + 100] != count[q + 100] ? Integer.compare(count[p + 100], count[q + 100]) : Integer.compare(q, p));
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) out[i] = a[i];
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert Arrays.equals(frequencySort(new int[] {1, 1, 2, 2, 2, 3}), new int[] {3, 1, 1, 2, 2, 2});
        assert Arrays.equals(frequencySort(new int[] {2, 3, 1, 3, 2}), new int[] {1, 3, 3, 2, 2});
        assert Arrays.equals(frequencySort(new int[] {-1, 1, -6, 4, 5, -6, 1, 4, 1}), new int[] {5, -1, 4, 4, -6, -6, 1, 1, 1});
        assert frequencySort("tree").equals("eert");
        assert frequencySort("cccaaa").equals("aaaccc");
        assert frequencySort("aabbbc").equals("bbbaac");
        for (long seed = 1; seed <= 30; seed++) {
            String s = slip(1 + (int) (seed * 13 % 300), 1 + (int) (seed % 26), seed);
            assert frequencySort(s).equals(byRecounting(s));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {1000, 2000, 4000}) {
            String s = slip(n, 12, 263);
            reads = 0; String a = byRecounting(s); long ra = reads;
            reads = 0; String b = frequencySort(s);
            System.out.println(n + " letters: recounting reads " + ra + ", counting once reads " + reads + ", same " + a.equals(b));
        }
        String big = slip(2_000_000, 12, 263);
        String out = frequencySort(big);
        System.out.println("2000000 letters, first and last colour: " + out.charAt(0) + " " + out.charAt(out.length() - 1));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded order slips | new | `SortCharactersByFrequency.slip` |
| First try: a rule that recounts at every comparison | new | `SortCharactersByFrequency.byRecounting` |
| One count per letter | frequency-counting | `FrequencyCounting.letterTally` |
| Colours sorted by count, largest first, ties kept in order | sort-the-row | `SortTheRow.placesByValueDescending` |
| The slip rewritten, best seller first | new | `SortCharactersByFrequency.frequencySort` |
| One count per number from minus 100 to 100 | frequency-counting | `FrequencyCounting.tally` |
| Sort Array by Increasing Frequency | new | `SortCharactersByFrequency.frequencySort` |


## What it costs

One pass to count and one pass to write, so two million letters are read once and written once; the sort in between is on the 26 boxes and costs nothing that grows with the slip. The tally is 26 numbers.


## Where it came from

Counting first and sorting the counted keys is the idea behind counting sort [label: documented] [src: H. H. Seward, Information sorting in the application of electronic digital computers to business operations, MIT master's thesis, 1954]. Ordering letters by how often they occur is how cryptanalysts have attacked substitution ciphers since al-Kindi [label: documented] [src: al-Kindi, A Manuscript on Deciphering Cryptographic Messages, ninth century].


## Unlocked

- LC 1636 Sort Array by Increasing Frequency · anchor
- LC 3913 Sort Vowels by Frequency · constraint


## The hook

The bay plan needs the colour names typed onto signs, and the clerks type them by hand from customers' notes: gray for grey, ivroy for ivory, charcol for charcoal. The sign shop's program should match each typed name to the catalogue name that takes the fewest single-letter fixes, where a fix is to insert a letter, delete one, or replace one. Stop 231 found the longest common subsequence of two words with a table over their prefixes. Can that table count fixes instead, and what does each box need to read?
