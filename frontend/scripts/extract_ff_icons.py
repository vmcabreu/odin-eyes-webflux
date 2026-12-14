"""Extrae iconos FF UI con recortes manuales por rejilla."""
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


def save_crop(img: Image.Image, box, name: str, size=128):
    tile = img.crop(box).convert('RGBA')
    # trim near-black margins
    px = tile.load()
    w, h = tile.size

    def content(x, y):
        r, g, b, a = px[x, y]
        return a > 15 and not (r < 14 and g < 14 and b < 14)

    xs = [x for x in range(w) if any(content(x, y) for y in range(0, h, 2))]
    ys = [y for y in range(h) if any(content(x, y) for x in range(0, w, 2))]
    if xs and ys:
        tile = tile.crop((xs[0], ys[0], xs[-1] + 1, ys[-1] + 1))
    side = max(tile.size)
    canvas = Image.new('RGBA', (side, side), (0, 0, 0, 0))
    canvas.paste(tile, ((side - tile.size[0]) // 2, (side - tile.size[1]) // 2), tile)
    canvas = canvas.resize((size, size), Image.Resampling.LANCZOS)
    canvas.save(OUT / f'{name}.png')
    print('ok', name, canvas.size)


def row_split(img: Image.Image, y0, y1, names, xpad=4):
    w = img.size[0]
    n = len(names)
    for i, name in enumerate(names):
        x0 = int(i * w / n) + xpad
        x1 = int((i + 1) * w / n) - xpad
        save_crop(img, (x0, y0, x1, y1), name)


def main():
    # --- Pins: header ~40px, then 3 circles ---
    pins = Image.open(PINS).convert('RGBA')
    row_split(pins, 42, 168, ['crest', 'combat', 'location'], xpad=8)

    # --- HUD gold line icons: 4 across ---
    hud = Image.open(HUD).convert('RGBA')
    row_split(hud, 4, 92, ['user', 'bird', 'map', 'compass'], xpad=6)

    # --- Menu pins: 2 rows x 6 (+ loose check/help on right) ---
    menu = Image.open(MENU).convert('RGBA')
    # main grid roughly left 0..620, two rows
    top = ['shop', 'anvil', 'card', 'harp', 'books', 'dialogue']
    bottom = ['star', 'chocobo', 'tomb', 'scroll', 'chest', 'magic']
    mw = 620
    for i, name in enumerate(top):
        x0 = int(i * mw / 6) + 4
        x1 = int((i + 1) * mw / 6) - 4
        save_crop(menu, (x0, 8, x1, 105), name)
    for i, name in enumerate(bottom):
        x0 = int(i * mw / 6) + 4
        x1 = int((i + 1) * mw / 6) - 4
        save_crop(menu, (x0, 108, x1, 205), name)
    # checkmark (green) and help on the right
    save_crop(menu, (620, 20, 720, 100), 'check')
    save_crop(menu, (620, 110, 720, 205), 'help')

    # --- Markers: crop useful regions by approximate grid ---
    markers = Image.open(MARKERS).convert('RGBA')
    # Left cluster pins/diamonds — sample key cells
    # Row1-ish pins
    save_crop(markers, (8, 8, 70, 90), 'quest_red')
    save_crop(markers, (120, 8, 185, 90), 'quest_green')
    save_crop(markers, (185, 8, 250, 90), 'heal')
    save_crop(markers, (250, 8, 315, 90), 'loot_pin')
    save_crop(markers, (70, 8, 130, 90), 'quest_locked')
    # diamonds / monster
    save_crop(markers, (120, 100, 185, 175), 'quest_diamond')
    save_crop(markers, (320, 40, 390, 120), 'monster')
    # utility
    save_crop(markers, (430, 20, 500, 90), 'blocked')
    save_crop(markers, (500, 20, 590, 100), 'home')
    save_crop(markers, (590, 30, 650, 100), 'pin_white')
    save_crop(markers, (650, 40, 760, 140), 'arrow_gold')
    save_crop(markers, (760, 20, 860, 160), 'diamond_gold')
    save_crop(markers, (430, 140, 520, 220), 'footprints')
    save_crop(markers, (560, 160, 660, 280), 'crystal_a')
    save_crop(markers, (660, 160, 780, 300), 'crystal_b')
    save_crop(markers, (780, 200, 900, 320), 'flare')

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
        'drop': 'loot_pin',
        'economy': 'shop',
        'anomaly': 'monster',
        'pvp': 'combat',
        'arena': 'combat',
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
        'critical': 'quest_red',
        'ack': 'check',
        'closed': 'blocked',
        'total': 'dialogue',
        'bolt': 'flare',
    }
    for alias, src in aliases.items():
        src_path = OUT / f'{src}.png'
        if src_path.exists():
            Image.open(src_path).save(OUT / f'{alias}.png')
            print('alias', alias, '<-', src)
        else:
            print('MISSING', src, 'for', alias)


if __name__ == '__main__':
    main()
