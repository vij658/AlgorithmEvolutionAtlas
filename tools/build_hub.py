#!/usr/bin/env python3
"""Build views/hub.html from data/leetcode-problems.csv (+ optional pattern capture).

Usage:
  python3 tools/build_hub.py                       # public build: problems only
  python3 tools/build_hub.py --thita PATH.json     # also loads the 99-pattern capture

The pattern capture is a third-party grouping; keep that JSON (and a hub built from it)
out of public repositories.
"""
import argparse, csv, json, pathlib, re, collections

ROOT = pathlib.Path(__file__).resolve().parent.parent
# Slugs the capture uses that the upstream index spells differently: slug -> LeetCode number.
SLUG_FIX = {
    'single-element-in-a-sorted-array': 540,
    'find-the-index-of-the-first-occurrence-in-a-string': 28,
    'number-of-provinces': 547,
    'smallest-range-covering-elements-from-k-lists': 632,
    'subtree-of-another-tree': 572,
    'coin-change-ii': 518,
    'reverse-a-linked-list': 206,
    'design-add-and-search-words-data-structure': 211,
}

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--thita', help='path to thita_structure.json')
    ap.add_argument('--private-registry', help='path to dimensions-private.csv (private builds only)')
    ap.add_argument('--out', default=str(ROOT / 'views' / 'hub.html'))
    a = ap.parse_args()

    rows = list(csv.DictReader(open(ROOT / 'data' / 'leetcode-problems.csv', encoding='utf8')))
    probs = {}
    for r in rows:
        pid = int(r['id'])
        probs[pid] = dict(i=pid, t=r['title'], s=r['slug'], d=(r['difficulty'] or 'Medium')[0],
                          p=1 if r['premium'] == 'yes' else 0, k=r['kind'], tm=r['time'], sp=r['space'],
                          tg=[x for x in r['tags'].split('; ') if x])
    by_slug = {p['s']: pid for pid, p in probs.items()}

    families, patterns = [], {}
    thita_ids = collections.Counter()
    missing = []
    if a.thita:
        secs = json.load(open(a.thita, encoding='utf8'))
        for s in secs:
            if s['name'].startswith('Compare plans'):
                continue
            fam = dict(r=s['roman'], n=s['name'], ps=[])
            fi = len(families)
            for u in s['subs']:
                num = int(u['idx'].split('/')[0])
                ids = []
                for p in u['probs']:
                    pid = SLUG_FIX.get(p['slug']) or by_slug.get(p['slug'])
                    if pid is None:
                        missing.append(p['slug']); continue
                    probs[pid].setdefault('th', [])
                    if num not in probs[pid]['th']:
                        probs[pid]['th'].append(num)
                    ids.append(pid); thita_ids[pid] += 1
                patterns[num] = dict(n=u['name'], f=fi, ps=ids)
                fam['ps'].append(num)
            families.append(fam)

    algo = [p for p in probs.values() if p['k'] == 'algo']
    tagset = {t for p in algo for t in p['tg']}
    thita_algo = sum(1 for pid in thita_ids if probs[pid]['k'] == 'algo')
    counts = dict(
        total=len(probs), algo=len(algo), sql=sum(p['k']=='sql' for p in probs.values()),
        js=sum(p['k']=='js' for p in probs.values()), shell=sum(p['k']=='shell' for p in probs.values()),
        premium=sum(p['p'] for p in probs.values()),
        tagged=sum(1 for p in algo if p['tg']), tags=len(tagset),
        thita_unique=len(thita_ids), thita_multi=sum(1 for v in thita_ids.values() if v > 1),
        thita_share=round(100 * thita_algo / max(1, len(algo)), 1))
    dims = list(csv.DictReader(open(ROOT / 'data' / 'dimensions.csv', encoding='utf8')))
    if a.private_registry:
        dims += list(csv.DictReader(open(a.private_registry, encoding='utf8')))
    upstream = (ROOT / 'data' / 'UPSTREAM.txt').read_text().strip()
    data = dict(meta=dict(upstream=upstream.split('@')[-1].strip()[:8] + ' (' + upstream[-11:-1] + ')'),
                counts=counts, problems=[probs[k] for k in sorted(probs)],
                families=families, patterns={str(k): v for k, v in patterns.items()}, dims=dims)
    # JS reads patterns by numeric key; JSON object keys are strings, which works for D.patterns[n].
    blob = json.dumps(data, ensure_ascii=False, separators=(',', ':')).replace('</', '<\\/')
    html = (ROOT / 'tools' / 'hub_template.html').read_text(encoding='utf8').replace('/*__DATA__*/', blob)
    out = pathlib.Path(a.out); out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(html, encoding='utf8')
    print('wrote', out, f'({out.stat().st_size/1e6:.2f} MB)', counts, 'unmapped:', missing)

if __name__ == '__main__':
    main()
