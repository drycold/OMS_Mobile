import os, re
root = os.path.dirname(os.path.dirname(__file__))
modified = 0
for dirpath, dirnames, filenames in os.walk(root):
    parts = dirpath.replace('/', os.path.sep).split(os.path.sep)
    if any(p in parts for p in ['.gradle', '.idea', 'build']):
        continue
    for fn in filenames:
        if not fn.endswith('.java'):
            continue
        path = os.path.join(dirpath, fn)
        try:
            with open(path, 'r', encoding='utf-8', errors='ignore') as f:
                text = f.read()
        except Exception:
            continue
        orig = text
        # find package
        m = re.search(r'^(package\s+[^;]+;\s*)', text, re.MULTILINE)
        start = m.end() if m else 0
        # find imports block
        im = re.search(r'(?:\n)(?:import\s+[^;]+;\s*)+', text[start:])
        if not im:
            continue
        imp_block = im.group(0)
        imports = re.findall(r'import\s+[^;]+;', imp_block)
        # filter and sort unique imports
        imports = sorted(set(imports))
        new_imp_block = '\n'.join(imports) + '\n\n'
        new_text = text[:start] + new_imp_block + re.sub(r'^(?:import\s+[^;]+;\s*)+', '', text[start:], count=1)
        if new_text != orig:
            try:
                with open(path, 'w', encoding='utf-8', errors='ignore') as f:
                    f.write(new_text)
                modified += 1
            except Exception as e:
                print('ERR', path, e)
print('sorted_imports', modified)
