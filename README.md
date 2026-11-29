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
- Hay que subir la palanca de energía para poder iniciar. Si se baja con la máquina en marcha, se aborta.

## Dónde meter la lógica de fusión
`src/main/java/com/madlab/FusionLogic.java` → método `fuse(...)`. El núcleo lo llama al terminar
la barra de progreso (10 s, constante `FUSION_TICKS` en `FusionCoreBlockEntity`). Ahora devuelve
`false` (los mobs se quedan en las cámaras). Recibe las dos cámaras y el modo (`UTIL` / `HOSTILE`).

## Assets
Todo (texturas, modelos, blockstates, idiomas) lo genera `tools/gen_assets.py`:
`python3 tools/gen_assets.py` (usa `--keep-textures` para no pisar PNG que hayas dibujado tú).
