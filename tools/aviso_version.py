#!/usr/bin/env python3
"""
Enciende en el juego el aviso de versión nueva: anota en ../traductor-es-traducciones/version.json la versión de
cada jar ya APROBADO en CurseForge. Los que no están aprobados no se tocan (volver a correrlo después).
Los demás jars del archivo quedan como estaban. El mod lo lee desde la 1.8.0 (UpdateCheck).

Uso: python3 tools/aviso_version.py 1.8.0 "Con juego cerrado"
     (novedades: unos 18 caracteres, lo que entra en el aviso; después, commit y push del repo de traducciones)
"""
import json
import re
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT.parent / "traductor-es-traducciones" / "version.json"
API = "https://www.curseforge.com/api/v1/mods/1744223/files?pageSize=50&sort=dateCreated&sortDescending=true"
APROBADO = 4


def main():
    if len(sys.argv) != 3 or not re.fullmatch(r"\d+(\.\d+){1,3}", sys.argv[1]):
        sys.exit(__doc__)
    version, novedades = sys.argv[1], sys.argv[2].strip()
    req = urllib.request.Request(API, headers={"User-Agent": "Mozilla/5.0"})
    files = json.load(urllib.request.urlopen(req, timeout=30))["data"]
    datos = json.loads(OUT.read_text(encoding="utf-8")) if OUT.exists() else {"formato": 1, "versiones": {}}
    listos, faltan = [], []
    for f in files:
        m = re.fullmatch(rf"traductor_es-((?:fabric|forge|neoforge)-[\d.]+)-{re.escape(version)}\.jar", f["fileName"])
        if not m:
            continue
        if f["status"] == APROBADO:
            datos["versiones"][m[1]] = {"version": version, "novedades": novedades}
            listos.append(m[1])
        else:
            faltan.append(m[1])
    faltan = [x for x in faltan if x not in listos]
    if not listos:
        sys.exit(f"No hay ningún jar aprobado de la {version} en CurseForge (sin aprobar: {', '.join(faltan) or 'ninguno'})")
    datos["versiones"] = dict(sorted(datos["versiones"].items()))
    OUT.write_text(json.dumps(datos, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"{OUT}: {len(listos)} jars con la {version}: {', '.join(sorted(listos))}")
    if faltan:
        print(f"Sin aprobar todavía, no se avisa: {', '.join(sorted(faltan))}")


if __name__ == "__main__":
    main()
