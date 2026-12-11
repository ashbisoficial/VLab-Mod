# Genera el manual in-game (assets/madlab/manual/manual.json) y sus imagenes (textures/gui/manual/*.png).
import json, os, math
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, "src", "main", "resources", "assets", "madlab")
IMG = os.path.join(A, "textures", "gui", "manual")
os.makedirs(IMG, exist_ok=True)
os.makedirs(os.path.join(A, "manual"), exist_ok=True)

def font(sz):
    try:
        return ImageFont.load_default(size=sz)
    except Exception:
        return ImageFont.load_default()

F10, F12, F14 = font(10), font(12), font(14)
BG = (236, 224, 190); INK = (59, 42, 26)
ORANGE = (222, 120, 40); PURPLE = (130, 70, 190); BLUE = (70, 130, 200); GREEN = (70, 170, 90)
GREY = (120, 128, 140); DARK = (50, 56, 66); YEL = (235, 200, 50); RED = (200, 60, 60)

def newimg(w, h):
    im = Image.new("RGB", (w, h), BG)
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, w - 1, h - 1), outline=INK)
    return im, d

def num(d, x, y, n):
    d.ellipse((x - 8, y - 8, x + 8, y + 8), fill=(160, 40, 40), outline=(255, 255, 255))
    d.text((x, y), str(n), fill=(255, 255, 255), font=F10, anchor="mm")

def save(im, name):
    im.save(os.path.join(IMG, name))
    return {"src": name, "tw": im.width, "th": im.height}

# ---------------------------------------------------------------- imagenes
imgs = {}

# 1) vista desde arriba del montaje
im, d = newimg(300, 190)
d.text((150, 12), "VISTA DESDE ARRIBA", fill=INK, font=F12, anchor="mm")
def sq(cx, cy, s, col, lab):
    d.rectangle((cx - s, cy - s, cx + s, cy + s), fill=col, outline=INK, width=2)
core = (150, 90); A_ = (50, 90); B_ = (250, 90); OUT = (150, 160); PAN = (235, 160)
d.line((core[0], core[1], A_[0], A_[1]), fill=ORANGE, width=4)
d.line((core[0], core[1], B_[0], B_[1]), fill=ORANGE, width=4)
d.line((core[0], core[1], OUT[0], OUT[1]), fill=ORANGE, width=4)
d.line((core[0], core[1] + 20, 190, 160), fill=ORANGE, width=4)
d.line((190, 160, PAN[0] - 10, PAN[1]), fill=ORANGE, width=4)
sq(*core, 28, PURPLE, ""); sq(*A_, 28, BLUE, ""); sq(*B_, 28, BLUE, ""); sq(*OUT, 20, GREEN, "")
d.rectangle((PAN[0] - 12, PAN[1] - 8, PAN[0] + 12, PAN[1] + 8), fill=YEL, outline=INK, width=2)
num(d, core[0], core[1], 1); num(d, A_[0], A_[1], 2); num(d, B_[0], B_[1], 3); num(d, OUT[0], OUT[1], 4); num(d, PAN[0], PAN[1] - 22, 5)
d.text((150, 178), "naranja = cable de laboratorio", fill=ORANGE, font=F10, anchor="mm")
imgs["layout"] = save(im, "layout.png")

# 2) estructura de lado (cámara / núcleo / salida)
def structure(name, outcap, glass=(150, 210, 230), title="VISTA DE FRENTE (5 de ancho x 7 de alto)"):
    im, d = newimg(300, 214)
    d.text((150, 12), title, fill=INK, font=F12, anchor="mm")
    x0, y0, c = 80, 24, 22
    for row in range(7):
        for col in range(5):
            x, y = x0 + col * c, y0 + (6 - row) * c
            kind = "glass"
            if row == 0: kind = "base"
            elif row == 6: kind = "top"
            elif col in (0, 4): kind = "pillar"
            col_ = {"base": DARK, "top": GREY, "pillar": (90, 96, 108), "glass": glass}[kind]
            if col in (0, 4) and 0 < row < 6: col_ = (90, 96, 108)
            if 0 < row < 6 and col in (1, 2, 3): col_ = glass
            if row == 0 and col == 2: col_ = PURPLE
            if outcap:
                if col == 2 and 1 <= row <= 3: col_ = (170, 176, 188)
                if col == 1 and row == 2: col_ = GREEN
                if col == 3 and row == 2: col_ = ORANGE
            d.rectangle((x, y, x + c - 2, y + c - 2), fill=col_, outline=INK)
    num(d, x0 + 2 * c + 10, y0 + 6 * c + 10 + c - 2, 1)
    if not outcap:
        num(d, x0 + 2 * c + 10, y0 + 4 * c + 10, 2); num(d, x0 + 10, y0 + 2 * c + 10, 3); num(d, x0 + 4 * c + 10, y0 + 5 * c + 10, 4)
        d.text((10, 198), "1 controlador  2 puerto de cable  3 pilar  4 cristal", fill=INK, font=F10)
    else:
        num(d, x0 + 2 * c + 10, y0 + 6 * c + 10 + c - 2, 1)
        num(d, x0 + 2 * c + 10, y0 + 3 * c + 10, 2); num(d, x0 + c + 10, y0 + 4 * c + 10, 3); num(d, x0 + 3 * c + 10, y0 + 4 * c + 10, 4)
        d.text((10, 198), "1 controlador  2 puerta  3 boton  4 puerto de cable", fill=INK, font=F10)
    return save(im, name)
imgs["struct_chamber"] = structure("struct_chamber.png", True, (150, 210, 230), "CAMARA DE CONTENCION (celeste)")
imgs["struct_output"] = structure("struct_output.png", True, (150, 225, 160), "CAPSULA DE SALIDA (verde)")

# 3) panel de control
im, d = newimg(300, 170)
d.text((150, 12), "PANEL DE CONTROL (visto de frente)", fill=INK, font=F12, anchor="mm")
d.rectangle((30, 28, 270, 150), fill=(90, 96, 108), outline=INK, width=3)
for i, (cx, col) in enumerate(((75, GREEN), (150, YEL), (225, RED))):
    d.rectangle((cx - 22, 40, cx + 22, 72), fill=col, outline=INK, width=2); num(d, cx, 56, i + 1)
d.rectangle((60, 95, 76, 135), fill=(60, 60, 70), outline=INK)
d.ellipse((57, 92, 79, 108), fill=(80, 150, 230)); num(d, 68, 122, 4)
d.ellipse((135, 108, 165, 138), fill=(90, 220, 110), outline=INK, width=2); num(d, 150, 123, 5)
d.rectangle((224, 95, 240, 135), fill=(60, 60, 70), outline=INK)
d.ellipse((221, 92, 243, 108), fill=(220, 70, 70)); num(d, 232, 122, 6)
imgs["panel"] = save(im, "panel.png")

# 4) flujo
im, d = newimg(300, 150)
d.text((150, 12), "RECORRIDO DE UNA FUSION", fill=INK, font=F12, anchor="mm")
labels = ["Mob", "Capsula o\njeringa", "Camaras\nA y B", "Nucleo\n(10 s)", "Capsula\nde salida", "Boton:\nsale el mob"]
cols = [GREEN, BLUE, BLUE, PURPLE, GREEN, YEL]
for i, (lab, col) in enumerate(zip(labels, cols)):
    cx = 55 + (i % 3) * 95; cy = 55 if i < 3 else 115
    d.rounded_rectangle((cx - 40, cy - 22, cx + 40, cy + 22), radius=6, fill=col, outline=INK, width=2)
    d.multiline_text((cx, cy), lab, fill=(255, 255, 255) if col in (PURPLE, BLUE) else INK, font=F10, anchor="mm", align="center")
    if i < 5:
        if i == 2:
            d.line((cx, cy + 22, cx, 85), fill=INK, width=2); d.line((cx, 85, 55, 85), fill=INK, width=2)
            d.line((55, 85, 55, 90), fill=INK, width=2); d.polygon([(55, 92), (50, 85), (60, 85)], fill=INK)
        else:
            d.line((cx + 40, cy, cx + 48, cy), fill=INK, width=2); d.polygon([(cx + 54, cy), (cx + 46, cy - 5), (cx + 46, cy + 5)], fill=INK)
imgs["flow"] = save(im, "flow.png")

# 5) celulas
im, d = newimg(300, 130)
d.text((150, 12), "MICROSCOPIO: CELULAS SANAS E INFECTADAS", fill=INK, font=F12, anchor="mm")
d.ellipse((20, 28, 150, 118), fill=(217, 230, 238), outline=INK, width=2)
d.ellipse((170, 28, 300 - 20, 118), fill=(217, 230, 238), outline=INK, width=2)
import random
rr = random.Random(5)
def cell(cx, cy, r, bad):
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(46, 110, 46) if bad else (176, 90, 120))
    d.ellipse((cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1), fill=(63, 170, 63) if bad else (224, 138, 168))
    d.ellipse((cx - r // 3, cy - r // 3, cx + r // 3, cy + r // 3), fill=(30, 74, 30) if bad else (122, 46, 74))
    if bad:
        for k in range(4):
            a = k * 1.57; d.ellipse((cx + math.cos(a) * r * .6 - 1, cy + math.sin(a) * r * .6 - 1, cx + math.cos(a) * r * .6 + 1, cy + math.sin(a) * r * .6 + 1), fill=(204, 255, 51))
for (cx, cy) in ((60, 55), (100, 70), (75, 95), (118, 52), (50, 85)): cell(cx, cy, 11, False)
for (cx, cy) in ((215, 55), (255, 70), (235, 95), (200, 90)): cell(cx, cy, 11, False)
for (cx, cy) in ((260, 50), (222, 75)): cell(cx, cy, 11, True)
d.text((85, 124), "sano", fill=INK, font=F10, anchor="mm"); d.text((225, 124), "con infectadas (verdes)", fill=INK, font=F10, anchor="mm")
imgs["cells"] = save(im, "cells.png")

# 6) ficha de ADN de jugador
im, d = newimg(300, 130)
d.text((150, 12), "FICHA GENETICA DE UN JUGADOR", fill=INK, font=F12, anchor="mm")
d.rectangle((20, 26, 280, 120), fill=(27, 43, 58), outline=INK, width=2)
for i, t in enumerate(["Sexo: Femenino", "CI: 112", "Velocidad: 5.4 m/s", "Resistencia: 63", "Suerte: 27 %", "Habilidad especial: Salto de rana"]):
    d.text((34, 38 + i * 14), t, fill=(200, 214, 224), font=F10)
for k in range(-30, 31, 6):
    a = k * .25
    d.ellipse((240 + math.sin(a) * 16 - 3, 70 + k - 3, 240 + math.sin(a) * 16 + 3, 70 + k + 3), fill=(85, 221, 255))
    d.ellipse((240 - math.sin(a) * 16 - 3, 70 + k - 3, 240 - math.sin(a) * 16 + 3, 70 + k + 3), fill=(255, 122, 154))
imgs["profile"] = save(im, "profile.png")

# ---------------------------------------------------------------- contenido
B = []
def chapter(t): B.append({"t": "chapter", "x": t})
def h(t): B.append({"t": "h", "x": t})
def p(t): B.append({"t": "p", "x": t})
def li(*xs): B.append({"t": "li", "x": list(xs)})
def steps(*xs): B.append({"t": "steps", "x": list(xs)})
def note(t): B.append({"t": "note", "x": t})
def img(key, cap): B.append({"t": "img", "src": imgs[key]["src"], "tw": imgs[key]["tw"], "th": imgs[key]["th"], "cap": cap})
def items(*rows): B.append({"t": "items", "list": [{"id": i, "x": x} for i, x in rows]})

B.append({"t": "cover", "x": "Manual del Laboratorio del Científico Loco", "sub": "Guía para el staff: todo lo que necesitai saber pa' no andar preguntando"})
B.append({"t": "toc"})

# ---- cap 1
chapter("1. ¿De qué se trata esto?")
p("Este mod es un laboratorio de científico loco: agarrai dos mobs, los metí en máquinas, y sale un híbrido nuevo con modelo, habilidades y comportamiento propio. Hay 33 combinaciones, 3 jefes y un montón de decoración pa' ambientar.")
note("Es de uso EXCLUSIVO del staff. Las máquinas no tienen receta de crafteo. Si le pasai estas cosas a un jugador, es bajo tu responsabilidad.")
p("Todo lo del staff sale de la pestaña creativa \"Laboratorio del Científico Loco\" o con /give. Los jugadores solo pueden craftear los ítems nuevos que dan los híbridos (galletas, néctar, etc.) y la decoración que tiene receta, y eso lo vemos más adelante.")
h("Lo que vas a aprender")
li("Armar el laboratorio paso a paso.", "Usar el panel de control.", "Capturar mobs y sacar ADN con la jeringa.", "Fusionar y sacar al híbrido por las puertas de la cápsula.", "Las máquinas con pantalla: Analizador, Mutador, Clonadora y Microscopio.", "La lista completa de combinaciones y qué hace cada híbrido.")

# ---- cap 2
chapter("2. Los ítems y cómo conseguirlos")
p("Todos están en la pestaña creativa. Si preferí comandos, usa /give @s madlab:<nombre> (los nombres van entre paréntesis).")
items(("madlab:fusion_core", "Núcleo de Fusión (fusion_core). El cerebro: hace la fusión. Estructura de 5x5x7."),
      ("madlab:containment_chamber", "Cámara de Contención (containment_chamber). CELESTE. Es la ENTRADA: aquí se mete cada mob. Necesitai 2. Tiene puertas pa' entrar."),
      ("madlab:output_capsule", "Cápsula de Salida (output_capsule). VERDE. Es la SALIDA: aquí nace el híbrido. Su botón abre las puertas y suelta al mob."),
      ("madlab:control_panel", "Panel de Control (control_panel). Botones y palancas pa' manejar todo."),
      ("madlab:lab_cable", "Cable de Laboratorio (lab_cable). Une las máquinas entre sí."),
      ("madlab:mob_capsule", "Cápsula de Captura (mob_capsule). Atrapa mobs vivos y los lleva guardados."),
      ("madlab:dna_syringe", "Jeringa de ADN (dna_syringe). Saca ADN sin hacerle daño al mob (ni al jugador)."),
      ("madlab:dna_sample", "Muestra de ADN (dna_sample). Se genera sola con la jeringa; no se saca de la pestaña."))
p("Máquinas con pantalla (sin receta, solo staff):")
items(("madlab:dna_analyzer", "Analizador de ADN (dna_analyzer). Muestra qué hay adentro de una cápsula o muestra."),
      ("madlab:mutator", "Mutador (mutator). Le da mutaciones aleatorias al mob."),
      ("madlab:cloner", "Clonadora (cloner). Copia cápsulas o convierte muestras de ADN en mobs."),
      ("madlab:lab_microscope", "Microscopio (lab_microscope). Muestra las células sanas e infectadas."))

# ---- cap 3
chapter("3. Armar el laboratorio")
p("Necesitai espacio libre. Cada estructura grande ocupa 5x5 de base y 7 de alto, y si no cabe, el mod te avisa y no la coloca.")
steps("Pon el Núcleo de Fusión en el piso. Se arma solo alrededor, en 5x5x7. Tomalo como el centro.",
      "Pon dos Cámaras de Contención, una a cada lado del núcleo, dejando un par de bloques de distancia.",
      "Pon la Cápsula de Salida, también con espacio alrededor.",
      "Pon el Panel de Control cerca del núcleo, donde llegue la mano.",
      "Conectá todo con Cable de Laboratorio (ver abajo).")
img("layout", "1 Núcleo, 2 y 3 Cámaras, 4 Cápsula de Salida, 5 Panel. Todo unido con cable naranja.")
h("Cómo funciona el cable")
li("Un cable puede tocar CUALQUIER pieza de una estructura grande (no solo el bloque del centro). Lo más cómodo son los puertos naranjos.",
   "Los cables que se tocan entre sí forman una sola red.",
   "Máquinas pegadas unas con otras también quedan conectadas.",
   "Si algo no responde, casi siempre es un cable que no está tocando.")
img("struct_chamber", "Cámara de contención (celeste) vista de frente: 1 controlador, 2 puerta, 3 botón, 4 puerto de cable. La cápsula de salida es igual pero verde.")
p("Ojo con los colores: CELESTE es entrada (aquí van los 2 mobs) y VERDE es salida (aquí nace el híbrido). No los confundai.")
note("Ojo: los bloques se rompen de a uno, pero la estructura completa se desarma. Si rompes una pieza, se cae todo el montaje (y te devuelve el ítem).")

# ---- cap 4
chapter("4. El panel de control")
p("Todos los botones y palancas funcionan con clic derecho. Mira el panel de frente, de izquierda a derecha:")
img("panel", "1 INICIAR (verde), 2 DETENER (amarillo), 3 EMERGENCIA (rojo), 4 palanca ENERGÍA, 5 lámpara de en marcha, 6 palanca MODO.")
li("INICIAR (verde): parte la fusión. Necesita energía y dos cámaras con mob.",
   "DETENER (amarillo): para la fusión normal. Los mobs se quedan en sus cámaras.",
   "EMERGENCIA (rojo): corta todo de golpe, con humo y ruido. Úsalo si algo sale mal.",
   "ENERGÍA (palanca): sin esto prendido no parte nada. Si la apagai en pleno proceso, se cancela la fusión.",
   "MODO (palanca): útil o hostil. Ojo, no cambia a los 33 híbridos de esta guía: cada uno ya trae su tipo definido. Solo cambia el resultado en las recetas especiales (por ejemplo Cerdo + Zombi) y en parejas sin receta.",
   "Lámpara: se prende cuando la máquina está trabajando.")
note("La barra de abajo de la pantalla te va diciendo qué pasa: \"Fusión iniciada\", \"Se necesitan 2 cámaras con mob\", \"Sistema apagado\", etc. Léela, casi siempre trae la respuesta.")

# ---- cap 5
chapter("5. Capturar mobs y sacar ADN")
h("Cápsula de Captura")
steps("Con la cápsula vacía en la mano, clic derecho sobre un mob: queda guardado adentro.",
      "Pasai a la cámara: clic derecho con la cápsula llena y el mob entra.",
      "Pa' sacar un mob de una cámara a la cápsula: clic derecho con la cápsula vacía.",
      "Pa' soltar un mob al suelo: agáchate y clic derecho sobre un bloque. O clic derecho con la mano vacía en la cámara.")
p("No se pueden capturar jugadores.")
h("Jeringa de ADN")
p("Es la forma más cómoda: no necesitai cargar el mob entero.")
steps("Clic derecho con la jeringa sobre un mob vivo. No le hace daño.",
      "Te llega una Muestra de ADN al inventario.",
      "Esa muestra se puede meter en una cámara igual que un mob (clic derecho en la cámara).")
li("Funciona con mobs normales, híbridos ya fusionados y jugadores.",
   "Cada ser vivo queda en pausa 3 minutos después de sacarle ADN.",
   "La muestra de un híbrido guarda sus padres y su variante.")
h("ADN de jugadores")
p("Si le sacai ADN a un jugador, te sale su ficha genética: sexo, CI, velocidad, resistencia, suerte y una habilidad especial (a veces ninguna, a veces cualquier cosa rara). Para cada jugador la ficha es siempre la misma.")
img("profile", "Ficha de ejemplo. Se lee en el Analizador o en el Microscopio.")
note("Las muestras de jugador no se meten en cámaras ni sirven de ingrediente: son solo pa' mirar y pasarlo bien.")

# ---- cap 6
chapter("6. Fusionar paso a paso")
img("flow", "El recorrido completo.")
steps("Conseguí dos mobs (cápsulas llenas o muestras de ADN).",
      "Métete una en cada Cámara de Contención (clic derecho). El orden da lo mismo: Cerdo + Abeja es igual que Abeja + Cerdo.",
      "Revisa que las cámaras, la Cápsula de Salida y el Panel estén unidos por cable al Núcleo.",
      "En el panel, sube la palanca de ENERGÍA.",
      "Elige el MODO si te interesa (ver capítulo 4).",
      "Aprieta INICIAR. Las cámaras se encienden.",
      "Espera unos 10 segundos. El panel muestra el avance.",
      "Los dos mobs originales desaparecen y el híbrido nace dentro de la Cápsula de Salida.")
note("Si no hay Cápsula de Salida conectada, usa cualquier cámara vacía conectada. Y si tampoco hay, el híbrido sale como una cápsula tirada al lado del núcleo.")
h("Los JEFES")
p("Wardenraval, Blazeghast y Aracnoendermante son tan grandes que NO nacen en cápsula: salen sueltos al lado del núcleo. Necesitai mucho espacio libre alrededor. Si no hay espacio, la fusión no se completa y los mobs se quedan en sus cámaras.")
li("No rompen bloques y no hacen cráteres.", "Tienen harta vida: son pa' pelea, no pa' pasear.")
h("Si algo falla")
li("\"Se necesitan 2 cámaras con mob\": faltan mobs o falta un cable.", "\"Sistema apagado\": sube la palanca de ENERGÍA.", "La fusión no termina: puede que no haya espacio libre al lado del núcleo.", "Los mobs siguen en las cámaras: se canceló. Aprieta INICIAR de nuevo.")

# ---- cap 7
chapter("7. Puertas, botones y entrar a las cápsulas")
p("Tanto la Cámara de Contención (celeste) como la Cápsula de Salida (verde) son salas de 3x3x5 por dentro y se puede entrar caminando. Cada una tiene una puerta corrediza en sus 4 caras y un botón al lado de cada puerta.")
li("Cámara de contención: el botón solo abre las puertas (5 segundos) pa' que entrís o salgai. Con una fusión en marcha quedan bloqueadas.", "Cápsula de salida: el botón abre las puertas Y suelta al mob que está adentro (3 segundos abiertas).")
img("struct_output", "Cápsula de salida (verde): 1 controlador, 2 puerta, 3 botón, 4 puerto de cable. Hay puertas y botones en las 4 caras.")
steps("Cuando termina la fusión, el híbrido aparece adentro y lo ves a través del cristal.",
      "Aprieta cualquier botón de las paredes (clic derecho).",
      "Las puertas se abren y el mob sale. A los 3 segundos se cierran solas.")
li("Si la cápsula está vacía, el botón te lo avisa.", "También le podís meter cápsulas o muestras de ADN, igual que a una cámara.", "Las puertas abiertas se pueden cruzar caminando; cerradas, no.")

# ---- cap 8
chapter("8. Las máquinas con pantalla")
p("Las cuatro funcionan igual: clic derecho con una Cápsula con mob o una Muestra de ADN en la mano, y se abre la pantalla con el mob (o híbrido) dibujado y sus características. Las muestras de jugador salen como una hélice de ADN.")
h("Cuál es cuál (resumen)")
li("Analizador = NÚMEROS: vida, velocidad, daño, padres y mutaciones. No cambia nada.", "Microscopio = SALUD: células sanas e infectadas y el agente. No cambia nada.", "Mutador = CAMBIA al mob (mutación al azar, máx. 3).", "Clonadora = COPIA una cápsula o crea un mob desde una muestra.")
h("Analizador de ADN")
p("Muestra especie, vida, velocidad, daño y mutaciones. Si es un híbrido, también sus padres y si es útil u hostil. El botón \"Enviar al chat\" te copia el informe pa' pegarlo donde quieras.")
h("Mutador")
p("Botón \"Mutar\": le da una mutación al azar: más vida, más velocidad, más daño, o que brille. Cada mob aguanta hasta 3 mutaciones. Funciona solo con cápsulas (hay que tener el mob dentro).")
h("Clonadora")
p("Botón \"Clonar\": con una cápsula llena te da una copia; con una muestra de ADN te da una cápsula con ese mob.")
h("Microscopio")
p("Solo habla de salud celular, no de estadísticas (eso es del Analizador). Te muestra el campo de células: las rosadas son sanas y las verdes con manchas están infectadas. Ves el porcentaje y el nombre del agente. Cada mutación empeora la infección. Botones: Tinción (resalta colores) y Zoom (x100 / x400).")
img("cells", "A la izquierda, un campo sano; a la derecha, con células infectadas.")

# ---- cap 9 (combos)
V = json.load(open(os.path.join(A, "hybrid_models.json"), encoding="utf-8"))["variants"]
chapter("9. Todas las combinaciones")
p("El orden de los mobs da lo mismo. Si la pareja no está en esta lista, el resultado es un mob normal con vida, daño y velocidad combinados (se nota que no tiene modelo propio). Mejor quedarse con las de la lista.")
note("Útil = no te sigue ni te ataca salvo que le pegues. Hostil = ataca. No uses híbridos como ingredientes de otra fusión: no está pensado.")
h("Híbridos útiles")
for v in V:
    if v["type"] == "u": B.append({"t": "combo", "id": v["id"], "x": f"{v['name']}  ({v['pair']})\n{v['desc']}"})
h("Híbridos hostiles")
for v in V:
    if v["type"] == "h" and not v["pair"].startswith("JEFE"): B.append({"t": "combo", "id": v["id"], "x": f"{v['name']}  ({v['pair']})\n{v['desc']}"})
h("JEFES (salen sueltos)")
for v in V:
    if v["pair"].startswith("JEFE"): B.append({"t": "combo", "id": v["id"], "x": f"{v['name']}  ({v['pair'].replace('JEFE · ', '')})\n{v['desc']}"})
h("Recetas especiales (mobs normales)")
p("Estas parejas dan un mob de Minecraft según el modo del panel (útil / hostil):")
li("Creeper + Vaca: Champiñaca (útil) o Ravager (hostil).", "Cerdo + Zombi: Hoglin (útil) o Piglin zombi (hostil).", "Zombi + Aldeano: Golem de hierro (útil) o Aldeano zombi (hostil).")

# ---- cap 10
chapter("10. Qué hacen los híbridos")
li("Los útiles son mansos: solo atacan si les pegai. Los hostiles te atacan al tiro.",
   "Heredan habilidades de los padres: vuelan, planean, trepan, teletransportan, disparan fuego o flechas, explotan, etc.",
   "Los jefes tienen habilidades propias (onda sónica, ráfagas de fuego, teletransporte).")
h("Cosas que podís sacarles")
items(("minecraft:bucket", "Vacabeja + cubo: Cubo de Leche con Miel (se puede repetir cada 5 minutos)."),
      ("minecraft:shears", "Creeoveja + tijeras: lana lima y a veces pólvora. Cerdeja, Zorrabeja y Arañabeja + tijeras: panal de abeja."),
      ("minecraft:glass_bottle", "Cerdeja, Vacabeja, Zorrabeja o Arañabeja + botella de vidrio: Néctar Mutante."))
p("Algunos sueltan cosas solos: Gallaloro deja huevos y plumas; Calacerdo deja tinta cuando está en agua.")
h("Ítems nuevos pa' los jugadores")
p("Estos sí se pueden craftear y pasar a los jugadores:")
items(("madlab:honey_milk_bucket", "Cubo de Leche con Miel. Dulce, regenera un poco."),
      ("madlab:honey_cookie", "Galleta de Leche con Miel. Receta: trigo, Cubo de Leche con Miel, trigo en una fila. Salen 4."),
      ("madlab:mutant_nectar", "Néctar Mutante. Da un poco de velocidad."))

# ---- cap 11
chapter("11. Decoración y planos")
p("Pa' ambientar el laboratorio hay un montón de bloques de tamaño real: mesas, estantes, jaulas, tanques, armarios y más. Todos se colocan de un viaje, miran hacia ti y si no caben te avisa.")
items(("madlab:mutation_tank", "Tanque de Mutación (3x3x4). SOLO DECORACIÓN: la máquina de verdad es el Mutador."), ("madlab:lab_cage", "Jaula de Laboratorio (2x2x2)."),
      ("madlab:lab_cabinet", "Armario (2x2)."), ("madlab:lab_table", "Mesa de Trabajo (2 de largo)."),
      ("madlab:tesla_coil", "Bobina Tesla (3 de alto)."), ("madlab:lab_chair", "Silla y taburete de laboratorio."),
      ("madlab:lab_tile", "Azulejos y rejilla pa' el piso."))
h("Cables y ruinas")
p("Pa' que se vea como laboratorio abandonado hay cables decorativos: manojos en el piso, cables por la pared, colgando del techo, ductos abiertos y cajas de fusibles dañadas. Los cables ROTOS (en el piso, colgando y la caja de fusibles) sueltan chispas, pero no hacen daño. Los cables decorativos se pueden pisar.")
items(("madlab:cable_bundle", "Manojo de Cables."), ("madlab:cable_broken", "Cable Roto con Chispas."), ("madlab:cable_broken_hanging", "Cable Colgante Roto."),
      ("madlab:fuse_box", "Caja de Fusibles Dañada."), ("madlab:wall_duct", "Ducto Abierto."), ("madlab:cable_hanging", "Cables Colgantes."))
h("Los planos")
p("Hay un plano por máquina (mutador, clonadora, analizador, microscopio, tanque, jaula, bobina, cámara, núcleo, panel y cápsula de salida). Se cuelgan en cualquier pared, o se apoyan sobre una mesa si le haces clic derecho a la parte de arriba.")
items(("madlab:blueprint_mutator", "Plano del Mutador. Receta: papel, tinte azul y un ojo de araña."),
      ("madlab:blueprint_fusion_core", "Plano del Núcleo. Receta: papel, tinte azul y una perla de ender."))
p("Cada plano usa papel + tinte azul + un ítem distinto: araña (ojo), huevo, polvo de piedra luminosa, catalejo, bola de slime, barras de hierro, lingote de cobre, vidrio, perla de ender, palanca y pistón.")

# ---- cap 12
chapter("12. Problemas típicos")
li("No se coloca la estructura: falta espacio libre. Despeja 5x5x7.",
   "El panel dice que no hay núcleo: el cable no llega. Conecta el panel al núcleo.",
   "No pasa nada al apretar INICIAR: revisa que la palanca de ENERGÍA esté arriba.",
   "El híbrido no sale: revisa que la Cápsula de Salida esté conectada y apretá un botón de la pared.",
   "Un jefe no aparece: no hay espacio al lado del núcleo. Despeja el área.",
   "Una pantalla no abre: tení que tener en la mano una cápsula con mob o una muestra de ADN.",
   "Una máquina quedó mal puesta: rómpela (se desarma entera y suelta un solo ítem) y colócala de nuevo.", "Las puertas no abren: hay una fusión en marcha. Espera que termine o aprieta EMERGENCIA.")

# ---- cap 13
chapter("13. Chuleta rápida")
p("Orden de siempre:")
steps("Mobs a cápsulas o jeringa.", "Mobs a las cámaras.", "Energía arriba.", "INICIAR.", "Espera 10 segundos.", "Botón de la cápsula de salida.")
p("Cuando termines de leer, ¡a fusionar nomás! Y ojo: si algo se rompe o se ve raro, avísale al dueño del server con captura y qué estabas haciendo.")

json.dump({"blocks": B}, open(os.path.join(A, "manual", "manual.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("manual ok", len(B), "bloques")
