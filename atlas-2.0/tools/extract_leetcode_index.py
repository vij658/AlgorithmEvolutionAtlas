#!/usr/bin/env python3
"""Build data/leetcode-problems.csv from a clone of kamyu104/LeetCode-Solutions (MIT).

Usage: python3 tools/extract_leetcode_index.py PATH_TO_UPSTREAM_CLONE [OUT_CSV]

Columns: id,title,slug,difficulty,premium,kind,time,space,tags
  premium = yes when the upstream table marks the problem with a lock.
  kind    = algo | sql | shell | js  (decided from the upstream solution column).
Only facts are kept: number, title, link name, difficulty, lock flag, the upstream
author's stated time/space, and the upstream author's technique tags.
"""
import csv, re, sys, pathlib

SPLIT = re.compile(r'(?<!\\)\|')
ROW = re.compile(r'^\s*\|?\s*(\d{4})\s*\|')
SKIP_TAGS = {'LintCode', 'EPI', ')', ''}

# Upstream rows whose link text and link disagree. Each was checked against LeetCode's own numbering.
TITLE_FIX = {
    559: 'Maximum Depth of N-ary Tree',
    733: 'Flood Fill',
    2093: 'Minimum Cost to Reach City With Discounts',
    2931: 'Maximum Spending After Buying Items',
}
SLUG_FIX = {
    572: 'subtree-of-another-tree',
    663: 'equal-tree-partition',
    1569: 'number-of-ways-to-reorder-array-to-get-same-bst',
    1833: 'maximum-ice-cream-bars',
    2522: 'partition-string-into-substrings-with-values-at-most-k',
    2837: 'total-traveled-distance',
    3112: 'minimum-time-to-visit-disappearing-nodes',
}
# Problems the upstream table leaves without a lock although LeetCode shows them locked (looked at one page each,
# 2026-12-19). The upstream table may miss others: treat the premium flag as "at least these".
LOCK_FIX = (
    490, 499, 505, 544, 555, 681, 683, 716, 723, 734, 737, 742,
    750, 751, 755, 760, 772, 774, 1176, 1228, 1229, 1230, 1231, 1243,
    1244, 1245, 1246, 1256, 1257, 1258, 1259, 1271, 1272, 1273, 1274, 1554,
)
# Rows where title and link still disagree and could not be settled: 3896, 3915.
# Older titles updated to today's LeetCode names (the link names already reach the right problem).
RENAMED = {
    15: '3Sum',
    18: '4Sum',
    167: 'Two Sum II - Input Array Is Sorted',
    211: 'Design Add and Search Words Data Structure',
    518: 'Coin Change II',
    547: 'Number of Provinces',
    306: 'Additive Number',                                                  # upstream typo
    1888: 'Minimum Number of Flips to Make the Binary String Alternating',   # upstream typo
}

def clean(cell):
    return cell.replace('\\|', '|').strip()

def parse_file(path, rows):
    for line in open(path, encoding='utf8'):
        m = ROW.match(line)
        if not m:
            continue
        cells = [clean(c) for c in SPLIT.split(line.strip().strip('|'))]
        pid = int(m.group(1))
        tm = re.match(r'\[([^\]]*)\]', cells[1]) if len(cells) > 1 else None
        title = tm.group(1) if tm else (cells[1] if len(cells) > 1 else '')
        title = title.replace('\\`', '`')   # markdown escape in one upstream title
        um = re.search(r'/problems/+([^/)\s]+)', cells[1]) if len(cells) > 1 else None
        slug = um.group(1) if um else re.sub(r'[^a-z0-9]+', '-', title.lower()).strip('-')
        FIX = {'Meidum': 'Medium'}   # upstream typo on a few rows
        di = next((k for k, x in enumerate(cells) if FIX.get(x, x) in ('Easy', 'Medium', 'Hard')), None)
        diff = FIX.get(cells[di], cells[di]) if di is not None else ''
        time_, space = ('', '')
        if di is not None and di >= 3:
            time_, space = cells[di - 2].strip('_'), cells[di - 1].strip('_')
        rest = cells[di + 1:] if di is not None else []
        tags = []
        for cell in rest:
            for t in cell.split(','):
                t = t.strip().strip('`').strip()
                if t and t not in SKIP_TAGS and '🔒' not in t and 'http' not in t:
                    tags.append(t)
        lang = cells[2] if len(cells) > 2 else ''
        if 'MySQL' in lang: kind = 'sql'
        elif 'Shell' in lang: kind = 'shell'
        elif 'TypeScript' in lang or 'JavaScript' in lang: kind = 'js'
        else: kind = 'algo'
        rows[pid] = dict(id=pid, title=title, slug=slug, difficulty=diff,
                         premium='yes' if '🔒' in line else 'no', kind=kind,
                         time=time_, space=space, tags='; '.join(dict.fromkeys(tags)))

def main():
    up = pathlib.Path(sys.argv[1])
    out = pathlib.Path(sys.argv[2] if len(sys.argv) > 2 else 'data/leetcode-problems.csv')
    rows = {}
    for name in ('0001-1000.md', '1001-2000.md', '2001-3000.md', 'README.md'):
        parse_file(up / name, rows)
    for pid, title in TITLE_FIX.items():
        rows[pid]['title'] = title
    for pid, title in RENAMED.items():
        rows[pid]['title'] = title
    for pid, slug in SLUG_FIX.items():
        rows[pid]['slug'] = slug
    for pid in LOCK_FIX:
        rows[pid]['premium'] = 'yes'
    out.parent.mkdir(parents=True, exist_ok=True)
    with open(out, 'w', newline='', encoding='utf8') as f:
        w = csv.DictWriter(f, fieldnames=list(next(iter(rows.values())).keys()))
        w.writeheader()
        for pid in sorted(rows):
            w.writerow(rows[pid])
    kinds = {}
    for r in rows.values(): kinds[r['kind']] = kinds.get(r['kind'], 0) + 1
    print(len(rows), 'problems;', sum(r['premium'] == 'yes' for r in rows.values()), 'premium;', kinds)

if __name__ == '__main__':
    main()
