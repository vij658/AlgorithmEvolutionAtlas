<!-- V1 · 2026-12-27 15:57 CST -->
# Tracks re-evaluated, and the plan for the system-design book

Written Sunday 2026-12-27, after the owner's note of 15:51. Book work only: no registry file is touched, no Duet seat is started, and the Duet hold stays in force.

## What the owner said

- He likes how the algorithm book goes: crisp, and it brings in many ideas gently. He is still reading it and will send comments.
- System design must get the same style. He has no time for books the size of the well-known data-systems textbooks, though he will still try them. The book style helps because it does not ask him to memorise. What he finds useful are the formulas and techniques: throughput, load arithmetic.
- The choice for the AI and Gen AI tracks (does the Atlas teach the content, or only map it over books and courses) waits until his course starts.
- Ask: re-evaluate every track. His main goal is intuition. When his head has become intuitive he will be happy.

## The test used

Intuition is three things together: a few laws you can run in your head, numbers you have watched come out of a real run, and a small story to hang them on. Two kinds of content follow from that.

- **Logic** (the arithmetic, the mechanism) never goes stale, can be derived again, and builds intuition.
- **Fact** (limits, names, versions, prices) expires and has to be memorised. It belongs in small dated boxes and in lookup tables, not in the reading line.

A track is judged by how much of its reading is Logic he can derive, how close it is to the book style, how much of it is shared with the other tracks, and whether it fits a small weekly reading budget (a card is about fifteen minutes).

## Where each track stands (counts read on 2026-12-27)

| Track | What exists | Verdict |
|---|---|---|
| Algorithms (`atlas-2.0/book-v2`) | Edition V8: 27 axioms, 16 maths cards, Problems 1 to 14, 11 deep Layer 1 cards and a page for the other 37; 84 cards, 461 pages, 330 examples run in Java and Python. Behind it the registry: 1,103 ideas on levels 0 to 9, 49 cards (26 verified). | Keep. It is the model for the others. The registry is the map, not reading. Grow it slowly: Problems 15 to 20 and Layer 2 when the owner says go. |
| System design (`aws-atlas-2.0`) | 24 axioms (8 quantity laws, 8 distributed-systems laws, 8 AWS facts), 90 blocks in 8 layers, a 12-step architecture ladder, 100 design prompts, 251 sizing drills, 330 dated facts, 216 sources, a Java check for every axiom and block. Read today as a data-driven reading site. | Rewrite as a book in the V8 style. Highest intuition per page, and the quantity laws are exactly the load arithmetic he asked for. |
| AI, for the course (`ai-atlas-2.0/ai`) | 20 axioms; 158 planned blocks, 61 written, 29 with a passing Java check; 14 courses mapped to 95 topics, 19 topics with no block; its own keep list names 48 blocks. | Hold until the course starts. No more reference pages. When the first term is known, write the 10 to 15 blocks it needs as book cards. The maths shelf already covers probability and distributions. |
| Gen AI (`ai-atlas-2.0/genai`) | 15 axioms; 173 blocks, 166 written, 121 with a passing Java check; 224 dated facts; its keep list names 83 blocks. | Hold. It is the most complete and the fastest to go stale. Its serving arithmetic (tokens per second, cache size, cost per token, capacity plan) is the same load arithmetic as system design, so lift that part into the system-design book. The rest is lookup. |
| Failure stories (separate fun book) | Notes, an evaluation, a chat record; choices left to the owner. | Park. Put the verified stories into the Story boxes of the system-design cards, one or two per layer, so they do their job now. |
| Duet | Nothing pushed since Dec 23; hold in force. | Keep the hold. More generated reference pages do not add intuition. If it resumes, give it checking work (second readers of the book's numbers), not writing the reading text. |

## One cheap addition for intuition: "Guess first"

Before a simulation prints its numbers, a short box asks for one guess ("at 90 percent busy, how many service times does a request wait?"). The run then shows the answer. Predicting before seeing is what turns numbers into a feel for them. Add it to the system-design book from the start, and to the algorithm book from its next edition if the owner likes it. It needs one new box kind in the builder.

## The system-design book

**Working name:** System Design Atlas. **Folder:** `atlas-2.0/book-sd/`, next to `book-v2`, built with the same engine (Markdown cards, every Java and Python example really run, PDF and EPUB for the tablet). The builder gets a `--book` switch and a small `book.json` for title and subtitle, so one engine serves both books.

**Rules.** The same as the algorithm book: Java and Python side by side with real outputs, "In symbols" lines, a Keep box on every card, Fact boxes dated and few, Story boxes only with a source. No prices and no dollar figures. AWS service names appear as dated Facts in small boxes, never as the spine; the design is learned first, the service mapped second.

**Spine.**

1. **Part 1, numbers you can feel** (8 cards, from the quantity laws): rate, time and amount; distance costs time; Little's law; queues blow up near full load; nines multiply in series; copies multiply in parallel; fan-out makes the slow tail common; serial work caps speed-up.
2. **Part 2, how machines that only talk behave** (8 cards, from the distributed laws): failure is normal; silence is ambiguous; no shared clock; same order gives same state; quorums overlap; partition forces a choice; retries need idempotency; hashing spreads but hot keys do not.
3. **Part 3, the ladder** (12 cards): one box, two tiers and an object store, a pair behind a balancer, copies nearby, several zones, split the data, precompute what readers want, survive partial failure, agree, services and cells, a second Region, run it. Each rung is added only because the one before it breaks at a number the reader has just computed (the first breaks at 3,645 users, because the disk is full). About 25 to 30 of the 90 blocks appear, just in time; the rest stay as lookup.
4. **Part 4, designs** (6 to 8 of the 100): a URL shortener, a rate limiter, a key-value store, a news feed, a chat service, a notification service, a crawler, autocomplete. Each stands on ladder blocks and starts with its sizing.
5. **Part 5, the same arithmetic for LLM serving** (4 to 5 cards, optional until the Gen AI choice is made).
6. **A shelf** for the eight AWS facts, dated, with a note on what to look up and when it goes stale.

About 40 cards, 220 to 260 pages, roughly ten hours of reading: three to four weeks at three hours a week.

**Cross-links.** The hash ring and remainders (shelf M13) become consistent hashing; probability and distributions (M14, M15) become failure rates and latency tails; the A/B card (M16) becomes experiments on a live system. The new book is standalone: it repeats the small random-number rule it needs, with the origin labelled.

**Where the content comes from (read-only).** Axiom statements and the Java checks: `aws-atlas-2.0/data/axioms.csv`, `aws-atlas-2.0/referee/`. Ladder: `data/rungs.csv` (name, what it adds, the number it breaks at, the limit sentence). Sizing: `data/drills.csv`. Designs: `data/designs.csv`. Blocks: `data/blocks.csv` and `text/`. The book restates all of it in its own words with fresh runs; nothing is copied from the data pages.

**Build order.**

1. Sample 1: Part 1, cards 1 to 4 (rate, time and amount; distance; Little's law; queues near full load), each with a simulation and a Guess-first box.
2. Sample 2: the rest of Part 1 and the first four cards of Part 2.
3. Then the ladder, then designs. Each sample goes to the owner as PDF and EPUB before the next is written.

## Order of work until the course starts

1. His comments on edition V8, applied as V9.
2. System-design sample 1, so he can judge the style next to V8.
3. AI and Gen AI stay on hold; Duet stays on hold.
4. When the course starts: decide teach or map for AI and Gen AI with the first-term course in hand. Default until then: teach the Logic (maths and mechanisms), map the Facts (current models, prices, programming interfaces) to dated lookup tables.

## Still open

- The failure-book choices (timeline as spine or one opening chapter; where the unproven items live).
- Whether to cancel the scheduled "Week 3 refill" task, which no longer has work to start.
- Problems 15 to 20 of the algorithm book (paused by the owner).
