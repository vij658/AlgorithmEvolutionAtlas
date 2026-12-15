---
stop: task-scheduler-greedy
title: Task scheduler greedy
class: TaskSchedulerGreedy
builds_on: frequency-counting running-best
ideas: I-A0606
borrows:
status: draft
date: 2026-12-15
---

## The scene

Tomorrow's stage programme comes with a rule from the performers' union: after an act performs a slot, it must rest for at least two slots before it can perform again. The requests are on the stage manager's desk as a strip of letters, one letter per slot asked for: the juggler four slots, the choir three, the magician two, the stilt walker two. Any slot where nobody is fit to perform is filled by an interval with music from the band. The stage manager wants the shortest programme that gives every act all its slots. Next month there is a whole festival to plan the same way, 26 acts and over 55,000 slots, with a rest of 25 slots between performances.

## In hand

Frequency counting turns a strip of letters into a tally, one box per act. Running best finds the largest number in a row in one pass. From Binary heap there is the habit of always serving whatever is most pressing first.

## First try

Build the programme slot by slot. In each slot, look at every act, and put on the first one in the list that is rested and still has slots to fill; if nobody is ready, play an interval. For tomorrow's four acts this gives a programme of 12 slots. A more careful version puts on, among the rested acts, the one with the most slots still to fill, so that the busy acts do not pile up at the end. That gives 11 slots, with no interval at all.

## The wall

The careful version gets the right answer, but it has to play out the whole programme to learn its length, looking at every act in every slot. For the festival that is 101,609 slots and 2,641,834 looks, and the stage manager would like to try several rest lengths with the union before the meeting. The careless version is not even right: putting on the first ready act left the juggler with slots at the end and nobody to fill the rests between them. The simulation also hides why the answer is what it is.

## The turn

Look at the act with the most slots, the busiest. Say it has m slots. Between one of its performances and the next there must be at least the rest, so its performances mark out a frame: m − 1 gaps, each one performance plus the rest long, then its final performance. With a rest of 2, the juggler's frame is J _ _ J _ _ J _ _ J, ten slots. Every other act has at most m slots, so each can be dealt into the gaps, one performance per gap, and always with enough rest. Acts tied with the busiest also need a slot after the frame's last J, one each. So the programme needs (m − 1) × (rest + 1) slots, plus the number of acts tied for busiest.

When there are more slots asked for than the frame has room for, the extra slots stretch the gaps without ever needing an interval, and the programme is simply as long as the total asked for. The answer is the larger of the two numbers. That is a count of each act, a largest count by Running best, and one multiplication: the festival's 101,609 slots come out after 26 looks, matching the careful simulation exactly. Tomorrow's frame needs 10 slots, but 11 are asked for, so the programme is 11 slots long with no interval.

## The tool

```java
public class TaskSchedulerGreedy {
    public static long steps;                            // acts looked at

    // Build the programme slot by slot. In each slot look at every act that is rested and still has slots
    // to fill; busiestFirst picks the one with most slots left, otherwise the first in the list. If none is
    // ready, the slot is an interval. Returns the length of the programme.
    public static int bySimulating(int[] slots, int rest, boolean busiestFirst) {
        int[] left = slots.clone(), readyAt = new int[slots.length];
        int remaining = 0;
        for (int s : slots) remaining += s;
        int time = 0;
        while (remaining > 0) {
            int pick = -1;
            for (int a = 0; a < left.length; a++) {
                steps++;
                if (left[a] == 0 || readyAt[a] > time) continue;
                if (pick < 0 || (busiestFirst && left[a] > left[pick])) pick = a;
                if (!busiestFirst) break;
            }
            if (pick >= 0) { left[pick]--; remaining--; readyAt[pick] = time + rest + 1; }
            time++;
        }
        return time;
    }

    // The turn, as arithmetic. The busiest act, with m slots, needs m - 1 gaps of rest + 1 slots each, and then
    // its last slot, plus one more slot for every other act tied with it. The others fill the gaps. If there
    // are more slots asked for than gaps, there is no interval at all and the answer is the total.
    public static int fewestSlots(int[] slots, int rest) {
        int m = RunningBest.largest(slots), tied = 0, total = 0;
        for (int s : slots) { steps++; total += s; if (s == m) tied++; }
        return Math.max((m - 1) * (rest + 1) + tied, total);
    }

    // The requests as they reach the stage manager: one letter per slot asked for, A for act 0 and so on.
    public static int[] slotsFromRequests(String requests, int acts) {
        int[] codes = new int[requests.length()];
        for (int i = 0; i < codes.length; i++) codes[i] = requests.charAt(i) - 'A';
        return FrequencyCounting.tally(codes, 0, acts);
    }

    // A whole festival: 26 acts with slot counts from a fixed rule.
    public static int[] festival(int acts) {
        int[] s = new int[acts];
        long x = 3;
        for (int a = 0; a < acts; a++) { x = x * 48_271 % 2_147_483_647; s[a] = (int) (x % 4_000) + 1; }
        return s;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] tomorrow = slotsFromRequests("JJJJCCCMMSS", 26);   // juggler 4, choir 3, magician 2, stilt walker 2
        assert tomorrow['J' - 'A'] == 4 && tomorrow['C' - 'A'] == 3;
        assert fewestSlots(tomorrow, 2) == 11 && bySimulating(tomorrow, 2, true) == 11;
        assert bySimulating(tomorrow, 2, false) == FIRST_READY;
        assert fewestSlots(new int[]{3, 3}, 2) == 8 && bySimulating(new int[]{3, 3}, 2, true) == 8;
        assert fewestSlots(new int[]{1, 1, 1, 1, 1, 1}, 2) == 6;
        int[] big = festival(26);
        steps = 0;
        int sim = bySimulating(big, 25, true);
        assert steps == SIM_STEPS;
        steps = 0;
        assert fewestSlots(big, 25) == sim && sim == BIG && steps == 26;
    }
    static final long SIM_STEPS = 2_641_834;
    static final int FIRST_READY = 12, BIG = 101_609;

    public static void main(String[] args) {
        int[] tomorrow = slotsFromRequests("JJJJCCCMMSS", 26);
        System.out.println("tomorrow: busiest first " + bySimulating(tomorrow, 2, true) + ", first ready " + bySimulating(tomorrow, 2, false) + ", formula " + fewestSlots(tomorrow, 2));
        int[] big = festival(26);
        int total = 0; for (int s : big) total += s;
        steps = 0; int sim = bySimulating(big, 25, true); System.out.println("festival: " + sim + " slots after " + steps + " looks; total asked " + total + "; largest " + RunningBest.largest(big));
        steps = 0; System.out.println("formula: " + fewestSlots(big, 25) + " after " + steps);
        steps = 0; System.out.println("rest 2: " + bySimulating(big, 2, true) + " vs " + fewestSlots(big, 2));
        selfCheck(); System.out.println("checks pass");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: play out the programme slot by slot | new | `TaskSchedulerGreedy.bySimulating` |
| The frame of the busiest act, or the total | new | `TaskSchedulerGreedy.fewestSlots` |
| The busiest act's slots | running-best | `RunningBest.largest` |
| The requests, one letter per slot | new | `TaskSchedulerGreedy.slotsFromRequests` |
| Tally the letters | frequency-counting | `FrequencyCounting.tally` |
| The festival's acts | new | `TaskSchedulerGreedy.festival` |

## What it costs

Playing out the programme costs a look at every act in every slot, programme length × acts: 2,641,834 looks for the festival. The frame costs one pass over the requests to tally them, one pass over the acts for the largest count and the ties, and a multiplication: 26 looks for the festival once the tally is made. Its memory is one box per act. Knowing only the length is cheap; writing out the programme itself still costs one step per slot.

## Where it came from

Scheduling with the most frequent item first, so that its required gaps can be filled by others, is a standard greedy argument found in many programming collections; I do not know who first wrote down this counting formula. [label: folklore]

## Unlocked

- LC 621 Task Scheduler · anchor

## The hook

The programme is fixed, but the order of the acts within it is open to taste, and the stage manager wants to see every possible running order of the four headline acts before choosing one. With four acts that is a short list, but the list must hold every order exactly once, with nothing missing and nothing repeated. Combinations chose which acts appear, not the order they come in, so that method will not do it on its own.
