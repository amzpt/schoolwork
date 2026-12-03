import os
from PIL import Image, ImageDraw

ROOT = r"D:\核心记忆\ebottle"
DRAW = os.path.join(ROOT, "res", "drawable-nodpi")
os.makedirs(DRAW, exist_ok=True)

FILES = {
 "lavender": r"mo-1796299442516-ada8c89d.jpg",
 "basil": r"mo-1796299468300-d6937408.jpg",
 "rose": r"mo-1796299487856-1b4caaf5.jpg",
 "echeveria": r"mo-1796299518332-49b5a3a8.jpg",
 "rosemary": r"mo-1796299544300-8deb1b1f.jpg",
 "monstera": r"mo-1796299567646-56a3ae9c.jpg",
 "fern": r"mo-1796299585792-61bd7567.jpg",
 "hosta": r"mo-1796299609820-91d37853.jpg",
 "aspidistra": r"mo-1796299634982-d0f8074f.jpg",
 "pothos": r"mo-1796299662772-b786e02d.jpg",
 "asparagusfern": r"mo-1796299681331-a8d05585.jpg",
 "appicon": r"mo-1796299717180-ab60340b.jpg",
}
GEN = r"D:\核心记忆\generated-images"

def cutout(src, dst, height=980):
    im = Image.open(src).convert("RGB")
    g = im.convert("L")
    mask = Image.new("L", im.size, 0)
    px = g.load(); mk = mask.load()
    W, H = im.size
    for y in range(H):
        for x in range(W):
            if px[x, y] > 236:
                mk[x, y] = 255
    try:
        ImageDraw.floodfill(mask, (0, 0), 128, thresh=40)
    except Exception:
        pass
    out = im.convert("RGBA"); o = out.load(); m = mask.load()
    for y in range(H):
        for x in range(W):
            if m[x, y] == 128:
                o[x, y] = (0, 0, 0, 0)
    bbox = out.split()[3].getbbox()
    if bbox:
        out = out.crop(bbox)
    if out.height > height:
        r = height / float(out.height)
        out = out.resize((max(1, int(out.width * r)), height), Image.LANCZOS)
    out.save(dst)
    return out.size

for k, f in FILES.items():
    src = os.path.join(GEN, f)
    if not os.path.exists(src):
        print("missing", k); continue
    if k == "appicon":
        im = Image.open(src).convert("RGB").resize((512, 512), Image.LANCZOS)
        im.save(os.path.join(DRAW, "app_icon.png"))
        print("appicon 512x512")
    else:
        print(k, cutout(src, os.path.join(DRAW, "plant_%s.png" % k)))
