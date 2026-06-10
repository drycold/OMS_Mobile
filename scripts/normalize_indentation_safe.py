import os, re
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
        if fn.endswith('.xml'):
            try:
                import xml.dom.minidom
                doc = xml.dom.minidom.parseString(text)
                pretty = doc.toprettyxml(indent='    ')
                lines = [l for l in pretty.splitlines() if l.strip() != '']
                new = '\n'.join(lines) + '\n'
            except Exception:
                # fallback: only replace tabs
                new = text.replace('\t', '    ')
        else:
            parts_lines = text.splitlines(True)  # keep line endings
            new_lines = []
            for line in parts_lines:
                m = re.match(r'^[\t ]*', line)
                lead = m.group(0)
                lead2 = lead.replace('\t', '    ')
                # detect line ending
                if line.endswith('\r\n'):
                    newline = '\r\n'
                    core = line[:-2]
                elif line.endswith('\n'):
                    newline = '\n'
                    core = line[:-1]
                elif line.endswith('\r'):
                    newline = '\r'
                    core = line[:-1]
                else:
                    newline = ''
                    core = line
                rest = core[len(lead):].rstrip()
                new_line = lead2 + rest + newline
                new_lines.append(new_line)
            new = ''.join(new_lines)
        if new != orig:
            try:
                with open(path, 'w', encoding='utf-8', errors='ignore') as f:
                    f.write(new)
                modified += 1
            except Exception as e:
                print('ERR writing', path, e)
print('modified_safe', modified)
