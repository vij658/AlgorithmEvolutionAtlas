---
stop: bits-as-flags
title: Bits as flags
class: BitsAsFlags
builds_on:
ideas: I-W0030
borrows:
status: draft
date: 2026-12-15
---

## The scene

The warehouse offers twelve services: unloading, loading, weighing, cold storage, frozen storage, pallet wrapping, labelling, customs paperwork, overnight parking, a forklift hire, a driver's rest room and a fuel top-up. Every lorry that comes through the gate uses some of them, and the gate keeper's log records which. This month 5,000 lorries came through.

The owner is planning a bundle offer for hauliers who send lorries in pairs, and she wants a number first: how many pairs of this month's lorries, between them, used all twelve services? Then smaller questions, many of them: did this lorry use cold storage, which lorries used exactly the same services as that one, and what does a lorry's record look like once the fuel top-up is taken off it?

## In hand

No class from an earlier stop is needed here; what you need is a way of looking at numbers. From Count set bits (Kernighan) you know a number as a row of lamps, bit i lit or not, and the operators that work on all the lamps at once: `&` keeps a 1 where both numbers have one, `|` where either has one, `^` where exactly one has one. From Double and halve you have the shift: `1 << i` is the number with only lamp i lit. And from Carry the one you know positional notation, that a digit's worth is set by its place.

## First try

Give each lorry a row of twelve yes-or-no boxes, one per service, a `boolean[12]`. Did lorry 17 use cold storage? Look in box 3. Do lorries 17 and 40 between them cover everything? Walk the twelve boxes and check that each service is ticked in one row or the other. Every question is answered by reading the boxes, and every answer is right.

## The wall

Each pair question walks twelve boxes, and there are a lot of pairs. Five thousand lorries make 5,000 × 4,999 ÷ 2 = 12,497,500 pairs, and up to twelve boxes each is as many as 149,970,000 box reads to answer the owner's first question. Even stopping at the first service that neither lorry used, this month's records take 48,429,857 reads to find the 395,869 pairs that cover everything. Comparing two whole records costs twelve reads too, and so does copying one with a service removed.

The rows also take room and give nothing back. Twelve separate boxes per lorry is 60,000 boxes for the month, and the rows cannot be used as anything but rows: you cannot sort lorries by their set of services or count how many lorries share a set without comparing rows box by box.

## The turn

The twelve yes-or-no facts are a row of lamps, and you already know a number is a row of lamps. So let bit i of one number be the fact about service i. A lorry's whole record becomes a single number between 0 and 4,095: unloading and weighing only, bits 0 and 2, is 1 + 4 = 5. Everything else follows from the operators you have.

Did the lorry use service i? `(record & (1 << i)) != 0`. Add service i: `record | (1 << i)`. Take it away: `record & ~(1 << i)`, where `~` flips every bit, so the mask keeps everything except bit i. Flip it: `record ^ (1 << i)`. Two records are the same set exactly when the numbers are equal. Two lorries between them cover all twelve services exactly when `a | b` is 4,095, the number with all twelve lamps lit, and that is one `|` and one comparison instead of twelve reads. Because the record is a number, it can also be a place in a row: a row of 4,096 counters, one per possible set, counts how many lorries had each set in one pass.

That is the idea: a set of a few things, kept as the bits of one number, so that a whole set is handled in one step. It works for anything with a small, fixed list of members. The 26 letters of the alphabet fit in one `int`: a sentence uses every letter when the bits it sets reach 2^26 − 1. The keys on a keyboard, the colours on a rod, the bits of a byte in a text file, all of them are small sets.

## The tool

```java
public class BitsAsFlags {
    public static long reads;                          // boxes read or numbers combined, so we can count the work
    public static final int ALL = (1 << 12) - 1;       // all twelve services: 4,095

    // The first try: each lorry is a row of twelve yes-or-no boxes. Pairs covering everything, box by box.
    public static long pairsCoveringAllByBoxes(boolean[][] used) {
        long found = 0;
        for (int a = 0; a < used.length; a++) {
            for (int b = a + 1; b < used.length; b++) {
                boolean all = true;
                for (int s = 0; s < 12; s++) {
                    reads++;
                    if (!used[a][s] && !used[b][s]) { all = false; break; }
                }
                if (all) found++;
            }
        }
        return found;
    }

    // The turn: one number per lorry, bit i is service i.
    public static boolean has(int set, int i) { return (set & (1 << i)) != 0; }
    public static int with(int set, int i) { return set | (1 << i); }
    public static int without(int set, int i) { return set & ~(1 << i); }
    public static int flipped(int set, int i) { return set ^ (1 << i); }

    public static long pairsCoveringAll(int[] sets) {
        long found = 0;
        for (int a = 0; a < sets.length; a++) {
            for (int b = a + 1; b < sets.length; b++) {
                reads++;
                if ((sets[a] | sets[b]) == ALL) found++;
            }
        }
        return found;
    }

    // The set as a place in a row: how many lorries had each of the 4,096 possible sets.
    public static int[] howManyPerSet(int[] sets) {
        int[] count = new int[ALL + 1];
        for (int s : sets) count[s]++;
        return count;
    }

    // The letters of a word as a set: bit 0 is 'a', bit 25 is 'z'.
    public static int letters(String word) {
        int set = 0;
        for (int i = 0; i < word.length(); i++) set = with(set, word.charAt(i) - 'a');
        return set;
    }

    // Check if the Sentence Is Pangram.
    public static boolean usesEveryLetter(String sentence) {
        return letters(sentence) == (1 << 26) - 1;
    }

    // Count the Number of Consistent Strings: words whose letters all lie in the allowed set.
    public static int consistentWords(String allowed, String[] words) {
        int ok = letters(allowed), n = 0;
        for (String w : words) if ((letters(w) & ~ok) == 0) n++;
        return n;
    }

    // Maximum Number of Words You Can Type: words that use no broken key.
    public static int typeableWords(String text, String broken) {
        int bad = letters(broken), n = 0;
        for (String w : text.split(" ")) if ((letters(w) & bad) == 0) n++;
        return n;
    }

    // Rings and Rods: each rod 0-9 keeps a set of colours, R = bit 0, G = bit 1, B = bit 2.
    public static int rodsWithAllColours(String rings) {
        int[] rod = new int[10];
        for (int i = 0; i < rings.length(); i += 2) {
            char c = rings.charAt(i);
            int colour = c == 'R' ? 0 : c == 'G' ? 1 : 2;
            rod[rings.charAt(i + 1) - '0'] = with(rod[rings.charAt(i + 1) - '0'], colour);
        }
        int n = 0;
        for (int r : rod) if (r == 7) n++;
        return n;
    }

    // Minimum Flips to Make a OR b Equal to c: bit by bit, how many flips make the OR come out right.
    public static int flipsForOr(int a, int b, int c) {
        int flips = 0;
        for (int i = 0; i < 31; i++) {
            boolean x = has(a, i), y = has(b, i), z = has(c, i);
            if (z && !x && !y) flips += 1;
            if (!z) flips += (x ? 1 : 0) + (y ? 1 : 0);
        }
        return flips;
    }

    // Merge Triplets to Form Target Triplet: keep the triplets that overshoot nothing,
    // and remember as flags which of the three targets one of them hits exactly.
    public static boolean canMergeTo(int[][] triplets, int[] target) {
        int hit = 0;
        for (int[] t : triplets) {
            if (t[0] > target[0] || t[1] > target[1] || t[2] > target[2]) continue;
            for (int k = 0; k < 3; k++) if (t[k] == target[k]) hit = with(hit, k);
        }
        return hit == 7;
    }

    // UTF-8 Validation: the high bits of each byte say what it is. 0xxxxxxx is a whole character;
    // 110xxxxx, 1110xxxx and 11110xxx start one of 2, 3 or 4 bytes; 10xxxxxx continues one.
    public static boolean validUtf8(int[] bytes) {
        int owed = 0;
        for (int b : bytes) {
            b &= 0xFF;
            if (owed > 0) {
                if ((b >> 6) != 0b10) return false;
                owed--;
            } else if ((b >> 7) == 0) owed = 0;
            else if ((b >> 5) == 0b110) owed = 1;
            else if ((b >> 4) == 0b1110) owed = 2;
            else if ((b >> 3) == 0b11110) owed = 3;
            else return false;
        }
        return owed == 0;
    }

    // This month's lorries, made up: each set of services from a fixed rule.
    public static int[] month(int n) {
        int[] sets = new int[n];
        for (int i = 0; i < n; i++) sets[i] = (int) ((i * 2_654_435_761L >>> 11) & ALL);
        return sets;
    }

    public static boolean[][] asBoxes(int[] sets) {
        boolean[][] used = new boolean[sets.length][12];
        for (int i = 0; i < sets.length; i++) for (int s = 0; s < 12; s++) used[i][s] = has(sets[i], s);
        return used;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] m = month(5_000);
        reads = 0;
        long slow = pairsCoveringAllByBoxes(asBoxes(m));
        long boxReads = reads;
        reads = 0;
        long fast = pairsCoveringAll(m);
        assert slow == fast && fast == PAIRS && reads == 12_497_500L && boxReads == BOX_READS;
        assert 12_497_500L * 12 == 149_970_000L;
        int s = with(with(0, 0), 2);                   // unloading and weighing
        assert s == 5 && has(s, 2) && !has(s, 3) && without(s, 2) == 1 && flipped(s, 3) == 13 && with(s, 2) == 5;
        assert ALL == 4_095;
        int[] per = howManyPerSet(new int[]{5, 5, 4_095, 1});
        assert per[5] == 2 && per[4_095] == 1 && per[0] == 0;
        assert usesEveryLetter("thequickbrownfoxjumpsoverthelazydog") && !usesEveryLetter("leetcode");
        assert consistentWords("ab", new String[]{"ad", "bd", "aaab", "baa", "badab"}) == 2;
        assert typeableWords("hello world", "ad") == 1 && typeableWords("leet code", "e") == 0;
        assert rodsWithAllColours("B0B6G0R6R0R6G9") == 1 && rodsWithAllColours("G4") == 0;
        assert flipsForOr(2, 6, 5) == 3 && flipsForOr(4, 2, 7) == 1 && flipsForOr(1, 2, 3) == 0;
        assert canMergeTo(new int[][]{{2, 5, 3}, {1, 8, 4}, {1, 7, 5}}, new int[]{2, 7, 5});
        assert !canMergeTo(new int[][]{{3, 4, 5}, {4, 5, 6}}, new int[]{3, 2, 5});
        assert validUtf8(new int[]{197, 130, 1}) && !validUtf8(new int[]{235, 140, 4});
    }
    static final long PAIRS = 395_869, BOX_READS = 48_429_857;

    public static void main(String[] args) {
        int[] m = month(5_000);
        reads = 0;
        long slow = pairsCoveringAllByBoxes(asBoxes(m));
        System.out.println("boxes: " + slow + " pairs cover all twelve, " + reads + " box reads");
        reads = 0;
        long fast = pairsCoveringAll(m);
        System.out.println("one number per lorry: " + fast + " pairs, " + reads + " ORs");
        int[] per = howManyPerSet(m);
        int sets = 0;
        for (int c : per) if (c > 0) sets++;
        System.out.println("different sets of services seen: " + sets + " of 4,096");
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: twelve boxes per lorry, pairs checked box by box | new | `BitsAsFlags.pairsCoveringAllByBoxes` |
| Is fact i set? | new | `BitsAsFlags.has` |
| Set fact i | new | `BitsAsFlags.with` |
| Clear one fact, keep the rest | new | `BitsAsFlags.without` |
| Flip one fact | new | `BitsAsFlags.flipped` |
| Pairs covering everything: one OR each | new | `BitsAsFlags.pairsCoveringAll` |
| The set as a place in a row of counters | new | `BitsAsFlags.howManyPerSet` |
| A word's letters as one number | new | `BitsAsFlags.letters` |
| Every letter used | new | `BitsAsFlags.usesEveryLetter` |
| Words inside the allowed letters | new | `BitsAsFlags.consistentWords` |
| Words that avoid the broken keys | new | `BitsAsFlags.typeableWords` |
| Rods holding all three colours | new | `BitsAsFlags.rodsWithAllColours` |
| Flips that make an OR come out right | new | `BitsAsFlags.flipsForOr` |
| Which targets are hit, as three flags | new | `BitsAsFlags.canMergeTo` |
| The high bits of a byte say what it is | new | `BitsAsFlags.validUtf8` |

## What it costs

Each fact is one step: test, set, clear or flip is one operation on one number, and so is comparing, joining or intersecting two whole sets of up to 32 facts (64 in a `long`). The owner's pair question costs 12,497,500 ORs against 48,429,857 box reads, with the same 395,869 pairs found, and the month's records take 5,000 numbers instead of 60,000 boxes. The row of counters indexed by set takes 4,096 boxes, one per possible set, which is why this works only when the list of facts is short: forty facts would need a row of over a trillion counters.

## Where it came from

Treating the bits of a machine word as a set of flags is as old as binary computers themselves, and the bit operators that make it convenient were built into early machine instruction sets; no first user is recorded [label: unknown].

The UTF-8 encoding, whose leading bits say how many bytes a character takes, was designed by Ken Thompson and Rob Pike in 1992 [label: documented] [src: R. Pike and K. Thompson, the paper "Hello World" on Plan 9's use of UTF-8, Proceedings of the Winter 1993 USENIX Technical Conference].

## Unlocked

- LC 393 UTF-8 Validation · anchor
- LC 672 Bulb Switcher II · anchor
- LC 751 IP to CIDR · anchor
- LC 1318 Minimum Flips to Make a OR b Equal to c · anchor
- LC 1684 Count the Number of Consistent Strings · anchor
- LC 1832 Check if the Sentence Is Pangram · anchor
- LC 1899 Merge Triplets to Form Target Triplet · anchor
- LC 1935 Maximum Number of Words You Can Type · anchor
- LC 2103 Rings and Rods · anchor
- LC 2135 Count Words Obtained After Adding a Letter · structure
- LC 2317 Maximum XOR After Operations · structure
- LC 2571 Minimum Operations to Reduce an Integer to 0 · structure
- LC 2835 Minimum Operations to Form Subsequence With Target Sum · structure
- LC 2871 Split Array Into Maximum Number of Subarrays · structure
- LC 2897 Apply Operations on Array to Maximize Sum of Squares · structure
- LC 2939 Maximum Xor Product · structure
- LC 3022 Minimize OR of Remaining Elements Using Operations · structure
- LC 3133 Minimum Array End · structure
- LC 3307 Find the K-th Character in String Game II · structure
- LC 3858 Minimum Bitwise OR From Grid · structure
- LC 2802 Find The K-th Lucky Number · structure
- LC 3064 Guess the Number Using Bitwise Questions I · structure
- LC 3677 Count Binary Palindromic Numbers · structure
- LC 3094 Guess the Number Using Bitwise Questions II · constraint
- LC 3125 Maximum Number That Makes Result of Bitwise AND Zero · constraint

## The hook

The pair question still tried every pair, only faster. The accountant has a job where the work itself is the problem: a row of 100,000 account balances and 10,000 instructions, each saying "add this much to every balance from here to there". Done one balance at a time, some instructions touch tens of thousands of boxes, and the whole stack comes to hundreds of millions of additions. Running totals turned many sums into one subtraction. Can they turn a whole stretch of additions into two?
