<!-- V1 · 2026-12-23 08:30 CST -->
# Lead read of the ND1 pages: designs DS-001 to DS-025 (25 design walkthroughs)

This is the lead's own newcomer read of 25 design walkthroughs (DS-001 to DS-025). It is NOT an independent read: the lead wrote these pages, so any Duet reader report that arrives is a second opinion and only its report file may be folded. The reader is a newcomer who has met the blocks named in the steps but nothing else. Every term must be said in plain words at its first use, every figure must come from the ask or an earlier line or be worked out where it appears, every line of the ask must be met by a step or be said to be left out, and each Next line must lead into the next Pressure. Every worked number was recomputed, by hand and by the arithmetic checker (418 sum chains on the design pages, 3 flagged, all three false alarms about chains of two divisions or a power of two). Pages marked ok have nothing to change; small means a wording or number-source gap that one clause or sentence closes; no page is big.

A scan made earlier the same morning had already rewritten nine sentences in DS-022, DS-026, DS-029, DS-031, DS-039 and DS-040 in which a Fact id was the subject of the sentence (the claim now comes first and the id follows in parentheses); the versions below are the ones read after that change.

Every fix is a clause or a sentence in the lead's own words: no Fact id was added or lost, no figure was introduced without its sum, and every page stayed inside 500 to 1,500 words.

Verdicts, in reading order (page | verdict | version of the page that was read):

design-DS-001 | small | V5
design-DS-002 | small | V4
design-DS-003 | small | V1
design-DS-004 | small | V3
design-DS-005 | ok | V1
design-DS-006 | small | V2
design-DS-007 | ok | V1
design-DS-008 | small | V2
design-DS-009 | small | V1
design-DS-010 | small | V3
design-DS-011 | ok | V2
design-DS-012 | small | V1
design-DS-013 | small | V1
design-DS-014 | ok | V1
design-DS-015 | small | V3
design-DS-016 | ok | V2
design-DS-017 | small | V2
design-DS-018 | ok | V2
design-DS-019 | small | V3
design-DS-020 | small | V1
design-DS-021 | small | V1
design-DS-022 | small | V2
design-DS-023 | ok | V2
design-DS-024 | ok | V2
design-DS-025 | ok | V2

| page | kind | where | quote | why a newcomer stops | what was done |
|---|---|---|---|---|---|
| design-DS-001 | VAGUE | Cost | "stays near 80 ms until fewer than 1 percent of redirects miss" | The ask wants 50 ms at the 99th percentile; Step 4 shows a far visitor at 80 ms and the page never says whether the goal is met. | Added a sentence to the closing paragraph: for a far visitor the 50 ms goal holds only at a hit rate of 99 percent or more, at 90 percent it is missed, so the edge hit rate is the number to raise. |
| design-DS-001 | LEAP | Next | "no click counts and no second Region, so no queues" | A second Region has nothing to do with queues; the two reasons do not match the two things left out. | Paired each reason with its block: no queue for counting, no copies across Regions. |
| design-DS-002 | NUMBER | Pressure | "0.08 s of work is 400 requests in flight" | The 0.08 s appears here for the first time and is not in the ask or in an earlier step. | Said it is the work behind each check and an invented figure. |
| design-DS-003 | TERM | Block | "node = hash of the key, mod n" | Mod is never said in plain words, and the whole of Step 2 rests on what mod n does when n grows. | Added: the remainder after dividing by the number of nodes, n. |
| design-DS-004 | CLASH | Version 1 | "someone who follows 300 accounts makes 300 lookups per view" | The ask says an account has 200 followers on average, and every follow is one follower, so people follow 200 on average; 300 clashes and carries into 3.1 million reads a second in four places. | Used 200 follows (with the reason in a clause) and 10,417 × 200 = 2.1 million in Version 1, Step 1, the alternatives and the referee line. |
| design-DS-006 | NUMBER | The ask | "a campaign brings ten times that, 8,333 a second" | How long the campaign lasts (ten minutes) appears only in the proposed line, yet Step 3 uses 250,000 texts and 42 minutes. | Said "for ten minutes" in the bullet. |
| design-DS-006 | NUMBER | Cost | "A message can take a minute longer." | The pauses of 100, 200, 400 and 800 ms add up to 1.5 s, so a minute needs a stated reason. | Gave the reason (five tries that each wait on a slow answer) and the 1.5 s of pauses. |
| design-DS-008 | TERM | Block | "⌈log 300,000,000 ÷ log 100⌉ = 5 page reads" | Why the logarithm uses 100 is never said; it is the number of prefixes on a page, so each read narrows the search a hundredfold. | Added the gloss in a clause. |
| design-DS-009 | MATCH | Cost | "Playback must start within 2 s" | The ask sets a 2 s start, but no step says what makes it true; Step 1 only covers stalls. | Added to Step 1 Cost: the player starts on the lowest level, an invented 1 Mbit/s makes a first chunk of 0.5 MB, and a 5 Mbit/s line fetches it in 0.8 s. |
| design-DS-010 | NUMBER | Pressure | "Asking every minute from 15 million devices" | The 15 million is never derived; it is 5 million people with three devices each (laptop, phone, tablet). | Said "5 million people with three each" in a clause. |
| design-DS-012 | CLASH | Cost | "the driver has 10 s to accept; silence counts as no" | The ask wants a match within 5 s, yet a silent first driver holds the offer for 10 s, and the page never reconciles the two. | Said in Step 4 Cost that the 5 s goal holds only when the first driver answers within about 4 s, and that the share of offers that time out is the number to watch. |
| design-DS-013 | TERM | Block | "encrypted with a data key wrapped by a master key" | Wrapped is never said in plain words; it means the data key is itself kept encrypted under the master key. | Added a clause saying the data key is itself kept encrypted (wrapped) under a master key. |
| design-DS-015 | NUMBER | Pressure | "turn one series into a million, and the store doubles overnight" | One series becoming a million adds about a tenth to 10 million series, not a doubling; the stated figures do not support the claim. | Counted the counter on each machine: 50,000 machines could make up to 50 billion series, 5,000 times the 10 million the store was sized for. |
| design-DS-017 | VAGUE | Cost | "01:30 on the night clocks go back happens once" | Why ignoring local clock changes matters is never said; on that night 01:30 on the wall happens twice, a universal time once. | Said it: on the night clocks go back, 01:30 on the wall happens twice, but a stored universal time happens once. |
| design-DS-017 | LEAP | Next | "no cron expressions across time zones beyond universal time" | Time zones have nothing to do with copies across Regions; the reasons do not match the things left out. | Rewrote it: the ask names one Region and universal time only, so no copies across Regions and no time-zone rules. |
| design-DS-019 | VAGUE | Block | "refuse repeat joins from a place that already holds a number" | "A place that holds a number" is unclear; Step 1 uses place for a spot in the line, so the sentence reads as a location. | Said "a buyer who already holds a place in the line". |
| design-DS-020 | NUMBER | The ask | "A whole checkout takes about 2 s" | Four calls of about 200 ms are 0.8 s, so the 2 s reads as a clash with the line above it. | Said that the 2 s is more than the four calls because of the waits between steps. |
| design-DS-021 | NUMBER | Block | "a bounded buffer, 100 MB on disk" | Whether 100 MB covers the ten-minute slowdown named in the pressure is never shown. | Added what 100 MB lasts: about 86 minutes of one server's share (5 TB ÷ 3,000 servers ÷ 86,400 = 19 KB a second). |
| design-DS-022 | CLASH | Block | "plus a random few seconds per server" | A random few seconds added to the 30 break the promise that a change lands within 30 seconds, and the Cost line says up to 30. | Made the copy live at most 30 seconds, with each server taking off a random few seconds, and the rate "about 2,000 ÷ 30 = 66.7 a second". |

counts: ok 9, small 16, big 0, issues 19
