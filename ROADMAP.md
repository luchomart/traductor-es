# Hoja de ruta hacia la publicación

## 📍 Dónde quedamos (actualizado 2026-12-29)
- **1.8.0 lista para publicar (2026-12-29)** = arreglo de misiones de FTB Quests (abajo) + aviso de versión nueva + informe más claro. Jars y textos en `publicacion/subir-1.8.0/` (abrir `copiar.html`). Aviso visto en Fabric 1.20.1, NeoForge 1.21.1 y Fabric 26.3 (con `-Pmod_version=1.6.0`); README, `HelpPrompt` (unificado con el del README) y privacidad de `publicacion/curseforge.md` ya lo nombran. **Falta:** subir los 10 jars a CurseForge, pegar la descripción (cambió la privacidad), release de GitHub con tag `v1.8.0`, contestar el comentario de To the Sky (`respuesta.txt`) y, con los jars aprobados, `python3 tools/aviso_version.py 1.8.0 "Misiones de ATM10 y aviso de versiones"` + push en `../traductor-es-traducciones`.
- **Misiones de FTB Quests en ATM10 To the Sky: arreglado (2026-12-29), va en la 1.8.0.** Comentario de CurseForge del 2026-12-19 (NeoForge 1.21.1, es_es): capítulos en inglés y el informe con «sin español: 1261» y «0 de 0». Reproducido igual (mismo 1261) en `run/` de NeoForge 1.21.1 con las misiones y los jars de To the Sky 2.5.0 (FTB Quests 2101.1.30, Lang Splitter 1.0.6) e IA falsa (`[ES]` + texto). Causas y arreglos en `FtbQuests.java`:
  1. **El `es_es.snbt` de To the Sky es casi todo inglés copiado** (5187 de 5822, todos los títulos de capítulo) y se tomaba como oficial. Ahora usa `Validator.isEnglishCopy` como los mods (una palabra suelta, como «Welcome» o «Mekanism», sigue contando como nombre). Los capítulos que el jugador veía en español los había traducido el mod (no estaban en ningún archivo del modpack).
  2. **No se leían las carpetas de FTB Quests Lang Splitter** (`lang/<idioma>/`, un archivo por capítulo): en ATM10 recién instalado no hay `en_us.snbt` hasta entrar a un mundo (la primera pasada veía 0 misiones) y en To the Sky `en_us.snbt` está desactualizado (veía 353 de 1261). Se leen como el splitter: `.snbt_merged` < archivo < `.snbt` sin mezclar. El inglés copiado que viene de una carpeta sin mezclar no se traduce todavía (el splitter lo pondría encima al cargar y reescribiría el archivo); el splitter no renombra lo que no cambia, así que en ATM10 esos ~120 (casi todos nombres de mods) quedan como vienen.
  3. **Lo oficial se escribe tal cual estaba** (`parseRaw`/`Raw`): ATM10 usa `\\n` y se reescribía como `\n`; el splitter veía 1592 valores distintos, pisaba el archivo y las traducciones del mod quedaban congeladas como «oficiales». También se conservan las 116 claves oficiales que no están en inglés (un `retainAll` las borraba, de antes).
  4. Informe: «sin español oficial (los traduce este mod)», aviso de que las misiones se cargan al entrar a un mundo, y explicación cuando se mandan 0 a la IA.
  Probado en el juego, dos pasadas cada uno: To the Sky recién instalado (6331 textos en la primera pasada, todo `[ES]`), ATM10 recién instalado (el splitter no toca el archivo: mismo SHA, 0 reemplazos) y el caso del jugador (estado que dejó la 1.7.1 → reutiliza sus 1261 del caché y traduce el resto). 167 tests OK y `./gradlew build` de las 10 versiones. FTB Quests no se ve afectado por el splitter en sí: ni al cargar ni al salir pisó el archivo. **Falta:** commit, contestarle al jugador (respuesta nueva en la página de copiar) y publicarlo en la próxima versión. Jars de To the Sky y estados de prueba en el scratchpad de la sesión (se pierden al reiniciar; se bajan de CurseForge, proyecto 1298402).
- **Comentario sin contestar (2026-12-11):** el que pidió 26.3 dice que tradujo dos modpacks de más de 400 mods y pide revisar su aporte en GitHub (seguramente el PR #27, LitMjixz; también está abierto el #28).
- **Para retomar (2026-12-18):** (1) Descripción de CurseForge con el destacado arriba: **pegada y comprobada** con cfwidget. (2) «Pedirlo», probado con la sesión abierta: salen el título y el mod; GitHub no completa listas desde el link, así que el país lo elige quien pide (el link ya no lo manda, commit `b77b352` en el repo de traducciones, publicado). (3) El robot vuelve a publicar la página con `gh workflow run pagina.yml` (un `workflow_dispatch` sí se puede disparar con el token de Actions); todavía no entró ningún aporte desde que existe la página: mirar en `gh run list` que aparezca «Publicar la página» después del próximo. (4) Sigue «Traducir con el juego cerrado»: la prueba en Windows (etapa 0).
- **1.7.1 publicada en CurseForge y GitHub (2026-12-10/11)** = 1.7.0 + glosario arreglado + arreglos de la revisión; release `v1.7.1` con tag en `3841bff`. En CurseForge, los **10 jars aprobados y comprobados** (jar, tamaño y versión de cada archivo; la 1.7.0 no se subió allá). Lecciones de la subida: las de 1.21.11 se rechazaron por estar marcadas como 1.21.1; en la fila «NeoForge 1.21.1» se había subido el jar de 1.21.11 (se corrigió la fila a 1.21.11 y se subió el de 1.21.1); a Forge 1.20.1 se le coló la 1.19.2. Por eso `tools/pagina_subida.py` (todos los campos con «Copiar», aviso de una sola versión y comprobar el nombre del jar). Comentario que pidió 26.3, contestado (2026-12-11).
- **Próximo paso: «Traducir con el juego cerrado»** (plan completo del 2026-12-11 en la sección de ese nombre: cómo lo vive el jugador, casos raros, cómo funciona y 8 etapas). Va **antes** que Fabric 26.4 (decisión de Luciano). Primero la etapa 0: probar si los launchers (también en la partición de Windows) dejan vivo un proceso lanzado por el juego y si su Java abre una ventana. **Código de la etapa 0 escrito (2026-12-11, sin commit, compila en las 10 versiones, sin probar):** `FondoPrueba` + `FondoPruebaMain` en `common/` y una línea en `Traductor.onShutdown`. Con el archivo vacío `config/traductor_es/fondo-prueba` (ya creado en `fabric-1.20.1/run/`), al salir del juego lanza copias «normal» y desacopladas (`setsid` en Linux; `start` y `wmi` en Windows) con una ventanita y un log cada 10 s en `config/traductor_es/fondo-prueba-logs/`. **Probado en Linux (2026-12-14), todo bien:** `run/` de Fabric 1.20.1, NeoForge 1.21.1 y Forge 1.19.2, y Prism con el jar real (instancia mínima «Prueba fondo», Fabric 1.19.2 + Fabric API, `autoStart` apagado, Java `java-runtime-gamma` de Prism). En todos, las copias «normal» y «setsid» abren su ventana y siguen vivas después del cierre; `CanPowerOff` = yes (apagar sin administrador). Arreglado en el camino: NeoForge y Forge dan la ubicación como `union:/…%23179!/` (también carpetas en desarrollo); Prism como `file:` con `%20`. **Falta:** Windows (app de CurseForge y launcher oficial, en la partición de Windows): ahí se decide entre «normal», «start» y «wmi». **Lista para probar:** release borrador «PRUEBA etapa 0: juego cerrado (no publicar)» en GitHub (sin tag; los pasos, con botón de copiar, en su descripción): A = app de CurseForge con NeoForge 1.21.1, B = launcher oficial con Fabric 1.20.1. Los logs quedan en `config\traductor_es\fondo-prueba-logs` de cada una: leerlos desde Linux montando la partición de Windows (`nvme0n1p3`, NTFS) en solo lectura. Al terminar: borrar la release borrador y los archivos `fondo-prueba` en Windows. Para probar sin estar frente a la PC: `tools/probar_fondo.sh <run/>` (espera el menú, cierra la ventana con un script de KWin por `qdbus6` como la X, lee los logs; la pantalla tiene que estar desbloqueada: bloqueada, el cliente se traba creando la ventana).
- **Aviso de versión nueva (1.8.0, 2026-12-17): hecho y documentado (README, `HelpPrompt`, privacidad).** `UpdateCheck` lee `version.json` del repo de traducciones una vez por sesión; recuadro en el menú (clic → CurseForge, × → no vuelve hasta la próxima). `version.json` lo escribe `tools/aviso_version.py`. Para probar: `./gradlew :<módulo>:runClient -Pmod_version=1.6.0`. Sin ver: el agregado al error de Compartir. A los que tienen 1.7.1 o menos no se les puede avisar.
- **Robot de los aportes (2026-12-17), habilitado: acepta solo.** Estrenado con #13 y #14 (aceptados; 154.726 → 260.069 textos, 0 perdidos): `herramientas/revisar_aportes.py` en el repo de traducciones, cada hora por GitHub Actions (`aportes.yml`). Reglas fijas, sin IA a propósito (los aportes los escribe cualquiera y podrían engañarla). Pasa lo que solo agrega textos; cambios, borrados, links nuevos, insultos o archivos ajenos quedan para Luciano con el motivo en un comentario. Saca solo los errores del glosario viejo (soga, mena fuera de es_es, Wither). 11 pruebas. Volver al modo prueba (solo comenta): `gh variable set ROBOT_APORTES --body prueba -R luchomart/traductor-es-traducciones` (habilitar: `aceptar`). Etiqueta «no-aceptar» para que no toque uno. No juzga la calidad, ni ve «power» → «poder» en mods técnicos. GitHub apaga los workflows con horario tras 60 días sin actividad en el repo.
- **Página de la comunidad (2026-12-17), publicada:** https://luchomart.github.io/traductor-es-traducciones/ (ranking histórico y por mes, buscador de mods). En el repo de traducciones: `pagina/`, `herramientas/ranking.py` (saca todo del historial de main), `pagina.yml` (se publica con cada push a `es_*`; el robot la pide cuando acepta algo). Regla (decisión de Luciano): gana quien tiene más traducciones (un mod en dos países son dos), empate por textos; luchomart compite como uno más. Un mod cuenta para quien lo trajo primero o le sumó 10 textos o más. Quien no quiera aparecer: `herramientas/sin_ranking.txt`. No hacer «squash» de aportes: se pierde el autor si su correo no es el noreply de GitHub. **Para la 1.8.0:** botón «Ver la comunidad» en Compartir, hecho (compila en las 10 versiones, 159 tests OK; **sin ver en el juego**, mirar también con la ventana baja). Links en README y `publicacion/curseforge.md`, hechos.
- **Página de la comunidad: análisis de diseño y arreglos (2026-12-17), todo publicado, nada a medias.** Busca y muestra el nombre real del mod (`pagina/nombres.json`, 950 de 1.350; lo arma `python3 herramientas/nombres.py <carpeta con modpacks>` con los jars y Modrinth) y el ranking dice «935 traducciones» con «846 mods» debajo (el mismo mod en dos países son dos traducciones; los puestos no cambian). **Resto del análisis, hecho:** el ranking abre en el mes actual (o «desde el comienzo» si ese mes no hay nadie), botón «Sumate al ranking», link por persona (`?persona=X&mes=2026-12#ranking`, botón «Copiar link»), la lista de cada persona filtra por el período elegido (`archivos[6]` en `datos.json`), 12 mods al entrar y menú en un renglón en el celu. Colombia y Perú no van: Minecraft solo trae siete españoles. Opcional: 400 mods siguen con el nombre interno; correr `nombres.py` con modpacks nuevos. A pensar (sin decidir): si luchomart figura aparte como autor, y si un mod de 1 texto tiene que valer igual que uno de 1.000.
- **Para quien no puede o no quiere instalar el mod (2026-12-17), publicado** en la página de la comunidad: (1) **Bajar** (`paquete.html`): elige su carpeta `mods` y el navegador arma un paquete de recursos con lo de la comunidad (`pagina/armar.js`, `zip.js`; los jars no se suben; cualquier versión, con `.lang` para 1.12 y anteriores). ATM10, StaTech y Better MC quedan en 98-99 %. El país elegido decide qué traducción se lleva, y va escrita en los siete españoles para que ande con cualquiera puesto en el juego (ATM10: 15 MB). Probado el formato en Minecraft 1.20.1 y 1.21.1 (a la vista) y 26.3 (carga); sin probar en 1.12 ni Quilt. No trae libros ni misiones. Si sale un Minecraft con otro `pack_format`, ver `VERSIONES` (desde 1.21.9 es un rango abierto). (2) **Pedidos**: formulario en issues con la etiqueta `pedido`, votos con 👍; `herramientas/pedidos.py` avisa y cierra cuando el mod entra (probado con el #15). Formulario «no me funciona» en este repo. Ideas: libros en el paquete, traducir los más pedidos con Ollama desde un script.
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
- **Aportes aceptados (2026-12-14):** PR #8 (es_es, Anewri32), #9 (es_cl, streder131), #10 y #12 (es_mx, Jhxrxck-Byte) y #11 (es_es, Fogg3r): ~108.000 textos. Validados en local con `validar.py` (el control de GitHub esperaba «Approve and run»). #11 chocaba con #8 en 65 archivos y #12 con #10 en 14: se unieron en local con la regla «en los textos repetidos queda el que ya estaba en main, se suman los nuevos» (script en el historial de la sesión; 0 textos de main perdidos o cambiados). También se subió `06a240f` (minerales del Aether), que había quedado sin subir. Después se corrigieron 191 textos del glosario viejo en lo que entró (commit `7d68bfb`, ya en GitHub): Lead → plomo, el Wither jefe (el efecto sigue «Descomposición») y Mena/Mineral según la variante, con concordancia. A mano y revisados uno por uno (pocos para usar qwen); es_cl estaba limpio. Al aceptar aportes viejos, buscar esto mismo antes de unir.
- **Aportes aceptados (2026-11-16/17):** PR #3 (8.342 textos es_mx, 29 mods) y PR #4 (12.382 es_mx, 219 mods), con el control en verde. `index.json` se rehace solo. La copia local `../traductor-es-traducciones` está al día (`git pull` del 2026-12-09, con el #4). Las ramas de los PR #3 y #4 siguen en el repo (se pueden borrar). La descripción de CurseForge invita a pedir otras versiones o loaders en los comentarios (ya pegada en CurseForge).
- El `run/` de 1.20.1 tiene en `enviados.json` las 111 traducciones del PR #6 de prueba (no las vuelve a ofrecer).
- Revisar aportes a mano (los que el robot deja «para revisar»): en cada PR, "Approve and run" (solo corre el control: formato y marcadores, no ortografía), mirar el diff y recién ahí "Merge". `index.json` se rehace solo.
- Opcionales: ajustar "texto corto" para otras variantes (≤40 caracteres sin punto final) cuando haya datos; tag `v1.1.0` en `784f1ce`.
- Misiones y libros en 1.20.1: a la espera de un modpack real que lo necesite. Atender reportes.

Publicación: **CurseForge + GitHub**, declarando que el mod se hizo con ayuda de IA.
(Modrinth no permite proyectos con código mayormente generado por IA desde agosto de 2026.)

## Traducir con el juego cerrado (plan del 2026-12-11, para la 1.8.0)
Objetivo: dejar un modpack traduciéndose y cerrar Minecraft (irse a trabajar, jugar otra cosa).
**Principio: es para la comunidad.** Tiene que funcionar con un toque, sin terminal ni instalar nada, en Windows con la app de CurseForge o el launcher oficial (que traen su propio Java escondido), además de Prism y Linux. Ante la duda, gana lo más simple para el jugador.

### Cómo lo vive el jugador (decidido)
- **Al salir del juego con una traducción a medias**, el mod pregunta: «La traducción va por el 40 % (faltan ~2 h). ¿Seguir traduciendo con el juego cerrado?» → **[Seguir de fondo]** / **[Retomar la próxima vez]**. Así lo descubre cualquiera sin leer la guía.
- También un botón en el panel y en el aviso de «Traduciendo…», para mandarlo de fondo antes de salir.
- Cerrar con la X no deja preguntar: opción en la config «Al cerrar con la X: seguir de fondo / retomar la próxima vez».
- Mientras traduce, una **ventanita** chica: «Traductor ES · StaTech Industry · 45 % · faltan ~1 h» con **[Detener]** (lo hecho queda guardado). Se puede minimizar. Que se vea es parte del diseño: un proceso invisible usando la placa asusta (parece un virus) y no se puede parar.
- Al terminar, la ventanita **queda abierta** con «¡Listo! Abrí el modpack para verlo» (o el error), hasta que la cierre el jugador.
- **Al reabrir el mismo modpack mientras traduce afuera**: en el menú se ve «Traduciendo de fondo: 60 %» y un botón **«Traer al juego»** (frena el de fondo y sigue adentro, como siempre). Si lo deja seguir afuera y termina mientras está en el menú, la traducción se aplica sola (recarga de unos segundos, como al guardar una corrección) con un aviso.
- Casilla **«☐ Apagar la PC al terminar»** en la ventanita (para dejarlo a la noche o al irse a trabajar): viene destildada; al terminar, cuenta regresiva de 60 s con [Cancelar]; **si terminó con error no apaga** (deja el mensaje a la vista). Con el comando de apagado de cada sistema, sin permisos de administrador (`shutdown /s` en Windows, `systemctl poweroff` en Linux, System Events en Mac).
- Al volver a abrir después de terminado: la pasada normal encuentra todo en el caché y arma el pack sin pedirle nada a la IA.

### Casos raros (decidido)
- PC apagada o suspendida a mano: es seguro. El proceso muere y lo hecho ya está guardado: afuera no hay juego que cuidar, así que el fondo guarda el caché **después de cada tanda** (no cada minuto) y también al recibir la orden de apagado si el sistema da tiempo y al abrir el modpack sigue desde ahí, como hoy. La ventanita lo avisa de entrada.
- Sin cupo en la nube: cambia de modelo solo, como en el juego; si no queda ninguno, frena y lo dice («Abrí el modpack mañana para seguir»).
- **Traducir con la PC apagada: descartado** (2026-12-11). Haría falta otra máquina prendida: un servidor propio (cuesta todos los meses, claves o IA de todos, mantenimiento; ya descartado para Compartir), que cada jugador alquile uno (nadie de la comunidad lo haría) o GitHub Actions (sus reglas prohíben usarlo para algo que no sea compilar o probar el propio proyecto: riesgo de que le cierren la cuenta al jugador). Con Ollama es imposible igual. Lo que más se le parece ya existe: las traducciones de la comunidad. Para no dejar la PC prendida de más: «Apagar la PC al terminar».
- Errores (Ollama cerrado, sin internet): mensaje claro en la ventanita y `fondo.log` para pedir ayuda.
- Uno por modpack. Si la IA es local, avisar al lanzarlo que jugar otra cosa (u otro modpack de fondo) compite por la placa de video.

### Cómo funciona por dentro (decidido: «el juego prepara, el fondo traduce»)
- **El juego prepara**: hace la búsqueda de textos de siempre (con el `ResourceManager`, así ve lo mismo que el juego: KubeJS, resource packs, libros, misiones) y guarda en un archivo de trabajo lo que falta mandar a la IA, con lo que el pedido necesita (glosario, notas, si es nombre). Descartado leer los jars desde afuera: veía menos textos y era mucho más código. Consecuencia: hay que haber abierto el modpack para lanzarlo (igual hace falta para tocar el botón).
- **El fondo solo traduce**: lee el trabajo, pide a la IA con el mismo motor (`TranslationJob` en su parte de traducir: lotes, validador, cupos, cambio de modelo) y guarda en el **mismo caché**. No escribe el pack: eso lo hace el juego al abrir.
- Se lanza con **el Java del juego** (`ProcessHandle.current().info().command()`), con el jar del mod y el de Gson (`Gson.class.getProtectionDomain()`) en el classpath, y un punto de entrada propio en `common/` que no toca nada de Minecraft ni del loader.
- Comunicación por archivos en la carpeta del mod (`fondo/`): `trabajo.json` (lo arma el juego, con versión de formato), `estado.json` (PID, %, mensaje; lo escribe el fondo con `JsonFiles.writeAtomic`), `detener` (lo crea el juego o la ventanita para frenarlo prolijo) y `fondo.log`. Si el PID de `estado.json` ya no existe, el juego lo da por muerto y sigue normal.
- Lo que hoy ata el motor al juego y hay que pasar por un gancho: los 3 avisos (toasts) de `TranslationJob`, el registro (`TraductorES.LOG` usa `LogUtils` de Minecraft) y `Platform.configDir()` (en `Config` y `FtbQuests`).
- Guardia automática: un test (o `jdeps`) que compruebe que las clases que usa el fondo no llegan a `net.minecraft` ni al loader. Si no, se rompe sin avisar en alguna versión.
- A confirmar en la etapa 1: qué datos de `Item` necesita la parte de traducir y cómo queda la clave en el caché, para que el juego la encuentre igual al abrir.

### Cómo se prueba (decidido)
- Linux: `run/` de las versiones y Prism (StaTech).
- Windows: **la partición de Windows** de Luciano (real, con la placa), con la app de CurseForge y el launcher oficial. Los jars de prueba van por una release **borrador** de GitHub (solo la ve el dueño), porque `/mnt/Datos` es ext4 y Windows no lo lee. Claude no puede manejar Windows: para cada prueba, una lista de pasos lista para seguir (página con «Copiar», como la de subida).
- AirGPU (créditos de Luciano), opcional: una prueba final en una PC limpia, como la de un jugador nuevo.
- Mac: solo con la comunidad, en la beta.

### Etapas (cada una probada antes de pasar a la siguiente)
0. [ ] **Prueba de factibilidad**, antes de programar en serio. Una opción oculta de desarrollo que lance un proceso de prueba (abre una ventanita y escribe un archivo cada 10 s). Ver: que el apagado de la PC ande sin administrador en cada sistema; que sobreviva al cerrar el juego (Prism, launcher oficial y app de CurseForge, en Linux y en la partición de Windows), que el Java de cada launcher abra la ventana, y que se encuentren el jar del mod y Gson en Fabric, Forge y NeoForge (en NeoForge el jar puede venir como `union:`; si falla, buscarlo en `mods/` por nombre). Si un launcher lo mata, buscar la salida (lanzarlo desacoplado) o replantear antes de seguir.
1. [ ] **Separar el motor** sin cambiar el comportamiento: ganchos para avisos, registro y carpetas, y la guardia de `net.minecraft`. Tests + dos pasadas en `run/` (una 26.x, una 1.21.x y 1.19.2).
2. [ ] **Trabajo y proceso de fondo** (sin la interfaz del juego todavía): el juego arma `trabajo.json` desde una opción de desarrollo; el fondo traduce al caché con su ventanita. Prueba clave: traducir con el cliente cerrado, abrirlo y ver que no le manda nada a la IA (`ollama ps` vacío, 0 textos nuevos) y que el pack sale igual que traduciendo adentro.
3. [ ] **Interfaz en el juego**: la pregunta al salir, los botones del panel y del aviso, la opción de la X, el estado en el menú, «Traer al juego» y aplicar sola al terminar.
4. [ ] **Casos raros**: matar el proceso a mitad, apagar y suspender la PC, «Apagar al terminar» (con cancelar y con error), Ollama cerrado, sin internet, sin cupo (con IA falsa), reabrir mientras traduce, dos modpacks.
5. [ ] **Todas las versiones** (los 11 jars) en Linux y la partición de Windows; si hace falta, la PC limpia en AirGPU.
6. [ ] **Beta** en GitHub (pre-release, no CurseForge) con aviso en los comentarios, para que la comunidad pruebe en Windows y Mac reales.
7. [ ] **Textos para el jugador**: README, Guía del juego, `publicacion/curseforge.md` y CHANGELOG. Después, la 1.8.0 con los arreglos del glosario.

Pendiente de decidir en su etapa: los textos exactos de la pregunta y de la ventanita; si «seguir de fondo» es lo que viene marcado para la X; si vale la pena evitar que la PC se suspenda mientras traduce (en Windows pide código nativo).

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
