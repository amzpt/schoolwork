import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = r"D:\核心记忆\ebottle"
DRAW = os.path.join(ROOT, "res", "drawable-nodpi")
GEN = r"D:\核心记忆\generated-images"
FILES = {
 "sunflower": "mo-1796298638163-5d3a9d89.jpg",
 "lavender": "mo-1796299442516-ada8c89d.jpg",
 "basil": "mo-1796299468300-d6937408.jpg",
 "rose": "mo-1796299487856-1b4caaf5.jpg",
 "echeveria": "mo-1796299518332-49b5a3a8.jpg",
 "rosemary": "mo-1796299544300-8deb1b1f.jpg",
 "monstera": "mo-1796299567646-56a3ae9c.jpg",
 "fern": "mo-1796299585792-61bd7567.jpg",
 "hosta": "mo-1796299609820-91d37853.jpg",
 "aspidistra": "mo-1796299634982-d0f8074f.jpg",
 "pothos": "mo-1796299662772-b786e02d.jpg",
 "asparagusfern": "mo-1796299681331-a8d05585.jpg",
}

def cut(name, src, height=920):
    im = Image.open(src).convert("RGB")
    a = np.asarray(im).astype(np.int16)
    h, w, _ = a.shape
    border = np.concatenate([a[0, :, :], a[h-1, :, :], a[:, 0, :], a[:, w-1, :]])
    bg = np.median(border, axis=0)
    dist = np.abs(a - bg).sum(axis=2)
    soft = np.clip(dist / 55.0, 0, 1)          # 0 at bg, 1 far from bg
    cand = Image.fromarray(((dist >= 46) * 255).astype(np.uint8), "L")   # bg = 0
    for corner in [(0, 0), (w-1, 0), (0, h-1), (w-1, h-1)]:
        try:
            if cand.getpixel(corner) == 0:
                ImageDraw.floodfill(cand, corner, 128, thresh=10)
        except Exception:
            pass
    m = np.asarray(cand)
    bgmask = (m == 128)
    alpha = np.where(bgmask, 0.0, np.clip(soft * 300.0, 70.0, 255.0))
    alpha = np.clip(alpha, 0, 255).astype(np.uint8)
    al = Image.fromarray(alpha, "L").filter(ImageFilter.GaussianBlur(1.2))
    out = im.convert("RGBA")
    out.putalpha(al)
    bbox = al.getbbox()
    if bbox:
        out = out.crop(bbox)
    if out.height > height:
        r = height / float(out.height)
        out = out.resize((max(1, int(out.width * r)), height), Image.LANCZOS)
    dst = os.path.join(DRAW, "plant_%s.png" % name)
    out.save(dst)
    cov = float((alpha > 20).sum()) / (w * h)
    print(name, out.size, "ink=%.2f" % cov)

for k, f in FILES.items():
    p = os.path.join(GEN, f)
    if not os.path.exists(p):
        print("missing", k); continue
    cut(k, p)
