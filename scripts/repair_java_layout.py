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
        # Ensure newline after package declaration
        text = re.sub(r'(package\s+[^;]+;)[ \t]*', r'\1\n', text)
        # Collect import statements
        imports = re.findall(r'import\s+[^;]+;', text)
        if imports:
            # Remove existing import occurrences
            text_no_imports = re.sub(r'(?:\n)?(?:import\s+[^;]+;)+', '\n', text)
            # Insert normalized imports right after package declaration (or at top)
            m = re.search(r'(package\s+[^;]+;\n)', text_no_imports)
            insert_pos = m.end() if m else 0
            new_text = text_no_imports[:insert_pos] + '\n'.join(imports) + '\n\n' + text_no_imports[insert_pos:]
            text = new_text
        # Ensure '@Override' is on its own line when accidentally inlined
        text = re.sub(r'([^\n])\s*@Override', r'\1\n@Override', text)
        if text != orig:
            try:
                with open(path, 'w', encoding='utf-8', errors='ignore') as f:
                    f.write(text)
                modified += 1
            except Exception as e:
                print('ERR', path, e)

print('repaired', modified)
