#!/usr/bin/env python3
"""
Genera TODOS los assets del mod (texturas PNG, modelos y blockstates JSON).
Uso:  python3 tools/gen_assets.py     (desde la raíz del proyecto)

Para cambiar el diseño de una máquina: edita los modelos aquí abajo (o
sustituye los PNG en src/main/resources/assets/madlab/textures/ por los tuyos;
los PNG que ya existan NO se pisan si pasas --keep-textures).
"""
import json
import os
import random
import sys

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "madlab")
KEEP_TEXTURES = "--keep-textures" in sys.argv
MOD = "madlab"


def path(*parts):
    p = os.path.join(ASSETS, *parts)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def write_json(rel, data):
    with open(path(*rel.split("/")), "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)


# ----------------------------------------------------------------------------
# TEXTURAS
# ----------------------------------------------------------------------------
def clamp(v):
    return max(0, min(255, int(v)))


def noisy(base, amount, rnd):
    d = rnd.randint(-amount, amount)
    return (clamp(base[0] + d), clamp(base[1] + d), clamp(base[2] + d), 255)


def new_img(fill=(0, 0, 0, 0)):
    return Image.new("RGBA", (16, 16), fill)


def save_tex(rel, img):
    p = path("textures", *rel.split("/"))
    if KEEP_TEXTURES and os.path.exists(p):
        return
    img.save(p)


def border(img, color, thickness=1):
    for i in range(16):
        for t in range(thickness):
            for (x, y) in ((i, t), (i, 15 - t), (t, i), (15 - t, i)):
                img.putpixel((x, y), color)


def tex_metal(seed, base=(92, 98, 110), edge=(58, 63, 74), rivet=(165, 170, 182)):
    rnd = random.Random(seed)
    img = new_img()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noisy(base, 7, rnd))
    border(img, edge + (255,))
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        img.putpixel((x, y), rivet + (255,))
    return img


def tex_metal_dark():
    rnd = random.Random(11)
    img = new_img()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noisy((52, 55, 63), 5, rnd))
    for y in (4, 7, 10, 13):
        for x in range(3, 13):
            img.putpixel((x, y), (22, 24, 28, 255))
            img.putpixel((x, y + 1), (70, 74, 84, 255)) if y + 1 < 16 else None
    border(img, (30, 32, 38, 255))
    return img


def tex_glow(active, powered=False):
    rnd = random.Random(5 if active else 6)
    img = new_img()
    for y in range(16):
        for x in range(16):
            cx, cy = x - 7.5, y - 7.5
            d = (cx * cx + cy * cy) ** 0.5
            if active:
                v = max(0.0, 1.0 - d / 11.0)
                base = (int(60 + 190 * v), int(200 + 55 * v), 255)
            elif powered:
                v = max(0.0, 1.0 - d / 12.0)
                base = (int(50 + 70 * v), int(120 + 100 * v), int(160 + 90 * v))
            else:
                v = max(0.0, 1.0 - d / 12.0)
                base = (int(25 + 35 * v), int(55 + 55 * v), int(85 + 60 * v))
            n = rnd.randint(-12, 12)
            img.putpixel((x, y), (clamp(base[0] + n), clamp(base[1] + n), clamp(base[2] + n), 255))
    return img


def tex_glass(active, powered=False):
    img = new_img()
    if active:
        fill, edge = (70, 255, 140, 85), (170, 255, 200, 190)
    elif powered:
        fill, edge = (120, 215, 255, 90), (190, 240, 255, 200)
    else:
        fill, edge = (170, 220, 255, 55), (205, 235, 255, 140)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), fill)
    border(img, edge)
    for i in range(3, 9):  # reflejo diagonal
        img.putpixel((i, i + 2 if i + 2 < 16 else 15), (255, 255, 255, 130))
    return img


def tex_chamber_top(active, powered=False):
    img = tex_metal(21)
    if active:
        lamp = (90, 255, 150, 255)
    elif powered:
        lamp = (255, 200, 60, 255)
    else:
        lamp = (60, 90, 70, 255)
    for y in range(6, 10):
        for x in range(6, 10):
            img.putpixel((x, y), lamp)
    return img


def tex_cable():
    rnd = random.Random(31)
    img = new_img()
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 < 2:
                c = (205, 115, 52)
            else:
                c = (150, 78, 36)
            img.putpixel((x, y), noisy(c, 6, rnd))
    return img


def tex_cable_core():
    img = tex_metal(33, base=(60, 62, 70), edge=(30, 32, 38), rivet=(120, 125, 135))
    for y in range(5, 11):
        for x in range(5, 11):
            img.putpixel((x, y), (205, 115, 52, 255))
    return img


def tex_panel_top():
    rnd = random.Random(41)
    img = new_img()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noisy((44, 47, 56), 4, rnd))
    # franjas de color bajo cada botón (z = 0..1) y etiquetas de palancas
    for x in range(11, 15):
        img.putpixel((x, 0), (60, 220, 90, 255))
    for x in range(6, 10):
        img.putpixel((x, 0), (240, 200, 40, 255))
    for x in range(2, 6):
        img.putpixel((x, 0), (230, 50, 50, 255))
    for x in range(10, 14):  # etiqueta energía
        img.putpixel((x, 5), (200, 200, 210, 255))
    for x in range(2, 6):    # etiqueta modo
        img.putpixel((x, 5), (200, 120, 255, 255))
    for x in (7, 8):
        img.putpixel((x, 5), (90, 95, 110, 255))
    border(img, (28, 30, 36, 255))
    return img


def tex_panel_front():
    img = tex_metal(43, base=(78, 83, 94))
    for y in (3, 6, 9, 12):
        for x in range(3, 13):
            img.putpixel((x, y), (28, 30, 36, 255))
    return img


def tex_panel_screen():
    rnd = random.Random(47)
    img = new_img((36, 38, 46, 255))
    border(img, (24, 26, 32, 255), 2)
    for y in range(2, 14):
        for x in range(2, 14):
            v = 70 if y % 2 == 0 else 95
            img.putpixel((x, y), (20, clamp(v + rnd.randint(0, 20)), 40, 255))
    # gráfico de barras estilo osciloscopio
    heights = [3, 6, 4, 8, 5, 9, 7, 4, 6, 3, 5, 7]
    for i, h in enumerate(heights):
        for y in range(13 - h, 13):
            img.putpixel((2 + i, y), (90, 255, 140, 255))
    return img


def tex_button(base):
    img = new_img()
    hi = tuple(clamp(c + 55) for c in base)
    lo = tuple(clamp(c - 60) for c in base)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), base + (255,))
    border(img, lo + (255,))
    for i in range(2, 9):
        img.putpixel((i, 2), hi + (255,))
        img.putpixel((2, i), hi + (255,))
    return img


def tex_lever_base():
    img = tex_metal(51, base=(38, 40, 46), edge=(20, 21, 25))
    for y in range(6, 10):
        for x in range(3, 13):
            img.putpixel((x, y), (8, 8, 10, 255))
    return img


def tex_lever_stick():
    rnd = random.Random(53)
    img = new_img()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noisy((175, 180, 190), 10, rnd))
    return img


def tex_lamp(on, color=(90, 255, 130)):
    img = new_img()
    base = color if on else (70, 40, 40)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), base + (255,))
    border(img, tuple(clamp(c - 50) for c in base) + (255,))
    if on:
        for y in range(5, 11):
            for x in range(5, 11):
                img.putpixel((x, y), (230, 255, 235, 255))
    return img


def tex_capsule():
    img = new_img()
    glass = (200, 235, 255, 200)
    metal = (110, 116, 130, 255)
    liquid = (80, 255, 140, 255)
    liquid_hi = (170, 255, 200, 255)
    for y in range(2, 14):
        for x in range(6, 10):
            img.putpixel((x, y), glass)
    for y in range(5, 13):
        for x in range(7, 9):
            img.putpixel((x, y), liquid)
        img.putpixel((7, y), liquid_hi)
    for x in range(5, 11):
        for y in (1, 2, 13, 14):
            img.putpixel((x, y), metal)
    img.putpixel((8, 0), metal)
    return img


def tex_wings():
    """Alas translúcidas con venas (64x32; el cubo de 12x1x8 usa casi toda la hoja)."""
    img = Image.new("RGBA", (64, 32), (235, 245, 255, 170))
    for x in range(64):
        for y in range(32):
            if (x + 2 * y) % 7 == 0 or y % 8 == 0:
                img.putpixel((x, y), (170, 195, 230, 210))
    return img


def make_textures():
    save_tex("entity/hybrid_wings.png", tex_wings())
    save_tex("block/metal.png", tex_metal(1))
    save_tex("block/metal_dark.png", tex_metal_dark())
    save_tex("block/core_glow.png", tex_glow(False))
    save_tex("block/core_glow_active.png", tex_glow(True))
    save_tex("block/chamber_glass.png", tex_glass(False))
    save_tex("block/chamber_glass_active.png", tex_glass(True))
    save_tex("block/chamber_top.png", tex_chamber_top(False))
    save_tex("block/chamber_top_active.png", tex_chamber_top(True))
    save_tex("block/cable.png", tex_cable())
    save_tex("block/cable_core.png", tex_cable_core())
    save_tex("block/panel_top.png", tex_panel_top())
    save_tex("block/panel_front.png", tex_panel_front())
    save_tex("block/panel_screen.png", tex_panel_screen())
    save_tex("block/btn_green.png", tex_button((50, 190, 80)))
    save_tex("block/btn_yellow.png", tex_button((235, 190, 40)))
    save_tex("block/btn_red.png", tex_button((215, 45, 45)))
    save_tex("block/lever_base.png", tex_lever_base())
    save_tex("block/lever_stick.png", tex_lever_stick())
    save_tex("block/lever_knob_red.png", tex_button((215, 45, 45)))
    save_tex("block/lever_knob_blue.png", tex_button((60, 120, 230)))
    save_tex("block/lamp_off.png", tex_lamp(False))
    save_tex("block/lamp_on.png", tex_lamp(True))
    save_tex("block/lamp_power_on.png", tex_lamp(True, (255, 190, 40)))
    save_tex("block/lamp_power_off.png", tex_lamp(False))
    save_tex("block/chamber_glass_powered.png", tex_glass(False, True))
    save_tex("block/chamber_top_powered.png", tex_chamber_top(False, True))
    save_tex("block/core_glow_powered.png", tex_glow(False, True))
    save_tex("item/mob_capsule.png", tex_capsule())


# ----------------------------------------------------------------------------
# MODELOS
# ----------------------------------------------------------------------------
FACES = ("north", "south", "east", "west", "up", "down")


def tex(name):
    return f"{MOD}:block/{name}"


def cube(frm, to, default, faces=None, rotation=None, shade=True):
    """Elemento cúbico. `default` = clave de textura (#clave). `faces` = {cara: clave | (clave, uv)}"""
    faces = faces or {}
    out_faces = {}
    for f in FACES:
        spec = faces.get(f, default)
        if spec is None:
            continue
        if isinstance(spec, tuple):
            key, uv = spec
            out_faces[f] = {"uv": uv, "texture": f"#{key}"}
        else:
            out_faces[f] = {"texture": f"#{spec}"}
    el = {"from": list(frm), "to": list(to), "faces": out_faces}
    if rotation:
        el["rotation"] = rotation
    if not shade:
        el["shade"] = False
    return el


# Claves de textura globales (todos los modelos del mod las comparten)
TEX = {
    "metal": tex("metal"),
    "dark": tex("metal_dark"),
    "glow": tex("core_glow"),
    "glass": tex("chamber_glass"),
    "ctop": tex("chamber_top"),
    "cable": tex("cable"),
    "ccore": tex("cable_core"),
    "ptop": tex("panel_top"),
    "pfront": tex("panel_front"),
    "pscreen": tex("panel_screen"),
    "green": tex("btn_green"),
    "yellow": tex("btn_yellow"),
    "red": tex("btn_red"),
    "lbase": tex("lever_base"),
    "lstick": tex("lever_stick"),
    "kred": tex("lever_knob_red"),
    "kblue": tex("lever_knob_blue"),
    "lampoff": tex("lamp_off"),
    "lampon": tex("lamp_on"),
    "lamppoff": tex("lamp_power_off"),
    "lamppon": tex("lamp_power_on"),
}


def model(elements, extra_tex=None, parent=None, particle="metal", extra=None):
    textures = dict(TEX)
    if extra_tex:
        textures.update(extra_tex)
    textures["particle"] = textures.get(particle, textures["metal"])
    m = {}
    if parent:
        m["parent"] = parent
    m["textures"] = textures
    m["elements"] = elements
    if extra:
        m.update(extra)
    return m


# ---- Núcleo de fusión ------------------------------------------------------
def core_elements():
    els = []
    # base con rejillas
    els.append(cube((0, 0, 0), (16, 3, 16), "dark", {"up": "metal"}))
    # 4 pilares en las esquinas
    for (x, z) in ((0, 0), (13, 0), (0, 13), (13, 13)):
        els.append(cube((x, 3, z), (x + 3, 13, z + 3), "metal"))
    # placa superior
    els.append(cube((0, 13, 0), (16, 14, 16), "dark", {"up": "metal"}))
    # bobina tesla
    els.append(cube((6.5, 14, 6.5), (9.5, 15, 9.5), "metal"))
    els.append(cube((7.25, 15, 7.25), (8.75, 16, 8.75), "glow"))
    # esfera de energía (cubo luminoso) + marco
    els.append(cube((4, 4, 4), (12, 12, 12), "glow", shade=False))
    for (x, z) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        els.append(cube((x, 3, z), (x + 1, 13, z + 1), "ccore"))
    for y in (3, 12):
        els.append(cube((3, y, 3), (13, y + 1, 4), "ccore"))
        els.append(cube((3, y, 12), (13, y + 1, 13), "ccore"))
        els.append(cube((3, y, 3), (4, y + 1, 13), "ccore"))
        els.append(cube((12, y, 3), (13, y + 1, 13), "ccore"))
    # puertos de cable en los 4 lados
    els.append(cube((5, 5, 0), (11, 11, 1.5), "ccore"))
    els.append(cube((5, 5, 14.5), (11, 11, 16), "ccore"))
    els.append(cube((0, 5, 5), (1.5, 11, 11), "ccore"))
    els.append(cube((14.5, 5, 5), (16, 11, 11), "ccore"))
    return els


# ---- Cámara de contención --------------------------------------------------
def chamber_elements():
    els = []
    els.append(cube((0, 0, 0), (16, 2, 16), "dark", {"up": "metal"}))
    els.append(cube((3, 2, 3), (13, 2.5, 13), "dark"))  # plataforma
    els.append(cube((0, 14, 0), (16, 16, 16), "metal", {"up": "ctop", "down": "dark"}))
    for (x, z) in ((0, 0), (14, 0), (0, 14), (14, 14)):
        els.append(cube((x, 2, z), (x + 2, 14, z + 2), "metal"))
    # puertos de cable
    els.append(cube((5, 5, 0), (11, 11, 1.2), "ccore"))
    els.append(cube((5, 5, 14.8), (11, 11, 16), "ccore"))
    els.append(cube((0, 5, 5), (1.2, 11, 11), "ccore"))
    els.append(cube((14.8, 5, 5), (16, 11, 11), "ccore"))
    # cristal (al final = se dibuja encima)
    els.append(cube((0.5, 2, 0.5), (15.5, 14, 15.5), "glass", {"up": None, "down": None}))
    return els


# ---- Cable -----------------------------------------------------------------
def cable_core_elements():
    return [cube((6, 6, 6), (10, 10, 10), "ccore")]


def cable_arm_elements():
    return [
        cube((6, 6, 0), (10, 10, 6), "cable"),
        cube((5.5, 5.5, 0), (10.5, 10.5, 1.5), "ccore"),
        cube((5.75, 5.75, 3.5), (10.25, 10.25, 4.25), "ccore"),
    ]


# ---- Panel de control ------------------------------------------------------
BTN_U = {"start": (12.5, "green"), "stop": (8.0, "yellow"), "emerg": (3.5, "red")}
LEVER_U = {"power": (12.0, "kred"), "mode": (4.0, "kblue")}


def panel_base_elements():
    return [
        # gabinete
        cube((0, 0, 0), (16, 9, 16), "metal", {"up": "ptop", "north": "pfront", "south": "pfront",
                                               "east": "pfront", "west": "pfront", "down": "dark"}),
        # pantalla trasera (monitor). Frente = pantalla
        cube((0, 9, 10), (16, 16, 16), "metal", {"north": ("pscreen", [0, 0, 16, 16]), "down": None}),
    ]


def panel_button(name, pressed):
    u, color = BTN_U[name]
    top = 9.75 if pressed else 10
    return [
        cube((u - 2, 9, 1.5), (u + 2, 9.5, 5.5), "dark"),
        cube((u - 1.5, 9, 2), (u + 1.5, top, 5), color),
    ]


def panel_lever(name, on):
    cx, knob = LEVER_U[name]
    angle = 45 if on else -45
    rot = {"origin": [cx, 10, 8], "axis": "x", "angle": angle}
    return [
        cube((cx - 2, 9, 6), (cx + 2, 10, 10), "lbase"),
        cube((cx - 0.75, 10, 7.25), (cx + 0.75, 15, 8.75), "lstick", rotation=rot),
        cube((cx - 1.25, 15, 6.75), (cx + 1.25, 17.25, 9.25), knob, rotation=rot),
    ]


def panel_lamp(on):
    """Lámpara verde 'en marcha'."""
    key = "lampon" if on else "lampoff"
    return [cube((8.25, 9, 7.5), (9.75, 10.25, 9), key, shade=not on)]


def panel_power_lamp(on):
    """Lámpara ámbar 'energía conectada'."""
    key = "lamppon" if on else "lamppoff"
    return [cube((6.25, 9, 7.5), (7.75, 10.25, 9), key, shade=not on)]


def panel_item_elements():
    els = panel_base_elements()
    for n in ("start", "stop", "emerg"):
        els += panel_button(n, False)
    els += panel_lever("power", False)
    els += panel_lever("mode", False)
    els += panel_lamp(False)
    els += panel_power_lamp(False)
    return els


def make_models():
    # controladores (bloque central de la base de cada estructura 5x5x7)
    write_json("models/block/fusion_core.json",
               model([cube((0, 0, 0), (16, 16, 16), "ccore", {"up": "glow", "down": "dark"})],
                     parent="minecraft:block/block", particle="metal"))
    write_json("models/block/fusion_core_powered.json",
               {"parent": f"{MOD}:block/fusion_core",
                "textures": {"glow": tex("core_glow_powered")}})
    write_json("models/block/fusion_core_running.json",
               {"parent": f"{MOD}:block/fusion_core",
                "textures": {"glow": tex("core_glow_active")}})
    write_json("models/block/containment_chamber.json",
               model([cube((0, 0, 0), (16, 16, 16), "ctop", {"up": "metal", "down": "dark"})],
                     parent="minecraft:block/block", particle="metal"))
    write_json("models/block/containment_chamber_powered.json",
               {"parent": f"{MOD}:block/containment_chamber",
                "textures": {"ctop": tex("chamber_top_powered")}})
    write_json("models/block/containment_chamber_active.json",
               {"parent": f"{MOD}:block/containment_chamber",
                "textures": {"ctop": tex("chamber_top_active")}})
    # maquetas pequeñas que se ven en el inventario
    write_json("models/block/fusion_core_item.json",
               model(core_elements(), parent="minecraft:block/block"))
    write_json("models/block/containment_chamber_item.json",
               model(chamber_elements(), parent="minecraft:block/block", particle="metal",
                     extra={"render_type": "minecraft:translucent"}))
    # piezas de las estructuras grandes
    full = (0, 0, 0), (16, 16, 16)
    write_json("models/block/part_base.json",
               model([cube(*full, "dark", {"up": "metal"})], particle="dark"))
    write_json("models/block/part_pillar.json", model([cube(*full, "metal")]))
    write_json("models/block/part_glass.json",
               model([cube(*full, "glass")], particle="metal", extra={"render_type": "minecraft:translucent"}))
    write_json("models/block/part_glass_active.json",
               {"parent": f"{MOD}:block/part_glass", "render_type": "minecraft:translucent",
                "textures": {"glass": tex("chamber_glass_active")}})
    write_json("models/block/part_glass_powered.json",
               {"parent": f"{MOD}:block/part_glass", "render_type": "minecraft:translucent",
                "textures": {"glass": tex("chamber_glass_powered")}})
    write_json("models/block/part_top_powered.json",
               {"parent": f"{MOD}:block/part_top", "textures": {"ctop": tex("chamber_top_powered")}})
    write_json("models/block/part_glow_powered.json",
               {"parent": f"{MOD}:block/part_glow", "textures": {"glow": tex("core_glow_powered")}})
    write_json("models/block/part_top.json",
               model([cube(*full, "metal", {"up": "ctop", "down": "dark"})]))
    write_json("models/block/part_top_active.json",
               {"parent": f"{MOD}:block/part_top", "textures": {"ctop": tex("chamber_top_active")}})
    write_json("models/block/part_glow.json", model([cube(*full, "glow", shade=False)], particle="glow"))
    write_json("models/block/part_glow_active.json",
               {"parent": f"{MOD}:block/part_glow", "textures": {"glow": tex("core_glow_active")}})
    write_json("models/block/part_port.json", model([cube(*full, "ccore")], particle="ccore"))
    # cable
    write_json("models/block/cable_core.json", model(cable_core_elements(), particle="cable"))
    write_json("models/block/cable_arm.json", model(cable_arm_elements(), particle="cable"))
    write_json("models/block/cable_item.json",
               model(cable_core_elements()
                     + cable_arm_elements()
                     + [dict(e, rotation=e.get("rotation")) for e in []],
                     parent="minecraft:block/block", particle="cable"))
    # panel: piezas
    write_json("models/block/panel_base.json", model(panel_base_elements(), particle="metal"))
    for n in ("start", "stop", "emerg"):
        write_json(f"models/block/panel_btn_{n}_up.json", model(panel_button(n, False)))
        write_json(f"models/block/panel_btn_{n}_down.json", model(panel_button(n, True)))
    for n in ("power", "mode"):
        write_json(f"models/block/panel_lever_{n}_off.json", model(panel_lever(n, False)))
        write_json(f"models/block/panel_lever_{n}_on.json", model(panel_lever(n, True)))
    write_json("models/block/panel_lamp_off.json", model(panel_lamp(False)))
    write_json("models/block/panel_lamp_on.json", model(panel_lamp(True)))
    write_json("models/block/panel_powerlamp_off.json", model(panel_power_lamp(False)))
    write_json("models/block/panel_powerlamp_on.json", model(panel_power_lamp(True)))
    write_json("models/block/control_panel_item.json",
               model(panel_item_elements(), parent="minecraft:block/block"))

    # items
    write_json("models/item/fusion_core.json", {"parent": f"{MOD}:block/fusion_core_item"})
    write_json("models/item/containment_chamber.json", {"parent": f"{MOD}:block/containment_chamber_item"})
    write_json("models/item/control_panel.json", {"parent": f"{MOD}:block/control_panel_item"})
    write_json("models/item/lab_cable.json", {"parent": f"{MOD}:block/cable_item"})
    write_json("models/item/mob_capsule.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/mob_capsule"}})


# ----------------------------------------------------------------------------
# BLOCKSTATES
# ----------------------------------------------------------------------------
def make_blockstates():
    def pick(base, active, powered, extra_active):
        """Modelo según estado: activo > energizado > apagado."""
        if active:
            return f"{base}_{extra_active}"
        return f"{base}_powered" if powered else base

    core_v, chamber_v = {}, {}
    for running in ("false", "true"):
        for powered in ("false", "true"):
            core_v[f"powered={powered},running={running}"] = {"model": f"{MOD}:block/" + pick(
                "fusion_core", running == "true", powered == "true", "running")}
            for filled in ("false", "true"):
                chamber_v[f"active={running},filled={filled},powered={powered}"] = {"model": f"{MOD}:block/" + pick(
                    "containment_chamber", running == "true", powered == "true", "active")}
    write_json("blockstates/fusion_core.json", {"variants": core_v})
    write_json("blockstates/containment_chamber.json", {"variants": chamber_v})

    variants = {}
    for kind in ("base", "pillar", "glass", "top", "glow", "port"):
        for active in ("false", "true"):
            for powered in ("false", "true"):
                if kind in ("glass", "top", "glow"):
                    name = pick(f"part_{kind}", active == "true", powered == "true", "active")
                else:
                    name = f"part_{kind}"
                variants[f"active={active},kind={kind},powered={powered}"] = {"model": f"{MOD}:block/{name}"}
    write_json("blockstates/lab_structure_part.json", {"variants": variants})

    # cable: núcleo + un brazo por cada dirección conectada
    arms = [("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
            ("up", {"x": 270}), ("down", {"x": 90})]
    parts = [{"apply": {"model": f"{MOD}:block/cable_core"}}]
    for d, rot in arms:
        apply = {"model": f"{MOD}:block/cable_arm"}
        apply.update(rot)
        parts.append({"when": {d: "true"}, "apply": apply})
    write_json("blockstates/lab_cable.json", {"multipart": parts})

    # panel: 4 orientaciones × piezas con estado
    yrot = {"north": 0, "east": 90, "south": 180, "west": 270}
    parts = []

    def add(facing, when, model_name):
        cond = {"facing": facing}
        cond.update(when)
        apply = {"model": f"{MOD}:block/{model_name}"}
        if yrot[facing]:
            apply["y"] = yrot[facing]
        parts.append({"when": cond, "apply": apply})

    for f in yrot:
        add(f, {}, "panel_base")
        add(f, {"power": "false"}, "panel_lever_power_off")
        add(f, {"power": "true"}, "panel_lever_power_on")
        add(f, {"hostile": "false"}, "panel_lever_mode_off")
        add(f, {"hostile": "true"}, "panel_lever_mode_on")
        add(f, {"running": "false"}, "panel_lamp_off")
        add(f, {"running": "true"}, "panel_lamp_on")
        add(f, {"power": "false"}, "panel_powerlamp_off")
        add(f, {"power": "true"}, "panel_powerlamp_on")
        for n, prop in (("start", "btn_start"), ("stop", "btn_stop"), ("emerg", "btn_emergency")):
            add(f, {prop: "false"}, f"panel_btn_{n}_up")
            add(f, {prop: "true"}, f"panel_btn_{n}_down")
    write_json("blockstates/control_panel.json", {"multipart": parts})


# ----------------------------------------------------------------------------
# DATA (loot tables y tags)
# ----------------------------------------------------------------------------
def make_data():
    droppers = ["fusion_core", "containment_chamber", "control_panel", "lab_cable"]
    for name in droppers:
        loot = {"type": "minecraft:block", "pools": [{
            "rolls": 1.0,
            "entries": [{"type": "minecraft:item", "name": f"{MOD}:{name}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}]}
        p = os.path.join(ROOT, "src", "main", "resources", "data", MOD, "loot_tables", "blocks", name + ".json")
        os.makedirs(os.path.dirname(p), exist_ok=True)
        json.dump(loot, open(p, "w", encoding="utf-8"), indent=2)
    tag = {"replace": False, "values": [f"{MOD}:{n}" for n in droppers + ["lab_structure_part"]]}
    p = os.path.join(ROOT, "src", "main", "resources", "data", "minecraft", "tags", "blocks", "mineable", "pickaxe.json")
    os.makedirs(os.path.dirname(p), exist_ok=True)
    json.dump(tag, open(p, "w", encoding="utf-8"), indent=2)


# ----------------------------------------------------------------------------
# IDIOMAS
# ----------------------------------------------------------------------------
ES = {
    "itemGroup.madlab": "Laboratorio del Científico Loco",
    "block.madlab.fusion_core": "Núcleo de Fusión",
    "block.madlab.containment_chamber": "Cámara de Contención",
    "block.madlab.control_panel": "Panel de Control del Científico",
    "block.madlab.lab_cable": "Cable de Laboratorio",
    "block.madlab.lab_structure_part": "Estructura del Laboratorio",
    "madlab.hybrid": "%s-%s",
    "madlab.hybrid.winged": "%s-%s",
    "msg.madlab.no_space": "No hay espacio: se necesita un área libre de 5x5 y 7 de alto.",
    "item.madlab.mob_capsule": "Cápsula de Captura",
    "tooltip.madlab.capsule_empty": "Vacía. Clic derecho sobre un mob para capturarlo.",
    "tooltip.madlab.capsule_full": "Contiene: %s",
    "mode.madlab.util": "ÚTIL",
    "mode.madlab.hostile": "HOSTIL",
    "msg.madlab.empty": "Vacía",
    "msg.madlab.captured": "Capturado: %s",
    "msg.madlab.cannot_capture": "Este ser no se puede capturar.",
    "msg.madlab.cannot_release": "No se pudo liberar el mob.",
    "msg.madlab.inserted": "%s introducido en la cámara.",
    "msg.madlab.extracted": "%s extraído a la cápsula.",
    "msg.madlab.chamber_full": "La cámara ya tiene un mob.",
    "msg.madlab.chamber_empty": "La cámara está vacía.",
    "msg.madlab.chamber_busy": "La cámara está en pleno proceso.",
    "msg.madlab.chamber_contains": "Contiene: %s",
    "msg.madlab.no_core": "Sin conexión con un Núcleo de Fusión (revisa el cableado).",
    "msg.madlab.system_off": "Sistema apagado: sube la palanca de energía.",
    "msg.madlab.power_on": "Energía conectada.",
    "msg.madlab.power_off": "Energía desconectada.",
    "msg.madlab.mode_set": "Modo de fusión: %s",
    "msg.madlab.need_two": "Se necesitan 2 cámaras con mob conectadas por cable. Encontradas: %s, con mob: %s.",
    "msg.madlab.started": "¡Fusión iniciada! Modo %s",
    "msg.madlab.already_running": "La fusión ya está en marcha.",
    "msg.madlab.not_running": "No hay ninguna fusión en marcha.",
    "msg.madlab.stopped": "Fusión detenida.",
    "msg.madlab.emergency": "¡PARADA DE EMERGENCIA!",
    "msg.madlab.emergency_idle": "Parada de emergencia (la máquina estaba en reposo).",
    "msg.madlab.power_lost": "Fusión abortada: se cortó la energía.",
    "msg.madlab.chamber_lost": "Fusión abortada: una cámara quedó vacía o se desconectó.",
    "msg.madlab.fusion_done": "¡Fusión completada! Nació: %s",
    "msg.madlab.fusion_pending": "No se pudo completar la fusión (no hay espacio libre alrededor del núcleo). Los mobs siguen en sus cámaras.",
    "msg.madlab.status_idle": "Núcleo en reposo.",
    "msg.madlab.network_info": "Red: %s cámaras (%s con mob), %s paneles.",
    "msg.madlab.status_running": "Fusionando... %s%% (modo %s)",
}

EN = {
    "itemGroup.madlab": "Mad Scientist's Lab",
    "block.madlab.fusion_core": "Fusion Core",
    "block.madlab.containment_chamber": "Containment Chamber",
    "block.madlab.control_panel": "Scientist's Control Panel",
    "block.madlab.lab_cable": "Lab Cable",
    "block.madlab.lab_structure_part": "Lab Structure",
    "madlab.hybrid": "%s-%s",
    "madlab.hybrid.winged": "%s-%s",
    "msg.madlab.no_space": "Not enough room: a free 5x5 area, 7 blocks tall, is required.",
    "item.madlab.mob_capsule": "Capture Capsule",
    "tooltip.madlab.capsule_empty": "Empty. Right-click a mob to capture it.",
    "tooltip.madlab.capsule_full": "Contains: %s",
    "mode.madlab.util": "USEFUL",
    "mode.madlab.hostile": "HOSTILE",
    "msg.madlab.empty": "Empty",
    "msg.madlab.captured": "Captured: %s",
    "msg.madlab.cannot_capture": "This being cannot be captured.",
    "msg.madlab.cannot_release": "Could not release the mob.",
    "msg.madlab.inserted": "%s placed in the chamber.",
    "msg.madlab.extracted": "%s moved to the capsule.",
    "msg.madlab.chamber_full": "The chamber already holds a mob.",
    "msg.madlab.chamber_empty": "The chamber is empty.",
    "msg.madlab.chamber_busy": "The chamber is mid-process.",
    "msg.madlab.chamber_contains": "Contains: %s",
    "msg.madlab.no_core": "No Fusion Core connected (check the wiring).",
    "msg.madlab.system_off": "System off: flip the power lever.",
    "msg.madlab.power_on": "Power on.",
    "msg.madlab.power_off": "Power off.",
    "msg.madlab.mode_set": "Fusion mode: %s",
    "msg.madlab.need_two": "Two wired chambers holding a mob are required. Found: %s, with a mob: %s.",
    "msg.madlab.started": "Fusion started! Mode %s",
    "msg.madlab.already_running": "Fusion already running.",
    "msg.madlab.not_running": "No fusion is running.",
    "msg.madlab.stopped": "Fusion stopped.",
    "msg.madlab.emergency": "EMERGENCY STOP!",
    "msg.madlab.emergency_idle": "Emergency stop (machine was idle).",
    "msg.madlab.power_lost": "Fusion aborted: power cut.",
    "msg.madlab.chamber_lost": "Fusion aborted: a chamber was emptied or disconnected.",
    "msg.madlab.fusion_done": "Fusion complete! Born: %s",
    "msg.madlab.fusion_pending": "Fusion failed (no free space around the core). The mobs remain in their chambers.",
    "msg.madlab.status_idle": "Core idle.",
    "msg.madlab.network_info": "Network: %s chambers (%s with a mob), %s panels.",
    "msg.madlab.status_running": "Fusing... %s%% (mode %s)",
}


def make_lang():
    write_json("lang/es_es.json", ES)
    write_json("lang/es_cl.json", ES)
    write_json("lang/es_mx.json", ES)
    write_json("lang/es_ar.json", ES)
    write_json("lang/en_us.json", EN)


if __name__ == "__main__":
    make_textures()
    make_models()
    make_blockstates()
    make_data()
    make_lang()
    print("Assets generados en", os.path.normpath(ASSETS))
