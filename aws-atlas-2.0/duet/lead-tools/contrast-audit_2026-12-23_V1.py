# V1 · 2026-12-23 10:26 CST
# Contrast audit of a reading edition (light and dark theme): for every visible element that holds text of its own, the text colour is
# composited over the real background (walking up the ancestors) and its contrast ratio is computed (WCAG: 4.5 for normal text, 3 for large).
# Usage (from aws-atlas-2.0): python3 -I duet/lead-tools/contrast-audit_2026-12-23_V1.py build/EDITION.html /tmp/WORKDIR light dark
# Every group printed is a text style under the limit; after a style change both themes must print failing=0. Needs google-chrome; the work folder is scratch.
# Text inside svg pictures is not checked here (the pictures are looked at on screenshots).
import os
import re
import subprocess
import sys

ed, work = sys.argv[1], sys.argv[2]
themes = sys.argv[3:] or ['light', 'dark']
os.makedirs(work, exist_ok=True)
s = open(ed, encoding='utf-8').read()
JS = r"""
<script id="contrastaudit">
(function () {
  var THEME = '__THEME__';
  if (THEME === 'dark') document.documentElement.setAttribute('data-theme', 'dark');
  function inner(c) { var a = c.indexOf('('), b = c.lastIndexOf(')'); return (a < 0 || b < a) ? '' : c.slice(a + 1, b); }
  function parse(c) {
    if (c.indexOf('rgb') === 0) { var p = inner(c).split(/[ ,\/]+/).filter(Boolean).map(Number); return { r: p[0], g: p[1], b: p[2], a: p.length > 3 ? p[3] : 1 }; }
    if (c.indexOf('color(srgb') === 0) { var q = inner(c).replace('srgb', '').split(/[ \/]+/).filter(Boolean).map(Number); return { r: q[0] * 255, g: q[1] * 255, b: q[2] * 255, a: q.length > 3 ? q[3] : 1 }; }
    return null;
  }
  function lin(v) { v = v / 255; return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); }
  function lum(c) { return 0.2126 * lin(c.r) + 0.7152 * lin(c.g) + 0.0722 * lin(c.b); }
  function over(top, bot) { var a = top.a; return { r: top.r * a + bot.r * (1 - a), g: top.g * a + bot.g * (1 - a), b: top.b * a + bot.b * (1 - a), a: 1 }; }
  window.addEventListener('load', function () {
    setTimeout(function () {
      var pre = document.createElement('pre'); pre.id = 'conres';
      try {
        document.querySelectorAll('details').forEach(function (d) { d.open = true; });
        var cache = new Map();
        function cs(el) { var v = cache.get(el); if (!v) { v = getComputedStyle(el); cache.set(el, v); } return v; }
        var bgCache = new Map();
        function effBg(el) {
          if (bgCache.has(el)) return bgCache.get(el);
          var res;
          var st = cs(el);
          var c = parse(st.backgroundColor);
          var hasImg = st.backgroundImage && st.backgroundImage !== 'none';
          if (c && c.a >= 0.999) res = { c: c, img: hasImg };
          else {
            var par = el.parentElement;
            var base = par ? effBg(par) : { c: { r: 255, g: 255, b: 255, a: 1 }, img: false };
            res = { c: (c && c.a > 0) ? over(c, base.c) : base.c, img: base.img || hasImg };
          }
          bgCache.set(el, res);
          return res;
        }
        function opac(el) { var o = 1; while (el && el !== document.documentElement) { o *= parseFloat(cs(el).opacity); el = el.parentElement; } return o; }
        var all = document.body.querySelectorAll('*');
        var checked = 0, fails = 0, imgskip = 0;
        var groups = {};
        for (var i = 0; i < all.length; i++) {
          var el = all[i];
          var tn = el.tagName.toLowerCase();
          if (tn === 'script' || tn === 'style' || tn === 'svg' || tn === 'pre' && el.id === 'conres') continue;
          if (el.closest('svg') || el.closest('#conres')) continue;
          var own = false;
          for (var k = 0; k < el.childNodes.length; k++) { var n = el.childNodes[k]; if (n.nodeType === 3 && n.nodeValue.trim().length > 0) { own = true; break; } }
          if (!own) continue;
          var st = cs(el);
          if (st.visibility === 'hidden' || st.display === 'none' || el.getClientRects().length === 0) continue;
          var fg = parse(st.color); if (!fg) continue;
          var bg = effBg(el);
          if (bg.img) { imgskip++; continue; }
          var o = opac(el);
          var f = { r: fg.r, g: fg.g, b: fg.b, a: fg.a * o };
          var comp = over(f, bg.c);
          var L1 = lum(comp), L2 = lum(bg.c);
          var ratio = (Math.max(L1, L2) + 0.05) / (Math.min(L1, L2) + 0.05);
          var px = parseFloat(st.fontSize), wt = parseInt(st.fontWeight, 10) || 400;
          var large = px >= 24 || (px >= 18.66 && wt >= 700);
          var need = large ? 3 : 4.5;
          checked++;
          if (ratio < need) {
            fails++;
            var cls = (el.getAttribute('class') || '').split(/\s+/).slice(0, 3).join('.');
            var key = tn + '.' + cls + ' | need ' + need + ' | parent ' + (el.parentElement ? el.parentElement.tagName.toLowerCase() + '.' + (el.parentElement.getAttribute('class') || '').split(/\s+/).slice(0, 2).join('.') : '-');
            var g = groups[key];
            if (!g) g = groups[key] = { n: 0, worst: 99, best: 0, sample: (el.textContent || '').trim().slice(0, 40).replace(/\s+/g, ' '), px: px, ex: '' };
            g.n++; if (ratio > g.best) g.best = ratio;
            if (ratio < g.worst) { g.worst = ratio; g.ex = 'fg ' + Math.round(comp.r) + ',' + Math.round(comp.g) + ',' + Math.round(comp.b) + ' on ' + Math.round(bg.c.r) + ',' + Math.round(bg.c.g) + ',' + Math.round(bg.c.b); }
          }
        }
        var keys = Object.keys(groups).sort(function (a, b) { return groups[b].n - groups[a].n; });
        var out = [];
        for (var j = 0; j < keys.length && j < 70; j++) { var g2 = groups[keys[j]]; out.push(g2.n + 'x ' + keys[j] + ' | ratio ' + g2.worst.toFixed(2) + '..' + g2.best.toFixed(2) + ' | ' + g2.px + 'px | ' + g2.ex + ' | ' + g2.sample); }
        pre.textContent = 'THEME=' + THEME + ' checked=' + checked + ' failing=' + fails + ' groups=' + keys.length + ' skippedForBackgroundImage=' + imgskip + '\n' + out.join('\n');
      } catch (e) { pre.textContent = 'ERROR ' + e + ' ' + (e.stack || ''); }
      document.body.appendChild(pre);
    }, 2500);
  });
})();
</script>
"""
assert s.count('</body>') == 1
for th in themes:
    p = os.path.join(work, 'contrast-%s.html' % th)
    open(p, 'w', encoding='utf-8').write(s.replace('</body>', JS.replace('__THEME__', th) + '</body>'))
    r = subprocess.run(['timeout', '280', 'google-chrome', '--headless=new', '--no-sandbox', '--disable-gpu',
                        '--window-size=1100,900', '--virtual-time-budget=40000', '--dump-dom', 'file://' + p],
                       capture_output=True, text=True, errors='replace')
    m = re.search(r'<pre id="conres">(.*?)</pre>', r.stdout, re.S)
    print('=== %s (chrome exit %d)' % (th, r.returncode))
    txt = (m.group(1) if m else 'NO RESULT')
    txt = txt.replace('&gt;', '>').replace('&lt;', '<').replace('&amp;', '&')
    print(txt[:9000])
