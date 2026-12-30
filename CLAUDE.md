# Traductor ES

Mod de Minecraft que traduce al español (variante del juego: es_es, es_mx, es_ar...) los textos de los mods,
libros (Patchouli, Mantle, Citadel, IE, GuideME) y FTB Quests, con IA local (Ollama, LM Studio) o en la nube
(Gemini, Groq, OpenRouter). Repo **público**: https://github.com/luchomart/traductor-es (MIT, por luchomart).

**Antes de trabajar, leé `ROADMAP.md` ("Dónde quedamos" arriba).** Decisiones y lecciones: `PROYECTO.md`.
Para jugadores: `README.md`. Textos de CurseForge: `publicacion/curseforge.md`.

## Estructura
- `common/`: toda la lógica (motor, validador, Masker, glosario, caché, libros, FTB Quests, interfaz). Tests en `common/src/test`.
- `common-modern/`: capa para 1.20 a 1.21.1 (`Gfx`, `Widgets`, `CustomButton`, `TextCompat`, `Mc`, `Keys`). `common-1.21.11/`: la misma capa para 1.21.11 (eventos de teclado y mouse y pose 2D como las 26.x, pero `GuiGraphics` y la pantalla en `Minecraft`). `common-26/`: para las 26.x. `common-1.19.2/`: para 1.19.2 (Forge y Fabric; sin `GuiGraphics`, con `PoseStack`). En `common/` usar esa capa, nunca `GuiGraphics`, `Button.builder`, `ResourceLocation`, `Util`, `minecraft.setScreen`/`.screen` ni números de teclas o botones (en 26.x el clic izquierdo es 1 y las teclas no son las de GLFW). Teclas y clics, con los ganchos `onKey`/`onMouseDown`… de `BaseScreen`. Un método nuevo de la capa va en las cuatro: `common-modern`, `common-1.21.11`, `common-26` y `common-1.19.2`.
- `neoforge-1.21.1/`, `neoforge-1.21.11/`, `neoforge-26.3/` (Java 25, sin parchment), `forge-1.20.1/` y `forge-1.19.2/` (ModDevGradle legacyforge; Forge 43.5.0 en 1.19.2), `fabric-1.21.1/`, `fabric-1.21.11/`, `fabric-1.20.1/`, `fabric-1.19.2/` (Loom; con los mixins de FTB Quests viejo y REI, que Forge 1.19.2 no tiene), `fabric-26.3/` (plugin `net.fabricmc.fabric-loom`, sin mappings, Java 25):
  solo `Platform`, registro del pack y eventos. En Fabric el pack entra con un mixin (`PackRepositoryMixin`).

## Comandos
- Compilar todo: `./gradlew build` → jars en `*/build/libs/`. Versión en `mod_version` de `gradle.properties`.
  Gradle corre con Java 25 (lo pide `fabric-26.3`; lo elige solo por `gradle/gradle-daemon-jvm.properties`); cada módulo compila con su Java.
- Cliente de desarrollo: `./gradlew :fabric-1.20.1:runClient` (config de prueba en `fabric-1.20.1/run/`, ignorada por git).
- Archivos para CurseForge: `publicacion/subir-X.Y.Z/` (ignorada por git).
- Página para subir a CurseForge sin escribir nada: `python3 tools/pagina_subida.py X.Y.Z` → `publicacion/subir-X.Y.Z/copiar.html` (abrirla con `xdg-open`). Una tarjeta por jar con todos los campos y botones «Copiar»; lee `changelog.md` y `respuesta.txt` (opcional) de esa carpeta. Usarla siempre: Luciano no escribe nada a mano.
- Comprobar lo subido a CurseForge: `curl -s -A "Mozilla/5.0" "https://www.curseforge.com/api/v1/mods/1744223/files?pageSize=30&sort=dateCreated&sortDescending=true"` (al día; `status` 4 = aprobado) y comparar `fileName`, `fileLength` y `gameVersions` con los jars locales. cfwidget tarda horas en actualizarse.

## Instalar en un modpack para probar
Instancia de Prism en `~/.local/share/PrismLauncher/instances/`: StaTech Industry = Fabric 1.19.2, carpeta `minecraft/` sin punto. Copiar el jar desde `build/libs`.
Para las otras versiones no hay instancia: se prueban en `run/`.
- **Nunca reemplazar el jar de una instancia con el juego abierto**: crashea con NoClassDefFoundError y parece un bug del mod.
  Ver cuáles están abiertas con `ps -eo comm,args | awk '$1=="java"' | grep -o "instances/[^/]*/" | sort -u`
  y copiar solo en las que no aparecen; si no, pedir que reinicie.
- No abrir una instancia para probar: con "Al abrir el juego" traduce sola y gasta cupo real. Probar en `run/` con `shareKeys: false` y Ollama.
- **Nunca `pkill -f <patrón>`**: puede matar mi propia shell, que tiene el patrón en su línea de comandos.

## Reglas
- Las claves de API van solo en `~/.traductor_es` ("Claves compartidas"), nunca en `config.json` (viaja al exportar modpacks).
- No fijar nombres de modelos en la nube: caducan. Se eligen solos (ModelPicker).
- Probar con IA falsa cuando haga falta simular cupos o errores; no gastar ni tocar las claves reales.
- Los tests no tienen Minecraft en el classpath: la lógica testeable va separada de lo que usa `net.minecraft`.
- No leer `record` con Gson por reflexión: 1.19.2 trae Gson 2.8.9 y falla al ejecutar, no al compilar (los tests usan 2.11).
- Al portar: el pack tiene que informar `PackWriter.PACK_ID` como nombre (`sourcePackId`). Si no, sus traducciones parecen oficiales y se pierden en la pasada siguiente. Probar siempre **dos pasadas** seguidas.
- No compilar con un modpack abierto: la RAM queda justa (1,4 GB libres con StaTech) y el sistema podría cerrar el juego.
- `unzip` no está instalado: inspeccionar jars con `bsdtar` o `zipfile` de Python, y sin esconder errores con `2>/dev/null`.
- Repo público: commits con el email noreply (ya configurado). Nada personal en el repo.
- Antes de una prueba real en `run/`, mirar el caché: puede tener traducciones de la IA falsa y entonces no se le manda nada a la IA (moverlo aparte).
- En mixins `@Pseudo` sobre mods opcionales (REI, FTB Quests) no usar `@Shadow`: si el campo cambia de nombre, crashea; leerlo por reflexión.
- Repo de datos de la comunidad en `../traductor-es-traducciones/` (se carga con `tools/compartir.py`, se valida con `herramientas/validar.py`).
  El formato de sus JSON lo escriben Python (`json.dumps(indent=1, ensure_ascii=False)`) y `CommunityExport.toJson`: si cambia uno, cambiar el otro.
- Para ver la descarga de la comunidad en una prueba, mover `compartidas/` aparte (si está al día no baja nada).
- Cerrar un cliente de `run/` desde un script: matar solo el `java` cuyo `/proc/<pid>/cwd` es ese `run/`.
- Ruedita del mouse en pantallas de `common/`: sobreescribir `onScroll` de `BaseScreen`, no `mouseScrolled` (su firma cambia en 1.21).
- Lo que se testea no puede usar `TraductorES.LOG`: en los tests no está NeoForge y falla con NoClassDefFoundError.
- Archivos que pueden escribir dos hilos a la vez: `JsonFiles.writeAtomic` (`Files.move` con REPLACE_EXISTING borra el destino antes de renombrar y falla con NoSuchFileException).
- No compilar con el cliente de `run/` abierto: lee las clases de `build/` y puede crashear (como al reemplazar un jar).
- Probar el modo solo comunidad en `run/`: apartar `cache/` (Mod Menu tiene traducciones en la comunidad, así hay % y faltantes) y comprobar con `ollama ps` que no se cargó ningún modelo.
- Subir a CurseForge arrastrando los jars desde Dolphin y mirar que el nombre tenga la versión nueva: el selector abre la carpeta anterior y CurseForge los rechaza como "duplicate".
- Al devolver un `run/` de prueba puede haber un `cache/` nuevo (misiones recuperadas de los archivos de FTB Quests): compararlo con el apartado antes de pisarlo.
- Para ver la escala de interfaz 4 en `run/`, maximizar la ventana (con 854×480 llega a 3).
- Al publicar una versión, además de los jars: pegar `publicacion/curseforge.md` en la descripción de CurseForge (no se actualiza sola; sin el comentario de arriba: `sed '1,/^-->$/d' publicacion/curseforge.md | wl-copy`, editor en modo Markdown; para comprobar que quedó, `https://api.cfwidget.com/1744223`, que tarda horas: la web de CurseForge bloquea a `curl`) y hacer la release de GitHub con el tag en el commit del que salieron los jars y las notas en `publicacion/subir-X.Y.Z/notas-github.md`.
- Aviso de versión nueva en el juego (desde la 1.8.0): con los jars ya aprobados en CurseForge, `python3 tools/aviso_version.py X.Y.Z "novedad corta"` y commit + push de `version.json` en `../traductor-es-traducciones`. Último paso de cada publicación: sin eso nadie se entera.
- Clics y capturas en el cliente de `run/` desde un script: `xdotool windowactivate` primero (sin foco no llega el mouse); `click --window` cae corrido: mover el mouse a coordenadas de pantalla (posición de la ventana + punto) o usar Tab/Enter; F2 para la captura (queda en `run/screenshots`).
- Las 26.x corren nativas en Wayland y `xdotool` no ve la ventana: activarla con un script de KWin (`qdbus6 org.kde.KWin /Scripting …loadScript` con `workspace.activeWindow = w` buscando por `pid`) y capturar con `spectacle -b -n -a -o archivo.png`.
- Aceptar a mano un aporte «para revisar»: no usar «Merge» de GitHub (entrarían los «Mena» y demás descartes). Importar `revisar_aportes` desde `herramientas/`, `revisar("HEAD", sha)`, dejar pasar solo los frenos revisados, `aceptar()`, cambiar el mensaje con `git commit --amend` (conserva el PR como padre: GitHub lo da por unido) y push.
- Aportes de la comunidad: los revisa el robot `../traductor-es-traducciones/herramientas/revisar_aportes.py` (sin opciones muestra qué haría, sin tocar nada). Si cambia una regla, correr `python3 -m unittest discover -s herramientas` en ese repo.
- Tests: `./gradlew :neoforge-1.21.1:test` (no hay proyecto `common`); resultados en `neoforge-1.21.1/build/test-results/test/`.
- Probar `GitHubShare` contra GitHub real sin el juego: un main en el paquete `com.luchomart.traductores` con classpath `neoforge-1.21.1/build/classes/java/main` + gson. Camino con fork: cuenta `luchomartnvl1-lang`, device flow en dos pasos (pedir código → Luciano autoriza → esperar). Cerrar los PR de prueba.
- No crear release ni tag de GitHub hasta que Luciano confirme que se publica (a veces junta versiones). Título: «Traductor ES X.Y.Z». `gh release create --target` pide el hash completo (`git rev-parse`), no el corto.
- Nombres nuevos de Minecraft 26.x: `javap -cp ~/.gradle/caches/fabric-loom/26.3/minecraft-merged.jar <clase>` (Java 25 en `/usr/lib/jvm/java-25-openjdk`). El `run/` de 26.3 tiene Mod Menu 21.0.2 en `mods/` (bajado de Modrinth).
- Versión nueva: armar su `run/` copiando `config.json` (Ollama, `shareKeys: false`) y `options.txt` (`es_es`) de `fabric-26.3/run/`; con el caché vacío la primera pasada traduce de verdad.
- `javap` de versiones con mappings de Mojang (1.21.x): usar `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged/<versión>-loom.mappings…jar`, no el `-intermediary`.
- NeoForge 26.x: en `neoforge.mods.toml` va `iconFile`/`iconBlur`; con `logoFile` sale un cartel al abrir que frena el juego antes del menú (y la pasada automática no arranca).
- Probar cómo traduce la IA sin el juego: un main en el paquete `com.luchomart.traductores` que arme `Glossary.addVanilla` + `Prompts.withGlossary` con los idiomas oficiales (`en_us` del jar de Loom con `bsdtar -xOf … assets/minecraft/lang/en_us.json`; `es_*` en `~/.local/share/PrismLauncher/assets`, por hash de `indexes/5.json`) y mandarlo a Ollama como `LlmClient` (JSON clave→texto). Hacer dos vueltas.
- Al esperar el log de `run/`, no buscar «Error»: el narrador siempre falla en desarrollo («Error while loading the narrator»).
- Arreglar un término en traducciones ya hechas (caché o comunidad): no retraducir con translategemma (rompe nombres y voseo); corrección puntual con `qwen3.5:9b` (inglés + traducción + qué palabra está mal), filtrar los cambios ajenos a esa palabra y pasar el `Validator`.
- Página de la comunidad (`../traductor-es-traducciones/pagina/`): verla con `python3 herramientas/ranking.py _sitio` y `python3 -m http.server` dentro de `_sitio/`; pruebas del paquete con `node --test herramientas/test_paquete.mjs` (con la carpeta corre 0 pruebas). Un push a `main` que toque `pagina/` o `es_*/` la publica: mostrársela antes a Luciano.
- Al probar cambios de la página, el navegador guarda el CSS y JS viejos (`http.server` no manda `Cache-Control`): recargar con Ctrl+Shift+R o servir con `no-store` antes de creer que un cambio no anda. Muchas recargas seguidas agotan la API de GitHub (403 en los pedidos, se va solo).
- Nombres reales de los mods en la página: `python3 herramientas/nombres.py ~/.local/share/PrismLauncher/instances` (en el repo de traducciones) al sumar un modpack.
