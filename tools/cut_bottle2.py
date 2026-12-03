import os
import numpy as np
from PIL import Image, ImageFilter

ROOT = r"D:\核心记忆\ebottle"
DRAW = os.path.join(ROOT, "res", "drawable-nodpi")
SRC = os.path.join(ROOT, "..", "..", "..", "..", "generated-images", "mo-1796302933943-581b31a1.jpg")
SRC = r"D:\核心记忆\generated-images\mo-1796302933943-581b31a1.jpg"

im = Image.open(SRC).convert("RGB")
W, H = im.size
im = im.crop((34, 34, W - 34, H - 34))
a = np.asarray(im).astype(np.int16)
h, w, _ = a.shape
border = np.concatenate([a[0, :, :], a[h-1, :, :], a[:, 0, :], a[:, w-1, :]])
bg = np.median(border, axis=0)
dist = np.abs(a - bg).sum(axis=2)
alpha = np.clip((dist / 150.0 - 0.05) * 300.0, 0, 255)
al = Image.fromarray(alpha.astype(np.uint8), "L").filter(ImageFilter.GaussianBlur(0.8))
bbox = al.point(lambda v: 255 if v > 40 else 0).getbbox()
if bbox:
    al = al.crop(bbox)
    im = im.crop(bbox)
al = al.filter(ImageFilter.GaussianBlur(0.6))
# soften interior so plant reads through: lift alpha down where pixel is light grey interior
arr = np.asarray(im).astype(np.float32).mean(axis=2)
aa = np.asarray(al).astype(np.float32)
interior = (arr > 105) & (arr < 215)
aa = np.where(interior, aa * 0.55, aa)
al = Image.fromarray(np.clip(aa, 0, 255).astype(np.uint8), "L")
out = im.convert("RGBA")
out.putalpha(al)
out.save(os.path.join(DRAW, "bottle_back.png"))
print("back", out.size)
