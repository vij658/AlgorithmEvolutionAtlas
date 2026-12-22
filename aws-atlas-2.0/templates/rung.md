<!-- V1 · 2026-12-22 09:33 CST -->
<!-- Template for one rung page (text/rung-AR-NN.md). A rung is one design of the growing product, the number where it stops working, and the blocks that fix it. The checker holds every page to this shape. Delete these notes. Model page: text/rung-AR-00.md. 400 to 900 words, aim for 550 to 750. Never write the letters of a web address (the check looks for them), and no quotation of 16 words or more. -->
# AR-NN · Name of the rung

## How we got here

Two or three sentences. The design the reader already has, the force that now binds (load, data, availability, failure, distance, change or cost) and the number that triggered it. For the first rung, the product and why one machine is the right start.

## The design

What the system looks like now, in plain steps a reader could draw. Name every block of this rung's `adds` list by its id (`B-...`) once, each with the job it does here in a clause. A block that is not needed yet stays out; one that was added earlier is named only when it matters.

## The numbers

Say in a plain word that these figures are assumptions of the walk, not facts about AWS. Show each sum in the line (rate = users x calls / 86,400), then the breaking point from `data/rungs.csv`. Name the drills that do the same sums (`DR-3xx`) or start a line with `proposed:` and write the expression out.

## What breaks next

The limit that ends this design, with its axiom id (Q01 and so on, one of the axioms of the row), and the new trouble that the fix brings. Finish by naming the next rung (`AR-NN`).

## Alternatives and skips

Two or three bullets. For each: the other thing you could have done at this point and the scale at which it wins, or the kind of system that skips this rung and why.

## Referee

Name the class in `referee/` that recomputes the numbers, or write `none: cited`.

## Story

Optional. A real event, one or two sentences, labelled `[label: documented]` with `[src: source ids]` (sources that were read), or `[label: independent]`, `[label: folklore]`, `[label: unknown]`. Leave the section out otherwise.
