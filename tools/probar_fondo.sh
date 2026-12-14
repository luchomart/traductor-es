#!/bin/bash
# Etapa 0 de «traducir con el juego cerrado» (KDE Plasma en Wayland: usa qdbus6, KWin y spectacle).
# Uso: tools/probar_fondo.sh <carpeta run/ absoluta>
# Espera el menú del cliente de ese run/, cierra su ventana con KWin (como la X), espera 25 s,
# muestra los logs de la prueba de fondo y cierra las copias lanzadas.
R="$1"
S="$(mktemp -d)"
L="$R/logs/latest.log"
D="$R/config/traductor_es/fondo-prueba-logs"
rm -rf "$D"
PID=""
for i in $(seq 1 150); do
    for p in $(pgrep -x java); do [ "$(readlink /proc/$p/cwd)" = "$R" ] && PID=$p; done
    [ -n "$PID" ] && grep -q "Sound engine started" "$L" 2>/dev/null && break
    timeout 2 tail -f /dev/null
done
[ -z "$PID" ] && { echo "no encontré el java de $R"; exit 1; }
grep -q "Sound engine started" "$L" || { echo "no llegó al menú"; exit 1; }
timeout 8 tail -f /dev/null   # que termine de armar el menú
echo "java $PID en el menú; cerrando la ventana"
cat > "$S/cerrar.js" <<EOF
for (const w of workspace.windowList()) { if (w.pid === $PID) w.closeWindow(); }
EOF
qdbus6 org.kde.KWin /Scripting org.kde.kwin.Scripting.unloadScript cerrar-mc >/dev/null 2>&1
ID=$(qdbus6 org.kde.KWin /Scripting org.kde.kwin.Scripting.loadScript "$S/cerrar.js" cerrar-mc)
qdbus6 org.kde.KWin /Scripting/Script$ID org.kde.kwin.Script.run
timeout 60 tail --pid=$PID -f /dev/null
qdbus6 org.kde.KWin /Scripting org.kde.kwin.Scripting.unloadScript cerrar-mc >/dev/null
ps -p $PID >/dev/null && { echo "el juego NO se cerró"; exit 1; }
echo "juego cerrado; espero 25 s"
timeout 25 tail -f /dev/null
spectacle -b -n -f -o "$S/captura-$(basename "$(dirname "$R")").png"
for f in "$D"/*; do echo "=== $(basename "$f")"; cut -c1-230 "$f"; done
# Cerrar las copias de la prueba (solo las que apuntan a esta carpeta de logs).
for p in $(pgrep -f "FondoPruebaMain .* $D"); do kill "$p"; done
