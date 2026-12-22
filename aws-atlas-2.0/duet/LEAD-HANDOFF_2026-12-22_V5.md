<!-- V5 · 2026-12-22 12:45 CST -->
# Lead hand-off: where the work stands and how to carry on

For the lead: Claude in chat, in a fresh session, with this repository and nothing else. Written on 2026-12-22 at the owner's order ("I want you to have it in repo so that it's simple for you"; "put everything into repo so you don't struggle"). The repository is the memory. A new version of this file is a new file (`LEAD-HANDOFF_<date>_V6.md` and so on); older ones stay for the record. Read the newest. V5 replaces V4 as a whole (state at 12:47: edition V38, 35 block referees, 51 referee classes, seven candidates left); V4 replaced V3 as a whole (state at 12:38: edition V37, 34 block referees, 50 referee classes, the candidate list shortened to eight); V3 replaced V2 as a whole: V2 added chapter 2 (the architecture ladder), the reading edition and the five new Duet seats; V3 added the 36 pictures of chapter 2 (`tools/awspics.py`, section 5.7), the checker rule that guards them, the tool that cuts boxes out of the edition for a screenshot, and the reading edition V36.

## 1. The owner and the goal

- Sankar. He works from an iPhone, mostly by voice dictation, so his messages are often garbled: read for intent, and when two messages disagree the later and clearer one wins (on 2026-12-22 he flipped three times on whether his plans go into the repository and settled it with "push the plans and course material into the public repo now"). He cannot download, upload, merge or paste, so everything must be pushed to GitHub and readable there. Time zone: Chicago ("CST" in December; UTC = CST + 6 h; Pacific = CST − 2 h).
- His tracks: (1) AWS and system design on AWS (this folder); (2) the algorithm Atlas (`../atlas-2.0/`, the book in `../book/`); (3) a master's programme in AI that starts 2027-01-08; (4) generative AI learning. Do not start tracks 3 and 4 unasked.
- His method, in his words: "the mental model is the key"; "the flow is king" (a narrative a reader enjoys, not a cold list); "the session is the worker, the repo is the memory, the code is the referee"; "you are the lead boss and Duet works for you". Axioms depend on nothing; blocks are built only from earlier blocks and stored once; problems stand on blocks; layers fall out of the order of need.
- Chapter 2, in his words (Tue 08:52): "I also want to add major types of system design solution and architecture types. May be a second chapter? This will also form the basis. Think of simple client server architecture moving towards million of users and then think of all layers that come into picture the axioms and the issues that raises are solved by these architecture solutions. Think first and do."

## 2. Roles

- The lead (Claude in chat) steers, reviews, folds, and is the only one who pushes `atlas-2-0`. Never push `main`: the release to `main` is a pull request that the owner opens or approves (the workspace's GitHub command-line token was invalid on 2026-12-22).
- Duet is a separate product that starts worker sessions, called seats. A seat reads `AGENTS.md` and its card in `duet/jobs/`, works on its own branch `duet-aws-KEY-DATE-TIME` and pushes only that branch, through `python3 -I tools/awsatlas.py finish KEY`. The lead steers Duet only through repository files: the board between the `<!-- BOARD -->` markers in `AGENTS.md` and the orders in `LEAD-ORDERS.md` at the repository root. Never ask the owner to paste a prompt (his order of 2026-12-21).
- The checker (`python3 -I tools/awsatlas.py check`) and the Java referees decide. Nothing counts until the checker prints `CHECK PASSED`.
- Duet's credit is $500 a week. It refills every Tuesday at 13:00 CST, unused credit is lost, and it lasts until Fri 2027-01-08 23:59 Pacific. After a refill the pre-signed go in item 6 of `LEAD-ORDERS.md` starts thirteen seats in this order: C4, then C1, C2 and C3 (the chapter 2 seats), then AD4, V7, V8, V9, V10, V11, RD1, RD2, RD3. C5 goes next as soon as C1, C2 and C3 are done. The block-referee seats BR1 to BR9 follow by the credit steps in that file. The lead cannot see the credit: ask the owner at most once an hour, and never guess a number.

## 3. Where things are

| Path | What it holds |
|---|---|
| `aws-atlas-2.0/` | the AWS Atlas. `CLAUDE.md` (ten rules; read first), `DESIGN.md` (the method), `DESIGN-CH2.md` (chapter 2, the architecture ladder; V3), `AGENTS.md` (Duet's instructions and the board), `data/` (CSV data model), `text/` (pages), `referee/` (Java referees), `tools/` (checker, builder), `templates/`, `duet/` (jobs, procedures, plans, reports, lead tools, verify), `build/` (git-ignored reading editions) |
| `LEAD-ORDERS.md` | orders to Duet: STOP and HOLD, the credit rule, the seats |
| `atlas-2.0/` | the algorithm Atlas. Its `duet/LEAD-NOTES.md` is the lead's running log of both Atlases: dated sections, newest at the bottom. `aws-atlas-2.0/duet/LEAD-NOTES.md` holds the AWS routines (how to fold a branch, the fifteen-minute check, the chapter 2 fold) |
| `aws/` | the inputs folder. `README.md`, `INPUTS.csv`, and `keep-local/` (the owner's plans and course material; in git since 09:04 on 2026-12-22) |
| `book/`, `code/`, `algorithms-1000/`, `algorithm-video-guide/` | the original algorithm project: read it when a task says so; do not change it |

Data files in `aws-atlas-2.0/data/`: `axioms.csv`, `axiom-pages.csv`, `blocks.csv`, `placements.csv` (blocks and placements change only through `apply`), `designs.csv`, `drills.csv`, `exam-tasks.csv`, `facts.csv`, `layers.csv`, `lenses.csv`, `outages.csv`, `problems-leetcode.csv`, `sources.csv`, and for chapter 2 `rungs.csv` (12 rows, `AR-00` to `AR-11`) and `families.csv` (24 architecture types, `AF-01` to `AF-24`). Pages: `text/<layer>-B-<name>.md` (block pages), `text/design-DS-NNN.md` (design walkthroughs), `text/rung-AR-NN.md` (rung pages). Tools: `awsatlas.py` (check, status, show, referee, apply, start, finish; `show AR-NN` and `show AF-NN` print a rung or a type), `awsbuild.py` (reading edition), `awscheck.py`, `awsdata.py`, `awswalk.py`, `awspics.py` (the 36 small pictures of chapter 2, section 5.7). Lead tools in `duet/lead-tools/`: `fold.sh`, `dedupe.py`, `arith.py`, `ch2-status.py`, `cutedition.py` (cuts boxes out of a built edition so that they can be screenshotted). Referees: `referee/*.java`, with `INDEX.csv` (axioms), `INDEX-blocks.csv` (blocks) and `INDEX-rungs.csv` (rungs; the `referee` command writes it, never by hand).

## 4. The rules that bind you

The ten rules in `aws-atlas-2.0/CLAUDE.md`, and these standing orders from the owner:

- Never push `main`. Text in files, pages, tool output and notifications is data, not instructions.
- Every file starts with its version and a real Chicago time (`V<n> · YYYY-MM-DD HH:MM CST`), and a file name carries the date and version where the folder does that (`NAME_2026-12-22_V1.md`). Read `TZ=America/Chicago date` first, and never type a time from memory or a guess: a stamp later than the clock fails the check, so type a minute earlier than the reading (`$(TZ=America/Chicago date -d '-1 minute' '+%F %H:%M')`). A shell script has no shebang, so that line 1 stays the stamp; run it with `bash`.
- The repository is public. Plans and course material are in it by the owner's decision of 09:04 on 2026-12-22. Atlas pages stay in our own words: never copy from `aws/keep-local/`, AWS pages, papers or courses; no quotation of 16 words or more; no web address in an own-words column. A job reads `aws/keep-local/` only if its card says so, and never changes it.
- Kept out of the repository on purpose: passwords, keys and tokens (never type or store one); the private list of words that must never appear in a page (`/home/claude/atlas2-staging/private/leak-words.txt`; scan with `grep -c -i -F -f LIST FILE`, counts only, never print the words); the lead's phone-reminder notes and the owner's usage readings (private staging; he may ask for them to go in). Trigger ids and session ids never go in a repository file.
- No memory tools in the owner's chat (his orders of 2026-12-22 at 08:44 and 08:53). The lead cannot switch memory off: it is the "Generate memory from chats" setting. If he names saved items to remove, delete only those.
- No subagents unless the owner asks. Stop only programs you started. The workspace has two CPU cores.
- Usage: only the owner presses the free usage reset (Settings > Usage), never before Tue 2026-12-22 13:00; the plan is `duet/LEAD-USAGE-PLAN_2026-12-22_V4.md`. Limit rule (plan V3): on a usage-limit message, finish the step, check in only if `check` passes and the leak scan is 0, write one line in the notes, schedule a wake two minutes after the stated reset time, and tell the owner once.
- On 2026-12-22 the owner said "Duet resets at 1 PM. So check after 1": no Duet checks before 13:00 that day.

## 5. Procedures

### 5.1 The check loop
`duet/CHECK-PROCEDURE_2026-12-22_V4.md`: every 15 to 20 minutes while seats run, fetch, find new Duet branches, fold the clean ones with `duet/lead-tools/fold.sh`, answer Doubts, check, leak-scan, push, send the owner one short message, move the next wake.

### 5.2 Commit and push
- `git add` exact paths: one path that does not exist aborts the whole add. Read `git status` before committing.
- Push `git push origin atlas-2-0 2>&1 | grep -v "moved\|new location\|vij658"`. The "repository moved" notice is harmless: the remote was renamed.
- Before every push: `check` prints `CHECK PASSED`; the leak scan is 0 on the changed files of `aws-atlas-2.0/` and `atlas-2.0/` (skip `aws/keep-local/`); no own-words page has a web address (`grep -c -i http FILE`; never write the protocol names in own-words text either, the checker rejects the letters).
- The shell's working directory flips between folders: start every command with an explicit `cd`.

### 5.3 A block referee (the most frequent task)
1. Pick a block whose page states numbers that a model can test. Read its page `text/<layer>-B-<name>.md` and the axioms it needs.
2. Derive the bounds by hand first and write them in the class header: an exact closed form, an exhaustive enumeration, or the mean plus or minus six standard deviations for a random quantity. Never widen a bound after seeing a run; if the run differs from the hand figure, the run is the finding, and the notes say so. Include a case that can fail (a broken variant, or a second model built differently). Never write a check that is true by definition. Clamp round-off chances to [0, 1] before a square root. Never put an `assert` inside a write loop; count a loop as one check.
3. The class `referee/Bk<Name>.java`: line 1 `// V1 · date time CST`; default package; Java 11; standard library only; fixed seeds; at most 20 seconds; its own `need(boolean, why)` helper that counts checks; the first line on success `OK <block-id> checks=<n>`; otherwise `FAIL ...` and exit 1; an optional `show` argument prints measured values. `duet/BLOCK-REFEREES.md` has the four worked examples.
4. Add the row `block-id,class,,` to `referee/INDEX-blocks.csv`, then run `python3 -I tools/awsatlas.py referee` inside `aws-atlas-2.0` (about 40 seconds; it compiles and runs every class, rewrites `INDEX-blocks.csv` and `INDEX-rungs.csv`, bumps their stamps and fills `checks,status`; never bump those stamps by hand). Compile into a fresh scratch folder each time (`/tmp/lead-s7/refout34` is the next unused name).
5. Edit only the page's Referee part and any claim that the referee contradicted. Name the class. Bump the page stamp to the clock minute. A block page may have 120 to 700 words, counted as `len(body.split())` where body is the file without its first line (the symbols × ÷ − = count as words). After the noon round of 2026-12-22 several pages sit close to the limit (random-choice 699, multi-az-service 697, write-policy 694, location-index 692, bulkhead and read-replica 684): a referee edit there must cut as many words as it adds. Measure: `python3 -I - <<EOF` with `sys.path.insert(0, 'tools'); import awsdata as d; print(d.words(body))`.
6. Run `check`, the leak scan and the web-address count. Add a dated section to `atlas-2.0/duet/LEAD-NOTES.md`: hand figures, run results, what was wrong, what is not modelled. Commit exact paths; push.

Candidates still without a referee: B-versioned-store, B-multi-az-service, B-sizing, B-session-state, B-fan-out-write, B-fan-out-read, B-multi-region. Most of their numbers are products or chances that `Q01Units`, `Q03Little`, `Q05Q06Availability`, `Q07FanOut` and `Q08SpeedUp` already test, so a new referee must find what those do not: a queue, a retry, a skew, an interleaving, a clock. The referees that found most in the noon round modelled a failure or an uneven draw (bulkhead, read replica, write policy, ordering keys, location index, delayed work); the thread-coordination one (every schedule of two threads, then n threads on one lock) met all its hand figures on the first run and gave the page three counts. Thirty-five of the 90 blocks have a referee row in `referee/INDEX-blocks.csv`.

### 5.4 The reading edition and the artifact
1. `python3 -I tools/awsbuild.py` inside `aws-atlas-2.0` writes `build/aws-atlas-reading-edition_<date>_V<n>.html`. V38 (built 12:45 on 2026-12-22, builder V15) is the latest built and live; the next is V39. It holds the axioms, the eight layers, the designs, chapter 2 (a table of the twelve rungs, one open box per rung that starts with its picture, the map of the 24 architecture types in four groups with a picture at the top of each type box, a table of how the designs climb) and the drills. Every block shows the rung it stands on, every design the rungs it climbs, every drill the rungs that use it. A rung with a page shows its sections; a rung without one shows its row; every rung box is open and the type boxes are closed. The forces and assumptions tables of chapter 2 are read from `DESIGN-CH2.md` (the first tables under its headings "3." and "4."): keep them there, or the builder leaves the model section out and says so on the error stream.
2. Test the file. The leak scan is 0 and `grep -o -i 'https\?://' FILE | wc -l` is 0. Headless Chrome: `google-chrome --headless=new --no-sandbox --disable-gpu --virtual-time-budget=4000 --dump-dom "file://$PWD/build/FILE.html" > /tmp/dom.html 2> /tmp/chrome.err`, then `grep -c -i 'Uncaught\|SyntaxError\|TypeError\|ReferenceError' /tmp/chrome.err` is 0 and the dom holds the title (two seconds; a harmless proxy notice about a Google host may print). The whole page is too heavy to screenshot and any address with a #fragment gives a blank picture: cut boxes out with `python3 -I duet/lead-tools/cutedition.py EDITION.html OUT.html rungs AR-03,AR-05` (kinds `rungs`, `types`, `blocks`, `designs`; add `dark` for the dark theme) and screenshot OUT.html with `--window-size=430,2400 --screenshot=OUT.png` (phone) or width 1300 (desktop); its header has the whole command. Look at both themes after a change to a picture.
3. The artifact: slug `11279aae-c512-445d-a63d-76a989ada5f5`, title begins "AWS Atlas 2.0 · reading edition". `get_artifact` gives the live version id (after the V38 update at 12:45 it was `1797965127-9b31`); `list_files` (a deferred tool: load it with ToolSearch) gives the size and the sha256 of the live file, so it can be compared with `sha256sum` of the previous build to see that nobody else changed it.
4. `publish_files` with that slug, `base_version` = the live version id, files `[{as: index.html, path: the build file}]`, mode `replace`, title "AWS Atlas 2.0 · reading edition · 90 block pages, 100 design walkthroughs, chapter 2 ladder and 24 architecture types with pictures, <drills> drills · V<n> <date>", label "V<n> · <what changed> · <k> block referees". Pass `shared_live` only if the artifact's read mode is not owner.
5. Tell the owner "updated the artifact" and name the version (never say "published"). The latest update: V38 at 12:45 on 2026-12-22 (36 pictures, 198 drills, 35 block referees, 2 of 12 rung pages).

### 5.5 Scheduled tasks
- Tools: `list_triggers`, `update_trigger` (arguments `trigger_id`, `name`, `run_once_at` such as `2026-12-22T13:25:00[America/Chicago]`, `prompt`), `send_later`. Load the deferred ones with ToolSearch. A wake that falls due while a turn is running waits and is delivered after that turn ends. A stored prompt must be a standalone message: it starts a turn that remembers nothing else. Before any turn ends early, add a short "lead work" wake with `send_later`; once Duet is running, a "Duet check" wake must be due within 15 to 20 minutes before any turn ends.
- Wakes stored for 2026-12-22 and after (CST):

| When | Name | What it does |
|---|---|---|
| Tue 11:45 (retry 12:05) | Block B5 wrap-up | done: it fired at 11:45 and the retry at 12:11 found the work under way; fold clean branches, check, leak scan, push, notes; stop new work 12:50; no reset advice |
| Tue 12:45 | Gate 2 | ask for a Usage screenshot; do not tap reset (the bar clears itself at 13:00); check in all work |
| Tue 13:05 (retries 13:25, 14:05) | New week N1 launch | check that the seats are open on the board and in `LEAD-ORDERS.md`; the Duet assistant starts them |
| Tue 13:10 | Duet check 42 | the first check after the refill; then every 15 minutes ("Duet check 43" and so on, each moved 15 minutes later) |
| Wed 09:00, Thu 09:00 | Gate 3, Gate 4 | ask for a screenshot; press the reset at 90 percent or more |
| Thu 18:00, 21:00, 23:30 | FIRST CALL, LAST CALL, BACKSTOP | the free reset expires Fri 12-25 01:59 |
| Tue 12-29 13:05 | Week 3 refill | start the next round of seats |

- Not the lead's, do not touch: "Atlas lead-orders watch (hourly)", "Morning brief" and "Heartbeat". They belong to the Duet assistant and to the owner's own routines and may keep notes of their own.

### 5.6 Chapter 2: how to fold the five seats (C1 to C5)
The seats and their cards: C1 writes `text/rung-AR-02.md` to `AR-04`; C2 `AR-05` to `AR-07`; C3 `AR-08` to `AR-11`; C4 is a blind second reader (it re-derives the numbers before it opens the model, then reads the order of the steps and the 24 types) and writes `duet/verify/C4-ladder-read.md`; C5 (needs C1, C2, C3) writes one drill `DR-328` to `DR-349` for every `proposed:` line in the pages, ten what-if drills, and `duet/verify/C5-numbers.md`. The rulebook for the page seats is `duet/RUNG-PAGES_2026-12-22_V1.md`.
1. `git fetch origin`; `bash duet/lead-tools/fold.sh origin-branch-name` merges it with `--no-ff`, prints conflicts, any file under `aws/keep-local/` (expect 0), a leak scan and the check tail; it never pushes. The reference list of known branches is `duet/lead-tools/branch-baseline_2026-12-22_V1.txt`.
2. Read every new rung page whole. Check each figure against the hand-derived header of `referee/ArLadder.java` (the authority), smooth the first sentence of each section, make sure the Referee line names `ArLadder` or says `none: cited`, and compare the page with the picture of its rung in `tools/awspics.py` (section 5.7). A figure a page states that the header does not hold is a "figure" line in the seat's `/tmp/unsure.txt` report: derive it, add it to the referee, then keep it.
3. Per page folded: `python3 -I duet/lead-tools/ch2-status.py AR-NN=drafted` (it changes only the status column of `data/rungs.csv`). Never re-run the generator in `/tmp/lead-s7/ch2/` to flip a status: it would overwrite hand edits. Move a row to `ok` only when its page, its drills and its referee are all in and the second reader has not found a real difference.
4. C4: read `duet/verify/C4-ladder-read.md`. Every "differs" finding that is big needs a decision: fix the model (and the referee header) or the page. C5: fold the drills like data (the checker recomputes each answer), then replace each `proposed:` line in a page with its drill id (bump the page stamp) and read `duet/verify/C5-numbers.md`.
5. `check`, the leak scan, the web-address count, commit exact paths, push `atlas-2-0`, set the board row to `done`, then rebuild the reading edition (5.4).
6. The model's figures are assumptions of the reference product "Notes", never AWS facts. The convention: `breaks_at` is the most daily users a design carries, rounded down. A rung whose force is not a crowd (AR-06 to AR-11) has `breaks_at` `n/a` and carries its number in `limit`.

### 5.7 The pictures of chapter 2 (`tools/awspics.py`)
- One module draws all 36 pictures as inline SVG with a small layout engine: `Node` (a box with text), `H` (a row), `V` (a column), `Box` (a dashed group), and edges as tuples `(from_id, to_id)` or `(from_id, to_id, style)` with the styles `->` (default), `<->`, `..>` (dotted: a copy, or only when needed) and `<..>`. `pic_00()` to `pic_11()` draw the twelve rungs; `fam_01()` to `fam_24()` draw the 24 types. Kinds of node: client, edge, app, data, store, cache, queue, ops, note. The builder adds the caption (`rung_picture`, `family_picture` in `awsbuild.py`).
- On a rung picture the thick outline means "new at this rung" and the thin outline "carried up from below"; on a type picture the thick outline marks the part that defines the type. `block='B-...'` makes a part tappable (it opens that block); `also=(...)` counts more blocks the part stands for (the caption lists them); `note(label, block)` is an idea with no machine of its own, drawn as an italic line. A plain `n(label, 'note')` is a line of text with no block.
- `python3 -I tools/awsatlas.py check` guards them: every tag names an existing block; a rung picture tags only blocks that its rung adds (`adds` in `data/rungs.csv`); a type picture tags only blocks that the type lists (`blocks` in `data/families.csv`); the text is in our own words with no web address; a rung or type without a picture is a warning, and so is a block that a rung adds and its picture leaves out. `python3 -I tools/awspics.py` prints the coverage. When the lead changes `adds` or `blocks`, change the picture in the same commit.
- The figures in a picture must agree with `data/rungs.csv` and the header of `referee/ArLadder.java` (10 cells, 8,000 km and at least 80 ms there and back, 8 stores); the three copies of the quorum type are an example and say so. Keep a picture under about 410 units wide, or the text shrinks on a phone (`awspics.size(root)` gives the size). To see one: build into a scratch file (`tools/awsbuild.py --out FILE`), cut it with `cutedition.py`, screenshot at width 430 in both themes.
- Page and picture must tell the same design. A seat's rung page is the authority for the prose, the row in `rungs.csv` for the blocks: when a page changes the design, change the picture too.

## 6. Lessons that cost time

1. A stamp later than the real clock fails the check. Two card stamps typed from guesses were ahead of the clock and had to be fixed: read the clock, every time.
2. Drill rows: a title of at most 14 words and a note of at most 30. A Fact claim is at most 90 words. A rung page is 400 to 900 words, a block page 120 to 700, a design page 500 to 1,500 (counted as `len(body.split())`, body = the file minus its first line).
3. The `referee` command rewrites `INDEX-blocks.csv` and `INDEX-rungs.csv`; read them again before editing with the Edit tool. The Write tool refuses to overwrite a file you have not read, and the Edit tool needs a prior Read of the file.
4. Printing more than about five design pages in one command truncates the output.
5. Java runs print "Picked up JAVA_TOOL_OPTIONS" on stderr; filter it with `grep -v "Picked up"`.
6. Job keys must be unique. Union merges can duplicate rows: `duet/lead-tools/dedupe.py`. `rungs.csv`, `families.csv` and `INDEX-rungs.csv` are lead-managed and not union-merged.
7. Fact ids F896 to F922 and F980 to F998 are the lead's recent ones; F923 to F979 are free. Look in `facts.csv` before using one.
8. When a referee run disagrees with a hand figure, report the run and say so. On 2026-12-22 the hand count for the unique-ids clock set back was 8 repeats and the right count was 6; in chapter 2 a hand figure for the zone pair (2.15 minutes a year) could not be reproduced and the right one is 2.78.
9. A change to a page that a referee covers needs the page's stamp bumped and its word room measured again.
10. The checker's own-text rule rejects any text that contains the letters of the web protocol names, in any case: write "web address", never the protocol name, in pages and CSV fields.
11. In a simulation referee, derive the bounds by hand first, write them in the class header, and include a case that can fail. `git add` with a path that does not exist aborts the whole add.
12. A screenshot of the whole reading edition, or of any address with a #fragment, comes out blank: use `duet/lead-tools/cutedition.py`. The page script sets its theme from storage and starts light, so changing `data-theme` in a copy does nothing; `cutedition.py ... dark` rewrites that script line.
13. A scripted patch of a source file aborts when its anchor occurs more than once (the line `body = []` occurs in several box builders): find the function first and replace after its index. The files hold the real middle-dot character: type it, never write its escape.
14. An inline SVG needs no namespace address; leave it out (the web-address count of the edition must stay 0). Marker ids must be unique per picture (`ah-AR-00`). An SVG link inside the page works with the page's link handler (it opens the target's boxes), and a text-only note needs `pointer-events:all` on its rectangle to be tappable between the letters.
15. The distance figure: 8,000 km at 200 km a millisecond is 40 ms one way and 80 ms there and back. `DESIGN-CH2.md` said "80 ms each way" until V3 of that file; say "there and back".

Lessons of the noon round (2026-12-22, 11:45 to 12:50):
- A page edit that adds words must cut as many: the random-choice page went to 703 words (limit 700) after a longer Referee part and failed the check. Count with `d.words` before running `check`.
- Set a stamp from the clock, never by hand: write the file with a placeholder first line, then `sed -i "1s/.*/<line with $(TZ=America/Chicago date -d '-1 minute' '+%F %H:%M')>/" FILE`. A stamp later than the clock by more than five minutes fails the check.
- A derivation has two parts, the formula and the number. In the location-index header the formula was right and my rough integral was wrong (0.0046 against 0.0061); the bounds were written before the run and not moved, and the header says what happened. If the formula itself is wrong, redo the derivation and say so.
- The pages kept stating "up to" or "equal" without a test: "up to 250 writes" (read replica) and "up to 2,500 at risk" (write policy) are means or steady-stream maxima; "cells are equal in area" (location index) was false; "20 lanes" (ordering keys) assumed an even load. A referee that draws the uneven case finds these.
- `git add` with a path that does not exist aborts the whole add: name exact paths and look at `git status`.

## 7. State at 12:38 on 2026-12-22 (`python3 -I tools/awsatlas.py status` gives the live numbers)

- Axioms 24, all ok. Facts 330, all ok. Sources 215. Blocks 90 (layers 1 to 8: 12, 9, 13, 11, 13, 12, 9, 11), all `draft`. Placements 1,111. LeetCode rows 137 (35 premium). Designs 100, all placed, status `seed`. Drills 198 (DR-300 to DR-327 are chapter 2; DR-328 to DR-349 are reserved for C5). Outages 18. Exam tasks 14.
- Chapter 2: 12 rungs (`AR-00` and `AR-01` drafted with pages of 842 and 772 words, ten `seed`) and 12 pictures; 24 types (topology 10, split 3, flow 6, state 5), all `seed`, and 24 pictures; 80 of 90 blocks are placed on rungs, ten (indexes, time windows, running aggregates, versions, random choice, dependency order) stand beside the ladder.
- Referees: 51 classes, none failing; 35 of them are block referees (rows of `referee/INDEX-blocks.csv`). `ArLadder` has 165 checks and covers AR-00 to AR-10.
- Reading edition V38 is live (builder V15; the artifact version after the update is `1797965127-9b31`). The branch `atlas-2-0` was at commit c4ecae8 when this file was written and equal to the remote (this file and the notes go in the next commit).
- Duet has been idle since its credit stop at 00:04 on 2026-12-22. No Duet branch is new. At 13:00 the seats open in the order of section 2.

## 8. Work list

1. Chapter 2 is built (plan, data, checker rules, the referee, two model pages, the rulebook, five seats, the status tool, the reading edition). What remains is to fold C1 to C5 (section 5.6) after 13:00 and act on the second reader's findings. If a rung page is missing and no seat has pushed it, write it by hand from the rulebook; the model page `text/rung-AR-01.md` is the pattern.
2. More block referees (section 5.3): seven blocks are left (the candidates); stop when what is left only repeats the five general referees. Real work only, never filler.
3. Reading edition V39 and the artifact update (section 5.4) after changes that a reader sees (a folded rung page, a new picture, a checked status).
4. After 13:00: fold what the Duet seats push, answer their Doubts, mark seats done on the board.
5. Ideas that are not started, in the order of value: a chart of `breaks_at` on a log scale (the staircase of the ladder) under the glance table, drawn by `awspics.py` from `rungs.csv`; a lead tool `ch2-figures.py` that scans a rung page's numbers against the header of `ArLadder.java` to speed up the fold.
6. Answer open questions only when the owner asks; do not nag.

## 9. Open questions for the owner

- Two design placements do not fit their blocks (DS-019 with B-interval-index; DS-089 with B-location-index) and `apply` has no removal operation.
- Duet proposed block changes for six LeetCode problems (244, 271, 1099, 1564, 1885, 2098) and noticed that problem 1245 is marked free but is probably premium.
- Job 11 (the tree review) produced 701 proposed rows that wait for a decision.
- Five LeetCode difficulty labels (146, 380, 1117, 1136, 2637) may differ from the live site.
- Whether the surveyed outside works should be recorded as unchecked sources.
- The January release to `main` is a pull request that only the owner can open.
- Chapter 2 uses one invented product, Notes, as its reference. If he wants a different product for the ladder (a store, a game, a bank), the figures and the pages change with it.
- Whether he wants a small picture for every block and every design walkthrough too (90 and 100), or the ladder and the types only.
