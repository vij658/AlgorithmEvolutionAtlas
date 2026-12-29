# V20 · 2026-12-28 22:19 CST
"""Atlas 2.0 book V2: Markdown chapters -> every Java and Python example is really run -> one PDF and one EPUB.

    python3 -I tools/build.py check              lint the sources (stamps, labels, links, words that must not appear)
    python3 -I tools/build.py run                compile and run every example, print the differences, stop on a failure
    python3 -I tools/build.py build [--only 00,01] [--name SAMPLE]    run + PDF + EPUB + epubcheck
    python3 -I tools/build.py html [--only ...]  only write the HTML (to look at it quickly)
    add  --book DIR  to build another book with the same engine: DIR holds chapters/, lib/, sources.csv, book.json

The source language (see README.md):
    @@part key "Title" colour            a part page          @@chapter key "Title" [colour]
    @@color name                         go on with a part's colour in a later chapter file
    @@axiom 7 divide "Divide with remainder" I-L0004 "one line"            (use - when there is no old id)
    @@block 1 digits "Digit extraction" I-L0027 "one line" needs=ax:divide,ax:repeat
    @@problem 3 2651 delayed "Calculate Delayed Arrival Time" "one line" stands=ax:add,ax:divide
    @@fig name args | caption          ::: fact|logic|story|breaks|peek|newjava|sym|try|later|keep ... :::
    ```java ex=ID  /  ```python ex=ID   a Java and a Python block with the same ex id make one example (run, with its output)
    //@borrow name   /   #@borrow name  copies a method from lib/snippets.md and says where it came from
"""
import argparse
import concurrent.futures as cf
import csv
import datetime
import hashlib
import html
import json
import os
import pathlib
import re
import shlex
import shutil
import subprocess
import sys
import uuid
import zipfile
from zoneinfo import ZoneInfo

ROOT = pathlib.Path(__file__).resolve().parent.parent      # the engine: tools/ and style/
BOOK = ROOT                                                # the content: chapters/, lib/, sources.csv (--book changes it)
ATLAS = ROOT.parent
sys.path.insert(0, str(ROOT / 'tools'))
import figs                                           # noqa: E402

WORK = pathlib.Path('/home/claude/atlas2-staging/book-v2-cache')
OUT = pathlib.Path('/home/claude/atlas2-staging/editions/book-v2')
CHROME = '/usr/bin/google-chrome'
EDITION = 2
VER = 'V' + str(EDITION)                     # the file version; main() sets it from --name
TITLE = 'The Axioms and Layer 1'
SUB = 'a book to read merrily, in Java and Python'
SHORT = 'Atlas 2.0 · Axioms and Layer 1'
LABELS = ('documented', 'independent', 'folklore', 'unknown')
KINDS = {'axiom': 'Axiom', 'block': 'Block', 'problem': 'Problem', 'shelf': 'Shelf M'}     # how a cross reference names a card
KICK = {'axiom': 'Axiom', 'block': 'Layer 1 block', 'problem': 'Problem', 'shelf': 'Maths shelf'}   # the small line above a title
PLURAL = [('axiom', 'axioms'), ('shelf', 'maths shelf cards'), ('block', 'Layer 1 blocks'), ('problem', 'problems')]
CHIP = 'Atlas id'
NEWCHIP = 'new in this edition'
NEWNOTE = 'New in this edition: no problem in the old list was filed under it yet.'
PROBLEMS_LABEL = 'Problems in this book'
NUMPREFIX = {'block': 'B', 'shelf': 'M'}                   # the letter in front of a card number in its round badge
STANDS = {'problem': 'Stands on', 'block': 'Built from'}   # the word before the list of cards a card stands on
BUILTINTO = 'Built into'                                   # the word before the list of blocks that use an axiom
USE_REGISTRY = True
COVER = (('The Axioms', 'and Layer 1'), 'read merrily · Java and Python')
BASE = 'Atlas-2.0_Axioms-and-Layer-1'
HIDDEN_NOTE = 'that compare each solution with a slow, obviously correct one'
BOXES = {                                              # kind: (label, css class)
    'fact': ('Fact · changes with the language or the machine', 'fact'),
    'logic': ('Logic · true in every language', 'logic'),
    'story': ('Story · how people came to need it', 'story'),
    'breaks': ('Breaks when', 'breaks'),
    'peek': ('Peek ahead', 'peek'),
    'newjava': ('New in Java', 'newjava'),
    'newpy': ('New in Python', 'newjava'),
    'sym': ('In symbols', 'sym'),
    'guess': ('Guess first', 'guess'),
    'answer': ('Your guess, answered', 'answer'),
    'try': ('Try it', 'try'),
    'later': ('Comes back later', 'later'),
    'keep': ('Keep in your head · derive the rest', 'keepbox'),
}
esc = html.escape


def clock():
    t = datetime.datetime.now(ZoneInfo('America/Chicago')) - datetime.timedelta(minutes=1)
    return t, t.strftime('%Y-%m-%d %H:%M') + (' CST' if not t.dst() else ' CDT')


# ---------------------------------------------------------------------------------------------------------------
# 1. reading the sources

class Item:
    def __init__(self, kind, **kw):
        self.kind = kind
        self.__dict__.update(kw)


class Card:
    def __init__(self, kind, **kw):
        self.kind, self.items, self.needs, self.stands = kind, [], [], []
        self.num = self.old = self.tag = self.lc = ''
        self.color = 'grey'
        self.__dict__.update(kw)

    @property
    def prefix(self):
        return {'axiom': 'ax', 'block': 'bl', 'problem': 'pr', 'chapter': 'ch', 'part': 'pt', 'shelf': 'sh'}[self.kind]

    @property
    def anchor(self):
        return f'{self.prefix}-{self.key}'

    @property
    def name(self):                                    # how a cross reference reads
        if self.kind not in KINDS:
            return self.title
        gap = '' if self.kind == 'shelf' else ' '
        return f'{KINDS[self.kind]}{gap}{self.num} · {self.title}'

    @property
    def plain(self):                                   # the same, with no middle dot, for code comments
        return self.name.replace(' · ', ' - ')


def attrs_of(text):
    out = {}
    for tok in shlex.split(text):
        if '=' in tok:
            k, v = tok.split('=', 1)
            out[k] = v
        else:
            out[tok] = True
    return out


def split_args(text):
    pos, kw = [], {}
    for tok in shlex.split(text):
        m = re.match(r'^([a-z]+)=(.*)$', tok)
        if m and m.group(1) in ('needs', 'stands'):
            kw[m.group(1)] = [x for x in m.group(2).split(',') if x]
        else:
            pos.append(tok)
    return pos, kw


def parse_file(path):
    lines = path.read_text(encoding='utf-8').split('\n')
    cards, cur, buf = [], None, []
    color = 'grey'

    def put(item):
        if cur is None:
            raise SystemExit(f'{path.name}: text before the first @@ card line')
        cur.items.append(item)

    def flush():
        if buf and any(x.strip() for x in buf):
            put(Item('md', text='\n'.join(buf)))
        buf.clear()
    i = 0
    while i < len(lines):
        ln = lines[i]
        if i == 0 and ln.startswith('<!--'):
            i += 1
            continue
        if ln.startswith('```'):
            flush()
            m = re.match(r'^```(\w*)\s*(.*)$', ln)
            code = []
            i += 1
            while not lines[i].startswith('```'):
                code.append(lines[i])
                i += 1
            put(Item('code', lang=m.group(1) or 'text', attrs=attrs_of(m.group(2)), text='\n'.join(code), file=path.name))
            i += 1
            continue
        if ln.startswith(':::') and ln.strip() != ':::':
            flush()
            m = re.match(r'^:::\s*(\w+)\s*(.*)$', ln)
            body = []
            i += 1
            while lines[i].strip() != ':::':
                body.append(lines[i])
                i += 1
            put(Item('box', box=m.group(1), attrs=attrs_of(m.group(2)), text='\n'.join(body)))
            i += 1
            continue
        if ln.startswith('@@'):
            flush()
            m = re.match(r'^@@(\w+)\s*(.*)$', ln)
            name, rest = m.group(1), m.group(2)
            if name == 'fig':
                spec, _, cap = rest.partition('|')
                toks = shlex.split(spec)
                put(Item('fig', name=toks[0], args=toks[1:], cap=cap.strip()))
            elif name == 'pagebreak':
                put(Item('pagebreak'))
            elif name == 'part':
                pos, _ = split_args(rest)
                color = pos[2] if len(pos) > 2 else color
                cur = Card('part', key=pos[0], title=pos[1], color=color, file=path.name)
                cards.append(cur)
            elif name == 'color':                      # keep a part's colour in a later file of the same part
                color = rest.strip() or color
            elif name == 'chapter':
                pos, _ = split_args(rest)
                cur = Card('chapter', key=pos[0], title=pos[1], color=pos[2] if len(pos) > 2 else 'grey', file=path.name)
                cards.append(cur)
            elif name in ('axiom', 'block'):
                pos, kw = split_args(rest)
                cur = Card(name, num=pos[0], key=pos[1], title=pos[2], old='' if pos[3] == '-' else pos[3], tag=pos[4],
                           needs=kw.get('needs', []), color=color, file=path.name)
                cards.append(cur)
            elif name == 'shelf':
                pos, _ = split_args(rest)
                cur = Card('shelf', num=pos[0], key=pos[1], title=pos[2], tag=pos[3], color=color, file=path.name)
                cards.append(cur)
            elif name == 'problem':
                pos, kw = split_args(rest)
                cur = Card('problem', num=pos[0], lc=pos[1], key=pos[2], title=pos[3], tag=pos[4], stands=kw.get('stands', []),
                           color='grey', file=path.name)
                cards.append(cur)
            else:
                raise SystemExit(f'{path.name}: unknown directive @@{name}')
            i += 1
            continue
        buf.append(ln)
        i += 1
    flush()
    return cards


def load_cards(only=None):
    cards = []
    for p in sorted((BOOK / 'chapters').glob('*.md')):
        if only and p.name[:2] not in only:
            continue
        cards += parse_file(p)
    return cards


def load_snippets(cards):
    path = BOOK / 'lib' / 'snippets.md'
    snips = {}
    if not path.exists():
        return snips
    lines = path.read_text(encoding='utf-8').split('\n')
    cur, i = None, 0
    while i < len(lines):
        ln = lines[i]
        m = re.match(r'^@@snippet\s+(\w+)\s+home=(\S+)', ln)
        if m:
            cur = snips.setdefault(m.group(1), {'home': m.group(2), 'java': '', 'python': ''})
        elif ln.startswith('```') and cur is not None:
            lang = ln[3:].strip().split()[0]
            code = []
            i += 1
            while not lines[i].startswith('```'):
                code.append(lines[i])
                i += 1
            cur[lang] = '\n'.join(code)
        i += 1
    return snips


def sources_table():
    path = BOOK / 'sources.csv'
    rows = {}
    if path.exists():
        lines = [x for x in path.read_text(encoding='utf-8').split('\n') if x and not x.startswith('#')]
        for r in csv.DictReader(lines):
            rows[r['key']] = r
    return rows


def registry_counts():
    """For every old idea id: how many problems of the whole Atlas stand on it, directly or through the blocks built on it.
    Read only: data/placements.csv (problem -> ideas) and data/ideas.csv (idea -> the ideas it is built from)."""
    pl, ic = ATLAS / 'data' / 'placements.csv', ATLAS / 'data' / 'ideas.csv'
    if not USE_REGISTRY or not (pl.exists() and ic.exists()):
        return {}
    needs = {r['idea_id']: [x for x in r['needs'].split('|') if x] for r in csv.DictReader(ic.open(encoding='utf-8'))}
    memo = {}

    def below(i, seen=()):
        if i in memo:
            return memo[i]
        out = {i}
        for p in needs.get(i, []):
            if p not in seen:
                out |= below(p, seen + (i,))
        memo[i] = out
        return out
    per, out = {}, {}
    for r in csv.DictReader(pl.open(encoding='utf-8')):
        per.setdefault(r['problem_id'], set()).add(r['idea_id'])
    for prob, ids in per.items():
        allids = set()
        for i in ids:
            allids |= below(i)
        for i in allids:
            out[i] = out.get(i, 0) + 1
    return out


# ---------------------------------------------------------------------------------------------------------------
# 2. the examples: borrow, run, compare

class Example:
    def __init__(self, id_, card):
        self.id, self.card = id_, card
        self.java = self.py = None                     # list of (text, copied) lines
        self.attrs = {}
        self.jout = self.pout = None

    @property
    def hidden(self):
        return bool(self.attrs.get('hidden'))


def expand(text, lang, snips, cards_by_key, card, seen=()):
    """Turn  //@borrow name  into the method itself, marked as copied. Returns a list of (line, copied)."""
    out = []
    pat = re.compile(r'^(\s*)(?://|#)\s*@borrow\s+(\w+)\s*$')
    for ln in text.split('\n'):
        m = pat.match(ln)
        if not m:
            out.append((ln, False))
            continue
        ind, name = m.group(1), m.group(2)
        if name not in snips or not snips[name].get(lang):
            raise SystemExit(f'@borrow {name}: no {lang} snippet in lib/snippets.md')
        if name in seen:
            raise SystemExit(f'@borrow {name}: borrowed twice or in a loop')
        home = cards_by_key.get(snips[name]['home'])
        if home is None:
            raise SystemExit(f'snippet {name}: home {snips[name]["home"]} is not a card')
        sub = expand(snips[name][lang], lang, snips, cards_by_key, card, seen + (name,))
        if home is not card:
            c = '//' if lang == 'java' else '#'
            out.append((f'{ind}{c} [copied from {home.plain}]', True))
            out += [((ind + t) if t.strip() else t, True) for t, _ in sub]
        else:
            out += [((ind + t) if t.strip() else t, False) for t, _ in sub]
    return out


def collect_examples(cards, snips):
    by_key = {f'{c.prefix}:{c.key}': c for c in cards}
    exs = {}
    for c in cards:
        for it in c.items:
            if it.kind != 'code' or 'ex' not in it.attrs:
                continue
            eid = it.attrs['ex']
            ex = exs.setdefault(eid, Example(eid, c))
            if ex.card is not c:
                raise SystemExit(f'example {eid} sits in two cards')
            ex.attrs.update({k: v for k, v in it.attrs.items() if k != 'ex'})
            lang = {'java': 'java', 'python': 'python', 'py': 'python'}.get(it.lang)
            if lang is None:
                raise SystemExit(f'example {eid}: language {it.lang}')
            lines = expand(it.text, lang, snips, by_key, c)
            if lang == 'java':
                ex.java = lines
            else:
                ex.py = lines
    return exs


def java_program(ex):
    text = '\n'.join(t for t, _ in ex.java)
    cls = 'Ex_' + re.sub(r'\W', '_', ex.id)
    imports = [x for x in text.split('\n') if x.startswith('import ')]
    body = '\n'.join(x for x in text.split('\n') if not x.startswith('import '))
    if re.search(r'^\s*(public\s+)?class\s+Main\b', body, re.M):
        return cls, '\n'.join(imports) + '\n' + re.sub(r'\bMain\b', cls, body)
    if re.search(r'^\s*(public\s+|private\s+)?static\s+[\w<>\[\],? ]+\s+\w+\s*\(|^\s*static\s+[\w<>\[\]]+\s+\w+\s*[=;]', body, re.M):
        return cls, '\n'.join(imports) + f'\npublic class {cls} {{\n{body}\n}}\n'
    return cls, '\n'.join(imports) + f'\npublic class {cls} {{\npublic static void main(String[] args) {{\n{body}\n}}\n}}\n'


def tidy(s):
    return '\n'.join(x.rstrip() for x in s.rstrip().split('\n'))


def run_all(exs, force=False):
    WORK.mkdir(parents=True, exist_ok=True)
    cache_path = WORK / 'results.json'
    cache = json.loads(cache_path.read_text()) if cache_path.exists() and not force else {}
    env = dict(os.environ)
    env.pop('JAVA_TOOL_OPTIONS', None)
    env.pop('_JAVA_OPTIONS', None)
    env['PYTHONHASHSEED'] = '0'
    jdir, cdir, pdir = WORK / 'java', WORK / 'classes', WORK / 'py'
    for d in (jdir, cdir, pdir):
        d.mkdir(exist_ok=True)
    todo_j, errors = [], []
    for ex in exs.values():
        if ex.java:
            cls, prog = java_program(ex)
            ex.jcls, ex.jprog = cls, prog
            ex.jkey = hashlib.sha1(('J' + str(ex.attrs.get('expect', '')) + prog).encode()).hexdigest()
            if ex.jkey in cache:
                ex.jout = cache[ex.jkey]
            else:
                todo_j.append(ex)
        if ex.py:
            text = '\n'.join(t for t, _ in ex.py)
            ex.pkey = hashlib.sha1(('P' + text).encode()).hexdigest()
            if ex.pkey in cache:
                ex.pout = cache[ex.pkey]
    # java: compile the changed ones together, then run each
    ce = [e for e in todo_j if e.attrs.get('expect') == 'compile-error']
    norm = [e for e in todo_j if e not in ce]
    for e in norm + ce:
        (jdir / (e.jcls + '.java')).write_text(e.jprog, encoding='utf-8')
    if norm:
        files = [str(jdir / (e.jcls + '.java')) for e in norm]
        r = subprocess.run(['javac', '-encoding', 'UTF-8', '-Xlint:none', '-d', str(cdir)] + files, capture_output=True, text=True, env=env)
        if r.returncode:
            for e in norm:                              # find which ones fail
                r1 = subprocess.run(['javac', '-encoding', 'UTF-8', '-Xlint:none', '-d', str(cdir), str(jdir / (e.jcls + '.java'))],
                                    capture_output=True, text=True, env=env)
                if r1.returncode:
                    errors.append(f'[java compile] example {e.id}:\n{r1.stderr[:1500]}')
    for e in ce:
        r = subprocess.run(['javac', '-encoding', 'UTF-8', '-Xlint:none', '-d', str(cdir), str(jdir / (e.jcls + '.java'))],
                           capture_output=True, text=True, env=env)
        if r.returncode == 0:
            errors.append(f'example {e.id}: expected a compile error and there was none')
        else:
            msg = r.stderr.replace(str(jdir) + '/', '').replace(e.jcls, 'Main')
            e.jout = tidy(msg)
            cache[e.jkey] = e.jout

    def run_java(e):
        r = subprocess.run(['java', '-Xshare:auto', '-XX:TieredStopAtLevel=1', '-XX:+UseSerialGC', '-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8',
                            '-cp', str(cdir), e.jcls], capture_output=True, text=True, env=env, timeout=60)
        return e, r

    def run_py(e):
        p = pdir / (re.sub(r'\W', '_', e.id) + '.py')
        p.write_text('\n'.join(t for t, _ in e.py) + '\n', encoding='utf-8')
        r = subprocess.run([sys.executable, '-I', '-X', 'utf8', str(p)], capture_output=True, text=True, env=env, timeout=60)
        return e, r
    jobs = [e for e in norm if e.jout is None and not any(x.startswith('[java compile] example ' + e.id + ':') for x in errors)]
    with cf.ThreadPoolExecutor(2) as pool:
        for e, r in pool.map(run_java, jobs):
            if r.returncode:
                errors.append(f'[java run] example {e.id} exit {r.returncode}:\n{r.stderr[:1200]}')
            else:
                e.jout = tidy(r.stdout)
                cache[e.jkey] = e.jout
        for e, r in pool.map(run_py, [e for e in exs.values() if e.py and e.pout is None]):
            if r.returncode:
                errors.append(f'[python run] example {e.id} exit {r.returncode}:\n{r.stderr[:1200]}')
            else:
                e.pout = tidy(r.stdout)
                cache[e.pkey] = e.pout
    cache_path.write_text(json.dumps(cache))
    for e in exs.values():
        if e.hidden:
            for lang, out in (('java', e.jout), ('python', e.pout)):
                if getattr(e, 'java' if lang == 'java' else 'py') and (out is None or out.split('\n')[-1] != 'OK'):
                    errors.append(f'[hidden check] example {e.id} ({lang}) did not end with OK: {str(out)[-200:]}')
    return errors


def diff_report(exs):
    rows = []
    for e in exs.values():
        if e.hidden or not (e.java and e.py) or e.jout is None or e.pout is None:
            continue
        same = e.jout == e.pout
        flag = bool(e.attrs.get('diff'))
        if same == flag:
            rows.append(f'  {"flagged diff but same" if same else "DIFFERENT, not flagged"}: {e.id}')
    return rows


# ---------------------------------------------------------------------------------------------------------------
# 3. HTML

from markdown import Markdown                           # noqa: E402
from pygments import highlight                          # noqa: E402
from pygments.formatters import HtmlFormatter           # noqa: E402
from pygments.lexers import JavaLexer, PythonLexer, TextLexer  # noqa: E402

MD = Markdown(extensions=['tables', 'sane_lists', 'smarty'], output_format='html')
FMT = HtmlFormatter(nowrap=True, classprefix='tok-')


def clean_javac(msg):
    """Show a compiler message the way a reader needs it: no JVM chatter, no file name, no error count."""
    out = []
    for line in msg.split('\n'):
        if line.startswith('Picked up'):
            continue
        line = re.sub(r'^Main\.java:\d+: ', '', line)
        if re.fullmatch(r'\d+ errors?', line.strip()):
            continue
        out.append(line)
    return '\n'.join(out).strip('\n')


def md(text):
    MD.reset()
    out = MD.convert(text)

    def small_table(m):                                   # short tables stay on one page; long ones may break
        text = re.sub(r'<[^>]+>', '', m.group(1))             # a table with many words in it may break too
        return '<table class="keep">' + m.group(1) + '</table>' if m.group(1).count('<tr>') <= 14 and len(text) <= 1500 else m.group(0)
    out = re.sub(r'<table>(.*?)</table>', small_table, out, flags=re.S)
    return re.sub(r'<p>In symbols:\s*', '<p class="sy"><span class="syl">In symbols</span> ', out)


class Ctx:
    def __init__(self, cards, exs, target, pages=None, sources=None, counts=None):
        self.cards, self.exs, self.target, self.pages = cards, exs, target, pages or {}
        self.by = {f'{c.prefix}:{c.key}': c for c in cards}
        self.sources, self.counts = sources or {}, counts or {}
        self.figs, self.figcount = [], 0                # (filename, svg) for the epub
        self.used_by = {}
        for c in cards:
            for s in c.stands + c.needs:
                self.used_by.setdefault(s, []).append(c)


def xref(ctx, key, text=None):
    c = ctx.by.get(key)
    if c is None:
        return esc(text or key) if ctx.partial else f'<span class="xref">[missing {esc(key)}]</span>'
    label = esc(text) if text else esc(c.name)
    pg = ''
    if ctx.target == 'pdf' and not text:
        pg = f'<span class="pg">, p. {ctx.pages.get(c.anchor, "000")}</span>'
    return f'<a class="xref" href="#{c.anchor}">{label}</a>{pg}'


Ctx.partial = False


def refs(text, ctx):
    return re.sub(r'\[\[(ax|bl|pr|ch):([\w-]+)(?:\|([^\]]*))?\]\]',
                  lambda m: xref(ctx, f'{m.group(1)}:{m.group(2)}', m.group(3)), text)


def chunks_of(run, minlines=8):
    """Split lines at blank lines into chunks of at least minlines lines (the blank lines stay at the end of a chunk)."""
    out, cur, prev_blank = [], [], False
    for t in run:
        blank = not t.strip()
        if not blank and prev_blank and len(cur) >= minlines:
            out.append(cur)
            cur = []
        cur.append(t)
        prev_blank = blank
    if cur:
        out.append(cur)
    if len(out) > 1 and len(out[-1]) < 4:                   # no tiny last chunk
        last = out.pop()
        out[-1] = out[-1] + last
    return out


def hl(lines, lexer, chunk=False):
    """Lines of (text, copied) -> a few <pre> blocks; copied lines are grouped into their own tinted block.
    With chunk=True a long untinted run is cut at blank lines into several <pre> blocks, so that the PDF may start a
    new page between two functions but never in the middle of one."""
    out, run, cur = [], [], None

    def block(texts, cls):
        code = '\n'.join(highlight(t if t.strip() else ' ', lexer, FMT).rstrip('\n') for t in texts)
        return f'<pre class="{cls}">{code}</pre>'

    seq = lines + [('', None)]
    for k, (text, copied) in enumerate(seq):
        if copied != cur and run:
            if cur or not chunk or len(run) < 20:
                tiny = not cur and len(run) < 4 and k < len(seq) - 1    # a short lead-in line: keep it with what follows
                out.append(block(run, "cp" if cur else "pl tiny" if tiny else "pl"))
            else:
                parts = chunks_of(run)
                assert [t for part in parts for t in part] == run, 'chunking lost or repeated a line'
                for i, part in enumerate(parts):
                    pos = '' if len(parts) == 1 else ' chf' if i == 0 else ' chl' if i == len(parts) - 1 else ' chm'
                    out.append(block(part, 'pl' + pos))
            run = []
        cur = copied
        run.append(text)
    return ''.join(out)


def code_block(label, cls, lines, lexer, chunk=False):
    return f'<div class="code {cls}"><div class="bar">{label}</div>{hl(lines, lexer, chunk)}</div>'


def render_example(ex, ctx):
    parts = []
    if ex.java:
        parts.append(code_block('Java', 'java', ex.java, JavaLexer(), True))
    if ex.py:
        parts.append(code_block('Python', 'py', ex.py, PythonLexer(), True))
    if ex.hidden:
        return ''
    ce = ex.attrs.get('expect') == 'compile-error'
    if ex.java and ex.py and ex.jout is not None and ex.pout is not None and not ce:
        if ex.jout == ex.pout:
            parts.append(f'<div class="out"><div class="bar">Output · the same in Java and Python</div><pre>{esc(clean_javac(ex.jout))}</pre></div>')
        else:
            parts.append(f'<div class="out"><div class="bar">Java prints</div><pre>{esc(clean_javac(ex.jout))}</pre></div>')
            parts.append(f'<div class="out"><div class="bar">Python prints</div><pre>{esc(ex.pout)}</pre></div>')
    elif ce:
        parts.append(f'<div class="out"><div class="bar">The Java compiler refuses this</div><pre>{esc(clean_javac(ex.jout))}</pre></div>')
        if ex.py and ex.pout is not None:
            parts.append(f'<div class="out"><div class="bar">Python prints</div><pre>{esc(ex.pout)}</pre></div>')
    else:
        o = ex.jout if ex.java else ex.pout
        parts.append(f'<div class="out"><div class="bar">Output</div><pre>{esc(o or "")}</pre></div>')
    n = sum(len(x) for x in (ex.java or [], ex.py or []))
    return f'<div class="ex{" long" if n > 34 else ""}" id="ex-{esc(ex.id)}">{"".join(parts)}</div>'


def render_fig(it, ctx):
    svg, alt = figs.make(it.name, it.args)
    cap = f'<figcaption>{md(refs(it.cap, ctx))[3:-4] if it.cap else esc(alt)}</figcaption>'
    if ctx.target == 'pdf':
        return f'<figure>{svg}{cap}</figure>'
    ctx.figcount += 1
    fn = f'fig{ctx.figcount:03d}.png'
    ctx.figs.append((fn, svg))
    return f'<figure><img class="fig" src="figs/{fn}" alt="{esc(alt)}"/>{cap}</figure>'


def render_box(it, ctx):
    label, css = BOXES[it.box]
    if it.attrs.get('title') and it.attrs['title'] is not True:
        label = it.attrs['title']
    extra = ''
    if it.box == 'story':
        lab = it.attrs.get('label')
        if lab not in LABELS:
            raise SystemExit(f'story box needs label=documented|independent|folklore|unknown (got {lab})')
        src = it.attrs.get('src')
        if lab in ('documented', 'independent'):
            rows = []
            for key in (src or '').split(','):
                row = ctx.sources.get(key.strip())
                if row is None:
                    raise SystemExit(f'story box: src={key} is not in sources.csv')
                rows.append(row)
            extra = f'<div class="src">{lab} · {"sources" if len(rows) > 1 else "source"}: ' + '; '.join(esc(r["name"]) for r in rows) + '</div>'
        else:
            extra = f'<div class="src">{lab}</div>'
    elif it.attrs.get('src'):
        rows = []
        for key in it.attrs['src'].split(','):
            row = ctx.sources.get(key.strip())
            if row is None:
                raise SystemExit(f'box: src={key} is not in sources.csv')
            rows.append(row)
        extra = f'<div class="src">{"sources" if len(rows) > 1 else "source"}: ' + '; '.join(esc(r["name"]) for r in rows) + '</div>'
    inner = md(refs(it.text, ctx))
    if it.box == 'sym':
        inner = f'<div class="body">{inner}</div>'
    return f'<div class="box {css}"><span class="lab">{esc(label)}</span>{inner}{extra}</div>'


def render_items(card, ctx):
    out, done = [], set()
    brk = False
    for it in card.items:
        if it.kind == 'pagebreak':
            brk = True                                # the next thing drawn starts a new page (PDF only)
            continue
        before = len(out)
        if it.kind == 'md':
            out.append(md(refs(it.text, ctx)))
        elif it.kind == 'box':
            out.append(render_box(it, ctx))
        elif it.kind == 'fig':
            out.append(render_fig(it, ctx))
        elif it.kind == 'code':
            eid = it.attrs.get('ex')
            if eid:
                if eid not in done:
                    done.add(eid)
                    out.append(render_example(ctx.exs[eid], ctx))
            else:
                lexer = {'java': JavaLexer(), 'python': PythonLexer()}.get(it.lang, TextLexer())
                lines = [(x, False) for x in it.text.split('\n')]
                lab = {'java': 'Java', 'python': 'Python'}.get(it.lang, '')
                out.append(f'<div class="code {"java" if it.lang == "java" else "py" if it.lang == "python" else ""}">'
                           f'{f"<div class=bar>{lab}</div>" if lab else ""}{hl(lines, lexer)}</div>')
        if brk and len(out) > before:
            out[before] = f'<div class="pb">{out[before]}</div>'
            brk = False
    return ''.join(out)


def used_by_html(card, ctx):
    users = ctx.used_by.get(f'{card.prefix}:{card.key}', [])
    bits = []
    blocks = [u for u in users if u.kind == 'block']
    probs = [u for u in users if u.kind == 'problem']
    if blocks:
        bits.append(BUILTINTO + ': ' + '; '.join(xref(ctx, f'bl:{u.key}') for u in blocks))
    if probs:
        bits.append(PROBLEMS_LABEL + ': ' + '; '.join(xref(ctx, f'pr:{u.key}') for u in probs))
    if card.old and card.old in ctx.counts:
        bits.append(f'Across the whole Atlas, {ctx.counts[card.old]:,} problems stand on this idea, directly or through blocks built on it.')
    if not card.old and card.kind in ('axiom', 'block') and NEWNOTE:
        bits.append(NEWNOTE)
    return f'<div class="usedby">{"<br/>".join(bits)}</div>' if bits and card.kind in ('axiom', 'block') else ''


def stands_html(card, ctx):
    keys = card.stands or card.needs
    if not keys:
        return ''
    word = STANDS.get(card.kind, 'Built from')
    return f'<div class="stands"><b>{word}:</b> ' + '; '.join(xref(ctx, k) for k in keys) + '</div>'


def render_card(card, ctx, group_names):
    if card.kind == 'part':
        mine = []
        for c in ctx.cards[ctx.cards.index(card) + 1:]:
            if c.kind in ('part', 'chapter') and c.key != card.key:
                break
            mine.append(c)
        pg = (lambda c: f'<span class="pg">{ctx.pages.get(c.anchor, "000")}</span>') if ctx.target == 'pdf' else (lambda c: '')
        rows = ''.join(f'<li><a href="#{c.anchor}"><span class="tt">{esc(c.name)}</span>{pg(c)}</a></li>' for c in mine)
        return (f'<section class="part c-{card.color}" id="{card.anchor}"><div class="big">Part</div>'
                f'<h1>{esc(card.title)}</h1>{render_items(card, ctx)}<div class="partlist"><ol>{rows}</ol></div></section>')
    if card.kind == 'chapter':
        return f'<section class="chapter c-{card.color}" id="{card.anchor}"><h1>{esc(card.title)}</h1>{render_items(card, ctx)}</section>'
    chip = f'<span class="chip">{esc(CHIP)} {esc(card.old)}</span>' if card.old else (f'<span class="chip">{esc(NEWCHIP)}</span>' if NEWCHIP else '')
    if card.kind == 'problem':
        chip = f'<span class="chip">LeetCode {esc(card.lc)}</span>'
    if card.kind == 'shelf':
        chip = '<span class="chip">the maths under the code</span>'
    kick = f'{KICK[card.kind]} {esc(str(card.num))} · {esc(group_names.get(id(card), ""))}'.rstrip(' ·')
    if card.kind == 'shelf':
        kick = KICK['shelf']
    wide = ' wide' if card.kind != 'axiom' or len(str(card.num)) > 2 else ''
    num = esc(NUMPREFIX.get(card.kind, '') + str(card.num))
    if card.kind in ('block', 'problem', 'shelf'):
        wide = ' wide'
    return (f'<section class="card {card.kind} c-{card.color}" id="{card.anchor}">'
            f'<header class="cardhead">{chip}<div class="num{wide}">{num}</div><div class="kicker">{kick}</div>'
            f'<h2>{esc(card.title)}</h2><p class="tag">{esc(card.tag)}</p></header>'
            f'{stands_html(card, ctx)}{render_items(card, ctx)}{used_by_html(card, ctx)}</section>')


def group_names_of(cards):
    names, cur = {}, ''
    for c in cards:
        if c.kind == 'part':
            cur = c.title
        elif c.kind in ('axiom', 'block'):
            names[id(c)] = cur
        elif c.kind == 'problem':
            names[id(c)] = ''
    return names


def toc_tree(cards):
    tree, part = [], None
    for c in cards:
        if c.kind == 'part':
            part = {'c': c, 'k': []}
            tree.append(part)
        elif c.kind == 'chapter' and c.key not in ('title',):
            tree.append({'c': c, 'k': []})
            part = None
        elif part is not None:
            part['k'].append(c)
        else:
            tree.append({'c': c, 'k': []})
    return tree


def toc_html(tree, ctx, pdf):
    def pg(c):
        return f'<span class="pg">{ctx.pages.get(c.anchor, "000")}</span>' if pdf else ''
    out = ['<h1>Contents</h1><ol>']
    for node in tree:
        c = node['c']
        out.append(f'<li class="partrow"><a href="#{c.anchor}"><span class="tt">{esc(c.title if c.kind != "axiom" else c.name)}</span>{pg(c)}</a>')
        if node['k']:
            out.append('<ol>')
            for k in node['k']:
                out.append(f'<li><a href="#{k.anchor}"><span class="tt">{esc(k.name)}</span>{pg(k)}</a></li>')
            out.append('</ol>')
        out.append('</li>')
    out.append('</ol>')
    return f'<section class="toc" id="contents">{"".join(out)}</section>'


def title_html(stamp, summary):
    bands = ''.join(f'<div class="band" style="background:{c};width:{w}%;margin-left:{(100 - w) / 2}%"></div>'
                    for c, w in (('#e08a2e', 30), ('#4f8fe0', 44), ('#5fb43c', 58), ('#c25aae', 72), ('#35b0a3', 86), ('#8a6ad8', 100)))
    return (f'<section class="titlepage" id="titlepage"><h1>{esc(TITLE)}</h1><p class="sub">{esc(SUB)}</p>{bands}'
            f'<p class="ver">Atlas 2.0 · {VER} · {esc(stamp)}</p>'
            f'<p class="small">{esc(summary)}</p></section>')


def colophon_html(stamp, exs, java_v, py_v, notes):
    nj = sum(1 for e in exs.values() if e.java and not e.hidden)
    npy = sum(1 for e in exs.values() if e.py and not e.hidden)
    nh = sum(1 for e in exs.values() if e.hidden)
    return (f'<section class="chapter" id="colophon"><h1>How this book was checked</h1>'
            f'<p>Every program shown with an output was compiled and run by the build that made this file ({esc(stamp)}): '
            f'{nj} Java programs and {npy} Python programs, plus {nh} hidden checks {HIDDEN_NOTE}. '
            f'The output you read is what the machine printed, not what anyone typed. Java: {esc(java_v)}. Python: {esc(py_v)}.</p>'
            f'{notes}</section>')


# ---------------------------------------------------------------------------------------------------------------
# 4. the whole document

def stylesheet(target):
    css = (ROOT / 'style' / 'book.css').read_text(encoding='utf-8')
    css += (ROOT / 'style' / ('pdf.css' if target == 'pdf' else 'epub.css')).read_text(encoding='utf-8')
    extra = BOOK / 'style' / 'extra.css'
    if BOOK != ROOT and extra.exists():
        css += extra.read_text(encoding='utf-8')
    return css


def build_body(cards, exs, target, pages, sources, counts, partial, stamp):
    ctx = Ctx(cards, exs, target, pages, sources, counts)
    ctx.partial = partial
    names = group_names_of(cards)
    return ctx, names


def pdf_html(cards, exs, pages, sources, counts, partial, stamp, summary, back):
    ctx, names = build_body(cards, exs, 'pdf', pages, sources, counts, partial, stamp)
    tree = toc_tree(cards)
    first = [c for c in cards if c.kind == 'chapter' and c.key in ('how',)]
    body = [title_html(stamp, summary)]
    body.append(toc_html(tree, ctx, True))
    for c in cards:
        body.append(render_card(c, ctx, names))
    body.append(back(ctx))
    hidden = '<div style="display:none">' + ''.join(f'<a href="#{c.anchor}">.</a>' for c in cards) + '<a href="#colophon">.</a><a href="#contents">.</a></div>'
    return (f'<!DOCTYPE html>\n<!-- {VER} · {stamp} -->\n<html lang="en"><head><meta charset="utf-8"/>'
            f'<title>{esc(TITLE)}: {esc(SUB)} ({VER})</title><style>{stylesheet("pdf")}</style></head><body>{hidden}{"".join(body)}</body></html>\n'), ctx


# ---------------------------------------------------------------------------------------------------------------
# 5. the PDF

# A code pane taller than this (CSS pixels; the text area of a page is 9.5 in = 912 px) cannot share a page with the
# sentence or note that introduces it. Such an example gets the class "tall", and the print style then lets the
# lead-in stay behind instead of forcing the pane to split. Any example taller than two fifths of a page is also
# marked "long", so that it may split between its Java pane, its Python pane and its output.
MARK_TALL_JS = """() => {
  const page = 9.5 * 96;
  document.querySelectorAll('.ex').forEach(ex => {
    for (const p of ex.querySelectorAll('.code')) {
      if (p.getBoundingClientRect().height > 0.85 * page) { ex.classList.add('tall'); break; }
    }
    /* an example that takes more than two fifths of a page may split between its panes */
    if (ex.getBoundingClientRect().height > 0.4 * page) { ex.classList.add('long'); }
  });
}"""


def render_pdf(html_path, pdf_path, stamp):
    from playwright.sync_api import sync_playwright
    style = "font:7pt 'Fira Sans','DejaVu Sans',sans-serif;color:#555;width:100%;padding:0 .55in;"
    head = f'<div style="{style}display:flex;justify-content:space-between"><span>{esc(SHORT)}</span><span>{VER} · {esc(stamp)}</span></div>'
    foot = f'<div style="{style}text-align:center;font-size:8pt"><span class="pageNumber"></span></div>'
    with sync_playwright() as p:
        b = p.chromium.launch(args=['--no-sandbox'], executable_path=CHROME)
        pg = b.new_page(viewport={'width': 662, 'height': 912})   # the text width of a page: 6.9 in
        pg.emulate_media(media='print')
        pg.goto('file://' + str(html_path), wait_until='load', timeout=0)
        pg.evaluate(MARK_TALL_JS)
        pg.pdf(path=str(pdf_path), width='8in', height='10.65in', print_background=True, display_header_footer=True,
               header_template=head, footer_template=foot, tagged=False,
               margin={'top': '0.55in', 'bottom': '0.6in', 'left': '0.55in', 'right': '0.55in'})
        b.close()


def page_map(pdf_path):
    """Map each named destination (an anchor id) to its page number, read from the PDF Chrome wrote."""
    import pikepdf
    out = {}
    with pikepdf.open(pdf_path) as pdf:
        pages = {pg.objgen: i + 1 for i, pg in enumerate(pdf.pages)}
        raw = {}
        dests = pdf.Root.get('/Dests')                       # Chrome: a dictionary in the catalogue
        if dests is not None:
            for k in dests.keys():
                raw[str(k).lstrip('/')] = dests[k]

        def walk(node):                                       # other writers: a name tree
            if '/Names' in node:
                arr = node['/Names']
                for i in range(0, len(arr), 2):
                    raw[str(arr[i])] = arr[i + 1]
            for kid in node.get('/Kids', []):
                walk(kid)
        names = pdf.Root.get('/Names')
        if names is not None and '/Dests' in names:
            walk(names['/Dests'])
        for name, d in raw.items():
            if isinstance(d, pikepdf.Dictionary):
                d = d['/D']
            try:
                out[name] = pages[d[0].objgen]
            except Exception:
                pass
    return out


def outline_and_info(pdf_path, tree, pages, stamp):
    import pikepdf
    from pikepdf import OutlineItem
    with pikepdf.open(pdf_path, allow_overwriting_input=True) as pdf:
        with pdf.open_outline() as o:
            o.root.append(OutlineItem('Title page', 0))
            if 'contents' in pages:
                o.root.append(OutlineItem('Contents', pages['contents'] - 1))
            for node in tree:
                c = node['c']
                if c.anchor not in pages:
                    continue
                item = OutlineItem(c.title if c.kind != 'axiom' else c.name, pages[c.anchor] - 1)
                for k in node['k']:
                    if k.anchor in pages:
                        item.children.append(OutlineItem(k.name, pages[k.anchor] - 1))
                o.root.append(item)
            if 'colophon' in pages:
                o.root.append(OutlineItem('How this book was checked', pages['colophon'] - 1))
        pdf.docinfo['/Title'] = f'{TITLE}: {SUB} ({VER})'
        pdf.docinfo['/Subject'] = f'{VER} · {stamp}'
        pdf.docinfo['/Author'] = 'Algorithm Evolution Atlas'
        pdf.save(pdf_path)


# ---------------------------------------------------------------------------------------------------------------
# 6. the EPUB

def to_xhtml(fragment):
    from lxml import etree, html as lh
    root = lh.fragment_fromstring(fragment, create_parent='div')
    return ''.join(etree.tostring(ch, encoding='unicode', method='xml') for ch in root) if len(root) else ''


def png_of(svg, path):
    p = path.with_suffix('.svg')
    p.write_text(svg, encoding='utf-8')
    subprocess.run(['rsvg-convert', '-z', '3', '-b', 'white', '-o', str(path), str(p)], check=True)
    p.unlink()


def cover_png(path, stamp):
    from PIL import Image, ImageDraw, ImageFont

    def font(name, size):
        try:
            f = subprocess.run(['fc-match', '-f', '%{file}', name], capture_output=True, text=True).stdout
            return ImageFont.truetype(f, size)
        except Exception:
            return ImageFont.load_default()
    W, H = 1200, 1800
    im = Image.new('RGB', (W, H), (250, 248, 242))
    d = ImageDraw.Draw(im)
    cols = [(232, 185, 122), (143, 180, 232), (159, 207, 134), (217, 154, 208), (124, 203, 194), (183, 162, 230)]
    for n, c in enumerate(cols):
        wd = 360 + n * 110
        d.rounded_rectangle([(W - wd) // 2, 1280 - n * 78, (W + wd) // 2, 1280 - n * 78 + 62], radius=16, fill=c, outline=(40, 40, 40), width=3)
    big, mid, small = font('Fira Sans:bold', 110), font('Fira Sans', 58), font('Fira Sans:bold', 50)
    y = 250
    for line in COVER[0]:
        w = d.textlength(line, font=big)
        d.text(((W - w) / 2, y), line, font=big, fill=(28, 36, 48))
        y += 140
    for text, yy, f in ((COVER[1], y + 30, mid), (f'{VER}', 1480, big), (stamp, 1630, small)):
        w = d.textlength(text, font=f)
        d.text(((W - w) / 2, yy), text, font=f, fill=(28, 36, 48))
    im.save(path)


def write_epub(path, cards, exs, sources, counts, partial, stamp, summary, back, uid, now):
    mark = f'<!-- {VER} · {stamp} -->'
    ctx = Ctx(cards, exs, 'epub', {}, sources, counts)
    ctx.partial = partial
    names = group_names_of(cards)
    tree = toc_tree(cards)
    docs, order = {}, []                                # name -> xhtml text ; spine
    where = {}                                          # anchor -> doc name

    def page(name, title, body_xml, cls=''):
        docs[name] = (f'<?xml version="1.0" encoding="utf-8"?>\n<!DOCTYPE html>\n{mark}\n'
                      '<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops" lang="en" xml:lang="en">'
                      f'<head><meta charset="utf-8"/><title>{esc(title)}</title><link rel="stylesheet" type="text/css" href="style.css"/></head>'
                      f'<body class="{cls}">{body_xml}</body></html>\n')
        order.append(name)
    page('title.xhtml', TITLE, to_xhtml(title_html(stamp, summary)))
    by_file = {}
    for c in cards:
        by_file.setdefault(c.file, []).append(c)
    for fi, (fn, cs) in enumerate(by_file.items()):
        name = f'text{fi + 1:02d}.xhtml'
        for c in cs:
            where[c.anchor] = name
        page(name, cs[0].title, to_xhtml(''.join(render_card(c, ctx, names) for c in cs)))
    where['colophon'] = 'colophon.xhtml'
    page('colophon.xhtml', 'How this book was checked', to_xhtml(back(ctx)))
    # make links point at files
    for name in list(docs):
        s = docs[name]
        s = re.sub(r'href="#([\w-]+)"', lambda m: f'href="{where.get(m.group(1), name)}#{m.group(1)}"' if m.group(1) in where and where[m.group(1)] != name
                   else f'href="#{m.group(1)}"', s)
        docs[name] = s
    link = lambda a: f'{where[a]}#{a}'                  # noqa: E731
    navlis = ''.join(
        f'<li><a href="{link(n["c"].anchor)}">{esc(n["c"].title if n["c"].kind != "axiom" else n["c"].name)}</a>'
        + (('<ol>' + ''.join(f'<li><a href="{link(k.anchor)}">{esc(k.name)}</a></li>' for k in n['k']) + '</ol>') if n['k'] else '') + '</li>'
        for n in tree)
    nav = ('<?xml version="1.0" encoding="utf-8"?>\n<!DOCTYPE html>\n' + mark + '\n'
           '<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops" lang="en" xml:lang="en"><head><meta charset="utf-8"/>'
           '<title>Contents</title><link rel="stylesheet" type="text/css" href="style.css"/></head><body class="toc">'
           f'<nav epub:type="toc" id="toc"><h1>Contents</h1><ol><li><a href="title.xhtml">Title page</a></li>{navlis}'
           '<li><a href="colophon.xhtml">How this book was checked</a></li></ol></nav>'
           f'<nav epub:type="landmarks" hidden="hidden"><ol><li><a epub:type="bodymatter" href="{order[1]}">Start</a></li></ol></nav></body></html>\n')
    cnt = [1]                                           # 1 is the title page

    def ncx_points(nodes):
        out = []
        for n in nodes:
            cnt[0] += 1
            mine = cnt[0]
            c = n['c']
            kids = ncx_points([{'c': k, 'k': []} for k in n['k']]) if n['k'] else []
            out.append(f'<navPoint id="n{mine}" playOrder="{mine}"><navLabel><text>{esc(c.title if c.kind != "axiom" else c.name)}</text></navLabel>'
                       f'<content src="{link(c.anchor)}"/>{"".join(kids)}</navPoint>')
        return out
    ncx = ('<?xml version="1.0" encoding="utf-8"?>\n' + mark + '\n<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">'
           f'<head><meta name="dtb:uid" content="{uid}"/><meta name="dtb:depth" content="2"/><meta name="dtb:totalPageCount" content="0"/>'
           '<meta name="dtb:maxPageNumber" content="0"/></head>'
           f'<docTitle><text>{esc(TITLE)} ({VER})</text></docTitle><navMap>'
           '<navPoint id="n1" playOrder="1"><navLabel><text>Title page</text></navLabel><content src="title.xhtml"/></navPoint>'
           + ''.join(ncx_points(tree)) + '</navMap></ncx>\n')
    cover_png(WORK / 'cover.png', stamp)
    fonts = {'fonts/DejaVuSansMono.ttf': '/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf',
             'fonts/DejaVuSansMono-Bold.ttf': '/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf',
             'fonts/DejaVuSerif.ttf': '/usr/share/fonts/truetype/dejavu/DejaVuSerif.ttf'}
    items = [('nav', 'nav.xhtml', 'application/xhtml+xml', ' properties="nav"'), ('ncx', 'toc.ncx', 'application/x-dtbncx+xml', ''),
             ('css', 'style.css', 'text/css', ''), ('cover-image', 'cover.png', 'image/png', ' properties="cover-image"')]
    items += [(f'f{i}', h, 'font/ttf', '') for i, h in enumerate(fonts)]
    items += [(f'g{i}', f'figs/{fn}', 'image/png', '') for i, (fn, _) in enumerate(ctx.figs)]
    items += [(f'c{i}', n, 'application/xhtml+xml', '') for i, n in enumerate(order)]
    opf = ('<?xml version="1.0" encoding="utf-8"?>\n' + mark + '\n'
           '<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="bookid" xml:lang="en">'
           '<metadata xmlns:dc="http://purl.org/dc/elements/1.1/">'
           f'<dc:identifier id="bookid">{uid}</dc:identifier><dc:title>{esc(TITLE)}: {esc(SUB)} ({VER})</dc:title>'
           f'<dc:creator>Algorithm Evolution Atlas</dc:creator><dc:language>en</dc:language><dc:date>{now.strftime("%Y-%m-%d")}</dc:date>'
           f'<dc:description>{VER} · {esc(stamp)}</dc:description>'
           f'<meta property="dcterms:modified">{now.astimezone(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")}</meta>'
           '<meta name="cover" content="cover-image"/></metadata><manifest>'
           + ''.join(f'<item id="{i}" href="{h}" media-type="{m}"{p}/>' for i, h, m, p in items)
           + '</manifest><spine toc="ncx">' + ''.join(f'<itemref idref="c{i}"/>' for i in range(len(order))) + '</spine></package>\n')
    container = ('<?xml version="1.0" encoding="utf-8"?>\n<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">'
                 '<rootfiles><rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/></rootfiles></container>\n')
    t = now.timetuple()[:6]
    figdir = WORK / 'figs'
    figdir.mkdir(exist_ok=True)
    with zipfile.ZipFile(path, 'w') as z:
        zi = zipfile.ZipInfo('mimetype', date_time=t)
        z.writestr(zi, 'application/epub+zip', compress_type=zipfile.ZIP_STORED)
        z.writestr(zipfile.ZipInfo('META-INF/container.xml', date_time=t), container, compress_type=zipfile.ZIP_DEFLATED)
        z.writestr(zipfile.ZipInfo('OEBPS/content.opf', date_time=t), opf, compress_type=zipfile.ZIP_DEFLATED)
        z.writestr(zipfile.ZipInfo('OEBPS/nav.xhtml', date_time=t), nav, compress_type=zipfile.ZIP_DEFLATED)
        z.writestr(zipfile.ZipInfo('OEBPS/toc.ncx', date_time=t), ncx, compress_type=zipfile.ZIP_DEFLATED)
        z.writestr(zipfile.ZipInfo('OEBPS/style.css', date_time=t), f'/* {VER} · {stamp} */\n' + stylesheet('epub'), compress_type=zipfile.ZIP_DEFLATED)
        z.writestr(zipfile.ZipInfo('OEBPS/cover.png', date_time=t), (WORK / 'cover.png').read_bytes(), compress_type=zipfile.ZIP_DEFLATED)
        for h, src in fonts.items():
            z.writestr(zipfile.ZipInfo('OEBPS/' + h, date_time=t), pathlib.Path(src).read_bytes(), compress_type=zipfile.ZIP_DEFLATED)
        for fn, svg in ctx.figs:
            png_of(svg, figdir / fn)
            z.writestr(zipfile.ZipInfo(f'OEBPS/figs/{fn}', date_time=t), (figdir / fn).read_bytes(), compress_type=zipfile.ZIP_DEFLATED)
        for name, s in docs.items():
            z.writestr(zipfile.ZipInfo('OEBPS/' + name, date_time=t), s, compress_type=zipfile.ZIP_DEFLATED)
    return len(order)


# ---------------------------------------------------------------------------------------------------------------
# 7. checks and the command line

def lint(cards, snips, exs, sources):
    bad = []
    keys = {}
    for c in cards:
        k = f'{c.prefix}:{c.key}'
        if k in keys:
            bad.append(f'two cards share the key {k}')
        keys[k] = c
    for p in sorted((BOOK / 'chapters').glob('*.md')) + [BOOK / 'lib' / 'snippets.md', BOOK / 'sources.csv', BOOK / 'README.md']:
        if not p.exists():
            continue
        text = p.read_text(encoding='utf-8')
        first = text.split('\n')[0]
        if not re.match(r'^(<!-- |# )V\d+ · \d{4}-\d\d-\d\d \d\d:\d\d C[SD]T', first):
            bad.append(f'{p.name}: no stamp on the first line')
        if p.suffix == '.md' and ('http' in text.lower() or 'www.' in text.lower()) and p.name != 'README.md':
            bad.append(f'{p.name}: a web address in the text (they belong in sources.csv)')
        if '$' in text:
            bad.append(f'{p.name}: a dollar sign')
    for c in cards:
        for k in c.stands + c.needs:
            if k not in keys:
                bad.append(f'{c.anchor}: stands/needs {k} is not a card')
    for p in (BOOK / 'chapters').glob('*.md'):
        for m in re.finditer(r'\[\[(ax|bl|pr|ch):([\w-]+)', p.read_text(encoding='utf-8')):
            if f'{m.group(1)}:{m.group(2)}' not in keys:
                bad.append(f'{p.name}: link to {m.group(1)}:{m.group(2)} which is not a card')
    for e in exs.values():
        if not e.hidden and not (e.java and e.py):
            bad.append(f'example {e.id}: only one language')
        for lang, lines in (('java', e.java), ('python', e.py)):
            for t, _ in lines or []:
                if len(t) > 88 and not e.hidden:
                    bad.append(f'example {e.id} ({lang}): a line of {len(t)} characters: {t[:50]}...')
    return bad


def versions():
    j = subprocess.run(['javac', '-version'], capture_output=True, text=True, env={k: v for k, v in os.environ.items() if k not in ('JAVA_TOOL_OPTIONS', '_JAVA_OPTIONS')})
    lines = [x.strip() for x in (j.stdout + j.stderr).split('\n') if x.strip().startswith('javac ')]
    return (lines[-1] if lines else 'javac (version unknown)'), 'Python ' + sys.version.split()[0]


def back_matter(cards, exs, stamp):
    java_v, py_v = versions()
    notes = ''
    extra = BOOK / 'chapters' / 'zz-back.html'
    if extra.exists():
        notes = extra.read_text(encoding='utf-8')
    return lambda ctx: colophon_html(stamp, exs, java_v, py_v, notes)


def configure(book_dir):
    """Point the engine at another book. Its folder holds chapters/, lib/, sources.csv, README.md and book.json."""
    global BOOK, WORK, OUT, TITLE, SUB, SHORT, KINDS, KICK, PLURAL, CHIP, NEWCHIP, NEWNOTE, PROBLEMS_LABEL
    global USE_REGISTRY, COVER, BASE, HIDDEN_NOTE, NUMPREFIX, STANDS, BUILTINTO
    BOOK = book_dir
    cfg = json.loads((book_dir / 'book.json').read_text(encoding='utf-8'))
    TITLE, SUB, SHORT = cfg['title'], cfg['sub'], cfg['short']
    WORK, OUT = pathlib.Path(cfg['cache']), pathlib.Path(cfg['out'])
    KINDS = {**KINDS, **cfg.get('kinds', {})}
    KICK = {**KICK, **cfg.get('kick', {})}
    PLURAL = [tuple(x) for x in cfg.get('plural', [])] or PLURAL
    CHIP = cfg.get('chip', CHIP)
    NEWCHIP = cfg.get('new_chip', '')
    NEWNOTE = cfg.get('new_note', '')
    PROBLEMS_LABEL = cfg.get('problems_label', PROBLEMS_LABEL)
    NUMPREFIX = {**NUMPREFIX, **cfg.get('numprefix', {})}
    STANDS = {**STANDS, **cfg.get('stands', {})}
    BUILTINTO = cfg.get('builtinto', BUILTINTO)
    USE_REGISTRY = bool(cfg.get('registry', False))
    COVER = (tuple(cfg['cover']['lines']), cfg['cover']['tag'])
    BASE = cfg.get('base', BASE)
    HIDDEN_NOTE = cfg.get('hidden_note', HIDDEN_NOTE)
    for kind, label in cfg.get('boxes', {}).items():
        BOXES[kind] = (label, BOXES[kind][1])


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('cmd', choices=['check', 'run', 'build', 'html'])
    ap.add_argument('--only', default='')
    ap.add_argument('--name', default='')
    ap.add_argument('--book', default='')
    ap.add_argument('--force', action='store_true')
    ap.add_argument('--no-epub', action='store_true')
    a = ap.parse_args()
    if a.book:
        configure(pathlib.Path(a.book).resolve())
    global VER
    m = re.search(r'_V(\d+)$', a.name or '')
    VER = 'V' + (m.group(1) if m else str(EDITION))
    only = set(a.only.split(',')) if a.only else None
    cards = load_cards(only)
    snips = load_snippets(cards)
    sources = sources_table()
    exs = collect_examples(cards, snips)
    bad = lint(cards, snips, exs, sources)
    if only:
        bad = [b for b in bad if 'is not a card' not in b and 'which is not a card' not in b]
    if bad:
        print('LINT:\n  ' + '\n  '.join(bad[:60]))
        if a.cmd == 'check' or len(bad) and not only:
            raise SystemExit(1)
    if a.cmd == 'check':
        print(f'CHECK PASSED: {len(cards)} cards, {len(exs)} examples')
        return
    errs = run_all(exs, a.force)
    rep = diff_report(exs)
    if rep:
        print('Java and Python outputs:\n' + '\n'.join(rep))
    if errs:
        print('\n'.join(errs))
        raise SystemExit(f'{len(errs)} example(s) failed')
    print(f'examples ok: {len(exs)}')
    if a.cmd == 'run':
        return
    now, stamp = clock()
    counts = registry_counts()
    summary = ' · '.join(f'{n} {word}' for kind, word in PLURAL for n in [len([c for c in cards if c.kind == kind])] if n)
    back = back_matter(cards, exs, stamp)
    partial = bool(only)
    WORK.mkdir(parents=True, exist_ok=True)
    OUT.mkdir(parents=True, exist_ok=True)
    pages = {}
    html_path = WORK / 'book.html'
    for rnd in range(3):
        doc, _ = pdf_html(cards, exs, pages, sources, counts, partial, stamp, summary, back)
        html_path.write_text(doc, encoding='utf-8')
        if a.cmd == 'html':
            print('wrote', html_path)
            return
        tmp = WORK / 'book.pdf'
        render_pdf(html_path, tmp, stamp)
        new = page_map(tmp)
        if new == pages:
            break
        pages = new
    tree = toc_tree(cards)
    outline_and_info(tmp, tree, pages, stamp)
    base = a.name or f'{BASE}_{now.strftime("%Y-%m-%d")}_V{EDITION}'
    pdf = OUT / (base + '.pdf')
    shutil.copy(tmp, pdf)
    import pikepdf
    print('pdf:', pdf, len(pikepdf.open(pdf).pages), 'pages')
    if not a.no_epub:
        epub = OUT / (base + '.epub')
        n = write_epub(epub, cards, exs, sources, counts, partial, stamp, summary, back, 'urn:uuid:' + str(uuid.uuid5(uuid.NAMESPACE_URL, 'atlas-book-v2/' + base + stamp)), now)
        r = subprocess.run(['epubcheck', str(epub)], capture_output=True, text=True)
        tail = [x for x in (r.stdout + r.stderr).split('\n') if x.strip()]
        print('epub:', epub, n, 'documents;', (tail[-1] if tail else '')[:160])
        if 'ERROR' in r.stdout + r.stderr or 'WARNING' in r.stdout + r.stderr:
            print((r.stdout + r.stderr)[:3000])


if __name__ == '__main__':
    main()
