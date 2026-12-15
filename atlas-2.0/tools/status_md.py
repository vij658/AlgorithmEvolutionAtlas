#!/usr/bin/env python3
"""status_md.py: duet/STATUS.md, the facts file Duet's tools keep current. One section per job; each job's `finish` rewrites only its own.

The file holds facts the tools counted (never a judgment): what is done, which branches wait for the lead, what comes next, and what the
lead should do first when it is back. The lead's own notes are in duet/LEAD-NOTES.md, a different file, so the two never collide.
"""
import datetime
import pathlib
import re

HEAD = ("# What Duet is doing\n\nWritten by the tools at the end of every Duet session, facts only. The lead's own notes are in `duet/LEAD-NOTES.md`.\n"
        "If the lead is away, Duet carries on from its own newest branch (a chain) and never pushes `atlas-2-0` or `main`; the lead folds the chain when it is back.\n")


def put(root, name, body, branch):
    """Rewrite section NAME (a word) of duet/STATUS.md under ROOT and keep the other sections as they are."""
    p = pathlib.Path(root) / 'duet' / 'STATUS.md'
    old = p.read_text(encoding='utf8') if p.exists() else ''
    secs = dict(re.findall(r'<!-- (\w+) -->\n(.*?)<!-- /\1 -->\n', old, re.S))
    secs[name] = body.rstrip() + '\n'
    now = datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%d %H:%M')
    text = HEAD + f'\nUpdated: {now} UTC by `{branch}`.\n' + ''.join(f'\n<!-- {k} -->\n{v}<!-- /{k} -->\n' for k, v in sorted(secs.items()))
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(text, encoding='utf8')
    return 'duet/STATUS.md'
