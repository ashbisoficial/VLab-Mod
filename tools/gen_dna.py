#!/usr/bin/env python3
"""Texturas, modelos y textos de la jeringa y la muestra de ADN."""
import json, os
from PIL import Image
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
A = os.path.join(ROOT, "src", "main", "resources", "assets", "madlab")
def put(img, pts, c):
    for x, y in pts: img.putpixel((x, y), c + (255,))
def save(rel, img):
    p = os.path.join(A, "textures", "item", rel); os.makedirs(os.path.dirname(p), exist_ok=True); img.save(p)

# jeringa (diagonal: aguja abajo-izquierda, émbolo arriba-derecha)
s = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
steel, dark, glass, liq, hi = (190, 196, 206), (70, 74, 84), (210, 235, 245), (90, 230, 120), (255, 255, 255)
put(s, [(1, 14), (2, 13), (3, 12)], steel)                      # aguja
put(s, [(4, 11), (5, 10), (6, 9), (7, 8), (8, 7), (9, 6), (10, 5)], dark)   # cuerpo (marco)
put(s, [(5, 11), (6, 10), (7, 9), (8, 8), (9, 7), (10, 6)], glass)
put(s, [(4, 10), (5, 9), (6, 8), (7, 7), (8, 6), (9, 5)], liq)              # líquido
put(s, [(11, 4), (12, 3)], steel)                                           # émbolo
put(s, [(13, 2), (14, 1), (13, 1), (14, 2)], dark)                          # tope
put(s, [(3, 11), (4, 12), (10, 4), (11, 5)], dark)
put(s, [(6, 10)], hi)
save("dna_syringe.png", s)

# muestra: tubo de ensayo con hélice
t = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
cork, glass2, liq2, hel = (150, 100, 60), (200, 230, 240), (80, 230, 120), (255, 255, 255)
for y in range(2, 14): put(t, [(5, y), (10, y)], glass2)
put(t, [(6, 14), (7, 14), (8, 14), (9, 14), (6, 15), (7, 15), (8, 15), (9, 15)], glass2)
put(t, [(4, 1), (5, 1), (6, 1), (7, 1), (8, 1), (9, 1), (10, 1), (11, 1)], glass2)
put(t, [(5, 0), (6, 0), (7, 0), (8, 0), (9, 0), (10, 0)], cork)
for y in range(6, 14):
    for x in range(6, 10): t.putpixel((x, y), liq2 + (255,))
put(t, [(6, 14), (7, 14), (8, 14), (9, 14)], liq2)
put(t, [(6, 7), (7, 8), (8, 9), (9, 10), (8, 11), (7, 12), (6, 13)], hel)
put(t, [(9, 7), (8, 8), (7, 9), (6, 10), (7, 11), (8, 12), (9, 13)], (255, 120, 200))
save("dna_sample.png", t)

for n in ("dna_syringe", "dna_sample"):
    d = os.path.join(A, "models", "item", n + ".json")
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"madlab:item/{n}"}}, open(d, "w"), indent=1)

ES = {"item.madlab.dna_syringe": "Jeringa de ADN", "item.madlab.dna_sample": "Muestra de ADN",
      "item.madlab.dna_sample.named": "Muestra de ADN: %s",
      "tooltip.madlab.syringe": "Clic derecho sobre un mob para extraer su ADN (no le hace daño).",
      "tooltip.madlab.dna_empty": "Muestra sin datos.", "tooltip.madlab.dna_full": "ADN de: %s. Se mete en una cámara de contención.",
      "msg.madlab.dna_taken": "ADN extraído de: %s", "msg.madlab.dna_cooldown": "Este mob aún se recupera (%s s).",
      "msg.madlab.dna_invalid": "No se puede extraer ADN de este ser."}
EN = {"item.madlab.dna_syringe": "DNA Syringe", "item.madlab.dna_sample": "DNA Sample",
      "item.madlab.dna_sample.named": "DNA Sample: %s",
      "tooltip.madlab.syringe": "Right-click a mob to extract its DNA (no damage).",
      "tooltip.madlab.dna_empty": "Empty sample.", "tooltip.madlab.dna_full": "DNA of: %s. Place it in a containment chamber.",
      "msg.madlab.dna_taken": "DNA extracted from: %s", "msg.madlab.dna_cooldown": "This mob is still recovering (%s s).",
      "msg.madlab.dna_invalid": "Cannot extract DNA from this being."}
for lang, tr in (("es_es", ES), ("es_cl", ES), ("es_mx", ES), ("es_ar", ES), ("en_us", EN)):
    p = os.path.join(A, "lang", lang + ".json"); d = json.load(open(p, encoding="utf-8")); d.update(tr)
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
print("dna ok")

# ---- cubo de leche con miel
b = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
steel2, dark2, milk, honey = (178, 184, 196), (84, 88, 100), (250, 240, 205), (236, 170, 40)
for x in range(3, 13): b.putpixel((x, 3), dark2 + (255,))
for x in range(4, 12): b.putpixel((x, 4), milk + (255,))
for y in range(5, 14):
    inset = 0 if y < 9 else (1 if y < 12 else 2)
    for x in range(3 + inset, 13 - inset):
        edge = x in (3 + inset, 12 - inset)
        b.putpixel((x, y), (dark2 if edge else steel2) + (255,))
for x in range(4, 12): b.putpixel((x, 5), milk + (255,))
for (x, y) in ((5, 5), (6, 5), (6, 6), (9, 5), (10, 5), (10, 6), (10, 7)): b.putpixel((x, y), honey + (255,))
for x in range(5, 11): b.putpixel((x, 13), dark2 + (255,))
save("honey_milk_bucket.png", b)
json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "madlab:item/honey_milk_bucket"}},
          open(os.path.join(A, "models", "item", "honey_milk_bucket.json"), "w"), indent=1)
ES2 = {"item.madlab.honey_milk_bucket": "Cubo de Leche con Miel",
       "tooltip.madlab.honey_milk": "Dulce y reconfortante. Regenera un poco.",
       "msg.madlab.not_yet": "Aún no produce más. Espera un poco."}
EN2 = {"item.madlab.honey_milk_bucket": "Honeyed Milk Bucket",
       "tooltip.madlab.honey_milk": "Sweet and soothing. Regenerates a little.",
       "msg.madlab.not_yet": "It can't produce more yet. Wait a bit."}
for lang, tr in (("es_es", ES2), ("es_cl", ES2), ("es_mx", ES2), ("es_ar", ES2), ("en_us", EN2)):
    p = os.path.join(A, "lang", lang + ".json"); d = json.load(open(p, encoding="utf-8")); d.update(tr)
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)

# ---- galleta de leche con miel y néctar mutante
c = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
base, edge, hon = (214, 160, 86), (150, 100, 48), (236, 170, 40)
for y in range(16):
    for x in range(16):
        if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 36: c.putpixel((x, y), base + (255,))
        if 30 <= (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 36: c.putpixel((x, y), edge + (255,))
for (x, y) in ((5, 5), (6, 5), (6, 6), (9, 4), (10, 4), (10, 5), (10, 6), (7, 9), (8, 9), (8, 10), (5, 10)):
    c.putpixel((x, y), hon + (255,))
for (x, y) in ((8, 7), (4, 8), (11, 9), (7, 12)): c.putpixel((x, y), edge + (255,))
save("honey_cookie.png", c)

n = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
gl, nec, glow, cork2 = (205, 230, 240), (176, 90, 230), (240, 190, 255), (150, 100, 60)
for x in range(6, 10): n.putpixel((x, 1), cork2 + (255,)); n.putpixel((x, 2), cork2 + (255,))
for y in range(3, 5):
    for x in (6, 9): n.putpixel((x, y), gl + (255,))
for y in range(5, 14):
    w = 2 + min(4, y - 5)
    for x in range(8 - w, 8 + w):
        edge_px = x in (8 - w, 7 + w) or y == 13
        n.putpixel((x, y), (gl if edge_px else nec) + (255,))
for (x, y) in ((6, 8), (9, 10), (7, 11), (10, 8)): n.putpixel((x, y), glow + (255,))
save("mutant_nectar.png", n)
for nm in ("honey_cookie", "mutant_nectar"):
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"madlab:item/{nm}"}},
              open(os.path.join(A, "models", "item", nm + ".json"), "w"), indent=1)
ES3 = {"item.madlab.honey_cookie": "Galleta de Leche con Miel", "item.madlab.mutant_nectar": "Néctar Mutante",
       "tooltip.madlab.nectar": "Néctar de un híbrido con alas. Da un poco de velocidad."}
EN3 = {"item.madlab.honey_cookie": "Honey Milk Cookie", "item.madlab.mutant_nectar": "Mutant Nectar",
       "tooltip.madlab.nectar": "Nectar from a winged hybrid. Grants a little speed."}
for lang, tr in (("es_es", ES3), ("es_cl", ES3), ("es_mx", ES3), ("es_ar", ES3), ("en_us", EN3)):
    p = os.path.join(A, "lang", lang + ".json"); d = json.load(open(p, encoding="utf-8")); d.update(tr)
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
