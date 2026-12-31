"""Import literal RGB values only. Never check out, build or execute the upstream tree."""
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
UPSTREAM_FILE = 'src/main/java/ing/prometheusreengineer/minecraft/lunar/util/LunarPlus.java'
LOCAL_FILE = ROOT / 'src/main/java/local/lunarplus/style/LocalPlus.java'
MARKER = ROOT / 'UPSTREAM'
RGB = r'0x[0-9a-fA-F]{6}'


def palette(source):
    arrays = re.findall(r'private\s+static\s+final\s+int\[\]\s+PLUS_RGB\s*=\s*\{([^}]*)\}\s*;', source)
    if len(arrays) != 1:
        raise ValueError('Upstream palette layout changed')
    values = [value.strip() for value in arrays[0].strip().rstrip(',').split(',')]
    if not 1 <= len(values) <= 128 or any(not re.fullmatch(RGB, value) for value in values):
        raise ValueError('Only literal six-digit RGB values are supported')
    codes = [int(value, 16) for value in values]
    if len(set(codes)) != len(codes) or 0 in codes:
        raise ValueError('Invalid Plus colors')
    return [f'0x{value:06X}' for value in codes]


def rewrite(local, colors):
    rows = [', '.join(colors[i:i + 10]) for i in range(0, len(colors), 10)]
    block = '\n        ' + ',\n        '.join(rows) + '\n    '
    result, count = re.subn(r'(?<=private static final int\[\] COLORS = \{)[^}]+(?=\};)', block, local)
    if count != 1:
        raise ValueError('Local palette layout changed')
    return result


def sync(commit):
    previous = MARKER.read_text().strip()
    if not all(re.fullmatch(r'[0-9a-f]{40}', part) for part in (previous, commit)):
        raise ValueError('Expected full commit IDs')
    subprocess.run(['git', 'merge-base', '--is-ancestor', previous, commit], cwd=ROOT, check=True)
    source = subprocess.check_output(['git', 'show', commit + ':' + UPSTREAM_FILE], cwd=ROOT).decode()
    local = LOCAL_FILE.read_text(encoding='utf-8')
    colors = palette(source)
    updated = rewrite(local, colors)
    if updated != local:
        LOCAL_FILE.write_text(updated, encoding='utf-8')
    if previous != commit:
        MARKER.write_text(commit + '\n', encoding='ascii')
        print(f'Review other changes at https://github.com/prometheusreengineering/lunar/compare/{previous}...{commit}')
    print(f'Checked {commit} / {len(colors)} colors')


if __name__ == '__main__':
    sync(sys.argv[1])
