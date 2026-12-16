---
stop: sum-root-to-leaf-numbers
title: Sum root-to-leaf numbers
class: SumRootToLeafNumbers
builds_on: path-sum
ideas: I-A0228
borrows:
status: draft
date: 2026-12-16
---

## The scene

The lock-maker files key codes in a tree. The first digit of every code is cut at the top, and each step down a branch adds one more digit, so codes that begin alike share the start of their branch. Every branch ends in a finished code of up to sixteen digits, and the tree has 571 places on its branches. For the yearly audit the insurer wants the sum of all the finished codes, as a check that no code was added or lost since last year. The audit is due at the end of the month.


## In hand

From stop 180 (path sum) the walk down a tree that carries a value from the gate to each place, takes off each place's points on the way, and decides at the end of each trail without adding the trail up again.


## First try

Keep the digits of the branch so far, and at the end of each branch write its code out in full, from the first digit to the last, multiplying by ten and adding each digit, then add the code to the total.


## The wall

Every finished code writes out its leading digits again, though the branches above already saw them. On this tree that is 3,322 digits worked in for 571 places, and the longer the codes, the more times each top digit is worked in again, once for every code below it.


## The turn

Carry the code so far down the branch, as path sum carried what was left. At each place, the code so far becomes ten times itself plus this place's digit. At the end of a branch the carried value is already the finished code, so add it to the total and go back up. Every place is worked in once: 571 steps for the whole audit. With two in place of ten, the same walk adds up codes written in binary.


## The tool

```java
public class SumRootToLeafNumbers {
    public static long steps;                            // digits worked into a code, so we can count the work

    // The lock-maker's tree: a digit at each place; a branch splits in two often, runs on alone sometimes,
    // ends now and then, and always ends after the given number of digits.
    public static SameTree.Node keyTree(int digits, long seed) {
        long[] x = {seed};
        return grow(1, digits, x);
    }

    private static long next(long[] x) { return x[0] = x[0] * 6364136223846793005L + 1442695040888963407L; }

    private static SameTree.Node grow(int depth, int digits, long[] x) {
        SameTree.Node s = new SameTree.Node((int) ((next(x) >>> 33) % 10));
        if (depth == digits) return s;
        int fork = (int) ((next(x) >>> 33) % 10);        // 0 ends here, 1 to 3 runs on alone, 4 to 9 splits
        if (fork == 0) return s;
        s.left = grow(depth + 1, digits, x);
        if (fork >= 4) s.right = grow(depth + 1, digits, x);
        return s;
    }

    // The first try: keep the digits of the branch so far, and at each finished code write it out in full from
    // its first digit and add it to the total.
    public static long sumByWriting(SameTree.Node s, int base, int[] code, int len) {
        if (s == null) return 0;
        code[len++] = s.key;
        if (s.left == null && s.right == null) {
            long value = 0;
            for (int i = 0; i < len; i++) { value = value * base + code[i]; steps++; }
            return value;
        }
        return sumByWriting(s.left, base, code, len) + sumByWriting(s.right, base, code, len);
    }

    // The turn: carry the code so far down the branch, times the base plus this digit, as path sum carried what
    // was left; at the end of a branch the carried value is the finished code.
    public static long sum(SameTree.Node s, int base, long above) {
        if (s == null) return 0;
        steps++;
        long value = above * base + s.key;
        if (s.left == null && s.right == null) return value;
        return sum(s.left, base, value) + sum(s.right, base, value);
    }

    public static long sumDecimal(SameTree.Node root) { return sum(root, 10, 0); }

    public static long sumBinary(SameTree.Node root) { return sum(root, 2, 0); }

    // ---- the checks (not part of the tool)
    private static SameTree.Node n(int k, SameTree.Node l, SameTree.Node r) { return new SameTree.Node(k, l, r); }
    private static SameTree.Node n(int k) { return new SameTree.Node(k); }

    public static void selfCheck() {
        // LC 129: [1,2,3] gives 12 + 13 = 25; [4,9,0,5,1] gives 495 + 491 + 40 = 1026.
        assert sumDecimal(n(1, n(2), n(3))) == 25;
        assert sumDecimal(n(4, n(9, n(5), n(1)), n(0))) == 1026;
        // LC 1022: [1,0,1,0,1,0,1] gives 100 + 101 + 110 + 111 in binary, which is 22.
        assert sumBinary(n(1, n(0, n(0), n(1)), n(1, n(0), n(1)))) == 22;
        assert sumBinary(n(0)) == 0 && sumDecimal(null) == 0;
        // On a single branch the codes are the same as path sum's walks: one walk, one finished code.
        assert sumByWriting(n(7, n(3), null), 10, new int[4], 0) == 73;
        for (long seed = 1; seed <= 40; seed++) {
            SameTree.Node t = keyTree(10, seed);
            assert sumDecimal(t) == sumByWriting(t, 10, new int[10], 0) && sumBinary(t) == sumByWriting(t, 2, new int[10], 0);
        }
        SameTree.Node big = keyTree(16, 2026L);
        int places = SameTree.size(big);
        steps = 0; long slow = sumByWriting(big, 10, new int[16], 0); long ss = steps;
        steps = 0; long fast = sumDecimal(big); long fs = steps;
        assert places == 571 && slow == fast && fast == 1_309_900_142_904_746_744L && ss == 3_322 && fs == 571;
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
| Build the key tree | new | `SumRootToLeafNumbers.keyTree` |
| First try: write each code out | new | `SumRootToLeafNumbers.sumByWriting` |
| Carry the code down | new | `SumRootToLeafNumbers.sum` |
| Codes in base ten | new | `SumRootToLeafNumbers.sumDecimal` |
| Codes in base two | new | `SumRootToLeafNumbers.sumBinary` |


## What it costs

One multiplication and one addition per place on the tree, so time in step with the number of places, and a call stack as deep as the longest code.


## Where it came from

Carrying a number down a path as base times value plus digit is Horner's rule applied along each branch of a tree [label: folklore].


## Unlocked

- LC 129 Sum Root to Leaf Numbers · anchor
- LC 1022 Sum of Root To Leaf Binary Numbers · constraint


## The hook

The allotment has 5,000 gardens joined by paths, and no garden sits on more than three paths. The committee wants each garden planted with one of four kinds of flower, so that no two gardens joined by a path grow the same kind. Trying every way to plant them would never finish. Is there a simple rule that always works?
