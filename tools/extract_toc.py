#!/usr/bin/env python3
"""Turn the Evolutionary Atlas table-of-contents Word files into plain rows.

Reads the 31 v2 installment files from a folder of .docx files. The Word files are only read.

    python3 -I tools/extract_toc.py DOCS_DIR [OUT_DIR]

DOCS_DIR is book/evolutionary-atlas-toc/navigator/docs in the Atlas repository.
OUT_DIR defaults to data/ next to this tools/ folder.

Writes
  atlas-chapters.csv   one row per chapter: label, title, section, family labels, installment file
  atlas-sections.csv   eras, parts, sub-parts and appendices, with period and guiding question
  atlas-edges.csv      "Came from", "Leads to", "Relationships" and "Evolution Tree" lines,
                       with the chapter labels found in the text
  atlas-problems.csv   every line under "Canonical Problems", with Pattern / Blind / Foundation labels split out
  atlas-labels.csv     the same, plus every other line that carries a label (variants, family lines)
  atlas-variants.csv   every line under a chapter's "Variants" heading: the small ideas inside a chapter
  crosswalk-atlas-lc.csv  canonical problems matched to leetcode-problems.csv by title (when that file is in OUT_DIR):
                       'exact-title' rows are certain, 'title-contained' rows are proposals for a person to check

The labels are copied as written. Nothing here decides which source is right; the report at the
end only says where the Word files disagree with themselves.
"""
import collections
import csv
import glob
import html
import os
import re
import sys
import zipfile

P = re.compile(r'<w:p[ >].*?</w:p>', re.S)
RE_CH = re.compile(r'^Chapter (0\.\d+|\d+) \| (.+)$')
RE_ML = re.compile(r'^(?:Chapter )?(ML-[A-G]\d+) \| (.+)$')
RE_BARE = re.compile(r'^(\d{1,3}) \| (.+)$')           # chapters 163-179 are written without the word "Chapter"
RE_SIGN = re.compile(r'^↩ Came from: (.*?) ↪ Leads to: (.*)$')
RE_SUB = re.compile(r'^((?:ML-[A-G]\d+|\d+)(?:\.\d+)+) (.+)$')
RE_ERA = re.compile(r'^ERA (\d+)$')
RE_PART = re.compile(r'^PART (0|I|II|III|IV|V)$')
RE_SUBPART = re.compile(r'^SUB-PART ([A-G]) — (.+)$')
RE_APPX = re.compile(r'^Appendix ([A-H]): (.+)$')
RE_LABEL = re.compile(r'(Pattern|Blind|Foundation|Family)(\d+|—)')
RE_ONLY_LABELS = re.compile(r'^(?:(?:Pattern|Blind|Foundation|Family)(?:\d+|—)(?:/|, )?)+$')
RE_REF = re.compile(r'\((?:Ch\.|Chapter) ?(0\.\d+|\d+|ML-[A-G]\d+)\)|\((0\.\d+|ML-[A-G]\d+)\)')
RE_ERAREF = re.compile(r'\((?:ERA|Era) (\d+)\)')


def read_lines(path):
    x = zipfile.ZipFile(path).read('word/document.xml').decode('utf8')
    out = []
    for para in P.findall(x):
        t = re.sub(r'<w:tab/>', ' ', para)
        t = re.sub(r'<w:br[^>]*/>', ' ', t)
        t = html.unescape(re.sub(r'<[^>]+>', '', t)).strip()
        if t:
            out.append(re.sub(r'[ \t]+', ' ', t))
    return out


def installment_no(name):
    m = re.search(r'part0_installment(\d+)', name) or re.search(r'_installment(\d+)', name)
    return int(m.group(1)) if m else 0


def refs_of(text):
    return [a or b for a, b in RE_REF.findall(text)]


def label_cols(text):
    toks = RE_LABEL.findall(text)
    return {
        'patterns': ' '.join(v for k, v in toks if k == 'Pattern' and v != '—'),
        'blind': ' '.join(v for k, v in toks if k == 'Blind' and v != '—'),
        'foundation': ' '.join(v for k, v in toks if k == 'Foundation' and v != '—'),
        'foundation_none': 'Y' if ('Foundation', '—') in toks else '',
    }


def parse(docs_dir):
    files = sorted(glob.glob(os.path.join(docs_dir, '*_v2_*.docx')),
                   key=lambda f: (0 if 'part0' in f else 1, installment_no(os.path.basename(f))))
    chapters, edges, problems, sections, labelled, variants = [], [], [], [], [], []
    cur, section, canon, var = None, '', None, None
    for f in files:
        base = os.path.basename(f)[:-5]
        lines = read_lines(f)
        for i, ln in enumerate(lines):
            nxt = lines[i + 1:i + 4] + [''] * 3
            m = RE_ERA.match(ln)
            if m and nxt[0]:
                section = 'ERA ' + m.group(1)
                q = nxt[2] if nxt[2][:1] in '"“' else ''
                sections.append({'section': section, 'name': nxt[0], 'period': nxt[1], 'question': q.strip('"“”'), 'file': base})
                continue
            m = RE_PART.match(ln)
            if m and nxt[0] and not nxt[0].startswith('Chapter'):
                section = 'PART ' + m.group(1)
                sections.append({'section': section, 'name': nxt[0], 'period': nxt[1] if re.search(r'\d', nxt[1]) else '', 'question': '', 'file': base})
                continue
            m = RE_SUBPART.match(ln)
            if m:
                section = 'ML-' + m.group(1)
                sections.append({'section': section, 'name': m.group(2), 'period': '', 'question': '', 'file': base})
                continue
            if ln == 'THE CLOSING CHAPTERS':
                section = 'CLOSING'
                sections.append({'section': section, 'name': ln, 'period': '', 'question': '', 'file': base})
                continue
            m = RE_APPX.match(ln)
            if m:
                sections.append({'section': 'APPENDIX ' + m.group(1), 'name': m.group(2), 'period': '', 'question': '', 'file': base})
                cur = None
                continue
            m = RE_CH.match(ln) or RE_ML.match(ln) or RE_BARE.match(ln)
            if m:
                label = m.group(1)
                sec = 'PART 0' if label.startswith('0.') else (label[:4] if label.startswith('ML-') else section)
                cur = {'label': label, 'title': m.group(2), 'section': sec, 'file': base, 'signposts': False,
                       'family': '', 'family_patterns': ''}
                chapters.append(cur)
                canon = var = None
                continue
            if cur is None:
                continue
            m = RE_SIGN.match(ln)
            if m:
                cur['signposts'] = True
                for kind, text in (('came_from', m.group(1)), ('leads_to', m.group(2))):
                    edges.append({'chapter': cur['label'], 'kind': kind, 'refs': ' '.join(refs_of(text)),
                                  'eras': ' '.join(RE_ERAREF.findall(text)), 'text': text})
                continue
            m = RE_SUB.match(ln)
            if not m or not m.group(1).startswith(cur['label'] + '.'):
                continue
            sid, text = m.group(1), m.group(2)
            low = text.lower()
            depth = sid.count('.')
            if canon and not sid.startswith(canon + '.'):
                canon = None
            if var and not sid.startswith(var + '.'):
                var = None
            if low.startswith('canonical problems'):
                canon = sid
            elif low.startswith('variants'):
                var = sid
            elif canon and depth == canon.count('.') + 1:
                segs = text.split(' — ')
                lab = ' '.join(x.replace(' ', '') for x in segs[1:] if RE_ONLY_LABELS.match(x.replace(' ', '')))
                note = ' — '.join(x for x in segs[1:] if not RE_ONLY_LABELS.match(x.replace(' ', '')))
                problems.append(dict(role='problem', chapter=cur['label'], line=sid, title=segs[0], note=note, **label_cols(lab)))
            elif var and depth == var.count('.') + 1:
                name, _, desc = text.partition(' — ')
                variants.append(dict(chapter=cur['label'], line=sid, name=name, desc=desc, patterns=label_cols(text)['patterns']))
            if not canon and RE_LABEL.search(text):
                labelled.append(dict(role='family' if low.startswith('family ') else 'variant', chapter=cur['label'],
                                     line=sid, title=text.split(' — ')[0], note='', **label_cols(text)))
            if low.startswith('relationships'):
                edges.append({'chapter': cur['label'], 'kind': 'relationship', 'refs': ' '.join(refs_of(text)),
                              'eras': ' '.join(RE_ERAREF.findall(text)), 'text': text})
            elif low.startswith('evolution tree'):
                edges.append({'chapter': cur['label'], 'kind': 'evolution', 'refs': '', 'eras': '', 'text': text})
            elif low.startswith('family ') and 'label' in low:
                cur['family'] = ' '.join(re.findall(r'Family(\d+)', text))
                cur['family_patterns'] = ' '.join(re.findall(r'Pattern(\d+)', text))
    best = {}
    for sec in sections:                     # a part header is repeated at the top of each installment; keep the fullest
        k = sec['section']
        if k not in best or len(sec['name']) + len(sec['period']) > len(best[k]['name']) + len(best[k]['period']):
            best[k] = sec
    uniq = list(best.values())
    return chapters, edges, problems, uniq, labelled, variants


def norm(t):
    t = t.lower().replace('&', 'and')
    t = re.sub(r'\([^)]*\)', ' ', t)
    return re.sub(r'[^a-z0-9]+', ' ', t).strip()


def lc_crosswalk(problems, lc_path):
    rows = list(csv.DictReader(open(lc_path, encoding='utf8')))
    by = collections.defaultdict(list)
    for r in rows:
        if r['kind'] == 'algo':
            by[norm(r['title'])].append(r['id'])
    out, stats = [], collections.Counter()
    for p in problems:
        t = norm(p['title'])
        ids = by.get(t, [])
        if len(ids) == 1:
            out.append(('D09', p['line'], 'D01', ids[0], 'exact-title', 'high'))
            stats['exact'] += 1
            continue
        near = set()
        if len(t) >= 16 and not ids:
            for lt, lids in by.items():
                if len(lids) == 1 and len(lt) >= 16 and (f' {t} ' in f' {lt} ' or f' {lt} ' in f' {t} '):
                    near.add(lids[0])
        if len(near) == 1:
            out.append(('D09', p['line'], 'D01', next(iter(near)), 'title-contained', 'review'))
            stats['contained'] += 1
        else:
            stats['none'] += 1
    return out, stats


def write_csv(path, rows, cols):
    with open(path, 'w', newline='', encoding='utf8') as fh:
        w = csv.DictWriter(fh, fieldnames=cols, extrasaction='ignore', lineterminator='\n')
        w.writeheader()
        for r in rows:
            w.writerow(r)


def ch_key(label):
    if label.startswith('ML-'):
        return (2, label)
    return (0, int(label.split('.')[1])) if label.startswith('0.') else (1, int(label))


def collapse(titles):
    """Titles that differ only by one being the start of the other are one problem."""
    keep = []
    for t in sorted({norm(t) for t in titles}, key=len):
        if not any(t.startswith(k) or k.startswith(t) for k in keep):
            keep.append(t)
    return keep


def checks(chapters, edges, problems, sections, labelled, variants, stats):
    out = []
    labels = [c['label'] for c in chapters]
    nums = sorted(int(l) for l in labels if l.isdigit())
    p0 = [l for l in labels if l.startswith('0.')]
    ml = [l for l in labels if l.startswith('ML-')]
    out.append(f"chapters: {len(chapters)} = {len(nums)} numbered (1-{nums[-1]}) + {len(p0)} in Part 0 + {len(ml)} in the ML Era")
    out.append(f"duplicate labels: {sorted({l for l in labels if labels.count(l) > 1}, key=ch_key) or 'none'}; "
               f"gaps in 1-{nums[-1]}: {[n for n in range(1, nums[-1] + 1) if n not in set(nums)] or 'none'}")
    out.append('ML chapters per sub-part: ' + ', '.join(f'{k} {v}' for k, v in sorted(collections.Counter(l[3] for l in ml).items())))
    eras = [s for s in sections if s['section'].startswith('ERA')]
    out.append(f"eras: {len(eras)} ({', '.join(s['section'][4:] for s in eras)}); "
               f"parts: {sum(1 for s in sections if s['section'].startswith('PART'))}; "
               f"appendices: {sum(1 for s in sections if s['section'].startswith('APPENDIX'))}")
    have = set(labels)
    cf, lt = collections.defaultdict(set), collections.defaultdict(set)
    for e in edges:
        if e['kind'] == 'came_from':
            cf[e['chapter']].update(e['refs'].split())
        elif e['kind'] == 'leads_to':
            lt[e['chapter']].update(e['refs'].split())
    out.append(f"chapters with no Came-from/Leads-to line: {[c['label'] for c in chapters if not c['signposts']]}")
    out.append(f"signpost links: came-from {sum(map(len, cf.values()))}, leads-to {sum(map(len, lt.values()))}; "
               f"pointing at a chapter with no header: {sorted({(c, r) for d in (cf, lt) for c, rs in d.items() for r in rs if r not in have}) or 'none'}")
    one_way = sorted({(a, b) for b, as_ in cf.items() for a in as_ if a in have and b not in lt.get(a, set())}, key=lambda t: ch_key(t[0]))
    fwd = sum(1 for a, bs in lt.items() for b in bs if b in have and a not in cf.get(b, set()))
    out.append(f"B says came-from A but A does not list B under leads-to: {one_way or 'none'}")
    out.append(f"A lists B under leads-to but B does not list A under came-from: {fwd} (mostly 'used by' links, not errors)")
    rel = [e for e in edges if e['kind'] == 'relationship']
    out.append(f"relationship lines {len(rel)}, labelled links {sum(len(e['refs'].split()) for e in rel)}; "
               f"pointing at a missing chapter: {sorted({(e['chapter'], r) for e in rel for r in e['refs'].split() if r not in have}) or 'none'}")
    out.append(f"canonical-problem lines {len(problems)} in {len({p['chapter'] for p in problems})} chapters; "
               f"variant lines {len(variants)} in {len({v['chapter'] for v in variants})} chapters")
    allrows = problems + labelled
    for kind, top in (('blind', 75), ('foundation', 25), ('patterns', 99)):
        used = {int(x) for r in allrows for x in r[kind].split()}
        out.append(f"{kind}: {len(used)} of {top} numbers used; never used: {[n for n in range(1, top + 1) if n not in used] or 'none'}")
    for kind in ('blind', 'foundation'):
        by = collections.defaultdict(list)
        for p in problems:
            for n in p[kind].split():
                by[n].append(p['title'])
        bad = {n: collapse(ts) for n, ts in by.items() if len(collapse(ts)) > 1}
        out.append(f"{kind} numbers that point at two or more different problems (spelling variants collapsed): {len(bad)} of {len(by)} used")
    out.append(f"LeetCode crosswalk: {stats['exact']} problem lines exact-title, {stats['contained']} title-contained (review), {stats['none']} unmatched")
    return out


def main(argv):
    if len(argv) < 2:
        print(__doc__)
        return 2
    here = os.path.dirname(os.path.abspath(__file__))
    out_dir = argv[2] if len(argv) > 2 else os.path.join(os.path.dirname(here), 'data')
    chapters, edges, problems, sections, labelled, variants = parse(argv[1])
    os.makedirs(out_dir, exist_ok=True)
    write_csv(os.path.join(out_dir, 'atlas-chapters.csv'), chapters, ['label', 'title', 'section', 'family', 'family_patterns', 'signposts', 'file'])
    write_csv(os.path.join(out_dir, 'atlas-sections.csv'), sections, ['section', 'name', 'period', 'question', 'file'])
    write_csv(os.path.join(out_dir, 'atlas-edges.csv'), edges, ['chapter', 'kind', 'refs', 'eras', 'text'])
    cols = ['role', 'chapter', 'line', 'title', 'note', 'patterns', 'blind', 'foundation', 'foundation_none']
    write_csv(os.path.join(out_dir, 'atlas-problems.csv'), problems, cols)
    write_csv(os.path.join(out_dir, 'atlas-labels.csv'), problems + labelled, cols)
    write_csv(os.path.join(out_dir, 'atlas-variants.csv'), variants, ['chapter', 'line', 'name', 'desc', 'patterns'])
    stats = collections.Counter()
    lc = os.path.join(out_dir, 'leetcode-problems.csv')
    if os.path.exists(lc):
        xw, stats = lc_crosswalk(problems, lc)
        with open(os.path.join(out_dir, 'crosswalk-atlas-lc.csv'), 'w', newline='', encoding='utf8') as fh:
            w = csv.writer(fh, lineterminator='\n')
            w.writerow(['from_dim', 'from_id', 'to_dim', 'to_id', 'match', 'confidence'])
            w.writerows(xw)
    for line in checks(chapters, edges, problems, sections, labelled, variants, stats):
        print(line)
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
