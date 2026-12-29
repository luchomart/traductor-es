# Changelog

## 1.8.0

**English**
- **FTB Quests in big modpacks (ATM10, ATM10 To the Sky…).** Some modpacks ship a "Spanish" quest file that is mostly English copied as-is: the mod took it as an official translation and left those quests in English. Now they get translated. Quests split by chapter (FTB Quests Lang Splitter, as in ATM10) are read from the first run, even before you enter a world in a freshly installed modpack. The modpack's own Spanish is kept exactly as it was, so that mod no longer overwrites the translations. What you already translated is reused from your cache.
- **Clearer report.** It now says which texts the mod translates (the ones without official Spanish), explains when nothing had to be sent to the AI, and reminds you that quests load when you enter a world.
- **New version notice.** The main menu tells you when a new version of the mod is out; click it to open CurseForge, or close it with the × (it won't come back until the next version). It only tells you: the mod never updates itself. Modpack authors can turn it off in *Herramientas → Novedades* (`checkUpdates` in `config.json`).

**Español**
- **Misiones de FTB Quests en modpacks grandes (ATM10, ATM10 To the Sky…).** Algunos modpacks traen un archivo de misiones «en español» que en realidad es casi todo inglés copiado: el mod lo tomaba como traducción oficial y esas misiones quedaban en inglés. Ahora se traducen. Las misiones separadas por capítulo (FTB Quests Lang Splitter, como en ATM10) se leen desde la primera vez, aunque todavía no hayas entrado a un mundo en un modpack recién instalado. El español propio del modpack se conserva tal cual, así ese mod ya no pisa las traducciones. Lo que ya tenías traducido se reutiliza del caché.
- **Informe más claro.** Ahora dice qué textos traduce el mod (los que no tienen español oficial), explica cuando no hizo falta mandarle nada a la IA y recuerda que las misiones se cargan al entrar a un mundo.
- **Aviso de versión nueva.** El menú principal te avisa cuando sale una versión nueva del mod: un clic abre CurseForge y la × lo cierra (no vuelve hasta la próxima versión). Solo avisa: el mod nunca se actualiza solo. Los autores de modpacks lo pueden apagar en *Herramientas → Novedades* (`checkUpdates` en `config.json`).

## 1.7.1

**English**
- **Ores named like the game does.** Mod ores ("Lead Ore", "Tin Ore"…) now use the same word as Minecraft's official translation for your variant: "Mineral de" in es_ar and es_mx, "Mena de" in es_es. Before, the AI mixed both. Already translated texts don't change: use *Reemplazar…* in the editor.
- **Fewer mix-ups with words that mean two things.** "Lead", "Power", "Target", "Wither", "Punch" and "Flame" alone no longer force Minecraft's translation (soga, poder, diana…): "Lead Ore" was coming out as "Mineral de soga" instead of "Mineral de plomo", and tech mods' "power" as "poder" instead of "energía".
- **Sharing your corrections, complete.** Texts you translate by hand in the editor's **Faltan** tab (community only mode) are now sent too in *Herramientas → Compartir…*; before, only corrections of texts already in your cache were.
- **Fixes:** FTB Quests texts with line breaks no longer get an extra backslash after each pass; books of excluded mods are no longer translated or counted; saving settings in one modpack no longer erases a shared key loaded in another; the cache and settings are saved more safely (no half-written files).

**Español**
- **Los minerales, como en el juego.** Los minerales de los mods ("Lead Ore", "Tin Ore"…) usan la misma palabra que la traducción oficial de Minecraft en tu variante: "Mineral de" en es_ar y es_mx, "Mena de" en es_es. Antes la IA mezclaba las dos. Lo ya traducido no cambia: usá *Reemplazar…* en el editor.
- **Menos confusiones con palabras de dos significados.** "Lead", "Power", "Target", "Wither", "Punch" y "Flame" solas ya no obligan a usar la traducción de Minecraft (soga, poder, diana…): "Lead Ore" salía "Mineral de soga" en vez de "Mineral de plomo", y la "power" de los mods técnicos, "poder" en vez de "energía".
- **Compartir tus correcciones, completo.** Lo que traducís a mano en la pestaña **Faltan** del editor (modo solo comunidad) ahora también se manda en *Herramientas → Compartir…*; antes solo iban las correcciones de textos que ya estaban en tu caché.
- **Arreglos:** las misiones de FTB Quests con saltos de línea ya no suman una barra en cada pasada; los libros de los mods excluidos ya no se traducen ni se cuentan; guardar la configuración en un modpack ya no borra una clave compartida cargada en otro; el caché y la configuración se guardan de forma más segura (sin archivos a medio escribir).

## 1.7.0

**English**
- **Minecraft 1.21.11 and 26.3 (Fabric and NeoForge).** New jars for Fabric and NeoForge 1.21.11 and 26.3, with everything the other versions have (on Fabric, Fabric API is needed; Mod Menu is optional).
- **Forge 1.19.2.** New jar for Forge 1.19.2 modpacks, with everything Forge 1.20.1 has (the in-memory translation of old-format FTB Quests and REI information pages stays Fabric 1.19.2 only).
- **Sharing is much faster and runs in the background.** *Herramientas → Compartir… → Enviar a la comunidad* now sends everything in one or two requests instead of one per file (a big modpack went from minutes to seconds). You can go back and keep playing while it sends: a notice in the corner tells you when it's done (or if it failed), and **Ver último envío** opens your pull request.

**Español**
- **Minecraft 1.21.11 y 26.3 (Fabric y NeoForge).** Nuevos jars para Fabric y NeoForge 1.21.11 y 26.3, con todo lo que tienen las otras versiones (en Fabric necesita Fabric API; Mod Menu es opcional).
- **Forge 1.19.2.** Nuevo jar para modpacks de Forge 1.19.2, con todo lo que tiene Forge 1.20.1 (la traducción en memoria de las misiones de FTB Quests en formato viejo y las fichas de REI sigue siendo solo de Fabric 1.19.2).
- **Compartir es mucho más rápido y sigue en segundo plano.** *Herramientas → Compartir… → Enviar a la comunidad* ahora manda todo en uno o dos pedidos en vez de uno por archivo (en un modpack grande, de minutos a segundos). Podés volver y seguir jugando mientras se manda: un aviso en la esquina te dice cuando terminó (o si falló), y **Ver último envío** abre tu pull request.

## 1.6.0

**English**
- **Community only mode (no AI, no keys).** If the community already translated your modpack, you don't need Ollama or a cloud key: choose «Solo la comunidad» in the setup assistant (it shows how much of your modpack the community covers, and is marked as recommended at 90 % or more) or *Conexión → Modo*. The mod never calls an AI; whatever is missing stays in English. If the community can't be reached (no internet), it says so instead of reporting everything as missing.
- **Help complete it:** the menu notice and the report say how many texts are missing. *Conexión → Traducir a mano* opens the editor on the new **Faltan** tab to translate them yourself (then share them in *Herramientas → Compartir…*), and *Traducir lo que falta con IA* opens the assistant to pick an AI.
- The notice, the menu box and *Conexión* say how much is already in Spanish thanks to the community («86 % en español»).
- Waiting screens no longer look frozen: a spinner and a seconds counter while the AI loads the model, checks the connection or loads lists; the assistant says what it is doing («Cargando el modelo en tu PC…», «Midiendo la velocidad…»).
- Fixed: closing the game while the setup assistant was open could leave the mode changed to "with AI" without choosing it.
- Fixed: two downloads of the same community file at the same time (assistant and translation) could fail with "NoSuchFileException".

**Español**
- **Modo solo comunidad (sin IA, sin claves).** Si la comunidad ya tradujo tu modpack, no necesitás Ollama ni una clave: elegí «Solo la comunidad» en el asistente (muestra cuánto de tu modpack cubre la comunidad y aparece como recomendada si es el 90 % o más) o en *Conexión → Modo*. El mod nunca llama a una IA; lo que falte queda en inglés. Si no se puede llegar a la comunidad (sin internet), lo avisa en vez de dar todo por faltante.
- **Ayudá a completarlo:** el aviso del menú y el informe dicen cuántos textos faltan. *Conexión → Traducir a mano* abre el editor en la pestaña nueva **Faltan** para traducirlos vos (después compartilos en *Herramientas → Compartir…*), y *Traducir lo que falta con IA* abre el asistente para elegir una IA.
- El aviso, el recuadro del menú y *Conexión* dicen cuánto ya está en español gracias a la comunidad («86 % en español»).
- Las esperas ya no parecen trabadas: una ruedita y los segundos que corren mientras la IA carga el modelo, se prueba la conexión o se cargan listas; el asistente dice qué está haciendo («Cargando el modelo en tu PC…», «Midiendo la velocidad…»).
- Arreglado: cerrar el juego con el asistente abierto podía dejar el modo en «con IA» sin haberlo elegido.
- Arreglado: dos descargas del mismo archivo de la comunidad a la vez (el asistente y la traducción) podían fallar con "NoSuchFileException".

## 1.5.0

**English**
- Correction editor, reworked: the list scrolls (mouse wheel, draggable bar, Page Up/Down) instead of pages, and each row shows where the text comes from (AI, Community, ★ yours) and its mod.
- Filters: tabs **Todo · Sin corregir · Corregidas · Dudosas · Comunidad** ("Dudosas" = texts that look left in English) and a mod picker, combined with the search.
- **Guardar y siguiente** (Ctrl+Enter): save and open the next text of the list. Everything is applied together when you go back to the list, so the game doesn't reload after each one.
- Texts downloaded from the community now appear in the editor and can be corrected like the AI ones (after the next translation pass).
- **Reemplazar…**: change a word or phrase in every text of the list at once (for example "Mena de" → "Mineral de"), with a preview. Whole words only, ignoring case but keeping each capital letter; changes that would break colors or %s are skipped.
- The setup assistant counts what the community already translated: it downloads it first and only estimates time for what's left for the AI.

**Español**
- Editor de correcciones renovado: la lista se scrollea (ruedita, barra para arrastrar, Re Pág/Av Pág) en vez de ir por páginas, y cada fila muestra de dónde viene el texto (IA, Comunidad, ★ tuya) y su mod.
- Filtros: pestañas **Todo · Sin corregir · Corregidas · Dudosas · Comunidad** ("Dudosas" = textos que parecen haber quedado en inglés) y un selector de mod, que se suman a la búsqueda.
- **Guardar y siguiente** (Ctrl+Enter): guarda y abre el texto siguiente de la lista. Se aplica todo junto al volver a la lista, así el juego no recarga a cada rato.
- Lo bajado de la comunidad ahora aparece en el editor y se corrige igual que lo de la IA (desde la próxima pasada de traducción).
- **Reemplazar…**: cambiá una palabra o frase en todos los textos de la lista de una vez (por ejemplo "Mena de" → "Mineral de"), con vista previa. Solo palabras enteras, sin importar mayúsculas pero respetando la inicial de cada lugar; lo que rompería colores o %s se saltea.
- El asistente cuenta lo que ya tradujo la comunidad: lo baja primero y solo estima el tiempo de lo que le queda a la IA.

## 1.4.1

**English**
- Community translations download 6 files at a time (the first time on a big modpack goes from about a minute and a half to seconds), with a progress bar in the corner notice and in the panel.
- Click the corner notice on the main menu to open the panel.

**Español**
- Las traducciones de la comunidad se bajan de a 6 archivos a la vez (la primera vez en un modpack grande pasa de un minuto y medio a segundos), con una barra de avance en el aviso de la esquina y en el panel.
- Un clic en el aviso de la esquina del menú principal abre el panel.

## 1.4.0

**English**
- Share your translations with the community from the game: *Herramientas → Compartir…* shows how many new translations you have (the ones not in the repo yet). **Enviar a la comunidad** opens a pull request with your GitHub account (the first time you connect it with a code, like on a TV); **Exportar carpeta** builds a folder and opens the repo's upload page, no account connection needed. Each file keeps what was already in the repo, and what you already sent isn't sent again. Your corrections go in as reviewed.

**Español**
- Compartí tus traducciones con la comunidad desde el juego: *Herramientas → Compartir…* muestra cuántas traducciones nuevas tenés (las que todavía no están en el repo). **Enviar a la comunidad** abre un pull request con tu cuenta de GitHub (la primera vez la conectás con un código, como en un televisor); **Exportar carpeta** arma una carpeta y abre la página de subida del repo, sin conectar la cuenta. Cada archivo conserva lo que ya estaba en el repo, y lo que ya mandaste no se vuelve a mandar. Tus correcciones entran como revisadas.

## 1.3.0

**English**
- Community translations: before using the AI, the mod downloads what other players already translated for your installed mods, from the public repo [luchomart/traductor-es-traducciones](https://github.com/luchomart/traductor-es-traducciones). Only files that changed are downloaded again. Translations reviewed by a person come first; your own corrections always win. Mod texts and books only (not quests or REI pages). Turn it off with «Bajar de la comunidad» in the Traducción tab. Nothing is uploaded.
- If there is no translation for your Spanish variant, another variant is used only for short names; longer texts go to the AI.

**Español**
- Traducciones de la comunidad: antes de usar la IA, el mod baja lo que otros jugadores ya tradujeron de tus mods instalados, desde el repo público [luchomart/traductor-es-traducciones](https://github.com/luchomart/traductor-es-traducciones). Solo se vuelve a bajar lo que cambió. Primero van las revisadas por una persona; tus correcciones siempre ganan. Solo textos de mods y libros (no misiones ni fichas de REI). Se apaga con «Bajar de la comunidad» en la pestaña Traducción. No se sube nada.
- Si no hay traducción de tu variante del español, se usa la de otra solo para nombres cortos; los textos largos van a la IA.

## 1.2.0

**English**
- On Fabric 1.19.2, also translates FTB Quests in the old format (texts inside the chapters), such as StaTech Industry. The modpack's files are not changed: the translation is applied in memory and shows up when you enter a world.
- Time estimates now include books and quests. Exporting the pack warns about what needs the mod. Patchouli templates are no longer sent to the AI, and books inside nested jars are found.
- On Fabric 1.19.2, also translates REI information pages with fixed text, such as the ore vein pages that StaTech Industry builds with KubeJS. They are detected when you enter a world and translated the next time the mod runs. Controlled by the "Libros y misiones" option.

**Español**
- En Fabric 1.19.2 también se traducen las misiones de FTB Quests en el formato viejo (textos dentro de los capítulos), como las de StaTech Industry. Los archivos del modpack no cambian: la traducción se aplica en memoria y se ve al entrar a un mundo.
- Las estimaciones de tiempo ahora cuentan libros y misiones. Al exportar el pack se avisa qué necesita el mod. Las plantillas de Patchouli ya no van a la IA y se encuentran los libros dentro de jars anidados.
- En Fabric 1.19.2 también se traducen las fichas de información de REI con texto fijo, como las de vetas de minerales que StaTech Industry arma con KubeJS. Se detectan al entrar a un mundo y se traducen la siguiente vez que trabaja el mod. Las controla la opción "Libros y misiones".

## 1.1.0

**English**
- New version: Fabric 1.19.2. On 1.19.2, FTB Quests are not translated yet (old format).
- On Fabric 1.19.2, also translates Patchouli books stored in a mod's `data/` folder (for example Spectrum or Simply Swords). They show up when you enter a world.
- Patchouli books: pages written as plain text are now translated, and book macros such as `@item@` are protected.

**Español**
- Nueva versión: Fabric 1.19.2. En 1.19.2 todavía no se traducen las misiones de FTB Quests (formato viejo).
- En Fabric 1.19.2 también se traducen los libros de Patchouli guardados en la carpeta `data/` de un mod (por ejemplo, Spectrum o Simply Swords). Se ven al entrar a un mundo.
- Libros de Patchouli: ahora se traducen las páginas escritas como texto suelto y se protegen macros como `@item@`.

## 1.0.0

First release. / Primera versión.

**English**
- Translates mod texts from any language into the Spanish variant your game uses (Spain, Mexico, Argentina, Chile, Uruguay, Venezuela, Ecuador) with an AI on your PC (Ollama, LM Studio) or in the cloud (Gemini, Groq, OpenRouter).
- Keeps official translations, reuses other Spanish variants before translating, and detects "Spanish" files that are just English copies.
- Translates in-game books and guides: Patchouli (including covers), Tinkers' Construct (Mantle), GuideME (AE2 and addons, Powah), the Immersive Engineering manual and Alex's Mobs' dictionary (Citadel); and FTB Quests (lang-file format, single player).
- If the AI leaves a name untranslated claiming it is a proper noun, it is asked again with similar names from the same mod that were already translated.
- Protects formatting: colors (§a, &a), placeholders (%s, {0}), Patchouli macros, JSON text with colors and links.
- First-run setup assistant, "Which one should I use?" comparison with time estimates for your modpack, tabbed settings panel, in-game guide.
- In-game correction editor and "hold Alt to see the original" on item tooltips.
- Connection test measures your real speed and shows the remaining quota (Groq, OpenRouter); switch service mid-translation with "Use this service"; warns when a translation is slow or a model is not suited for Spanish; "Redo" re-translates everything a given model did. On OpenRouter without credit it picks a free model.
- Five speed levels (very fast to very slow). Automatic switch: if the quota runs out or it is very slow, it moves to another free model or to another free service you have a key for (never to a paid one, never from your PC to the cloud). Keys are shared between your modpacks and kept outside the modpack folder (exporting `config` does not leak them).
- Local AI: recommends `translategemma:12b` (Gemma 3 trained for translation; 98 % valid vs 96 % for `gemma3:12b` in a 300-text test, same speed). Local models are asked not to reason (qwen3:14b: 60 texts/min instead of 22).
- Capitalization like official Minecraft ("Nether brick slab" style), also fixed on existing translations without re-translating.
- Translates in the background; works while you play when the AI is in the cloud.
- Forge 1.20.1, NeoForge 1.21.1, Fabric 1.20.1 and Fabric 1.21.1. Client only.

**Español**
- Traduce los textos de los mods desde cualquier idioma a la variante del español del juego (España, México, Argentina, Chile, Uruguay, Venezuela, Ecuador) con una IA en tu PC (Ollama, LM Studio) o en la nube (Gemini, Groq, OpenRouter).
- Respeta las traducciones oficiales, aprovecha otras variantes del español antes de traducir y detecta los archivos "en español" que son el inglés copiado.
- Traduce los libros y guías del juego: Patchouli (también la portada), Tinkers' Construct (Mantle), GuideME (AE2 y sus agregados, Powah), el manual de Immersive Engineering y el diccionario de Alex's Mobs (Citadel); y las misiones de FTB Quests (formato con archivos de idioma, un jugador).
- Si la IA deja un nombre sin traducir diciendo que es un nombre propio, se le vuelve a pedir mostrándole nombres parecidos del mismo mod ya traducidos.
- Protege el formato: colores (§a, &a), marcadores (%s, {0}), macros de Patchouli y texto JSON con colores y links.
- Asistente para la primera vez, comparación «¿Cuál conviene?» con tiempos para tu modpack, panel con pestañas y guía dentro del juego.
- Editor de correcciones dentro del juego y «original con Alt» en la descripción de los objetos.
- La prueba de conexión mide tu velocidad real y muestra el límite que le queda a la clave (Groq, OpenRouter); «Usar este servicio» cambia de servicio sin perder lo traducido; avisa si va lento o si el modelo no sirve para español; «Rehacer» vuelve a traducir lo que hizo un modelo. En OpenRouter sin saldo elige un modelo gratis.
- Cinco velocidades (de muy rápida a muy lenta). Cambio automático: si se acaba el cupo o va muy lenta, pasa a otro modelo gratis o a otro servicio gratis del que tengas clave (nunca a uno de pago ni de tu PC a la nube). Las claves se comparten entre tus modpacks y se guardan fuera de la carpeta del modpack (exportar `config` no las incluye).
- IA en la PC: recomienda `translategemma:12b` (Gemma 3 entrenado para traducir; 98 % bien contra 96 % de `gemma3:12b` en una prueba con 300 textos, misma velocidad). A los modelos de la PC se les pide no razonar (qwen3:14b: 60 textos/min en vez de 22).
- Mayúsculas como el Minecraft oficial («Losa de ladrillos del Nether»), corregidas también en lo ya traducido sin volver a traducir.
- Traduce en segundo plano; con una IA en la nube sigue mientras jugás.
- Forge 1.20.1, NeoForge 1.21.1, Fabric 1.20.1 y Fabric 1.21.1. Solo cliente.
