#!/usr/bin/env python3
"""
Arma publicacion/subir-X.Y.Z/copiar.html: la página para subir una versión a CurseForge sin escribir nada.
Una tarjeta por jar con todos los campos del formulario (botones «Copiar»), el changelog, la descripción
y, si existe respuesta.txt en la carpeta, la respuesta a un comentario.

Uso: python3 tools/pagina_subida.py 1.7.1          (después: xdg-open publicacion/subir-1.7.1/copiar.html)
Lee: los jars de la carpeta, su changelog.md, publicacion/curseforge.md y respuesta.txt (opcional).
"""
import html
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LOADERS = {"fabric": "Fabric", "forge": "Forge", "neoforge": "NeoForge"}
# Dependencias de CurseForge (ID de proyecto) por loader.
DEPS = {"fabric": [("Fabric API", "306612", "Required Dependency"), ("Mod Menu", "308702", "Optional Dependency")]}
URL = "https://www.curseforge.com/minecraft/mc-mods/traductor-es-ai-spanish-translator"
E = html.escape


def java(mc: str) -> int:
    if mc.startswith(("1.19", "1.20")):
        return 17
    if mc.startswith("1.21"):
        return 21
    return 25  # 26.x


def mc_key(mc: str):
    return [int(x) for x in mc.split(".")]


def copy(text: str) -> str:
    return f'<button class=c data-t="{E(text)}" onclick="cp(this)">{E(text)}</button>'


def card(n: int, jar: Path, loader: str, mc: str, version: str) -> str:
    name = LOADERS[loader]
    deps = "<br>".join(f"<b>{d}</b> → {t} {copy(i)}" for d, i, t in DEPS.get(loader, [])) or "nada"
    rows = [
        ("Archivo (arrastrar desde Dolphin)", f"<code>{E(jar.name)}</code> ({jar.stat().st_size:,} bytes)<br>"
         "<b>Antes de guardar, mirar que el formulario muestre este mismo nombre</b> (1.21.1 y 1.21.11 se confunden)"),
        ("Display name", copy(f"Traductor ES {version} ({name} {mc})")),
        ("Changelog", "<button class=c onclick=\"cpId('changelog',this)\">Copiar changelog</button> (editor en modo Markdown)"),
        ("Release type", "Release"),
        ("Minecraft", f"marcar <b>solo {mc}</b> (escribirlo en el buscador; que no quede otra tildada)"),
        ("Modloader", f"<b>{name}</b>"),
        ("Java", f"<b>Java {java(mc)}</b>"),
        ("Environment", "<b>Client</b>"),
        ("Related projects", deps),
    ]
    tr = "".join(f"<tr><td>{a}</td><td>{b}</td></tr>" for a, b in rows)
    return f"<section class=card><h3><label><input type=checkbox> {n}. {name} {mc}</label></h3><table>{tr}</table></section>"


def box(id_: str, title: str, hint: str, text: str, height: str) -> str:
    return (f"<section><h2>{title}</h2><p>{hint}</p><button onclick=\"cpId('{id_}',this)\">Copiar</button>"
            f"<textarea id={id_} readonly style=\"height:{height}\">{E(text)}</textarea></section>")


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    version = sys.argv[1]
    folder = ROOT / "publicacion" / f"subir-{version}"
    jars = []
    for jar in folder.glob(f"traductor_es-*-{version}.jar"):
        m = re.fullmatch(rf"traductor_es-(fabric|forge|neoforge)-([\d.]+)-{re.escape(version)}\.jar", jar.name)
        if m:
            jars.append((mc_key(m[2]), m[1], m[2], jar))
    if not jars:
        sys.exit(f"No hay jars de la {version} en {folder}")
    jars.sort(key=lambda j: (j[0], j[1]))
    changelog = (folder / "changelog.md").read_text(encoding="utf-8")
    desc = re.split(r"^-->\n", (ROOT / "publicacion" / "curseforge.md").read_text(encoding="utf-8"), maxsplit=1, flags=re.M)[1]
    reply_file = folder / "respuesta.txt"
    reply = box("reply", "3. Respuesta al comentario", "Pegarla como respuesta en CurseForge.",
                reply_file.read_text(encoding="utf-8").strip(), "5em") if reply_file.exists() else ""
    cards = "".join(card(n, jar, loader, mc, version) for n, (_, loader, mc, jar) in enumerate(jars, 1))
    page = f"""<!DOCTYPE html><html lang=es><meta charset=utf-8><title>Publicar {version} en CurseForge</title>
<style>body{{font:16px system-ui;max-width:950px;margin:2em auto;padding:0 1em;background:#1e1f22;color:#ddd}}
h1{{font-size:1.5em}}section{{background:#2b2d31;border-radius:8px;padding:1em;margin:1em 0}}h3{{margin:.2em 0 .5em}}
textarea{{width:100%;box-sizing:border-box;background:#111;color:#ccc;border:0;border-radius:4px;padding:.5em;font:13px monospace}}
button{{font-size:1em;padding:.35em 1em;margin:.2em 0;border:0;border-radius:6px;background:#f16436;color:#fff;cursor:pointer}}
button.ok{{background:#3ba55c}}table{{border-collapse:collapse;width:100%}}td{{padding:.3em .6em;border-bottom:1px solid #3a3c41}}
td:first-child{{width:15em;color:#aaa}}code{{color:#f8a07f}}a{{color:#f8a07f}}.warn{{background:#4a3a1a}}
.card:has(input:checked){{opacity:.45}}</style>
<h1>Publicar Traductor ES {version} en CurseForge</h1>
<p>Orden: los {len(jars)} jars (una tarjeta por jar; tildala cuando lo subas y se apaga), después la descripción.
Página del mod: <a href="{URL}" target=_blank>CurseForge</a>. Los botones naranjas copian su texto.</p>
<section class=warn><b>Ojo:</b> en Minecraft marcar <b>una sola versión</b> por jar, y revisar la lista al final
(1.21.1 y 1.21.11 están pegadas). Si la versión marcada no coincide con el jar, moderación lo rechaza y ese archivo
ya no se puede reenviar. Arrastrar los jars desde Dolphin (el selector abre la carpeta anterior → «duplicate»).</section>
<h2>1. Los {len(jars)} jars</h2>{cards}
{box("changelog", "Changelog (el mismo para todos)", "Editor en modo Markdown.", changelog, "10em")}
{box("desc", "2. Descripción del proyecto", "Editar la descripción del mod → modo Markdown → borrar todo y pegar.", desc, "10em")}
{reply}
<script>function done(b){{b.dataset.l=b.dataset.l||b.textContent;b.textContent='¡Copiado!';b.classList.add('ok');
setTimeout(()=>{{b.textContent=b.dataset.l;b.classList.remove('ok')}},1500)}}
function write(s,b){{(navigator.clipboard?navigator.clipboard.writeText(s):Promise.reject()).catch(()=>{{const t=document.createElement('textarea');
t.value=s;document.body.append(t);t.select();document.execCommand('copy');t.remove()}}).finally(()=>done(b))}}
function cp(b){{write(b.dataset.t,b)}}function cpId(id,b){{write(document.getElementById(id).value,b)}}</script></html>"""
    out = folder / "copiar.html"
    out.write_text(page, encoding="utf-8")
    print(f"{out} ({len(jars)} jars)")


if __name__ == "__main__":
    main()
