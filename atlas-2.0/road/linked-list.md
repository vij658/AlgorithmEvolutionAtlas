---
stop: linked-list
title: Linked list
class: StopLinkedList
builds_on: modular-arithmetic linked-node direct-address-table one-pass-over-the-row
ideas: I-L0054 I-L0049 I-A0654 I-A0641
borrows:
status: draft
date: 2026-12-15
---

## The scene

At the minibus door a driver holds a clipboard and ticks members off as they climb aboard. The club's rule is that nobody takes two seats, so before each tick she has to know whether that membership number is already on her list. Membership numbers run up to a billion, but there are only 230 members on the outing. For one bus it is a minute's work with a pen. The national meeting next spring will have 100,000 members boarding coaches, and the club wants the same check done by a machine, as each card is scanned, without a queue forming at the door.

## In hand

Linked node gave you a chain of nodes, each holding a value and the address of the next: you can add or remove after a node you stand on in one step, but reaching the k-th node means walking k links. Direct-address table gave you one look per key, but only when keys are small enough to be box numbers. Modular arithmetic showed that a remainder can be taken at every step of a long calculation without changing the final remainder, and the bookkeeper's nine check, `addDigits`, sends every number to one of nine boxes.

## First try

Keep one list of the numbers already aboard. For each new boarder, walk the list from the start and compare. If a number matches, stop them; if the walk reaches the end, add the number at the back. For the 230 members, with one of them trying to board twice, that took 26,393 comparisons.

## The wall

The walk gets longer with every boarder, so the work grows with the square of the crowd. For 100,000 boarders and one repeat at the end it took 5,000,000,001 comparisons. Direct-address table would answer in one look, but it needs a box for every possible key, a billion boxes to check 100,000 people. Neither tool fits: one list is too long to walk, and one box per possible key is too many boxes.

## The turn

Use a remainder to choose a box, and keep a short list in each box. The nine check already does this for nine boxes: equal numbers always land in the same box. With 17 boxes, member 734,912,005 goes to box 734,912,005 modulo 17, and to check that member you walk only the list in that one box. That is a hash function, a rule that turns any key into a box number, the same key always to the same box. Text works too: read the characters as the digits of one big number, taking the remainder at every step so it stays small. Two different keys can land in the same box, so each box holds a linked list of the entries that landed there, and removing one is the chain's one-step skip.

How long are the lists? With 230 members and 17 boxes, the longest held 14, about 230 / 17. With 461 boxes, about twice as many boxes as members, the longest held 1. So make the boxes as many as the keys, or a few times more, and every lookup costs about one step. With that, many old searches become one pass: to find two numbers that add to a target, ask the table, before storing each number, whether its partner target minus the number is already there.

## The tool

```java
public class StopLinkedList {
    public static long rounds;                           // comparisons made or links followed

    // The first try: one long list of the numbers already aboard, walked from the start for every new boarder.
    // Returns the position of the first boarder who was already aboard, or -1.
    public static int firstRepeatByWalking(long[] boarding) {
        for (int i = 0; i < boarding.length; i++)
            for (int j = 0; j < i; j++) {
                rounds++;
                if (boarding[j] == boarding[i]) return i;
            }
        return -1;
    }

    // The bookkeeper's nine check is already a hash: every number goes to one of nine boxes, equal numbers to the same one.
    public static int nineBox(int n) {
        return ModularArithmetic.addDigits(n) - 1;      // digital roots 1 to 9 become boxes 0 to 8 (0 itself goes to -1)
    }

    // A hash for text: read the characters as the digits of one big number in base 31,
    // keeping only the remainder by the number of boxes after every step, as Modular arithmetic allows.
    public static int hashOf(String key, int boxes) {
        long h = 0;
        for (int i = 0; i < key.length(); i++) h = (h * 31 + key.charAt(i)) % boxes;
        return (int) h;
    }

    public static int hashOf(long key, int boxes) {
        return (int) (((key % boxes) + boxes) % boxes);   // a negative key still lands in a real box
    }

    // One entry of the table: a key, its value, and the next entry that landed in the same box.
    public static class Entry {
        public long key;
        public int value;
        public Entry next;
        public Entry(long key, int value, Entry next) { this.key = key; this.value = value; this.next = next; }
    }

    public static Entry[] newTable(int boxes) {
        return new Entry[boxes];
    }

    // Walk the short list in the key's box. Returns the entry, or null.
    public static Entry find(Entry[] table, long key) {
        for (Entry e = table[hashOf(key, table.length)]; e != null; e = e.next) {
            rounds++;
            if (e.key == key) return e;
        }
        return null;
    }

    // Store or replace: if the key is in its box, change the value; otherwise put a new entry at the front of that box.
    public static void put(Entry[] table, long key, int value) {
        Entry e = find(table, key);
        if (e != null) { e.value = value; return; }
        int b = hashOf(key, table.length);
        table[b] = new Entry(key, value, table[b]);
    }

    public static int get(Entry[] table, long key, int missing) {
        Entry e = find(table, key);
        return e == null ? missing : e.value;
    }

    // Removing from a box is the linked list's one-step skip.
    public static void remove(Entry[] table, long key) {
        int b = hashOf(key, table.length);
        Entry front = new Entry(0, 0, table[b]);        // a node in front of the first, so the first can be skipped too
        for (Entry at = front; at.next != null; at = at.next)
            if (at.next.key == key) { at.next = at.next.next; break; }
        table[b] = front.next;
    }

    // The boarding check with a table: one look in one short list per boarder.
    public static int firstRepeat(long[] boarding) {
        Entry[] seen = newTable(2 * boarding.length + 1);
        for (int i = 0; i < boarding.length; i++) {
            if (find(seen, boarding[i]) != null) return i;
            put(seen, boarding[i], i);
        }
        return -1;
    }

    // Two items adding to target, in one pass: before storing an item, ask whether its partner is already stored.
    public static int[] twoSum(int[] nums, int target) {
        Entry[] seen = newTable(2 * nums.length + 1);
        for (int i = 0; i < nums.length; i++) {
            int partner = get(seen, (long) target - nums[i], -1);
            if (partner >= 0) return new int[]{partner, i};
            put(seen, nums[i], i);
        }
        return new int[0];
    }

    // A set of words, each box a chain of the nodes from Linked node.
    public static boolean addWord(LinkedNode.Node[] boxes, String word) {
        int b = hashOf(word, boxes.length);
        for (LinkedNode.Node n = boxes[b]; n != null; n = n.next) if (n.name.equals(word)) return false;
        boxes[b] = new LinkedNode.Node(word, boxes[b]);
        return true;
    }

    // A table keyed by words: each entry holds a word, the number given to it, and the next entry in its box.
    public static class WordEntry {
        public String word;
        public int id;
        public WordEntry next;
        public WordEntry(String word, int id, WordEntry next) { this.word = word; this.id = id; this.next = next; }
    }

    // The number of a word, giving it the next free number the first time it is seen.
    public static int numberOf(WordEntry[] table, String word, int nextFree) {
        int b = hashOf(word, table.length);
        for (WordEntry e = table[b]; e != null; e = e.next) if (e.word.equals(word)) return e.id;
        table[b] = new WordEntry(word, nextFree, table[b]);
        return nextFree;
    }

    // Does the pattern of letters match the pattern of words? Give each different word a letter of its own, in the
    // order they first appear, then ask Direct-address table whether the two strings have the same shape.
    public static boolean followsPattern(String pattern, String sentence) {
        String[] words = sentence.split(" ");
        WordEntry[] table = new WordEntry[2 * words.length + 1];
        StringBuilder letters = new StringBuilder();
        int distinct = 0;
        for (String w : words) {
            int id = numberOf(table, w, distinct);
            if (id == distinct) distinct++;
            letters.append((char) (1 + id));            // letter 1, 2, 3 ... one per different word
        }
        return distinct < 127 && DirectAddressTable.sameShape(pattern, letters.toString());
    }

    // The town nobody leaves from: put every starting town in a set, then find the end town not in it.
    public static String destination(String[][] routes) {
        LinkedNode.Node[] leaves = new LinkedNode.Node[2 * routes.length + 1];
        for (String[] r : routes) addWord(leaves, r[0]);
        for (String[] r : routes) if (addWord(leaves, r[1])) return r[1];
        return "";
    }

    // Linked lists. Take out every node holding name: stand in front of each and skip it when it matches.
    public static LinkedNode.Node withoutName(LinkedNode.Node head, String name) {
        LinkedNode.Node front = new LinkedNode.Node("", head);
        LinkedNode.Node at = front;
        while (at.next != null) {
            if (at.next.name.equals(name)) LinkedNode.removeAfter(at);
            else at = at.next;
        }
        return front.next;
    }

    // In a sorted chain, repeats sit next to each other: skip the next node while it repeats this one.
    public static LinkedNode.Node withoutRepeats(LinkedNode.Node head) {
        for (LinkedNode.Node at = head; at != null; at = at.next)
            while (at.next != null && at.next.name.equals(at.name)) LinkedNode.removeAfter(at);
        return head;
    }

    // Cut a chain of n nodes into k parts as equal as possible: n / k each, and the first n % k parts one more.
    public static int[] partSizes(LinkedNode.Node head, int k) {
        int n = 0;
        for (LinkedNode.Node at = head; at != null; at = at.next) n++;
        int[] sizes = new int[k];
        for (int i = 0; i < k; i++) sizes[i] = n / k + (i < n % k ? 1 : 0);
        return sizes;
    }

    // The name at position k: no box number, so walk k links from the head.
    public static String nameAt(LinkedNode.Node head, int k) {
        return LinkedNode.nodeAt(head, k).name;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        long[] boarding = new long[231];
        for (int i = 0; i < 230; i++) boarding[i] = 1_000_003L * (i + 1) % 1_000_000_000L;
        boarding[230] = boarding[57];                   // someone climbs on twice
        rounds = 0;
        assert firstRepeatByWalking(boarding) == 230 && rounds == 26_335 + 58;
        rounds = 0;
        assert firstRepeat(boarding) == 230 && rounds < 300;
        assert nineBox(4_821) == 5 && nineBox(18) == 8;
        assert hashOf("ab", 1_000) == (97 * 31 + 98) % 1_000 && hashOf(-7, 17) == 10;
        Entry[] t = newTable(17);
        put(t, 734_912_005L, 1);
        put(t, 734_912_005L + 17, 2);                   // same box, a second entry in its list
        assert get(t, 734_912_005L, -1) == 1 && get(t, 734_912_022L, -1) == 2 && get(t, 5, -1) == -1;
        remove(t, 734_912_005L);
        assert get(t, 734_912_005L, -1) == -1 && get(t, 734_912_022L, -1) == 2;
        int[] pair = twoSum(new int[]{2, 7, 11, 15}, 9);
        assert pair[0] == 0 && pair[1] == 1;
        int[] pair2 = twoSum(new int[]{3, 2, 4}, 6);
        assert pair2[0] == 1 && pair2[1] == 2;
        assert followsPattern("abba", "dog cat cat dog") && !followsPattern("abba", "dog cat cat fish") && !followsPattern("aaaa", "dog cat cat dog");
        assert destination(new String[][]{{"London", "New York"}, {"New York", "Lima"}, {"Lima", "Sao Paulo"}}).equals("Sao Paulo");
        LinkedNode.Node chain = LinkedNode.chainOf(new String[]{"1", "2", "6", "3", "4", "5", "6"});
        assert LinkedNode.spelled(withoutName(chain, "6")).equals("1 2 3 4 5");
        LinkedNode.Node sorted = LinkedNode.chainOf(new String[]{"1", "1", "2", "3", "3"});
        assert LinkedNode.spelled(withoutRepeats(sorted)).equals("1 2 3");
        int[] parts = partSizes(LinkedNode.chainOf(new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"}), 3);
        assert parts[0] == 4 && parts[1] == 3 && parts[2] == 3;
        assert nameAt(LinkedNode.chainOf(new String[]{"a", "b", "c"}), 2).equals("c");
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 100_000;
        long[] boarding = new long[n + 1];
        for (int i = 0; i < n; i++) boarding[i] = 1_000_003L * (i + 1) % 1_000_000_000L;
        boarding[n] = boarding[n / 2];
        rounds = 0;
        firstRepeatByWalking(boarding);
        long slow = rounds;
        rounds = 0;
        firstRepeat(boarding);
        System.out.println(n + " boarders and one repeat: " + slow + " comparisons walking one list, " + rounds + " with a table");
        for (int boxes : new int[]{17, 461}) {
            Entry[] t = newTable(boxes);
            for (int i = 0; i < 230; i++) put(t, 1_000_003L * (i + 1) % 1_000_000_000L, i);
            int longest = 0;
            for (Entry head : t) { int len = 0; for (Entry e = head; e != null; e = e.next) len++; longest = Math.max(longest, len); }
            System.out.println("230 members in " + boxes + " boxes: the longest list holds " + longest);
        }
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: walk one list for every boarder | new | `StopLinkedList.firstRepeatByWalking` |
| The nine check is a hash into nine boxes | modular-arithmetic | `ModularArithmetic.addDigits` |
| Nine boxes from the digital root | new | `StopLinkedList.nineBox` |
| Characters as digits, the remainder kept small | new | `StopLinkedList.hashOf` |
| Walk the short list in the key's box | new | `StopLinkedList.find` |
| Store or replace an entry | new | `StopLinkedList.put` |
| Look up a value | new | `StopLinkedList.get` |
| Remove an entry by skipping it | new | `StopLinkedList.remove` |
| The boarding check with a table | new | `StopLinkedList.firstRepeat` |
| Ask for the partner before storing the item | new | `StopLinkedList.twoSum` |
| A set of words in chains of nodes | new | `StopLinkedList.addWord` |
| Number each different word | new | `StopLinkedList.numberOf` |
| Same shape of letters and of words | direct-address-table | `DirectAddressTable.sameShape` |
| Word pattern | new | `StopLinkedList.followsPattern` |
| The town nobody leaves from | new | `StopLinkedList.destination` |
| Skip every node with a given name | linked-node | `LinkedNode.removeAfter` |
| Take out a name everywhere | new | `StopLinkedList.withoutName` |
| Skip repeats in a sorted chain | new | `StopLinkedList.withoutRepeats` |
| Cut a chain into parts as equal as possible | new | `StopLinkedList.partSizes` |
| Walk k links to position k | linked-node | `LinkedNode.nodeAt` |
| The name at a position | new | `StopLinkedList.nameAt` |

## What it costs

With about as many boxes as keys, a lookup or an insert walks a list of about one entry, so checking 100,000 boarders followed 294,998 links against 5,000,000,001 comparisons for the single list. The table holds one entry per key plus a row of boxes. The guarantee is on average, not always: if many keys share a remainder, their box's list grows, which is why the number of boxes should not share a factor with a pattern in the keys. Walking to position k in a linked list still costs k steps.

## Where it came from

Hashing with chains of entries in each box was described in an internal IBM memorandum by Hans Peter Luhn in January 1953 [label: documented] [src: Wikipedia, Hash table].

Finding a pair with a given sum by asking a table for the partner is a common interview exercise with no known first author [label: folklore].

## Unlocked

- LC 1 Two Sum · anchor
- LC 83 Remove Duplicates from Sorted List · anchor
- LC 203 Remove Linked List Elements · anchor
- LC 217 Contains Duplicate · anchor
- LC 290 Word Pattern · anchor
- LC 535 Encode and Decode TinyURL · anchor
- LC 609 Find Duplicate File in System · anchor
- LC 706 Design HashMap · anchor
- LC 707 Design Linked List · anchor
- LC 725 Split Linked List in Parts · anchor
- LC 804 Unique Morse Code Words · anchor
- LC 929 Unique Email Addresses · anchor
- LC 966 Vowel Spellchecker · anchor
- LC 1396 Design Underground System · anchor
- LC 1436 Destination City · anchor
- LC 1487 Making File Names Unique · anchor
- LC 1496 Path Crossing · anchor
- LC 1640 Check Array Formation Through Concatenation · anchor
- LC 1669 Merge In Between Linked Lists · anchor
- LC 1805 Number of Different Integers in a String · anchor
- LC 1807 Evaluate the Bracket Pairs of a String · anchor
- LC 2058 Find the Minimum and Maximum Number of Nodes Between Critical Points · anchor
- LC 2154 Keep Multiplying Found Values by Two · anchor
- LC 2295 Replace Elements in an Array · anchor
- LC 288 Unique Word Abbreviation · anchor

## The hook

The treasurer has the takings from the club's café for the whole year, one number per day, with losses on rainy days written as negatives. She wants the run of consecutive days with the best total, to know when to open longer next year. Every stretch has a start and an end, so there are about 66,000 stretches in a year, and the stretch sums are not small enough to sort into boxes. Can one walk through the year, keeping a running total and a running best, find the best stretch?
