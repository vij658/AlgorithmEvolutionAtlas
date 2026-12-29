# V1 · 2026-12-29 13:53 CST
# Paths in this file are those of the working session (scratch folder and staging folder); change them to rebuild somewhere else.
"""Build the algorithms plan: markdown, pdf and the card-order csv. Reads /tmp/g12/cov.json and cov.csv."""
import collections
import csv
import json
import pathlib
import shutil
import sys

sys.path.insert(0, '/tmp/g12')
import mkdoc  # noqa: E402

ROOT = pathlib.Path('/home/claude/algorithmevolutionatlas/atlas-2.0')
OUT = pathlib.Path('/home/claude/atlas2-staging/editions/toc')
D = json.load(open('/tmp/g12/cov.json'))
S = D['summary']
rows = [r for r in csv.DictReader(l for l in open('/tmp/g12/cov.csv', encoding='utf-8') if not l.startswith('#'))]
pl = [r for r in csv.DictReader(l for l in open(ROOT / 'data' / 'placements.csv', encoding='utf-8') if not l.startswith('#'))]
conf = collections.Counter(r['confidence'] for r in pl)
n = lambda x: f'{x:,}'  # noqa: E731
pc = lambda a, b: f'{round(100 * a / b)}%'  # noqa: E731
tot = S['mappable']
BL = S['sets']['blind75']
FB = S['sets']['first_book_lines']
AL = S['sets']['all_algorithmic']
bl = S['by_level']
vol = {v['volume']: v for v in S['volumes']}
lbl = {x['layer']: x for x in S['layer_by_layer']}
cp = S['curve_points']
left_by_layer = {int(k): v['left'] for k, v in bl.items()}
PAGES_FULL, PAGES_COMPACT = 7, 3
pg = {v: (vol[v]['cards'] * PAGES_FULL, vol[v]['cards'] * PAGES_COMPACT) for v in vol}
default_pages = pg[2][0] + pg[3][0] + pg[4][1] + pg[5][1]
blind_pages = 75 * 2
first_blocker = S['blockers'][0]
stamp = mkdoc.stamp(1)
V2 = [r for r in rows if r['volume'] == '2']

md = []
w = md.append
w(stamp)
w('')
w('# Algorithms: the plan for the whole book')
w('')
w('One answer first, then the whole picture: what we started with, what is written, what is left, and the order of everything that is left. Every number comes from a program that reads the registry and the book, so it can be run again at any time and nobody has to count by hand. A problem is **open** when every concept it stands on has a card in the book.')
w('')
w('## 1. The answer')
w('')
w('> **Have we covered all the concepts of the problems we started with? No.** The map is complete. The book has 9% of the concept cards.')
w('')
w(f'- **The map is complete.** All {n(S["algo_problems"])} algorithm problems of the LeetCode list are placed on ideas in the registry ({n(len(pl))} placements). None is left unplaced.')
w(f'- **The book is not.** Those problems stand on **{S["concepts_needed"]} concepts**. The book has a card for **{S["concepts_written"]}** of them ({pc(S["concepts_written"], S["concepts_needed"])}). The other **{S["concepts_left"]}** have none yet.')
w(f'- **What the {S["concepts_written"]} cards open today:** {n(S["supported_now"])} of {n(tot)} problems ({pc(S["supported_now"], tot)}) have every concept they need written. A further {S["held_back"]} problems cannot be measured yet because {S["ideas_needed_without_place"]} ideas they need have no place in the graph (section 6).')
w(f'- **The Blind 75** stand on {BL["concepts_needed"]} concepts: {BL["written"]} are written and {BL["left"]} are not. One of the 75 is open today (Reverse Bits). Two cannot be measured yet (Meeting Rooms II and Find Median from Data Stream).')
w(f'- **What is left is a finite list: {S["concepts_left"]} cards.** In the order below, {S["blind_cards"]} cards make every measurable Blind 75 problem solvable from the book ({n(vol[2]["supported_after"])} problems open, {pc(vol[2]["supported_after"], tot)}), {vol[3]["last"]} cards open 90% of all problems, and {S["concepts_left"]} open every one.')
w('')
w('## 2. Where we stand')
w('')
w('| Part of the whole book | Status | What it holds |')
w('|---|---|---|')
w('| Layer 0: the axioms | **Written** | 24 of 24 concepts. The book adds three axioms of its own (zero, base two, gates). |')
w(f'| Layer 1: the building blocks | **Partly written** | {bl["1"]["written"]} of {bl["1"]["concepts_needed"]} concepts have a card (11 cards). {bl["1"]["left"]} are only listed in a table. |')
w('| The maths shelf, M1 to M16 | **Written** | Sixteen maths cards the later cards lean on. |')
w('| Problems 1 to 14 | **Written** | They stand on the axioms alone. |')
w('| Problems 15 to 20 | Planned, paused | Bits and number problems. They come back with Volume 2 (section 9). |')
layers_2_9 = sum(left_by_layer[k] for k in range(2, 10))
w(f'| Layers 2 to 9 | **Planned, nothing written** | {layers_2_9} concepts. |')
w('')
w('The written part is Volume 1, "The Axioms and Layer 1": 495 pages in the latest edition. The table at the end of Layer 1 lists 37 blocks. 36 are concepts that still need a card. The 37th, Reverse bits, is a named problem, not a concept.')
w('')
w('| Layer | Concepts the problems stand on | Written | Left |')
w('|---|--:|--:|--:|')
for k in range(10):
    x = bl[str(k)]
    w(f'| {k} | {x["concepts_needed"]} | {x["written"]} | {x["left"]} |')
w(f'| **All** | **{S["concepts_needed"]}** | **{S["concepts_written"]}** | **{S["concepts_left"]}** |')
w('')
w('A layer is how many steps an idea sits above the axioms. The registry calls it a level.')
w('')
w('### The numbers, once')
w('')
w('Every number in this file is one of these, and each means only one thing.')
w('')
w('| Number | What it counts |')
w('|--:|---|')
w(f'| 4,129 | problems on the LeetCode list |')
w(f'| {n(S["algo_problems"])} | of them are algorithm problems. The other {sum(S["other_problem_kinds"].values())} are SQL, JavaScript and shell. |')
w(f'| 1,103 | ideas in the registry |')
w(f'| {S["ideas_needed_all_kinds"]} | ideas that algorithm problems stand on, directly or through their parents |')
w(f'| {S["concepts_in_all_needed"]} | of those are concepts. These get cards. |')
w(f'| {S["variants_in_all_needed"]} | of those are named problems or variants. They are worked examples, not cards. |')
w(f'| {S["concepts_needed"]} | concepts the {n(tot)} measurable problems stand on. The 396th waits for the {S["held_back"]} problems that cannot be measured yet. |')
w(f'| {S["concepts_written"]} | concepts with a card today |')
w(f'| {S["concepts_left"]} | concepts still to get a card |')
w('')
w('## 3. What we started with')
w('')
w('| Starting set | Problems | Concepts it stands on | Written | Left | Open today |')
w('|---|--:|--:|--:|--:|--:|')
w(f'| The Blind 75 | 75 | {BL["concepts_needed"]} | {BL["written"]} | {BL["left"]} | {BL["supported_now"]} |')
w(f'| The original Atlas book\'s contents list (554 problem lines; {FB["size"]} different LeetCode problems among them) | {FB["size"]} | {FB["concepts_needed"]} | {FB["written"]} | {FB["left"]} | {FB["supported_now"]} |')
w(f'| Every algorithm problem of the LeetCode list | {n(AL["size"])} | {AL["concepts_needed"]} | {AL["written"]} | {AL["left"]} | {AL["supported_now"]} |')
w('')
w(f'Not counted: {S["other_problem_kinds"]["sql"]} SQL, {S["other_problem_kinds"]["js"]} JavaScript and {S["other_problem_kinds"]["shell"]} shell problems of the same list. They are not algorithms. The Algorithms 1000 list is covered in section 8.')
w('')
w('## 4. The order of everything that is left')
w('')
w('Two rules fix the order. **Parents first:** a card never comes before a concept it stands on. **Then the card that opens the most problems:** each step picks the card whose arrival opens the most problems per missing card. One exception, on purpose: the first volume goes to the Blind 75, because they are the problems you started with.')
w('')
w('![Problems open against cards written](algo_curve.png)')
w('')
w('*The blue line is the recommended order. The orange line is the order that opens the most problems per card with no exception. They meet at about 180 cards.*')
w('')
w('| Volume | What it is | New cards | Running total of new cards | Problems open after |')
w('|---|---|--:|--:|--:|')
w(f'| 1 | **Written.** Axioms, maths shelf, Problems 1 to 14, 12 Layer 1 concepts. | {S["concepts_written"]} written | 0 | {n(S["supported_now"])} ({pc(S["supported_now"], tot)}) |')
themes = {2: 'The Blind 75 volume. Every concept the Blind 75 stand on, then the 75 problems as short pages.',
          3: 'The next toolkit: prefix sums, custom sorting, binary search on the answer, shortest paths, range trees, knapsack, primes, string matching.',
          4: 'The harder classics: spanning trees, all-pairs paths, meet in the middle, matrix powers, palindromes in linear time.',
          5: 'The long tail: transforms, strongly connected parts, treaps, skip lists, game theory, regex matching.'}
for v in (2, 3, 4, 5):
    w(f'| {v} | {themes[v]} | {vol[v]["cards"]} | {vol[v]["last"]} | {n(vol[v]["supported_after"])} ({pc(vol[v]["supported_after"], tot)}) |')
w('')
w('Volume 2 has ' + str(vol[2]['cards']) + ' cards because the Blind 75 reach up to Layer 7. The 75 problems themselves are not cards: each is a short page that says what it stands on and what its one new step is.')
w('')
w('**Why not the plain coverage-first order?** It opens 50% of the problems after ' + str(S['reach_coverage_first']['50'][0]) + ' cards, but it leaves a Blind 75 problem (Word Search II) until card 353. **Why not layer by layer?** It is the slowest: ' + f'{lbl[3]["cards_so_far"]} cards open {n(lbl[3]["open"])} problems ({pc(lbl[3]["open"], tot)}), where the recommended order opens {n(vol[3]["supported_after"])} problems with {vol[3]["last"]}.')
w('')
w('| Finish the layer | Cards so far | Problems open | Recommended order, same number of cards |')
w('|---|--:|--:|--:|')
plan_by_k = {}
plan_list = D['plan']
for k in range(1, 10):
    c = lbl[k]['cards_so_far']
    plan_by_k[k] = plan_list[c - 1][1] if c - 1 < len(plan_list) else tot
    w(f'| {k} | {c} | {n(lbl[k]["open"])} ({pc(lbl[k]["open"], tot)}) | {n(plan_by_k[k])} ({pc(plan_by_k[k], tot)}) |')
w('')
w('## 5. Volume 2, card by card')
w('')
w('The ' + str(len(V2)) + ' cards of Volume 2 in the order they should be written. The number in brackets is the layer. All ' + str(S['plan_cards']) + ' cards of Volumes 2 to 5 are in the file `Atlas-2.0_Algorithms_Card-Order_*.csv` that comes with this one.')
w('')
w('<!--COLS-->')
for r in V2:
    w(f'{r["rank"]}. {r["name"]} (L{r["level"]})')
w('<!--/COLS-->')
w('')
w('## 6. Three small jobs before Volume 2')
w('')
bl4 = S['blockers'][:3]
w(f'1. **Give {S["ideas_needed_without_place"]} ideas a place in the graph.** They have no parents yet, and they hold back {S["held_back"]} problems from the count, two of them Blind 75 problems. The biggest is "{first_blocker[1]}", which alone holds back {first_blocker[3]}. This is registry work with the existing tools and it is quick. It may add a few cards to the 359.')
w(f'2. **Fix {len(S["level0_not_foundation"])} ideas that sit on Layer 0 without being axioms.** Their parents were never set, so they look shallower than they are. They make {S["level0_odd_problems_affected"]} problems look easier than they are, so the true "open today" number can only be a little lower.')
w('3. **Decide, card by card, which cards are only named uses of a bigger idea.** The count of ' + str(S['concepts_left']) + ' is the registry\'s own. Some are a specific use of a general card, for example "Fibonacci with memo" under "memoization". Each of those can become a worked example inside its parent\'s card instead of a card of its own. This can only make the count smaller.')
w('')
w('## 7. How big the whole book is')
w('')
w(f'The 11 Layer 1 cards fill 81 pages of the latest edition: about {PAGES_FULL} pages a card, with programs in two languages, a picture and a worked example. A compact card is assumed to take {PAGES_COMPACT}. These are projections from that average, not measurements.')
w('')
w('| Volume | Cards | Pages at full depth | Pages if compact |')
w('|---|--:|--:|--:|')
for v in (2, 3, 4, 5):
    w(f'| {v} | {vol[v]["cards"]} | {n(pg[v][0])} | {n(pg[v][1])} |')
w(f'| All four | {S["plan_cards"]} | {n(sum(pg[v][0] for v in pg))} | {n(sum(pg[v][1] for v in pg))} |')
w('')
w(f'**Default mix:** Volumes 2 and 3 at full depth, Volumes 4 and 5 compact, plus about {blind_pages} pages for the 75 Blind problems. That is about {n(default_pages + blind_pages)} new pages on top of Volume 1\'s 495, so about {n(default_pages + blind_pages + 495)} pages in five volumes.')
w('')
w('## 8. What is left out on purpose')
w('')
w(f'- **{S["other_problem_kinds"]["sql"]} SQL, {S["other_problem_kinds"]["js"]} JavaScript and {S["other_problem_kinds"]["shell"]} shell problems.** Not algorithms. No cards.')
w(f'- **{S["a1000_not_needed"]} names of the Algorithms 1000 list that no LeetCode problem stands on.** {S["a1000_not_needed_with_place"]} already have a place in the graph and {S["a1000_not_needed"] - S["a1000_not_needed_with_place"]} do not. Of the list\'s {S["a1000_ideas"]} names that became ideas, {S["a1000_needed_by_a_problem"]} are stood on by some problem. The {S["a1000_not_needed"]} stay on the shelf: one line each on the map, no card, until the five volumes are done.')
w('')
w('## 9. Decisions for you, each with the default I will follow')
w('')
w(f'1. **Order.** Default: the Blind 75 first, then the most problems per card. The alternatives are coverage-first (faster in total, but the Blind 75 would not be finished until card 353) and layer by layer (slowest).')
w(f'2. **Depth.** Default: Volumes 2 and 3 at full depth, Volumes 4 and 5 compact. Volumes 4 and 5 together open only {pc(S["sets"]["all_algorithmic"]["mappable"] - vol[3]["supported_after"], tot)} of the problems.')
w('3. **Problems.** Default: they come back with Volume 2 as the Blind 75 pages, and Problems 15 to 20 open that part (two of the six, Sum of Two Integers and Number of 1 Bits, are Blind 75 problems). Problems stay paused until then.')
w('4. **Beyond LeetCode.** Default: the 395 names stay on the shelf and get no cards.')
w('')
w('## 10. What these numbers do not say')
w('')
w(f'- **Open does not mean easy.** A problem is open when its concepts are written. It may still need an insight that no card names.')
w(f'- **The counts are only as good as the placements.** Of the {n(len(pl))} placements, {n(conf["high"])} are marked high confidence, {n(conf["medium"])} medium and {n(conf["low"])} low. A fresh check of the low ones could move a few problems.')
w('- **The page counts are projections** from the Layer 1 cards, as section 7 says.')
w('')
w('## 11. Run it again')
w('')
w('`python3 -I atlas-2.0/book-v2/tools/plan_coverage.py` run from the top of the repository prints every number above. It reads the registry and the book and changes nothing. With `--csv FILE` it writes the card order.')
w('')
text_pdf = '\n'.join(md) + '\n'
text = text_pdf.replace('![Problems open against cards written](algo_curve.png)\n\n', '').replace('<!--COLS-->\n', '').replace('<!--/COLS-->\n', '')
text = text.replace('*The blue line is the recommended order. The orange line is the order that opens the most problems per card with no exception. They meet at about 180 cards.*', '*The chart for this section is in the PDF. The table below gives the same numbers. In the recommended order the Blind 75 come first; in the plain coverage-first order the most problems per card come first. The two meet at about 180 cards.*')
OUT.mkdir(parents=True, exist_ok=True)
base = 'Atlas-2.0_Algorithms_Plan-for-the-Whole-Book_2026-12-29_V1'
(OUT / (base + '.md')).write_text(text, encoding='utf-8')
pdf_src = pathlib.Path('/tmp/g12/out/pdf_src.md')
pdf_src.write_text(text_pdf, encoding='utf-8')
# csv with a plain first line (stamp already there)
shutil.copy('/tmp/g12/cov.csv', OUT / 'Atlas-2.0_Algorithms_Card-Order_2026-12-29_V1.csv')
mkdoc.to_pdf(pdf_src, OUT / (base + '.pdf'), 'Atlas 2.0 · Algorithms · plan for the whole book', stamp, images_dir='/tmp/g12/out')
print('written', base, stamp)
