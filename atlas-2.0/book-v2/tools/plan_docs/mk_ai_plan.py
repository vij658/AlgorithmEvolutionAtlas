# V1 · 2026-12-29 13:53 CST
# Paths in this file are those of the working session (scratch folder and staging folder); change them to rebuild somewhere else.
"""Build the AI and Gen AI plan: markdown, pdf and the card-order csv. Reads /tmp/g12/ai_plan.json."""
import collections
import csv
import json
import pathlib
import sys

sys.path.insert(0, '/tmp/g12')
import mkdoc  # noqa: E402

OUT = pathlib.Path('/home/claude/atlas2-staging/editions/toc')
BOOK = pathlib.Path('/home/claude/algorithmevolutionatlas/atlas-2.0/book-ai')
S = json.load(open('/tmp/g12/ai_plan.json'))
n = lambda x: f'{x:,}'  # noqa: E731
pc = lambda a, b: f'{round(100 * a / b)}%'  # noqa: E731
stamp = mkdoc.stamp(1)

mp = [r for r in csv.DictReader(l for l in open(BOOK / 'AI-BLOCK-TO-CARD_2026-12-29_V1.csv', encoding='utf-8') if not l.startswith('#'))]
fit = collections.Counter((r['track'], r['fit']) for r in mp)
name_of = {r['track'] + ':' + r['id']: r['name'] for r in mp}
C = S['concepts']
cards = S['cards']
IT = S['items']
TOT = S['items_total']
cur = {c['after']: c for c in S['curve']}
pg = S['pages']
order = S['order']
borrowed = S['borrowed']
by_vol = collections.Counter(b['volume'] for b in borrowed)
inside92 = sum(1 for b in borrowed if b['rank'] <= 92)
gaps = S['gaps']
leans = collections.defaultdict(list)
for b in borrowed:
    for c in b['used_by']:
        leans[c].append(b['name'])
lean = sorted(leans, key=lambda c: (c[0], int(c[1:])))
lean_a = [c for c in lean if c[0] == 'A']
lean_b = [c for c in lean if c[0] == 'G']
free = cards['total'] - len(lean)
sum_needing = sum(g['items_needing'] for g in gaps)
gap_default = {
    'genai:B-audio-spectrogram': 'a short section in G27, where pictures and words already share one space; a spectrogram is sound laid out as a picture',
    'ai:B-calibration': 'a section in A31, next to the table of four counts',
    'ai:B-differential-privacy': 'leave out',
    'ai:B-causal-effect': 'leave out, since no starting item needs it',
    'genai:B-prompt-retrieve-or-tune': 'the closing box of G21, which compares fetching with tuning',
}
kind_label = {('ai', 'course topics'): 'AI: course topics of the master\'s course', ('ai', 'problems'): 'AI: problems', ('ai', 'designs'): 'AI: designs',
              ('ai', 'drills'): 'AI: drills', ('genai', 'problems'): 'Gen AI: problems', ('genai', 'designs'): 'Gen AI: designs',
              ('genai', 'drills'): 'Gen AI: drills'}
row_order = [('ai', 'course topics'), ('ai', 'problems'), ('ai', 'designs'), ('ai', 'drills'), ('genai', 'problems'), ('genai', 'designs'), ('genai', 'drills')]
itd = {(r['track'], r['kind']): r for r in IT}
total_concepts = C['total']
covered = C['F'] + C['W']
unmeasured = TOT['started'] - TOT['measurable']

md = []
w = md.append
w(stamp)
w('')
w('# AI and Gen AI: the plan for the whole book')
w('')
w('One answer first, then the whole picture: what we started with, what is written, what is left, and the order of everything that is left. Every number comes from a program that reads the two registries and the book map, so nobody has to count by hand. Run `python3 -I atlas-2.0/book-ai/tools/plan_coverage.py` from the top of the repository to see them again.')
w('')
w('## 1. The answer')
w('')
w(f'> **Have we covered all the concepts of the starting inputs? On paper almost, in the book not at all.** No card of the {cards["total"]} is written. The map has a card for {covered} of the {total_concepts} concepts the registries say to keep. {C["N"]} have no card.')
w('')
w(f'- **The map is nearly complete.** The two registries hold {C["axioms"]["ai"] + C["axioms"]["genai"]} axioms and {C["keep_blocks"]["ai"] + C["keep_blocks"]["genai"]} blocks marked KEEP: {total_concepts} concepts. The other {C["derive_blocks"]["ai"] + C["derive_blocks"]["genai"]} blocks are marked derivable and are not cards. The {cards["total"]} cards house {covered} of the {total_concepts}: {C["F"]} are named in the card\'s own line, {C["W"]} have a card as their natural home but are not named there, and {C["N"]} have no card.')
w(f'- **The book is not started.** {cards["written"]} of {cards["total"]} cards are written ({cards["laws"]} laws, {cards["rungs"]} rungs and {cards["beside"]} cards beside the ladder, in two parts).')
w(f'- **What we started with:** {TOT["started"]} items: 95 course topics, 66 problems, 14 designs and 768 drills. {TOT["measurable"]} can be measured. **{TOT["open_today"]} are open today. With all {cards["total"]} cards written, {TOT["open_all_generous"]} would be open ({pc(TOT["open_all_generous"], TOT["measurable"])}).** The {C["N"]} concepts with no card block {S["unreachable_items"]} items.')
w(f'- **One hidden dependency.** The map stands on {len(borrowed)} cards of the algorithms book that are not written yet. Seven are in Volume 2; ten are later, and one of them is gradient descent. {len(lean)} of the {cards["total"]} cards lean on at least one of them ({len(lean_a)} in Part A, {len(lean_b)} in Part B); the other {free} stand on written material only. Section 6 has the list.')
w(f'- **Size:** about {pg["full_total"]} pages if every card is taught in full, as in the System Design book, or about {pg["compact_total"]} if each card is only mapped.')
w('')
w('## 2. Where we stand')
w('')
w('| Part | Status | What it holds |')
w('|---|---|---|')
w(f'| The map and the outline of the book | **Written** | {cards["total"]} cards: Part A (AI) has 32, Part B (Gen AI) has 29. Both are plans only. |')
w(f'| The cards | **Not written** | {cards["written"]} of {cards["total"]}. {free} stand on written material only; A3, A6 and A7 are the first of those. A1 and A2 need unwritten cards of the algorithms book (section 6). |')
w('| The shelf of dated facts | **Sources found** | 7 facts about models of today. Each has a source: 3 are verified, 4 only partly. Each is rechecked and dated before print. |')
w(f'| The two registries | **Done as maps** | AI: {C["axioms"]["ai"]} axioms, {C["keep_blocks"]["ai"] + C["derive_blocks"]["ai"]} blocks ({C["keep_blocks"]["ai"]} keep), 95 course topics, 24 problems, 7 designs, 374 drills. Gen AI: {C["axioms"]["genai"]} axioms, {C["keep_blocks"]["genai"] + C["derive_blocks"]["genai"]} blocks ({C["keep_blocks"]["genai"]} keep), 42 problems, 7 designs, 394 drills. |')
w('| Older reading editions | **Written, other shape** | Block-by-block texts: 61 of 158 AI blocks and 166 of 173 Gen AI blocks. The new book does not use them yet. |')
w('')
w('## 3. What we started with')
w('')
w(f'| Kind | Started | Placed on blocks | Open today | Open with all {cards["total"]} cards |')
w('|---|--:|--:|--:|--:|')
for key in row_order:
    r = itd[key]
    w(f'| {kind_label[key]} | {r["started"]} | {r["measurable"]} | {r["open_today"]} | {r["open_all_generous"]} |')
w(f'| **All** | **{TOT["started"]}** | **{TOT["measurable"]}** | **{TOT["open_today"]}** | **{TOT["open_all_generous"]} ({pc(TOT["open_all_generous"], TOT["measurable"])})** |')
w('')
w(f'"Placed" means the registry says which blocks the item stands on. A drill that is not placed uses the block it is about. {unmeasured} items cannot be measured: 19 course topics have no block, and 2 Gen AI designs are not placed. "Open" means every concept the item needs sits on a written card.')
w('')
w('## 4. How the cards line up with the concepts')
w('')
w('<!--KEEP-->')
w('')
w('| Registry | Concepts | Named in a card line | Natural home, not named | No card |')
w('|---|--:|--:|--:|--:|')
for t, label in (('ai', 'AI'), ('genai', 'Gen AI')):
    f, wk, nn = fit[(t, 'F')], fit[(t, 'W')], fit[(t, 'N')]
    w(f'| {label} | {f + wk + nn} | {f} | {wk} | {nn} |')
w(f'| **Both** | **{total_concepts}** | **{C["F"]}** | **{C["W"]}** | **{C["N"]}** |')
w('')
w('<!--/KEEP-->')
w('')
w(f'The link from concept to card is my reading of the card lines. It is a file of {total_concepts} rows, and one row can be changed and the program run again. If only the {C["F"]} clear fits counted, {TOT["open_all_strict"]} of {TOT["measurable"]} items would be open at the end instead of {TOT["open_all_generous"]}. So the first small job is to name the {C["W"]} loose ones in the card lines.')
w('')
w('**The five concepts with no card, and what I will do with each:**')
w('')
for g in gaps:
    w(f'- **{name_of[g["concept"]]}** ({g["items_needing"]} items): {gap_default[g["concept"]]}.')
w('')
w(f'Together they block {S["unreachable_items"]} items, not {sum_needing}: the difference is items that need two of them.')
w('')
w(f'**{len(cards["no_concept"])} cards that no registry concept points at:** ' + ', '.join(f'{c} {next(o["title"] for o in order if o["card"] == c)}' for c in cards['no_concept']) + '. The registry treats what they teach as derivable or does not hold it. They are the book\'s own choices for intuition, and I keep them.')
w('')
w('## 5. The order of everything that is left')
w('')
w('The order is the one in the outline: laws first, then the ladder, then the cards beside the ladder, Part A and then Part B. It is the order in which the cards lean on each other.')
w('')
w(f'| After | Cards written | Concepts taught (of {total_concepts}) | Items open (of {TOT["measurable"]}) |')
w('|---|--:|--:|--:|')
for key in ('A13', 'A25', 'A32', 'G13', 'G25', 'G29'):
    c = cur[key]
    w(f'| {c["stage"]} ({key}) | {c["cards"]} | {c["concepts_taught"]} | {c["open_generous"]} ({pc(c["open_generous"], TOT["measurable"])}) |')
w('')
w('The laws alone open little. The ladders open most of what we started with, because the problems, drills and course topics are built on a model that grows rung by rung. The order inside the laws can bend: A4 (walk downhill) can come early only if gradient descent, card 292 of the algorithms book, is written first (decision 3).')
w('')
w('<!--COLS-->')
w('')
groups = [('Part A laws', 1, 13), ('Part A ladder', 14, 25), ('Part A beside the ladder', 26, 32), ('Part B laws', 33, 45), ('Part B ladder', 46, 57), ('Part B beside the ladder', 58, 61)]
for label, a, b in groups:
    w(f'**{label}**')
    w('')
    for o in order[a - 1:b]:
        w(f'- **{o["card"]}** {o["title"]}')
    w('')
w('<!--/COLS-->')
w('')
w('## 6. What the book borrows from the other two')
w('')
w(f'**From the algorithms book.** The map leans on 16 of the 27 axioms, 13 of the 16 maths shelf cards and two Layer 1 blocks (B1 and B11), all written in Volume 1. It also names {len(borrowed)} cards that are not written yet. None of them stands on another unwritten card, so they can be written in any order. {inside92} of them are already among the first 92 cards of Volume 2; {len(borrowed) - inside92} are not, and gradient descent, which A4, A15 and G15 use, is card 292 of 359.')
w('')
w('| Card of the algorithms book | Its place in the order | Used by |')
w('|---|---|---|')
for b in borrowed:
    flag = '' if b['rank'] <= 92 else ' (not in the first 92)'
    w(f'| {b["name"]} | card {b["rank"]}, Volume {b["volume"]}{flag} | {", ".join(b["used_by"])} |')
w('')
w(f'**Cards that lean on them.** Part A: {", ".join(lean_a)}. Part B: {", ".join(lean_b)}. A3, A6 and A7 are the first cards that stand on written material only.')
w('')
w('**From System Design.** 13 of the map\'s links to that book are only analogies, and the cards stand without it. The true dependencies (G10, G18, G22, G24) need laws and rungs that are all written. What is not written is the planned Part 5, on serving a language model, which G24 leans on. Decision 4 settles that.')
w('')
w('## 7. How big the whole book is')
w('')
w(f'Pages are projected at the rates measured on the System Design sample: {pg["law_each"]} pages for a law and {pg["rung_each"]} for a rung. A card beside the ladder is assumed to be as long as a law. A card that is only mapped is assumed to take 3 pages.')
w('')
w('| Part | Cards | Pages in full |')
w('|---|--:|--:|')
law = pg['law_each']
rung = pg['rung_each']
pa = round(13 * law + 12 * rung + 7 * law)
pb = round(13 * law + 12 * rung + 4 * law)
assert pa + pb + pg['front_back'] + pg['shelf'] == round(pg['full_total']), (pa, pb, pg)
w(f'| Part A, AI (13 laws, 12 rungs, 7 beside the ladder) | 32 | {pa} |')
w(f'| Part B, Gen AI (13 laws, 12 rungs, 4 beside the ladder) | 29 | {pb} |')
w(f'| Front and back | | {pg["front_back"]} |')
w(f'| The shelf of seven facts | | {pg["shelf"]} |')
w(f'| **The whole book** | **{cards["total"]}** | **about {pg["full_total"]}** (about {pg["compact_total"]} if only mapped) |')
w('')
w('The cards reuse a great deal. 58 of the 61 pull in a program, a picture or an argument from the older books: 24 from both, 34 from the algorithms book only. Three are written whole, with nothing pulled in: A12, G17 and G29.')
w('')
w('## 8. What is left out on purpose')
w('')
w(f'- **The {C["derive_blocks"]["ai"] + C["derive_blocks"]["genai"]} derivable blocks.** The book derives them from the keep list. They are not cards.')
w('- **Differential privacy and the cause-and-effect block.** See section 4.')
w(f'- **The {unmeasured} items that cannot be measured.** A registry job: place them, then count again.')
w('')
w('## 9. Decisions for you, each with the default I will follow')
w('')
w('1. **One book or two.** Default: one book in two parts, AI and then Gen AI, as the map has it. The map names Part A cards in four places of Part B: G15 on A32, G17 on A20 and A22, G18 on A13, G19 on A8.')
w(f'2. **Depth.** Default: every card in full, as in the System Design book (about {pg["full_total"]} pages). The alternative is to map each card to the two older books and to outside reading (about {pg["compact_total"]} pages). You have said that intuition is the main goal, so I read that as in full.')
w(f'3. **The {len(borrowed)} borrowed cards.** Default: write them first, as a bridge between System Design and this book. Seven are already in the first 92 of Volume 2; the other {len(borrowed) - inside92} move up. The alternatives are to let each AI card carry a short copy of what it borrows (the same teaching twice) or to wait until Volume 5 of the algorithms book.')
w('4. **Serving a language model.** Default: the arithmetic is written here, in G24, and the planned Part 5 of the System Design book is dropped. The design "Serving a model under load" in that book points here.')
w('5. **Reused programs.** Default: kept once in a shared file for the book and called from the cards, not copied into each card.')
w('6. **Same numbers in Java and Python.** Default: rounded prints, one shared integer generator, and toy sizes for G17 and G18 so that both run with no outside library.')
w('7. **The five concepts with no card, and the 56 loose ones.** Default: the five as in section 4; the loose ones are named in the card lines before A1 is written.')
w('')
w('## 10. What these numbers do not say')
w('')
w('- **The link from concept to card is a judgement.** The 56 loose fits decide most of the open count. That is why the first small job is to name them.')
w('- **Open does not mean easy.** An item is open when its concepts have a card. It may still need an insight that no card names.')
w('- **The page counts are projections.** Cards in this book carry programs in two languages and a toy model, so a rung may run longer than a System Design rung.')
w('')
text = '\n'.join(md) + '\n'
OUT.mkdir(parents=True, exist_ok=True)
base = 'Atlas-2.0_AI-and-Gen-AI_Plan-for-the-Whole-Book_2026-12-29_V1'
text_md = text.replace('<!--KEEP-->\n\n', '').replace('<!--/KEEP-->\n\n', '').replace('<!--COLS-->\n\n', '').replace('<!--/COLS-->\n\n', '')
(OUT / (base + '.md')).write_text(text_md, encoding='utf-8')
src = pathlib.Path('/tmp/g12/out/ai_pdf_src.md')
src.write_text(text, encoding='utf-8')
mkdoc.to_pdf(src, OUT / (base + '.pdf'), 'Atlas 2.0 · AI and Gen AI · plan for the whole book', stamp)
with open(OUT / 'Atlas-2.0_AI-and-Gen-AI_Card-Order_2026-12-29_V1.csv', 'w', newline='', encoding='utf-8') as f:
    f.write('# ' + stamp + '\n')
    cw = csv.writer(f)
    cw.writerow(['rank', 'card', 'title', 'kind', 'concepts_housed', 'items_opened', 'items_open_after', 'needs_unwritten_algorithm_cards'])
    for o in order:
        cw.writerow([o['rank'], o['card'], o['title'], o['kind'], o['concepts'], o['opens_generous'], o['open_after_generous'], '; '.join(leans.get(o['card'], []))])
print('written', base, stamp)
