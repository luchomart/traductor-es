package com.luchomart.traductores;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SharedTest {
    @Test
    void unaClaveVaciaDeAntesNoBorraLaQueSeCargoEnOtroModpack() {
        // El modpack A leyó ~/.traductor_es sin clave de Groq; después se cargó una en el modpack B.
        Map<String, String> local = new HashMap<>();
        local.put("GROQ", "");
        local.put("GEMINI", "g1");
        assertEquals(Map.of(), Shared.changedKeys(local, Map.of("GEMINI", "g1")));
    }

    @Test
    void mandaLasEscritasYLasBorradasAPropósito() {
        Map<String, String> local = new HashMap<>();
        local.put("GROQ", " nueva ");
        local.put("GEMINI", "");
        assertEquals(Map.of("GROQ", "nueva", "GEMINI", ""), Shared.changedKeys(local, Map.of("GROQ", "vieja", "GEMINI", "g1")));
    }

    @Test
    void sinSaberQueHabiaSoloMandaLasEscritas() {
        Map<String, String> local = new HashMap<>();
        local.put("GROQ", "");
        local.put("GEMINI", "g1");
        assertEquals(Map.of("GEMINI", "g1"), Shared.changedKeys(local, null));
    }
}
