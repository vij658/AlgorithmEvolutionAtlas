# V3 · 2026-12-23 14:34 CST
"""aibuild_test.py: the tests of the reading edition (METHOD section 9, job card E1). Run them with

  python3 -I tools/aibuild.py test         (or: python3 -I tools/aibuild_test.py)

Four parts, each prints PASS or FAIL; the whole run passes only when all four pass:
  1. MARKDOWN   the renderer against small cases: headings, lists, tables, bold, italic, inline code, fences, marks.
  2. FIXTURE    an edition built from a copy of the tables plus sample pages and code (in a temporary folder, never in
                the repository), so that every kind of page is tested before the real pages exist.
  3. EDITION    the edition built from the real folder, with the same structure checks.
  4. PHONE      headless Chrome at 430 pixels wide: no script error, one script, no sideways overflow, and the buttons
                and the contents links work. If no Chrome can be found or it cannot run, this part prints FAIL: a check
                that cannot run never passes. Set AIBUILD_CHROME to the path of a Chrome or Chromium to choose one.
The tests read the repository and write only in a temporary folder.
"""
import html.parser
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import aibuild  # noqa: E402
import aidata as d  # noqa: E402

PHONE_WIDTH = 430


# ------------------------------------------------------------------ a small tree of the HTML

VOID = {'meta', 'br', 'hr', 'img', 'input', 'link', 'source', 'wbr', 'area', 'base', 'col', 'embed', 'param', 'track'}


class Node:
    def __init__(self, tag, attrs, parent):
        self.tag, self.attrs, self.parent, self.kids = tag, dict(attrs), parent, []

    @property
    def cls(self):
        return (self.attrs.get('class') or '').split()

    def walk(self):
        yield self
        for k in self.kids:
            yield from k.walk()

    def find(self, pred):
        return [n for n in self.walk() if pred(n)]

    def inside(self, pred):
        p = self.parent
        while p is not None:
            if pred(p):
                return p
            p = p.parent
        return None


class Tree(html.parser.HTMLParser):
    def __init__(self, text):
        super().__init__(convert_charrefs=True)
        self.root = Node('#root', {}, None)
        self.cur = self.root
        self.problems = []
        self.feed(text)
        self.close()
        if self.cur is not self.root:
            self.problems.append('element <%s> is not closed' % self.cur.tag)

    def handle_starttag(self, tag, attrs):
        n = Node(tag, attrs, self.cur)
        self.cur.kids.append(n)
        if tag not in VOID:
            self.cur = n

    def handle_startendtag(self, tag, attrs):
        self.cur.kids.append(Node(tag, attrs, self.cur))

    def handle_endtag(self, tag):
        if tag in VOID:
            return
        n = self.cur
        while n is not self.root and n.tag != tag:
            n = n.parent
        if n is self.root:
            self.problems.append('a stray </%s>' % tag)
            return
        if n is not self.cur:
            self.problems.append('<%s> closed by </%s>' % (self.cur.tag, tag))
        self.cur = n.parent


# ------------------------------------------------------------------ structure (no browser needed)

def structure_problems(text, atlas):
    """Everything about the file that can be decided without a browser. An empty list means it is sound."""
    bad = []
    first = text.split('\n', 1)[0]
    if not re.match(r'^<!-- V\d+ · \d{4}-\d{2}-\d{2} \d{2}:\d{2} CST -->$', first):
        bad.append('the first line is not the version stamp <!-- V<n> · YYYY-MM-DD HH:MM CST -->')
    if '<!DOCTYPE html>' not in text.split('\n', 2)[1]:
        bad.append('the second line is not <!DOCTYPE html>')
    if len(re.findall(r'<script\b', text, re.I)) != 1:
        bad.append('there is not exactly one script')
    for pat, what in ((r'https?://', 'a web address (http)'), (r'\bwww\.[a-z0-9-]+\.', 'a web address (www.)'),
                      (r'<link\b', 'a link element'), (r'<[a-z][^>]*\ssrc\s*=', 'a src attribute'),
                      (r'<iframe\b|<img\b|<object\b|<embed\b|<base\b', 'an embedded resource'),
                      (r'<[a-z][^>]*\son[a-z]+\s*=', 'an inline event handler')):
        if re.search(pat, text, re.I):     # text is escaped, so a real tag is the only place a '<' starts
            bad.append('the file holds %s' % what)
    for st in re.findall(r'<style>(.*?)</style>', text, re.S):
        if re.search(r'url\(|@import', st, re.I):
            bad.append('the style sheet loads something (url() or @import)')
    if 'name="viewport"' not in text:
        bad.append('no viewport meta element')
    css = re.search(r'<style>(.*?)</style>', text, re.S)
    css = css.group(1) if css else ''
    if re.search(r'max-width:\s*(?!100%)', css):
        bad.append('the page is not full width (a max-width other than 100%)')
    for c in ('logic', 'fact', 'story', 'keep'):
        if not re.search(r'\.%s\{[^}]*background' % c, css):
            bad.append('no colour for %s' % c.capitalize())
    t = Tree(text)
    bad += t.problems
    nodes = list(t.root.walk())
    ids = [n.attrs['id'] for n in nodes if 'id' in n.attrs]
    dup = sorted({i for i in ids if ids.count(i) > 1})
    if dup:
        bad.append('ids used twice: ' + ', '.join(dup[:8]))
    idset = set(ids)
    hrefs = [n.attrs.get('href', '') for n in nodes if n.tag == 'a']
    lost = sorted({h[1:] for h in hrefs if h.startswith('#') and h[1:] not in idset})
    if lost:
        bad.append('links with no target: ' + ', '.join(lost[:8]))
    other = sorted({h for h in hrefs if not h.startswith('#')})
    if other:
        bad.append('links that leave the file: ' + ', '.join(other[:4]))
    byid = {n.attrs['id']: n for n in nodes if 'id' in n.attrs}
    # sections and their buttons
    secs = [n for n in nodes if n.tag == 'section']
    if not secs:
        bad.append('no sections')
    for s in secs:
        acts = {b.attrs.get('data-act') for b in s.find(lambda n: n.tag == 'button')}
        if not {'open', 'close'} <= acts:
            bad.append('section %s has no Expand all and Collapse all' % s.attrs.get('id'))
    # contents: one tap to every axiom, block and section
    toc = byid.get('s-contents')
    if toc is None:
        bad.append('no contents list (id s-contents)')
    else:
        linked = {a.attrs.get('href', '')[1:] for a in toc.find(lambda n: n.tag == 'a')}
        want = set(atlas.ax) | set(atlas.blocks) | {s.attrs.get('id') for s in secs if s.attrs.get('id') != 's-contents'}
        miss = sorted(want - linked)
        if miss:
            bad.append('the contents list does not reach: ' + ', '.join(miss[:8]))
    nav = [n for n in nodes if n.tag == 'nav']
    if not nav or not nav[0].find(lambda n: n.tag == 'a' and n.attrs.get('href') == '#s-contents'):
        bad.append('the top bar has no link to the contents')
    # axioms: own light colour, code open
    hues = []
    for k in atlas.ax:
        n = byid.get(k)
        if n is None:
            bad.append('axiom %s is not in the edition' % k)
            continue
        m = re.search(r'--h:(\d+)', n.attrs.get('style', ''))
        if not m:
            bad.append('axiom %s has no colour of its own' % k)
        else:
            hues.append(int(m.group(1)))
        if n.inside(lambda p: p.tag == 'details'):
            bad.append('axiom %s sits in a box that is closed' % k)
        for cd in n.find(lambda x: 'cd' in x.cls):
            if cd.tag == 'details' and 'ref' not in cd.cls:      # only the referee may be closed on an axiom
                bad.append('axiom %s: its code is not open' % k)
    if len(hues) != len(set(hues)) and len(hues) <= 360:
        bad.append('two axioms share a colour')
    # blocks: in the edition, a problems box under each, code in boxes that open
    for k in atlas.blocks:
        n = byid.get(k)
        if n is None:
            bad.append('block %s is not in the edition' % k)
            continue
        if not n.find(lambda x: 'pb' in x.cls):
            bad.append('block %s has no "problems that stand on it" box' % k)
        for cd in n.find(lambda x: 'cd' in x.cls):
            if cd.tag != 'details':
                bad.append('block %s: a code box that does not open and close' % k)
    # every code box has a copy button and its code
    for cd in (x for x in nodes if 'cd' in x.cls):
        if not cd.find(lambda x: x.tag == 'button' and 'cp' in x.cls):
            bad.append('a code box without a copy button')
            break
        if not cd.find(lambda x: x.tag == 'pre'):
            bad.append('a code box without its code')
            break
    for p in (x for x in nodes if x.tag == 'details'):
        if not p.kids or p.kids[0].tag != 'summary':
            bad.append('a box whose first child is not its summary (id %s)' % p.attrs.get('id', '?'))
            break
    return bad


# ------------------------------------------------------------------ 1. Markdown cases

MD_CASES = [
    ('# Title\n\nA line.', ['<h3>Title</h3>', '<p>A line.</p>'], []),
    ('### Small', ['<h5>Small</h5>'], []),
    ('- one\n- two\n  still two\n- three', ['<ul><li>one</li><li>two still two</li><li>three</li></ul>'], []),
    ('1. first\n2. second', ['<ol><li>first</li><li>second</li></ol>'], ['<ul>']),
    ('| a | b |\n|---|:-:|\n| 1 | `x` |', ['<thead><tr><th>a</th><th>b</th></tr></thead>', '<td><code>x</code></td>'], ['---']),
    ('**bold** and *italic* and `a**b**c`', ['<b>bold</b>', '<i>italic</i>', '<code>a**b**c</code>'], ['<b>b</b>']),
    ('x * y * z stays', ['x * y * z stays'], ['<i>']),
    ('```java\nint a = 1 < 2 ? 1 : 0;\n```', ['class="cd"', 'class="cp"', 'int a = 1 &lt; 2 ? 1 : 0;'], ['<p>']),
    ('> a quote', ['<blockquote><p>a quote</p></blockquote>'], []),
    ('See [the page](https://example.org/x) and https://example.org/y now.', ['See the page and', '(address in the sources)'],
     ['example.org', 'https']),
    ('[label: documented] A story. [src: src-x]', ['class="lab lab-documented"', 'source: src-x'], ['[label']),
    ('**Logic** two plus two.', ['<p class="logic"><b>Logic</b> two plus two.</p>'], []),
    ('**Fact** it rains.', ['<p class="fact">'], []),
    ('**Story** once.', ['<p class="story">'], []),
    ('a <b>tag</b> & more', ['a &lt;b&gt;tag&lt;/b&gt; &amp; more'], ['<b>tag']),
    ('```\nopen fence with no end', ['open fence with no end', 'class="cp"'], []),
]


def markdown_tests():
    md = aibuild.Md(None)
    bad = []
    for src, want, avoid in MD_CASES:
        out = md.render(src)
        for w in want:
            if w not in out:
                bad.append('%r should give %r; got %r' % (src[:40], w, out[:200]))
        for w in avoid:
            if w in out:
                bad.append('%r should not give %r; got %r' % (src[:40], w, out[:200]))
    return bad


# ------------------------------------------------------------------ 2. a fixture with every kind of page

def make_fixture(tmp):
    """A copy of the real tables plus sample pages and code for the first axiom, the first block of layer 1,
    a chapter, a problem and a design. Nothing of it is written in the repository."""
    root = pathlib.Path(tmp) / 'ai'
    shutil.copytree(d.ROOT / 'data', root / 'data')
    a = aibuild.Atlas(root)
    stamp = '<!-- V1 · %s CST -->' % d.now().strftime('%Y-%m-%d %H:%M')
    (root / 'text').mkdir()
    (root / 'code' / 'atlas').mkdir(parents=True)
    (root / 'referee').mkdir()
    info = {}
    if a.ax:
        k = next(iter(a.ax))
        cls = d.class_name(k)
        java = 'package atlas;\n\npublic final class %s {\n    public static double one() { return 1 < 2 ? 1.0 : 0.0; }\n}' % cls
        (root / 'code' / 'atlas' / (cls + '.java')).write_text('// V1 · stamp\n' + java + '\n', encoding='utf-8')
        (root / 'referee' / ('Ax' + cls + '.java')).write_text('// V1 · stamp\npublic class Ax%s { }\n' % cls, encoding='utf-8')
        (root / 'text' / ('0-%s.md' % k)).write_text('\n'.join([
            stamp, '# %s · %s' % (k, a.ax[k]['name']), '', 'Axiom · family vectors · keep or derive: KEEP', '',
            '## The statement', '', 'The law. `x·y = Σ x_i y_i` and **bold** and *slanted*.', '',
            '| symbol | meaning |', '|---|---|', '| x | a vector |', '',
            '## Why it needs nothing earlier', '', '1. first reason', '2. second reason', '',
            '## The proof or the check', '', '- a point', '  carried on', '- another', '', '> a remark', '',
            '## Story', '', '[label: documented] An early use, with a source. [src: %s]' % (next(iter(a.sources), 'src-none')), '',
            '## The code', '', '```java', java, '```', '',
            '## Referee', '', '`Ax%s`: checks the law on whole numbers.' % cls, '']), encoding='utf-8')
        info['axiom'] = (k, cls)
    l1 = aibuild.blocks_of(a, 1)
    if l1:
        k = l1[0]
        cls = d.class_name(k)
        java = 'package atlas;\n\npublic final class %s {\n    public static double[] step(double[] w) { return w; }\n}' % cls
        (root / 'code' / 'atlas' / (cls + '.java')).write_text('// V1 · stamp\n' + java + '\n', encoding='utf-8')
        need = d.split_list(a.blocks[k]['needs'])
        (root / 'text' / ('1-%s.md' % k)).write_text('\n'.join([
            stamp, '# %s · %s' % (k, a.blocks[k]['name']), '', 'Layer 1 · level 1 · keep or derive: KEEP', '',
            '## The pressure', '', 'A guess cannot get better.', '',
            '## The block', '', '**Picture.** A dial.', '', '**Rule.** `y = w·x + b`.', '',
            '## Logic, Fact and Story', '', '**Logic** It is a sum.', '', '**Fact** none', '',
            '**Story** [label: unknown] Not known yet.', '',
            '## In numbers', '', 'See %s.' % (next(iter(a.drills), 'no drill')), '',
            '## In code', '', 'Uses: %s' % (', '.join('`%s`' % d.class_name(n) for n in need) or 'none'), '',
            '```java', java, '```', '', '## On the shelf', '', 'torch.nn.Linear', '', '## Referee', '', 'none: cited', '']),
            encoding='utf-8')
        info['block'] = (k, cls)
    (root / 'text' / '1-chapter.md').write_text(stamp + '\n# Layer 1 · One number to predict\n\nA short story that names %s.\n'
                                                % (l1[0] if l1 else 'nothing'), encoding='utf-8')
    if a.problems:
        p = sorted(a.problems)[0]
        (root / 'text' / ('problem-%s.md' % p)).write_text('\n'.join([
            stamp, '# %s · %s' % (p, a.problems[p]['title']), '', '## The ask', '', 'Ask.', '', '## The walk', '', 'Walk.', '',
            '## The answer', '', '```java', 'import atlas.*;', 'public class P { }', '```', '']), encoding='utf-8')
        info['problem'] = p
    if a.designs:
        s = sorted(a.designs)[0]
        (root / 'text' / ('design-%s.md' % s)).write_text(stamp + '\n# %s\n\n## The ask\n\nA system.\n\n## Alternatives not taken\n\n- one\n- two\n' % s,
                                                          encoding='utf-8')
        info['design'] = s
    return root, info


def fixture_tests(tmp):
    root, info = make_fixture(tmp)
    out = pathlib.Path(tmp) / 'fixture.html'
    _, text = aibuild.write(out, root)
    a = aibuild.Atlas(root)
    bad = structure_problems(text, a)
    t = Tree(text)
    byid = {n.attrs['id']: n for n in t.root.walk() if 'id' in n.attrs}

    def has(fragment, why):
        if fragment not in text:
            bad.append('fixture: %s (looked for %r)' % (why, fragment))
    if 'axiom' in info:
        k, cls = info['axiom']
        n = byid.get(k)
        open_boxes = [x for x in n.walk() if 'cd' in x.cls and 'open' in x.cls] if n else []
        if not open_boxes:
            bad.append('fixture: the axiom code box is not open')
        has('public static double one() { return 1 &lt; 2 ? 1.0 : 0.0; }', 'the axiom code is shown and escaped')
        has('<thead><tr><th>symbol</th><th>meaning</th></tr></thead>', 'the axiom table has its head')
        has('<ol><li>first reason</li><li>second reason</li></ol>', 'a numbered list')
        has('<li>a point carried on</li>', 'a list item with a continuation line')
        has('<blockquote>', 'a block quote')
        has('class="lab lab-documented"', 'the story label')
        has('<i>slanted</i>', 'italic')
        has('The referee: Ax%s' % cls, 'the axiom referee box')
        if 'https://' in text or 'http://' in text:
            bad.append('fixture: a source web address reached the edition')
    if 'block' in info:
        k, cls = info['block']
        n = byid.get(k)
        if n is not None and not [x for x in n.walk() if x.tag == 'details' and 'cd' in x.cls]:
            bad.append('fixture: the block code is not in a box that opens')
        has('<p class="logic"><b>Logic</b> It is a sum.</p>', 'the Logic paragraph has its colour')
        has('<p class="fact"><b>Fact</b> none</p>', 'the Fact paragraph has its colour')
        has('<p class="story"><b>Story</b>', 'the Story paragraph has its colour')
        has('class="chip kd-keep"', 'the KEEP chip')
    has('A short story that names', 'the chapter is shown')
    if 'problem' in info:
        has('import atlas.*;', 'the problem Java is shown')
    if 'design' in info:
        has('<ul><li>one</li><li>two</li></ul>', 'the design alternatives are a list')
    return bad, text


# ------------------------------------------------------------------ 4. the phone test in headless Chrome

HARNESS_BEFORE = ('<script>window.__e1={errors:[]};window.addEventListener("error",function(e){'
                  'window.__e1.errors.push(String((e&&e.message)||e))});</script>')
HARNESS_AFTER = r'''<script>window.addEventListener("load",function(){var R={};try{
var W=window.innerWidth;R.width=W;R.scripts=document.scripts.length-2;
function over(){var o=document.documentElement.scrollWidth>W+1||document.body.scrollWidth>W+1;var wide=[];
var all=document.body.getElementsByTagName("*");for(var i=0;i<all.length&&wide.length<6;i++){var el=all[i];
if(el.closest&&el.closest(".tw"))continue;var r=el.getBoundingClientRect();if(r.width>0&&r.right>W+1){wide.push(el.tagName+(el.id?"#"+el.id:"")+(el.className?"."+String(el.className).split(" ")[0]:"")+" right="+Math.round(r.right))}}
return {over:o,wide:wide}}
R.closed=over();
var all=document.querySelector('[data-scope="all"][data-act="open"]');if(all){all.click()}
var ds=document.querySelectorAll("details");var shut=0;for(var i=0;i<ds.length;i++){if(!ds[i].open)shut++}
R.details=ds.length;R.closedAfterExpand=shut;R.expanded=over();
var none=document.querySelector('[data-scope="all"][data-act="close"]');if(none){none.click()}
var open=0;for(var i=0;i<ds.length;i++){if(ds[i].open)open++}R.openAfterCollapse=open;
var sec=null;var ss=document.querySelectorAll("section");for(var i=0;i<ss.length;i++){if(ss[i].querySelector("details.bk")){sec=ss[i];break}}
if(sec){sec.querySelector('[data-act="open"]').click();var inS=sec.querySelectorAll("details"),ok=true;for(var i=0;i<inS.length;i++){if(!inS[i].open)ok=false}
var outside=0;for(var i=0;i<ds.length;i++){if(ds[i].open&&!sec.contains(ds[i]))outside++}R.sectionExpand=ok;R.sectionOutside=outside;
sec.querySelector('[data-act="close"]').click()}else{R.sectionExpand=null}
var link=document.querySelector('#s-contents a[href^="#B-"]');if(link){var id=link.getAttribute("href").slice(1);link.click();
var tg=document.getElementById(id);R.tocOpens=!!(tg&&tg.open);R.tocTarget=id}else{R.tocOpens=null}
R.copyButtons=document.querySelectorAll("button.cp").length;R.codeBoxes=document.querySelectorAll(".cd").length;
R.openAxiomCode=document.querySelectorAll("article.ax .cd.open").length;
}catch(err){R.harness=String(err)}R.errors=window.__e1.errors;
window.parent.postMessage("E1RESULT"+JSON.stringify(R)+"E1END","*")});</script>'''

# Headless Chrome makes no window narrower than 500 pixels, so the phone is a frame of the phone's width inside a page.
FRAME = ('<!DOCTYPE html><meta charset="utf-8"><body style="margin:0"><script>window.addEventListener("message",function(e){'
         'if(typeof e.data==="string"&&e.data.indexOf("E1RESULT")===0){var p=document.createElement("pre");'
         'p.id="e1-result";p.textContent=e.data;document.body.appendChild(p)}});</script>'
         '<iframe src="phone.html" width="%d" height="932" style="border:0;display:block"></iframe></body>')


def find_chrome():
    tried = []
    env = os.environ.get('AIBUILD_CHROME')
    cands = ([env] if env else []) + ['google-chrome', 'google-chrome-stable', 'chromium', 'chromium-browser', 'chrome',
                                      '/usr/bin/google-chrome', '/opt/google/chrome/chrome', '/usr/bin/chromium',
                                      '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome']
    home = pathlib.Path.home() / '.cache' / 'ms-playwright'
    if home.is_dir():
        cands += [str(p) for p in sorted(home.glob('chromium*/chrome-linux*/chrome'))]
        cands += [str(p) for p in sorted(home.glob('chromium_headless_shell*/chrome-linux*/headless_shell'))]
    for c in cands:
        tried.append(c)
        p = shutil.which(c) if os.sep not in c else (c if os.path.isfile(c) and os.access(c, os.X_OK) else None)
        if p:
            return p, tried
    return None, tried


def phone_test(text, tmp):
    """(problems, notes). Problems empty means PASS. Missing Chrome is a problem: the test did not run."""
    chrome, tried = find_chrome()
    if not chrome:
        return ['no headless Chrome found (tried %s); the phone test did not run' % ', '.join(tried[:6])], []
    i = text.find('<script>')
    j = text.rfind('</body>')
    if i < 0 or j < 0:
        return ['the edition has no script or no </body>; cannot add the test harness'], []
    page = text[:i] + HARNESS_BEFORE + text[i:j] + HARNESS_AFTER + text[j:]
    (pathlib.Path(tmp) / 'phone.html').write_text(page, encoding='utf-8')
    f = pathlib.Path(tmp) / 'frame.html'
    f.write_text(FRAME % PHONE_WIDTH, encoding='utf-8')
    prof = pathlib.Path(tmp) / 'chrome-profile'
    base = ['--no-sandbox', '--disable-gpu', '--hide-scrollbars', '--no-first-run', '--disable-extensions',
            '--disable-component-update', '--disable-background-networking',
            '--user-data-dir=%s' % prof, '--window-size=%d,932' % PHONE_WIDTH, '--virtual-time-budget=15000', '--dump-dom',
            f.resolve().as_uri()]
    # The harness script's own source holds the two markers too, so only the element it writes counts as a result.
    result = re.compile(r'<pre id="e1-result">E1RESULT(.*?)E1END</pre>', re.S)
    out, last = '', ''
    for mode in ('--headless=new', '--headless'):
        try:
            p = subprocess.run([chrome, mode] + base, capture_output=True, text=True, timeout=180)
        except (OSError, subprocess.TimeoutExpired) as e:
            last = 'Chrome did not run: %s' % e
            continue
        out = p.stdout
        if result.search(out):
            break
        last = 'Chrome gave no result (exit %s): %s' % (p.returncode, (p.stderr or '').strip().splitlines()[-1:] or '')
    m = result.search(out)
    if not m:
        return [last or 'Chrome gave no result'], []
    import html as h
    try:
        r = json.loads(h.unescape(m.group(1)))
    except ValueError as e:
        return ['the harness result is not readable: %s' % e], []
    bad, notes = [], ['Chrome: %s' % chrome, 'viewport width %s' % r.get('width')]
    if r.get('harness'):
        bad.append('the harness failed: %s' % r['harness'])
    if r.get('width') not in (PHONE_WIDTH,):
        bad.append('the window was %s pixels wide, not %d' % (r.get('width'), PHONE_WIDTH))
    if r.get('errors'):
        bad.append('script errors: ' + '; '.join(r['errors'][:4]))
    if r.get('scripts') != 1:
        bad.append('the page has %s scripts, not 1' % r.get('scripts'))
    for state in ('closed', 'expanded'):
        s = r.get(state) or {}
        if s.get('over'):
            bad.append('sideways overflow with every box %s: %s' % (state, ', '.join(s.get('wide', [])) or 'the page is wider than the screen'))
    if r.get('closedAfterExpand'):
        bad.append('"Expand everything" left %s boxes closed' % r['closedAfterExpand'])
    if r.get('openAfterCollapse'):
        bad.append('"Collapse everything" left %s boxes open' % r['openAfterCollapse'])
    if r.get('sectionExpand') is False or r.get('sectionOutside'):
        bad.append('a section\'s "Expand all" did not open exactly its own boxes')
    if r.get('tocOpens') is False:
        bad.append('a tap on the contents link to %s did not open the block' % r.get('tocTarget'))
    if r.get('copyButtons', 0) < r.get('codeBoxes', 0):
        bad.append('%s code boxes but only %s copy buttons' % (r.get('codeBoxes'), r.get('copyButtons')))
    notes.append('%s boxes; %s code boxes, %s open on axioms' % (r.get('details'), r.get('codeBoxes'), r.get('openAxiomCode')))
    return bad, notes


def js_syntax(text, tmp):
    """The script parses under Node, when Node is there (a quick extra; the phone test is the real one)."""
    node = shutil.which('node')
    m = re.search(r'<script>(.*?)</script>', text, re.S)
    if not node or not m:
        return None
    f = pathlib.Path(tmp) / 'edition.js'
    f.write_text(m.group(1), encoding='utf-8')
    p = subprocess.run([node, '--check', str(f)], capture_output=True, text=True, timeout=60)
    return (p.stderr or p.stdout).strip() if p.returncode else ''


# ------------------------------------------------------------------ the run

def report(name, bad, notes=()):
    print('%-9s %s' % (name, 'PASS' if not bad else 'FAIL'))
    for b in bad[:25]:
        print('          - ' + b)
    if len(bad) > 25:
        print('          - ... and %d more' % (len(bad) - 25))
    for n in notes:
        print('          . ' + n)
    return not bad


def main(argv):
    ok = True
    with tempfile.TemporaryDirectory() as tmp:
        ok &= report('MARKDOWN', markdown_tests(), ['%d cases' % len(MD_CASES)])
        fb, ftext = fixture_tests(tmp)
        js = js_syntax(ftext, tmp)
        if js:
            fb.append('the script does not parse: ' + js.splitlines()[-1])
        ok &= report('FIXTURE', fb, ['script parses under Node' if js == '' else 'Node not found: script syntax not checked here'])
        path = pathlib.Path(tmp) / 'edition.html'
        _, text = aibuild.write(path, d.ROOT)
        a = aibuild.Atlas(d.ROOT)
        ok &= report('EDITION', structure_problems(text, a), ['%d KB, %d axioms, %d blocks' % (len(text.encode()) // 1024, len(a.ax), len(a.blocks))])
        pb, pn = phone_test(text, tmp)
        if not pb:
            fpb, _ = phone_test(ftext, tmp)
            pb += ['fixture: ' + x for x in fpb]
        ok &= report('PHONE', pb, pn)
    print('EDITION TESTS %s' % ('PASSED' if ok else 'FAILED'))
    return 0 if ok else 1


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
