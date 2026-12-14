import os, re, sys, html, zipfile
sys.path.insert(0, os.path.dirname(__file__))
from data import CATS

OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
COLORS = ["#185FA5","#0F6E56","#993C1D","#534AB7","#854F0B","#A32D2D","#3B6D11","#993556","#0F6E8C",
          "#7A4B9E","#5F5E5A","#8A6D00","#2F6F4F","#B04A00","#3A4FA0","#7C3A5A","#1F6F78","#6B5B1E","#4A5A6A"]

CSS = open(os.path.join(os.path.dirname(__file__), "style.css")).read()

def slug(s): return re.sub(r"[^a-z0-9]+", "-", s.lower().replace("&", "")).strip("-")
files = [f"{i+1:02d}-{slug(c)}.html" for i, (c, _) in enumerate(CATS)]
N = len(CATS)
esc = html.escape

# global numbering
num = 0
data = []
for ci, (cat, subs) in enumerate(CATS):
    sd = []
    for sub, names in subs:
        items = []
        for n in (x.strip() for x in names.split(";")):
            num += 1; items.append((num, n))
        sd.append((sub, items))
    data.append((cat, sd))
TOTAL = num
counts = [sum(len(i) for _, i in sd) for _, sd in data]

def sidebar(active):
    a = ['<nav class="sidebar"><div class="sidebar-title">Categories</div>']
    for i, (c, _) in enumerate(data):
        cls = ' class="active"' if i == active else ""
        a.append(f'<a href="{files[i]}"{cls}>{i+1}. {esc(c)}</a>')
    a.append("</nav>"); return "".join(a)

def topnav(ci):
    prev = f'<a href="{files[ci-1]}">&larr; Prev</a>' if ci > 0 else '<a href="index.html">&larr; Index</a>'
    nxt = f'<a href="{files[ci+1]}">Next &rarr;</a>' if ci < N-1 else '<a href="index.html">Index &rarr;</a>'
    return (f'<header class="topnav"><a class="home" href="index.html">Algorithms <span>1000</span></a>'
            f'<span class="spacer"></span><span class="cat-label">{esc(data[ci][0])}</span>'
            f'<div class="page-nav">{prev}<span class="pg-info">{ci+1} / {N}</span>{nxt}</div></header>')

def bottom(ci):
    p = (f'<a href="{files[ci-1]}">&larr; {esc(data[ci-1][0])}</a>' if ci > 0 else '<a href="index.html">&larr; Index</a>')
    n = (f'<a href="{files[ci+1]}">{esc(data[ci+1][0])} &rarr;</a>' if ci < N-1 else '<a href="index.html">Index &rarr;</a>')
    return f'<div class="bottom-nav"><div class="page-nav">{p}</div><div class="page-nav">{n}</div></div>'

for ci, (cat, sd) in enumerate(data):
    body = []
    for sub, items in sd:
        cards = "".join(
            f'<div class="card"><span class="card-num">#{n:04d}</span><span class="card-name">{esc(name)}</span>'
            f'<span class="card-tag">{esc(sub)}</span></div>' for n, name in items)
        body.append(f'<section class="sub-group"><h2 class="sub-heading">{esc(sub)}</h2><div class="patterns">{cards}</div></section>')
    first, last = sd[0][1][0][0], sd[-1][1][-1][0]
    page = f"""<!DOCTYPE html>
<html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{esc(cat)} | Algorithms 1000</title><link rel="stylesheet" href="style.css"></head>
<body>{topnav(ci)}<div class="shell">{sidebar(ci)}<main class="main">
<div class="page-header"><div class="cat-num">Category {ci+1} of {N}</div><h1>{esc(cat)}</h1>
<div class="count">{counts[ci]} patterns (#{first:04d} to #{last:04d})</div></div>
{"".join(body)}{bottom(ci)}</main></div></body></html>"""
    open(os.path.join(OUT, files[ci]), "w").write(page)

cards = []
for ci, (cat, sd) in enumerate(data):
    names = " | ".join(n for _, items in sd for _, n in items).lower()
    subs = ", ".join(s for s, _ in sd)
    cards.append(
        f'<a class="index-card" href="{files[ci]}" data-names="{esc(names)}" data-cat="{esc(cat)}">'
        f'<span class="ic-num"><span class="dot" style="background:{COLORS[ci]}"></span>Category {ci+1}</span>'
        f'<h2>{esc(cat)}</h2><span class="ic-meta">{counts[ci]} patterns &middot; {esc(subs)}</span>'
        f'<span class="ic-hits"></span></a>')

JS = """
function filterCards(){
  var q=document.getElementById('q').value.trim().toLowerCase();
  var cards=document.querySelectorAll('.index-card'),shown=0,hits=0;
  cards.forEach(function(c){
    var h=c.querySelector('.ic-hits');
    if(!q){c.style.display='';h.textContent='';return;}
    var names=c.dataset.names.split(' | ').filter(function(n){return n.indexOf(q)>-1;});
    if(names.length||c.dataset.cat.toLowerCase().indexOf(q)>-1){
      c.style.display='';shown++;hits+=names.length;
      h.textContent=names.slice(0,4).join('; ')+(names.length>4?' ...':'');
    } else {c.style.display='none';}
  });
  document.getElementById('search-info').textContent=q?(hits+' matching patterns in '+shown+' categories'):'';
}
"""
index = f"""<!DOCTYPE html>
<html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Algorithms 1000</title><link rel="stylesheet" href="style.css"></head>
<body><header class="topnav"><a class="home" href="index.html">Algorithms <span>1000</span></a><span class="spacer"></span>
<div class="page-nav"><a href="{files[0]}">Start: {esc(data[0][0])} &rarr;</a></div></header>
<main class="main" style="margin:0 auto;max-width:1100px">
<div class="page-header"><h1>Algorithms 1000</h1>
<div class="count">{TOTAL} algorithm patterns in {N} categories. Pick a category or search by name.</div></div>
<div class="search-bar"><input id="q" type="search" placeholder="Search patterns, e.g. segment tree, dijkstra, sliding window" oninput="filterCards()"></div>
<div id="search-info"></div>
<div class="index-grid">{"".join(cards)}</div></main><script>{JS}</script></body></html>"""
open(os.path.join(OUT, "index.html"), "w").write(index)
open(os.path.join(OUT, "style.css"), "w").write(CSS + "\n.ic-hits{font-size:12px;color:var(--accent);}\n")
print("patterns", TOTAL, "pages", N + 1)
