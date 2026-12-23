# V1 · 2026-12-23 00:42 CST
"""The checks for the Gen AI Atlas. run() prints every ERROR and WARN and returns the number of errors.

Adapted from aws-atlas-2.0/tools/awscheck.py by way of the AI Atlas tool. What this track adds: the contract check
(every need of the form ai/... is a CONTRACT id), the see-also links aws/... (they must exist in the AWS Atlas),
the landscape and radar tables, the sixty-day limit on every Fact's recheck date, a Fact line on a page must say
"as of <date>", and the bridge classes in code/ai.
"""
import datetime
import pathlib
import re
import sys
import tempfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import gendata as d  # noqa: E402
import genjava  # noqa: E402

ERR, WARN = [], []

LAYERS = range(0, 11)
FAMILIES = {'accounting': 'X1', 'language': 'X2', 'scale': 'X3'}
REFEREE_KINDS = ('identity', 'exhaustive', 'numeric', 'simulation', 'cited')
SRC_KINDS = ('paper', 'official', 'spec', 'article', 'book', 'course')
CHECKED = ('yes', 'listed', 'no')
STORY_LABELS = ('documented', 'independent', 'folklore', 'unknown')
PROBLEM_KINDS = ('derivation', 'build', 'case')
FACT_DAYS = 60            # a Fact's recheck date is at most this many days after the day it was read
SOON_DAYS = 14

FACT_ID = r'F-%s-\d{3}' % d.SEAT
FACT_REF_RE = re.compile(r'\bF-[A-Za-z0-9]+-\d{3}\b')
DRILL_REF_RE = re.compile(r'\bDR-[A-Za-z0-9]+-\d{3}\b')
NODE_RE = re.compile(r'(?<![A-Za-z0-9/-])((?:ai/)?[AB]-[a-z0-9]+(?:-[a-z0-9]+)*)(?![A-Za-z0-9-])')
AWS_REF_RE = re.compile(r'(?<![A-Za-z0-9/-])aws/((?:B|DS)-[a-z0-9]+(?:-[a-z0-9]+)*)(?![A-Za-z0-9-])')
STORY_RE = re.compile(r'\[label: (%s)\]' % '|'.join(STORY_LABELS))
SRC_REF_RE = re.compile(r'\[src: ([^\]]+)\]')
USES_RE = re.compile(r'^Uses:\s*(.+)$', re.M)
FENCE_RE = re.compile(r'^```(\w*)\s*$')
# Names that go stale: a Rule must hold whichever model or vendor is current (START section 3).
VOLATILE_RE = re.compile(r'\b(ChatGPT|GPT-?\d[\w.]*|Claude|Llama[- ]?\d*|Gemini|Mistral|Mixtral|Qwen|DeepSeek|PaLM|H100|H200|'
                         r'B200|A100|V100|Bedrock|SageMaker|OpenAI|Anthropic|NVIDIA|Nvidia|AWS|Azure)\b')

AXIOM_HEADS = ['The statement', 'Why it needs nothing earlier', 'The proof or the check', 'Story', 'The code', 'Referee']
BLOCK_HEADS = ['The pressure', 'The block', 'Logic, Fact and Story', 'In numbers', 'In code', 'On the shelf', 'Referee']
BLOCK_LABELS = ['**Picture.**', '**Rule.**', '**Cost.**', '**Breaks when.**', '**Unlocks.**']
PROBLEM_HEADS = ['The ask', 'The walk', 'The answer']
DESIGN_HEADS = ['The ask', 'The walk', 'The numbers', 'Alternatives not taken']


def err(where, msg):
    ERR.append('ERROR %s: %s' % (where, msg))


def warn(where, msg):
    WARN.append('WARN  %s: %s' % (where, msg))


def cols_ok(name, rows, cols):
    if not rows:
        return True
    miss = [c for c in cols if c not in rows[0]]
    if miss:
        err(name, 'missing columns: ' + ', '.join(miss))
        return False
    for r in rows:
        if None in r or any(v is None for v in r.values()):
            err(name, 'a row has the wrong number of fields: ' + str(list(r.values())[:3]))
            return False
        if any('\n' in v for v in r.values()):
            err(name, 'a field holds a line break: ' + str(list(r.values())[:2]))
            return False
    return True


def table(name):
    """Rows of data/NAME with its columns checked; [] when the file is missing or wrong."""
    rows = d.load(name, optional=True)
    if rows is None:
        return []
    return rows if cols_ok(name, rows, d.HEADERS[name]) else []


def own_text(where, s, maxw=None):
    s = s or ''
    if re.search(r'https?://|\bwww\.', s, re.I):
        err(where, 'a web address in own words (addresses live only in sources.csv)')
    if maxw and d.words(s) > maxw:
        err(where, 'too long: %d words, at most %d' % (d.words(s), maxw))
    if d.long_quotes(s):
        err(where, 'a quotation of 16 words or more; use your own words')


def lasting(where, s):
    """Warn when a column that holds Logic names a model, a chip or a vendor."""
    m = VOLATILE_RE.search(s or '')
    if m:
        warn(where, 'names %s in a Logic column; names of models and products belong in Facts' % m.group(0))


def unique(name, rows, key):
    seen = {}
    for r in rows:
        k = r[key]
        if k in seen:
            err(name + ' ' + k, 'duplicate id')
        seen[k] = r
    return seen


# ------------------------------------------------------------------ contract

def contract_path():
    found = []
    for p in d.TRACK_DIR.glob('CONTRACT_*.md'):
        m = re.match(r'^CONTRACT_(\d{4}-\d{2}-\d{2})_V(\d+)\.md$', p.name)
        if m:
            found.append((m.group(1), int(m.group(2)), p))
    return max(found)[2] if found else None


def contract_ids():
    """The ids the AI track promises, with their prefix: {'ai/A-dot-product', 'ai/B-softmax', ...}."""
    p = contract_path()
    if not p:
        return set()
    return set(re.findall(r'^\|\s*(ai/[AB]-[a-z0-9-]+)\s*\|', p.read_text(encoding='utf-8'), re.M))


def check_contract(ax, blocks, contract):
    if not contract:
        err('CONTRACT', 'no CONTRACT_*.md with ids found in ' + d.TRACK_DIR.name)
    mine = {d.class_name(k): k for k in list(ax) + list(blocks)}
    for k in sorted(contract):
        c = d.class_name(k)
        if c in mine:
            err(mine[c], 'its class name %s is also the class of %s in the CONTRACT: rename this one' % (c, k))


# ------------------------------------------------------------------ tables

def check_layers():
    rows = table('layers.csv')
    got = sorted(int(r['layer']) for r in rows if r['layer'].isdigit())
    if got != list(LAYERS):
        err('layers.csv', 'layers must be 0 to 10, each once')
    for r in rows:
        for c in ('name', 'pressure', 'breaks_below', 'opens_with'):
            own_text('layers.csv layer ' + r['layer'], r[c], 40)
            lasting('layers.csv layer ' + r['layer'], r[c])


def check_sources():
    src = unique('sources.csv', table('sources.csv'), 'source_id')
    for k, r in src.items():
        w = 'sources.csv ' + k
        if not re.match(r'^src-[a-z0-9]+(-[a-z0-9]+)*$', k):
            err(w, 'id must look like src-name-year')
        if r['kind'] not in SRC_KINDS:
            err(w, 'kind must be one of ' + ', '.join(SRC_KINDS))
        if r['checked'] not in CHECKED:
            err(w, 'checked must be yes, listed or no')
        if r['url'] and not r['url'].startswith('https://'):
            err(w, 'url must start with https://')
        if r['checked'] == 'yes' and not r['url']:
            err(w, 'a source that was read needs the address it was read at')
        if r['checked'] == 'listed' and not r['url'] and r['kind'] not in ('book', 'course'):
            err(w, 'a listed source needs its url (books and courses may be title and author only)')
        if r['checked'] == 'yes':
            ad = d.parse_date(r['as_of'])
            if not ad:
                err(w, 'a source that was read needs as_of (YYYY-MM-DD)')
            elif ad > d.today():
                err(w, 'as_of is in the future')
        own_text(w, r['title'])
        own_text(w, r['by'])
    return src


def check_axioms():
    ax = unique('axioms.csv', table('axioms.csv'), 'axiom_id')
    for k, r in ax.items():
        w = 'axioms.csv ' + k
        if not d.AXIOM_RE.match(k):
            err(w, 'id must look like A-temperature')
        if r['family'] not in FAMILIES:
            err(w, 'family must be one of ' + ', '.join(FAMILIES))
        if r['kind'] not in ('Logic', 'Fact'):
            err(w, 'kind must be Logic or Fact')
        if r['referee_kind'] not in REFEREE_KINDS:
            err(w, 'referee_kind must be one of ' + ', '.join(REFEREE_KINDS))
        own_text(w, r['name'], 10)
        own_text(w, r['statement'], 60)
        own_text(w, r['note'], 30)
        if not r['statement']:
            err(w, 'a statement is needed')
        lasting(w, r['name'] + ' ' + r['statement'] + ' ' + r['note'])
    return ax


def levels_of(blocks):
    """1 + the deepest block need; axioms and ai/ ids count 0. A cycle is an error."""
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


def lane_layer(lane):
    m = re.match(r'^(\d+)[a-z]?$', lane or '')
    return int(m.group(1)) if m else None


def check_blocks(ax, contract):
    blocks = unique('blocks.csv', table('blocks.csv'), 'block_id')
    aws = d.aws_block_ids()
    for k, r in blocks.items():
        w = 'blocks.csv ' + k
        if not d.BLOCK_RE.match(k):
            err(w, 'id must look like B-self-attention')
        if not r['layer'].isdigit() or int(r['layer']) not in range(1, 11):
            err(w, 'layer must be 1 to 10 (layer 0 is the axioms)')
            continue
        layer = int(r['layer'])
        if lane_layer(r['lane']) != layer:
            err(w, 'lane %s does not belong to layer %d' % (r['lane'], layer))
        needs = d.split_list(r['needs'])
        if not needs:
            err(w, 'a block must need something; every chain ends in an axiom')
        if len(needs) != len(set(needs)):
            err(w, 'a need is listed twice')
        for n in needs:
            if n in ax:
                continue
            if n.startswith('ai/'):
                if n not in contract:
                    err(w, 'needs %s, which is not in the CONTRACT' % n)
            elif n == k:
                err(w, 'needs itself')
            elif n not in blocks:
                err(w, 'needs unknown ' + n)
            elif blocks[n]['layer'].isdigit() and int(blocks[n]['layer']) > layer:
                err(w, 'needs %s from a later layer (%s > %d)' % (n, blocks[n]['layer'], layer))
        if r['keep'] not in ('KEEP', 'DERIVE'):
            err(w, 'keep must be KEEP or DERIVE')
        for s in d.split_list(r['see_also']):
            m = d.AWS_RE.match(s)
            if not m:
                err(w, 'see_also holds links of the form aws/B-..., not ' + s)
            elif aws and m.group(1) not in aws:
                err(w, 'see_also %s: the AWS Atlas has no block %s' % (s, m.group(1)))
        own_text(w, r['name'], 10)
        own_text(w, r['shelf'], 25)
        own_text(w, r['note'], 45)
        if not r['note']:
            err(w, 'the note says which pressure forces the block; it is empty')
        lasting(w, r['name'] + ' ' + r['note'])
    ids = list(blocks)
    for i, a in enumerate(ids):
        for b in ids[i + 1:]:
            if d.norm_name(blocks[a]['name']) == d.norm_name(blocks[b]['name']):
                err('blocks.csv ' + b, 'same name as ' + a)
            elif d.similar(blocks[a]['name'], blocks[b]['name']) >= 0.75:
                warn('blocks.csv ' + b, 'name very close to %s: one idea or two?' % a)
    names = {}
    for k in list(ax) + ids:
        c = d.class_name(k)
        if c in names:
            err('blocks.csv ' + k, 'same class name %s as %s' % (c, names[c]))
        names[c] = k
    return blocks, levels_of(blocks)


def check_facts(src, ax, blocks, contract):
    facts = unique('facts.csv', table('facts.csv'), 'fact_id')
    for k, r in facts.items():
        w = 'facts.csv ' + k
        if not re.match('^%s$' % FACT_ID, k):
            err(w, 'id must look like F-S1-001 (the seat that wrote it)')
        own_text(w, r['claim'], 90)
        own_text(w, r['note'], 60)
        if r['status'] not in ('ok', 'unverified'):
            err(w, 'status must be ok or unverified')
        if r['source_id'] not in src:
            err(w, 'unknown source ' + r['source_id'])
        about = r['about']
        if about and about != 'field' and about not in ax and about not in blocks and about not in contract:
            err(w, 'about must be empty, field, or an axiom, block or CONTRACT id; it is ' + about)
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
                if (rc - a).days > FACT_DAYS:
                    err(w, 'recheck is %d days after as_of; at most %d' % ((rc - a).days, FACT_DAYS))
                if rc < d.today():
                    err(w, 'STALE: recheck date %s has passed; read the source again and update as_of and recheck' % r['recheck'])
    return facts


def due_soon(facts):
    """Ids of ok Facts whose recheck date is within SOON_DAYS days (or past)."""
    out = []
    for r in facts:
        rc = d.parse_date(r['recheck'])
        if r['status'] == 'ok' and rc and (rc - d.today()).days <= SOON_DAYS:
            out.append(r['fact_id'])
    return sorted(out)


def check_landscape(ax, blocks, contract, src):
    rows = table('landscape.csv')
    seen = set()
    for r in rows:
        w = 'landscape.csv %s / %s' % (r['area'], r['topic'])
        if not r['area'] or not r['topic']:
            err(w, 'a row needs an area and a topic')
        if (r['area'], r['topic']) in seen:
            err(w, 'topic listed twice')
        seen.add((r['area'], r['topic']))
        if not r['layer'].isdigit() or int(r['layer']) not in LAYERS:
            err(w, 'layer must be 0 to 10')
        for b in d.split_list(r['blocks']):
            if b not in blocks and b not in ax and b not in contract:
                err(w, 'unknown block ' + b)
        if not d.split_list(r['blocks']) and not r['note']:
            err(w, 'a topic with no block says why in its note')
        ids = d.split_list(r['source_ids'])
        if not ids:
            err(w, 'a topic names the source it was taken from')
        for s in ids:
            if s not in src:
                err(w, 'unknown source ' + s)
            elif src[s]['checked'] not in ('yes', 'listed'):
                err(w, 'source %s is not read or listed' % s)
        own_text(w, r['area'], 6)
        own_text(w, r['topic'], 14)
        own_text(w, r['note'], 30)
    return rows


def check_radar(ax, blocks, contract, src):
    """The list of fast-moving items (seat M1); the file may be absent until then."""
    rows = table('radar.csv')
    seen = set()
    for r in rows:
        w = 'radar.csv ' + r['item_id']
        if r['item_id'] in seen:
            err(w, 'duplicate id')
        seen.add(r['item_id'])
        for x in d.split_list(r['about']):
            if x not in blocks and x not in ax and x not in contract:
                err(w, 'unknown id ' + x)
        rc = d.parse_date(r['recheck'])
        if not rc:
            err(w, 'recheck must be a date (YYYY-MM-DD)')
        elif (rc - d.today()).days > FACT_DAYS:
            err(w, 'recheck is more than %d days out' % FACT_DAYS)
        elif rc < d.today():
            warn(w, 'recheck date %s has passed' % r['recheck'])
        if r['source_id'] and r['source_id'] not in src:
            err(w, 'unknown source ' + r['source_id'])
        own_text(w, r['item'], 20)
        own_text(w, r['why'], 30)
    return rows


def seat_row_id(prefix, k):
    return re.match(r'^%s-%s-\d{3}$' % (prefix, d.SEAT), k)


def aws_design_ids():
    p = d.REPO / 'aws-atlas-2.0' / 'data' / 'designs.csv'
    return {r['design_id'] for r in d.read_rows(p)} if p.exists() else set()


def check_problems(ax, blocks, contract):
    ids = {}
    aws_blocks, aws_designs = d.aws_block_ids(), aws_design_ids()
    for k, r in unique('problems.csv', table('problems.csv'), 'problem_id').items():
        w = 'problems.csv ' + k
        ids[k] = 'PR'
        if not seat_row_id('PR', k):
            err(w, 'id must look like PR-P1-001')
        if r['kind'] not in PROBLEM_KINDS:
            err(w, 'kind must be derivation, build or case (drills and designs have their own files)')
        if not r['layer'].isdigit() or int(r['layer']) not in range(1, 11):
            err(w, 'layer must be 1 to 10')
        own_text(w, r['title'], 14)
        own_text(w, r['prompt'], 60)
        own_text(w, r['note'], 40)
    for k, r in unique('drills.csv', table('drills.csv'), 'drill_id').items():
        w = 'drills.csv ' + k
        ids[k] = 'DR'
        if not seat_row_id('DR', k):
            err(w, 'id must look like DR-P1-001')
        if r['about'] not in ax and r['about'] not in blocks and r['about'] not in contract:
            err(w, 'about must be an axiom, block or CONTRACT id')
        own_text(w, r['title'], 14)
        own_text(w, r['note'], 40)
        try:
            got = d.safe_eval(r['expr'], d.parse_givens(r['givens']))
            want, tol = float(r['answer']), float(r['tolerance'])
            if abs(got - want) > tol * max(abs(want), 1e-12):
                err(w, 'the stored answer %s is not what the expression gives (%.12g)' % (r['answer'], got))
        except Exception as e:  # noqa: BLE001 - report any bad row, never crash
            err(w, 'cannot evaluate: %s' % e)
        if not r['unit']:
            err(w, 'a drill needs a unit')
    for k, r in unique('designs.csv', table('designs.csv'), 'design_id').items():
        w = 'designs.csv ' + k
        ids[k] = 'DS'
        if not seat_row_id('DS', k):
            err(w, 'id must look like DS-P1-001')
        ly = d.split_list(r['layers'])
        if not ly or any(not x.isdigit() or int(x) not in range(1, 11) for x in ly):
            err(w, 'layers must be 1 to 10, separated by |')
        for s in d.split_list(r['see_also']):
            m = AWS_REF_RE.fullmatch(s)
            have = aws_designs if m and m.group(1).startswith('DS-') else aws_blocks
            if not m:
                err(w, 'see_also holds aws/B-... or aws/DS-... links, not ' + s)
            elif have and m.group(1) not in have:
                err(w, 'see_also %s does not exist in the AWS Atlas' % s)
        own_text(w, r['title'], 12)
        own_text(w, r['prompt'], 70)
        own_text(w, r['note'], 40)
    return ids


def check_placements(ids, blocks):
    rows = table('placements.csv')
    seen = set()
    for r in rows:
        w = 'placements.csv %s %s' % (r['problem_id'], r['block_id'])
        if r['problem_id'] not in ids:
            err(w, 'unknown problem, drill or design')
        if r['block_id'] not in blocks:
            err(w, 'unknown block')
        if (r['problem_id'], r['block_id']) in seen:
            err(w, 'duplicate placement')
        seen.add((r['problem_id'], r['block_id']))
    return rows


# ------------------------------------------------------------------ pages

def split_page(path):
    """(stamp-free body, {heading: text}, [headings in order], text before the first heading)."""
    body = '\n'.join(path.read_text(encoding='utf-8').splitlines()[1:])
    secs, order, head, cur, fence = {}, [], [], None, False
    for ln in body.splitlines():
        if FENCE_RE.match(ln):
            fence = not fence
        if not fence and ln.startswith('## '):
            cur = ln[3:].strip()
            order.append(cur)
            secs[cur] = []
        elif cur is None:
            head.append(ln)
        else:
            secs[cur].append(ln)
    return body, {k: '\n'.join(v).strip() for k, v in secs.items()}, order, '\n'.join(head)


def prose(body):
    """The text without its fenced code blocks (the word count and the own-words rules look at this)."""
    out, fence = [], False
    for ln in body.splitlines():
        if FENCE_RE.match(ln):
            fence = not fence
            continue
        if not fence:
            out.append(ln)
    return '\n'.join(out)


def java_fences(text):
    out, cur, lang = [], None, None
    for ln in text.splitlines():
        m = FENCE_RE.match(ln)
        if m and cur is None:
            cur, lang = [], m.group(1)
        elif m:
            if lang == 'java':
                out.append('\n'.join(cur))
            cur = None
        elif cur is not None:
            cur.append(ln)
    return out


def norm_code(s):
    lines = [ln.rstrip() for ln in s.splitlines()]
    if lines and lines[0].startswith('// V'):
        lines = lines[1:]
    return '\n'.join(lines).strip('\n')


def heads_in_order(where, order, wanted):
    pos = -1
    for h in wanted:
        if h not in order:
            err(where, 'missing the heading "## %s"' % h)
        elif order.index(h) < pos:
            err(where, 'the heading "## %s" is out of order' % h)
        else:
            pos = order.index(h)


def first_heading(where, head, node_id):
    h1 = [ln for ln in head.splitlines() if ln.startswith('# ')]
    if not h1 or not h1[0].startswith('# %s \u00b7 ' % node_id):
        err(where, 'the first heading must be "# %s \u00b7 <name>"' % node_id)


def facts_quoted(where, body, facts):
    """Every Fact id on a page is an ok Fact that is not stale, and its line says as of <its date>."""
    for line in prose(body).splitlines():
        for fid in sorted(set(FACT_REF_RE.findall(line))):
            f = facts.get(fid)
            if not f:
                err(where, 'quotes %s, which is not in facts.csv' % fid)
            elif f['status'] != 'ok':
                err(where, 'quotes %s, whose status is %s; only ok Facts may appear on a page' % (fid, f['status']))
            else:
                rc = d.parse_date(f['recheck'])
                if rc and rc < d.today():
                    err(where, 'quotes %s, which is stale (recheck %s)' % (fid, f['recheck']))
                if 'as of %s' % f['as_of'] not in line.lower():
                    err(where, 'the line that quotes %s must say "as of %s"' % (fid, f['as_of']))


def aws_links(where, body):
    aws, designs = d.aws_block_ids(), aws_design_ids()
    for x in sorted(set(AWS_REF_RE.findall(body))):
        have = designs if x.startswith('DS-') else aws
        if have and x not in have:
            err(where, 'links aws/%s, which the AWS Atlas does not have' % x)


def story_ok(where, text, src):
    sm = STORY_RE.search(text)
    if not sm:
        err(where, 'the Story needs [label: documented|independent|folklore|unknown]')
        return
    ids = [x.strip() for m in SRC_REF_RE.finditer(text) for x in m.group(1).split(',') if x.strip()]
    for sid in ids:
        if sid not in src:
            err(where, 'the Story names an unknown source ' + sid)
        elif sm.group(1) in ('documented', 'independent') and src[sid]['checked'] != 'yes':
            err(where, 'a %s Story cites %s, which was not read (checked=%s)' % (sm.group(1), sid, src[sid]['checked']))
    if sm.group(1) in ('documented', 'independent') and not ids:
        err(where, 'a documented or independent Story needs [src: source ids]')


def code_matches(where, text, node_id):
    """The java block on the page is the class that compiles, line for line."""
    path = genjava.code_path(node_id)
    if not path.exists():
        err(where, 'there is no code/atlas/%s.java' % d.class_name(node_id))
        return
    want = norm_code(path.read_text(encoding='utf-8'))
    got = [norm_code(x) for x in java_fences(text)]
    if not got:
        err(where, 'no ```java block here')
    elif want not in got:
        err(where, 'the java block is not the same as code/atlas/%s.java (copy the file without its stamp line)' % d.class_name(node_id))


def referee_named(where, text, node_id, needed=True):
    name = d.referee_name(node_id)
    have = (d.ROOT / 'referee' / (name + '.java')).exists()
    if have and name not in text:
        err(where, 'the Referee part must name the class %s' % name)
    elif not have and needed and 'none: cited' not in text:
        err(where, 'the Referee part must say "none: cited" or name %s (which does not exist yet)' % name)


def word_range(where, body, lo, hi):
    n = d.words(prose(body))
    if n < lo or n > hi:
        err(where, 'a page is %d to %d words (code blocks not counted); this one has %d' % (lo, hi, n))


def check_axiom_page(p, ax, facts, src):
    w = 'text/' + p.name
    aid = p.stem[len('0-'):]
    r = ax.get(aid)
    if not r:
        err(w, 'there is no axiom ' + aid)
        return
    body, secs, order, head = split_page(p)
    first_heading(w, head, aid)
    m = re.search(r'^Axiom \u00b7 family (\w+) \u00b7 keep or derive: (KEEP|DERIVE)\s*$', head, re.M)
    if not m:
        err(w, 'a line must read "Axiom \u00b7 family %s \u00b7 keep or derive: KEEP"' % r['family'])
    elif m.group(1) != r['family']:
        err(w, 'the family line says %s; axioms.csv says %s' % (m.group(1), r['family']))
    heads_in_order(w, order, AXIOM_HEADS)
    if 'Story' in secs:
        story_ok(w, secs['Story'], src)
    if 'The code' in secs:
        code_matches(w, secs['The code'], aid)
    if 'Referee' in secs:
        referee_named(w, secs['Referee'], aid, needed=r['referee_kind'] == 'cited')
        if r['referee_kind'] != 'cited' and not (d.ROOT / 'referee' / (d.referee_name(aid) + '.java')).exists():
            err(w, 'this axiom has referee_kind %s: write referee/%s.java' % (r['referee_kind'], d.referee_name(aid)))
    facts_quoted(w, body, facts)
    aws_links(w, body)
    own_text(w, prose(body))
    word_range(w, body, 120, 600)


def check_block_page(p, ax, blocks, levels, facts, src, drills, needs, contract):
    w = 'text/' + p.name
    m = re.match(r'^(\d+)-(B-[a-z0-9-]+)\.md$', p.name)
    layer, bid = m.group(1), m.group(2)
    b = blocks.get(bid)
    if not b:
        err(w, 'there is no block ' + bid)
        return
    if b['layer'] != layer:
        err(w, 'the file name says layer %s but %s is in layer %s' % (layer, bid, b['layer']))
    body, secs, order, head = split_page(p)
    first_heading(w, head, bid)
    lm = re.search(r'^Layer (\d+) \u00b7 level (\d+) \u00b7 keep or derive: (KEEP|DERIVE)\s*$', head, re.M)
    want = 'Layer %s \u00b7 level %d \u00b7 keep or derive: %s' % (b['layer'], levels.get(bid, 0), b['keep'])
    if not lm or (lm.group(1), lm.group(2), lm.group(3)) != (b['layer'], str(levels.get(bid, 0)), b['keep']):
        err(w, 'the line under the title must read "%s"' % want)
    heads_in_order(w, order, BLOCK_HEADS)
    block = secs.get('The block', '')
    for lab in BLOCK_LABELS:
        if lab not in block:
            err(w, 'The block lacks the label ' + lab)
    pic = re.search(r'\*\*Picture\.\*\*(.*?)(?=\n\s*\n|\*\*Rule\.\*\*|$)', block, re.S)
    if pic and d.words(pic.group(1)) > 60:
        err(w, 'the Picture is at most 60 words; this one has %d' % d.words(pic.group(1)))
    lfs = secs.get('Logic, Fact and Story', '')
    for lab in ('**Logic**', '**Fact**', '**Story**'):
        if lab not in lfs:
            err(w, 'Logic, Fact and Story lacks the label ' + lab)
    if lfs:
        story_ok(w, lfs, src)
    num = secs.get('In numbers', '')
    used = DRILL_REF_RE.findall(num)
    if not used:
        err(w, 'In numbers names a drill id from drills.csv (add the drill if none fits)')
    for x in used:
        if x not in drills:
            err(w, 'In numbers names an unknown drill ' + x)
    code = secs.get('In code', '')
    um = USES_RE.search(code)
    closure = genjava.closure(bid, needs)
    allowed = {d.class_name(n) for n in closure}
    if not um:
        err(w, 'In code needs a line "Uses: `Name`, ..." or "Uses: none"')
    elif um.group(1).strip() not in ('none', 'none.'):
        named = [x.strip(' `.').split('.')[0].split(' ')[0] for x in um.group(1).split(',') if x.strip(' `.')]
        for x in named:
            if x not in allowed:
                err(w, 'Uses names %s, which is not a class of a need of %s' % (x, bid))
    code_matches(w, code, bid)
    path = genjava.code_path(bid)
    if path.exists() and um:
        src_text = strip_comments(path.read_text(encoding='utf-8'))
        for n in sorted(closure):
            c = d.class_name(n)
            if re.search(r'\b%s\s*\.|\bnew\s+%s\b' % (c, c), src_text) and c not in um.group(1):
                err(w, 'the class calls %s; the Uses line must name it' % c)
    ref = secs.get('Referee', '')
    referee_named(w, ref, bid)
    unl = re.search(r'\*\*Unlocks\.\*\*(.*)', block)
    if unl:
        for x in NODE_RE.findall(unl.group(1)):
            if x not in blocks and x not in ax and x not in contract:
                err(w, 'Unlocks names unknown ' + x)
    facts_quoted(w, body, facts)
    aws_links(w, body)
    own_text(w, prose(body))
    word_range(w, body, 120, 700)


def strip_comments(code):
    code = re.sub(r'/\*.*?\*/', ' ', code, flags=re.S)
    return re.sub(r'//[^\n]*', ' ', code)


def check_chapter(p, blocks, facts):
    w = 'text/' + p.name
    layer = p.name.split('-')[0]
    body = '\n'.join(p.read_text(encoding='utf-8').splitlines()[1:])
    if not re.search(r'^# Layer %s \u00b7 ' % layer, body, re.M):
        err(w, 'the first heading must be "# Layer %s \u00b7 <name>"' % layer)
    named = set(NODE_RE.findall(body))
    for x in named:
        if x.startswith('B-') and x not in blocks:
            err(w, 'names an unknown block ' + x)
    for k, r in blocks.items():
        if r['layer'] == layer and k not in named:
            warn(w, 'the chapter never names ' + k)
    facts_quoted(w, body, facts)
    aws_links(w, body)
    own_text(w, prose(body))
    word_range(w, body, 40, 450)


def check_problem_page(p, ids, blocks, placed, facts, drills, design):
    w = 'text/' + p.name
    pid = re.sub(r'^(problem|design)-|\.md$', '', p.name)
    if pid not in ids:
        err(w, 'there is no %s %s' % ('design' if design else 'problem', pid))
        return
    body, secs, order, head = split_page(p)
    first_heading(w, head, pid)
    heads_in_order(w, order, DESIGN_HEADS if design else PROBLEM_HEADS)
    walk = secs.get('The walk', '')
    named = {x for x in NODE_RE.findall(walk) if x.startswith('B-')}
    for x in named:
        if x not in blocks:
            err(w, 'The walk names an unknown block ' + x)
    need = 3 if design else 1
    if len(named & set(blocks)) < need:
        err(w, 'The walk names at least %d block(s) it stands on' % need)
    for x in sorted((named & set(blocks)) - placed.get(pid, set())):
        warn(w, 'walks over %s, which placements.csv does not place %s on' % (x, pid))
    for x in DRILL_REF_RE.findall(body):
        if x not in drills:
            err(w, 'names an unknown drill ' + x)
    if design:
        num = secs.get('The numbers', '')
        if not DRILL_REF_RE.search(num):
            err(w, 'The numbers names the drill ids that recompute them')
        alt = [ln for ln in secs.get('Alternatives not taken', '').splitlines() if re.match(r'^(- |\d+\. )', ln.strip())]
        if len(alt) < 2:
            err(w, 'Alternatives not taken lists at least two, each as a bullet or a numbered line')
    facts_quoted(w, body, facts)
    aws_links(w, body)
    own_text(w, prose(body))
    word_range(w, body, 300 if design else 60, 1500 if design else 800)


def check_pages(ax, blocks, levels, facts, src, ids, placements, needs, contract):
    tdir = d.ROOT / 'text'
    if not tdir.is_dir():
        return
    drills = {k for k, v in ids.items() if v == 'DR'}
    placed = {}
    for r in placements:
        placed.setdefault(r['problem_id'], set()).add(r['block_id'])
    problem_pages = []
    for p in sorted(tdir.glob('*')):
        n = p.name
        if n in ('README.md', '.gitkeep'):
            continue
        if re.match(r'^0-A-[a-z0-9-]+\.md$', n):
            check_axiom_page(p, ax, facts, src)
        elif re.match(r'^\d+-B-[a-z0-9-]+\.md$', n):
            check_block_page(p, ax, blocks, levels, facts, src, drills, needs, contract)
        elif re.match(r'^([1-9]|10)-chapter\.md$', n):
            check_chapter(p, blocks, facts)
        elif re.match(r'^problem-PR-.*\.md$', n):
            check_problem_page(p, ids, blocks, placed, facts, drills, design=False)
            problem_pages.append(p)
        elif re.match(r'^design-DS-.*\.md$', n):
            check_problem_page(p, ids, blocks, placed, facts, drills, design=True)
        else:
            err('text/' + n, 'unknown page name (0-A-slug.md, N-B-slug.md, N-chapter.md, problem-PR-....md, design-DS-....md)')
    check_problem_code(problem_pages, placed, needs)


def check_problem_code(pages, placed, needs):
    """Java on a problem page compiles with only what the problem is placed on (and what those need).
    A build problem must carry such Java: the reader sees which earlier methods are reused."""
    kinds = {r['problem_id']: r['kind'] for r in d.rows('problems.csv')}
    sets, where = [], {}
    with tempfile.TemporaryDirectory(prefix='genprob-') as tmp:
        for i, p in enumerate(pages):
            w = 'text/' + p.name
            pid = p.stem[len('problem-'):]
            fences = java_fences(p.read_text(encoding='utf-8'))
            if kinds.get(pid) == 'build' and not fences:
                err(w, 'a build problem shows its Java in a ```java block that calls earlier blocks')
            sources = []
            for b in sorted(placed.get(pid, set())):
                sources += [s for s in genjava.sources_of(b, needs) if s not in sources]
            for j, code in enumerate(fences):
                m = re.search(r'^\s*(?:public\s+)?(?:final\s+)?class\s+(\w+)', strip_comments(code), re.M)
                if not m:
                    err(w, 'every ```java block on a problem page is a whole class')
                    continue
                folder = pathlib.Path(tmp) / ('p%d_%d' % (i, j))
                folder.mkdir()
                src = folder / (m.group(1) + '.java')
                src.write_text(code + '\n', encoding='utf-8')
                name = '%s#%d' % (pid, j + 1)
                sets.append((name, [src] + sources))
                where[name] = w
        for name, (ok, msg, _) in sorted(genjava.compile_sets(sets).items()) if sets else []:
            if not ok:
                err(where[name], 'the Java block does not compile with only the classes of the blocks it is placed on: ' + msg[:300])


# ------------------------------------------------------------------ code and referees

def check_code(ax, blocks, needs, contract):
    """Every class in code/atlas belongs to a node and compiles with only the classes of its needs-closure.
    Every class in code/ai is the bridge of a CONTRACT id: package atlas, its method, the JDK alone."""
    node_of = {d.class_name(k): k for k in list(ax) + list(blocks)}
    ai_of = {d.class_name(k): k for k in contract}
    sets = []
    for folder, owners in (('atlas', node_of), ('ai', ai_of)):
        cdir = d.ROOT / 'code' / folder
        if not cdir.is_dir():
            continue
        for p in sorted(cdir.glob('*')):
            w = 'code/%s/%s' % (folder, p.name)
            if p.name == '.gitkeep':
                continue
            if p.suffix != '.java' or p.stem not in owners:
                err(w, 'not the class of any %s (class name = slug in UpperCamelCase)'
                    % ('axiom or block' if folder == 'atlas' else 'CONTRACT id'))
                continue
            node = owners[p.stem]
            code = strip_comments(p.read_text(encoding='utf-8'))
            if not re.search(r'^\s*package\s+atlas\s*;', code, re.M):
                err(w, 'must be in package atlas')
            if not re.search(r'\bpublic\s+(?:final\s+|abstract\s+|static\s+)*(?:class|interface|enum)\s+%s\b' % p.stem, code):
                err(w, 'must declare public class %s' % p.stem)
            if not re.search(r'\b%s\s*\(' % d.method_name(node), code):
                err(w, 'must have a method named %s (the slug in lowerCamelCase)' % d.method_name(node))
            sets.append((node, genjava.sources_of(node, needs)))
    for node, (ok, msg, _) in sorted(genjava.compile_sets(sets).items()) if sets else []:
        if not ok:
            where = 'code/%s/%s.java' % ('ai' if node.startswith('ai/') else 'atlas', d.class_name(node))
            err(where, 'does not compile with only the classes of its needs (%s): %s' % (node, msg[:300]))


REFEREE_BANNED = (
    (r'System\.(currentTimeMillis|nanoTime)|java\.time\.', 'no clock in a referee'),
    (r'java\.io\.File|java\.nio\.file|\bFile(Reader|Writer|InputStream|OutputStream)\b', 'no files in a referee'),
    (r'java\.net\.', 'no network in a referee'),
    (r'new\s+Random\s*\(\s*\)|Math\.random|ThreadLocalRandom|SecureRandom', 'referees use fixed seeds'),
)


def check_referees(ax, blocks):
    rdir = d.ROOT / 'referee'
    known = {d.referee_name(k): k for k in list(ax) + list(blocks)}
    files = sorted(rdir.glob('*.java')) if rdir.is_dir() else []
    for p in files:
        w = 'referee/' + p.name
        if p.stem not in known:
            err(w, 'a referee is Ax<Class> or Bk<Class> of an existing axiom or block')
            continue
        code = strip_comments(p.read_text(encoding='utf-8'))
        if re.search(r'^\s*package\s', code, re.M):
            err(w, 'referees are in the default package')
        for pat, why in REFEREE_BANNED:
            if re.search(pat, code):
                err(w, why)
    for name, prefix, keycol, nodes in (('INDEX.csv', 'Ax', 'axiom_id', ax), ('INDEX-blocks.csv', 'Bk', 'block_id', blocks)):
        rows = d.load(name, optional=True, folder=rdir) or []
        cols_ok('referee/' + name, rows, d.HEADERS[name])
        listed = unique('referee/' + name, rows, keycol) if rows else {}
        for k, r in listed.items():
            w = 'referee/%s %s' % (name, k)
            if k not in nodes:
                err(w, 'unknown id')
                continue
            if r['class'] != d.referee_name(k):
                err(w, 'the class of %s is %s' % (k, d.referee_name(k)))
            if not (rdir / (r['class'] + '.java')).exists():
                err(w, 'referee/%s.java does not exist' % r['class'])
            elif r['status'] != 'ok':
                err(w, 'status is %r; run python3 -I tools/genatlas.py referee until it says ok' % r['status'])
        for p in files:
            if p.stem.startswith(prefix) and p.stem in known and known[p.stem] not in listed:
                err('referee/%s.java' % p.stem, 'not in referee/%s: run python3 -I tools/genatlas.py referee' % name)


# ------------------------------------------------------------------ orders, files

STATUSES = ('open', 'running', 'done', 'closed')


def parse_orders(text):
    out = {'PHASE': None, 'PARALLEL': None, 'seats': [], 'bad': []}
    for key in ('PHASE', 'PARALLEL'):
        m = re.search(r'^%s:\s*(\d+)\s*$' % key, text, re.M)
        out[key] = int(m.group(1)) if m else None
    m = re.search(r'^## Seats\s*\n(.*?)(?=^## |\Z)', text, re.M | re.S)
    for ln in (m.group(1).splitlines() if m else []):
        if not ln.startswith('|') or re.match(r'^\|[\s:|-]+\|\s*$', ln):
            continue
        c = [x.strip() for x in ln.strip().strip('|').split('|')]
        if c and c[0] == 'key':
            continue
        if len(c) != 5:
            out['bad'].append(ln[:80])
            continue
        out['seats'].append({'key': c[0], 'what': c[1], 'needs': [x for x in re.split(r'[ ,]+', c[2]) if x],
                             'allow': c[3].replace('`', '').split(), 'status': c[4]})
    return out


def card_allow(text):
    m = re.search(r'^ALLOW:\s*(.+)$', text, re.M)
    return m.group(1).replace('`', '').split() if m else []


def lane_of_key(key):
    m = re.match(r'^L(\d+[a-z]?)$', key)
    return m.group(1) if m else None


def check_orders(blocks):
    path = d.ROOT / 'ORDERS.md'
    if not path.exists():
        err('ORDERS.md', 'missing')
        return
    o = parse_orders(path.read_text(encoding='utf-8'))
    for key in ('PHASE', 'PARALLEL'):
        if o[key] is None:
            err('ORDERS.md', 'needs a line "%s: n"' % key)
    for ln in o['bad']:
        err('ORDERS.md', 'a seat row needs five cells (key, what, needs, ALLOW, status): ' + ln)
    seats = {}
    for s in o['seats']:
        if s['key'] in seats:
            err('ORDERS.md ' + s['key'], 'listed twice')
        seats[s['key']] = s
    if not seats:
        err('ORDERS.md', 'no seats')
    jobs = d.ROOT / 'duet' / 'jobs'
    for k, s in seats.items():
        w = 'ORDERS.md ' + k
        if not re.match('^%s$' % d.SEAT, k):
            err(w, 'not a seat key')
        if s['status'] not in STATUSES:
            err(w, 'status must be open, running, done or closed')
        for n in s['needs']:
            if n != 'A0' and n not in seats:
                err(w, 'needs unknown seat ' + n)
        card = jobs / (k + '.md')
        if not card.exists():
            err(w, 'no job card duet/jobs/%s.md' % k)
        elif not card_allow(card.read_text(encoding='utf-8')):
            err('duet/jobs/%s.md' % k, 'no ALLOW line')
        elif set(card_allow(card.read_text(encoding='utf-8'))) != set(s['allow']):
            warn('duet/jobs/%s.md' % k, 'its ALLOW line differs from the seat table')
    if jobs.is_dir():
        for p in sorted(jobs.glob('*.md')):
            if p.stem not in seats:
                warn('duet/jobs/' + p.name, 'no seat of this key in ORDERS.md')

    def reach(k, seen):
        for n in seats.get(k, {}).get('needs', []):
            if n not in seen:
                seen.add(n)
                reach(n, seen)
        return seen
    for k in seats:
        if k in reach(k, set()):
            err('ORDERS.md ' + k, 'its needs go round in a cycle')
    lanes = {lane_of_key(k): k for k in seats if lane_of_key(k)}
    for b, r in blocks.items():
        if r['lane'] not in lanes:
            err('blocks.csv ' + b, 'lane %s has no seat L%s in ORDERS.md' % (r['lane'], r['lane']))
    for b, r in blocks.items():
        me = lanes.get(r['lane'])
        if not me:
            continue
        for n in d.split_list(r['needs']):
            other = blocks.get(n)
            if not other or other['lane'] == r['lane'] or other['layer'] != r['layer']:
                continue
            seat = lanes.get(other['lane'])
            if seat and seat not in reach(me, set()):
                err('ORDERS.md ' + me, 'block %s needs %s, so seat %s must need %s' % (b, n, me, seat))


def check_stamps():
    skip = {'.git', '__pycache__'}
    now = d.now().replace(tzinfo=None)
    for p in sorted(d.ROOT.rglob('*')):
        if not p.is_file() or p.suffix not in ('.md', '.csv', '.java', '.py', '.txt') or p.name == '.gitkeep':
            continue
        if any(part in skip for part in p.parts):
            continue
        with open(p, encoding='utf-8') as f:
            head = f.readline()
        m = d.STAMP_RE.search(head)
        w = str(p.relative_to(d.ROOT))
        if not m:
            err(w, 'must start with a version stamp: V<n> \u00b7 YYYY-MM-DD HH:MM CST')
            continue
        try:
            when = datetime.datetime.strptime(m.group(2) + ' ' + m.group(3), '%Y-%m-%d %H:%M')
        except ValueError:
            err(w, 'stamp is not a real date and time')
            continue
        if when > now + datetime.timedelta(minutes=5):
            err(w, 'stamp %s %s is later than the clock; use the real time' % (m.group(2), m.group(3)))


def check_personal():
    """The repository is public: no email addresses anywhere in the track (other personal data is on you)."""
    pat = re.compile(r'[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}')
    for p in sorted(d.ROOT.rglob('*')):
        if p.is_file() and p.suffix in ('.md', '.csv', '.java', '.py', '.txt', '.html'):
            if '__pycache__' in p.parts:
                continue
            if pat.search(p.read_text(encoding='utf-8', errors='replace')):
                err(str(p.relative_to(d.ROOT)), 'holds an email address; this repository is public')


def check_overlap():
    """Own words against ../inputs: a run of 16 words shared with an input file is an error, 8 words a warning."""
    inputs = d.TRACK_DIR / 'inputs'
    src = []
    for p in sorted(inputs.rglob('*')) if inputs.is_dir() else []:
        if p.is_file() and p.name not in ('README.md', 'INPUTS.csv') and p.suffix in ('.md', '.txt', '.csv', '.html', '.htm'):
            raw = p.read_text(encoding='utf-8', errors='replace')
            if p.suffix in ('.html', '.htm'):
                raw = re.sub(r'<[^>]+>', ' ', re.sub(r'<(script|style)\b.*?</\1>', ' ', raw, flags=re.S | re.I))
            src.append(words_of(raw))
    if not src:
        return
    n = 8
    index = set()
    for w in src:
        index.update(' '.join(w[i:i + n]) for i in range(len(w) - n + 1))
    ours = sorted((d.ROOT / 'text').glob('*.md')) + sorted(d.DATA.glob('*.csv'))
    for f in ours:
        w = words_of(f.read_text(encoding='utf-8'))
        i = 0
        while i <= len(w) - n:
            if ' '.join(w[i:i + n]) in index:
                j = i
                while j + n <= len(w) and ' '.join(w[j:j + n]) in index:
                    j += 1
                length = j + n - 1 - i
                run = ' '.join(w[i:i + 12])
                (err if length >= 16 else warn)(str(f.relative_to(d.ROOT)), '%d words in a row also in inputs/: "%s ..."' % (length, run))
                i = j + n - 1
            else:
                i += 1


def words_of(s):
    return re.findall(r"[a-z0-9][a-z0-9'\-\.]*[a-z0-9]|[a-z0-9]", s.lower())


def load_all():
    """The tables every command needs, without printing anything."""
    ax = {r['axiom_id']: r for r in d.rows('axioms.csv')}
    blocks = {r['block_id']: r for r in d.rows('blocks.csv')}
    return ax, blocks, genjava.needs_map(ax, blocks)


def run(quiet=False):
    ERR.clear()
    WARN.clear()
    contract = contract_ids()
    check_layers()
    src = check_sources()
    ax = check_axioms()
    blocks, levels = check_blocks(ax, contract)
    facts = check_facts(src, ax, blocks, contract)
    check_landscape(ax, blocks, contract, src)
    check_radar(ax, blocks, contract, src)
    ids = check_problems(ax, blocks, contract)
    placements = check_placements(ids, blocks)
    needs = genjava.needs_map(ax, blocks)
    check_code(ax, blocks, needs, contract)
    check_referees(ax, blocks)
    check_pages(ax, blocks, levels, facts, src, ids, placements, needs, contract)
    check_contract(ax, blocks, contract)
    check_orders(blocks)
    check_stamps()
    check_personal()
    check_overlap()
    if not quiet:
        for line in ERR + WARN:
            print(line)
        print('%d errors, %d warnings' % (len(ERR), len(WARN)))
        print('CHECK PASSED' if not ERR else 'CHECK FAILED')
    return len(ERR)


if __name__ == '__main__':
    sys.exit(1 if run() else 0)
