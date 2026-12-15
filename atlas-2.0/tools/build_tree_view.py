#!/usr/bin/env python3
"""build_tree_view.py: views/tree.html, the tree of building blocks as one page that reads well on a phone.

The page shows the axioms first, then every block the walked problems stand on, layer by layer. A block's layer is one above its
tallest parent, so the layers are also the order of learning. Each block shows what it means, what it is built from (tap a name to
jump to it), and which problems it carries. The page is generated: never edit it by hand.

  python3 -I tools/build_tree_view.py             write views/tree.html
  python3 -I tools/build_tree_view.py --out FILE  write FILE instead
"""
import argparse
import collections
import datetime
import json
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import atlas  # noqa: E402
import walk  # noqa: E402

ROOT = HERE.parent
MAX_USES = 40


def collect(w):
    lvmap, _ = w.ctx.lv
    _, clos = walk.in_use(w)
    clos = set(clos) | {i for i, r in w.ideas.items() if r['kind'] == 'foundation' and not r['merged_into']}
    uses = collections.defaultdict(list)
    for pid, p in w.walked.items():
        if pid not in w.lc:
            continue
        uses[w.live(p['idea_id'])].append((pid, 'main', p['delta']))
        for x in atlas.split(p['also_needs']):
            uses[w.live(x)].append((pid, 'also', p['delta']))
    blocks = []
    for i in sorted(clos):
        r = w.ideas[i]
        mine = sorted(uses[i], key=lambda u: (u[1] != 'main', int(u[0])))
        shown = []
        for pid, role, delta in mine[:MAX_USES]:
            lc = w.lc[pid]
            shown.append({'lc': pid, 'title': lc['title'], 'slug': '' if lc['premium'] == 'yes' else lc['slug'], 'diff': lc['difficulty'][:1],
                          'role': role, 'delta': delta if role == 'main' else ''})
        blocks.append({'id': i, 'name': r['name'], 'kind': r['kind'], 'means': r['note'], 'glue': r['glue'],
                       'parents': [w.live(x) for x in atlas.split(r['needs'])], 'layer': lvmap[i], 'n': len(mine), 'uses': shown})
    blocks.sort(key=lambda b: (b['layer'], -b['n'], b['name'].lower()))
    walked, total = len(w.walked), sum(1 for r in w.lc.values() if r['kind'] == 'algo')
    return {'blocks': blocks, 'walked': walked, 'total': total, 'axioms': sum(1 for b in blocks if b['kind'] == 'foundation'),
            'layers': 1 + max((b['layer'] for b in blocks), default=0), 'date': datetime.date.today().isoformat()}


def render(data):
    tpl = (HERE / 'tree_template.html').read_text(encoding='utf8')
    blob = json.dumps(data, ensure_ascii=False, separators=(',', ':')).replace('</', '<\\/')
    stats = f"{data['axioms']} axioms · {len(data['blocks']) - data['axioms']} blocks built on them · {data['layers']} layers · {data['walked']} of {data['total']} problems walked"
    return tpl.replace('{{STATS}}', stats).replace('{{DATE}}', data['date']).replace('{{DATA}}', blob)


def main():
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    ap.add_argument('--out', default=str(ROOT / 'views' / 'tree.html'))
    a = ap.parse_args()
    w = walk.Walk(ROOT)
    data = collect(w)
    out = pathlib.Path(a.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(render(data), encoding='utf8')
    print(f"wrote {out}: {len(data['blocks'])} blocks in {data['layers']} layers, {data['walked']} problems walked")
    return 0


if __name__ == '__main__':
    sys.exit(main())
