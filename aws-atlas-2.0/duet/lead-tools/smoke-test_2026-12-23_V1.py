# V1 · 2026-12-23 10:32 CST
# Smoke test of the controls of a reading edition in headless Chrome: search, theme switch, page-level and layer-level Expand all / Collapse all,
# the cover-the-rules switch, the dependency map buttons and a Copy button. Reports counts before and after each click and any script error.
# Usage (from aws-atlas-2.0): python3 -I duet/lead-tools/smoke-test_2026-12-23_V1.py build/EDITION.html /tmp/WORKDIR
# Expected: search finds quorum and nothing for nonsense; the theme switches both ways; page-level Collapse all gives 0 open and Expand all gives all open;
# a layer keeps itself open when its own buttons are used; the cover switch and the map work; SCRIPT ERRORS is 0. In headless Chrome a scripted Copy click
# ends in "Copy failed" (it is not a real tap); that is expected there. Needs google-chrome; the work folder is scratch.
import os
import re
import subprocess
import sys

ed, work = sys.argv[1], sys.argv[2]
os.makedirs(work, exist_ok=True)
s = open(ed, encoding='utf-8').read()
JS = r"""
<script id="smoketest">
(function () {
  var errs = [];
  window.addEventListener('error', function (e) { errs.push(String(e.message)); });
  var out = [];
  function log(x) { out.push(x); }
  function openCount(root) { var n = 0; root.querySelectorAll('details').forEach(function (d) { if (d.open) n++; }); return n; }
  function byText(root, txt, notIn) {
    var bs = Array.prototype.slice.call(root.querySelectorAll('button'));
    return bs.filter(function (b) { return b.textContent.trim() === txt && (!notIn || !b.closest(notIn)); })[0];
  }
  function fire(el, type) { el.dispatchEvent(new Event(type, { bubbles: true })); }
  window.addEventListener('load', function () {
    setTimeout(function () {
      try {
        var total = document.querySelectorAll('details').length;
        log('details total=' + total + ' open at start=' + openCount(document));
        // 1 search
        var q = document.getElementById('q'), hits = document.getElementById('hits');
        q.value = 'quorum'; fire(q, 'input'); fire(q, 'keyup');
        var links = hits.querySelectorAll('a').length;
        log('search quorum: hit links=' + links + ' first=' + (hits.textContent || '').trim().slice(0, 80).replace(/\s+/g, ' '));
        q.value = 'zzzzqqq'; fire(q, 'input'); fire(q, 'keyup');
        log('search nonsense: hit links=' + hits.querySelectorAll('a').length + ' text=' + (hits.textContent || '').trim().slice(0, 60).replace(/\s+/g, ' '));
        q.value = ''; fire(q, 'input'); fire(q, 'keyup');
        // 2 theme
        var th = document.getElementById('th');
        var t0 = document.documentElement.getAttribute('data-theme');
        th.click(); var t1 = document.documentElement.getAttribute('data-theme');
        th.click(); var t2 = document.documentElement.getAttribute('data-theme');
        log('theme: start=' + t0 + ' after click=' + t1 + ' after second click=' + t2);
        // 3 page level expand / collapse
        var ea = byText(document, 'Expand all', '.lh'), ca = byText(document, 'Collapse all', '.lh');
        log('page-level buttons found: expand=' + !!ea + ' collapse=' + !!ca);
        if (ca) { ca.click(); log('after page Collapse all: open=' + openCount(document)); }
        if (ea) { ea.click(); log('after page Expand all: open=' + openCount(document)); }
        // 4 layer level
        var lay = document.getElementById('layer-2');
        var lea = byText(lay, 'Expand all'), lca = byText(lay, 'Collapse all');
        log('layer-2 open before=' + lay.open + ' inner open=' + openCount(lay));
        if (lca) { lca.click(); log('after layer-2 Collapse all: layer open=' + lay.open + ' inner open=' + openCount(lay)); }
        if (lea) { lea.click(); log('after layer-2 Expand all: layer open=' + lay.open + ' inner open=' + openCount(lay)); }
        // 5 cover the rules
        var mc = document.getElementById('memocover');
        var grid = document.querySelector('.memogrid');
        if (mc && grid) {
          var c0 = grid.classList.contains('cover');
          mc.click();
          var c1 = grid.classList.contains('cover');
          var items = grid.querySelectorAll('code').length;
          var first = grid.querySelector('code');
          if (first) first.click();
          var rev = grid.querySelectorAll('code.rev').length;
          log('cover switch: type=' + mc.tagName + ' cover before=' + c0 + ' after=' + c1 + ' rule codes=' + items + ' revealed after clicking one=' + rev + ' count text=' + (document.getElementById('memocount') ? document.getElementById('memocount').textContent.trim().slice(0, 60) : '-'));
          mc.click();
          log('cover switch again: cover=' + grid.classList.contains('cover'));
        } else { log('cover switch: missing ' + !!mc + ' ' + !!grid); }
        // 6 dependency map
        var mb = document.querySelector('button.mc');
        var mi = document.getElementById('mapinfo');
        if (mb && mi) { var m0 = mi.textContent.trim().slice(0, 40); mb.click(); log('map: button=' + mb.textContent.trim().slice(0, 30) + ' info before=' + m0 + ' | after=' + mi.textContent.trim().slice(0, 90).replace(/\s+/g, ' ')); }
        else { log('map: missing button or info ' + !!mb + ' ' + !!mi); }
        // 7 copy
        var cp = document.querySelector('.cp');
        if (cp) { var tb = cp.textContent; try { cp.click(); } catch (e) { errs.push('copy click: ' + e); } log('copy: before=' + tb + ' after=' + cp.textContent + ' class=' + cp.className); }
        // 8 full screen
        var fs = document.getElementById('fs');
        if (fs) { try { fs.click(); log('fullscreen button clicked without a throw'); } catch (e) { errs.push('fs click: ' + e); } }
      } catch (e) { errs.push('TEST ERROR ' + e + ' ' + (e.stack || '').slice(0, 300)); }
      setTimeout(function () {
        var cp2 = document.querySelector('.cp');
        if (cp2) log('copy 600 ms later: label=' + cp2.textContent + ' class=' + cp2.className);
        var pre = document.createElement('pre'); pre.id = 'smoke';
        pre.textContent = out.join('\n') + '\nSCRIPT ERRORS: ' + errs.length + (errs.length ? '\n' + errs.join('\n') : '');
        document.body.appendChild(pre);
      }, 600);
    }, 2500);
  });
})();
</script>
"""
assert s.count('</body>') == 1
p = os.path.join(work, 'smoke.html')
open(p, 'w', encoding='utf-8').write(s.replace('</body>', JS + '</body>'))
r = subprocess.run(['timeout', '170', 'google-chrome', '--headless=new', '--no-sandbox', '--disable-gpu', '--window-size=1100,900',
                    '--virtual-time-budget=30000', '--dump-dom', 'file://' + p], capture_output=True, text=True, errors='replace')
m = re.search(r'<pre id="smoke">(.*?)</pre>', r.stdout, re.S)
print('chrome exit', r.returncode)
txt = (m.group(1) if m else 'NO RESULT')
print(txt.replace('&gt;', '>').replace('&lt;', '<').replace('&amp;', '&')[:5000])
