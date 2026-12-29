<!-- V1 · 2026-12-29 13:51 CST -->

# AI and Gen AI: the plan for the whole book

One answer first, then the whole picture: what we started with, what is written, what is left, and the order of everything that is left. Every number comes from a program that reads the two registries and the book map, so nobody has to count by hand. Run `python3 -I atlas-2.0/book-ai/tools/plan_coverage.py` from the top of the repository to see them again.

## 1. The answer

> **Have we covered all the concepts of the starting inputs? On paper almost, in the book not at all.** No card of the 61 is written. The map has a card for 161 of the 166 concepts the registries say to keep. 5 have no card.

- **The map is nearly complete.** The two registries hold 35 axioms and 131 blocks marked KEEP: 166 concepts. The other 200 blocks are marked derivable and are not cards. The 61 cards house 161 of the 166: 105 are named in the card's own line, 56 have a card as their natural home but are not named there, and 5 have no card.
- **The book is not started.** 0 of 61 cards are written (26 laws, 24 rungs and 11 cards beside the ladder, in two parts).
- **What we started with:** 943 items: 95 course topics, 66 problems, 14 designs and 768 drills. 922 can be measured. **0 are open today. With all 61 cards written, 896 would be open (97%).** The 5 concepts with no card block 26 items.
- **One hidden dependency.** The map stands on 17 cards of the algorithms book that are not written yet. Seven are in Volume 2; ten are later, and one of them is gradient descent. 24 of the 61 cards lean on at least one of them (13 in Part A, 11 in Part B); the other 37 stand on written material only. Section 6 has the list.
- **Size:** about 744 pages if every card is taught in full, as in the System Design book, or about 207 if each card is only mapped.

## 2. Where we stand

| Part | Status | What it holds |
|---|---|---|
| The map and the outline of the book | **Written** | 61 cards: Part A (AI) has 32, Part B (Gen AI) has 29. Both are plans only. |
| The cards | **Not written** | 0 of 61. 37 stand on written material only; A3, A6 and A7 are the first of those. A1 and A2 need unwritten cards of the algorithms book (section 6). |
| The shelf of dated facts | **Sources found** | 7 facts about models of today. Each has a source: 3 are verified, 4 only partly. Each is rechecked and dated before print. |
| The two registries | **Done as maps** | AI: 20 axioms, 158 blocks (48 keep), 95 course topics, 24 problems, 7 designs, 374 drills. Gen AI: 15 axioms, 173 blocks (83 keep), 42 problems, 7 designs, 394 drills. |
| Older reading editions | **Written, other shape** | Block-by-block texts: 61 of 158 AI blocks and 166 of 173 Gen AI blocks. The new book does not use them yet. |

## 3. What we started with

| Kind | Started | Placed on blocks | Open today | Open with all 61 cards |
|---|--:|--:|--:|--:|
| AI: course topics of the master's course | 95 | 76 | 0 | 72 |
| AI: problems | 24 | 24 | 0 | 24 |
| AI: designs | 7 | 7 | 0 | 6 |
| AI: drills | 374 | 374 | 0 | 374 |
| Gen AI: problems | 42 | 42 | 0 | 40 |
| Gen AI: designs | 7 | 5 | 0 | 4 |
| Gen AI: drills | 394 | 394 | 0 | 376 |
| **All** | **943** | **922** | **0** | **896 (97%)** |

"Placed" means the registry says which blocks the item stands on. A drill that is not placed uses the block it is about. 21 items cannot be measured: 19 course topics have no block, and 2 Gen AI designs are not placed. "Open" means every concept the item needs sits on a written card.

## 4. How the cards line up with the concepts

| Registry | Concepts | Named in a card line | Natural home, not named | No card |
|---|--:|--:|--:|--:|
| AI | 68 | 45 | 20 | 3 |
| Gen AI | 98 | 60 | 36 | 2 |
| **Both** | **166** | **105** | **56** | **5** |

The link from concept to card is my reading of the card lines. It is a file of 166 rows, and one row can be changed and the program run again. If only the 105 clear fits counted, 92 of 922 items would be open at the end instead of 896. So the first small job is to name the 56 loose ones in the card lines.

**The five concepts with no card, and what I will do with each:**

- **Sound as a picture of frequencies** (18 items): a short section in G27, where pictures and words already share one space; a spectrogram is sound laid out as a picture.
- **Calibration** (8 items): a section in A31, next to the table of four counts.
- **Differential privacy** (1 items): leave out.
- **Cause, confounding and intervention** (0 items): leave out, since no starting item needs it.
- **Which lever to pull** (0 items): the closing box of G21, which compares fetching with tuning.

Together they block 26 items, not 27: the difference is items that need two of them.

**8 cards that no registry concept points at:** A1 An example is a row of numbers, A10 Room grows faster than data, A14 Predict the average, A16 A squashed line, A17 Ask the neighbours, A18 A tree of questions, G7 Order must be written in, G28 Send each piece to a few experts. The registry treats what they teach as derivable or does not hold it. They are the book's own choices for intuition, and I keep them.

## 5. The order of everything that is left

The order is the one in the outline: laws first, then the ladder, then the cards beside the ladder, Part A and then Part B. It is the order in which the cards lean on each other.

| After | Cards written | Concepts taught (of 166) | Items open (of 922) |
|---|--:|--:|--:|
| Part A laws (A13) | 13 | 31 | 74 (8%) |
| Part A ladder (A25) | 25 | 48 | 274 (30%) |
| Part A beside the ladder (A32) | 32 | 62 | 309 (34%) |
| Part B laws (G13) | 45 | 104 | 543 (59%) |
| Part B ladder (G25) | 57 | 150 | 759 (82%) |
| Part B beside the ladder (G29) | 61 | 161 | 896 (97%) |

The laws alone open little. The ladders open most of what we started with, because the problems, drills and course topics are built on a model that grows rung by rung. The order inside the laws can bend: A4 (walk downhill) can come early only if gradient descent, card 292 of the algorithms book, is written first (decision 3).

**Part A laws**

- **A1** An example is a row of numbers
- **A2** Close in numbers means alike
- **A3** The loss is the average miss
- **A4** Go downhill to find the low point
- **A5** Blame flows backward along the chain
- **A6** A chance is a count of ways, weighted
- **A7** The best guess makes the data least surprising
- **A8** The training score flatters
- **A9** Too simple or too jumpy
- **A10** Room grows faster than data
- **A11** Floats drift, so compute in a safe order
- **A12** Every learner assumes something
- **A13** Training cost is data times knobs times passes

**Part A ladder**

- **A14** Predict the average
- **A15** A straight line
- **A16** A squashed line
- **A17** Ask the neighbours
- **A18** A tree of questions
- **A19** Many trees
- **A20** A hidden layer
- **A21** Share the knobs across the picture
- **A22** Keep deep networks steady
- **A23** Hold it back
- **A24** Learn without labels
- **A25** Learn from reward

**Part A beside the ladder**

- **A26** Search a space of states
- **A27** Play against someone
- **A28** Rules that must all hold
- **A29** A simple chance model
- **A30** Hidden states in a sequence
- **A31** Count the right and wrong kinds
- **A32** Words as points

**Part B laws**

- **G1** A sequence's chance is a chain of next-piece chances
- **G2** Text becomes numbers in pieces
- **G3** Predicting is compressing
- **G4** Temperature reshapes the chances
- **G5** Attention is a soft lookup
- **G6** Attention costs the square of the length
- **G7** Order must be written in
- **G8** A model's size is knobs times bytes each
- **G9** Each new piece reads every weight once
- **G10** Batching shares the read
- **G11** The cache trades memory for speed
- **G12** Scale helps along a smooth curve
- **G13** A preference is a comparison, not a score

**Part B ladder**

- **G14** A table of counts
- **G15** Learned word vectors
- **G16** A running state
- **G17** The transformer block
- **G18** Pretrain on a big corpus
- **G19** Tune on asked-and-answered
- **G20** Tune on preferences
- **G21** Fetch, then answer
- **G22** Tools in a loop
- **G23** Make it small
- **G24** Serve it
- **G25** Measure it

**Part B beside the ladder**

- **G26** Pictures from noise
- **G27** Pictures and words in one space
- **G28** Send each piece to a few experts
- **G29** How it goes wrong

## 6. What the book borrows from the other two

**From the algorithms book.** The map leans on 16 of the 27 axioms, 13 of the 16 maths shelf cards and two Layer 1 blocks (B1 and B11), all written in Volume 1. It also names 17 cards that are not written yet. None of them stands on another unwritten card, so they can be written in any order. 7 of them are already among the first 92 cards of Volume 2; 10 are not, and gradient descent, which A4, A15 and G15 use, is card 292 of 359.

| Card of the algorithms book | Its place in the order | Used by |
|---|---|---|
| scan the row | card 1, Volume 2 | A17, A21 |
| recursion | card 3, Volume 2 | A5, A18, A27 |
| direct-address table | card 4, Volume 2 | A32, G2, G11, G14 |
| index arithmetic | card 5, Volume 2 | A21 |
| grid of boxes | card 10, Volume 2 | A1, A21 |
| monotone predicate | card 26, Volume 2 | A18 |
| amortized cost | card 39, Volume 2 | G10, G24 |
| priority queue | card 104, Volume 3 (not in the first 92) | A17, A26, G4, G21, G28 |
| sorted set | card 110, Volume 3 (not in the first 92) | G21 |
| sum of 1 to n | card 111, Volume 3 (not in the first 92) | G6 |
| inclusion-exclusion | card 158, Volume 3 (not in the first 92) | A31 |
| Pythagorean theorem | card 193, Volume 4 (not in the first 92) | A2 |
| Nim game theory | card 235, Volume 5 (not in the first 92) | A27 |
| rejection sampling | card 241, Volume 5 (not in the first 92) | A19 |
| law of cosines | card 291, Volume 5 (not in the first 92) | A2, G27 |
| gradient descent | card 292, Volume 5 (not in the first 92) | A4, A15, G15 |
| polynomial hashing | card 295, Volume 5 (not in the first 92) | G14 |

**Cards that lean on them.** Part A: A1, A2, A4, A5, A15, A17, A18, A19, A21, A26, A27, A31, A32. Part B: G2, G4, G6, G10, G11, G14, G15, G21, G24, G27, G28. A3, A6 and A7 are the first cards that stand on written material only.

**From System Design.** 13 of the map's links to that book are only analogies, and the cards stand without it. The true dependencies (G10, G18, G22, G24) need laws and rungs that are all written. What is not written is the planned Part 5, on serving a language model, which G24 leans on. Decision 4 settles that.

## 7. How big the whole book is

Pages are projected at the rates measured on the System Design sample: 9.2 pages for a law and 15.8 for a rung. A card beside the ladder is assumed to be as long as a law. A card that is only mapped is assumed to take 3 pages.

| Part | Cards | Pages in full |
|---|--:|--:|
| Part A, AI (13 laws, 12 rungs, 7 beside the ladder) | 32 | 374 |
| Part B, Gen AI (13 laws, 12 rungs, 4 beside the ladder) | 29 | 346 |
| Front and back | | 16 |
| The shelf of seven facts | | 8 |
| **The whole book** | **61** | **about 744** (about 207 if only mapped) |

The cards reuse a great deal. 58 of the 61 pull in a program, a picture or an argument from the older books: 24 from both, 34 from the algorithms book only. Three are written whole, with nothing pulled in: A12, G17 and G29.

## 8. What is left out on purpose

- **The 200 derivable blocks.** The book derives them from the keep list. They are not cards.
- **Differential privacy and the cause-and-effect block.** See section 4.
- **The 21 items that cannot be measured.** A registry job: place them, then count again.

## 9. Decisions for you, each with the default I will follow

1. **One book or two.** Default: one book in two parts, AI and then Gen AI, as the map has it. The map names Part A cards in four places of Part B: G15 on A32, G17 on A20 and A22, G18 on A13, G19 on A8.
2. **Depth.** Default: every card in full, as in the System Design book (about 744 pages). The alternative is to map each card to the two older books and to outside reading (about 207 pages). You have said that intuition is the main goal, so I read that as in full.
3. **The 17 borrowed cards.** Default: write them first, as a bridge between System Design and this book. Seven are already in the first 92 of Volume 2; the other 10 move up. The alternatives are to let each AI card carry a short copy of what it borrows (the same teaching twice) or to wait until Volume 5 of the algorithms book.
4. **Serving a language model.** Default: the arithmetic is written here, in G24, and the planned Part 5 of the System Design book is dropped. The design "Serving a model under load" in that book points here.
5. **Reused programs.** Default: kept once in a shared file for the book and called from the cards, not copied into each card.
6. **Same numbers in Java and Python.** Default: rounded prints, one shared integer generator, and toy sizes for G17 and G18 so that both run with no outside library.
7. **The five concepts with no card, and the 56 loose ones.** Default: the five as in section 4; the loose ones are named in the card lines before A1 is written.

## 10. What these numbers do not say

- **The link from concept to card is a judgement.** The 56 loose fits decide most of the open count. That is why the first small job is to name them.
- **Open does not mean easy.** An item is open when its concepts have a card. It may still need an insight that no card names.
- **The page counts are projections.** Cards in this book carry programs in two languages and a toy model, so a rung may run longer than a System Design rung.

