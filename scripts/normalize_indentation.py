import os
import re
import xml.dom.minidom

root = os.path.dirname(os.path.dirname(__file__))
exts = ('.java', '.xml', '.gradle', '.properties', '.md')
modified = 0

for dirpath, dirnames, filenames in os.walk(root):
    parts = dirpath.replace('/', '\\').split('\\')
    if any(p in parts for p in ['.gradle', '.idea', 'build']):
        continue
    for fn in filenames:
        if not fn.endswith(exts):
            continue
        path = os.path.join(dirpath, fn)
        try:
            with open(path, 'r', encoding='utf-8', errors='ignore') as f:
                text = f.read()
        except Exception:
            continue
        orig = text
        new = orig
        if fn.endswith('.xml'):
            try:
                doc = xml.dom.minidom.parseString(text)
                pretty = doc.toprettyxml(indent='    ')
                # remove extra blank lines introduced by toprettyxml
                lines = [l for l in pretty.splitlines() if l.strip() != '']
                new = '\n'.join(lines) + '\n'
            except Exception:
                new = text.replace('\t', '    ')
        else:
            lines = []
            for line in text.splitlines():
                m = re.match(r'^[\t ]*', line)
                lead = m.group(0)
                lead2 = lead.replace('\t', '    ')
                body = line[len(lead):].rstrip()
                lines.append(lead2 + body)
            new = '\n'.join(lines)
            if text.endswith('\n'):
                new += '\n'
        if new != orig:
            try:
                with open(path, 'w', encoding='utf-8', errors='ignore') as f:
                    f.write(new)
                modified += 1
            except Exception as e:
                print('ERR writing', path, e)

print('modified', modified)
