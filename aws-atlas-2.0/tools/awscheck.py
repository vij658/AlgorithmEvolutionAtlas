# V12 · 2026-12-23 09:33 CST
"""The checks for the AWS Atlas data. run() prints every ERROR and WARN and returns the number of errors."""
import datetime
import math
import pathlib
import re
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import awsdata as d  # noqa: E402

ERR, WARN = [], []
SRC_KINDS = {'aws-official', 'paper', 'case-study', 'original', 'video'}
CHECKED = {'yes', 'listed', 'no'}
FAMILY = {'Q': 'Quantities', 'D': 'Distributed', 'M': 'AWS'}


def err(where, msg):
    ERR.append('ERROR %s: %s' % (where, msg))


def warn(where, msg):
    WARN.append('WARN  %s: %s' % (where, msg))


def cols_ok(name, rows, cols):
    if not rows:
        return True
    for r in rows:
        # a row with more or fewer cells than the header: usually a comma inside a cell that is not in quotes
        if None in r or any(v is None for v in r.values()):
            err(name, 'row %s has the wrong number of cells (a cell that holds a comma must be in quotes)' % next(iter(r.values())))
    miss = [c for c in cols if c not in rows[0]]
    if miss:
        err(name, 'missing columns: ' + ', '.join(miss))
        return False
    return True


def own_text(where, s, maxw=None):
    s = s or ''
    if 'http' in s.lower():
        err(where, 'a URL in an own-words field (URLs live only in sources.csv and outages.csv)')
    if maxw and d.words(s) > maxw:
        err(where, 'too long: %d words, at most %d' % (d.words(s), maxw))
    if d.long_quotes(s):
        err(where, 'a quotation of 16 words or more; use your own words')


def unique(name, rows, key):
    seen = {}
    for r in rows:
        k = r[key]
        if k in seen:
            err(name + ' ' + k, 'duplicate id')
        seen[k] = r
    return seen


def check_layers():
    rows = d.load('layers.csv')
    cols_ok('layers.csv', rows, ['layer', 'name', 'pressure', 'breaks_below', 'opens_with'])
    if sorted(int(r['layer']) for r in rows) != list(range(10)):
        err('layers.csv', 'layers must be 0 to 9, each once')


def check_lenses():
    rows = d.load('lenses.csv')
    cols_ok('lenses.csv', rows, ['lens_id', 'name', 'asks'])
    return set(unique('lenses.csv', rows, 'lens_id'))


def check_sources():
    rows = d.load('sources.csv')
    cols_ok('sources.csv', rows, ['source_id', 'kind', 'title', 'by', 'year', 'url', 'checked', 'as_of'])
    src = unique('sources.csv', rows, 'source_id')
    for k, r in src.items():
        w = 'sources.csv ' + k
        if r['kind'] not in SRC_KINDS:
            err(w, 'kind must be one of ' + ', '.join(sorted(SRC_KINDS)))
        if r['checked'] not in CHECKED:
            err(w, 'checked must be yes, listed or no')
        if r['url'] and not r['url'].startswith('https://'):
            err(w, 'url must start with https://')
        if r['checked'] in ('yes', 'listed') and not r['url']:
            err(w, 'a source that was read or listed needs its url')
        if r['checked'] == 'yes':
            ad = d.parse_date(r['as_of'])
            if not ad:
                err(w, 'a source that was read needs as_of (YYYY-MM-DD)')
            elif ad > d.today():
                err(w, 'as_of is in the future')
    return src


def check_axioms_basic():
    rows = d.load('axioms.csv')
    cols_ok('axioms.csv', rows, ['axiom_id', 'family', 'name', 'kind', 'statement', 'referee_kind', 'facts', 'status', 'note'])
    ax = unique('axioms.csv', rows, 'axiom_id')
    for k, r in ax.items():
        w = 'axioms.csv ' + k
        if not re.match(r'^[QDM]\d\d$', k):
            err(w, 'id must look like Q01, D01 or M01')
        elif FAMILY[k[0]] != r['family']:
            err(w, 'family %s does not match the id letter (%s)' % (r['family'], FAMILY[k[0]]))
        if r['kind'] not in ('Logic', 'Fact'):
            err(w, 'kind must be Logic or Fact')
        if (r['kind'] == 'Fact') != (r['family'] == 'AWS'):
            err(w, 'Fact axioms are exactly the AWS family')
        if r['referee_kind'] not in ('identity', 'exhaustive', 'simulation', 'cited'):
            err(w, 'referee_kind must be identity, exhaustive, simulation or cited')
        if r['status'] not in ('draft', 'ok'):
            err(w, 'status must be draft or ok')
        own_text(w, r['statement'], 75)
    return ax


def check_facts(src, ax):
    rows = d.load('facts.csv')
    cols_ok('facts.csv', rows, ['fact_id', 'claim', 'source_id', 'as_of', 'recheck', 'status', 'axiom', 'note'])
    facts = unique('facts.csv', rows, 'fact_id')
    for k, r in facts.items():
        w = 'facts.csv ' + k
        own_text(w, r['claim'], 90)
        own_text(w, r['note'], 60)
        if r['status'] not in ('ok', 'unverified'):
            err(w, 'status must be ok or unverified')
        if r['source_id'] not in src:
            err(w, 'unknown source ' + r['source_id'])
        if r['axiom'] and r['axiom'] not in ax:
            err(w, 'unknown axiom ' + r['axiom'])
        if r['status'] == 'ok':
            s = src.get(r['source_id'])
            if s and s['checked'] != 'yes':
                err(w, 'no source, no Fact: %s was not read (checked=%s)' % (r['source_id'], s['checked']))
            a, rc = d.parse_date(r['as_of']), d.parse_date(r['recheck'])
            if not a or not rc:
                err(w, 'as_of and recheck must be dates (YYYY-MM-DD)')
            else:
                if a > d.today():
                    err(w, 'as_of is in the future')
                if rc <= a:
                    err(w, 'recheck must be after as_of')
                if rc < d.today():
                    err(w, 'STALE: recheck date %s has passed; read the source again and update as_of and recheck' % r['recheck'])
    return facts


STORY_LABELS = ('documented', 'independent', 'folklore', 'unknown')


def check_axiom_pages(ax, src):
    """data/axiom-pages.csv holds, for each axiom, what its page needs: the math, when it breaks, a labelled story, keep or derive.
    data/axiom-code/<id>.java holds the short Java for each Logic axiom."""
    rows = d.load('axiom-pages.csv', optional=True)
    if rows is None:
        return
    cols_ok('axiom-pages.csv', rows, ['axiom_id', 'math', 'breaks_when', 'story', 'story_label', 'story_src', 'keep_derive'])
    pages = unique('axiom-pages.csv', rows, 'axiom_id')
    for k in ax:
        if k not in pages:
            err('axiom-pages.csv', 'axiom %s has no row' % k)
    for k, r in pages.items():
        w = 'axiom-pages.csv ' + k
        if k not in ax:
            err(w, 'unknown axiom')
            continue
        if not r['math'] or not r['breaks_when']:
            err(w, 'math and breaks_when must both be filled')
        own_text(w, r['math'], 70)
        own_text(w, r['breaks_when'], 60)
        own_text(w, r['story'], 60)
        lab = r['story_label']
        if lab not in STORY_LABELS:
            err(w, 'story_label must be one of ' + ', '.join(STORY_LABELS))
        elif (lab == 'unknown') == bool(r['story']):
            err(w, 'a story labelled unknown is left empty (say nothing you cannot source); any other label needs the story text')
        ids = d.split_list(r['story_src'])
        for sid in ids:
            if sid not in src:
                err(w, 'story_src names an unknown source ' + sid)
            elif lab in ('documented', 'independent') and src[sid]['checked'] != 'yes':
                err(w, 'a %s story cites %s, which was not read (checked=%s)' % (lab, sid, src[sid]['checked']))
        if lab in ('documented', 'independent') and not ids:
            err(w, 'a %s story needs story_src' % lab)
        if r['keep_derive'] not in ('KEEP', 'DERIVE'):
            err(w, 'keep_derive must be KEEP or DERIVE')
    for k, a in ax.items():
        if a['kind'] == 'Logic' and not (d.DATA / 'axiom-code' / (k + '.java')).exists():
            err('axiom-code', 'Logic axiom %s has no data/axiom-code/%s.java' % (k, k))


def check_axioms_full(ax, facts):
    idx = d.load('../referee/INDEX.csv', optional=True) or []
    cols_ok('referee/INDEX.csv', idx, ['axiom_id', 'class', 'checks', 'status'])
    referee = {r['axiom_id']: r for r in idx}
    for k, r in ax.items():
        w = 'axioms.csv ' + k
        fl = d.split_list(r['facts'])
        for f in fl:
            if f not in facts:
                err(w, 'unknown fact ' + f)
        if r['kind'] == 'Fact' and r['status'] == 'ok':
            if not fl:
                err(w, 'a Fact axiom that is ok needs fact rows')
            for f in fl:
                if f in facts and facts[f]['status'] != 'ok':
                    err(w, 'rests on %s which is %s' % (f, facts[f]['status']))
        if r['status'] == 'ok' and r['referee_kind'] != 'cited':
            ref = referee.get(k)
            if not ref or ref['status'] != 'ok':
                err(w, 'status ok needs a passing referee in referee/INDEX.csv')
    for k, ref in referee.items():
        if k not in ax:
            err('referee/INDEX.csv ' + k, 'unknown axiom')
        if not (d.ROOT / 'referee' / (ref['class'] + '.java')).exists():
            err('referee/INDEX.csv ' + k, 'referee/%s.java does not exist' % ref['class'])


def check_block_referees(blocks):
    """referee/INDEX-blocks.csv: one row per block that has a Java referee (a rule that code can decide)."""
    idx = d.load('../referee/INDEX-blocks.csv', optional=True) or []
    cols_ok('referee/INDEX-blocks.csv', idx, ['block_id', 'class', 'checks', 'status'])
    seen = set()
    for r in idx:
        k = r['block_id']
        w = 'referee/INDEX-blocks.csv ' + k
        if k in seen:
            err(w, 'listed twice')
        seen.add(k)
        if k not in blocks:
            err(w, 'unknown block')
            continue
        if not (d.ROOT / 'referee' / (r['class'] + '.java')).exists():
            err(w, 'referee/%s.java does not exist' % r['class'])
        if r['status'] != 'ok':
            err(w, 'status is %r; run python3 -I tools/awsatlas.py referee until it says ok' % r['status'])
        page = d.ROOT / 'text' / ('%s-%s.md' % (blocks[k]['layer'], k))
        if page.exists():
            body = page.read_text(encoding='utf-8')
            ref_part = body.split('\n## Referee', 1)[-1] if '\n## Referee' in body else ''
            if r['class'] not in ref_part:
                err(w, 'the Referee part of %s must name the class %s' % (page.name, r['class']))


def levels_of(blocks, ax):
    memo, state = {}, {}

    def lv(b, path):
        if b in memo:
            return memo[b]
        if state.get(b) == 1:
            err('blocks.csv ' + b, 'cycle: ' + ' -> '.join(path + [b]))
            return 0
        state[b] = 1
        best = 0
        for n in d.split_list(blocks[b]['needs']):
            if n in blocks:
                best = max(best, lv(n, path + [b]))
        state[b] = 2
        memo[b] = best + 1
        return memo[b]
    for b in blocks:
        lv(b, [])
    return memo


def check_blocks(ax, lenses):
    rows = d.load('blocks.csv', optional=True) or []
    cols_ok('blocks.csv', rows, ['block_id', 'name', 'layer', 'needs', 'aws', 'lens', 'status', 'note'])
    blocks = unique('blocks.csv', rows, 'block_id')
    for k, r in blocks.items():
        w = 'blocks.csv ' + k
        if not re.match(r'^B-[a-z0-9]+(-[a-z0-9]+)*$', k):
            err(w, 'id must look like B-cache-aside')
        try:
            layer = int(r['layer'])
        except ValueError:
            err(w, 'layer must be a number 1 to 8')
            continue
        if layer not in range(1, 9):
            err(w, 'layer must be 1 to 8 (layer 0 is the axioms, 9 the designs)')
        needs = d.split_list(r['needs'])
        if not needs:
            err(w, 'a block must need something; every chain ends in an axiom')
        for n in needs:
            if n in ax:
                continue
            if n not in blocks:
                err(w, 'needs unknown ' + n)
            else:
                try:
                    if int(blocks[n]['layer']) > layer:
                        err(w, 'needs %s from a later layer (%s > %d)' % (n, blocks[n]['layer'], layer))
                except ValueError:
                    pass
        for lz in d.split_list(r['lens']):
            if lz not in lenses:
                err(w, 'unknown lens ' + lz)
        if r['status'] not in ('draft', 'written', 'checked'):
            err(w, 'status must be draft, written or checked')
        own_text(w, r['name'], 12)
        own_text(w, r['note'], 60)
    ids = list(blocks)
    for i, a in enumerate(ids):
        for b in ids[i + 1:]:
            if d.norm_name(blocks[a]['name']) == d.norm_name(blocks[b]['name']):
                err('blocks.csv ' + b, 'same name as ' + a)
            elif d.similar(blocks[a]['name'], blocks[b]['name']) >= 0.75:
                warn('blocks.csv ' + b, 'name very close to %s: one idea or two?' % a)
    lev = levels_of(blocks, ax)
    return blocks, lev


def check_problems(ax, blocks):
    ids = {}
    # LeetCode rows
    rows = d.load('problems-leetcode.csv')
    cols_ok('problems-leetcode.csv', rows, ['problem_id', 'lc_id', 'title', 'slug', 'difficulty', 'premium', 'mechanism', 'pressure', 'algo_block', 'status'])
    master = {}
    mp = d.ROOT.parent / 'atlas-2.0' / 'data' / 'leetcode-problems.csv'
    if mp.exists():
        import csv
        with open(mp, encoding='utf-8', newline='') as f:
            master = {r['id']: r for r in csv.DictReader(f)}
    for k, r in unique('problems-leetcode.csv', rows, 'problem_id').items():
        w = 'problems-leetcode.csv ' + k
        ids[k] = 'LC'
        if k != 'LC-%04d' % int(r['lc_id']):
            err(w, 'problem_id must be LC- and the 4-digit LeetCode number')
        if r['premium'] not in ('yes', 'no'):
            err(w, 'premium must be yes or no')
        if r['pressure'] and (not r['pressure'].isdigit() or int(r['pressure']) not in range(1, 9)):
            err(w, 'pressure must be a layer 1 to 8 or blank')
        if r['status'] not in ('seed', 'seed-title', 'walked'):
            err(w, 'status must be seed, seed-title or walked')
        own_text(w, r['mechanism'], 12 if r['premium'] == 'no' else 8)
        m = master.get(r['lc_id'])
        if master and not m:
            err(w, 'not in atlas-2.0/data/leetcode-problems.csv')
        elif m:
            for a, b in (('title', 'title'), ('slug', 'slug'), ('difficulty', 'difficulty'), ('premium', 'premium')):
                if r[a] != m[b]:
                    err(w, '%s differs from the master list (%s vs %s)' % (a, r[a], m[b]))
    # designs
    rows = d.load('designs.csv')
    cols_ok('designs.csv', rows, ['design_id', 'title', 'prompt', 'pressure', 'scale', 'source_kind', 'source_id', 'status'])
    for k, r in unique('designs.csv', rows, 'design_id').items():
        w = 'designs.csv ' + k
        ids[k] = 'DS'
        if not re.match(r'^DS-\d{3}$', k):
            err(w, 'id must look like DS-001')
        own_text(w, r['prompt'], 60)
        own_text(w, r['title'], 10)
        ps = d.split_list(r['pressure'])
        if not ps or any(not p.isdigit() or int(p) not in range(1, 9) for p in ps):
            err(w, 'pressure must be layers 1 to 8 separated by |')
        if r['source_kind'] not in SRC_KINDS:
            err(w, 'source_kind must be one of ' + ', '.join(sorted(SRC_KINDS)))
        if r['status'] not in ('seed', 'walked', 'written', 'checked'):
            err(w, 'status must be seed, walked, written or checked')
    # drills
    rows = d.load('drills.csv')
    cols_ok('drills.csv', rows, ['drill_id', 'title', 'givens', 'expr', 'answer', 'unit', 'tolerance', 'axiom', 'note'])
    for k, r in unique('drills.csv', rows, 'drill_id').items():
        w = 'drills.csv ' + k
        ids[k] = 'DR'
        if r['axiom'] not in ax:
            err(w, 'unknown axiom ' + r['axiom'])
        own_text(w, r['title'], 14)
        own_text(w, r['note'], 30)
        try:
            got = d.safe_eval(r['expr'], d.parse_givens(r['givens']))
            want, tol = float(r['answer']), float(r['tolerance'])
            if abs(got - want) > tol * max(abs(want), 1e-12):
                err(w, 'the stored answer %s is not what the expression gives (%.10g)' % (r['answer'], got))
        except Exception as e:  # noqa: BLE001 - report any bad row, never crash
            err(w, 'cannot evaluate: %s' % e)
        if not r['unit']:
            err(w, 'a drill needs a unit')
    # outages
    rows = d.load('outages.csv')
    cols_ok('outages.csv', rows, ['outage_id', 'date', 'title', 'url', 'region', 'service', 'lesson', 'axioms', 'status'])
    for k, r in unique('outages.csv', rows, 'outage_id').items():
        w = 'outages.csv ' + k
        ids[k] = 'OU'
        if not d.parse_date(r['date']):
            err(w, 'date must be YYYY-MM-DD')
        if not r['url'].startswith('https://aws.amazon.com/message/'):
            err(w, 'url must be an AWS post-event summary (https://aws.amazon.com/message/...)')
        if r['status'] not in ('listed', 'read', 'checked'):
            err(w, 'status must be listed, read or checked')
        own_text(w, r['lesson'], 60)
        for a in d.split_list(r['axioms']):
            if a not in ax:
                err(w, 'unknown axiom ' + a)
        if r['status'] in ('read', 'checked') and (not r['lesson'] or not r['axioms']):
            err(w, 'a summary that was read needs a lesson and the axioms it touches')
    return ids


def check_placements(ids, blocks):
    rows = d.load('placements.csv', optional=True) or []
    cols_ok('placements.csv', rows, ['problem_id', 'block_id'])
    seen = set()
    for r in rows:
        w = 'placements.csv %s %s' % (r['problem_id'], r['block_id'])
        if r['problem_id'] not in ids:
            err(w, 'unknown problem')
        if r['block_id'] not in blocks:
            err(w, 'unknown block')
        if (r['problem_id'], r['block_id']) in seen:
            err(w, 'duplicate placement')
        seen.add((r['problem_id'], r['block_id']))
    return rows


def check_exam(blocks):
    rows = d.load('exam-tasks.csv')
    cols_ok('exam-tasks.csv', rows, ['task_id', 'domain', 'weight', 'title', 'blocks', 'status', 'source_id'])
    dom = {}
    for k, r in unique('exam-tasks.csv', rows, 'task_id').items():
        w = 'exam-tasks.csv ' + k
        dom.setdefault(r['domain'], set()).add(r['weight'])
        for b in d.split_list(r['blocks']):
            if b not in blocks:
                err(w, 'unknown block ' + b)
        if r['status'] not in ('uncovered', 'partial', 'covered'):
            err(w, 'status must be uncovered, partial or covered')
        if r['status'] != 'uncovered' and not r['blocks']:
            err(w, 'a covered task names its blocks')
    if any(len(v) != 1 for v in dom.values()):
        err('exam-tasks.csv', 'one domain has two different weights')
    elif dom and sum(int(next(iter(v))) for v in dom.values()) != 100:
        err('exam-tasks.csv', 'domain weights must add up to 100')


PAGE_HEADS = ['The pressure', 'The block', 'Logic, Fact and Story', 'On AWS', 'In numbers', 'Referee']
PAGE_LABELS = ['**Picture.**', '**Rule.**', '**Cost.**', '**Breaks when.**', '**Unlocks.**']
STORY_RE = re.compile(r'\[label: (documented|independent|folklore|unknown)\]')
SRC_REF_RE = re.compile(r'\[src: ([^\]]+)\]')


def check_layer_stories(blocks):
    """data/layers.csv column story: the reading path of the layer, in own words. Unknown block ids are errors; a block of the layer that the story never names is a warning."""
    for r in d.load('layers.csv'):
        story = (r.get('story') or '').strip()
        if not story:
            continue
        w = 'layers.csv layer ' + r['layer']
        own_text(w, story, 170)
        named = set(re.findall(r'\bB-[a-z0-9]+(?:-[a-z0-9]+)*\b', story))
        for b in sorted(named):
            if b not in blocks:
                err(w, 'the story names an unknown block ' + b)
        if r['layer'] not in ('0', '9'):
            for b, row in blocks.items():
                if row['layer'] == r['layer'] and b not in named:
                    warn(w, 'the story never names the block ' + b)


def check_pages(blocks, facts, src):
    """One page per block in text/<layer>-<block-id>.md, written from templates/block.md (see duet/jobs/T1.md)."""
    tdir = d.ROOT / 'text'
    if not tdir.is_dir():
        return
    classes = {p.stem for p in (d.ROOT / 'referee').glob('*.java')}
    drills = {r['drill_id'] for r in (d.load('drills.csv', optional=True) or [])}
    for p in sorted(tdir.glob('*.md')):
        if p.name == 'README.md' or p.name.startswith(('design-', 'rung-')):
            continue
        w = 'text/' + p.name
        m = re.match(r'^(\d)-(B-[a-z0-9-]+)\.md$', p.name)
        if not m:
            err(w, 'a page is named <layer>-<block-id>.md, for example 2-B-load-balancer.md')
            continue
        layer, bid = m.group(1), m.group(2)
        b = blocks.get(bid)
        if not b:
            err(w, 'there is no block ' + bid)
            continue
        if b['layer'] != layer:
            err(w, 'the file name says layer %s but %s is in layer %s' % (layer, bid, b['layer']))
        text = p.read_text(encoding='utf-8')
        body = '\n'.join(text.splitlines()[1:])
        if 'Template for one block page' in text:
            err(w, 'the template note is still in the page; delete it')
        h1 = [ln for ln in body.splitlines() if ln.startswith('# ')]
        if not h1 or not h1[0].startswith('# %s \u00b7 ' % bid):
            err(w, 'the first heading must be "# %s \u00b7 <name>"' % bid)
        if not re.search(r'^Layer %s \u00b7 level \d+ \u00b7 lenses: .+ \u00b7 keep or derive: (KEEP|DERIVE)\s*$' % layer, body, re.M):
            err(w, 'a line must read "Layer %s \u00b7 level N \u00b7 lenses: a, b \u00b7 keep or derive: KEEP" (or DERIVE)' % layer)
        pos = -1
        for h in PAGE_HEADS:
            i = body.find('\n## ' + h)
            if i < 0:
                err(w, 'missing the heading "## %s"' % h)
            elif i < pos:
                err(w, 'the heading "## %s" is out of order' % h)
            else:
                pos = i
        for lab in PAGE_LABELS + ['**Logic**', '**Fact**', '**Story**']:
            if lab not in body:
                err(w, 'missing the label ' + lab)
        sm = STORY_RE.search(body)
        if not sm:
            err(w, 'the Story needs [label: documented|independent|folklore|unknown]')
        elif sm.group(1) in ('documented', 'independent'):
            ref = SRC_REF_RE.search(body)
            ids = [x.strip() for x in ref.group(1).split(',')] if ref else []
            if not ids:
                err(w, 'a documented or independent Story needs [src: source ids]')
            for sid in ids:
                if sid not in src:
                    err(w, 'Story names an unknown source ' + sid)
                elif src[sid]['checked'] != 'yes':
                    err(w, 'Story cites %s, which was not read (checked=%s)' % (sid, src[sid]['checked']))
        for fid in sorted(set(re.findall(r'\bF\d{3}\b', body))):
            f = facts.get(fid)
            if not f:
                err(w, 'quotes %s, which is not in facts.csv' % fid)
            elif f['status'] != 'ok':
                err(w, 'quotes %s, whose status is %s; only ok Facts may appear on a page' % (fid, f['status']))
            else:
                rc = d.parse_date(f['recheck'])
                if rc and rc < d.today():
                    err(w, 'quotes %s, which is stale (recheck %s)' % (fid, f['recheck']))
        ref_part = body.split('\n## Referee', 1)[-1] if '\n## Referee' in body else ''
        if 'none: cited' not in ref_part and not any(c in ref_part for c in classes):
            err(w, 'the Referee part must name a class in referee/ or say "none: cited"')
        num_part = body.split('\n## In numbers', 1)[-1].split('\n## ', 1)[0] if '\n## In numbers' in body else ''
        drill_ids = re.findall(r'\bDR-\d{3}\b', num_part)
        if drill_ids:
            for x in drill_ids:
                if x not in drills:
                    err(w, 'In numbers names an unknown drill ' + x)
        elif 'proposed:' not in num_part:
            err(w, 'In numbers names a drill id (DR-0xx) or says "proposed:" and gives the expression')
        own_text(w, body)
        n = d.words(body)
        if n < 120 or n > 700:
            err(w, 'a page is 120 to 700 words; this one has %d' % n)


DESIGN_HEADS = ['The ask', 'Version 1: one machine', 'Then, one pressure at a time', 'The finished picture',
                'Alternatives not taken', 'The six lenses, one line each', 'Referee']
STEP_LABELS = ['**Pressure.**', '**Block.**', '**Cost.**', '**Next.**']
BLOCK_ID_RE = re.compile(r'\bB-[a-z0-9]+(?:-[a-z0-9]+)*\b')


def section_of(body, head):
    i = body.find('\n## ' + head)
    if i < 0:
        return ''
    j = body.find('\n## ', i + 4)
    return body[i + 4 + len(head):j if j >= 0 else len(body)].strip()


def check_design_pages(blocks, facts, src):
    """One page per design in text/design-DS-001.md, written from templates/design.md (see duet/jobs/DP1.md). Pages are optional; each one that exists must pass."""
    tdir = d.ROOT / 'text'
    if not tdir.is_dir():
        return
    classes = {p.stem for p in (d.ROOT / 'referee').glob('*.java')}
    drills = {r['drill_id'] for r in (d.load('drills.csv', optional=True) or [])}
    designs = {r['design_id']: r for r in (d.load('designs.csv', optional=True) or [])}
    outages = {r['outage_id']: r for r in (d.load('outages.csv', optional=True) or [])}
    lens_names = [r['name'] for r in (d.load('lenses.csv', optional=True) or [])]
    placed = {}
    for r in (d.load('placements.csv', optional=True) or []):
        placed.setdefault(r['problem_id'], set()).add(r['block_id'])
    for p in sorted(tdir.glob('design-*.md')):
        w = 'text/' + p.name
        m = re.match(r'^design-(DS-\d{3})\.md$', p.name)
        if not m:
            err(w, 'a design page is named design-DS-001.md')
            continue
        did = m.group(1)
        if did not in designs:
            err(w, 'there is no design ' + did)
            continue
        text = p.read_text(encoding='utf-8')
        body = '\n'.join(text.splitlines()[1:])
        if 'Template for one design walkthrough' in text:
            err(w, 'the template note is still in the page; delete it')
        h1 = [ln for ln in body.splitlines() if ln.startswith('# ')]
        if not h1 or not h1[0].startswith('# %s \u00b7 ' % did):
            err(w, 'the first heading must be "# %s \u00b7 <title>"' % did)
        pos = -1
        for h in DESIGN_HEADS:
            i = body.find('\n## ' + h)
            if i < 0:
                err(w, 'missing the heading "## %s"' % h)
            elif i < pos:
                err(w, 'the heading "## %s" is out of order' % h)
            else:
                pos = i
        # the ask: numbers that the checker can recompute
        ask = section_of(body, 'The ask')
        dr = re.findall(r'\bDR-\d{3}\b', ask)
        for x in dr:
            if x not in drills:
                err(w, 'The ask names an unknown drill ' + x)
        if not dr and 'proposed:' not in ask:
            err(w, 'The ask names a drill id (DR-0xx) or says "proposed:" and gives the expression')
        # the steps
        steps = re.split(r'^### ', section_of(body, 'Then, one pressure at a time'), flags=re.M)[1:]
        if len(steps) < 3 or len(steps) > 10:
            err(w, 'Then, one pressure at a time needs 3 to 10 steps, each headed "### Step N \u00b7 name"; this has %d' % len(steps))
        named = set()
        for n, st in enumerate(steps, 1):
            if not st.startswith('Step %d \u00b7 ' % n):
                err(w, 'step %d must be headed "### Step %d \u00b7 name"' % (n, n))
            at = -1
            for lab in STEP_LABELS:
                k = st.find(lab)
                if k < 0:
                    err(w, 'step %d lacks the label %s' % (n, lab))
                elif k < at:
                    err(w, 'step %d has %s out of order' % (n, lab))
                else:
                    at = k
            bp = re.search(r'\*\*Block\.\*\*(.*?)(?=\*\*Cost\.\*\*|$)', st, re.S)
            ids = BLOCK_ID_RE.findall(bp.group(1)) if bp else []
            if bp and not ids:
                err(w, 'step %d: the Block line names no block id (B-...)' % n)
            for b in ids:
                if b not in blocks:
                    err(w, 'step %d names %s, which is not a block' % (n, b))
                else:
                    named.add(b)
        if len(named) < 3:
            err(w, 'the steps must name at least 3 different blocks; they name %d' % len(named))
        for b in sorted(named - placed.get(did, set())):
            warn(w, 'names %s, which the walk did not place %s on (add the placement or drop the block)' % (b, did))
        # the finished picture: a table of requirement, block and AWS pointer
        pic = section_of(body, 'The finished picture')
        rows = [ln for ln in pic.splitlines() if ln.strip().startswith('|')]
        data_rows = [ln for ln in rows if not re.match(r'^\|[\s:|-]+\|?\s*$', ln.strip())]
        if len(data_rows) < 4:
            err(w, 'The finished picture needs a table with a header and at least three rows (requirement | block | AWS pointer)')
        else:
            for ln in data_rows:
                cells = [c.strip() for c in ln.strip().strip('|').split('|')]
                if len(cells) != 3:
                    err(w, 'a table row in The finished picture must have 3 cells: ' + ln.strip()[:60])
                    break
            for b in BLOCK_ID_RE.findall('\n'.join(data_rows)):
                if b not in blocks:
                    err(w, 'the table names %s, which is not a block' % b)
        alt = [ln for ln in section_of(body, 'Alternatives not taken').splitlines() if re.match(r'^(- |\d+\. )', ln.strip())]
        if len(alt) < 2:
            err(w, 'Alternatives not taken lists at least two, each as a bullet or a numbered line')
        lens_part = section_of(body, 'The six lenses, one line each')
        for nm in lens_names:
            if nm.lower() not in lens_part.lower():
                err(w, 'The six lenses must say something about "%s"' % nm)
        ref_part = section_of(body, 'Referee')
        if 'none: cited' not in ref_part and not any(c in ref_part for c in classes):
            err(w, 'the Referee part must name a class in referee/ or say "none: cited"')
        for fid in sorted(set(re.findall(r'\bF\d{3}\b', body))):
            f = facts.get(fid)
            if not f:
                err(w, 'quotes %s, which is not in facts.csv' % fid)
            elif f['status'] != 'ok':
                err(w, 'quotes %s, whose status is %s; only ok Facts may appear on a page' % (fid, f['status']))
            else:
                rc = d.parse_date(f['recheck'])
                if rc and rc < d.today():
                    err(w, 'quotes %s, which is stale (recheck %s)' % (fid, f['recheck']))
        if '\n## Story' in body:
            sp = section_of(body, 'Story')
            lab = STORY_RE.search(sp)
            if not lab or lab.group(1) not in ('documented', 'independent'):
                err(w, 'a Story on a design page carries [label: documented] or [label: independent], or the section is left out')
            ou = re.findall(r'\bOU-\d{3}\b', sp)
            if not ou:
                err(w, 'the Story names the outage it rests on (OU-0xx)')
            for o in ou:
                if o not in outages:
                    err(w, 'Story names an unknown outage ' + o)
                elif outages[o]['status'] != 'read':
                    err(w, 'Story names %s, which was not read (status %s)' % (o, outages[o]['status']))
        own_text(w, body)
        n = d.words(body)
        if n < 500 or n > 1500:
            err(w, 'a design page is 500 to 1500 words; this one has %d' % n)


# ---- chapter 2: the architecture ladder (DESIGN-CH2.md) ----
RUNG_COLS = ['rung_id', 'name', 'family', 'adds', 'force', 'breaks_at', 'limit', 'axioms', 'issue', 'next', 'drills', 'referee',
             'status', 'note']
FAMILY_COLS = ['family_id', 'name', 'group', 'pressure', 'shape', 'blocks', 'axioms', 'enters_at', 'costs', 'instead', 'status',
               'note']
RUNG_FORCES = ('load', 'data', 'availability', 'failure', 'distance', 'change', 'cost')
FAMILY_GROUPS = ('topology', 'split', 'flow', 'state')
LADDER_STATUS = ('seed', 'drafted', 'ok')
RUNG_HEADS = ['How we got here', 'The design', 'The numbers', 'What breaks next', 'Alternatives and skips', 'Referee']


def cell(r, k):
    return (r.get(k) or '').strip()


def check_families(ax, blocks, rung_ids):
    """data/families.csv: the major architecture types, one row each. Returns the rows by id."""
    rows = d.load('families.csv', optional=True) or []
    if not rows or not cols_ok('families.csv', rows, FAMILY_COLS):
        return {}
    fams = unique('families.csv', rows, 'family_id')
    for k, r in fams.items():
        w = 'families.csv ' + k
        if not re.match(r'^AF-\d{2}$', k):
            err(w, 'id must look like AF-01')
        if cell(r, 'group') not in FAMILY_GROUPS:
            err(w, 'group must be one of ' + ', '.join(FAMILY_GROUPS))
        if cell(r, 'status') not in LADDER_STATUS:
            err(w, 'status must be seed, drafted or ok')
        for col, mx in (('name', 8), ('pressure', 30), ('shape', 55), ('costs', 55), ('instead', 55), ('note', 30)):
            if col != 'note' and not cell(r, col):
                err(w, col + ' must not be empty')
            own_text(w + ' ' + col, cell(r, col), mx)
        bl = d.split_list(r.get('blocks'))
        if not bl:
            err(w, 'a type names the blocks it is made of')
        for b in bl:
            if b not in blocks:
                err(w, 'unknown block ' + b)
        axs = d.split_list(r.get('axioms'))
        if not axs:
            err(w, 'a type names the axioms behind it')
        for a in axs:
            if a not in ax:
                err(w, 'unknown axiom ' + a)
        e = cell(r, 'enters_at')
        if e and e not in rung_ids:
            err(w, 'enters_at names an unknown rung ' + e)
    rs = list(fams.values())
    for i, a in enumerate(rs):
        for b in rs[i + 1:]:
            if d.norm_name(a['name']) == d.norm_name(b['name']):
                err('families.csv ' + b['family_id'], 'same name as ' + a['family_id'])
    return fams


def check_ladder(ax, blocks, facts, src):
    """data/rungs.csv and text/rung-AR-NN.md. The rows are claims; the pages tell the walk; referee/ArLadder.java recomputes the numbers."""
    rows = d.load('rungs.csv', optional=True) or []
    rung_ids = [cell(r, 'rung_id') for r in rows]
    fams = check_families(ax, blocks, set(rung_ids))
    if not rows or not cols_ok('rungs.csv', rows, RUNG_COLS):
        return
    classes = {p.stem for p in (d.ROOT / 'referee').glob('*.java')}
    drill_rows = {r['drill_id']: r for r in (d.load('drills.csv', optional=True) or [])}
    drills = set(drill_rows)
    rungs = unique('rungs.csv', rows, 'rung_id')
    n = len(rows)
    if rung_ids != ['AR-%02d' % i for i in range(n)]:
        err('rungs.csv', 'rung ids must run AR-00, AR-01, ... in order with no gap')
    placed, prev = {}, None
    for i, r in enumerate(rows):
        k = cell(r, 'rung_id')
        w = 'rungs.csv ' + k
        if cell(r, 'force') not in RUNG_FORCES:
            err(w, 'force must be one of ' + ', '.join(RUNG_FORCES))
        if cell(r, 'status') not in LADDER_STATUS:
            err(w, 'status must be seed, drafted or ok')
        bk = cell(r, 'breaks_at')
        if bk != 'n/a':
            if not re.match(r'^\d+$', bk):
                err(w, 'breaks_at is a whole number of daily users, or n/a')
            else:
                if prev is not None and int(bk) <= prev:
                    err(w, 'breaks_at must rise from one numbered rung to the next (%s after %d)' % (bk, prev))
                prev = int(bk)
        nxt = cell(r, 'next')
        if i < n - 1 and nxt != 'AR-%02d' % (i + 1):
            err(w, 'next must be AR-%02d' % (i + 1))
        if i == n - 1 and nxt:
            err(w, 'the last rung has no next')
        axs = d.split_list(r.get('axioms'))
        if not axs:
            err(w, 'a rung names the axioms behind its limit')
        for a in axs:
            if a not in ax:
                err(w, 'unknown axiom ' + a)
        for f in d.split_list(r.get('family')):
            if f not in fams:
                err(w, 'unknown type ' + f)
            elif cell(fams[f], 'enters_at') != k:
                err(w, '%s enters the ladder at %s, not here' % (f, cell(fams[f], 'enters_at') or 'no rung'))
        for dr in d.split_list(r.get('drills')):
            if dr not in drills:
                err(w, 'unknown drill ' + dr)
        # a rung that breaks because of load or data has its breaking point worked out by one of its drills (to the nearest user)
        if bk.isdigit() and cell(r, 'force') in ('load', 'data') and d.split_list(r.get('drills')):
            got = []
            for dr in d.split_list(r.get('drills')):
                try:
                    got.append(math.floor(float(drill_rows[dr]['answer']) + 1e-9))
                except (KeyError, ValueError):
                    pass
            if int(bk) not in got:
                err(w, 'no drill of this rung works out its breaking point %s (the most users it carries, rounded down)' % bk)
        if cell(r, 'referee') and cell(r, 'referee') not in classes:
            err(w, 'referee/%s.java does not exist' % cell(r, 'referee'))
        adds = d.split_list(r.get('adds'))
        if not adds:
            err(w, 'a rung adds at least one block')
        for b in adds:
            if b not in blocks:
                err(w, 'adds unknown block ' + b)
            elif b in placed:
                err(w, '%s is already added by %s' % (b, rows[placed[b]]['rung_id']))
            else:
                placed[b] = i
        for col, mx in (('name', 8), ('limit', 70), ('issue', 45), ('note', 45)):
            if col in ('limit', 'issue') and not cell(r, col):
                err(w, col + ' must not be empty')
            own_text(w + ' ' + col, cell(r, col), mx)
    # the rule of need, across rungs: whatever a block needs is on the ladder already
    for i, r in enumerate(rows):
        for b in d.split_list(r.get('adds')):
            if b not in blocks:
                continue
            for nd in d.split_list(blocks[b]['needs']):
                if nd in ax or nd not in blocks:
                    continue
                if nd not in placed:
                    err('rungs.csv ' + cell(r, 'rung_id'), '%s needs %s, which no rung adds' % (b, nd))
                elif placed[nd] > i:
                    err('rungs.csv ' + cell(r, 'rung_id'), '%s needs %s, which rung %s adds later' % (b, nd, rows[placed[nd]]['rung_id']))
    for f, fr in fams.items():
        e = cell(fr, 'enters_at')
        if e in rungs and f not in d.split_list(rungs[e].get('family')):
            err('families.csv ' + f, 'enters at %s, but that rung does not list it' % e)
    # tools/awspics.py draws one picture per rung: what it tags exists and is added by that rung, and its text is own words
    try:
        import awspics
    except ImportError:
        awspics = None
    if awspics:
        names = {b: blocks[b].get('name', b) for b in blocks}
        for r in rows:
            k = cell(r, 'rung_id')
            if k not in awspics.PICS:
                warn('rungs.csv ' + k, 'tools/awspics.py draws no picture for this rung')
                continue
            try:
                res = awspics.picture(k, cell(r, 'name'), [b for b in d.split_list(r.get('adds')) if b in blocks], names)
            except ValueError as e:
                err('tools/awspics.py ' + k, str(e))
                continue
            if res['stray']:
                err('tools/awspics.py ' + k, 'the picture tags blocks that this rung does not add: ' + ', '.join(res['stray']))
            if res['left']:
                warn('tools/awspics.py ' + k, 'the picture leaves out blocks that this rung adds: ' + ', '.join(res['left']))
            for lab in res['labels']:
                own_text('tools/awspics.py ' + k, lab)
        for fid, fr in fams.items():
            if fid not in awspics.TYPES:
                warn('families.csv ' + fid, 'tools/awspics.py draws no picture for this type')
                continue
            try:
                res = awspics.type_picture(fid, cell(fr, 'name'), d.split_list(fr.get('blocks')), names)
            except ValueError as e:
                err('tools/awspics.py ' + fid, str(e))
                continue
            if res['stray']:
                err('tools/awspics.py ' + fid, 'the picture tags blocks that this type does not list: ' + ', '.join(res['stray']))
            for lab in res['labels']:
                own_text('tools/awspics.py ' + fid, lab)
    # referee/INDEX-rungs.csv: which class recomputes the numbers of which rung (run: python3 -I tools/awsatlas.py referee)
    idx = d.load('../referee/INDEX-rungs.csv', optional=True) or []
    cols_ok('referee/INDEX-rungs.csv', idx, ['rung_id', 'class', 'checks', 'status'])
    listed = {}
    for r in idx:
        k = cell(r, 'rung_id')
        w = 'referee/INDEX-rungs.csv ' + k
        if k in listed:
            err(w, 'listed twice')
        listed[k] = cell(r, 'class')
        if k not in rungs:
            err(w, 'unknown rung')
            continue
        if not (d.ROOT / 'referee' / (cell(r, 'class') + '.java')).exists():
            err(w, 'referee/%s.java does not exist' % cell(r, 'class'))
        if cell(r, 'status') != 'ok':
            err(w, 'status is %r; run python3 -I tools/awsatlas.py referee until it says ok' % cell(r, 'status'))
        if cell(rungs[k], 'referee') != cell(r, 'class'):
            err(w, 'rungs.csv lists the referee %r for this rung, not %r' % (cell(rungs[k], 'referee'), cell(r, 'class')))
    for k, r in rungs.items():
        if cell(r, 'referee') and k not in listed:
            err('rungs.csv ' + k, 'its referee %s is not listed in referee/INDEX-rungs.csv' % cell(r, 'referee'))
    check_rung_pages(rungs, ax, blocks, facts, src, classes, drills)


def check_rung_pages(rungs, ax, blocks, facts, src, classes, drills):
    """One page per rung in text/rung-AR-00.md, written from templates/rung.md. Pages are optional; each one that exists must pass."""
    tdir = d.ROOT / 'text'
    have = set()
    for p in sorted(tdir.glob('rung-*.md')) if tdir.is_dir() else []:
        w = 'text/' + p.name
        m = re.match(r'^rung-(AR-\d{2})\.md$', p.name)
        if not m:
            err(w, 'a rung page is named rung-AR-00.md')
            continue
        rid = m.group(1)
        row = rungs.get(rid)
        if not row:
            err(w, 'there is no rung ' + rid)
            continue
        have.add(rid)
        if cell(row, 'status') == 'seed':
            warn(w, 'the page exists, so rungs.csv should say drafted or ok for %s, not seed' % rid)
        text = p.read_text(encoding='utf-8')
        body = '\n'.join(text.splitlines()[1:])
        if 'Template for one rung page' in text:
            err(w, 'the template note is still in the page; delete it')
        h1 = [ln for ln in body.splitlines() if ln.startswith('# ')]
        if not h1 or not h1[0].startswith('# %s \u00b7 ' % rid):
            err(w, 'the first heading must be "# %s \u00b7 <name>"' % rid)
        pos = -1
        for h in RUNG_HEADS:
            i = body.find('\n## ' + h)
            if i < 0:
                err(w, 'missing the heading "## %s"' % h)
            elif i < pos:
                err(w, 'the heading "## %s" is out of order' % h)
            else:
                pos = i
        named = set(BLOCK_ID_RE.findall(body))
        for b in sorted(named):
            if b not in blocks:
                err(w, 'names %s, which is not a block' % b)
        for b in d.split_list(row.get('adds')):
            if b not in named:
                err(w, 'never mentions %s, which this rung adds' % b)
        num = section_of(body, 'The numbers')
        dr = re.findall(r'\bDR-\d{3}\b', num)
        for x in dr:
            if x not in drills:
                err(w, 'The numbers names an unknown drill ' + x)
        if not dr and 'proposed:' not in num:
            err(w, 'The numbers names a drill id (DR-3xx) or says "proposed:" and gives the expression')
        for x in d.split_list(row.get('drills')):
            if x not in dr:
                err(w, 'The numbers must name %s, which the row lists' % x)
        if not re.search(r'assum', num, re.I):
            err(w, 'The numbers must say in a plain word that they come from assumptions (the model, not AWS)')
        bk = cell(row, 'breaks_at')
        if bk.isdigit() and int(bk) > 0 and bk not in num.replace(',', ''):
            err(w, 'The numbers must state the breaking point %s that rungs.csv gives' % '{:,}'.format(int(bk)))
        nx = section_of(body, 'What breaks next')
        axs = d.split_list(row.get('axioms'))
        if axs and not any(re.search(r'\b%s\b' % a, nx) for a in axs):
            err(w, 'What breaks next must name one of the axioms of this rung (%s)' % ', '.join(axs))
        if cell(row, 'next') and cell(row, 'next') not in nx:
            err(w, 'What breaks next must name the next rung ' + cell(row, 'next'))
        alt = [ln for ln in section_of(body, 'Alternatives and skips').splitlines() if re.match(r'^(- |\d+\. )', ln.strip())]
        if len(alt) < 2:
            err(w, 'Alternatives and skips lists at least two, each as a bullet or a numbered line')
        ref_part = section_of(body, 'Referee')
        if 'none: cited' not in ref_part and not any(c in ref_part for c in classes):
            err(w, 'the Referee part must name a class in referee/ or say "none: cited"')
        if cell(row, 'referee') and cell(row, 'referee') not in ref_part:
            err(w, 'the Referee part must name the class %s, which the row lists' % cell(row, 'referee'))
        for fid in sorted(set(re.findall(r'\bF\d{3}\b', body))):
            f = facts.get(fid)
            if not f:
                err(w, 'quotes %s, which is not in facts.csv' % fid)
            elif f['status'] != 'ok':
                err(w, 'quotes %s, whose status is %s; only ok Facts may appear on a page' % (fid, f['status']))
            else:
                rc = d.parse_date(f['recheck'])
                if rc and rc < d.today():
                    err(w, 'quotes %s, which is stale (recheck %s)' % (fid, f['recheck']))
        if '\n## Story' in body:
            sp = section_of(body, 'Story')
            sm = STORY_RE.search(sp)
            if not sm:
                err(w, 'the Story needs [label: documented|independent|folklore|unknown]')
            elif sm.group(1) in ('documented', 'independent'):
                ref = SRC_REF_RE.search(sp)
                ids = [x.strip() for x in ref.group(1).split(',')] if ref else []
                if not ids:
                    err(w, 'a documented or independent Story needs [src: source ids]')
                for sid in ids:
                    if sid not in src:
                        err(w, 'Story names an unknown source ' + sid)
                    elif src[sid]['checked'] != 'yes':
                        err(w, 'Story cites %s, which was not read (checked=%s)' % (sid, src[sid]['checked']))
        own_text(w, body)
        wc = d.words(body)
        if wc < 400 or wc > 900:
            err(w, 'a rung page is 400 to 900 words; this one has %d' % wc)
    for rid, row in rungs.items():
        if cell(row, 'status') in ('drafted', 'ok') and rid not in have:
            err('rungs.csv ' + rid, 'status is %s but text/rung-%s.md does not exist' % (cell(row, 'status'), rid))
        if cell(row, 'status') == 'ok' and (not cell(row, 'referee') or not d.split_list(row.get('drills'))):
            err('rungs.csv ' + rid, 'status ok needs a referee class and at least one drill')


def chicago_now():
    """The clock the stamps use, as a naive local time. Falls back to a fixed UTC-6 when zoneinfo has no data."""
    try:
        from zoneinfo import ZoneInfo
        return datetime.datetime.now(ZoneInfo('America/Chicago')).replace(tzinfo=None)
    except Exception:
        return datetime.datetime.utcnow() - datetime.timedelta(hours=6)


def check_stamps():
    skip = {'.git', '__pycache__'}
    now = chicago_now()
    for p in sorted(d.ROOT.rglob('*')):
        if not p.is_file() or p.suffix not in ('.md', '.csv', '.java', '.py', '.yaml', '.yml', '.txt'):
            continue
        if any(part in skip for part in p.parts):
            continue
        with open(p, encoding='utf-8') as f:
            head = f.readline() + (f.readline() if p.suffix == '.py' else '')
        m = d.STAMP_RE.search(head)
        if not m:
            err(str(p.relative_to(d.ROOT)), 'must start with a version stamp: V<n> · YYYY-MM-DD HH:MM CST')
            continue
        # a stamp is a real time: one later than the clock is invented (get it with: TZ=America/Chicago date '+%Y-%m-%d %H:%M')
        when = datetime.datetime.strptime(m.group(2) + ' ' + m.group(3), '%Y-%m-%d %H:%M')
        if when > now + datetime.timedelta(minutes=5):
            err(str(p.relative_to(d.ROOT)), 'stamp %s %s is later than the clock; use the real time' % (m.group(2), m.group(3)))


def run(quiet=False):
    ERR.clear()
    WARN.clear()
    check_layers()
    lenses = check_lenses()
    src = check_sources()
    ax = check_axioms_basic()
    facts = check_facts(src, ax)
    check_axiom_pages(ax, src)
    check_axioms_full(ax, facts)
    blocks, lev = check_blocks(ax, lenses)
    check_block_referees(blocks)
    check_layer_stories(blocks)
    ids = check_problems(ax, blocks)
    check_placements(ids, blocks)
    check_exam(blocks)
    check_pages(blocks, facts, src)
    check_design_pages(blocks, facts, src)
    check_ladder(ax, blocks, facts, src)
    check_stamps()
    if not quiet:
        for line in ERR + WARN:
            print(line)
        print('%d errors, %d warnings' % (len(ERR), len(WARN)))
        print('CHECK PASSED' if not ERR else 'CHECK FAILED')
    return len(ERR)


if __name__ == '__main__':
    sys.exit(1 if run() else 0)
