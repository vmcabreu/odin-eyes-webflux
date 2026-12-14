from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'public' / 'media' / 'feed'
OUT.mkdir(parents=True, exist_ok=True)

NAMES = [
    'progression',
    'dungeons',
    'raids',
    'loot',
    'economy',
    'pvp',
    'quests',
    'social',
    'crafting',
]


def is_dark(px, x, y, thr=22):
    r, g, b = px[x, y][:3]
    return r < thr and g < thr and b < thr


def content_bounds(img):
    w, h = img.size
    px = img.load()
    ys = [y for y in range(h) if any(not is_dark(px, x, y) for x in range(0, w, 6))]
    xs = [x for x in range(w) if any(not is_dark(px, x, y) for y in range(0, h, 6))]
    return min(xs), min(ys), max(xs), max(ys)


def split_row(path):
    img = Image.open(path).convert('RGBA')
    x0, y0, x1, y1 = content_bounds(img)
    crop = img.crop((x0, y0, x1 + 1, y1 + 1))
    cw, ch = crop.size
    # Prefer middle band if tall (labels above/below)
    band = crop.crop((0, int(ch * 0.18), cw, int(ch * 0.82))) if ch > cw / 4 else crop
    bw, bh = band.size
    cell = bw / 9
    for i, name in enumerate(NAMES):
        left = int(i * cell)
        right = int((i + 1) * cell)
        tile = band.crop((left, 0, right, bh))
        # trim dark margins per tile
        tx0, ty0, tx1, ty1 = content_bounds(tile)
        pad = 4
        tile = tile.crop((
            max(0, tx0 - pad),
            max(0, ty0 - pad),
            min(tile.size[0], tx1 + 1 + pad),
            min(tile.size[1], ty1 + 1 + pad),
        ))
        # square canvas
        side = max(tile.size)
        canvas = Image.new('RGBA', (side, side), (0, 0, 0, 0))
        ox = (side - tile.size[0]) // 2
        oy = (side - tile.size[1]) // 2
        canvas.paste(tile, (ox, oy), tile)
        canvas = canvas.resize((128, 128), Image.Resampling.LANCZOS)
        canvas.save(OUT / f'{name}.png')
        print('saved', name, canvas.size)


def split_grid(path):
    img = Image.open(path).convert('RGBA')
    x0, y0, x1, y1 = content_bounds(img)
    crop = img.crop((x0, y0, x1 + 1, y1 + 1))
    # remove label-heavy bottom by taking top ~78%
    cw, ch = crop.size
    grid = crop.crop((0, 0, cw, int(ch * 0.78)))
    gw, gh = grid.size
    for i, name in enumerate(NAMES):
        row, col = divmod(i, 3)
        left = int(col * gw / 3)
        upper = int(row * gh / 3)
        right = int((col + 1) * gw / 3)
        lower = int((row + 1) * gh / 3)
        tile = grid.crop((left, upper, right, lower))
        tx0, ty0, tx1, ty1 = content_bounds(tile)
        pad = 6
        tile = tile.crop((
            max(0, tx0 - pad),
            max(0, ty0 - pad),
            min(tile.size[0], tx1 + 1 + pad),
            min(tile.size[1], ty1 + 1 + pad),
        ))
        side = max(tile.size)
        canvas = Image.new('RGBA', (side, side), (0, 0, 0, 0))
        ox = (side - tile.size[0]) // 2
        oy = (side - tile.size[1]) // 2
        canvas.paste(tile, (ox, oy), tile)
        canvas = canvas.resize((128, 128), Image.Resampling.LANCZOS)
        # Prefer grid art if richer; overwrite
        canvas.save(OUT / f'{name}.png')
        print('grid saved', name)


if __name__ == '__main__':
    assets = Path(r'C:\Users\victo\.cursor\projects\g-Videos-Proyectos\assets')
    split_row(assets / 'feed-icons-row.jpg')
    split_grid(assets / 'feed-system-icons.jpg')
    # event aliases
    aliases = {
        'levelup': 'progression',
        'maxlevel': 'progression',
        'dungeon-clear': 'dungeons',
        'boss': 'raids',
        'wipe': 'raids',
        'drop': 'loot',
        'anomaly': 'economy',
        'arena': 'pvp',
        'achievement': 'quests',
        'guild': 'social',
        'craft': 'crafting',
        'journal': 'quests',
        'all': 'quests',
    }
    for alias, src in aliases.items():
        src_path = OUT / f'{src}.png'
        if src_path.exists():
            Image.open(src_path).save(OUT / f'{alias}.png')
            print('alias', alias, '->', src)
