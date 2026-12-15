#!/usr/bin/env python3
"""layers/gate.py: the gate for "The Axioms and the Layers". Run it before every push.

  python3 -I layers/gate.py                    check everything; exit 1 on any ERROR
  python3 -I layers/gate.py --progress BRANCH  also rewrite layers/progress.csv, naming BRANCH as where it stands

It checks that:
  1. every LayerN.java and LayerNProblems.java compiles together on Java 11, and every selfCheck() passes with -ea;
  2. no call goes upward: a file of layer N calls only LayerK with K <= N, never a Problems file, and a block calls
     only blocks defined above it in its own file (by qualified name, LayerN.method);
  3. every @block tag names a block of that layer, and every @problem tag a problem of that layer;
  4. every problem with code calls a method of its main block and of each also-block, directly or through a block it calls,
     unless a `// doubt:` line says why not;
     a problem with no code is premium, or listed in layers/title-only.csv;
  5. every public method is used in its file's selfCheck(), which has at least one assert per method;
  6. a layer marked done in progress.csv has every block, every problem and every block's story in text/layer-N.md;
  7. no quotation of 15 words or more, and no problem-statement furniture (Example, Input:, Constraints) in the text.
"""
import argparse
import collections
import csv
import datetime
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import build  # noqa: E402

ROOT = HERE.parent
PROGRESS = HERE / 'progress.csv'
FIELDS = ['layer', 'blocks', 'blocks_written', 'problems', 'problems_coded', 'problems_title_only', 'status', 'branch', 'date']


def read_progress():
    if not PROGRESS.exists():
        return {}
    return {int(r['layer']): r for r in build.rows(PROGRESS)}


def compile_and_run(files, errs):
    if not shutil.which('javac') or not shutil.which('java'):
        errs.append('javac or java is not installed here, so nothing was compiled')
        return
    order = sorted(files, key=lambda k: (k[0], k[1]))
    with tempfile.TemporaryDirectory() as tmp:
        runner = pathlib.Path(tmp) / 'LayersGate.java'
        calls = '\n'.join(f'        Layer{n}{"Problems" if p else ""}.selfCheck(); System.out.println("selfCheck ok: Layer{n}{"Problems" if p else ""}");'
                          for n, p in order)
        runner.write_text('public class LayersGate {\n    public static void main(String[] a) {\n' + calls + '\n    }\n}\n')
        out = pathlib.Path(tmp) / 'out'
        out.mkdir()
        r = subprocess.run(['javac', '--release', '11', '-Xlint:-options', '-encoding', 'UTF-8', '-d', str(out),
                            *[str(files[k]) for k in order], str(runner)], capture_output=True, text=True, timeout=900)
        if r.returncode:
            errs.append('javac failed:\n' + '\n'.join(r.stderr.splitlines()[:30]))
            return
        r = subprocess.run(['java', '-ea', '-Xss64m', '-cp', str(out), 'LayersGate'], capture_output=True, text=True, timeout=900)
        for line in r.stdout.splitlines():
            print('  ' + line)
        if r.returncode:
            err = [l for l in r.stderr.splitlines() if not l.startswith('Picked up')]
            errs.append('a selfCheck failed:\n' + '\n'.join(err[:15]))


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument('--progress', metavar='BRANCH')
    ap.add_argument('--no-java', action='store_true', help='skip compiling (for a quick look only; never before a push)')
    a = ap.parse_args()
    errs, warns = [], []
    blocks, problems = build.load_tree(ROOT)
    tonly = build.title_only(ROOT)
    files = build.java_files(ROOT)
    parsed = {k: build.parse_java(p) for k, p in files.items()}
    prog = read_progress()
    by_layer = collections.defaultdict(list)
    for b in blocks.values():
        by_layer[b['layer']].append(b['id'])
    pl = collections.defaultdict(list)
    for p in problems.values():
        pl[p['layer']].append(p['id'])

    # methods of each block, by (layer, name)
    owner = {}
    for (n, isp), pj in parsed.items():
        if isp:
            continue
        for s in pj['sections']:
            for m in s['methods']:
                owner[(n, m)] = s['key']

    block_calls = collections.defaultdict(set)
    for (n, isp), pj in parsed.items():
        if not isp:
            for s in pj['sections']:
                for _, k, kp, name in s['calls']:
                    o = owner.get((k, name))
                    if o and o != s['key']:
                        block_calls[s['key']].add(o)

    stats = {}
    for (n, isp), pj in sorted(parsed.items()):
        fname = files[(n, isp)].name
        here_defs = {}
        for s in pj['sections']:
            for m, line in s['defs'].items():
                here_defs.setdefault(m, line)
        seen_blocks, coded, tonly_n = set(), set(), set()
        for s in pj['sections']:
            where = f"{fname}:{s['start']}"
            for line, k, kp, name in s['calls']:
                if k > n:
                    errs.append(f'{fname}:{line}: calls Layer{k}{"Problems" if kp else ""}.{name}, a higher layer')
                if kp:
                    errs.append(f'{fname}:{line}: calls Layer{k}Problems.{name}; problems are not blocks')
                if k == n and not isp and not kp:
                    d = here_defs.get(name)
                    if d is None:
                        errs.append(f'{fname}:{line}: Layer{n}.{name} is not defined in this file')
                    elif d > line:
                        errs.append(f'{fname}:{line}: Layer{n}.{name} is called before it is defined (line {d})')
                if k < n and (k, name) not in owner and not kp:
                    errs.append(f'{fname}:{line}: Layer{k}.{name} is not a method of any block of layer {k}')
            if s['kind'] == 'block':
                if isp:
                    errs.append(f'{where}: a @block tag in a problems file')
                    continue
                b = blocks.get(s['key'])
                if not b:
                    errs.append(f"{where}: @block {s['key']} is not a block of the tree")
                elif b['layer'] != n:
                    errs.append(f"{where}: @block {s['key']} sits on layer {b['layer']}, not {n}")
                if not s['methods']:
                    errs.append(f"{where}: @block {s['key']} has no public static method or class")
                seen_blocks.add(s['key'])
            else:
                if not isp:
                    errs.append(f'{where}: a @problem tag in a blocks file')
                    continue
                try:
                    pid = int(s['key'])
                except ValueError:
                    errs.append(f"{where}: @problem {s['key']} is not a number")
                    continue
                p = problems.get(pid)
                if not p:
                    errs.append(f'{where}: problem {pid} was not walked')
                    continue
                if p['layer'] != n:
                    errs.append(f"{where}: problem {pid} stands on layer {p['layer']}, not {n}")
                if s['nocode']:
                    if s['methods']:
                        errs.append(f'{where}: problem {pid} is marked {s["nocode"]} but has code')
                    if s['nocode'] == 'premium' and not p['premium']:
                        errs.append(f'{where}: problem {pid} is marked premium but is not')
                    if s['nocode'] == 'title only' and pid not in tonly and not p['premium']:
                        errs.append(f'{where}: problem {pid} is marked title only but is not in layers/title-only.csv')
                    tonly_n.add(pid)
                    continue
                if p['premium']:
                    errs.append(f'{where}: problem {pid} is premium: number and title only, no code')
                if not s['methods']:
                    errs.append(f'{where}: problem {pid} has no method')
                    continue
                if not any(m.startswith(f'lc{pid}') for m in s['methods']):
                    errs.append(f"{where}: problem {pid}'s method should be named lc{pid}...")
                if not s['ask']:
                    errs.append(f'{where}: problem {pid} has no `// asks:` line')
                elif re.search(r'\b(Example|Input:|Output:|Constraints)\b', s['ask']):
                    errs.append(f'{where}: problem {pid} ask line looks copied from a statement')
                called = set()
                todo = [owner.get((k, name)) for _, k, kp, name in s['calls'] if not kp]
                while todo:                      # a block counts when the problem calls it, or calls a block that does
                    x = todo.pop()
                    if x and x not in called:
                        called.add(x)
                        todo.extend(block_calls.get(x, ()))
                missing = [x for x in [p['main']] + p['also'] if x not in called]
                if missing and not s['doubts']:
                    errs.append(f"{where}: problem {pid} does not call " + ', '.join(f"{x} {blocks[x]['name']}" for x in missing))
                coded.add(pid)
        # every public method has an assert that names it
        checks = '\n'.join(pj['checks'])
        if 'public static void selfCheck()' not in checks:
            errs.append(f'{fname}: no selfCheck() after the line // ---- the checks')
        else:
            body = checks
            for s in pj['sections']:
                for m in s['methods']:
                    if m[:1].isupper():
                        continue                         # a nested class is checked through its methods
                    if not re.search(r'\b' + re.escape(m) + r'\b', body):
                        errs.append(f"{fname}: {m} is never checked in selfCheck()")
            nmeth = sum(1 for s in pj['sections'] for m in s['methods'] if not m[:1].isupper())
            nassert = len(re.findall(r'\bassert\b', body))
            if nassert < nmeth:
                errs.append(f'{fname}: {nassert} asserts for {nmeth} methods; selfCheck() needs at least one per method')
        if isp:
            stats.setdefault(n, {})['coded'] = coded
            stats[n]['tonly'] = tonly_n
        else:
            stats.setdefault(n, {})['blocks'] = seen_blocks

    # text
    texts = {}
    for p in sorted((HERE / 'text').glob('layer-*.md')):
        m = re.fullmatch(r'layer-(\d+)\.md', p.name)
        if not m:
            continue
        n = int(m.group(1))
        t = build.parse_md(p)
        texts[n] = t
        raw = p.read_text(encoding='utf-8')
        for q in re.findall(r'"([^"]+)"', raw):
            if len(q.split()) >= 15:
                errs.append(f'{p.name}: a quotation of {len(q.split())} words: "{q[:50]}..."')
        for sec in ['Model card', 'In hand', 'The new move', 'The blocks', 'The problems', 'Where it leads']:
            if sec not in t['sections']:
                errs.append(f'{p.name}: no section "## {sec}"')
        card = t['sections'].get('Model card', '')
        for k in ['Picture:', 'Rule:', 'Cost:', 'Breaks when:', 'Unlocks:']:
            if k not in card:
                errs.append(f'{p.name}: the model card has no "{k}" line')
        for key, prose in t['blocks'].items():
            b = blocks.get(key)
            if not b or b['layer'] != n:
                errs.append(f'{p.name}: ### {key} is not a block of layer {n}')
            for para in re.split(r'\n\s*\n', prose):
                if '[label: documented]' in para or '[label: independent]' in para:
                    if '[src:' not in para:
                        errs.append(f'{p.name}: {key}: a documented or independent story with no [src: ...]')

    # done layers are whole
    for n, r in prog.items():
        if r['status'] != 'done':
            continue
        st = stats.get(n, {})
        miss_b = sorted(set(by_layer[n]) - st.get('blocks', set()))
        if miss_b:
            errs.append(f'layer {n} is marked done but has no code for ' + ' '.join(miss_b[:10]))
        have = st.get('coded', set()) | st.get('tonly', set())
        miss_p = sorted(set(pl[n]) - have)
        if miss_p:
            errs.append(f'layer {n} is marked done but misses problems ' + ' '.join(map(str, miss_p[:15])))
        t = texts.get(n)
        miss_t = sorted(set(by_layer[n]) - set(t['blocks'] if t else {}))
        if miss_t:
            errs.append(f'layer {n} is marked done but text/layer-{n}.md has no story for ' + ' '.join(miss_t[:10]))

    if not a.no_java:
        compile_and_run(files, errs)

    if a.progress:
        out = []
        for n in sorted(by_layer):
            st = stats.get(n, {})
            old = prog.get(n, {})
            nb, np_ = len(by_layer[n]), len(pl[n])
            wb = len(st.get('blocks', set()))
            cp, to = len(st.get('coded', set())), len(st.get('tonly', set()))
            status = 'done' if wb == nb and cp + to == np_ and n in texts and not any(f'layer {n} ' in e for e in errs) else (
                'started' if wb or cp or n in texts else 'not started')
            changed = (str(wb), str(cp), str(to), status) != (old.get('blocks_written'), old.get('problems_coded'), old.get('problems_title_only'), old.get('status'))
            out.append({'layer': n, 'blocks': nb, 'blocks_written': wb, 'problems': np_, 'problems_coded': cp,
                        'problems_title_only': to, 'status': status,
                        'branch': a.progress if changed else old.get('branch', ''),
                        'date': datetime.date.today().isoformat() if changed else old.get('date', '')})
        with open(PROGRESS, 'w', newline='') as f:
            w = csv.DictWriter(f, fieldnames=FIELDS)
            w.writeheader()
            w.writerows(out)
        for r in out:
            print(f"  layer {r['layer']}: {r['status']}, blocks {r['blocks_written']}/{r['blocks']}, problems {r['problems_coded']} coded + {r['problems_title_only']} title only / {r['problems']}")

    for w in warns:
        print('WARN ' + w)
    for e in errs:
        print('ERROR ' + e)
    print('GATE ' + ('FAILED' if errs else 'PASSED') + f' ({len(errs)} errors)')
    sys.exit(1 if errs else 0)


if __name__ == '__main__':
    main()
