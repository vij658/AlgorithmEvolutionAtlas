---
stop: android-unlock-patterns
title: Android unlock patterns
class: AndroidUnlockPatterns
builds_on: backtracking direct-address-table
ideas: I-A0594
borrows:
status: draft
date: 2026-12-15
---

## The scene

The prize stall's lockers close with a keypad of nine keys, 1 to 9 in a 3 by 3 grid. A code is a path through 4 to 9 different keys, drawn without lifting a finger, and a straight move may not pass over a key that has not been pressed yet: from 1 to 3 is only allowed once 2 is in the code, and from 1 to 9 only once 5 is. A move like 1 to 6 passes over no key and is always allowed. The lock maker wants to print on the box how many codes there are, and how many of each length.


## In hand

- **Backtracking** (`Backtracking`): make a choice, test it at once, carry on from it, and when it cannot work take it back and try the next.
- **Direct-address table** (`DirectAddressTable`): when the keys are small numbers, let the key be the box number, so a lookup is one step.
- Through them, **recursion** (`Recursion`) and the **grid of boxes** (`GridOfBoxes`).


## First try

Write down every order of 4 to 9 different keys, then check each one: walk along it and refuse it if some move passes over a key not yet in the path. To know which key a move passes over, keep a table with a box for each pair of keys, 1 and 3 giving 2, 4 and 6 giving 5, and 0 where no key lies between. The count comes out at 389,112 codes.


## The wall

Listing first and checking after wrote down every order: 985,824 paths, each read again from its start. A path that broke the rule at its second move was still grown to full length in every way before anyone looked. Backtracking fixes that, testing each move as it is made, and took 389,497 steps. But it still walks from each of the nine keys in turn, though the pad looks the same from any corner.


## The turn

Turn the pad a quarter and every corner becomes another corner, every edge key another edge key, and the rules about which keys lie between stay the same. So the number of codes that start at key 1 is the number that start at 3, 7 or 9, and likewise for 2, 4, 6 and 8. Count from one corner, one edge key and the centre with backtracking, and the total is four times the first, plus four times the second, plus the third.


## The tool

```java
public class AndroidUnlockPatterns {
    public static long tries;                          // keys tried or paths checked, to count the work

    // The keypad:  1 2 3 / 4 5 6 / 7 8 9.  between[a][b] is the key a straight move from a to b passes over,
    // or 0 if it passes over none. A table with one box per pair of keys, read in one step.
    public static int[][] between() {
        int[][] mid = new int[10][10];
        for (int a = 1; a <= 9; a++) {
            for (int b = 1; b <= 9; b++) {
                int ra = (a - 1) / 3, ca = (a - 1) % 3, rb = (b - 1) / 3, cb = (b - 1) % 3;
                if ((ra + rb) % 2 == 0 && (ca + cb) % 2 == 0 && a != b) {
                    int m = (ra + rb) / 2 * 3 + (ca + cb) / 2 + 1;
                    if (m != a && m != b) mid[a][b] = m;
                }
            }
        }
        return mid;
    }

    // First try: write down every order of 4 to 9 different keys, then check each one against the rule.
    public static long byListingAll(int fewest, int most) {
        int[][] mid = between();
        int[] path = new int[9];
        boolean[] used = new boolean[10];
        long[] count = new long[1];
        listAll(path, 0, used, fewest, most, mid, count);
        return count[0];
    }

    static void listAll(int[] path, int len, boolean[] used, int fewest, int most, int[][] mid, long[] count) {
        if (len >= fewest && allowed(path, len, mid)) count[0]++;
        if (len == most) return;
        for (int k = 1; k <= 9; k++) {
            if (used[k]) continue;
            used[k] = true;
            path[len] = k;
            listAll(path, len + 1, used, fewest, most, mid, count);
            used[k] = false;
        }
    }

    static boolean allowed(int[] path, int len, int[][] mid) {
        tries++;
        boolean[] seen = new boolean[10];
        for (int i = 0; i < len; i++) {
            if (i > 0) { int m = mid[path[i - 1]][path[i]]; if (m != 0 && !seen[m]) return false; }
            seen[path[i]] = true;
        }
        return true;
    }

    // Backtracking: test the rule at every step, so a path that breaks it is never grown further.
    public static long fromKey(int key, int length, int fewest, int most, boolean[] used, int[][] mid) {
        tries++;
        long count = length >= fewest ? 1 : 0;
        if (length == most) return count;
        used[key] = true;
        for (int k = 1; k <= 9; k++) {
            if (used[k]) continue;
            int m = mid[key][k];
            if (m != 0 && !used[m]) continue;
            count += fromKey(k, length + 1, fewest, most, used, mid);
        }
        used[key] = false;
        return count;
    }

    public static long byBacktracking(int fewest, int most) {
        int[][] mid = between();
        long total = 0;
        for (int k = 1; k <= 9; k++) total += fromKey(k, 1, fewest, most, new boolean[10], mid);
        return total;
    }

    // The turn: the four corners look alike, and so do the four edge keys. Count from one corner,
    // one edge key and the centre, and multiply.
    public static long codes(int fewest, int most) {
        int[][] mid = between();
        return 4 * fromKey(1, 1, fewest, most, new boolean[10], mid)
            + 4 * fromKey(2, 1, fewest, most, new boolean[10], mid)
            + fromKey(5, 1, fewest, most, new boolean[10], mid);
    }

    // How many codes of each length, so the lock maker can see where the codes lie.
    public static long[] codesByLength() {
        long[] by = new long[10];
        for (int len = 1; len <= 9; len++) by[len] = codes(len, len);
        return by;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] mid = between();
        assert mid[1][3] == 2 && mid[3][1] == 2 && mid[1][9] == 5 && mid[4][6] == 5 && mid[2][8] == 5 && mid[7][9] == 8;
        assert mid[1][6] == 0 && mid[1][2] == 0 && mid[1][8] == 0;
        assert codes(1, 1) == 9 && codes(1, 2) == 65;
        assert codes(4, 9) == 389_112;
        for (int f = 1; f <= 5; f++) for (int m = f; m <= 6; m++) {
            assert codes(f, m) == byBacktracking(f, m);
            assert byBacktracking(f, m) == byListingAll(f, m);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        tries = 0;
        long a = byListingAll(4, 9);
        System.out.println("codes of 4 to 9 keys, listing every order: " + a + " after checking " + tries + " paths");
        tries = 0;
        long b = byBacktracking(4, 9);
        System.out.println("backtracking: " + b + " after " + tries + " steps");
        tries = 0;
        long c = codes(4, 9);
        System.out.println("three starting keys and symmetry: " + c + " after " + tries + " steps");
        long[] by = codesByLength();
        StringBuilder s = new StringBuilder();
        for (int len = 4; len <= 9; len++) s.append(len).append(" keys ").append(by[len]).append(len < 9 ? ", " : "");
        System.out.println(s);
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The key between two keys, as a table | new | `AndroidUnlockPatterns.between` |
| First try: list every order, then check | new | `AndroidUnlockPatterns.byListingAll` |
| Backtracking from one key | new | `AndroidUnlockPatterns.fromKey` |
| Backtracking from every key | new | `AndroidUnlockPatterns.byBacktracking` |
| Three starting keys and the pad's symmetry | new | `AndroidUnlockPatterns.codes` |
| Codes of each length | new | `AndroidUnlockPatterns.codesByLength` |


## What it costs

Three walks instead of nine: 145,597 steps against 389,497 for backtracking from every key and 985,824 paths for listing all orders, with the same 389,112 codes. By length there are 1,624 codes of 4 keys, 7,152 of 5, 26,016 of 6, 72,912 of 7, and 140,704 each of 8 and 9 keys. The last two match because an allowed path of 8 keys can always take the one key left. The table of middle keys has 100 boxes and is read in one step.


## Where it came from

Counting the allowed patterns of this kind of 3 by 3 lock is a well-known puzzle, and the total of 389,112 for 4 to 9 keys has been worked out and shared many times with no first source recorded [label: folklore].

Using the symmetries of a board to count positions once for each kind is an old habit of puzzle solvers [label: unknown].


## Unlocked

- LC 351 Android Unlock Patterns · anchor


## The hook

The raffle next to the lockers prints ticket numbers from 1 up to a quadrillion, 10^15, and pays a bonus on every ticket whose digits are all different, like 9,012,345. The organiser wants to know how many bonus tickets there are. Listing a quadrillion numbers is out of the question, and so is backtracking through them. But a ticket's number is just a row of digits chosen from the left. What, about the digits chosen so far, does the rest of the number actually need to know?
