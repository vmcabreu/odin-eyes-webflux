"""Re-extrae iconos FF: fondo transparente + canvas uniforme con padding."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ASSETS = Path(r'C:\Users\victo\.cursor\projects\g-Videos-Proyectos\assets')
OUT = Path(r'g:\Videos\Proyectos\webflux-demo\frontend\public\media\ff')
OUT.mkdir(parents=True, exist_ok=True)

PINS = ASSETS / 'PC___Computer_-_Final_Fantasy_XVI_-_Miscellaneous_-dcf7224e-cef9-4d1e-948b-a76996cd97a1.png'
HUD = ASSETS / '555053-42cc81bf-4b00-4699-8d8f-c930f5f71cba.png'
MARKERS = ASSETS / 'PC___Computer_-_Final_Fantasy_XVI_-_Miscellaneous_-c6bf9b1e-4f0c-469c-b178-9f0347f8481a.png'
MENU = ASSETS / 'PC___Computer_-_Final_Fantasy_XVI_-_Miscellaneous_-5754df3d-a429-4ba2-82af-d2218b779f29.png'

SIZE = 128
FILL = 0.84


def knock_out_black(img: Image.Image, thr=18) -> Image.Image:
    img = img.convert('RGBA')
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if r <= thr and g <= thr and b <= thr:
                px[x, y] = (0, 0, 0, 0)
    return img


def content_bbox(img: Image.Image, thr=10, pad=6):
    px = img.load()
    w, h = img.size
    xs, ys = [], []
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a > 12 and max(r, g, b) > thr:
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


def normalize(tile: Image.Image, size=SIZE, fill=FILL) -> Image.Image:
    tile = knock_out_black(tile)
    box = content_bbox(tile)
    tile = tile.crop(box)
    tw, th = tile.size
    target = int(size * fill)
    scale = min(target / max(tw, 1), target / max(th, 1))
    nw = max(1, int(round(tw * scale)))
    nh = max(1, int(round(th * scale)))
    resized = tile.resize((nw, nh), Image.Resampling.LANCZOS)
    canvas = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    canvas.paste(resized, ((size - nw) // 2, (size - nh) // 2), resized)
    return canvas


def save_box(img: Image.Image, box, name: str, fill=FILL):
    x0, y0, x1, y1 = box
    x0 = max(0, x0)
    y0 = max(0, y0)
    x1 = min(img.size[0], x1)
    y1 = min(img.size[1], y1)
    out = normalize(img.crop((x0, y0, x1, y1)), fill=fill)
    out.save(OUT / f'{name}.png')
    alpha = out.split()[-1]
    bb = alpha.getbbox()
    pct = ((bb[2] - bb[0]) * (bb[3] - bb[1]) / (SIZE * SIZE)) if bb else 0
    print(f'{name:16s} {pct:.0%}')


def main():
    pins = Image.open(PINS).convert('RGBA')
    hud = Image.open(HUD).convert('RGBA')
    menu = Image.open(MENU).convert('RGBA')
    markers = Image.open(MARKERS).convert('RGBA')

    # Crest / combat / location pins
    save_box(pins, (8, 20, 168, 172), 'crest')
    save_box(pins, (168, 20, 330, 172), 'combat')
    save_box(pins, (340, 28, 480, 172), 'location')

    # HUD — exact content ranges with margin
    save_box(hud, (10, 4, 84, 92), 'user', fill=0.86)
    save_box(hud, (98, 0, 188, 94), 'bird', fill=0.86)
    save_box(hud, (192, 2, 288, 90), 'map', fill=0.86)
    save_box(hud, (288, 0, 384, 94), 'compass', fill=0.86)

    # Menu pins (6 + 6), leave check/help alone
    top = ['shop', 'anvil', 'card', 'harp', 'books', 'dialogue']
    bottom = ['star', 'chocobo', 'tomb', 'scroll', 'chest', 'magic']
    mw = 600
    for i, name in enumerate(top):
        x0 = int(i * mw / 6) + 2
        x1 = int((i + 1) * mw / 6) - 1
        save_box(menu, (x0, 2, x1, 112), name)
    for i, name in enumerate(bottom):
        x0 = int(i * mw / 6) + 2
        x1 = int((i + 1) * mw / 6) - 1
        save_box(menu, (x0, 106, x1, 210), name)

    # Full checkmark + help (auto-detected)
    save_box(menu, (590, 0, 700, 100), 'check', fill=0.82)
    save_box(menu, (600, 108, 730, 212), 'help')

    # Markers — generous single-icon boxes
    save_box(markers, (10, 90, 100, 195), 'quest_green')
    save_box(markers, (10, 8, 100, 100), 'quest_red')
    save_box(markers, (10, 185, 100, 290), 'heal')
    # green chest teardrop (bottom-right cluster, first blob)
    save_box(markers, (170, 14, 245, 88), 'home', fill=0.92)
    save_box(markers, (250, 12, 322, 90), 'blocked', fill=0.92)
    save_box(markers, (318, 12, 430, 130), 'monster')
    save_box(markers, (240, 200, 335, 305), 'pin_white')
    save_box(markers, (450, 12, 572, 158), 'diamond_gold', fill=0.9)
    save_box(markers, (630, 298, 825, 410), 'footprints', fill=0.88)
    save_box(markers, (595, 2, 725, 145), 'crystal_a', fill=0.9)
    save_box(markers, (605, 138, 750, 305), 'crystal_b', fill=0.9)
    save_box(markers, (555, 215, 630, 285), 'flare', fill=0.9)
    save_box(markers, (716, 326, 788, 404), 'loot_pin', fill=0.92)

    aliases = {
        'progression': 'crystal_b',
        'levelup': 'crystal_a',
        'maxlevel': 'crest',
        'dungeons': 'tomb',
        'dungeon-clear': 'check',
        'raids': 'combat',
        'boss': 'combat',
        'wipe': 'blocked',
        'loot': 'chest',
        'drop': 'chest',  # clean menu chest — avoids clipped marker
        'economy': 'shop',
        'anomaly': 'monster',
        'pvp': 'bird',
        'arena': 'bird',
        'quests': 'scroll',
        'achievement': 'star',
        'social': 'user',
        'guild': 'home',
        'crafting': 'anvil',
        'craft': 'anvil',
        'journal': 'books',
        'all': 'compass',
        'signal': 'compass',
        'character': 'user',
        'operator': 'user',
        'party': 'user',
        'rankings': 'diamond_gold',
        'open': 'quest_green',
        'critical': 'combat',
        'ack': 'check',
        'closed': 'check',
        'total': 'dialogue',
        'bolt': 'crystal_b',
    }
    for alias, src in aliases.items():
        src_path = OUT / f'{src}.png'
        if src_path.exists():
            Image.open(src_path).save(OUT / f'{alias}.png')
        else:
            print('MISSING', src)


if __name__ == '__main__':
    main()
