package com.luchomart.traductores;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class FtbQuestsTest {
    private static final String SAMPLE = """
            {
            \tchapter.061E43DCC3E0E302.title: "Welcome"
            \tchapter.29669B3D02C7D3D3.title: "Tips \\\\&\\\\ Tricks"
            \tquest.007CD364F96C2912.quest_desc: ["Want to run faster? &aFree Runners&r won't help."]
            \tquest.0113FC4C63E64DEE.quest_desc: [
            \t\t"The &3Cast Iron Ingots&r seem useful."
            \t\t""
            \t\t"{@pagebreak}"
            \t\t"{image:ftbquests:textures/logo.png width:100 height:50}"
            \t]
            \tquest.016E959A387A1E03.title: "{\\"text\\": \\"Purple Chalk\\", \\"color\\": \\"#9D7AD0\\"}"
            }
            """;

    @Test
    void leeTextosYListas() {
        Map<String, Object> m = FtbQuests.parse(SAMPLE);
        assertEquals("Welcome", m.get("chapter.061E43DCC3E0E302.title"));
        assertEquals("Tips \\&\\ Tricks", m.get("chapter.29669B3D02C7D3D3.title"));
        assertEquals(List.of("The &3Cast Iron Ingots&r seem useful.", "", "{@pagebreak}",
                "{image:ftbquests:textures/logo.png width:100 height:50}"), m.get("quest.0113FC4C63E64DEE.quest_desc"));
        assertEquals("{\"text\": \"Purple Chalk\", \"color\": \"#9D7AD0\"}", m.get("quest.016E959A387A1E03.title"));
    }

    @Test
    void conservaElAmpersandEscapadoSinDoblarlo() {
        // Así lo escribió a mano el traductor oficial de OceanBlock: \& sin duplicar la barra.
        Map<String, Object> m = FtbQuests.parse("{\n\tq.title: \"Slice \\&\\ Splice\"\n}");
        assertEquals("Slice \\&\\ Splice", m.get("q.title"));
        assertEquals(m, FtbQuests.parse(FtbQuests.format(m)));
    }

    @Test
    void conservaLosSaltosDeLineaEscritosComoTexto() {
        // FTB Quests lee \n como salto: escrito como \\n mostraría «\n» en la misión.
        String text = "{\n\tq.title: \"Line\\nTwo\"\n\tq.desc: [\"Tab\\there\"]\n}\n";
        assertEquals(text, FtbQuests.format(FtbQuests.parse(text)));
    }

    @Test
    void escribirYLeerDaLoMismo() {
        Map<String, Object> m = FtbQuests.parse(SAMPLE);
        assertEquals(m, FtbQuests.parse(FtbQuests.format(m)));
    }

    @Test
    void saltaRenglonesQueNoSonTexto() {
        assertNull(FtbQuests.translatable(""));
        assertNull(FtbQuests.translatable("{@pagebreak}"));
        assertNull(FtbQuests.translatable("{image:ftbquests:textures/logo.png width:100 height:50}"));
        assertEquals("[Nota] Hay que tener cuidado", FtbQuests.translatable("[Nota] Hay que tener cuidado"));
        // JSON con algo que no se sabe rearmar: no se toca.
        assertNull(FtbQuests.translatable("[{\"translate\": \"item.minecraft.stone\"}]"));
    }

    @Test
    void jsonConColoresSeTraduceComoEtiquetas() {
        String line = "[\"Using \", {\"text\": \"Lime\", \"color\": \"#E2FC97\"}, \" chalk, you can attract a \", {\"text\": \"Djinni\", \"color\": \"#FF5555\"}, \".\"]";
        assertEquals("Using <c1>Lime</c1> chalk, you can attract a <c3>Djinni</c3>.", FtbQuests.translatable(line));
        // La IA puede cambiar el orden de las partes.
        String out = FtbQuests.restore(line, "Con tiza <c1>lima</c1> podés atraer a un <c3>Djinni</c3>.");
        assertEquals("[\"Con tiza \",{\"text\":\"lima\",\"color\":\"#E2FC97\"},\" podés atraer a un \",{\"text\":\"Djinni\",\"color\":\"#FF5555\"},\".\"]", out);
    }

    @Test
    void tituloJsonSigueSiendoUnObjeto() {
        String title = "{\"text\": \"Purple Chalk\", \"color\": \"#9D7AD0\"}";
        assertEquals("<c0>Purple Chalk</c0>", FtbQuests.translatable(title));
        assertEquals("{\"text\":\"Tiza violeta\",\"color\":\"#9D7AD0\"}", FtbQuests.restore(title, "<c0>Tiza violeta</c0>"));
    }

    @Test
    void protegeLosCodigosDeColorConAmpersand() {
        Masker.Masked m = Masker.mask("The &3Cast Iron Ingots&r seem useful.");
        assertEquals("The ⟦1⟧Cast Iron Ingots⟦2⟧ seem useful.", m.text());
        assertNotNull(Validator.check("&aFree Runners&r", "&aZapatillas&r") == null ? "ok" : null);
        assertNotNull(Validator.check("&aFree Runners&r", "Zapatillas&r"));
    }

    /** Con el archivo real de un modpack (si está en esta PC): leer y reescribir no cambia nada. */
    @Test
    void archivoRealDeUnModpack() throws Exception {
        Path real = Path.of(System.getProperty("user.home"),
                ".local/share/PrismLauncher/instances/FTB OceanBlock 2/.minecraft/config/ftbquests/quests/lang/en_us.snbt");
        assumeTrue(Files.isRegularFile(real));
        String text = Files.readString(real);
        Map<String, Object> m = FtbQuests.parse(text);
        assertTrue(m.size() > 1000);
        assertEquals(text, FtbQuests.format(m));
    }

    // ---------- Formato viejo ----------

    private static final String CHAPTER = """
            {
            \tfilename: "title_is_not_a_key"
            \timages: [{ hover: ["Wiki", "&oIn case"], image: "ae2:item/blank_pattern", x: -2.5d }]
            \tquests: [{
            \t\tdescription: [
            \t\t\t"Welcome to &eChapter 3&r."
            \t\t\t""
            \t\t\t"{@pagebreak}"
            \t\t\t"{\\"text\\": \\"Purple\\", \\"color\\": \\"#9D7AD0\\"}"
            \t\t]
            \t\tsubtitle: "Say \\"hi\\""
            \t\ttasks: [{ title: "Get it", item: { id: "minecraft:stone" } }]
            \t\ttitle: "Welcome to &eChapter 3&r."
            \t}]
            }
            """;

    @Test
    void formatoViejoJuntaLosTextosSinRepetir(@org.junit.jupiter.api.io.TempDir Path dir) throws Exception {
        Files.createDirectories(dir.resolve("chapters"));
        Files.writeString(dir.resolve("chapters/a.snbt"), CHAPTER);
        Files.writeString(dir.resolve("chapter_groups.snbt"), "{ chapter_groups: [{ id: \"1\", title: \"Side\" }] }");
        var lines = List.copyOf(FtbQuests.scanOld(dir).values());
        assertEquals(java.util.Set.of("Side", "Wiki", "&oIn case", "Welcome to &eChapter 3&r.",
                "{\"text\": \"Purple\", \"color\": \"#9D7AD0\"}", "Say \"hi\"", "Get it"), java.util.Set.copyOf(lines));
        assertEquals(7, lines.size());
    }

    @Test
    void formatoViejoAvisaSiElArchivoEstaRoto() {
        assertThrows(IllegalArgumentException.class, () -> FtbQuests.collectOldTexts("{ title: \"sin cerrar", t -> {}));
    }

    @Test
    void formatoViejoGuardaOriginalYTraduccion(@org.junit.jupiter.api.io.TempDir Path dir) throws Exception {
        Path file = dir.resolve("sub/textos.json");
        String json = "{\"text\": \"Purple\", \"color\": \"#9D7AD0\"}";
        var lines = Map.of("a", "Get it", "b", json, "c", "Sin traducir");
        var translated = Map.of("a", "Conseguilo", "b", "<c0>Violeta</c0>");
        assertTrue(FtbQuests.writeOld(file, lines, translated));
        assertFalse(FtbQuests.writeOld(file, lines, translated));
        var saved = com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertEquals("Conseguilo", saved.get("Get it").getAsString());
        assertEquals("Violeta", com.google.gson.JsonParser.parseString(saved.get(json).getAsString()).getAsJsonObject().get("text").getAsString());
        assertFalse(saved.has("Sin traducir"));
    }

    public static final class FakeImage {
        public List<String> hover = new java.util.ArrayList<>(List.of("Wiki"));
    }

    public static final class FakeChapter {
        public String title = "Start";
        public final List<String> subtitle = new java.util.ArrayList<>(List.of("Sub", "Otro"));
        public final List<FakeImage> images = List.of(new FakeImage());
    }

    public static final class FakeQuest {
        public String title = "Start";
        public String subtitle = "";
        public final List<String> description = new java.util.ArrayList<>(List.of("Line", "", "{@pagebreak}"));
    }

    public static final class FakeFile {
        final FakeChapter chapter = new FakeChapter();
        final FakeQuest quest = new FakeQuest();
        boolean cleared;
        public java.util.Collection<Object> getAllObjects() { return List.of(chapter, quest); }
        public void clearCachedData() { cleared = true; }
    }

    @Test
    void formatoViejoCambiaLosTextosEnMemoria() throws Exception {
        FakeFile f = new FakeFile();
        int n = FtbQuests.applyTexts(f, Map.of("Start", "Inicio", "Sub", "Subtítulo", "Wiki", "Guía", "Line", "Renglón"));
        assertEquals(5, n);
        assertEquals("Inicio", f.chapter.title);
        assertEquals(List.of("Subtítulo", "Otro"), f.chapter.subtitle);
        assertEquals(List.of("Guía"), f.chapter.images.get(0).hover);
        assertEquals("Inicio", f.quest.title);
        assertEquals(List.of("Renglón", "", "{@pagebreak}"), f.quest.description);
        assertTrue(f.cleared);
    }

    @Test
    void formatoViejoLeeLosEscapesComoFtbLibrary() {
        List<String> out = new java.util.ArrayList<>();
        FtbQuests.collectOldTexts("{ title: \"Line\\nTwo\" subtitle: \"A \\\\& B\" description: [\"Say \\\"hi\\\"\", \"Raro\\q\"] }", out::add);
        assertEquals(List.of("Line\nTwo", "A \\& B", "Say \"hi\"", "Raro"), out);
    }

    @Test
    void formatoViejoSoloSeAplicaConElJuegoEnEseEspanol() {
        assertTrue(FtbQuests.shouldApplyOld("auto", "es_ar", true));
        assertTrue(FtbQuests.shouldApplyOld("es_ar", "es_ar", true));
        assertFalse(FtbQuests.shouldApplyOld("es_mx", "en_us", true));
        assertFalse(FtbQuests.shouldApplyOld("es_mx", "es_ar", true));
        assertFalse(FtbQuests.shouldApplyOld("auto", "en_us", true));
        assertFalse(FtbQuests.shouldApplyOld("auto", "es_ar", false));
    }

    @Test
    void lasTraduccionesAmbiguasNoVuelvenAlOriginal() {
        var originals = FtbQuests.reverse(Map.of("Start", "Inicio", "Stone", "Piedra", "stone", "Piedra"));
        assertEquals(Map.of("Inicio", "Start"), originals);
    }

    // ---------- Archivos de idioma: inglés copiado y carpetas de FTB Quests Lang Splitter ----------

    private static void write(Path file, String text) throws Exception {
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private static Map<String, String> pending(FtbQuests.Quests q) {
        Map<String, String> out = new java.util.LinkedHashMap<>();
        FtbQuests.extract(q, out::put);
        return out;
    }

    private static final String EN = """
            {
            \tchapter.1.title: "&fBasic Tools"
            \tchapter.2.title: "&fMekanism"
            \tchapter.3.title: "&fHello World"
            \tquest.4.quest_desc: ["Craft a pickaxe first.", "Then mine some stone."]
            }
            """;

    @Test
    void elInglesCopiadoEnElOficialSeTraduce(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        // Como ATM10 To the Sky: su es_es.snbt tiene casi todo en inglés.
        Path lang = tmp.resolve("lang");
        write(lang.resolve("en_us.snbt"), EN);
        write(lang.resolve("es_es.snbt"), """
                {
                \tchapter.1.title: "&fBasic Tools"
                \tchapter.2.title: "&fMekanism"
                \tchapter.3.title: "&fHola Mundo"
                \tquest.4.quest_desc: ["Craft a pickaxe first.", "Then mine some stone."]
                }
                """);
        var q = FtbQuests.scan(lang, tmp.resolve("estado"), "es_es", List.of());
        // Un nombre de una palabra cuenta como traducido, igual que en los mods.
        assertEquals(Set.of("chapter.2.title", "chapter.3.title"), q.base.keySet());
        assertEquals(Map.of("chapter.1.title", "&fBasic Tools", "quest.4.quest_desc#0", "Craft a pickaxe first.",
                "quest.4.quest_desc#1", "Then mine some stone."), pending(q));
    }

    @Test
    void unaVarianteConElInglesCopiadoNoSeUsa(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        Path lang = tmp.resolve("lang");
        write(lang.resolve("en_us.snbt"), EN);
        write(lang.resolve("es_mx.snbt"), """
                {
                \tchapter.1.title: "&fBasic Tools"
                \tchapter.3.title: "&fHola Mundo"
                }
                """);
        var q = FtbQuests.scan(lang, tmp.resolve("estado"), "es_es", List.of("es_mx"));
        assertEquals(Set.of("chapter.3.title"), q.variant.keySet());
        assertTrue(pending(q).containsKey("chapter.1.title"));
    }

    @Test
    void dosPasadasSiguenTraduciendoElInglesCopiado(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        Path lang = tmp.resolve("lang"), state = tmp.resolve("estado");
        write(lang.resolve("en_us.snbt"), EN);
        write(lang.resolve("es_es.snbt"), "{\n\tchapter.1.title: \"&fBasic Tools\"\n}\n");
        var q = FtbQuests.scan(lang, state, "es_es", List.of());
        assertTrue(FtbQuests.write(q, Map.of("chapter.1.title", "Herramientas básicas")));
        assertTrue(Files.readString(lang.resolve("es_es.snbt")).contains("Herramientas básicas"));

        // Segunda pasada: lo escrito por el mod no es oficial; el original del modpack sigue siendo el inglés copiado.
        var again = FtbQuests.scan(lang, state, "es_es", List.of());
        assertTrue(again.base.isEmpty());
        assertTrue(pending(again).containsKey("chapter.1.title"));
        assertFalse(FtbQuests.write(again, Map.of("chapter.1.title", "Herramientas básicas")));
    }

    @Test
    void modpackRecienInstaladoConSoloLasCarpetas(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        // Como ATM10 recién instalado: ni en_us.snbt ni es_es.snbt; el splitter los arma al entrar al primer mundo.
        Path lang = tmp.resolve("lang");
        write(lang.resolve("en_us/chapter.snbt"), "{\n\tchapter.1.title: \"&fBasic Tools\"\n\tchapter.3.title: \"&fHello World\"\n}\n");
        write(lang.resolve("en_us/chapters/basic.snbt"), "{\n\tquest.4.quest_desc: [\"Craft a pickaxe first.\"]\n}\n");
        write(lang.resolve("es_es/chapter.snbt"), "{\n\tchapter.3.title: \"&fHola Mundo\"\n}\n");
        var q = FtbQuests.scan(lang, tmp.resolve("estado"), "es_es", List.of());
        assertNotNull(q);
        assertEquals(Set.of("chapter.1.title", "chapter.3.title", "quest.4.quest_desc"), q.english.keySet());
        assertEquals(Map.of("chapter.3.title", "&fHola Mundo"), q.base);
        assertEquals(Set.of("chapter.1.title", "quest.4.quest_desc#0"), pending(q).keySet());

        // Lo escrito conserva el oficial de la carpeta, que el splitter vuelve a mezclar al cargar sin cambiar nada.
        FtbQuests.write(q, Map.of("chapter.1.title", "Herramientas básicas"));
        Map<String, Object> written = FtbQuests.parse(Files.readString(lang.resolve("es_es.snbt")));
        assertEquals("&fHola Mundo", written.get("chapter.3.title"));
        assertEquals("Herramientas básicas", written.get("chapter.1.title"));
    }

    @Test
    void elInglesCopiadoDeLaCarpetaSinMezclarEsperaAQueSeMezcle(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        // ATM10 recién instalado: es_es/ trae "Applied Energistics 2" igual que el inglés. Si se tradujera ya, el
        // splitter lo pisaría al cargar el mundo y reescribiría el archivo del mod.
        Path lang = tmp.resolve("lang"), state = tmp.resolve("estado");
        write(lang.resolve("en_us/chapter.snbt"), "{\n\tchapter.5.title: \"&fApplied Energistics 2\"\n\tchapter.1.title: \"&fBasic Tools\"\n}\n");
        write(lang.resolve("es_es/chapter.snbt"), "{\n\tchapter.5.title: \"&fApplied Energistics 2\"\n}\n");
        var q = FtbQuests.scan(lang, state, "es_es", List.of());
        assertEquals(Set.of("chapter.5.title"), q.base.keySet());
        assertEquals(Set.of("chapter.1.title"), pending(q).keySet());
        FtbQuests.write(q, Map.of("chapter.1.title", "Herramientas básicas"));

        // Lo que hace el splitter al cargar el mundo (sin cambios en es_es.snbt, solo renombra).
        Files.move(lang.resolve("en_us/chapter.snbt"), lang.resolve("en_us/chapter.snbt_merged"));
        Files.move(lang.resolve("es_es/chapter.snbt"), lang.resolve("es_es/chapter.snbt_merged"));

        var again = FtbQuests.scan(lang, state, "es_es", List.of());
        assertTrue(again.base.isEmpty());
        assertEquals(Set.of("chapter.1.title", "chapter.5.title"), pending(again).keySet());
    }

    @Test
    void loOficialSeEscribeSinCambiarUnByte(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        // ATM10 escribe los saltos como \\n; si se reescribieran como \n, el splitter los vería distintos y pisaría el
        // archivo del mod al cargar el mundo.
        Path lang = tmp.resolve("lang");
        write(lang.resolve("en_us/chapter.snbt"),
                "{\n\tquest.1.quest_desc: [\"Welcome!\\\\n\\\\nHave fun.\"]\n\tchapter.2.title: \"&fBasic Tools\"\n}\n");
        String official = "[\n\t\t\"¡Bienvenido!\\\\n\\\\nDiviértete.\"\n\t\t'Con \\\"comillas\\\"'\n\t]";
        // Una clave que no está en inglés también se conserva: si faltara, el splitter la agregaría y reescribiría el archivo.
        write(lang.resolve("es_es/chapter.snbt"), "{\n\tquest.1.quest_desc: " + official + "\n\tchapter.9.title: \"&fSolo en español\"\n}\n");
        var q = FtbQuests.scan(lang, tmp.resolve("estado"), "es_es", List.of());
        FtbQuests.write(q, Map.of("chapter.2.title", "Herramientas básicas"));
        String written = Files.readString(lang.resolve("es_es.snbt"));
        assertTrue(written.contains("\tquest.1.quest_desc: " + official + "\n"), written);
        assertTrue(written.contains("\tchapter.9.title: \"&fSolo en español\"\n"), written);
        assertEquals(FtbQuests.parse("{\n\tquest.1.quest_desc: " + official + "\n}").get("quest.1.quest_desc"),
                FtbQuests.parse(written).get("quest.1.quest_desc"));
    }

    @Test
    void lasCarpetasSinMezclarPisanAlArchivoYLasMezcladasNo(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        Path lang = tmp.resolve("lang");
        write(lang.resolve("en_us.snbt"), """
                {
                \ta.1.title: "Old text here"
                \tb.2.title: "Fresh text here"
                }
                """);
        write(lang.resolve("en_us/chapters/one.snbt"), "{\n\ta.1.title: \"New text here\"\n\tc.3.title: \"Only in folder\"\n}\n");
        write(lang.resolve("en_us/chapters/two.snbt_merged"), "{\n\tb.2.title: \"Stale text here\"\n\td.4.title: \"Only merged\"\n}\n");
        write(lang.resolve("en_us/roto.snbt"), "{ esto no es snbt");
        var q = FtbQuests.scan(lang, tmp.resolve("estado"), "es_es", List.of());
        assertEquals("New text here", q.english.get("a.1.title"));
        assertEquals("Fresh text here", q.english.get("b.2.title"));
        assertEquals("Only in folder", q.english.get("c.3.title"));
        assertEquals("Only merged", q.english.get("d.4.title"));
    }

    @Test
    void sinMisionesNoHayNada(@org.junit.jupiter.api.io.TempDir Path tmp) throws Exception {
        assertNull(FtbQuests.scan(tmp.resolve("lang"), tmp.resolve("estado"), "es_es", List.of()));
    }
}
