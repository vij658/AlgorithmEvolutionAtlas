<!-- V1 · 2026-12-21 20:08 CST -->
# B-infra-as-code · Infrastructure as code

Layer 8 · level 1 · lenses: ops · keep or derive: KEEP

## The pressure

A design that runs in two Regions, three stages and several accounts has every resource many times over. Fifty resources in six environments are 300 things set by hand, and every manual setting is a chance for two copies that should match not to.

## The block

**Picture.** A recipe card instead of a cook's memory: the same card, followed the same way, gives the same dish in any kitchen.

**Rule.**
- every resource is described in files kept in version control
- changes are reviewed, checked and applied by a tool, never by hand
- the tool compares what is running with the files and reports the difference (drift)

**Cost.** Learning the tool, slower one-off fixes, and a template that can itself be wrong in every environment at once.

**Breaks when.** Someone fixes production by hand during an incident. The next apply silently undoes the fix, or the drift stays hidden until a Region is rebuilt from files that no longer match.

**Unlocks.** B-safe-deploy, B-capacity-planning.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Every action is an API call (M05), so a file of calls can rebuild the system. Copies built the same way fail the same way, which makes the template itself worth reviewing like code.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: CloudFormation (templates, stacks and drift detection), AWS CDK (templates written in a programming language), AWS Config (records resource settings over time).

## In numbers

proposed: resources = 50, environments = 6; resources × environments = 300 settings to keep in step.

## Referee

none: cited. The block rests on M05; no class tests it.
