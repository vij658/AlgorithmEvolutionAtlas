<!-- V1 · 2026-12-23 10:10 CST -->
# Lead read RP1: the twelve rung pages of chapter 2, read as a newcomer

This is the lead's own read, not an independent one. It covers the pages `text/rung-AR-00.md` to `text/rung-AR-11.md`, which no earlier newcomer read had reached. For each page the question was the same: can a reader who has only the pages before it follow every line, and does every figure hold?

## Figures

Every figure the twelve pages state was added up again, 96 sums in all, by a small script written for this read and kept out of the repository, using the model's own inputs and a different order of working from the page: availability products, minutes of downtime, shard and server counts, retry storms, majorities, burn rates, round trips, machine counts, the monthly sum, the quota month and the game-day shares. Result: 96 checked, none different. The existing tool `duet/lead-tools/ch2-figures.py` lists the few numbers that are not in the model (such as 5,620 calls, 4.32 minutes, 89 percent, 2.01); each is derived on its own line, and each was added up again. The ladder referee `ArLadder` guards the same sums and was run again after the changes: 106 classes, 0 failing.

## What was changed

Ten pages changed and two (AR-00 and AR-04) did not. The issues are of the kinds the earlier reads found.

- **A claim larger than its source (AR-01).** Four nines of availability was described as hours a year out of reach. It is about 53 minutes (0.0001 of 525,600), and the line now says so with the sum.
- **Figures that lived only in the givens (AR-02, AR-06, AR-11, AR-09).** AR-02 gave the product of two pair terms without saying why each is squared or why one of them is 0.001999. AR-06 gave the shard limit without the cores, the planned load and the peak. AR-11 added 2 × 10 × 12 and 2 × 10 × 15 without saying what they count. AR-09 used a cell figure that lived only in a drill. Each now says where it comes from.
- **A letter or word never said in plain words (AR-03, AR-05, AR-07, AR-08).** A letter standing for the hit share on AR-03 is now the word. AR-05 now says that a feed load calls every shard and names the inequality behind its logarithm line. AR-07 says what the letter S counts in its referee note. AR-08 says what a term and a lease are.
- **Figures that were invented but not marked (AR-10).** The 90 seconds to move and the recovery times of the ladder are now labelled as invented and rough.
- **Small wording faults.** A fragment ("the plainest leader and followers"), a drill id as the subject of a sentence, a cryptic what-if line (AR-02, AR-06), a skip line that named a wait instead of the rung, and a "row" that did not say which row.

## Left alone on purpose

`ceil`, `floor`, `ln` and `hash mod` are shown by a worked example on their lines. Fact ids in brackets act as references on every page. The few carets on AR-05 and AR-07 were there already. The three-tier wording on AR-02 is the name of the type.

## Sizes

The checker allows 400 to 900 words. AR-02 and AR-06 now stand at 900, AR-11 at 899 and AR-03 at 897, so a later edit to those four must not add words. The wording was tightened on AR-02 and AR-06 to make room.

## Checks after the changes

`check` passes, `overlap.py` passes, the referee shows 106 classes with none failing, and the scans for web addresses, dollar signs and the private word list show 0 on the changed pages. The rows of `data/rungs.csv` stay drafted: a second reader has not read these pages.
