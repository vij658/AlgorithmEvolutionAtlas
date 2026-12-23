<!-- V1 · 2026-12-23 09:40 CST -->
# Lead read of the small tables: layers, lenses, exam tasks, architecture types, rungs and outages

This is the lead's own newcomer read of the six small tables behind the reading edition: data/layers.csv (10 rows: the eight layer stories plus the axiom row and the design row), data/lenses.csv (6), data/exam-tasks.csv (14), data/families.csv (24 architecture types), data/rungs.csv (12 rungs) and the wording of data/outages.csv (18 rows; the seat V6 checked their facts against the sources, so only the wording was read here). It is NOT an independent read: the lead wrote most of these rows, so any Duet reader report on them is a second opinion and only its report file may be folded. The reader is a newcomer who has met nothing else: every letter and sign must be explained, every figure must be one that the line itself or its drill gives, and a sentence must have a clear subject.

What held. Each layer story names the blocks of its layer (12, 9, 13, 11, 13, 12, 9 and 11; the checker flags a block that a story leaves out and an id that does not exist). The exam tasks carry the four domain weights 30, 26, 24 and 20. The 24 types fall in four groups (topology 10, split 3, flow 6, state 5) and every rung that a type enters at exists. Every figure on a rung was recomputed from its drill and holds: 219.47 MB a user a year and 3,645 users; 0.997 and 2.2 hours a month; 183,829 and 207,360; 0.999695 and 2.67 hours a year; 1,685,985; 1.99 and 2.97 percent and 3,371,970; 312,000 users, 211 machines and a failure every 4.7 days; 7.7 percent; a failover every 11 days; 10 cells and 10 percent; 80 ms and 320 ms; 1,329,230 and 4,320,000; 0.999995 and 2.8 minutes. The 18 outage dates agree with the dates in their titles.

Three rung lines needed a change, all in the limit column of data/rungs.csv. The edition shows that column only for a rung that has no page, and all twelve rungs have pages (the page of AR-05, for one, says that S is the number of calls), so the edition does not change; the table lines are fixed so that the CSV, or a rung that loses its page, shows no gap:

Rung | Kind | What a newcomer meets | What was done
AR-02 | GRAMMAR | the sentence ran "costs 0.376 core-seconds per user-day and 2.4 core-seconds a second at the planned 60 percent covers 183,829 users", so nothing clearly does the covering | split in two: the cost per user-day, then the 2.4 core-seconds a second planned at 60 percent that cover 183,829 users at the peak
AR-04 | MISSING | the line gave the disk and the row size but not the number of users where the disk fills, which AR-00 does give for its disk | now says the disk is full after a year at 1,685,985 users
AR-05 | LETTER | the chance of a slow feed load was 1 minus 0.99 to the power S and nothing says what S is | now says to the power of the shard count

Verdicts: the 12 rungs 9 ok and 3 small (AR-02, AR-04, AR-05); the other five tables ok as written (72 rows).

Left alone on purpose. The limit of AR-06 is one dense sentence with six figures, but the rung page explains each and the ladder referee recomputes them. All fourteen exam tasks are marked partial, which is honest. The outage lessons use words such as cell, control plane and latent bug that the blocks of layers 6 and 8 explain.

For a later reader of these tables: look first for a rung line that gives a limit without the number of users where it bites, a letter that nothing explains, and a sentence with two verbs and no subject.
