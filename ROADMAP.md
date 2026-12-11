# Hoja de ruta hacia la publicación

## 📍 Dónde quedamos (actualizado 2026-12-11)
- **1.7.1 publicada en CurseForge y GitHub (2026-12-10/11)** = 1.7.0 + glosario arreglado + arreglos de la revisión; release `v1.7.1` con tag en `3841bff`. En CurseForge, los **10 jars aprobados y comprobados** (jar, tamaño y versión de cada archivo; la 1.7.0 no se subió allá). Lecciones de la subida: las de 1.21.11 se rechazaron por estar marcadas como 1.21.1; en la fila «NeoForge 1.21.1» se había subido el jar de 1.21.11 (se corrigió la fila a 1.21.11 y se subió el de 1.21.1); a Forge 1.20.1 se le coló la 1.19.2. Por eso `tools/pagina_subida.py` (todos los campos con «Copiar», aviso de una sola versión y comprobar el nombre del jar). Comentario que pidió 26.3, contestado (2026-12-11).
- **Próximo paso: «Traducir con el juego cerrado»** (plan decidido el 2026-12-11, ver la sección de ese nombre). Va **antes** que Fabric 26.4 (decisión de Luciano). Primero la etapa 0: probar si los launchers dejan vivo un proceso lanzado por el juego.
- **Después: Fabric 26.4 como 1.7.1** (decidido 2026-12-11): un solo jar nuevo; los otros 10 no se vuelven a subir. Ojo: pide actualizar Gradle (≥ 9.8) y Loom (1.19.x) en todo el repo; recompilar y probar todos los módulos. Probado el 2026-12-09: el jar de 26.3 no anda en 26.1, 26.2 ni 26.4. **A decidir:** como el modo sin juego se programa antes, el jar de 26.4 saldría de una rama desde el tag `v1.7.1`; quizás es más simple sacar 26.4 dentro de la 1.8.0.
- **1.8.0:** el modo sin juego + los dos arreglos del glosario para todos los jars: que el mod vuelva a traducir una vez los textos del glosario viejo en el caché de cada jugador (ver «Lo ya traducido, arreglado») y que un nombre corto tomado de otra variante use la palabra de *Ore* de la propia (hoy un jugador de es_es recibe «Mineral de…» de es_ar/es_mx en vez de «Mena de…», ver `SharedTranslations.get`).
- **Revisión completa (2026-12-10, `/revisar todo`), arreglos que van en la 1.7.1 (154 tests OK, compilan las 10 versiones; probados en run/ el 2026-12-10):** (1) «Compartir» manda las correcciones de textos que no están en el caché (pestaña «Faltan», modo solo comunidad): el editor anota su inglés en `correcciones-originales.json` y Compartir también baja lo último del repo para esos mods; (2) FTB Quests ya no dobla la barra de `\n` al reescribir `lang/<variante>.snbt` (se arregló en `quote`, sin cambiar el caché); (3, 4, 10) caché, `config.json`, correcciones, pack y registro de fallas se guardan con `JsonFiles.writeAtomic`, y `Config.save()` es `synchronized`; (5) un modpack ya no borra una clave compartida cargada en otro (`Shared.changedKeys`: solo se manda lo que cambió); (6) la marca «confirmado sin cambios» solo con el reintento prendido; (7) los libros de mods excluidos no se traducen ni se cuentan. Probado el (1) en `run/` de 1.20.1 (ver «Próximo paso»).
- **Glosario arreglado (2026-12-09, salió en la 1.7.1; ya en GitHub `main`, 149 tests OK):** el Minecraft oficial dice «Mineral» en es_ar/es_mx y «Mena» en es_es, pero la IA elegía sola en los minerales de mods. Ahora el glosario suma «Ore» con la palabra oficial de la variante (`Glossary.oreWord`, `GlossaryTest`). Además, las palabras oficiales de dos significados (`Glossary.AMBIGUOUS`: Lead, Power, Target, Wither, Punch, Flame) ya no entran solas al glosario: «Lead Ore» salía «Mineral de soga». Probado con translategemma:12b y el prompt real (dos vueltas): «Mineral de plomo», «Potencia de salida»; antes, «Menor de tungsteno» y «Mineral de soga».
- **Lo ya traducido, arreglado (2026-12-09):** 359 textos en el caché es_ar de StaTech y en el repo de la comunidad (commit `dde51b0` en `traductor-es-traducciones`, ya en GitHub). Soga → plomo, Descomposición → Wither (salvo el efecto), poder → energía solo en mods técnicos (AE2, Modern Industrialization, Ad Astra, misiones de StaTech; en los de magia y armas «poder» está bien) y Mena → Mineral en es_ar. Método: retraducir con translategemma rompía los nombres («Menhires», mayúsculas, textos en inglés); lo que anduvo fue la **corrección puntual** con `qwen3.5:9b` (inglés + traducción actual + qué palabra está mal), con un filtro que deshace cualquier otro cambio y el `Validator` del mod; para los nombres cortos con *Ore*, reemplazo directo. Copia del caché anterior en `StaTech Industry/minecraft/traductor_es-cache-es_ar-antes-glosario-20261209-221607/`. Pendiente para la 1.8.0: los jugadores que ya tienen estos errores en su propio caché (que el mod los vuelva a traducir una vez).
- Repo de datos: 15 minerales del Aether de es_mx arreglados («Mineral de hierro de piedra sagrada», «Lapisrrazuli», «sulfuro» → «azufre»). Quedan otros «Sulfur» → «sulfuro» en es_mx (`hybrid_aquatic`, `vanillabackport`, `entity_model_features`); antes de cambiarlos, ver si el Sulfur Cube tiene nombre oficial en las 26.x. A confirmar (sin tocar): un mod con `__` en su id se leería mal del caché (`TranslationCache.loadAll`); no se encontró ninguno real.
- **1.7.0 publicada solo en GitHub (2026-12-09)** = 1.6.1 (compartir rápido y en segundo plano) + **Fabric y NeoForge 26.3** + **Fabric y NeoForge 1.21.11** + **Forge 1.19.2**. Editor probado en 1.20.1 (Ctrl+Enter, Re Pág/Av Pág, barra, ruedita) tras pasar teclas y clics por `Keys`/`BaseScreen`. `mod_version` 1.7.0; CHANGELOG, README y `publicacion/curseforge.md` nombran 26.3, 1.21.11 y Forge 1.19.2; 145 tests OK. Los 10 jars definitivos y las notas en `publicacion/subir-1.7.0/` (salieron de `e621714`). **Release `v1.7.0` creada en GitHub** con el tag en `e621714` (salió antes que CurseForge por un malentendido; se decidió dejarla).
- **Versión anterior: 1.6.0**, en CurseForge y GitHub (release `v1.6.0` con los 5 jars, tag en `ed8cb07`; 1.371 descargas al 2026-11-17). La 1.5.0 no se subió; la 1.6.1 no salió sola (va dentro de la 1.7.0). La release y el tag `v1.6.1` se crearon y se borraron el 2026-11-17.
- Otros candidatos: cada 26.x necesita su propio jar (ver «Versiones de Minecraft por sumar»).
- **1.6.0: modo "solo comunidad"** (sin IA ni claves): tercera tarjeta en el asistente con el % de cobertura; la pasada nunca llama a la IA y anota lo que falta en `compartidas/faltan-<variante>.json`; pestaña **Faltan** en el editor; Conexión → «Modo», con «Traducir lo que falta con IA» (ancho, principal) y «Traducir a mano» (angosto). El % en español gracias a la comunidad (`TranslationJob.coveredPct`) en el aviso, el recuadro del menú y Conexión. Ruedita de espera con segundos (`UiKit.spinner`/`loading`/`elapsed`) en todas las esperas. El asistente retiene el modo hasta «Empezar» (`Config.holdMode`).
- **Probada en el juego** en Fabric 1.19.2, 1.20.1 y 1.21.1 (modo comunidad; `ollama ps` vacío en las pasadas). NeoForge 1.21.1 y Forge 1.20.1 solo compiladas (comparten las pantallas). Sin ver: los arreglos 1 (sin internet), 4 y 9 de la revisión. Los `run/` quedaron normales; el de 1.20.1 tiene dos correcciones de prueba.
- Traducciones de la comunidad (1.3.0–1.4.1): repo de datos `luchomart/traductor-es-traducciones` (local en `../traductor-es-traducciones/`, CC BY-NC-SA; 350 archivos es_ar de StaTech + Valhelsia). El mod baja solo lo de los mods instalados (de a 6, con barra) y lo usa en este orden: correcciones → comunidad revisada → caché propio → comunidad IA → IA. Herramientas → Compartir… manda lo nuevo como PR (device flow; OAuth App "Traductor ES" en la cuenta luchomart, Client ID en `GitHubShare`) o exporta una carpeta. Probado en las 5 versiones y con envíos reales (PR #1 y #2 de prueba, cerrados).
- **Aportes aceptados (2026-11-16/17):** PR #3 (8.342 textos es_mx, 29 mods) y PR #4 (12.382 es_mx, 219 mods), con el control en verde. `index.json` se rehace solo. La copia local `../traductor-es-traducciones` está al día (`git pull` del 2026-12-09, con el #4). Las ramas de los PR #3 y #4 siguen en el repo (se pueden borrar). La descripción de CurseForge invita a pedir otras versiones o loaders en los comentarios (ya pegada en CurseForge).
- El `run/` de 1.20.1 tiene en `enviados.json` las 111 traducciones del PR #6 de prueba (no las vuelve a ofrecer).
- Revisar aportes: en cada PR, "Approve and run" (solo corre el control: formato y marcadores, no ortografía), mirar el diff y recién ahí "Merge". `index.json` se rehace solo.
- Opcionales: ajustar "texto corto" para otras variantes (≤40 caracteres sin punto final) cuando haya datos; tag `v1.1.0` en `784f1ce`.
- Misiones y libros en 1.20.1: a la espera de un modpack real que lo necesite. Atender reportes.

Publicación: **CurseForge + GitHub**, declarando que el mod se hizo con ayuda de IA.
(Modrinth no permite proyectos con código mayormente generado por IA desde agosto de 2026.)

## Traducir con el juego cerrado (plan del 2026-12-11, para la 1.8.0)
Objetivo: dejar un modpack traduciéndose y cerrar Minecraft (irse a trabajar, jugar otra cosa). **Para la comunidad, no solo para Luciano**: tiene que ser un botón, sin terminal ni instalar nada (la mayoría usa Windows con la app de CurseForge o el launcher oficial, que traen su propio Java escondido: ni el doble clic en un `.jar` es seguro).

**Diseño elegido:**
- En el panel del mod (y en el aviso de «Traduciendo…»): botón **«Seguir con el juego cerrado»**. Lanza un proceso aparte con **el mismo Java del juego** (`ProcessHandle.current().info().command()`) y el jar del propio mod en el classpath (más el de Gson, que se encuentra con `Gson.class.getProtectionDomain()`).
- Ese proceso hace la misma pasada que el juego (mismo motor, glosario, validador, cupos, comunidad) y guarda en el **mismo caché**. Al abrir el modpack otra vez: si terminó, el pack se arma al instante sin pedirle nada a la IA y se muestra el resumen; si sigue, el mod avisa «Traduciendo de fondo: N %» y no toca el caché.
- El mismo programa se puede correr a mano (`java -cp … --instancia <carpeta>`) para servidores o quien use la terminal: sale gratis, pero no es el camino principal.
- Antes de lanzar, si la IA es local, avisar que jugar otra cosa a la vez compite por la placa de video.
- No cubre lo que se genera al cargar el juego (KubeJS, CraftTweaker, fichas de REI): lo completa la pasada normal al abrir.

**Cómo se arma por dentro:**
- El proceso de fondo **no puede cargar ninguna clase de `net.minecraft`, del loader ni el `Platform` de cada módulo**. Su punto de entrada vive en `common/` (por ejemplo `Background.main`) y recibe por argumentos lo que hoy da `Platform`: carpeta de la instancia, de config, `PACK_FORMAT`, `readsDataBooks`, `readsOldQuests`, variante.
- `Config.DIR` y `FtbQuests` usan `Platform.configDir()`: pasar a un valor que fija o el `Platform` del juego o `Background.main` (una clase chica, p. ej. `Env`).
- Una «fuente de archivos» con dos versiones para `LangScanner`, `Books` y `TranslationJob`: la del juego (`ResourceManager`, como ahora) y una que abre los jars de `mods/` (como ya hace `Books.readJarBooks`). Ojo con el orden de prioridad de los packs y con los resource packs activos de la instancia.
- Los 3 avisos (toasts) de `TranslationJob` pasan por un gancho: en el juego, toast; afuera, una línea en el registro.
- Traducciones oficiales de Minecraft (para no traducir lo vanilla y armar el glosario): el juego las tiene; afuera se leen de los assets del launcher. Más simple: que el juego las deje guardadas al lanzar el proceso (archivo en la carpeta del mod), así no hay que buscar el launcher.
- Archivo de bloqueo con el PID y el avance (`fondo.json` en la carpeta del mod): el juego lo lee al abrir; si el PID ya no existe, lo da por muerto. `JsonFiles.writeAtomic` para el avance.
- Registro propio (`fondo.log`) para diagnosticar sin el juego.

**Forma de trabajar (etapas, cada una probada antes de seguir):**
0. [ ] **Prueba de launchers** (antes de programar nada en serio): un mod de prueba mínimo que lance un proceso hijo que escriba un archivo cada 10 s, y ver si sobrevive al cerrar el juego en Prism y el launcher oficial (Linux); en Windows (app de CurseForge, launcher oficial), pedir ayuda a la comunidad o probar en una máquina virtual. Si algún launcher lo mata, buscar la salida (p. ej. lanzarlo desacoplado) antes de seguir.
1. [ ] Separar en `common/` lo que depende del juego (fuente de archivos, avisos, `Env`) **sin cambiar el comportamiento**: tests + dos pasadas en `run/` en una 26.x, una 1.21.x y 1.19.2.
2. [ ] `Background.main`: traducir una instancia por argumentos. Prueba: traducir `run/` con el cliente cerrado, después abrirlo y comprobar que no le manda nada a la IA (`ollama ps` vacío, 0 textos nuevos). Comparar el pack con el que arma el juego.
3. [ ] El botón en el panel, el bloqueo y el aviso al abrir (terminado / sigue / murió). Probar cerrar el juego a mitad de pasada y reabrir con el proceso todavía andando.
4. [ ] Probar en los 11 jars (Forge/NeoForge: confirmar que las clases de `common/` quedan accesibles en el jar del mod) y en StaTech de verdad. Después README, Guía, `publicacion/curseforge.md`.

## Versiones de Minecraft por sumar (lista del 2026-12-09)
Por qué: un comentario en CurseForge pidió «26.3 or newer». Hoy hay jars para Fabric 1.19.2, 1.20.1 y 1.21.1, Forge 1.20.1 y NeoForge 1.21.1.
Contexto: desde 2026 Mojang numera por año (26.1 en marzo, 26.2, 26.3 el 2026-09-15). Las 26.x piden **Java 25** (acá solo hay 21: instalar `jdk25-openjdk`) y no vienen ofuscadas (sin mappings). Ningún mod de 1.21.11 o anterior funciona en 26.1 (según la documentación de Fabric).

Por prioridad:
1. [x] **Fabric 26.3** (2026-12-09): módulo `fabric-26.3/` + capa `common-26/`. Loom 1.15.5 alcanzó (plugin `net.fabricmc.fabric-loom`, sin mappings ni `mod*`); Gradle corre con Java 25 (`gradle/gradle-daemon-jvm.properties`). Probado en `run/` con Ollama: tres pasadas (508 textos → 2 → 0), aviso de la esquina, panel, ruedita, editor (Ctrl+Enter, Re Pág/Av Pág, barra) y Mod Menu.
   - Lo que cambió en 26.x: `GuiGraphics` → `GuiGraphicsExtractor` (`render*` → `extract*`), `ResourceLocation` → `Identifier`, `setScreen`/`screen`/`overlay`/toasts/chat pasaron a `Minecraft.gui`, `Util` → `net.minecraft.util.Util` y enlaces con `Blaze3D.openUri`. Teclas y mouse dejaron GLFW: **el clic izquierdo es 1** y los códigos de teclas son otros (Enter 40, Re Pág 75, Ctrl 192). `pack.mcmeta` lleva `min_format`/`max_format` (formato 97).
   - En `common/`, lo que cambia entre versiones pasa por `Mc`, `Keys`, `Widgets` y los ganchos `onKey`/`onMouseDown`/`onMouseDrag`/`onMouseUp` de `BaseScreen`.
   - En 26.x `EditBox` no tiene filtro: los campos numéricos aceptan letras y se validan al leerlos. El aviso (toast) es de una línea (ya no hay `SystemToast.multiline`): mirar si un texto largo se ve bien.
   - **El jar de 26.3 no anda en otras 26.x** (probado 2026-12-09 con el jar compilado en clientes de Fabric 26.1.2, 26.2 y 26.4): en 26.1 la pantalla, el overlay y los avisos siguen en `Minecraft` (no en `Minecraft.gui`); en 26.2 falta `ResourceManager.Selector`; en 26.4 cambió el evento de dibujo de Fabric API (`afterExtract`). Cada 26.x es un módulo aparte, como 1.21.11; el rango `~26.3` es el correcto.
   - Para probar en otra versión sin módulo: un proyecto Gradle aparte que solo levante el cliente (Loom con `-Pmc`/`-Papi`) y el jar en `run-<versión>/mods/` (las 26.x no están ofuscadas). Fabric 26.4 pide Loom 1.19.x, que pide Gradle ≥ 9.8 (el repo usa 9.2.1), y el repo de Mojang `https://libraries.minecraft.net/`.
   - El formato de pack se puede leer del juego: `SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES).major()` (26.1.2 = 84, 26.2 = 88, 26.3 = 97, 26.4 = 104).
2. [x] **NeoForge 26.3** (2026-12-09): módulo `neoforge-26.3/` (NeoForge 26.3.0.119, ModDevGradle 2.0.148, Java 25, sin parchment) con `common-26/` y el `BaseScreen` de Fabric 26.3. Probado en `run/` con Ollama: dos pasadas (489 textos → 0, 612 del caché, oficiales sin cambios), aviso, botón Config, editor e ícono.
   - Cambios respecto de 1.21.1: el pack con `PathPackResources.PathResourcesSupplier` (ya no está `BuiltInPackSource.fromName`); `ScreenEvent.MouseButtonPressed.getButton()` da 1 para el izquierdo (restar `InputConstants.MOUSE_BUTTON_LEFT`); en `neoforge.mods.toml`, `logoFile` es obsoleto y muestra un cartel al abrir: `iconFile` + `iconBlur=false` (el ícono es cuadrado).
   - Minecraft 26.4 ya salió: NeoForge 26.4 está en beta (`26.4.0.x-beta`) al 2026-12-09. Fabric 26.3 y NeoForge 26.3 solo aceptan 26.3.x.
3. [x] **1.21.11 (Fabric y NeoForge)** (2026-12-09): módulos `fabric-1.21.11/` (Fabric API 0.141.7, mappings de Mojang, Mod Menu 17.0.1 en `run/mods/`) y `neoforge-1.21.11/` (NeoForge 21.11.48, sin parchment), Java 21, pack formato 75 (`min_format`/`max_format`). Capa nueva `common-1.21.11/`: copia de `common-26/` con `GuiGraphics`/`renderContents`/`drawString`, la pantalla y el chat en `Minecraft` y `net.minecraft.util.Util`. `Keys` y el `BaseScreen` de 26.x sirven tal cual: `InputConstants` da los códigos de GLFW y `MOUSE_BUTTON_LEFT` = 0. Probadas en `run/` con Ollama: dos pasadas cada una (Fabric 466 → 0; NeoForge 563 → 0), aviso, panel, editor y botón de configuración.
4. [x] **Forge 1.19.2** (2026-12-09): módulo `forge-1.19.2/` (Forge 43.5.0, ModDevGradle legacyforge como 1.20.1, que soporta de 1.17 a 1.20.1; Java 17, pack formato 9). La capa de interfaz de `fabric-1.19.2/` pasó a `common-1.19.2/`, compartida por los dos loaders (no usaba nada de Fabric). Probado en `run/` con Ollama: dos pasadas (10 textos → 0, 14 del caché, oficiales 5855 sin cambios), aviso, panel de Config y editor.
   - Cambios respecto de Forge 1.20.1: el pack con `FolderPackResources` + `Pack.create` (como Fabric 1.19.2), y el `PackConstructor` de Forge lleva un `boolean hidden` al final; `ScreenEvent.Render.Post.getPoseStack()`. Sin los mixins de FTB Quests viejo y REI (solo Fabric 1.19.2).
5. [ ] **Fabric 26.4** (como 1.7.1, después del modo sin juego): módulo nuevo como `fabric-26.3/` (Fabric API 0.169.3+26.4, formato de pack 104). Pide Loom 1.19.x y Gradle ≥ 9.8: actualizar Gradle en todo el repo y recompilar y probar todos los módulos. NeoForge 26.4, cuando salga la estable (al 2026-12-09, `26.4.0.4-beta`). 26.1 y 26.2, solo si alguien las pide.
- Descartadas por ahora: 1.12.2 (RLCraft; demasiado vieja, otra base entera) y NeoForge 1.20.1 (el jar de Forge 1.20.1 suele servir; confirmar si alguien lo pide).
- Antes de arrancar: confirmar en fabricmc.net y neoforged.net las versiones estables y cuál de las 26.x tiene más mods.

## 1.6.0: solo comunidad (hecha 2026-11-12)
Objetivo: que quien tiene un modpack ya cubierto por la comunidad no tenga que conectar Ollama ni una clave, y que pueda completar lo que falta.
- [x] Asistente, paso 1: opción "Usar solo las traducciones de la comunidad (sin IA, sin claves)", recomendada si cubre ≥ 90 % del modpack; con menos, se ofrece igual avisando que lo que falte queda en inglés. Elegirla saltea la comprobación de la IA (paso 2).
- [x] Traducción en ese modo: nunca llama a una IA ni elige modelo; usa comunidad, caché y correcciones. El informe y el aviso dicen cuánto quedó en inglés.
- [x] Configuración: "Modo: solo comunidad" y un botón "Completar con IA" para configurar una más adelante.
- [x] Editor: pestaña "Faltan" con lo que quedó sin traducir (la pasada lo anota, como `usadas`), para traducirlo a mano con «Guardar y siguiente».
- [x] Invitar a completar el 100 %: el aviso de fin de pasada lleva al editor; lo corregido sale como revisado en Herramientas → Compartir.
- Archivos: `Config`, `WizardScreen`, `TranslationJob`, `ConfigScreen`, el panel y `CorrectionScreen`; después README, Guía y CurseForge.

## 1.5.0: editor de correcciones (2026-11-12)
- [x] Lista con scroll (ruedita, barra, Re Pág/Av Pág; `onScroll` en los 5 `BaseScreen`) y filas con origen (IA, Comunidad, ★ Tuya) y mod
- [x] Filtros: Todo · Sin corregir · Corregidas · Dudosas · Comunidad, y selector de mod
- [x] «Guardar y siguiente» (Ctrl+Enter), aplicando todo junto al volver a la lista
- [x] Lo de la comunidad en el editor (`CommunityUsed`, anotado en cada pasada)
- [x] «Reemplazar…» (`BulkReplace` + `ReplaceScreen`), con vista previa
- [x] Asistente: baja la comunidad antes de estimar y la descuenta (`Estimator`)

## Idea para 1.3.0: traducciones compartidas (después de publicar 1.2.0)
Objetivo: que la gente **descargue** lo que otro ya tradujo para ahorrar cupo y tiempo (colaborar corrigiendo es secundario).
- Plan elegido: repo público en GitHub con las traducciones **por mod** (no por modpack), con el texto en inglés como clave para que sirvan aunque el mod se actualice. Misiones y fichas de REI, por modpack.
- El mod las baja antes de usar la IA, con una opción visible y apagable (avisarlo en CurseForge). Se aportan por pull request; el repo arranca con lo ya traducido (StaTech, packs de prueba, correcciones).
- Marcar las revisadas por una persona y darles prioridad.
- Subir desde el juego (servidor propio, moderación) solo si la comunidad lo pide.
- Precedente: CFPA "Minecraft Mod Language Package" (comunidad china, repo de GitHub + resource pack).
- Decidido (2026-11-12):
  - Formato: `es_ar/<archivo del caché>.json` = `{"revisadas": {inglés: español}, "ia": {...}}` + `index.json` con hash por archivo. Libros sí; misiones y REI no.
  - La variante sale sola de la carpeta del caché (nadie la declara); el CI rechaza variantes desconocidas.
  - Prioridad en el mod: correcciones → compartidas revisadas → caché propio → compartidas de la IA → IA.
  - Sin archivo de tu variante: usar otra variante solo para textos cortos (nombres); los largos van a la IA (voseo/tú).
  - Bajar solo los archivos de los mods instalados y solo si cambió el hash; guardarlas en `compartidas/`, aparte del caché. Si GitHub falla, seguir con la IA.
  - Licencia del repo de datos: CC BY-NC-SA 4.0 (como CFPA); herramientas MIT.
- [x] Etapa 1: `tools/compartir.py` + repo de datos local con validador y CI
- [x] Subir el repo a GitHub: https://github.com/luchomart/traductor-es-traducciones (CI en verde)
- [x] Etapa 2: descarga y uso en el mod (`SharedTranslations.java`, `TranslationJob`, `Config`, `ConfigScreen`, tests)
- [x] Etapa 3: README, CurseForge y Guía

## Fase 1: robustez y tests
- [x] Reintentos con espera ante errores pasajeros (Ollama reiniciado, 429, 5xx, timeouts) en vez de cancelar
- [x] Arrancar la traducción si se cambia el idioma a español durante la sesión
- [x] Recargar textos automáticamente al volver al menú si terminó mientras se jugaba
- [x] Forzar HTTP/1.1
- [x] Blindar el escaneo frente a recargas de recursos simultáneas
- [x] Mensajes del panel en varias líneas
- [x] Tests automáticos: Validator, Masker, LlmClient (lectura de JSON, URL)

## Fase 2: más público
- [x] Proteger el _resaltado_ de Create en tooltips (encontrado al probar)
- [x] Destino según el español elegido en el juego (es_es, es_mx, es_ar, es_cl, es_uy, es_ve, es_ec)
- [x] Presets de IA: Ollama, LM Studio, Gemini, OpenRouter, Groq; manejo de límites de peticiones
- [x] Peticiones simultáneas (configurable)
- [x] "Probar conexión" lista los modelos instalados y avisa si el configurado no existe
- [x] Exportar el pack como .zip
- [x] Mensajes de error entendibles y botón Conseguir clave / Descargar (encontrado al probar)
- [x] Elección automática del modelo en la nube, tope de respuesta (max_tokens) y cambio solo si el servicio retira el modelo (encontrado al probar con claves reales)

## Pendientes chicos (para la etapa visual)
- [x] Filtrar modelos raros de la lista de Gemini (antigravity, deep-research, música, voz…; los preview van al final y nunca se eligen solos)
- [x] Mostrar en el log los reintentos de Probar conexión (panel y asistente)
- [ ] Probar una traducción completa con un servicio en la nube

## Etapa visual
- [x] Maquetas para elegir: https://claude.ai/artifact/5EXWcX5416X7ArPw8Ua8S3
- Elegido: panel A (pestañas) con botón Guía visible arriba · progreso B (aviso en la esquina) ·
  asistente de 3 pasos que aparece la primera vez y cada vez que algo no está listo · guía A (índice lateral)
- [x] Base visual común (paneles, barra, ícono, pestañas) para las dos versiones
- [x] Panel con pestañas
- [x] Progreso como aviso en la esquina
- [x] Asistente
- [x] Guía con índice
- [ ] Probar todo en el juego (las dos versiones)

## Fase 3: Fabric
- [x] Fabric 1.20.1 (Loom 1.15, nombres de Mojang, mixin para el pack, Mod Menu opcional)
- [x] Fabric 1.21.1
- [x] Probar en el juego con un modpack de Fabric (1.21.1: Farmer's Delight, JEI, Mod Menu)
- [x] Fabric 1.19.2: compila y arranca en un cliente de desarrollo (asistente y pack)
- [x] Fabric 1.19.2: panel, tooltips, hints y editor probados en cliente de desarrollo; traducción real en StaTech Industry
- [x] Regresión tras el refactor: panel abierto en Fabric 1.20.1 y 1.21.1, Forge 1.20.1 y NeoForge 1.21.1
- [x] Fabric 1.19.2: Alt sobre un objeto traducido, probado en StaTech con el jar corregido (se declara solo 1.19.2; 1.19.1 no se probó)
- [x] "Última traducción" (Herramientas): un informe largo se sale de la tarjeta y pisa el botón (arreglo escrito: corta con «…»; falta compilar y verlo en el juego)

## Fase 4: FTB Quests
- [x] Traducir misiones (formato con archivos de idioma, FTB Quests 2101+): conserva el español oficial y agrega lo que falta
- [x] Probar en el juego (OceanBlock: 17 textos que faltaban en el español oficial, 0 fallidos)
- [x] Formato viejo (textos dentro de los capítulos), solo Fabric 1.19.2: en memoria, sin tocar el modpack. Probado en cliente de desarrollo con el capítulo `welcome` de StaTech
- [x] Formato viejo: StaTech completa (2.936 textos aplicados)
- [x] Formato viejo: editar una misión guarda el inglés (`FtbQuestsEditMixin`), probado en cliente de desarrollo
- [ ] Formato viejo: llevarlo a otras versiones si aparece un caso (revisar 1.20.1)
- [ ] Fabric Loader 0.14: probar el jar final en un modpack real (en desarrollo anda con 0.14.25)

## Extras
- [x] Libros de Patchouli en `data/`, solo Fabric 1.19.2 (`PatchouliContentMixin`): probado en cliente de desarrollo con Extended Drawers (16 de 16 archivos entregados)
- [x] Libros en `data/`: abrirlos en StaTech (Runic Grimoire, Spectrum)
- [ ] Libros en `data/` en las otras versiones, si aparece un caso
- [x] Editor de correcciones dentro del juego (buscador + editor; /traductor corregir)
- [x] Ver el texto original manteniendo Alt
- [ ] Forge 1.19.2

## Publicación
- [x] Nombre en inglés para CurseForge, descripción en inglés primero
- [x] Ícono 400×400 hecho por el autor
- [x] Changelog, esquema de versiones, repositorio en GitHub
- [x] Subido a CurseForge (v1.0.0)
