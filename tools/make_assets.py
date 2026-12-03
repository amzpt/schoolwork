import os, wave, math
import numpy as np
from PIL import Image, ImageDraw

ROOT = r"D:\核心记忆\ebottle"
RAW = os.path.join(ROOT, "res", "raw")
DRAW = os.path.join(ROOT, "res", "drawable-nodpi")
os.makedirs(RAW, exist_ok=True)
os.makedirs(DRAW, exist_ok=True)
SR = 22050
DUR = 9.0
N = int(SR * DUR)
rng = np.random.default_rng(11)

def lowpass(x, k):
    if k <= 1:
        return x
    ker = np.ones(k) / k
    return np.convolve(x, ker, mode="same")

def loopify(x, fade=int(SR * 0.6)):
    y = x.copy()
    for i in range(fade):
        t = i / float(fade)
        y[i] = x[i] * (t ** 0.5) + x[N - fade + i] * ((1 - t) ** 0.5)
    return y

def write(name, x, gain=0.16):
    x = np.clip(x * gain, -1, 1)
    p = os.path.join(RAW, name + ".wav")
    w = wave.open(p, "wb")
    w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
    w.writeframes((x * 32767).astype(np.int16).tobytes())
    w.close()
    return os.path.getsize(p)

# rain: hiss + soft droplets
base = rng.standard_normal(N)
rain = 0.55 * lowpass(base, 3) + 0.45 * rng.standard_normal(N) * 0.5
env = 1.0 + 0.08 * np.sin(np.linspace(0, 6.28 * 3, N))
rain = rain * env
for _ in range(220):
    i = rng.integers(0, N - 400)
    ln = rng.integers(80, 400)
    rain[i:i+ln] += rng.standard_normal(ln) * np.linspace(0.9, 0.0, ln) * 0.7
print("rain", write("rain", loopify(rain), 0.14))

# water: low rumble with slow swell
w = lowpass(rng.standard_normal(N), 40)
w = w / (np.abs(w).max() + 1e-9)
swell = 0.65 + 0.35 * (0.5 + 0.5 * np.sin(np.linspace(0, 6.28 * 2, N) + 1.2))
bub = lowpass(rng.standard_normal(N), 8) * 0.25
water = w * swell + bub
print("water", write("water", loopify(water), 0.30))

# fire: rumble + crackles
f = lowpass(rng.standard_normal(N), 120) * 0.9
for _ in range(90):
    i = rng.integers(0, N - 2000)
    ln = rng.integers(200, 1800)
    f[i:i+ln] += rng.standard_normal(ln) * np.exp(-np.linspace(0, 6, ln)) * rng.uniform(0.4, 1.0)
print("fire", write("fire", loopify(f), 0.22))

# white
white = rng.standard_normal(N)
print("white", write("pink", loopify(white), 0.15))

# ---- plant cutout ----
def cutout(src, dst, height=980):
    im = Image.open(src).convert("RGB")
    im = im.resize((im.width, im.height))
    g = im.convert("L")
    mask = Image.new("L", im.size, 0)
    px = g.load()
    mk = mask.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y] > 236:
                mk[x, y] = 255
    ImageDraw.floodfill(mask, (0, 0), 128, thresh=40)
    # keep only flood-connected background
    out = im.convert("RGBA")
    o = out.load()
    m = mask.load()
    for y in range(im.height):
        for x in range(im.width):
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

src = r"D:\核心记忆\generated-images\mo-1796298638163-5d3a9d89.jpg"
print("sunflower", cutout(src, os.path.join(DRAW, "plant_sunflower.png")))
print("done")
