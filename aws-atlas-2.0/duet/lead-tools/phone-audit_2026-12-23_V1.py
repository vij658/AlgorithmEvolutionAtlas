# V1 · 2026-12-23 10:18 CST
# Phone-width audit of a reading edition: opens every details element, then lists the elements that stick out past the right edge
# (ignoring svg parts and anything inside a box that scrolls sideways).
# Usage (from aws-atlas-2.0): python3 -I duet/lead-tools/phone-audit_2026-12-23_V1.py build/EDITION.html /tmp/WORKDIR 390 360
# The list of elements printed for 390 and for 360 must be empty. Needs google-chrome; the work folder is scratch, not in the repository.
# At 320 pixels six Copy buttons stand a few pixels over the edge (left alone: no current phone is that narrow).
import os
import re
import subprocess
import sys

ed, work = sys.argv[1], sys.argv[2]
widths = [int(x) for x in sys.argv[3:]]
os.makedirs(work, exist_ok=True)
s = open(ed, encoding='utf-8').read()
JS = r"""
<script id="mobaudit">
window.addEventListener('load', function () {
  setTimeout(function () {
    var pre = document.createElement('pre'); pre.id = 'mobres';
    try {
      var ds = document.querySelectorAll('details'); var nd = ds.length;
      ds.forEach(function (d) { d.open = true; });
      var vw = document.documentElement.clientWidth;
      var all = document.body.querySelectorAll('*');
      var out = [];
      function insideSvg(el) { var p = el.parentElement; while (p) { if (p.tagName.toLowerCase() === 'svg') return true; p = p.parentElement; } return false; }
      function scrolls(el) {
        var p = el.parentElement;
        while (p && p !== document.body) {
          var cs = getComputedStyle(p);
          if (cs.overflowX === 'auto' || cs.overflowX === 'scroll') return true;
          p = p.parentElement;
        }
        return false;
      }
      for (var i = 0; i < all.length; i++) {
        var el = all[i];
        if (insideSvg(el)) continue;
        var r = el.getBoundingClientRect();
        if (r.width === 0 || r.height === 0) continue;
        if (r.right > vw + 1 && !scrolls(el)) {
          out.push(el.tagName + ' w=' + Math.round(r.width) + ' right=' + Math.round(r.right) + ' text=' + (el.textContent || '').slice(0, 60).replace(/\s+/g, ' '));
          if (out.length >= 40) break;
        }
      }
      pre.textContent = 'VW=' + vw + ' docScrollW=' + document.documentElement.scrollWidth + ' details=' + nd + ' elements=' + all.length + ' offenders=' + out.length + '\n' + out.join('\n');
    } catch (e) { pre.textContent = 'ERROR ' + e; }
    document.body.appendChild(pre);
  }, 2500);
});
</script>
"""
assert s.count('</body>') == 1
open(os.path.join(work, 'mobile.html'), 'w', encoding='utf-8').write(s.replace('</body>', JS + '</body>'))
for w in widths:
    wrap = """<!doctype html><meta charset="utf-8"><body style="margin:0">
<iframe id="f" src="mobile.html" style="width:%dpx;height:844px;border:0"></iframe>
<pre id="wres">waiting</pre>
<script>
var f = document.getElementById('f');
function poll(n){
  try {
    var r = f.contentDocument && f.contentDocument.getElementById('mobres');
    if (r) { document.getElementById('wres').textContent = r.textContent; return; }
  } catch(e) { document.getElementById('wres').textContent = 'ERR ' + e; return; }
  if (n > 0) setTimeout(function(){ poll(n-1); }, 500);
  else document.getElementById('wres').textContent = 'TIMEOUT';
}
f.addEventListener('load', function(){ poll(80); });
</script>
""" % w
    wp = os.path.join(work, 'wrapper%d.html' % w)
    open(wp, 'w', encoding='utf-8').write(wrap)
    r = subprocess.run(['timeout', '170', 'google-chrome', '--headless=new', '--no-sandbox', '--disable-gpu',
                        '--allow-file-access-from-files', '--window-size=800,900', '--virtual-time-budget=60000',
                        '--dump-dom', 'file://' + wp], capture_output=True, text=True, errors='replace')
    m = re.search(r'<pre id="wres">(.*?)</pre>', r.stdout, re.S)
    print('=== width %d (chrome exit %d)' % (w, r.returncode))
    print((m.group(1) if m else 'NO RESULT')[:3000])
