<!-- V1 · 2026-12-29 13:39 CST -->

# System Design: the plan for the whole book

One answer first, then the whole picture: what we started with, what is written, what is left, and the order of everything that is left. Every number comes from a program that reads the registry and the book, so nobody has to count by hand. Run `python3 -I atlas-2.0/book-sd/tools/plan_coverage.py` from the top of the repository to see them again.

## 1. The answer

> **Have we covered all the concepts of the starting problems? Almost.** 96 of the 106 concepts are written. Ten pieces are not, and three short cards close the gap.

- **The laws are done.** All 16 are written: eight laws of numbers (Part 1) and eight laws of machines that only talk to each other (Part 2).
- **The ladder is done.** All 12 rungs are written. Together they teach 80 of the 90 pieces in the registry (89%).
- **Ten pieces are on no rung.** They are the indexes, the counting over time, the versions, the ordering of work and the random choice. They stand on the laws and on pieces that are already written, so nothing else has to come first.
- **What we started with:** 506 items (100 designs, 137 design problems from the LeetCode list, 251 drills and 18 outages). The registry has placed 420 of them on pieces. **306 of those 420 are open today (73%).** The three cards below open all 420.
- **What is left is a short list: 12 cards of 40.** Three cards for the ten pieces, one shelf of eight dated facts, and eight designs. About 174 new pages on top of today's 353, so about 527 pages in all.

## 2. Where we stand

A concept here is a law or a piece: 16 laws and 90 pieces make 106. The eight dated facts of the shelf are counted apart, because they are true of one product and one date and not of every system.

| Part of the whole book | Status | What it holds |
|---|---|---|
| The laws | **Written** | 16 of 16. Eight laws of numbers and eight laws of machines that only talk. |
| The ladder | **Written** | 12 of 12 rungs, from one box to a second Region and running it. They teach 80 of 90 pieces. |
| Ten pieces on no rung | **Not written** | Ranked, prefix, inverted, interval and location indexes. Counting in time windows, a running aggregate, versions read at a point in time. Work in dependency order. Random choice. |
| The shelf of dated facts | **Not written** | 8 facts about one cloud, each with its date. Four are already used inside rungs; four are not. |
| Designs | **Not written** | 8 planned on the plan page of the book. The registry holds 100. |

<!--KEEP-->

### The pieces by layer

A layer is a kind of pressure that forces new pieces. The missing ten sit in three of them.

| | 1 One machine | 2 Many machines | 3 Copies | 4 Splits | 5 Time | 6 Failure | 7 Agreement | 8 Operate | **All** |
|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| Pieces | 12 | 9 | 13 | 11 | 13 | 12 | 9 | 11 | **90** |
| Taught by a rung | 12 | 9 | 7 | 10 | 10 | 12 | 9 | 11 | **80** |
| Missing | 0 | 0 | 6 | 1 | 3 | 0 | 0 | 0 | **10** |

<!--/KEEP-->

## 3. What we started with

| Kind | Started | Placed on pieces | Open today | Open after the three cards |
|---|--:|--:|--:|--:|
| Designs | 100 | 100 | 72 | 100 |
| Design problems (LeetCode list) | 137 | 132 | 67 | 132 |
| Drills | 251 | 170 | 149 | 170 |
| Outages | 18 | 18 | 18 | 18 |
| **All** | **506** | **420** | **306 (73%)** | **420 (100%)** |

**"Placed"** means the registry says which pieces the item stands on. **"Open"** means every piece it needs, and every piece those stand on, is taught by a written rung. 86 of the 506 items are not placed yet (5 problems and 81 drills). That is a registry job and not a book job; until it is done they are not counted.

## 4. The ten missing pieces, and the three cards that close the gap

A written rung card holds about seven pieces on about 16 pages. The ten missing pieces fit three cards of 5, 3 and 2 pieces. The order is the one that opens the most items first.

| Order | Card | Pieces | Opens | Open after |
|--:|---|---|---|--:|
| 1 | **Indexes** | Ranked index, Prefix index, Interval index, Location index, Inverted index | 55 (9 designs, 34 problems, 12 drills) | 361 (86%) |
| 2 | **Time and versions** | Counting in time windows, Running aggregate, Versions read at a point in time | 40 (15 designs, 20 problems, 5 drills) | 401 (95%) |
| 3 | **Order and chance** | Work in dependency order, Random choice | 19 (4 designs, 11 problems, 4 drills) | 420 (100%) |

Why this order: card 1 opens the most, and card 3 needs the ranked index that card 1 holds.

The designs each card opens:

- **Card 1, Indexes** (9 designs): Ride matching, Live leaderboard, Log pipeline, Email service, Hotel reservations and 4 more.
- **Card 2, Time and versions** (15 designs): API rate limiter, Search autocomplete, Metrics and alerting, Time-series database, Distributed counter and 10 more.
- **Card 3, Order and chance** (4 designs): News feed, Job scheduler, Backfill after a bad computed field, Nightly retraining with a safety gate.

## 5. The order of everything that is left

| # | Card | Kind | Needs first | Pages | Pages in all after it |
|--:|---|---|---|--:|--:|
| 1 | Indexes | piece card | nothing new | 15 | 368 |
| 2 | Time and versions | piece card | nothing new | 9 | 377 |
| 3 | Order and chance | piece card | card 1 | 6 | 383 |
| 4 | The shelf: eight dated facts | shelf | nothing new | 16 | 399 |
| 5 | URL shortener | design | nothing new | 15.8 | 415 |
| 6 | API rate limiter | design | card 2 | 15.8 | 431 |
| 7 | News feed | design | cards 1 and 3 | 15.8 | 446 |
| 8 | Chat service | design | nothing new | 15.8 | 462 |
| 9 | Hot partition | design | nothing new | 15.8 | 478 |
| 10 | Retry storm | design | nothing new | 15.8 | 494 |
| 11 | Two primaries after a network split | design | nothing new | 15.8 | 510 |
| 12 | Serving a model under load | design | nothing new | 15.8 | 525 |
| | Update of the plan page | | | 2 | 527 |

After card 4 every piece and every fact is written, and the book is complete as a concept book. The eight designs then turn it into the finished book of 40 cards.

## 6. The shelf: eight dated facts

The shelf is the one place where the book names a product, a limit or a price. Each fact carries its date, because facts go out of date and laws do not.

| Fact | Used inside a written rung today | Designs that need it (of 100) | Checked supporting facts |
|---|---|--:|--:|
| Regions and zones | yes | 22 | 6 |
| Durability is not availability | yes | 38 | 3 |
| Who secures what | no | 16 | 2 |
| A deny beats an allow | no | 16 | 5 |
| Every call is an API with limits | yes | 15 | 16 |
| You pay for what you meter | yes | 16 | 10 |
| The control plane and the data plane | no | 6 | 8 |
| Only documented guarantees count | no | 0 | 4 |

The registry holds 54 checked facts for the shelf, all marked ok and dated between 15 and 21 December 2026. 22 of the 100 designs need a fact that no written rung uses yet. The eight designs planned for the book do not, so the shelf is not in their way.

## 7. How big the whole book is

Measured on the latest sample (353 pages): 9 pages of front matter, the 16 laws on 148 pages (9.2 each), the 12 rungs on 189 pages (15.8 each), 7 pages at the back. A design is assumed to be as long as a rung, and a piece card to take 3 pages for each piece.

| Part | Cards | Pages |
|---|--:|--:|
| Written today | 28 | 353 |
| Three cards for the ten pieces | 3 | 30 |
| The shelf | 1 | 16 |
| Eight designs | 8 | 126 |
| Update of the plan page | | 2 |
| **The whole book** | **40** | **about 527** |

An earlier plan expected 220 to 260 pages. The written part alone is already past that.

## 8. What is left out on purpose

- **Part 5, the arithmetic of serving a language model.** By default it moves to the AI book. See decision 3.
- **The other 92 designs of the registry.** They stay in the registry. After the three cards every one of them is open, so any can become a card later.
- **The 86 items that are not placed.** A registry job: place them, then count again.

## 9. Decisions for you, each with the default I will follow

1. **Where the ten pieces go.** Default: three short cards beside the ladder, written first. The alternatives are to teach each piece inside the design that needs it (13 designs instead of 8, and the book would no longer be a concept book first) or ten cards of one piece each, which at the size of a card in the algorithms book would be about 70 pages.
2. **Which designs.** Default: the eight on the plan page. All eight are open after the three cards.
3. **Serving a language model.** Default: this arithmetic lives in the AI book, in its Gen AI part. The design "Serving a model under load" stays here and points there. The alternative is to keep Part 5 in this book, which adds about 16 pages.
4. **When the designs come.** Default: right after the shelf, so System Design is a finished book before the AI book starts. The alternative is to stop after card 4 and write the designs after the AI concept cards, which keeps the "problems wait" rule you gave on 28 December.

## 10. What these numbers do not say

- **Open does not mean easy.** An item is open when its pieces are taught. It may still need an insight that no card names.
- **The counts are only as good as the placements.** The placements of this track carry no confidence marking, so I cannot split the counts by how sure the registry is.
- **A design has no list of pieces of its own.** It stands on the pieces its placement names and on everything those stand on.


