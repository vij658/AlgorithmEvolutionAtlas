---
stop: lexicographic-numbers-with-trie
title: Lexicographic numbers with trie
class: LexicographicNumbersWithTrie
builds_on: preorder-traversal
ideas: I-A0739
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The phone exchange prints a directory of its extensions, numbered 1 to 1,000,000, in the order its old card files sort them: as text, so 1, 10, 100, 1000 come before 2. The new system will hold a billion extensions, and the planner already wants to know which number will stand at place 123,456,789 in that order, so the printed tabs for the new binders can be ordered in time. The tab order goes to the printer at the end of the week.


## In hand

From stop 130 (preorder traversal) the walk that writes each entry first, then everything under it from left to right, and the tree whose entries can be named and walked without ever storing the tree.


## First try

Write every extension number out as text, sort the texts the way the card files do, and read off the directory. To find one place, sort them all and count down to it.


## The wall

For a million extensions that is 1,912,048 comparisons of texts and a million texts held at once. For the billion, finding one entry means writing and sorting a billion texts, gigabytes of them, to read a single number, and most of the work sorts entries nobody asked about.


## The turn

Picture the numbers as a tree in which the children of x are 10x to 10x plus 9. Dictionary order is that tree read each entry first, so walk it without building it: go down to 10x when it exists, otherwise step to the next number, climbing while x ends in 9. For one place, count how many numbers start with x, level by level, and step past whole branches. The billion directory gives 211,111,102 after 89 counting steps.


## The tool

```java
import java.util.Arrays;

public class LexicographicNumbersWithTrie {
    public static long steps;                            // comparisons or numbers stepped through

    // The first try: write every number as text and sort the texts.
    public static int[] orderBySorting(int n) {
        String[] texts = new String[n];
        for (int i = 0; i < n; i++) texts[i] = Integer.toString(i + 1);
        Arrays.sort(texts, (a, b) -> { steps++; return a.compareTo(b); });
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = Integer.parseInt(texts[i]);
        return out;
    }

    // The turn: the numbers form a tree in which the children of x are 10x to 10x + 9, and dictionary order
    // is that tree read person first. Walk it without building it: go down to 10x if it exists, otherwise
    // step to the next brother, climbing first while x ends in 9 or the brother is past n.
    public static int[] order(int n) {
        int[] out = new int[n];
        long x = 1;
        for (int i = 0; i < n; i++) {
            out[i] = (int) x;
            steps++;
            if (x * 10 <= n) x *= 10;
            else {
                while (x % 10 == 9 || x + 1 > n) x /= 10;
                x++;
            }
        }
        return out;
    }

    // How many numbers from 1 to n start with the prefix p: count level by level, from p to p + 1.
    public static long under(long p, long n) {
        long count = 0, first = p, next = p + 1;
        while (first <= n) {
            count += Math.min(n + 1, next) - first;
            first *= 10; next *= 10;
            steps++;
        }
        return count;
    }

    // The k-th number in dictionary order without listing the ones before it: if the whole subtree of x
    // comes before the k-th, step past it to x + 1; otherwise go down into it.
    public static int kth(int n, int k) {
        long x = 1;
        k--;
        while (k > 0) {
            long size = under(x, n);
            if (size <= k) { k -= size; x++; }
            else { k--; x *= 10; }
        }
        return (int) x;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 386: n = 13 gives 1 10 11 12 13 2 3 4 5 6 7 8 9; n = 2 gives 1 2.
        assert Arrays.equals(order(13), new int[] {1, 10, 11, 12, 13, 2, 3, 4, 5, 6, 7, 8, 9});
        assert Arrays.equals(order(2), new int[] {1, 2});
        // LC 440: n = 13, k = 2 gives 10; n = 1, k = 1 gives 1.
        assert kth(13, 2) == 10 && kth(1, 1) == 1;
        for (int n = 1; n <= 300; n++) {
            int[] o = order(n);
            assert Arrays.equals(o, orderBySorting(n));
            for (int k = 1; k <= n; k++) assert kth(n, k) == o[k - 1];
        }
        int n = 1_000_000;
        steps = 0; int[] slow = orderBySorting(n); long compares = steps;
        steps = 0; int[] fast = order(n); long walked = steps;
        assert Arrays.equals(slow, fast);
        steps = 0; int far = kth(1_000_000_000, 123_456_789); long counted = steps;
        assert compares == 1_912_048 && walked == 1_000_000 && far == 211_111_102 && counted == 89;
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
| First try: sort the texts | new | `LexicographicNumbersWithTrie.orderBySorting` |
| Walk the tree without building it | new | `LexicographicNumbersWithTrie.order` |
| How many numbers start with x | new | `LexicographicNumbersWithTrie.under` |
| One place, stepping past branches | new | `LexicographicNumbersWithTrie.kth` |


## What it costs

One step per number for the whole directory, and for a single place a count per level for each digit chosen, with only a few numbers kept.


## Where it came from

Walking the decimal tree of numbers in preorder is a known programming exercise with no single first source [label: folklore].


## Unlocked

- LC 386 Lexicographical Numbers · anchor
- LC 440 K-th Smallest in Lexicographical Order · constraint


## The hook

The handbook's contents are a list of headings where any heading may hang a list of subheadings, and those their own. The typesetter needs one flat list in reading order, with links both ways. Finding the first heading with something under it and splicing that in, again and again from the top, reads the start of the list over and over. Is one pass enough?
