package com.luchomart.traductores;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Misiones de FTB Quests en el formato con archivos de idioma (config/ftbquests/quests/lang/en_us.snbt, es_es.snbt…).
 * Cada valor es un texto o una lista de renglones (las descripciones). FTB Quests usa el archivo del idioma del juego
 * y, si falta una clave, el inglés: alcanza con escribir lang/&lt;variante&gt;.snbt.
 * <p>
 * Si el modpack ya trae ese archivo, se conserva todo lo suyo y solo se agregan las claves que faltan. El original se
 * guarda aparte para poder rearmar el archivo en cada traducción (y se renueva si el modpack lo actualiza).
 */
public final class FtbQuests {
    /** Namespace para el caché y la salida ("@" para que no choque con un mod). */
    public static final String NS = "@ftbquests";
    /** Renglones que no son texto: saltos de página e imágenes. */
    private static final Pattern SPECIAL = Pattern.compile("^\\{@?[a-z_]+(?::[^}]*)?}$");
    private static final Pattern TAG = Pattern.compile("<c(\\d+)>(.*?)</c\\1>", Pattern.DOTALL);
    /** Propiedades de estilo que se copian tal cual; con otras (translate, extra…) el renglón no se toca. */
    private static final Set<String> STYLE = Set.of("text", "color", "bold", "italic", "underlined", "strikethrough",
            "obfuscated", "font", "insertion", "clickEvent", "hoverEvent");
    private static final Gson GSON = new Gson();

    private FtbQuests() {}

    /** Las misiones de un modpack, listas para traducir. */
    public static final class Quests {
        final Path langDir;
        /** Carpeta del mod donde va la copia del oficial y la marca de lo escrito. */
        final Path state;
        final String target;
        /** Inglés, en el orden del archivo: clave → String o List&lt;String&gt;. */
        final Map<String, Object> english;
        /** Lo que ya está en el español de destino (oficial) y no se toca. */
        final Map<String, Object> base;
        /**
         * Lo oficial tal como está escrito en el archivo, que se escribe sin cambios: lo de base más las claves que no
         * están en inglés (el splitter las volvería a agregar y reescribiría el archivo).
         */
        final Map<String, String> baseRaw;
        /** Claves que faltan en base pero existen en otra variante del español. */
        final Map<String, Object> variant;

        Quests(Path langDir, Path state, String target, Map<String, Object> english, Map<String, String> baseRaw,
               Map<String, Object> base, Map<String, Object> variant) {
            this.langDir = langDir;
            this.state = state;
            this.target = target;
            this.english = english;
            this.baseRaw = baseRaw;
            this.base = base;
            this.variant = variant;
        }

        public int official() { return base.size(); }
        public int fromVariant() { return variant.size(); }
    }

    /** Carpeta de idiomas de las misiones, si el modpack usa ese formato. */
    static Path langDir() {
        return Platform.configDir().resolve("ftbquests/quests/lang");
    }

    /** Lee las misiones. Devuelve null si el modpack no tiene misiones en el formato con archivos de idioma. */
    public static Quests scan(String target, List<String> fallbacks) throws IOException {
        return scan(langDir(), Config.DIR.resolve("ftbquests"), target, fallbacks);
    }

    /**
     * @param dir   carpeta lang/ de las misiones
     * @param state carpeta del mod para la copia del oficial y la marca de lo escrito
     */
    static Quests scan(Path dir, Path state, String target, List<String> fallbacks) throws IOException {
        Map<String, Object> english = values(readLang(dir, "en_us", fileText(dir.resolve("en_us.snbt")), new java.util.HashSet<>()));
        if (english.isEmpty()) return null;
        Set<String> unmerged = new java.util.HashSet<>();
        Map<String, String> baseRaw = readLang(dir, target, officialText(dir, state, target), unmerged);
        Map<String, Object> base = values(baseRaw);
        base.keySet().retainAll(english.keySet());
        // Como en los mods: un "oficial" que es el inglés copiado se traduce como si no existiera. Salvo si viene de
        // la carpeta sin mezclar: al cargar el mundo, el splitter lo pondría encima de la traducción y reescribiría
        // el archivo (dejaría de ser de este mod). Se traduce en la pasada siguiente, ya mezclado.
        base.entrySet().removeIf(e -> !unmerged.contains(e.getKey()) && isEnglishCopy(english.get(e.getKey()), e.getValue()));
        baseRaw.keySet().removeIf(k -> english.containsKey(k) && !base.containsKey(k));
        Map<String, Object> variant = new LinkedHashMap<>();
        for (String v : fallbacks) {
            values(readLang(dir, v, fileText(dir.resolve(v + ".snbt")), new java.util.HashSet<>())).forEach((k, val) -> {
                if (english.containsKey(k) && !base.containsKey(k) && !isEnglishCopy(english.get(k), val)) variant.putIfAbsent(k, val);
            });
        }
        return new Quests(dir, state, target, english, baseRaw, base, variant);
    }

    private static Map<String, Object> values(Map<String, String> raw) {
        Map<String, Object> out = new LinkedHashMap<>();
        raw.forEach((k, v) -> out.put(k, value(v)));
        return out;
    }

    private static String fileText(Path file) throws IOException {
        return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
    }

    /**
     * Un idioma como lo arma FTB Quests Lang Splitter (ATM10 lo trae): el archivo lang/&lt;idioma&gt;.snbt más la
     * carpeta lang/&lt;idioma&gt;/, con un archivo por capítulo. Al cargar un mundo, el splitter mezcla los .snbt de la
     * carpeta encima del archivo y los renombra a .snbt_merged. Por eso los .snbt pisan al archivo (todavía no se
     * mezclaron; en un modpack recién instalado puede no haber archivo) y los .snbt_merged solo cuentan si falta la
     * clave (el archivo ya los tiene, quizá más nuevos). Un archivo de la carpeta que no se entiende se saltea.
     * Devuelve cada valor tal como está escrito ({@link #parseRaw}).
     *
     * @param unmerged recibe las claves que vienen de archivos de la carpeta todavía sin mezclar
     */
    static Map<String, String> readLang(Path dir, String lang, String fileText, Set<String> unmerged) throws IOException {
        Map<String, String> out = new LinkedHashMap<>();
        Path folder = dir.resolve(lang);
        for (Path p : folderFiles(folder, ".snbt_merged")) readPart(p).forEach(out::putIfAbsent);
        out.putAll(parseRaw(fileText));
        for (Path p : folderFiles(folder, ".snbt")) {
            Map<String, String> part = readPart(p);
            out.putAll(part);
            unmerged.addAll(part.keySet());
        }
        return out;
    }

    private static List<Path> folderFiles(Path folder, String suffix) throws IOException {
        if (!Files.isDirectory(folder)) return List.of();
        try (var s = Files.walk(folder)) {
            return s.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(suffix))
                    .sorted().toList();
        }
    }

    private static Map<String, String> readPart(Path file) {
        try {
            return parseRaw(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            return Map.of();
        }
    }

    /** El texto oficial es el inglés copiado tal cual (mismo criterio que los archivos de idioma de los mods). */
    static boolean isEnglishCopy(Object english, Object spanish) {
        return english != null && Validator.isEnglishCopy(joined(english), joined(spanish));
    }

    @SuppressWarnings("unchecked")
    private static String joined(Object value) {
        return value instanceof String s ? s : String.join("\n", (List<String>) value);
    }

    /**
     * El archivo de destino tal como lo trae el modpack. Si el que está en la carpeta lo escribió este mod, se usa
     * la copia del original; si no (no existe, o el modpack lo cambió), lo que haya en la carpeta.
     */
    private static String officialText(Path dir, Path state, String target) throws IOException {
        Path file = dir.resolve(target + ".snbt");
        Path backup = backupFile(state, target), mark = markFile(state, target);
        if (!Files.isRegularFile(file)) {
            Files.deleteIfExists(backup);
            return "";
        }
        String current = Files.readString(file, StandardCharsets.UTF_8);
        boolean ours = Files.isRegularFile(mark) && Files.readString(mark).trim().equals(hash(current));
        if (ours) return Files.isRegularFile(backup) ? Files.readString(backup, StandardCharsets.UTF_8) : "";
        Files.createDirectories(backup.getParent());
        Files.writeString(backup, current, StandardCharsets.UTF_8);
        return current;
    }

    private static Path backupFile(Path state, String target) {
        return state.resolve("original_" + target + ".snbt");
    }

    private static Path markFile(Path state, String target) {
        return state.resolve("escrito_" + target + ".txt");
    }

    /**
     * Recorre los textos a traducir (los que no están en el oficial ni en otra variante).
     * La clave de cada unidad es la clave del archivo, con "#n" para el renglón n de una lista.
     */
    public static void extract(Quests q, BiConsumer<String, String> out) {
        q.english.forEach((key, value) -> {
            if (q.base.containsKey(key) || q.variant.containsKey(key)) return;
            if (value instanceof String s) {
                String t = translatable(s);
                if (t != null) out.accept(key, t);
            } else {
                @SuppressWarnings("unchecked") List<String> lines = (List<String>) value;
                for (int i = 0; i < lines.size(); i++) {
                    String t = translatable(lines.get(i));
                    if (t != null) out.accept(key + "#" + i, t);
                }
            }
        });
    }

    /**
     * Escribe lang/&lt;variante&gt;.snbt: lo oficial, lo de otras variantes y lo traducido (lo que falte queda en
     * inglés). Devuelve true si el archivo cambió.
     */
    public static boolean write(Quests q, Map<String, String> translations) throws IOException {
        Map<String, Object> merged = new LinkedHashMap<>();
        boolean any = !q.base.isEmpty() || !q.variant.isEmpty();
        for (Map.Entry<String, Object> e : q.english.entrySet()) {
            String key = e.getKey();
            if (q.base.containsKey(key)) { merged.put(key, rawOrValue(q, key)); continue; }
            if (q.variant.containsKey(key)) { merged.put(key, q.variant.get(key)); continue; }
            if (e.getValue() instanceof String s) {
                String t = translations.get(key);
                if (t != null) { merged.put(key, restore(s, t)); any = true; }
            } else {
                @SuppressWarnings("unchecked") List<String> lines = (List<String>) e.getValue();
                List<String> out = new ArrayList<>(lines.size());
                boolean translated = false;
                for (int i = 0; i < lines.size(); i++) {
                    String t = translations.get(key + "#" + i);
                    if (t != null) translated = true;
                    out.add(t == null ? lines.get(i) : restore(lines.get(i), t));
                }
                if (translated) { merged.put(key, out); any = true; }
            }
        }
        // Claves propias del oficial que ya no están en inglés: se conservan.
        q.baseRaw.forEach((key, raw) -> merged.putIfAbsent(key, new Raw(raw)));
        if (!any) return false;

        String text = format(merged);
        Path file = q.langDir.resolve(q.target + ".snbt");
        if (Files.isRegularFile(file) && Files.readString(file, StandardCharsets.UTF_8).equals(text)) return false;
        Files.writeString(file, text, StandardCharsets.UTF_8);
        Path mark = markFile(q.state, q.target);
        Files.createDirectories(mark.getParent());
        Files.writeString(mark, hash(text));
        return true;
    }

    /** Lo oficial tal como estaba escrito, si se conoce. */
    private static Object rawOrValue(Quests q, String key) {
        String raw = q.baseRaw.get(key);
        return raw != null ? new Raw(raw) : q.base.get(key);
    }

    // ---------- Formato viejo: textos dentro de los capítulos ----------

    /** Campos con textos en los archivos del formato viejo. */
    private static final Set<String> OLD_KEYS = Set.of("title", "subtitle", "description", "hover");
    /** Campos de texto de los objetos de FTB Quests: un String o una lista de renglones. */
    private static final List<String> OBJECT_FIELDS = List.of("title", "subtitle", "description");

    /**
     * Los textos del formato viejo, sin repetir: clave → renglón. Devuelve null si el modpack no tiene misiones. Los
     * archivos del modpack no se tocan: la traducción va a un archivo propio y {@link #applyOld} la aplica en memoria.
     */
    public static Map<String, String> scanOld() throws IOException {
        Path dir = Platform.configDir().resolve("ftbquests/quests");
        return Files.isDirectory(dir.resolve("chapters")) ? scanOld(dir) : null;
    }

    static Map<String, String> scanOld(Path dir) throws IOException {
        Map<String, String> lines = new LinkedHashMap<>();
        List<Path> files;
        try (java.util.stream.Stream<Path> walk = Files.walk(dir)) {
            files = walk.filter(p -> p.toString().endsWith(".snbt")).sorted().toList();
        }
        for (Path file : files) {
            try {
                collectOldTexts(Files.readString(file, StandardCharsets.UTF_8), line -> {
                    if (translatable(line) != null) lines.putIfAbsent("old." + hash(line).substring(0, 16), line);
                });
            } catch (RuntimeException e) {
                TraductorES.LOG.warn("[Traductor ES] No se pudo leer {}: {}", file.getFileName(), e.toString());
            }
        }
        return lines;
    }

    /** Recorre un archivo buscando title, subtitle, description y hover, a cualquier profundidad. */
    static void collectOldTexts(String snbt, java.util.function.Consumer<String> out) {
        Reader r = new Reader(snbt, true);
        while (!r.eof()) {
            char c = r.peek();
            if (c == '"' || c == '\'') { r.string(); continue; }
            if (!Character.isLetterOrDigit(c) && c != '_') { r.i++; continue; }
            int start = r.i;
            while (!r.eof() && (Character.isLetterOrDigit(r.peek()) || r.peek() == '_')) r.i++;
            String word = snbt.substring(start, r.i);
            r.skip();
            if (!r.eat(':') || !OLD_KEYS.contains(word)) continue;
            r.skip();
            if (r.peek() == '"' || r.peek() == '\'') {
                out.accept(r.string());
            } else if (r.eat('[')) {
                for (r.skip(); r.peek() == '"' || r.peek() == '\''; r.skip()) out.accept(r.string());
            }
        }
    }

    private static Path oldFile(String target) {
        return Config.DIR.resolve("ftbquests/textos_" + target + ".json");
    }

    /** Guarda renglón original → traducción. Devuelve true si el archivo cambió. */
    public static boolean writeOld(String target, Map<String, String> lines, Map<String, String> translations) throws IOException {
        return writeOld(oldFile(target), lines, translations);
    }

    static boolean writeOld(Path file, Map<String, String> lines, Map<String, String> translations) throws IOException {
        Map<String, String> out = new java.util.TreeMap<>();
        lines.forEach((key, line) -> {
            String t = translations.get(key);
            if (t != null) out.put(line, restore(line, t));
        });
        String json = new com.google.gson.GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(out);
        if (Files.isRegularFile(file) && Files.readString(file, StandardCharsets.UTF_8).equals(json)) return false;
        if (out.isEmpty() && !Files.exists(file)) return false;
        Files.createDirectories(file.getParent());
        Files.writeString(file, json, StandardCharsets.UTF_8);
        return true;
    }

    /** Traducción → original de lo aplicado en memoria, para no guardar el español si se edita una misión. */
    private static volatile Map<String, String> originals = Map.of();

    /** Solo si el juego está en el español de destino y la opción "Libros y misiones" está prendida. */
    static boolean shouldApplyOld(String configuredTarget, String gameLanguage, boolean translateBooks) {
        return translateBooks && gameLanguage != null && gameLanguage.equals(SpanishTarget.resolve(configuredTarget, gameLanguage));
    }

    /**
     * Cambia los textos de las misiones ya cargadas en el cliente. FTB Quests es opcional: se llega a sus objetos
     * por reflexión y, si algo no coincide, las misiones quedan en inglés.
     */
    public static void applyOld(Object questFile, String gameLanguage) {
        originals = Map.of();
        Config cfg = Config.get();
        if (!shouldApplyOld(cfg.targetLanguage, gameLanguage, cfg.translateBooks)) return;
        Path file = oldFile(gameLanguage);
        if (!Files.isRegularFile(file)) return;
        try {
            Map<String, String> texts = new java.util.HashMap<>();
            JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject()
                    .entrySet().forEach(e -> texts.put(e.getKey(), e.getValue().getAsString()));
            TraductorES.LOG.info("[Traductor ES] Misiones: {} textos en español", applyTexts(questFile, texts));
            originals = reverse(texts);
        } catch (Exception e) {
            TraductorES.LOG.warn("[Traductor ES] No se pudieron aplicar las misiones traducidas: {}", e.toString());
        }
    }

    /** Traducción → original. Si dos originales dieron la misma traducción no se sabe cuál era: se deja afuera. */
    static Map<String, String> reverse(Map<String, String> texts) {
        Map<String, String> out = new java.util.HashMap<>();
        java.util.Set<String> ambiguous = new java.util.HashSet<>();
        texts.forEach((original, translated) -> {
            if (out.putIfAbsent(translated, original) != null) ambiguous.add(translated);
        });
        out.keySet().removeAll(ambiguous);
        return out;
    }

    /** El original de un texto ya aplicado en memoria, o null si no es una traducción nuestra. */
    public static String originalOf(String translated) {
        return originals.get(translated);
    }

    static int applyTexts(Object questFile, Map<String, String> texts) throws ReflectiveOperationException {
        int changed = 0;
        for (Object object : (java.util.Collection<?>) questFile.getClass().getMethod("getAllObjects").invoke(questFile)) {
            for (String field : OBJECT_FIELDS) changed += replaceField(object, field, texts);
            if (publicField(object, "images") != null && publicField(object, "images").get(object) instanceof List<?> images) {
                for (Object image : images) changed += replaceField(image, "hover", texts);
            }
        }
        // Lo que ya se haya armado con el inglés se vuelve a armar.
        questFile.getClass().getMethod("clearCachedData").invoke(questFile);
        return changed;
    }

    private static int replaceField(Object object, String name, Map<String, String> texts) throws IllegalAccessException {
        java.lang.reflect.Field field = publicField(object, name);
        if (field == null) return 0;
        Object value = field.get(object);
        if (value instanceof String s && texts.containsKey(s)) {
            field.set(object, texts.get(s));
            return 1;
        }
        int changed = 0;
        if (value instanceof List<?> list) {
            @SuppressWarnings("unchecked") List<Object> lines = (List<Object>) list;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i) instanceof String s && texts.containsKey(s)) {
                    lines.set(i, texts.get(s));
                    changed++;
                }
            }
        }
        return changed;
    }

    private static java.lang.reflect.Field publicField(Object object, String name) {
        try {
            return object.getClass().getField(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    // ---------- Renglones ----------

    /**
     * El texto para la IA, o null si el renglón no se traduce (vacío, salto de página, imagen o JSON raro).
     * Los renglones JSON ({"text": "…", "color": …}) se pasan como texto con etiquetas &lt;cN&gt;…&lt;/cN&gt; para que
     * la IA pueda reordenar las partes; al volver se rearma el JSON con el mismo estilo.
     */
    static String translatable(String line) {
        String s = line.strip();
        if (s.isEmpty() || SPECIAL.matcher(s).matches()) return null;
        if (!isJson(s)) return line;
        List<JsonElement> parts = jsonParts(s);
        if (parts == null) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            JsonElement p = parts.get(i);
            if (p.isJsonPrimitive()) sb.append(p.getAsString());
            else sb.append("<c").append(i).append('>').append(p.getAsJsonObject().get("text").getAsString()).append("</c").append(i).append('>');
        }
        String text = sb.toString();
        return text.isBlank() ? null : text;
    }

    /** El renglón final a partir del original y la traducción (rearma el JSON si hacía falta). */
    static String restore(String original, String translated) {
        String s = original.strip();
        if (!isJson(s)) return translated;
        List<JsonElement> parts = jsonParts(s);
        if (parts == null) return original;
        JsonArray out = new JsonArray();
        Matcher m = TAG.matcher(translated);
        int last = 0;
        while (m.find()) {
            if (m.start() > last) out.add(new JsonPrimitive(translated.substring(last, m.start())));
            int i = Integer.parseInt(m.group(1));
            if (i >= parts.size() || !parts.get(i).isJsonObject()) return original;
            JsonObject styled = parts.get(i).getAsJsonObject().deepCopy();
            styled.addProperty("text", m.group(2));
            out.add(styled);
            last = m.end();
        }
        if (last < translated.length()) out.add(new JsonPrimitive(translated.substring(last)));
        if (s.startsWith("{") && out.size() == 1 && out.get(0).isJsonObject()) return GSON.toJson(out.get(0));
        return GSON.toJson(out);
    }

    /** Si el renglón es un texto JSON de Minecraft. "[Nota] …" empieza con corchete pero es texto común. */
    private static boolean isJson(String s) {
        // Sin comillas no es JSON de Minecraft (Gson aceptaría "[Nota]" como lista de una palabra).
        if (!s.startsWith("[") && !s.startsWith("{") || !s.contains("\"")) return false;
        try {
            JsonElement e = JsonParser.parseString(s);
            return e.isJsonArray() || e.isJsonObject();
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Las partes de un renglón JSON (textos sueltos y objetos con "text"), o null si tiene algo que no se sabe rearmar. */
    private static List<JsonElement> jsonParts(String s) {
        JsonElement root = JsonParser.parseString(s);
        List<JsonElement> parts = new ArrayList<>();
        if (root.isJsonObject()) parts.add(root);
        else if (root.isJsonArray()) root.getAsJsonArray().forEach(parts::add);
        else return null;
        for (JsonElement p : parts) {
            if (p.isJsonPrimitive() && p.getAsJsonPrimitive().isString()) continue;
            if (!p.isJsonObject()) return null;
            JsonObject o = p.getAsJsonObject();
            if (!o.has("text") || !o.get("text").isJsonPrimitive()) return null;
            for (String k : o.keySet()) if (!STYLE.contains(k)) return null;
        }
        return parts;
    }

    // ---------- SNBT ----------

    /** Lee un archivo de idioma: { clave: "texto", clave: ["renglón", …] }. */
    static Map<String, Object> parse(String text) {
        Map<String, Object> out = new LinkedHashMap<>();
        parseRaw(text).forEach((key, raw) -> out.put(key, value(raw)));
        return out;
    }

    /**
     * Como {@link #parse}, pero cada valor tal cual está escrito en el archivo. Al leer, \\n y \n quedan iguales: lo
     * oficial se vuelve a escribir así, sin cambiar un byte (si no, FTB Quests Lang Splitter lo ve distinto, lo
     * reemplaza y reescribe el archivo del mod).
     */
    static Map<String, String> parseRaw(String text) {
        Map<String, String> out = new LinkedHashMap<>();
        Reader r = new Reader(text);
        r.skip();
        if (!r.eat('{')) return out;
        while (true) {
            r.skip();
            if (r.eof() || r.eat('}')) break;
            String key = r.peek() == '"' || r.peek() == '\'' ? r.string() : r.bare();
            r.skip();
            if (!r.eat(':')) throw new IllegalArgumentException("Falta ':' después de " + key);
            r.skip();
            int start = r.i;
            if (r.eat('[')) {
                while (true) {
                    r.skip();
                    if (r.eat(']')) break;
                    r.string();
                }
            } else {
                r.string();
            }
            out.put(key, text.substring(start, r.i));
        }
        return out;
    }

    /** Un valor ya separado por {@link #parseRaw}: un texto o una lista de renglones. */
    private static Object value(String raw) {
        Reader r = new Reader(raw);
        if (!r.eat('[')) return r.string();
        List<String> lines = new ArrayList<>();
        while (true) {
            r.skip();
            if (r.eat(']')) break;
            lines.add(r.string());
        }
        return lines;
    }

    /** Un valor que se escribe tal como estaba en el archivo. */
    private record Raw(String text) {}

    /** Escribe en el mismo formato que FTB Quests (tabulaciones, una clave por renglón). */
    static String format(Map<String, Object> values) {
        StringBuilder sb = new StringBuilder("{\n");
        values.forEach((key, value) -> {
            sb.append('\t').append(key).append(": ");
            if (value instanceof Raw raw) {
                sb.append(raw.text());
            } else if (value instanceof String s) {
                sb.append(quote(s));
            } else {
                @SuppressWarnings("unchecked") List<String> lines = (List<String>) value;
                if (lines.size() == 1) sb.append('[').append(quote(lines.get(0))).append(']');
                else {
                    sb.append("[\n");
                    for (String l : lines) sb.append("\t\t").append(quote(l)).append('\n');
                    sb.append("\t]");
                }
            }
            sb.append('\n');
        });
        return sb.append("}\n").toString();
    }

    /**
     * Al leer, "\n" (y \t, \r, \f, \b) queda como barra + letra; acá se escribe igual, sin doblar la barra: si no,
     * FTB Quests lee "\\n" y muestra «\n» en la misión en vez del salto de línea.
     */
    private static String quote(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 2).append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length() && "ntrfb".indexOf(s.charAt(i + 1)) >= 0) sb.append(c).append(s.charAt(++i));
            else if (c == '\\' || c == '"') sb.append('\\').append(c);
            else sb.append(c);
        }
        return sb.append('"').toString();
    }

    static String hash(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Lector mínimo de SNBT: claves sueltas o entre comillas, textos, listas, comas y espacios. */
    private static final class Reader {
        private final String s;
        private int i;

        /** Como lee FTB Library los capítulos: \\n y compañía son el carácter real y un escape desconocido se descarta. */
        private final boolean ftbEscapes;

        Reader(String s) { this(s, false); }

        Reader(String s, boolean ftbEscapes) { this.s = s; this.ftbEscapes = ftbEscapes; }

        private void appendFtbEscape(StringBuilder sb, char n) {
            switch (n) {
                case 'n' -> sb.append('\n');
                case 't' -> sb.append('\t');
                case 'r' -> sb.append('\r');
                case 'f' -> sb.append('\f');
                case 'b' -> sb.append('\b');
                case '"', '\\' -> sb.append(n);
                default -> {}
            }
        }

        boolean eof() { return i >= s.length(); }

        char peek() { return eof() ? 0 : s.charAt(i); }

        boolean eat(char c) {
            if (peek() != c) return false;
            i++;
            return true;
        }

        void skip() {
            while (!eof() && (Character.isWhitespace(peek()) || peek() == ',')) i++;
        }

        String bare() {
            int start = i;
            while (!eof() && peek() != ':' && !Character.isWhitespace(peek())) i++;
            return s.substring(start, i);
        }

        String string() {
            char q = peek();
            if (q != '"' && q != '\'') throw new IllegalArgumentException("Se esperaba un texto en la posición " + i);
            i++;
            StringBuilder sb = new StringBuilder();
            while (!eof()) {
                char c = s.charAt(i++);
                if (c == '\\' && !eof()) {
                    // Solo \" y \\ son escapes; "\&" (un & literal de FTB Quests) se conserva tal cual.
                    char n = s.charAt(i++);
                    if (ftbEscapes) { appendFtbEscape(sb, n); continue; }
                    if (n != '"' && n != '\'' && n != '\\') sb.append('\\');
                    sb.append(n);
                }
                else if (c == q) return sb.toString();
                else sb.append(c);
            }
            throw new IllegalArgumentException("Texto sin cerrar");
        }
    }
}
