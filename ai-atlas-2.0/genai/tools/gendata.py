# V1 · 2026-12-23 00:39 CST
"""Shared helpers for the Gen AI Atlas tools: paths, ids, CSV load and save with version stamps, dates, safe arithmetic.

Adapted from aws-atlas-2.0/tools/awsdata.py by way of the AI Atlas tool (ai-atlas-2.0/ai/tools/aidata.py).
"""
import ast
import csv
import datetime
import math
import pathlib
import re

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent                       # ai-atlas-2.0/genai
DATA = ROOT / 'data'
TRACK_DIR = ROOT.parent                  # ai-atlas-2.0
REPO = TRACK_DIR.parent                  # the repository root
AWS_BLOCKS = REPO / 'aws-atlas-2.0' / 'data' / 'blocks.csv'
TRACK = 'genai'
try:
    import zoneinfo
    TZ = zoneinfo.ZoneInfo('America/Chicago')
except Exception:                        # no time zone database: fall back to a fixed offset
    TZ = datetime.timezone(datetime.timedelta(hours=-6))

STAMP_RE = re.compile(r'V(\d+) · (\d{4}-\d{2}-\d{2}) (\d{2}:\d{2}) CST')
DATE_RE = re.compile(r'^\d{4}-\d{2}-\d{2}$')

# A node of this track is A-slug or B-slug. A node of the AI track is written ai/A-slug or ai/B-slug (CONTRACT).
AXIOM_RE = re.compile(r'^A-[a-z0-9]+(-[a-z0-9]+)*$')
BLOCK_RE = re.compile(r'^B-[a-z0-9]+(-[a-z0-9]+)*$')
AI_RE = re.compile(r'^ai/[AB]-[a-z0-9]+(-[a-z0-9]+)*$')
AWS_RE = re.compile(r'^aws/(B-[a-z0-9]+(-[a-z0-9]+)*)$')
SEAT = r'(?:A0|X\d|S\d|M1|E1|F\d|L\d+[a-z]?|R\d+[a-z]?|P\d+|V\d|RD\d|A\d|ED|INT)'


def now():
    return datetime.datetime.now(TZ)


def today():
    return now().date()


def stamp_text(n):
    return 'V%d · %s CST' % (n, now().strftime('%Y-%m-%d %H:%M'))


def parse_date(s):
    if not s or not DATE_RE.match(s):
        return None
    try:
        return datetime.date.fromisoformat(s)
    except ValueError:
        return None


def words(s):
    return len((s or '').split())


def long_quotes(text):
    """Quoted passages of 16 words or more (never allowed)."""
    out = []
    for q in re.findall(r'"([^"\n]+)"', text or '') + re.findall(r'\u201c([^\u201d\n]+)\u201d', text or ''):
        if words(q) >= 16:
            out.append(q)
    return out


def split_list(s):
    return [x.strip() for x in (s or '').split('|') if x.strip()]


def class_name(node_id):
    """A-temperature -> Temperature, B-kv-cache -> KvCache, ai/B-log-sum-exp -> LogSumExp."""
    slug = node_id.split('/')[-1].split('-', 1)[1]
    return ''.join(p[:1].upper() + p[1:] for p in slug.split('-'))


def method_name(node_id):
    c = class_name(node_id)
    return c[:1].lower() + c[1:]


def referee_name(node_id):
    return ('Ax' if node_id.startswith('A-') else 'Bk') + class_name(node_id)


def current_version(path):
    path = pathlib.Path(path)
    if not path.exists():
        return 0
    with open(path, encoding='utf-8') as f:
        m = STAMP_RE.search(f.readline())
    return int(m.group(1)) if m else 0


def read_rows(path):
    """Rows of a stamped CSV file as dicts; comment lines (starting with #) and blank lines are skipped."""
    with open(path, encoding='utf-8', newline='') as f:
        lines = [ln for ln in f if ln.strip() and not ln.startswith('#')]
    return list(csv.DictReader(lines))


def parse_csv_text(text):
    lines = [ln for ln in text.splitlines(keepends=True) if ln.strip() and not ln.startswith('#')]
    rd = csv.DictReader(lines)
    return list(rd), rd.fieldnames or []


def load(name, optional=False, folder=None):
    path = (folder or DATA) / name
    if not path.exists():
        if optional:
            return None
        raise FileNotFoundError(str(path))
    return read_rows(path)


def rows(name, folder=None):
    return load(name, optional=True, folder=folder) or []


def aws_block_ids():
    """The ids of the AWS Atlas blocks (read only): the targets of the see-also links aws/B-..."""
    if not AWS_BLOCKS.exists():
        return set()
    return {r['block_id'] for r in read_rows(AWS_BLOCKS)}


def save(name, header, rows_, folder=None):
    """Write a CSV with the next version stamp. Rows are dicts keyed by the header."""
    path = (folder or DATA) / name
    n = current_version(path) + 1
    with open(path, 'w', encoding='utf-8', newline='') as f:
        f.write('# ' + stamp_text(n) + '\n')
        w = csv.writer(f, lineterminator='\n')
        w.writerow(header)
        for r in rows_:
            w.writerow([r.get(h, '') for h in header])
    return n


# Columns of every table that the tools write or merge, and the columns that identify one row.
HEADERS = {
    'layers.csv': ['layer', 'name', 'pressure', 'breaks_below', 'opens_with'],
    'axioms.csv': ['axiom_id', 'family', 'name', 'kind', 'statement', 'referee_kind', 'note'],
    'blocks.csv': ['block_id', 'name', 'layer', 'lane', 'needs', 'shelf', 'keep', 'see_also', 'note'],
    'placements.csv': ['problem_id', 'block_id'],
    'sources.csv': ['source_id', 'kind', 'title', 'by', 'year', 'url', 'checked', 'as_of'],
    'facts.csv': ['fact_id', 'claim', 'source_id', 'as_of', 'recheck', 'status', 'about', 'note'],
    'landscape.csv': ['area', 'topic', 'layer', 'blocks', 'source_ids', 'note'],
    'radar.csv': ['item_id', 'item', 'why', 'about', 'recheck', 'source_id'],
    'problems.csv': ['problem_id', 'kind', 'title', 'prompt', 'layer', 'note'],
    'drills.csv': ['drill_id', 'title', 'givens', 'expr', 'answer', 'unit', 'tolerance', 'about', 'note'],
    'designs.csv': ['design_id', 'title', 'prompt', 'layers', 'see_also', 'note'],
    'INDEX.csv': ['axiom_id', 'class', 'checks', 'status'],
    'INDEX-blocks.csv': ['block_id', 'class', 'checks', 'status'],
}
KEYS = {
    'layers.csv': ['layer'], 'axioms.csv': ['axiom_id'], 'blocks.csv': ['block_id'],
    'placements.csv': ['problem_id', 'block_id'], 'sources.csv': ['source_id'], 'facts.csv': ['fact_id'],
    'landscape.csv': ['area', 'topic'], 'radar.csv': ['item_id'], 'problems.csv': ['problem_id'],
    'drills.csv': ['drill_id'], 'designs.csv': ['design_id'], 'INDEX.csv': ['axiom_id'],
    'INDEX-blocks.csv': ['block_id'],
}


# ---- arithmetic for drills: numbers, names, + - * / ** %, and a few functions; nothing else ----
FUNCS = {'ceil': math.ceil, 'floor': math.floor, 'min': min, 'max': max, 'abs': abs, 'sqrt': math.sqrt,
         'ln': math.log, 'log2': math.log2, 'log10': math.log10, 'exp': math.exp}
_OK = (ast.Expression, ast.BinOp, ast.UnaryOp, ast.Constant, ast.Name, ast.Load, ast.Call,
       ast.Add, ast.Sub, ast.Mult, ast.Div, ast.Pow, ast.USub, ast.UAdd, ast.Mod, ast.FloorDiv)


def safe_eval(expr, env):
    tree = ast.parse(expr, mode='eval')
    for node in ast.walk(tree):
        if not isinstance(node, _OK):
            raise ValueError('not allowed in an expression: ' + type(node).__name__)
        if isinstance(node, ast.Constant) and not isinstance(node.value, (int, float)):
            raise ValueError('only numbers are allowed')
        if isinstance(node, ast.Call) and not (isinstance(node.func, ast.Name) and node.func.id in FUNCS):
            raise ValueError('unknown function')
        if isinstance(node, ast.Name) and node.id not in env and node.id not in FUNCS:
            raise ValueError('unknown name: ' + node.id)
        if isinstance(node, ast.BinOp) and isinstance(node.op, ast.Pow):
            if isinstance(node.right, ast.Constant) and abs(node.right.value) > 400:
                raise ValueError('exponent too large')
            if not isinstance(node.right, (ast.Constant, ast.UnaryOp, ast.Name)):
                raise ValueError('exponent must be a number or a name')
    scope = dict(FUNCS)
    scope.update(env)
    return eval(compile(tree, '<expr>', 'eval'), {'__builtins__': {}}, scope)


def parse_givens(s):
    env = {}
    for part in (s or '').split(';'):
        part = part.strip()
        if not part:
            continue
        k, v = part.split('=')
        env[k.strip()] = float(v)
    return env


def norm_name(s):
    return re.sub(r'[^a-z0-9 ]+', ' ', (s or '').lower()).split()


def similar(a, b):
    """Jaccard overlap of the word sets of two names."""
    sa, sb = set(norm_name(a)), set(norm_name(b))
    return len(sa & sb) / len(sa | sb) if sa and sb else 0.0
