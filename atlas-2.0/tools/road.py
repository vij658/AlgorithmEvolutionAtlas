#!/usr/bin/env python3
"""road.py: the Road, Atlas 2.0 told as one story.

  python3 -I tools/road.py order                     the stops in order: step, slug, written or planned, builds on
  python3 -I tools/road.py check [SLUG ...]          gate chapters (no SLUG: every written chapter), plus the order file
  python3 -I tools/road.py build [--out views/road.html]   build the reader page (runs the Java so its output can be shown)
  python3 -I tools/road.py plan [--dry] [--show N]   derive the stops after the written ones from the finished tree (roadplan.py)

The road session that Duet runs (job 7, roadjob.py, guide duet/ROAD.md):
  python3 -I tools/road.py start        make the branch duet-job-7-DATE-TIME, print the guide and the first stop
  python3 -I tools/road.py done SLUG    gate the chapter, commit it, push the branch, serve the next stop
  python3 -I tools/road.py next         show the stop you are on again
  python3 -I tools/road.py skip         give up on the stop you are on for this session; serve the next one
  python3 -I tools/road.py act N --title T --question Q --overture-file F   write the header of an act whose stops all have chapters
  python3 -I tools/road.py finish       after six chapters: report, status note, push

A chapter is `road/SLUG.md`: a short front matter, eleven sections in a fixed order, and one Java class in "The tool".
The Road's order and each stop's parents are in `data/road.csv`. The rule the gate enforces is the one that makes it a
learning path: a chapter's code may call only the classes of the stops it builds on (directly or through them), so
every piece it reuses was learned earlier. The compiler and the chapter's own assertions are the referee.
"""
import argparse
import csv
import hashlib
import html
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
ROOT = HERE.parent
SECTIONS = ['The scene', 'In hand', 'First try', 'The wall', 'The turn', 'The tool', 'In pieces', 'What it costs',
            'Where it came from', 'Unlocked', 'The hook']
STORY = ['The scene', 'First try', 'The wall', 'The turn', 'The hook']      # prose only: no lists, tables or code
MIN_WORDS = {'The scene': 80, 'First try': 30, 'The wall': 40, 'The turn': 50, 'The hook': 30, 'What it costs': 25, 'Where it came from': 15}
FRONT = ['stop', 'title', 'class', 'builds_on', 'ideas', 'borrows', 'status', 'date']
LABELS = ('documented', 'independent', 'folklore', 'unknown')
DELTAS = ('anchor', 'constraint', 'structure', 'combo')
CHECKS_MARK = re.compile(r'^[ \t]*// -{2,} the checks.*$', re.M)


# Class names that a stop's own class must not take. A class of the same name in the default package hides the library class a later
# chapter may borrow (a stop called "priority queue" would hide java.util.PriorityQueue), and a Java class name cannot start with a digit.
JAVA_NAMES = frozenset("""
Object String StringBuilder StringBuffer Math StrictMath Integer Long Short Byte Character Boolean Double Float Number Void System Thread
Runnable Iterable Comparable CharSequence Class ClassLoader Enum Record Exception Error Throwable RuntimeException Process Runtime Package
Cloneable AutoCloseable Appendable Readable ThreadLocal StackTraceElement Override Deprecated FunctionalInterface SafeVarargs SuppressWarnings
List ArrayList LinkedList Map HashMap TreeMap LinkedHashMap Set HashSet TreeSet LinkedHashSet Queue Deque ArrayDeque Stack Vector PriorityQueue
Arrays Collections Objects Optional Iterator ListIterator Collection Comparator BitSet Random Scanner StringJoiner StringTokenizer Date Calendar
Timer EnumMap EnumSet IdentityHashMap WeakHashMap Hashtable Dictionary Properties Formatter UUID Locale Currency Spliterator Spliterators
NavigableMap NavigableSet SortedMap SortedSet AbstractList AbstractMap AbstractSet AbstractQueue AbstractCollection OptionalInt OptionalLong
OptionalDouble IntSummaryStatistics LongSummaryStatistics DoubleSummaryStatistics Stream IntStream LongStream DoubleStream Collectors Collector
Function BiFunction Supplier Consumer BiConsumer Predicate BiPredicate UnaryOperator BinaryOperator IntFunction IntPredicate IntUnaryOperator
IntBinaryOperator ToIntFunction ToLongFunction ToDoubleFunction BigInteger BigDecimal MathContext File Reader Writer InputStream OutputStream
PrintStream BufferedReader BufferedWriter IOException Files Path Paths Pattern Matcher Instant Duration LocalDate LocalTime LocalDateTime
AtomicInteger AtomicLong ConcurrentHashMap CopyOnWriteArrayList BlockingQueue ExecutorService Executors Future TimeUnit Lock ReentrantLock
""".split())


def camel(slug):
    c = ''.join(w[:1].upper() + w[1:] for w in slug.split('-'))
    return 'Stop' + c if not c[:1].isalpha() or c in JAVA_NAMES else c


def words(text):
    return len(re.findall(r"[A-Za-z0-9'’-]+", text))


def check_act(title, question, overture, old_title=''):
    """Errors in an act's header (title, question, overture). A plan-made title ("Array Manipulation (2)") is a placeholder and may not be kept."""
    errs = []
    t, q, o = title.strip(), question.strip(), overture.strip()
    base = re.sub(r'\s*\(\d+\)\s*$', '', old_title).strip().lower()
    if not 2 <= words(t) <= 8 or len(t) > 70 or '\n' in t:
        errs.append('the title is 2 to 8 words on one line')
    if re.search(r'\(\d+\)\s*$', t) or (base and t.lower() == base):
        errs.append('the title is still the placeholder the plan made; name the act after what happens in it, not after a topic')
    if not q.endswith('?') or not 5 <= words(q) <= 30 or '\n' in q:
        errs.append('the question is one sentence of 5 to 30 words that ends with a question mark')
    n = words(o)
    if not 60 <= n <= 220:
        errs.append(f'the overture has {n} words; it needs 60 to 220')
    for ln in o.splitlines():
        if re.match(r'\s*([-*+#>]\s|\d+[.)]\s|\||```)', ln):
            errs.append(f'the overture is prose: no lists, headings, tables or code (line: {ln.strip()[:40]})')
            break
    if re.search(r'`|https?://|\bLC\s*\d', o + ' ' + t + ' ' + q):
        errs.append('no code, links or problem numbers in an act header; the chapters carry those')
    for para in re.findall(r'"([^"\n]{40,})"', o):
        if words(para) >= 16:
            errs.append('a quotation of 16 words or more: ' + para[:50])
    return errs


# ------------------------------------------------------------------ data

def read_csv(rel):
    p = ROOT / rel
    if not p.exists():
        return []
    with open(p, encoding='utf8', newline='') as f:
        return list(csv.DictReader(f))


def load_road():
    rows = read_csv('data/road.csv')
    for r in rows:
        r['parents'] = r['builds_on'].split()
        r['step'] = int(r['step'])
    return rows


def closure(slug, by):
    seen, todo = set(), list(by[slug]['parents'])
    while todo:
        s = todo.pop()
        if s in seen or s not in by:
            continue
        seen.add(s)
        todo.extend(by[s]['parents'])
    return seen


def parse_chapter(slug):
    """(front matter dict, {section: text}, [section names in file order], error or None)"""
    p = ROOT / 'road' / f'{slug}.md'
    if not p.exists():
        return None, None, None, f'road/{slug}.md does not exist'
    m = re.match(r'---\n(.*?)\n---\n(.*)\Z', p.read_text(encoding='utf8'), re.S)
    if not m:
        return None, None, None, 'no front matter between two --- lines'
    front = {}
    for ln in m.group(1).splitlines():
        if ':' in ln:
            k, v = ln.split(':', 1)
            front[k.strip()] = v.strip()
    secs, order, cur = {}, [], None
    for ln in m.group(2).splitlines():
        h = re.match(r'## (.+?)\s*$', ln)
        if h:
            cur = h.group(1)
            order.append(cur)
            secs[cur] = []
        elif cur is not None:
            secs[cur].append(ln)
    return front, {k: '\n'.join(v).strip() for k, v in secs.items()}, order, None


def java_of(secs):
    m = re.findall(r'```java\n(.*?)\n```', secs.get('The tool', ''), re.S)
    return m


def strip_java(code):
    code = re.sub(r'/\*.*?\*/', ' ', code, flags=re.S)
    code = re.sub(r'//[^\n]*', ' ', code)
    code = re.sub(r'"(?:\\.|[^"\\])*"', '""', code)
    return re.sub(r"'(?:\\.|[^'\\])'", "''", code)


def public_methods(code):
    return set(re.findall(r'public\s+static\s+[\w\[\]<>,.? ]+?\s+(\w+)\s*\(', strip_java(code)))


# ------------------------------------------------------------------ the order file

def check_order(rows):
    errs = []
    acts = {r['act'] for r in read_csv('data/road-acts.csv')}
    by, seen = {}, set()
    for i, r in enumerate(rows, 1):
        if r['slug'] in by:
            errs.append(f"data/road.csv: slug {r['slug']} appears twice")
        by[r['slug']] = r
        if r['step'] != i:
            errs.append(f"data/road.csv: step {r['step']} should be {i} (steps run 1, 2, 3 without gaps)")
        if r['act'] not in acts:
            errs.append(f"data/road.csv: {r['slug']} is in act {r['act']}, which is not in data/road-acts.csv")
        if not re.fullmatch(r'[a-z0-9]+(-[a-z0-9]+)*', r['slug']):
            errs.append(f"data/road.csv: {r['slug']} is not a lowercase-with-dashes slug")
    for r in rows:
        for p in r['parents']:
            if p not in by:
                errs.append(f"data/road.csv: {r['slug']} builds on {p}, which is not a stop")
            elif by[p]['step'] >= r['step']:
                errs.append(f"data/road.csv: {r['slug']} (step {r['step']}) builds on {p} (step {by[p]['step']}): a stop may build only on earlier stops")
    for f in sorted((ROOT / 'road').glob('*.md')):
        if f.stem not in by:
            errs.append(f"road/{f.name} has no row in data/road.csv")
    return errs, by


# ------------------------------------------------------------------ Java

def java_run(slug, by, want_output=True):
    """Compile this stop and every stop it builds on, run the stop's class with assertions on. (ok, text) or (None, reason)."""
    if not shutil.which('javac') or not shutil.which('java'):
        return None, 'javac or java is not installed here, so the code was not compiled'
    names = sorted(closure(slug, by), key=lambda s: by[s]['step']) + [slug]
    with tempfile.TemporaryDirectory(prefix='road-java-') as d:
        d = pathlib.Path(d)
        files = []
        for s in names:
            front, secs, order, err = parse_chapter(s)
            code = java_of(secs) if secs else []
            if err or len(code) != 1:
                return False, f'stop {s} has no single Java block, so {slug} cannot be compiled (is it written?)'
            f = d / f'{camel(s)}.java'
            f.write_text(code[0], encoding='utf8')
            files.append(str(f))
        out = d / 'out'
        out.mkdir()
        p = subprocess.run(['javac', '-Xlint:-options', '-d', str(out), *files], capture_output=True, text=True, timeout=170)
        err = '\n'.join(x for x in (p.stdout + p.stderr).splitlines() if not x.startswith('Picked up'))
        if p.returncode:
            return False, 'javac failed:\n' + '\n'.join(err.splitlines()[:8])
        try:
            r = subprocess.run(['java', '-ea', '-cp', str(out), camel(slug)], capture_output=True, text=True, timeout=120)
        except subprocess.TimeoutExpired:
            return False, 'the class ran for more than 120 seconds'
        text = '\n'.join(x for x in (r.stdout + r.stderr).splitlines() if not x.startswith('Picked up')).strip()
        if r.returncode:
            return False, 'the class failed its own checks (run with assertions on):\n' + '\n'.join(text.splitlines()[:8])
        return True, text


# ------------------------------------------------------------------ the gate for one chapter

def check_chapter(slug, rows, by, lc, run_java=True):
    errs, warns = [], []
    row = by.get(slug)
    if not row:
        return [f'{slug} is not a stop in data/road.csv'], [], None
    front, secs, order, err = parse_chapter(slug)
    if err:
        return [err], [], None
    for k in FRONT:
        if k not in front:
            errs.append(f'front matter lacks `{k}:`')
    if front.get('stop') != slug:
        errs.append(f"front matter says stop: {front.get('stop')}, the file is {slug}")
    if front.get('class') != camel(slug):
        errs.append(f"class must be {camel(slug)} (the stop's name in CamelCase; Stop is put in front if the name starts with a digit or is the name of a library class), not {front.get('class')}")
    if front.get('builds_on', '').split() != row['parents']:
        errs.append(f"builds_on is `{front.get('builds_on', '')}` but data/road.csv says `{row['builds_on']}`")
    if front.get('title') != row['title']:
        warns.append(f"title differs from data/road.csv ({row['title']})")
    if front.get('status') not in ('draft', 'ok'):
        errs.append('status must be draft or ok')
    if order != SECTIONS:
        errs.append('the sections must be exactly, in this order: ' + ', '.join(SECTIONS) + '; found: ' + ', '.join(order))
        return errs, warns, None
    for s in SECTIONS:
        if not secs[s]:
            errs.append(f'"{s}" is empty')
    for s, n in MIN_WORDS.items():
        if secs[s] and words(secs[s]) < n:
            errs.append(f'"{s}" has {words(secs[s])} words; it needs at least {n}')
    for s in STORY:
        for ln in secs[s].splitlines():
            if re.match(r'\s*([-*+]\s|\d+[.)]\s|\||```)', ln):
                errs.append(f'"{s}" is part of the story: write prose, not a list, a table or code (line: {ln.strip()[:40]})')
                break
    for para in re.findall(r'"([^"\n]{40,})"', '\n'.join(secs.values())):
        if words(para) >= 16:
            errs.append('a quotation of 16 words or more: ' + para[:50])
    # the code
    blocks = java_of(secs)
    code = blocks[0] if len(blocks) == 1 else ''
    if len(blocks) != 1:
        errs.append(f'"The tool" needs exactly one ```java block, found {len(blocks)}')
    else:
        cls = camel(slug)
        if not re.search(rf'public\s+class\s+{cls}\b', code):
            errs.append(f'the Java must declare `public class {cls}`')
        if not CHECKS_MARK.search(code):
            errs.append('the Java needs a line `// ---- the checks (not part of the tool)` before selfCheck, so the page can fold the checks away')
        if 'public static void selfCheck()' not in code or 'public static void main(' not in code:
            errs.append('the Java needs `public static void selfCheck()` and a `main` that calls it')
        if len(re.findall(r'\bassert\b', code)) < 2:
            errs.append('selfCheck must hold at least two `assert` lines: the numbers in the story are what they check')
        mark = CHECKS_MARK.search(code)
        tool = code[:mark.start()] if mark else code
        atlas_classes = {camel(r['slug']): r['slug'] for r in rows}
        allowed = {cls} | {camel(s) for s in closure(slug, by)}
        for c, member in sorted(set(re.findall(r'\b([A-Z][A-Za-z0-9_]*)\s*\.\s*([A-Za-z_]\w*)', strip_java(code)))):
            if c in atlas_classes and c not in allowed:
                where = 'comes later on the Road' if by[atlas_classes[c]]['step'] > row['step'] else 'is not one of the stops this one builds on'
                errs.append(f'the code uses {c}.{member}, but stop {atlas_classes[c]} {where}. Build on it in data/road.csv, or do not use it')
        lib = sorted(set(re.findall(r'\bjava\.[a-z]+(?:\.[a-z]+)*\.([A-Z]\w*)', strip_java(tool))))
        for n in lib:
            if n not in front.get('borrows', ''):
                errs.append(f'the tool part uses java library class {n}; name it in `borrows:` (a borrowed tool, opened later on the Road or never)')
        # the table
        rows_t = [[c.strip() for c in ln.strip().strip('|').split('|')] for ln in secs['In pieces'].splitlines() if ln.strip().startswith('|')]
        if not rows_t or [c.lower() for c in rows_t[0]] != ['piece', 'from', 'method']:
            errs.append('"In pieces" needs a table with the header | Piece | From | Method |')
        else:
            body = [r for r in rows_t[2:] if len(r) == 3]
            if not body:
                errs.append('"In pieces" has no rows')
            used = set()
            for piece, frm, method in body:
                if frm != 'new' and frm not in closure(slug, by):
                    errs.append(f'"In pieces": `{frm}` is not a stop this one builds on')
                    continue
                if frm != 'new':
                    used.add(frm)
                refs = re.findall(r'`([A-Z]\w*)\.(\w+)`', method)
                if method.strip() in ('—', '-'):
                    if frm == 'new':
                        errs.append(f'"In pieces": "{piece[:40]}" is new but names no method')
                    continue
                if not refs:
                    errs.append(f'"In pieces": the method for "{piece[:40]}" must be `Class.method` or —')
                for c, m in refs:
                    if frm == 'new':
                        if c != cls or m not in public_methods(code):
                            errs.append(f'"In pieces": `{c}.{m}` is not a public method of {cls}')
                    else:
                        _, psecs, _, _ = parse_chapter(frm)
                        pcode = java_of(psecs)[0] if psecs and java_of(psecs) else ''
                        if c != camel(frm) or m not in public_methods(pcode):
                            errs.append(f'"In pieces": `{c}.{m}` is not a public method of stop {frm}')
                        elif f'{c}.{m}(' not in strip_java(code):
                            errs.append(f'"In pieces" says this stop reuses `{c}.{m}`, but the code never calls it')
            for p in row['parents']:
                if p not in used:
                    warns.append(f'builds on {p} but no row of "In pieces" says what it takes from it')
    # problems
    unlocked = []
    for ln in secs['Unlocked'].splitlines():
        if not ln.strip():
            continue
        m = re.match(r'- (later: )?LC (\d+) (.+?) · (.+)$', ln.strip())
        if not m:
            errs.append(f'"Unlocked": line not in the form `- LC 415 Add Strings · anchor`: {ln.strip()[:50]}')
            continue
        later, num, title, delta = m.groups()
        if num not in lc:
            errs.append(f'"Unlocked": LC {num} is not in data/leetcode-problems.csv')
        elif lc[num].casefold() != title.casefold():
            errs.append(f'"Unlocked": LC {num} is called "{lc[num]}", not "{title}"')
        if not later:
            if delta not in DELTAS:
                errs.append(f'"Unlocked": LC {num}: the label after · must be one of {", ".join(DELTAS)}')
            unlocked.append((num, title, delta))
    if secs['Unlocked'] and not any(d == 'anchor' for _, _, d in unlocked):
        errs.append('"Unlocked" needs one problem labelled anchor')
    if set(n for n, _, _ in unlocked) != set(row['problems'].split()):
        warns.append('the problems under "Unlocked" differ from the `problems` column of data/road.csv')
    # history
    hist = secs['Where it came from']
    if not re.search(r'\[label: (%s)\]' % '|'.join(LABELS), hist):
        errs.append('"Where it came from" needs at least one [label: documented|independent|folklore|unknown]')
    for para in re.split(r'\n\s*\n', hist):
        if re.search(r'\[label: (documented|independent)\]', para) and '[src:' not in para:
            errs.append('"Where it came from": a documented or independent claim needs [src: ...] in the same paragraph')
    for tag in re.findall(r'\[label: ([^\]]*)\]', hist):
        if tag not in LABELS:
            errs.append(f'"Where it came from": unknown label {tag}')
    # compile and run
    output = None
    if run_java and not errs:
        ok, text = java_run(slug, by)
        if ok is None:
            warns.append(text)
        elif not ok:
            errs.append(text)
        else:
            output = text
    return errs, warns, output


def cmd_check(a):
    rows = load_road()
    errs, by = check_order(rows)
    lc = {r['id']: r['title'] for r in read_csv('data/leetcode-problems.csv')}
    written = sorted(f.stem for f in (ROOT / 'road').glob('*.md')) if (ROOT / 'road').exists() else []
    slugs = a.slugs or [r['slug'] for r in rows if r['slug'] in written]
    bad = 0
    for e in errs:
        print('ERROR ' + e)
        bad += 1
    for s in slugs:
        e, w, out = check_chapter(s, rows, by, lc, run_java=not a.no_java and not errs)
        for x in w:
            print(f'warning {s}: {x}')
        for x in e:
            print(f'ERROR {s}: {x}')
        bad += len(e)
        if not e:
            print(f'ok {s}' + (f' (the code ran: {len(out.splitlines())} lines of output)' if out else ''))
    print(f'{len(slugs)} chapter(s) checked, {len(rows)} stops on the Road, {bad} error(s)')
    return 1 if bad else 0


def cmd_order(a):
    rows = load_road()
    acts = {r['act']: r for r in read_csv('data/road-acts.csv')}
    written = {f.stem for f in (ROOT / 'road').glob('*.md')} if (ROOT / 'road').exists() else set()
    last = None
    for r in rows:
        if r['act'] != last:
            last = r['act']
            print(f"\nAct {last}: {acts.get(last, {}).get('title', '?')}")
        print(f"  {r['step']:>3} {r['slug']:<24} {'written' if r['slug'] in written else 'planned':<8} {r['title']:<34} builds on: {r['builds_on'] or '-'}")
    print(f"\n{len(rows)} stops, {len(written)} written")
    return 0


# ------------------------------------------------------------------ the reader page

def md_inline(t):
    parts = re.split(r'(`[^`]+`)', t)
    out = []
    for p in parts:
        if p.startswith('`') and p.endswith('`') and len(p) > 1:
            out.append('<code>' + html.escape(p[1:-1]) + '</code>')
            continue
        p = html.escape(p, quote=False)
        p = re.sub(r'\[label: (\w+)\]', r'<span class="tag \1">\1</span>', p)
        p = re.sub(r'\[src: ([^\]]*)\]', r'<span class="src">source: \1</span>', p)
        p = re.sub(r'\*\*(.+?)\*\*', r'<strong>\1</strong>', p)
        p = re.sub(r'(?<![\w*])\*(?!\s)(.+?)(?<!\s)\*(?![\w*])', r'<em>\1</em>', p)
        out.append(p)
    return ''.join(out)


def md_block(text):
    out, lines, i = [], text.splitlines(), 0
    while i < len(lines):
        ln = lines[i]
        if not ln.strip():
            i += 1
        elif ln.strip().startswith('|'):
            tbl = []
            while i < len(lines) and lines[i].strip().startswith('|'):
                tbl.append([c.strip() for c in lines[i].strip().strip('|').split('|')])
                i += 1
            head, body = tbl[0], [r for r in tbl[2:]]
            out.append('<div class="tablewrap"><table><thead><tr>' + ''.join(f'<th>{md_inline(c)}</th>' for c in head) + '</tr></thead><tbody>'
                       + ''.join('<tr>' + ''.join(f'<td>{md_inline(c)}</td>' for c in r) + '</tr>' for r in body) + '</tbody></table></div>')
        elif ln.startswith('- '):
            items = []
            while i < len(lines) and lines[i].startswith('- '):
                items.append(lines[i][2:])
                i += 1
            out.append('<ul>' + ''.join(f'<li>{md_inline(x)}</li>' for x in items) + '</ul>')
        else:
            para = []
            while i < len(lines) and lines[i].strip() and not lines[i].strip().startswith('|') and not lines[i].startswith('- '):
                para.append(lines[i].strip())
                i += 1
            out.append('<p>' + md_inline(' '.join(para)) + '</p>')
    return '\n'.join(out)


JAVA_KW = r'\b(public|static|class|void|int|long|double|boolean|char|String|new|return|if|else|for|while|continue|break|assert|true|false|null|final|throw)\b'


def hl(code):
    out = []
    for m in re.finditer(r'(//[^\n]*)|("(?:\\.|[^"\\\n])*")|([^/"]+|/)', code):
        c, s, o = m.groups()
        if c:
            out.append('<span class="c">' + html.escape(c) + '</span>')
        elif s:
            out.append('<span class="s">' + html.escape(s) + '</span>')
        else:
            out.append(re.sub(JAVA_KW, r'<span class="k">\1</span>', html.escape(o)))
    return ''.join(out)


def render_pieces(text, by):
    items = []
    for ln in text.splitlines():
        if not ln.strip().startswith('|'):
            continue
        cells = [c.strip() for c in ln.strip().strip('|').split('|')]
        if len(cells) != 3 or cells[0].lower() == 'piece' or set(cells[0]) <= set('-: '):
            continue
        piece, frm, method = cells
        if frm == 'new':
            who = '<span class="tag newtag">new here</span>'
        else:
            who = f'<a class="chip" href="#{frm}">from: {html.escape(by[frm]["title"] if frm in by else frm)}</a>'
        meth = '' if method in ('—', '-') else ' ' + md_inline(method)
        items.append(f'<li><p>{md_inline(piece)}</p><div class="via">{who}{meth}</div></li>')
    return '<ul class="pieces">' + ''.join(items) + '</ul>'


def render_unlocked(text):
    chips = []
    for ln in text.splitlines():
        m = re.match(r'- (later: )?LC (\d+) (.+?) · (.+)$', ln.strip())
        if m:
            later, num, title, delta = m.groups()
            chips.append(f'<li class="{"later" if later else delta}"><b>LC {num}</b> {html.escape(title)}<span>{"waits: " if later else ""}{html.escape(delta)}</span></li>')
    return '<ul class="chips">' + ''.join(chips) + '</ul>'


def cmd_build(a):
    rows = load_road()
    errs, by = check_order(rows)
    if errs:
        print('\n'.join('ERROR ' + e for e in errs))
        return 1
    acts = {r['act']: r for r in read_csv('data/road-acts.csv')}
    written = [r for r in rows if (ROOT / 'road' / f"{r['slug']}.md").exists()]
    body, toc, last = [], [], None
    for n, r in enumerate(rows):
        if r['act'] != last:
            last = r['act']
            act = acts[last]
            toc.append(f'<li class="act">Act {last}: {html.escape(act["title"])}</li>')
            body.append(f'<header class="act" id="act{last}"><p class="kicker">Act {last}</p><h2>{html.escape(act["title"])}</h2>'
                        f'<p class="question">{html.escape(act["question"])}</p>' + ''.join(f'<p>{html.escape(par.strip())}</p>' for par in act['overture'].split('\n\n') if par.strip()) + '</header>')
        if r not in written:
            toc.append(f'<li class="planned">{r["step"]}. {html.escape(r["title"])}</li>')
            continue
        front, secs, order, err = parse_chapter(r['slug'])
        if err or not secs or len(java_of(secs)) != 1 or not all(secs.get(x, '').strip() for x in SECTIONS):   # a draft, not a chapter yet
            toc.append(f'<li class="planned">{r["step"]}. {html.escape(r["title"])}</li>')
            continue
        ok, out = java_run(r['slug'], by) if not a.no_java else (None, '')
        toc.append(f'<li><a href="#{r["slug"]}">{r["step"]}. {html.escape(r["title"])}</a></li>')
        code = java_of(secs)[0]
        mk = CHECKS_MARK.search(code)
        tool, checks = (code[:mk.start()].rstrip(), code[mk.start():]) if mk else (code, '')
        chips = ''.join(f'<a class="chip" href="#{p}">{html.escape(by[p]["title"])}</a>' for p in r['parents'])
        borrows = front.get('borrows', '').strip()
        parts = [f'<article class="stop" id="{r["slug"]}"><p class="kicker">Stop {r["step"]} · book chapter {html.escape(r["book"])}</p><h3>{html.escape(r["title"])}</h3>']
        parts.append(md_block(secs['The scene']))
        parts.append('<div class="label">In hand</div>' + (f'<div class="chips">{chips}</div>' if chips else '') + md_block(secs['In hand']))
        for s in ('First try', 'The wall', 'The turn'):
            parts.append(f'<div class="label">{s}</div>' + md_block(secs[s]))
        parts.append('<div class="label">The tool</div>' + (f'<p class="borrow">Borrowed from Java\'s library: {html.escape(borrows)}</p>' if borrows else '')
                     + f'<pre class="code"><code>{hl(tool)}</code></pre>'
                     + (f'<details><summary>The checks that keep the story honest</summary><pre class="code"><code>{hl(checks)}</code></pre></details>' if checks else '')
                     + (f'<div class="label out">Run it</div><pre class="run"><code>{html.escape(out)}</code></pre>' if ok else ''))
        parts.append('<div class="label">In pieces</div>' + render_pieces(secs['In pieces'], by))
        parts.append('<div class="label">What it costs</div>' + md_block(secs['What it costs']))
        parts.append('<div class="label">Where it came from</div>' + md_block(secs['Where it came from']))
        parts.append('<div class="label">Problems this unlocks</div>' + render_unlocked(secs['Unlocked']))
        nxt = rows[n + 1] if n + 1 < len(rows) else None
        parts.append('<blockquote class="hook">' + md_block(secs['The hook']) + '</blockquote>')
        if nxt:
            parts.append(f'<p class="next"><a href="#{nxt["slug"]}">Next: {html.escape(nxt["title"])} →</a></p>' if nxt in written else
                         f'<p class="next soon">Next: {html.escape(nxt["title"])}. Still being written.</p>')
        parts.append('</article>')
        body.append('\n'.join(parts))
    tpl = (HERE / 'road_template.html').read_text(encoding='utf8')
    page = (tpl.replace('{{TOC}}', '\n'.join(toc)).replace('{{BODY}}', '\n'.join(body))
               .replace('{{COUNT}}', f'{len(written)} of {len(rows)} stops written so far'))
    out = ROOT / (a.out or 'views/road.html')
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(page, encoding='utf8')
    print(f'wrote {out.relative_to(ROOT) if out.is_relative_to(ROOT) else out}: {len(written)} chapter(s), {len(page) // 1024} KB')
    return 0


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sp = ap.add_subparsers(dest='cmd', required=True)
    sp.add_parser('order').set_defaults(fn=cmd_order)
    pl = sp.add_parser('plan', help='derive the stops after the written ones from the tree (order, groups, builds_on, problems)')
    pl.add_argument('--dry', action='store_true', help='print the first stops, write nothing')
    pl.add_argument('--show', type=int, default=40)
    pl.set_defaults(fn=lambda a: __import__('roadplan').cmd_plan(a))
    c = sp.add_parser('check')
    c.add_argument('slugs', nargs='*')
    c.add_argument('--no-java', action='store_true', help='skip compiling and running the Java')
    c.set_defaults(fn=cmd_check)
    b = sp.add_parser('build')
    b.add_argument('--out')
    b.add_argument('--no-java', action='store_true')
    b.set_defaults(fn=cmd_build)
    # The road session (job 7) lives in roadjob.py; it is imported only when one of these commands runs, so road.py stands alone.
    def job(name):
        def run(a):
            import roadjob
            return getattr(roadjob, name)(a)
        return run
    sp.add_parser('start', help='begin a road session (job 7): make the branch, print the guide and the first stop').set_defaults(fn=job('cmd_start'))
    sp.add_parser('next', help='show the stop you are on again').set_defaults(fn=job('cmd_next'))
    sp.add_parser('skip', help='give up on the stop you are on for this session and serve the next one').set_defaults(fn=job('cmd_skip'))
    d = sp.add_parser('done', help='gate the chapter just written, commit it and push the branch')
    d.add_argument('slug')
    d.set_defaults(fn=job('cmd_done'))
    ac = sp.add_parser('act', help='write the header of an act whose stops all have chapters: title, question, overture')
    ac.add_argument('n')
    ac.add_argument('--title', required=True)
    ac.add_argument('--question', required=True)
    ac.add_argument('--overture-file', required=True)
    ac.set_defaults(fn=job('cmd_act'))
    f = sp.add_parser('finish', help='check the session, write the report and the status note, push the branch')
    f.add_argument('--unsure', default='/tmp/unsure.txt')
    f.set_defaults(fn=job('cmd_finish'))
    a = ap.parse_args(argv)
    return a.fn(a)


if __name__ == '__main__':
    sys.exit(main())
