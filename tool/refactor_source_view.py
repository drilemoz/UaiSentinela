"""Logical views of split source files for legacy static contracts (not a Dart parser)."""
from pathlib import Path
import re

def read_source(path, encoding='utf-8'):
    path = Path(path)
    text = path.read_text(encoding=encoding)
    patterns = {
        'map_monitoring_screen.dart': 'map_monitoring_screen_*_widgets.dart',
        'app_info_screen_components.dart': 'app_info_history_*.dart',
        'monitor_screen_components.dart': 'monitor_screen_components_*.dart',
    }
    pattern = patterns.get(path.name)
    if pattern:
        files = list(path.parent.glob(pattern))
        if path.name == 'map_monitoring_screen.dart':
            order = re.findall(r"part '([^']+)';", text)
            files.sort(key=lambda p: order.index(p.name))
        else:
            files.sort()
        text += ''.join('\n' + p.read_text(encoding=encoding) for p in files)
    return text
