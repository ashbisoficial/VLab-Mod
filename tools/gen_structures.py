# Estilos de las estructuras grandes: la cámara es celeste (por defecto) y la cápsula de salida es verde.
# Crea texturas teñidas (*_o), copias de los modelos de piezas (*_o) y regenera los blockstates.
import colorsys, json, os
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, "src", "main", "resources", "assets", "madlab")
TEX = os.path.join(A, "textures", "block")
MOD = "madlab"
TINT = ["metal", "metal_dark", "chamber_glass", "chamber_glass_active", "chamber_glass_powered",
        "chamber_top", "chamber_top_active", "chamber_top_powered"]


def tint(name):
    src = Image.open(os.path.join(TEX, name + ".png")).convert("RGBA")
    out = Image.new("RGBA", src.size)
    px = src.load(); po = out.load()
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = px[x, y]
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if "glass" in name or "top" in name:
                h = 0.37; s = max(s, 0.45)
            else:
                h = 0.37; s = max(s, 0.30) if s < 0.3 else s
            nr, ng, nb = colorsys.hsv_to_rgb(h, min(1, s), v)
            po[x, y] = (int(nr * 255), int(ng * 255), int(nb * 255), a)
    out.save(os.path.join(TEX, name + "_o.png"))


for t in TINT:
    tint(t)


def rj(p):
    return json.load(open(p, encoding="utf-8"))


def wj(p, d):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    json.dump(d, open(p, "w", encoding="utf-8"), indent=1)


def clone_model(name):
    """Copia models/block/<name>.json como <name>_o.json con las texturas teñidas."""
    src = os.path.join(A, "models", "block", name + ".json")
    d = rj(src)
    tx = d.get("textures", {})
    for k, v in list(tx.items()):
        base = v.split("/")[-1]
        if v.startswith(MOD + ":block/") and base in TINT:
            tx[k] = f"{MOD}:block/{base}_o"
    wj(os.path.join(A, "models", "block", name + "_o.json"), d)
    return name + "_o"


# ---- piezas de estructura: añade la dimensión "out"
bs_path = os.path.join(A, "blockstates", "lab_structure_part.json")
old = rj(bs_path)["variants"]
assert old and not any(",out=" in k for k in old), "blockstate ya procesado: restaurar de git antes de re-ejecutar"
new = {}
for key, val in old.items():
    base_model = val["model"].split("block/")[-1]
    for out in ("false", "true"):
        k = key.replace(",powered", f",out={out},powered")
        if out == "false":
            new[k] = val
        else:
            m = clone_model(base_model)
            new[k] = dict(val, model=f"{MOD}:block/{m}")
wj(bs_path, {"variants": new})

# ---- controlador de la cámara: añade "open"
ch_path = os.path.join(A, "blockstates", "containment_chamber.json")
old = rj(ch_path)["variants"]
assert old and not any(",open=" in k for k in old), "blockstate ya procesado: restaurar de git antes de re-ejecutar"
new = {}
for key, val in old.items():
    for op in ("false", "true"):
        new[key.replace(",powered", f",open={op},powered")] = val
wj(ch_path, {"variants": new})

# ---- controlador de la cápsula de salida: modelos verdes
out_models = {n: clone_model(n) for n in ("containment_chamber", "containment_chamber_powered", "containment_chamber_active")}
vs = {}
for act in ("false", "true"):
    for fil in ("false", "true"):
        for op in ("false", "true"):
            for pw in ("false", "true"):
                m = "containment_chamber_active" if act == "true" else ("containment_chamber_powered" if pw == "true" else "containment_chamber")
                vs[f"active={act},filled={fil},open={op},powered={pw}"] = {"model": f"{MOD}:block/{out_models[m]}"}
wj(os.path.join(A, "blockstates", "output_capsule.json"), {"variants": vs})
item_o = clone_model("containment_chamber_item")
wj(os.path.join(A, "models", "item", "output_capsule.json"), {"parent": f"{MOD}:block/{item_o}"})
print("estructuras ok", len(new))
