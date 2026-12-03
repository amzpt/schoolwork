from PIL import Image
import os
base = r"D:\核心记忆\ebottle"
for k in ["monstera", "sunflower", "hosta"]:
    p = os.path.join(base, "res", "drawable-nodpi", "plant_%s.png" % k)
    im = Image.open(p).convert("RGBA")
    bg = Image.new("RGBA", (im.width + 40, im.height + 40), (18, 25, 37, 255))
    bg.alpha_composite(im, (20, 20))
    out = os.path.join(base, "shots", "bgcheck_%s.png" % k)
    bg.convert("RGB").save(out)
    print(out, im.size)
