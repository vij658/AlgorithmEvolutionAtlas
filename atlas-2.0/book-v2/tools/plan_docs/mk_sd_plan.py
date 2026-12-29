# V1 · 2026-12-29 13:53 CST
# Paths in this file are those of the working session (scratch folder and staging folder); change them to rebuild somewhere else.
"""Build the System Design plan: markdown, pdf and the card-order csv. Reads /tmp/g12/sd_plan.json."""
import csv
import json
import pathlib
import sys

sys.path.insert(0, '/tmp/g12')
import mkdoc  # noqa: E402

OUT = pathlib.Path('/home/claude/atlas2-staging/editions/toc')
S = json.load(open('/tmp/g12/sd_plan.json'))
n = lambda x: f'{x:,}'  # noqa: E731
pc = lambda a, b: f'{round(100 * a / b)}%'  # noqa: E731
stamp = mkdoc.stamp(1)

P = S['pieces']
placed = S['placed']
started = S['started']
now = S['open_now']
tot_started = sum(started.values())
tot_placed = S['placed_total']
tot_now = S['open_now_total']
cards = S['cards']
pg = S['pages']
concepts = S['laws']['registry'] + P['registry']
concepts_written = S['laws']['written'] + P['taught']
layer_name = {'1': 'One machine', '2': 'Many machines', '3': 'Copies', '4': 'Splits', '5': 'Time', '6': 'Failure', '7': 'Agreement', '8': 'Operate'}
shelf_name = {'M01': 'Regions and zones', 'M02': 'Durability is not availability', 'M03': 'Who secures what', 'M04': 'A deny beats an allow',
              'M05': 'Every call is an API with limits', 'M06': 'You pay for what you meter', 'M07': 'The control plane and the data plane',
              'M08': 'Only documented guarantees count'}
card_pages = [15, 9, 6]
design_pages = pg['rung_each']
unplaced = tot_started - tot_placed

md = []
w = md.append
w(stamp)
w('')
w('# System Design: the plan for the whole book')
w('')
w('One answer first, then the whole picture: what we started with, what is written, what is left, and the order of everything that is left. Every number comes from a program that reads the registry and the book, so nobody has to count by hand. Run `python3 -I atlas-2.0/book-sd/tools/plan_coverage.py` from the top of the repository to see them again.')
w('')
w('## 1. The answer')
w('')
w(f'> **Have we covered all the concepts of the starting problems? Almost.** {concepts_written} of the {concepts} concepts are written. Ten pieces are not, and three short cards close the gap.')
w('')
w(f'- **The laws are done.** All {S["laws"]["written"]} are written: eight laws of numbers (Part 1) and eight laws of machines that only talk to each other (Part 2).')
w(f'- **The ladder is done.** All {S["rungs"]["written"]} rungs are written. Together they teach {P["taught"]} of the {P["registry"]} pieces in the registry ({pc(P["taught"], P["registry"])}).')
w(f'- **Ten pieces are on no rung.** They are the indexes, the counting over time, the versions, the ordering of work and the random choice. They stand on the laws and on pieces that are already written, so nothing else has to come first.')
w(f'- **What we started with:** {n(tot_started)} items (100 designs, 137 design problems from the LeetCode list, 251 drills and 18 outages). The registry has placed {n(tot_placed)} of them on pieces. **{n(tot_now)} of those {n(tot_placed)} are open today ({pc(tot_now, tot_placed)}).** The three cards below open all {n(tot_placed)}.')
w(f'- **What is left is a short list: {S["cards_left"]} cards of {S["cards_total"]}.** Three cards for the ten pieces, one shelf of eight dated facts, and eight designs. About {pg["total"] - pg["now"]} new pages on top of today\'s {pg["now"]}, so about {pg["total"]} pages in all.')
w('')
w('## 2. Where we stand')
w('')
w(f'A concept here is a law or a piece: {S["laws"]["registry"]} laws and {P["registry"]} pieces make {concepts}. The eight dated facts of the shelf are counted apart, because they are true of one product and one date and not of every system.')
w('')
w('| Part of the whole book | Status | What it holds |')
w('|---|---|---|')
w(f'| The laws | **Written** | {S["laws"]["written"]} of {S["laws"]["registry"]}. Eight laws of numbers and eight laws of machines that only talk. |')
w(f'| The ladder | **Written** | {S["rungs"]["written"]} of {S["rungs"]["registry"]} rungs, from one box to a second Region and running it. They teach {P["taught"]} of {P["registry"]} pieces. |')
w(f'| Ten pieces on no rung | **Not written** | Ranked, prefix, inverted, interval and location indexes. Counting in time windows, a running aggregate, versions read at a point in time. Work in dependency order. Random choice. |')
w(f'| The shelf of dated facts | **Not written** | 8 facts about one cloud, each with its date. Four are already used inside rungs; four are not. |')
w(f'| Designs | **Not written** | 8 planned on the plan page of the book. The registry holds 100. |')
w('')
w('<!--KEEP-->')
w('')
w('### The pieces by layer')
w('')
w('A layer is a kind of pressure that forces new pieces. The missing ten sit in three of them.')
w('')
Ls = sorted(S['pieces_by_layer'], key=int)
w('| | ' + ' | '.join(f'{L} {layer_name[L]}' for L in Ls) + ' | **All** |')
w('|---|' + '--:|' * (len(Ls) + 1))
w('| Pieces | ' + ' | '.join(str(S['pieces_by_layer'][L][0]) for L in Ls) + f' | **{P["registry"]}** |')
w('| Taught by a rung | ' + ' | '.join(str(S['pieces_by_layer'][L][1]) for L in Ls) + f' | **{P["taught"]}** |')
w('| Missing | ' + ' | '.join(str(S['pieces_by_layer'][L][0] - S['pieces_by_layer'][L][1]) for L in Ls) + f' | **{P["missing"]}** |')
w('')
w('<!--/KEEP-->')
w('')
w('## 3. What we started with')
w('')
w('| Kind | Started | Placed on pieces | Open today | Open after the three cards |')
w('|---|--:|--:|--:|--:|')
for k, label in (('designs', 'Designs'), ('design problems', 'Design problems (LeetCode list)'), ('drills', 'Drills'), ('outages', 'Outages')):
    w(f'| {label} | {started[k]} | {placed[k]} | {now[k]} | {placed[k]} |')
w(f'| **All** | **{tot_started}** | **{tot_placed}** | **{tot_now} ({pc(tot_now, tot_placed)})** | **{tot_placed} (100%)** |')
w('')
w(f'**"Placed"** means the registry says which pieces the item stands on. **"Open"** means every piece it needs, and every piece those stand on, is taught by a written rung. {unplaced} of the {tot_started} items are not placed yet ({started["design problems"] - placed["design problems"]} problems and {started["drills"] - placed["drills"]} drills). That is a registry job and not a book job; until it is done they are not counted.')
w('')
w('## 4. The ten missing pieces, and the three cards that close the gap')
w('')
w(f'A written rung card holds about seven pieces on about {pg["rung_each"]:.0f} pages. The ten missing pieces fit three cards of 5, 3 and 2 pieces. The order is the one that opens the most items first.')
w('')
w('| Order | Card | Pieces | Opens | Open after |')
w('|--:|---|---|---|--:|')
for i, c in enumerate(cards, 1):
    o = c['opens']
    w(f'| {i} | **{c["name"]}** | {", ".join(c["pieces"])} | {sum(o.values())} ({o["designs"]} designs, {o["design problems"]} problems, {o["drills"]} drills) | {c["open_after"]} ({pc(c["open_after"], tot_placed)}) |')
w('')
w('Why this order: card 1 opens the most, and card 3 needs the ranked index that card 1 holds.')
w('')
w('The designs each card opens:')
w('')
for i, c in enumerate(cards, 1):
    ds = c['designs_unlocked']
    w(f'- **Card {i}, {c["name"]}** ({len(ds)} designs): ' + ', '.join(ds[:5]) + (f' and {len(ds) - 5} more' if len(ds) > 5 else '') + '.')
w('')
w('## 5. The order of everything that is left')
w('')
w(f'| # | Card | Kind | Needs first | Pages | Pages in all after it |')
w('|--:|---|---|---|--:|--:|')
run = pg['now']
rows_out = []
for i, c in enumerate(cards):
    run += card_pages[i]
    need = 'nothing new' if i != 2 else 'card 1'
    rows_out.append((i + 1, c['name'], 'piece card', need, card_pages[i], run))
run += pg['shelf']
rows_out.append((4, 'The shelf: eight dated facts', 'shelf', 'nothing new', pg['shelf'], run))
need_map = {'DS-001': 'nothing new', 'DS-002': 'card 2', 'DS-004': 'cards 1 and 3'}
for j, d in enumerate(S['part4']):
    run += design_pages
    rows_out.append((5 + j, d['title'], 'design', need_map.get(d['id'], 'nothing new'), round(design_pages, 1), run))
for r in rows_out:
    w(f'| {r[0]} | {r[1]} | {r[2]} | {r[3]} | {r[4]} | {round(r[5])} |')
w(f'| | Update of the plan page | | | {pg["plan_page_update"]} | {round(run + pg["plan_page_update"])} |')
w('')
w(f'After card 4 every piece and every fact is written, and the book is complete as a concept book. The eight designs then turn it into the finished book of {S["cards_total"]} cards.')
w('')
w('## 6. The shelf: eight dated facts')
w('')
w('The shelf is the one place where the book names a product, a limit or a price. Each fact carries its date, because facts go out of date and laws do not.')
w('')
w('| Fact | Used inside a written rung today | Designs that need it (of 100) | Checked supporting facts |')
w('|---|---|--:|--:|')
for s in S['shelf']:
    w(f'| {shelf_name[s["id"]]} | {"yes" if s["used_in_rungs"] else "no"} | {s["designs_needing"]} | {s["backing_facts"]} |')
w('')
d0, d1 = S['shelf_backing_dates']
w(f'The registry holds {S["shelf_backing_facts"]} checked facts for the shelf, all marked ok and dated between 15 and 21 December 2026. {S["designs_needing_unused_fact"]} of the 100 designs need a fact that no written rung uses yet. The eight designs planned for the book do not, so the shelf is not in their way.')
w('')
w('## 7. How big the whole book is')
w('')
w(f'Measured on the latest sample ({pg["now"]} pages): 9 pages of front matter, the 16 laws on 148 pages ({pg["law_each"]} each), the 12 rungs on 189 pages ({pg["rung_each"]} each), 7 pages at the back. A design is assumed to be as long as a rung, and a piece card to take 3 pages for each piece.')
w('')
w('| Part | Cards | Pages |')
w('|---|--:|--:|')
w(f'| Written today | {S["cards_written"]} | {pg["now"]} |')
w(f'| Three cards for the ten pieces | 3 | {pg["three_cards"]} |')
w(f'| The shelf | 1 | {pg["shelf"]} |')
w(f'| Eight designs | 8 | {pg["designs"]} |')
w(f'| Update of the plan page | | {pg["plan_page_update"]} |')
w(f'| **The whole book** | **{S["cards_total"]}** | **about {pg["total"]}** |')
w('')
w('An earlier plan expected 220 to 260 pages. The written part alone is already past that.')
w('')
w('## 8. What is left out on purpose')
w('')
w('- **Part 5, the arithmetic of serving a language model.** By default it moves to the AI book. See decision 3.')
w('- **The other 92 designs of the registry.** They stay in the registry. After the three cards every one of them is open, so any can become a card later.')
w(f'- **The {unplaced} items that are not placed.** A registry job: place them, then count again.')
w('')
w('## 9. Decisions for you, each with the default I will follow')
w('')
w('1. **Where the ten pieces go.** Default: three short cards beside the ladder, written first. The alternatives are to teach each piece inside the design that needs it (13 designs instead of 8, and the book would no longer be a concept book first) or ten cards of one piece each, which at the size of a card in the algorithms book would be about 70 pages.')
w('2. **Which designs.** Default: the eight on the plan page. All eight are open after the three cards.')
w('3. **Serving a language model.** Default: this arithmetic lives in the AI book, in its Gen AI part. The design "Serving a model under load" stays here and points there. The alternative is to keep Part 5 in this book, which adds about 16 pages.')
w('4. **When the designs come.** Default: right after the shelf, so System Design is a finished book before the AI book starts. The alternative is to stop after card 4 and write the designs after the AI concept cards, which keeps the "problems wait" rule you gave on 28 December.')
w('')
w('## 10. What these numbers do not say')
w('')
w('- **Open does not mean easy.** An item is open when its pieces are taught. It may still need an insight that no card names.')
w('- **The counts are only as good as the placements.** The placements of this track carry no confidence marking, so I cannot split the counts by how sure the registry is.')
w('- **A design has no list of pieces of its own.** It stands on the pieces its placement names and on everything those stand on.')
w('')
w('')
text = '\n'.join(md) + '\n'
OUT.mkdir(parents=True, exist_ok=True)
base = 'Atlas-2.0_System-Design_Plan-for-the-Whole-Book_2026-12-29_V1'
(OUT / (base + '.md')).write_text(text, encoding='utf-8')
src = pathlib.Path('/tmp/g12/out/sd_pdf_src.md')
src.write_text(text, encoding='utf-8')
mkdoc.to_pdf(src, OUT / (base + '.pdf'), 'Atlas 2.0 · System Design · plan for the whole book', stamp)
# the card order as a csv
with open(OUT / 'Atlas-2.0_System-Design_Card-Order_2026-12-29_V1.csv', 'w', newline='', encoding='utf-8') as f:
    f.write('# ' + stamp + '\n')
    cw = csv.writer(f)
    cw.writerow(['rank', 'card', 'kind', 'needs_first', 'pages', 'pages_in_all_after'])
    for r in rows_out:
        cw.writerow([r[0], r[1], r[2], r[3], r[4], round(r[5])])
print('written', base, stamp, 'total pages', round(run + pg['plan_page_update']))
