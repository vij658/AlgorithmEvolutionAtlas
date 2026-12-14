#!/usr/bin/env python3
"""Build views/atlas.html: the Atlas as it stands, in one self-contained page you can open in any browser.

  python3 -I tools/build_atlas_view.py                 views/atlas.html for this repository (public inputs only)
  python3 -I tools/build_atlas_view.py --out FILE      write somewhere else
  python3 -I tools/build_atlas_view.py --root DIR      build for another tree
  python3 -I tools/build_atlas_view.py --private       also show links to private inputs (for your own eyes; never commit that file)

It reads data/ through the same loaders atlas.py uses and changes nothing. Everything on the page comes from the data,
so the page can never say more than the data does. A stage that has not run yet is shown as pending, never as "none".
"""
import argparse
import collections
import json
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import atlas  # noqa: E402

TEMPLATE = HERE / 'atlas_view_template.html'
LEDGER_SHOWN = 25


def item_label(ctx, orig, dim, item):
    """What a linked item is, in words. Mirrors what the pack prints, so the page and the pack never disagree."""
    if dim == 'D01':
        r = ctx.lc.get(item)
        return f"#{item} {r['title']} ({r['difficulty'][:1]})" if r else f'#{item}'
    if dim == 'D02':
        return item[4:] if item.startswith('tag:') else item
    if dim == 'D03':
        r = orig.get(item)
        return f"{item} {r['name']}" if r else item
    if dim == 'D09':
        if item in ctx.chapters:
            c = ctx.chapters[item]
            sec = ctx.sections.get(c['section'], {}).get('name', '').title()
            return f"Ch.{item} {c['title']} [{c['section']}{' ' + sec if sec else ''}]"
        if item in ctx.variants:
            v = ctx.variants[item]
            return f"variant {item} {v['name']} (in Ch.{v['chapter']}" + (f", Pattern {v['patterns']})" if v['patterns'] else ')')
        if item in ctx.aprob:
            p = ctx.aprob[item]
            return f"problem {item} {p['title']} (in Ch.{p['chapter']})"
    return item


def chapter_of(ctx, item):
    if item in ctx.chapters:
        return item
    if item in ctx.variants:
        return ctx.variants[item]['chapter']
    if item in ctx.aprob:
        return ctx.aprob[item]['chapter']
    return None


def build_data(root, private=False):
    ctx = atlas.Ctx(root)
    ideas = ctx.ideas
    lvmap, cyc = ctx.lv
    sk = ctx.done('skeleton')

    def shown(dim):
        return private or ctx.dimrow.get(dim, {}).get('visibility') != 'private'

    orig = {r['origin'][4:]: r for r in ideas.values() if r['origin'].startswith('D03:')}
    verdict = {}
    for r in ctx.ledger:
        if r['stage'] == 'verify':
            verdict[r['idea_id']] = r['result']
    by_ch = collections.defaultdict(set)
    if shown('D09'):
        for l in ctx.links:
            if l['dim'] == 'D09':
                ch = chapter_of(ctx, l['item_id'])
                if ch:
                    by_ch[ch].add(atlas.canon(ideas, l['idea_id']))

    def book_map(i):
        """Ideas the book's story puts before and after this one. A map of how things evolved, not a list of prerequisites."""
        mine = sorted({chapter_of(ctx, l['item_id']) for l in ctx.by_idea.get(i, []) if l['dim'] == 'D09'} - {None})
        out = []
        for kind in ('came_from', 'leads_to'):
            got = []
            for ch in mine:
                for ref in ctx.edges.get((ch, kind), []):
                    for j in sorted(by_ch.get(ref, ())):
                        if j != i and j not in got:
                            got.append(j)
            out.append(got[:8])
        return out

    wanted = set()          # LeetCode numbers the page mentions, so it can show a title and a link for each
    recs = []
    for i, r in ideas.items():
        rec = {'id': i, 'n': r['name'], 'k': r['kind'], 'c': int(r['category_no']) if str(r['category_no']).isdigit() else 0,
               'cn': r['category'], 's': r['subcategory'], 'o': r['origin']}
        if r['merged_into']:
            rec['m'] = r['merged_into']
            recs.append(rec)
            continue
        rec['lv'] = lvmap[i] if i in sk else None            # None means the skeleton stage has not reached this idea
        rec['nd'] = [q for q in (atlas.canon(ideas, p) for p in atlas.split(r['needs'])) if q in ideas and q != i]
        rec['gl'] = r['glue']
        rec['ln'] = [[l['dim'], l['item_id'], l['role'], l['match'], l['confidence'], item_label(ctx, orig, l['dim'], l['item_id'])]
                     for l in sorted(ctx.by_idea.get(i, []), key=lambda x: (x['dim'], x['item_id'])) if shown(l['dim'])]
        wanted |= {l[1] for l in rec['ln'] if l[0] == 'D01'}
        pl = atlas.placed(ctx, i)
        if pl:
            rec['pl'] = [[p['problem_id'], p['delta'], p['confidence'], p['also_needs']] for p in pl]
            wanted |= {p['problem_id'] for p in pl}
        mf, mt = book_map(i)
        if mf:
            rec['mf'] = mf
        if mt:
            rec['mt'] = mt
        if i in verdict:
            rec['ck'] = verdict[i]
        cp = ctx.card_path(i)
        if cp.exists():
            fm, secs, _ = atlas.read_card(cp)
            fm = fm or {}
            rec['cd'] = {'st': fm.get('status', ''), 'dt': fm.get('date', ''), 'h': fm.get('pack_hash', ''),
                         'stale': fm.get('pack_hash') != atlas.build_pack(ctx, i)[1],
                         'secs': {k: secs[k] for k in atlas.SECTIONS if k in secs}}
            for cells in atlas.table_rows(secs.get('Problems', '')):
                if cells and cells[0].isdigit():
                    wanted.add(cells[0])
        recs.append(rec)

    lcs = {}
    for n in sorted(wanted, key=lambda x: (int(x) if x.isdigit() else 10 ** 9, x)):
        p = ctx.lc.get(n)
        if p:
            lcs[n] = [p['title'], p['difficulty'][:1], 1 if p['premium'] == 'yes' else 0, p['slug']]

    dim_rows = []
    for d in ctx.reg:
        if not shown(d['id']):
            continue
        ls = [l for l in ctx.links if l['dim'] == d['id']]
        dim_rows.append({'id': d['id'], 'n': d['name'], 'k': d['kind'], 'it': d['items'], 'v': d['visibility'], 'st': d['status'],
                         'as': d['as_of'], 'lic': d['licence'], 'use': d['how_used'], 'lim': d['limits'],
                         'nl': len(ls), 'ni': len({atlas.canon(ideas, l['idea_id']) for l in ls})})

    stages = collections.OrderedDict((s, {'ok': 0, 'fail': 0, 'last': ''}) for s in atlas.STAGES)
    for r in ctx.ledger:
        s = stages.get(r['stage'])
        if s is not None:
            s['fail' if r['result'] == 'fail' else 'ok'] += 1
            s['last'] = max(s['last'], r['date'])
    ledger = [[r['date'], r['idea_id'], r['stage'], r['result'], r['note']] for r in ctx.ledger[-LEDGER_SHOWN:]][::-1]
    built = max([r['date'] for r in ctx.ledger] or [''])

    return {'meta': {'built': built, 'public': not private, 'problems': len(ctx.lc), 'cycle': cyc,
                     'merged': sum(1 for r in ideas.values() if r['merged_into'])},
            'ideas': recs, 'lcs': lcs, 'dims': dim_rows, 'stages': stages, 'ledger': ledger}


def render(data):
    """The page is the template with the data written into it. '<' is escaped inside the data so no card text can end the
    script block or open a comment; the page itself escapes everything it writes into the document."""
    blob = json.dumps(data, ensure_ascii=False, separators=(',', ':'))
    blob = blob.replace('<', '\\u003c').replace('\u2028', '\\u2028').replace('\u2029', '\\u2029')
    return TEMPLATE.read_text(encoding='utf8').replace('/*__DATA__*/', blob)


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter, allow_abbrev=False)
    ap.add_argument('--root', default=str(HERE.parent))
    ap.add_argument('--out', help='default: views/atlas.html under the root')
    ap.add_argument('--private', action='store_true', help='also show links to private inputs')
    a = ap.parse_args(argv)
    root = pathlib.Path(a.root).resolve()
    out = pathlib.Path(a.out) if a.out else root / 'views' / 'atlas.html'
    data = build_data(root, a.private)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(render(data), encoding='utf8')
    live = [r for r in data['ideas'] if 'm' not in r]
    print(f"wrote {out} ({out.stat().st_size / 1e6:.2f} MB): {len(live)} ideas, "
          f"{sum(1 for r in live if r['lv'] is not None)} with parents decided, {sum(1 for r in live if 'cd' in r)} cards, "
          f"{sum(len(r.get('pl', [])) for r in live)} placed problems"
          + ('' if not a.private else ' (PRIVATE build: do not commit)'))
    return 0


if __name__ == '__main__':
    sys.exit(main())
