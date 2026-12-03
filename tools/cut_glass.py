import os
import numpy as np
from PIL import Image, ImageFilter

ROOT = r"D:\核心记忆\ebottle"
DRAW = os.path.join(ROOT, "res", "drawable-nodpi")
GEN = r"D:\核心记忆\generated-images"
SRC = os.path.join(GEN, "mo-1796302933943-581b31a1.jpg")

im = Image.open(SRC).convert("RGB")
W, H = im.size
im = im.crop((16, 16, W - 16, H - 16))   # kill the frame

g = im.convert("L")
e = g.filter(ImageFilter.GaussianBlur(2.0)).filter(ImageFilter.FIND_EDGES)
e = e.filter(ImageFilter.GaussianBlur(1.0))
a = np.asarray(e).astype(np.float32)
a = np.clip(a * 7.0, 0, 255)
al = Image.fromarray(a.astype(np.uint8), "L")
bbox = al.point(lambda v: 255 if v > 26 else 0).getbbox()
if bbox:
    al = al.crop(bbox)
    im = im.crop(bbox)
out = im.convert("RGBA")
out.putalpha(al)
out.save(os.path.join(DRAW, "bottle_glass.png"))
print("glass", out.size)

prev = Image.open(os.path.join(DRAW, "bottle_glass.png")).convert("RGBA")
bg = Image.new("RGBA", (prev.width + 40, prev.height + 40), (22, 30, 42, 255))
bg.alpha_composite(prev, (20, 20))
bg.convert("RGB").save(os.path.join(ROOT, "shots", "check_glass3.png"))
print("ok")
