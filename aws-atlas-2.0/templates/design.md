<!-- V3 · 2026-12-21 21:46 CST -->
<!-- Template for one design walkthrough (text/design-<id>.md). A design is built the way the layers are: one machine first, then each pressure in turn. The checker holds every page to this shape. Delete these notes. Model pages: text/design-DS-001.md and text/design-DS-002.md. 500 to 1500 words, aim for 1000 to 1300. -->
# DS-id · Title of the design

## The ask

The prompt in the reader's words, then the numbers that matter as short bullets, each worked out in the line (rate = users × actions / 86,400). Peak rate, data size, the response time that is acceptable, what must never be lost, the failure that must be survived. Finish with `DR-0xx` (an existing drill that does the same sum) or a line that starts `proposed:` with the expression written out.

## Version 1: one machine

The simplest design that works for ten users, in two or three sentences. Then say which number breaks first and why.

## Then, one pressure at a time

Three to ten steps, each with this exact heading and these four lines, in this order, as four lines of one paragraph:

### Step 1 · Short name of the step

**Pressure.** What breaks now, with the number.
**Block.** The block ids that answer it (`B-...`, real ones) and the rule in one line. At least three different blocks across the whole design.
**Cost.** What the new design pays for it, and the new way it can fail.
**Next.** What this opens up.

Order the steps as the layers do: many machines, copies, splits, time, failure, agreement, operation. Skip what the ask never needs; say so in the last Next line.

## The finished picture

A table with three columns (requirement, block, AWS pointer) and at least three rows, then two or three sentences on how the design behaves when the worst expected failure happens.

## Alternatives not taken

Two or three bullets. For each: the single reason it loses here, and the scale at which it would win.

## The six lenses, one line each

One bullet each for Operational excellence, Security, Reliability, Performance efficiency, Cost optimization, Sustainability.

## Referee

Name the referee classes behind the rules used (a file in `referee/`), and say which sums are only proposed. Or write `none: cited`.

## Story

Optional. A real event that shows the failure this design guards against: one line with its outage id (`OU-0xx`, status read) and `[label: documented]` or `[label: independent]`. Leave the section out otherwise.
