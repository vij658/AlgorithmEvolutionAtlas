<!-- V1 · 2026-12-22 00:21 CST -->
# Job AD4: a second reader for the design walkthroughs DS-030 to DS-034 and DS-058 to DS-067

ALLOW: duet/verify/*.md

## Why

A design walkthrough teaches by numbers: a rate becomes a size, a size becomes a number of machines, and each step names the block that answers the pressure. The audits A1 to A3 found three real number errors in the 89 block pages within minutes; the 100 design walkthroughs have never had a second reader for their numbers. You are an independent second reader with a calculator: recompute, and do not trust a number because it sounds right.

## Pages

In order, `text/design-DS-NNN.md` for DS-030 to DS-034, then DS-058 to DS-067 (15 pages). AD1 and AD2 read the pages before these and stopped at the owner's $499 mark; read their tables `duet/verify/AD1-designs.md` and `duet/verify/AD2-designs.md` first, so you know which kinds of mistake were found (a block used backwards, a percentage that does not follow, a figure no step sizes). The credit may run out while you work, so the order matters: do not skip ahead. Do not start before the refill on Tue 2026-12-22 13:00 CST.

## For each page

1. Read the page. List every number that is worked out or implied: sums, products, ratios, percentages, probabilities, powers of two, unit changes, "N times as many", sizes in bytes, rates times durations.
2. Recompute each one with `python3 -c` and keep the line you ran. Rounding (1.4 against 1.41) is fine: say nothing. A real mismatch, or a sentence that does not follow from its numbers, is what you report.
3. For every block id in a `**Block.**` line run `python3 -I tools/awsatlas.py show B-id` and read its Rule. The step must use the block for the job the block does, with the numbers its rule gives. A step that gives a block a power it does not have is `misuse`.
4. Does each `**Cost.**` follow from the step's numbers, and does each `**Next.**` name the pressure that this cost causes? Do the numbers in "Version 1: one machine" and in the finished picture agree with the scale in `data/designs.csv`?
5. Give one verdict for the page: `ok` (every number recomputed and agrees), `fix` (a wrong number: say which, the right value and the python line), `misuse` (a block used for what it does not do: say which step and block), `weak` (a sentence that does not follow from its numbers) or `unread`.
6. Other seats check the Fact lines (F-ids): do not check them here. Do not change any page.

## Output

One file, `duet/verify/AD4-designs.md`. Its first line is `<!-- V<n> - date time CST -->` with a real Chicago time (`TZ=America/Chicago date '+%Y-%m-%d %H:%M'`); raise `n` every time you change the file. Then a table with the columns `page | numbers checked | verdict | what differs | the python line or one line on why`, one row per page, and a last line `counts: ok N, fix N, misuse N, weak N, unread N`. Never copy a sentence of a page and never quote 16 words or more. No URL anywhere in your file.

## Done when

Every page named above has a verdict, `check` prints `CHECK PASSED`, and `/tmp/unsure.txt` has one line for each page that is not `ok`: `design | DS-nnn | what is off | what the page should say`. Push a checkpoint after every six pages (`finish AD4`, then `start AD4`), because the credit order in `LEAD-ORDERS.md` can stop you at any moment; then run `finish AD4`.
