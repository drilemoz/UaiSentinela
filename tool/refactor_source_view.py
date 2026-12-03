"""Logical views of split source files for legacy static contracts (not a Dart parser)."""
from pathlib import Path
import re

def read_source(path, encoding='utf-8'):
    path = Path(path)
    text = path.read_text(encoding=encoding)
    inserted = set()
    def restore(match):
        name = match.group(1)
        part = path.parent / name
        raw = part.read_text(encoding=encoding)
        lines = raw.splitlines(keepends=True)
        if not raw.startswith(f"part of '{path.name}';") or not lines[2].startswith('extension ') or lines[-1].strip() != '}':
            raise ValueError(f'Invalid extracted extension: {part}')
        inserted.add(name)
        return ''.join(lines[3:-1]) + '\n'
    text = re.sub(r'(?m)^  // refactor-part: ([a-z_]+\.dart)\n\n', restore, text)
    patterns = {
        'map_monitoring_screen.dart': 'map_monitoring_screen_*_widgets.dart',
        'app_info_screen_components.dart': 'app_info_history_*.dart',
        'monitor_screen_components.dart': 'monitor_screen_components_*.dart',
    }
    pattern = patterns.get(path.name)
    if pattern:
        files = [p for p in path.parent.glob(pattern) if p.name not in inserted]
        if path.name == 'map_monitoring_screen.dart':
            order = re.findall(r"part '([^']+)';", text)
            files.sort(key=lambda p: order.index(p.name))
        else:
            files.sort()
        text += ''.join('\n' + p.read_text(encoding=encoding) for p in files)
    return text
