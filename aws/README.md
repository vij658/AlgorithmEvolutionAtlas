<!-- V1 · 2026-12-21 18:08 CST -->
# aws/ : the inputs folder for the AWS Atlas

Everything we hold about learning AWS and system design on AWS, in one place, so it can be ported later. The Atlas built from it is in `../aws-atlas-2.0/`.

## What is in git, and what is not

This repository is public. So this folder has two parts:

- **In git (public):** this file and `INPUTS.csv`, the index of every input, its owner and where it lives. Public AWS pages (exam guide, post-event summaries, Builders' Library, pillars) are referenced by link in `../aws-atlas-2.0/data/sources.csv`, never copied.
- **Not in git:** `keep-local/`. It holds the owner's own writing, a set of course-companion pages derived from a third-party course, a personal plan note and a small starter kit. This clone keeps it out of git with a local exclude rule, and the owner receives it as a zip. It goes to a private repository when there is one, and only then.

Rule: private material never enters a public file. What the Atlas learns from an input is rewritten in our own words, with a source row, and that rewrite is what goes into `../aws-atlas-2.0/`.

## Registering a new input (same four steps as the algorithm Atlas)

1. Add a row to `INPUTS.csv`: what it is, who owns it, `public_ok` yes or no.
2. Extract what it teaches into rows in `../aws-atlas-2.0/data/` (sources, facts, designs) with a script or by hand, in own words.
3. Crosswalk: link each row to the axiom or block it supports.
4. A person checks a sample before the row counts.

Unknown is not zero: an input that does not cover a topic says unknown about it.
