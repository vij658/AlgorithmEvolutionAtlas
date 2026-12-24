# V1 · 2026-12-23 16:07 CST
# Page test of a reading edition (AI, Gen AI or AWS): counts, script errors in headless Chrome, duplicate ids, links that land.
# Usage (from aws-atlas-2.0): LEAKWORDS=/path/to/private/word/list python3 -I duet/lead-tools/edition-test_2026-12-23_V1.py build/EDITION.html /tmp/WORKDIR
# Prints counts only. The leak count needs the private word list named in LEAKWORDS (it is never printed); without it the leak line says "not run".
# The phone test and the contrast test are separate tools in this folder (phone-audit V2 and contrast-audit V1); a run is clean when
# the leak, web address and dollar counts are 0, Chrome exits 0 with no script error, no id repeats and no link is missing.
import os
import re
import subprocess
import sys

ed, work = sys.argv[1], sys.argv[2]
os.makedirs(work, exist_ok=True)
s = open(ed, encoding='utf-8').read()
low = s.lower()
lw = os.environ.get('LEAKWORDS')
if lw and os.path.exists(lw):
    words = [w.strip().lower() for w in open(lw, encoding='utf-8') if w.strip()]
    leak = str(sum(low.count(w) for w in words))
else:
    leak = 'not run'
http = len(re.findall(r'https?://', s))
dollar = s.count('$')
ids = re.findall(r'\sid="([^"]+)"', s)
idset = set(ids)
dup = len(ids) - len(idset)
links = re.findall(r'href="#([^"]*)"', s)
missing = sorted(set(l for l in links if l and l not in idset))
print('bytes %d  leak %s  http %d  dollar %d' % (len(s.encode('utf-8')), leak, http, dollar))
print('ids %d  duplicate %d  links %d to %d targets  missing %d' % (len(ids), dup, len(links), len(set(links)), len(missing)))
if missing:
    print('missing targets (first 8):', ', '.join(missing[:8]))
PRE = ('<script>window.__errs=[];window.addEventListener("error",function(e){window.__errs.push(String(e.message))});'
       'window.addEventListener("load",function(){setTimeout(function(){var p=document.createElement("pre");p.id="errres";'
       'p.textContent="ERRS="+window.__errs.length+" "+window.__errs.slice(0,3).join(" | ");document.body.appendChild(p);},1500);});</script>')
assert s.count('<head>') == 1, 'the page needs exactly one head tag'
p = os.path.join(work, 'errtest.html')
open(p, 'w', encoding='utf-8').write(s.replace('<head>', '<head>' + PRE, 1))
r = subprocess.run(['timeout', '170', 'google-chrome', '--headless=new', '--no-sandbox', '--disable-gpu', '--allow-file-access-from-files',
                    '--window-size=390,900', '--virtual-time-budget=20000', '--dump-dom', 'file://' + p], capture_output=True, text=True, errors='replace')
m = re.search(r'<pre id="errres">(.*?)</pre>', r.stdout, re.S)
print('chrome exit %d  %s' % (r.returncode, m.group(1) if m else 'NO RESULT'))
