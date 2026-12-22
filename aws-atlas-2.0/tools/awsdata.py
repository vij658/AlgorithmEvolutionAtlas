# V2 · 2026-12-21 20:43 CST
"""Shared helpers for the AWS Atlas tools: paths, CSV load and save with version stamps, dates, safe arithmetic."""
import ast
import csv
import datetime
import math
import pathlib
import re

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent
DATA = ROOT / 'data'
try:
    import zoneinfo
    TZ = zoneinfo.ZoneInfo('America/Chicago')
except Exception:                      # no time zone database: fall back to UTC rather than fail
    TZ = datetime.timezone.utc

STAMP_RE = re.compile(r'V(\d+) · (\d{4}-\d{2}-\d{2}) (\d{2}:\d{2}) CST')
DATE_RE = re.compile(r'^\d{4}-\d{2}-\d{2}$')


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
    """Quoted passages of 16 words or more (rule 2)."""
    return [q for q in re.findall(r'"([^"]+)"', text or '') if words(q) >= 16]


def split_list(s):
    return [x.strip() for x in (s or '').split('|') if x.strip()]


def current_version(path):
    path = pathlib.Path(path)
    if not path.exists():
        return 0
    with open(path, encoding='utf-8') as f:
        m = STAMP_RE.search(f.readline())
    return int(m.group(1)) if m else 0


def load(name, optional=False):
    """Rows of data/NAME as dicts; comment lines (starting with #) are skipped."""
    path = DATA / name
    if not path.exists():
        if optional:
            return None
        raise FileNotFoundError(str(path))
    with open(path, encoding='utf-8', newline='') as f:
        lines = [ln for ln in f if ln.strip() and not ln.startswith('#')]
    return list(csv.DictReader(lines))


def save(name, header, rows, folder=None):
    """Write data/NAME (or FOLDER/NAME) with the next version stamp. Rows are dicts keyed by the header."""
    path = (folder or DATA) / name
    n = current_version(path) + 1
    with open(path, 'w', encoding='utf-8', newline='') as f:
        f.write('# ' + stamp_text(n) + '\n')
        w = csv.writer(f, lineterminator='\n')
        w.writerow(header)
        for r in rows:
            w.writerow([r.get(h, '') for h in header])
    return n


# ---- arithmetic for drills: numbers, names, + - * / ** %, and a few functions; nothing else ----
FUNCS = {'ceil': math.ceil, 'floor': math.floor, 'min': min, 'max': max, 'abs': abs, 'sqrt': math.sqrt,
         'ln': math.log, 'log10': math.log10, 'exp': math.exp}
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
