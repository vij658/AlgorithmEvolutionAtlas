# V1 · 2026-12-23 00:40 CST
"""Compile Java in this track: the class of a node with only the classes of its needs-closure, and referees.

A need of the form ai/B-slug gives the class code/ai/<Class>.java, the bridge of this track for that CONTRACT id,
when the file exists. So a class that uses an AI idea it did not declare does not compile either.
"""
import hashlib
import pathlib
import shutil
import subprocess
import sys
import tempfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import gendata as d  # noqa: E402

DRIVER = pathlib.Path(__file__).resolve().parent / 'CompileClosure.java'
CACHE = pathlib.Path(tempfile.gettempdir()) / 'genatlas-compile-cache'


def needs_map(axioms, blocks):
    """node id -> direct needs; an axiom needs nothing, and neither does an ai/... id (the AI track owns its tree)."""
    out = {k: [] for k in axioms}
    for k, r in blocks.items():
        out[k] = d.split_list(r.get('needs'))
    return out


def closure(node, needs):
    """Every node that NODE stands on, not itself. ai/... ids appear as leaves."""
    seen, todo = set(), list(needs.get(node, []))
    while todo:
        n = todo.pop()
        if n in seen or n == node:
            continue
        seen.add(n)
        todo.extend(needs.get(n, []))
    return seen


def code_path(node, root=None):
    folder = 'ai' if node.startswith('ai/') else 'atlas'
    return (root or d.ROOT) / 'code' / folder / (d.class_name(node) + '.java')


def sources_of(node, needs, root=None):
    """The class of the node and of everything in its closure, where the file exists."""
    nodes = [node] + sorted(closure(node, needs))
    return [p for p in (code_path(n, root) for n in nodes) if p.exists()]


def compile_sets(sets, keep=None):
    """sets: list of (name, [source paths]). Returns {name: (ok, message, output folder)}.
    Output folders live under KEEP (the caller removes it); without KEEP they are removed here.
    A set whose files did not change since it last compiled is taken from the cache (only successes are cached)."""
    own = keep is None
    work = pathlib.Path(tempfile.mkdtemp(prefix='genjava-')) if own else pathlib.Path(keep)
    result, jobs, stamps = {}, [], {}
    try:
        (work / 'empty').mkdir(parents=True, exist_ok=True)
        for i, (name, srcs) in enumerate(sets):
            h = hashlib.sha256(b'release 11\n')
            for p in srcs:
                h.update(p.name.encode() + b'\0' + p.read_bytes() + b'\0')
            stamps[name] = CACHE / h.hexdigest()
            out = work / ('set%d' % i)
            if own and stamps[name].exists():
                result[name] = (True, 'cached', out)
                continue
            out.mkdir(parents=True, exist_ok=True)
            jobs.append((name, out, srcs))
        if jobs:
            jf = work / 'jobs.txt'
            jf.write_text(''.join('\t'.join([n, str(o), str(work / 'empty')] + [str(s) for s in srcs]) + '\n'
                                  for n, o, srcs in jobs), encoding='utf-8')
            p = subprocess.run(['java', str(DRIVER), str(jf)], capture_output=True, text=True, timeout=600)
            if p.returncode:
                raise SystemExit('the compile driver failed:\n' + p.stderr.strip()[-2000:])
            outs = {n: o for n, o, _ in jobs}
            for line in p.stdout.splitlines():
                f = line.split('\t')
                if len(f) >= 2 and f[0] in ('OK', 'FAIL') and f[1] in outs:
                    result[f[1]] = (f[0] == 'OK', f[2] if len(f) > 2 else '', outs[f[1]])
                    if f[0] == 'OK':
                        CACHE.mkdir(exist_ok=True)
                        stamps[f[1]].touch()
            for n, o, _ in jobs:
                result.setdefault(n, (False, 'the compile driver said nothing about it', o))
    finally:
        if own:
            shutil.rmtree(work, ignore_errors=True)
    return result
