"""Importa iconos ya recortados por el usuario y los normaliza a 128px con alpha."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

SRC = Path(r'G:\Imagenes\Iconos FFXVI')
OUT = Path(r'g:\Videos\Proyectos\webflux-demo\frontend\public\media\ff')
OUT.mkdir(parents=True, exist_ok=True)

SIZE = 128
FILL = 0.9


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


def content_bbox(img: Image.Image, thr=8, pad=3):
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


def normalize(path: Path, fill=FILL) -> Image.Image:
    tile = knock_out_black(Image.open(path))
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


def save_as(img: Image.Image, name: str):
    img.save(OUT / f'{name}.png')
    bb = img.split()[-1].getbbox()
    pct = ((bb[2] - bb[0]) * (bb[3] - bb[1]) / (SIZE * SIZE)) if bb else 0
    print(f'{name:18s} ~{pct:.0%}')


def main():
    # source file → canonical key(s)
    mapping = {
        'Dungeon_List.png': ['dungeons', 'dungeon', 'tomb'],
        'Dungeon List.png': ['dungeons', 'dungeon', 'tomb'],
        'Dungeon_Clear.png': ['dungeon-clear'],
        'Dungeon Clear.png': ['dungeon-clear'],
        'Dungeon.png': ['dungeons', 'dungeon'],  # legacy fallback
        'BOTIN.png': ['loot', 'drop', 'chest', 'loot_pin'],
        'ACKNOLEDGE.png': ['ack', 'closed'],
        'Anomaly Economic.png': ['anomaly_economic'],
        'Duty.png': ['journal', 'books', 'duty'],
        'Exclamation.png': ['open', 'quest_green', 'exclamation'],
        'LOGRO.png': ['achievement', 'star', 'logro'],
        'Map pin.png': ['location', 'map', 'pin_white', 'signal'],
        'Monster.png': ['monster', 'anomaly_monster'],
        'QUEST.png': ['quests', 'scroll', 'quest'],
        'Logo.png': ['logo'],
        'RAID.png': ['raids', 'raid', 'boss'],
        'Wipe.png': ['wipe', 'blocked'],
        'Craft.png': ['craft', 'crafting', 'anvil'],
        'PVP.png': ['pvp', 'arena', 'critical', 'combat'],
        'Social.png': ['social', 'user', 'party', 'character', 'operator'],
        'Total.png': ['total', 'dialogue'],
        'W PIN.png': ['rankings', 'all', 'w_pin', 'compass'],
        'weist.png': ['waist', 'belt'],
        'WEAPON.png': ['weapon'],
        'Accesorie.png': ['accessory', 'accesorie'],
        'armor.png': ['armor'],
        'Gear.png': ['gear'],
        'Gil.png': ['gil', 'economy'],
    }

    # Prefer user folder; fall back to cursor assets copies if needed
    asset_aliases = {
        'Dungeon.png': 'Dungeon-709bc39a-f139-4104-9c53-131a50496053.png',
        'Dungeon_List.png': 'Dungeon_List-91a777e2-e76c-4125-bc0c-09f294f0ba55.png',
        'Dungeon List.png': 'Dungeon_List-91a777e2-e76c-4125-bc0c-09f294f0ba55.png',
        'Dungeon_Clear.png': 'Dungeon_Clear-fc1b179f-ae95-4f8d-8ab1-d26bca5af793.png',
        'Dungeon Clear.png': 'Dungeon_Clear-fc1b179f-ae95-4f8d-8ab1-d26bca5af793.png',
        'BOTIN.png': 'BOTIN-54a71634-8f60-4741-bade-49e9d2b41c24.png',
        'ACKNOLEDGE.png': 'ACKNOLEDGE-51385edc-a029-4421-9649-23c3f660edd7.png',
        'Anomaly Economic.png': 'Anomaly_Economic-9a9fca1b-694e-4410-9662-3163ee247528.png',
        'Duty.png': 'Duty-fd075133-db05-4868-94ae-e7d02067d2e0.png',
        'Exclamation.png': 'Exclamation-9383c85a-0fbf-448b-a44e-2f96b6a3aabf.png',
        'LOGRO.png': 'LOGRO-c9b47120-156a-4069-86d4-b58610c02b1f.png',
        'Map pin.png': 'Map_pin-d8fa4633-e8cb-4bb0-aedf-4a3618da5c16.png',
        'Monster.png': 'Monster-fc1672b8-a28c-41d4-a0ab-9290eaa72f2f.png',
        'QUEST.png': 'QUEST-381d4632-4b65-4428-a1cf-a8e687572d07.png',
        'Logo.png': 'Logo-f018d3e1-8c3c-4b9c-ac4a-306155e736b4.png',
        'RAID.png': 'RAID-c1446b66-5f05-402a-b348-0d34ae8e5893.png',
        'Wipe.png': 'Wipe-204d934c-fe60-47a7-a592-58679e42fe11.png',
        'Craft.png': 'Craft-65e596cb-c780-4cf4-a12c-34c992548124.png',
        'PVP.png': 'PVP-c2eb45c3-effe-4ca9-b9c9-42f65d744a53.png',
        'Social.png': 'Social-fea1595d-fd5b-4b9d-811f-39ec0b6e942c.png',
        'Total.png': 'Total-03f473da-f6b6-4db4-abf0-5cf6ac720998.png',
        'W PIN.png': 'W_PIN-e8003ffa-e7b4-435b-ab8b-6f5a0374489d.png',
        'weist.png': 'weist-927e9b04-5627-4176-ae6d-fdaf2a6ff0d4.png',
        'WEAPON.png': 'WEAPON-5a3f0317-3247-4f9c-acf8-9c1b9e3128b0.png',
        'Accesorie.png': 'Accesorie-58919bfa-090f-4909-a3af-597b2d236289.png',
        'armor.png': 'armor-2890f147-3db2-44b2-af4e-6c9b20a13cc4.png',
        'Gear.png': 'Gear-020def18-5258-497d-a540-041a7dbf7477.png',
        'Gil.png': 'Gil-ebd8e1c6-fb91-4391-a44d-468f6e660346.png',
    }
    assets = Path(r'C:\Users\victo\.cursor\projects\g-Videos-Proyectos\assets')

    for src_name, keys in mapping.items():
        path = SRC / src_name
        if not path.exists():
            alt = assets / asset_aliases.get(src_name, '')
            if alt.exists():
                path = alt
            else:
                print('MISSING', src_name)
                continue
        img = normalize(path)
        for key in keys:
            save_as(img, key)

    # Waist/belt silhouettes need a bit more fill to read at small sizes
    waist_src = SRC / 'weist.png'
    if not waist_src.exists():
        waist_src = assets / asset_aliases.get('weist.png', '')
    if waist_src.exists():
        waist_img = normalize(waist_src, fill=0.96)
        save_as(waist_img, 'waist')
        save_as(waist_img, 'belt')

    # Aliases / leftovers
    if (OUT / 'social.png').exists():
        Image.open(OUT / 'social.png').save(OUT / 'guild.png')
    if (OUT / 'achievement.png').exists():
        Image.open(OUT / 'achievement.png').save(OUT / 'levelup.png')
    if (OUT / 'open.png').exists():
        Image.open(OUT / 'open.png').save(OUT / 'help.png')

    if not (OUT / 'progression.png').exists() and (OUT / 'achievement.png').exists():
        Image.open(OUT / 'achievement.png').save(OUT / 'progression.png')
        print('progression <- achievement')

    if (OUT / 'progression.png').exists():
        Image.open(OUT / 'progression.png').save(OUT / 'bolt.png')

    if (OUT / 'monster.png').exists():
        Image.open(OUT / 'monster.png').save(OUT / 'anomaly.png')
        print('anomaly <- monster')

    import_job_sheet(assets)
    import_player_icon(assets)


def import_job_sheet(assets: Path):
    sheet_path = SRC / 'Jobs.png'
    if not sheet_path.exists():
        sheet_path = assets / 'PC___Computer_-_Final_Fantasy_XIV__A_Realm_Reborn_-50e9b635-46b6-415d-8c3c-04ef1f0865cf.png'
    if not sheet_path.exists():
        print('MISSING Jobs.png')
        return

    sheet = Image.open(sheet_path).convert('RGBA')
    cw = rh = 112
    # (row, col) → keys  (grid 5×9 @ 112px)
    cells = {
        (0, 3): ['job-drg', 'job-dragoon'],
        (0, 4): ['job-rng', 'job-ranger'],
        (2, 2): ['job-whm', 'job-whitemage'],
        (1, 2): ['job-gdn', 'job-guardian'],
        (3, 2): ['job-nin', 'job-ninja'],
        (3, 1): ['job-sch', 'job-scholar'],
        (0, 0): ['job-adv', 'job-adventurer'],
    }
    for (row, col), keys in cells.items():
        tile = sheet.crop((col * cw, row * rh, (col + 1) * cw, (row + 1) * rh))
        # thin glyphs (WHM/SCH) need more fill
        fill = 0.96 if any(k.endswith(('whm', 'whitemage', 'sch', 'scholar')) for k in keys) else FILL
        # normalize() expects a Path — adapt via temp save or inline
        img = _normalize_image(tile, fill=fill)
        for key in keys:
            save_as(img, key)


def import_player_icon(assets: Path):
    path = SRC / 'PLAYER.png'
    if not path.exists():
        path = assets / 'PLAYER-15909eea-be95-4629-8540-5615439af965.png'
    if not path.exists():
        print('MISSING PLAYER.png')
        return
    save_as(normalize(path, fill=0.9), 'player')


def _normalize_image(tile: Image.Image, fill=FILL) -> Image.Image:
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


if __name__ == '__main__':
    main()
