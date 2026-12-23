<!-- V1 · 2026-12-23 09:35 CST -->
# Lead read of the drills: DR-001 to DR-372 (243 drills)

This is the lead's own newcomer read of the whole drills table (data/drills.csv): 243 rows, read in four runs (DR-001 to DR-024, DR-025 to DR-099, DR-101 to DR-171, DR-300 to DR-372). It is NOT an independent read: these rows passed through the lead's hands, and the seats V4 and V5 had already read drills, so any later Duet reader report (the seat C5 audit, for one) is a second opinion and only its report file may be folded. The reader is a newcomer who has met nothing else. The title must say what is worked out; every number the sum needs must be in the title, the givens or the note; every letter must be explained; a note must not say something the sum does not do; a title stays at 14 words or fewer and a note at 30.

Every sum holds. The checker already recomputes each stored answer from its expression, and the lead also recomputed, in code, every figure that a note states in words (more than fifty: the 16,700 requests of DR-106, the 1,000 TB of DR-079, the 812 of DR-169, the 138.24 ms budget and the 66.04 percent of DR-331, the 25 and 37.5 of DR-332, the 270 machines and the 26 more of DR-348 and DR-349, the burn rates of 100 and 1,000 of DR-350 and DR-351, the 160 of 263 minutes of DR-368, the limits of the nine "what if" drills DR-364 to DR-372, the 61 shards of DR-372, and the rest). None was wrong.

One row was cut off: DR-155. Its note held a comma that was not inside quotes, so the table read the row as ten cells instead of nine, and the reading edition showed the note as the four words "At worst: the checks" and nothing more (in every edition since the drill went in). The note is rewritten in plain words and is now quoted. A scan of every table in data/ found no other row with the wrong number of cells. Because the checker did not look for this, `check` now fails on any row whose cell count differs from its header (tools/awscheck.py V12, tested on made-up rows with one cell too few and one too many).

Fifteen more rows needed a change, all to a title or a note (no given, expression, answer or unit changed). Kinds: FORMAT 1, WRONG 1, AMBIGUOUS 2, OPAQUE 1, LETTER 4, REFERENCE 1, MISSING 6.

Drill | Kind | What a newcomer meets | What was done
DR-155 | FORMAT | the note stops after four words | rewritten and quoted: at worst the checks (30 s) then a full lifetime (60 s); on average about 25 s of checks plus 30 s of lifetime
DR-151 | WRONG | the note says each surviving zone must carry the peak; the surviving zones carry it together (18 machines is 6 a zone, 12 left after a zone is lost) | note fixed, and the letter z spelled as zones
DR-021 | AMBIGUOUS | the note says retries while the given says tries; three retries would be four tries and 64 times the load, not 27 | note says three tries at each call
DR-084 | AMBIGUOUS | the title "two of 10 claims" reads as one chosen pair (1 in 40); the sum is the chance that at least two clash | title says at least two
DR-154 | OPAQUE | the title is right (it matches the block page) but the rate and the lag are not in words | note says the other Region writes 0.1 a second and each write takes 1 s to arrive
DR-030, DR-076 | LETTER | the notes use D for the distance and nothing defines it | notes say the distance in km divided by 100; DR-076 also gives its 15 ms
DR-055 | LETTER | the note ends with one over s | it says one over the locked share, 20 times
DR-041 | LETTER | the given inv_n is never explained (the checker allows only a number or a name as an exponent, so one over 100 has to be a given of its own; the S3 report had flagged this) | note says it is one over the 100 calls
DR-363 | REFERENCE | the title says that budget, which is the one of the drill above it | title names the 99.99 percent year budget
DR-103 | MISSING | the ten machines are only in the givens | in the title
DR-165 | MISSING | the note says the objective and the 30 minutes are only in the givens | note says the 30 minute target
DR-153 | MISSING | the 5 ms window is only in the givens | in the note
DR-081 | MISSING | the 300 distinct words a document are only in the givens | in the note
DR-095 | MISSING | the write rate is called invented but never given | note gives 50 writes a second
DR-003 | MISSING | uploads a day is not said | note says it

Verdicts: 227 of the 243 drills are ok as written, 16 were changed (small), none needed more.

Left alone on purpose. Titles that point back to the row above (DR-014 in that fleet, DR-066 that setup plan, DR-131 that copy, DR-137 that backlog, DR-308 that load) read fine in the order of the list, so they stay. The catch-up sum is tagged Q03 in DR-020 and Q04 in DR-088 and DR-131; that is a judgment about which axiom a reader should meet first, not a mistake. Notes that name a rung (AR-00 to AR-11) mean the ladder pages. The answer column prints long decimals as stored; the checker holds each to its tolerance.

For a later reader of drills: look first for a number that lives only in the givens, a letter that nothing explains, a title that says "that" about a row that is not just above it, and any cell with a comma that is not in quotes.
