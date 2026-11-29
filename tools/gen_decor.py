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


TEXTURES = {
    "wood": t_wood, "steel": t_steel, "dark": t_dark, "copper": t_copper,
    "liquid_green": liquid((70, 220, 90), (200, 255, 200)),
    "liquid_blue": liquid((60, 120, 240), (190, 220, 255)),
    "liquid_red": liquid((220, 50, 60), (255, 190, 190)),
    "liquid_purple": liquid((160, 70, 220), (230, 190, 255)),
    "liquid_yellow": liquid((235, 210, 50), (255, 250, 190)),
    "hazard": t_hazard, "barrel": t_barrel, "screen": t_screen, "board": t_board,
    "lamp": t_lamp, "pipe": t_pipe, "specimen": t_specimen, "glow": t_glow,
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


def model(name, elements, textures_used, particle):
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
for n, els in M.items():
    model(n, els, used(els), PART[n])

# ------------------------------------------------------------ blockstates
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
for n in M:
    if n == "lab_pipe":
        st = {"variants": {
            "axis=y": {"model": f"{MOD}:block/decor/{n}"},
            "axis=x": {"model": f"{MOD}:block/decor/{n}", "x": 90, "y": 90},
            "axis=z": {"model": f"{MOD}:block/decor/{n}", "x": 90}}}
    else:
        st = {"variants": {f"facing={f}": {"model": f"{MOD}:block/decor/{n}", "y": r} for f, r in ROT.items()}}
    wj(os.path.join(A, "blockstates", n + ".json"), st)
    wj(os.path.join(D, MOD, "loot_tables", "blocks", n + ".json"),
       {"type": "minecraft:block", "pools": [{"rolls": 1.0, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{n}"}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

wj(os.path.join(D, "minecraft", "tags", "blocks", "mineable", "pickaxe_decor.json") if False else
   os.path.join(D, "minecraft", "tags", "blocks", "mineable", "axe.json"),
   {"replace": False, "values": [f"{MOD}:{n}" for n in M]})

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
}
for lang, idx in (("es_es", 0), ("es_cl", 0), ("es_mx", 0), ("es_ar", 0), ("en_us", 1)):
    p = os.path.join(A, "lang", lang + ".json")
    d = json.load(open(p, encoding="utf-8"))
    for n, v in NAMES.items():
        d[f"block.{MOD}.{n}"] = v[idx]
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
print("decor ok", len(M))
