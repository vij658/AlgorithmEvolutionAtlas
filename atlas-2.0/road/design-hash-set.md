---
stop: design-hash-set
title: Design hash set
class: DesignHashSet
builds_on: linked-list
ideas: I-A0655
borrows:
status: draft
date: 2026-12-15
---

## The scene

The gate keeper wants a list that answers one question fast: has this plate been in today? A lorry pulls up, the camera reads its plate, and the screen should say at once whether it has been through already, because a second visit on the same day means a different fee. A plate that has never come in is added; a lorry that leaves for good is struck off.

The quiet days bring a few dozen lorries. The day before a holiday brings a flood: last year's record was 100,000 plates in one day, with the camera asking about each plate as it arrived and again as it left. On that day the old system fell so far behind that the barrier was left up.

## In hand

From Linked list you have the hash table: a row of boxes, a remainder that picks the box for a key, and a short chain of entries in each box, with `StopLinkedList.newTable`, `find`, `put` and `remove`, and `addWord`, which keeps a chain of words in each box. Each entry there carries a key and a value. From Linked node you have the chain itself, one node pointing at the next. From Amortized cost you know that an occasional expensive step is fine if it is paid for by many cheap ones.

## First try

Use the table from Linked list as it is. Make a table of 97 boxes, as the boarding check did, and store each plate as a key with a value nobody reads. "Has it been in?" is a `find`; "add it" is a `put`; "it has left" is a `remove`. On a quiet day each box holds a plate or two and every question is answered in a look or two.

## The wall

The table never gets bigger. On the record day, 100,000 plates go into 97 boxes, so each chain grows to about 1,031 plates, and finding a plate means walking, on average, half of a chain that long. Adding all 100,000 plates and asking about each of them once costs 154,589,185 links followed. Each question that should take a look takes about five hundred, and the barrier stays up.

A bigger table from the start does not save it either. A table of a million boxes would be wasted on every quiet day, and the next record day might be bigger than a million.

## The turn

Two things change, one small and one important.

The small one: a set does not need values. A plate is either in or not, so each entry keeps only the key. That is the whole of what makes a hash set a set: a hash table that keeps only the keys, with three operations, add, ask and remove.

The important one: the table watches how full it is. Keep a count of the keys, and when the count passes the number of boxes, so that chains would average more than one key each, make a new table with twice as many boxes and file every key again into its new box. A remainder by a different number of boxes sends each key somewhere new, so the old chains are broken up and spread out. Then carry on.

Refiling everything sounds expensive, and once it is: the last growth on the record day moves tens of thousands of plates. But it happens rarely, at 98, 196, 392 keys and so on, each time the table has doubled, so the total of all the refiling is less than twice the number of plates. That is Amortized cost's bargain again: averaged over all the adds, each one pays for about one extra move. In exchange, the chains stay at about one key each however many plates come, and every question is answered in a look or two.

## The tool

```java
public class DesignHashSet {
    public static long moves;                          // keys refiled when the table grows

    // A set of plates: the hash table's boxes, and how many keys it holds. The entries' values are never read.
    public static class PlateSet {
        public StopLinkedList.Entry[] table;
        public int size;
        public PlateSet(int boxes) { table = StopLinkedList.newTable(boxes); }
    }

    // The first try: a table that never grows.
    public static boolean addFixed(PlateSet s, long plate) {
        if (StopLinkedList.find(s.table, plate) != null) return false;
        StopLinkedList.put(s.table, plate, 0);
        s.size++;
        return true;
    }

    public static boolean contains(PlateSet s, long plate) {
        return StopLinkedList.find(s.table, plate) != null;
    }

    // The turn: add, and when the keys outnumber the boxes, double the boxes and refile every key.
    public static boolean add(PlateSet s, long plate) {
        if (!addFixed(s, plate)) return false;
        if (s.size > s.table.length) grow(s);
        return true;
    }

    public static void grow(PlateSet s) {
        StopLinkedList.Entry[] old = s.table;
        s.table = StopLinkedList.newTable(2 * old.length + 1);
        for (StopLinkedList.Entry chain : old) {
            for (StopLinkedList.Entry e = chain; e != null; e = e.next) {
                moves++;
                StopLinkedList.put(s.table, e.key, 0);
            }
        }
    }

    public static boolean remove(PlateSet s, long plate) {
        if (!contains(s, plate)) return false;
        StopLinkedList.remove(s.table, plate);
        s.size--;
        return true;
    }

    // Report Spam Message: a message is spam if at least two of its words are banned.
    public static boolean isSpam(String[] message, String[] banned) {
        LinkedNode.Node[] bannedSet = new LinkedNode.Node[2 * banned.length + 1];
        for (String w : banned) StopLinkedList.addWord(bannedSet, w);
        int hits = 0;
        for (String w : message) {
            for (LinkedNode.Node n = bannedSet[StopLinkedList.hashOf(w, bannedSet.length)]; n != null; n = n.next) {
                if (n.name.equals(w)) { hits++; break; }
            }
        }
        return hits >= 2;
    }

    // Count Number of Distinct Integers After Reverse Operations: put every number and its digits reversed in one set.
    public static int distinctWithReversals(int[] nums) {
        PlateSet s = new PlateSet(7);
        for (int x : nums) {
            add(s, x);
            int r = 0;
            for (int y = x; y > 0; y /= 10) r = r * 10 + y % 10;
            add(s, r);
        }
        return s.size;
    }

    // Subarrays Distinct Element Sum of Squares I: for each start, grow the stretch and keep its distinct values in a set.
    public static int distinctSquares(int[] nums) {
        int total = 0;
        for (int i = 0; i < nums.length; i++) {
            PlateSet s = new PlateSet(7);
            for (int j = i; j < nums.length; j++) {
                add(s, nums[j]);
                total += s.size * s.size;
            }
        }
        return total;
    }

    // The record day's plates, made up: 100,000 different numbers.
    public static long plate(int i) { return 1_000_003L + i * 7_919L; }

    public static long recordDay(boolean growing) {
        PlateSet s = new PlateSet(97);
        StopLinkedList.rounds = 0;
        for (int i = 0; i < 100_000; i++) {
            if (growing) add(s, plate(i));
            else addFixed(s, plate(i));
        }
        for (int i = 0; i < 100_000; i++) contains(s, plate(i));
        return StopLinkedList.rounds;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert recordDay(false) == FIXED;
        moves = 0;
        long growing = recordDay(true);
        assert growing == GROWING && moves < 2 * 100_000 && moves == REFILED;
        PlateSet s = new PlateSet(97);
        assert add(s, 4_217) && !add(s, 4_217) && contains(s, 4_217) && s.size == 1;
        assert remove(s, 4_217) && !contains(s, 4_217) && !remove(s, 4_217) && s.size == 0;
        for (int i = 0; i < 1_000; i++) add(s, i);
        assert s.size == 1_000 && s.table.length >= 1_000 && contains(s, 999) && !contains(s, 1_000);
        assert isSpam(new String[]{"hello", "world", "leetcode"}, new String[]{"world", "hello"});
        assert !isSpam(new String[]{"hello", "programming", "fun"}, new String[]{"world", "programming", "leetcode"});
        assert distinctWithReversals(new int[]{1, 13, 10, 12, 31}) == 6 && distinctWithReversals(new int[]{2, 2, 2}) == 1;
        assert distinctSquares(new int[]{1, 2, 1}) == 15 && distinctSquares(new int[]{1, 1}) == 3;
    }
    static final long FIXED = 154_589_185L, GROWING = 100_020L, REFILED = 100_254L;

    public static void main(String[] args) {
        System.out.println("97 boxes, never growing: " + recordDay(false) + " links followed");
        moves = 0;
        System.out.println("growing when full: " + recordDay(true) + " links followed, " + moves + " keys refiled");
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A table of boxes with a chain in each | linked-list | `StopLinkedList.newTable` |
| Is the key in its box's chain? | linked-list | `StopLinkedList.find` |
| File a key in its box | linked-list | `StopLinkedList.put` |
| Strike a key from its chain | linked-list | `StopLinkedList.remove` |
| The first try: never grow | new | `DesignHashSet.addFixed` |
| Ask | new | `DesignHashSet.contains` |
| Add, and grow when the keys outnumber the boxes | new | `DesignHashSet.add` |
| Double the boxes and refile every key | new | `DesignHashSet.grow` |
| Remove | new | `DesignHashSet.remove` |
| A set of words, chained in boxes | linked-list | `StopLinkedList.addWord` |
| Two banned words make spam | new | `DesignHashSet.isSpam` |
| A number and its reversal in one set | new | `DesignHashSet.distinctWithReversals` |
| A fresh set for every start | new | `DesignHashSet.distinctSquares` |

## What it costs

With growing, every add and every question is a look or two into a short chain: the record day's 100,000 adds and 100,000 questions follow 100,020 links in all, against 154,589,185 for the table that never grows. The growing cost 100,254 moves of keys between tables, under two per plate, as Amortized cost promised. Memory is one box per key, at most two, plus the entries; the table that never grew used less memory and paid for it in time.

## Where it came from

Hashing with chains was described in an IBM memorandum by Hans Peter Luhn in 1953 [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Volume 3, section 6.4, history notes].

Growing the table by doubling when it fills, so that the refiling averages out, is standard in library implementations; its first use is not recorded [label: unknown].

## Unlocked

- LC 705 Design HashSet · anchor
- LC 3295 Report Spam Message · anchor
- LC 3810 Minimum Operations to Reach Target Array · anchor
- LC 2442 Count Number of Distinct Integers After Reverse Operations · combo
- LC 2975 Maximum Square Area by Removing Fences From a Field · combo
- LC 3779 Minimum Number of Operations to Have Distinct Elements · combo
- LC 3804 Number of Centered Subarrays · combo
- LC 187 Repeated DNA Sequences · combo
- LC 491 Increasing Subsequences · constraint
- LC 1036 Escape a Large Maze · constraint
- LC 1593 Split a String Into the Max Number of Unique Substrings · constraint
- LC 2009 Minimum Number of Operations to Make Array Continuous · combo
- LC 2306 Naming a Company · combo
- LC 2368 Reachable Nodes With Restrictions · constraint
- LC 2508 Add Edges to Make Degrees of All Nodes Even · constraint
- LC 2568 Minimum Impossible OR · constraint
- LC 2711 Difference of Number of Distinct Values on Diagonals · constraint
- LC 2781 Length of the Longest Valid Substring · combo
- LC 2913 Subarrays Distinct Element Sum of Squares I · constraint
- LC 2998 Minimum Number of Operations to Make X and Y Equal · structure
- LC 3217 Delete Nodes From Linked List Present in Array · combo
- LC 3310 Remove Methods From Project · structure
- LC 3508 Implement Router · combo
- LC 3527 Find the Most Common Response · combo
- LC 3597 Partition String · structure

## The hook

The gate keeper is happy, and the yard manager comes in with a different question. The lorry park is a grid of bays, 200 rows by 300, and each bay keeps a tally of how many hours it was used this month. The manager asks about rectangles: how busy was the block of bays from row 40 to 90 and column 10 to 150? Then another block, and another, thousands of them. Adding up each rectangle bay by bay is slow, and a set is no help here. How can one stored table answer any rectangle in four looks?
