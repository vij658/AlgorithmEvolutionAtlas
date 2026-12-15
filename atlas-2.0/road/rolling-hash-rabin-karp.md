---
stop: rolling-hash-rabin-karp
title: Rolling hash (Rabin-Karp)
class: RollingHashRabinKarp
builds_on: linked-list fixed-size-sliding-window modular-arithmetic
ideas: I-A0661
borrows:
status: draft
date: 2026-12-15
---

## The scene

The web team has exported every donor message the charity ever received, letters only, spaces and punctuation stripped: 2,000,000 letters in one long row. They suspect some messages were pasted from templates that went round on social media, and they want every stretch of 20 letters that appears more than once, so they can find the templates and thank those donors differently. Comparing stretches letter by letter, every pair of them, sounded fine until someone worked out how many pairs two million windows make.


## In hand

From Linked list we have a table with a short list in each box, and a text hash that reads the letters as the digits of one big number, keeping only the remainder after every step. From Modular arithmetic we know that sums and products can be cut down to remainders at any point without changing the final remainder. From Fixed-size sliding window we have the trick of updating a window's total in one step: add what comes in, take out what drops out.


## First try

Compare every window of 20 letters with every earlier one, letter by letter, stopping at the first letter that differs. Most pairs differ at the first or second letter, so each comparison is short.


## The wall

On just the first 20,000 letters, that reads 207,595,630 letters and finds no repeat at all. The whole archive has 100 times as many windows, so about 10,000 times as many pairs: two trillion letters. Hashing each window into the table instead is far better, but each window still costs 20 letters to hash, 40 million for one remainder.


## The turn

A window's number is its letters read as digits in base 131: the first letter times 131 to the 19th power, the next times 131 to the 18th, down to the last letter. When the window slides one place, the leaving letter's share is exactly that letter times 131 to the 19th. Take it out, multiply what is left by 131 so every letter moves up one place, and add the new letter. As with the sliding window's running total, that is one step per window, and as Modular arithmetic allows, every step can keep only the remainder by 1,000,000,007.

Equal stretches always get equal numbers, so put each number in the table from Linked list and look it up as the window arrives. A match on the number is only a suspicion: two different stretches can share a remainder. So compare the letters only when the numbers agree. With one remainder, 1,986 windows matched a different earlier stretch. Using two independent remainders as one key, none did.

The archive holds 335 stretches of 20 letters that appear more than once, at 1,055 windows after their first. Rolling and checking took 4,021,100 steps; hashing every window from scratch with both remainders took 80,020,340 for the same answer. Rabin and Karp's search for one template rolls only until the numbers agree and the letters confirm: found at letter 319,712 after 319,856 steps. And because a stretch that repeats contains shorter ones that repeat, halving the length range finds the longest repeated stretch, 59 letters, in a handful of passes.


## The tool

```java
public class RollingHashRabinKarp {
    public static long rounds;                            // letters read or compared, and table looks
    public static final long BASE = 131;
    public static final long MOD = 1_000_000_007L;        // the first remainder
    public static final long MOD2 = 998_244_353L;         // a second, independent one

    // The donor archive: letters from a fixed recipe, with some template messages pasted in again and again.
    public static char[] archive(int length, long seed) {
        char[] t = new char[length];
        long x = seed;
        for (int i = 0; i < length; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            t[i] = (char) ('a' + (int) ((x >>> 33) % 26));
        }
        for (int k = 0; k < 15; k++) {                    // template k: its own letters, pasted 2 to 6 times
            int len = 24 + (k * 7) % 37;
            char[] tpl = template(k, len, seed);
            for (int c = 0; c < 2 + k % 5; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                int at = (int) ((x >>> 33) % (length - len));
                for (int j = 0; j < len; j++) t[at + j] = tpl[j];
            }
        }
        return t;
    }

    public static char[] template(int k, int len, long seed) {
        char[] tpl = new char[len];
        long y = seed * 31 + k + 1;
        for (int j = 0; j < len; j++) {
            y = y * 6364136223846793005L + 1442695040888963407L;
            tpl[j] = (char) ('a' + (int) ((y >>> 33) % 26));
        }
        return tpl;
    }

    // The first try: compare every pair of windows, letter by letter, until they differ.
    // Counts the windows that equal an earlier one.
    public static int repeatsByComparing(char[] t, int len, int upto) {
        int found = 0;
        for (int b = 1; b + len <= upto; b++)
            for (int a = 0; a < b; a++)
                if (sameLetters(t, a, b, len)) { found++; break; }
        return found;
    }

    public static boolean sameLetters(char[] t, int a, int b, int len) {
        for (int j = 0; j < len; j++) {
            rounds++;
            if (t[a + j] != t[b + j]) return false;
        }
        return true;
    }

    // Linked list's text hash, read as a big number in base BASE, kept as a remainder: len steps per window.
    public static long hashFromScratch(char[] t, int from, int len, long mod) {
        long h = 0;
        for (int j = 0; j < len; j++) {
            rounds++;
            h = (h * BASE + t[from + j]) % mod;
        }
        return h;
    }

    // The leaving letter's share: BASE to the power len - 1, as a remainder.
    public static long shareOfLeaving(int len, long mod) {
        long p = 1;
        for (int j = 1; j < len; j++) p = p * BASE % mod;
        return p;
    }

    // The window's number for every start, sliding one place at a time:
    // take out the leaving letter's share, move every letter up one place, add the new letter.
    public static long[] rolled(char[] t, int len, long mod) {
        long[] h = new long[t.length - len + 1];
        long share = shareOfLeaving(len, mod);
        h[0] = hashFromScratch(t, 0, len, mod);
        for (int i = 1; i < h.length; i++) {
            rounds++;
            long without = (h[i - 1] - t[i - 1] * share % mod + mod) % mod;
            h[i] = (without * BASE + t[i + len - 1]) % mod;
        }
        return h;
    }

    // Both remainders as one key for the table from Linked list.
    public static long key(long h1, long h2) {
        return h1 * MOD2 + h2;
    }

    // Repeated windows, every window hashed from scratch. Returns {stretches seen twice or more, windows repeating an earlier one}.
    public static int[] repeatsByRehashing(char[] t, int len) {
        int n = t.length - len + 1;
        StopLinkedList.Entry[] seen = StopLinkedList.newTable(2 * n + 1);
        int stretches = 0, windows = 0;
        for (int i = 0; i < n; i++) {
            long k = key(hashFromScratch(t, i, len, MOD), hashFromScratch(t, i, len, MOD2));
            int first = StopLinkedList.get(seen, k, Integer.MIN_VALUE);
            if (first == Integer.MIN_VALUE) { StopLinkedList.put(seen, k, i); continue; }
            int at = first < 0 ? -first - 1 : first;
            if (!sameLetters(t, at, i, len)) continue;
            windows++;
            if (first >= 0) { stretches++; StopLinkedList.put(seen, k, -first - 1); }   // mark the stretch as counted
        }
        return new int[] {stretches, windows};
    }

    // The same answer with rolled numbers: one step per window, then one look in the table, then the letters checked.
    // Returns {stretches, windows, false alarms}.
    public static int[] repeats(char[] t, int len) {
        long[] h1 = rolled(t, len, MOD), h2 = rolled(t, len, MOD2);
        StopLinkedList.Entry[] seen = StopLinkedList.newTable(2 * h1.length + 1);
        int stretches = 0, windows = 0, alarms = 0;
        for (int i = 0; i < h1.length; i++) {
            long k = key(h1[i], h2[i]);
            int first = StopLinkedList.get(seen, k, Integer.MIN_VALUE);
            if (first == Integer.MIN_VALUE) { StopLinkedList.put(seen, k, i); continue; }
            int at = first < 0 ? -first - 1 : first;
            if (!sameLetters(t, at, i, len)) { alarms++; continue; }
            windows++;
            if (first >= 0) { stretches++; StopLinkedList.put(seen, k, -first - 1); }
        }
        return new int[] {stretches, windows, alarms};
    }

    // With one remainder only: windows whose number matches an earlier, different stretch.
    public static int falseAlarmsOneNumber(char[] t, int len) {
        long[] h = rolled(t, len, MOD);
        StopLinkedList.Entry[] seen = StopLinkedList.newTable(2 * h.length + 1);
        int alarms = 0;
        for (int i = 0; i < h.length; i++) {
            int first = StopLinkedList.get(seen, h[i], -1);
            if (first < 0) StopLinkedList.put(seen, h[i], i);
            else if (!sameLetters(t, first, i, len)) alarms++;
        }
        return alarms;
    }

    // Rabin and Karp's search for one pattern: roll along the text, comparing letters only where the numbers agree.
    public static int find(char[] t, char[] p) {
        int len = p.length;
        long want = hashFromScratch(p, 0, len, MOD);
        long share = shareOfLeaving(len, MOD);
        long h = hashFromScratch(t, 0, len, MOD);
        for (int i = 0; ; i++) {
            if (h == want) {
                boolean same = true;
                for (int j = 0; j < len && same; j++) { rounds++; same = t[i + j] == p[j]; }
                if (same) return i;
            }
            if (i + len >= t.length) return -1;
            rounds++;
            h = ((h - t[i] * share % MOD + MOD) % MOD * BASE + t[i + len]) % MOD;
        }
    }

    // The longest stretch that appears twice: if some length repeats, every shorter one does too, so halve the range.
    public static int longestRepeat(char[] t) {
        int lo = 0, hi = t.length - 1;                    // a stretch of length lo repeats; none longer than hi can
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (repeats(t, mid)[0] > 0) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        char[] t = archive(2_000_000, 131_2026L);

        rounds = 0;
        int sampleRepeats = repeatsByComparing(t, 20, 20_000);
        long comparing = rounds;

        rounds = 0;
        int[] slow = repeatsByRehashing(t, 20);
        long rehashing = rounds;

        rounds = 0;
        int[] fast = repeats(t, 20);
        long rolling = rounds;

        int alarms = falseAlarmsOneNumber(t, 20);

        char[] tpl = template(14, 24 + (14 * 7) % 37, 131_2026L);
        rounds = 0;
        int at = find(t, tpl);
        long findRounds = rounds;

        int longest = longestRepeat(t);
        int bananaLongest = longestRepeat("banana".toCharArray());
        int[] banana = repeats("banana".toCharArray(), 2);

        assert sampleRepeats == 0 && comparing == 207_595_630L;             // 20,000 letters, no repeat, 207 million letters read
        assert slow[0] == 335 && slow[1] == 1_055 && rehashing == 80_020_340L;
        assert fast[0] == 335 && fast[1] == 1_055 && fast[2] == 0 && rolling == 4_021_100L;
        assert alarms == 1_986;                                              // one remainder: about n * n / 2 / MOD
        assert at == 319_712 && findRounds == 319_856;
        assert longest == 59 && bananaLongest == 3 && banana[0] == 2 && banana[1] == 2;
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
| The archive and its templates | new | `RollingHashRabinKarp.archive`, `RollingHashRabinKarp.template` |
| The first try: compare every pair of windows | new | `RollingHashRabinKarp.repeatsByComparing` |
| Compare two windows letter by letter | new | `RollingHashRabinKarp.sameLetters` |
| A window's number from scratch | new | `RollingHashRabinKarp.hashFromScratch` |
| Every window hashed from scratch | new | `RollingHashRabinKarp.repeatsByRehashing` |
| The leaving letter's share | new | `RollingHashRabinKarp.shareOfLeaving` |
| Slide the number one place | new | `RollingHashRabinKarp.rolled` |
| Two remainders as one key | new | `RollingHashRabinKarp.key` |
| The table of numbers seen | linked-list | `StopLinkedList.newTable`, `StopLinkedList.get`, `StopLinkedList.put` |
| Repeated windows, rolled and checked | new | `RollingHashRabinKarp.repeats` |
| False alarms with one remainder | new | `RollingHashRabinKarp.falseAlarmsOneNumber` |
| Search for one pattern | new | `RollingHashRabinKarp.find` |
| The longest repeated stretch | new | `RollingHashRabinKarp.longestRepeat` |


## What it costs

Rolling costs one step per window after the first, plus one table look each and a letter check on every match, so the text's length plus the letters of the true repeats. A bad remainder could make the checks cost the window length every time, which is why the remainder is a large prime and a second one is cheap insurance. The table takes room for every window.


## Where it came from

Karp and Rabin published the search that compares letters only where a rolling fingerprint agrees, choosing the remainder at random so that no text can make it fail often. [label: documented] [src: R. M. Karp and M. O. Rabin, Efficient randomized pattern-matching algorithms, IBM Journal of Research and Development 31(2), 1987, pages 249 to 260]

Using two independent remainders together as one key to make false alarms vanishingly rare is common practice in programming contests. [label: folklore]


## Unlocked

- LC 2156 Find Substring With Given Hash Value · anchor
- LC 1316 Distinct Echo Substrings · structure
- LC 1554 Strings Differ by One Character · structure
- LC 1147 Longest Chunked Palindrome Decomposition · combo
- LC 3735 Lexicographically Smallest String After Reverse II · combo
- LC 1044 Longest Duplicate Substring · combo
- LC 1923 Longest Common Subpath · combo
- LC 1062 Longest Repeating Substring · combo
- LC 2168 Unique Substrings With Equal Digit Frequency · combo
- LC 3934 Smallest Unique Subarray · combo


## The hook

The gift aid desk keeps last year's donations as one sorted list of amounts. A trustee asks for the ten donations closest to £250, to see what a typical middle gift looked like. Scanning the whole list for each question works, but the list is sorted. How do we jump straight to where £250 would sit and then grow outward only as far as we need?
