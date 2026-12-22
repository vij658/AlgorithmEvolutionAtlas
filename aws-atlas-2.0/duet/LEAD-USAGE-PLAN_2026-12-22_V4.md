<!-- V4 · 2026-12-22 02:26 CST -->
# Lead usage plan V4: when to press the free reset

For the lead (Claude in chat). The owner's order of Tue 2026-12-22 02:11: plan with accuracy when to reset, and give a phone reminder. V4 replaces the reset parts of V3. V3 stays in force for the limit rule (its section "When a limit stops the lead"), the burn engine and the blocks table. Times are Chicago (CST); PT is 2 hours behind CST; UTC is 6 hours ahead. Readings go in the staging folder, never in the repo. Never guess a usage number.

## What the official pages say

Read on 2026-12-22 through a stored copy: the Claude Help Center article "Holiday 2026 usage promotion" (about 02:13, and again at 02:20 for the points marked "not on the page"), and the article "Claude Duet promotional credit" (about 02:25).

- The promotion runs Mon 12-21 11:00 PT (13:00 CST) to Sun 2027-01-03 16:00 PT (18:00 CST). Use counts half toward the 5-hour bar and the weekly bar. What was on a bar before stays, and then fills half as fast.
- One free reset for plans that began before 12-21 10:00 PT. It is in Settings > Usage. It clears the 5-hour bar and the weekly bar. The article says the usual reset times do not change. An unused reset is lost.
- Deadline: Thu 12-24 23:59 PT = Fri 12-25 01:59 CST = 07:59 UTC. This is a fixed instant; it does not move if the owner travels.
- With usage credits on, the app may not offer the reset at a limit, but Settings > Usage still has it. Usage credits stay OFF.
- Not on the page: whether the button can be pressed at any moment before the deadline (the owner's screen showed it available on Mon 12-21; only the deadline is guaranteed); what happens if it is pressed while already at a limit; anything about Duet.
- Duet credit article: $500 a week, up to $3,500 in all, through Fri 2027-01-08 23:59 PT (extended from Dec 31). Weeks follow the owner's weekly reset. Unused credit expires at each weekly reset. Cowork sessions and Claude Code sessions that Duet starts draw on the plan limits. This confirms V3.

## Facts that fix the plan

- The weekly bar refills by itself at Tue 12-22 13:00 and Tue 12-29 13:00. A press before 12-22 13:00 is wasted.
- The reset clears both bars, so a press also opens a fresh 5-hour window at once.
- A press is worth the weekly percent shown when it is made. After it the bar starts at 0 and fills until the next Tuesday refill.
- Which bar binds is not known yet. It needs C, the weekly points that one full 5-hour window costs. Get C from two owner readings inside one window: C = 100 x (change in weekly %) / (change in session %). Monday's readings were too coarse to give it.

## The rule

1. Before Tue 12-22 13:00: never press, never advise it.
2. From 13:00 on: the owner presses as soon as the weekly bar reads 95% or more, on any day and hour, or when the app stops him for the weekly limit. Once C is known: if the weekly % plus C reaches 100, the next full window would hit the cap, so press at that reading, unless the owner will be awake to press the moment the app blocks the lead.
3. Thu 12-24 18:00 first call: press if the weekly bar is 90% or more. Otherwise wait.
4. Thu 12-24 21:00 last call: press whatever the bar shows. Waiting from 21:00 to 23:30 would add a few points at most and risks the whole reset.
5. Thu 23:30 backup; Fri 00:45 second backup alarm; hard stop Fri 01:59.
6. After the press: log it, mark the later phone reminders done, keep burning to Tue 12-29 13:00. The half rate runs to Sun 2027-01-03 18:00.
7. The owner presses it; the lead never does. He reads the weekly bar in Settings > Usage, not the ring on the home screen (the ring shows whichever bar is fuller).

## What the lead does at each reading

Log it by writing the next version of the readings file in the staging folder (the latest is usage-readings_2026-12-21_V3.csv; the next is V4, dated the day of the reading, first line `# V4 · date time CST`). Work out C, the weekly points per hour, and the time the bar would reach 95%. Tell the owner one line: press now, or the next checkpoint. If the projection says the bar will be under about 80% at the last call, say so and put more real backlog work into the next blocks. Never add filler.

## Checkpoints and who fires them (CST)

| When | What | Channel |
|---|---|---|
| Tue 12:45 | screenshot, do not press | Gate 2 wake |
| Tue 13:05 | new week, nothing to paste, reset not yet | N1 wake, phone reminder |
| Wed 09:00 | reading; press at 95% | Gate 3 wake, phone reminder |
| Wed 21:00 | reading; press at 95% | phone reminder (unconfirmed) |
| Thu 09:00 | reading | Gate 4 wake, phone reminder (unconfirmed) |
| Thu 18:00 | first call | FIRST CALL wake, phone reminder |
| Thu 21:00 | last call | LAST CALL wake, phone reminder |
| Thu 23:30 | backup | BACKSTOP wake, phone reminder (unconfirmed) |
| Fri 00:45 | second backup alarm | phone reminder (unconfirmed) |

The stored wake prompts for Gate 2, Gate 3, Gate 4, FIRST CALL, LAST CALL, BACKSTOP, B4 and B5 still name plan V1 and the readings log V1. V4 wins, and the readings log is its newest version. The N1 prompt was rewritten at 02:25 (it said to paste prompts; the owner's order of Mon 20:52 is that the lead guides Duet through the files). The Week 3 prompt still says to start Duet tasks: send the same no-paste wording.

## Phone reminders

The state of the owner's phone reminders is personal and stays out of this public repository: it is in the staging folder, file phone-reminders_2026-12-22_V1.md. The rule in one line: search the reminders by text first and create only what is missing; never duplicate. The "unconfirmed" rows in the table above are the ones the phone app did not answer for at 02:21.

## Unknown, never claimed

Whether the button works at any moment; C; whether the half rate also applies to Duet's overflow onto the plan limits; what a press does at a limit.
