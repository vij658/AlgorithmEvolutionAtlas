---
stop: accounts-merge
title: Accounts merge
class: AccountsMerge
builds_on: union-find-with-path-compression linked-list
ideas: I-A0327 I-A0330
borrows: ArrayList, Arrays, HashMap, List, Map, TreeSet
status: draft
date: 2026-12-15
---

## The scene

The fair's volunteers signed up online, and many signed up more than once: from a phone, then a laptop, then again to fix a typo. Each sign-up is a first name and one to three email addresses. Two sign-ups that share any address belong to the same person, and so does any chain of them. The sheet has 30,000 sign-ups, from about 12,000 people, and first names are no help: there are only ten of them among everyone. The organisers want one entry per person, with that person's name and every address, in order.


## In hand

- **Union-find with path compression** (`UnionFindWithPathCompression`): numbered members in groups that merge with `union` and are named by `find`, each almost at once.
- **Linked list** (`StopLinkedList`): a table of short lists chosen by a remainder, the idea behind any address book that finds a key in a step or two.
- From the volunteers' circles, the habit of counting groups with `circles`.


## First try

Union-find needs pairs to join, and the sheet gives none: it gives addresses. So make the pairs. Compare every sign-up with every other, address by address, and join the two whenever any address matches. Union-find then sorts out the chains, so a sign-up that shares one address with a second, which shares another with a third, ends up with both.


## The wall

On a 3,000-sign-up practice sheet this made 14,906,647 address comparisons. On the real 30,000-sign-up sheet it made 1,505,860,152, ten times the sign-ups and a hundred times the work, for the same kind of answer: 15,224 entries. Almost every pair compared shares nothing. The pairs are not the problem, the hunt for them is, and it grows with the square of the sheet.


## The turn

Let each address find its own pair. Keep an address book that remembers, for each address, the first sign-up seen with it. Read the sheet once. For every address on a sign-up, look it up: if it is new, write this sign-up in the book; if it is already there, join this sign-up to the one in the book. Every sign-up sharing an address is then joined to the first one with it, and union-find links up the chains. Finally go through the book, put each address under its group's root, sort each group's addresses, and write the name in front.


## The tool

```java
public class AccountsMerge {
    public static long rounds;                           // addresses compared or looked up
    static long seed;
    static final String[] NAMES = {"Ana", "Ben", "Cal", "Dee", "Eli", "Fay", "Gus", "Hal", "Ivy", "Jo"};

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The volunteer sheet: people volunteers, each with two to four addresses, signing up signUps times.
    // Each sign-up is the person's first name followed by one to three of that person's addresses.
    // Many different people share a first name.
    public static String[][] sheet(int people, int signUps, long start) {
        seed = start;
        String[][] addr = new String[people][];
        for (int p = 0; p < people; p++) {
            addr[p] = new String[2 + next(3)];
            for (int k = 0; k < addr[p].length; k++) {
                StringBuilder s = new StringBuilder();
                for (int c = 0; c < 10; c++) s.append((char) ('a' + next(26)));
                addr[p][k] = s.append("@mail.example").toString();
            }
        }
        String[][] rows = new String[signUps][];
        for (int i = 0; i < signUps; i++) {
            int p = i < people ? i : next(people);         // everyone signs up at least once
            int used = 1 + next(Math.min(3, addr[p].length));
            rows[i] = new String[used + 1];
            rows[i][0] = NAMES[p % NAMES.length];
            for (int k = 1; k <= used; k++) rows[i][k] = addr[p][next(addr[p].length)];
        }
        return rows;
    }

    // The first try: compare every pair of sign-ups, address by address, and join the two when any address matches.
    public static int peopleByComparing(String[][] rows) {
        int[] parent = UnionFindWithPathCompression.newParents(rows.length);
        for (int i = 0; i < rows.length; i++)
            for (int j = i + 1; j < rows.length; j++) {
                boolean shared = false;
                for (int a = 1; a < rows[i].length && !shared; a++)
                    for (int b = 1; b < rows[j].length && !shared; b++) { rounds++; shared = rows[i][a].equals(rows[j][b]); }
                if (shared) UnionFindWithPathCompression.union(parent, i, j);
            }
        return UnionFindWithPathCompression.circles(parent);
    }

    // The tool: one pass with an address book that remembers the first sign-up seen with each address.
    // A later sign-up with that address is joined to it. Then each group's addresses are gathered,
    // sorted, and listed under the group's name.
    public static java.util.List<java.util.List<String>> merge(String[][] rows) {
        int[] parent = UnionFindWithPathCompression.newParents(rows.length);
        java.util.HashMap<String, Integer> firstSeen = new java.util.HashMap<>();
        for (int i = 0; i < rows.length; i++)
            for (int a = 1; a < rows[i].length; a++) {
                rounds++;
                Integer before = firstSeen.putIfAbsent(rows[i][a], i);
                if (before != null) UnionFindWithPathCompression.union(parent, before, i);
            }
        java.util.HashMap<Integer, java.util.TreeSet<String>> byGroup = new java.util.HashMap<>();
        for (java.util.Map.Entry<String, Integer> e : firstSeen.entrySet()) {
            int root = UnionFindWithPathCompression.find(parent, e.getValue());
            byGroup.computeIfAbsent(root, r -> new java.util.TreeSet<>()).add(e.getKey());
        }
        java.util.List<java.util.List<String>> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<Integer, java.util.TreeSet<String>> g : byGroup.entrySet()) {
            java.util.List<String> entry = new java.util.ArrayList<>();
            entry.add(rows[g.getKey()][0]);
            entry.addAll(g.getValue());
            out.add(entry);
        }
        return out;
    }

    // The same groups, for facts about letters such as a==b and b!=c: join the equal letters,
    // then no not-equal pair may sit in one group.
    public static boolean canAllHold(String[] facts) {
        int[] parent = UnionFindWithPathCompression.newParents(26);
        for (String f : facts) if (f.charAt(1) == '=') UnionFindWithPathCompression.union(parent, f.charAt(0) - 'a', f.charAt(3) - 'a');
        for (String f : facts)
            if (f.charAt(1) == '!' && UnionFindWithPathCompression.find(parent, f.charAt(0) - 'a') == UnionFindWithPathCompression.find(parent, f.charAt(3) - 'a')) return false;
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        String[][] rows = {
            {"Ana", "ana@x", "ana.work@x"}, {"Ana", "ana2@x"}, {"Ben", "ben@x"}, {"Ana", "ana.work@x", "ana.home@x"}};
        java.util.List<java.util.List<String>> m = merge(rows);
        assert m.size() == 3;
        boolean found = false;
        for (java.util.List<String> e : m)
            if (e.size() == 4) { found = true; assert e.equals(java.util.Arrays.asList("Ana", "ana.home@x", "ana.work@x", "ana@x")); }
        assert found;
        assert peopleByComparing(rows) == 3;
        String[][] s = sheet(300, 700, 3);
        assert merge(s).size() == peopleByComparing(s);
        assert canAllHold(new String[] {"a==b", "b==c", "a!=d"});
        assert !canAllHold(new String[] {"a==b", "b!=a"});
        assert !canAllHold(new String[] {"a==b", "b==c", "c!=a"});
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int[] size : new int[][] {{1200, 3000}, {12000, 30000}}) {
            String[][] rows = sheet(size[0], size[1], 2037);
            rounds = 0;
            int slow = peopleByComparing(rows);
            long slowLooks = rounds;
            rounds = 0;
            java.util.List<java.util.List<String>> m = merge(rows);
            System.out.println(size[1] + " sign-ups: comparing finds " + slow + " people (" + slowLooks + " comparisons), the book finds "
                + m.size() + " (" + rounds + " lookups)");
        }
        String[][] state = sheet(400_000, 1_000_000, 2038);
        rounds = 0;
        java.util.List<java.util.List<String>> m = merge(state);
        int most = 0;
        for (java.util.List<String> e : m) most = Math.max(most, e.size() - 1);
        System.out.println("1000000 sign-ups: " + m.size() + " people (" + rounds + " lookups), most addresses for one person " + most);
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| One group per sign-up to start | union-find-with-path-compression | `UnionFindWithPathCompression.newParents` |
| Join two sign-ups' groups | union-find-with-path-compression | `UnionFindWithPathCompression.union` |
| Name the group a sign-up is in | union-find-with-path-compression | `UnionFindWithPathCompression.find` |
| Count the groups | union-find-with-path-compression | `UnionFindWithPathCompression.circles` |
| The volunteer sheet | new | `AccountsMerge.sheet` |
| First try: compare every pair of sign-ups | new | `AccountsMerge.peopleByComparing` |
| One pass with an address book, then sorted groups | new | `AccountsMerge.merge` |
| Equal and not-equal facts about letters | new | `AccountsMerge.canAllHold` |


## What it costs

One lookup per address on the sheet, each a step or two in the book, plus a union-find join that is nearly free. Sorting each person's few addresses adds little. The practice sheet took 5,462 lookups against 14,906,647 comparisons, and the real sheet 54,881 against 1,505,860,152. A state sheet of a million sign-ups from 400,000 people took 1,832,703 lookups and gave 505,163 entries. There are more entries than people because a person whose sign-ups share no address cannot be recognised from the sheet alone.


## Where it came from

Grouping records that share an identifier, so that chains of shared keys become one entity, is known in data work as record linkage, and its use of union-find comes from the same equivalence algorithm of Bernard Galler and Michael Fischer [label: documented] [src: Bernard Galler and Michael Fischer, An improved equivalence algorithm, Communications of the ACM, 1964]. The address-book pass that turns shared keys into joins has no recorded first author [label: folklore].


## Unlocked

- LC 721 Accounts Merge · anchor
- LC 990 Satisfiability of Equality Equations · anchor


## The hook

The fair's set-up crew has a list of jobs and a list of rules, each saying one job must be done before another: the marquee pegs before the canvas, the canvas before the lights. Kahn's way of ordering them counts how many rules wait on each job. The crew leader wants a way that simply follows the rules forward from each job, the way the loop search followed the paths. Can a deep search put the jobs in a valid order?
