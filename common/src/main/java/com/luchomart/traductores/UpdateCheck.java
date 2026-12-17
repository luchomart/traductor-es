package com.luchomart.traductores;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Si salió una versión nueva del mod. Lee version.json del repo de traducciones, que lo escribe
 * tools/aviso_version.py después de que CurseForge aprueba los jars:
 * <pre>{"formato": 1, "versiones": {"fabric-1.20.1": {"version": "1.8.1", "novedades": "…"}}}</pre>
 * Cada jar mira solo lo suyo: puede salir una versión para un Minecraft y no para los otros. Solo avisa: no baja nada.
 * No usa nada de Minecraft: se prueba en los tests.
 */
public final class UpdateCheck {
    static final String URL = SharedTranslations.BASE_URL + "version.json";
    /** Fijo acá y no en version.json: así el archivo nunca puede mandar al jugador a otra página. */
    public static final String PAGE = "https://www.curseforge.com/minecraft/mc-mods/traductor-es-ai-spanish-translator/files";
    private static final int MAX_NEWS = 120;

    /** El jar instalado: module es la carpeta de la que salió (loader y Minecraft, "fabric-1.20.1"). */
    public record Installed(String module, String version) {}

    /** La versión nueva y qué trae, en pocas palabras (puede estar vacío). */
    public record Available(String version, String news) {}

    private UpdateCheck() {}

    /** Lo que Gradle anotó en el jar (ver el build.gradle de la raíz), o null si no está. */
    public static Installed installed() {
        try (InputStream in = UpdateCheck.class.getResourceAsStream("/traductor_es-version.properties")) {
            if (in == null) return null;
            Properties p = new Properties();
            p.load(in);
            String module = p.getProperty("modulo"), version = p.getProperty("version");
            return module == null || version == null ? null : new Installed(module, version);
        } catch (IOException e) {
            return null;
        }
    }

    /** La versión nueva para este jar, o null si ya es la última. Lanza si no se pudo bajar o leer. */
    public static Available check(Installed mine, SharedTranslations.Downloader http) throws IOException {
        byte[] body = http.get(URL);
        try {
            return parse(new String(body, StandardCharsets.UTF_8), mine);
        } catch (RuntimeException e) {
            throw new IOException("version.json inválido: " + e, e);
        }
    }

    static Available parse(String json, Installed mine) {
        JsonObject versions = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("versiones");
        JsonElement e = versions == null ? null : versions.get(mine.module());
        if (e == null || !e.isJsonObject()) return null;
        JsonObject o = e.getAsJsonObject();
        if (!o.has("version")) return null;
        String version = o.get("version").getAsString();
        if (!isVersion(version) || !isVersion(mine.version()) || compare(version, mine.version()) <= 0) return null;
        String news = o.has("novedades") ? o.get("novedades").getAsString().replaceAll("[\\p{Cntrl}§]", " ").strip() : "";
        return new Available(version, news.length() > MAX_NEWS ? news.substring(0, MAX_NEWS) : news);
    }

    private static boolean isVersion(String v) {
        return v.matches("\\d{1,6}(\\.\\d{1,6}){0,3}");
    }

    /** Número por número (1.10.0 es más nueva que 1.9.0; 1.8 y 1.8.0 son la misma). */
    static int compare(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int c = Integer.compare(i < x.length ? Integer.parseInt(x[i]) : 0, i < y.length ? Integer.parseInt(y[i]) : 0);
            if (c != 0) return c;
        }
        return 0;
    }
}
