<!-- V1 · 2026-12-21 18:24 CST -->
<!-- Template for one design walkthrough (text/design-<id>.md). A design is built the way the layers are: one machine first, then each pressure in turn. -->
# DS-id · Title of the design

## The ask

The prompt in the reader's words, then the numbers that matter, each worked out (`DR-0xx` drills, or the expression written out). Peak rate, data size and growth, the response time that is acceptable, what must never be lost, the failure that must be survived.

## Version 1: one machine

The simplest design that works for ten users. Draw it in words. Then say which number breaks first and at what size of load.

## Then, one pressure at a time

For each step, the same four lines, using blocks that exist (`B-...`):

1. **Pressure.** What breaks now, with the number.
2. **Block.** The block that answers it, by id and name, and the rule in one line.
3. **Cost.** What the new design pays for it, and the new way it can fail.
4. **Next.** What this opens up.

Order the steps as the layers do: many machines, copies, splits, time, failure, agreement, operation. Skip a layer the design never needs; say why in one line.

## The finished picture

A table: requirement, block, AWS service pointer. Below it, three sentences on how the design behaves when the worst expected failure happens.

## Alternatives not taken

Two or three. For each, the single reason it loses at this scale, and the scale at which it would win.

## The six lenses, one line each

Operational excellence, security, reliability, performance efficiency, cost optimization, sustainability. Say what this design does about each, or that it ignores it and why.

## Referee

The sizing expressions and drills the checker recomputes, and the referee classes behind the rules used.

## Story

If a real event shows the failure this design guards against, one line with its outage id (`OU-0xx`) and the label `[label: documented]`. Otherwise leave it out.
