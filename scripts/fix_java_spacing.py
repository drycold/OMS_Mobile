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
        # Put @Override on its own line and indent method signature
        text = re.sub(r'@Override\s+(public|protected|private|static)', r'@Override\n    \1', text)
        # Ensure there is a newline before an annotation if inlined
        text = re.sub(r'([^\n])\s+@(Override|SuppressWarnings)', r'\1\n@\2', text)
        # Separate inline statements that are joined with closing brace and following code
        text = re.sub(r'\}\s+(public|protected|private)', r'}\n\n\1', text)
        if text != orig:
            try:
                with open(path, 'w', encoding='utf-8', errors='ignore') as f:
                    f.write(text)
                modified += 1
            except Exception as e:
                print('ERR', path, e)
print('fixed_spacing', modified)
