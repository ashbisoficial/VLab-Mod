# Laboratorio del Científico Loco (Forge 1.20.1)

Mod solo para staff: **no tiene crafteos**. Todo sale de la pestaña creativa
"Laboratorio del Científico Loco" o con `/give`.

## Compilar
1. Las compilaciones las hace GitHub Actions (ver pestaña Releases). En local usa Gradle 8.1.1 o el wrapper del MDK de Forge 1.20.1.
   (https://files.minecraftforge.net) dentro de esta carpeta.
2. `gradle build` → el jar queda en `build/libs/`.
3. Para probar: `gradle runClient`.

(Si prefieres, importa esta carpeta en IntelliJ como proyecto Gradle.)

## Bloques e items
| Item | Para qué sirve |
|---|---|
| `madlab:fusion_core` | Núcleo de Fusión: la máquina principal. Clic derecho = ver estado. |
| `madlab:containment_chamber` | Cámara de contención con tubo de cristal: aquí se meten los mobs. |
| `madlab:control_panel` | Panel con 3 botones, 2 palancas y lámpara. |
| `madlab:lab_cable` | Cable que une panel, núcleo y cámaras. |
| `madlab:mob_capsule` | Captura mobs (clic derecho al mob) y los lleva a las cámaras. |

## Estructuras grandes (5x5 de base, 7 de alto)
El **Núcleo de Fusión** y la **Cámara de Contención** son multibloques: al colocar el item se genera
toda la estructura sola (el bloque que colocas queda en el centro de la capa de abajo). Hace falta un
área libre de 5x5x7. El cable se puede conectar a **cualquier parte** de la estructura, y los clics
(cápsula, mano) funcionan en cualquier pieza. Si rompes una pieza, se desarma todo.

## Cómo se arma
Conecta con cables (o pegados) **1 Núcleo + 1 Panel + 2 Cámaras**.

- **Cápsula** → clic derecho a un mob = capturado.
- **Cápsula llena** → clic derecho a una cámara = mob dentro (se ve girando en el tubo).
- **Cápsula vacía** → clic derecho a una cámara con mob = lo saca a la cápsula.
- **Mano vacía** → clic derecho a una cámara = suelta el mob vivo.
- **Agacharse + cápsula llena** → clic a un bloque = libera el mob ahí.

## Panel de control (desde la vista del jugador, izquierda → derecha)
- Fila de botones: **INICIAR** (verde) · **DETENER** (amarillo) · **EMERGENCIA** (rojo).
- Fila de palancas: **ENERGÍA** (roja) · lámpara "en marcha" · **MODO** (azul: útil / hostil).
- Al subir la palanca de energía se enciende la **luz ámbar** del panel y se iluminan el núcleo y las cámaras (luz azulada / ámbar en las tapas). Al iniciar, las cámaras y la columna del núcleo pasan a **verde** (la lámpara verde del panel = en marcha).
- Todo lo que esté unido por cables o tocándose forma **una sola red** (da igual si el panel está en medio o al final).
- Hay que subir la palanca de energía para poder iniciar. Si se baja con la máquina en marcha, se aborta.

## Cómo funciona la fusión
Al terminar el ciclo (10 s, `FUSION_TICKS`) los dos mobs **se consumen** y sale uno nuevo junto al núcleo
(a los lados, o encima si no hay hueco). Si no hay espacio libre, los mobs se conservan.

1. **Receta**: si existe un JSON en `data/<namespace>/fusion_recipes/`, sale el mob de la receta según el modo:
   ```json
   { "a": "minecraft:creeper", "b": "minecraft:cow",
     "useful": "minecraft:mooshroom", "hostile": "minecraft:ravager" }
   ```
   El orden de `a`/`b` no importa. Se recargan con `/reload` (también puedes añadir recetas con un datapack,
   sin recompilar). Vienen 5 de ejemplo en `src/main/resources/data/madlab/fusion_recipes/`.
2. **Híbrido** (si no hay receta): sale el tipo de uno de los dos (prefiere uno hostil si el modo es HOSTIL,
   uno no hostil si es ÚTIL) con **nombre combinado visible** (ej. `Cerdo-Abeja`), **brillo**, vida = 75 % de la
   suma, el mayor daño y la mayor velocidad, y los **ataques especiales de ambos padres** (araña/abeja = veneno,
   esqueleto del wither = wither, husk = hambre, stray = lentitud, blaze = fuego).

**Comportamiento** (`FusionBehavior.java`):
- **HOSTIL**: persigue y ataca a jugadores cercanos.
- **ÚTIL**: no ataca a jugadores y defiende la zona contra monstruos, pero **si un jugador le pega se enfurece**
  (partículas de enfado) y lo persigue 30 s para matarlo, como las abejas.
- **Alas y vuelo**: si UNO de los padres vuela (abeja, murciélago, loro, allay, vex, phantom, ghast, blaze),
  el cuerpo del híbrido es el otro y **gana alas** (se dibujan en el cliente y bate las alas), flota a ~2,5 bloques
  y vuela hacia su objetivo. Ej.: cerdo + abeja = cerdo alado que te persigue si le pegas y te envenena.
- Ambos son persistentes (no desaparecen).

## Assets
Todo (texturas, modelos, blockstates, idiomas) lo genera `tools/gen_assets.py`:
`python3 tools/gen_assets.py` (usa `--keep-textures` para no pisar PNG que hayas dibujado tú).
