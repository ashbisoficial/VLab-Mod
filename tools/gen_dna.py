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
