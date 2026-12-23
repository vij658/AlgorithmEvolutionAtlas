# V1 · 2026-12-23 00:47 CST
"""genbuild.py: a first, plain reading edition of the Gen AI Atlas as one self-contained HTML file.

  python3 -I tools/genbuild.py               write build/genai-atlas-reading-edition_<date>_V<n>.html (n counts up)
  python3 -I tools/genbuild.py --out FILE    write FILE instead (no version counting)
  python3 -I tools/genbuild.py test          the edition tests (METHOD 9); job E1 completes them

It shows the layers, the axioms, every block in order of need with its page when one exists, the problems that stand
on each block, the dated facts and the memory list. No CDN, no web address, one script, full width. Job E1 (card
duet/jobs/E1.md) replaces or extends it: the colours, the contents list, the headless phone test.
"""
import argparse
import html
import pathlib
import re
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import gencheck  # noqa: E402
import gendata as d  # noqa: E402

esc = html.escape
NAME = 'genai-atlas-reading-edition'


def inline(s):
    s = esc(s, quote=False)
    s = re.sub(r'`([^`]+)`', r'<code>\1</code>', s)
    s = re.sub(r'\*\*([^*]+)\*\*', r'<b>\1</b>', s)
    return s


def code_box(code):
    return '<div class="cd"><button type="button" class="cp">Copy</button><pre>%s</pre></div>' % esc(code)


def md(text):
    """The small part of Markdown our pages use: headings, paragraphs, lists, tables, fenced code."""
    out, para, items, rows, code = [], [], [], [], None

    def flush():
        if para:
            out.append('<p>%s</p>' % inline(' '.join(para)))
            para.clear()
        if items:
            out.append('<ul>%s</ul>' % ''.join('<li>%s</li>' % inline(x) for x in items))
            items.clear()
        if rows:
            cells = [[c.strip() for c in r.strip().strip('|').split('|')] for r in rows
                     if not re.match(r'^\|[\s:|-]+\|?$', r.strip())]
            out.append('<div class="tw"><table>%s</table></div>' % ''.join(
                '<tr>%s</tr>' % ''.join('<td>%s</td>' % inline(c) for c in r) for r in cells))
            rows.clear()
    for ln in text.split('\n'):
        if code is not None:
            if ln.startswith('```'):
                out.append(code_box('\n'.join(code)))
                code = None
            else:
                code.append(ln)
        elif ln.startswith('```'):
            flush()
            code = []
        elif ln.startswith('#'):
            flush()
            out.append('<h4>%s</h4>' % inline(ln.lstrip('# ')))
        elif ln.startswith('|'):
            rows.append(ln)
        elif ln.startswith('- '):
            items.append(ln[2:])
        elif not ln.strip():
            flush()
        else:
            para.append(ln.strip())
    flush()
    return ''.join(out)


def page_body(path):
    if not path.exists():
        return ''
    lines = path.read_text(encoding='utf-8').splitlines()[1:]
    if lines and lines[0].startswith('# '):
        lines = lines[1:]
    return md('\n'.join(lines))


def build(version, when):
    ax, blocks, needs = gencheck.load_all()
    levels = gencheck.levels_of(blocks)
    layers = {int(r['layer']): r for r in d.rows('layers.csv')}
    titles = {}
    for fn, key in (('problems.csv', 'problem_id'), ('drills.csv', 'drill_id'), ('designs.csv', 'design_id')):
        for r in d.rows(fn):
            titles[r[key]] = r['title']
    placed = {}
    for r in d.rows('placements.csv'):
        placed.setdefault(r['block_id'], []).append(r['problem_id'])
    facts = {}
    for r in d.rows('facts.csv'):
        if r['status'] == 'ok' and r['about']:
            facts.setdefault(r['about'], []).append(r)
    nav, out = [], []

    def fact_lines(k):
        return ''.join('<p class="fact">%s <small>%s, as of %s</small></p>' % (inline(r['claim']), r['fact_id'], r['as_of'])
                       for r in facts.get(k, []))

    def need_links(r):
        return ', '.join('<span class="ext">%s</span>' % esc(x) if x.startswith('ai/') else '<a href="#%s">%s</a>' % (x, x)
                         for x in d.split_list(r['needs']))

    nav.append('<a href="#l0">Axioms</a>')
    out.append('<section id="l0"><h2>Layer 0 · Axioms</h2><p>%s</p>' % inline(layers.get(0, {}).get('opens_with', '')))
    for i, (k, a) in enumerate(ax.items()):
        hue = int((i * 137.508 + 20) % 360)
        code = ''
        cp = d.ROOT / 'code' / 'atlas' / (d.class_name(k) + '.java')
        page = d.ROOT / 'text' / ('0-%s.md' % k)
        if cp.exists() and not page.exists():
            code = code_box('\n'.join(cp.read_text(encoding='utf-8').splitlines()[1:]).strip('\n'))
        out.append('<div class="ax" style="--h:%d" id="%s"><h3>%s <small>%s · %s · KEEP</small></h3><p>%s</p>%s%s%s</div>' % (
            hue, k, esc(a['name']), k, a['kind'], inline(a['statement']), fact_lines(k), code, page_body(page)))
    out.append('</section>')
    for n in range(1, 11):
        ids = sorted((k for k, r in blocks.items() if r['layer'] == str(n)), key=lambda k: (levels.get(k, 0), k))
        ly = layers.get(n, {})
        nav.append('<a href="#l%d">%d</a>' % (n, n))
        chapter = page_body(d.ROOT / 'text' / ('%d-chapter.md' % n))
        out.append('<section id="l%d"><h2>Layer %d · %s</h2><p><b>What broke below.</b> %s</p>%s' % (
            n, n, esc(ly.get('name', '')), inline(ly.get('breaks_below', '')), chapter))
        for k in ids:
            r = blocks[k]
            used = placed.get(k, [])
            stand = ''
            if used:
                stand = '<details><summary>Problems that stand on it (%d)</summary><ul>%s</ul></details>' % (
                    len(used), ''.join('<li>%s %s</li>' % (p, esc(titles.get(p, ''))) for p in used))
            see = ''
            if r['see_also']:
                see = '<p class="see">See also (AWS Atlas): %s</p>' % esc(r['see_also'].replace('|', ', '))
            body = page_body(d.ROOT / 'text' / ('%d-%s.md' % (n, k)))
            out.append('<details class="bk" id="%s"><summary><b>%s</b> <small>%s · %s</small></summary><p class="note">%s</p>'
                       '<p class="needs">Needs: %s</p>%s%s%s%s</details>' % (
                           k, esc(r['name']), k, r['keep'], inline(r['note']), need_links(r), see,
                           fact_lines(k), body, stand))
        out.append('</section>')
    keep = ''.join('<p><b>Layer %d.</b> %s</p>' % (n, ', '.join(
        '<a href="#%s">%s</a>' % (k, esc(blocks[k]['name'])) for k in sorted(blocks, key=lambda k: (levels.get(k, 0), k))
        if blocks[k]['layer'] == str(n) and blocks[k]['keep'] == 'KEEP') or 'none') for n in range(1, 11))
    head = ('<h1>Gen AI Atlas</h1><p>Version %d, %s CST. %d axioms and %d blocks. Facts carry the date they were read.</p>'
            '<p><button type="button" data-a="1">Expand all</button> <button type="button" data-a="0">Collapse all</button></p>'
            '<details><summary><b>Memory list (KEEP)</b></summary><p>All %d axioms, and these blocks.</p>%s</details>'
            % (version, when, len(ax), len(blocks), len(ax), keep))
    return ('<!-- V%d · %s CST -->\n<!DOCTYPE html><html lang="en"><head><meta charset="utf-8">'
            '<meta name="viewport" content="width=device-width, initial-scale=1"><title>Gen AI Atlas V%d</title><style>%s</style></head>'
            '<body><nav>%s</nav><main>%s%s</main><script>%s</script></body></html>\n') % (
        version, when, version, CSS, ' '.join(nav), head, ''.join(out), JS)


CSS = ('*{box-sizing:border-box}body{margin:0;font:16px/1.5 system-ui,sans-serif;color:#14181f;background:#fff;overflow-wrap:anywhere}'
       'nav{position:sticky;top:0;background:#eef2f7;padding:.4rem .6rem;display:flex;flex-wrap:wrap;gap:.6rem}'
       'main{padding:.4rem .6rem 3rem}h2{border-bottom:3px solid #2a5db0}small{color:#5a6472;font-weight:400}'
       '.ax{border-left:6px solid hsl(var(--h) 60% 45%);background:hsl(var(--h) 70% 96%);padding:.2rem .6rem;margin:.6rem 0}'
       '.ax h3{margin:.3rem 0}.bk{border:1px solid #c9d4e3;border-radius:.4rem;padding:.3rem .6rem;margin:.4rem 0}'
       '.needs,.note,.see{margin:.25rem 0}.see,.ext{color:#5a6472}.fact{background:#fff4d6;padding:.2rem .5rem;border-radius:.3rem}'
       '.cd{border:1px solid #c9d4e3;border-radius:.3rem;margin:.4rem 0;background:#f6f8fb}.cd button{float:right;margin:.2rem}'
       'pre{margin:0;padding:.5rem;white-space:pre-wrap;font:13px/1.4 ui-monospace,monospace}.tw{overflow-x:auto}'
       'td{border:1px solid #c9d4e3;padding:.2rem .4rem;vertical-align:top}button{font:inherit;padding:.2rem .6rem}')

JS = ("document.addEventListener('click',function(e){var t=e.target;if(!t.closest)return;var b=t.closest('button');"
      "if(b&&b.classList.contains('cp')){var x=b.parentNode.querySelector('pre').textContent;"
      "if(navigator.clipboard){navigator.clipboard.writeText(x).then(function(){b.textContent='Copied'},function(){b.textContent='Copy failed'})}"
      "else{b.textContent='Copy failed'}return}"
      "if(b&&b.dataset.a){var ds=document.querySelectorAll('details');for(var i=0;i<ds.length;i++){ds[i].open=b.dataset.a==='1'}return}"
      "var a=t.closest('a[href^=\"#\"]');if(a){var el=document.getElementById(a.getAttribute('href').slice(1));"
      "while(el){if(el.tagName==='DETAILS')el.open=true;el=el.parentElement}}});")


def write(out=None):
    when = d.now().strftime('%Y-%m-%d %H:%M')
    if out:
        path, version = pathlib.Path(out), 1
    else:
        folder = d.ROOT / 'build'
        folder.mkdir(exist_ok=True)
        version = 1 + max([int(m.group(1)) for p in folder.glob(NAME + '_*_V*.html')
                           for m in [re.search(r'_V(\d+)\.html$', p.name)] if m] or [0])
        path = folder / ('%s_%s_V%d.html' % (NAME, when[:10], version))
    text = build(version, when)
    path.write_text(text, encoding='utf-8')
    return path, text


def structure_problems(text):
    bad = []
    if len(re.findall(r'<script\b', text)) != 1:
        bad.append('there is not exactly one script')
    if re.search(r'https?://|<link\b|\bsrc=', text):
        bad.append('a web address, a link element or a src attribute')
    ids = set(re.findall(r'\bid="([^"]+)"', text))
    lost = sorted({h for h in re.findall(r'href="#([^"]+)"', text) if h not in ids})
    if lost:
        bad.append('links with no target: ' + ', '.join(lost[:8]))
    return bad


def main(argv):
    ap = argparse.ArgumentParser()
    ap.add_argument('what', nargs='?', default='build', choices=['build', 'test'])
    ap.add_argument('--out')
    a = ap.parse_args(argv)
    if a.what == 'test':
        with tempfile.TemporaryDirectory() as tmp:
            _, text = write(pathlib.Path(tmp) / 'edition.html')
        bad = structure_problems(text)
        for b in bad:
            print(b)
        print('STRUCTURE %s' % ('FAILED' if bad else 'OK'))
        print('NOT TESTED: the headless phone test at 430 pixels (no script error, no sideways overflow) is job E1; '
              'the edition tests do not pass yet')
        return 1
    path, text = write(a.out)
    bad = structure_problems(text)
    print('wrote %s (%d KB)' % (path, len(text.encode()) // 1024))
    for b in bad:
        print('PROBLEM ' + b)
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
