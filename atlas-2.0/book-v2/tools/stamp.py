# V1 · 2026-12-26 15:23 CST
"""stamp.py FILE... : give every file its stamp line (version and time, Chicago time).

A file with no stamp gets V1. A file that has one gets the next version. The time is the clock minus one minute,
so a stamp is never later than the clock. Use --keep to refresh the time and keep the version number.
"""
import datetime
import pathlib
import re
import sys
from zoneinfo import ZoneInfo

STYLES = {'.md': ('<!-- ', ' -->'), '.html': ('<!-- ', ' -->'), '.py': ('# ', ''), '.csv': ('# ', ''), '.txt': ('# ', ''),
          '.css': ('/* ', ' */'), '.java': ('// ', ''), '.sh': ('# ', '')}
ANY = re.compile(r'^(?:<!-- |# |/\* |// )V(\d+) · .*$')


def clock():
    t = datetime.datetime.now(ZoneInfo('America/Chicago')) - datetime.timedelta(minutes=1)
    return t.strftime('%Y-%m-%d %H:%M') + (' CST' if not t.dst() else ' CDT')


def main(argv):
    keep = '--keep' in argv
    files = [a for a in argv if not a.startswith('--')]
    ts = clock()
    for name in files:
        p = pathlib.Path(name)
        pre, post = STYLES[p.suffix]
        lines = p.read_text(encoding='utf-8').split('\n')
        m = ANY.match(lines[0]) if lines else None
        n = int(m.group(1)) if m else 0
        n = n if (keep and m) else n + 1
        stamp = f'{pre}V{n} · {ts}{post}'
        if m:
            lines[0] = stamp
        else:
            lines.insert(0, stamp)
        p.write_text('\n'.join(lines), encoding='utf-8')
        print(f'{p}: V{n} · {ts}')


if __name__ == '__main__':
    main(sys.argv[1:])
