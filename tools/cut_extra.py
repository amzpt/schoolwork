import os
import numpy as np
from PIL import Image, ImageFilter

ROOT = r"D:\核心记忆\ebottle"
DRAW = os.path.join(ROOT, "res", "drawable-nodpi")
GEN = r"D:\核心记忆\generated-images"
JOBS = {
 "bottle_glass": "mo-1796302933943-581b31a1.jpg",
 "seed_soil": "mo-1796302957357-9e2e61a4.jpg",
}

def cut(name, src, keep_ratio=0.05):
    im = Image.open(src).convert("RGB")
    a = np.asarray(im).astype(np.int16)
    h, w, _ = a.shape
    border = np.concatenate([a[0, :, :], a[h-1, :, :], a[:, 0, :], a[:, w-1, :]])
    bg = np.median(border, axis=0)
    dist = np.abs(a - bg).sum(axis=2)
    alpha = np.clip((dist / 210.0 - 0.10) * 330.0, 0, 255).astype(np.uint8)
    al = Image.fromarray(alpha, "L").filter(ImageFilter.GaussianBlur(0.8))
    out = im.convert("RGBA")
    out.putalpha(al)
    bbox = al.getbbox()
    if bbox:
        out = out.crop(bbox)
    out.save(os.path.join(DRAW, name + ".png"))
    print(name, out.size)

for k, f in JOBS.items():
    cut(k, os.path.join(GEN, f))

# preview over dark card
for k in JOBS:
    im = Image.open(os.path.join(DRAW, k + ".png")).convert("RGBA")
    bg = Image.new("RGBA", (im.width + 40, im.height + 40), (22, 30, 42, 255))
    bg.alpha_composite(im, (20, 20))
    bg.convert("RGB").save(os.path.join(ROOT, "shots", "check_" + k + ".png"))
print("ok")
