package com.luchomart.traductores;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class UpdateCheckTest {
    private static final String JSON = "{\"formato\": 1, \"versiones\": {"
            + "\"fabric-1.20.1\": {\"version\": \"1.10.0\", \"novedades\": \"Traducir con el juego cerrado\"},"
            + "\"forge-1.20.1\": {\"version\": \"1.8.0\"}}}";

    private static UpdateCheck.Available parse(String module, String version) {
        return UpdateCheck.parse(JSON, new UpdateCheck.Installed(module, version));
    }

    @Test
    void avisaSoloSiHayUnaMasNuevaParaEsteJar() {
        assertEquals(new UpdateCheck.Available("1.10.0", "Traducir con el juego cerrado"), parse("fabric-1.20.1", "1.9.0"));
        assertEquals(new UpdateCheck.Available("1.8.0", ""), parse("forge-1.20.1", "1.7.1"));
        assertNull(parse("fabric-1.20.1", "1.10.0"), "la misma");
        assertNull(parse("forge-1.20.1", "1.9.0"), "una de desarrollo, más nueva que la publicada");
        assertNull(parse("neoforge-1.21.1", "1.0.0"), "ese jar no está en la lista");
    }

    @Test
    void comparaNumeroPorNumero() {
        assertTrue(UpdateCheck.compare("1.10.0", "1.9.9") > 0);
        assertEquals(0, UpdateCheck.compare("1.8", "1.8.0"));
        assertTrue(UpdateCheck.compare("1.8.0", "1.8.1") < 0);
    }

    @Test
    void loRaroNoAvisa() {
        UpdateCheck.Installed mine = new UpdateCheck.Installed("f", "1.0.0");
        assertNull(UpdateCheck.parse("{}", mine));
        assertNull(UpdateCheck.parse("{\"versiones\": {\"f\": {}}}", mine));
        assertNull(UpdateCheck.parse("{\"versiones\": {\"f\": {\"version\": \"2.0-beta\"}}}", mine));
        assertEquals("a b", UpdateCheck.parse("{\"versiones\": {\"f\": {\"version\": \"2.0\", \"novedades\": \"a\\nb§\"}}}", mine).news());
    }

    @Test
    void unArchivoRotoOSinInternetEsIOException() {
        UpdateCheck.Installed mine = new UpdateCheck.Installed("f", "1.0.0");
        assertThrows(IOException.class, () -> UpdateCheck.check(mine, url -> "<html>".getBytes(StandardCharsets.UTF_8)));
        assertThrows(IOException.class, () -> UpdateCheck.check(mine, url -> { throw new IOException("HTTP 404"); }));
    }

    @Test
    void gradleAnotaElModuloYLaVersion() {
        UpdateCheck.Installed i = UpdateCheck.installed();
        assertNotNull(i);
        assertEquals("neoforge-1.21.1", i.module()); // los tests corren en ese módulo
        assertTrue(i.version().matches("[\\d.]+"), i.version());
    }
}
