---
stop: dfs-topological-sort
title: DFS topological sort
class: DfsTopologicalSort
builds_on: kahn-s-algorithm stack
ideas: I-A0312 I-A0302
borrows: ArrayList, Arrays
status: draft
date: 2026-12-15
---

## The scene

The fair's set-up is split among 50 crews of 100 jobs each, 5,000 jobs in all, with 9,863 rules of the form *this job needs that one done first*. The rules never cross between crews. On the morning, the electrician arrives early and asks only one thing: in what order must the jobs be done so that job 2,537, the stage lights, can be switched on? Nobody wants the order of all 5,000 jobs, just the few that the lights need, each after everything it needs. Next year the plan has 50,000 jobs.


## In hand

- **Kahn's algorithm** (`KahnSAlgorithm`): for a whole plan of courses, the counts of rules still waiting and a queue of the ready ones give an order with `order`, checked by `respects`, with each job's lists built by `lists`.
- **Stack** (`StopStack`): a row touched at one end, which lets a search go deep and come back up without recursion.
- From the loop search, the search that marks each place as it reaches it.


## First try

Use what works: put the whole plan in order with Kahn's way, find which jobs the lights need by walking back along the rules from the lights, and keep only those jobs, in Kahn's order. Kahn's order keeps every rule, so the jobs kept are in a valid order too.


## The wall

The lights need 15 jobs, but Kahn's way has to count the waiting rules of every job in the plan and take every one of them through the queue before any answer comes out: 14,884 looks for the 5,000-job plan. The 50,000-job plan took 149,063 looks for a job that needs 10. Kahn's way can only start from the jobs that need nothing, and it has no idea which of those lead to the lights, so it orders the whole fair every time.


## The turn

Start from the job you care about and go deep along what it needs. Keep the search on a stack: look at the top job's next rule; if that job is new, push it and go deeper; when a job has no rules left to look at, it is finished, so pop it and write it down. A job is only finished after everything it needs is finished, so the list has every job after all it needs, and the target last. If the search meets a job it is still in the middle of, the rules go round in a loop. Following the other direction, from each job to the jobs that need it, the same list comes out backward and is read from the end.


## The tool

```java
public class DfsTopologicalSort {
    public static long looks;                            // jobs or rules looked at

    // The set-up plan: crews of jobsPerCrew jobs each, every crew's rules made like the ranger plan
    // and numbered after the crews before it. Pairs are [job, needs].
    public static int[][] setUp(int crews, int jobsPerCrew, long seed) {
        java.util.ArrayList<int[]> all = new java.util.ArrayList<>();
        for (int c = 0; c < crews; c++)
            for (int[] p : KahnSAlgorithm.plan(jobsPerCrew, seed + c))
                all.add(new int[] {p[0] + c * jobsPerCrew, p[1] + c * jobsPerCrew});
        return all.toArray(new int[0][]);
    }

    // The first try: put the whole plan in order with Kahn's way, then keep only the jobs the target needs.
    public static int[] neededByKahn(int n, int[][] pairs, int target) {
        long before = KahnSAlgorithm.looks;
        int[] order = KahnSAlgorithm.order(n, pairs);
        looks += KahnSAlgorithm.looks - before;
        boolean[] needed = reach(KahnSAlgorithm.lists(n, pairs, 0, 1), target);
        int count = 0;
        for (boolean b : needed) if (b) count++;
        int[] out = new int[count];
        int k = 0;
        for (int v : order) if (needed[v]) out[k++] = v;
        return out;
    }

    static boolean[] reach(int[][] needs, int target) {
        boolean[] seen = new boolean[needs.length];
        int[] stack = StopStack.newStack(needs.length);
        seen[target] = true;
        StopStack.push(stack, target);
        while (!StopStack.isEmpty(stack)) for (int p : needs[StopStack.pop(stack)]) { looks++; if (!seen[p]) { seen[p] = true; StopStack.push(stack, p); } }
        return seen;
    }

    // The tool: search deep from the target along what each job needs, and write a job down only when
    // everything it needs has been written, at the moment the search is finished with it. The list then
    // has every job after all it needs, and holds only the jobs the target needs, the target last.
    // Returns an empty list if the search meets a job it is still in the middle of: a loop of rules.
    public static int[] finishOrder(int[][] needs, int[] starts) {
        int n = needs.length;
        int[] state = new int[n], nextRule = new int[n], out = new int[n];
        int written = 0;
        int[] stack = StopStack.newStack(n);
        for (int s : starts) {
            if (state[s] != 0) continue;
            state[s] = 1;                                // 1: in the middle, 2: finished
            StopStack.push(stack, s);
            while (!StopStack.isEmpty(stack)) {
                int v = StopStack.peek(stack);
                if (nextRule[v] < needs[v].length) {
                    int p = needs[v][nextRule[v]++];
                    looks++;
                    if (state[p] == 1) return new int[0];
                    if (state[p] == 0) { state[p] = 1; StopStack.push(stack, p); }
                } else {
                    StopStack.pop(stack);
                    state[v] = 2;
                    out[written++] = v;
                }
            }
        }
        return java.util.Arrays.copyOf(out, written);
    }

    // The whole plan: start the deep search from every job in turn.
    public static int[] wholeOrder(int n, int[][] pairs) {
        int[] all = new int[n];
        for (int v = 0; v < n; v++) all[v] = v;
        return finishOrder(KahnSAlgorithm.lists(n, pairs, 0, 1), all);
    }

    // Is there only one order that keeps every rule? With Kahn's queue, two jobs ready at the same
    // moment could go either way round, so the order is the only one exactly when the queue never holds two.
    public static boolean onlyOneOrder(int n, int[][] pairs) {
        int[][] unlocks = KahnSAlgorithm.lists(n, pairs, 1, 0);
        int[] waiting = new int[n], queue = new int[n];
        for (int[] p : pairs) waiting[p[0]]++;
        int front = 0, back = 0;
        for (int v = 0; v < n; v++) if (waiting[v] == 0) queue[back++] = v;
        while (front < back) {
            if (back - front > 1) return false;
            int v = queue[front++];
            for (int u : unlocks[v]) { looks++; if (--waiting[u] == 0) queue[back++] = u; }
        }
        return back == n;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // pegs 0, canvas 1 needs 0, lights 2 needs 1, flags 3 needs 0, stage 4 needs 2 and 3
        int[][] pairs = {{1, 0}, {2, 1}, {3, 0}, {4, 2}, {4, 3}};
        int[] all = wholeOrder(5, pairs);
        assert KahnSAlgorithm.respects(5, pairs, all);
        int[] lights = finishOrder(KahnSAlgorithm.lists(5, pairs, 0, 1), new int[] {2});
        assert java.util.Arrays.equals(lights, new int[] {0, 1, 2});
        assert wholeOrder(3, new int[][] {{0, 1}, {1, 2}, {2, 0}}).length == 0;
        assert onlyOneOrder(3, new int[][] {{1, 0}, {2, 1}});
        assert !onlyOneOrder(5, pairs);
        int[][] big = setUp(20, 50, 4);
        assert KahnSAlgorithm.respects(1000, big, wholeOrder(1000, big));
        int[][] needs = KahnSAlgorithm.lists(1000, big, 0, 1);
        int[] mine = finishOrder(needs, new int[] {777});
        int[] kahn = neededByKahn(1000, big, 777);
        assert mine.length == kahn.length && mine[mine.length - 1] == 777;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int crews : new int[] {50, 500}) {
            int n = crews * 100;
            int[][] pairs = setUp(crews, 100, 2039);
            int target = n / 2 + 37;
            looks = 0;
            int[] byKahn = neededByKahn(n, pairs, target);
            long kahnLooks = looks;
            looks = 0;
            int[] mine = finishOrder(KahnSAlgorithm.lists(n, pairs, 0, 1), new int[] {target});
            System.out.println(n + " jobs, " + pairs.length + " rules: job " + target + " needs " + (mine.length - 1)
                + " jobs; Kahn on everything " + kahnLooks + " looks (" + (byKahn.length - 1) + "), deep search " + looks + " looks");
        }
        int n = 200_000;
        int[][] pairs = setUp(2000, 100, 2040);
        looks = 0;
        int[] all = wholeOrder(n, pairs);
        System.out.println(n + " jobs, whole plan by deep search: " + all.length + " jobs in order, rules kept "
            + KahnSAlgorithm.respects(n, pairs, all) + " (" + looks + " looks)");
        int[][] one = setUp(1, 100, 2040);
        System.out.println("one crew of 100 jobs: only one order " + onlyOneOrder(100, one));
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The plan of one crew | kahn-s-algorithm | `KahnSAlgorithm.plan` |
| Each job's list of what it needs | kahn-s-algorithm | `KahnSAlgorithm.lists` |
| Order the whole plan by counting | kahn-s-algorithm | `KahnSAlgorithm.order` |
| Does an order keep every rule | kahn-s-algorithm | `KahnSAlgorithm.respects` |
| A row for the deep search | stack | `StopStack.newStack` |
| Go one job deeper | stack | `StopStack.push` |
| The job the search is on now | stack | `StopStack.peek` |
| Finish a job and come back up | stack | `StopStack.pop` |
| Is the search over | stack | `StopStack.isEmpty` |
| The set-up plan of many crews | new | `DfsTopologicalSort.setUp` |
| First try: Kahn's order, then keep what is needed | new | `DfsTopologicalSort.neededByKahn` |
| Write each job down when it is finished | new | `DfsTopologicalSort.finishOrder` |
| The whole plan by deep search | new | `DfsTopologicalSort.wholeOrder` |
| Is there only one order | new | `DfsTopologicalSort.onlyOneOrder` |


## What it costs

The deep search looks at each rule of each job it reaches once, so it costs only the part of the plan the target needs. The lights took 21 looks against 14,884 by Kahn's way, and on the 50,000-job plan 24 looks against 149,063. Started from every job, it orders a whole plan for the same price as Kahn's way: 200,000 jobs and their rules in 396,086 looks, with every rule kept. Whether only one order exists is a question for Kahn's queue instead: the order is unique exactly when the queue never holds two ready jobs at once, and one crew of 100 jobs already has many orders.


## Where it came from

Ordering a graph by the finishing times of a depth-first search was set out by Robert Tarjan in 1976 [label: documented] [src: Robert Tarjan, Edge-disjoint spanning trees and depth-first search, Acta Informatica, 1976]. Arthur Kahn's counting method came earlier, in 1962 [label: documented] [src: Arthur Kahn, Topological sorting of large networks, Communications of the ACM, 1962].


## Unlocked

- LC 444 Sequence Reconstruction · anchor
- LC 2192 All Ancestors of a Node in a Directed Acyclic Graph · combo
- LC 3481 Apply Substitutions · combo
- LC 3543 Maximum Weighted K-Edge Path · combo


## The hook

The crews have finished, and the fair's puzzle tent is setting up its word hunt: a 12 by 12 board of letters, and a list of 5,000 words to hunt for, each spelled by walking from letter to touching letter. Searching for each word one at a time means 5,000 searches over the same board. The searches share their beginnings, since many words start with the same few letters. Can one search hunt for all of them at once?
