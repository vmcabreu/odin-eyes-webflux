"""Repara iconos contaminados / mal recortados."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ASSETS = Path(r'C:\Users\victo\.cursor\projects\g-Videos-Proyectos\assets')
OUT = Path(r'g:\Videos\Proyectos\webflux-demo\frontend\public\media\ff')
MARKERS = ASSETS / 'PC___Computer_-_Final_Fantasy_XVI_-_Miscellaneous_-c6bf9b1e-4f0c-469c-b178-9f0347f8481a.png'
MENU = ASSETS / 'PC___Computer_-_Final_Fantasy_XVI_-_Miscellaneous_-5754df3d-a429-4ba2-82af-d2218b779f29.png'
HUD = ASSETS / '555053-42cc81bf-4b00-4699-8d8f-c930f5f71cba.png'

SIZE = 128


def knock_out_black(img: Image.Image, thr=16) -> Image.Image:
    img = img.convert('RGBA')
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if r <= thr and g <= thr and b <= thr:
                px[x, y] = (0, 0, 0, 0)
    return img


def keep_green(img: Image.Image) -> Image.Image:
    img = img.convert('RGBA')
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 8:
                continue
            if g > 40 and g >= r - 8 and g >= b and (g - min(r, b)) >= 4:
                continue
            px[x, y] = (0, 0, 0, 0)
    return img


def keep_red(img: Image.Image) -> Image.Image:
    img = img.convert('RGBA')
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 8:
                continue
            if r > 90 and r > g + 25 and r > b + 25:
                continue
            if r > 55 and r >= g + 8 and r >= b + 8 and g < 100:
                continue
            px[x, y] = (0, 0, 0, 0)
    return img


def content_bbox(img: Image.Image, thr=6, pad=2):
    px = img.load()
    w, h = img.size
    xs, ys = [], []
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a > 8 and max(r, g, b) > thr:
                xs.append(x)
                ys.append(y)
    if not xs:
        return (0, 0, w, h)
    return (
        max(0, min(xs) - pad),
        max(0, min(ys) - pad),
        min(w, max(xs) + 1 + pad),
        min(h, max(ys) + 1 + pad),
    )


def normalize(tile: Image.Image, fill=0.9) -> Image.Image:
    tile = knock_out_black(tile)
    box = content_bbox(tile)
    tile = tile.crop(box)
    tw, th = tile.size
    target = int(SIZE * fill)
    scale = min(target / max(tw, 1), target / max(th, 1))
    nw = max(1, int(round(tw * scale)))
    nh = max(1, int(round(th * scale)))
    resized = tile.resize((nw, nh), Image.Resampling.LANCZOS)
    canvas = Image.new('RGBA', (SIZE, SIZE), (0, 0, 0, 0))
    canvas.paste(resized, ((SIZE - nw) // 2, (SIZE - nh) // 2), resized)
    return canvas


def save(name: str, img: Image.Image, fill=0.9, preprocess=None):
    tile = img.convert('RGBA')
    if preprocess:
        tile = preprocess(tile)
    out = normalize(tile, fill=fill)
    out.save(OUT / f'{name}.png')
    bb = out.split()[-1].getbbox()
    pct = ((bb[2] - bb[0]) * (bb[3] - bb[1]) / (SIZE * SIZE)) if bb else 0
    print(f'fixed {name:14s} ~{pct:.0%}')


def main():
    markers = Image.open(MARKERS).convert('RGBA')
    menu = Image.open(MENU).convert('RGBA')
    hud = Image.open(HUD).convert('RGBA')

    save('check', menu.crop((628, 2, 702, 95)), fill=0.95, preprocess=keep_green)

    # Cut BEFORE the crest row below (y≈95+)
    save('home', markers.crop((170, 14, 245, 88)), fill=0.95)
    save('blocked', markers.crop((250, 12, 322, 90)), fill=0.92, preprocess=keep_red)

    save('diamond_gold', markers.crop((450, 12, 572, 158)), fill=0.9)
    save('loot_pin', markers.crop((716, 326, 788, 404)), fill=0.92)

    # Crystal tower pins — full spire tip, no footprints
    save('crystal_a', markers.crop((595, 2, 725, 145)), fill=0.9)
    save('crystal_b', markers.crop((605, 138, 750, 305)), fill=0.9)
    save('flare', markers.crop((555, 215, 630, 285)), fill=0.9)

    # Chest only — shift right past scroll glow
    save('chest', menu.crop((415, 112, 505, 205)), fill=0.9)

    save('user', hud.crop((16, 10, 78, 88)), fill=0.92)
    save('bird', hud.crop((100, 2, 184, 92)), fill=0.92)
    save('map', hud.crop((198, 6, 282, 86)), fill=0.92)
    save('compass', hud.crop((294, 4, 384, 92)), fill=0.92)

    aliases = {
        'wipe': 'blocked',
        'guild': 'home',
        'rankings': 'diamond_gold',
        'pvp': 'bird',
        'arena': 'bird',
        'drop': 'chest',
        'loot': 'chest',
        'dungeon-clear': 'check',
        'ack': 'check',
        'closed': 'check',
        'character': 'user',
        'operator': 'user',
        'party': 'user',
        'social': 'user',
        'progression': 'crystal_b',
        'bolt': 'crystal_b',
        'levelup': 'crystal_a',
    }
    for alias, src in aliases.items():
        Image.open(OUT / f'{src}.png').save(OUT / f'{alias}.png')


if __name__ == '__main__':
    main()
