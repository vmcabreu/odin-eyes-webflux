"""Re-crop markers correctly and remap aliases to the right glyphs."""
from pathlib import Path

from PIL import Image

ASSETS = Path(r'C:\Users\victo\.cursor\projects\g-Videos-Proyectos\assets')
OUT = Path(r'g:\Videos\Proyectos\webflux-demo\frontend\public\media\ff')
MARKERS = ASSETS / 'PC___Computer_-_Final_Fantasy_XVI_-_Miscellaneous_-c6bf9b1e-4f0c-469c-b178-9f0347f8481a.png'


def save_crop(img: Image.Image, box, name: str, size=128):
    tile = img.crop(box).convert('RGBA')
    px = tile.load()
    w, h = tile.size

    def content(x, y):
        r, g, b, a = px[x, y]
        return a > 15 and not (r < 14 and g < 14 and b < 14)

    xs = [x for x in range(w) if any(content(x, y) for y in range(0, h, 2))]
    ys = [y for y in range(h) if any(content(x, y) for x in range(0, w, 2))]
    if xs and ys:
        pad = 2
        tile = tile.crop((
            max(0, xs[0] - pad),
            max(0, ys[0] - pad),
            min(w, xs[-1] + 1 + pad),
            min(h, ys[-1] + 1 + pad),
        ))
    side = max(tile.size)
    canvas = Image.new('RGBA', (side, side), (0, 0, 0, 0))
    canvas.paste(tile, ((side - tile.size[0]) // 2, (side - tile.size[1]) // 2), tile)
    canvas = canvas.resize((size, size), Image.Resampling.LANCZOS)
    canvas.save(OUT / f'{name}.png')
    print('fixed', name)


def main():
    m = Image.open(MARKERS).convert('RGBA')

    # Correct marker sheet crops (coords from grid preview)
    save_crop(m, (8, 95, 78, 185), 'quest_green')      # green !
    save_crop(m, (8, 8, 78, 95), 'quest_red')          # red ornate pin
    save_crop(m, (8, 195, 78, 285), 'heal')             # green +
    save_crop(m, (730, 310, 820, 400), 'loot_pin')      # green chest pin
    save_crop(m, (70, 310, 145, 395), 'quest_locked')   # locked !
    save_crop(m, (160, 8, 240, 95), 'home')             # two houses
    save_crop(m, (240, 8, 320, 90), 'blocked')          # no-entry small
    save_crop(m, (330, 20, 410, 110), 'monster')        # purple with figure
    save_crop(m, (250, 210, 320, 295), 'pin_white')
    save_crop(m, (360, 210, 560, 295), 'arrow_gold')
    save_crop(m, (450, 10, 580, 170), 'diamond_gold')
    save_crop(m, (640, 310, 780, 400), 'footprints')
    save_crop(m, (590, 10, 720, 140), 'crystal_a')      # blue crystal circle
    save_crop(m, (590, 150, 760, 320), 'crystal_b')     # brighter crystal
    save_crop(m, (540, 200, 630, 290), 'flare')
    save_crop(m, (8, 300, 110, 410), 'wipe_mark')       # large no-entry

    # Semantic aliases — only use verified good glyphs
    aliases = {
        # systems
        'progression': 'crystal_b',
        'dungeons': 'tomb',
        'raids': 'combat',
        'loot': 'chest',
        'economy': 'shop',
        'pvp': 'combat',
        'quests': 'scroll',
        'social': 'user',
        'crafting': 'anvil',
        'journal': 'books',
        'all': 'compass',
        'signal': 'compass',
        # events
        'levelup': 'crystal_a',
        'maxlevel': 'crest',
        'dungeon-clear': 'check',
        'boss': 'combat',
        'wipe': 'wipe_mark',
        'drop': 'loot_pin',
        'anomaly': 'monster',
        'arena': 'combat',
        'achievement': 'star',
        'guild': 'home',
        'craft': 'anvil',
        # chrome
        'party': 'user',
        'operator': 'user',
        'character': 'user',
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
        if not src_path.exists():
            print('MISSING', src)
            continue
        Image.open(src_path).save(OUT / f'{alias}.png')
        print('alias', alias, '<-', src)


if __name__ == '__main__':
    main()
