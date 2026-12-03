import os
import numpy as np
from PIL import Image, ImageFilter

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
    soft = np.clip(dist / 240.0, 0, 1)
    alpha0 = np.clip((soft - 0.18) * 360.0, 0, 255)

    mask = alpha0 > 42
    if mask.sum() < 500:
        mask = alpha0 > 15
    ys, xs = np.nonzero(mask)
    cy0, cx0 = int(ys.mean()), int(xs.mean())
    cur = np.zeros_like(mask)
    cur[cy0, cx0] = mask[cy0, cx0]
    for _ in range(900):
        nxt = cur.copy()
        nxt[1:, :] |= cur[:-1, :]
        nxt[:-1, :] |= cur[1:, :]
        nxt[:, 1:] |= cur[:, :-1]
        nxt[:, :-1] |= cur[:, 1:]
        nxt &= mask
        if nxt.sum() == cur.sum():
            break
        cur = nxt
    keep = cur
    alpha = np.where(keep, alpha0, 0.0).astype(np.uint8)
    al = Image.fromarray(alpha, "L").filter(ImageFilter.GaussianBlur(0.9))
    out = im.convert("RGBA")
    out.putalpha(al)
    bbox = al.getbbox()
    if bbox:
        out = out.crop(bbox)
    if out.height > height:
        r = height / float(out.height)
        out = out.resize((max(1, int(out.width * r)), height), Image.LANCZOS)
    out.save(os.path.join(DRAW, "plant_%s.png" % name))
    print(name, out.size, "ink=%.2f" % float((np.asarray(out)[:, :, 3] > 20).mean()))

for k, f in FILES.items():
    p = os.path.join(GEN, f)
    if os.path.exists(p):
        cut(k, p)
