"""Draws all pictures of the cat into build/preview.png"""
import os
from PIL import Image
os.chdir(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
C = dict(o=(30, 29, 38), g=(142, 146, 156), d=(100, 104, 115), w=(251, 246, 236), p=(229, 143, 147), k=(30, 29, 38), e=(255, 255, 255))
pics, name = {}, None
for l in open('src/client/resources/assets/hotbarcat/cat.txt', encoding='utf-8').read().splitlines():
    if l.startswith('#'): continue
    if l.startswith('= '): name = l[2:]; pics[name] = []
    elif name and l: pics[name].append(l)
os.makedirs('build', exist_ok=True); S = 10; im = Image.new('RGB', (1160, 560), (120, 160, 110)); x = y = 10; row = 0
for n, rows in pics.items():
    w, h = max(map(len, rows)), len(rows)
    if x + w * S > 1150: x = 10; y += row + 20; row = 0
    for j, r in enumerate(rows):
        for i, c in enumerate(r):
            if c in C: im.paste(C[c], (x + i * S, y + j * S, x + i * S + S, y + j * S + S))
    x += w * S + 20; row = max(row, h * S)
im.save('build/preview.png'); print({n: (max(map(len, r)), len(r)) for n, r in pics.items()})
