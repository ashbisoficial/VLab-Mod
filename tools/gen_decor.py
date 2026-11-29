#!/usr/bin/env python3
"""Genera texturas, modelos, blockstates, items, loot y lang de los bloques decorativos del laboratorio."""
import json, os, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
RES = os.path.join(ROOT, "src", "main", "resources")
A = os.path.join(RES, "assets", "madlab")
D = os.path.join(RES, "data")
MOD = "madlab"


def wj(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(data, open(path, "w", encoding="utf-8"), indent=1, ensure_ascii=False)


# ------------------------------------------------------------ texturas
def tex(name, fn, seed=1):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    rnd = random.Random(seed)
    fn(img, rnd)
    p = os.path.join(A, "textures", "block", "decor", name + ".png")
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)


def fill(img, rnd, base, amt=8):
    for y in range(16):
        for x in range(16):
            d = rnd.randint(-amt, amt)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in base) + (255,))


def t_wood(img, rnd):
    fill(img, rnd, (96, 66, 40), 7)
    for y in (0, 5, 10, 15):
        for x in range(16):
            img.putpixel((x, y), (60, 40, 24, 255))
    for (x, y) in ((3, 2), (11, 7), (6, 12)):
        img.putpixel((x, y), (130, 95, 60, 255))


def t_steel(img, rnd):
    fill(img, rnd, (150, 156, 166), 8)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(100, 106, 118, 255))
    for p in ((2, 2), (13, 2), (2, 13), (13, 13)):
        img.putpixel(p, (210, 214, 222, 255))


def t_dark(img, rnd):
    fill(img, rnd, (44, 46, 54), 6)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(26, 27, 33, 255))


def t_copper(img, rnd):
    fill(img, rnd, (184, 108, 62), 9)
    for y in range(0, 16, 3):
        for x in range(16):
            img.putpixel((x, y), (120, 66, 36, 255))


def liquid(base, bubble):
    def f(img, rnd):
        fill(img, rnd, base, 10)
        d = ImageDraw.Draw(img)
        d.rectangle((0, 0, 15, 15), outline=tuple(int(c * 0.6) for c in base) + (255,))
        for _ in range(7):
            x, y = rnd.randint(2, 13), rnd.randint(2, 13)
            img.putpixel((x, y), bubble + (255,))
            img.putpixel((x + 1, y), bubble + (255,))
        d.line((3, 2, 3, 9), fill=bubble + (255,))
    return f


def t_hazard(img, rnd):
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), (232, 196, 28, 255) if ((x + y) // 4) % 2 == 0 else (30, 30, 30, 255))


def t_barrel(img, rnd):
    fill(img, rnd, (58, 120, 64), 8)
    d = ImageDraw.Draw(img)
    for y in (3, 12):
        d.line((0, y, 15, y), fill=(36, 80, 42, 255))
    d.ellipse((5, 5, 10, 10), outline=(230, 230, 200, 255))
    d.rectangle((7, 6, 8, 8), fill=(230, 230, 200, 255))


def t_screen(img, rnd):
    fill(img, rnd, (8, 24, 14), 2)
    d = ImageDraw.Draw(img)
    for i, y in enumerate((2, 5, 8, 11)):
        d.line((2, y, 4 + (i * 5) % 9 + 3, y), fill=(60, 230, 110, 255))
    d.line((2, 13, 5, 13), fill=(180, 255, 200, 255))


def t_board(img, rnd):
    fill(img, rnd, (120, 90, 60), 6)
    d = ImageDraw.Draw(img)
    for y in range(1, 16, 3):
        for x in range(1, 16, 3):
            img.putpixel((x, y), (70, 50, 34, 255))
    d.rectangle((2, 3, 5, 4), fill=(170, 174, 184, 255)); d.line((3, 5, 3, 10), fill=(110, 70, 40, 255))   # martillo
    d.line((8, 2, 8, 12), fill=(170, 174, 184, 255)); d.rectangle((7, 12, 9, 13), fill=(200, 60, 40, 255))  # destornillador
    d.rectangle((11, 3, 13, 5), fill=(170, 174, 184, 255)); d.line((12, 6, 12, 12), fill=(170, 174, 184, 255))  # llave


def t_lamp(img, rnd):
    fill(img, rnd, (190, 235, 255), 6)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(120, 200, 240, 255))
    d.line((0, 8, 15, 8), fill=(255, 255, 255, 255))


def t_pipe(img, rnd):
    fill(img, rnd, (120, 128, 138), 7)
    d = ImageDraw.Draw(img)
    for y in (2, 13):
        d.line((0, y, 15, y), fill=(70, 76, 86, 255))
    d.line((4, 0, 4, 15), fill=(190, 196, 206, 255))


def t_specimen(img, rnd):
    fill(img, rnd, (84, 190, 110), 9)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(40, 110, 62, 255))
    d.ellipse((4, 3, 11, 8), fill=(180, 80, 150, 255))
    d.line((5, 8, 4, 13), fill=(180, 80, 150, 255)); d.line((7, 8, 7, 14), fill=(180, 80, 150, 255)); d.line((10, 8, 11, 13), fill=(180, 80, 150, 255))
    img.putpixel((6, 5), (255, 255, 255, 255)); img.putpixel((9, 5), (255, 255, 255, 255))


def t_glow(img, rnd):
    fill(img, rnd, (150, 220, 255), 6)
    d = ImageDraw.Draw(img)
    d.ellipse((3, 3, 12, 12), outline=(255, 255, 255, 255))



def t_tank(img, rnd):
    fill(img, rnd, (50, 160, 105), 9)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(30, 100, 66, 255))
    d.ellipse((5, 4, 11, 10), fill=(32, 90, 62, 255)); d.line((6, 10, 5, 14), fill=(32, 90, 62, 255)); d.line((9, 10, 10, 14), fill=(32, 90, 62, 255))
    for _ in range(8):
        x, y = rnd.randint(1, 14), rnd.randint(1, 14); img.putpixel((x, y), (200, 255, 220, 255))


def t_blueprint(img, rnd):
    fill(img, rnd, (30, 72, 130), 4)
    d = ImageDraw.Draw(img)
    for k in range(0, 16, 4):
        d.line((k, 0, k, 15), fill=(60, 110, 180, 255)); d.line((0, k, 15, k), fill=(60, 110, 180, 255))
    d.rectangle((3, 3, 12, 12), outline=(235, 240, 255, 255)); d.ellipse((6, 6, 9, 9), outline=(235, 240, 255, 255))
    d.line((3, 8, 12, 8), fill=(235, 240, 255, 255)); d.line((8, 3, 8, 12), fill=(235, 240, 255, 255))
    d.rectangle((0, 0, 15, 15), outline=(200, 170, 110, 255))


def t_gauges(img, rnd):
    fill(img, rnd, (52, 56, 66), 4)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(26, 28, 34, 255))
    for cx in (4, 11):
        d.ellipse((cx - 3, 3, cx + 3, 9), fill=(225, 228, 220, 255), outline=(150, 154, 160, 255))
        d.line((cx, 6, cx + 2, 4), fill=(210, 40, 40, 255))
    d.rectangle((2, 11, 13, 13), fill=(30, 34, 40, 255)); d.line((3, 12, 8, 12), fill=(70, 230, 110, 255))


def t_cabinet(img, rnd):
    fill(img, rnd, (150, 158, 168), 6)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(90, 96, 108, 255))
    for y in (5, 10): d.line((1, y, 14, y), fill=(90, 96, 108, 255))
    for y in (2, 7, 12): d.line((6, y, 9, y), fill=(40, 42, 50, 255))


def t_bone(img, rnd):
    fill(img, rnd, (226, 220, 196), 6)
    d = ImageDraw.Draw(img)
    d.rectangle((3, 5, 6, 8), fill=(40, 36, 32, 255)); d.rectangle((9, 5, 12, 8), fill=(40, 36, 32, 255))
    d.rectangle((7, 9, 8, 11), fill=(70, 64, 56, 255))
    for x in (4, 6, 9, 11): d.line((x, 12, x, 14), fill=(70, 64, 56, 255))


def t_tile(img, rnd):
    fill(img, rnd, (228, 233, 238), 4)
    d = ImageDraw.Draw(img)
    for k in (0, 8): d.line((k, 0, k, 15), fill=(170, 178, 188, 255)); d.line((0, k, 15, k), fill=(170, 178, 188, 255))


def t_tile_dark(img, rnd):
    fill(img, rnd, (52, 58, 70), 4)
    d = ImageDraw.Draw(img)
    for k in (0, 8): d.line((k, 0, k, 15), fill=(28, 32, 40, 255)); d.line((0, k, 15, k), fill=(28, 32, 40, 255))


def t_grate(img, rnd):
    fill(img, rnd, (84, 90, 100), 4)
    d = ImageDraw.Draw(img)
    for x in range(2, 15, 4):
        for y in range(2, 15, 4): d.rectangle((x, y, x + 1, y + 1), fill=(0, 0, 0, 0))


def t_crate(img, rnd):
    fill(img, rnd, (122, 90, 54), 7)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(70, 50, 30, 255)); d.line((0, 0, 15, 15), fill=(86, 62, 36, 255)); d.line((0, 15, 15, 0), fill=(86, 62, 36, 255))


def t_leather(img, rnd):
    fill(img, rnd, (110, 44, 40), 6)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=(70, 26, 24, 255))

TEXTURES = {
    "wood": t_wood, "steel": t_steel, "dark": t_dark, "copper": t_copper,
    "liquid_green": liquid((70, 220, 90), (200, 255, 200)),
    "liquid_blue": liquid((60, 120, 240), (190, 220, 255)),
    "liquid_red": liquid((220, 50, 60), (255, 190, 190)),
    "liquid_purple": liquid((160, 70, 220), (230, 190, 255)),
    "liquid_yellow": liquid((235, 210, 50), (255, 250, 190)),
    "hazard": t_hazard, "barrel": t_barrel, "screen": t_screen, "board": t_board,
    "lamp": t_lamp, "pipe": t_pipe, "specimen": t_specimen, "glow": t_glow,
    "tank": t_tank, "blueprint": t_blueprint, "gauges": t_gauges, "cabinet": t_cabinet, "bone": t_bone,
    "tile": t_tile, "tile_dark": t_tile_dark, "grate": t_grate, "crate": t_crate, "leather": t_leather,
}
for i, (n, f) in enumerate(TEXTURES.items()):
    tex(n, f, i + 1)


# ------------------------------------------------------------ modelos
def box(a, b, t, **faces):
    """Cubo from a hasta b (px). t = textura por defecto; faces = {north: 'otra'} sobrescribe."""
    fs = {}
    for side in ("north", "south", "east", "west", "up", "down"):
        fs[side] = {"texture": "#" + faces.get(side, t)}
    return {"from": list(a), "to": list(b), "faces": fs}


DIRS = {"up": (1, 1), "down": (1, 0), "north": (2, 0), "south": (2, 1), "east": (0, 1), "west": (0, 0)}


def vol(e):
    return (e["to"][0] - e["from"][0]) * (e["to"][1] - e["from"][1]) * (e["to"][2] - e["from"][2])


def fix_zfight(els):
    """Si dos cubos comparten una cara coplanar de la misma dirección, mete 0.02 px hacia dentro el más pequeño."""
    for _ in range(40):
        changed = False
        for i in range(len(els)):
            for j in range(i + 1, len(els)):
                a, b = els[i], els[j]
                for d, (ax, hi) in DIRS.items():
                    key = "to" if hi else "from"
                    if abs(a[key][ax] - b[key][ax]) > 1e-6: continue
                    o = [k for k in range(3) if k != ax]
                    if all(min(a["to"][k], b["to"][k]) - max(a["from"][k], b["from"][k]) > 1e-6 for k in o):
                        small = a if vol(a) < vol(b) else b
                        small[key][ax] += -0.02 if hi else 0.02
                        changed = True
        if not changed: return


def model(name, elements, textures_used, particle):
    fix_zfight(elements)
    texs = {t: f"{MOD}:block/decor/{t}" for t in textures_used}
    texs["particle"] = f"{MOD}:block/decor/{particle}"
    wj(os.path.join(A, "models", "block", "decor", name + ".json"),
       {"textures": texs, "elements": elements})
    wj(os.path.join(A, "models", "item", name + ".json"),
       {"parent": f"{MOD}:block/decor/{name}", "display": {
           "gui": {"rotation": [30, 225, 0], "scale": [0.62, 0.62, 0.62]},
           "ground": {"scale": [0.5, 0.5, 0.5]}, "fixed": {"scale": [0.7, 0.7, 0.7]},
           "thirdperson_righthand": {"scale": [0.4, 0.4, 0.4]}, "firstperson_righthand": {"scale": [0.4, 0.4, 0.4]}}})


def used(els):
    s = set()
    for e in els:
        for f in e["faces"].values():
            s.add(f["texture"][1:])
    return sorted(s)


M = {}
# mesa de trabajo
M["lab_table"] = [box((0, 13, 0), (16, 16, 16), "wood", down="dark"),
                  box((1, 0, 1), (3, 13, 3), "steel"), box((13, 0, 1), (15, 13, 3), "steel"),
                  box((1, 0, 13), (3, 13, 15), "steel"), box((13, 0, 13), (15, 13, 15), "steel"),
                  box((3, 9, 2), (13, 10, 3), "dark"), box((3, 9, 13), (13, 10, 14), "dark")]
# mesa con herramientas
M["lab_table_tools"] = M["lab_table"] + [
    box((10, 16, 2), (14, 20, 6), "liquid_green"), box((2, 16, 10), (8, 17, 11), "steel"),
    box((8, 16, 10), (10, 17, 11), "hazard"), box((2, 16, 3), (7, 17, 5), "dark"),
    box((3, 17, 3), (6, 18, 5), "copper")] if False else M["lab_table"] + [
    box((10, 16, 2), (14, 16.01, 6), "liquid_green")]  # placeholder (se reemplaza abajo)
M["lab_table_tools"] = [box((0, 13, 0), (16, 16, 16), "wood", down="dark"),
                        box((1, 0, 1), (3, 13, 3), "steel"), box((13, 0, 1), (15, 13, 3), "steel"),
                        box((1, 0, 13), (3, 13, 15), "steel"), box((13, 0, 13), (15, 13, 15), "steel"),
                        box((3, 9, 2), (13, 10, 3), "dark"), box((3, 9, 13), (13, 10, 14), "dark")]
# las herramientas apoyadas sobre la mesa (y 16 = tope del bloque; usamos y<=16 comprimiendo la mesa)
M["lab_table_tools"] = [box((0, 8, 0), (16, 11, 16), "wood", down="dark"),
                        box((1, 0, 1), (3, 8, 3), "steel"), box((13, 0, 1), (15, 8, 3), "steel"),
                        box((1, 0, 13), (3, 8, 15), "steel"), box((13, 0, 13), (15, 8, 15), "steel"),
                        box((10, 11, 2), (14, 16, 6), "liquid_green"),
                        box((2, 11, 10), (8, 12, 11.5), "steel"), box((8, 11, 10), (11, 12, 11.5), "hazard"),
                        box((2, 11, 3), (7, 13, 6), "dark"), box((3, 13, 3.5), (6, 14, 5.5), "copper"),
                        box((9, 11, 9), (14, 14, 14), "liquid_purple")]
# gradilla de tubos
rack = [box((1, 0, 5), (15, 1, 11), "wood"), box((1, 0, 5), (2, 7, 11), "wood"), box((14, 0, 5), (15, 7, 11), "wood"),
        box((1, 6, 5), (15, 7, 11), "wood")]
for i, c in enumerate(("liquid_red", "liquid_blue", "liquid_green", "liquid_yellow", "liquid_purple")):
    x = 2.5 + i * 2.5
    rack.append(box((x, 1, 7), (x + 2, 6, 9), c))
    rack.append(box((x, 7, 7), (x + 2, 11, 9), "steel"))
M["test_tube_rack"] = rack
# matraz
M["lab_flask"] = [box((3, 0, 3), (13, 2, 13), "liquid_green"), box((4, 2, 4), (12, 5, 12), "liquid_green"),
                  box((5, 5, 5), (11, 8, 11), "liquid_green"), box((6.5, 8, 6.5), (9.5, 13, 9.5), "steel"),
                  box((6, 13, 6), (10, 15, 10), "wood")]
M["chemical_barrel"] = [box((2, 0, 2), (14, 16, 14), "barrel"), box((1.5, 5, 1.5), (14.5, 8, 14.5), "hazard"),
                        box((3, 15, 3), (13, 16, 13), "dark", up="dark")]
M["specimen_jar"] = [box((3, 0, 3), (13, 2, 13), "steel"), box((3, 14, 3), (13, 16, 13), "steel"),
                     box((4, 2, 4), (12, 14, 12), "specimen", up="liquid_green", down="liquid_green")]
M["lab_monitor"] = [box((5, 0, 5), (11, 1, 11), "dark"), box((7, 1, 7), (9, 5, 9), "dark"),
                    box((1, 5, 6), (15, 15, 10), "dark", north="screen")]
M["tesla_coil"] = [box((4, 0, 4), (12, 3, 12), "dark"), box((6, 3, 6), (10, 11, 10), "copper"),
                   box((4, 5, 4), (12, 6, 12), "steel"), box((5, 8, 5), (11, 9, 11), "steel"),
                   box((5, 11, 5), (11, 16, 11), "glow")]
M["lab_lamp"] = [box((1, 14, 6), (15, 16, 10), "dark"), box((2, 12, 7), (14, 14, 9), "lamp")]
M["tool_rack"] = [box((0, 0, 14), (16, 16, 16), "dark", north="board"),
                  box((2, 10, 12), (5, 12, 14), "steel"), box((10, 5, 12), (14, 6, 14), "hazard")]
M["lab_shelf"] = [box((0, 0, 13), (16, 16, 16), "wood"), box((0, 0, 3), (1, 16, 16), "wood"),
                  box((15, 0, 3), (16, 16, 16), "wood"), box((1, 5, 3), (15, 6, 13), "wood"),
                  box((1, 10, 3), (15, 11, 13), "wood"), box((1, 15, 3), (15, 16, 13), "wood"),
                  box((3, 1, 6), (6, 5, 9), "liquid_red"), box((8, 1, 8), (11, 4, 11), "liquid_blue"),
                  box((3, 6, 7), (6, 10, 10), "liquid_purple"), box((9, 6, 5), (13, 9, 9), "liquid_yellow"),
                  box((4, 11, 6), (7, 15, 9), "liquid_green"), box((9, 11, 7), (12, 14, 10), "steel")]
M["lab_microscope"] = [box((4, 0, 4), (12, 2, 12), "dark"), box((6, 2, 9), (10, 12, 12), "steel"),
                       box((6, 6, 4), (10, 14, 8), "steel"), box((7, 14, 5), (9, 16, 7), "dark"),
                       box((7, 3, 4), (9, 6, 6), "dark"), box((4, 5, 3), (12, 6, 10), "steel")]
M["lab_pipe"] = [box((5, 0, 5), (11, 16, 11), "pipe"), box((4, 0, 4), (12, 2, 12), "steel"),
                 box((4, 14, 4), (12, 16, 12), "steel"), box((4, 7, 4), (12, 9, 12), "copper")]

PART = {"lab_table": "wood", "lab_table_tools": "wood", "test_tube_rack": "wood", "lab_flask": "liquid_green",
        "chemical_barrel": "barrel", "specimen_jar": "specimen", "lab_monitor": "dark", "tesla_coil": "copper",
        "lab_lamp": "lamp", "tool_rack": "board", "lab_shelf": "wood", "lab_microscope": "steel", "lab_pipe": "pipe"}

def bars(x0, z0, x1, z1, y0, y1, n, t):
    out = []
    for i in range(n):
        x = x0 + (x1 - x0) * i / (n - 1)
        out.append(box((x - 0.5, y0, z0 - 0.5), (x + 0.5, y1, z0 + 0.5), t))
        out.append(box((x - 0.5, y0, z1 - 0.5), (x + 0.5, y1, z1 + 0.5), t))
    return out


M["mutation_tank"] = [box((0, 0, 0), (16, 3, 16), "dark"), box((0, 13, 0), (16, 16, 16), "dark"),
                      box((1, 3, 1), (15, 13, 15), "tank"),
                      box((0, 3, 0), (2, 13, 2), "steel"), box((14, 3, 0), (16, 13, 2), "steel"),
                      box((0, 3, 14), (2, 13, 16), "steel"), box((14, 3, 14), (16, 13, 16), "steel")]
M["lab_cage"] = [box((1, 0, 1), (15, 2, 15), "dark"), box((1, 14, 1), (15, 16, 15), "dark")] + \
    bars(2, 2, 14, 14, 2, 14, 5, "steel") + [box((1.5, 2, 3.5), (2.5, 14, 4.5), "steel"), box((13.5, 2, 3.5), (14.5, 14, 4.5), "steel")]
M["lab_chair"] = [box((3, 7, 3), (13, 9, 13), "leather"), box((3, 9, 11), (13, 16, 13), "leather"),
                  box((3, 0, 3), (5, 7, 5), "steel"), box((11, 0, 3), (13, 7, 5), "steel"),
                  box((3, 0, 11), (5, 7, 13), "steel"), box((11, 0, 11), (13, 7, 13), "steel")]
M["lab_stool"] = [box((3, 10, 3), (13, 12, 13), "leather"), box((7, 2, 7), (9, 10, 9), "steel"), box((4, 0, 4), (12, 2, 12), "dark")]
M["blueprint_board"] = [box((0, 0, 15), (16, 16, 16), "dark", north="blueprint"), box((0, 14, 14), (16, 16, 15), "wood"),
                        box((0, 0, 14), (16, 2, 15), "wood")]
M["hazard_sign"] = [box((3, 3, 15), (13, 13, 16), "dark", north="hazard"), box((5, 5, 14.5), (11, 11, 15), "dark")]
M["gauge_panel"] = [box((1, 1, 14), (15, 15, 16), "dark", north="gauges"), box((3, 2, 13), (5, 4, 14), "copper"), box((11, 2, 13), (13, 4, 14), "copper")]
M["lab_cabinet"] = [box((0, 0, 1), (16, 16, 16), "steel", north="cabinet"), box((0, 0, 0), (16, 1, 1), "dark")]
M["lab_sink"] = [box((0, 0, 2), (16, 9, 16), "steel", north="cabinet"), box((1, 9, 3), (15, 10, 15), "dark"),
                 box((3, 10, 5), (13, 10.6, 13), "liquid_blue"), box((7, 10, 13), (9, 14, 15), "steel"), box((7, 13, 10), (9, 14, 13), "steel")]
M["cable_spool"] = [box((2, 0, 2), (14, 2, 14), "wood"), box((2, 10, 2), (14, 12, 14), "wood"), box((4, 2, 4), (12, 10, 12), "copper")]
M["lab_crate"] = [box((1, 0, 1), (15, 14, 15), "crate"), box((0.5, 5, 0.5), (15.5, 8, 15.5), "hazard")]
M["skull_specimen"] = [box((4, 0, 4), (12, 3, 12), "dark"), box((7, 3, 7), (9, 8, 9), "steel"), box((5, 8, 5), (11, 14, 11), "bone")]
M["mutator"] = [box((0, 0, 0), (16, 3, 16), "dark"), box((1, 3, 1), (15, 4, 15), "steel"), box((3, 4, 3), (13, 13, 13), "liquid_purple"),
                box((2, 13, 2), (14, 16, 14), "steel"), box((0, 3, 6), (3, 13, 10), "copper"), box((13, 3, 6), (16, 13, 10), "copper"),
                box((7, 16, 7), (9, 16, 9), "glow") if False else box((6, 13, 1), (10, 15, 2), "glow")]
M["cloner"] = [box((0, 0, 0), (16, 2, 16), "dark"), box((1, 2, 1), (15, 14, 15), "tank"), box((0, 14, 0), (16, 16, 16), "dark"),
               box((0, 2, 0), (2, 14, 2), "steel"), box((14, 2, 0), (16, 14, 2), "steel"),
               box((0, 2, 14), (2, 14, 16), "steel"), box((14, 2, 14), (16, 14, 16), "steel"), box((6, 15, -0.5), (10, 16, 0), "glow")]
M["dna_analyzer"] = [box((2, 0, 3), (14, 2, 13), "dark"), box((3, 2, 6), (13, 9, 13), "steel"),
                     box((3, 9, 8), (13, 15, 12), "dark", north="screen"), box((11, 2, 3), (13, 5, 5), "liquid_green")]
PART.update({"mutation_tank": "tank", "lab_cage": "steel", "lab_chair": "leather", "lab_stool": "leather",
             "blueprint_board": "blueprint", "hazard_sign": "hazard", "gauge_panel": "gauges", "lab_cabinet": "cabinet",
             "lab_sink": "steel", "cable_spool": "copper", "lab_crate": "crate", "skull_specimen": "bone",
             "mutator": "steel", "cloner": "tank", "dna_analyzer": "steel"})

for n, els in M.items():
    if n not in ("lab_table",) or True:
        model(n, els, used(els), PART[n])


# ------------------------------------------------------------ tamaño real (multibloque)
import json as _json, copy as _copy
BIG = {  # nombre: (ancho X, alto Y, fondo Z) en bloques; el frente mira al norte
    "lab_table": (2, 1, 1), "lab_table_tools": (2, 1, 1), "chemical_barrel": (1, 2, 1), "specimen_jar": (1, 2, 1),
    "tesla_coil": (1, 3, 1), "lab_lamp": (2, 1, 1), "tool_rack": (2, 2, 1), "lab_shelf": (2, 2, 1),
    "mutation_tank": (3, 4, 3), "lab_cage": (2, 2, 2), "blueprint_board": (3, 2, 1), "gauge_panel": (2, 2, 1),
    "lab_cabinet": (2, 2, 1), "lab_sink": (2, 1, 1), "cable_spool": (2, 2, 2), "lab_crate": (2, 2, 2),
    "skull_specimen": (2, 2, 2), "lab_microscope": (1, 1, 1), "mutator": (3, 3, 3), "cloner": (3, 4, 3), "dna_analyzer": (3, 2, 2),
}


def _ax(f, t, n):
    S = 16 * n
    ex = S - 16
    if n == 1: return f, t
    k = S / 16
    if f <= 3 and t >= 13: return f, t + ex
    if t - f >= 7: return f * k, t * k
    c = (f + t) / 2
    if c <= 5: return f, t
    if c >= 11: return f + ex, t + ex
    return f + ex / 2, t + ex / 2


def autoscale(els, size):
    out = _copy.deepcopy(els)
    for e in out:
        for a in range(3):
            e["from"][a], e["to"][a] = _ax(e["from"][a], e["to"][a], size[a])
    return out


def cage_elements(W, H, D):
    SX, SY, SZ = 16 * W, 16 * H, 16 * D
    els = [box((1, 0, 1), (SX - 1, 2, SZ - 1), "dark"), box((1, SY - 2, 1), (SX - 1, SY, SZ - 1), "dark")]
    nx, nz = 4 * W + 1, 4 * D + 1
    for i in range(nx):
        x = 2 + (SX - 4) * i / (nx - 1)
        els.append(box((x - 0.5, 2, 1.5), (x + 0.5, SY - 2, 2.5), "steel"))
        els.append(box((x - 0.5, 2, SZ - 2.5), (x + 0.5, SY - 2, SZ - 1.5), "steel"))
    for i in range(1, nz - 1):
        z = 2 + (SZ - 4) * i / (nz - 1)
        els.append(box((1.5, 2, z - 0.5), (2.5, SY - 2, z + 0.5), "steel"))
        els.append(box((SX - 2.5, 2, z - 0.5), (SX - 1.5, SY - 2, z + 0.5), "steel"))
    els.append(box((1, SY * 0.5 - 1, 1), (SX - 1, SY * 0.5, SZ - 1), "steel") if False else box((1, SY - 4, 1), (SX - 1, SY - 2, 2), "steel"))
    return els


def clip_cells(els, size, name):
    """Devuelve {celda: [elementos recortados]} y {celda: [cajas]} (coordenadas locales 0..16)."""
    W, H, D = size
    models, shapes = {}, {}
    for j in range(H):
        for k in range(D):
            for i in range(W):
                c = i + W * (k + D * j)
                lo = (i * 16, j * 16, k * 16)
                outs, boxes = [], []
                for e in els:
                    f, t = e["from"], e["to"]
                    nf = [max(f[a], lo[a]) - lo[a] for a in range(3)]
                    nt = [min(t[a], lo[a] + 16) - lo[a] for a in range(3)]
                    if any(nt[a] - nf[a] <= 1e-6 for a in range(3)): continue
                    faces = {}
                    for side, (ax, hi) in DIRS.items():
                        if side not in e["faces"]: continue
                        cut = (t[ax] > lo[ax] + 16 + 1e-6) if hi else (f[ax] < lo[ax] - 1e-6)
                        if not cut: faces[side] = e["faces"][side]
                    if not faces: continue
                    outs.append({"from": nf, "to": nt, "faces": faces})
                    boxes.append([round(v, 3) for v in nf + nt])
                models[c], shapes[c] = outs, boxes
    return models, shapes


SHAPES = {}
for n, size in BIG.items():
    els = cage_elements(*size) if n == "lab_cage" else autoscale(M[n], size)
    fix_zfight(els)
    BW, BH, BD = size
    texs = {t: f"{MOD}:block/decor/{t}" for t in used(els)}
    texs["particle"] = f"{MOD}:block/decor/{PART[n]}"
    cm, cs = clip_cells(els, size, n)
    for c, outs in cm.items():
        wj(os.path.join(A, "models", "block", "decor", f"{n}_{c}.json"), {"textures": texs, "elements": outs})
    SHAPES[n] = {"size": list(size), "cells": {str(c): v for c, v in cs.items()}}
    bp = os.path.join(A, "models", "block", "decor", n + ".json")
    if os.path.exists(bp): os.remove(bp)
    sc = 16.0 / max(16 * BW, 16 * BH, 16 * BD)
    small = []
    for e in els:
        small.append({"from": [v * sc for v in e["from"]], "to": [v * sc for v in e["to"]], "faces": e["faces"]})
    wj(os.path.join(A, "models", "item", n + ".json"),
       {"textures": texs, "elements": small, "display": {
           "gui": {"rotation": [30, 225, 0], "scale": [0.85, 0.85, 0.85]},
           "ground": {"scale": [0.5, 0.5, 0.5]}, "fixed": {"scale": [0.8, 0.8, 0.8]},
           "thirdperson_righthand": {"scale": [0.5, 0.5, 0.5]}, "firstperson_righthand": {"scale": [0.5, 0.5, 0.5]}}})
    ROT_ = {"north": 0, "east": 90, "south": 180, "west": 270}
    wj(os.path.join(A, "blockstates", n + ".json"),
       {"variants": {f"facing={f}": {"model": f"{MOD}:block/decor/{n}_0", "y": r} for f, r in ROT_.items()}})
    wj(os.path.join(A, "blockstates", n + "_part.json"),
       {"variants": {f"cell={c},facing={f}": {"model": f"{MOD}:block/decor/" + (f"{n}_{c}" if c < BW * BH * BD else "empty"), "y": r}
                     for c in range(36) for f, r in ROT_.items()}})
wj(os.path.join(A, "big_shapes.json"), SHAPES)
wj(os.path.join(A, "models", "block", "decor", "empty.json"), {"textures": {"particle": f"{MOD}:block/decor/steel"}, "elements": []})

# ------------------------------------------------------------ blockstates
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
for n in M:
    if n == "lab_pipe":
        st = {"variants": {
            "axis=y": {"model": f"{MOD}:block/decor/{n}"},
            "axis=x": {"model": f"{MOD}:block/decor/{n}", "x": 90, "y": 90},
            "axis=z": {"model": f"{MOD}:block/decor/{n}", "x": 90}}}
    elif n in BIG:
        st = None
    else:
        st = {"variants": {f"facing={f}": {"model": f"{MOD}:block/decor/{n}", "y": r} for f, r in ROT.items()}}
    if st is not None:
        wj(os.path.join(A, "blockstates", n + ".json"), st)
    wj(os.path.join(D, MOD, "loot_tables", "blocks", n + ".json"),
       {"type": "minecraft:block", "pools": [{"rolls": 1.0, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{n}"}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

wj(os.path.join(D, "minecraft", "tags", "blocks", "mineable", "pickaxe_decor.json") if False else
   os.path.join(D, "minecraft", "tags", "blocks", "mineable", "axe.json"),
   {"replace": False, "values": [f"{MOD}:{n}" for n in list(M) + ["lab_tile", "lab_tile_dark", "lab_grate"]]})


# ------------------------------------------------------------ bloques cubo completos
CUBES = {"lab_tile": "tile", "lab_tile_dark": "tile_dark", "lab_grate": "grate"}
for n, t in CUBES.items():
    cm = {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/decor/{t}"}}
    if n == "lab_grate": cm["render_type"] = "minecraft:cutout"
    wj(os.path.join(A, "models", "block", "decor", n + ".json"), cm)
    wj(os.path.join(A, "models", "item", n + ".json"), {"parent": f"{MOD}:block/decor/{n}"})
    wj(os.path.join(A, "blockstates", n + ".json"), {"variants": {"": {"model": f"{MOD}:block/decor/{n}"}}})
    wj(os.path.join(D, MOD, "loot_tables", "blocks", n + ".json"),
       {"type": "minecraft:block", "pools": [{"rolls": 1.0, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{n}"}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


NAMES = {
    "lab_table": ("Mesa de Trabajo", "Lab Work Table"),
    "lab_table_tools": ("Mesa con Herramientas", "Table with Tools"),
    "test_tube_rack": ("Gradilla de Tubos de Ensayo", "Test Tube Rack"),
    "lab_flask": ("Matraz Burbujeante", "Bubbling Flask"),
    "chemical_barrel": ("Barril Químico", "Chemical Barrel"),
    "specimen_jar": ("Frasco de Espécimen", "Specimen Jar"),
    "lab_monitor": ("Monitor de Laboratorio", "Lab Monitor"),
    "tesla_coil": ("Bobina Tesla", "Tesla Coil"),
    "lab_lamp": ("Lámpara de Neón", "Neon Lamp"),
    "tool_rack": ("Panel de Herramientas", "Tool Rack"),
    "lab_shelf": ("Estantería de Laboratorio", "Lab Shelf"),
    "lab_microscope": ("Microscopio", "Microscope"),
    "lab_pipe": ("Tubería de Laboratorio", "Lab Pipe"),
    "mutation_tank": ("Tanque de Mutación", "Mutation Tank"),
    "lab_cage": ("Jaula de Laboratorio", "Lab Cage"),
    "lab_chair": ("Silla de Laboratorio", "Lab Chair"),
    "lab_stool": ("Taburete de Laboratorio", "Lab Stool"),
    "blueprint_board": ("Pizarra de Planos", "Blueprint Board"),
    "hazard_sign": ("Letrero de Peligro", "Hazard Sign"),
    "gauge_panel": ("Panel de Medidores", "Gauge Panel"),
    "lab_cabinet": ("Armario de Laboratorio", "Lab Cabinet"),
    "lab_sink": ("Lavamanos de Laboratorio", "Lab Sink"),
    "cable_spool": ("Carrete de Cable", "Cable Spool"),
    "lab_crate": ("Caja de Suministros", "Supply Crate"),
    "skull_specimen": ("Cráneo de Espécimen", "Specimen Skull"),
    "mutator": ("Mutador", "Mutator"),
    "cloner": ("Clonadora", "Cloner"),
    "dna_analyzer": ("Analizador de ADN", "DNA Analyzer"),
    "lab_tile": ("Azulejo de Laboratorio", "Lab Tile"),
    "lab_tile_dark": ("Azulejo Oscuro de Laboratorio", "Dark Lab Tile"),
    "lab_grate": ("Rejilla Metálica", "Metal Grate"),
    "output_capsule": ("Cápsula de Salida", "Output Capsule"),
}
for lang, idx in (("es_es", 0), ("es_cl", 0), ("es_mx", 0), ("es_ar", 0), ("en_us", 1)):
    p = os.path.join(A, "lang", lang + ".json")
    d = json.load(open(p, encoding="utf-8"))
    for n, v in NAMES.items():
        d[f"block.{MOD}.{n}"] = v[idx]
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
print("decor ok", len(M))


def zfight_report():
    """Avisa de caras de la misma dirección en el mismo plano que se solapan (parpadeo / z-fighting)."""
    dirs = {"up": (1, 1), "down": (1, 0), "north": (2, 0), "south": (2, 1), "east": (0, 1), "west": (0, 0)}
    bad = 0
    for n, els in M.items():
        for i in range(len(els)):
            for j in range(i + 1, len(els)):
                a, b = els[i], els[j]
                for d, (ax, hi) in dirs.items():
                    pa = a["to" if hi else "from"][ax]; pb = b["to" if hi else "from"][ax]
                    if abs(pa - pb) > 1e-6: continue
                    o = [k for k in range(3) if k != ax]
                    ov = all(min(a["to"][k], b["to"][k]) - max(a["from"][k], b["from"][k]) > 1e-6 for k in o)
                    if ov:
                        print("Z-FIGHT", n, i, j, d); bad += 1
    print("zfight", bad)


zfight_report()


# ------------------------------------------------------------ planos (blueprints) para paredes y mesas
from PIL import Image as _Img, ImageDraw as _Draw
PLANS = {"mutator": "spider_eye", "cloner": "egg", "dna_analyzer": "glowstone_dust", "lab_microscope": "spyglass",
         "mutation_tank": "slime_ball", "lab_cage": "iron_bars", "tesla_coil": "copper_ingot",
         "containment_chamber": "glass", "fusion_core": "ender_pearl", "control_panel": "lever",
         "output_capsule": "piston"}
PLAN_ES = {"mutator": "Mutador", "cloner": "Clonadora", "dna_analyzer": "Analizador de ADN", "lab_microscope": "Microscopio",
           "mutation_tank": "Tanque de Mutación", "lab_cage": "Jaula", "tesla_coil": "Bobina Tesla",
           "containment_chamber": "Cámara de Contención", "fusion_core": "Núcleo de Fusión",
           "control_panel": "Panel de Control", "output_capsule": "Cápsula de Salida"}
PLAN_EN = {"mutator": "Mutator", "cloner": "Cloner", "dna_analyzer": "DNA Analyzer", "lab_microscope": "Microscope",
           "mutation_tank": "Mutation Tank", "lab_cage": "Cage", "tesla_coil": "Tesla Coil",
           "containment_chamber": "Containment Chamber", "fusion_core": "Fusion Core",
           "control_panel": "Control Panel", "output_capsule": "Output Capsule"}


def plan_boxes(n):
    """Cajas (x1,y1,x2,y2) de la vista frontal, en px del modelo completo."""
    if n in BIG:
        els = cage_elements(*BIG[n]) if n == "lab_cage" else autoscale(M[n], BIG[n])
        return [(e["from"][0], e["from"][1], e["to"][0], e["to"][1]) for e in els]
    if n == "containment_chamber":
        return [(0, 0, 80, 16), (0, 96, 80, 112), (0, 16, 8, 96), (72, 16, 80, 96), (8, 16, 72, 96), (30, 50, 50, 56)]
    if n == "output_capsule":
        return [(0, 0, 80, 16), (0, 96, 80, 112), (0, 16, 8, 96), (72, 16, 80, 96), (28, 16, 52, 80), (8, 16, 28, 96), (52, 16, 72, 96)]
    if n == "fusion_core":
        return [(0, 0, 80, 16), (0, 96, 80, 112), (30, 16, 50, 96), (0, 16, 8, 96), (72, 16, 80, 96), (20, 40, 60, 56)]
    return [(0, 0, 32, 4), (0, 4, 32, 14), (2, 5, 8, 9), (10, 5, 16, 9), (18, 5, 24, 9), (4, 10, 6, 13), (26, 10, 28, 13)]


for pn in PLANS:
    im = _Img.new("RGBA", (32, 32), (22, 70, 130, 255))
    d = _Draw.Draw(im)
    for k in range(0, 32, 4):
        d.line((k, 0, k, 31), fill=(34, 92, 160, 255)); d.line((0, k, 31, k), fill=(34, 92, 160, 255))
    d.rectangle((0, 0, 31, 31), outline=(235, 245, 255, 255))
    d.rectangle((1, 1, 30, 5), fill=(235, 245, 255, 255))
    for k in range(3, 28, 4): d.line((k, 3, k + 1, 3), fill=(22, 70, 130, 255))
    bs = plan_boxes(pn)
    minx = min(b[0] for b in bs); maxx = max(b[2] for b in bs); miny = min(b[1] for b in bs); maxy = max(b[3] for b in bs)
    sc = min(24.0 / max(maxx - minx, 1), 21.0 / max(maxy - miny, 1))
    ox = 16 - (maxx - minx) * sc / 2
    for (x1, y1, x2, y2) in bs:
        X1 = ox + (x1 - minx) * sc; X2 = ox + (x2 - minx) * sc
        Y1 = 29 - (y2 - miny) * sc; Y2 = 29 - (y1 - miny) * sc
        d.rectangle((int(X1), int(Y1), max(int(X1), int(X2) - 1), max(int(Y1), int(Y2) - 1)), outline=(235, 245, 255, 255))
    os.makedirs(os.path.join(A, "textures", "block", "blueprint"), exist_ok=True)
    im.save(os.path.join(A, "textures", "block", "blueprint", pn + ".png"))
    # modelos
    tx = {"plan": f"{MOD}:block/blueprint/{pn}", "particle": f"{MOD}:block/blueprint/{pn}"}
    wj(os.path.join(A, "models", "block", f"blueprint_wall_{pn}.json"), {"textures": tx, "elements": [
        {"from": [0, 0, 15.5], "to": [16, 16, 16], "faces": {"north": {"texture": "#plan"}, "south": {"texture": "#plan"},
         "east": {"texture": "#plan"}, "west": {"texture": "#plan"}, "up": {"texture": "#plan"}, "down": {"texture": "#plan"}}}]})
    wj(os.path.join(A, "models", "block", f"blueprint_floor_{pn}.json"), {"textures": tx, "elements": [
        {"from": [1, 0, 1], "to": [15, 0.6, 15], "faces": {"up": {"texture": "#plan"}, "down": {"texture": "#plan"},
         "north": {"texture": "#plan"}, "south": {"texture": "#plan"}, "east": {"texture": "#plan"}, "west": {"texture": "#plan"}}}]})
    wj(os.path.join(A, "models", "item", f"blueprint_{pn}.json"),
       {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:block/blueprint/{pn}"}})
ROTB = {"north": 0, "east": 90, "south": 180, "west": 270}
vs = {}
for pn in PLANS:
    for f, r in ROTB.items():
        vs[f"facing={f},floor=false,plan={pn}"] = {"model": f"{MOD}:block/blueprint_wall_{pn}", "y": r}
        vs[f"facing={f},floor=true,plan={pn}"] = {"model": f"{MOD}:block/blueprint_floor_{pn}", "y": r}
wj(os.path.join(A, "blockstates", "blueprint.json"), {"variants": vs})
wj(os.path.join(D, MOD, "loot_tables", "blocks", "blueprint.json"), {"type": "minecraft:block", "pools": []})
for pn, ing in PLANS.items():
    wj(os.path.join(D, MOD, "recipes", f"blueprint_{pn}.json"),
       {"type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"item": "minecraft:paper"}, {"item": "minecraft:blue_dye"}, {"item": "minecraft:" + ing}],
        "result": {"item": f"{MOD}:blueprint_{pn}", "count": 1}})
for lang in ("es_es", "es_cl", "es_mx", "es_ar", "en_us"):
    f = os.path.join(A, "lang", lang + ".json")
    dd = _json.load(open(f, encoding="utf-8"))
    dd["block.madlab.blueprint"] = "Plano" if lang != "en_us" else "Blueprint"
    for pn in PLANS:
        dd[f"item.madlab.blueprint_{pn}"] = (f"Plano: {PLAN_ES[pn]}" if lang != "en_us" else f"Blueprint: {PLAN_EN[pn]}")
    _json.dump(dd, open(f, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
print("planos", len(PLANS))
