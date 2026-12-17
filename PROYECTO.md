# Traductor ES: visión, decisiones y lecciones

## Qué es y por qué existe
Jugar cualquier modpack en español. Muchos mods no traen español, o traen otra variante. El mod traduce
lo que falta con una IA y lo guarda como un paquete de recursos interno que siempre está activo.

Nació para reemplazar a un mod chino (AutoTranslator) que solo traducía al chino y se salteaba los mods
que ya traían chino (142 en FTB OceanBlock 2).

## Cómo decide qué traducir
1. Español oficial de la variante del juego → no se toca.
2. Otra variante de español (es_mx, es_ar...) → se usa esa.
3. Caché de traducciones anteriores.
4. IA, con glosario (vanilla + por mod), correcciones del usuario y validador de marcadores.
   El Masker cambia los marcadores (§a, %s, {0}, macros) por fichas ⟦n⟧ antes de mandar el texto.

## Decisiones

| Tema | Decisión |
|---|---|
| Publicación | CurseForge + GitHub, declarando la ayuda de IA. **Modrinth descartado**: desde agosto de 2026 prohíbe proyectos hechos mayormente con IA. CurseForge pide nombre y descripción en inglés primero, ícono 400×400 y changelog por versión. |
| Plataformas | Desde la 1.7.0: Forge 1.19.2 y 1.20.1; NeoForge 1.21.1, 1.21.11 y 26.3; Fabric 1.19.2, 1.20.1, 1.21.1, 1.21.11 y 26.3. Un solo `common/` y una capa de interfaz por época (`common-1.19.2`, `common-modern`, `common-1.21.11`, `common-26`). **Cada 26.x necesita su propio jar** (Mojang rompe la API en cada una; probado 2026-12-09). Próxima: Fabric 26.4 (como 1.7.1, solo ese jar); 26.1/26.2 solo si las piden; 1.12.2 descartada. |
| Libros de Patchouli en `data/` | Un pack no los reemplaza. Se leen de los jars y `PatchouliContentMixin` (solo Fabric 1.19.2) entrega la traducción del pack al cargarlos, al entrar a un mundo. Sin tocar archivos del modpack. `Platform.readsDataBooks()` evita gastar cupo donde no se verían. |
| Misiones en formato viejo | Los textos están dentro de los capítulos. No se reescriben: `FtbQuests.scanOld` los lee, la traducción va a `ftbquests/textos_<variante>.json` y `FtbQuestsContentMixin` (solo Fabric 1.19.2) la aplica en memoria al cargar las misiones. Se llega a los objetos por reflexión: FTB Quests es opcional y, si algo no coincide, quedan en inglés. Al editar una misión, `FtbQuestsEditMixin` devuelve al inglés lo que siga traducido antes de mandarla al servidor (salvo traducciones ambiguas). |
| Fichas de información de REI | Un script de KubeJS escribe el texto fijo, sin clave de idioma, y recién existe al entrar a un mundo. `ReiInfoDisplayMixin` (solo Fabric 1.19.2) captura las líneas al registrarse y las cambia al pedirlas, en memoria. Lo capturado queda en `rei/lineas.json` y se traduce en la pasada siguiente; al volver al menú, si hay líneas nuevas y "Al abrir el juego" está prendido, arranca sola. `InfoTexts` separa los números ("Size: {0}"): StaTech baja a unas 90 plantillas. Descartado interceptar todo texto al dibujarlo (afecta rendimiento y tocaría chat y nombres) y leer los `.js` (el texto final se arma al ejecutarlos). |
| Interfaz en varias versiones | `common/` no usa la API de dibujo del juego: usa `Gfx`, `Widgets` y `CustomButton`. Desde 1.20 viven en `common-modern/`; `fabric-1.19.2/` trae los suyos (ahí no existen `GuiGraphics`, `Button.builder`, `Tooltip` ni `setHint`). Copiar las pantallas por versión duplicaría unas 2.500 líneas. Desde 26.x hay una tercera capa (`common-26/`), y lo que no es dibujo también pasa por ella: `Mc` (pantalla actual, enlaces, chat, recursos), `Keys` y los ganchos de teclado y mouse de `BaseScreen` (2026-12-09). |
| Modelo local recomendado | `translategemma:12b` (ver pruebas abajo). A los modelos locales se les manda `reasoning_effort=none`. |
| Nube | Presets de Gemini, Groq y OpenRouter, con modelo elegido automáticamente. Si se agota el cupo, cambia de modelo solo; si no quedan, frena y guarda lo hecho. |
| Claves | Fuera de `config.json`, en `~/.traductor_es`, para que no viajen al exportar un modpack. |
| Conexión | `127.0.0.1` y no `localhost` (Java 17 resolvía `::1`). HTTP/1.1 forzado. |
| Ícono | El de 128 px escalado sin suavizar (`publicacion/icono-512.png`), elegido por el autor. |
| Traducciones de la comunidad | Repo público aparte (`traductor-es-traducciones`, CC BY-NC-SA), por mod y variante, con el inglés como clave. Se bajan solas (apagable). Prioridad: correcciones → revisadas → caché propio → IA de otros → IA. Otra variante solo para nombres cortos. |
| Compartir | Pull request con la cuenta de GitHub del jugador (device flow, sin servidor) o carpeta para subir a mano. Servidor propio descartado por ahora (mantenimiento y spam). |
| Editor de correcciones | Cada aplicación recarga todos los recursos (segundos en modpacks grandes): «Guardar» aplica enseguida, pero «Guardar y siguiente» y «Reemplazar…» aplican una sola vez al volver a la lista (o al cerrarse la pantalla). Lo bajado de la comunidad no queda en el caché: cada pasada anota qué usó, con su clave, en `compartidas/usadas-<variante>.json`. |
| Solo comunidad (1.6.0) | Modo sin IA: lo que falta queda en inglés y se anota (`faltan-<variante>.json`) para traducirlo a mano en «Faltan». Sin internet termina con error en vez de dar todo por faltante. La tarjeta del asistente solo se marca como recomendada (≥ 90 %) y nunca cambia la elección sola. El clic en el aviso abre el panel en Conexión, no el editor. |
| Invitar a completar (1.6.0) | El % se muestra como «en español gracias a la comunidad» (cuenta también caché y correcciones: decir «la comunidad tradujo» no sería cierto). En Conexión, «con IA» es el botón principal y «a mano» el secundario (decisión de Luciano). |
| Descartado | Arreglar los cortes de renglón del manual de Actually Additions (es un error de su propio dibujado). |
| Envío a la comunidad | Contenido dentro del árbol del commit, en tandas de ~1 MB (no un blob por archivo), y en un hilo que no depende de la pantalla, con aviso al terminar. 2026-11-17. |
| Publicar 1.7.0 (2026-12-09) | Todo junto (1.6.1 + 26.3 + 1.21.11 + Forge 1.19.2) en vez de una subida por versión nueva: una sola tanda de jars, descripción y release. |
| Capa de interfaz por familia (2026-12-09) | Una carpeta por familia de versiones (`common-modern`, `common-1.21.11`, `common-26`, la de 1.19.2) aunque se repitan archivos chicos, en vez de partirlas en piezas compartidas: más simple de seguir. |
| Glosario oficial (2026-12-09) | Se usa el de Minecraft de la variante, con dos ajustes: «Ore» entra con la palabra oficial («Mineral» en es_ar/es_mx, «Mena» en es_es) y las palabras de una sola con dos significados (`Glossary.AMBIGUOUS`: Lead, Power, Target, Wither, Punch, Flame) no entran solas. Lista corta a mano antes que reglas automáticas. |
| Traducir con el juego cerrado (2026-12-11) | Para la comunidad: se ofrece al salir del juego (y en el panel), sigue en un proceso aparte con el Java del juego y se ve en una ventanita con [Detener]. **El juego prepara** la lista de textos y **el fondo solo traduce** al mismo caché: ve exactamente lo mismo que el juego (KubeJS, resource packs). Descartados: comando de terminal como camino principal (la comunidad no la usa) y leer los jars desde afuera (veía menos textos, mucho más código). Plan en el ROADMAP. |
| Sin instalar el mod | La página arma un paquete de recursos en el navegador con lo de la comunidad (2026-12-17): sirve para versiones sin jar propio y los mods no se suben a ningún lado. Los pedidos van en issues de GitHub con votos 👍, sin servidor propio. |

## Pruebas de modelos locales (2026-10-13)
300 textos reales de OceanBlock, el mismo pedido que hace el mod, en una RX 6700 XT 12 GB:

| Modelo | Correctos | Tiempo |
|---|---|---|
| translategemma:12b | 98 % | 60 min |
| gemma3:12b | 96 % | 61 min |
| qwen3:14b sin razonar | 99,7 % | 60 min (pero deja anglicismos como "items") |
| qwen3:14b razonando | — | 22 textos/min, demasiado lento |

La calibración del minitest local (×0,4) coincide con unos 60 textos/min reales.

## Lecciones
- Los nombres de los modelos en la nube caducan: nunca fijarlos.
- Los modelos que razonan necesitan `reasoning_effort=low` y margen de tokens, o cortan la respuesta.
- Groq (octubre 2026) solo tiene gpt-oss-120b/20b y allam como modelos de chat: no recomendar llama ahí.
- Ollama con poca RAM: llama-server puede comerse varios GB y Minecraft muere por falta de memoria.
  Se arregla con `LLAMA_ARG_CACHE_RAM=0`, `LLAMA_ARG_CTX_CHECKPOINTS=2` y `OLLAMA_CONTEXT_LENGTH=8192`
  (con 4096 los lotes largos se cortan).
- Para probar cupos agotados sin claves reales: una IA falsa en otra máquina de la red local, configurada como
  servicio "personalizado" (si está en 127.0.0.1 cuenta como IA local y no se prueba lo mismo).
- Sin probar todavía: cambio por lentitud y salto a otro servicio (solo pasan con claves reales en la nube).
