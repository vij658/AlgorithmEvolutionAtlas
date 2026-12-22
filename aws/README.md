<!-- V2 · 2026-12-22 09:06 CST -->
# aws/ : the inputs folder for the AWS Atlas

Everything we hold about learning AWS and system design on AWS, in one place, so it can be ported later. The Atlas built from it is in `../aws-atlas-2.0/`.

## What is in git

This repository is public. On 2026-12-22 at 09:04 the owner decided, in chat, that his plans and course material go into it. He had been told that the repository is public, that a push cannot be fully undone and that the course-companion pages come from a third-party course. So everything in this folder is in git and public:

- this file and `INPUTS.csv`, the index of every input, its owner and where it lives;
- `keep-local/` (the name is kept so old notes still match; it is no longer local only): the owner's own writing (`series/`), course-companion pages derived from a third-party course plus a personal plan note (`course-companion/`), and a small starter kit (`hands-on-starter/`).

Public AWS pages (exam guide, post-event summaries, Builders' Library, pillars) are still referenced by link in `../aws-atlas-2.0/data/sources.csv`, never copied. The rights to the course-companion pages are the owner's to weigh. He may later make the repository private or ask for the folder to be removed; a later removal does not remove copies already taken.

Rule for the Atlas: its own pages stay in our own words. What the Atlas learns from an input is rewritten, with a source row, and that rewrite is what goes into `../aws-atlas-2.0/`. A job reads `keep-local/` only if its card says so, and never copies text from it into `../aws-atlas-2.0/`. The personal plan note feeds schedules only, never the Atlas.

## Registering a new input (same four steps as the algorithm Atlas)

1. Add a row to `INPUTS.csv`: what it is, who owns it, `public_ok` yes or no.
2. Extract what it teaches into rows in `../aws-atlas-2.0/data/` (sources, facts, designs) with a script or by hand, in own words.
3. Crosswalk: link each row to the axiom or block it supports.
4. A person checks a sample before the row counts.

Unknown is not zero: an input that does not cover a topic says unknown about it.
