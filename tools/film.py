"""Turns the pictures of the film scene into docs/demo.gif: python tools/playtest.py film, then python tools/film.py (needs ffmpeg and Pillow)"""
import glob, os, shutil, subprocess
from PIL import Image, ImageDraw, ImageFont
os.chdir(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))); out = 'build/film'; shutil.rmtree(out, ignore_errors=True); os.makedirs(out); os.makedirs('docs', exist_ok=True)
font = ImageFont.load_default(26); n = 0
for i, f in enumerate(sorted(glob.glob('build/run/film/screenshots/f*.png'))):
    text = 'just sitting there' if i < 25 else 'you hold a fish' if i < 105 else 'you get hurt' if i < 133 else 'night'
    big = Image.open(f).convert('RGB').crop((222, 255, 622, 480)).resize((800, 450), Image.NEAREST)
    ImageDraw.Draw(big).text((18, 14), text, font=font, fill='white', stroke_width=3, stroke_fill='black'); big.save(f'{out}/{n:05d}.png'); n += 1
subprocess.run(['ffmpeg', '-v', 'error', '-y', '-framerate', '10', '-i', out + '/%05d.png', '-vf', 'split[a][b];[a]palettegen=max_colors=128[p];[b][p]paletteuse=dither=none:diff_mode=rectangle', 'docs/demo.gif'], check=True)
print(n, 'frames', round(os.path.getsize('docs/demo.gif') / 1e6, 1), 'MB')
