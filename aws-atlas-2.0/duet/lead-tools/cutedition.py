# V1 · 2026-12-22 10:23 CST
"""cutedition.py: cut a few boxes out of a built reading edition into a small page that a headless browser can screenshot.

The whole edition is 2.5 MB and a screenshot of it comes out blank, and so does any screenshot of an address with a #fragment, so look at a part:

  python3 -I duet/lead-tools/cutedition.py EDITION.html OUT.html rungs AR-03,AR-05
  python3 -I duet/lead-tools/cutedition.py EDITION.html OUT.html types AF-04,AF-12 dark
  google-chrome --headless=new --no-sandbox --disable-gpu --hide-scrollbars --window-size=430,2400 --screenshot=OUT.png file://$PWD/OUT.html

then read OUT.png with the Read tool. Kinds: rungs (AR-NN), types (AF-NN), blocks (B-name), designs (DS-NNN). Every picked box is opened. The word "dark" forces the
dark theme (the page script starts light). Use window width 430 for a phone and 1300 for a desktop; make the window tall enough for the boxes.
"""
import re
import sys

PREFIX = {'rungs': 'ar-', 'types': 'af-', 'blocks': 'b-', 'designs': 'ds-'}


def box(h, kind, ident):
    m = re.search(r'<details\b[^>]*\bid="%s%s"[^>]*>' % (PREFIX[kind], re.escape(ident)), h)
    if not m:
        raise SystemExit('no %s box %s in the edition' % (kind, ident))
    depth = 0
    for t in re.finditer(r'<details\b|</details>', h[m.start():]):
        depth += 1 if t.group(0).startswith('<details') else -1
        if depth == 0:
            text = h[m.start():m.start() + t.end()]
            return text if re.search(r'\sopen\b', m.group(0)) else text.replace('<details', '<details open', 1)
    raise SystemExit('the box %s is not closed' % ident)


def main(argv):
    if len(argv) < 5 or argv[3] not in PREFIX:
        print(__doc__)
        return 2
    src, out, kind, ids = argv[1], argv[2], argv[3], argv[4].split(',')
    h = open(src, encoding='utf-8').read()
    be = h.index('>', h.index('<body')) + 1
    top = h[be:h.index('<details class="lay"', be)]
    head = top[:top.index('</header>') + len('</header>')]
    script = h[h.rindex('<script'):]
    if 'dark' in argv[5:]:
        old = "setTheme(saved==='dark'?'dark':'light');"
        if old not in script:
            raise SystemExit('the theme line of the page script was not found')
        script = script.replace(old, "setTheme('dark');")
    body = ''.join(box(h, kind, i) for i in ids)
    page = (h[:be] + head + '<details class="lay" open style="--h:190"><summary class="lh"><h2>Cut of the reading edition</h2></summary>'
            '<details class="sec" data-scope open><summary class="sh"><h3>%s</h3></summary><div class="grid dsg">%s</div></details></details>' % (kind, body) + script)
    open(out, 'w', encoding='utf-8').write(page)
    print('wrote %s (%d bytes, %d boxes)' % (out, len(page), len(ids)))
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
